package uz.asos.core.data.repository

import kotlinx.coroutines.flow.Flow
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.auth.LocalAccount

interface AuthRepository {

    /** true while an access token is stored. Emits again on sign-in / sign-out / expiry. */
    val isSignedIn: Flow<Boolean>

    // ------------------------------------------------------------------ WP-11

    /** The login + password account signed in on this device, or null. */
    val currentAccount: Flow<LocalAccount?>

    /**
     * Creates a login + password account on this device and opens a server session.
     * Errors: AuthErrorCode.INVALID_INPUT, LOGIN_TAKEN, or a network / API error.
     */
    suspend fun register(displayName: String, login: String, password: String): AsosResult<Unit>

    /**
     * Checks the password against the account saved on this device, then opens a server session.
     * Errors: AuthErrorCode.ACCOUNT_NOT_FOUND, WRONG_PASSWORD, or a network / API error.
     */
    suspend fun signIn(login: String, password: String): AsosResult<Unit>

    /** Revokes the token (best effort) and forgets the session. The saved account stays. */
    suspend fun signOut()
}
