/*
 * HomeDto.kt
 * Module: :core:network   ·   Work package: WP-11
 *
 * GET /v1/home ("butun ekran bitta so‘rovda") and POST /v1/daily-question/answer.
 * Names start with "Home" so they never clash with the Cases / Community DTOs teammates add.
 */
package uz.asos.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeResponseDto(
    val ok: Boolean = true,
    val greeting: String = "",
    val articleOfDay: HomeArticleOfDayDto? = null,
    val termOfDay: HomeTermOfDayDto? = null,
    val topics: List<TopicDto> = emptyList(),
    val caseOfWeek: HomeCaseDto? = null,
    val dailyQuestion: HomeDailyQuestionDto? = null,
    val help: HomeHelpDto? = null,
    val community: HomeCommunityDto? = null,
    /** Only with a token. */
    val user: MeDto? = null,
    /** Only with a token. */
    @SerialName("continue")
    val continueReading: ReadingOverviewDto? = null,
    val dailyGoal: DailyGoalDto? = null,
    val unreadNotifications: Int = 0,
)

@Serializable
data class HomeArticleOfDayDto(
    val number: Int = 0,
    val title: String = "",
    val slug: String = "",
    val quote: String = "",
    val partNo: Int = 1,
    val chapter: HomeRomanTitleDto? = null,
)

@Serializable
data class HomeRomanTitleDto(
    val roman: String = "",
    val title: String = "",
)

@Serializable
data class HomeTermOfDayDto(
    val term: String = "",
    val slug: String = "",
    val shortDef: String = "",
)

@Serializable
data class HomeCaseDto(
    val id: Int = 0,
    val number: Int = 0,
    val slug: String = "",
    val title: String = "",
    val teaser: String? = null,
    val difficulty: Int = 1,
    val estMinutes: Int = 0,
    val myStatus: String? = null,
    val myStep: Int? = null,
    val myPercent: Int? = null,
)

@Serializable
data class HomeDailyQuestionDto(
    val day: String? = null,
    val questionId: Int = 0,
    val quizId: Int = 0,
    val body: String = "",
    val points: Int = 20,
    val difficulty: String? = null,
    val topic: String? = null,
    val options: List<QuizOptionDto> = emptyList(),
    val answered: Boolean = false,
    val myOptionId: Int? = null,
    val isCorrect: Boolean? = null,
    val explanation: String? = null,
    val article: ArticleRefDto? = null,
)

@Serializable
data class HomeHelpDto(
    val lawyersOnline: Int = 0,
    val aiSuggestions: List<String> = emptyList(),
)

@Serializable
data class HomeCommunityDto(
    val items: List<HomePostDto> = emptyList(),
)

@Serializable
data class HomePostDto(
    val id: Int = 0,
    val title: String = "",
    val excerpt: String? = null,
    val upvotes: Int = 0,
    val commentCount: Int = 0,
    /** open | awaiting_lawyer | answered */
    val status: String = "open",
    val createdAt: String? = null,
    val author: HomeAuthorDto? = null,
    val community: HomeCommunityRefDto? = null,
)

@Serializable
data class HomeAuthorDto(
    val name: String = "",
    val isAnonymous: Boolean = false,
)

@Serializable
data class HomeCommunityRefDto(
    val slug: String = "",
    val title: String = "",
    val tone: String? = null,
)

/** Body of POST /v1/daily-question/answer. */
@Serializable
data class HomeDailyAnswerRequestDto(
    val optionId: Int,
    val seconds: Int,
)

@Serializable
data class HomeDailyAnswerResponseDto(
    val ok: Boolean = true,
    val isCorrect: Boolean = false,
    val correctOptionId: Int? = null,
    val pointsEarned: Int = 0,
    val points: Int = 0,
    val streakDays: Int = 0,
    val explanation: String? = null,
    val article: ArticleRefDto? = null,
)
