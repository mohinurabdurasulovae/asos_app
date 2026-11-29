package uz.asos.feature.search

sealed interface SearchAction {
    data class OnQueryChange(val query: String) : SearchAction
    data object OnQueryClear : SearchAction
    data object OnRetry : SearchAction
    data object OnBackClick : SearchAction
    data class OnArticleClick(val number: Int) : SearchAction
    data class OnTermClick(val slug: String) : SearchAction
    data class OnPostClick(val postId: Int) : SearchAction
}
