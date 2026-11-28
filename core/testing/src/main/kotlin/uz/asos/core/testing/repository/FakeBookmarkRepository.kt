/*
 * FakeBookmarkRepository.kt
 * Module: :core:testing   ·   Work package: WP-02
 *
 * In-memory fake of BookmarkRepository. [result] is returned by every call.
 */
package uz.asos.core.testing.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.SavedPage
import uz.asos.core.testing.data.ProfileSampleData

class FakeBookmarkRepository : BookmarkRepository {

    var result: AsosResult<Unit> = AsosResult.Success(Unit)
    val savedArticleIds = mutableListOf<Int>()
    val removed = mutableListOf<Pair<BookmarkType, Int>>()

    override suspend fun saveArticle(articleId: Int): AsosResult<Unit> {
        savedArticleIds += articleId
        return result
    }

    override suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit> {
        removed += type to id
        return result
    }

    // ------------------------------------------------------------------ WP-11

    val savedArticleNumbers = mutableListOf<Int>()

    /** Saqlanganlar per kind. */
    var lists: MutableMap<BookmarkType, AsosResult<SavedPage>> = mutableMapOf(
        BookmarkType.ARTICLE to AsosResult.Success(ProfileSampleData.savedArticles),
    )

    override suspend fun saveArticleNumber(number: Int): AsosResult<Unit> {
        savedArticleNumbers += number
        return result
    }

    val saved = mutableListOf<Pair<BookmarkType, Int>>()

    override suspend fun save(type: BookmarkType, targetId: Int): AsosResult<Unit> {
        saved += type to targetId
        return result
    }

    override suspend fun list(type: BookmarkType, page: Int): AsosResult<SavedPage> =
        lists[type] ?: AsosResult.Success(SavedPage(items = emptyList(), counts = ProfileSampleData.bookmarkCounts, hasMore = false))
}
