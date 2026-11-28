/*
 * ArticleOfTheDayCard.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * Blue "Kun moddasi" card: big faint serif number, chip + chapter line, serif quote,
 * "33-modda, 1-qism", "Sodda tilda o‘qish →" and the save button.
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.feature.home.ArticleOfDayUi
import uz.asos.feature.home.R

@Composable
internal fun ArticleOfTheDayCard(
    article: ArticleOfDayUi,
    isSaved: Boolean,
    onReadClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(AsosShapes.R26)
            .background(AsosColors.BrandHero),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 70.dp, y = 90.dp)
                .size(230.dp)
                .background(AsosColors.Brand500, AsosShapes.Circle),
        )
        Text(
            text = article.number.toString(),
            style = AsosTextStyles.SerifNumber.copy(fontSize = 176.sp, lineHeight = 176.sp, fontWeight = FontWeight.Bold),
            color = Color.White.copy(alpha = 0.10f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-14).dp, y = (-28).dp)
                .clearAndSetSemantics { },
        )
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.home_article_of_day),
                    style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Brand600,
                    modifier = Modifier
                        .background(AsosColors.Surface, AsosShapes.Pill)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                )
                if (article.chapterLine != null) {
                    Text(
                        text = article.chapterLine,
                        style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
                        color = AsosColors.Surface,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = article.quote,
                style = AsosTextStyles.SerifQuote.copy(fontSize = 23.sp, lineHeight = 30.4.sp, fontWeight = FontWeight.SemiBold),
                color = AsosColors.Surface,
                modifier = Modifier.widthIn(max = 300.dp),
            )
            Text(
                text = stringResource(R.string.home_article_part, article.number, article.partNo),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                color = AsosColors.Surface,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(AsosShapes.R15)
                        .background(AsosColors.Surface)
                        .clickable(role = Role.Button, onClick = onReadClick),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_read_plain),
                        style = AsosTextStyles.Button.copy(fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold),
                        color = AsosColors.Brand600,
                    )
                    Icon(AsosIcons.ArrowRight, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(18.dp))
                }
                val saveLabel = stringResource(R.string.home_save)
                val savedLabel = stringResource(R.string.home_saved)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(AsosShapes.R15)
                        .background(if (isSaved) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .border(1.dp, Color.White.copy(alpha = 0.35f), AsosShapes.R15)
                        .clickable(role = Role.Button, onClick = onSaveClick)
                        .clearAndSetSemantics {
                            contentDescription = saveLabel
                            if (isSaved) stateDescription = savedLabel
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isSaved) AsosIcons.BookmarkFilled else AsosIcons.Bookmark,
                        contentDescription = null,
                        tint = AsosColors.Surface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun ArticleOfTheDayCardPreview() {
    AsosTheme {
        ArticleOfTheDayCard(
            article = ArticleOfDayUi(33, "“Har kim fikrlash, so‘z va e’tiqod erkinligi huquqiga ega.”", 1, "VII bob · Shaxsiy huquqlar"),
            isSaved = false,
            onReadClick = {},
            onSaveClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
