package uz.asos.core.network.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import uz.asos.core.network.dto.BookmarkListResponseDto
import uz.asos.core.network.dto.BookmarkRequestDto
import uz.asos.core.network.dto.BookmarkResponseDto
import uz.asos.core.network.dto.MeResponseDto
import uz.asos.core.network.dto.ProfileResponseDto
import uz.asos.core.network.dto.ReadingOverviewDto
import uz.asos.core.network.dto.UpdateMeRequestDto

interface UserApi {

    /** Overall reading result and the "Davom ettiring" card. */
    @GET("v1/me/progress")
    suspend fun getReadingProgress(): ReadingOverviewDto

    @POST("v1/me/bookmarks")
    suspend fun addBookmark(@Body body: BookmarkRequestDto): BookmarkResponseDto

    /** [id] is the item's internal id (Article.id, not the article number). */
    @DELETE("v1/me/bookmarks/{kind}/{id}")
    suspend fun removeBookmark(
        @Path("kind") kind: String,
        @Path("id") id: Int,
    ): BookmarkResponseDto

    // ------------------------------------------------------------------ WP-11

    /** The whole Profil screen. */
    @GET("v1/me/profile")
    suspend fun getProfile(): ProfileResponseDto

    /** Changes only the fields that are sent. */
    @PATCH("v1/me")
    suspend fun updateMe(@Body body: UpdateMeRequestDto): MeResponseDto

    /** Saqlanganlar. [kind] = article | term | post | case. */
    @GET("v1/me/bookmarks")
    suspend fun getBookmarks(
        @Query("kind") kind: String,
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 50,
    ): BookmarkListResponseDto
}
