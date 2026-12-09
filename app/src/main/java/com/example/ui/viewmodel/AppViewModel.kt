package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.common.AppError
import com.example.core.common.AppErrorHandler
import com.example.core.di.AppContainer
import com.example.core.network.ConnectivityMonitor
import com.example.core.permissions.MediaPermissionHelper
import com.example.core.permissions.MediaPermissionStatus
import com.example.domain.model.AccentPalette
import com.example.domain.model.EqualizerUiState
import com.example.domain.model.PlaybackStateSnapshot
import com.example.domain.model.RepeatModeOption
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.domain.repository.PlaybackRepository
import com.example.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
  private val userPreferencesRepository: UserPreferencesRepository,
  private val playbackRepository: PlaybackRepository,
  connectivityMonitor: ConnectivityMonitor,
  errorHandler: AppErrorHandler,
) : ViewModel() {

  val userPreferences: StateFlow<UserPreferences> =
    userPreferencesRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferences(),
    )

  val playbackState: StateFlow<PlaybackStateSnapshot> = playbackRepository.playbackState

  val visualizerBands: StateFlow<List<Float>> = playbackRepository.visualizerBands

  val equalizerState: StateFlow<EqualizerUiState> = playbackRepository.equalizerState

  val isOnline: StateFlow<Boolean> = connectivityMonitor.isOnline

  val errors: SharedFlow<AppError> = errorHandler.errors

  private val _permissionStatus = MutableStateFlow(MediaPermissionStatus.DENIED)
  val permissionStatus: StateFlow<MediaPermissionStatus> = _permissionStatus.asStateFlow()

  fun refreshPermissionStatus(context: Context) {
    _permissionStatus.value = MediaPermissionHelper.checkMediaPermissionStatus(context)
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { userPreferencesRepository.setThemeMode(mode) }
  }

  fun setDefaultPlaybackSpeed(speed: Float) {
    viewModelScope.launch {
      userPreferencesRepository.setDefaultPlaybackSpeed(speed)
      playbackRepository.setPlaybackSpeed(speed)
    }
  }

  fun setResumeVideoPlayback(enabled: Boolean) {
    viewModelScope.launch { userPreferencesRepository.setResumeVideoPlayback(enabled) }
  }

  fun setAutoPlayNext(enabled: Boolean) {
    viewModelScope.launch { userPreferencesRepository.setAutoPlayNext(enabled) }
  }

  fun setRememberQueue(enabled: Boolean) {
    viewModelScope.launch { userPreferencesRepository.setRememberQueue(enabled) }
  }

  fun setAccentPalette(palette: AccentPalette) {
    viewModelScope.launch { userPreferencesRepository.setAccentPalette(palette) }
  }

  fun setStudioAccentsUnlocked(unlocked: Boolean) {
    viewModelScope.launch { userPreferencesRepository.setStudioAccentsUnlocked(unlocked) }
  }

  fun togglePlayPause() = playbackRepository.togglePlayPause()

  fun pauseAudioIfPlaying() = playbackRepository.pauseIfPlaying()

  fun seekTo(positionMs: Long) = playbackRepository.seekTo(positionMs)

  fun skipToNext() = playbackRepository.skipToNext()

  fun skipToPrevious() = playbackRepository.skipToPrevious()

  fun jumpToQueueIndex(index: Int) = playbackRepository.jumpToQueueIndex(index)

  fun removeFromQueue(index: Int) = playbackRepository.removeFromQueue(index)

  fun moveQueueItem(fromIndex: Int, toIndex: Int) =
    playbackRepository.moveQueueItem(fromIndex, toIndex)

  fun clearUpcomingQueue() = playbackRepository.clearUpcomingQueue()

  fun toggleShuffle() {
    playbackRepository.setShuffleEnabled(!playbackState.value.shuffleEnabled)
  }

  fun cycleRepeatMode() {
    val nextMode =
      when (playbackState.value.repeatMode) {
        RepeatModeOption.OFF -> RepeatModeOption.ALL
        RepeatModeOption.ALL -> RepeatModeOption.ONE
        RepeatModeOption.ONE -> RepeatModeOption.OFF
      }
    playbackRepository.setRepeatMode(nextMode)
  }

  fun setEqualizerEnabled(enabled: Boolean) = playbackRepository.setEqualizerEnabled(enabled)

  fun selectEqualizerPreset(index: Int) = playbackRepository.selectEqualizerPreset(index)

  fun setEqualizerBandLevel(bandIndex: Int, levelMb: Int) =
    playbackRepository.setEqualizerBandLevel(bandIndex, levelMb)

  companion object {
    fun factory(container: AppContainer): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return AppViewModel(
            userPreferencesRepository = container.userPreferencesRepository,
            playbackRepository = container.playbackRepository,
            connectivityMonitor = container.connectivityMonitor,
            errorHandler = container.errorHandler,
          )
            as T
        }
      }
  }
}
