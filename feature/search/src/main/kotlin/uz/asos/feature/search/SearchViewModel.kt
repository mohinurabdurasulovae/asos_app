package uz.asos.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.SearchRepository
import uz.asos.core.model.search.SearchResults
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnQueryChange -> onQueryChange(action.query)
            SearchAction.OnQueryClear -> onQueryChange("")
            SearchAction.OnRetry -> runSearch(immediate = true)
            SearchAction.OnBackClick,
            is SearchAction.OnArticleClick,
            is SearchAction.OnTermClick,
            is SearchAction.OnPostClick,
            -> Unit
        }
    }

    private fun onQueryChange(input: String) {
        val query = input.take(SearchUiState.QUERY_MAX_LENGTH)
        _uiState.update { it.copy(query = query, errorMessage = null) }
        runSearch()
    }

    /** Har bir harfda so'rov yubormaslik uchun kichik kutish. */
    private fun runSearch(immediate: Boolean = false) {
        searchJob?.cancel()
        val query = _uiState.value.query.trim()
        if (query.length < SearchUiState.MIN_QUERY_LENGTH) {
            _uiState.update { it.copy(isLoading = false, results = SearchResults()) }
            return
        }
        searchJob = viewModelScope.launch {
            if (!immediate) delay(DEBOUNCE_MILLIS)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = searchRepository.search(query)) {
                is AsosResult.Success -> _uiState.update {
                    /* Javob kechikib kelgan bo'lsa va so'rov o'zgargan bo'lsa, tashlaymiz. */
                    if (it.query.trim() != query) it else {
                        it.copy(isLoading = false, results = result.data, errorMessage = null)
                    }
                }
                is AsosResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 300L
    }
}
