/*
 * CommunityFeedViewModel.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Hamjamiyat (design artboard: Hamjamiyat.dc.html)
 *
 * API used (through the repositories, see docs/api/openapi.yaml):
 *  - GET  /v1/communities               the round community filters
 *  - GET  /v1/posts?community&sort&q&article&page
 *  - POST /v1/posts                     "Savol berish" (token)
 *  - POST /v1/posts/{id}/vote           up / down arrows, optimistic (token)
 *  - POST /v1/me/bookmarks, DELETE /v1/me/bookmarks/post/{id}   "Saqlash" (token)
 */
package uz.asos.feature.community.feed

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
import uz.asos.core.model.community.CommunityRules
import uz.asos.core.model.community.NewPost
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.community.PostSummary
import uz.asos.core.model.user.BookmarkType
import javax.inject.Inject

@HiltViewModel
class CommunityFeedViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val communityRepository: CommunityRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CommunityFeedUiState(articleNumber = savedStateHandle.get<Int>(ARTICLE_ARG)?.takeIf { it > 0 }),
    )
    val uiState: StateFlow<CommunityFeedUiState> = _uiState.asStateFlow()

    private val _events = Channel<CommunityFeedEvent>(Channel.BUFFERED)
    val events: Flow<CommunityFeedEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null
    private var moreJob: Job? = null
    private var searchJob: Job? = null
    private var hasLoaded = false

    init {
        loadCommunities()
        load(showSkeleton = true)
        viewModelScope.launch {
            /* Birinchi qiymat init dagi yuklash bilan bir xil paytda keladi —
             * uni o'zgarish deb hisoblasak, ro'yxat ikki marta yuklanadi. */
            var previous: Boolean? = null
            authRepository.isSignedIn.collect { signedIn ->
                val changed = previous != null && previous != signedIn
                previous = signedIn
                _uiState.update { it.copy(isSignedIn = signedIn) }
                if (changed && hasLoaded) {
                    loadCommunities()
                    load(showSkeleton = false)
                }
            }
        }
        viewModelScope.launch {
            authRepository.currentAccount.collect { account ->
                _uiState.update { it.copy(userInitials = account?.displayName?.let(::initialsFrom)) }
            }
        }
    }

    fun onAction(action: CommunityFeedAction) {
        when (action) {
            CommunityFeedAction.OnRetry -> {
                if (_uiState.value.communities.isEmpty()) loadCommunities()
                load(showSkeleton = true)
            }
            CommunityFeedAction.OnResume -> if (hasLoaded) load(showSkeleton = false)
            CommunityFeedAction.OnLoadMore -> loadMore()

            is CommunityFeedAction.OnCommunityClick -> {
                if (_uiState.value.selectedSlug == action.slug) return
                _uiState.update { it.copy(selectedSlug = action.slug) }
                load(showSkeleton = true)
            }
            is CommunityFeedAction.OnSortClick -> {
                if (_uiState.value.sort == action.sort) return
                _uiState.update { it.copy(sort = action.sort) }
                load(showSkeleton = true)
            }
            CommunityFeedAction.OnSearchToggle -> {
                val wasOpen = _uiState.value.isSearchOpen
                val hadQuery = _uiState.value.query.isNotBlank()
                _uiState.update { it.copy(isSearchOpen = !wasOpen, query = if (wasOpen) "" else it.query) }
                if (wasOpen && hadQuery) {
                    searchJob?.cancel()
                    load(showSkeleton = true)
                }
            }
            is CommunityFeedAction.OnQueryChange -> onQueryChange(action.query)
            CommunityFeedAction.OnClearArticleFilter -> {
                _uiState.update { it.copy(articleNumber = null) }
                load(showSkeleton = true)
            }

            is CommunityFeedAction.OnUpvote -> vote(action.postId, up = true)
            is CommunityFeedAction.OnDownvote -> vote(action.postId, up = false)
            is CommunityFeedAction.OnSaveClick -> toggleSave(action.postId)

            is CommunityFeedAction.OnAskClick -> openAsk(action.anonymous)
            CommunityFeedAction.OnAskDismiss -> _uiState.update { state ->
                if (state.askForm?.isSending == true) state else state.copy(askForm = null)
            }
            is CommunityFeedAction.OnAskTitleChange -> updateForm {
                it.copy(title = action.value.take(CommunityRules.TITLE_MAX), titleError = null)
            }
            is CommunityFeedAction.OnAskBodyChange -> updateForm {
                it.copy(body = action.value.take(CommunityRules.BODY_MAX), bodyError = null)
            }
            is CommunityFeedAction.OnAskCommunityChange -> updateForm { it.copy(communitySlug = action.slug) }
            is CommunityFeedAction.OnAskArticleChange -> updateForm {
                it.copy(articleText = action.value.filter(Char::isDigit).take(3), articleError = null)
            }
            is CommunityFeedAction.OnAskAnonymousChange -> updateForm { it.copy(isAnonymous = action.value) }
            CommunityFeedAction.OnAskSubmit -> submitQuestion()

            // Navigation and sharing are handled by CommunityFeedRoute.
            is CommunityFeedAction.OnPostClick,
            is CommunityFeedAction.OnShareClick,
            CommunityFeedAction.OnBookmarksClick,
            CommunityFeedAction.OnSignInClick,
            -> Unit
        }
    }

    // region Loading

    private fun loadCommunities() {
        viewModelScope.launch {
            val result = communityRepository.getCommunities()
            if (result is AsosResult.Success) _uiState.update { it.copy(communities = result.data) }
        }
    }

    private fun load(showSkeleton: Boolean) {
        loadJob?.cancel()
        moreJob?.cancel()
        val state = _uiState.value
        if (state.needsSignInForSort) {
            _uiState.update { it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, posts = emptyList(), hasMore = false, errorMessage = null) }
            return
        }
        loadJob = viewModelScope.launch {
            _uiState.update {
                if (showSkeleton) {
                    it.copy(isLoading = true, errorMessage = null, posts = emptyList(), isLoadingMore = false)
                } else {
                    it.copy(isRefreshing = true, isLoadingMore = false)
                }
            }
            val result = communityRepository.getPosts(
                communitySlug = state.selectedSlug,
                sort = state.sort,
                query = state.query.takeIf { state.isSearchOpen },
                articleNumber = state.articleNumber,
                page = 1,
            )
            when (result) {
                is AsosResult.Success -> {
                    hasLoaded = true
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            posts = result.data.items.distinctBy { post -> post.id },
                            page = result.data.page,
                            hasMore = result.data.hasMore,
                            nowMillis = System.currentTimeMillis(),
                        )
                    }
                }
                is AsosResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (it.posts.isEmpty()) result.message else null,
                    )
                }
            }
        }
    }

    private fun loadMore() {
        val state = _uiState.value
        if (!state.hasMore || state.isLoadingMore || state.isLoading || moreJob?.isActive == true) return
        moreJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val result = communityRepository.getPosts(
                communitySlug = state.selectedSlug,
                sort = state.sort,
                query = state.query.takeIf { state.isSearchOpen },
                articleNumber = state.articleNumber,
                page = state.page + 1,
            )
            when (result) {
                is AsosResult.Success -> _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        posts = (it.posts + result.data.items).distinctBy { post -> post.id },
                        page = result.data.page,
                        hasMore = result.data.hasMore,
                    )
                }
                is AsosResult.Error -> {
                    _uiState.update { it.copy(isLoadingMore = false) }
                    _events.send(CommunityFeedEvent.Message(MSG_LOAD_MORE_FAILED))
                }
            }
        }
    }

    private fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            load(showSkeleton = true)
        }
    }

    // endregion

    // region Votes and bookmarks

    private fun vote(postId: Int, up: Boolean) {
        if (!_uiState.value.isSignedIn) {
            viewModelScope.launch { _events.send(CommunityFeedEvent.RequireSignIn) }
            return
        }
        val before = _uiState.value.posts.firstOrNull { it.id == postId } ?: return
        val target = if (up) 1 else -1
        val newVote = if (before.myVote == target) 0 else target
        replacePost(before.copy(myVote = newVote, upvotes = before.upvotes - before.myVote + newVote))

        viewModelScope.launch {
            when (val result = communityRepository.votePost(postId, newVote)) {
                is AsosResult.Success -> updatePost(postId) {
                    it.copy(upvotes = result.data.upvotes, myVote = result.data.myVote)
                }
                is AsosResult.Error -> {
                    updatePost(postId) { it.copy(upvotes = before.upvotes, myVote = before.myVote) }
                    _events.send(CommunityFeedEvent.Message(result.message))
                }
            }
        }
    }

    private fun toggleSave(postId: Int) {
        if (!_uiState.value.isSignedIn) {
            viewModelScope.launch { _events.send(CommunityFeedEvent.RequireSignIn) }
            return
        }
        val before = _uiState.value.posts.firstOrNull { it.id == postId } ?: return
        val save = !before.isSaved
        updatePost(postId) { it.copy(isSaved = save) }
        viewModelScope.launch {
            val result = if (save) {
                bookmarkRepository.save(BookmarkType.POST, postId)
            } else {
                bookmarkRepository.remove(BookmarkType.POST, postId)
            }
            when (result) {
                is AsosResult.Success -> _events.send(CommunityFeedEvent.Message(if (save) MSG_SAVED else MSG_UNSAVED))
                is AsosResult.Error -> {
                    updatePost(postId) { it.copy(isSaved = before.isSaved) }
                    _events.send(CommunityFeedEvent.Message(result.message))
                }
            }
        }
    }

    private fun replacePost(post: PostSummary) = updatePost(post.id) { post }

    private inline fun updatePost(postId: Int, crossinline change: (PostSummary) -> PostSummary) {
        _uiState.update { state -> state.copy(posts = state.posts.map { if (it.id == postId) change(it) else it }) }
    }

    // endregion

    // region Savol berish

    private fun openAsk(anonymous: Boolean) {
        if (!_uiState.value.isSignedIn) {
            viewModelScope.launch { _events.send(CommunityFeedEvent.RequireSignIn) }
            return
        }
        _uiState.update { state ->
            state.copy(
                askForm = state.askForm?.let { open -> open.copy(isAnonymous = anonymous || open.isAnonymous) }
                    ?: AskQuestionForm(
                        communitySlug = state.selectedSlug,
                        articleText = state.articleNumber?.toString().orEmpty(),
                        isAnonymous = anonymous,
                    ),
            )
        }
    }

    private inline fun updateForm(crossinline change: (AskQuestionForm) -> AskQuestionForm) {
        _uiState.update { state -> state.askForm?.let { state.copy(askForm = change(it)) } ?: state }
    }

    private fun submitQuestion() {
        val form = _uiState.value.askForm ?: return
        if (form.isSending) return
        val title = form.title.trim()
        val body = form.body.trim()
        val article = form.articleText.toIntOrNull()
        val titleError = if (title.length < CommunityRules.TITLE_MIN) MSG_TITLE_SHORT else null
        val bodyError = if (body.length < CommunityRules.BODY_MIN) MSG_BODY_SHORT else null
        val articleError = if (form.articleText.isNotEmpty() && (article == null || article !in 1..MAX_ARTICLE)) MSG_ARTICLE_INVALID else null
        if (titleError != null || bodyError != null || articleError != null) {
            updateForm { it.copy(titleError = titleError, bodyError = bodyError, articleError = articleError) }
            return
        }

        updateForm { it.copy(isSending = true) }
        viewModelScope.launch {
            val result = communityRepository.createPost(
                NewPost(
                    title = title,
                    body = body,
                    communitySlug = form.communitySlug,
                    isAnonymous = form.isAnonymous,
                    articleNumber = article,
                ),
            )
            when (result) {
                is AsosResult.Success -> {
                    _uiState.update { it.copy(askForm = null) }
                    _events.send(CommunityFeedEvent.OpenPost(result.data.summary.id))
                    load(showSkeleton = false)
                }
                is AsosResult.Error -> {
                    updateForm { it.copy(isSending = false) }
                    _events.send(CommunityFeedEvent.Message(result.message))
                }
            }
        }
    }

    // endregion

    internal companion object {
        /** Name of the CommunityRoute field read from the back stack entry. */
        const val ARTICLE_ARG = "articleNumber"
        const val SEARCH_DEBOUNCE_MS = 300L
        const val MAX_ARTICLE = 155

        const val MSG_LOAD_MORE_FAILED = "Davomini yuklab bo‘lmadi. Qayta urinib ko‘ring."
        const val MSG_SAVED = "Muhokama saqlandi"
        const val MSG_UNSAVED = "Saqlanganlardan olib tashlandi"
        const val MSG_TITLE_SHORT = "Savol kamida 10 ta belgidan iborat bo‘lsin."
        const val MSG_BODY_SHORT = "Batafsil matn kamida 20 ta belgidan iborat bo‘lsin."
        const val MSG_ARTICLE_INVALID = "Modda raqami 1 dan 155 gacha bo‘lishi kerak."

        fun initialsFrom(name: String): String? =
            name.trim().split(' ').filter { it.isNotBlank() }.take(2)
                .mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() }
                .joinToString("").ifEmpty { null }
    }
}
