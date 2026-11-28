/*
 * FakeCommunityRepository.kt
 * Module: :core:testing   ·   Work package: WP-12
 *
 * In-memory fake of CommunityRepository. Results can be swapped per test; calls are recorded.
 */
package uz.asos.core.testing.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.CommunityRepository
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.CommentSort
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.MembershipResult
import uz.asos.core.model.community.NewPost
import uz.asos.core.model.community.PostDetail
import uz.asos.core.model.community.PostPage
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.community.VoteResult
import uz.asos.core.testing.data.CommunitySampleData

class FakeCommunityRepository : CommunityRepository {

    var communitiesResult: AsosResult<List<Community>> = AsosResult.Success(CommunitySampleData.communities)
    var postsResult: AsosResult<PostPage> = AsosResult.Success(CommunitySampleData.page)
    var postResult: AsosResult<PostDetail> = AsosResult.Success(CommunitySampleData.detail)
    var voteError: AsosResult.Error? = null
    var commentError: AsosResult.Error? = null
    var createResult: AsosResult<PostDetail>? = null

    data class PostsCall(val community: String?, val sort: PostSort, val query: String?, val articleNumber: Int?, val page: Int)

    val postsCalls = mutableListOf<PostsCall>()
    val postVotes = mutableListOf<Pair<Int, Int>>()
    val commentVotes = mutableListOf<Pair<Int, Int>>()
    val addedComments = mutableListOf<Triple<String, Int?, Boolean>>()
    val createdPosts = mutableListOf<NewPost>()
    val membershipCalls = mutableListOf<Pair<String, Boolean>>()
    val commentSorts = mutableListOf<CommentSort>()

    override suspend fun getCommunities(): AsosResult<List<Community>> = communitiesResult

    override suspend fun setMembership(slug: String, join: Boolean): AsosResult<MembershipResult> {
        membershipCalls += slug to join
        val base = CommunitySampleData.communities.first { it.slug == slug }.memberCount
        return AsosResult.Success(MembershipResult(isMember = join, memberCount = if (join) base + 1 else base))
    }

    override suspend fun getPosts(
        communitySlug: String?,
        sort: PostSort,
        query: String?,
        articleNumber: Int?,
        page: Int,
    ): AsosResult<PostPage> {
        postsCalls += PostsCall(communitySlug, sort, query, articleNumber, page)
        return postsResult
    }

    override suspend fun getPost(postId: Int, commentSort: CommentSort): AsosResult<PostDetail> {
        commentSorts += commentSort
        return postResult
    }

    override suspend fun createPost(post: NewPost): AsosResult<PostDetail> {
        createdPosts += post
        return createResult ?: AsosResult.Success(
            CommunitySampleData.detail.copy(
                summary = CommunitySampleData.detail.summary.copy(id = 999, title = post.title),
                body = post.body,
                isMine = true,
                comments = emptyList(),
            ),
        )
    }

    override suspend fun votePost(postId: Int, value: Int): AsosResult<VoteResult> {
        postVotes += postId to value
        voteError?.let { return it }
        val base = CommunitySampleData.posts.firstOrNull { it.id == postId }
        val start = (base?.upvotes ?: 0) - (base?.myVote ?: 0)
        return AsosResult.Success(VoteResult(upvotes = start + value, myVote = value))
    }

    override suspend fun addComment(postId: Int, body: String, parentId: Int?, isAnonymous: Boolean): AsosResult<Comment> {
        addedComments += Triple(body, parentId, isAnonymous)
        commentError?.let { return it }
        return AsosResult.Success(
            CommunitySampleData.reply.copy(
                id = 900 + addedComments.size,
                parentId = parentId,
                body = body,
                author = if (isAnonymous) CommunitySampleData.anonymous else CommunitySampleData.reply.author,
                isLawyer = false,
                isMine = true,
                upvotes = 0,
            ),
        )
    }

    override suspend fun voteComment(commentId: Int, value: Int): AsosResult<VoteResult> {
        commentVotes += commentId to value
        voteError?.let { return it }
        return AsosResult.Success(VoteResult(upvotes = 96 + value, myVote = value))
    }
}
