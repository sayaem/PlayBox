package com.example.data.repository

import android.content.Context
import com.example.core.common.AppError
import com.example.core.common.AppErrorHandler
import com.example.core.common.UiState
import com.example.core.permissions.MediaPermissionHelper
import com.example.data.local.datastore.PlayBoxPreferencesDataSource
import com.example.data.local.db.dao.CachedMediaDao
import com.example.data.local.db.dao.FavouriteMediaDao
import com.example.data.local.db.dao.MediaHistoryDao
import com.example.data.local.db.dao.PlaylistDao
import com.example.data.local.db.dao.StreamHistoryDao
import com.example.data.local.db.entity.CachedAudioEntity
import com.example.data.local.db.entity.CachedVideoEntity
import com.example.data.local.db.entity.FavouriteMediaEntity
import com.example.data.local.db.entity.MediaHistoryEntity
import com.example.data.local.db.entity.PlaylistEntity
import com.example.data.local.db.entity.PlaylistItemCrossRef
import com.example.data.local.db.entity.StreamHistoryEntity
import com.example.data.mediastore.MediaStoreDataSource
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.PlaylistSummary
import com.example.domain.model.SortOrder
import com.example.domain.model.VideoItem
import com.example.domain.repository.LibrarySearchResult
import com.example.domain.repository.MediaHistoryRecord
import com.example.domain.repository.MediaLibraryRepository
import com.example.domain.repository.StreamHistoryRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class)
class MediaLibraryRepositoryImpl(
  private val context: Context,
  private val mediaStoreDataSource: MediaStoreDataSource,
  private val cachedMediaDao: CachedMediaDao,
  private val mediaHistoryDao: MediaHistoryDao,
  private val favouriteMediaDao: FavouriteMediaDao,
  private val playlistDao: PlaylistDao,
  private val streamHistoryDao: StreamHistoryDao,
  private val preferencesDataSource: PlayBoxPreferencesDataSource,
  private val errorHandler: AppErrorHandler,
) : MediaLibraryRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val refreshMutex = Mutex()
  private val isRefreshing = MutableStateFlow(false)
  private val lastError = MutableStateFlow<AppError?>(null)

  init {
    scope.launch {
      mediaStoreDataSource
        .observeMediaChanges()
        .debounce(600L)
        .collect { refreshLibrary() }
    }
  }

  override fun observeAudioTracks(sortOrder: SortOrder): Flow<UiState<List<AudioTrack>>> =
    combine(cachedMediaDao.observeAudioTracks(), isRefreshing, lastError) { entities, loading, err ->
      when {
        loading && entities.isEmpty() -> UiState.Loading
        err != null && entities.isEmpty() -> UiState.Error(err)
        else -> {
          val tracks = entities.map { it.toDomain() }
          val sorted =
            when (sortOrder) {
              SortOrder.TITLE_ASC -> tracks.sortedBy { it.title.lowercase() }
              SortOrder.DATE_ADDED_DESC -> tracks.sortedByDescending { it.dateAddedSec }
              SortOrder.DURATION_DESC -> tracks.sortedByDescending { it.durationMs }
              SortOrder.ARTIST_ASC -> tracks.sortedBy { it.artist.lowercase() }
            }
          UiState.Success(sorted)
        }
      }
    }

  override fun observeVideoItems(sortOrder: SortOrder): Flow<UiState<List<VideoItem>>> =
    combine(
      cachedMediaDao.observeVideoItems(),
      mediaHistoryDao.observeVideoPositions(),
      isRefreshing,
      lastError,
    ) { entities, positions, loading, err ->
      when {
        loading && entities.isEmpty() -> UiState.Loading
        err != null && entities.isEmpty() -> UiState.Error(err)
        else -> {
          val posMap = positions.associate { it.mediaId to it.lastPositionMs }
          val videos = entities.map { it.toDomain(lastPositionMs = posMap[it.id] ?: 0L) }
          val sorted =
            when (sortOrder) {
              SortOrder.TITLE_ASC -> videos.sortedBy { it.title.lowercase() }
              SortOrder.DATE_ADDED_DESC -> videos.sortedByDescending { it.dateAddedSec }
              SortOrder.DURATION_DESC -> videos.sortedByDescending { it.durationMs }
              SortOrder.ARTIST_ASC -> videos.sortedBy { it.folderName.lowercase() }
            }
          UiState.Success(sorted)
        }
      }
    }

  override fun observeFavouriteIds(): Flow<Set<Long>> =
    favouriteMediaDao.observeAllFavourites().map { list -> list.map { it.mediaId }.toSet() }

  override fun observeRecentlyPlayed(limit: Int): Flow<List<MediaHistoryRecord>> =
    mediaHistoryDao.observeRecentlyPlayed(limit).map { entities ->
      entities.map { it.toDomain() }
    }

  override fun observeContinueWatching(limit: Int): Flow<List<MediaHistoryRecord>> =
    mediaHistoryDao.observeContinueWatching(limit).map { entities ->
      entities.map { it.toDomain() }
    }

  override fun observePlaylists(): Flow<List<PlaylistSummary>> =
    combine(playlistDao.observePlaylists(), playlistDao.observeAllPlaylistItems()) {
      playlists,
      items ->
      val countsByPlaylist = items.groupingBy { it.playlistId }.eachCount()
      playlists.map { playlist ->
        PlaylistSummary(
          id = playlist.id,
          name = playlist.name,
          trackCount = countsByPlaylist[playlist.id] ?: 0,
          createdAtMs = playlist.createdAtMs,
        )
      }
    }

  override fun observePlaylistTrackIds(playlistId: Long): Flow<List<Long>> =
    playlistDao.observeTrackIdsForPlaylist(playlistId)

  override suspend fun refreshLibrary() =
    withContext(Dispatchers.IO) {
      refreshMutex.withLock {
        isRefreshing.value = true
        lastError.value = null
        runCatching {
          val prefs = preferencesDataSource.preferencesFlow.first()
          val hasAudioPerm = MediaPermissionHelper.hasAudioPermission(context)
          val hasVideoPerm = MediaPermissionHelper.hasVideoPermission(context)
          val hasFullVideoPerm = MediaPermissionHelper.hasFullVideoPermission(context)

          if (hasAudioPerm) {
            val tracks = mediaStoreDataSource.queryAudioTracks(prefs.minAudioDurationMs)
            cachedMediaDao.replaceAudioCache(tracks.map { it.toEntity() })
            val validAudioIds = tracks.map { it.id }
            if (validAudioIds.isEmpty()) {
              favouriteMediaDao.clearByType(MediaType.AUDIO.name)
              mediaHistoryDao.clearByType(MediaType.AUDIO.name)
              playlistDao.clearAllPlaylistItems()
            } else {
              favouriteMediaDao.deleteMissingByType(MediaType.AUDIO.name, validAudioIds)
              mediaHistoryDao.deleteMissingByType(MediaType.AUDIO.name, validAudioIds)
              playlistDao.deleteMissingAudioTracks(validAudioIds)
            }
          } else {
            cachedMediaDao.clearAudio()
          }

          if (hasVideoPerm) {
            val videos = mediaStoreDataSource.queryVideoItems(prefs.minVideoDurationMs)
            cachedMediaDao.replaceVideoCache(videos.map { it.toEntity() })
            if (hasFullVideoPerm) {
              val validVideoIds = videos.map { it.id }
              if (validVideoIds.isEmpty()) {
                favouriteMediaDao.clearByType(MediaType.VIDEO.name)
                mediaHistoryDao.clearByType(MediaType.VIDEO.name)
              } else {
                favouriteMediaDao.deleteMissingByType(MediaType.VIDEO.name, validVideoIds)
                mediaHistoryDao.deleteMissingByType(MediaType.VIDEO.name, validVideoIds)
              }
            }
          } else {
            cachedMediaDao.clearVideos()
          }
        }.onFailure { throwable ->
          val error = AppError.MediaLoadFailed(cause = throwable)
          lastError.value = error
          errorHandler.report(error)
        }
        isRefreshing.value = false
      }
    }

  override suspend fun searchMedia(query: String): LibrarySearchResult =
    withContext(Dispatchers.Default) {
      val trimmed = query.trim().lowercase()
      if (trimmed.isEmpty()) return@withContext LibrarySearchResult()
      val currentAudio = cachedMediaDao.getAudioSnapshot().map { it.toDomain() }
      val currentVideos = cachedMediaDao.getVideoSnapshot().map { it.toDomain(0L) }
      LibrarySearchResult(
        audioTracks =
          currentAudio.filter {
            it.title.lowercase().contains(trimmed) ||
              it.artist.lowercase().contains(trimmed) ||
              it.album.lowercase().contains(trimmed) ||
              it.folderName.lowercase().contains(trimmed) ||
              it.displayName.lowercase().contains(trimmed)
          },
        videoItems =
          currentVideos.filter {
            it.title.lowercase().contains(trimmed) ||
              it.folderName.lowercase().contains(trimmed) ||
              it.displayName.lowercase().contains(trimmed)
          },
      )
    }

  override suspend fun toggleFavourite(mediaId: Long, mediaType: MediaType) {
    runCatching {
      if (favouriteMediaDao.isFavourite(mediaId)) {
        favouriteMediaDao.deleteByMediaId(mediaId)
      } else {
        favouriteMediaDao.insertFavourite(
          FavouriteMediaEntity(
            mediaId = mediaId,
            mediaType = mediaType.name,
            addedAtMs = System.currentTimeMillis(),
          )
        )
      }
    }.onFailure { errorHandler.report(AppError.StorageFailed(cause = it)) }
  }

  override suspend fun recordPlayback(
    mediaId: Long,
    mediaType: MediaType,
    title: String,
    subtitle: String,
    contentUri: String,
    artworkUri: String?,
    positionMs: Long,
    durationMs: Long,
  ) {
    runCatching {
      mediaHistoryDao.upsertHistory(
        MediaHistoryEntity(
          mediaId = mediaId,
          mediaType = mediaType.name,
          title = title,
          subtitle = subtitle,
          contentUri = contentUri,
          artworkUri = artworkUri,
          lastPositionMs = positionMs,
          durationMs = durationMs,
          lastPlayedAtMs = System.currentTimeMillis(),
        )
      )
    }.onFailure { errorHandler.report(AppError.StorageFailed(cause = it)) }
  }

  override suspend fun createPlaylist(name: String): Long =
    playlistDao.insertPlaylist(
      PlaylistEntity(
        name = name.trim(),
        createdAtMs = System.currentTimeMillis(),
      )
    )

  override suspend fun addTrackToPlaylist(playlistId: Long, mediaId: Long) {
    val nextPosition = playlistDao.getTrackCount(playlistId)
    playlistDao.insertPlaylistItem(
      PlaylistItemCrossRef(
        playlistId = playlistId,
        mediaId = mediaId,
        positionOrder = nextPosition,
        addedAtMs = System.currentTimeMillis(),
      )
    )
  }

  override suspend fun removeTrackFromPlaylist(playlistId: Long, mediaId: Long) {
    playlistDao.removePlaylistItem(playlistId, mediaId)
  }

  override suspend fun deletePlaylist(playlistId: Long) {
    playlistDao.clearPlaylistItems(playlistId)
    playlistDao.deletePlaylist(playlistId)
  }

  override fun observeRecentStreams(limit: Int): Flow<List<StreamHistoryRecord>> =
    streamHistoryDao.observeRecentStreams(limit).map { entities ->
      entities.map { entity ->
        StreamHistoryRecord(
          url = entity.url,
          title = entity.title,
          formatLabel = entity.formatLabel,
          lastPlayedAtMs = entity.lastPlayedAtMs,
        )
      }
    }

  override suspend fun recordStreamUrl(url: String, title: String, formatLabel: String) {
    runCatching {
      streamHistoryDao.upsertStream(
        StreamHistoryEntity(
          url = url,
          title = title,
          formatLabel = formatLabel,
          lastPlayedAtMs = System.currentTimeMillis(),
        )
      )
    }.onFailure { errorHandler.report(AppError.StorageFailed(cause = it)) }
  }

  override suspend fun removeRecentStream(url: String) {
    runCatching { streamHistoryDao.deleteByUrl(url) }
      .onFailure { errorHandler.report(AppError.StorageFailed(cause = it)) }
  }

  override suspend fun clearRecentStreams() {
    runCatching { streamHistoryDao.clearAll() }
      .onFailure { errorHandler.report(AppError.StorageFailed(cause = it)) }
  }

  private fun CachedAudioEntity.toDomain(): AudioTrack =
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
      dateAddedSec = dateAddedSec,
      sizeBytes = sizeBytes,
      displayName = displayName,
    )

  private fun AudioTrack.toEntity(): CachedAudioEntity =
    CachedAudioEntity(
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
      dateAddedSec = dateAddedSec,
      sizeBytes = sizeBytes,
      displayName = displayName,
    )

  private fun CachedVideoEntity.toDomain(lastPositionMs: Long): VideoItem =
    VideoItem(
      id = id,
      title = title,
      durationMs = durationMs,
      contentUri = contentUri,
      folderName = folderName,
      folderPath = folderPath,
      width = width,
      height = height,
      mimeType = mimeType,
      dateAddedSec = dateAddedSec,
      sizeBytes = sizeBytes,
      lastPositionMs = lastPositionMs,
      displayName = displayName,
    )

  private fun VideoItem.toEntity(): CachedVideoEntity =
    CachedVideoEntity(
      id = id,
      title = title,
      durationMs = durationMs,
      contentUri = contentUri,
      folderName = folderName,
      folderPath = folderPath,
      width = width,
      height = height,
      mimeType = mimeType,
      dateAddedSec = dateAddedSec,
      sizeBytes = sizeBytes,
      displayName = displayName,
    )

  private fun MediaHistoryEntity.toDomain(): MediaHistoryRecord =
    MediaHistoryRecord(
      mediaId = mediaId,
      mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.AUDIO),
      title = title,
      subtitle = subtitle,
      contentUri = contentUri,
      artworkUri = artworkUri,
      lastPositionMs = lastPositionMs,
      durationMs = durationMs,
      lastPlayedAtMs = lastPlayedAtMs,
    )
}
