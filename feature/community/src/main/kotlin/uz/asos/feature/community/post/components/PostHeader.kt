/*
 * PostHeader.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Muhokama top bar (back, community circle, name + member count, "Qo‘shilish") and the post itself
 * (author row, title, body, tag and article chips).
 */
package uz.asos.feature.community.post.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.CommunityRef
import uz.asos.core.model.community.PostDetail
import uz.asos.feature.community.R
import uz.asos.feature.community.ui.CommunityTones
import uz.asos.feature.community.ui.PersonAvatar
import uz.asos.feature.community.ui.communityIcon
import uz.asos.feature.community.ui.compactCountUz
import uz.asos.feature.community.ui.timeAgoUz

@Composable
internal fun PostDetailTopBar(
    communityRef: CommunityRef?,
    community: Community?,
    isJoining: Boolean,
    onBack: () -> Unit,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().background(AsosColors.Surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val backLabel = stringResource(R.string.community_back)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(AsosShapes.R14)
                    .border(1.dp, AsosColors.Border, AsosShapes.R14)
                    .clickable(role = Role.Button, onClickLabel = backLabel, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AsosIcons.ChevronLeft, contentDescription = backLabel, tint = AsosColors.Navy, modifier = Modifier.size(20.dp))
            }

            val slug = community?.slug ?: communityRef?.slug
            val title = community?.title ?: communityRef?.title
            if (title != null) {
                val tone = CommunityTones.of(community?.tone ?: communityRef?.tone, slug.orEmpty())
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(tone.container, AsosShapes.Circle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(communityIcon(slug, title), contentDescription = null, tint = tone.content, modifier = Modifier.size(17.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = UzbekFormatters.display(title),
                        style = AsosTextStyles.RowTitle,
                        color = AsosColors.Navy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    community?.let {
                        Text(
                            text = stringResource(R.string.community_members, compactCountUz(it.memberCount)),
                            style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.Medium),
                            color = AsosColors.Text2,
                        )
                    }
                }
                community?.let {
                    JoinPill(isMember = it.isMember, enabled = !isJoining, onClick = onJoinClick)
                }
            } else {
                Box(Modifier.weight(1f))
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AsosColors.Divider),
        )
    }
}

@Composable
private fun JoinPill(isMember: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(AsosShapes.Pill)
            .background(if (isMember) AsosColors.Brand50 else AsosColors.Surface)
            .border(1.5.dp, if (isMember) AsosColors.Brand100 else AsosColors.Border, AsosShapes.Pill)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (isMember) Icon(AsosIcons.Check, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(14.dp))
        Text(
            text = stringResource(if (isMember) R.string.community_joined else R.string.community_join),
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isMember) AsosColors.Brand600 else AsosColors.Navy,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PostBody(
    post: PostDetail,
    nowMillis: Long,
    onArticleClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = post.summary
    val author = summary.author
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PersonAvatar(
                name = author.name,
                initials = author.initials,
                isAnonymous = author.isAnonymous,
                isLawyer = author.isLawyer,
                size = 36.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = if (author.isAnonymous) {
                            stringResource(R.string.community_anonymous_user)
                        } else {
                            UzbekFormatters.display(author.name)
                        },
                        style = AsosTextStyles.BodySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = AsosColors.Navy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (author.isVerified) VerifiedBadge(size = 15.dp)
                }
                timeAgoUz(summary.createdAt, nowMillis, withAgo = true)?.let {
                    Text(text = it, style = AsosTextStyles.Meta, color = AsosColors.Text2)
                }
            }
        }

        Text(
            text = UzbekFormatters.display(summary.title),
            style = AsosTextStyles.SectionTitle.copy(fontSize = 21.sp, lineHeight = 27.sp),
            color = AsosColors.Navy,
            modifier = Modifier.semantics { heading() },
        )
        if (post.body.isNotBlank()) {
            Text(
                text = UzbekFormatters.display(post.body),
                style = AsosTextStyles.Body.copy(fontSize = 15.5.sp, lineHeight = 25.sp, fontWeight = FontWeight.Normal),
                color = BodyText,
            )
        }

        val article = summary.article
        if (summary.tags.isNotEmpty() || article != null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                article?.let {
                    val label = stringResource(R.string.community_article_chip, it.number)
                    Text(
                        text = label,
                        style = AsosTextStyles.SerifRoman.copy(fontSize = 13.sp),
                        color = AsosColors.Surface,
                        modifier = Modifier
                            .clip(AsosShapes.Pill)
                            .background(AsosColors.Navy)
                            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.community_open_article, it.number)) {
                                onArticleClick(it.number)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                summary.tags.forEach { tag ->
                    Text(
                        text = "#" + UzbekFormatters.display(tag),
                        style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Bold),
                        color = AsosColors.Text3,
                        modifier = Modifier
                            .clip(AsosShapes.Pill)
                            .background(AsosColors.SurfaceMuted)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

/** #2A3B58 from the design: post body text. */
internal val BodyText = Color(0xFF2A3B58)
