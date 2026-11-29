/*
 * PostDetailViewModel.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Muhokama (design artboard: Post.dc.html)
 *
 * API used (through the repositories, see docs/api/openapi.yaml):
 *  - GET    /v1/posts/{id}?commentSort=best|new    post + comment tree
 *  - GET    /v1/communities                        member count / "Qo‘shilish"
 *  - POST   /v1/communities/{slug}/join (DELETE to leave)            (token)
 *  - POST   /v1/posts/{id}/vote, /v1/comments/{id}/vote             (token)
 *  - POST   /v1/posts/{id}/comments                "Javobingizni yozing…" (token)
 *  - POST   /v1/me/bookmarks, DELETE /v1/me/bookmarks/post/{id}       (token)
 */
package uz.asos.feature.community.post

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.data.repository.CommunityRepository
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.CommentSort
import uz.asos.core.model.community.CommunityRules
import uz.asos.core.model.community.PostDetail
import uz.asos.core.model.community.PostSummary
import uz.asos.core.model.user.BookmarkType
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val communityRepository: CommunityRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val postId: Int = savedStateHandle.get<Int>(POST_ID_ARG) ?: 0

    private val _uiState = MutableStateFlow(PostDetailUiState(postId = postId))
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<PostDetailEvent>(Channel.BUFFERED)
    val events: Flow<PostDetailEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var hasLoaded = false
    private var communityLoadedFor: String? = null

    init {
        load(showSkeleton = true)
        viewModelScope.launch {
            /* Birinchi qiymatda qayta yuklamaymiz: init allaqachon yukladi. */
            var previous: Boolean? = null
            authRepository.isSignedIn.collect { signedIn ->
                val changed = previous != null && previous != signedIn
                previous = signedIn
                _uiState.update { it.copy(isSignedIn = signedIn) }
                if (changed && hasLoaded) {
                    communityLoadedFor = null
                    load(showSkeleton = false)
                }
            }
        }
    }

    fun onAction(action: PostDetailAction) {
        when (action) {
            PostDetailAction.OnRetry -> load(showSkeleton = true)
            PostDetailAction.OnResume -> if (hasLoaded && !_uiState.value.reply.isSending) load(showSkeleton = false)

            PostDetailAction.OnJoinClick -> toggleMembership()
            PostDetailAction.OnUpvote -> votePost(up = true)
            PostDetailAction.OnDownvote -> votePost(up = false)
            PostDetailAction.OnSaveClick -> toggleSave()
            PostDetailAction.OnCommentSortToggle -> {
                val next = if (_uiState.value.commentSort == CommentSort.BEST) CommentSort.NEW else CommentSort.BEST
                _uiState.update { it.copy(commentSort = next, isSortLoading = true) }
                load(showSkeleton = false)
            }

            is PostDetailAction.OnCommentUpvote -> voteComment(action.commentId)
            is PostDetailAction.OnReplyClick -> {
                if (!requireSignIn()) return
                _uiState.update {
                    it.copy(reply = it.reply.copy(parentId = action.commentId, parentName = action.authorName))
                }
                viewModelScope.launch { _events.send(PostDetailEvent.FocusComposer) }
            }
            is PostDetailAction.OnToggleReplies -> _uiState.update {
                val open = it.expandedThreads
                it.copy(expandedThreads = if (action.commentId in open) open - action.commentId else open + action.commentId)
            }

            is PostDetailAction.OnReplyTextChange -> _uiState.update {
                it.copy(reply = it.reply.copy(text = action.text.take(CommunityRules.COMMENT_MAX)))
            }
            is PostDetailAction.OnReplyAnonymousChange -> _uiState.update {
                it.copy(reply = it.reply.copy(isAnonymous = action.value))
            }
            PostDetailAction.OnCancelReply -> _uiState.update {
                it.copy(reply = it.reply.copy(parentId = null, parentName = null))
            }
            PostDetailAction.OnSendReply -> sendReply()

            // Navigation and sharing are handled by PostDetailRoute.
            PostDetailAction.OnBack,
            PostDetailAction.OnShareClick,
            is PostDetailAction.OnArticleClick,
            PostDetailAction.OnLegalHelpClick,
            PostDetailAction.OnSignInClick,
            -> Unit
        }
    }

    // region Loading

    private fun load(showSkeleton: Boolean) {
        if (postId <= 0) {
            _uiState.update { it.copy(isLoading = false, errorMessage = MSG_NOT_FOUND) }
            return
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showSkeleton) _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = communityRepository.getPost(postId, _uiState.value.commentSort)) {
                is AsosResult.Success -> {
                    hasLoaded = true
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSortLoading = false,
                            errorMessage = null,
                            post = result.data,
                            nowMillis = System.currentTimeMillis(),
                        )
                    }
                    result.data.summary.community?.slug?.let(::loadCommunity)
                }
                is AsosResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSortLoading = false,
                            errorMessage = if (it.post == null) result.message else null,
                        )
                    }
                    if (_uiState.value.post != null) _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    private fun loadCommunity(slug: String) {
        if (slug.isBlank() || communityLoadedFor == slug) return
        communityLoadedFor = slug
        viewModelScope.launch {
            val result = communityRepository.getCommunities()
            if (result is AsosResult.Success) {
                _uiState.update { state -> state.copy(community = result.data.firstOrNull { it.slug == slug }) }
            } else {
                communityLoadedFor = null
            }
        }
    }

    // endregion

    // region Community, votes, bookmark

    private fun toggleMembership() {
        if (!requireSignIn()) return
        val community = _uiState.value.community ?: return
        if (_uiState.value.isJoining) return
        val join = !community.isMember
        _uiState.update { it.copy(isJoining = true, community = community.copy(isMember = join)) }
        viewModelScope.launch {
            when (val result = communityRepository.setMembership(community.slug, join)) {
                is AsosResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isJoining = false,
                            community = state.community?.copy(isMember = result.data.isMember, memberCount = result.data.memberCount),
                        )
                    }
                    if (result.data.isMember) _events.send(PostDetailEvent.Message(MSG_JOINED))
                }
                is AsosResult.Error -> {
                    _uiState.update { it.copy(isJoining = false, community = community) }
                    _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    private fun votePost(up: Boolean) {
        if (!requireSignIn()) return
        val before = _uiState.value.post?.summary ?: return
        val target = if (up) 1 else -1
        val newVote = if (before.myVote == target) 0 else target
        updateSummary { it.copy(myVote = newVote, upvotes = before.upvotes - before.myVote + newVote) }
        viewModelScope.launch {
            when (val result = communityRepository.votePost(before.id, newVote)) {
                is AsosResult.Success -> updateSummary { it.copy(upvotes = result.data.upvotes, myVote = result.data.myVote) }
                is AsosResult.Error -> {
                    updateSummary { it.copy(upvotes = before.upvotes, myVote = before.myVote) }
                    _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    private fun voteComment(commentId: Int) {
        if (!requireSignIn()) return
        val before = findComment(commentId) ?: return
        val previousVote = _uiState.value.commentVotes[commentId] ?: 0
        val newVote = if (previousVote == 1) 0 else 1
        setCommentVote(commentId, newVote, before.upvotes - previousVote + newVote)
        viewModelScope.launch {
            when (val result = communityRepository.voteComment(commentId, newVote)) {
                is AsosResult.Success -> setCommentVote(commentId, result.data.myVote, result.data.upvotes)
                is AsosResult.Error -> {
                    setCommentVote(commentId, previousVote, before.upvotes)
                    _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    private fun setCommentVote(commentId: Int, vote: Int, upvotes: Int) {
        _uiState.update { state ->
            state.copy(
                commentVotes = state.commentVotes + (commentId to vote),
                post = state.post?.let { post ->
                    post.copy(comments = post.comments.mapTree { if (it.id == commentId) it.copy(upvotes = upvotes) else it })
                },
            )
        }
    }

    private fun toggleSave() {
        if (!requireSignIn()) return
        val before = _uiState.value.post?.summary ?: return
        val save = !before.isSaved
        updateSummary { it.copy(isSaved = save) }
        viewModelScope.launch {
            val result = if (save) {
                bookmarkRepository.save(BookmarkType.POST, before.id)
            } else {
                bookmarkRepository.remove(BookmarkType.POST, before.id)
            }
            when (result) {
                is AsosResult.Success -> _events.send(PostDetailEvent.Message(if (save) MSG_SAVED else MSG_UNSAVED))
                is AsosResult.Error -> {
                    updateSummary { it.copy(isSaved = before.isSaved) }
                    _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    private inline fun updateSummary(crossinline change: (PostSummary) -> PostSummary) {
        _uiState.update { state ->
            state.copy(post = state.post?.let { it.copy(summary = change(it.summary)) })
        }
    }

    // endregion

    // region Composer

    private fun sendReply() {
        if (!requireSignIn()) return
        val draft = _uiState.value.reply
        if (!draft.canSend) return
        _uiState.update { it.copy(reply = draft.copy(isSending = true)) }
        viewModelScope.launch {
            when (val result = communityRepository.addComment(postId, draft.text, draft.parentId, draft.isAnonymous)) {
                is AsosResult.Success -> {
                    val comment = result.data
                    _uiState.update { state ->
                        val parentId = draft.parentId
                        state.copy(
                            reply = ReplyDraft(isAnonymous = draft.isAnonymous),
                            expandedThreads = parentId?.let { state.expandedThreads + rootIdOf(it) } ?: state.expandedThreads,
                            post = state.post?.withComment(comment, parentId),
                        )
                    }
                    _events.send(PostDetailEvent.Message(MSG_REPLY_SENT))
                }
                is AsosResult.Error -> {
                    _uiState.update { it.copy(reply = it.reply.copy(isSending = false)) }
                    _events.send(PostDetailEvent.Message(result.message))
                }
            }
        }
    }

    /** Root comment that holds [commentId] (itself if it is a root). */
    private fun rootIdOf(commentId: Int): Int {
        val roots = _uiState.value.post?.comments.orEmpty()
        return roots.firstOrNull { root -> root.id == commentId || root.replies.any { it.id == commentId } }?.id ?: commentId
    }

    private fun findComment(commentId: Int): Comment? {
        _uiState.value.post?.comments?.forEach { root ->
            if (root.id == commentId) return root
            root.replies.firstOrNull { it.id == commentId }?.let { return it }
        }
        return null
    }

    private fun requireSignIn(): Boolean {
        if (_uiState.value.isSignedIn) return true
        viewModelScope.launch { _events.send(PostDetailEvent.RequireSignIn) }
        return false
    }

    // endregion

    internal companion object {
        /** Name of the PostRoute field read from the back stack entry. */
        const val POST_ID_ARG = "postId"

        const val MSG_NOT_FOUND = "Muhokama topilmadi."
        const val MSG_JOINED = "Jamoaga qo‘shildingiz"
        const val MSG_SAVED = "Muhokama saqlandi"
        const val MSG_UNSAVED = "Saqlanganlardan olib tashlandi"
        const val MSG_REPLY_SENT = "Javobingiz joylandi"
    }
}

/** Applies [change] to every comment, roots and replies. */
internal fun List<Comment>.mapTree(change: (Comment) -> Comment): List<Comment> =
    map { root -> change(root).let { it.copy(replies = it.replies.map(change)) } }

/**
 * Adds a new comment: a root comment goes to the end, a reply goes under its root (the API keeps
 * only two levels, so a reply to a reply joins the same thread).
 */
internal fun PostDetail.withComment(comment: Comment, parentId: Int?): PostDetail {
    val newComments = if (parentId == null) {
        comments + comment
    } else {
        val rootIndex = comments.indexOfFirst { root -> root.id == parentId || root.replies.any { it.id == parentId } }
        if (rootIndex < 0) {
            comments + comment
        } else {
            comments.mapIndexed { index, root ->
                if (index == rootIndex) root.copy(replies = root.replies + comment, replyCount = root.replyCount + 1) else root
            }
        }
    }
    return copy(
        comments = newComments,
        summary = summary.copy(commentCount = summary.commentCount + 1),
    )
}
