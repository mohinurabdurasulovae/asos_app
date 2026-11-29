package uz.asos.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CaseCategoryDto(
    val id: Int = 0,
    val slug: String = "",
    val title: String = "",
    val tone: String = "",
    val caseCount: Int = 0,
)

@Serializable
data class CaseCategoryRefDto(
    val slug: String = "",
    val title: String = "",
    val tone: String = "",
)

@Serializable
data class CasesResponseDto(
    val ok: Boolean = true,
    val items: List<CaseBriefDto> = emptyList(),
    val categories: List<CaseCategoryDto> = emptyList(),
    val meta: ListMetaDto? = null,
)

@Serializable
data class CaseBriefDto(
    val id: Int = 0,
    val number: Int = 0,
    val slug: String = "",
    val title: String = "",
    val teaser: String = "",
    val difficulty: Int = 1,
    val estMinutes: Int = 0,
    val ofTheWeek: Boolean = false,
    val category: CaseCategoryRefDto? = null,
    val myStatus: String = "new",
    val myScore: Int? = null,
    val myStep: Int? = null,
    val myPercent: Int? = null,
)

@Serializable
data class CaseResponseDto(
    val ok: Boolean = true,
    val case: CaseDto,
)

@Serializable
data class CaseDto(
    val id: Int = 0,
    val number: Int = 0,
    val slug: String = "",
    val title: String = "",
    val difficulty: Int = 1,
    val estMinutes: Int = 0,
    val situation: String = "",
    val question: String = "",
    val persona: CasePersonaDto? = null,
    val category: CaseCategoryRefDto? = null,
    val ofTheWeek: Boolean = false,
    val choices: List<CaseChoiceDto> = emptyList(),
    val commentary: CaseCommentaryDto? = null,
    val myAttempt: CaseAttemptDto? = null,
)

@Serializable
data class CasePersonaDto(
    val name: String = "",
    val note: String? = null,
    val initials: String = "",
)

@Serializable
data class CaseChoiceDto(
    val number: Int = 0,
    val title: String = "",
    val slug: String = "",
    val isCorrect: Boolean? = null,
    val note: String? = null,
)

@Serializable
data class CaseCommentaryDto(
    val body: String = "",
    val steps: List<String> = emptyList(),
    val author: String? = null,
    val role: String? = null,
)

@Serializable
data class CaseAttemptDto(
    val id: Int = 0,
    val step: Int = 1,
    val selected: List<Int> = emptyList(),
    val solution: String? = null,
    val score: Int = 0,
    val status: String = "new",
    val revealedAt: String? = null,
)

@Serializable
data class CaseDraftBodyDto(
    val step: Int,
    val selected: List<Int>,
    val solution: String,
)

@Serializable
data class CaseCheckBodyDto(
    val selected: List<Int>,
    val solution: String,
)

@Serializable
data class CaseCheckResponseDto(
    val ok: Boolean = true,
    val attemptId: Int = 0,
    val score: Int = 0,
    val pointsEarned: Int = 0,
    val isPerfect: Boolean = false,
    val isPartial: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val correct: List<Int> = emptyList(),
    val hit: List<Int> = emptyList(),
    val extra: List<Int> = emptyList(),
    val missed: List<Int> = emptyList(),
    val commentary: CaseCommentaryDto? = null,
)

@Serializable
data class CaseResetResponseDto(
    val ok: Boolean = true,
    val status: String = "new",
)
