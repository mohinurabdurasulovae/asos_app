/*
 * CommunityTopicChips.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Round community filters: 56 dp circle with a 2.5 dp ring (blue when selected), 3 dp gap, inner
 * tone circle with the icon, label underneath. First item is "Barchasi".
 */
package uz.asos.feature.community.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.Community
import uz.asos.feature.community.R
import uz.asos.feature.community.ui.CommunityTones
import uz.asos.feature.community.ui.communityIcon

@Composable
internal fun CommunityTopicChips(
    communities: List<Community>,
    selectedSlug: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "all") {
            CommunityCircle(
                label = stringResource(R.string.community_all),
                icon = AsosIcons.ListAll,
                container = AsosColors.Navy,
                content = AsosColors.Surface,
                selected = selectedSlug == null,
                onClick = { onSelect(null) },
            )
        }
        items(communities, key = { it.slug }) { community ->
            val tone = CommunityTones.of(community.tone, community.slug)
            CommunityCircle(
                label = UzbekFormatters.display(community.title),
                icon = communityIcon(community.slug, community.title),
                container = tone.container,
                content = tone.content,
                selected = selectedSlug == community.slug,
                onClick = { onSelect(community.slug) },
            )
        }
    }
}

@Composable
private fun CommunityCircle(
    label: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(AsosShapes.R14)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(2.5.dp, if (selected) AsosColors.Brand500 else AsosColors.Border, AsosShapes.Circle)
                .padding(5.5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(container, AsosShapes.Circle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            text = label,
            style = AsosTextStyles.Tag,
            color = if (selected) AsosColors.Navy else AsosColors.Text3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
