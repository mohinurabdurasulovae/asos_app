/*
 * LoginAction.kt
 * Module: :feature:auth   ·   Work package: WP-11
 */
package uz.asos.feature.auth.login

sealed interface LoginAction {
    data class OnModeChange(val mode: AuthMode) : LoginAction
    data class OnNameChange(val value: String) : LoginAction
    data class OnLoginChange(val value: String) : LoginAction
    data class OnPasswordChange(val value: String) : LoginAction
    data class OnConfirmPasswordChange(val value: String) : LoginAction
    data object OnTogglePasswordVisibility : LoginAction
    data object OnSubmit : LoginAction

    /** "Mehmon sifatida davom etish" / X: close without signing in. */
    data object OnGuestClick : LoginAction
}
