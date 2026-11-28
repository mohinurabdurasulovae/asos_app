/*
 * CommunityVisuals.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Colours and icons for communities, and the small avatar used in posts and comments.
 */
package uz.asos.feature.community.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles

internal data class CommunityTone(
    /** Icon / text colour. */
    val content: Color,
    val container: Color,
    /** Small dot before the community name in the feed. */
    val dot: Color,
)

internal object CommunityTones {
    val Brand = CommunityTone(AsosColors.Brand600, AsosColors.Brand50, AsosColors.Brand500)
    val Teal = CommunityTone(AsosColors.TealIcon, AsosColors.TealBg, AsosColors.TealIcon)
    val Orange = CommunityTone(AsosColors.Orange, AsosColors.OrangeBg, AsosColors.Warning)
    val Pink = CommunityTone(AsosColors.RoseIcon, AsosColors.RoseBg, AsosColors.RoseIcon)
    val Purple = CommunityTone(AsosColors.Purple, AsosColors.PurpleBg, AsosColors.Purple)
    val Navy = CommunityTone(AsosColors.Navy, AsosColors.SlateBg, AsosColors.Navy)

    private val cycle = listOf(Teal, Brand, Orange, Pink, Purple, Navy)

    fun of(tone: String?, key: String): CommunityTone = when (tone?.lowercase()) {
        "brand", "blue" -> Brand
        "teal", "green" -> Teal
        "orange", "amber", "warning" -> Orange
        "pink", "rose" -> Pink
        "purple", "violet" -> Purple
        "navy", "slate" -> Navy
        else -> cycle[(key.hashCode() and Int.MAX_VALUE) % cycle.size]
    }
}

internal fun communityIcon(slug: String?, title: String? = null): ImageVector {
    val key = "${slug.orEmpty()} ${title.orEmpty()}".lowercase()
    return when {
        "uy" in key || "ijara" in key -> AsosIcons.Home
        "talim" in key || "ta’lim" in key || "ta'lim" in key || "maktab" in key -> AsosIcons.GraduationCap
        "mehnat" in key || "ish" in key -> AsosIcons.Briefcase
        "oila" in key || "bola" in key -> AsosIcons.Family
        "sud" in key || "huquq" in key -> AsosIcons.Scales
        "soliq" in key || "pul" in key -> AsosIcons.Ballot
        else -> AsosIcons.People
    }
}

/** Tone for a person's avatar, stable per name. */
internal fun avatarTone(name: String): CommunityTone {
    val tones = listOf(CommunityTones.Pink, CommunityTones.Teal, CommunityTones.Brand, CommunityTones.Purple, CommunityTones.Orange)
    return tones[(name.hashCode() and Int.MAX_VALUE) % tones.size]
}

/**
 * Round avatar: grey person icon for anonymous people, navy initials for lawyers, coloured
 * initials for everyone else.
 */
@Composable
internal fun PersonAvatar(
    name: String,
    initials: String,
    isAnonymous: Boolean,
    isLawyer: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val tone = avatarTone(name)
    val (container, content) = when {
        isAnonymous -> AsosColors.SlateBg to AsosColors.Text3
        isLawyer -> AsosColors.Navy to AsosColors.Surface
        else -> tone.container to tone.content
    }
    Box(
        modifier = modifier
            .size(size)
            .background(container, AsosShapes.Circle),
        contentAlignment = Alignment.Center,
    ) {
        if (isAnonymous || initials.isBlank()) {
            Icon(AsosIcons.Person, contentDescription = null, tint = content, modifier = Modifier.size(size * 0.5f))
        } else {
            Text(
                text = initials.take(2),
                style = AsosTextStyles.Chip.copy(fontSize = (size.value * 0.37f).sp, fontWeight = FontWeight.ExtraBold),
                color = content,
            )
        }
    }
}
