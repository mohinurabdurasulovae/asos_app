package uz.asos.core.model.search

/** Birlashgan qidiruv natijasi: moddalar, atamalar va muhokamalar. */
data class SearchResults(
    val query: String = "",
    val articles: List<SearchArticle> = emptyList(),
    val terms: List<SearchTerm> = emptyList(),
    val posts: List<SearchPost> = emptyList(),
) {
    val isEmpty: Boolean get() = articles.isEmpty() && terms.isEmpty() && posts.isEmpty()

    val total: Int get() = articles.size + terms.size + posts.size
}

data class SearchArticle(
    val number: Int,
    val title: String,
    val slug: String,
)

data class SearchTerm(
    val slug: String,
    val term: String,
    val shortDefinition: String,
)

data class SearchPost(
    val id: Int,
    val title: String,
    val upvotes: Int,
    val commentCount: Int,
)
