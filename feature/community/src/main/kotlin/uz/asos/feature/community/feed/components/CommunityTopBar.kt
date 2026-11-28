/*
 * CommunityTopBar.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * "Hamjamiyat" title with the search and saved-posts buttons (44 dp, 14 dp corners, 1 dp border).
 * Search opens an inline field under the title.
 */
package uz.asos.feature.community.feed.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import uz.asos.core.designsystem.component.AsosSearchField
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.feature.community.R

@Composable
internal fun CommunityTopBar(
    isSearchOpen: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchToggle: () -> Unit,
    onBookmarksClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.community_title),
                style = AsosTextStyles.ScreenTitle,
                color = AsosColors.Navy,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            SquareIconButton(
                icon = if (isSearchOpen) AsosIcons.Close else AsosIcons.Search,
                contentDescription = stringResource(R.string.community_search),
                onClick = onSearchToggle,
                active = isSearchOpen,
            )
            SquareIconButton(
                icon = AsosIcons.Bookmark,
                contentDescription = stringResource(R.string.community_saved),
                onClick = onBookmarksClick,
            )
        }
        AnimatedVisibility(visible = isSearchOpen) {
            AsosSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.community_search_placeholder),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            )
        }
    }
}

@Composable
internal fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(AsosShapes.R14)
            .background(if (active) AsosColors.Brand50 else AsosColors.Surface)
            .border(1.dp, if (active) AsosColors.Brand100 else AsosColors.Border, AsosShapes.R14)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) AsosColors.Brand600 else AsosColors.Navy,
            modifier = Modifier.size(20.dp),
        )
    }
}
