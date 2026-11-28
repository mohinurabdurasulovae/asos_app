/*
 * CommunityFeedViewModelTest.kt
 * Module: :feature:community   ·   Work package: WP-12
 */
package uz.asos.feature.community.feed

import androidx.lifecycle.SavedStateHandle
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
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.repository.FakeAuthRepository
import uz.asos.core.testing.repository.FakeBookmarkRepository
import uz.asos.core.testing.repository.FakeCommunityRepository
import uz.asos.feature.community.ui.compactCountUz
import uz.asos.feature.community.ui.timeAgoUz
import java.time.LocalDateTime
import java.time.ZoneOffset

class CommunityFeedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val community = FakeCommunityRepository()
    private val bookmarks = FakeBookmarkRepository()
    private val auth = FakeAuthRepository(signedIn = true)

    private fun viewModel(articleNumber: Int = 0) = CommunityFeedViewModel(
        SavedStateHandle(mapOf(CommunityFeedViewModel.ARTICLE_ARG to articleNumber)),
        community,
        bookmarks,
        auth,
    )

    @Test
    fun `loads communities and popular posts`() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(5, state.communities.size)
        assertEquals(2, state.posts.size)
        assertEquals("A", state.userInitials)
        assertEquals(PostSort.POPULAR, community.postsCalls.single().sort)
        assertNull(community.postsCalls.single().community)
    }

    @Test
    fun `article argument filters the feed and can be cleared`() {
        val vm = viewModel(articleNumber = 31)
        assertEquals(31, vm.uiState.value.articleNumber)
        assertEquals(31, community.postsCalls.last().articleNumber)

        vm.onAction(CommunityFeedAction.OnClearArticleFilter)

        assertNull(vm.uiState.value.articleNumber)
        assertNull(community.postsCalls.last().articleNumber)
    }

    @Test
    fun `community and sort selection reload the feed`() {
        val vm = viewModel()

        vm.onAction(CommunityFeedAction.OnCommunityClick("uy-joy"))
        vm.onAction(CommunityFeedAction.OnSortClick(PostSort.UNANSWERED))

        val last = community.postsCalls.last()
        assertEquals("uy-joy", last.community)
        assertEquals(PostSort.UNANSWERED, last.sort)
        assertEquals(3, community.postsCalls.size)
    }

    @Test
    fun `search waits for typing to stop`() {
        val vm = viewModel()
        vm.onAction(CommunityFeedAction.OnSearchToggle)

        vm.onAction(CommunityFeedAction.OnQueryChange("ij"))
        vm.onAction(CommunityFeedAction.OnQueryChange("ijara"))
        assertEquals(1, community.postsCalls.size)

        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, community.postsCalls.size)
        assertEquals("ijara", community.postsCalls.last().query)
    }

    @Test
    fun `subscriptions ask guests to sign in without calling the API`() {
        auth.setSignedIn(false)
        val vm = viewModel()
        val calls = community.postsCalls.size

        vm.onAction(CommunityFeedAction.OnSortClick(PostSort.SUBSCRIPTIONS))

        assertTrue(vm.uiState.value.needsSignInForSort)
        assertTrue(vm.uiState.value.posts.isEmpty())
        assertEquals(calls, community.postsCalls.size)
    }

    @Test
    fun `upvote toggles off an existing vote`() {
        val vm = viewModel()
        // Sample post 101 is already upvoted (128).
        vm.onAction(CommunityFeedAction.OnUpvote(101))

        val post = vm.uiState.value.posts.first { it.id == 101 }
        assertEquals(0, post.myVote)
        assertEquals(127, post.upvotes)
        assertEquals(101 to 0, community.postVotes.single())
    }

    @Test
    fun `downvote switches sides`() {
        val vm = viewModel()
        vm.onAction(CommunityFeedAction.OnDownvote(101))

        val post = vm.uiState.value.posts.first { it.id == 101 }
        assertEquals(-1, post.myVote)
        assertEquals(126, post.upvotes)
    }

    @Test
    fun `failed vote rolls back and shows the error`() = runTest {
        community.voteError = AsosResult.Error("Tarmoq xatosi")
        val vm = viewModel()

        vm.events.test {
            vm.onAction(CommunityFeedAction.OnUpvote(102))
            assertEquals(CommunityFeedEvent.Message("Tarmoq xatosi"), awaitItem())
        }
        val post = vm.uiState.value.posts.first { it.id == 102 }
        assertEquals(0, post.myVote)
        assertEquals(76, post.upvotes)
    }

    @Test
    fun `guests are sent to sign in when voting`() = runTest {
        auth.setSignedIn(false)
        val vm = viewModel()

        vm.events.test {
            vm.onAction(CommunityFeedAction.OnUpvote(101))
            assertEquals(CommunityFeedEvent.RequireSignIn, awaitItem())
        }
        assertTrue(community.postVotes.isEmpty())
    }

    @Test
    fun `save bookmarks the post`() {
        val vm = viewModel()
        vm.onAction(CommunityFeedAction.OnSaveClick(102))

        assertTrue(vm.uiState.value.posts.first { it.id == 102 }.isSaved)
        assertEquals(BookmarkType.POST to 102, bookmarks.saved.single())
    }

    @Test
    fun `ask form validates lengths`() {
        val vm = viewModel()
        vm.onAction(CommunityFeedAction.OnAskClick())
        vm.onAction(CommunityFeedAction.OnAskTitleChange("Qisqa"))
        vm.onAction(CommunityFeedAction.OnAskBodyChange("Juda qisqa"))
        vm.onAction(CommunityFeedAction.OnAskArticleChange("999"))

        vm.onAction(CommunityFeedAction.OnAskSubmit)

        val form = vm.uiState.value.askForm
        assertNotNull(form)
        assertEquals(CommunityFeedViewModel.MSG_TITLE_SHORT, form?.titleError)
        assertEquals(CommunityFeedViewModel.MSG_BODY_SHORT, form?.bodyError)
        assertEquals(CommunityFeedViewModel.MSG_ARTICLE_INVALID, form?.articleError)
        assertTrue(community.createdPosts.isEmpty())
    }

    @Test
    fun `posting a question opens it`() = runTest {
        val vm = viewModel(articleNumber = 31)
        vm.onAction(CommunityFeedAction.OnAskClick(anonymous = true))
        vm.onAction(CommunityFeedAction.OnAskCommunityChange("uy-joy"))
        vm.onAction(CommunityFeedAction.OnAskTitleChange("Qo‘shnim devorni buzdi, nima qilaman?"))
        vm.onAction(CommunityFeedAction.OnAskBodyChange("Qo‘shnim ta’mirlash paytida umumiy devorni ruxsatsiz buzib tashladi."))

        vm.events.test {
            vm.onAction(CommunityFeedAction.OnAskSubmit)
            assertEquals(CommunityFeedEvent.OpenPost(999), awaitItem())
        }
        val sent = community.createdPosts.single()
        assertEquals("uy-joy", sent.communitySlug)
        assertEquals(31, sent.articleNumber)
        assertTrue(sent.isAnonymous)
        assertNull(vm.uiState.value.askForm)
    }

    @Test
    fun `load error shows the full-screen message`() {
        community.postsResult = AsosResult.Error("Server ishlamayapti")
        val state = viewModel().uiState.value

        assertEquals("Server ishlamayapti", state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun `time and count labels`() {
        val now = LocalDateTime.of(2026, 11, 28, 15, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

        assertEquals("hozirgina", timeAgoUz("2026-11-28 14:59:40", now))
        assertEquals("15 daq", timeAgoUz("2026-11-28 14:45:00", now))
        assertEquals("2 soat", timeAgoUz("2026-11-28 13:00:00", now))
        assertEquals("2 soat oldin", timeAgoUz("2026-11-28 13:00:00", now, withAgo = true))
        assertEquals("kecha", timeAgoUz("2026-11-27 12:00:00", now))
        assertEquals("3 kun", timeAgoUz("2026-11-25 12:00:00", now))
        assertEquals("12.11.2026", timeAgoUz("2026-11-12 12:00:00", now))
        assertNull(timeAgoUz("noto‘g‘ri", now))

        assertEquals("950", compactCountUz(950))
        assertEquals("2,4 ming", compactCountUz(2400))
        assertEquals("12 ming", compactCountUz(12_000))
        assertEquals("1,5 mln", compactCountUz(1_500_000))
    }
}
