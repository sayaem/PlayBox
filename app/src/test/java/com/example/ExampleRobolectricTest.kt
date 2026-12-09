package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.permissions.MediaPermissionHelper
import com.example.core.permissions.MediaPermissionStatus
import com.example.data.local.db.entity.CachedAudioEntity
import com.example.data.local.db.entity.CachedVideoEntity
import com.example.domain.model.AccentPalette
import com.example.domain.model.MediaType
import com.example.domain.model.ThemeMode
import com.example.ui.viewmodel.LibraryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

  @Test
  fun `app name matches PlayBox`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PlayBox", appName)
  }

  @Test
  fun `media permissions distinguish granted partial and denied states`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val shadowApp = shadowOf(app)

    assertEquals(MediaPermissionStatus.DENIED, MediaPermissionHelper.checkMediaPermissionStatus(app))

    shadowApp.grantPermissions(Manifest.permission.READ_MEDIA_AUDIO)
    assertEquals(MediaPermissionStatus.PARTIAL, MediaPermissionHelper.checkMediaPermissionStatus(app))

    shadowApp.grantPermissions(Manifest.permission.READ_MEDIA_VIDEO)
    assertEquals(MediaPermissionStatus.GRANTED, MediaPermissionHelper.checkMediaPermissionStatus(app))
  }

  @Test
  fun `preferences repository persists theme mode playback and studio accent settings`() = runTest {
    val app = ApplicationProvider.getApplicationContext<PlayBoxApplication>()
    app.container.userPreferencesRepository.setThemeMode(ThemeMode.DARK)
    app.container.userPreferencesRepository.setDefaultPlaybackSpeed(1.5f)
    app.container.userPreferencesRepository.setEqualizerState(enabled = true, presetIndex = 2)
    app.container.userPreferencesRepository.setStudioAccentsUnlocked(true)
    app.container.userPreferencesRepository.setAccentPalette(AccentPalette.EMERALD)

    val prefs = app.container.userPreferencesRepository.preferencesFlow.first()
    assertEquals(ThemeMode.DARK, prefs.themeMode)
    assertEquals(1.5f, prefs.defaultPlaybackSpeed)
    assertTrue(prefs.equalizerEnabled)
    assertEquals(2, prefs.equalizerPresetIndex)
    assertTrue(prefs.studioAccentsUnlocked)
    assertEquals(AccentPalette.EMERALD, prefs.accentPalette)
  }

  @Test
  fun `room cached media search playlists and video resume history work seamlessly`() = runTest {
    val app = ApplicationProvider.getApplicationContext<PlayBoxApplication>()
    val dao = app.container.database.cachedMediaDao()
    dao.replaceAudioCache(
      listOf(
        CachedAudioEntity(
          id = 101L,
          title = "Midnight Skyline",
          artist = "Neon Pulse",
          album = "Synth Horizons",
          albumId = 10L,
          genre = "Electronic",
          durationMs = 215_000L,
          contentUri = "content://media/external/audio/media/101",
          artworkUri = null,
          folderName = "Music",
          dateAddedSec = 1000L,
          sizeBytes = 4_200_000L,
          displayName = "midnight_skyline.mp3",
        )
      )
    )
    dao.replaceVideoCache(
      listOf(
        CachedVideoEntity(
          id = 202L,
          title = "Studio Session",
          durationMs = 64_000L,
          contentUri = "content://media/external/video/media/202",
          folderName = "Movies",
          folderPath = "Movies",
          width = 1920,
          height = 1080,
          mimeType = "video/mp4",
          dateAddedSec = 2000L,
          sizeBytes = 18_000_000L,
          displayName = "studio_session_cut.mp4",
        )
      )
    )

    val byFilename = app.container.mediaLibraryRepository.searchMedia("skyline.mp3")
    assertEquals(1, byFilename.audioTracks.size)
    assertEquals("Midnight Skyline", byFilename.audioTracks.first().title)

    val playlistId = app.container.mediaLibraryRepository.createPlaylist("Night Drive")
    app.container.mediaLibraryRepository.addTrackToPlaylist(playlistId, 101L)
    val trackIds = app.container.mediaLibraryRepository.observePlaylistTrackIds(playlistId).first()
    assertEquals(listOf(101L), trackIds)

    app.container.mediaLibraryRepository.toggleFavourite(101L, MediaType.AUDIO)
    assertTrue(app.container.mediaLibraryRepository.observeFavouriteIds().first().contains(101L))
    app.container.mediaLibraryRepository.toggleFavourite(101L, MediaType.AUDIO)
    assertFalse(app.container.mediaLibraryRepository.observeFavouriteIds().first().contains(101L))

    // Video mid-way position appears in Continue Watching
    app.container.mediaLibraryRepository.recordPlayback(
      mediaId = 202L,
      mediaType = MediaType.VIDEO,
      title = "Studio Session",
      subtitle = "Movies",
      contentUri = "content://media/external/video/media/202",
      artworkUri = "content://media/external/video/media/202",
      positionMs = 24_000L,
      durationMs = 64_000L,
    )
    val continueWatching = app.container.mediaLibraryRepository.observeContinueWatching().first()
    assertEquals(1, continueWatching.size)
    assertEquals(202L, continueWatching.first().mediaId)
    assertEquals(24_000L, continueWatching.first().lastPositionMs)
  }

  @Test
  fun `ad manager never interrupts playback or shows interstitials without activity and consent`() {
    val app = ApplicationProvider.getApplicationContext<PlayBoxApplication>()
    val adManager = app.container.adManager
    assertFalse(adManager.maybeShowInterstitialOnNaturalExit(activity = null, isAudioPlaying = true))
    assertFalse(adManager.maybeShowInterstitialOnNaturalExit(activity = null, isAudioPlaying = false))
    assertEquals(null, adManager.nativeAd.value)
  }

  @Test
  fun `library view model updates search query state`() {
    val app = ApplicationProvider.getApplicationContext<PlayBoxApplication>()
    val viewModel =
      LibraryViewModel(
        mediaLibraryRepository = app.container.mediaLibraryRepository,
        playbackRepository = app.container.playbackRepository,
      )
    viewModel.onSearchQueryChange("ambient")
    assertEquals("ambient", viewModel.searchQuery.value)
  }

  @Test
  fun `stream url validator supports direct streams and rejects website watch pages`() {
    val hlsResult =
      com.example.core.common.StreamUrlValidator.validate(
        "https://cdn.example.com/cinema/trailer_master.m3u8"
      )
    assertTrue(hlsResult is com.example.core.common.StreamValidationResult.Valid)
    assertEquals("HLS", (hlsResult as com.example.core.common.StreamValidationResult.Valid).formatLabel)

    val dashResult =
      com.example.core.common.StreamUrlValidator.validate("https://media.example.org/clip.mpd")
    assertTrue(dashResult is com.example.core.common.StreamValidationResult.Valid)
    assertEquals("DASH", (dashResult as com.example.core.common.StreamValidationResult.Valid).formatLabel)

    val watchPageResult =
      com.example.core.common.StreamUrlValidator.validate("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    assertTrue(watchPageResult is com.example.core.common.StreamValidationResult.Invalid)

    val badSchemeResult =
      com.example.core.common.StreamUrlValidator.validate("ftp://files.example.com/movie.mp4")
    assertTrue(badSchemeResult is com.example.core.common.StreamValidationResult.Invalid)
  }

  @Test
  fun `recent streams persist and remove cleanly in room`() = runTest {
    val app = ApplicationProvider.getApplicationContext<PlayBoxApplication>()
    val repo = app.container.mediaLibraryRepository
    repo.recordStreamUrl(
      url = "https://example.com/sample.mp4",
      title = "Sample",
      formatLabel = "MP4",
    )
    val initial = repo.observeRecentStreams().first()
    assertEquals(1, initial.size)
    assertEquals("https://example.com/sample.mp4", initial.first().url)

    repo.removeRecentStream("https://example.com/sample.mp4")
    val afterRemove = repo.observeRecentStreams().first()
    assertTrue(afterRemove.isEmpty())
  }
}
