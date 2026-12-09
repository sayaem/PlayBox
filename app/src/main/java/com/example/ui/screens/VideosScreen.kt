package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.domain.model.FolderSummary
import com.example.domain.model.MediaType
import com.example.domain.model.SortOrder
import com.example.domain.model.VideoItem
import com.example.domain.repository.MediaHistoryRecord
import com.example.ui.components.CollectionCard
import com.example.ui.components.HistoryMediaCard
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxCategoryTabs
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxErrorCard
import com.example.ui.components.PlayBoxLoadingPlaceholder
import com.example.ui.components.PlayBoxPermissionBanner
import com.example.ui.components.VideoGridCard
import com.example.ui.components.VideoListRow
import com.example.ui.theme.PlayBoxDimens

@Composable
fun VideosScreen(
  permissionStatus: MediaPermissionStatus,
  videoItemsState: UiState<List<VideoItem>>,
  recentlyPlayed: List<MediaHistoryRecord>,
  continueWatching: List<MediaHistoryRecord>,
  folders: List<FolderSummary>,
  favouriteIds: Set<Long>,
  currentSortOrder: SortOrder,
  onSortOrderChange: (SortOrder) -> Unit,
  onRequestPermissions: () -> Unit,
  onRefreshLibrary: () -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onPlayHistory: (MediaHistoryRecord) -> Unit,
  onToggleFavourite: (Long) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  onOpenFolder: (path: String, name: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabs = listOf("All Videos", "Recent", "Continue", "Folders", "Favourites")
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var isGridView by rememberSaveable { mutableStateOf(true) }
  var showSortMenu by remember { mutableStateOf(false) }

  val recentVideos = recentlyPlayed.filter { it.mediaType == MediaType.VIDEO }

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
          text = stringResource(R.string.nav_videos),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { isGridView = !isGridView },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("videos_view_toggle_button"),
          ) {
            Icon(
              imageVector =
                if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
              contentDescription = if (isGridView) "Switch to list view" else "Switch to grid view",
            )
          }

          Box {
            IconButton(
              onClick = { showSortMenu = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("videos_sort_button"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort videos")
            }
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false },
            ) {
              listOf(
                SortOrder.DATE_ADDED_DESC to "Recently Added",
                SortOrder.TITLE_ASC to "Title (A-Z)",
                SortOrder.DURATION_DESC to "Longest First",
                SortOrder.ARTIST_ASC to "Folder (A-Z)",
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("videos_refresh_button"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh video library")
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      PlayBoxCategoryTabs(
        tabs = tabs,
        selectedIndex = selectedTab,
        onTabSelected = { selectedTab = it },
        tagPrefix = "videos",
        modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
      )

      Spacer(modifier = Modifier.height(12.dp))

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val gridColumns =
          when {
            !isGridView || selectedTab == 3 -> 1
            maxWidth >= 600.dp -> 3
            else -> 2
          }

        LazyVerticalGrid(
          columns = GridCells.Fixed(gridColumns),
          modifier = Modifier.fillMaxSize(),
          contentPadding =
            PaddingValues(
              horizontal = PlayBoxDimens.ScreenHorizontalPadding,
              vertical = 8.dp,
            ),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (permissionStatus != MediaPermissionStatus.GRANTED) {
            item(span = { GridItemSpan(maxLineSpan) }) {
              PlayBoxPermissionBanner(
                permissionStatus = permissionStatus,
                onRequestPermissions = onRequestPermissions,
              )
            }
          }

          when (selectedTab) {
            0 -> {
              when (videoItemsState) {
                is UiState.Loading ->
                  item(span = { GridItemSpan(maxLineSpan) }) { PlayBoxLoadingPlaceholder() }
                is UiState.Error ->
                  item(span = { GridItemSpan(maxLineSpan) }) {
                    PlayBoxErrorCard(
                      message = videoItemsState.error.message,
                      onRetry = onRefreshLibrary,
                    )
                  }
                is UiState.Success -> {
                  val videos = videoItemsState.data
                  if (videos.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                      PlayBoxEmptyState(
                        title = "No videos found",
                        message =
                          "Grant video access or add local videos on this device, then tap refresh.",
                        actionLabel = "Refresh",
                        onAction = onRefreshLibrary,
                        testTag = "videos_all_empty",
                      )
                    }
                  } else {
                    items(videos, key = { it.id }) { video ->
                      VideoGridOrListItem(
                        video = video,
                        isGridView = isGridView,
                        isFavourite = video.id in favouriteIds,
                        onPlay = { onPlayVideo(video) },
                        onToggleFavourite = { onToggleFavourite(video.id) },
                        onOpenOptions = onOpenOptions,
                      )
                    }
                  }
                }
              }
            }
            1 -> {
              if (recentVideos.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                  PlayBoxEmptyState(
                    title = "No recently played videos",
                    message = "Videos you watch will show up here for quick replay.",
                    testTag = "videos_recent_empty",
                  )
                }
              } else {
                items(recentVideos, key = { it.mediaId }) { record ->
                  HistoryMediaCard(record = record, onClick = { onPlayHistory(record) })
                }
              }
            }
            2 -> {
              if (continueWatching.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                  PlayBoxEmptyState(
                    title = "Nothing to resume",
                    message = "Partially watched videos appear here with your saved playback position.",
                    testTag = "videos_continue_empty",
                  )
                }
              } else {
                items(continueWatching, key = { it.mediaId }) { record ->
                  HistoryMediaCard(record = record, onClick = { onPlayHistory(record) })
                }
              }
            }
            3 -> {
              if (folders.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                  PlayBoxEmptyState(
                    title = "No video folders yet",
                    message = "Folders containing local video files will be organized here.",
                    testTag = "videos_folders_empty",
                  )
                }
              } else {
                items(folders, key = { it.path }) { folder ->
                  CollectionCard(
                    title = folder.name,
                    subtitle = "${folder.itemCount} videos",
                    icon = Icons.Rounded.Folder,
                    onClick = { onOpenFolder(folder.path, folder.name) },
                  )
                }
              }
            }
            4 -> {
              val favVideos =
                (videoItemsState as? UiState.Success)?.data?.filter { it.id in favouriteIds }.orEmpty()
              if (favVideos.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                  PlayBoxEmptyState(
                    title = "No favourite videos",
                    message = "Mark your favourite videos to keep them one tap away.",
                    testTag = "videos_favourites_empty",
                  )
                }
              } else {
                items(favVideos, key = { it.id }) { video ->
                  VideoGridOrListItem(
                    video = video,
                    isGridView = isGridView,
                    isFavourite = true,
                    onPlay = { onPlayVideo(video) },
                    onToggleFavourite = { onToggleFavourite(video.id) },
                    onOpenOptions = onOpenOptions,
                  )
                }
              }
            }
          }

          item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(80.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun VideoGridOrListItem(
  video: VideoItem,
  isGridView: Boolean,
  isFavourite: Boolean,
  onPlay: () -> Unit,
  onToggleFavourite: () -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
) {
  val payload =
    MediaDetailsPayload(
      id = video.id,
      mediaType = MediaType.VIDEO,
      title = video.title,
      subtitle = video.folderName,
      durationMs = video.durationMs,
      folderName = video.folderName,
      extraInfo =
        buildString {
          if (video.width > 0 && video.height > 0) append("Resolution: ${video.width}x${video.height}")
          if (video.mimeType.isNotBlank()) {
            if (isNotEmpty()) append(" • ")
            append(video.mimeType)
          }
        },
    )

  if (isGridView) {
    VideoGridCard(
      video = video,
      isFavourite = isFavourite,
      onClick = onPlay,
      onMoreClick = { onOpenOptions(payload) },
    )
  } else {
    VideoListRow(
      video = video,
      isFavourite = isFavourite,
      onClick = onPlay,
      onToggleFavourite = onToggleFavourite,
      onMoreClick = { onOpenOptions(payload) },
    )
  }
}
