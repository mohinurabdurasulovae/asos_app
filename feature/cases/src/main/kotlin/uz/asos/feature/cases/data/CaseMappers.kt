package uz.asos.feature.cases.data

import uz.asos.core.network.dto.CaseBriefDto
import uz.asos.core.network.dto.CaseCategoryDto
import uz.asos.core.network.dto.CaseCategoryRefDto
import uz.asos.core.network.dto.CaseChoiceDto
import uz.asos.core.network.dto.CaseCommentaryDto
import uz.asos.core.network.dto.CaseDto
import uz.asos.feature.cases.data.model.ArticleOption
import uz.asos.feature.cases.data.model.CaseDifficulty
import uz.asos.feature.cases.data.model.CaseItem
import uz.asos.feature.cases.data.model.CaseProgress
import uz.asos.feature.cases.data.model.CaseStatus
import uz.asos.feature.cases.data.model.CaseTopic
import uz.asos.feature.cases.data.model.LawyerComment

private val UnknownTopic = CaseTopic(slug = "", label = "Boshqa", tone = "")

internal fun CaseCategoryDto.asTopic() = CaseTopic(slug = slug, label = title, tone = tone)

internal fun CaseCategoryRefDto?.asTopic(): CaseTopic =
    this?.let { CaseTopic(slug = it.slug, label = it.title, tone = it.tone) } ?: UnknownTopic

internal fun CaseBriefDto.asCaseItem() = CaseItem(
    id = id,
    number = number,
    title = title,
    shortDescription = teaser,
    topic = category.asTopic(),
    difficulty = CaseDifficulty.ofLevel(difficulty),
    estimatedMinutes = estMinutes,
    isFeaturedOfWeek = ofTheWeek,
    initialStatus = CaseStatus.ofApiValue(myStatus),
    initialProgressFraction = (myPercent ?: 0) / 100f,
)

/** To'liq kazus. Tekshirishdan oldin `isCorrect` va izoh serverdan kelmaydi. */
internal fun CaseDto.asCaseItem(previous: CaseItem? = null) = CaseItem(
    id = id,
    number = number,
    title = title,
    shortDescription = previous?.shortDescription.orEmpty(),
    topic = category.asTopic().takeIf { it.slug.isNotEmpty() } ?: previous?.topic ?: UnknownTopic,
    difficulty = CaseDifficulty.ofLevel(difficulty),
    estimatedMinutes = estMinutes,
    isFeaturedOfWeek = ofTheWeek,
    initialStatus = CaseStatus.ofApiValue(myAttempt?.status),
    initialProgressFraction = previous?.initialProgressFraction ?: 0f,
    personaInitials = persona?.initials.orEmpty(),
    personaName = persona?.name.orEmpty(),
    personaSubtitle = persona?.note.orEmpty(),
    storyText = situation,
    questionText = question,
    options = choices.map { it.asOption() },
    correctArticleNumbers = choices.filter { it.isCorrect == true }.map { it.number }.toSet(),
    lawyerComment = commentary.asLawyerComment(),
)

internal fun CaseChoiceDto.asOption() = ArticleOption(
    number = number,
    title = title,
    simpleExplanation = note.orEmpty(),
)

internal fun CaseCommentaryDto?.asLawyerComment(): LawyerComment? {
    if (this == null || body.isBlank()) return null
    val name = author?.takeIf { it.isNotBlank() } ?: DEFAULT_AUTHOR
    return LawyerComment(
        initials = name.initials(),
        fullName = name,
        role = role?.takeIf { it.isNotBlank() } ?: DEFAULT_ROLE,
        paragraphs = body.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() },
        practicalSteps = steps,
    )
}

internal fun CaseDto.asProgress(): CaseProgress {
    val attempt = myAttempt ?: return CaseProgress()
    val status = CaseStatus.ofApiValue(attempt.status)
    return CaseProgress(
        selectedArticles = attempt.selected.toSet(),
        userSolution = attempt.solution.orEmpty(),
        isSubmitted = status == CaseStatus.YECHILGAN || attempt.revealedAt != null,
        isCorrect = attempt.score >= PERFECT_SCORE,
        status = status,
    )
}

private fun String.initials(): String = trim()
    .split(" ")
    .filter { it.isNotEmpty() }
    .take(2)
    .joinToString("") { it.first().uppercase() }

private const val DEFAULT_AUTHOR = "Asos huquqshunosi"
private const val DEFAULT_ROLE = "Huquqshunos izohi"
private const val PERFECT_SCORE = 40
