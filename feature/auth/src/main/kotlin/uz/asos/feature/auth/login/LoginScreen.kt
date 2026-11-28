/*
 * LoginScreen.kt
 * Module: :feature:auth   ·   Work package: WP-11
 * Screen: Kirish (design artboard: Kirish.dc.html)
 *
 * Layout: navy LoginHeader, then the form (24 dp gutters, 18 dp gaps):
 *   title + subtitle · fields · form error · primary button · "yoki" · guest button ·
 *   "Akkauntingiz yo‘qmi? Ro‘yxatdan o‘tish" · terms line.
 *
 * The design's phone field and OneID / Google buttons are replaced by login + password, because
 * SMS codes are not delivered. The look (field, buttons, divider, footer) stays the same.
 */
package uz.asos.feature.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.asos.core.designsystem.component.AsosButton
import uz.asos.core.designsystem.component.AsosButtonVariant
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.feature.auth.R
import uz.asos.feature.auth.login.components.AuthFieldKind
import uz.asos.feature.auth.login.components.AuthTextField
import uz.asos.feature.auth.login.components.LoginHeader

@Composable
internal fun LoginRoute(
    onDone: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDone) {
        if (uiState.isDone) onDone()
    }
    LoginScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                LoginAction.OnGuestClick -> onClose()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val isRegister = uiState.mode == AuthMode.REGISTER
    val submit = {
        focusManager.clearFocus()
        onAction(LoginAction.OnSubmit)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Surface)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding(),
    ) {
        LoginHeader()

        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(if (isRegister) R.string.auth_register_title else R.string.auth_sign_in_title),
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 23.sp, lineHeight = 29.sp, letterSpacing = (-0.02).em),
                    color = AsosColors.Navy,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(if (isRegister) R.string.auth_register_subtitle else R.string.auth_sign_in_subtitle),
                    style = AsosTextStyles.BodySmall.copy(lineHeight = 21.sp),
                    color = AsosColors.Text2,
                )
            }

            if (isRegister) {
                AuthTextField(
                    label = stringResource(R.string.auth_name_label),
                    value = uiState.name,
                    onValueChange = { onAction(LoginAction.OnNameChange(it)) },
                    placeholder = stringResource(R.string.auth_name_placeholder),
                    kind = AuthFieldKind.NAME,
                    error = uiState.nameError,
                    enabled = !uiState.isSubmitting,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                )
            }
            AuthTextField(
                label = stringResource(R.string.auth_login_label),
                value = uiState.login,
                onValueChange = { onAction(LoginAction.OnLoginChange(it)) },
                placeholder = stringResource(R.string.auth_login_placeholder),
                kind = AuthFieldKind.LOGIN,
                error = uiState.loginError,
                hint = if (isRegister) stringResource(R.string.auth_login_hint) else null,
                enabled = !uiState.isSubmitting,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            )
            AuthTextField(
                label = stringResource(R.string.auth_password_label),
                value = uiState.password,
                onValueChange = { onAction(LoginAction.OnPasswordChange(it)) },
                placeholder = stringResource(R.string.auth_password_placeholder),
                kind = AuthFieldKind.PASSWORD,
                error = uiState.passwordError,
                passwordVisible = uiState.passwordVisible,
                onTogglePassword = { onAction(LoginAction.OnTogglePasswordVisibility) },
                imeAction = if (isRegister) ImeAction.Next else ImeAction.Done,
                onImeAction = {
                    if (isRegister) focusManager.moveFocus(FocusDirection.Down) else submit()
                },
                enabled = !uiState.isSubmitting,
            )
            if (isRegister) {
                AuthTextField(
                    label = stringResource(R.string.auth_confirm_label),
                    value = uiState.confirmPassword,
                    onValueChange = { onAction(LoginAction.OnConfirmPasswordChange(it)) },
                    placeholder = stringResource(R.string.auth_confirm_placeholder),
                    kind = AuthFieldKind.PASSWORD,
                    error = uiState.confirmError,
                    passwordVisible = uiState.passwordVisible,
                    onTogglePassword = { onAction(LoginAction.OnTogglePasswordVisibility) },
                    imeAction = ImeAction.Done,
                    onImeAction = submit,
                    enabled = !uiState.isSubmitting,
                )
            }

            if (uiState.formError != null) {
                Text(
                    text = uiState.formError,
                    style = AsosTextStyles.BodySmall,
                    color = AsosColors.ErrorOnLight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AsosColors.ErrorBg, AsosShapes.R14)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            AsosButton(
                text = when {
                    uiState.isSubmitting -> stringResource(R.string.auth_waiting)
                    isRegister -> stringResource(R.string.auth_register_action)
                    else -> stringResource(R.string.auth_sign_in_action)
                },
                onClick = submit,
                enabled = !uiState.isSubmitting,
                height = 56.dp,
                trailingIcon = if (uiState.isSubmitting) null else AsosIcons.ArrowRight,
                modifier = Modifier.fillMaxWidth(),
            )

            OrDivider()

            AsosButton(
                text = stringResource(R.string.auth_guest),
                onClick = { onAction(LoginAction.OnGuestClick) },
                variant = AsosButtonVariant.Secondary,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )

            ModeSwitch(
                isRegister = isRegister,
                onSwitch = { onAction(LoginAction.OnModeChange(if (isRegister) AuthMode.SIGN_IN else AuthMode.REGISTER)) },
            )

            TermsLine()
        }
    }
}

@Composable
private fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(AsosColors.Border),
        )
        Text(
            text = stringResource(R.string.auth_or),
            style = AsosTextStyles.Subtitle,
            color = AsosColors.Text2,
        )
        Spacer(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(AsosColors.Border),
        )
    }
}

@Composable
private fun ModeSwitch(isRegister: Boolean, onSwitch: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(if (isRegister) R.string.auth_have_account else R.string.auth_no_account),
            style = AsosTextStyles.BodySmall,
            color = AsosColors.Text2,
        )
        Text(
            text = stringResource(if (isRegister) R.string.auth_sign_in_action else R.string.auth_register_action),
            style = AsosTextStyles.BodySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Brand600,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onSwitch)
                .padding(horizontal = 6.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun TermsLine() {
    val bold = SpanStyle(fontWeight = FontWeight.Bold, color = AsosColors.Brand600)
    Text(
        text = buildAnnotatedString {
            append(stringResource(R.string.auth_terms_prefix))
            withStyle(bold) { append(stringResource(R.string.auth_terms_link)) }
            append(stringResource(R.string.auth_terms_middle))
            withStyle(bold) { append(stringResource(R.string.auth_privacy_link)) }
            append(stringResource(R.string.auth_terms_suffix))
        },
        style = AsosTextStyles.Meta.copy(lineHeight = 18.sp),
        color = AsosColors.Text2,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

// ---------------------------------------------------------------------- previews

@AsosPreviews
@Composable
private fun LoginScreenPreview() {
    AsosTheme { LoginScreen(uiState = LoginUiState(login = "aziza.k"), onAction = {}) }
}

@AsosPreviews
@Composable
private fun RegisterScreenPreview() {
    AsosTheme {
        LoginScreen(
            uiState = LoginUiState(
                mode = AuthMode.REGISTER,
                name = "Aziza",
                login = "aziza.k",
                password = "parol123",
                confirmPassword = "parol12",
                confirmError = "Parollar bir xil emas.",
            ),
            onAction = {},
        )
    }
}
