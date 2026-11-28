/*
 * SavedUiState.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Saqlanganlar (opened from Profil → Saqlanganlar)
 */
package uz.asos.feature.profile.saved

import uz.asos.core.model.user.BookmarkType

data class SavedUiState(
    val selected: BookmarkType = BookmarkType.ARTICLE,
    val counts: Map<BookmarkType, Int> = emptyMap(),
    val isSignedIn: Boolean = true,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val items: List<SavedItemUi> = emptyList(),
)

data class SavedItemUi(
    val type: BookmarkType,
    val id: Int,
    val number: Int?,
    val slug: String?,
    val title: String,
    val subtitle: String?,
)

sealed interface SavedAction {
    data class OnTabSelect(val type: BookmarkType) : SavedAction
    data class OnItemClick(val item: SavedItemUi) : SavedAction
    data class OnRemove(val item: SavedItemUi) : SavedAction
    data object OnRetry : SavedAction
    data object OnBack : SavedAction
    data object OnSignIn : SavedAction
}

sealed interface SavedEvent {
    data class Message(val text: String) : SavedEvent
}
