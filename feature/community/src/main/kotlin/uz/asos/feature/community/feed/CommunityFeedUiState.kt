/*
 * CommunityFeedUiState.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Hamjamiyat (design artboard: Hamjamiyat.dc.html)
 */
package uz.asos.feature.community.feed

import androidx.compose.runtime.Immutable
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.community.PostSummary

@Immutable
data class CommunityFeedUiState(
    val communities: List<Community> = emptyList(),
    /** null = "Barchasi". */
    val selectedSlug: String? = null,
    val sort: PostSort = PostSort.POPULAR,
    /** Set when opened from an article ("31-modda bo‘yicha"). */
    val articleNumber: Int? = null,
    val isSearchOpen: Boolean = false,
    val query: String = "",
    val posts: List<PostSummary> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val page: Int = 1,
    /** Full-screen error; only shown when there is nothing to display. */
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false,
    val userInitials: String? = null,
    /** Clock used for "2 soat"; refreshed on every load. */
    val nowMillis: Long = System.currentTimeMillis(),
    /** "Savol berish" sheet; null = closed. */
    val askForm: AskQuestionForm? = null,
) {
    /** Obunalar needs a token: guests see a sign-in prompt instead of posts. */
    val needsSignInForSort: Boolean get() = sort == PostSort.SUBSCRIPTIONS && !isSignedIn
}

@Immutable
data class AskQuestionForm(
    val title: String = "",
    val body: String = "",
    val communitySlug: String? = null,
    val articleText: String = "",
    val isAnonymous: Boolean = false,
    val isSending: Boolean = false,
    val titleError: String? = null,
    val bodyError: String? = null,
    val articleError: String? = null,
) {
    val canSubmit: Boolean get() = !isSending && title.isNotBlank() && body.isNotBlank()
}

/** One-off effects for the route. */
sealed interface CommunityFeedEvent {
    data class Message(val text: String) : CommunityFeedEvent
    data class OpenPost(val postId: Int) : CommunityFeedEvent
    data object RequireSignIn : CommunityFeedEvent
}
