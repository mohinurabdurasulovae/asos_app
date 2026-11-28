/*
 * PostDetailAction.kt
 * Module: :feature:community   ·   Work package: WP-12
 */
package uz.asos.feature.community.post

sealed interface PostDetailAction {
    data object OnRetry : PostDetailAction
    data object OnResume : PostDetailAction

    // Top bar and post
    data object OnJoinClick : PostDetailAction
    data object OnUpvote : PostDetailAction
    data object OnDownvote : PostDetailAction
    data object OnSaveClick : PostDetailAction
    data object OnCommentSortToggle : PostDetailAction

    // Comments
    data class OnCommentUpvote(val commentId: Int) : PostDetailAction
    data class OnReplyClick(val commentId: Int, val authorName: String) : PostDetailAction
    data class OnToggleReplies(val commentId: Int) : PostDetailAction

    // Composer
    data class OnReplyTextChange(val text: String) : PostDetailAction
    data class OnReplyAnonymousChange(val value: Boolean) : PostDetailAction
    data object OnCancelReply : PostDetailAction
    data object OnSendReply : PostDetailAction

    // Navigation and sharing (handled by the route)
    data object OnBack : PostDetailAction
    data object OnShareClick : PostDetailAction
    data class OnArticleClick(val number: Int) : PostDetailAction
    data object OnLegalHelpClick : PostDetailAction
    data object OnSignInClick : PostDetailAction
}
