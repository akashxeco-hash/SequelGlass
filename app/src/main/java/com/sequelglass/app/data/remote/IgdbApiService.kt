package com.sequelglass.app.data.remote

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit service interface ready for IGDB v4 API integration (Video Games).
 * Uses Twitch OAuth Client-ID + Bearer token and Apicalypse query bodies.
 */
interface IgdbApiService {
    @POST("games")
    suspend fun queryGames(
        @Header("Client-ID") clientId: String,
        @Header("Authorization") bearerToken: String,
        @Body apicalypseQuery: RequestBody
    ): List<IgdbGameDto>

    companion object {
        const val BASE_URL = "https://api.igdb.com/v4/"
    }
}

data class IgdbGameDto(
    val id: Long,
    val name: String,
    val summary: String? = null,
    val first_release_date: Long? = null,
    val rating: Double? = null,
    val cover: IgdbImageDto? = null
)

data class IgdbImageDto(
    val id: Long,
    val image_id: String
)
