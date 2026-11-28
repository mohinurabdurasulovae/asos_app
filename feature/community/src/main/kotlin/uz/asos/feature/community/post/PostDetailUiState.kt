/*
 * PostDetailUiState.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Muhokama (design artboard: Post.dc.html)
 */
package uz.asos.feature.community.post

import androidx.compose.runtime.Immutable
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.CommentSort
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.PostDetail

@Immutable
data class PostDetailUiState(
    val postId: Int = 0,
    val isLoading: Boolean = true,
    /** Full-screen error; only shown when the post never loaded. */
    val errorMessage: String? = null,
    val post: PostDetail? = null,
    /** The post's community from GET /v1/communities: member count and "Qo‘shilish" state. */
    val community: Community? = null,
    val isJoining: Boolean = false,
    val commentSort: CommentSort = CommentSort.BEST,
    val isSortLoading: Boolean = false,
    /** Root comments whose replies are all shown. */
    val expandedThreads: Set<Int> = emptySet(),
    /** My upvotes on comments in this session (the API returns no `myVote` for comments). */
    val commentVotes: Map<Int, Int> = emptyMap(),
    val reply: ReplyDraft = ReplyDraft(),
    val isSignedIn: Boolean = false,
    val nowMillis: Long = System.currentTimeMillis(),
) {
    /** The lawyer's pinned answer, shown in its own card above the threads. */
    val bestAnswer: Comment? get() = post?.comments?.firstOrNull { it.isBest && !it.isDeleted }

    /** Every other root comment, in server order. */
    val threads: List<Comment> get() {
        val bestId = bestAnswer?.id
        return post?.comments?.filter { it.id != bestId }.orEmpty()
    }
}

@Immutable
data class ReplyDraft(
    val text: String = "",
    /** Comment being answered; null = answer to the post itself. */
    val parentId: Int? = null,
    val parentName: String? = null,
    val isAnonymous: Boolean = false,
    val isSending: Boolean = false,
) {
    val canSend: Boolean get() = !isSending && text.trim().length >= 2
}

sealed interface PostDetailEvent {
    data class Message(val text: String) : PostDetailEvent
    data object RequireSignIn : PostDetailEvent
    /** Move focus to the composer after "Javob berish". */
    data object FocusComposer : PostDetailEvent
}
