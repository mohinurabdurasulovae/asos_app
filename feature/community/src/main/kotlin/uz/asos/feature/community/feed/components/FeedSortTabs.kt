/*
 * FeedSortTabs.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Ommabop / Yangi / Javobsiz / Obunalar — underlined tabs over a divider. Selected = navy 800 with
 * a 2.5 dp blue underline.
 */
package uz.asos.feature.community.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.PostSort
import uz.asos.feature.community.R

@Composable
internal fun FeedSortTabs(
    selected: PostSort,
    onSelect: (PostSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(1.dp)
                .background(AsosColors.Divider),
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PostSort.entries.forEach { sort ->
                SortTab(label = stringResource(sort.labelRes()), selected = sort == selected, onClick = { onSelect(sort) })
            }
        }
    }
}

@Composable
private fun SortTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(AsosShapes.R10)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 8.dp)
            .width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = AsosTextStyles.Segment.copy(
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            ),
            color = if (selected) AsosColors.Navy else AsosColors.Text2,
            modifier = Modifier.padding(top = 10.dp, bottom = 11.dp),
        )
        Box(
            modifier = Modifier
                .height(2.5.dp)
                .fillMaxWidth()
                .background(if (selected) AsosColors.Brand500 else Color.Transparent, AsosShapes.Pill),
        )
    }
}

private fun PostSort.labelRes(): Int = when (this) {
    PostSort.POPULAR -> R.string.community_sort_popular
    PostSort.NEW -> R.string.community_sort_new
    PostSort.UNANSWERED -> R.string.community_sort_unanswered
    PostSort.SUBSCRIPTIONS -> R.string.community_sort_subscriptions
}
