/*
 * HomeApi.kt
 * Module: :core:network   ·   Work package: WP-11
 *
 * Bosh sahifa: the whole screen in one call, plus answering the daily question on it.
 */
package uz.asos.core.network.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import uz.asos.core.network.dto.HomeDailyAnswerRequestDto
import uz.asos.core.network.dto.HomeDailyAnswerResponseDto
import uz.asos.core.network.dto.HomeResponseDto

interface HomeApi {

    /** Works without a token (guest view); with one it adds user, continue, dailyGoal. */
    @GET("v1/home")
    suspend fun getHome(): HomeResponseDto

    /** Token required. A second answer on the same day returns 409. */
    @POST("v1/daily-question/answer")
    suspend fun answerDailyQuestion(@Body body: HomeDailyAnswerRequestDto): HomeDailyAnswerResponseDto
}
