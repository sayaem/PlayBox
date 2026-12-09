package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.domain.model.MediaType

@Composable
fun PlayBoxMediaArtwork(
  artworkUri: String?,
  mediaType: MediaType,
  contentDescription: String?,
  shape: Shape = MaterialTheme.shapes.small,
  iconSize: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.clip(shape),
    contentAlignment = Alignment.Center,
  ) {
    if (artworkUri.isNullOrBlank()) {
      FallbackArtworkSurface(mediaType = mediaType, iconSize = iconSize)
    } else {
      SubcomposeAsyncImage(
        model = artworkUri,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = { FallbackArtworkSurface(mediaType = mediaType, iconSize = iconSize) },
        error = { FallbackArtworkSurface(mediaType = mediaType, iconSize = iconSize) },
      )
    }
  }
}

@Composable
private fun FallbackArtworkSurface(
  mediaType: MediaType,
  iconSize: Dp,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
  val brush =
    Brush.linearGradient(
      colors =
        if (mediaType == MediaType.AUDIO) {
          listOf(primary.copy(alpha = 0.28f), surfaceHigh)
        } else {
          listOf(secondary.copy(alpha = 0.24f), surfaceHigh)
        }
    )

  Box(
    modifier = Modifier.fillMaxSize().background(brush),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector =
        if (mediaType == MediaType.AUDIO) Icons.Rounded.MusicNote else Icons.Rounded.Movie,
      contentDescription = null,
      tint = if (mediaType == MediaType.AUDIO) primary else secondary,
      modifier = Modifier.size(iconSize),
    )
  }
}

fun formatDurationMs(durationMs: Long): String {
  if (durationMs <= 0L) return "0:00"
  val totalSeconds = durationMs / 1_000L
  val hours = totalSeconds / 3_600L
  val minutes = (totalSeconds % 3_600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0L) {
    "%d:%02d:%02d".format(hours, minutes, seconds)
  } else {
    "%d:%02d".format(minutes, seconds)
  }
}
