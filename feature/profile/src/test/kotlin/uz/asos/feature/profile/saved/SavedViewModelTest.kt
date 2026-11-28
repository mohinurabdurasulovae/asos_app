/*
 * SavedViewModelTest.kt
 * Module: :feature:profile   ·   Work package: WP-11
 */
package uz.asos.feature.profile.saved

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.repository.FakeAuthRepository
import uz.asos.core.testing.repository.FakeBookmarkRepository

class SavedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val bookmarks = FakeBookmarkRepository()
    private val auth = FakeAuthRepository(signedIn = true)

    private fun viewModel(kind: String = "article") = SavedViewModel(
        savedStateHandle = SavedStateHandle(mapOf(SavedViewModel.KIND_ARG to kind)),
        bookmarkRepository = bookmarks,
        authRepository = auth,
    )

    @Test
    fun `opens on the kind from the route`() {
        val state = viewModel(kind = "term").uiState.value

        assertEquals(BookmarkType.TERM, state.selected)
        assertTrue(state.items.isEmpty())
        assertFalse(state.isLoading)
    }

    @Test
    fun `loads saved articles with counts`() {
        val state = viewModel().uiState.value

        assertEquals(2, state.items.size)
        assertEquals(50, state.items.first().number)
        assertEquals(8, state.counts[BookmarkType.ARTICLE])
    }

    @Test
    fun `removing an item calls the API and updates the count`() {
        val vm = viewModel()
        val item = vm.uiState.value.items.first()

        vm.onAction(SavedAction.OnRemove(item))

        assertEquals(listOf(BookmarkType.ARTICLE to 51), bookmarks.removed)
        assertEquals(1, vm.uiState.value.items.size)
        assertEquals(7, vm.uiState.value.counts[BookmarkType.ARTICLE])
    }

    @Test
    fun `a failed remove puts the item back`() {
        bookmarks.result = AsosResult.Error(message = "Xato")
        val vm = viewModel()
        val item = vm.uiState.value.items.first()

        vm.onAction(SavedAction.OnRemove(item))

        assertEquals(2, vm.uiState.value.items.size)
    }

    @Test
    fun `switching tabs loads that kind`() {
        val vm = viewModel()

        vm.onAction(SavedAction.OnTabSelect(BookmarkType.POST))

        assertEquals(BookmarkType.POST, vm.uiState.value.selected)
        assertTrue(vm.uiState.value.items.isEmpty())
    }

    @Test
    fun `guests get the sign-in state`() {
        auth.setSignedIn(false)

        val state = viewModel().uiState.value

        assertFalse(state.isSignedIn)
        assertTrue(state.items.isEmpty())
    }
}
