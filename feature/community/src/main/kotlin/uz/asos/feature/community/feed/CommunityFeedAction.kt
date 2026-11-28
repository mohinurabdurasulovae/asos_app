/*
 * CommunityFeedAction.kt
 * Module: :feature:community   ·   Work package: WP-12
 */
package uz.asos.feature.community.feed

import uz.asos.core.model.community.PostSort

sealed interface CommunityFeedAction {
    // Loading
    data object OnRetry : CommunityFeedAction
    data object OnResume : CommunityFeedAction
    data object OnLoadMore : CommunityFeedAction

    // Filters
    data class OnCommunityClick(val slug: String?) : CommunityFeedAction
    data class OnSortClick(val sort: PostSort) : CommunityFeedAction
    data object OnSearchToggle : CommunityFeedAction
    data class OnQueryChange(val query: String) : CommunityFeedAction
    data object OnClearArticleFilter : CommunityFeedAction

    // Post card
    data class OnPostClick(val postId: Int) : CommunityFeedAction
    data class OnUpvote(val postId: Int) : CommunityFeedAction
    data class OnDownvote(val postId: Int) : CommunityFeedAction
    data class OnSaveClick(val postId: Int) : CommunityFeedAction
    data class OnShareClick(val postId: Int) : CommunityFeedAction

    // Navigation (handled by the route)
    data object OnBookmarksClick : CommunityFeedAction
    data object OnSignInClick : CommunityFeedAction

    // Savol berish
    data class OnAskClick(val anonymous: Boolean = false) : CommunityFeedAction
    data object OnAskDismiss : CommunityFeedAction
    data class OnAskTitleChange(val value: String) : CommunityFeedAction
    data class OnAskBodyChange(val value: String) : CommunityFeedAction
    data class OnAskCommunityChange(val slug: String?) : CommunityFeedAction
    data class OnAskArticleChange(val value: String) : CommunityFeedAction
    data class OnAskAnonymousChange(val value: Boolean) : CommunityFeedAction
    data object OnAskSubmit : CommunityFeedAction
}
