/*
 * CommunityHighlightsSection.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * "Hamjamiyatda" + "Barchasi": post cards with community · author · time, title, votes,
 * comments and "Advokat javob berdi" / "Muhokamada".
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.component.SectionHeader
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.PostBadge
import uz.asos.feature.home.PostUi
import uz.asos.feature.home.R
import uz.asos.feature.home.ui.HomeTones

@Composable
internal fun CommunityHighlightsSection(
    posts: List<PostUi>,
    onPostClick: (Int) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_community),
            actionLabel = stringResource(R.string.home_all),
            onAction = onSeeAll,
        )
        posts.forEach { post -> PostCard(post = post, onClick = { onPostClick(post.id) }) }
    }
}

@Composable
private fun PostCard(post: PostUi, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(AsosShapes.R22)
            .clip(AsosShapes.R22)
            .background(AsosColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val communityColor = HomeTones.of(post.communityTone, post.communityTitle.orEmpty()).content
        Text(
            text = buildAnnotatedString {
                if (post.communityTitle != null) {
                    withStyle(SpanStyle(color = communityColor, fontWeight = FontWeight.ExtraBold)) { append(post.communityTitle) }
                    append(" · ")
                }
                append(post.meta)
            },
            style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.SemiBold),
            color = AsosColors.Text2,
        )
        Text(
            text = post.title,
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.5.sp, lineHeight = 20.9.sp, fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Navy,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Counter(
                icon = AsosIcons.Upvote,
                value = post.upvotes,
                description = stringResource(R.string.home_post_upvotes, post.upvotes),
            )
            Counter(
                icon = AsosIcons.Comment,
                value = post.comments,
                description = stringResource(R.string.home_post_comments, post.comments),
            )
            Spacer(Modifier.weight(1f))
            when (post.badge) {
                PostBadge.LAWYER_ANSWERED -> Row(
                    modifier = Modifier
                        .background(AsosColors.Brand50, AsosShapes.Pill)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(AsosIcons.Verified, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(14.dp))
                    Text(
                        text = stringResource(R.string.home_post_lawyer_answered),
                        style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.Bold),
                        color = AsosColors.Brand600,
                    )
                }
                PostBadge.IN_DISCUSSION -> Text(
                    text = stringResource(R.string.home_post_in_discussion),
                    style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.Bold),
                    color = AsosColors.WarningOnLight,
                    modifier = Modifier
                        .background(AsosColors.WarningBg, AsosShapes.Pill)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun Counter(icon: ImageVector, value: Int, description: String) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = AsosColors.Text2, modifier = Modifier.size(16.dp))
        Text(
            text = value.toString(),
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
            color = AsosColors.Text2,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun CommunityHighlightsSectionPreview() {
    AsosTheme {
        CommunityHighlightsSection(
            posts = listOf(
                PostUi(1, "Uy-joy", "teal", "Anonim · 2 soat oldin", "Uy egasi ruxsatsiz kvartiraga kirib turibdi. Bu qonuniymi?", 128, 34, PostBadge.LAWYER_ANSWERED),
                PostUi(2, "Ta’lim", "brand", "Jasur T. · 5 soat oldin", "Kontrakt to‘lovi kechiksa, talabani darsga kiritmaslik mumkinmi?", 76, 19, PostBadge.IN_DISCUSSION),
            ),
            onPostClick = {},
            onSeeAll = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
