package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.UiState
import com.example.core.permissions.MediaPermissionStatus
import com.example.domain.model.AudioTrack
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.MediaHistoryRecord
import com.example.ui.components.AudioTrackRow
import com.example.ui.components.HistoryMediaCard
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.PlayBoxNativeAdCard
import com.example.ui.components.PlayBoxPermissionBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoListRow
import com.example.ui.theme.PlayBoxDimens
import com.google.android.gms.ads.nativead.NativeAd

@Composable
fun HomeScreen(
  permissionStatus: MediaPermissionStatus,
  isOnline: Boolean,
  nativeAd: NativeAd?,
  isMediaPlaying: Boolean,
  audioTracksState: UiState<List<AudioTrack>>,
  videoItemsState: UiState<List<VideoItem>>,
  recentlyPlayed: List<MediaHistoryRecord>,
  continueWatching: List<MediaHistoryRecord>,
  favouriteIds: Set<Long>,
  activeMediaId: Long?,
  onRequestPermissions: () -> Unit,
  onNavigateToMusic: () -> Unit,
  onNavigateToVideos: () -> Unit,
  onRefreshLibrary: () -> Unit,
  onPlayAudio: (AudioTrack) -> Unit,
  onPlayVideo: (VideoItem) -> Unit,
  onPlayHistory: (MediaHistoryRecord) -> Unit,
  onToggleFavourite: (Long, MediaType) -> Unit,
  onOpenOptions: (MediaDetailsPayload) -> Unit,
  modifier: Modifier = Modifier,
) {
  val audioTracks = (audioTracksState as? UiState.Success)?.data.orEmpty()
  val videoItems = (videoItemsState as? UiState.Success)?.data.orEmpty()
  val recentlyAddedAudio = audioTracks.sortedByDescending { it.dateAddedSec }.take(4)
  val favouriteAudio = audioTracks.filter { it.id in favouriteIds }
  val favouriteVideos = videoItems.filter { it.id in favouriteIds }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth),
      contentPadding =
        PaddingValues(
          horizontal = PlayBoxDimens.ScreenHorizontalPadding,
          vertical = PlayBoxDimens.SpaceMd,
        ),
      verticalArrangement = Arrangement.spacedBy(PlayBoxDimens.SpaceLg),
    ) {
      item {
        HomeHeroBanner(
          isOnline = isOnline,
          onRefreshLibrary = onRefreshLibrary,
        )
      }

      if (permissionStatus != MediaPermissionStatus.GRANTED) {
        item {
          PlayBoxPermissionBanner(
            permissionStatus = permissionStatus,
            onRequestPermissions = onRequestPermissions,
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          QuickAccessTile(
            title = stringResource(R.string.home_quick_music),
            subtitle = "${audioTracks.size} songs",
            icon = Icons.Rounded.LibraryMusic,
            accent = MaterialTheme.colorScheme.primary,
            onClick = onNavigateToMusic,
            testTag = "home_quick_music",
            modifier = Modifier.weight(1f),
          )
          QuickAccessTile(
            title = stringResource(R.string.home_quick_videos),
            subtitle = "${videoItems.size} videos",
            icon = Icons.Rounded.Movie,
            accent = MaterialTheme.colorScheme.secondary,
            onClick = onNavigateToVideos,
            testTag = "home_quick_videos",
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        SectionHeader(
          title = stringResource(R.string.home_continue_watching),
          count = continueWatching.size,
          actionLabel = if (continueWatching.isNotEmpty()) "Videos" else null,
          onActionClick = onNavigateToVideos,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (continueWatching.isEmpty()) {
          PlayBoxEmptyState(
            title = "Nothing in progress",
            message = "Videos you pause mid-way will appear here so you can pick up right where you left off.",
            showIllustration = false,
            testTag = "home_continue_watching_empty",
          )
        } else {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(continueWatching, key = { it.mediaId }) { record ->
              HistoryMediaCard(record = record, onClick = { onPlayHistory(record) })
            }
          }
        }
      }

      item {
        SectionHeader(
          title = stringResource(R.string.home_recently_played),
          count = recentlyPlayed.size,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (recentlyPlayed.isEmpty()) {
          PlayBoxEmptyState(
            title = "No playback history yet",
            message = "Play any local song or video to build your recent timeline.",
            showIllustration = true,
            testTag = "home_recently_played_empty",
          )
        } else {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(recentlyPlayed, key = { it.mediaId }) { record ->
              HistoryMediaCard(record = record, onClick = { onPlayHistory(record) })
            }
          }
        }
      }

      item {
        SectionHeader(
          title = stringResource(R.string.home_recently_added),
          count = recentlyAddedAudio.size,
          actionLabel = if (audioTracks.isNotEmpty()) "All Songs" else null,
          onActionClick = onNavigateToMusic,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (recentlyAddedAudio.isEmpty()) {
          PlayBoxEmptyState(
            title = "Ready for your library",
            message =
              if (permissionStatus == MediaPermissionStatus.GRANTED) {
                "No local songs found on this device yet. Tap Refresh if you recently added files."
              } else {
                "Grant local media access to discover audio and video stored on this device."
              },
            showIllustration = false,
            actionLabel =
              if (permissionStatus != MediaPermissionStatus.GRANTED) {
                stringResource(R.string.permission_grant_cta)
              } else {
                null
              },
            onAction =
              if (permissionStatus != MediaPermissionStatus.GRANTED) onRequestPermissions else null,
            testTag = "home_recently_added_empty",
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recentlyAddedAudio.forEach { track ->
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
        }
      }

      item {
        SectionHeader(
          title = stringResource(R.string.home_favourites),
          count = favouriteAudio.size + favouriteVideos.size,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (favouriteAudio.isEmpty() && favouriteVideos.isEmpty()) {
          PlayBoxEmptyState(
            title = "No favourites yet",
            message = "Tap the heart icon on any song or video to pin it here for instant playback.",
            showIllustration = false,
            testTag = "home_favourites_empty",
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            favouriteAudio.forEach { track ->
              AudioTrackRow(
                track = track,
                isPlayingThis = activeMediaId == track.id,
                isFavourite = true,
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
            favouriteVideos.forEach { video ->
              VideoListRow(
                video = video,
                isFavourite = true,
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

      if (isOnline && !isMediaPlaying && nativeAd != null) {
        item {
          PlayBoxNativeAdCard(
            nativeAd = nativeAd,
            isOnline = isOnline,
            isMediaPlaying = isMediaPlaying,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(80.dp)) }
    }
  }
}

@Composable
private fun HomeHeroBanner(
  isOnline: Boolean,
  onRefreshLibrary: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(PlayBoxDimens.HeroHeight)
        .clip(MaterialTheme.shapes.extraLarge)
        .testTag("home_hero_banner")
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_home_hero_1796806424474),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )
    Box(
      modifier =
        Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0x66080F1F),
                  Color(0xDD080F1F),
                )
            )
          )
    )
    Column(
      modifier = Modifier.fillMaxSize().padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color.White.copy(alpha = 0.14f),
          shape = CircleShape,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (!isOnline) {
              Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = "Offline mode",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
            }
            Text(
              text = if (isOnline) "Local Hub" else "Offline Mode",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
            )
          }
        }

        IconButton(
          onClick = onRefreshLibrary,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("home_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Refresh library",
            tint = Color.White,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.displaySmall,
          color = Color.White,
        )
        Text(
          text = stringResource(R.string.tagline),
          style = MaterialTheme.typography.bodyLarge,
          color = Color.White.copy(alpha = 0.85f),
        )
      }
    }
  }
}

@Composable
private fun QuickAccessTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = MaterialTheme.shapes.large,
    modifier =
      modifier
        .clip(MaterialTheme.shapes.large)
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.18f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = title, tint = accent)
        }
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
