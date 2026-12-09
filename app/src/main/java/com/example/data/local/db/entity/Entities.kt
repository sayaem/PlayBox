package com.example.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_audio")
data class CachedAudioEntity(
  @PrimaryKey val id: Long,
  val title: String,
  val artist: String,
  val album: String,
  val albumId: Long,
  val genre: String?,
  val durationMs: Long,
  val contentUri: String,
  val artworkUri: String?,
  val folderName: String,
  val dateAddedSec: Long,
  val sizeBytes: Long,
  val displayName: String,
)

@Entity(tableName = "cached_video")
data class CachedVideoEntity(
  @PrimaryKey val id: Long,
  val title: String,
  val durationMs: Long,
  val contentUri: String,
  val folderName: String,
  val folderPath: String,
  val width: Int,
  val height: Int,
  val mimeType: String,
  val dateAddedSec: Long,
  val sizeBytes: Long,
  val displayName: String,
)

@Entity(tableName = "media_history")
data class MediaHistoryEntity(
  @PrimaryKey val mediaId: Long,
  val mediaType: String,
  val title: String,
  val subtitle: String,
  val contentUri: String,
  val artworkUri: String?,
  val lastPositionMs: Long,
  val durationMs: Long,
  val lastPlayedAtMs: Long,
)

@Entity(tableName = "favourite_media")
data class FavouriteMediaEntity(
  @PrimaryKey val mediaId: Long,
  val mediaType: String,
  val addedAtMs: Long,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAtMs: Long,
)

@Entity(
  tableName = "playlist_items",
  primaryKeys = ["playlistId", "mediaId"],
)
data class PlaylistItemCrossRef(
  val playlistId: Long,
  val mediaId: Long,
  val positionOrder: Int,
  val addedAtMs: Long,
)

@Entity(tableName = "playback_queue")
data class QueueItemEntity(
  @PrimaryKey val positionOrder: Int,
  val mediaId: Long,
  val mediaType: String,
  val title: String,
  val subtitle: String,
  val contentUri: String,
  val artworkUri: String?,
  val durationMs: Long,
)

@Entity(tableName = "stream_history")
data class StreamHistoryEntity(
  @PrimaryKey val url: String,
  val title: String,
  val formatLabel: String,
  val lastPlayedAtMs: Long,
)
