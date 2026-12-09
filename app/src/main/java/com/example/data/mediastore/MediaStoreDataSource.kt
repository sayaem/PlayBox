package com.example.data.mediastore

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.example.core.permissions.MediaPermissionHelper
import com.example.domain.model.AudioTrack
import com.example.domain.model.VideoItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

interface MediaStoreDataSource {
  fun getAudioCollectionUri(): Uri

  fun getVideoCollectionUri(): Uri

  suspend fun queryAudioTracks(minDurationMs: Long = 5_000L): List<AudioTrack>

  suspend fun queryVideoItems(minDurationMs: Long = 2_000L): List<VideoItem>

  fun observeMediaChanges(): Flow<Unit>
}

class AndroidMediaStoreDataSource(
  private val context: Context,
) : MediaStoreDataSource {

  override fun getAudioCollectionUri(): Uri =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
      MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }

  override fun getVideoCollectionUri(): Uri =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
      MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    }

  override suspend fun queryAudioTracks(minDurationMs: Long): List<AudioTrack> {
    if (!MediaPermissionHelper.hasAudioPermission(context)) {
      return emptyList()
    }

    val tracks = mutableListOf<AudioTrack>()
    val collection = getAudioCollectionUri()

    val projection =
      buildList {
        add(MediaStore.Audio.Media._ID)
        add(MediaStore.Audio.Media.TITLE)
        add(MediaStore.Audio.Media.ARTIST)
        add(MediaStore.Audio.Media.ALBUM)
        add(MediaStore.Audio.Media.ALBUM_ID)
        add(MediaStore.Audio.Media.DURATION)
        add(MediaStore.Audio.Media.DATE_ADDED)
        add(MediaStore.Audio.Media.SIZE)
        add(MediaStore.Audio.Media.DISPLAY_NAME)
        add(MediaStore.Audio.Media.IS_MUSIC)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          add(MediaStore.Audio.Media.RELATIVE_PATH)
        } else {
          @Suppress("DEPRECATION")
          add(MediaStore.Audio.Media.DATA)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          add(MediaStore.Audio.Media.GENRE)
        }
      }.toTypedArray()

    val selection = "${MediaStore.Audio.Media.DURATION} >= ?"
    val selectionArgs = arrayOf(minDurationMs.toString())
    val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

    try {
      context.contentResolver
        .query(collection, projection, selection, selectionArgs, sortOrder)
        ?.use { cursor ->
          val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
          val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
          val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
          val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
          val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
          val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
          val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
          val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
          val displayNameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
          val isMusicCol = cursor.getColumnIndex(MediaStore.Audio.Media.IS_MUSIC)
          val pathCol =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
              @Suppress("DEPRECATION")
              cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            }
          val genreCol =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
              cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
            } else {
              -1
            }

          while (cursor.moveToNext()) {
            val isMusic = if (isMusicCol >= 0) cursor.getInt(isMusicCol) else 1
            val durationMs = cursor.getLong(durationCol).coerceAtLeast(0L)
            if (isMusic == 0 && durationMs < 30_000L) continue

            val id = cursor.getLong(idCol)
            val displayName = cursor.getString(displayNameCol).orEmpty()
            val rawTitle = cursor.getString(titleCol).orEmpty()
            val title =
              rawTitle.ifBlank { displayName.substringBeforeLast('.').ifBlank { "Untitled Track" } }
            val rawArtist = cursor.getString(artistCol).orEmpty()
            val artist =
              if (rawArtist.isBlank() || rawArtist == "<unknown>") "Unknown Artist" else rawArtist
            val rawAlbum = cursor.getString(albumCol).orEmpty()
            val album = if (rawAlbum.isBlank() || rawAlbum == "<unknown>") "Single" else rawAlbum
            val albumId = cursor.getLong(albumIdCol)
            val contentUri = ContentUris.withAppendedId(collection, id).toString()
            val artworkUri =
              if (albumId > 0L) {
                ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString()
              } else {
                null
              }
            val rawPath = if (pathCol >= 0) cursor.getString(pathCol).orEmpty() else ""
            val folderName = extractFolderName(rawPath)
            val genre = if (genreCol >= 0) cursor.getString(genreCol)?.takeIf { it.isNotBlank() } else null

            tracks.add(
              AudioTrack(
                id = id,
                title = title,
                artist = artist,
                album = album,
                albumId = albumId,
                genre = genre,
                durationMs = durationMs,
                contentUri = contentUri,
                artworkUri = artworkUri,
                folderName = folderName,
                dateAddedSec = cursor.getLong(dateAddedCol),
                sizeBytes = cursor.getLong(sizeCol).coerceAtLeast(0L),
                displayName = displayName,
              )
            )
          }
        }
    } catch (_: SecurityException) {
      return emptyList()
    }

    return tracks
  }

  override suspend fun queryVideoItems(minDurationMs: Long): List<VideoItem> {
    if (!MediaPermissionHelper.hasVideoPermission(context)) {
      return emptyList()
    }

    val videos = mutableListOf<VideoItem>()
    val collection = getVideoCollectionUri()

    val projection =
      buildList {
        add(MediaStore.Video.Media._ID)
        add(MediaStore.Video.Media.TITLE)
        add(MediaStore.Video.Media.DISPLAY_NAME)
        add(MediaStore.Video.Media.DURATION)
        add(MediaStore.Video.Media.DATE_ADDED)
        add(MediaStore.Video.Media.SIZE)
        add(MediaStore.Video.Media.WIDTH)
        add(MediaStore.Video.Media.HEIGHT)
        add(MediaStore.Video.Media.MIME_TYPE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          add(MediaStore.Video.Media.RELATIVE_PATH)
        } else {
          @Suppress("DEPRECATION")
          add(MediaStore.Video.Media.DATA)
        }
      }.toTypedArray()

    val selection = "${MediaStore.Video.Media.DURATION} >= ?"
    val selectionArgs = arrayOf(minDurationMs.toString())
    val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

    try {
      context.contentResolver
        .query(collection, projection, selection, selectionArgs, sortOrder)
        ?.use { cursor ->
          val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
          val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
          val displayNameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
          val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
          val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
          val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
          val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
          val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
          val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
          val pathCol =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              cursor.getColumnIndex(MediaStore.Video.Media.RELATIVE_PATH)
            } else {
              @Suppress("DEPRECATION")
              cursor.getColumnIndex(MediaStore.Video.Media.DATA)
            }

          while (cursor.moveToNext()) {
            val id = cursor.getLong(idCol)
            val displayName = cursor.getString(displayNameCol).orEmpty()
            val rawTitle = cursor.getString(titleCol).orEmpty()
            val title =
              rawTitle.ifBlank { displayName.substringBeforeLast('.').ifBlank { "Untitled Video" } }
            val contentUri = ContentUris.withAppendedId(collection, id).toString()
            val rawPath = if (pathCol >= 0) cursor.getString(pathCol).orEmpty() else ""
            val folderPath = extractFolderPath(rawPath)
            val folderName = extractFolderName(rawPath)

            videos.add(
              VideoItem(
                id = id,
                title = title,
                durationMs = cursor.getLong(durationCol).coerceAtLeast(0L),
                contentUri = contentUri,
                folderName = folderName,
                folderPath = folderPath,
                width = cursor.getInt(widthCol).coerceAtLeast(0),
                height = cursor.getInt(heightCol).coerceAtLeast(0),
                mimeType = cursor.getString(mimeCol).orEmpty(),
                dateAddedSec = cursor.getLong(dateAddedCol),
                sizeBytes = cursor.getLong(sizeCol).coerceAtLeast(0L),
                displayName = displayName,
              )
            )
          }
        }
    } catch (_: SecurityException) {
      return emptyList()
    }

    return videos
  }

  override fun observeMediaChanges(): Flow<Unit> = callbackFlow {
    val handler = Handler(Looper.getMainLooper())
    val observer =
      object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) {
          trySend(Unit)
        }
      }
    runCatching {
      context.contentResolver.registerContentObserver(getAudioCollectionUri(), true, observer)
      context.contentResolver.registerContentObserver(getVideoCollectionUri(), true, observer)
    }
    awaitClose {
      runCatching { context.contentResolver.unregisterContentObserver(observer) }
    }
  }

  private fun extractFolderName(rawPath: String): String {
    if (rawPath.isBlank()) return "Internal Storage"
    val normalized = rawPath.trimEnd('/')
    val folderPath =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        normalized
      } else {
        normalized.substringBeforeLast('/', "")
      }
    return folderPath.substringAfterLast('/').ifBlank { "Internal Storage" }
  }

  private fun extractFolderPath(rawPath: String): String {
    if (rawPath.isBlank()) return "/"
    val normalized = rawPath.trimEnd('/')
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      normalized.ifBlank { "/" }
    } else {
      normalized.substringBeforeLast('/', "/")
    }
  }

  private companion object {
    val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
  }
}
