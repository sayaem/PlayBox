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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AlbumSummary
import com.example.domain.model.ArtistSummary
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.LibrarySearchResult
import com.example.domain.repository.MediaHistoryRecord
import com.example.ui.components.AudioTrackRow
import com.example.ui.components.CollectionCard
import com.example.ui.components.HistoryMediaCard
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxLoadingPlaceholder
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoListRow
import com.example.ui.components.formatFileSize
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.viewmodel.SearchScope

@Composable
fun SearchScreen(
  query: String,
  scope: SearchScope,
  isSearching: Boolean,
  searchResult: LibrarySearchResult,
  albums: List<AlbumSummary>,
  artists: List<ArtistSummary>,
  recentlyPlayed: List<MediaHistoryRecord>,
  favouriteIds: Set<Long>,
  activeMediaId: Long?,
  onQueryChange: (String) -> Unit,
  onScopeChange: (SearchScope) -> Unit,
  onPlayAudio: (AudioTrack) -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onPlayHistory: (MediaHistoryRecord) -> Unit,
  onOpenCollection: (kind: String, key: String, title: String) -> Unit,
  onToggleFavourite: (Long, MediaType) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  modifier: Modifier = Modifier,
) {
  val trimmedQuery = query.trim()

  val filteredVideos =
    if (scope == SearchScope.AUDIO) emptyList() else searchResult.videoItems
  val filteredAudio =
    if (scope == SearchScope.VIDEO) emptyList() else searchResult.audioTracks
  val filteredAlbums =
    remember(albums, trimmedQuery, scope) {
      if (trimmedQuery.isBlank() || scope == SearchScope.VIDEO) emptyList()
      else {
        albums.filter {
          it.title.contains(trimmedQuery, ignoreCase = true) ||
            it.artist.contains(trimmedQuery, ignoreCase = true)
        }
      }
    }
  val filteredArtists =
    remember(artists, trimmedQuery, scope) {
      if (trimmedQuery.isBlank() || scope == SearchScope.VIDEO) emptyList()
      else artists.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
    }
  val filteredHistory =
    remember(recentlyPlayed, trimmedQuery, scope) {
      if (trimmedQuery.isBlank()) emptyList()
      else {
        recentlyPlayed.filter { record ->
          val scopeMatch =
            when (scope) {
              SearchScope.ALL -> true
              SearchScope.AUDIO -> record.mediaType == MediaType.AUDIO
              SearchScope.VIDEO -> record.mediaType == MediaType.VIDEO
            }
          scopeMatch &&
            (record.title.contains(trimmedQuery, ignoreCase = true) ||
              record.subtitle.contains(trimmedQuery, ignoreCase = true))
        }
      }
    }

  val hasAnyMatch =
    filteredVideos.isNotEmpty() ||
      filteredAudio.isNotEmpty() ||
      filteredAlbums.isNotEmpty() ||
      filteredArtists.isNotEmpty() ||
      filteredHistory.isNotEmpty()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth),
    ) {
      Column(
        modifier =
          Modifier.padding(
            start = PlayBoxDimens.ScreenHorizontalPadding,
            end = PlayBoxDimens.ScreenHorizontalPadding,
            top = 10.dp,
          ),
      ) {
        Text(
          text = stringResource(R.string.nav_search),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = query,
          onValueChange = onQueryChange,
          textStyle = MaterialTheme.typography.bodyLarge,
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
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("search_input_field"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(
            SearchScope.ALL to "All",
            SearchScope.VIDEO to "Videos",
            SearchScope.AUDIO to "Audio",
          ).forEach { (itemScope, label) ->
            FilterChip(
              selected = scope == itemScope,
              onClick = { onScopeChange(itemScope) },
              label = { Text(label, style = MaterialTheme.typography.labelMedium) },
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("search_scope_${itemScope.name.lowercase()}"),
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 100.dp),
      ) {
        when {
          isSearching -> {
            item {
              PlayBoxLoadingPlaceholder(
                itemCount = 4,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          }
          trimmedQuery.isBlank() -> {
            if (recentlyPlayed.isNotEmpty()) {
              item {
                Column(
                  modifier = Modifier.padding(top = 6.dp, bottom = 14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  SectionHeader(
                    title = "Recently Played",
                    count = recentlyPlayed.size,
                    modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
                  )
                  LazyRow(
                    contentPadding =
                      PaddingValues(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    items(recentlyPlayed.take(10), key = { "${it.mediaType}_${it.mediaId}" }) { record ->
                      HistoryMediaCard(
                        record = record,
                        onClick = { onPlayHistory(record) },
                      )
                    }
                  }
                }
              }
            }

            if (albums.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Browse Albums",
                  count = albums.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              itemsIndexed(albums.take(6), key = { _, it -> "suggest_album_${it.albumId}" }) { idx, album ->
                CollectionCard(
                  title = album.title,
                  subtitle = "${album.artist} • ${album.trackCount} songs",
                  icon = Icons.Rounded.Album,
                  artworkUri = album.artworkUri,
                  onClick = {
                    onOpenCollection("album", album.albumId.toString(), album.title)
                  },
                )
                if (idx < minOf(albums.size, 6) - 1) {
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                    modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                  )
                }
              }
            }

            if (recentlyPlayed.isEmpty() && albums.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = stringResource(R.string.search_empty_title),
                  message = stringResource(R.string.search_empty_body),
                  icon = Icons.Rounded.Search,
                  testTag = "search_idle_empty",
                  modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
                )
              }
            }
          }
          !hasAnyMatch -> {
            item {
              PlayBoxEmptyState(
                title = "No matching media",
                message = "Nothing in your local library matched \"$trimmedQuery\".",
                icon = Icons.Rounded.Search,
                actionLabel = "Clear",
                onAction = { onQueryChange("") },
                testTag = "search_no_results_empty",
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          }
          else -> {
            if (filteredVideos.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Videos",
                  count = filteredVideos.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              itemsIndexed(filteredVideos, key = { _, it -> "video_${it.id}" }) { idx, video ->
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
                        extraInfo =
                          buildString {
                            if (video.width > 0 && video.height > 0) append("${video.width}x${video.height}")
                            val size = formatFileSize(video.sizeBytes)
                            if (size.isNotEmpty()) {
                              if (isNotEmpty()) append(" • ")
                              append(size)
                            }
                          },
                      )
                    )
                  },
                )
                if (idx < filteredVideos.lastIndex) {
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

            if (filteredAudio.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Songs",
                  count = filteredAudio.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              itemsIndexed(filteredAudio, key = { _, it -> "audio_${it.id}" }) { idx, track ->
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
                if (idx < filteredAudio.lastIndex) {
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                    modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                  )
                }
              }
            }

            if (filteredAlbums.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Albums",
                  count = filteredAlbums.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              items(filteredAlbums, key = { "album_${it.albumId}" }) { album ->
                CollectionCard(
                  title = album.title,
                  subtitle = "${album.artist} • ${album.trackCount} songs",
                  icon = Icons.Rounded.Album,
                  artworkUri = album.artworkUri,
                  onClick = {
                    onOpenCollection("album", album.albumId.toString(), album.title)
                  },
                )
              }
            }

            if (filteredArtists.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Artists",
                  count = filteredArtists.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              items(filteredArtists, key = { "artist_${it.name}" }) { artist ->
                CollectionCard(
                  title = artist.name,
                  subtitle = "${artist.albumCount} albums • ${artist.trackCount} songs",
                  icon = Icons.Rounded.Person,
                  onClick = { onOpenCollection("artist", artist.name, artist.name) },
                )
              }
            }

            if (filteredHistory.isNotEmpty()) {
              item {
                SectionHeader(
                  title = "Recently Played",
                  count = filteredHistory.size,
                  modifier =
                    Modifier.padding(
                      horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                      vertical = 4.dp,
                    ),
                )
              }
              items(filteredHistory, key = { "hist_${it.mediaType}_${it.mediaId}" }) { record ->
                CollectionCard(
                  title = record.title,
                  subtitle = "${record.subtitle} • ${record.mediaType.name.lowercase().replaceFirstChar { it.uppercase() }}",
                  icon = Icons.Rounded.Search,
                  artworkUri = record.artworkUri,
                  onClick = { onPlayHistory(record) },
                )
              }
            }
          }
        }
      }
    }
  }
}
