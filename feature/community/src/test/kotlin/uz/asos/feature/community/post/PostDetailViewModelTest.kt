/*
 * PostDetailViewModelTest.kt
 * Module: :feature:community   ·   Work package: WP-12
 */
package uz.asos.feature.community.post

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.community.CommentSort
import uz.asos.core.testing.MainDispatcherRule
import uz.asos.core.testing.repository.FakeAuthRepository
import uz.asos.core.testing.repository.FakeBookmarkRepository
import uz.asos.core.testing.repository.FakeCommunityRepository

class PostDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val community = FakeCommunityRepository()
    private val bookmarks = FakeBookmarkRepository()
    private val auth = FakeAuthRepository(signedIn = true)

    private fun viewModel(postId: Int = 101) = PostDetailViewModel(
        SavedStateHandle(mapOf(PostDetailViewModel.POST_ID_ARG to postId)),
        community,
        bookmarks,
        auth,
    )

    @Test
    fun `loads the post, best answer and community`() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(101, state.post?.summary?.id)
        assertEquals(501, state.bestAnswer?.id)
        assertEquals(listOf(502), state.threads.map { it.id })
        assertEquals("uy-joy", state.community?.slug)
        assertEquals(2400, state.community?.memberCount)
    }

    @Test
    fun `missing id shows an error without calling the API`() {
        val state = viewModel(postId = 0).uiState.value

        assertEquals(PostDetailViewModel.MSG_NOT_FOUND, state.errorMessage)
        assertTrue(community.commentSorts.isEmpty())
    }

    @Test
    fun `joining the community updates the member count`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnJoinClick)

        assertTrue(vm.uiState.value.community?.isMember == true)
        assertEquals(2401, vm.uiState.value.community?.memberCount)
        assertEquals("uy-joy" to true, community.membershipCalls.single())
    }

    @Test
    fun `post vote is optimistic`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnDownvote)

        val summary = vm.uiState.value.post?.summary
        assertEquals(-1, summary?.myVote)
        assertEquals(126, summary?.upvotes)
    }

    @Test
    fun `comment upvote toggles`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnCommentUpvote(501))
        assertEquals(1, vm.uiState.value.commentVotes[501])
        assertEquals(97, vm.uiState.value.bestAnswer?.upvotes)

        vm.onAction(PostDetailAction.OnCommentUpvote(501))
        assertEquals(0, vm.uiState.value.commentVotes[501])
        assertEquals(96, vm.uiState.value.bestAnswer?.upvotes)
    }

    @Test
    fun `sort toggle reloads comments`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnCommentSortToggle)

        assertEquals(CommentSort.NEW, vm.uiState.value.commentSort)
        assertEquals(listOf(CommentSort.BEST, CommentSort.NEW), community.commentSorts)
        assertFalse(vm.uiState.value.isSortLoading)
    }

    @Test
    fun `root comment is added to the end`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnReplyTextChange("Rahmat, juda foydali bo‘ldi"))
        vm.onAction(PostDetailAction.OnSendReply)

        val state = vm.uiState.value
        assertEquals(Triple("Rahmat, juda foydali bo‘ldi", null, false), community.addedComments.single())
        assertEquals(35, state.post?.summary?.commentCount)
        assertEquals("Rahmat, juda foydali bo‘ldi", state.threads.last().body)
        assertEquals("", state.reply.text)
    }

    @Test
    fun `reply to a reply joins the same thread and opens it`() {
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnReplyClick(503, "Sardor Rahimov"))
        assertEquals("Sardor Rahimov", vm.uiState.value.reply.parentName)

        vm.onAction(PostDetailAction.OnReplyAnonymousChange(true))
        vm.onAction(PostDetailAction.OnReplyTextChange("Shartnomada bu band yo‘q"))
        vm.onAction(PostDetailAction.OnSendReply)

        val thread = vm.uiState.value.threads.first { it.id == 502 }
        assertEquals(2, thread.replies.size)
        assertTrue(thread.replies.last().author.isAnonymous)
        assertTrue(502 in vm.uiState.value.expandedThreads)
        assertNull(vm.uiState.value.reply.parentId)
        assertTrue(vm.uiState.value.reply.isAnonymous)
    }

    @Test
    fun `failed comment keeps the text`() = runTest {
        community.commentError = AsosResult.Error("Izoh juda qisqa")
        val vm = viewModel()
        vm.onAction(PostDetailAction.OnReplyTextChange("Salom"))

        vm.events.test {
            vm.onAction(PostDetailAction.OnSendReply)
            assertEquals(PostDetailEvent.Message("Izoh juda qisqa"), awaitItem())
        }
        assertEquals("Salom", vm.uiState.value.reply.text)
        assertFalse(vm.uiState.value.reply.isSending)
    }

    @Test
    fun `guests are asked to sign in before replying`() = runTest {
        auth.setSignedIn(false)
        val vm = viewModel()

        vm.events.test {
            vm.onAction(PostDetailAction.OnReplyClick(502, "kamola_88"))
            assertEquals(PostDetailEvent.RequireSignIn, awaitItem())
        }
        assertNull(vm.uiState.value.reply.parentId)
    }
}
