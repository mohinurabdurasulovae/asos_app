/*
 * LoginUiState.kt
 * Module: :feature:auth   ·   Work package: WP-11
 * Screen: Kirish (design artboard: Kirish.dc.html)
 *
 * One screen, two modes: Kirish (login + password) and Ro‘yxatdan o‘tish (name, login,
 * password, repeat password).
 */
package uz.asos.feature.auth.login

enum class AuthMode { SIGN_IN, REGISTER }

data class LoginUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val name: String = "",
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val nameError: String? = null,
    val loginError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    /** Error that belongs to no single field (network, server). */
    val formError: String? = null,
    val isSubmitting: Boolean = false,
    /** Signed in: the screen closes. */
    val isDone: Boolean = false,
)
