/*
 * HomeMappers.kt
 * Module: :core:data   ·   Work package: WP-11
 *
 * DTO → core:model mappers for GET /v1/home and POST /v1/daily-question/answer.
 */
package uz.asos.core.data.mapper

import uz.asos.core.model.home.ArticleOfDay
import uz.asos.core.model.home.ContinueCard
import uz.asos.core.model.home.DailyAnswer
import uz.asos.core.model.home.DailyQuestion
import uz.asos.core.model.home.HomeCase
import uz.asos.core.model.home.HomeFeed
import uz.asos.core.model.home.HomePost
import uz.asos.core.model.home.TermOfDay
import uz.asos.core.model.learning.QuizOption
import uz.asos.core.network.dto.ContinueDto
import uz.asos.core.network.dto.HomeDailyAnswerResponseDto
import uz.asos.core.network.dto.HomeDailyQuestionDto
import uz.asos.core.network.dto.HomePostDto
import uz.asos.core.network.dto.HomeResponseDto

internal fun HomeResponseDto.asModel() = HomeFeed(
    greeting = greeting.ifBlank { "Assalomu alaykum" },
    user = user?.takeIf { it.id > 0 || it.name.isNotBlank() }?.asModel(),
    articleOfDay = articleOfDay?.takeIf { it.number > 0 && it.quote.isNotBlank() }?.let {
        ArticleOfDay(
            number = it.number,
            title = it.title,
            slug = it.slug,
            quote = it.quote,
            partNo = it.partNo,
            chapterRoman = it.chapter?.roman?.takeIf { roman -> roman.isNotBlank() },
            chapterTitle = it.chapter?.title?.takeIf { title -> title.isNotBlank() },
        )
    },
    termOfDay = termOfDay?.takeIf { it.term.isNotBlank() }?.let { TermOfDay(term = it.term, slug = it.slug, shortDef = it.shortDef) },
    topics = topics.map { it.asModel() },
    continueReading = continueReading?.continueReading?.asContinueCard(),
    caseOfWeek = caseOfWeek?.takeIf { it.number > 0 }?.let {
        HomeCase(
            number = it.number,
            slug = it.slug,
            title = it.title,
            myStatus = it.myStatus,
            myStep = it.myStep,
            myPercent = it.myPercent,
        )
    },
    dailyQuestion = dailyQuestion?.takeIf { it.questionId > 0 && it.options.isNotEmpty() }?.asModel(),
    lawyersOnline = help?.lawyersOnline ?: 0,
    communityPosts = community?.items.orEmpty().filter { it.id > 0 }.map { it.asModel() },
    unreadNotifications = unreadNotifications,
)

internal fun ContinueDto.asContinueCard(): ContinueCard? {
    val last = lastArticle?.takeIf { it.number > 0 } ?: return null
    val chapter = chapter
    val next = nextArticle?.takeIf { it.number > 0 }
    return ContinueCard(
        chapterRoman = chapter?.roman?.takeIf { it.isNotBlank() },
        chapterTitle = chapter?.title?.takeIf { it.isNotBlank() },
        chapterArticleCount = chapter?.articleCount ?: 0,
        chapterReadCount = chapter?.readCount ?: 0,
        chapterPercent = chapter?.percent ?: 0,
        lastArticleNumber = last.number,
        nextArticleNumber = next?.number,
        nextArticleTitle = next?.title?.takeIf { it.isNotBlank() },
    )
}

internal fun HomeDailyQuestionDto.asModel() = DailyQuestion(
    questionId = questionId,
    body = body,
    points = points,
    difficulty = difficulty?.takeIf { it.isNotBlank() },
    topic = topic?.takeIf { it.isNotBlank() },
    options = options.map { QuizOption(id = it.id, label = it.label, body = it.body, isCorrect = it.isCorrect) },
    answered = answered,
    myOptionId = myOptionId,
    isCorrect = isCorrect,
    explanation = explanation?.takeIf { it.isNotBlank() },
    article = article?.asModel(),
)

internal fun HomeDailyAnswerResponseDto.asModel() = DailyAnswer(
    isCorrect = isCorrect,
    correctOptionId = correctOptionId,
    pointsEarned = pointsEarned,
    streakDays = streakDays,
    explanation = explanation?.takeIf { it.isNotBlank() },
    article = article?.asModel(),
)

internal fun HomePostDto.asModel() = HomePost(
    id = id,
    title = title,
    upvotes = upvotes,
    commentCount = commentCount,
    status = status,
    createdAt = createdAt,
    authorName = author?.name?.takeIf { it.isNotBlank() },
    isAnonymous = author?.isAnonymous == true,
    communityTitle = community?.title?.takeIf { it.isNotBlank() },
    communityTone = community?.tone,
)
