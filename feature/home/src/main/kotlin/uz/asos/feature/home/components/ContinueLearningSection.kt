/*
 * ContinueLearningSection.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * "Davom ettiring" + "Hammasi": horizontal row with the reading card (chapter, progress,
 * "Keyingi: 50-modda · Ta’lim →") and the navy case card ("2 / 3 bosqich").
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.component.ProgressBar
import uz.asos.core.designsystem.component.SectionHeader
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.CaseCardUi
import uz.asos.feature.home.ContinueUi
import uz.asos.feature.home.R
import uz.asos.feature.home.ui.HomeTones

@Composable
internal fun ContinueLearningSection(
    reading: ContinueUi?,
    case: CaseCardUi?,
    onReadingClick: (articleNumber: Int) -> Unit,
    onCaseClick: (key: String) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
    gutter: Dp = 20.dp,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_continue),
            actionLabel = stringResource(R.string.home_continue_all),
            onAction = onSeeAll,
            modifier = Modifier.padding(horizontal = gutter),
        )
        LazyRow(
            contentPadding = PaddingValues(start = gutter, end = gutter, top = 2.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (reading != null) {
                item(key = "reading") { ReadingCard(reading, onClick = { onReadingClick(reading.articleNumber) }) }
            }
            if (case != null) {
                item(key = "case") { CaseCard(case, onClick = { onCaseClick(case.key) }) }
            }
        }
    }
}

@Composable
private fun ReadingCard(reading: ContinueUi, onClick: () -> Unit) {
    val tone = HomeTones.Teal
    Column(
        modifier = Modifier
            .width(272.dp)
            .softShadow(AsosShapes.R22)
            .clip(AsosShapes.R22)
            .background(AsosColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(tone.container, IconTileShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AsosIcons.BookOpen, contentDescription = null, tint = tone.content, modifier = Modifier.size(21.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = reading.title,
                    style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (reading.subtitle != null) {
                    Text(
                        text = reading.subtitle,
                        style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Medium),
                        color = AsosColors.Text2,
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = reading.progressLabel,
                    style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                    color = AsosColors.Text2,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${reading.percent}%",
                    style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                    color = AsosColors.Navy,
                )
            }
            ProgressBar(progress = reading.percent / 100f, height = 7.dp)
        }
        Text(
            text = reading.nextLabel,
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
            color = AsosColors.Brand600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CaseCard(case: CaseCardUi, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(236.dp)
            .height(188.dp)
            .clip(AsosShapes.R22)
            .background(AsosColors.Navy)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.home_case_tag).uppercase(),
            style = AsosTextStyles.Overline.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.04.em),
            color = AsosColors.BrandOnNavySoft,
            modifier = Modifier
                .background(AsosColors.BrandOnNavy.copy(alpha = 0.18f), AsosShapes.Pill)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        )
        Text(
            text = case.title,
            style = AsosTextStyles.CardTitle.copy(fontSize = 16.sp, lineHeight = 20.8.sp, fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Surface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.weight(1f))
        if (case.stepLabel != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = case.stepLabel,
                    style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                    color = AsosColors.TextOnNavy,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(Color.White.copy(alpha = 0.14f), AsosShapes.Pill),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(case.percent / 100f)
                            .fillMaxHeight()
                            .background(AsosColors.BrandOnNavy, AsosShapes.Pill),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun ContinueLearningSectionPreview() {
    AsosTheme {
        ContinueLearningSection(
            reading = ContinueUi("Ijtimoiy huquqlar", "IX bob", "8 / 13 modda o‘qildi", 62, "Keyingi: 50-modda · Ta’lim →", 50),
            case = CaseCardUi("direktor", "Direktor va telefon: shaxsiy hayot daxlsizligi", "2 / 3 bosqich", 66),
            onReadingClick = {},
            onCaseClick = {},
            onSeeAll = {},
        )
    }
}
