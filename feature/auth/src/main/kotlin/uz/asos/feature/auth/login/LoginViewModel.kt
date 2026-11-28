/*
 * LoginViewModel.kt
 * Module: :feature:auth   ·   Work package: WP-11
 * Screen: Kirish (design artboard: Kirish.dc.html)
 *
 * Validates the form, then calls AuthRepository.register / signIn. The repository keeps the
 * account as JSON on the device, checks the password every time and opens the server session
 * (POST /v1/auth/oauth). No Android UI types here.
 */
package uz.asos.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.model.auth.AuthErrorCode
import uz.asos.core.model.auth.AuthRules
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.OnModeChange -> _uiState.update {
                it.copy(
                    mode = action.mode,
                    confirmPassword = "",
                    nameError = null,
                    loginError = null,
                    passwordError = null,
                    confirmError = null,
                    formError = null,
                )
            }
            is LoginAction.OnNameChange -> _uiState.update { it.copy(name = action.value, nameError = null, formError = null) }
            is LoginAction.OnLoginChange -> _uiState.update {
                it.copy(login = action.value.replace(" ", ""), loginError = null, formError = null)
            }
            is LoginAction.OnPasswordChange -> _uiState.update {
                it.copy(password = action.value, passwordError = null, confirmError = null, formError = null)
            }
            is LoginAction.OnConfirmPasswordChange -> _uiState.update {
                it.copy(confirmPassword = action.value, confirmError = null, formError = null)
            }
            LoginAction.OnTogglePasswordVisibility -> _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
            LoginAction.OnSubmit -> submit()
            LoginAction.OnGuestClick -> Unit // handled by LoginRoute
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val checked = when (state.mode) {
            AuthMode.SIGN_IN -> state.copy(
                loginError = if (state.login.isBlank()) MSG_ENTER_LOGIN else null,
                passwordError = if (state.password.isEmpty()) MSG_ENTER_PASSWORD else null,
                nameError = null,
                confirmError = null,
            )
            AuthMode.REGISTER -> state.copy(
                nameError = AuthRules.nameError(state.name),
                loginError = AuthRules.loginError(state.login),
                passwordError = AuthRules.passwordError(state.password),
                confirmError = when {
                    state.confirmPassword.isEmpty() -> MSG_REPEAT_PASSWORD
                    state.confirmPassword != state.password -> MSG_PASSWORDS_DIFFER
                    else -> null
                },
            )
        }
        val hasError = listOf(checked.nameError, checked.loginError, checked.passwordError, checked.confirmError).any { it != null }
        if (hasError) {
            _uiState.value = checked.copy(formError = null)
            return
        }

        _uiState.value = checked.copy(isSubmitting = true, formError = null)
        viewModelScope.launch {
            val result = when (checked.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(checked.login, checked.password)
                AuthMode.REGISTER -> authRepository.register(checked.name, checked.login, checked.password)
            }
            when (result) {
                is AsosResult.Success -> _uiState.update { it.copy(isSubmitting = false, isDone = true) }
                is AsosResult.Error -> _uiState.update {
                    when (result.code) {
                        AuthErrorCode.LOGIN_TAKEN -> it.copy(isSubmitting = false, loginError = result.message)
                        AuthErrorCode.WRONG_PASSWORD -> it.copy(isSubmitting = false, passwordError = result.message)
                        AuthErrorCode.ACCOUNT_NOT_FOUND -> it.copy(isSubmitting = false, loginError = result.message)
                        else -> it.copy(isSubmitting = false, formError = result.message)
                    }
                }
            }
        }
    }

    private companion object {
        const val MSG_ENTER_LOGIN = "Loginni kiriting."
        const val MSG_ENTER_PASSWORD = "Parolni kiriting."
        const val MSG_REPEAT_PASSWORD = "Parolni qayta kiriting."
        const val MSG_PASSWORDS_DIFFER = "Parollar bir xil emas."
    }
}
