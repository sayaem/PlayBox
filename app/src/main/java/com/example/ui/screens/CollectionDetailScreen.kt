package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.ui.components.VideoListRow
import com.example.ui.theme.PlayBoxDimens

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
  val isVideoCollection = kind == "video_folder"

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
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
              .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = { onPlayAudioTrack(audioTracks.first(), audioTracks) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Text(" Play All")
          }
          OutlinedButton(
            onClick = { onShuffleAudioTracks(audioTracks) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null)
            Text(" Shuffle")
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding =
          PaddingValues(
            horizontal = PlayBoxDimens.ScreenHorizontalPadding,
            vertical = 8.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (isVideoCollection) {
          if (videoItems.isEmpty()) {
            item {
              PlayBoxEmptyState(
                title = "No videos in folder",
                message = "This folder currently has no playable videos.",
              )
            }
          } else {
            items(videoItems, key = { it.id }) { video ->
              VideoListRow(
                video = video,
                isFavourite = video.id in favouriteIds,
                onClick = { onPlayVideo(video) },
                onToggleFavourite = { onToggleFavourite(video.id, MediaType.VIDEO) },
                onMoreClick = {
                  onOpenOptions(
                    MediaDetailsPayload(
                      id = video.id,
                      mediaType = MediaType.VIDEO,
                      title = video.title,
                      subtitle = video.folderName,
                      durationMs = video.durationMs,
                      folderName = video.folderName,
                      extraInfo = "${video.width}x${video.height}",
                    )
                  )
                },
              )
            }
          }
        } else {
          if (audioTracks.isEmpty()) {
            item {
              PlayBoxEmptyState(
                title = "No songs found",
                message = "No songs currently belong to this collection.",
              )
            }
          } else {
            items(audioTracks, key = { it.id }) { track ->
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
            }
          }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
      }
    }
  }
}
