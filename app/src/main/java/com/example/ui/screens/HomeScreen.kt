package com.example.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.FolderExplorerRow
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxCategoryTabs
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxErrorCard
import com.example.ui.components.PlayBoxLoadingPlaceholder
import com.example.ui.components.PlayBoxNativeAdCard
import com.example.ui.components.PlayBoxPermissionBanner
import com.example.ui.components.PortraitVideoCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoListRow
import com.example.ui.components.formatFileSize
import com.example.ui.components.rememberArtworkAmbientColor
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.theme.PlayBoxWordmarkStyle
import com.example.ui.theme.WordmarkDeepCharcoal
import com.example.ui.theme.WordmarkWarmOffWhite
import com.google.android.gms.ads.nativead.NativeAd

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun HomeScreen(
  permissionStatus: MediaPermissionStatus,
  isOnline: Boolean,
  nativeAd: NativeAd?,
  isMediaPlaying: Boolean,
  videoItemsState: UiState<List<VideoItem>>,
  recentlyPlayed: List<MediaHistoryRecord>,
  continueWatching: List<MediaHistoryRecord>,
  videoFolders: List<FolderSummary>,
  favouriteIds: Set<Long>,
  currentSortOrder: SortOrder,
  onSortOrderChange: (SortOrder) -> Unit,
  onRequestPermissions: () -> Unit,
  onNavigateToSearch: () -> Unit,
  onNavigateToStream: () -> Unit,
  onOpenFolder: (path: String, name: String) -> Unit,
  onRefreshLibrary: () -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onPlayHistory: (MediaHistoryRecord) -> Unit,
  onToggleFavourite: (Long) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  modifier: Modifier = Modifier,
) {
  val allVideos = (videoItemsState as? UiState.Success)?.data.orEmpty()
  val tabs = listOf("All Videos", "Folders", "Recent", "Large", "Favourites")
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var isGridView by rememberSaveable { mutableStateOf(false) }
  var showSortMenu by remember { mutableStateOf(false) }

  val recentVideos =
    remember(recentlyPlayed, allVideos) {
      val videoById = allVideos.associateBy { it.id }
      val played =
        recentlyPlayed
          .filter { it.mediaType == MediaType.VIDEO }
          .mapNotNull { videoById[it.mediaId] }
      val recentlyAdded = allVideos.sortedByDescending { it.dateAddedSec }
      (played + recentlyAdded).distinctBy { it.id }
    }

  val largeVideos =
    remember(allVideos) {
      allVideos
        .filter { it.sizeBytes >= 50L * 1024L * 1024L }
        .sortedByDescending { it.sizeBytes }
    }

  val favouriteVideos =
    remember(allVideos, favouriteIds) { allVideos.filter { it.id in favouriteIds } }

  val folderSizeByPath =
    remember(allVideos) {
      allVideos
        .groupBy { it.folderPath.ifBlank { it.folderName } }
        .mapValues { (_, list) -> list.sumOf { it.sizeBytes } }
    }

  val displayedVideos =
    when (selectedTab) {
      0 -> allVideos
      2 -> recentVideos
      3 -> largeVideos
      4 -> favouriteVideos
      else -> emptyList()
    }

  val featuredArtworkUri =
    continueWatching.firstOrNull()?.artworkUri ?: allVideos.firstOrNull()?.contentUri
  val homeAmbientColor by
    rememberArtworkAmbientColor(
      artworkUri = featuredArtworkUri,
      fallbackColor = MaterialTheme.colorScheme.primary,
    )
  val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .drawBehind {
          val glowAlpha = if (isDarkSurface) 0.16f else 0.05f
          val glowHeight = 250.dp.toPx().coerceAtMost(size.height)
          drawRect(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    homeAmbientColor.copy(alpha = glowAlpha),
                    Color.Transparent,
                  ),
                center = Offset(size.width * 0.22f, 0f),
                radius = size.width * 0.95f,
              ),
            size = Size(size.width, glowHeight),
          )
        },
    contentAlignment = Alignment.TopCenter,
  ) {
    val gridColumns =
      when {
        maxWidth >= 840.dp -> 4
        maxWidth >= 600.dp -> 3
        else -> 2
      }

    Column(modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth)) {
      val wordmarkColor = if (isDarkSurface) WordmarkWarmOffWhite else WordmarkDeepCharcoal

      // Refined typographic PlayBox header
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              start = PlayBoxDimens.ScreenHorizontalPadding,
              end = 4.dp,
              top = 14.dp,
              bottom = 10.dp,
            )
            .testTag("home_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(end = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = stringResource(R.string.app_name),
            style = PlayBoxWordmarkStyle,
            color = wordmarkColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("home_wordmark"),
          )
          if (allVideos.isNotEmpty() || !isOnline) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (allVideos.isNotEmpty()) {
                Text(
                  text = "${allVideos.size} videos • ${videoFolders.size} folders",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (!isOnline) {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceContainerHigh,
                  shape = CircleShape,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.WifiOff,
                      contentDescription = "Offline",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(11.dp),
                    )
                    Text(
                      text = "Offline",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (selectedTab != 1) {
            IconButton(
              onClick = { isGridView = !isGridView },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("home_layout_toggle"),
            ) {
              Icon(
                imageVector =
                  if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                contentDescription = if (isGridView) "List view" else "Grid view",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Box {
            IconButton(
              onClick = { showSortMenu = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("home_sort_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = "Sort videos",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false },
            ) {
              listOf(
                SortOrder.DATE_ADDED_DESC to "Recently Added",
                SortOrder.TITLE_ASC to "Name (A-Z)",
                SortOrder.DURATION_DESC to "Longest First",
              ).forEach { (order, label) ->
                DropdownMenuItem(
                  text = {
                    Text(
                      text = if (currentSortOrder == order) "✓ $label" else label,
                      style = MaterialTheme.typography.bodyLarge,
                    )
                  },
                  onClick = {
                    onSortOrderChange(order)
                    showSortMenu = false
                  },
                )
              }
            }
          }

          IconButton(
            onClick = onNavigateToSearch,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("home_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Search media",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          IconButton(
            onClick = onRefreshLibrary,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("home_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Refresh library",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      PlayBoxCategoryTabs(
        tabs = tabs,
        selectedIndex = selectedTab,
        onTabSelected = { selectedTab = it },
        tagPrefix = "home",
        modifier =
          Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding, vertical = 6.dp),
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp),
      ) {
        if (permissionStatus != MediaPermissionStatus.GRANTED) {
          item {
            PlayBoxPermissionBanner(
              permissionStatus = permissionStatus,
              onRequestPermissions = onRequestPermissions,
              modifier =
                Modifier.padding(
                  horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                  vertical = 6.dp,
                ),
            )
          }
        }

        if (selectedTab == 0 && continueWatching.isNotEmpty()) {
          item {
            Column(
              modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SectionHeader(
                title = stringResource(R.string.home_continue_watching),
                count = continueWatching.size,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
              LazyRow(
                contentPadding = PaddingValues(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(continueWatching, key = { "continue_${it.mediaId}" }) { record ->
                  ContinueWatchingCard(
                    record = record,
                    onClick = { onPlayHistory(record) },
                  )
                }
              }
            }
          }
        }

        when {
          videoItemsState is UiState.Loading -> {
            item {
              PlayBoxLoadingPlaceholder(
                itemCount = 5,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          }
          videoItemsState is UiState.Error -> {
            item {
              PlayBoxErrorCard(
                message = videoItemsState.error.message,
                onRetry = onRefreshLibrary,
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          }
          selectedTab == 1 -> {
            if (videoFolders.isEmpty()) {
              item {
                PlayBoxEmptyState(
                  title = "No video folders",
                  message = "Folders with playable videos on your device will appear here.",
                  icon = Icons.Rounded.Folder,
                  actionLabel = if (permissionStatus == MediaPermissionStatus.GRANTED) "Refresh" else null,
                  onAction = if (permissionStatus == MediaPermissionStatus.GRANTED) onRefreshLibrary else null,
                  testTag = "home_folders_empty",
                  modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
                )
              }
            } else {
              itemsIndexed(videoFolders, key = { _, folder -> folder.path }) { index, folder ->
                val folderSize = formatFileSize(folderSizeByPath[folder.path] ?: 0L)
                val subtitle =
                  buildString {
                    append("${folder.itemCount} ${if (folder.itemCount == 1) "video" else "videos"}")
                    if (folderSize.isNotEmpty()) append(" • $folderSize")
                  }
                FolderExplorerRow(
                  name = folder.name,
                  subtitle = subtitle,
                  onClick = { onOpenFolder(folder.path, folder.name) },
                  modifier = Modifier.testTag("home_folder_row_${folder.name}"),
                )
                if (index < videoFolders.lastIndex) {
                  HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    modifier = Modifier.padding(start = 78.dp, end = 16.dp),
                  )
                }
              }
            }
          }
          displayedVideos.isEmpty() -> {
            item {
              val (emptyTitle, emptyMsg, actionLbl, actionCb) =
                when (selectedTab) {
                  3 -> Quad("No large videos", "Videos larger than 50 MB appear here.", null, null)
                  4 -> Quad("No favourite videos", "Tap the menu on any video to mark it favourite.", null, null)
                  else ->
                    Quad(
                      "No local videos found",
                      if (permissionStatus == MediaPermissionStatus.GRANTED) {
                        "Add videos to your device and tap refresh, or open Stream to play a network URL."
                      } else {
                        "Allow media access above to browse your device videos, or try Stream for network URLs."
                      },
                      if (permissionStatus == MediaPermissionStatus.GRANTED) "Stream URL" else null,
                      if (permissionStatus == MediaPermissionStatus.GRANTED) onNavigateToStream else null,
                    )
                }
              PlayBoxEmptyState(
                title = emptyTitle,
                message = emptyMsg,
                icon = Icons.Rounded.Movie,
                actionLabel = actionLbl,
                onAction = actionCb,
                testTag = "home_videos_empty",
                modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
              )
            }
          }
          isGridView -> {
            val rows = displayedVideos.chunked(gridColumns)
            items(rows, key = { row -> "home_grid_${row.first().id}" }) { rowVideos ->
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
                    badgeText = if (video.height >= 2160) "4K" else null,
                    onClick = { onPlayVideo(video) },
                    onMoreClick = { onOpenOptions(video.toPayload()) },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(gridColumns - rowVideos.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
          else -> {
            itemsIndexed(displayedVideos, key = { _, video -> video.id }) { index, video ->
              VideoListRow(
                video = video,
                isFavourite = video.id in favouriteIds,
                onClick = { onPlayVideo(video) },
                onToggleFavourite = { onToggleFavourite(video.id) },
                onMoreClick = { onOpenOptions(video.toPayload()) },
              )
              if (index < displayedVideos.lastIndex) {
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
        }

        if (isOnline && !isMediaPlaying && nativeAd != null) {
          item {
            Spacer(modifier = Modifier.height(12.dp))
            PlayBoxNativeAdCard(
              nativeAd = nativeAd,
              isOnline = isOnline,
              isMediaPlaying = isMediaPlaying,
              modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
            )
          }
        }
      }
    }
  }
}

private data class Quad(
  val title: String,
  val message: String,
  val actionLabel: String?,
  val onAction: (() -> Unit)?,
)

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
