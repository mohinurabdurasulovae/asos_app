/*
 * HelpShortcutsSection.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * "Yordam kerakmi?": Huquqiy yordam (lawyers online) and Lug‘at (term of the day) cards, then
 * the navy "Asos AI yordamchi" row.
 */
package uz.asos.feature.home.components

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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.feature.home.HelpUi
import uz.asos.feature.home.R
import uz.asos.feature.home.ui.HomeTones
import uz.asos.feature.home.ui.TileTone

@Composable
internal fun HelpShortcutsSection(
    help: HelpUi,
    onLegalHelpClick: () -> Unit,
    onDictionaryClick: (termSlug: String) -> Unit,
    onAiClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = stringResource(R.string.home_help_title),
            style = AsosTextStyles.SectionTitle,
            color = AsosColors.Navy,
            modifier = Modifier.semantics { heading() },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShortcutCard(
                icon = AsosIcons.Scales,
                tone = HomeTones.Brand,
                title = stringResource(R.string.home_help_legal),
                body = stringResource(R.string.home_help_legal_body),
                footer = {
                    if (help.lawyersOnline > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(8.dp).background(AsosColors.Success, AsosShapes.Circle))
                            Text(
                                text = stringResource(R.string.home_help_lawyers_online, help.lawyersOnline),
                                style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Bold),
                                color = AsosColors.SuccessOnLight,
                            )
                        }
                    }
                },
                onClick = onLegalHelpClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            ShortcutCard(
                icon = AsosIcons.BookOpen,
                tone = HomeTones.Purple,
                title = stringResource(R.string.home_help_dictionary),
                body = stringResource(R.string.home_help_dictionary_body),
                footer = {
                    if (help.termOfDay != null) {
                        Text(
                            text = stringResource(R.string.home_help_term_of_day, help.termOfDay),
                            style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Bold),
                            color = AsosColors.Purple,
                        )
                    }
                },
                onClick = { onDictionaryClick(help.termSlug) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
        AiRow(onClick = onAiClick)
    }
}

@Composable
private fun ShortcutCard(
    icon: ImageVector,
    tone: TileTone,
    title: String,
    body: String,
    footer: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .softShadow(AsosShapes.R22)
            .clip(AsosShapes.R22)
            .background(AsosColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(tone.container, IconTileShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tone.content, modifier = Modifier.size(21.dp))
        }
        Text(
            text = title,
            style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = AsosColors.Navy,
        )
        Text(
            text = body,
            style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp, lineHeight = 17.5.sp),
            color = AsosColors.Text2,
        )
        footer()
    }
}

@Composable
private fun AiRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AsosShapes.R20)
            .background(AsosColors.Navy)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(AsosColors.Brand500, AsosShapes.R12),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AsosIcons.Sparkles, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.home_help_ai),
                style = AsosTextStyles.CardTitle.copy(fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold),
                color = AsosColors.Surface,
            )
            Text(
                text = stringResource(R.string.home_help_ai_body),
                style = AsosTextStyles.Meta.copy(fontSize = 12.5.sp),
                color = AsosColors.TextOnNavy,
            )
        }
        Icon(AsosIcons.ChevronRight, contentDescription = null, tint = AsosColors.Surface, modifier = Modifier.size(20.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC)
@Composable
private fun HelpShortcutsSectionPreview() {
    AsosTheme {
        HelpShortcutsSection(
            help = HelpUi(lawyersOnline = 3, termOfDay = "Daxlsizlik", termSlug = "daxlsizlik"),
            onLegalHelpClick = {},
            onDictionaryClick = {},
            onAiClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
