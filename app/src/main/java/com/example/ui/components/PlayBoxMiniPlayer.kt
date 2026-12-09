package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.MediaType
import com.example.domain.model.PlaybackStateSnapshot
import com.example.domain.model.RepeatModeOption
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled

@Composable
fun PlayBoxMiniPlayer(
  playbackState: PlaybackStateSnapshot,
  onExpandClick: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onSkipNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val reducedMotion = rememberReducedMotionEnabled()
  val isVisible = playbackState.activeMediaId != null

  AnimatedVisibility(
    visible = isVisible,
    enter =
      if (reducedMotion) fadeIn(PlayBoxMotion.quickTween(true))
      else slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(PlayBoxMotion.quickTween(false)),
    exit =
      if (reducedMotion) fadeOut(PlayBoxMotion.quickTween(true))
      else slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(PlayBoxMotion.quickTween(false)),
    modifier = modifier,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 6.dp,
      shadowElevation = 8.dp,
      shape = MaterialTheme.shapes.large,
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp)
          .clip(MaterialTheme.shapes.large)
          .clickable(onClick = onExpandClick)
          .testTag("mini_player_bar"),
    ) {
      Column {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(PlayBoxDimens.MiniPlayerHeight)
              .padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PlayBoxMediaArtwork(
            artworkUri = playbackState.artworkUri,
            mediaType = playbackState.activeMediaType ?: MediaType.AUDIO,
            contentDescription = playbackState.title,
            modifier = Modifier.size(46.dp),
          )

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = playbackState.title.ifBlank { "Now Playing" },
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = playbackState.subtitle.ifBlank { "PlayBox Local Media" },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onTogglePlayPause,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("mini_player_play_pause"),
          ) {
            AnimatedContent(
              targetState = playbackState.isPlaying,
              transitionSpec = {
                fadeIn(PlayBoxMotion.quickTween(reducedMotion)) togetherWith
                  fadeOut(PlayBoxMotion.quickTween(reducedMotion))
              },
              label = "mini_play_pause_icon",
            ) { playing ->
              Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }

          IconButton(
            onClick = onSkipNext,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("mini_player_next"),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = "Next track",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        val progress =
          if (playbackState.durationMs > 0L) {
            (playbackState.positionMs.toFloat() / playbackState.durationMs).coerceIn(0f, 1f)
          } else {
            0f
          }
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(2.5.dp),
          color = MaterialTheme.colorScheme.secondary,
          trackColor = MaterialTheme.colorScheme.outlineVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
  playbackState: PlaybackStateSnapshot,
  visualizerBands: List<Float>,
  isFavourite: Boolean,
  onDismiss: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onToggleFavourite: () -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeatMode: () -> Unit,
  onOpenSpeedDialog: () -> Unit,
  onOpenQueueSheet: () -> Unit,
  onOpenEqualizerSheet: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val reducedMotion = rememberReducedMotionEnabled()
  var isDragging by remember { mutableStateOf(false) }
  var dragPosition by remember { mutableFloatStateOf(0f) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("now_playing_sheet"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_collapse"),
        ) {
          Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Collapse player",
          )
        }
        Text(
          text = "NOW PLAYING",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(
          onClick = onToggleFavourite,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_favourite"),
        ) {
          Icon(
            imageVector =
              if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavourite) "Remove favourite" else "Add favourite",
            tint =
              if (isFavourite) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      AnimatedContent(
        targetState = playbackState.activeMediaId ?: -1L,
        transitionSpec = {
          fadeIn(PlayBoxMotion.quickTween(reducedMotion)) togetherWith
            fadeOut(PlayBoxMotion.quickTween(reducedMotion))
        },
        label = "artwork_transition",
      ) { _ ->
        Box(
          modifier =
            Modifier
              .fillMaxWidth(0.72f)
              .widthIn(max = 296.dp)
              .aspectRatio(1f)
              .background(
                Brush.radialGradient(
                  colors =
                    listOf(
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                      MaterialTheme.colorScheme.surface,
                    )
                ),
                shape = MaterialTheme.shapes.extraLarge,
              )
              .padding(6.dp),
        ) {
          PlayBoxMediaArtwork(
            artworkUri = playbackState.artworkUri,
            mediaType = playbackState.activeMediaType ?: MediaType.AUDIO,
            contentDescription = playbackState.title,
            shape = MaterialTheme.shapes.large,
            iconSize = 64.dp,
            modifier = Modifier.matchParentSize(),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (playbackState.activeMediaType != MediaType.VIDEO) {
        AudioVisualizerView(
          bands = visualizerBands,
          isPlaying = playbackState.isPlaying,
          modifier = Modifier.fillMaxWidth(0.85f),
        )
        Spacer(modifier = Modifier.height(12.dp))
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = playbackState.title.ifBlank { "No track selected" },
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = playbackState.subtitle.ifBlank { "PlayBox Local Player" },
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      val durationFloat = playbackState.durationMs.coerceAtLeast(1L).toFloat()
      val sliderValue =
        if (isDragging) dragPosition
        else playbackState.positionMs.toFloat().coerceIn(0f, durationFloat)

      Slider(
        value = sliderValue,
        onValueChange = {
          isDragging = true
          dragPosition = it
        },
        onValueChangeFinished = {
          isDragging = false
          onSeekTo(dragPosition.toLong())
        },
        valueRange = 0f..durationFloat,
        modifier = Modifier.fillMaxWidth().testTag("now_playing_slider"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatDurationMs(sliderValue.toLong()),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = formatDurationMs(playbackState.durationMs),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onToggleShuffle,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_shuffle"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shuffle,
            contentDescription = "Shuffle",
            tint =
              if (playbackState.shuffleEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onSkipPrevious,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_prev"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipPrevious,
            contentDescription = "Previous",
            modifier = Modifier.size(34.dp),
          )
        }

        FilledIconButton(
          onClick = onTogglePlayPause,
          colors =
            IconButtonDefaults.filledIconButtonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          shape = CircleShape,
          modifier = Modifier.size(64.dp).testTag("now_playing_play_pause"),
        ) {
          Icon(
            imageVector =
              if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
            modifier = Modifier.size(34.dp),
          )
        }

        IconButton(
          onClick = onSkipNext,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_next"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = "Next",
            modifier = Modifier.size(34.dp),
          )
        }

        IconButton(
          onClick = onCycleRepeatMode,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_repeat"),
        ) {
          val repeatIcon =
            if (playbackState.repeatMode == RepeatModeOption.ONE) Icons.Rounded.RepeatOne
            else Icons.Rounded.Repeat
          val repeatTint =
            if (playbackState.repeatMode == RepeatModeOption.OFF) {
              MaterialTheme.colorScheme.onSurfaceVariant
            } else {
              MaterialTheme.colorScheme.primary
            }
          Icon(imageVector = repeatIcon, contentDescription = "Repeat mode", tint = repeatTint)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      ) {
        OutlinedButton(
          onClick = onOpenSpeedDialog,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_speed_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Speed, contentDescription = null)
          Spacer(modifier = Modifier.size(6.dp))
          Text(text = "${playbackState.playbackSpeed}x")
        }

        OutlinedButton(
          onClick = onOpenEqualizerSheet,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_eq_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Equalizer, contentDescription = null)
          Spacer(modifier = Modifier.size(6.dp))
          Text(text = "EQ")
        }

        OutlinedButton(
          onClick = onOpenQueueSheet,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("now_playing_queue_button"),
        ) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null)
          Spacer(modifier = Modifier.size(6.dp))
          Text(text = "Queue (${playbackState.queue.size})")
        }
      }
    }
  }
}
