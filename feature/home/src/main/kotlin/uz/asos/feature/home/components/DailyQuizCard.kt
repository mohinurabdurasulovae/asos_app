/*
 * DailyQuizCard.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * "Kunlik savol": flame tile, topic · difficulty, streak chip, question, 2×2 options.
 * Tapping an option answers it here (POST /v1/daily-question/answer); the options then turn
 * green / red and the explanation with the article link appears under them.
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import uz.asos.feature.home.DailyOptionUi
import uz.asos.feature.home.DailyQuestionUi
import uz.asos.feature.home.R

@Composable
internal fun DailyQuizCard(
    daily: DailyQuestionUi,
    onOptionClick: (Int) -> Unit,
    onArticleClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AsosShapes.R24)
            .background(AsosColors.Surface)
            .border(1.5.dp, AsosColors.Brand100, AsosShapes.R24)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AsosColors.WarningBg, IconTileShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AsosIcons.Flame, contentDescription = null, tint = AsosColors.Warning, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.home_daily_title),
                    style = AsosTextStyles.CardTitle.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Navy,
                )
                if (daily.meta != null) {
                    Text(text = daily.meta, style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Medium), color = AsosColors.Text2)
                }
            }
            if (daily.streakLabel != null) {
                Text(
                    text = daily.streakLabel,
                    style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.WarningOnLight,
                    modifier = Modifier
                        .background(AsosColors.WarningBg, AsosShapes.Pill)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Text(
            text = daily.body,
            style = AsosTextStyles.CardTitle.copy(fontSize = 16.sp, lineHeight = 23.2.sp, fontWeight = FontWeight.Bold),
            color = AsosColors.Navy,
        )

        daily.options.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { option ->
                    DailyOption(
                        option = option,
                        look = lookOf(option.id, daily),
                        enabled = !daily.isAnswered && !daily.isSubmitting,
                        onClick = { onOptionClick(option.id) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (daily.isAnswered) {
            AnswerResult(daily = daily, onArticleClick = onArticleClick)
        } else {
            Text(
                text = stringResource(R.string.home_daily_points, daily.points),
                style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                color = AsosColors.Text2,
            )
        }
    }
}

private enum class DailyLook { DEFAULT, SELECTED, CORRECT, WRONG, DIMMED }

private fun lookOf(optionId: Int, daily: DailyQuestionUi): DailyLook = when {
    daily.isAnswered && optionId == daily.correctOptionId -> DailyLook.CORRECT
    daily.isAnswered && optionId == daily.selectedOptionId -> DailyLook.WRONG
    daily.isAnswered -> DailyLook.DIMMED
    optionId == daily.selectedOptionId -> DailyLook.SELECTED
    else -> DailyLook.DEFAULT
}

@Composable
private fun DailyOption(
    option: DailyOptionUi,
    look: DailyLook,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (border, container) = when (look) {
        DailyLook.DEFAULT, DailyLook.DIMMED -> AsosColors.Border to AsosColors.Surface
        DailyLook.SELECTED -> AsosColors.Brand500 to AsosColors.Brand25
        DailyLook.CORRECT -> AsosColors.Success to AsosColors.SuccessBgSoft
        DailyLook.WRONG -> AsosColors.Error to AsosColors.ErrorBg
    }
    val correctLabel = stringResource(R.string.home_daily_correct_no_points)
    val wrongLabel = stringResource(R.string.home_daily_wrong)
    Box(
        modifier = modifier
            .heightIn(min = 46.dp)
            .alpha(if (look == DailyLook.DIMMED) 0.55f else 1f)
            .clip(AsosShapes.R14)
            .background(container)
            .border(1.5.dp, border, AsosShapes.R14)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                when (look) {
                    DailyLook.CORRECT -> stateDescription = correctLabel
                    DailyLook.WRONG -> stateDescription = wrongLabel
                    else -> Unit
                }
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = option.text,
            style = AsosTextStyles.RowTitle.copy(fontSize = 14.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold),
            color = AsosColors.Navy,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AnswerResult(daily: DailyQuestionUi, onArticleClick: (Int) -> Unit) {
    val correct = daily.isCorrect == true
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (correct) AsosColors.SuccessBg else AsosColors.ErrorPanel, AsosShapes.R16)
            .padding(14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = when {
                correct && daily.pointsEarned > 0 -> stringResource(R.string.home_daily_correct, daily.pointsEarned)
                correct -> stringResource(R.string.home_daily_correct_no_points)
                else -> stringResource(R.string.home_daily_wrong)
            },
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = if (correct) AsosColors.SuccessOnLight else AsosColors.ErrorOnLight,
        )
        if (daily.explanation != null) {
            Text(text = daily.explanation, style = AsosTextStyles.BodySmall.copy(lineHeight = 20.sp), color = AsosColors.Navy)
        }
        if (daily.articleNumber != null) {
            Text(
                text = stringResource(R.string.home_daily_read_article, daily.articleNumber),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                color = AsosColors.Brand600,
                modifier = Modifier
                    .clickable(role = Role.Button) { onArticleClick(daily.articleNumber) }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun DailyQuizCardPreview() {
    val daily = DailyQuestionUi(
        meta = "Shaxsiy huquqlar · O‘rta",
        streakLabel = "7 kun ketma-ket",
        body = "Konstitutsiyaga ko‘ra, shaxs sud qarorisiz necha soatdan ortiq ushlab turilishi mumkin emas?",
        options = listOf(DailyOptionUi(1, "24 soat"), DailyOptionUi(2, "48 soat"), DailyOptionUi(3, "72 soat"), DailyOptionUi(4, "12 soat")),
        points = 20,
    )
    AsosTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            DailyQuizCard(daily, {}, {})
            DailyQuizCard(
                daily.copy(isAnswered = true, selectedOptionId = 1, correctOptionId = 2, isCorrect = false, explanation = "27-moddaga ko‘ra, 48 soat.", articleNumber = 27),
                {},
                {},
            )
        }
    }
}
