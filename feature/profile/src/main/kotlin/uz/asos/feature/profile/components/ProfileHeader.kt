/*
 * ProfileHeader.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * Navy header: "Profil" + settings button, avatar (initials), name, "@login · Shahar", level
 * pill, and the StatsRow (ball · test · kazus). Guests get GuestProfileHeader instead.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.feature.profile.ProfileHeaderUi
import uz.asos.feature.profile.R

private val HeaderShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
private val AvatarShape = RoundedCornerShape(26.dp)

@Composable
internal fun ProfileHeader(
    header: ProfileHeaderUi,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HeaderFrame(onSettingsClick = onSettingsClick, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(AvatarShape)
                    .background(AsosColors.Brand100)
                    .border(3.dp, AsosColors.Brand500, AvatarShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = header.initials,
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 26.sp, lineHeight = 30.sp),
                    color = AsosColors.Brand600,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = header.name,
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 22.sp, lineHeight = 27.sp, letterSpacing = (-0.02).em),
                    color = AsosColors.Surface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (header.handle != null) {
                    Text(
                        text = header.handle,
                        style = AsosTextStyles.Subtitle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                        color = AsosColors.TextOnNavy,
                    )
                }
                if (header.levelNumber != null && header.levelTitle != null) {
                    Row(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .background(AsosColors.Surface, AsosShapes.Pill)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(AsosIcons.Star, contentDescription = null, tint = AsosColors.Brand500, modifier = Modifier.size(13.dp))
                        Text(
                            text = stringResource(R.string.profile_level, header.levelNumber, header.levelTitle),
                            style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.ExtraBold),
                            color = AsosColors.Navy,
                        )
                    }
                }
            }
        }
        StatsRow(
            points = header.pointsLabel,
            quizzes = header.quizzesDone.toString(),
            cases = header.casesSolved.toString(),
        )
    }
}

/** Header for guests: person avatar, "Mehmon", and the sign-in button. */
@Composable
internal fun GuestProfileHeader(
    onSignIn: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HeaderFrame(onSettingsClick = onSettingsClick, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(AvatarShape)
                    .background(AsosColors.Brand100)
                    .border(3.dp, AsosColors.Brand500, AvatarShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AsosIcons.Person, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(32.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.profile_guest_name),
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 22.sp, lineHeight = 27.sp),
                    color = AsosColors.Surface,
                )
                Text(
                    text = stringResource(R.string.profile_guest_subtitle),
                    style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Medium, lineHeight = 19.sp),
                    color = AsosColors.TextOnNavy,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AsosShapes.R16)
                .background(AsosColors.Surface)
                .clickable(role = Role.Button, onClick = onSignIn)
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_guest_action),
                style = AsosTextStyles.Button.copy(fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Brand600,
            )
            Icon(AsosIcons.ArrowRight, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HeaderFrame(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeaderShape)
            .background(AsosColors.Navy),
    ) {
        Icon(
            imageVector = AsosIcons.LogoPillars,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-30).dp)
                .size(260.dp)
                .alpha(0.06f),
        )
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = topInset + 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = AsosTextStyles.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Surface,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                val settingsLabel = stringResource(R.string.profile_settings_button)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(AsosShapes.R14)
                        .border(1.dp, Color.White.copy(alpha = 0.18f), AsosShapes.R14)
                        .clickable(role = Role.Button, onClick = onSettingsClick)
                        .clearAndSetSemantics { contentDescription = settingsLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AsosIcons.Sliders, contentDescription = null, tint = AsosColors.Surface, modifier = Modifier.size(20.dp))
                }
            }
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileHeaderPreview() {
    AsosTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ProfileHeader(
                header = ProfileHeaderUi("Aziza Karimova", "AK", "@aziza.k · Toshkent", "aziza.k", "Toshkent", 3, "Bilimdon", "1 240", 18, 7),
                onSettingsClick = {},
            )
            GuestProfileHeader(onSignIn = {}, onSettingsClick = {})
        }
    }
}
