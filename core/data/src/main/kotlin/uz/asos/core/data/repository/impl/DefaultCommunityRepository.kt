/*
 * DefaultCommunityRepository.kt
 * Module: :core:data   ·   Work package: WP-12
 *
 * CommunityRepository backed by CommunityApi.
 */
package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.mapper.asDetail
import uz.asos.core.data.mapper.asModel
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
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.CommunityApi
import uz.asos.core.network.dto.CreateCommentRequestDto
import uz.asos.core.network.dto.CreatePostRequestDto
import uz.asos.core.network.dto.VoteRequestDto
import javax.inject.Inject

internal class DefaultCommunityRepository @Inject constructor(
    private val api: CommunityApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : CommunityRepository {

    override suspend fun getCommunities(): AsosResult<List<Community>> = io {
        apiCaller.call { api.getCommunities() }.mapSuccess { response -> response.items.map { it.asModel() } }
    }

    override suspend fun setMembership(slug: String, join: Boolean): AsosResult<MembershipResult> = io {
        apiCaller.call { if (join) api.join(slug) else api.leave(slug) }
            .mapSuccess { MembershipResult(isMember = it.isMember, memberCount = it.memberCount) }
    }

    override suspend fun getPosts(
        communitySlug: String?,
        sort: PostSort,
        query: String?,
        articleNumber: Int?,
        page: Int,
    ): AsosResult<PostPage> = io {
        apiCaller.call {
            api.getPosts(
                community = communitySlug?.takeIf { it.isNotBlank() },
                sort = sort.apiValue,
                query = query?.trim()?.takeIf { it.isNotEmpty() },
                articleNumber = articleNumber?.takeIf { it > 0 },
                page = page,
            )
        }.mapSuccess { response ->
            PostPage(items = response.items.map { it.asModel() }, page = response.meta.page, hasMore = response.meta.hasMore)
        }
    }

    override suspend fun getPost(postId: Int, commentSort: CommentSort): AsosResult<PostDetail> = io {
        apiCaller.call { api.getPost(postId, commentSort.apiValue) }.mapSuccess { it.post.asDetail() }
    }

    override suspend fun createPost(post: NewPost): AsosResult<PostDetail> = io {
        apiCaller.call {
            api.createPost(
                CreatePostRequestDto(
                    title = post.title.trim(),
                    body = post.body.trim(),
                    community = post.communitySlug,
                    isAnonymous = post.isAnonymous,
                    articleNumber = post.articleNumber,
                ),
            )
        }.mapSuccess { it.post.asDetail() }
    }

    override suspend fun votePost(postId: Int, value: Int): AsosResult<VoteResult> = io {
        apiCaller.call { api.votePost(postId, VoteRequestDto(value.coerceIn(-1, 1))) }
            .mapSuccess { VoteResult(upvotes = it.upvotes, myVote = it.myVote) }
    }

    override suspend fun addComment(postId: Int, body: String, parentId: Int?, isAnonymous: Boolean): AsosResult<Comment> = io {
        apiCaller.call {
            api.addComment(postId, CreateCommentRequestDto(body = body.trim(), parentId = parentId, isAnonymous = isAnonymous))
        }.mapSuccess { it.comment.asModel() }
    }

    override suspend fun voteComment(commentId: Int, value: Int): AsosResult<VoteResult> = io {
        apiCaller.call { api.voteComment(commentId, VoteRequestDto(value.coerceIn(-1, 1))) }
            .mapSuccess { VoteResult(upvotes = it.upvotes, myVote = it.myVote) }
    }

    private suspend fun <T> io(block: suspend () -> T): T = withContext(ioDispatcher) { block() }
}
