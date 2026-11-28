/*
 * AchievementsGrid.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * "Yutuqlar · 3 / 12": 4-column grid of 60 dp tiles; locked ones are grey with a lock.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
import uz.asos.feature.profile.AchievementTileUi
import uz.asos.feature.profile.AchievementsUi
import uz.asos.feature.profile.R
import uz.asos.feature.profile.ui.ProfileTones
import uz.asos.feature.profile.ui.achievementIcon
import uz.asos.feature.profile.ui.achievementTone

private const val COLUMNS = 4

@Composable
internal fun AchievementsGrid(
    achievements: AchievementsUi,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.profile_achievements),
                style = AsosTextStyles.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.profile_achievements_count, achievements.earned, achievements.total),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                color = AsosColors.Text3,
            )
        }
        achievements.items.chunked(COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { AchievementTile(it, Modifier.weight(1f)) }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun AchievementTile(item: AchievementTileUi, modifier: Modifier) {
    val tone = if (item.earned) achievementTone(item.tone, item.iconHint) else ProfileTones.Locked
    val lockedLabel = stringResource(R.string.profile_achievement_locked, item.title)
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = if (item.earned) item.title else lockedLabel },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(tone.container, AsosShapes.R20),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (item.earned) achievementIcon(item.iconHint) else AsosIcons.Lock,
                contentDescription = null,
                tint = tone.content,
                modifier = Modifier.size(if (item.earned) 26.dp else 22.dp),
            )
        }
        Text(
            text = item.title,
            style = AsosTextStyles.Overline.copy(fontSize = 11.5.sp, lineHeight = 14.4.sp, fontWeight = FontWeight.Bold),
            color = if (item.earned) AsosColors.Navy else AsosColors.Text3,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun AchievementsGridPreview() {
    AsosTheme {
        AchievementsGrid(
            achievements = AchievementsUi(
                earned = 3,
                total = 12,
                items = listOf(
                    AchievementTileUi("a", "Birinchi qadam", "book", "brand", true),
                    AchievementTileUi("b", "7 kunlik seriya", "flame streak_days", null, true),
                    AchievementTileUi("c", "Burchlar bilimdoni", "trophy", "teal", true),
                    AchievementTileUi("d", "Kazus ustasi", "scales", null, false),
                ),
            ),
            modifier = Modifier.padding(20.dp),
        )
    }
}
