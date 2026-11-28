package uz.asos.core.data.mapper

import uz.asos.core.model.search.SearchArticle
import uz.asos.core.model.search.SearchPost
import uz.asos.core.model.search.SearchResults
import uz.asos.core.model.search.SearchTerm
import uz.asos.core.network.dto.SearchArticleDto
import uz.asos.core.network.dto.SearchPostDto
import uz.asos.core.network.dto.SearchResponseDto
import uz.asos.core.network.dto.SearchTermDto

internal fun SearchResponseDto.asModel() = SearchResults(
    query = query,
    articles = articles.map { it.asModel() },
    terms = terms.map { it.asModel() },
    posts = posts.map { it.asModel() },
)

internal fun SearchArticleDto.asModel() = SearchArticle(
    number = number,
    title = title,
    slug = slug,
)

internal fun SearchTermDto.asModel() = SearchTerm(
    slug = slug,
    term = term,
    shortDefinition = shortDef,
)

internal fun SearchPostDto.asModel() = SearchPost(
    id = id,
    title = title,
    upvotes = upvotes,
    commentCount = commentCount,
)
