/*
 * HomeSampleData.kt
 * Module: :core:testing   ·   Work package: WP-11
 *
 * Sample Bosh sahifa data matching the design canvas (Main.dc.html).
 */
package uz.asos.core.testing.data

import uz.asos.core.model.constitution.ArticleRef
import uz.asos.core.model.constitution.Topic
import uz.asos.core.model.home.ArticleOfDay
import uz.asos.core.model.home.ContinueCard
import uz.asos.core.model.home.DailyAnswer
import uz.asos.core.model.home.DailyQuestion
import uz.asos.core.model.home.HomeCase
import uz.asos.core.model.home.HomeFeed
import uz.asos.core.model.home.HomePost
import uz.asos.core.model.home.TermOfDay
import uz.asos.core.model.learning.QuizOption

object HomeSampleData {

    const val CORRECT_OPTION_ID = 2

    val topics = listOf(
        Topic(1, "shaxsiy-huquqlar", "Shaxsiy huquqlar", "shield", "brand", 11),
        Topic(2, "siyosiy-huquqlar", "Siyosiy huquqlar", "ballot", "purple", 5),
        Topic(3, "ijtimoiy-huquqlar", "Ijtimoiy huquqlar", "briefcase", "teal", 13),
        Topic(4, "burchlar", "Burchlar", "clipboard", "orange", 6),
        Topic(5, "oila-va-yoshlar", "Oila va yoshlar", "family", "pink", 5),
        Topic(6, "sud-hokimiyati", "Sud hokimiyati", "scales", "navy", 11),
    )

    val dailyQuestion = DailyQuestion(
        questionId = 300,
        body = "Konstitutsiyaga ko‘ra, shaxs sud qarorisiz necha soatdan ortiq ushlab turilishi mumkin emas?",
        points = 20,
        difficulty = "orta",
        topic = "Shaxsiy huquqlar",
        options = listOf(
            QuizOption(1, "A", "24 soat", null),
            QuizOption(2, "B", "48 soat", null),
            QuizOption(3, "C", "72 soat", null),
            QuizOption(4, "D", "12 soat", null),
        ),
        answered = false,
        myOptionId = null,
        isCorrect = null,
        explanation = null,
        article = ArticleRef(number = 27, title = "27-modda", slug = "27-modda"),
    )

    val feed = HomeFeed(
        greeting = "Xayrli kech",
        user = ProfileSampleData.user,
        articleOfDay = ArticleOfDay(
            number = 33,
            title = "33-modda",
            slug = "33-modda",
            quote = "Har kim fikrlash, so‘z va e’tiqod erkinligi huquqiga ega.",
            partNo = 1,
            chapterRoman = "VII",
            chapterTitle = "Shaxsiy huquqlar",
        ),
        termOfDay = TermOfDay(term = "Daxlsizlik", slug = "daxlsizlik", shortDef = "Hech kim tegishi mumkin bo‘lmagan holat."),
        topics = topics,
        continueReading = ContinueCard(
            chapterRoman = "IX",
            chapterTitle = "Ijtimoiy huquqlar",
            chapterArticleCount = 13,
            chapterReadCount = 8,
            chapterPercent = 62,
            lastArticleNumber = 49,
            nextArticleNumber = 50,
            nextArticleTitle = "Ta’lim",
        ),
        caseOfWeek = HomeCase(
            number = 14,
            slug = "direktor-va-telefon",
            title = "Direktor va telefon: shaxsiy hayot daxlsizligi",
            myStatus = "in_progress",
            myStep = 2,
            myPercent = 66,
        ),
        dailyQuestion = dailyQuestion,
        lawyersOnline = 3,
        communityPosts = listOf(
            HomePost(101, "Uy egasi ruxsatsiz kvartiraga kirib turibdi. Bu qonuniymi?", 128, 34, "answered", "2026-11-28 13:00:00", null, true, "Uy-joy", "teal"),
            HomePost(102, "Kontrakt to‘lovi kechiksa, talabani darsga kiritmaslik mumkinmi?", 76, 19, "awaiting_lawyer", "2026-11-28 10:00:00", "Jasur T.", false, "Ta’lim", "brand"),
        ),
        unreadNotifications = 2,
    )

    /** /v1/home without a token. */
    val guestFeed = feed.copy(user = null, continueReading = null, unreadNotifications = 0)

    fun answerFor(optionId: Int) = DailyAnswer(
        isCorrect = optionId == CORRECT_OPTION_ID,
        correctOptionId = CORRECT_OPTION_ID,
        pointsEarned = if (optionId == CORRECT_OPTION_ID) 20 else 0,
        streakDays = 8,
        explanation = "27-moddaga ko‘ra, sud qarorisiz 48 soatdan ortiq ushlab turish mumkin emas.",
        article = ArticleRef(number = 27, title = "27-modda", slug = "27-modda"),
    )
}
