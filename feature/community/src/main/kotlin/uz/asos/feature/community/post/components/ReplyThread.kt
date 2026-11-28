/*
 * ReplyThread.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Comments section: "34 izoh" header with the sort toggle, and one thread per root comment — avatar
 * with a thin line down to its replies, name · time, body, upvote and "Javob berish". Replies are
 * indented with smaller avatars; the post's author gets a "Muallif" badge. Only the first reply is
 * shown until "N ta javobni ko‘rish" is tapped.
 */
package uz.asos.feature.community.post.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.component.VerifiedBadge
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.CommentSort
import uz.asos.feature.community.R
import uz.asos.feature.community.ui.PersonAvatar
import uz.asos.feature.community.ui.timeAgoUz

@Composable
internal fun CommentsHeader(
    count: Int,
    sort: CommentSort,
    isSortLoading: Boolean,
    onSortToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.community_comments, count),
            style = AsosTextStyles.SectionTitle.copy(fontSize = 17.sp),
            color = AsosColors.Navy,
            modifier = Modifier.weight(1f),
        )
        if (isSortLoading) {
            CircularProgressIndicator(color = AsosColors.Brand600, strokeWidth = 2.dp, modifier = Modifier.size(16.dp).padding(end = 4.dp))
        }
        Row(
            modifier = Modifier
                .clip(AsosShapes.R10)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.community_change_sort), onClick = onSortToggle)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(if (sort == CommentSort.BEST) R.string.community_comment_sort_best else R.string.community_comment_sort_new),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
                color = AsosColors.Text3,
            )
            Icon(AsosIcons.ChevronDown, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
internal fun ReplyThread(
    comment: Comment,
    expanded: Boolean,
    isPostAuthor: (Comment) -> Boolean,
    myVotes: Map<Int, Int>,
    nowMillis: Long,
    onUpvote: (Int) -> Unit,
    onReply: (Comment) -> Unit,
    onToggleReplies: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleReplies = if (expanded) comment.replies else comment.replies.take(1)
    val hidden = comment.replies.size - visibleReplies.size
    val hasThread = comment.replies.isNotEmpty()

    Column(modifier = modifier.fillMaxWidth()) {
        CommentRow(
            comment = comment,
            avatarSize = 32.dp,
            showThreadLine = hasThread,
            isPostAuthor = isPostAuthor(comment),
            myVote = myVotes[comment.id] ?: 0,
            nowMillis = nowMillis,
            onUpvote = { onUpvote(comment.id) },
            onReply = { onReply(comment) },
        )
        visibleReplies.forEachIndexed { index, reply ->
            CommentRow(
                comment = reply,
                avatarSize = 28.dp,
                showThreadLine = false,
                isPostAuthor = isPostAuthor(reply),
                myVote = myVotes[reply.id] ?: 0,
                nowMillis = nowMillis,
                onUpvote = { onUpvote(reply.id) },
                onReply = { onReply(reply) },
                modifier = Modifier.padding(start = 42.dp, top = if (index == 0) 4.dp else 10.dp),
            )
        }
        if (hidden > 0 || (expanded && comment.replies.size > 1)) {
            Text(
                text = if (hidden > 0) {
                    stringResource(R.string.community_show_replies, hidden)
                } else {
                    stringResource(R.string.community_hide_replies)
                },
                style = AsosTextStyles.Link.copy(fontSize = 13.sp),
                modifier = Modifier
                    .padding(start = 42.dp, top = 6.dp)
                    .clip(AsosShapes.R10)
                    .clickable(role = Role.Button, onClick = onToggleReplies)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun CommentRow(
    comment: Comment,
    avatarSize: Dp,
    showThreadLine: Boolean,
    isPostAuthor: Boolean,
    myVote: Int,
    nowMillis: Long,
    onUpvote: () -> Unit,
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val author = comment.author
    Row(modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight()) {
            PersonAvatar(
                name = author.name,
                initials = author.initials,
                isAnonymous = author.isAnonymous,
                isLawyer = comment.isLawyer,
                size = avatarSize,
            )
            if (showThreadLine) {
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(AsosColors.Track, AsosShapes.Pill),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = UzbekFormatters.display(author.name),
                    style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (author.isVerified || comment.isLawyer) VerifiedBadge(size = 14.dp)
                if (isPostAuthor) {
                    Text(
                        text = stringResource(R.string.community_author_badge),
                        style = AsosTextStyles.Tag.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
                        color = AsosColors.Brand600,
                        modifier = Modifier
                            .clip(AsosShapes.R7)
                            .background(AsosColors.Brand50)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                timeAgoUz(comment.createdAt, nowMillis)?.let {
                    Text(text = "· $it", style = AsosTextStyles.Meta, color = AsosColors.Text2, maxLines = 1)
                }
            }
            if (comment.isDeleted) {
                Text(
                    text = stringResource(R.string.community_deleted_comment),
                    style = AsosTextStyles.BodySmall.copy(fontStyle = FontStyle.Italic),
                    color = AsosColors.Text2,
                )
            } else {
                Text(
                    text = UzbekFormatters.display(comment.body),
                    style = AsosTextStyles.BodySmall.copy(fontSize = 14.5.sp, lineHeight = 22.5.sp, fontWeight = FontWeight.Normal),
                    color = BodyText,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    CommentUpvote(upvotes = comment.upvotes, active = myVote == 1, onClick = onUpvote)
                    TextAction(text = stringResource(R.string.community_reply), onClick = onReply)
                }
            }
            if (showThreadLine) Box(Modifier.height(4.dp))
        }
    }
}

/** Upvote arrow with the score (comments only have upvotes in the design). */
@Composable
internal fun CommentUpvote(upvotes: Int, active: Boolean, onClick: () -> Unit, emphasized: Boolean = false) {
    val label = stringResource(if (active) R.string.community_upvoted else R.string.community_upvote)
    val color = if (active || emphasized) AsosColors.Brand600 else AsosColors.Text2
    Row(
        modifier = Modifier
            .clip(AsosShapes.R10)
            .background(if (active) AsosColors.Brand50 else Color.Transparent)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(AsosIcons.Upvote, contentDescription = label, tint = color, modifier = Modifier.size(16.dp))
        Text(text = upvotes.toString(), style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold), color = color)
    }
}

@Composable
internal fun TextAction(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
        color = AsosColors.Text2,
        modifier = Modifier
            .clip(AsosShapes.R10)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    )
}
