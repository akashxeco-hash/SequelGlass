package com.sequelglass.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interface ready for live TMDB v3 API integration
 * (Movies, TV Series, Cast/Crew, Videos, and JustWatch Watch Providers).
 */
interface TmdbApiService {
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US"
    ): TmdbSearchResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") append: String = "credits,videos,watch/providers,release_dates"
    ): TmdbMovieDto

    @GET("tv/{tv_id}")
    suspend fun getSeriesDetails(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") append: String = "credits,videos,watch/providers,content_ratings"
    ): TmdbSeriesDto

    @GET("person/{person_id}")
    suspend fun getPersonDetails(
        @Path("person_id") personId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") append: String = "combined_credits"
    ): TmdbPersonDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w780"
    }
}

data class TmdbSearchResponse(
    val results: List<TmdbSearchResultDto> = emptyList()
)

data class TmdbSearchResultDto(
    val id: Int,
    val media_type: String,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val vote_average: Float = 0f
)

data class TmdbMovieDto(
    val id: Int,
    val title: String,
    val overview: String,
    val runtime: Int? = null,
    val release_date: String? = null,
    val vote_average: Float = 0f,
    val poster_path: String? = null,
    val backdrop_path: String? = null
)

data class TmdbSeriesDto(
    val id: Int,
    val name: String,
    val overview: String,
    val number_of_seasons: Int = 1,
    val status: String? = null,
    val first_air_date: String? = null,
    val vote_average: Float = 0f,
    val poster_path: String? = null,
    val backdrop_path: String? = null
)

data class TmdbPersonDto(
    val id: Int,
    val name: String,
    val biography: String? = null,
    val birthday: String? = null,
    val place_of_birth: String? = null,
    val profile_path: String? = null
)
