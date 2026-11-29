package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.mapper.asModel
import uz.asos.core.data.repository.SearchRepository
import uz.asos.core.model.search.SearchResults
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.SearchApi
import javax.inject.Inject

internal class DefaultSearchRepository @Inject constructor(
    private val searchApi: SearchApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : SearchRepository {

    override suspend fun search(query: String): AsosResult<SearchResults> =
        withContext(ioDispatcher) {
            val trimmed = query.trim()
            if (trimmed.length < SearchRepository.MIN_QUERY_LENGTH) {
                return@withContext AsosResult.Success(SearchResults(query = trimmed))
            }
            apiCaller.call { searchApi.search(query = trimmed, limit = LIMIT) }
                .mapSuccess { it.asModel() }
        }

    private companion object {
        const val LIMIT = 12
    }
}
