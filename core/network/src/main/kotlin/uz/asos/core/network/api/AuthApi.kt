/*
 * AuthApi.kt
 * Module: :core:network   ·   Work package: WP-11
 *
 * The /v1/auth endpoints the app uses. SMS codes (request-code / verify) are not delivered, so
 * sign-in goes through POST /v1/auth/oauth with a subject derived from the user's own login and
 * password (see DefaultAuthRepository).
 */
package uz.asos.core.network.api

import retrofit2.http.Body
import retrofit2.http.POST
import uz.asos.core.network.dto.AuthResponseDto
import uz.asos.core.network.dto.LogoutResponseDto
import uz.asos.core.network.dto.OAuthRequestDto

interface AuthApi {

    /** Returns a token; the account is created the first time a subject is seen (isNew). */
    @POST("v1/auth/oauth")
    suspend fun oauth(@Body body: OAuthRequestDto): AuthResponseDto

    /** Revokes the current token. */
    @POST("v1/auth/logout")
    suspend fun logout(): LogoutResponseDto
}
