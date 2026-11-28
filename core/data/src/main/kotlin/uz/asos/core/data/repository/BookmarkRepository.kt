package uz.asos.core.data.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.Bookmark
import uz.asos.core.model.user.BookmarkType

interface BookmarkRepository {

    suspend fun getBookmarks(type: BookmarkType): AsosResult<List<Bookmark>>

    suspend fun saveArticle(articleId: Int): AsosResult<Unit>

    /** Kazus raqami bo'yicha saqlaydi (server `caseNumber` ni o'zi id ga aylantiradi). */
    suspend fun saveCase(caseNumber: Int): AsosResult<Unit>

    suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit>
}
