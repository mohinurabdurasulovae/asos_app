/*
 * CommunityApi.kt
 * Module: :core:network   ·   Work package: WP-12
 *
 * Retrofit interface for the Hamjamiyat tag of docs/api/openapi.yaml.
 */
package uz.asos.core.network.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import uz.asos.core.network.dto.CommentResponseDto
import uz.asos.core.network.dto.CommunitiesResponseDto
import uz.asos.core.network.dto.CreateCommentRequestDto
import uz.asos.core.network.dto.CreatePostRequestDto
import uz.asos.core.network.dto.MembershipResponseDto
import uz.asos.core.network.dto.PostListResponseDto
import uz.asos.core.network.dto.PostResponseDto
import uz.asos.core.network.dto.VoteRequestDto
import uz.asos.core.network.dto.VoteResponseDto

interface CommunityApi {

    @GET("v1/communities")
    suspend fun getCommunities(): CommunitiesResponseDto

    @POST("v1/communities/{slug}/join")
    suspend fun join(@Path("slug") slug: String): MembershipResponseDto

    @DELETE("v1/communities/{slug}/join")
    suspend fun leave(@Path("slug") slug: String): MembershipResponseDto

    /** [community] = slug or null for all; [sort] = popular | new | unanswered | subscriptions. */
    @GET("v1/posts")
    suspend fun getPosts(
        @Query("community") community: String? = null,
        @Query("sort") sort: String = "popular",
        @Query("q") query: String? = null,
        @Query("article") articleNumber: Int? = null,
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 20,
    ): PostListResponseDto

    @POST("v1/posts")
    suspend fun createPost(@Body body: CreatePostRequestDto): PostResponseDto

    /** Post with the comment tree. [commentSort] = best | new. */
    @GET("v1/posts/{id}")
    suspend fun getPost(
        @Path("id") postId: Int,
        @Query("commentSort") commentSort: String = "best",
    ): PostResponseDto

    /** [VoteRequestDto.value]: 1 up, -1 down, 0 remove. */
    @POST("v1/posts/{id}/vote")
    suspend fun votePost(@Path("id") postId: Int, @Body body: VoteRequestDto): VoteResponseDto

    @POST("v1/posts/{id}/comments")
    suspend fun addComment(@Path("id") postId: Int, @Body body: CreateCommentRequestDto): CommentResponseDto

    @POST("v1/comments/{id}/vote")
    suspend fun voteComment(@Path("id") commentId: Int, @Body body: VoteRequestDto): VoteResponseDto
}
