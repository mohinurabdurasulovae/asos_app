package uz.asos.core.network.api

import retrofit2.http.GET
import retrofit2.http.Query
import uz.asos.core.network.dto.SearchResponseDto

interface SearchApi {

    @GET("v1/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 8,
    ): SearchResponseDto
}
