/*
 * AskQuestionButton.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Two ways into "Savol berish":
 *  - [AskComposerPrompt]: the grey "Savol yoki vaziyatingizni yozing…" row with an "Anonim" chip;
 *  - [AskQuestionButton]: the blue floating button (56 dp tall, 18 dp corners).
 */
package uz.asos.feature.community.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.feature.community.R

@Composable
internal fun AskComposerPrompt(
    initials: String?,
    onClick: () -> Unit,
    onAnonymousClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AsosShapes.R18)
            .background(AsosColors.Background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(AsosColors.Brand100, AsosShapes.Circle),
            contentAlignment = Alignment.Center,
        ) {
            if (initials.isNullOrBlank()) {
                Icon(AsosIcons.Person, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(18.dp))
            } else {
                Text(text = initials, style = AsosTextStyles.Tag.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), color = AsosColors.Brand600)
            }
        }
        Text(
            text = stringResource(R.string.community_compose_placeholder),
            style = AsosTextStyles.BodySmall.copy(fontSize = 14.5.sp),
            color = AsosColors.Text2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            modifier = Modifier
                .clip(AsosShapes.Pill)
                .background(AsosColors.Surface)
                .border(1.dp, AsosColors.Border, AsosShapes.Pill)
                .clickable(role = Role.Button, onClick = onAnonymousClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(AsosIcons.EyeOff, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(14.dp))
            Text(text = stringResource(R.string.community_anonymous), style = AsosTextStyles.Tag, color = AsosColors.Text3)
        }
    }
}

@Composable
internal fun AskQuestionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(56.dp)
            .shadow(elevation = 10.dp, shape = AsosShapes.R18, ambientColor = AsosColors.Brand600, spotColor = AsosColors.Brand600)
            .clip(AsosShapes.R18)
            .background(AsosColors.Brand600)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 18.dp, end = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(AsosIcons.Edit, contentDescription = null, tint = AsosColors.Surface, modifier = Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.community_ask),
            style = AsosTextStyles.Button,
            color = AsosColors.Surface,
        )
    }
}
