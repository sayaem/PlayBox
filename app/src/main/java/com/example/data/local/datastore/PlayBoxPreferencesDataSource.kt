package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccentPalette
import com.example.domain.model.RepeatModeOption
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.playBoxDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "playbox_preferences"
)

data class PlaybackRestorationState(
  val queueIndex: Int = 0,
  val positionMs: Long = 0L,
  val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
  val shuffleEnabled: Boolean = false,
)

class PlayBoxPreferencesDataSource(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DEFAULT_PLAYBACK_SPEED = floatPreferencesKey("default_playback_speed")
    val RESUME_VIDEO_PLAYBACK = booleanPreferencesKey("resume_video_playback")
    val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
    val REMEMBER_QUEUE = booleanPreferencesKey("remember_queue")
    val MIN_AUDIO_DURATION_MS = longPreferencesKey("min_audio_duration_ms")
    val MIN_VIDEO_DURATION_MS = longPreferencesKey("min_video_duration_ms")
    val EQUALIZER_ENABLED = booleanPreferencesKey("equalizer_enabled")
    val EQUALIZER_PRESET_INDEX = intPreferencesKey("equalizer_preset_index")
    val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
    val STUDIO_ACCENTS_UNLOCKED = booleanPreferencesKey("studio_accents_unlocked")

    val RESTORE_QUEUE_INDEX = intPreferencesKey("restore_queue_index")
    val RESTORE_POSITION_MS = longPreferencesKey("restore_position_ms")
    val RESTORE_REPEAT_MODE = stringPreferencesKey("restore_repeat_mode")
    val RESTORE_SHUFFLE_ENABLED = booleanPreferencesKey("restore_shuffle_enabled")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.playBoxDataStore.data.map { prefs ->
      val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
      val themeMode =
        runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
      val accentName = prefs[Keys.ACCENT_PALETTE] ?: AccentPalette.INDIGO.name
      val accentPalette =
        runCatching { AccentPalette.valueOf(accentName) }.getOrDefault(AccentPalette.INDIGO)
      UserPreferences(
        themeMode = themeMode,
        defaultPlaybackSpeed = prefs[Keys.DEFAULT_PLAYBACK_SPEED] ?: 1.0f,
        resumeVideoPlayback = prefs[Keys.RESUME_VIDEO_PLAYBACK] ?: true,
        autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
        rememberQueue = prefs[Keys.REMEMBER_QUEUE] ?: true,
        minAudioDurationMs = prefs[Keys.MIN_AUDIO_DURATION_MS] ?: 5_000L,
        minVideoDurationMs = prefs[Keys.MIN_VIDEO_DURATION_MS] ?: 2_000L,
        equalizerEnabled = prefs[Keys.EQUALIZER_ENABLED] ?: false,
        equalizerPresetIndex = prefs[Keys.EQUALIZER_PRESET_INDEX] ?: 0,
        accentPalette = accentPalette,
        studioAccentsUnlocked = prefs[Keys.STUDIO_ACCENTS_UNLOCKED] ?: false,
      )
    }

  suspend fun getRestorationState(): PlaybackRestorationState {
    val prefs = context.playBoxDataStore.data.first()
    val repeatName = prefs[Keys.RESTORE_REPEAT_MODE] ?: RepeatModeOption.OFF.name
    val repeat =
      runCatching { RepeatModeOption.valueOf(repeatName) }.getOrDefault(RepeatModeOption.OFF)
    return PlaybackRestorationState(
      queueIndex = prefs[Keys.RESTORE_QUEUE_INDEX] ?: 0,
      positionMs = prefs[Keys.RESTORE_POSITION_MS] ?: 0L,
      repeatMode = repeat,
      shuffleEnabled = prefs[Keys.RESTORE_SHUFFLE_ENABLED] ?: false,
    )
  }

  suspend fun saveRestorationState(
    queueIndex: Int,
    positionMs: Long,
    repeatMode: RepeatModeOption,
    shuffleEnabled: Boolean,
  ) {
    context.playBoxDataStore.edit {
      it[Keys.RESTORE_QUEUE_INDEX] = queueIndex.coerceAtLeast(0)
      it[Keys.RESTORE_POSITION_MS] = positionMs.coerceAtLeast(0L)
      it[Keys.RESTORE_REPEAT_MODE] = repeatMode.name
      it[Keys.RESTORE_SHUFFLE_ENABLED] = shuffleEnabled
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.playBoxDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setDefaultPlaybackSpeed(speed: Float) {
    context.playBoxDataStore.edit { it[Keys.DEFAULT_PLAYBACK_SPEED] = speed.coerceIn(0.25f, 3.0f) }
  }

  suspend fun setResumeVideoPlayback(enabled: Boolean) {
    context.playBoxDataStore.edit { it[Keys.RESUME_VIDEO_PLAYBACK] = enabled }
  }

  suspend fun setAutoPlayNext(enabled: Boolean) {
    context.playBoxDataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
  }

  suspend fun setRememberQueue(enabled: Boolean) {
    context.playBoxDataStore.edit { it[Keys.REMEMBER_QUEUE] = enabled }
  }

  suspend fun setEqualizerState(enabled: Boolean, presetIndex: Int) {
    context.playBoxDataStore.edit {
      it[Keys.EQUALIZER_ENABLED] = enabled
      it[Keys.EQUALIZER_PRESET_INDEX] = presetIndex
    }
  }

  suspend fun setAccentPalette(palette: AccentPalette) {
    context.playBoxDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
  }

  suspend fun setStudioAccentsUnlocked(unlocked: Boolean) {
    context.playBoxDataStore.edit { it[Keys.STUDIO_ACCENTS_UNLOCKED] = unlocked }
  }
}
