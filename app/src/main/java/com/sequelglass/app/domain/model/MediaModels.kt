package com.sequelglass.app.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.sequelglass.app.core.designsystem.SequelColors
import java.time.LocalDate

enum class MediaType(
    val displayName: String,
    val badgeLabel: String,
    val singularLabel: String
) {
    MOVIE("Movies", "MOVIE", "Movie"),
    SERIES("Series", "SERIES", "Series"),
    GAME("Games", "GAME", "Game"),
    BOOK("Books", "BOOK", "Book");

    fun accentColor(colors: SequelColors): Color = when (this) {
        MOVIE -> colors.movies
        SERIES -> colors.series
        GAME -> colors.games
        BOOK -> colors.books
    }

    fun softColor(colors: SequelColors): Color = when (this) {
        MOVIE -> colors.moviesSoft
        SERIES -> colors.seriesSoft
        GAME -> colors.gamesSoft
        BOOK -> colors.booksSoft
    }

    fun filterTabs(): List<TrackingFilter> = when (this) {
        MOVIE, SERIES -> listOf(
            TrackingFilter.WATCHLIST,
            TrackingFilter.WATCHING,
            TrackingFilter.COMPLETED
        )
        GAME -> listOf(
            TrackingFilter.WISHLIST,
            TrackingFilter.BACKLOG,
            TrackingFilter.PLAYED
        )
        BOOK -> listOf(
            TrackingFilter.WANT_TO_READ,
            TrackingFilter.READING,
            TrackingFilter.FINISHED
        )
    }
}

enum class TrackingFilter(val label: String) {
    WATCHLIST("Watchlist"),
    WATCHING("Watching"),
    COMPLETED("Watched"),
    WISHLIST("Wishlist"),
    BACKLOG("Backlog"),
    PLAYED("Played"),
    WANT_TO_READ("To Read"),
    READING("Reading"),
    FINISHED("Finished")
}

enum class TrackingStatus(val label: String) {
    NOT_SAVED("Add"),
    WANT("Want to Watch"),
    IN_PROGRESS("Watching"),
    COMPLETED("Completed");

    fun displayFor(type: MediaType): String = when (type) {
        MediaType.MOVIE, MediaType.SERIES -> when (this) {
            NOT_SAVED -> "Add to Saved"
            WANT -> "Want to Watch"
            IN_PROGRESS -> "Watching"
            COMPLETED -> "Watched"
        }
        MediaType.GAME -> when (this) {
            NOT_SAVED -> "Add to Library"
            WANT -> "Wishlist"
            IN_PROGRESS -> "Backlog"
            COMPLETED -> "Played"
        }
        MediaType.BOOK -> when (this) {
            NOT_SAVED -> "Add to Shelf"
            WANT -> "Want to Read"
            IN_PROGRESS -> "Reading"
            COMPLETED -> "Finished"
        }
    }

    fun matchesFilter(filter: TrackingFilter): Boolean = when (filter) {
        TrackingFilter.WATCHLIST, TrackingFilter.WISHLIST, TrackingFilter.WANT_TO_READ -> this == WANT
        TrackingFilter.WATCHING, TrackingFilter.BACKLOG, TrackingFilter.READING -> this == IN_PROGRESS
        TrackingFilter.COMPLETED, TrackingFilter.PLAYED, TrackingFilter.FINISHED -> this == COMPLETED
    }
}

data class WatchProvider(
    val id: String,
    val name: String,
    val shortBadge: String,
    val colorHex: Long
)

data class TrailerExtra(
    val id: String,
    val title: String,
    val duration: String,
    val youtubeKey: String,
    @DrawableRes val thumbnailRes: Int
)

data class CastMember(
    val personId: String,
    val name: String,
    val role: String,
    @DrawableRes val portraitRes: Int
)

data class Episode(
    val id: String,
    val mediaId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val airDate: LocalDate,
    val runtimeMinutes: Int,
    val overview: String,
    @DrawableRes val stillRes: Int,
    val isWatched: Boolean = false
) {
    val code: String get() = "S${seasonNumber} E${episodeNumber}"
}

data class MediaItem(
    val id: String,
    val type: MediaType,
    val title: String,
    val subtitle: String,
    val releaseDate: LocalDate,
    val contentRating: String,
    val genres: List<String>,
    val statusBadge: String,
    val rating: Float,
    val synopsis: String,
    val hasPostCreditsScene: Boolean = false,
    val postCreditsNote: String? = null,
    @DrawableRes val posterRes: Int,
    @DrawableRes val backdropRes: Int,
    val remotePosterUrl: String? = null,
    val trackingStatus: TrackingStatus = TrackingStatus.WANT,
    val isOutNowHighlight: Boolean = false,
    val runtimeOrLength: String = "",
    val creator: String = "",
    val providers: List<WatchProvider> = emptyList(),
    val extras: List<TrailerExtra> = emptyList(),
    val cast: List<CastMember> = emptyList(),
    val episodes: List<Episode> = emptyList(),
    val notifyOnRelease: Boolean = true
) {
    val isSaved: Boolean get() = trackingStatus != TrackingStatus.NOT_SAVED
    val isUpcoming: Boolean get() = releaseDate.isAfter(LocalDate.now())
    val nextUnwatchedEpisode: Episode? get() = episodes.firstOrNull { !it.isWatched }
}

data class PersonProfile(
    val id: String,
    val name: String,
    val department: String,
    val birthDate: LocalDate,
    val birthPlace: String,
    val biography: String,
    @DrawableRes val portraitRes: Int,
    val knownForMediaIds: List<String>
)

data class MediaCollection(
    val id: String,
    val title: String,
    val category: MediaType,
    val mediaIds: List<String>
)
