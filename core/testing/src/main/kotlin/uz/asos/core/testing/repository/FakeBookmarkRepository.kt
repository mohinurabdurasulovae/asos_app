package uz.asos.core.testing.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.Bookmark
import uz.asos.core.model.user.BookmarkType

class FakeBookmarkRepository : BookmarkRepository {

    var result: AsosResult<Unit> = AsosResult.Success(Unit)
    val savedArticleIds = mutableListOf<Int>()
    val savedCaseNumbers = mutableListOf<Int>()
    val removed = mutableListOf<Pair<BookmarkType, Int>>()

    var bookmarks: AsosResult<List<Bookmark>> = AsosResult.Success(emptyList())

    override suspend fun getBookmarks(type: BookmarkType): AsosResult<List<Bookmark>> = bookmarks

    override suspend fun saveArticle(articleId: Int): AsosResult<Unit> {
        savedArticleIds += articleId
        return result
    }

    override suspend fun saveCase(caseNumber: Int): AsosResult<Unit> {
        savedCaseNumbers += caseNumber
        return result
    }

    override suspend fun remove(type: BookmarkType, id: Int): AsosResult<Unit> {
        removed += type to id
        return result
    }
}
