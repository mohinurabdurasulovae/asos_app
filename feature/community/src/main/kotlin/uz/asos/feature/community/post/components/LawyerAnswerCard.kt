/*
 * LawyerAnswerCard.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * "ENG YAXSHI JAVOB": pinned best answer (22 dp corners, light-blue border and background) with the
 * lawyer's name and badge, the answer, a link card to the article, the disclaimer and a footer —
 * votes, "Javob berish", "Advokatga yozish".
 */
package uz.asos.feature.community.post.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import uz.asos.core.model.community.Comment
import uz.asos.core.model.constitution.ArticleRef
import uz.asos.feature.community.R
import uz.asos.feature.community.ui.PersonAvatar
import uz.asos.feature.community.ui.timeAgoUz

@Composable
internal fun LawyerAnswerCard(
    comment: Comment,
    myVote: Int,
    disclaimer: String?,
    nowMillis: Long,
    onUpvote: () -> Unit,
    onReply: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onWriteLawyer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val author = comment.author
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AsosShapes.R22)
            .background(CardBackground)
            .border(1.5.dp, AsosColors.ChartBar, AsosShapes.R22)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.community_best_answer).uppercase(),
            style = AsosTextStyles.Overline.copy(fontSize = 10.5.sp),
            color = AsosColors.Surface,
            modifier = Modifier
                .clip(AsosShapes.R7)
                .background(AsosColors.Brand600)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PersonAvatar(
                name = author.name,
                initials = author.initials,
                isAnonymous = author.isAnonymous,
                isLawyer = comment.isLawyer || author.isLawyer,
                size = 40.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = UzbekFormatters.display(author.name),
                        style = AsosTextStyles.RowTitleRegular.copy(fontWeight = FontWeight.ExtraBold),
                        color = AsosColors.Navy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (author.isVerified || comment.isLawyer) VerifiedBadge(size = 15.dp)
                }
                val subtitle = listOfNotNull(
                    stringResource(R.string.community_verified_lawyer).takeIf { comment.isLawyer },
                    comment.lawyerSpecialties.firstOrNull()?.let(UzbekFormatters::display),
                    timeAgoUz(comment.createdAt, nowMillis),
                ).joinToString(" · ")
                if (subtitle.isNotEmpty()) {
                    Text(text = subtitle, style = AsosTextStyles.Meta, color = AsosColors.Text2, maxLines = 2)
                }
            }
        }

        Text(
            text = UzbekFormatters.display(comment.body),
            style = AsosTextStyles.Body.copy(lineHeight = 24.sp, fontWeight = FontWeight.Normal),
            color = BodyText,
        )

        comment.article?.let { ArticleLink(article = it, onClick = { onArticleClick(it.number) }) }

        disclaimer?.let {
            Text(text = UzbekFormatters.display(it), style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.Medium), color = AsosColors.Text2)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CommentUpvote(upvotes = comment.upvotes, active = myVote == 1, onClick = onUpvote, emphasized = true)
            TextAction(text = stringResource(R.string.community_reply), onClick = onReply)
            Box(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .height(34.dp)
                    .clip(AsosShapes.R10)
                    .background(AsosColors.Brand600)
                    .clickable(role = Role.Button, onClick = onWriteLawyer)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.community_write_lawyer),
                    style = AsosTextStyles.Tag.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = AsosColors.Surface,
                )
            }
        }
    }
}

@Composable
private fun ArticleLink(article: ArticleRef, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AsosShapes.R14)
            .background(AsosColors.Surface)
            .border(1.dp, AsosColors.Brand100, AsosShapes.R14)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(AsosColors.Navy, AsosShapes.R11),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = article.number.toString(), style = AsosTextStyles.SerifRoman.copy(fontSize = 16.sp), color = AsosColors.Surface)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.community_article_chip, article.number),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Navy,
            )
            val title = UzbekFormatters.display(article.title)
            if (title.isNotBlank() && !title.endsWith("-modda")) {
                Text(text = title, style = AsosTextStyles.Meta, color = AsosColors.Text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(AsosIcons.ChevronRight, contentDescription = null, tint = AsosColors.Text2, modifier = Modifier.size(18.dp))
    }
}

/** #F7FAFF from the design. */
private val CardBackground = Color(0xFFF7FAFF)
