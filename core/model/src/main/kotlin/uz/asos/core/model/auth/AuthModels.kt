/*
 * AuthModels.kt
 * Module: :core:model   ·   Work package: WP-11
 *
 * Login + password accounts. SMS codes are not delivered, so Asos uses accounts the user creates
 * themselves: the app keeps them as JSON on the device and checks the password every time
 * (see core:datastore LocalAccountStore and core:data DefaultAuthRepository).
 */
package uz.asos.core.model.auth

/** The account that is signed in on this device. */
data class LocalAccount(
    /** Normalised login: lower case, trimmed. */
    val login: String,
    val displayName: String,
)

/** Codes in AsosResult.Error.code for the account errors (shown with their Uzbek message). */
object AuthErrorCode {
    const val INVALID_INPUT = "auth_invalid_input"
    const val LOGIN_TAKEN = "auth_login_taken"
    const val ACCOUNT_NOT_FOUND = "auth_account_not_found"
    const val WRONG_PASSWORD = "auth_wrong_password"
}

/** Rules shared by the login screen and the repository. */
object AuthRules {
    const val LOGIN_MIN = 3
    const val LOGIN_MAX = 30
    const val PASSWORD_MIN = 6
    const val PASSWORD_MAX = 64
    const val NAME_MIN = 2
    const val NAME_MAX = 60

    private val loginPattern = Regex("^[a-z0-9][a-z0-9._]{${LOGIN_MIN - 1},${LOGIN_MAX - 1}}$")

    fun normalizeLogin(login: String): String = login.trim().removePrefix("@").lowercase()

    /** null when fine, otherwise the Uzbek message to show under the field. */
    fun loginError(login: String): String? {
        val value = normalizeLogin(login)
        return when {
            value.isEmpty() -> "Loginni kiriting."
            value.length < LOGIN_MIN -> "Login kamida $LOGIN_MIN ta belgidan iborat bo‘lsin."
            value.length > LOGIN_MAX -> "Login $LOGIN_MAX ta belgidan oshmasin."
            !loginPattern.matches(value) -> "Faqat lotin harflari, raqamlar, nuqta va _ ishlating."
            else -> null
        }
    }

    fun passwordError(password: String): String? = when {
        password.isEmpty() -> "Parolni kiriting."
        password.length < PASSWORD_MIN -> "Parol kamida $PASSWORD_MIN ta belgidan iborat bo‘lsin."
        password.length > PASSWORD_MAX -> "Parol $PASSWORD_MAX ta belgidan oshmasin."
        password.isBlank() -> "Parol faqat bo‘shliqdan iborat bo‘lmasin."
        else -> null
    }

    fun nameError(name: String): String? {
        val value = name.trim()
        return when {
            value.isEmpty() -> "Ismingizni kiriting."
            value.length < NAME_MIN -> "Ism kamida $NAME_MIN ta harfdan iborat bo‘lsin."
            value.length > NAME_MAX -> "Ism $NAME_MAX ta belgidan oshmasin."
            else -> null
        }
    }
}
