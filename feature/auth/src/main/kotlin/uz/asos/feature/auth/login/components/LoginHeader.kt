/*
 * LoginHeader.kt
 * Module: :feature:auth   ·   Work package: WP-11
 *
 * Navy hero of the Kirish screen: logo, serif headline ("… hayotda qo‘llang."), the
 * O‘qing · Tushuning · Qo‘llang steps and the edition line. Pillars drawing in the background.
 */
package uz.asos.feature.auth.login.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.feature.auth.R

private val HeroShape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LoginHeader(modifier: Modifier = Modifier) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(AsosColors.Navy),
    ) {
        Icon(
            imageVector = AsosIcons.LogoPillars,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = 70.dp)
                .size(300.dp)
                .alpha(0.07f),
        )
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = topInset + 16.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = AsosIcons.LogoMark,
                    contentDescription = stringResource(R.string.auth_logo),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = stringResource(R.string.auth_brand),
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.02).em),
                    color = AsosColors.Surface,
                )
            }

            val title = stringResource(R.string.auth_hero_title)
            val accent = stringResource(R.string.auth_hero_title_accent)
            Text(
                text = buildAnnotatedString {
                    append(title)
                    append(" ")
                    withStyle(SpanStyle(color = AsosColors.BrandOnNavy)) { append(accent) }
                },
                style = AsosTextStyles.SerifQuote.copy(
                    fontSize = 34.sp,
                    lineHeight = 39.4.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.01).em,
                ),
                color = AsosColors.Surface,
                modifier = Modifier.semantics { heading() },
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepChip(number = 1, label = stringResource(R.string.auth_step_read))
                StepChip(number = 2, label = stringResource(R.string.auth_step_understand))
                StepChip(number = 3, label = stringResource(R.string.auth_step_apply))
            }

            Text(
                text = stringResource(R.string.auth_hero_meta),
                style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Medium, lineHeight = 19.5.sp),
                color = AsosColors.TextOnNavy,
            )
        }
    }
}

@Composable
private fun StepChip(number: Int, label: String) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.08f), AsosShapes.Pill)
            .border(1.dp, Color.White.copy(alpha = 0.14f), AsosShapes.Pill)
            .padding(start = 7.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(AsosColors.Brand500, AsosShapes.Circle),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = AsosTextStyles.Overline.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = AsosColors.Surface,
            )
        }
        Text(
            text = label,
            style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold),
            color = AsosColors.Surface,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginHeaderPreview() {
    AsosTheme { LoginHeader() }
}
