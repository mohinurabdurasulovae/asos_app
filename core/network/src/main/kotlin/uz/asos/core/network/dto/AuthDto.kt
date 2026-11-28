/*
 * AuthDto.kt
 * Module: :core:network   ·   Work package: WP-11
 *
 * DTOs for the Kirish tag of docs/api/openapi.yaml that the app uses:
 * POST /v1/auth/oauth and POST /v1/auth/logout.
 */
package uz.asos.core.network.dto

import kotlinx.serialization.Serializable

/** Body of POST /v1/auth/oauth. */
@Serializable
data class OAuthRequestDto(
    /** oneid | google */
    val provider: String,
    /** Stable id of the user at the provider. */
    val subject: String,
    val email: String? = null,
    val name: String? = null,
)

/** POST /v1/auth/oauth and POST /v1/auth/verify. */
@Serializable
data class AuthResponseDto(
    val ok: Boolean = true,
    val token: TokenDto = TokenDto(),
    val user: MeDto? = null,
    /** true when the account was created by this request. */
    val isNew: Boolean = false,
)

@Serializable
data class TokenDto(
    val accessToken: String = "",
    val expiresAt: String? = null,
    val tokenType: String = "Bearer",
)

@Serializable
data class LogoutResponseDto(
    val ok: Boolean = true,
    val loggedOut: Boolean = false,
)
