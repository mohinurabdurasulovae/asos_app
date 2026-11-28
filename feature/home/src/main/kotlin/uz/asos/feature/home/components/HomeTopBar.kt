/*
 * HomeTopBar.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * Avatar (opens Profil), "Xayrli kech," + first name, notifications bell with a red dot.
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.HomeHeaderUi
import uz.asos.feature.home.R

@Composable
internal fun HomeTopBar(
    header: HomeHeaderUi,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val profileLabel = stringResource(R.string.home_profile)
        Box(
            modifier = Modifier
                .size(46.dp)
                .softShadow(AsosShapes.Circle)
                .clip(AsosShapes.Circle)
                .background(AsosColors.Brand100)
                .border(2.dp, AsosColors.Surface, AsosShapes.Circle)
                .clickable(role = Role.Button, onClick = onProfileClick)
                .clearAndSetSemantics { contentDescription = profileLabel },
            contentAlignment = Alignment.Center,
        ) {
            if (header.initials != null) {
                Text(
                    text = header.initials,
                    style = AsosTextStyles.Chip.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Brand600,
                )
            } else {
                Icon(AsosIcons.Person, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(22.dp))
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (header.greeting.isNotBlank()) {
                Text(
                    text = stringResource(R.string.home_greeting, header.greeting),
                    style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Medium),
                    color = AsosColors.Text2,
                )
            }
            Text(
                text = header.name ?: stringResource(R.string.home_guest_name),
                style = AsosTextStyles.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
            )
        }

        val bellLabel = stringResource(if (header.hasUnread) R.string.home_notifications_unread else R.string.home_notifications)
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(AsosShapes.R16)
                .background(AsosColors.Surface)
                .border(1.dp, AsosColors.Border, AsosShapes.R16)
                .clickable(role = Role.Button, onClick = onNotificationsClick)
                .clearAndSetSemantics { contentDescription = bellLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(AsosIcons.Bell, contentDescription = null, tint = AsosColors.Navy, modifier = Modifier.size(22.dp))
            if (header.hasUnread) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-12).dp, y = 11.dp)
                        .size(8.dp)
                        .background(AsosColors.Error, AsosShapes.Circle)
                        .border(2.dp, AsosColors.Surface, AsosShapes.Circle),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun HomeTopBarPreview() {
    AsosTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            HomeTopBar(HomeHeaderUi("Xayrli kech", "Aziza", "AK", hasUnread = true), {}, {})
            HomeTopBar(HomeHeaderUi("Xayrli tong", null, null, hasUnread = false), {}, {})
        }
    }
}
