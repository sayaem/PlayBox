package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.AlbumSummary
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.MediaHistoryRecord
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled
import java.util.Locale

@Composable
fun PortraitVideoCard(
  video: VideoItem,
  onClick: () -> Unit,
  onMoreClick: () -> Unit,
  modifier: Modifier = Modifier,
  cardWidth: Dp? = PlayBoxDimens.PortraitCardWidth,
  badgeText: String? = null,
  showPlayIndicator: Boolean = true,
) {
  val reducedMotion = rememberReducedMotionEnabled()
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed && !reducedMotion) 0.97f else 1f,
      animationSpec = PlayBoxMotion.snappySpring(),
      label = "portrait_card_scale",
    )

  val widthModifier = if (cardWidth != null) Modifier.width(cardWidth) else Modifier.fillMaxWidth()

  Column(
    modifier =
      modifier
        .then(widthModifier)
        .scale(pressScale)
        .clip(MaterialTheme.shapes.small)
        .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        .testTag("portrait_video_card_${video.id}"),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 10f)
          .clip(MaterialTheme.shapes.small)
          .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
            shape = MaterialTheme.shapes.small,
          ),
    ) {
      PlayBoxMediaArtwork(
        artworkUri = video.contentUri,
        mediaType = MediaType.VIDEO,
        contentDescription = video.title,
        shape = MaterialTheme.shapes.small,
        iconSize = 26.dp,
        modifier = Modifier.fillMaxSize(),
      )

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(40.dp)
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.52f))
              )
            )
      )

      if (!badgeText.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.tertiary,
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
          )
        }
      }

      Surface(
        color = Color.Black.copy(alpha = 0.78f),
        shape = MaterialTheme.shapes.extraSmall,
        modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
      ) {
        Text(
          text = formatDurationMs(video.durationMs),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
      }

      if (showPlayIndicator) {
        Surface(
          color = Color.Black.copy(alpha = 0.56f),
          shape = CircleShape,
          modifier = Modifier.align(Alignment.Center).size(30.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      if (video.lastPositionMs > 0L && video.durationMs > 0L) {
        val progress = (video.lastPositionMs.toFloat() / video.durationMs).coerceIn(0f, 1f)
        LinearProgressIndicator(
          progress = { progress },
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.White.copy(alpha = 0.22f),
          modifier = Modifier.fillMaxWidth().height(2.5.dp).align(Alignment.BottomCenter),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = video.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
          text = formatVideoSubtitle(video),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onMoreClick,
        modifier = Modifier.size(26.dp).testTag("more_portrait_video_${video.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.MoreVert,
          contentDescription = "Video options",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
fun LandscapeVideoCard(
  title: String,
  subtitle: String,
  artworkUri: String?,
  durationMs: Long,
  positionMs: Long = 0L,
  badgeText: String? = null,
  onClick: () -> Unit,
  onMoreClick: (() -> Unit)? = null,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val reducedMotion = rememberReducedMotionEnabled()
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed && !reducedMotion) 0.97f else 1f,
      animationSpec = PlayBoxMotion.snappySpring(),
      label = "landscape_card_scale",
    )

  Column(
    modifier =
      modifier
        .width(PlayBoxDimens.LandscapeCardWidth)
        .scale(pressScale)
        .clip(MaterialTheme.shapes.small)
        .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        .testTag(testTag),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(MaterialTheme.shapes.small)
          .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
            shape = MaterialTheme.shapes.small,
          ),
    ) {
      PlayBoxMediaArtwork(
        artworkUri = artworkUri,
        mediaType = MediaType.VIDEO,
        contentDescription = title,
        shape = MaterialTheme.shapes.small,
        iconSize = 30.dp,
        modifier = Modifier.fillMaxSize(),
      )

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(44.dp)
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f))
              )
            )
      )

      if (!badgeText.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.tertiary,
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      if (durationMs > 0L) {
        val label =
          if (positionMs in 1_000L until durationMs) {
            val remaining = (durationMs - positionMs).coerceAtLeast(0L)
            "${formatDurationMs(remaining)} left"
          } else {
            formatDurationMs(durationMs)
          }
        Surface(
          color = Color.Black.copy(alpha = 0.78f),
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.primary,
        shape = CircleShape,
        modifier = Modifier.align(Alignment.BottomStart).padding(7.dp).size(26.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      if (positionMs > 0L && durationMs > 0L) {
        val progress = (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
        LinearProgressIndicator(
          progress = { progress },
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.White.copy(alpha = 0.25f),
          modifier = Modifier.fillMaxWidth().height(2.5.dp).align(Alignment.BottomCenter),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (onMoreClick != null) {
        IconButton(
          onClick = onMoreClick,
          modifier = Modifier.size(26.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = "Options",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ContinueWatchingCard(
  record: MediaHistoryRecord,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LandscapeVideoCard(
    title = record.title,
    subtitle = record.subtitle,
    artworkUri = record.artworkUri,
    durationMs = record.durationMs,
    positionMs = record.lastPositionMs,
    onClick = onClick,
    testTag = "continue_card_${record.mediaId}",
    modifier = modifier,
  )
}

@Composable
fun AlbumGridCard(
  album: AlbumSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .testTag("album_grid_card_${album.albumId}"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    PlayBoxMediaArtwork(
      artworkUri = album.artworkUri,
      mediaType = MediaType.AUDIO,
      contentDescription = album.title,
      shape = MaterialTheme.shapes.small,
      iconSize = 36.dp,
      modifier =
        Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
            shape = MaterialTheme.shapes.small,
          ),
    )
    Column {
      Text(
        text = album.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${album.artist} • ${album.trackCount} songs",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

fun formatFileSize(sizeBytes: Long): String {
  if (sizeBytes <= 0L) return ""
  val mb = sizeBytes / (1024.0 * 1024.0)
  return if (mb >= 1024.0) {
    String.format(Locale.US, "%.1f GB", mb / 1024.0)
  } else {
    String.format(Locale.US, "%.0f MB", mb.coerceAtLeast(1.0))
  }
}

private fun formatVideoSubtitle(video: VideoItem): String {
  val sizeText = formatFileSize(video.sizeBytes)
  return when {
    video.height > 0 && sizeText.isNotEmpty() -> "${video.height}p • $sizeText"
    sizeText.isNotEmpty() -> "${video.folderName} • $sizeText"
    else -> video.folderName
  }
}
