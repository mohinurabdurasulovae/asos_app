package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.auth.PasswordHasher
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.datastore.LocalAccountStore
import uz.asos.core.datastore.StoredAccount
import uz.asos.core.datastore.TokenStore
import uz.asos.core.model.auth.AuthErrorCode
import uz.asos.core.model.auth.AuthRules
import uz.asos.core.model.auth.LocalAccount
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.AuthApi
import uz.asos.core.network.dto.OAuthRequestDto
import javax.inject.Inject

/**
 * WP-11: login + password accounts.
 *
 * The API has no password endpoint and SMS codes are not delivered, so:
 *  1. the account (login, name, salted PBKDF2 hash) is saved as JSON on the device
 *     (LocalAccountStore) and the password is checked against it on every sign-in;
 *  2. the server session comes from POST /v1/auth/oauth with a subject derived from the login
 *     and password (PasswordHasher.serverSubject), so the same login + password reaches the
 *     same server account — also after registering again on another device.
 *
 * [ACCOUNT_PROVIDER]: the API only accepts "oneid" or "google". Ask the backend to add a
 * provider such as "password" and change this one line.
 */
internal class DefaultAuthRepository @Inject constructor(
    private val tokenStore: TokenStore,
    private val accountStore: LocalAccountStore,
    private val authApi: AuthApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    @Dispatcher(AsosDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) : AuthRepository {

    override val isSignedIn: Flow<Boolean> = tokenStore.isSignedIn.distinctUntilChanged()

    override val currentAccount: Flow<LocalAccount?> =
        combine(accountStore.currentLogin, accountStore.accounts) { login, accounts ->
            accounts.firstOrNull { it.login == login }
                ?.let { LocalAccount(login = it.login, displayName = it.displayName) }
        }.distinctUntilChanged()

    override suspend fun register(displayName: String, login: String, password: String): AsosResult<Unit> {
        val name = displayName.trim()
        val normalized = AuthRules.normalizeLogin(login)
        (AuthRules.nameError(name) ?: AuthRules.loginError(normalized) ?: AuthRules.passwordError(password))
            ?.let { return AsosResult.Error(message = it, code = AuthErrorCode.INVALID_INPUT) }

        if (accountStore.find(normalized) != null) {
            return AsosResult.Error(message = MSG_LOGIN_TAKEN, code = AuthErrorCode.LOGIN_TAKEN)
        }

        val (account, subject) = withContext(defaultDispatcher) {
            val salt = PasswordHasher.newSalt()
            StoredAccount(
                login = normalized,
                displayName = name,
                salt = salt,
                hash = PasswordHasher.hash(password, salt),
                iterations = PasswordHasher.ITERATIONS,
                createdAt = System.currentTimeMillis(),
            ) to PasswordHasher.serverSubject(normalized, password)
        }

        return openSession(subject = subject, name = name).also { result ->
            // Save the account only when the server accepted it.
            if (result is AsosResult.Success) {
                accountStore.save(account)
                accountStore.setCurrent(normalized)
            }
        }
    }

    override suspend fun signIn(login: String, password: String): AsosResult<Unit> {
        val normalized = AuthRules.normalizeLogin(login)
        if (normalized.isEmpty() || password.isEmpty()) {
            return AsosResult.Error(message = MSG_FILL_IN, code = AuthErrorCode.INVALID_INPUT)
        }
        val account = accountStore.find(normalized)
            ?: return AsosResult.Error(message = MSG_NOT_FOUND, code = AuthErrorCode.ACCOUNT_NOT_FOUND)

        val subject = withContext(defaultDispatcher) {
            if (PasswordHasher.matches(password, account.salt, account.iterations, account.hash)) {
                PasswordHasher.serverSubject(normalized, password)
            } else {
                null
            }
        } ?: return AsosResult.Error(message = MSG_WRONG_PASSWORD, code = AuthErrorCode.WRONG_PASSWORD)

        return openSession(subject = subject, name = account.displayName).also { result ->
            if (result is AsosResult.Success) accountStore.setCurrent(normalized)
        }
    }

    override suspend fun signOut() {
        withContext(ioDispatcher) {
            if (!tokenStore.current().isNullOrBlank()) apiCaller.call { authApi.logout() }
        }
        tokenStore.clear()
        accountStore.setCurrent(null)
    }

    /** POST /v1/auth/oauth and keep the token. */
    private suspend fun openSession(subject: String, name: String): AsosResult<Unit> = withContext(ioDispatcher) {
        when (
            val result = apiCaller.call {
                authApi.oauth(OAuthRequestDto(provider = ACCOUNT_PROVIDER, subject = subject, name = name))
            }
        ) {
            is AsosResult.Success -> {
                val token = result.data.token
                if (token.accessToken.isBlank()) {
                    AsosResult.Error(message = MSG_NO_TOKEN)
                } else {
                    tokenStore.save(token.accessToken, token.expiresAt)
                    AsosResult.Success(Unit)
                }
            }
            is AsosResult.Error -> result
        }
    }

    private companion object {
        const val ACCOUNT_PROVIDER = "google"
        const val MSG_LOGIN_TAKEN = "Bu login bu qurilmada band. Boshqa login tanlang yoki «Kirish» orqali kiring."
        const val MSG_NOT_FOUND = "Bu qurilmada bunday login topilmadi. Avval ro‘yxatdan o‘ting."
        const val MSG_WRONG_PASSWORD = "Login yoki parol noto‘g‘ri."
        const val MSG_FILL_IN = "Login va parolni kiriting."
        const val MSG_NO_TOKEN = "Serverdan javob kelmadi. Birozdan keyin qayta urinib ko‘ring."
    }
}
