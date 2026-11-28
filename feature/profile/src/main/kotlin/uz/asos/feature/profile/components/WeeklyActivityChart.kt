/*
 * WeeklyActivityChart.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * "Bu hafta" card: minutes per day (Du–Ya, today in blue), then the level progress
 * ("4-darajagacha · 1 240 / 1 500 ball").
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.component.ProgressBar
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.profile.R
import uz.asos.feature.profile.WeekBarUi
import uz.asos.feature.profile.WeekUi

private val MaxBar = 86.dp
private val ChartHeight = 110.dp

@Composable
internal fun WeeklyActivityChart(
    week: WeekUi,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(AsosShapes.R24)
            .clip(AsosShapes.R24)
            .background(AsosColors.Surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.profile_week_title),
                style = AsosTextStyles.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.profile_week_summary, week.totalMinutes, week.activeDays),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                color = AsosColors.Text3,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ChartHeight),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            week.bars.forEach { bar -> DayBar(bar, Modifier.weight(1f)) }
        }

        HorizontalDivider(thickness = 1.dp, color = AsosColors.Divider)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
                Text(
                    text = week.nextLevel?.let { stringResource(R.string.profile_next_level, it) }
                        ?: stringResource(R.string.profile_top_level),
                    style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                    color = AsosColors.Navy,
                    modifier = Modifier.weight(1f),
                )
                if (week.targetLabel != null) {
                    Text(
                        text = stringResource(R.string.profile_next_level_points, week.pointsLabel, week.targetLabel),
                        style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                        color = AsosColors.Text3,
                    )
                }
            }
            ProgressBar(progress = week.levelProgress, height = 8.dp)
        }
    }
}

@Composable
private fun DayBar(bar: WeekBarUi, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.profile_week_day, bar.label, bar.minutes)
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val height = if (bar.minutes == 0) 6.dp else (MaxBar * bar.fraction).coerceAtLeast(10.dp)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(
                    color = when {
                        bar.minutes == 0 -> AsosColors.Track
                        bar.isToday -> AsosColors.Brand500
                        else -> AsosColors.ChartBar
                    },
                    shape = AsosShapes.R7,
                ),
        )
        Text(
            text = bar.label,
            style = AsosTextStyles.Overline.copy(fontSize = 11.5.sp, fontWeight = if (bar.isToday) FontWeight.ExtraBold else FontWeight.Bold),
            color = if (bar.isToday) AsosColors.Navy else AsosColors.Text2,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun WeeklyActivityChartPreview() {
    AsosTheme {
        WeeklyActivityChart(
            week = WeekUi(
                bars = listOf(
                    WeekBarUi("Du", 8, 0.53f, false), WeekBarUi("Se", 11, 0.73f, false), WeekBarUi("Ch", 5, 0.33f, false),
                    WeekBarUi("Pa", 12, 0.8f, false), WeekBarUi("Ju", 0, 0f, false), WeekBarUi("Sh", 7, 0.47f, false),
                    WeekBarUi("Ya", 15, 1f, true),
                ),
                totalMinutes = 42,
                activeDays = 6,
                nextLevel = 4,
                pointsLabel = "1 240",
                targetLabel = "1 500",
                levelProgress = 0.83f,
            ),
            modifier = Modifier.padding(20.dp),
        )
    }
}
