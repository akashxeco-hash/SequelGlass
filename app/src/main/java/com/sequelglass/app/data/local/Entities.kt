package com.sequelglass.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.TrackingStatus
import java.time.LocalDate

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val type: MediaType,
    val title: String,
    val subtitle: String,
    val releaseDate: LocalDate,
    val contentRating: String,
    val genres: List<String>,
    val statusBadge: String,
    val rating: Float,
    val synopsis: String,
    val hasPostCreditsScene: Boolean,
    val postCreditsNote: String?,
    val posterRes: Int,
    val backdropRes: Int,
    val remotePosterUrl: String?,
    val trackingStatus: TrackingStatus,
    val isOutNowHighlight: Boolean,
    val runtimeOrLength: String,
    val creator: String,
    val notifyOnRelease: Boolean
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val airDate: LocalDate,
    val runtimeMinutes: Int,
    val overview: String,
    val stillRes: Int,
    val isWatched: Boolean
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: MediaType,
    val mediaIds: List<String>
)
