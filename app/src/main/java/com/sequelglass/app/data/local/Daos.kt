package com.sequelglass.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.TrackingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_items ORDER BY releaseDate DESC")
    fun observeAll(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE trackingStatus != 'NOT_SAVED' ORDER BY releaseDate DESC")
    fun observeSaved(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE type = :type ORDER BY releaseDate DESC")
    fun observeByType(type: MediaType): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<MediaItemEntity?>

    @Query("SELECT COUNT(*) FROM media_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MediaItemEntity>)

    @Query("UPDATE media_items SET trackingStatus = :status WHERE id = :mediaId")
    suspend fun updateTrackingStatus(mediaId: String, status: TrackingStatus)

    @Query("UPDATE media_items SET notifyOnRelease = :enabled WHERE id = :mediaId")
    suspend fun updateNotifyOnRelease(mediaId: String, enabled: Boolean)

    @Query("SELECT * FROM media_items WHERE notifyOnRelease = 1 AND trackingStatus != 'NOT_SAVED'")
    suspend fun getNotifiableItems(): List<MediaItemEntity>
}

@Dao
interface EpisodeDao {
    @Query("SELECT * FROM episodes ORDER BY seasonNumber ASC, episodeNumber ASC")
    fun observeAll(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE mediaId = :mediaId ORDER BY seasonNumber ASC, episodeNumber ASC")
    fun observeByMedia(mediaId: String): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EpisodeEntity>)

    @Query("UPDATE episodes SET isWatched = :watched WHERE id = :episodeId")
    suspend fun updateWatched(episodeId: String, watched: Boolean)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY category ASC, title ASC")
    fun observeAll(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CollectionEntity?

    @Query("SELECT COUNT(*) FROM collections")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: CollectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CollectionEntity>)
}
