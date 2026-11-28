/*
 * CommunityDto.kt
 * Module: :core:network   ·   Work package: WP-12
 *
 * DTOs for the Hamjamiyat tag of docs/api/openapi.yaml.
 */
package uz.asos.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CommunitiesResponseDto(
    val ok: Boolean = true,
    val items: List<CommunityDto> = emptyList(),
)

@Serializable
data class CommunityDto(
    val id: Int = 0,
    val slug: String = "",
    val title: String = "",
    val description: String? = null,
    val tone: String? = null,
    val memberCount: Int = 0,
    val postCount: Int = 0,
    val isMember: Boolean = false,
)

@Serializable
data class MembershipResponseDto(
    val ok: Boolean = true,
    val isMember: Boolean = false,
    val memberCount: Int = 0,
)

@Serializable
data class PostListResponseDto(
    val ok: Boolean = true,
    val sort: String? = null,
    val items: List<PostBriefDto> = emptyList(),
    val meta: ListMetaDto = ListMetaDto(),
)

@Serializable
data class PostAuthorDto(
    val id: Int? = null,
    val name: String = "Anonim",
    val username: String? = null,
    val initials: String = "",
    val avatarUrl: String? = null,
    val isAnonymous: Boolean = false,
    val isLawyer: Boolean = false,
    val lawyerId: Int? = null,
    val isVerified: Boolean = false,
)

@Serializable
data class PostCommunityRefDto(
    val slug: String = "",
    val title: String = "",
    val tone: String? = null,
)

@Serializable
data class BestAnswerDto(
    val id: Int = 0,
    val excerpt: String = "",
    val isLawyer: Boolean = false,
    val authorName: String = "",
)

/** PostBrief; GET /v1/posts/{id} returns the same fields plus body, isMine, disclaimer, comments. */
@Serializable
data class PostBriefDto(
    val id: Int = 0,
    val title: String = "",
    val excerpt: String? = null,
    val tags: List<String> = emptyList(),
    val upvotes: Int = 0,
    val commentCount: Int = 0,
    val status: String = "open",
    val createdAt: String? = null,
    val author: PostAuthorDto = PostAuthorDto(),
    val community: PostCommunityRefDto? = null,
    val article: ArticleRefDto? = null,
    val bestAnswer: BestAnswerDto? = null,
    val myVote: Int = 0,
    val isSaved: Boolean = false,
    // Post (detail) only:
    val body: String? = null,
    val isMine: Boolean = false,
    val disclaimer: String? = null,
    val comments: List<CommentDto> = emptyList(),
)

@Serializable
data class PostResponseDto(
    val ok: Boolean = true,
    val post: PostBriefDto = PostBriefDto(),
)

@Serializable
data class CommentLawyerDto(
    val specialties: List<String> = emptyList(),
    val years: Int? = null,
)

@Serializable
data class CommentDto(
    val id: Int = 0,
    val parentId: Int? = null,
    val body: String = "",
    val isDeleted: Boolean = false,
    val upvotes: Int = 0,
    val isBest: Boolean = false,
    val isLawyer: Boolean = false,
    val lawyer: CommentLawyerDto? = null,
    val replyCount: Int = 0,
    val createdAt: String? = null,
    val author: PostAuthorDto = PostAuthorDto(),
    val article: ArticleRefDto? = null,
    val isMine: Boolean = false,
    val replies: List<CommentDto> = emptyList(),
)

@Serializable
data class CommentResponseDto(
    val ok: Boolean = true,
    val comment: CommentDto = CommentDto(),
)

@Serializable
data class VoteRequestDto(val value: Int)

@Serializable
data class VoteResponseDto(
    val ok: Boolean = true,
    val upvotes: Int = 0,
    val myVote: Int = 0,
)

/** Body of POST /v1/posts. Null fields are left out. */
@Serializable
data class CreatePostRequestDto(
    val title: String,
    val body: String,
    val community: String? = null,
    val isAnonymous: Boolean = false,
    val articleNumber: Int? = null,
    val tags: List<String>? = null,
)

/** Body of POST /v1/posts/{id}/comments. */
@Serializable
data class CreateCommentRequestDto(
    val body: String,
    val parentId: Int? = null,
    val isAnonymous: Boolean = false,
)
