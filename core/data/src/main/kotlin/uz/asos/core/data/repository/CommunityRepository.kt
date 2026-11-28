/*
 * CommunityRepository.kt
 * Module: :core:data   ·   Work package: WP-12
 *
 * Hamjamiyat: communities, posts, comments, votes. Feature ViewModels depend on this interface.
 * Reading works for guests; joining, voting, posting and commenting need a token.
 */
package uz.asos.core.data.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.CommentSort
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.MembershipResult
import uz.asos.core.model.community.NewPost
import uz.asos.core.model.community.PostDetail
import uz.asos.core.model.community.PostPage
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.community.VoteResult

interface CommunityRepository {

    /** GET /v1/communities */
    suspend fun getCommunities(): AsosResult<List<Community>>

    /** POST (join) or DELETE (leave) /v1/communities/{slug}/join */
    suspend fun setMembership(slug: String, join: Boolean): AsosResult<MembershipResult>

    /** GET /v1/posts. [communitySlug] null = all communities. */
    suspend fun getPosts(
        communitySlug: String?,
        sort: PostSort,
        query: String? = null,
        articleNumber: Int? = null,
        page: Int = 1,
    ): AsosResult<PostPage>

    /** GET /v1/posts/{id} with the comment tree. */
    suspend fun getPost(postId: Int, commentSort: CommentSort = CommentSort.BEST): AsosResult<PostDetail>

    /** POST /v1/posts — returns the new post. */
    suspend fun createPost(post: NewPost): AsosResult<PostDetail>

    /** POST /v1/posts/{id}/vote. [value]: 1, -1, or 0 to remove. */
    suspend fun votePost(postId: Int, value: Int): AsosResult<VoteResult>

    /** POST /v1/posts/{id}/comments. [parentId] = comment being answered. */
    suspend fun addComment(postId: Int, body: String, parentId: Int?, isAnonymous: Boolean): AsosResult<Comment>

    /** POST /v1/comments/{id}/vote */
    suspend fun voteComment(commentId: Int, value: Int): AsosResult<VoteResult>
}
