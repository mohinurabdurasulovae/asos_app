/*
 * ProfileDialogs.kt
 * Module: :feature:profile   ·   Work package: WP-11
 *
 * Dialogs opened from Sozlamalar: text size, sign-out confirmation, personal info, privacy.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.user.ReaderTextSize
import uz.asos.feature.profile.ProfileHeaderUi
import uz.asos.feature.profile.R

@Composable
internal fun TextSizeDialog(
    selected: ReaderTextSize,
    onSelect: (ReaderTextSize) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AsosColors.Surface,
        shape = AsosShapes.R24,
        title = { DialogTitle(stringResource(R.string.profile_text_size)) },
        text = {
            Column(Modifier.selectableGroup()) {
                ReaderTextSize.entries.forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = size == selected, role = Role.RadioButton, onClick = { onSelect(size) })
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RadioButton(
                            selected = size == selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = AsosColors.Brand600),
                        )
                        Text(text = textSizeLabel(size), style = AsosTextStyles.Body, color = AsosColors.Navy)
                    }
                }
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.profile_dialog_close), onDismiss) },
    )
}

@Composable
internal fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AsosColors.Surface,
        shape = AsosShapes.R24,
        title = { DialogTitle(stringResource(R.string.profile_logout_title)) },
        text = { DialogText(stringResource(R.string.profile_logout_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.profile_logout),
                    style = AsosTextStyles.Button.copy(fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.ErrorOnLight,
                )
            }
        },
        dismissButton = { DialogButton(stringResource(R.string.profile_dialog_cancel), onDismiss) },
    )
}

@Composable
internal fun PersonalInfoDialog(
    header: ProfileHeaderUi?,
    onDismiss: () -> Unit,
) {
    val empty = stringResource(R.string.profile_info_empty)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AsosColors.Surface,
        shape = AsosShapes.R24,
        title = { DialogTitle(stringResource(R.string.profile_personal_info)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoLine(stringResource(R.string.profile_info_name), header?.name ?: empty)
                InfoLine(stringResource(R.string.profile_info_login), header?.login?.let { "@$it" } ?: empty)
                InfoLine(stringResource(R.string.profile_info_city), header?.city ?: empty)
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.profile_dialog_close), onDismiss) },
    )
}

@Composable
internal fun PrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AsosColors.Surface,
        shape = AsosShapes.R24,
        title = { DialogTitle(stringResource(R.string.profile_privacy)) },
        text = { DialogText(stringResource(R.string.profile_privacy_message)) },
        confirmButton = { DialogButton(stringResource(R.string.profile_dialog_close), onDismiss) },
    )
}

@Composable
private fun DialogTitle(text: String) {
    Text(text = text, style = AsosTextStyles.SectionTitle, color = AsosColors.Navy)
}

@Composable
private fun DialogText(text: String) {
    Text(text = text, style = AsosTextStyles.Body.copy(fontWeight = FontWeight.Normal), color = AsosColors.Text3)
}

@Composable
private fun DialogButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(text = text, style = AsosTextStyles.Button.copy(fontWeight = FontWeight.ExtraBold), color = AsosColors.Brand600)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Bold), color = AsosColors.Text2)
        Text(text = value, style = AsosTextStyles.Body, color = AsosColors.Navy)
    }
}
