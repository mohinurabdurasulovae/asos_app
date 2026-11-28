/*
 * TopicsSection.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * "Mavzular" + "Barchasi", then a 3-column grid of topic tiles (icon, title, "11 modda").
 */
package uz.asos.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.component.SectionHeader
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.R
import uz.asos.feature.home.TopicTileUi
import uz.asos.feature.home.ui.HomeTones
import uz.asos.feature.home.ui.topicIcon

internal val IconTileShape = RoundedCornerShape(13.dp)

@Composable
internal fun TopicsSection(
    topics: List<TopicTileUi>,
    onTopicClick: (String) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_topics),
            actionLabel = stringResource(R.string.home_all),
            onAction = onSeeAll,
        )
        topics.chunked(COLUMNS).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { topic ->
                    TopicTile(
                        topic = topic,
                        onClick = { onTopicClick(topic.slug) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val COLUMNS = 3

@Composable
private fun TopicTile(
    topic: TopicTileUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tone = HomeTones.of(topic.tone, topic.slug)
    Column(
        modifier = modifier
            .softShadow(AsosShapes.R20)
            .clip(AsosShapes.R20)
            .background(AsosColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(tone.container, IconTileShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(topicIcon(topic.iconHint), contentDescription = null, tint = tone.content, modifier = Modifier.size(21.dp))
        }
        Text(
            text = topic.title,
            style = AsosTextStyles.RowTitle.copy(fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
            color = AsosColors.Navy,
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            text = topic.countLabel,
            style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Medium),
            color = AsosColors.Text2,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun TopicsSectionPreview() {
    AsosTheme {
        TopicsSection(
            topics = listOf(
                TopicTileUi("shaxsiy", "Shaxsiy huquqlar", "11 modda", "shield", "brand"),
                TopicTileUi("siyosiy", "Siyosiy huquqlar", "5 modda", "ballot", "purple"),
                TopicTileUi("ijtimoiy", "Ijtimoiy huquqlar", "13 modda", "briefcase", "teal"),
                TopicTileUi("burchlar", "Burchlar", "6 modda", "clipboard", "orange"),
                TopicTileUi("oila", "Oila va yoshlar", "5 modda", "family", "pink"),
                TopicTileUi("sud", "Sud hokimiyati", "11 modda", "scales", "navy"),
            ),
            onTopicClick = {},
            onSeeAll = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
