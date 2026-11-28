package uz.asos.core.network.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * POST /v1/me/bookmarks. Send [kind] plus one of: [targetId], [articleNumber], [termSlug],
 * [caseNumber]. Null fields are left out of the JSON.
 */
@Serializable
data class BookmarkRequestDto(
    /** article | term | post | case */
    val kind: String,
    val targetId: Int? = null,
    val articleNumber: Int? = null,
    val termSlug: String? = null,
    val caseNumber: Int? = null,
)

@Serializable
data class BookmarkResponseDto(
    val ok: Boolean = true,
    val saved: Boolean = false,
    val kind: String? = null,
    val targetId: Int? = null,
)

// ---------------------------------------------------------------------- WP-11: profile

/** OpenAPI schema Me (UserPublic + private fields). */
@Serializable
data class MeDto(
    val id: Int = 0,
    val name: String = "",
    val username: String? = null,
    val initials: String = "",
    val avatarUrl: String? = null,
    val city: String? = null,
    val role: String? = null,
    val points: Int = 0,
    val level: UserLevelDto? = null,
    val streakDays: Int = 0,
    val phone: String? = null,
    val email: String? = null,
    val dailyGoal: Int = 3,
    val locale: String? = null,
    val textSize: String? = null,
    val notifyDaily: Boolean = false,
    val createdAt: String? = null,
)

@Serializable
data class UserLevelDto(
    val number: Int = 1,
    val title: String = "",
    val minPoints: Int = 0,
    val nextAt: Int? = null,
)

/** GET / PATCH /v1/me. */
@Serializable
data class MeResponseDto(
    val ok: Boolean = true,
    val user: MeDto = MeDto(),
)

/** Body of PATCH /v1/me: only the fields that are not null are sent. */
@Serializable
data class UpdateMeRequestDto(
    val name: String? = null,
    val city: String? = null,
    val dailyGoal: Int? = null,
    val textSize: String? = null,
    val notifyDaily: Boolean? = null,
)

/** GET /v1/me/profile. */
@Serializable
data class ProfileResponseDto(
    val ok: Boolean = true,
    val user: MeDto = MeDto(),
    val stats: ProfileStatsDto = ProfileStatsDto(),
    val week: WeekActivityDto = WeekActivityDto(),
    val dailyGoal: DailyGoalDto? = null,
    val achievements: ProfileAchievementsDto = ProfileAchievementsDto(),
    /** Saved items per kind: article, term, post, case. */
    val bookmarks: Map<String, Int> = emptyMap(),
)

@Serializable
data class ProfileStatsDto(
    val points: Int = 0,
    val quizzesDone: Int = 0,
    val casesSolved: Int = 0,
    val articlesRead: Int = 0,
    val percent: Int = 0,
    val streakDays: Int = 0,
)

@Serializable
data class WeekActivityDto(
    val days: List<WeekDayDto> = emptyList(),
    val totalMinutes: Int = 0,
    val activeDays: Int = 0,
)

@Serializable
data class WeekDayDto(
    val label: String = "",
    val date: String? = null,
    val minutes: Int = 0,
    val lessons: Int = 0,
    val isToday: Boolean = false,
    val isFuture: Boolean = false,
)

@Serializable
data class ProfileAchievementsDto(
    val earned: Int = 0,
    val total: Int = 0,
    val items: List<AchievementDto> = emptyList(),
)

/** GET /v1/me/bookmarks?kind=… — items have a different shape per kind. */
@Serializable
data class BookmarkListResponseDto(
    val ok: Boolean = true,
    val kind: String? = null,
    val counts: Map<String, Int> = emptyMap(),
    val items: List<JsonObject> = emptyList(),
    val meta: ListMetaDto = ListMetaDto(),
)
