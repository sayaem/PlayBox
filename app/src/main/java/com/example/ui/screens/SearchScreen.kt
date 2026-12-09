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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.LibrarySearchResult
import com.example.ui.components.AudioTrackRow
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxLoadingPlaceholder
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoListRow
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.viewmodel.SearchScope

@Composable
fun SearchScreen(
  query: String,
  scope: SearchScope,
  isSearching: Boolean,
  searchResult: LibrarySearchResult,
  favouriteIds: Set<Long>,
  activeMediaId: Long?,
  onQueryChange: (String) -> Unit,
  onScopeChange: (SearchScope) -> Unit,
  onPlayAudio: (AudioTrack) -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onToggleFavourite: (Long, MediaType) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredAudio =
    if (scope == SearchScope.VIDEO) emptyList() else searchResult.audioTracks
  val filteredVideos =
    if (scope == SearchScope.AUDIO) emptyList() else searchResult.videoItems

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = PlayBoxDimens.MaxContentWidth)
          .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
    ) {
      Spacer(modifier = Modifier.height(PlayBoxDimens.SpaceMd))
      Text(
        text = stringResource(R.string.nav_search),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_placeholder),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search")
        },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { onQueryChange("") },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("search_clear_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = CircleShape,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ),
        modifier = Modifier.fillMaxWidth().testTag("search_input_field"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
          SearchScope.ALL to "All",
          SearchScope.AUDIO to "Audio",
          SearchScope.VIDEO to "Videos",
        ).forEach { (itemScope, label) ->
          FilterChip(
            selected = scope == itemScope,
            onClick = { onScopeChange(itemScope) },
            label = { Text(label) },
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("search_scope_${itemScope.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when {
          isSearching -> {
            item { PlayBoxLoadingPlaceholder(itemCount = 3) }
          }
          query.isBlank() -> {
            item {
              PlayBoxEmptyState(
                title = stringResource(R.string.search_empty_title),
                message = stringResource(R.string.search_empty_body),
                testTag = "search_idle_empty",
              )
            }
          }
          filteredAudio.isEmpty() && filteredVideos.isEmpty() -> {
            item {
              PlayBoxEmptyState(
                title = "No matching media",
                message = "No local audio or video matched \"$query\".",
                showIllustration = false,
                actionLabel = "Clear Search",
                onAction = { onQueryChange("") },
                testTag = "search_no_results_empty",
              )
            }
          }
          else -> {
            if (filteredAudio.isNotEmpty()) {
              item { SectionHeader(title = "Songs", count = filteredAudio.size) }
              items(filteredAudio, key = { "audio_${it.id}" }) { track ->
                AudioTrackRow(
                  track = track,
                  isPlayingThis = activeMediaId == track.id,
                  isFavourite = track.id in favouriteIds,
                  onClick = { onPlayAudio(track) },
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

            if (filteredVideos.isNotEmpty()) {
              item { SectionHeader(title = "Videos", count = filteredVideos.size) }
              items(filteredVideos, key = { "video_${it.id}" }) { video ->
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
          }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
      }
    }
  }
}
