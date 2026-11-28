/*
 * UserMappers.kt
 * Module: :core:data   ·   Work package: WP-11
 *
 * DTO → core:model mappers for /v1/me, /v1/me/profile and /v1/me/bookmarks.
 */
package uz.asos.core.data.mapper

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import uz.asos.core.model.user.AsosUser
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ProfileOverview
import uz.asos.core.model.user.ProfileStats
import uz.asos.core.model.user.SavedItem
import uz.asos.core.model.user.SavedPage
import uz.asos.core.model.user.UserLevel
import uz.asos.core.model.user.WeekActivity
import uz.asos.core.model.user.WeekDay
import uz.asos.core.network.dto.BookmarkListResponseDto
import uz.asos.core.network.dto.MeDto
import uz.asos.core.network.dto.ProfileResponseDto

internal fun MeDto.asModel() = AsosUser(
    id = id,
    name = name,
    username = username?.takeIf { it.isNotBlank() },
    initials = initials.ifBlank { initialsOf(name) },
    city = city?.takeIf { it.isNotBlank() },
    points = points,
    level = level?.let { UserLevel(number = it.number, title = it.title, minPoints = it.minPoints, nextAt = it.nextAt) },
    streakDays = streakDays,
    dailyGoal = dailyGoal,
    notifyDaily = notifyDaily,
)

/** "Aziza Karimova" → "AK". */
internal fun initialsOf(name: String): String =
    name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

internal fun ProfileResponseDto.asModel() = ProfileOverview(
    user = user.asModel(),
    stats = ProfileStats(
        points = stats.points,
        quizzesDone = stats.quizzesDone,
        casesSolved = stats.casesSolved,
        articlesRead = stats.articlesRead,
        percent = stats.percent,
        streakDays = stats.streakDays,
    ),
    week = WeekActivity(
        days = week.days.map {
            WeekDay(label = it.label, minutes = it.minutes, lessons = it.lessons, isToday = it.isToday, isFuture = it.isFuture)
        },
        totalMinutes = week.totalMinutes,
        activeDays = week.activeDays,
    ),
    achievementsEarned = achievements.earned,
    achievementsTotal = achievements.total,
    achievements = achievements.items.map { it.asModel() },
    bookmarkCounts = bookmarks.toBookmarkCounts(),
)

internal fun Map<String, Int>.toBookmarkCounts(): Map<BookmarkType, Int> =
    mapNotNull { (kind, count) -> BookmarkType.fromApi(kind)?.let { it to count } }.toMap()

internal fun BookmarkListResponseDto.asSavedPage(type: BookmarkType) = SavedPage(
    items = items.mapNotNull { it.asSavedItem(type) },
    counts = counts.toBookmarkCounts(),
    hasMore = meta.hasMore,
)

/**
 * Saved items are plain objects whose fields depend on the kind (ArticleBrief, TermBrief,
 * PostBrief, CaseBrief). Some servers wrap them as { "article": { … } } — both work.
 */
internal fun JsonObject.asSavedItem(type: BookmarkType): SavedItem? {
    val item = (this[type.apiValue] as? JsonObject) ?: (this["target"] as? JsonObject) ?: this
    val id = item.int("id") ?: this.int("targetId") ?: return null
    val number = item.int("number")?.takeIf { it > 0 }
    val titleAuto = item.bool("titleAuto") == true
    val title = when {
        type == BookmarkType.ARTICLE && (titleAuto || item.string("title").isNullOrBlank()) && number != null -> "$number-modda"
        else -> item.string("title") ?: item.string("term") ?: return null
    }
    val subtitle = item.string("excerpt") ?: item.string("shortDef") ?: item.string("teaser")
    return SavedItem(
        type = type,
        id = id,
        number = number,
        slug = item.string("slug"),
        title = title,
        subtitle = subtitle?.takeIf { it.isNotBlank() && it != title },
    )
}

private fun JsonObject.primitive(key: String): JsonPrimitive? = this[key] as? JsonPrimitive

private fun JsonObject.string(key: String): String? =
    primitive(key)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }

private fun JsonObject.int(key: String): Int? =
    primitive(key)?.let { it.intOrNull ?: it.content.toIntOrNull() }

private fun JsonObject.bool(key: String): Boolean? = primitive(key)?.content?.toBooleanStrictOrNull()
