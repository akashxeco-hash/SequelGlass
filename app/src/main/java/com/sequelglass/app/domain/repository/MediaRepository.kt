package com.sequelglass.app.domain.repository

import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaCollection
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.PersonProfile
import com.sequelglass.app.domain.model.TrackingStatus
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun observeAllMedia(): Flow<List<MediaItem>>
    fun observeSavedMedia(): Flow<List<MediaItem>>
    fun observeByCategory(type: MediaType): Flow<List<MediaItem>>
    fun observeMediaById(id: String): Flow<MediaItem?>
    fun observeWatchNextEpisodes(type: MediaType? = null): Flow<List<Pair<MediaItem, Episode>>>
    fun observeUpcoming(type: MediaType? = null): Flow<List<MediaItem>>
    fun observeCollections(): Flow<List<MediaCollection>>
    fun searchMedia(query: String, typeFilter: MediaType? = null): Flow<List<MediaItem>>
    suspend fun getPersonById(personId: String): PersonProfile?
    suspend fun getMediaByIds(ids: List<String>): List<MediaItem>
    suspend fun updateTrackingStatus(mediaId: String, status: TrackingStatus)
    suspend fun toggleEpisodeWatched(episodeId: String, watched: Boolean)
    suspend fun toggleReleaseNotification(mediaId: String, enabled: Boolean)
    suspend fun createCollection(title: String, category: MediaType, initialMediaIds: List<String> = emptyList())
    suspend fun addToCollection(collectionId: String, mediaId: String)
    suspend fun getReleasingSoonForNotifications(): List<MediaItem>
}
