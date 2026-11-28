/*
 * HomeAction.kt
 * Module: :feature:home   ·   Work package: WP-11
 *
 * Everything the user can do on Bosh sahifa. Navigation actions are handled by HomeRoute.
 */
package uz.asos.feature.home

sealed interface HomeAction {
    data object OnRetry : HomeAction
    data object OnResume : HomeAction

    data object OnProfileClick : HomeAction
    data object OnNotificationsClick : HomeAction
    data object OnSearchClick : HomeAction

    data class OnArticleClick(val number: Int) : HomeAction
    data object OnSaveArticleOfDay : HomeAction

    data object OnAllTopicsClick : HomeAction
    data class OnTopicClick(val slug: String) : HomeAction

    data object OnAllContinueClick : HomeAction
    data class OnCaseClick(val key: String) : HomeAction

    data class OnDailyOptionClick(val optionId: Int) : HomeAction

    data object OnLegalHelpClick : HomeAction
    data class OnDictionaryClick(val termSlug: String) : HomeAction
    data object OnAiClick : HomeAction

    data object OnAllPostsClick : HomeAction
    data class OnPostClick(val postId: Int) : HomeAction

    data object OnSignInClick : HomeAction
}
