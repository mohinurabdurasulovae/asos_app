package uz.asos.core.network.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import uz.asos.core.network.dto.CaseCheckBodyDto
import uz.asos.core.network.dto.CaseCheckResponseDto
import uz.asos.core.network.dto.CaseDraftBodyDto
import uz.asos.core.network.dto.CaseResetResponseDto
import uz.asos.core.network.dto.CaseResponseDto
import uz.asos.core.network.dto.CasesResponseDto

interface CasesApi {

    @GET("v1/cases")
    suspend fun getCases(
        @Query("category") category: String? = null,
        @Query("difficulty") difficulty: Int? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 50,
    ): CasesResponseDto

    @GET("v1/cases/{key}")
    suspend fun getCase(@Path("key") key: String): CaseResponseDto

    @POST("v1/cases/{key}/draft")
    suspend fun saveDraft(@Path("key") key: String, @Body body: CaseDraftBodyDto): CaseResetResponseDto

    @POST("v1/cases/{key}/check")
    suspend fun check(@Path("key") key: String, @Body body: CaseCheckBodyDto): CaseCheckResponseDto

    @POST("v1/cases/{key}/reset")
    suspend fun reset(@Path("key") key: String): CaseResetResponseDto
}
