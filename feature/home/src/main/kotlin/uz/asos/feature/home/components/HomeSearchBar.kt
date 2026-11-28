/*
 * HomeSearchBar.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * Search bar look-alike with the voice button. Tapping it opens Konstitutsiya, whose search
 * finds articles by number or word (global search is not built yet).
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import uz.asos.core.designsystem.theme.AsosElevation
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.R

@Composable
internal fun HomeSearchBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.home_search)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .softShadow(AsosShapes.R18, elevation = AsosElevation.raised)
            .clip(AsosShapes.R18)
            .background(AsosColors.Surface)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .clearAndSetSemantics { contentDescription = label }
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(AsosIcons.Search, contentDescription = null, tint = AsosColors.Text2, modifier = Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.home_search_placeholder),
            style = AsosTextStyles.Body.copy(fontSize = 15.sp, fontWeight = FontWeight.Normal),
            color = AsosColors.SoftGray,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(AsosColors.Brand50, AsosShapes.R12),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AsosIcons.Microphone, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(18.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun HomeSearchBarPreview() {
    AsosTheme { HomeSearchBar(onClick = {}, modifier = Modifier.padding(20.dp)) }
}
