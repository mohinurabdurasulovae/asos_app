/*
 * StatsRow.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * Translucent box in the navy header: "1 240 ball · 18 test · 7 kazus" with dividers.
 */
package uz.asos.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.feature.profile.R

@Composable
internal fun StatsRow(
    points: String,
    quizzes: String,
    cases: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Color.White.copy(alpha = 0.07f), AsosShapes.R20)
            .border(1.dp, Color.White.copy(alpha = 0.12f), AsosShapes.R20)
            .padding(horizontal = 6.dp, vertical = 14.dp),
    ) {
        Stat(points, stringResource(R.string.profile_stat_points), Modifier.weight(1f))
        Divider()
        Stat(quizzes, stringResource(R.string.profile_stat_quizzes), Modifier.weight(1f))
        Divider()
        Stat(cases, stringResource(R.string.profile_stat_cases), Modifier.weight(1f))
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$value $label" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = AsosTextStyles.SerifNumber.copy(fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
            color = AsosColors.Surface,
        )
        Text(
            text = label,
            style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.SemiBold),
            color = AsosColors.TextOnNavy,
        )
    }
}

@Composable
private fun Divider() {
    Spacer(
        Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(Color.White.copy(alpha = 0.12f)),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF172B4D)
@Composable
private fun StatsRowPreview() {
    AsosTheme { StatsRow("1 240", "18", "7", Modifier.padding(20.dp)) }
}
