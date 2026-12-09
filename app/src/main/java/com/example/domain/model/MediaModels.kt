package com.example.domain.model

enum class MediaType {
  AUDIO,
  VIDEO,
}

enum class ThemeMode {
  SYSTEM,
  DARK,
  LIGHT,
}

enum class RepeatModeOption {
  OFF,
  ONE,
  ALL,
}

enum class SortOrder {
  TITLE_ASC,
  DATE_ADDED_DESC,
  DURATION_DESC,
  ARTIST_ASC,
}

data class AudioTrack(
  val id: Long,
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
  val displayName: String = "",
)

data class VideoItem(
  val id: Long,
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
  val lastPositionMs: Long = 0L,
  val displayName: String = "",
)

data class AlbumSummary(
  val albumId: Long,
  val title: String,
  val artist: String,
  val trackCount: Int,
  val artworkUri: String?,
)

data class ArtistSummary(
  val name: String,
  val albumCount: Int,
  val trackCount: Int,
)

data class FolderSummary(
  val name: String,
  val path: String,
  val itemCount: Int,
  val mediaType: MediaType,
)

data class PlaylistSummary(
  val id: Long,
  val name: String,
  val trackCount: Int,
  val createdAtMs: Long,
)

data class QueueItemModel(
  val mediaId: Long,
  val mediaType: MediaType,
  val title: String,
  val subtitle: String,
  val contentUri: String,
  val artworkUri: String?,
  val durationMs: Long,
)

data class PlaybackStateSnapshot(
  val activeMediaId: Long? = null,
  val activeMediaType: MediaType? = null,
  val title: String = "",
  val subtitle: String = "",
  val artworkUri: String? = null,
  val isPlaying: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
  val shuffleEnabled: Boolean = false,
  val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
  val isConnected: Boolean = false,
  val queue: List<QueueItemModel> = emptyList(),
  val currentQueueIndex: Int = -1,
)

data class EqualizerBandUi(
  val index: Int,
  val centerFreqHz: Int,
  val levelMb: Int,
)

data class EqualizerUiState(
  val isSupported: Boolean = false,
  val isEnabled: Boolean = false,
  val minLevelMb: Int = -1500,
  val maxLevelMb: Int = 1500,
  val bands: List<EqualizerBandUi> = emptyList(),
  val presets: List<String> = emptyList(),
  val currentPresetIndex: Int = -1,
)

enum class AccentPalette {
  INDIGO,
  EMERALD,
  AMETHYST,
  SUNSET,
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val defaultPlaybackSpeed: Float = 1.0f,
  val resumeVideoPlayback: Boolean = true,
  val autoPlayNext: Boolean = true,
  val rememberQueue: Boolean = true,
  val minAudioDurationMs: Long = 5_000L,
  val minVideoDurationMs: Long = 2_000L,
  val equalizerEnabled: Boolean = false,
  val equalizerPresetIndex: Int = 0,
  val accentPalette: AccentPalette = AccentPalette.INDIGO,
  val studioAccentsUnlocked: Boolean = false,
)
