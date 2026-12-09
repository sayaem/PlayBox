package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.EqualizerUiState
import com.example.domain.model.QueueItemModel
import kotlin.math.roundToInt

@Composable
fun AudioVisualizerView(
  bands: List<Float>,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val inactive = MaterialTheme.colorScheme.outlineVariant

  Canvas(
    modifier =
      modifier
        .fillMaxWidth()
        .height(36.dp)
        .testTag("audio_visualizer_canvas")
  ) {
    val barCount = bands.size.coerceAtLeast(1)
    val gap = 6.dp.toPx()
    val totalGap = gap * (barCount - 1)
    val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(3.dp.toPx())
    val minHeight = 4.dp.toPx()
    val brush = Brush.verticalGradient(colors = listOf(secondary, primary))

    bands.forEachIndexed { index, rawLevel ->
      val level = if (isPlaying) rawLevel.coerceIn(0.08f, 1f) else 0.08f
      val barHeight = (size.height * level).coerceAtLeast(minHeight)
      val x = index * (barWidth + gap)
      val y = (size.height - barHeight) / 2f
      drawRoundRect(
        brush = if (isPlaying) brush else Brush.verticalGradient(listOf(inactive, inactive)),
        topLeft = Offset(x, y),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheet(
  queue: List<QueueItemModel>,
  currentIndex: Int,
  onDismiss: () -> Unit,
  onJumpToIndex: (Int) -> Unit,
  onMoveItem: (Int, Int) -> Unit,
  onRemoveItem: (Int) -> Unit,
  onClearUpcoming: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("queue_bottom_sheet"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Playback Queue",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${queue.size} tracks in queue",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (queue.size > currentIndex + 1 && currentIndex >= 0) {
          TextButton(
            onClick = onClearUpcoming,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("queue_clear_upcoming"),
          ) {
            Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Clear Upcoming", style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      if (queue.isEmpty()) {
        Column(modifier = Modifier.padding(24.dp)) {
          Text(
            text = "Your playback queue is empty. Tap any song to start playing.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
          itemsIndexed(queue, key = { index, item -> "${index}_${item.mediaId}" }) { index, item ->
            val isCurrent = index == currentIndex
            Surface(
              color =
                if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surface,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable { onJumpToIndex(index) }
                  .testTag("queue_item_$index"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                PlayBoxMediaArtwork(
                  artworkUri = item.artworkUri,
                  mediaType = item.mediaType,
                  contentDescription = item.title,
                  modifier = Modifier.size(44.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    if (isCurrent) {
                      Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Playing",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.titleMedium,
                      color =
                        if (isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                if (index > 0) {
                  IconButton(
                    onClick = { onMoveItem(index, index - 1) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ArrowUpward,
                      contentDescription = "Move up",
                    )
                  }
                }
                if (index < queue.lastIndex) {
                  IconButton(
                    onClick = { onMoveItem(index, index + 1) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ArrowDownward,
                      contentDescription = "Move down",
                    )
                  }
                }
                IconButton(
                  onClick = { onRemoveItem(index) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove from queue",
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EqualizerBottomSheet(
  equalizerState: EqualizerUiState,
  onDismiss: () -> Unit,
  onToggleEnabled: (Boolean) -> Unit,
  onSelectPreset: (Int) -> Unit,
  onBandLevelChanged: (Int, Int) -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("equalizer_bottom_sheet"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Equalizer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Audio Equalizer",
            style = MaterialTheme.typography.titleLarge,
          )
        }
        if (equalizerState.isSupported) {
          Switch(
            checked = equalizerState.isEnabled,
            onCheckedChange = onToggleEnabled,
            modifier = Modifier.testTag("equalizer_enable_switch"),
          )
        }
      }

      if (!equalizerState.isSupported) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              "Start playing an audio track to initialize the device audio equalizer, or your current device hardware may not expose system EQ bands.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        if (equalizerState.presets.isNotEmpty()) {
          Text(
            text = "Presets",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            equalizerState.presets.forEachIndexed { idx, name ->
              FilterChip(
                selected = equalizerState.currentPresetIndex == idx,
                enabled = equalizerState.isEnabled,
                onClick = { onSelectPreset(idx) },
                label = { Text(name, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "Frequency Bands",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )

        equalizerState.bands.forEach { band ->
          val freqLabel =
            if (band.centerFreqHz >= 1000) "${band.centerFreqHz / 1000.0} kHz"
            else "${band.centerFreqHz} Hz"
          val dbValue = (band.levelMb / 100f).roundToInt() / 10f

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(text = freqLabel, style = MaterialTheme.typography.labelLarge)
              Text(
                text = "${if (dbValue >= 0) "+" else ""}$dbValue dB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Slider(
              value = band.levelMb.toFloat(),
              onValueChange = { onBandLevelChanged(band.index, it.roundToInt()) },
              valueRange =
                equalizerState.minLevelMb.toFloat()..equalizerState.maxLevelMb.toFloat(),
              enabled = equalizerState.isEnabled,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}
