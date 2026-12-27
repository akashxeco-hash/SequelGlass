package com.sequelglass.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interfaces ready for Google Books and Open Library APIs.
 */
interface GoogleBooksApiService {
    @GET("volumes")
    suspend fun searchVolumes(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 20
    ): GoogleBooksResponseDto

    @GET("volumes/{volumeId}")
    suspend fun getVolume(@Path("volumeId") volumeId: String): GoogleBookVolumeDto

    companion object {
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
    }
}

data class GoogleBooksResponseDto(
    val items: List<GoogleBookVolumeDto> = emptyList()
)

data class GoogleBookVolumeDto(
    val id: String,
    val volumeInfo: GoogleBookInfoDto
)

data class GoogleBookInfoDto(
    val title: String,
    val authors: List<String> = emptyList(),
    val description: String? = null,
    val publishedDate: String? = null,
    val pageCount: Int? = null,
    val averageRating: Float? = null,
    val categories: List<String> = emptyList(),
    val imageLinks: GoogleBookImagesDto? = null
)

data class GoogleBookImagesDto(
    val thumbnail: String? = null,
    val large: String? = null
)

interface OpenLibraryApiService {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): OpenLibrarySearchResponse

    companion object {
        const val BASE_URL = "https://openlibrary.org/"
    }
}

data class OpenLibrarySearchResponse(
    val docs: List<OpenLibraryDocDto> = emptyList()
)

data class OpenLibraryDocDto(
    val key: String,
    val title: String,
    val author_name: List<String> = emptyList(),
    val first_publish_year: Int? = null,
    val cover_i: Long? = null
)
