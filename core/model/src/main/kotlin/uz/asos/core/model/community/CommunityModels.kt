/*
 * CommunityModels.kt
 * Module: :core:model   ·   Work package: WP-12
 *
 * Hamjamiyat (feed) and Muhokama (one discussion). OpenAPI schemas: Community, PostBrief, Post,
 * Comment, Author.
 */
package uz.asos.core.model.community

import uz.asos.core.model.constitution.ArticleRef

/** A topic community (Uy-joy, Ta’lim, …). */
data class Community(
    val id: Int,
    val slug: String,
    val title: String,
    val description: String?,
    val tone: String?,
    val memberCount: Int,
    val postCount: Int,
    val isMember: Boolean,
)

/** Feed order. [apiValue] is the `sort` query value. */
enum class PostSort(val apiValue: String) {
    POPULAR("popular"),
    NEW("new"),
    UNANSWERED("unanswered"),
    /** Needs a token. */
    SUBSCRIPTIONS("subscriptions"),
}

enum class CommentSort(val apiValue: String) { BEST("best"), NEW("new") }

/** open | awaiting_lawyer | answered */
enum class PostStatus(val apiValue: String) {
    OPEN("open"),
    AWAITING_LAWYER("awaiting_lawyer"),
    ANSWERED("answered"),
    ;

    companion object {
        fun fromApi(value: String?): PostStatus = entries.firstOrNull { it.apiValue == value } ?: OPEN
    }
}

/** Anonymous authors have no id and the name "Anonim". */
data class PostAuthor(
    val id: Int?,
    val name: String,
    val initials: String,
    val isAnonymous: Boolean,
    val isLawyer: Boolean,
    val lawyerId: Int?,
    val isVerified: Boolean,
)

data class CommunityRef(
    val slug: String,
    val title: String,
    val tone: String?,
)

data class BestAnswer(
    val id: Int,
    val excerpt: String,
    val isLawyer: Boolean,
    val authorName: String,
)

/** One row of the feed (PostBrief). */
data class PostSummary(
    val id: Int,
    val title: String,
    val excerpt: String?,
    val tags: List<String>,
    val upvotes: Int,
    val commentCount: Int,
    val status: PostStatus,
    /** UTC "YYYY-MM-DD HH:MM:SS". */
    val createdAt: String?,
    val author: PostAuthor,
    val community: CommunityRef?,
    val article: ArticleRef?,
    val bestAnswer: BestAnswer?,
    /** -1, 0 or 1. */
    val myVote: Int,
    val isSaved: Boolean,
)

data class PostPage(
    val items: List<PostSummary>,
    val page: Int,
    val hasMore: Boolean,
)

/** GET /v1/posts/{id}. */
data class PostDetail(
    val summary: PostSummary,
    val body: String,
    val isMine: Boolean,
    val disclaimer: String?,
    val comments: List<Comment>,
)

data class Comment(
    val id: Int,
    val parentId: Int?,
    val body: String,
    val isDeleted: Boolean,
    val upvotes: Int,
    val isBest: Boolean,
    val isLawyer: Boolean,
    val lawyerSpecialties: List<String>,
    val createdAt: String?,
    val author: PostAuthor,
    val article: ArticleRef?,
    val isMine: Boolean,
    /** Second level only; deeper replies are moved up by the server. */
    val replies: List<Comment>,
    val replyCount: Int,
)

/** POST /v1/posts/{id}/vote and /v1/comments/{id}/vote. */
data class VoteResult(val upvotes: Int, val myVote: Int)

/** POST /v1/communities/{slug}/join (and DELETE). */
data class MembershipResult(val isMember: Boolean, val memberCount: Int)

/** Body of "Savol berish". */
data class NewPost(
    val title: String,
    val body: String,
    val communitySlug: String?,
    val isAnonymous: Boolean,
    val articleNumber: Int?,
)

object CommunityRules {
    const val TITLE_MIN = 10
    const val TITLE_MAX = 255
    const val BODY_MIN = 20
    const val BODY_MAX = 8000
    const val COMMENT_MIN = 2
    const val COMMENT_MAX = 4000
}
