package com.example.media.audio

import android.media.audiofx.Equalizer
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import com.example.domain.model.EqualizerBandUi
import com.example.domain.model.EqualizerUiState
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.sqrt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@OptIn(UnstableApi::class)
class AudioEngineBridge {
  private val bandCount = 16
  private val _visualizerBands = MutableStateFlow(List(bandCount) { 0f })
  val visualizerBands: StateFlow<List<Float>> = _visualizerBands.asStateFlow()

  private val _equalizerState = MutableStateFlow(EqualizerUiState())
  val equalizerState: StateFlow<EqualizerUiState> = _equalizerState.asStateFlow()

  private var equalizer: Equalizer? = null
  private var attachedSessionId: Int = 0
  private var pendingEnabled: Boolean = false
  private var pendingPresetIndex: Int = 0

  private var lastVisualizerUpdateMs = 0L

  val spectrumSink: TeeAudioProcessor.AudioBufferSink =
    object : TeeAudioProcessor.AudioBufferSink {
      private var sampleRateHz = 44100
      private var channelCount = 2

      override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        this.sampleRateHz = sampleRateHz
        this.channelCount = channelCount.coerceAtLeast(1)
      }

      override fun handleBuffer(buffer: ByteBuffer) {
        val now = System.currentTimeMillis()
        if (now - lastVisualizerUpdateMs < 40L) return
        lastVisualizerUpdateMs = now

        val remaining = buffer.remaining()
        if (remaining < 32) return

        val copy = buffer.asReadOnlyBuffer()
        val sampleCount = (remaining / 2).coerceAtMost(512)
        if (sampleCount < bandCount) return

        val step = (sampleCount / bandCount).coerceAtLeast(1)
        val previous = _visualizerBands.value
        val nextBands =
          List(bandCount) { band ->
            var sumSq = 0.0
            var count = 0
            val startSample = band * step
            val endSample = ((band + 1) * step).coerceAtMost(sampleCount)
            for (s in startSample until endSample) {
              val byteIdx = copy.position() + s * 2
              if (byteIdx + 1 >= copy.limit()) break
              val lo = copy.get(byteIdx).toInt() and 0xFF
              val hi = copy.get(byteIdx + 1).toInt()
              val pcm = (hi shl 8) or lo
              val norm = abs(pcm) / 32768.0
              sumSq += norm * norm
              count++
            }
            val rms = if (count > 0) sqrt(sumSq / count).toFloat() else 0f
            val boosted = (rms * 2.4f).coerceIn(0.04f, 1f)
            (previous[band] * 0.45f + boosted * 0.55f).coerceIn(0f, 1f)
          }
        _visualizerBands.value = nextBands
      }
    }

  fun clearVisualizer() {
    _visualizerBands.value = List(bandCount) { 0f }
  }

  fun attachToAudioSession(audioSessionId: Int, defaultEnabled: Boolean, defaultPreset: Int) {
    pendingEnabled = defaultEnabled
    pendingPresetIndex = defaultPreset
    if (audioSessionId <= 0 || audioSessionId == attachedSessionId) return

    releaseEqualizer()
    attachedSessionId = audioSessionId

    runCatching {
      val eq = Equalizer(0, audioSessionId)
      equalizer = eq
      eq.enabled = defaultEnabled
      val numPresets = eq.numberOfPresets.toInt()
      if (defaultPreset in 0 until numPresets) {
        eq.usePreset(defaultPreset.toShort())
      }
      publishEqualizerState()
    }.onFailure {
      equalizer = null
      _equalizerState.value = EqualizerUiState(isSupported = false)
    }
  }

  fun setEqualizerEnabled(enabled: Boolean) {
    pendingEnabled = enabled
    runCatching { equalizer?.enabled = enabled }
    publishEqualizerState()
  }

  fun selectPreset(presetIndex: Int) {
    pendingPresetIndex = presetIndex
    runCatching {
      val eq = equalizer ?: return
      if (presetIndex in 0 until eq.numberOfPresets.toInt()) {
        eq.usePreset(presetIndex.toShort())
      }
    }
    publishEqualizerState()
  }

  fun setBandLevel(bandIndex: Int, levelMb: Int) {
    runCatching {
      val eq = equalizer ?: return
      val range = eq.bandLevelRange
      val clamped = levelMb.coerceIn(range[0].toInt(), range[1].toInt()).toShort()
      eq.setBandLevel(bandIndex.toShort(), clamped)
    }
    publishEqualizerState()
  }

  private fun publishEqualizerState() {
    val eq = equalizer
    if (eq == null) {
      _equalizerState.update { it.copy(isSupported = false) }
      return
    }
    runCatching {
      val range = eq.bandLevelRange
      val numBands = eq.numberOfBands.toInt()
      val bands =
        (0 until numBands).map { i ->
          EqualizerBandUi(
            index = i,
            centerFreqHz = eq.getCenterFreq(i.toShort()) / 1000,
            levelMb = eq.getBandLevel(i.toShort()).toInt(),
          )
        }
      val presets = (0 until eq.numberOfPresets.toInt()).map { i -> eq.getPresetName(i.toShort()) }
      val currentPreset = runCatching { eq.currentPreset.toInt() }.getOrDefault(-1)
      _equalizerState.value =
        EqualizerUiState(
          isSupported = true,
          isEnabled = eq.enabled,
          minLevelMb = range[0].toInt(),
          maxLevelMb = range[1].toInt(),
          bands = bands,
          presets = presets,
          currentPresetIndex = currentPreset,
        )
    }
  }

  fun releaseEqualizer() {
    runCatching { equalizer?.release() }
    equalizer = null
    attachedSessionId = 0
  }
}
