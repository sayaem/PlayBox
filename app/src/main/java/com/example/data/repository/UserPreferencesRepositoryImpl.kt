package com.example.data.repository

import com.example.data.local.datastore.PlayBoxPreferencesDataSource
import com.example.domain.model.AccentPalette
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class UserPreferencesRepositoryImpl(
  private val dataSource: PlayBoxPreferencesDataSource,
) : UserPreferencesRepository {

  override val preferencesFlow: Flow<UserPreferences> = dataSource.preferencesFlow

  override suspend fun setThemeMode(mode: ThemeMode) {
    dataSource.setThemeMode(mode)
  }

  override suspend fun setDefaultPlaybackSpeed(speed: Float) {
    dataSource.setDefaultPlaybackSpeed(speed)
  }

  override suspend fun setResumeVideoPlayback(enabled: Boolean) {
    dataSource.setResumeVideoPlayback(enabled)
  }

  override suspend fun setAutoPlayNext(enabled: Boolean) {
    dataSource.setAutoPlayNext(enabled)
  }

  override suspend fun setRememberQueue(enabled: Boolean) {
    dataSource.setRememberQueue(enabled)
  }

  override suspend fun setEqualizerState(enabled: Boolean, presetIndex: Int) {
    dataSource.setEqualizerState(enabled, presetIndex)
  }

  override suspend fun setAccentPalette(palette: AccentPalette) {
    dataSource.setAccentPalette(palette)
  }

  override suspend fun setStudioAccentsUnlocked(unlocked: Boolean) {
    dataSource.setStudioAccentsUnlocked(unlocked)
  }
}
