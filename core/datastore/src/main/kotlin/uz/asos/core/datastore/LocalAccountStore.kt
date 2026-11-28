/*
 * LocalAccountStore.kt
 * Module: :core:datastore   ·   Work package: WP-11
 *
 * Login + password accounts created on this device, kept as a JSON array in DataStore:
 *
 *   [{"login":"aziza.k","name":"Aziza","salt":"…","hash":"…","iterations":60000,"createdAt":…}]
 *
 * Only a salted PBKDF2 hash of the password is stored, never the password itself. The accounts
 * survive sign-out; only the "current login" is cleared.
 */
package uz.asos.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import uz.asos.core.datastore.di.UserPreferencesStore
import javax.inject.Inject
import javax.inject.Singleton

/** One saved account. [salt] and [hash] are Base64. */
data class StoredAccount(
    val login: String,
    val displayName: String,
    val salt: String,
    val hash: String,
    val iterations: Int,
    val createdAt: Long,
)

@Singleton
class LocalAccountStore @Inject constructor(
    @UserPreferencesStore private val dataStore: DataStore<Preferences>,
) {
    private val accountsKey = stringPreferencesKey("local_accounts_json")
    private val currentLoginKey = stringPreferencesKey("current_login")

    val accounts: Flow<List<StoredAccount>> = dataStore.data.map { decode(it[accountsKey]) }

    /** Login of the signed-in account, or null. */
    val currentLogin: Flow<String?> = dataStore.data.map { it[currentLoginKey] }

    suspend fun find(login: String): StoredAccount? =
        accounts.first().firstOrNull { it.login == login }

    /** Adds the account, or replaces the one with the same login. */
    suspend fun save(account: StoredAccount) {
        dataStore.edit { prefs ->
            val others = decode(prefs[accountsKey]).filterNot { it.login == account.login }
            prefs[accountsKey] = encode(others + account)
        }
    }

    suspend fun setCurrent(login: String?) {
        dataStore.edit { prefs ->
            if (login == null) prefs.remove(currentLoginKey) else prefs[currentLoginKey] = login
        }
    }

    private fun encode(accounts: List<StoredAccount>): String {
        val array = JSONArray()
        accounts.forEach { account ->
            array.put(
                JSONObject()
                    .put(FIELD_LOGIN, account.login)
                    .put(FIELD_NAME, account.displayName)
                    .put(FIELD_SALT, account.salt)
                    .put(FIELD_HASH, account.hash)
                    .put(FIELD_ITERATIONS, account.iterations)
                    .put(FIELD_CREATED_AT, account.createdAt),
            )
        }
        return array.toString()
    }

    private fun decode(json: String?): List<StoredAccount> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                StoredAccount(
                    login = item.optString(FIELD_LOGIN),
                    displayName = item.optString(FIELD_NAME),
                    salt = item.optString(FIELD_SALT),
                    hash = item.optString(FIELD_HASH),
                    iterations = item.optInt(FIELD_ITERATIONS),
                    createdAt = item.optLong(FIELD_CREATED_AT),
                ).takeIf { it.login.isNotBlank() && it.hash.isNotBlank() && it.iterations > 0 }
            }
        } catch (_: JSONException) {
            emptyList()
        }
    }

    private companion object {
        const val FIELD_LOGIN = "login"
        const val FIELD_NAME = "name"
        const val FIELD_SALT = "salt"
        const val FIELD_HASH = "hash"
        const val FIELD_ITERATIONS = "iterations"
        const val FIELD_CREATED_AT = "createdAt"
    }
}
