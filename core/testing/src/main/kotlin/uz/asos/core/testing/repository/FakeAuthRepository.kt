/*
 * FakeAuthRepository.kt
 * Module: :core:testing   ·   Work packages: WP-02, WP-11
 *
 * In-memory fake of AuthRepository. Call setSignedIn() to simulate signing in or out.
 * register() / signIn() keep accounts in a map, like LocalAccountStore does on the device.
 */
package uz.asos.core.testing.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.model.auth.AuthErrorCode
import uz.asos.core.model.auth.AuthRules
import uz.asos.core.model.auth.LocalAccount

class FakeAuthRepository(signedIn: Boolean = false) : AuthRepository {

    private val state = MutableStateFlow(signedIn)
    private val account = MutableStateFlow(if (signedIn) LocalAccount("aziza.k", "Aziza") else null)

    /** login → (name, password) */
    val accounts = mutableMapOf("aziza.k" to ("Aziza" to "parol123"))

    /** Set to make the next register / signIn fail like the network would. */
    var serverError: AsosResult.Error? = null

    var signOutCalls = 0
        private set

    override val isSignedIn: Flow<Boolean> = state

    override val currentAccount: Flow<LocalAccount?> = account

    fun setSignedIn(signedIn: Boolean) {
        state.value = signedIn
        if (!signedIn) account.value = null
    }

    override suspend fun register(displayName: String, login: String, password: String): AsosResult<Unit> {
        val normalized = AuthRules.normalizeLogin(login)
        (AuthRules.nameError(displayName) ?: AuthRules.loginError(normalized) ?: AuthRules.passwordError(password))
            ?.let { return AsosResult.Error(it, AuthErrorCode.INVALID_INPUT) }
        if (normalized in accounts) return AsosResult.Error("Bu login band.", AuthErrorCode.LOGIN_TAKEN)
        serverError?.let { return it }
        accounts[normalized] = displayName.trim() to password
        signedInAs(normalized)
        return AsosResult.Success(Unit)
    }

    override suspend fun signIn(login: String, password: String): AsosResult<Unit> {
        val normalized = AuthRules.normalizeLogin(login)
        val saved = accounts[normalized]
            ?: return AsosResult.Error("Bu qurilmada bunday login topilmadi.", AuthErrorCode.ACCOUNT_NOT_FOUND)
        if (saved.second != password) return AsosResult.Error("Login yoki parol noto‘g‘ri.", AuthErrorCode.WRONG_PASSWORD)
        serverError?.let { return it }
        signedInAs(normalized)
        return AsosResult.Success(Unit)
    }

    override suspend fun signOut() {
        signOutCalls++
        setSignedIn(false)
    }

    private fun signedInAs(login: String) {
        account.value = LocalAccount(login, accounts.getValue(login).first)
        state.value = true
    }
}
