/*
 * AuthTextField.kt
 * Module: :feature:auth   ·   Work package: WP-11
 *
 * Field of the Kirish form (design: Telefon raqam field): label above, 56 dp box, 16 dp corners,
 * 1.5 dp border; focused = blue border + 4 dp light-blue ring; error = red border + message.
 * Password fields get a "Ko‘rsatish / Yashirish" toggle.
 */
package uz.asos.feature.auth.login.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.feature.auth.R

internal enum class AuthFieldKind { NAME, LOGIN, PASSWORD }

@Composable
internal fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    kind: AuthFieldKind,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> AsosColors.Error
        focused -> AsosColors.Brand500
        else -> AsosColors.Border
    }
    val ringColor = if (error != null) AsosColors.ErrorBg else AsosColors.Brand50

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
            color = AsosColors.Navy,
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            interactionSource = interaction,
            textStyle = AsosTextStyles.CardTitle.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AsosColors.Navy),
            cursorBrush = SolidColor(AsosColors.Brand500),
            keyboardOptions = KeyboardOptions(
                capitalization = if (kind == AuthFieldKind.NAME) KeyboardCapitalization.Words else KeyboardCapitalization.None,
                autoCorrectEnabled = kind == AuthFieldKind.NAME,
                keyboardType = when (kind) {
                    AuthFieldKind.PASSWORD -> KeyboardType.Password
                    AuthFieldKind.LOGIN -> KeyboardType.Ascii
                    AuthFieldKind.NAME -> KeyboardType.Text
                },
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            visualTransformation = if (kind == AuthFieldKind.PASSWORD && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .drawBehind {
                            if (focused || error != null) {
                                val ring = 4.dp.toPx()
                                drawRoundRect(
                                    color = ringColor,
                                    topLeft = Offset(-ring, -ring),
                                    size = Size(size.width + ring * 2, size.height + ring * 2),
                                    cornerRadius = CornerRadius(20.dp.toPx()),
                                )
                            }
                        }
                        .background(AsosColors.Surface, AsosShapes.R16)
                        .border(1.5.dp, borderColor, AsosShapes.R16)
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = AsosTextStyles.CardTitle.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                                color = AsosColors.SoftGray,
                            )
                        }
                        innerTextField()
                    }
                    if (kind == AuthFieldKind.PASSWORD) {
                        Text(
                            text = stringResource(if (passwordVisible) R.string.auth_password_hide else R.string.auth_password_show),
                            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                            color = AsosColors.Brand600,
                            modifier = Modifier
                                .clickable(role = Role.Button, onClick = onTogglePassword)
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                        )
                    }
                }
            },
        )
        when {
            error != null -> Text(text = error, style = AsosTextStyles.Meta, color = AsosColors.ErrorOnLight)
            hint != null -> Text(text = hint, style = AsosTextStyles.Meta, color = AsosColors.Text2)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthTextFieldPreview() {
    AsosTheme {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            AuthTextField("Login", "aziza.k", {}, "masalan: aziza.k", AuthFieldKind.LOGIN)
            AuthTextField("Parol", "parol123", {}, "Kamida 6 ta belgi", AuthFieldKind.PASSWORD, error = "Login yoki parol noto‘g‘ri.")
        }
    }
}
