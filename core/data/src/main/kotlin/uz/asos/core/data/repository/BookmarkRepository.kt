package uz.asos.core.data.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.SavedPage

interface BookmarkRepository {


    suspend fun saveArticle(articleId: Int): AsosResult<Unit>

    /** Kazus raqami bo'yicha saqlaydi (server `caseNumber` ni o'zi id ga aylantiradi). */
    suspend fun saveCase(caseNumber: Int): AsosResult<Unit>

    suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit>

    // ------------------------------------------------------------------ WP-11

    /** POST /v1/me/bookmarks { kind: "article", articleNumber } (e.g. Kun moddasi on Home). */
    suspend fun saveArticleNumber(number: Int): AsosResult<Unit>

    /** POST /v1/me/bookmarks { kind, targetId } — e.g. a post in Hamjamiyat (WP-12). */
    suspend fun save(type: BookmarkType, targetId: Int): AsosResult<Unit>

    /** GET /v1/me/bookmarks?kind=… — the Saqlanganlar list for one kind. */
    suspend fun list(type: BookmarkType, page: Int = 1): AsosResult<SavedPage>
}
