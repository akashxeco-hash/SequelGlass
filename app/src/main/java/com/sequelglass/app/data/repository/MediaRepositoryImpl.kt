package com.sequelglass.app.data.repository

import android.content.Context
import com.sequelglass.app.data.local.CollectionEntity
import com.sequelglass.app.data.local.EpisodeEntity
import com.sequelglass.app.data.local.MediaItemEntity
import com.sequelglass.app.data.local.SequelDatabase
import com.sequelglass.app.data.mock.MockMediaData
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaCollection
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.PersonProfile
import com.sequelglass.app.domain.model.TrackingStatus
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * Room-backed implementation of MediaRepository seeded automatically with MockMediaData.
 * Ready to layer TmdbApiService / IgdbApiService / GoogleBooksApiService responses on top.
 */
class MediaRepositoryImpl private constructor(context: Context) : MediaRepository {

    private val db = SequelDatabase.getInstance(context)
    private val mediaDao = db.mediaDao()
    private val episodeDao = db.episodeDao()
    private val collectionDao = db.collectionDao()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch { seedIfNeeded() }
    }

    private suspend fun seedIfNeeded() {
        if (mediaDao.count() == 0) {
            val items = MockMediaData.seedMediaItems()
            mediaDao.insertAll(items.map { it.toEntity() })
            episodeDao.insertAll(MockMediaData.seedEpisodes().map { it.toEntity() })
        }
        if (collectionDao.count() == 0) {
            collectionDao.insertAll(MockMediaData.seedCollections().map { it.toEntity() })
        }
    }

    override fun observeAllMedia(): Flow<List<MediaItem>> {
        return combine(
            mediaDao.observeAll(),
            episodeDao.observeAll()
        ) { mediaEntities, episodeEntities ->
            val episodesByMedia = episodeEntities.groupBy { it.mediaId }
            mediaEntities.map { it.toDomain(episodesByMedia[it.id].orEmpty()) }
        }
    }

    override fun observeSavedMedia(): Flow<List<MediaItem>> {
        return observeAllMedia().map { list -> list.filter { it.isSaved } }
    }

    override fun observeByCategory(type: MediaType): Flow<List<MediaItem>> {
        return observeAllMedia().map { list -> list.filter { it.type == type && it.isSaved } }
    }

    override fun observeMediaById(id: String): Flow<MediaItem?> {
        return combine(
            mediaDao.observeById(id),
            episodeDao.observeByMedia(id)
        ) { entity, episodes ->
            entity?.toDomain(episodes)
        }
    }

    override fun observeWatchNextEpisodes(type: MediaType?): Flow<List<Pair<MediaItem, Episode>>> {
        return observeAllMedia().map { items ->
            items
                .filter { it.isSaved && (type == null || it.type == type) }
                .mapNotNull { item ->
                    val next = item.nextUnwatchedEpisode ?: return@mapNotNull null
                    item to next
                }
        }
    }

    override fun observeUpcoming(type: MediaType?): Flow<List<MediaItem>> {
        val today = LocalDate.now()
        return observeAllMedia().map { items ->
            items
                .filter {
                    it.isSaved &&
                        (type == null || it.type == type) &&
                        it.releaseDate.isAfter(today)
                }
                .sortedBy { it.releaseDate }
        }
    }

    override fun observeCollections(): Flow<List<MediaCollection>> {
        return collectionDao.observeAll().map { entities ->
            entities.map { MediaCollection(it.id, it.title, it.category, it.mediaIds) }
        }
    }

    override fun searchMedia(query: String, typeFilter: MediaType?): Flow<List<MediaItem>> {
        val trimmed = query.trim().lowercase()
        return observeAllMedia().map { items ->
            items.filter { item ->
                val matchesType = typeFilter == null || item.type == typeFilter
                val matchesQuery = trimmed.isEmpty() ||
                    item.title.lowercase().contains(trimmed) ||
                    item.subtitle.lowercase().contains(trimmed) ||
                    item.creator.lowercase().contains(trimmed) ||
                    item.genres.any { it.lowercase().contains(trimmed) }
                matchesType && matchesQuery
            }
        }
    }

    override suspend fun getPersonById(personId: String): PersonProfile? {
        return MockMediaData.people.find { it.id == personId }
    }

    override suspend fun getMediaByIds(ids: List<String>): List<MediaItem> {
        val all = observeAllMedia().first()
        val byId = all.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    override suspend fun updateTrackingStatus(mediaId: String, status: TrackingStatus) {
        mediaDao.updateTrackingStatus(mediaId, status)
    }

    override suspend fun toggleEpisodeWatched(episodeId: String, watched: Boolean) {
        episodeDao.updateWatched(episodeId, watched)
    }

    override suspend fun toggleReleaseNotification(mediaId: String, enabled: Boolean) {
        mediaDao.updateNotifyOnRelease(mediaId, enabled)
    }

    override suspend fun createCollection(
        title: String,
        category: MediaType,
        initialMediaIds: List<String>
    ) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        collectionDao.insert(
            CollectionEntity(
                id = "col_${UUID.randomUUID()}",
                title = clean,
                category = category,
                mediaIds = initialMediaIds
            )
        )
    }

    override suspend fun addToCollection(collectionId: String, mediaId: String) {
        val existing = collectionDao.getById(collectionId) ?: return
        if (mediaId in existing.mediaIds) return
        collectionDao.insert(existing.copy(mediaIds = existing.mediaIds + mediaId))
    }

    override suspend fun getReleasingSoonForNotifications(): List<MediaItem> {
        seedIfNeeded()
        val today = LocalDate.now()
        return mediaDao.getNotifiableItems()
            .filter {
                val days = java.time.temporal.ChronoUnit.DAYS.between(today, it.releaseDate)
                days in 0L..7L
            }
            .map { it.toDomain(emptyList()) }
    }

    private fun MediaItem.toEntity() = MediaItemEntity(
        id = id,
        type = type,
        title = title,
        subtitle = subtitle,
        releaseDate = releaseDate,
        contentRating = contentRating,
        genres = genres,
        statusBadge = statusBadge,
        rating = rating,
        synopsis = synopsis,
        hasPostCreditsScene = hasPostCreditsScene,
        postCreditsNote = postCreditsNote,
        posterRes = posterRes,
        backdropRes = backdropRes,
        remotePosterUrl = remotePosterUrl,
        trackingStatus = trackingStatus,
        isOutNowHighlight = isOutNowHighlight,
        runtimeOrLength = runtimeOrLength,
        creator = creator,
        notifyOnRelease = notifyOnRelease
    )

    private fun Episode.toEntity() = EpisodeEntity(
        id = id,
        mediaId = mediaId,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber,
        title = title,
        airDate = airDate,
        runtimeMinutes = runtimeMinutes,
        overview = overview,
        stillRes = stillRes,
        isWatched = isWatched
    )

    private fun MediaItemEntity.toDomain(episodeEntities: List<EpisodeEntity>): MediaItem {
        val rich = MockMediaData.richExtrasFor(id)
        return MediaItem(
            id = id,
            type = type,
            title = title,
            subtitle = subtitle,
            releaseDate = releaseDate,
            contentRating = contentRating,
            genres = genres,
            statusBadge = statusBadge,
            rating = rating,
            synopsis = synopsis,
            hasPostCreditsScene = hasPostCreditsScene,
            postCreditsNote = postCreditsNote,
            posterRes = posterRes,
            backdropRes = backdropRes,
            remotePosterUrl = remotePosterUrl,
            trackingStatus = trackingStatus,
            isOutNowHighlight = isOutNowHighlight,
            runtimeOrLength = runtimeOrLength,
            creator = creator,
            providers = rich?.providers.orEmpty(),
            extras = rich?.extras.orEmpty(),
            cast = rich?.cast.orEmpty(),
            episodes = episodeEntities.map {
                Episode(
                    id = it.id,
                    mediaId = it.mediaId,
                    seasonNumber = it.seasonNumber,
                    episodeNumber = it.episodeNumber,
                    title = it.title,
                    airDate = it.airDate,
                    runtimeMinutes = it.runtimeMinutes,
                    overview = it.overview,
                    stillRes = it.stillRes,
                    isWatched = it.isWatched
                )
            },
            notifyOnRelease = notifyOnRelease
        )
    }

    private fun MediaCollection.toEntity() = CollectionEntity(
        id = id,
        title = title,
        category = category,
        mediaIds = mediaIds
    )

    companion object {
        @Volatile
        private var INSTANCE: MediaRepositoryImpl? = null

        fun getInstance(context: Context): MediaRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MediaRepositoryImpl(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
