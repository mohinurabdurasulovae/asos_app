/*
 * ProfileViewModelTest.kt
 * Module: :feature:profile   ·   Work package: WP-11
 */
package uz.asos.feature.profile

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ReaderTextSize
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.repository.FakeAuthRepository
import uz.asos.core.testing.repository.FakeUserRepository

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val user = FakeUserRepository()
    private val auth = FakeAuthRepository(signedIn = true)

    private fun viewModel() = ProfileViewModel(user, auth)

    @Test
    fun `header shows name, handle, level and stats`() {
        val header = viewModel().uiState.value.header!!

        assertEquals("Aziza Karimova", header.name)
        assertEquals("AK", header.initials)
        assertEquals("@aziza.k · Toshkent", header.handle)
        assertEquals(3, header.levelNumber)
        assertEquals("Bilimdon", header.levelTitle)
        assertEquals("1 240", header.pointsLabel)
        assertEquals(18, header.quizzesDone)
        assertEquals(7, header.casesSolved)
    }

    @Test
    fun `week chart and level progress`() {
        val week = viewModel().uiState.value.week!!

        assertEquals(7, week.bars.size)
        assertEquals(1f, week.bars.last().fraction)
        assertTrue(week.bars.last().isToday)
        assertEquals(0f, week.bars[4].fraction)
        assertEquals(42, week.totalMinutes)
        assertEquals(4, week.nextLevel)
        assertEquals("1 500", week.targetLabel)
        assertEquals(1240f / 1500f, week.levelProgress, 0.001f)
    }

    @Test
    fun `achievements are earned first`() {
        val achievements = viewModel().uiState.value.achievements!!

        assertEquals(3, achievements.earned)
        assertEquals(12, achievements.total)
        assertFalse(achievements.items.last().earned)
    }

    @Test
    fun `saved rows hide empty Kazuslar`() {
        val saved = viewModel().uiState.value.saved

        assertEquals(listOf(BookmarkType.ARTICLE, BookmarkType.POST, BookmarkType.TERM), saved.map { it.type })
        assertEquals(8, saved.first().count)
    }

    @Test
    fun `guests see the sign-in header and no profile call`() {
        auth.setSignedIn(false)

        val state = viewModel().uiState.value

        assertFalse(state.isSignedIn)
        assertNull(state.header)
        assertEquals(0, user.profileCalls)
    }

    @Test
    fun `turning reminders off calls the API`() {
        val vm = viewModel()

        vm.onAction(ProfileAction.OnRemindersChange(false))

        assertEquals(listOf(false), user.reminderCalls)
        assertFalse(vm.uiState.value.notifyDaily)
    }

    @Test
    fun `a failed reminders change is rolled back`() = runTest {
        user.remindersResult = AsosResult.Error(message = "Xato")
        val vm = viewModel()

        vm.events.test {
            vm.onAction(ProfileAction.OnRemindersChange(false))
            assertEquals(ProfileEvent.Message("Xato"), awaitItem())
        }
        assertTrue(vm.uiState.value.notifyDaily)
    }

    @Test
    fun `text size dialog saves the choice`() {
        val vm = viewModel()
        vm.onAction(ProfileAction.OnTextSizeClick)
        assertEquals(ProfileDialog.TEXT_SIZE, vm.uiState.value.dialog)

        vm.onAction(ProfileAction.OnTextSizeSelect(ReaderTextSize.LARGE))

        assertEquals(ReaderTextSize.LARGE, vm.uiState.value.textSize)
        assertEquals(ProfileDialog.NONE, vm.uiState.value.dialog)
    }

    @Test
    fun `sign out asks first, then clears the profile`() {
        val vm = viewModel()
        vm.onAction(ProfileAction.OnLogoutClick)
        assertEquals(ProfileDialog.LOGOUT, vm.uiState.value.dialog)

        vm.onAction(ProfileAction.OnLogoutConfirm)

        assertEquals(1, auth.signOutCalls)
        assertFalse(vm.uiState.value.isSignedIn)
        assertNull(vm.uiState.value.header)
    }

    @Test
    fun `error with nothing loaded, then retry`() {
        user.profileResult = AsosResult.Error(message = "Internet aloqasi yo‘q.")
        val vm = viewModel()
        assertEquals("Internet aloqasi yo‘q.", vm.uiState.value.errorMessage)

        user.profileResult = AsosResult.Success(uz.asos.core.testing.data.ProfileSampleData.profile)
        vm.onAction(ProfileAction.OnRetry)

        assertNull(vm.uiState.value.errorMessage)
    }
}
