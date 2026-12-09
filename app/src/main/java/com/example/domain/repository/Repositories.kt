package com.example.domain.repository

import com.example.core.common.UiState
import com.example.domain.model.AccentPalette
import com.example.domain.model.AudioTrack
import com.example.domain.model.EqualizerUiState
import com.example.domain.model.MediaType
import com.example.domain.model.PlaybackStateSnapshot
import com.example.domain.model.PlaylistSummary
import com.example.domain.model.RepeatModeOption
import com.example.domain.model.SortOrder
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.domain.model.VideoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class LibrarySearchResult(
  val audioTracks: List<AudioTrack> = emptyList(),
  val videoItems: List<VideoItem> = emptyList(),
)

data class MediaHistoryRecord(
  val mediaId: Long,
  val mediaType: MediaType,
  val title: String,
  val subtitle: String,
  val contentUri: String,
  val artworkUri: String?,
  val lastPositionMs: Long,
  val durationMs: Long,
  val lastPlayedAtMs: Long,
)

data class StreamHistoryRecord(
  val url: String,
  val title: String,
  val formatLabel: String,
  val lastPlayedAtMs: Long,
)

interface MediaLibraryRepository {
  fun observeAudioTracks(sortOrder: SortOrder = SortOrder.TITLE_ASC): Flow<UiState<List<AudioTrack>>>

  fun observeVideoItems(sortOrder: SortOrder = SortOrder.DATE_ADDED_DESC): Flow<UiState<List<VideoItem>>>

  fun observeFavouriteIds(): Flow<Set<Long>>

  fun observeRecentlyPlayed(limit: Int = 20): Flow<List<MediaHistoryRecord>>

  fun observeContinueWatching(limit: Int = 10): Flow<List<MediaHistoryRecord>>

  fun observePlaylists(): Flow<List<PlaylistSummary>>

  fun observePlaylistTrackIds(playlistId: Long): Flow<List<Long>>

  suspend fun refreshLibrary()

  suspend fun searchMedia(query: String): LibrarySearchResult

  suspend fun toggleFavourite(mediaId: Long, mediaType: MediaType)

  suspend fun recordPlayback(
    mediaId: Long,
    mediaType: MediaType,
    title: String,
    subtitle: String,
    contentUri: String,
    artworkUri: String?,
    positionMs: Long,
    durationMs: Long,
  )

  suspend fun createPlaylist(name: String): Long

  suspend fun addTrackToPlaylist(playlistId: Long, mediaId: Long)

  suspend fun removeTrackFromPlaylist(playlistId: Long, mediaId: Long)

  suspend fun deletePlaylist(playlistId: Long)

  fun observeRecentStreams(limit: Int = 20): Flow<List<StreamHistoryRecord>>

  suspend fun recordStreamUrl(url: String, title: String, formatLabel: String)

  suspend fun removeRecentStream(url: String)

  suspend fun clearRecentStreams()
}

interface UserPreferencesRepository {
  val preferencesFlow: Flow<UserPreferences>

  suspend fun setThemeMode(mode: ThemeMode)

  suspend fun setDefaultPlaybackSpeed(speed: Float)

  suspend fun setResumeVideoPlayback(enabled: Boolean)

  suspend fun setAutoPlayNext(enabled: Boolean)

  suspend fun setRememberQueue(enabled: Boolean)

  suspend fun setEqualizerState(enabled: Boolean, presetIndex: Int)

  suspend fun setAccentPalette(palette: AccentPalette)

  suspend fun setStudioAccentsUnlocked(unlocked: Boolean)
}

interface PlaybackRepository {
  val playbackState: StateFlow<PlaybackStateSnapshot>

  val visualizerBands: StateFlow<List<Float>>

  val equalizerState: StateFlow<EqualizerUiState>

  fun connect()

  fun disconnect()

  fun playUri(
    mediaId: Long,
    mediaType: MediaType,
    contentUri: String,
    title: String,
    subtitle: String,
    artworkUri: String?,
    startPositionMs: Long = 0L,
  )

  fun playAudioQueue(tracks: List<AudioTrack>, startIndex: Int = 0)

  fun enqueueNext(track: AudioTrack)

  fun addToQueue(track: AudioTrack)

  fun jumpToQueueIndex(index: Int)

  fun removeFromQueue(index: Int)

  fun moveQueueItem(fromIndex: Int, toIndex: Int)

  fun clearUpcomingQueue()

  fun togglePlayPause()

  fun pauseIfPlaying()

  fun seekTo(positionMs: Long)

  fun skipToNext()

  fun skipToPrevious()

  fun setPlaybackSpeed(speed: Float)

  fun setRepeatMode(mode: RepeatModeOption)

  fun setShuffleEnabled(enabled: Boolean)

  fun setEqualizerEnabled(enabled: Boolean)

  fun selectEqualizerPreset(presetIndex: Int)

  fun setEqualizerBandLevel(bandIndex: Int, levelMb: Int)
}
