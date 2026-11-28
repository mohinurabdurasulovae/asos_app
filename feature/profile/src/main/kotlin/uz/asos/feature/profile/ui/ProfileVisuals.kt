/*
 * ProfileVisuals.kt
 * Module: :feature:profile   ·   Work package: WP-11
 *
 * Icons and colours for achievements and saved-item kinds.
 */
package uz.asos.feature.profile.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.model.user.BookmarkType

internal data class ProfileTone(val content: Color, val container: Color)

internal object ProfileTones {
    val Brand = ProfileTone(AsosColors.Brand600, AsosColors.Brand50)
    val Streak = ProfileTone(AsosColors.StreakFlame, AsosColors.OrangeBg)
    val Teal = ProfileTone(AsosColors.TealIcon, AsosColors.TealBg)
    val Purple = ProfileTone(AsosColors.Purple, AsosColors.PurpleBg)
    val Pink = ProfileTone(AsosColors.RoseIcon, AsosColors.RoseBg)
    val Navy = ProfileTone(AsosColors.Navy, AsosColors.SlateBg)
    val Locked = ProfileTone(AsosColors.Text2, AsosColors.SlateBg)
}

internal fun achievementTone(tone: String?, hint: String): ProfileTone {
    val key = hint.lowercase()
    return when (tone?.lowercase()) {
        "brand", "blue" -> ProfileTones.Brand
        "orange", "amber" -> ProfileTones.Streak
        "teal", "green" -> ProfileTones.Teal
        "purple" -> ProfileTones.Purple
        "pink", "rose" -> ProfileTones.Pink
        "navy" -> ProfileTones.Navy
        else -> when {
            "streak" in key || "flame" in key -> ProfileTones.Streak
            "quizzes" in key || "trophy" in key -> ProfileTones.Teal
            "cases" in key || "scales" in key -> ProfileTones.Purple
            else -> ProfileTones.Brand
        }
    }
}

internal fun achievementIcon(hint: String): ImageVector {
    val key = hint.lowercase()
    return when {
        "flame" in key || "streak" in key || "seriya" in key -> FlameFilled
        "trophy" in key || "quizzes" in key || "bilimdon" in key -> AsosIcons.Trophy
        "scales" in key || "case" in key || "kazus" in key -> AsosIcons.Scales
        "star" in key || "points" in key -> AsosIcons.Star
        "comment" in key || "posts" in key -> AsosIcons.Comment
        else -> AsosIcons.Book
    }
}

/** Saqlanganlar row icon tile per kind. */
internal fun savedTone(type: BookmarkType): ProfileTone = when (type) {
    BookmarkType.ARTICLE -> ProfileTone(AsosColors.Surface, AsosColors.Navy)
    BookmarkType.POST -> ProfileTones.Brand
    BookmarkType.TERM -> ProfileTones.Purple
    BookmarkType.CASE -> ProfileTones.Teal
}

/** null for articles: they show a serif "§" instead of an icon. */
internal fun savedIcon(type: BookmarkType): ImageVector? = when (type) {
    BookmarkType.ARTICLE -> null
    BookmarkType.POST -> AsosIcons.Comment
    BookmarkType.TERM -> AsosIcons.BookOpen
    BookmarkType.CASE -> AsosIcons.Scales
}

internal val FlameFilled: ImageVector by lazy {
    ImageVector.Builder(
        name = "ProfileFlameFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes("M12 3c1 3.5 5 5.5 5 10a5 5 0 0 1-10 0c0-2 1-3.5 2-4.5 0 2 1 3 2 3 0-3-1-5.5 1-8.5z"),
        fill = SolidColor(Color.Black),
    ).build()
}
