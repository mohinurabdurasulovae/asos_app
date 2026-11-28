package uz.asos.feature.profile.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.Bookmark
import uz.asos.core.model.user.BookmarkType
import javax.inject.Inject

data class SavedUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedType: BookmarkType = BookmarkType.ARTICLE,
    val items: List<Bookmark> = emptyList(),
) {
    val isEmpty: Boolean get() = items.isEmpty()
}

sealed interface SavedAction {
    data class OnTypeSelect(val type: BookmarkType) : SavedAction
    data class OnItemClick(val bookmark: Bookmark) : SavedAction
    data class OnRemoveClick(val bookmark: Bookmark) : SavedAction
    data object OnRetry : SavedAction
    data object OnBackClick : SavedAction
}

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onAction(action: SavedAction) {
        when (action) {
            is SavedAction.OnTypeSelect -> {
                if (action.type != _uiState.value.selectedType) {
                    _uiState.update { it.copy(selectedType = action.type, items = emptyList()) }
                    load()
                }
            }
            is SavedAction.OnRemoveClick -> remove(action.bookmark)
            SavedAction.OnRetry -> load()
            is SavedAction.OnItemClick,
            SavedAction.OnBackClick,
            -> Unit
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = bookmarkRepository.getBookmarks(_uiState.value.selectedType)) {
                is AsosResult.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data, errorMessage = null)
                }
                is AsosResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun remove(bookmark: Bookmark) {
        /* Ro'yxatdan darhol olib tashlaymiz; server rad etsa, qaytaramiz. */
        val previous = _uiState.value.items
        _uiState.update { state -> state.copy(items = state.items.filterNot { it.id == bookmark.id }) }
        viewModelScope.launch {
            val result = bookmarkRepository.remove(bookmark.type, bookmark.id)
            if (result is AsosResult.Error) {
                _uiState.update { it.copy(items = previous, errorMessage = result.message) }
            }
        }
    }
}
