/*
 * SavedViewModel.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Saqlanganlar
 *
 * API used (through BookmarkRepository):
 *  - GET    /v1/me/bookmarks?kind=…        the list for one kind (token required)
 *  - DELETE /v1/me/bookmarks/{kind}/{id}   "olib tashlash" (optimistic, rolled back on error)
 */
package uz.asos.feature.profile.saved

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
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.BookmarkType
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SavedUiState(selected = BookmarkType.fromApi(savedStateHandle.get<String>(KIND_ARG)) ?: BookmarkType.ARTICLE),
    )
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    private val _events = Channel<SavedEvent>(Channel.BUFFERED)
    val events: Flow<SavedEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.isSignedIn.collect { signedIn ->
                _uiState.update { it.copy(isSignedIn = signedIn) }
                if (signedIn) load() else _uiState.update { it.copy(isLoading = false, items = emptyList()) }
            }
        }
    }

    fun onAction(action: SavedAction) {
        when (action) {
            is SavedAction.OnTabSelect -> if (action.type != _uiState.value.selected) {
                _uiState.update { it.copy(selected = action.type, items = emptyList()) }
                load()
            }
            is SavedAction.OnRemove -> remove(action.item)
            SavedAction.OnRetry -> load()
            is SavedAction.OnItemClick, SavedAction.OnBack, SavedAction.OnSignIn -> Unit // navigation
        }
    }

    private fun load() {
        if (!_uiState.value.isSignedIn) return
        val type = _uiState.value.selected
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = bookmarkRepository.list(type)) {
                is AsosResult.Success -> _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        counts = if (result.data.counts.isEmpty()) state.counts else result.data.counts,
                        items = result.data.items.map {
                            SavedItemUi(
                                type = it.type,
                                id = it.id,
                                number = it.number,
                                slug = it.slug,
                                title = UzbekFormatters.display(it.title),
                                subtitle = it.subtitle?.let(UzbekFormatters::display),
                            )
                        },
                    )
                }
                is AsosResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    private fun remove(item: SavedItemUi) {
        val before = _uiState.value
        _uiState.update { state ->
            state.copy(
                items = state.items.filterNot { it.id == item.id },
                counts = state.counts + (item.type to ((state.counts[item.type] ?: 1) - 1).coerceAtLeast(0)),
            )
        }
        viewModelScope.launch {
            when (val result = bookmarkRepository.remove(item.type, item.id)) {
                is AsosResult.Success -> Unit
                is AsosResult.Error -> {
                    _uiState.update { it.copy(items = before.items, counts = before.counts) }
                    _events.send(SavedEvent.Message(result.message))
                }
            }
        }
    }

    companion object {
        /** Name of the BookmarksRoute field (core:navigation). */
        internal const val KIND_ARG = "kind"
    }
}
