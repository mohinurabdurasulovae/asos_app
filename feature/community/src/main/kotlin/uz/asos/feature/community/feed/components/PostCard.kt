/*
 * PostCard.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * One discussion in the feed: vote column on the left (up, count, down), then community · author ·
 * time, title, excerpt, the lawyer's best answer (if any) and a footer — "N izoh · Saqlash ·
 * Ulashish", or a status chip while waiting for / after a lawyer's answer.
 */
package uz.asos.feature.community.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.component.VerifiedBadge
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.BestAnswer
import uz.asos.core.model.community.PostStatus
import uz.asos.core.model.community.PostSummary
import uz.asos.feature.community.R
import uz.asos.feature.community.ui.CommunityTones
import uz.asos.feature.community.ui.timeAgoUz

@Composable
internal fun PostCard(
    post: PostSummary,
    nowMillis: Long,
    onClick: () -> Unit,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AsosColors.Surface)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
    ) {
        VoteColumn(
            upvotes = post.upvotes,
            myVote = post.myVote,
            onUpvote = onUpvote,
            onDownvote = onDownvote,
        )
        Spacer(Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PostMetaLine(post = post, nowMillis = nowMillis)
            Text(
                text = UzbekFormatters.display(post.title),
                style = AsosTextStyles.CardTitle.copy(fontSize = 16.5.sp, lineHeight = 22.sp),
                color = AsosColors.Navy,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            post.excerpt?.let { excerpt ->
                Text(
                    text = UzbekFormatters.display(excerpt),
                    style = AsosTextStyles.BodySmall,
                    color = AsosColors.Text3,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            post.bestAnswer?.let { BestAnswerPreview(it) }
            Spacer(Modifier.size(2.dp))
            PostFooter(post = post, onSave = onSave, onShare = onShare)
        }
    }
}

@Composable
private fun PostMetaLine(post: PostSummary, nowMillis: Long) {
    val community = post.community
    val tone = CommunityTones.of(community?.tone, community?.slug.orEmpty())
    val rest = listOfNotNull(
        UzbekFormatters.display(post.author.name).takeIf { it.isNotBlank() },
        timeAgoUz(post.createdAt, nowMillis),
    ).joinToString(" · ")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (community != null) {
            Box(Modifier.size(8.dp).background(tone.dot, AsosShapes.Circle))
            Text(
                text = UzbekFormatters.display(community.title),
                style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
                maxLines = 1,
            )
        }
        if (rest.isNotEmpty()) {
            Text(
                text = if (community != null) "· $rest" else rest,
                style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.SemiBold),
                color = AsosColors.Text2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BestAnswerPreview(answer: BestAnswer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AsosShapes.R14)
            .background(AsosColors.Brand25)
            .border(1.dp, AsosColors.Brand100, AsosShapes.R14)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (answer.isLawyer) VerifiedBadge(size = 15.dp, contentDescription = null)
            val name = UzbekFormatters.display(answer.authorName)
            Text(
                text = if (answer.isLawyer) stringResource(R.string.community_lawyer_suffix, name) else name,
                style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = UzbekFormatters.display(answer.excerpt),
            style = AsosTextStyles.BodySmall.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
            color = AsosColors.Text3,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PostFooter(post: PostSummary, onSave: () -> Unit, onShare: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FooterAction(
            icon = AsosIcons.Comment,
            label = stringResource(R.string.community_comments, post.commentCount),
            onClick = null,
        )
        when {
            post.status == PostStatus.AWAITING_LAWYER && post.bestAnswer == null -> StatusChip(
                text = stringResource(R.string.community_status_awaiting),
                color = AsosColors.WarningOnLight,
                background = AsosColors.WarningBg,
                verified = false,
            )
            post.status == PostStatus.ANSWERED && post.bestAnswer == null -> StatusChip(
                text = stringResource(R.string.community_status_answered),
                color = AsosColors.Brand600,
                background = AsosColors.Brand50,
                verified = true,
            )
            else -> {
                FooterAction(
                    icon = if (post.isSaved) AsosIcons.BookmarkFilled else AsosIcons.Bookmark,
                    label = stringResource(if (post.isSaved) R.string.community_saved_state else R.string.community_save),
                    onClick = onSave,
                    tint = if (post.isSaved) AsosColors.Brand600 else AsosColors.Text2,
                )
                FooterAction(
                    icon = AsosIcons.Share,
                    label = stringResource(R.string.community_share),
                    onClick = onShare,
                )
            }
        }
    }
}

@Composable
private fun FooterAction(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)?,
    tint: Color = AsosColors.Text2,
) {
    Row(
        modifier = Modifier
            .clip(AsosShapes.R10)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        Text(text = label, style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold), color = tint)
    }
}

@Composable
private fun StatusChip(text: String, color: Color, background: Color, verified: Boolean) {
    Row(
        modifier = Modifier
            .padding(start = 4.dp)
            .clip(AsosShapes.Pill)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (verified) VerifiedBadge(size = 14.dp, contentDescription = null)
        Text(text = text, style = AsosTextStyles.Tag, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Up arrow, score, down arrow. Used in the feed card. */
@Composable
internal fun VoteColumn(
    upvotes: Int,
    myVote: Int,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val votesLabel = stringResource(R.string.community_votes, upvotes)
    Column(
        modifier = modifier.width(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        VoteArrow(
            icon = AsosIcons.Upvote,
            active = myVote == 1,
            description = stringResource(if (myVote == 1) R.string.community_upvoted else R.string.community_upvote),
            onClick = onUpvote,
        )
        Text(
            text = upvotes.toString(),
            style = AsosTextStyles.RowTitle.copy(fontSize = 14.sp),
            color = when (myVote) {
                1 -> AsosColors.Brand600
                -1 -> AsosColors.ErrorOnLight
                else -> AsosColors.Navy
            },
            modifier = Modifier.clearAndSetSemantics { contentDescription = votesLabel },
        )
        VoteArrow(
            icon = AsosIcons.Downvote,
            active = myVote == -1,
            description = stringResource(if (myVote == -1) R.string.community_downvoted else R.string.community_downvote),
            onClick = onDownvote,
            activeColor = AsosColors.ErrorOnLight,
            activeBackground = AsosColors.ErrorBg,
        )
    }
}

@Composable
private fun VoteArrow(
    icon: ImageVector,
    active: Boolean,
    description: String,
    onClick: () -> Unit,
    activeColor: Color = AsosColors.Brand600,
    activeBackground: Color = AsosColors.Brand50,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(AsosShapes.R10)
            .background(if (active) activeBackground else Color.Transparent)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = if (active) activeColor else AsosColors.Text2, modifier = Modifier.size(20.dp))
    }
}
