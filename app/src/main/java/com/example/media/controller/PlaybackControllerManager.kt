package com.example.media.controller

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.core.common.AppError
import com.example.core.common.AppErrorHandler
import com.example.data.local.datastore.PlayBoxPreferencesDataSource
import com.example.data.local.db.dao.MediaHistoryDao
import com.example.data.local.db.dao.QueueDao
import com.example.data.local.db.entity.MediaHistoryEntity
import com.example.data.local.db.entity.QueueItemEntity
import com.example.domain.model.AudioTrack
import com.example.domain.model.EqualizerUiState
import com.example.domain.model.MediaType
import com.example.domain.model.PlaybackStateSnapshot
import com.example.domain.model.QueueItemModel
import com.example.domain.model.RepeatModeOption
import com.example.domain.repository.PlaybackRepository
import com.example.media.audio.AudioEngineBridge
import com.example.media.service.PlayBoxPlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaybackControllerManager(
  private val context: Context,
  private val queueDao: QueueDao,
  private val mediaHistoryDao: MediaHistoryDao,
  private val preferencesDataSource: PlayBoxPreferencesDataSource,
  private val audioEngineBridge: AudioEngineBridge,
  private val errorHandler: AppErrorHandler,
) : PlaybackRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _playbackState = MutableStateFlow(PlaybackStateSnapshot())
  override val playbackState: StateFlow<PlaybackStateSnapshot> = _playbackState.asStateFlow()

  override val visualizerBands: StateFlow<List<Float>> = audioEngineBridge.visualizerBands
  override val equalizerState: StateFlow<EqualizerUiState> = audioEngineBridge.equalizerState

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var mediaController: MediaController? = null
  private var progressPollingJob: Job? = null

  private val playerListener =
    object : Player.Listener {
      override fun onIsPlayingChanged(isPlaying: Boolean) {
        _playbackState.update { it.copy(isPlaying = isPlaying) }
        if (isPlaying) {
          startProgressPolling()
        } else {
          stopProgressPolling()
          persistCurrentPlaybackState()
        }
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        syncFromController()
        persistCurrentPlaybackState()
        recordActiveMediaHistory()
      }

      override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
        syncFromController()
      }

      override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        syncFromController()
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        syncFromController()
      }

      override fun onRepeatModeChanged(repeatMode: Int) {
        syncFromController()
        persistCurrentPlaybackState()
      }

      override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        syncFromController()
        persistCurrentPlaybackState()
      }

      override fun onPlayerError(error: PlaybackException) {
        errorHandler.report(
          AppError.PlaybackFailed(
            message = error.localizedMessage ?: "Playback error encountered.",
            cause = error,
          )
        )
      }
    }

  override fun connect() {
    if (controllerFuture != null) return
    val sessionToken =
      SessionToken(context, ComponentName(context, PlayBoxPlaybackService::class.java))
    val future = MediaController.Builder(context, sessionToken).buildAsync()
    controllerFuture = future
    future.addListener(
      {
        runCatching {
          val controller = future.get()
          mediaController = controller
          controller.addListener(playerListener)
          syncFromController()
          if (controller.isPlaying) startProgressPolling()
          if (controller.mediaItemCount == 0) {
            restoreQueueIfEnabled(controller)
          }
        }.onFailure { throwable ->
          errorHandler.report(
            AppError.PlaybackFailed(
              message = "Could not connect to playback service.",
              cause = throwable,
            )
          )
        }
      },
      ContextCompat.getMainExecutor(context),
    )
  }

  override fun disconnect() {
    persistCurrentPlaybackState()
    stopProgressPolling()
    mediaController?.removeListener(playerListener)
    mediaController = null
    controllerFuture?.let { MediaController.releaseFuture(it) }
    controllerFuture = null
    _playbackState.update { it.copy(isConnected = false) }
  }

  override fun playUri(
    mediaId: Long,
    mediaType: MediaType,
    contentUri: String,
    title: String,
    subtitle: String,
    artworkUri: String?,
    startPositionMs: Long,
  ) {
    val controller = mediaController ?: return
    val item =
      buildMediaItem(
        mediaId = mediaId,
        mediaType = mediaType,
        contentUri = contentUri,
        title = title,
        subtitle = subtitle,
        artworkUri = artworkUri,
        durationMs = 0L,
      )
    controller.setMediaItem(item, startPositionMs.coerceAtLeast(0L))
    controller.prepare()
    controller.play()
    syncFromController()
  }

  override fun playAudioQueue(tracks: List<AudioTrack>, startIndex: Int) {
    val controller = mediaController ?: return
    if (tracks.isEmpty()) return
    val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
    val mediaItems =
      tracks.map { track ->
        buildMediaItem(
          mediaId = track.id,
          mediaType = MediaType.AUDIO,
          contentUri = track.contentUri,
          title = track.title,
          subtitle = track.artist,
          artworkUri = track.artworkUri,
          durationMs = track.durationMs,
        )
      }
    controller.setMediaItems(mediaItems, safeIndex, 0L)
    controller.prepare()
    controller.play()
    syncFromController()
    persistCurrentPlaybackState()
  }

  override fun enqueueNext(track: AudioTrack) {
    val controller = mediaController ?: return
    val item =
      buildMediaItem(
        mediaId = track.id,
        mediaType = MediaType.AUDIO,
        contentUri = track.contentUri,
        title = track.title,
        subtitle = track.artist,
        artworkUri = track.artworkUri,
        durationMs = track.durationMs,
      )
    if (controller.mediaItemCount == 0) {
      playAudioQueue(listOf(track), 0)
    } else {
      val insertIndex = (controller.currentMediaItemIndex + 1).coerceAtMost(controller.mediaItemCount)
      controller.addMediaItem(insertIndex, item)
      syncFromController()
      persistCurrentPlaybackState()
    }
  }

  override fun addToQueue(track: AudioTrack) {
    val controller = mediaController ?: return
    val item =
      buildMediaItem(
        mediaId = track.id,
        mediaType = MediaType.AUDIO,
        contentUri = track.contentUri,
        title = track.title,
        subtitle = track.artist,
        artworkUri = track.artworkUri,
        durationMs = track.durationMs,
      )
    if (controller.mediaItemCount == 0) {
      playAudioQueue(listOf(track), 0)
    } else {
      controller.addMediaItem(item)
      syncFromController()
      persistCurrentPlaybackState()
    }
  }

  override fun jumpToQueueIndex(index: Int) {
    val controller = mediaController ?: return
    if (index in 0 until controller.mediaItemCount) {
      controller.seekToDefaultPosition(index)
      controller.prepare()
      controller.play()
      syncFromController()
    }
  }

  override fun removeFromQueue(index: Int) {
    val controller = mediaController ?: return
    if (index in 0 until controller.mediaItemCount) {
      controller.removeMediaItem(index)
      syncFromController()
      persistCurrentPlaybackState()
    }
  }

  override fun moveQueueItem(fromIndex: Int, toIndex: Int) {
    val controller = mediaController ?: return
    val count = controller.mediaItemCount
    if (fromIndex in 0 until count && toIndex in 0 until count && fromIndex != toIndex) {
      controller.moveMediaItem(fromIndex, toIndex)
      syncFromController()
      persistCurrentPlaybackState()
    }
  }

  override fun clearUpcomingQueue() {
    val controller = mediaController ?: return
    val currentIdx = controller.currentMediaItemIndex
    if (currentIdx + 1 < controller.mediaItemCount) {
      controller.removeMediaItems(currentIdx + 1, controller.mediaItemCount)
      syncFromController()
      persistCurrentPlaybackState()
    }
  }

  override fun togglePlayPause() {
    val controller = mediaController ?: return
    if (controller.isPlaying) {
      controller.pause()
    } else {
      if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
        controller.prepare()
      }
      controller.play()
    }
  }

  override fun pauseIfPlaying() {
    val controller = mediaController ?: return
    if (controller.isPlaying) {
      controller.pause()
    }
  }

  override fun seekTo(positionMs: Long) {
    val controller = mediaController ?: return
    val clamped = positionMs.coerceAtLeast(0L)
    controller.seekTo(clamped)
    _playbackState.update { it.copy(positionMs = clamped) }
  }

  override fun skipToNext() {
    val controller = mediaController ?: return
    if (controller.hasNextMediaItem()) {
      controller.seekToNextMediaItem()
    }
  }

  override fun skipToPrevious() {
    val controller = mediaController ?: return
    if (controller.currentPosition > 3_000L) {
      controller.seekTo(0L)
    } else if (controller.hasPreviousMediaItem()) {
      controller.seekToPreviousMediaItem()
    } else {
      controller.seekTo(0L)
    }
  }

  override fun setPlaybackSpeed(speed: Float) {
    val safeSpeed = speed.coerceIn(0.25f, 3.0f)
    mediaController?.setPlaybackSpeed(safeSpeed)
    _playbackState.update { it.copy(playbackSpeed = safeSpeed) }
  }

  override fun setRepeatMode(mode: RepeatModeOption) {
    val playerMode =
      when (mode) {
        RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
        RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
        RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
      }
    mediaController?.repeatMode = playerMode
  }

  override fun setShuffleEnabled(enabled: Boolean) {
    mediaController?.shuffleModeEnabled = enabled
  }

  override fun setEqualizerEnabled(enabled: Boolean) {
    audioEngineBridge.setEqualizerEnabled(enabled)
    scope.launch(Dispatchers.IO) {
      val currentPreset = equalizerState.value.currentPresetIndex.coerceAtLeast(0)
      preferencesDataSource.setEqualizerState(enabled, currentPreset)
    }
  }

  override fun selectEqualizerPreset(presetIndex: Int) {
    audioEngineBridge.selectPreset(presetIndex)
    scope.launch(Dispatchers.IO) {
      preferencesDataSource.setEqualizerState(equalizerState.value.isEnabled, presetIndex)
    }
  }

  override fun setEqualizerBandLevel(bandIndex: Int, levelMb: Int) {
    audioEngineBridge.setBandLevel(bandIndex, levelMb)
  }

  private fun startProgressPolling() {
    if (progressPollingJob?.isActive == true) return
    progressPollingJob =
      scope.launch {
        while (isActive) {
          val controller = mediaController
          if (controller != null) {
            _playbackState.update {
              it.copy(
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = controller.duration.coerceAtLeast(it.durationMs),
              )
            }
          }
          delay(250L)
        }
      }
  }

  private fun stopProgressPolling() {
    progressPollingJob?.cancel()
    progressPollingJob = null
  }

  private fun syncFromController() {
    val controller = mediaController ?: return
    val count = controller.mediaItemCount
    val currentIndex = controller.currentMediaItemIndex
    val queue =
      (0 until count).map { idx ->
        val item = controller.getMediaItemAt(idx)
        val extras = item.mediaMetadata.extras
        val mediaType =
          extras
            ?.getString(EXTRA_MEDIA_TYPE)
            ?.let { runCatching { MediaType.valueOf(it) }.getOrNull() }
            ?: MediaType.AUDIO
        val storedDuration = extras?.getLong(EXTRA_DURATION_MS) ?: 0L
        QueueItemModel(
          mediaId = item.mediaId.toLongOrNull() ?: idx.toLong(),
          mediaType = mediaType,
          title = item.mediaMetadata.title?.toString().orEmpty(),
          subtitle = item.mediaMetadata.artist?.toString().orEmpty(),
          contentUri = item.localConfiguration?.uri?.toString().orEmpty(),
          artworkUri = item.mediaMetadata.artworkUri?.toString(),
          durationMs = storedDuration,
        )
      }

    val activeItem = queue.getOrNull(currentIndex)
    val mappedRepeat =
      when (controller.repeatMode) {
        Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
        Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
        else -> RepeatModeOption.OFF
      }

    _playbackState.update {
      it.copy(
        isConnected = true,
        activeMediaId = activeItem?.mediaId,
        activeMediaType = activeItem?.mediaType,
        title = activeItem?.title.orEmpty(),
        subtitle = activeItem?.subtitle.orEmpty(),
        artworkUri = activeItem?.artworkUri,
        isPlaying = controller.isPlaying,
        positionMs = controller.currentPosition.coerceAtLeast(0L),
        durationMs =
          controller.duration.takeIf { d -> d > 0L } ?: activeItem?.durationMs ?: 0L,
        playbackSpeed = controller.playbackParameters.speed,
        shuffleEnabled = controller.shuffleModeEnabled,
        repeatMode = mappedRepeat,
        queue = queue,
        currentQueueIndex = currentIndex,
      )
    }
  }

  private fun restoreQueueIfEnabled(controller: MediaController) {
    scope.launch(Dispatchers.IO) {
      val prefs = preferencesDataSource.preferencesFlow.first()
      if (!prefs.rememberQueue) return@launch
      val savedQueue = queueDao.getQueueSnapshot()
      if (savedQueue.isEmpty()) return@launch
      val restore = preferencesDataSource.getRestorationState()

      val items =
        savedQueue.map { entity ->
          buildMediaItem(
            mediaId = entity.mediaId,
            mediaType = runCatching { MediaType.valueOf(entity.mediaType) }.getOrDefault(MediaType.AUDIO),
            contentUri = entity.contentUri,
            title = entity.title,
            subtitle = entity.subtitle,
            artworkUri = entity.artworkUri,
            durationMs = entity.durationMs,
          )
        }
      val safeIndex = restore.queueIndex.coerceIn(0, items.lastIndex)
      scope.launch(Dispatchers.Main.immediate) {
        controller.setMediaItems(items, safeIndex, restore.positionMs)
        controller.repeatMode =
          when (restore.repeatMode) {
            RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
            RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
            RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
          }
        controller.shuffleModeEnabled = restore.shuffleEnabled
        controller.setPlaybackSpeed(prefs.defaultPlaybackSpeed)
        controller.prepare()
        syncFromController()
      }
    }
  }

  private fun persistCurrentPlaybackState() {
    val snapshot = _playbackState.value
    if (!snapshot.isConnected) return
    scope.launch(Dispatchers.IO) {
      val prefs = preferencesDataSource.preferencesFlow.first()
      if (!prefs.rememberQueue) return@launch
      val entities =
        snapshot.queue.mapIndexed { idx, item ->
          QueueItemEntity(
            positionOrder = idx,
            mediaId = item.mediaId,
            mediaType = item.mediaType.name,
            title = item.title,
            subtitle = item.subtitle,
            contentUri = item.contentUri,
            artworkUri = item.artworkUri,
            durationMs = item.durationMs,
          )
        }
      queueDao.replaceQueue(entities)
      preferencesDataSource.saveRestorationState(
        queueIndex = snapshot.currentQueueIndex,
        positionMs = snapshot.positionMs,
        repeatMode = snapshot.repeatMode,
        shuffleEnabled = snapshot.shuffleEnabled,
      )
    }
  }

  private fun recordActiveMediaHistory() {
    val snapshot = _playbackState.value
    val activeId = snapshot.activeMediaId ?: return
    val activeItem = snapshot.queue.getOrNull(snapshot.currentQueueIndex) ?: return
    scope.launch(Dispatchers.IO) {
      mediaHistoryDao.upsertHistory(
        MediaHistoryEntity(
          mediaId = activeId,
          mediaType = activeItem.mediaType.name,
          title = activeItem.title,
          subtitle = activeItem.subtitle,
          contentUri = activeItem.contentUri,
          artworkUri = activeItem.artworkUri,
          lastPositionMs = snapshot.positionMs,
          durationMs = snapshot.durationMs,
          lastPlayedAtMs = System.currentTimeMillis(),
        )
      )
    }
  }

  private fun buildMediaItem(
    mediaId: Long,
    mediaType: MediaType,
    contentUri: String,
    title: String,
    subtitle: String,
    artworkUri: String?,
    durationMs: Long,
  ): MediaItem {
    val extras =
      Bundle().apply {
        putString(EXTRA_MEDIA_TYPE, mediaType.name)
        putLong(EXTRA_DURATION_MS, durationMs)
      }
    val metadataBuilder =
      MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(subtitle)
        .setExtras(extras)
    if (!artworkUri.isNullOrBlank()) {
      metadataBuilder.setArtworkUri(Uri.parse(artworkUri))
    }
    return MediaItem.Builder()
      .setMediaId(mediaId.toString())
      .setUri(contentUri)
      .setMediaMetadata(metadataBuilder.build())
      .build()
  }

  private companion object {
    const val EXTRA_MEDIA_TYPE = "playbox_media_type"
    const val EXTRA_DURATION_MS = "playbox_duration_ms"
  }
}
