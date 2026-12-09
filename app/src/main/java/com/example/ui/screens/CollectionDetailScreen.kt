package com.example.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.ui.components.AudioTrackRow
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PortraitVideoCard
import com.example.ui.components.VideoListRow
import com.example.ui.components.formatFileSize
import com.example.ui.theme.PlayBoxDimens

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun CollectionDetailScreen(
  kind: String,
  title: String,
  audioTracks: List<AudioTrack>,
  videoItems: List<VideoItem>,
  favouriteIds: Set<Long>,
  activeMediaId: Long?,
  onBack: () -> Unit,
  onPlayAudioTrack: (AudioTrack, List<AudioTrack>) -> Unit,
  onShuffleAudioTracks: (List<AudioTrack>) -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onToggleFavourite: (Long, MediaType) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  onDeletePlaylist: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isVideoCollection = kind == "video_folder" || kind == "all_videos"
  var isVideoGrid by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    val videoColumns =
      when {
        maxWidth >= 840.dp -> 4
        maxWidth >= 600.dp -> 3
        else -> 2
      }

    Column(modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("collection_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (isVideoCollection) "${videoItems.size} videos"
              else "${audioTracks.size} songs",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (isVideoCollection && videoItems.isNotEmpty()) {
          IconButton(
            onClick = { isVideoGrid = !isVideoGrid },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("collection_toggle_layout"),
          ) {
            Icon(
              imageVector =
                if (isVideoGrid) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
              contentDescription = if (isVideoGrid) "List view" else "Grid view",
            )
          }
        }
        if (onDeletePlaylist != null) {
          IconButton(
            onClick = {
              onDeletePlaylist()
              onBack()
            },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("collection_delete_playlist"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete playlist",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      if (!isVideoCollection && audioTracks.isNotEmpty()) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onPlayAudioTrack(audioTracks.first(), audioTracks) },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Play All", style = MaterialTheme.typography.labelLarge)
          }
          OutlinedButton(
            onClick = { onShuffleAudioTracks(audioTracks) },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Shuffle", style = MaterialTheme.typography.labelLarge)
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 100.dp),
      ) {
        if (isVideoCollection) {
          if (videoItems.isEmpty()) {
            item {
              PlayBoxEmptyState(
                title = "No videos found",
                message = "No playable local videos were found in this view.",
                icon = Icons.Rounded.Movie,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          } else if (isVideoGrid) {
            val rows = videoItems.chunked(videoColumns)
            items(rows, key = { row -> "grid_${row.first().id}" }) { rowVideos ->
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                rowVideos.forEach { video ->
                  PortraitVideoCard(
                    video = video,
                    cardWidth = null,
                    onClick = { onPlayVideo(video) },
                    onMoreClick = { onOpenOptions(video.toPayload()) },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(videoColumns - rowVideos.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          } else {
            itemsIndexed(videoItems, key = { _, v -> v.id }) { index, video ->
              VideoListRow(
                video = video,
                isFavourite = video.id in favouriteIds,
                onClick = { onPlayVideo(video) },
                onToggleFavourite = { onToggleFavourite(video.id, MediaType.VIDEO) },
                onMoreClick = { onOpenOptions(video.toPayload()) },
              )
              if (index < videoItems.lastIndex) {
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                  modifier =
                    Modifier.padding(
                      start = PlayBoxDimens.ScreenHorizontalPadding + PlayBoxDimens.VideoRowThumbWidth + 12.dp,
                      end = PlayBoxDimens.ScreenHorizontalPadding,
                    ),
                )
              }
            }
          }
        } else {
          if (audioTracks.isEmpty()) {
            item {
              PlayBoxEmptyState(
                title = "No songs found",
                message = "No songs currently belong to this collection.",
                icon = Icons.Rounded.MusicNote,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          } else {
            itemsIndexed(audioTracks, key = { _, track -> track.id }) { index, track ->
              AudioTrackRow(
                track = track,
                isPlayingThis = activeMediaId == track.id,
                isFavourite = track.id in favouriteIds,
                onClick = { onPlayAudioTrack(track, audioTracks) },
                onToggleFavourite = { onToggleFavourite(track.id, MediaType.AUDIO) },
                onMoreClick = {
                  onOpenOptions(
                    MediaDetailsPayload(
                      id = track.id,
                      mediaType = MediaType.AUDIO,
                      title = track.title,
                      subtitle = track.artist,
                      durationMs = track.durationMs,
                      folderName = track.folderName,
                      extraInfo = "Album: ${track.album}",
                    )
                  )
                },
              )
              if (index < audioTracks.lastIndex) {
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                  modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun VideoItem.toPayload(): MediaDetailsPayload =
  MediaDetailsPayload(
    id = id,
    mediaType = MediaType.VIDEO,
    title = title,
    subtitle = folderName,
    durationMs = durationMs,
    folderName = folderName,
    extraInfo =
      buildString {
        if (width > 0 && height > 0) append("Resolution: ${width}x${height}")
        val sizeText = formatFileSize(sizeBytes)
        if (sizeText.isNotEmpty()) {
          if (isNotEmpty()) append(" • ")
          append(sizeText)
        }
      },
  )
