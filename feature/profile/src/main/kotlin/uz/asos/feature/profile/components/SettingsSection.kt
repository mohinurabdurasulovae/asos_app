/*
 * SettingsSection.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * "Sozlamalar": Shaxsiy ma’lumotlar · Kunlik eslatmalar (switch) · Til · Matn o‘lchami ·
 * Maxfiylik va xavfsizlik · Chiqish (LogoutRow). Guests only see Til and Matn o‘lchami.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.core.model.user.ReaderTextSize
import uz.asos.feature.profile.R

@Composable
internal fun SettingsSection(
    isSignedIn: Boolean,
    notifyDaily: Boolean,
    remindersEnabled: Boolean,
    textSize: ReaderTextSize,
    onPersonalInfoClick: () -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onLanguageClick: () -> Unit,
    onTextSizeClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.profile_settings),
            style = AsosTextStyles.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Navy,
            modifier = Modifier.semantics { heading() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .softShadow(AsosShapes.R22)
                .clip(AsosShapes.R22)
                .background(AsosColors.Surface),
        ) {
            if (isSignedIn) {
                SettingRow(icon = AsosIcons.Person, label = stringResource(R.string.profile_personal_info), onClick = onPersonalInfoClick)
                RowDivider()
                RemindersRow(checked = notifyDaily, enabled = remindersEnabled, onChange = onRemindersChange)
                RowDivider()
            }
            SettingRow(
                icon = AsosIcons.Globe,
                label = stringResource(R.string.profile_language),
                value = stringResource(R.string.profile_language_value),
                onClick = onLanguageClick,
            )
            RowDivider()
            SettingRow(
                icon = null,
                label = stringResource(R.string.profile_text_size),
                value = textSizeLabel(textSize),
                onClick = onTextSizeClick,
            )
            if (isSignedIn) {
                RowDivider()
                SettingRow(icon = AsosIcons.Lock, label = stringResource(R.string.profile_privacy), onClick = onPrivacyClick)
                RowDivider()
                LogoutRow(onClick = onLogoutClick)
            }
        }
    }
}

@Composable
internal fun textSizeLabel(size: ReaderTextSize): String = stringResource(
    when (size) {
        ReaderTextSize.SMALL -> R.string.profile_text_size_small
        ReaderTextSize.MEDIUM -> R.string.profile_text_size_medium
        ReaderTextSize.LARGE -> R.string.profile_text_size_large
        ReaderTextSize.XLARGE -> R.string.profile_text_size_xlarge
    },
)

@Composable
private fun RowDivider() = HorizontalDivider(thickness = 1.dp, color = AsosColors.Divider)

/** [icon] null = the serif "Aa" mark (Matn o‘lchami). */
@Composable
private fun SettingRow(
    icon: ImageVector?,
    label: String,
    onClick: () -> Unit,
    value: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(20.dp))
        } else {
            Text(
                text = "Aa",
                style = AsosTextStyles.SerifRoman.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = AsosColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(20.dp),
            )
        }
        Text(
            text = label,
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            color = AsosColors.Navy,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                text = value,
                style = AsosTextStyles.Subtitle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
                color = AsosColors.Text3,
            )
        }
        Icon(AsosIcons.ChevronRight, contentDescription = null, tint = AsosColors.Text2, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RemindersRow(checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(AsosIcons.Bell, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.profile_daily_reminders),
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            color = AsosColors.Navy,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AsosColors.Surface,
                checkedTrackColor = AsosColors.Brand600,
                checkedBorderColor = AsosColors.Brand600,
                uncheckedThumbColor = AsosColors.Surface,
                uncheckedTrackColor = AsosColors.Track,
                uncheckedBorderColor = AsosColors.Track,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun SettingsSectionPreview() {
    AsosTheme {
        SettingsSection(
            isSignedIn = true,
            notifyDaily = true,
            remindersEnabled = true,
            textSize = ReaderTextSize.MEDIUM,
            onPersonalInfoClick = {},
            onRemindersChange = {},
            onLanguageClick = {},
            onTextSizeClick = {},
            onPrivacyClick = {},
            onLogoutClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
