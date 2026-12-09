package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.MediaHistoryRecord

@Composable
fun AudioTrackRow(
  track: AudioTrack,
  isPlayingThis: Boolean,
  isFavourite: Boolean,
  onClick: () -> Unit,
  onToggleFavourite: () -> Unit,
  onMoreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (isPlayingThis) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
      else MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("audio_track_row_${track.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box {
        PlayBoxMediaArtwork(
          artworkUri = track.artworkUri,
          mediaType = MediaType.AUDIO,
          contentDescription = track.title,
          modifier = Modifier.size(52.dp),
        )
        if (isPlayingThis) {
          Box(
            modifier =
              Modifier
                .size(52.dp)
                .clip(MaterialTheme.shapes.small)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.GraphicEq,
              contentDescription = "Now playing",
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = track.title,
          style = MaterialTheme.typography.titleMedium,
          color =
            if (isPlayingThis) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${track.artist} • ${formatDurationMs(track.durationMs)}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onToggleFavourite,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("fav_audio_${track.id}"),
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

      IconButton(
        onClick = onMoreClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("more_audio_${track.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.MoreVert,
          contentDescription = "Track options",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun VideoGridCard(
  video: VideoItem,
  isFavourite: Boolean,
  onClick: () -> Unit,
  onMoreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("video_grid_card_${video.id}"),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
        PlayBoxMediaArtwork(
          artworkUri = video.contentUri,
          mediaType = MediaType.VIDEO,
          contentDescription = video.title,
          shape = MaterialTheme.shapes.medium,
          iconSize = 32.dp,
          modifier = Modifier.matchParentSize(),
        )
        Surface(
          color = Color.Black.copy(alpha = 0.72f),
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
        ) {
          Text(
            text = formatDurationMs(video.durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        if (video.lastPositionMs > 0L && video.durationMs > 0L) {
          val progress = (video.lastPositionMs.toFloat() / video.durationMs).coerceIn(0f, 1f)
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(3.dp).align(Alignment.BottomCenter),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = video.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              buildString {
                append(video.folderName)
                if (video.height > 0) append(" • ${video.height}p")
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = onMoreClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("more_video_${video.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = "Video options",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun VideoListRow(
  video: VideoItem,
  isFavourite: Boolean,
  onClick: () -> Unit,
  onToggleFavourite: () -> Unit,
  onMoreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("video_list_row_${video.id}"),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(width = 112.dp, height = 64.dp)) {
        PlayBoxMediaArtwork(
          artworkUri = video.contentUri,
          mediaType = MediaType.VIDEO,
          contentDescription = video.title,
          modifier = Modifier.matchParentSize(),
        )
        Surface(
          color = Color.Black.copy(alpha = 0.72f),
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
        ) {
          Text(
            text = formatDurationMs(video.durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = video.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = video.folderName,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onToggleFavourite,
        modifier = Modifier.minimumInteractiveComponentSize(),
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

      IconButton(onClick = onMoreClick, modifier = Modifier.minimumInteractiveComponentSize()) {
        Icon(
          imageVector = Icons.Rounded.MoreVert,
          contentDescription = "Video options",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun HistoryMediaCard(
  record: MediaHistoryRecord,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier =
      modifier
        .width(164.dp)
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("history_card_${record.mediaId}"),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(96.dp)) {
        PlayBoxMediaArtwork(
          artworkUri = record.artworkUri,
          mediaType = record.mediaType,
          contentDescription = record.title,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.matchParentSize(),
        )
        Surface(
          color = MaterialTheme.colorScheme.primary,
          shape = CircleShape,
          modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(30.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
      Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = record.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = record.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun CollectionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  artworkUri: String? = null,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (artworkUri != null) {
        PlayBoxMediaArtwork(
          artworkUri = artworkUri,
          mediaType = MediaType.AUDIO,
          contentDescription = title,
          modifier = Modifier.size(48.dp),
        )
      } else {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = title,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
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
    }
  }
}
