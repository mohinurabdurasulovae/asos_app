/*
 * HomeViewModelTest.kt
 * Module: :feature:home   ·   Work package: WP-11
 */
package uz.asos.feature.home

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.asos.core.common.result.AsosResult
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.data.HomeSampleData
import uz.asos.core.testing.repository.FakeAuthRepository
import uz.asos.core.testing.repository.FakeBookmarkRepository
import uz.asos.core.testing.repository.FakeHomeRepository
import uz.asos.feature.home.ui.relativeTimeUz
import java.time.LocalDateTime
import java.time.ZoneOffset

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val home = FakeHomeRepository()
    private val bookmarks = FakeBookmarkRepository()
    private val auth = FakeAuthRepository(signedIn = true)

    private fun viewModel() = HomeViewModel(home, bookmarks, auth)

    @Test
    fun `loads every block of the screen`() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(HomeHeaderUi("Xayrli kech", "Aziza", "AK", hasUnread = true), state.header)
        assertEquals(33, state.articleOfDay?.number)
        assertEquals("VII bob · Shaxsiy huquqlar", state.articleOfDay?.chapterLine)
        assertEquals("“Har kim fikrlash, so‘z va e’tiqod erkinligi huquqiga ega.”", state.articleOfDay?.quote)
        assertEquals(6, state.topics.size)
        assertEquals("11 modda", state.topics.first().countLabel)
        assertEquals(3, state.help.lawyersOnline)
        assertEquals("Daxlsizlik", state.help.termOfDay)
        assertEquals(2, state.posts.size)
    }

    @Test
    fun `continue card points to the next article`() {
        val reading = viewModel().uiState.value.continueReading!!

        assertEquals("Ijtimoiy huquqlar", reading.title)
        assertEquals("IX bob", reading.subtitle)
        assertEquals("8 / 13 modda o‘qildi", reading.progressLabel)
        assertEquals(62, reading.percent)
        assertEquals("Keyingi: 50-modda · Ta’lim →", reading.nextLabel)
        assertEquals(50, reading.articleNumber)
    }

    @Test
    fun `case card shows the step`() {
        val case = viewModel().uiState.value.caseCard!!

        assertEquals("direktor-va-telefon", case.key)
        assertEquals("2 / 3 bosqich", case.stepLabel)
    }

    @Test
    fun `daily question shows topic, level and streak`() {
        val daily = viewModel().uiState.value.daily!!

        assertEquals("Shaxsiy huquqlar · O‘rta", daily.meta)
        assertEquals("7 kun ketma-ket", daily.streakLabel)
        assertEquals(4, daily.options.size)
        assertFalse(daily.isAnswered)
    }

    @Test
    fun `answering the daily question colours the options`() {
        val vm = viewModel()

        vm.onAction(HomeAction.OnDailyOptionClick(1))

        val daily = vm.uiState.value.daily!!
        assertEquals(listOf(1), home.answeredOptions)
        assertTrue(daily.isAnswered)
        assertEquals(false, daily.isCorrect)
        assertEquals(HomeSampleData.CORRECT_OPTION_ID, daily.correctOptionId)
        assertEquals(27, daily.articleNumber)
        assertEquals("8 kun ketma-ket", daily.streakLabel)
    }

    @Test
    fun `the daily question can be answered once`() {
        val vm = viewModel()
        vm.onAction(HomeAction.OnDailyOptionClick(2))

        vm.onAction(HomeAction.OnDailyOptionClick(3))

        assertEquals(listOf(2), home.answeredOptions)
        assertEquals(true, vm.uiState.value.daily?.isCorrect)
        assertEquals(20, vm.uiState.value.daily?.pointsEarned)
    }

    @Test
    fun `a failed answer clears the selection and shows a message`() = runTest {
        home.answerResult = AsosResult.Error(message = "Bugun allaqachon javob berilgan")
        val vm = viewModel()

        vm.events.test {
            vm.onAction(HomeAction.OnDailyOptionClick(2))
            assertEquals(HomeEvent.Message("Bugun allaqachon javob berilgan"), awaitItem())
        }
        assertNull(vm.uiState.value.daily?.selectedOptionId)
        assertFalse(vm.uiState.value.daily!!.isAnswered)
    }

    @Test
    fun `saving the article of the day uses its number`() {
        val vm = viewModel()

        vm.onAction(HomeAction.OnSaveArticleOfDay)

        assertEquals(listOf(33), bookmarks.savedArticleNumbers)
        assertTrue(vm.uiState.value.isArticleSaved)
    }

    @Test
    fun `a failed save is rolled back`() {
        bookmarks.result = AsosResult.Error(message = "Xato")
        val vm = viewModel()

        vm.onAction(HomeAction.OnSaveArticleOfDay)

        assertFalse(vm.uiState.value.isArticleSaved)
    }

    @Test
    fun `guests see Mehmon and no continue card`() {
        auth.setSignedIn(false)
        home.homeResult = AsosResult.Success(HomeSampleData.guestFeed)

        val state = viewModel().uiState.value

        assertNull(state.header.name)
        assertNull(state.continueReading)
        assertNull(state.daily?.streakLabel)
    }

    @Test
    fun `guests cannot answer from the view model`() {
        auth.setSignedIn(false)
        val vm = viewModel()

        vm.onAction(HomeAction.OnDailyOptionClick(2))

        assertTrue(home.answeredOptions.isEmpty())
    }

    @Test
    fun `posts show the badge and author`() {
        val posts = viewModel().uiState.value.posts

        assertEquals(PostBadge.LAWYER_ANSWERED, posts[0].badge)
        assertTrue(posts[0].meta.startsWith("Anonim"))
        assertEquals(PostBadge.IN_DISCUSSION, posts[1].badge)
        assertTrue(posts[1].meta.startsWith("Jasur T."))
    }

    @Test
    fun `error with nothing loaded, then retry`() {
        home.homeResult = AsosResult.Error(message = "Internet aloqasi yo‘q.")
        val vm = viewModel()
        assertEquals("Internet aloqasi yo‘q.", vm.uiState.value.errorMessage)

        home.homeResult = AsosResult.Success(HomeSampleData.feed)
        vm.onAction(HomeAction.OnRetry)

        assertNull(vm.uiState.value.errorMessage)
        assertNotNull(vm.uiState.value.articleOfDay)
    }

    @Test
    fun `signing in reloads the screen`() {
        auth.setSignedIn(false)
        viewModel()
        assertEquals(1, home.homeCalls)

        auth.setSignedIn(true)

        assertEquals(2, home.homeCalls)
    }

    @Test
    fun `relative time in Uzbek`() {
        val now = LocalDateTime.of(2026, 11, 28, 15, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

        assertEquals("hozirgina", relativeTimeUz("2026-11-28 14:59:40", now))
        assertEquals("5 daqiqa oldin", relativeTimeUz("2026-11-28 14:55:00", now))
        assertEquals("2 soat oldin", relativeTimeUz("2026-11-28 13:00:00", now))
        assertEquals("3 kun oldin", relativeTimeUz("2026-11-25 15:00:00", now))
        assertEquals("01.11.2026", relativeTimeUz("2026-11-01 09:00:00", now))
        assertNull(relativeTimeUz("not a date", now))
    }
}
