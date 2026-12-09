package com.example.ui.navigation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.ads.PlayBoxAdManager
import com.example.core.common.StreamValidationResult
import com.example.core.common.UiState
import com.example.domain.model.MediaType
import com.example.domain.model.VideoItem
import com.example.domain.repository.MediaHistoryRecord
import com.example.ui.components.AboutPlayBoxDialog
import com.example.ui.components.AddToPlaylistSheet
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.EqualizerBottomSheet
import com.example.ui.components.MediaDetailsPayload
import com.example.ui.components.MediaInfoDialog
import com.example.ui.components.MediaOptionsBottomSheet
import com.example.ui.components.NowPlayingSheet
import com.example.ui.components.PlayBoxBottomBar
import com.example.ui.components.PlayBoxMiniPlayer
import com.example.ui.components.PlayBoxNavItem
import com.example.ui.components.PlaybackSpeedDialog
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.QueueBottomSheet
import com.example.ui.screens.CollectionDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StreamScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.LibraryViewModel
import kotlinx.coroutines.launch

private data class TopLevelDestination(
  val route: Any,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topLevelDestinations =
  listOf(
    TopLevelDestination(
      route = HomeRoute,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_home",
    ),
    TopLevelDestination(
      route = MusicRoute,
      labelRes = R.string.nav_music,
      selectedIcon = Icons.Filled.LibraryMusic,
      unselectedIcon = Icons.Outlined.LibraryMusic,
      testTag = "nav_music",
    ),
    TopLevelDestination(
      route = StreamRoute,
      labelRes = R.string.nav_stream,
      selectedIcon = Icons.Filled.PlayCircle,
      unselectedIcon = Icons.Outlined.PlayCircle,
      testTag = "nav_stream",
    ),
    TopLevelDestination(
      route = SearchRoute,
      labelRes = R.string.nav_search,
      selectedIcon = Icons.Filled.Search,
      unselectedIcon = Icons.Outlined.Search,
      testTag = "nav_search",
    ),
    TopLevelDestination(
      route = SettingsRoute,
      labelRes = R.string.nav_settings,
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_settings",
    ),
  )

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun PlayBoxNavShell(
  appViewModel: AppViewModel,
  libraryViewModel: LibraryViewModel,
  adManager: PlayBoxAdManager,
  isInPipMode: Boolean,
  onPipAvailabilityChanged: (active: Boolean, isPlaying: Boolean, width: Int, height: Int) -> Unit,
  snackbarHostState: SnackbarHostState,
  onRequestPermissions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }
  val scope = rememberCoroutineScope()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val isVideoPlayerRoute = currentDestination?.hasRoute(VideoPlayerRoute::class) == true
  val reducedMotion = rememberReducedMotionEnabled()

  val preferences by appViewModel.userPreferences.collectAsStateWithLifecycle()
  val playbackState by appViewModel.playbackState.collectAsStateWithLifecycle()
  val visualizerBands by appViewModel.visualizerBands.collectAsStateWithLifecycle()
  val equalizerState by appViewModel.equalizerState.collectAsStateWithLifecycle()
  val isOnline by appViewModel.isOnline.collectAsStateWithLifecycle()
  val permissionStatus by appViewModel.permissionStatus.collectAsStateWithLifecycle()
  val nativeAd by adManager.nativeAd.collectAsStateWithLifecycle()
  val isRewardedReady by adManager.isRewardedReady.collectAsStateWithLifecycle()
  val isPrivacyOptionsRequired by adManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()

  val audioTracksState by libraryViewModel.audioTracksState.collectAsStateWithLifecycle()
  val videoItemsState by libraryViewModel.videoItemsState.collectAsStateWithLifecycle()
  val favouriteIds by libraryViewModel.favouriteIds.collectAsStateWithLifecycle()
  val recentlyPlayed by libraryViewModel.recentlyPlayed.collectAsStateWithLifecycle()
  val continueWatching by libraryViewModel.continueWatching.collectAsStateWithLifecycle()
  val recentStreams by libraryViewModel.recentStreams.collectAsStateWithLifecycle()
  val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
  val albums by libraryViewModel.albums.collectAsStateWithLifecycle()
  val artists by libraryViewModel.artists.collectAsStateWithLifecycle()
  val genres by libraryViewModel.genres.collectAsStateWithLifecycle()
  val audioFolders by libraryViewModel.audioFolders.collectAsStateWithLifecycle()
  val videoFolders by libraryViewModel.videoFolders.collectAsStateWithLifecycle()
  val audioSortOrder by libraryViewModel.audioSortOrder.collectAsStateWithLifecycle()
  val videoSortOrder by libraryViewModel.videoSortOrder.collectAsStateWithLifecycle()
  val searchQuery by libraryViewModel.searchQuery.collectAsStateWithLifecycle()
  val searchScope by libraryViewModel.searchScope.collectAsStateWithLifecycle()
  val isSearching by libraryViewModel.isSearching.collectAsStateWithLifecycle()
  val searchResult by libraryViewModel.searchResult.collectAsStateWithLifecycle()

  var showNowPlayingSheet by rememberSaveable { mutableStateOf(false) }
  var showQueueSheet by rememberSaveable { mutableStateOf(false) }
  var showEqualizerSheet by rememberSaveable { mutableStateOf(false) }
  var optionsPayload by remember { mutableStateOf<MediaDetailsPayload?>(null) }
  var infoPayload by remember { mutableStateOf<MediaDetailsPayload?>(null) }
  var pendingPlaylistTrackId by remember { mutableStateOf<Long?>(null) }
  var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
  var showSpeedDialog by rememberSaveable { mutableStateOf(false) }
  var showAboutDialog by rememberSaveable { mutableStateOf(false) }
  var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

  val navigateTopLevel: (Any) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val openCollection: (String, String, String) -> Unit = { kind, key, title ->
    navController.navigate(CollectionDetailRoute(kind = kind, key = key, title = title))
  }

  val openVideoPlayer: (VideoItem) -> Unit = { video ->
    appViewModel.pauseAudioIfPlaying()
    showNowPlayingSheet = false
    libraryViewModel.recordVideoProgress(
      videoId = video.id,
      contentUri = video.contentUri,
      title = video.title,
      folderName = video.folderName,
      positionMs = video.lastPositionMs,
      durationMs = video.durationMs,
    )
    navController.navigate(
      VideoPlayerRoute(
        videoId = video.id,
        contentUri = video.contentUri,
        title = video.title,
        folderName = video.folderName,
        startPositionMs = video.lastPositionMs,
        durationMs = video.durationMs,
        isStream = false,
      )
    )
  }

  val openStreamPlayer: (StreamValidationResult.Valid) -> Unit = { stream ->
    appViewModel.pauseAudioIfPlaying()
    showNowPlayingSheet = false
    libraryViewModel.recordStreamUrl(
      url = stream.normalizedUrl,
      title = stream.title,
      formatLabel = stream.formatLabel,
    )
    navController.navigate(
      VideoPlayerRoute(
        videoId = stream.normalizedUrl.hashCode().toLong(),
        contentUri = stream.normalizedUrl,
        title = stream.title,
        folderName = stream.formatLabel,
        startPositionMs = 0L,
        durationMs = 0L,
        isStream = true,
      )
    )
  }

  val handlePlayHistory: (MediaHistoryRecord) -> Unit = { record ->
    if (record.mediaType == MediaType.VIDEO) {
      appViewModel.pauseAudioIfPlaying()
      showNowPlayingSheet = false
      navController.navigate(
        VideoPlayerRoute(
          videoId = record.mediaId,
          contentUri = record.contentUri,
          title = record.title,
          folderName = record.subtitle,
          startPositionMs = record.lastPositionMs,
          durationMs = record.durationMs,
          isStream = false,
        )
      )
    } else {
      libraryViewModel.playHistoryRecord(record)
    }
  }

  val showShellChrome = !isVideoPlayerRoute && !isInPipMode

  val selectedNavIndex =
    topLevelDestinations.indexOfFirst { dest ->
      currentDestination?.hasRoute(dest.route::class) == true
    }

  val bottomNavItems =
    topLevelDestinations.map { dest ->
      PlayBoxNavItem(
        route = dest.route,
        label = stringResource(dest.labelRes),
        selectedIcon = dest.selectedIcon,
        unselectedIcon = dest.unselectedIcon,
        testTag = dest.testTag,
      )
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets =
        if (isVideoPlayerRoute || isInPipMode) WindowInsets(0, 0, 0, 0)
        else WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (showShellChrome && !useNavRail) {
          Column(modifier = Modifier.fillMaxWidth()) {
            PlayBoxMiniPlayer(
              playbackState = playbackState,
              onExpandClick = { showNowPlayingSheet = true },
              onTogglePlayPause = appViewModel::togglePlayPause,
              onSkipNext = appViewModel::skipToNext,
            )
            PlayBoxBottomBar(
              items = bottomNavItems,
              selectedIndex = selectedNavIndex,
              onSelect = { index -> navigateTopLevel(topLevelDestinations[index].route) },
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showShellChrome && useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.testTag("navigation_rail"),
          ) {
            topLevelDestinations.forEach { destination ->
              val selected =
                currentDestination?.hasRoute(destination.route::class) == true
              val label = stringResource(destination.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(destination.route) },
                icon = {
                  Icon(
                    imageVector =
                      if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag(destination.testTag),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxSize()) {
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            NavHost(
              navController = navController,
              startDestination = HomeRoute,
              enterTransition = {
                if (reducedMotion) fadeIn(PlayBoxMotion.quickTween(true))
                else
                  fadeIn(PlayBoxMotion.quickTween(false)) +
                    slideInHorizontally(PlayBoxMotion.quickTween(false)) { it / 18 }
              },
              exitTransition = {
                if (reducedMotion) fadeOut(PlayBoxMotion.quickTween(true))
                else
                  fadeOut(PlayBoxMotion.quickTween(false)) +
                    slideOutHorizontally(PlayBoxMotion.quickTween(false)) { -it / 18 }
              },
              popEnterTransition = {
                fadeIn(PlayBoxMotion.quickTween(reducedMotion))
              },
              popExitTransition = {
                fadeOut(PlayBoxMotion.quickTween(reducedMotion))
              },
              modifier = Modifier.fillMaxSize(),
            ) {
              composable<HomeRoute> {
                HomeScreen(
                  permissionStatus = permissionStatus,
                  isOnline = isOnline,
                  nativeAd = nativeAd,
                  isMediaPlaying = playbackState.isPlaying,
                  videoItemsState = videoItemsState,
                  recentlyPlayed = recentlyPlayed,
                  continueWatching = continueWatching,
                  videoFolders = videoFolders,
                  favouriteIds = favouriteIds,
                  currentSortOrder = videoSortOrder,
                  onSortOrderChange = libraryViewModel::setVideoSortOrder,
                  onRequestPermissions = onRequestPermissions,
                  onNavigateToSearch = { navigateTopLevel(SearchRoute) },
                  onNavigateToStream = { navigateTopLevel(StreamRoute) },
                  onOpenFolder = { path, name -> openCollection("video_folder", path, name) },
                  onRefreshLibrary = libraryViewModel::refreshLibrary,
                  onPlayVideo = openVideoPlayer,
                  onPlayHistory = handlePlayHistory,
                  onToggleFavourite = { id ->
                    libraryViewModel.toggleFavourite(id, MediaType.VIDEO)
                  },
                  onOpenOptions = { optionsPayload = it },
                )
              }

              composable<MusicRoute> {
                MusicScreen(
                  permissionStatus = permissionStatus,
                  audioTracksState = audioTracksState,
                  albums = albums,
                  artists = artists,
                  genres = genres,
                  folders = audioFolders,
                  playlists = playlists,
                  favouriteIds = favouriteIds,
                  activeMediaId = playbackState.activeMediaId,
                  currentSortOrder = audioSortOrder,
                  onSortOrderChange = libraryViewModel::setAudioSortOrder,
                  onRequestPermissions = onRequestPermissions,
                  onRefreshLibrary = libraryViewModel::refreshLibrary,
                  onPlayTrack = libraryViewModel::playAudioTrack,
                  onToggleFavourite = { id ->
                    libraryViewModel.toggleFavourite(id, MediaType.AUDIO)
                  },
                  onOpenOptions = { optionsPayload = it },
                  onOpenCreatePlaylist = { showCreatePlaylistDialog = true },
                  onOpenCollection = openCollection,
                )
              }

              composable<StreamRoute> {
                StreamScreen(
                  isOnline = isOnline,
                  recentStreams = recentStreams,
                  onPlayStream = openStreamPlayer,
                  onRemoveRecentStream = libraryViewModel::removeRecentStream,
                  onClearRecentStreams = libraryViewModel::clearRecentStreams,
                )
              }

              composable<SearchRoute> {
                SearchScreen(
                  query = searchQuery,
                  scope = searchScope,
                  isSearching = isSearching,
                  searchResult = searchResult,
                  albums = albums,
                  artists = artists,
                  recentlyPlayed = recentlyPlayed,
                  favouriteIds = favouriteIds,
                  activeMediaId = playbackState.activeMediaId,
                  onQueryChange = libraryViewModel::onSearchQueryChange,
                  onScopeChange = libraryViewModel::setSearchScope,
                  onPlayAudio = { track -> libraryViewModel.playAudioTrack(track) },
                  onPlayVideo = openVideoPlayer,
                  onPlayHistory = handlePlayHistory,
                  onOpenCollection = openCollection,
                  onToggleFavourite = libraryViewModel::toggleFavourite,
                  onOpenOptions = { optionsPayload = it },
                )
              }

              composable<SettingsRoute> {
                val audioCount = (audioTracksState as? UiState.Success)?.data?.size ?: 0
                val videoCount = (videoItemsState as? UiState.Success)?.data?.size ?: 0
                SettingsScreen(
                  preferences = preferences,
                  permissionStatus = permissionStatus,
                  audioCount = audioCount,
                  videoCount = videoCount,
                  isOnline = isOnline,
                  isRewardedReady = isRewardedReady,
                  isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                  onThemeModeSelected = appViewModel::setThemeMode,
                  onAccentPaletteSelected = appViewModel::setAccentPalette,
                  onUnlockStudioAccentsClick = {
                    adManager.showRewardedForStudioAccents(
                      activity = activity,
                      isMediaPlaying = playbackState.isPlaying,
                      onRewardEarned = {
                        appViewModel.setStudioAccentsUnlocked(true)
                        scope.launch {
                          snackbarHostState.showSnackbar("Studio Accent Palettes unlocked!")
                        }
                      },
                      onUnavailable = {
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            "Rewarded ad unavailable right now. Try again when online."
                          )
                        }
                      },
                    )
                  },
                  onAutoPlayNextChanged = appViewModel::setAutoPlayNext,
                  onRememberQueueChanged = appViewModel::setRememberQueue,
                  onResumeVideoChanged = appViewModel::setResumeVideoPlayback,
                  onOpenSpeedDialog = { showSpeedDialog = true },
                  onOpenEqualizerSheet = { showEqualizerSheet = true },
                  onRefreshLibrary = libraryViewModel::refreshLibrary,
                  onRequestPermissions = onRequestPermissions,
                  onOpenAboutDialog = { showAboutDialog = true },
                  onOpenPrivacyDialog = { showPrivacyDialog = true },
                  onOpenPrivacyOptionsForm = {
                    activity?.let { act -> adManager.showPrivacyOptionsForm(act) }
                  },
                )
              }

              composable<CollectionDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<CollectionDetailRoute>()
                val allAudio = (audioTracksState as? UiState.Success)?.data.orEmpty()
                val allVideos = (videoItemsState as? UiState.Success)?.data.orEmpty()

                val playlistId =
                  if (route.kind == "playlist") route.key.toLongOrNull() else null
                val playlistTracks by
                  remember(playlistId) {
                    if (playlistId != null) libraryViewModel.observePlaylistTracks(playlistId)
                    else kotlinx.coroutines.flow.flowOf(emptyList())
                  }.collectAsStateWithLifecycle(initialValue = emptyList())

                val filteredAudio =
                  when (route.kind) {
                    "album" -> allAudio.filter { it.albumId.toString() == route.key }
                    "artist" -> allAudio.filter { it.artist == route.key }
                    "genre" ->
                      allAudio.filter {
                        (it.genre?.takeIf { g -> g.isNotBlank() } ?: "Uncategorized") == route.key
                      }
                    "audio_folder" -> allAudio.filter { it.folderName == route.key }
                    "playlist" -> playlistTracks
                    else -> emptyList()
                  }

                val filteredVideos =
                  when (route.kind) {
                    "all_videos" -> allVideos
                    "video_folder" ->
                      allVideos.filter {
                        (it.folderPath.ifBlank { it.folderName }) == route.key
                      }
                    else -> emptyList()
                  }

                CollectionDetailScreen(
                  kind = route.kind,
                  title = route.title,
                  audioTracks = filteredAudio,
                  videoItems = filteredVideos,
                  favouriteIds = favouriteIds,
                  activeMediaId = playbackState.activeMediaId,
                  onBack = { navController.popBackStack() },
                  onPlayAudioTrack = libraryViewModel::playAudioTrack,
                  onShuffleAudioTracks = libraryViewModel::shuffleAudioTracks,
                  onPlayVideo = openVideoPlayer,
                  onToggleFavourite = libraryViewModel::toggleFavourite,
                  onOpenOptions = { optionsPayload = it },
                  onDeletePlaylist =
                    if (playlistId != null) {
                      { libraryViewModel.deletePlaylist(playlistId) }
                    } else {
                      null
                    },
                )
              }

              composable<VideoPlayerRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<VideoPlayerRoute>()
                VideoPlayerScreen(
                  videoId = route.videoId,
                  contentUri = route.contentUri,
                  title = route.title,
                  folderName = route.folderName,
                  initialPositionMs = route.startPositionMs,
                  initialDurationMs = route.durationMs,
                  defaultSpeed = preferences.defaultPlaybackSpeed,
                  resumePlaybackEnabled = preferences.resumeVideoPlayback && !route.isStream,
                  isStream = route.isStream,
                  isInPipMode = isInPipMode,
                  onSaveProgress = { pos, dur ->
                    if (!route.isStream) {
                      libraryViewModel.recordVideoProgress(
                        videoId = route.videoId,
                        contentUri = route.contentUri,
                        title = route.title,
                        folderName = route.folderName,
                        positionMs = pos,
                        durationMs = dur,
                      )
                    }
                  },
                  onPipAvailabilityChanged = onPipAvailabilityChanged,
                  onBack = {
                    navController.popBackStack()
                    adManager.maybeShowInterstitialOnNaturalExit(
                      activity = activity,
                      isAudioPlaying = playbackState.isPlaying,
                    )
                  },
                )
              }
            }
          }

          if (showShellChrome && useNavRail) {
            PlayBoxMiniPlayer(
              playbackState = playbackState,
              onExpandClick = { showNowPlayingSheet = true },
              onTogglePlayPause = appViewModel::togglePlayPause,
              onSkipNext = appViewModel::skipToNext,
            )
          }
        }
      }
    }
  }

  if (showNowPlayingSheet && showShellChrome) {
    val activeId = playbackState.activeMediaId
    val activeType = playbackState.activeMediaType ?: MediaType.AUDIO
    NowPlayingSheet(
      playbackState = playbackState,
      visualizerBands = visualizerBands,
      isFavourite = activeId != null && activeId in favouriteIds,
      onDismiss = { showNowPlayingSheet = false },
      onTogglePlayPause = appViewModel::togglePlayPause,
      onSeekTo = appViewModel::seekTo,
      onSkipNext = appViewModel::skipToNext,
      onSkipPrevious = appViewModel::skipToPrevious,
      onToggleFavourite = {
        if (activeId != null) {
          libraryViewModel.toggleFavourite(activeId, activeType)
        }
      },
      onToggleShuffle = appViewModel::toggleShuffle,
      onCycleRepeatMode = appViewModel::cycleRepeatMode,
      onOpenSpeedDialog = { showSpeedDialog = true },
      onOpenQueueSheet = { showQueueSheet = true },
      onOpenEqualizerSheet = { showEqualizerSheet = true },
    )
  }

  if (showQueueSheet && showShellChrome) {
    QueueBottomSheet(
      queue = playbackState.queue,
      currentIndex = playbackState.currentQueueIndex,
      onDismiss = { showQueueSheet = false },
      onJumpToIndex = appViewModel::jumpToQueueIndex,
      onMoveItem = appViewModel::moveQueueItem,
      onRemoveItem = appViewModel::removeFromQueue,
      onClearUpcoming = appViewModel::clearUpcomingQueue,
    )
  }

  if (showEqualizerSheet && showShellChrome) {
    EqualizerBottomSheet(
      equalizerState = equalizerState,
      onDismiss = { showEqualizerSheet = false },
      onToggleEnabled = appViewModel::setEqualizerEnabled,
      onSelectPreset = appViewModel::selectEqualizerPreset,
      onBandLevelChanged = appViewModel::setEqualizerBandLevel,
    )
  }

  optionsPayload?.let { payload ->
    val audioTrack =
      if (payload.mediaType == MediaType.AUDIO) {
        (audioTracksState as? UiState.Success)?.data?.firstOrNull { it.id == payload.id }
      } else {
        null
      }

    MediaOptionsBottomSheet(
      payload = payload,
      isFavourite = payload.id in favouriteIds,
      onDismiss = { optionsPayload = null },
      onPlay = {
        if (audioTrack != null) {
          libraryViewModel.playAudioTrack(audioTrack)
        } else if (payload.mediaType == MediaType.VIDEO) {
          val video =
            (videoItemsState as? UiState.Success)?.data?.firstOrNull { it.id == payload.id }
          video?.let { openVideoPlayer(it) }
        }
      },
      onPlayNext = audioTrack?.let { track -> { libraryViewModel.enqueueNext(track) } },
      onAddToQueue = audioTrack?.let { track -> { libraryViewModel.addToQueue(track) } },
      onToggleFavourite = { libraryViewModel.toggleFavourite(payload.id, payload.mediaType) },
      onAddToPlaylist =
        if (payload.mediaType == MediaType.AUDIO) {
          { pendingPlaylistTrackId = payload.id }
        } else {
          null
        },
      onShowInfo = { infoPayload = payload },
    )
  }

  pendingPlaylistTrackId?.let { trackId ->
    AddToPlaylistSheet(
      playlists = playlists,
      onDismiss = { pendingPlaylistTrackId = null },
      onSelectPlaylist = { playlistId ->
        libraryViewModel.addTrackToPlaylist(playlistId, trackId)
      },
      onCreateNewPlaylistClick = {
        pendingPlaylistTrackId = null
        showCreatePlaylistDialog = true
      },
    )
  }

  infoPayload?.let { payload ->
    MediaInfoDialog(
      payload = payload,
      onDismiss = { infoPayload = null },
    )
  }

  if (showCreatePlaylistDialog) {
    CreatePlaylistDialog(
      onDismiss = { showCreatePlaylistDialog = false },
      onCreate = libraryViewModel::createPlaylist,
    )
  }

  if (showSpeedDialog) {
    PlaybackSpeedDialog(
      currentSpeed =
        if (playbackState.activeMediaId != null) playbackState.playbackSpeed
        else preferences.defaultPlaybackSpeed,
      onDismiss = { showSpeedDialog = false },
      onSelectSpeed = appViewModel::setDefaultPlaybackSpeed,
    )
  }

  if (showAboutDialog) {
    AboutPlayBoxDialog(onDismiss = { showAboutDialog = false })
  }

  if (showPrivacyDialog) {
    PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
