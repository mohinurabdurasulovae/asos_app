/*
 * DefaultBookmarkRepository.kt
 * Module: :core:data   ·   Work package: WP-02
 *
 * Network implementation of BookmarkRepository.
 */
package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.data.mapper.asSavedPage
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.SavedPage
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.UserApi
import uz.asos.core.network.dto.BookmarkRequestDto
import javax.inject.Inject

internal class DefaultBookmarkRepository @Inject constructor(
    private val userApi: UserApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : BookmarkRepository {

    override suspend fun saveArticle(articleId: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call {
            userApi.addBookmark(
                BookmarkRequestDto(kind = BookmarkType.ARTICLE.apiValue, targetId = articleId),
            )
        }.mapSuccess { }
    }

    override suspend fun saveCase(caseNumber: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call {
            userApi.addBookmark(BookmarkRequestDto(kind = BookmarkType.CASE.apiValue, caseNumber = caseNumber))
        }.mapSuccess { }
    }

    override suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call { userApi.removeBookmark(kind = type.apiValue, id = id) }.mapSuccess { }
    }

    override suspend fun saveArticleNumber(number: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call {
            userApi.addBookmark(BookmarkRequestDto(kind = BookmarkType.ARTICLE.apiValue, articleNumber = number))
        }.mapSuccess { }
    }

    override suspend fun save(type: BookmarkType, targetId: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call { userApi.addBookmark(BookmarkRequestDto(kind = type.apiValue, targetId = targetId)) }.mapSuccess { }
    }

    override suspend fun list(type: BookmarkType, page: Int): AsosResult<SavedPage> = withContext(ioDispatcher) {
        apiCaller.call { userApi.getBookmarks(kind = type.apiValue, page = page) }
            .mapSuccess { it.asSavedPage(type) }
    }
}
