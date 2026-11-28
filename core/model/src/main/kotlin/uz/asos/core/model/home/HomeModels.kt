/*
 * HomeModels.kt
 * Module: :core:model   ·   Work package: WP-11
 *
 * Bosh sahifa (GET /v1/home) and the daily question answer (POST /v1/daily-question/answer).
 */
package uz.asos.core.model.home

import uz.asos.core.model.constitution.ArticleRef
import uz.asos.core.model.constitution.Topic
import uz.asos.core.model.learning.QuizOption
import uz.asos.core.model.user.AsosUser

data class HomeFeed(
    /** "Xayrli kech" (Tashkent time). */
    val greeting: String,
    /** null for guests. */
    val user: AsosUser?,
    val articleOfDay: ArticleOfDay?,
    val termOfDay: TermOfDay?,
    val topics: List<Topic>,
    /** "Davom ettiring" reading card; null for guests or before reading anything. */
    val continueReading: ContinueCard?,
    val caseOfWeek: HomeCase?,
    val dailyQuestion: DailyQuestion?,
    val lawyersOnline: Int,
    val communityPosts: List<HomePost>,
    val unreadNotifications: Int,
)

data class ArticleOfDay(
    val number: Int,
    val title: String,
    val slug: String,
    val quote: String,
    val partNo: Int,
    val chapterRoman: String?,
    val chapterTitle: String?,
)

data class TermOfDay(
    val term: String,
    val slug: String,
    val shortDef: String,
)

data class ContinueCard(
    val chapterRoman: String?,
    val chapterTitle: String?,
    val chapterArticleCount: Int,
    val chapterReadCount: Int,
    val chapterPercent: Int,
    val lastArticleNumber: Int,
    val nextArticleNumber: Int?,
    val nextArticleTitle: String?,
)

data class HomeCase(
    val number: Int,
    val slug: String,
    val title: String,
    /** new | in_progress | solved */
    val myStatus: String?,
    val myStep: Int?,
    val myPercent: Int?,
)

data class DailyQuestion(
    val questionId: Int,
    val body: String,
    val points: Int,
    val difficulty: String?,
    val topic: String?,
    val options: List<QuizOption>,
    val answered: Boolean,
    val myOptionId: Int?,
    val isCorrect: Boolean?,
    val explanation: String?,
    val article: ArticleRef?,
)

data class DailyAnswer(
    val isCorrect: Boolean,
    val correctOptionId: Int?,
    val pointsEarned: Int,
    val streakDays: Int,
    val explanation: String?,
    val article: ArticleRef?,
)

data class HomePost(
    val id: Int,
    val title: String,
    val upvotes: Int,
    val commentCount: Int,
    /** open | awaiting_lawyer | answered */
    val status: String,
    /** UTC "YYYY-MM-DD HH:MM:SS". */
    val createdAt: String?,
    val authorName: String?,
    val isAnonymous: Boolean,
    val communityTitle: String?,
    val communityTone: String?,
)
