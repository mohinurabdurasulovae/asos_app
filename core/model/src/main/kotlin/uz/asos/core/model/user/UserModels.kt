package uz.asos.core.model.user

import uz.asos.core.model.learning.Achievement

/** Kinds accepted by /v1/me/bookmarks. [apiValue] is the value the API expects. */
enum class BookmarkType(val apiValue: String) {
    ARTICLE("article"),
    TERM("term"),
    POST("post"),
    CASE("case"),
    ;

    companion object {
        fun fromApi(value: String?): BookmarkType? = entries.firstOrNull { it.apiValue == value }
    }
}

/** Reader text size. [apiValue] matches PATCH /v1/me `textSize`. */
enum class ReaderTextSize(val apiValue: String) {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
    XLARGE("xlarge");

    companion object {
        fun fromApi(value: String?): ReaderTextSize =
            entries.firstOrNull { it.apiValue == value } ?: MEDIUM
    }
}

// ---------------------------------------------------------------------- WP-11: profile

/** The signed-in user (OpenAPI schema Me). */
data class AsosUser(
    val id: Int,
    val name: String,
    val username: String?,
    /** "AK" */
    val initials: String,
    val city: String?,
    val points: Int,
    val level: UserLevel?,
    val streakDays: Int,
    val dailyGoal: Int,
    val notifyDaily: Boolean,
)

data class UserLevel(
    val number: Int,
    /** "Bilimdon" */
    val title: String,
    val minPoints: Int,
    /** Points needed for the next level; null at the top level. */
    val nextAt: Int?,
)

/** GET /v1/me/profile: the whole Profil screen. */
data class ProfileOverview(
    val user: AsosUser,
    val stats: ProfileStats,
    val week: WeekActivity,
    val achievementsEarned: Int,
    val achievementsTotal: Int,
    val achievements: List<Achievement>,
    val bookmarkCounts: Map<BookmarkType, Int>,
)

data class ProfileStats(
    val points: Int,
    val quizzesDone: Int,
    val casesSolved: Int,
    val articlesRead: Int,
    val percent: Int,
    val streakDays: Int,
)

data class WeekActivity(
    val days: List<WeekDay>,
    val totalMinutes: Int,
    val activeDays: Int,
)

data class WeekDay(
    /** "Du" */
    val label: String,
    val minutes: Int,
    val lessons: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
)

/** One row of GET /v1/me/bookmarks. Fields depend on the kind. */
data class SavedItem(
    val type: BookmarkType,
    /** Internal id (used to remove the bookmark). */
    val id: Int,
    /** Article / case number. */
    val number: Int?,
    val slug: String?,
    val title: String,
    val subtitle: String?,
)

data class SavedPage(
    val items: List<SavedItem>,
    val counts: Map<BookmarkType, Int>,
    val hasMore: Boolean,
)
