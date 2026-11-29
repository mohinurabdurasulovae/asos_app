package uz.asos.core.data.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.search.SearchResults

interface SearchRepository {

    /** So'rov kamida ikki belgidan iborat bo'lishi kerak (server shart qo'yadi). */
    suspend fun search(query: String): AsosResult<SearchResults>

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
