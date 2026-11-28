package uz.asos.feature.community.feed.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosSpacing
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.PostSort
import uz.asos.feature.community.R

@Composable
internal fun FeedSortTabs(
    selectedSort: PostSort,
    onSelect: (PostSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    /* To'rtta yorliq ekranga sig'masa, qatorni yon tomonga suramiz:
     * aks holda oxirgisining matni bir necha qatorga bo'linib ketadi. */
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AsosSpacing.s),
    ) {
        PostSort.entries.forEach { sort ->
            val isSelected = sort == selectedSort
            Surface(
                onClick = { onSelect(sort) },
                shape = AsosShapes.Pill,
                color = if (isSelected) AsosColors.Brand50 else AsosColors.SurfaceMuted,
                modifier = Modifier.semantics { selected = isSelected },
            ) {
                Text(
                    text = stringResource(sort.labelRes()),
                    style = AsosTextStyles.Segment,
                    color = if (isSelected) AsosColors.Brand600 else AsosColors.Text2,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(
                        horizontal = AsosSpacing.m,
                        vertical = AsosSpacing.s,
                    ),
                )
            }
        }
    }
}

private fun PostSort.labelRes(): Int = when (this) {
    PostSort.POPULAR -> R.string.community_sort_popular
    PostSort.NEW -> R.string.community_sort_new
    PostSort.UNANSWERED -> R.string.community_sort_unanswered
    PostSort.SUBSCRIPTIONS -> R.string.community_sort_subscriptions
}
