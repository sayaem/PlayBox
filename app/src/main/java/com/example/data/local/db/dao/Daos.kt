package com.example.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.db.entity.CachedAudioEntity
import com.example.data.local.db.entity.CachedVideoEntity
import com.example.data.local.db.entity.FavouriteMediaEntity
import com.example.data.local.db.entity.MediaHistoryEntity
import com.example.data.local.db.entity.PlaylistEntity
import com.example.data.local.db.entity.PlaylistItemCrossRef
import com.example.data.local.db.entity.QueueItemEntity
import com.example.data.local.db.entity.StreamHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMediaDao {
  @Query("SELECT * FROM cached_audio")
  fun observeAudioTracks(): Flow<List<CachedAudioEntity>>

  @Query("SELECT * FROM cached_video")
  fun observeVideoItems(): Flow<List<CachedVideoEntity>>

  @Query("SELECT * FROM cached_audio")
  suspend fun getAudioSnapshot(): List<CachedAudioEntity>

  @Query("SELECT * FROM cached_video")
  suspend fun getVideoSnapshot(): List<CachedVideoEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAudioTracks(items: List<CachedAudioEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVideoItems(items: List<CachedVideoEntity>)

  @Query("DELETE FROM cached_audio")
  suspend fun clearAudio()

  @Query("DELETE FROM cached_video")
  suspend fun clearVideos()

  @Transaction
  suspend fun replaceAudioCache(items: List<CachedAudioEntity>) {
    clearAudio()
    if (items.isNotEmpty()) insertAudioTracks(items)
  }

  @Transaction
  suspend fun replaceVideoCache(items: List<CachedVideoEntity>) {
    clearVideos()
    if (items.isNotEmpty()) insertVideoItems(items)
  }
}

@Dao
interface MediaHistoryDao {
  @Query("SELECT * FROM media_history ORDER BY lastPlayedAtMs DESC LIMIT :limit")
  fun observeRecentlyPlayed(limit: Int): Flow<List<MediaHistoryEntity>>

  @Query(
    """
    SELECT * FROM media_history
    WHERE mediaType = 'VIDEO' AND lastPositionMs > 0 AND (durationMs <= 0 OR lastPositionMs < durationMs - 2000)
    ORDER BY lastPlayedAtMs DESC
    LIMIT :limit
    """
  )
  fun observeContinueWatching(limit: Int): Flow<List<MediaHistoryEntity>>

  @Query("SELECT * FROM media_history WHERE mediaType = 'VIDEO'")
  fun observeVideoPositions(): Flow<List<MediaHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHistory(entity: MediaHistoryEntity)

  @Query("DELETE FROM media_history WHERE mediaId = :mediaId")
  suspend fun deleteByMediaId(mediaId: Long)

  @Query("DELETE FROM media_history WHERE mediaType = :mediaType AND mediaId NOT IN (:validIds)")
  suspend fun deleteMissingByType(mediaType: String, validIds: List<Long>)

  @Query("DELETE FROM media_history WHERE mediaType = :mediaType")
  suspend fun clearByType(mediaType: String)

  @Query("DELETE FROM media_history")
  suspend fun clearAll()
}

@Dao
interface FavouriteMediaDao {
  @Query("SELECT * FROM favourite_media ORDER BY addedAtMs DESC")
  fun observeAllFavourites(): Flow<List<FavouriteMediaEntity>>

  @Query("SELECT EXISTS(SELECT 1 FROM favourite_media WHERE mediaId = :mediaId)")
  suspend fun isFavourite(mediaId: Long): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavourite(entity: FavouriteMediaEntity)

  @Query("DELETE FROM favourite_media WHERE mediaId = :mediaId")
  suspend fun deleteByMediaId(mediaId: Long)

  @Query("DELETE FROM favourite_media WHERE mediaType = :mediaType AND mediaId NOT IN (:validIds)")
  suspend fun deleteMissingByType(mediaType: String, validIds: List<Long>)

  @Query("DELETE FROM favourite_media WHERE mediaType = :mediaType")
  suspend fun clearByType(mediaType: String)
}

@Dao
interface PlaylistDao {
  @Query("SELECT * FROM playlists ORDER BY createdAtMs DESC")
  fun observePlaylists(): Flow<List<PlaylistEntity>>

  @Query("SELECT * FROM playlist_items ORDER BY positionOrder ASC")
  fun observeAllPlaylistItems(): Flow<List<PlaylistItemCrossRef>>

  @Query("SELECT mediaId FROM playlist_items WHERE playlistId = :playlistId ORDER BY positionOrder ASC")
  fun observeTrackIdsForPlaylist(playlistId: Long): Flow<List<Long>>

  @Query("SELECT COUNT(*) FROM playlist_items WHERE playlistId = :playlistId")
  suspend fun getTrackCount(playlistId: Long): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(playlist: PlaylistEntity): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertPlaylistItem(item: PlaylistItemCrossRef)

  @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND mediaId = :mediaId")
  suspend fun removePlaylistItem(playlistId: Long, mediaId: Long)

  @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId")
  suspend fun clearPlaylistItems(playlistId: Long)

  @Query("DELETE FROM playlists WHERE id = :playlistId")
  suspend fun deletePlaylist(playlistId: Long)

  @Query("DELETE FROM playlist_items WHERE mediaId NOT IN (:validAudioIds)")
  suspend fun deleteMissingAudioTracks(validAudioIds: List<Long>)

  @Query("DELETE FROM playlist_items")
  suspend fun clearAllPlaylistItems()
}

@Dao
interface QueueDao {
  @Query("SELECT * FROM playback_queue ORDER BY positionOrder ASC")
  suspend fun getQueueSnapshot(): List<QueueItemEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQueue(items: List<QueueItemEntity>)

  @Query("DELETE FROM playback_queue")
  suspend fun clearQueue()

  @Transaction
  suspend fun replaceQueue(items: List<QueueItemEntity>) {
    clearQueue()
    if (items.isNotEmpty()) insertQueue(items)
  }
}

@Dao
interface StreamHistoryDao {
  @Query("SELECT * FROM stream_history ORDER BY lastPlayedAtMs DESC LIMIT :limit")
  fun observeRecentStreams(limit: Int = 20): Flow<List<StreamHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStream(entity: StreamHistoryEntity)

  @Query("DELETE FROM stream_history WHERE url = :url")
  suspend fun deleteByUrl(url: String)

  @Query("DELETE FROM stream_history")
  suspend fun clearAll()
}
