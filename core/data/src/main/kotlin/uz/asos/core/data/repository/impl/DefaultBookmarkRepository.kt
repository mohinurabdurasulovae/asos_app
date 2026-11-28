package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.Bookmark
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.UserApi
import uz.asos.core.network.dto.BookmarkRequestDto
import javax.inject.Inject

internal class DefaultBookmarkRepository @Inject constructor(
    private val userApi: UserApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : BookmarkRepository {

    override suspend fun getBookmarks(type: BookmarkType): AsosResult<List<Bookmark>> =
        withContext(ioDispatcher) {
            apiCaller.call { userApi.getBookmarks(kind = type.apiValue) }
                .mapSuccess { response ->
                    response.items.map { item ->
                        Bookmark(
                            id = item.id,
                            type = BookmarkType.entries
                                .firstOrNull { it.apiValue == item.kind } ?: type,
                            number = item.number,
                            /* Modda uchun `title`, atama uchun `term` keladi. */
                            title = item.title
                                ?: item.term
                                ?: item.number?.let { number -> "$number-modda" }
                                ?: "",
                            subtitle = item.teaser
                                ?: item.shortDef
                                ?: item.excerpt
                                ?: "",
                        )
                    }
                }
        }

    override suspend fun saveArticle(articleId: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call {
            userApi.addBookmark(
                BookmarkRequestDto(kind = BookmarkType.ARTICLE.apiValue, targetId = articleId),
            )
        }.mapSuccess { }
    }

    override suspend fun saveCase(caseNumber: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call {
            userApi.addBookmark(
                BookmarkRequestDto(kind = BookmarkType.CASE.apiValue, caseNumber = caseNumber),
            )
        }.mapSuccess { }
    }

    override suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit> = withContext(ioDispatcher) {
        apiCaller.call { userApi.removeBookmark(kind = type.apiValue, id = id) }.mapSuccess { }
    }
}
