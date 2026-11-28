/*
 * SavedItemsSection.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * "Saqlanganlar": Moddalar (§) · Muhokamalar · Atamalar (· Kazuslar) with counts; each row
 * opens the Saqlanganlar list on that kind.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import uz.asos.core.model.user.BookmarkType
import uz.asos.feature.profile.R
import uz.asos.feature.profile.SavedRowUi
import uz.asos.feature.profile.ui.savedIcon
import uz.asos.feature.profile.ui.savedTone

@Composable
internal fun SavedItemsSection(
    rows: List<SavedRowUi>,
    onRowClick: (BookmarkType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.profile_saved),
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
            rows.forEachIndexed { index, row ->
                SavedRow(row = row, onClick = { onRowClick(row.type) })
                if (index < rows.lastIndex) HorizontalDivider(thickness = 1.dp, color = AsosColors.Divider)
            }
        }
    }
}

@Composable
internal fun savedLabel(type: BookmarkType): String = stringResource(
    when (type) {
        BookmarkType.ARTICLE -> R.string.profile_saved_articles
        BookmarkType.POST -> R.string.profile_saved_posts
        BookmarkType.TERM -> R.string.profile_saved_terms
        BookmarkType.CASE -> R.string.profile_saved_cases
    },
)

@Composable
private fun SavedRow(row: SavedRowUi, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SavedTypeTile(row.type)
        Text(
            text = savedLabel(row.type),
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
            color = AsosColors.Navy,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = row.count.toString(),
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Text3,
        )
        Icon(AsosIcons.ChevronRight, contentDescription = null, tint = AsosColors.Text2, modifier = Modifier.size(18.dp))
    }
}

/** 40 dp tile: navy "§" for articles, coloured icon for the other kinds. */
@Composable
internal fun SavedTypeTile(type: BookmarkType, modifier: Modifier = Modifier) {
    val tone = savedTone(type)
    Box(
        modifier = modifier
            .size(40.dp)
            .background(tone.container, AsosShapes.R12),
        contentAlignment = Alignment.Center,
    ) {
        val icon = savedIcon(type)
        if (icon == null) {
            Text(
                text = "§",
                style = AsosTextStyles.SerifRoman.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = tone.content,
            )
        } else {
            Icon(icon, contentDescription = null, tint = tone.content, modifier = Modifier.size(19.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun SavedItemsSectionPreview() {
    AsosTheme {
        SavedItemsSection(
            rows = listOf(SavedRowUi(BookmarkType.ARTICLE, 8), SavedRowUi(BookmarkType.POST, 5), SavedRowUi(BookmarkType.TERM, 12)),
            onRowClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
