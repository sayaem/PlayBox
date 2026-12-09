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
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.UiState
import com.example.core.permissions.MediaPermissionStatus
import com.example.domain.model.AlbumSummary
import com.example.domain.model.ArtistSummary
import com.example.domain.model.AudioTrack
import com.example.domain.model.FolderSummary
import com.example.domain.model.MediaType
import com.example.domain.model.PlaylistSummary
import com.example.domain.model.SortOrder
import com.example.ui.components.AudioTrackRow
import com.example.ui.components.CollectionCard
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxCategoryTabs
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxErrorCard
import com.example.ui.components.PlayBoxLoadingPlaceholder
import com.example.ui.components.PlayBoxPermissionBanner
import com.example.ui.theme.PlayBoxDimens

@Composable
fun MusicScreen(
  permissionStatus: MediaPermissionStatus,
  audioTracksState: UiState<List<AudioTrack>>,
  albums: List<AlbumSummary>,
  artists: List<ArtistSummary>,
  genres: List<Pair<String, Int>>,
  folders: List<FolderSummary>,
  playlists: List<PlaylistSummary>,
  favouriteIds: Set<Long>,
  activeMediaId: Long?,
  currentSortOrder: SortOrder,
  onSortOrderChange: (SortOrder) -> Unit,
  onRequestPermissions: () -> Unit,
  onRefreshLibrary: () -> Unit,
  onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
  onToggleFavourite: (Long) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  onOpenCreatePlaylist: () -> Unit,
  onOpenCollection: (kind: String, key: String, title: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabs = listOf("All Songs", "Albums", "Artists", "Genres", "Folders", "Playlists")
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var showSortMenu by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth),
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              start = PlayBoxDimens.ScreenHorizontalPadding,
              end = 12.dp,
              top = PlayBoxDimens.SpaceMd,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.nav_music),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box {
            IconButton(
              onClick = { showSortMenu = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("music_sort_button"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort songs")
            }
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false },
            ) {
              listOf(
                SortOrder.TITLE_ASC to "Title (A-Z)",
                SortOrder.ARTIST_ASC to "Artist (A-Z)",
                SortOrder.DATE_ADDED_DESC to "Recently Added",
                SortOrder.DURATION_DESC to "Longest First",
              ).forEach { (order, label) ->
                DropdownMenuItem(
                  text = { Text(if (currentSortOrder == order) "✓ $label" else label) },
                  onClick = {
                    onSortOrderChange(order)
                    showSortMenu = false
                  },
                )
              }
            }
          }

          IconButton(
            onClick = onRefreshLibrary,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("music_refresh_button"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh music library")
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      PlayBoxCategoryTabs(
        tabs = tabs,
        selectedIndex = selectedTab,
        onTabSelected = { selectedTab = it },
        tagPrefix = "music",
        modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
      )

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding =
          PaddingValues(
            horizontal = PlayBoxDimens.ScreenHorizontalPadding,
            vertical = 8.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (permissionStatus != MediaPermissionStatus.GRANTED && selectedTab != 5) {
          item {
            PlayBoxPermissionBanner(
              permissionStatus = permissionStatus,
              onRequestPermissions = onRequestPermissions,
            )
          }
        }

        when (selectedTab) {
          0 -> {
            when (audioTracksState) {
              is UiState.Loading -> item { PlayBoxLoadingPlaceholder() }
              is UiState.Error ->
                item {
                  PlayBoxErrorCard(
                    message = audioTracksState.error.message,
                    onRetry = onRefreshLibrary,
                  )
                }
              is UiState.Success -> {
                val tracks = audioTracksState.data
                if (tracks.isEmpty()) {
                  item {
                    PlayBoxEmptyState(
                      title = "No songs found",
                      message =
                        "Grant media access or add audio files on your device, then tap refresh.",
                      actionLabel = "Refresh",
                      onAction = onRefreshLibrary,
                      testTag = "music_songs_empty",
                    )
                  }
                } else {
                  items(tracks, key = { it.id }) { track ->
                    AudioTrackRow(
                      track = track,
                      isPlayingThis = activeMediaId == track.id,
                      isFavourite = track.id in favouriteIds,
                      onClick = { onPlayTrack(track, tracks) },
                      onToggleFavourite = { onToggleFavourite(track.id) },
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
            }
          }
          1 -> {
            if (albums.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "No albums yet",
                  message = "Albums extracted from your local audio metadata will appear here.",
                  testTag = "music_albums_empty",
                )
              }
            } else {
              items(albums, key = { it.albumId }) { album ->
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
          }
          2 -> {
            if (artists.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "No artists yet",
                  message = "Artists from your local music collection will appear here.",
                  testTag = "music_artists_empty",
                )
              }
            } else {
              items(artists, key = { it.name }) { artist ->
                CollectionCard(
                  title = artist.name,
                  subtitle = "${artist.albumCount} albums • ${artist.trackCount} songs",
                  icon = Icons.Rounded.Person,
                  onClick = { onOpenCollection("artist", artist.name, artist.name) },
                )
              }
            }
          }
          3 -> {
            if (genres.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "No genres yet",
                  message = "Audio genres detected on your device will appear here.",
                  testTag = "music_genres_empty",
                )
              }
            } else {
              items(genres, key = { it.first }) { (genre, count) ->
                CollectionCard(
                  title = genre,
                  subtitle = "$count songs",
                  icon = Icons.Rounded.MusicNote,
                  onClick = { onOpenCollection("genre", genre, genre) },
                )
              }
            }
          }
          4 -> {
            if (folders.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "No music folders yet",
                  message = "Device folders containing audio files will be grouped here.",
                  testTag = "music_folders_empty",
                )
              }
            } else {
              items(folders, key = { it.path }) { folder ->
                CollectionCard(
                  title = folder.name,
                  subtitle = "${folder.itemCount} songs",
                  icon = Icons.Rounded.Folder,
                  onClick = { onOpenCollection("audio_folder", folder.name, folder.name) },
                )
              }
            }
          }
          5 -> {
            if (playlists.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "Create your first playlist",
                  message = "Group your favourite local tracks into custom offline playlists.",
                  actionLabel = "New Playlist",
                  onAction = onOpenCreatePlaylist,
                  testTag = "music_playlists_empty",
                )
              }
            } else {
              items(playlists, key = { it.id }) { playlist ->
                CollectionCard(
                  title = playlist.name,
                  subtitle = "${playlist.trackCount} songs",
                  icon = Icons.AutoMirrored.Rounded.QueueMusic,
                  onClick = {
                    onOpenCollection("playlist", playlist.id.toString(), playlist.name)
                  },
                )
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
      }
    }

    if (selectedTab == 5) {
      FloatingActionButton(
        onClick = onOpenCreatePlaylist,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier =
          Modifier
            .align(Alignment.BottomEnd)
            .padding(20.dp)
            .testTag("create_playlist_fab"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Create playlist")
      }
    }
  }
}
