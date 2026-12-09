package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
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
import com.example.ui.theme.PlayBoxDimens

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
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .background(
          if (isPlayingThis) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
          else Color.Transparent
        )
        .clickable(onClick = onClick)
        .padding(
          start = PlayBoxDimens.ScreenHorizontalPadding,
          end = 4.dp,
          top = 8.dp,
          bottom = 8.dp,
        )
        .testTag("audio_track_row_${track.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(48.dp)
          .clip(MaterialTheme.shapes.small)
          .border(
            width = 0.75.dp,
            color =
              if (isPlayingThis) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
              else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
            shape = MaterialTheme.shapes.small,
          ),
    ) {
      PlayBoxMediaArtwork(
        artworkUri = track.artworkUri,
        mediaType = MediaType.AUDIO,
        contentDescription = track.title,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.size(48.dp),
      )
      if (isPlayingThis) {
        Box(
          modifier =
            Modifier
              .size(48.dp)
              .clip(MaterialTheme.shapes.small)
              .background(Color.Black.copy(alpha = 0.56f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = "Now playing",
            tint = MaterialTheme.colorScheme.primary,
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
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier.size(19.dp),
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
        modifier = Modifier.size(20.dp),
      )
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
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(
          start = PlayBoxDimens.ScreenHorizontalPadding,
          end = 4.dp,
          top = 8.dp,
          bottom = 8.dp,
        )
        .testTag("video_list_row_${video.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 16:9 crisp side thumbnail with hairline border, duration pill & progress bar
    Box(
      modifier =
        Modifier
          .size(
            width = PlayBoxDimens.VideoRowThumbWidth,
            height = PlayBoxDimens.VideoRowThumbHeight,
          )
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
        modifier = Modifier.matchParentSize(),
      )

      if (video.height >= 1080) {
        Surface(
          color = Color.Black.copy(alpha = 0.72f),
          shape = MaterialTheme.shapes.extraSmall,
          border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
          modifier = Modifier.align(Alignment.TopStart).padding(5.dp),
        ) {
          Text(
            text = if (video.height >= 2160) "4K" else "HD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
          )
        }
      }

      Surface(
        color = Color.Black.copy(alpha = 0.78f),
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp),
      ) {
        Text(
          text = formatDurationMs(video.durationMs),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
      }

      if (video.lastPositionMs > 0L && video.durationMs > 0L) {
        val progress = (video.lastPositionMs.toFloat() / video.durationMs).coerceIn(0f, 1f)
        LinearProgressIndicator(
          progress = { progress },
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.White.copy(alpha = 0.25f),
          modifier = Modifier.fillMaxWidth().height(2.5.dp).align(Alignment.BottomCenter),
        )
      }
    }

    // Center title & technical metadata
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = video.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      val sizeText = formatFileSize(video.sizeBytes)
      val metaLine =
        buildString {
          append(video.folderName)
          if (video.height > 0) append(" • ${video.height}p")
          if (sizeText.isNotEmpty()) append(" • $sizeText")
        }
      Text(
        text = metaLine,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    if (isFavourite) {
      IconButton(
        onClick = onToggleFavourite,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.Rounded.Favorite,
          contentDescription = "Remove favourite",
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    IconButton(
      onClick = onMoreClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("more_video_${video.id}"),
    ) {
      Icon(
        imageVector = Icons.Rounded.MoreVert,
        contentDescription = "Video options",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun FolderExplorerRow(
  name: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(
          horizontal = PlayBoxDimens.ScreenHorizontalPadding,
          vertical = 10.dp,
        ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
      shape = MaterialTheme.shapes.small,
      border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
      modifier = Modifier.size(48.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.Folder,
          contentDescription = name,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
      }
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = name,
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

    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
fun HistoryMediaCard(
  record: MediaHistoryRecord,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .width(172.dp)
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .testTag("history_card_${record.mediaId}"),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .size(width = 172.dp, height = 96.dp)
          .clip(MaterialTheme.shapes.small)
          .border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
            shape = MaterialTheme.shapes.small,
          ),
    ) {
      PlayBoxMediaArtwork(
        artworkUri = record.artworkUri,
        mediaType = record.mediaType,
        contentDescription = record.title,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.matchParentSize(),
      )
      Surface(
        color = MaterialTheme.colorScheme.primary,
        shape = CircleShape,
        modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(26.dp),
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
      if (record.lastPositionMs > 0L && record.durationMs > 0L) {
        val progress = (record.lastPositionMs.toFloat() / record.durationMs).coerceIn(0f, 1f)
        LinearProgressIndicator(
          progress = { progress },
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.White.copy(alpha = 0.25f),
          modifier = Modifier.fillMaxWidth().height(2.5.dp).align(Alignment.BottomCenter),
        )
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(
        text = record.title,
        style = MaterialTheme.typography.titleSmall,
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

@Composable
fun CollectionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  artworkUri: String? = null,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(
          horizontal = PlayBoxDimens.ScreenHorizontalPadding,
          vertical = 9.dp,
        ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (artworkUri != null) {
      Box(
        modifier =
          Modifier
            .size(48.dp)
            .clip(MaterialTheme.shapes.small)
            .border(
              width = 0.75.dp,
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
              shape = MaterialTheme.shapes.small,
            ),
      ) {
        PlayBoxMediaArtwork(
          artworkUri = artworkUri,
          mediaType = MediaType.AUDIO,
          contentDescription = title,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.size(48.dp),
        )
      }
    } else {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
      modifier = Modifier.size(20.dp),
    )
  }
}
