package uz.asos.feature.search

import uz.asos.core.model.search.SearchResults

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val results: SearchResults = SearchResults(),
) {
    /** So'rov hali yozilmagan — maslahatlarni ko'rsatamiz. */
    val isIdle: Boolean get() = query.trim().length < MIN_QUERY_LENGTH

    val showEmpty: Boolean get() = !isIdle && !isLoading && errorMessage == null && results.isEmpty

    companion object {
        const val MIN_QUERY_LENGTH = 2
        const val QUERY_MAX_LENGTH = 120

        val SUGGESTIONS = listOf("mehnat", "ta’lim", "uy-joy", "sud", "shaxsiy hayot")
    }
}
