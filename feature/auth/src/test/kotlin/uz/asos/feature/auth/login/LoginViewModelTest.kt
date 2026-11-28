/*
 * LoginViewModelTest.kt
 * Module: :feature:auth   ·   Work package: WP-11
 */
package uz.asos.feature.auth.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.asos.core.common.result.AsosResult
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.repository.FakeAuthRepository

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository(signedIn = false)
    private val viewModel = LoginViewModel(auth)

    private fun type(login: String, password: String) {
        viewModel.onAction(LoginAction.OnLoginChange(login))
        viewModel.onAction(LoginAction.OnPasswordChange(password))
    }

    @Test
    fun `signs in with the saved login and password`() {
        type("aziza.k", "parol123")

        viewModel.onAction(LoginAction.OnSubmit)

        assertTrue(viewModel.uiState.value.isDone)
    }

    @Test
    fun `login is case-insensitive and ignores spaces`() {
        type(" Aziza.K ", "parol123")

        viewModel.onAction(LoginAction.OnSubmit)

        assertTrue(viewModel.uiState.value.isDone)
    }

    @Test
    fun `empty fields show field errors and do not call the repository`() {
        viewModel.onAction(LoginAction.OnSubmit)

        val state = viewModel.uiState.value
        assertEquals("Loginni kiriting.", state.loginError)
        assertEquals("Parolni kiriting.", state.passwordError)
        assertFalse(state.isDone)
    }

    @Test
    fun `wrong password is shown under the password field`() {
        type("aziza.k", "boshqa1")

        viewModel.onAction(LoginAction.OnSubmit)

        assertEquals("Login yoki parol noto‘g‘ri.", viewModel.uiState.value.passwordError)
        assertFalse(viewModel.uiState.value.isDone)
    }

    @Test
    fun `unknown login is shown under the login field`() {
        type("yangi", "parol123")

        viewModel.onAction(LoginAction.OnSubmit)

        assertNotNull(viewModel.uiState.value.loginError)
    }

    @Test
    fun `register validates every field`() {
        viewModel.onAction(LoginAction.OnModeChange(AuthMode.REGISTER))
        viewModel.onAction(LoginAction.OnNameChange("A"))
        type("ab", "123")
        viewModel.onAction(LoginAction.OnConfirmPasswordChange("124"))

        viewModel.onAction(LoginAction.OnSubmit)

        val state = viewModel.uiState.value
        assertNotNull(state.nameError)
        assertNotNull(state.loginError)
        assertNotNull(state.passwordError)
        assertEquals("Parollar bir xil emas.", state.confirmError)
        assertFalse(state.isDone)
    }

    @Test
    fun `register creates the account and signs in`() {
        viewModel.onAction(LoginAction.OnModeChange(AuthMode.REGISTER))
        viewModel.onAction(LoginAction.OnNameChange("Jasur"))
        type("jasur_t", "maxfiy99")
        viewModel.onAction(LoginAction.OnConfirmPasswordChange("maxfiy99"))

        viewModel.onAction(LoginAction.OnSubmit)

        assertTrue(viewModel.uiState.value.isDone)
        assertEquals("Jasur" to "maxfiy99", auth.accounts["jasur_t"])
    }

    @Test
    fun `a taken login is shown under the login field`() {
        viewModel.onAction(LoginAction.OnModeChange(AuthMode.REGISTER))
        viewModel.onAction(LoginAction.OnNameChange("Aziza"))
        type("aziza.k", "parol123")
        viewModel.onAction(LoginAction.OnConfirmPasswordChange("parol123"))

        viewModel.onAction(LoginAction.OnSubmit)

        assertEquals("Bu login band.", viewModel.uiState.value.loginError)
    }

    @Test
    fun `network errors are shown above the button`() {
        auth.serverError = AsosResult.Error(message = "Internet aloqasi yo‘q.")
        type("aziza.k", "parol123")

        viewModel.onAction(LoginAction.OnSubmit)

        assertEquals("Internet aloqasi yo‘q.", viewModel.uiState.value.formError)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun `switching mode clears errors and the repeated password`() {
        viewModel.onAction(LoginAction.OnSubmit)
        viewModel.onAction(LoginAction.OnModeChange(AuthMode.REGISTER))
        viewModel.onAction(LoginAction.OnConfirmPasswordChange("x"))

        viewModel.onAction(LoginAction.OnModeChange(AuthMode.SIGN_IN))

        val state = viewModel.uiState.value
        assertNull(state.loginError)
        assertNull(state.passwordError)
        assertEquals("", state.confirmPassword)
    }

    @Test
    fun `typing clears the field error`() {
        viewModel.onAction(LoginAction.OnSubmit)

        viewModel.onAction(LoginAction.OnLoginChange("a"))

        assertNull(viewModel.uiState.value.loginError)
    }
}
