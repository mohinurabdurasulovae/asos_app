package uz.asos.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val ok: Boolean = true,
    val query: String = "",
    val articles: List<SearchArticleDto> = emptyList(),
    val terms: List<SearchTermDto> = emptyList(),
    val posts: List<SearchPostDto> = emptyList(),
)

@Serializable
data class SearchArticleDto(
    val number: Int = 0,
    val title: String = "",
    val slug: String = "",
)

@Serializable
data class SearchTermDto(
    val slug: String = "",
    val term: String = "",
    val shortDef: String = "",
)

@Serializable
data class SearchPostDto(
    val id: Int = 0,
    val title: String = "",
    val upvotes: Int = 0,
    val commentCount: Int = 0,
)
