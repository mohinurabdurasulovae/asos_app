/*
 * PostActionBar.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Under the post: vote pill (up · score · down), comment count pill, and save / share circles.
 */
package uz.asos.feature.community.post.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.PostSummary
import uz.asos.feature.community.R

@Composable
internal fun PostActionBar(
    summary: PostSummary,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        VotePill(upvotes = summary.upvotes, myVote = summary.myVote, onUpvote = onUpvote, onDownvote = onDownvote)
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(AsosShapes.Pill)
                .background(AsosColors.SurfaceMuted)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(AsosIcons.Comment, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(17.dp))
            Text(
                text = stringResource(R.string.community_comments, summary.commentCount),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Text3,
            )
        }
        Box(Modifier.weight(1f))
        CircleAction(
            icon = if (summary.isSaved) AsosIcons.BookmarkFilled else AsosIcons.Bookmark,
            description = stringResource(if (summary.isSaved) R.string.community_saved_state else R.string.community_save),
            active = summary.isSaved,
            onClick = onSave,
        )
        CircleAction(
            icon = AsosIcons.Share,
            description = stringResource(R.string.community_share),
            active = false,
            onClick = onShare,
        )
    }
}

@Composable
private fun VotePill(upvotes: Int, myVote: Int, onUpvote: () -> Unit, onDownvote: () -> Unit) {
    val votesLabel = stringResource(R.string.community_votes, upvotes)
    val upLabel = stringResource(if (myVote == 1) R.string.community_upvoted else R.string.community_upvote)
    val downLabel = stringResource(if (myVote == -1) R.string.community_downvoted else R.string.community_downvote)
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(AsosShapes.Pill)
            .background(if (myVote == 1) AsosColors.Brand50 else AsosColors.SurfaceMuted),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(40.dp)
                .clickable(role = Role.Button, onClickLabel = upLabel, onClick = onUpvote),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                AsosIcons.Upvote,
                contentDescription = upLabel,
                tint = if (myVote == 1) AsosColors.Brand600 else AsosColors.Text3,
                modifier = Modifier.size(19.dp),
            )
        }
        Text(
            text = upvotes.toString(),
            style = AsosTextStyles.RowTitle.copy(fontWeight = FontWeight.ExtraBold),
            color = when (myVote) {
                1 -> AsosColors.Brand600
                -1 -> AsosColors.ErrorOnLight
                else -> AsosColors.Navy
            },
            modifier = Modifier.clearAndSetSemantics { contentDescription = votesLabel },
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(40.dp)
                .clickable(role = Role.Button, onClickLabel = downLabel, onClick = onDownvote),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                AsosIcons.Downvote,
                contentDescription = downLabel,
                tint = if (myVote == -1) AsosColors.ErrorOnLight else AsosColors.Text3,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun CircleAction(icon: ImageVector, description: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(AsosShapes.Circle)
            .background(if (active) AsosColors.Brand50 else AsosColors.SurfaceMuted)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (active) AsosColors.Brand600 else AsosColors.Text3,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** The 8 dp grey band between sections. */
@Composable
internal fun SectionBand(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(AsosColors.Background),
    )
}
