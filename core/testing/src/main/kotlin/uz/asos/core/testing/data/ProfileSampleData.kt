/*
 * ProfileSampleData.kt
 * Module: :core:testing   ·   Work package: WP-11
 *
 * Sample Profil / Saqlanganlar data matching the design canvas (Profil.dc.html).
 */
package uz.asos.core.testing.data

import uz.asos.core.model.user.AsosUser
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ProfileOverview
import uz.asos.core.model.user.ProfileStats
import uz.asos.core.model.user.SavedItem
import uz.asos.core.model.user.SavedPage
import uz.asos.core.model.user.UserLevel
import uz.asos.core.model.user.WeekActivity
import uz.asos.core.model.user.WeekDay

object ProfileSampleData {

    val user = AsosUser(
        id = 7,
        name = "Aziza Karimova",
        username = "aziza.k",
        initials = "AK",
        city = "Toshkent",
        points = 1240,
        level = UserLevel(number = 3, title = "Bilimdon", minPoints = 800, nextAt = 1500),
        streakDays = 7,
        dailyGoal = 3,
        notifyDaily = true,
    )

    val week = WeekActivity(
        days = listOf(
            WeekDay("Du", 8, 2, isToday = false, isFuture = false),
            WeekDay("Se", 11, 3, isToday = false, isFuture = false),
            WeekDay("Ch", 5, 1, isToday = false, isFuture = false),
            WeekDay("Pa", 12, 3, isToday = false, isFuture = false),
            WeekDay("Ju", 0, 0, isToday = false, isFuture = false),
            WeekDay("Sh", 7, 2, isToday = false, isFuture = false),
            WeekDay("Ya", 15, 3, isToday = true, isFuture = false),
        ),
        totalMinutes = 42,
        activeDays = 6,
    )

    val bookmarkCounts = mapOf(
        BookmarkType.ARTICLE to 8,
        BookmarkType.POST to 5,
        BookmarkType.TERM to 12,
        BookmarkType.CASE to 0,
    )

    val profile = ProfileOverview(
        user = user,
        stats = ProfileStats(points = 1240, quizzesDone = 18, casesSolved = 7, articlesRead = 59, percent = 38, streakDays = 7),
        week = week,
        achievementsEarned = 3,
        achievementsTotal = 12,
        achievements = LearnSampleData.achievements,
        bookmarkCounts = bookmarkCounts,
    )

    val savedArticles = SavedPage(
        items = listOf(
            SavedItem(BookmarkType.ARTICLE, id = 51, number = 50, slug = "50-modda", title = "Ta’lim olish huquqi", subtitle = "Har kim ta’lim olish huquqiga ega."),
            SavedItem(BookmarkType.ARTICLE, id = 28, number = 27, slug = "27-modda", title = "27-modda", subtitle = "Har kim shaxsiy erkinlik va daxlsizlik huquqiga ega."),
        ),
        counts = bookmarkCounts,
        hasMore = false,
    )
}
