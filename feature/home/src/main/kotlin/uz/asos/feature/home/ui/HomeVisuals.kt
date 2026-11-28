/*
 * HomeVisuals.kt
 * Module: :feature:home   ·   Work package: WP-11
 *
 * Icon and colour choices for Bosh sahifa tiles. The API's icon names are not a fixed list, so
 * icons are picked from the icon name, slug or title.
 */
package uz.asos.feature.home.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors

internal data class TileTone(val content: Color, val container: Color)

internal object HomeTones {
    val Brand = TileTone(AsosColors.Brand600, AsosColors.Brand50)
    val Purple = TileTone(AsosColors.Purple, AsosColors.PurpleBg)
    val Teal = TileTone(AsosColors.TealIcon, AsosColors.TealBg)
    val Orange = TileTone(AsosColors.Orange, AsosColors.OrangeBg)
    val Pink = TileTone(AsosColors.RoseIcon, AsosColors.RoseBg)
    val Navy = TileTone(AsosColors.Navy, AsosColors.SlateBg)

    private val cycle = listOf(Brand, Purple, Teal, Orange, Pink, Navy)

    fun of(tone: String?, fallbackKey: String): TileTone = when (tone?.lowercase()) {
        "brand", "blue" -> Brand
        "purple", "violet" -> Purple
        "teal", "green" -> Teal
        "orange", "amber", "warning" -> Orange
        "pink", "rose" -> Pink
        "navy", "slate" -> Navy
        else -> cycle[(fallbackKey.hashCode() and Int.MAX_VALUE) % cycle.size]
    }
}

internal fun topicIcon(hint: String): ImageVector {
    val key = hint.lowercase()
    return when {
        "shield" in key || "shaxs" in key || "erkin" in key -> AsosIcons.ShieldCheck
        "ballot" in key || "siyos" in key || "saylov" in key -> AsosIcons.Ballot
        "briefcase" in key || "ijtimoiy" in key || "mehnat" in key || "iqtisod" in key -> AsosIcons.Briefcase
        "clipboard" in key || "burch" in key -> AsosIcons.ClipboardCheck
        "family" in key || "oila" in key || "yosh" in key || "bola" in key -> AsosIcons.Family
        "scales" in key || "sud" in key || "adolat" in key -> AsosIcons.Scales
        "government" in key || "davlat" in key || "hokimiyat" in key -> AsosIcons.Government
        "graduation" in key || "talim" in key || "ta’lim" in key -> AsosIcons.GraduationCap
        "globe" in key || "xalqaro" in key -> AsosIcons.Globe
        "people" in key || "jamiyat" in key -> AsosIcons.People
        else -> AsosIcons.Book
    }
}
