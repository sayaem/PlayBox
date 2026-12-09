package com.example.ui.screens

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.util.Rational
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

enum class VideoAspectMode(val label: String, val resizeMode: Int) {
  FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
  FILL("Fill", AspectRatioFrameLayout.RESIZE_MODE_FILL),
  ZOOM("Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
  WIDE("16:9", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH),
  TALL("4:3", AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT),
}

private data class SubtitleTrackUi(
  val groupIndex: Int,
  val trackIndex: Int,
  val label: String,
  val isSelected: Boolean,
)

private enum class GestureHudType {
  NONE,
  BRIGHTNESS,
  VOLUME,
  SEEK,
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
  videoId: Long,
  contentUri: String,
  title: String,
  folderName: String,
  initialPositionMs: Long,
  initialDurationMs: Long,
  defaultSpeed: Float,
  resumePlaybackEnabled: Boolean,
  isInPipMode: Boolean,
  onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
  onPipAvailabilityChanged: (active: Boolean, isPlaying: Boolean, width: Int, height: Int) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  isStream: Boolean = false,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val activity = remember(context) { context.findActivity() }
  val audioManager =
    remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
  val reducedMotion = rememberReducedMotionEnabled()
  val configuration = LocalConfiguration.current
  val density = LocalDensity.current

  var controlsVisible by remember { mutableStateOf(true) }
  var isLocked by remember { mutableStateOf(false) }
  var isPlaying by remember { mutableStateOf(true) }
  var isMuted by remember { mutableStateOf(false) }
  var isBuffering by remember { mutableStateOf(isStream) }
  var currentPositionMs by remember {
    mutableLongStateOf(if (resumePlaybackEnabled) initialPositionMs else 0L)
  }
  var totalDurationMs by remember { mutableLongStateOf(initialDurationMs) }
  var playbackSpeed by remember { mutableFloatStateOf(defaultSpeed) }
  var aspectMode by remember { mutableStateOf(VideoAspectMode.FIT) }
  var videoWidth by remember { mutableIntStateOf(16) }
  var videoHeight by remember { mutableIntStateOf(9) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  var subtitleTracks by remember { mutableStateOf<List<SubtitleTrackUi>>(emptyList()) }
  var subtitlesDisabled by remember { mutableStateOf(false) }
  var externalSubtitleUri by remember { mutableStateOf<Uri?>(null) }

  var showSpeedDialog by remember { mutableStateOf(false) }
  var showSubtitleSheet by remember { mutableStateOf(false) }
  var showInfoDialog by remember { mutableStateOf(false) }

  var gestureHudType by remember { mutableStateOf(GestureHudType.NONE) }
  var gestureHudLabel by remember { mutableStateOf("") }
  var brightnessFraction by remember {
    mutableFloatStateOf(
      activity?.window?.attributes?.screenBrightness?.takeIf { it in 0.05f..1f } ?: 0.5f
    )
  }

  val maxVolume = remember(audioManager) {
    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
  }
  var volumeFraction by remember {
    mutableFloatStateOf(
      audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
    )
  }

  val exoPlayer = remember(context) {
    val audioAttrs =
      AudioAttributes.Builder()
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .setUsage(C.USAGE_MEDIA)
        .build()
    ExoPlayer.Builder(context)
      .setAudioAttributes(audioAttrs, true)
      .setHandleAudioBecomingNoisy(true)
      .build()
  }

  fun buildVideoMediaItem(subtitleUri: Uri?): MediaItem {
    val builder = MediaItem.Builder().setMediaId(videoId.toString()).setUri(contentUri)
    val lowerUri = contentUri.lowercase()
    when {
      lowerUri.contains(".m3u8") -> builder.setMimeType(MimeTypes.APPLICATION_M3U8)
      lowerUri.contains(".mpd") -> builder.setMimeType(MimeTypes.APPLICATION_MPD)
    }
    if (subtitleUri != null) {
      val mime = inferSubtitleMimeType(context, subtitleUri)
      val subConfig =
        MediaItem.SubtitleConfiguration.Builder(subtitleUri)
          .setMimeType(mime)
          .setLanguage("und")
          .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
          .build()
      builder.setSubtitleConfigurations(listOf(subConfig))
    }
    return builder.build()
  }

  val subtitlePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        val resumePos = exoPlayer.currentPosition.coerceAtLeast(0L)
        externalSubtitleUri = uri
        subtitlesDisabled = false
        exoPlayer.setMediaItem(buildVideoMediaItem(uri), resumePos)
        exoPlayer.prepare()
        exoPlayer.play()
      }
    }

  LaunchedEffect(contentUri) {
    errorMessage = null
    val startPos = if (resumePlaybackEnabled) initialPositionMs.coerceAtLeast(0L) else 0L
    exoPlayer.setMediaItem(buildVideoMediaItem(externalSubtitleUri), startPos)
    exoPlayer.setPlaybackSpeed(playbackSpeed)
    exoPlayer.prepare()
    exoPlayer.playWhenReady = true
  }

  DisposableEffect(exoPlayer) {
    val listener =
      object : Player.Listener {
        override fun onIsPlayingChanged(playing: Boolean) {
          isPlaying = playing
          onPipAvailabilityChanged(true, playing, videoWidth, videoHeight)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
          isBuffering = playbackState == Player.STATE_BUFFERING
          if (playbackState == Player.STATE_READY) {
            totalDurationMs = exoPlayer.duration.coerceAtLeast(totalDurationMs)
            errorMessage = null
          }
        }

        override fun onVideoSizeChanged(size: VideoSize) {
          if (size.width > 0 && size.height > 0) {
            videoWidth = size.width
            videoHeight = size.height
            onPipAvailabilityChanged(true, isPlaying, videoWidth, videoHeight)
          }
        }

        override fun onTracksChanged(tracks: Tracks) {
          subtitleTracks = extractSubtitleTracks(tracks)
        }

        override fun onPlayerError(error: PlaybackException) {
          isBuffering = false
          errorMessage =
            if (isStream) {
              error.localizedMessage
                ?: "Unable to load this stream URL. Verify network connectivity and that the URL points directly to a playable video or manifest."
            } else {
              error.localizedMessage
                ?: "This video codec or container format is not supported on this device."
            }
        }
      }
    exoPlayer.addListener(listener)

    onDispose {
      val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
      val dur = exoPlayer.duration.coerceAtLeast(totalDurationMs)
      onSaveProgress(pos, dur)
      onPipAvailabilityChanged(false, false, 16, 9)
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  // Periodic position & resume persistence
  LaunchedEffect(exoPlayer, isPlaying) {
    while (true) {
      currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
      totalDurationMs = exoPlayer.duration.coerceAtLeast(totalDurationMs)
      if (isPlaying && currentPositionMs > 0L) {
        onSaveProgress(currentPositionMs, totalDurationMs)
      }
      delay(500L)
    }
  }

  // Auto-hide controls while playing
  LaunchedEffect(controlsVisible, isPlaying, isLocked) {
    if (controlsVisible && isPlaying && !isLocked) {
      delay(3_500L)
      controlsVisible = false
    }
  }

  // Immersive system bars & restore orientation/brightness on exit
  DisposableEffect(controlsVisible, isInPipMode) {
    val window = activity?.window
    if (window != null) {
      val controller = WindowCompat.getInsetsController(window, view)
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      if (!controlsVisible || isInPipMode) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {}
  }

  DisposableEffect(activity) {
    onDispose {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      activity?.window?.let { window ->
        val params = window.attributes
        params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = params
        WindowCompat.getInsetsController(window, view)
          .show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  BackHandler {
    onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), totalDurationMs)
    onBack()
  }

  val edgeGuardPx = with(density) { 28.dp.toPx() }
  var isDraggingSeek by remember { mutableStateOf(false) }
  var seekDragPositionMs by remember { mutableLongStateOf(0L) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Color.Black)
        .testTag("video_player_screen"),
  ) {
    AndroidView(
      factory = { ctx ->
        PlayerView(ctx).apply {
          useController = false
          player = exoPlayer
          resizeMode = aspectMode.resizeMode
          subtitleView?.apply {
            setApplyEmbeddedStyles(false)
            setStyle(
              CaptionStyleCompat(
                AndroidColor.WHITE,
                AndroidColor.argb(170, 8, 15, 31),
                AndroidColor.TRANSPARENT,
                CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                AndroidColor.BLACK,
                null,
              )
            )
          }
        }
      },
      update = { playerView ->
        playerView.player = exoPlayer
        playerView.resizeMode = aspectMode.resizeMode
      },
      modifier = Modifier.fillMaxSize(),
    )

    // Gesture overlay (disabled inside PiP mode)
    if (!isInPipMode) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .pointerInput(isLocked) {
              detectTapGestures(
                onTap = { controlsVisible = !controlsVisible },
                onDoubleTap = { offset ->
                  if (isLocked) return@detectTapGestures
                  val third = size.width / 3f
                  when {
                    offset.x < third -> {
                      val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                      exoPlayer.seekTo(target)
                      currentPositionMs = target
                    }
                    offset.x > third * 2f -> {
                      val maxDur = exoPlayer.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                      val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                      exoPlayer.seekTo(target)
                      currentPositionMs = target
                    }
                    else -> {
                      if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                    }
                  }
                },
              )
            }
            .pointerInput(isLocked, totalDurationMs) {
              var gestureMode = GestureHudType.NONE
              var startX = 0f
              var startY = 0f
              var totalDx = 0f
              var totalDy = 0f
              var basePositionMs = 0L

              detectDragGestures(
                onDragStart = { startOffset ->
                  if (isLocked) {
                    gestureMode = GestureHudType.NONE
                    return@detectDragGestures
                  }
                  if (
                    startOffset.x < edgeGuardPx ||
                      startOffset.x > size.width - edgeGuardPx ||
                      startOffset.y < edgeGuardPx ||
                      startOffset.y > size.height - edgeGuardPx
                  ) {
                    gestureMode = GestureHudType.NONE
                    return@detectDragGestures
                  }
                  startX = startOffset.x
                  startY = startOffset.y
                  totalDx = 0f
                  totalDy = 0f
                  basePositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                  gestureMode = GestureHudType.NONE
                },
                onDrag = { change, dragAmount ->
                  if (isLocked) return@detectDragGestures
                  if (
                    startX < edgeGuardPx ||
                      startX > size.width - edgeGuardPx ||
                      startY < edgeGuardPx ||
                      startY > size.height - edgeGuardPx
                  ) {
                    return@detectDragGestures
                  }
                  change.consume()
                  totalDx += dragAmount.x
                  totalDy += dragAmount.y

                  if (gestureMode == GestureHudType.NONE && (abs(totalDx) > 18f || abs(totalDy) > 18f)) {
                    gestureMode =
                      if (abs(totalDx) > abs(totalDy)) {
                        GestureHudType.SEEK
                      } else if (startX < size.width / 2f) {
                        GestureHudType.BRIGHTNESS
                      } else {
                        GestureHudType.VOLUME
                      }
                  }

                  when (gestureMode) {
                    GestureHudType.BRIGHTNESS -> {
                      val delta = -dragAmount.y / (size.height * 0.65f)
                      brightnessFraction = (brightnessFraction + delta).coerceIn(0.05f, 1f)
                      activity?.window?.let { window ->
                        val params = window.attributes
                        params.screenBrightness = brightnessFraction
                        window.attributes = params
                      }
                      gestureHudType = GestureHudType.BRIGHTNESS
                      gestureHudLabel = "${(brightnessFraction * 100).roundToInt()}%"
                    }
                    GestureHudType.VOLUME -> {
                      val delta = -dragAmount.y / (size.height * 0.65f)
                      volumeFraction = (volumeFraction + delta).coerceIn(0f, 1f)
                      val targetLevel = (volumeFraction * maxVolume).roundToInt().coerceIn(0, maxVolume)
                      audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetLevel, 0)
                      gestureHudType = GestureHudType.VOLUME
                      gestureHudLabel = "${(volumeFraction * 100).roundToInt()}%"
                    }
                    GestureHudType.SEEK -> {
                      val duration = totalDurationMs.coerceAtLeast(1L)
                      val seekDeltaMs = ((totalDx / size.width) * 90_000f).toLong()
                      val preview = (basePositionMs + seekDeltaMs).coerceIn(0L, duration)
                      isDraggingSeek = true
                      seekDragPositionMs = preview
                      val sign = if (seekDeltaMs >= 0) "+" else "-"
                      gestureHudType = GestureHudType.SEEK
                      gestureHudLabel =
                        "${formatDurationMs(preview)} ($sign${formatDurationMs(abs(seekDeltaMs))})"
                    }
                    GestureHudType.NONE -> Unit
                  }
                },
                onDragEnd = {
                  if (gestureMode == GestureHudType.SEEK && isDraggingSeek) {
                    exoPlayer.seekTo(seekDragPositionMs)
                    currentPositionMs = seekDragPositionMs
                    isDraggingSeek = false
                  }
                  gestureMode = GestureHudType.NONE
                  gestureHudType = GestureHudType.NONE
                },
                onDragCancel = {
                  isDraggingSeek = false
                  gestureMode = GestureHudType.NONE
                  gestureHudType = GestureHudType.NONE
                },
              )
            },
      )
    }

    // MX Player / PLAYit style edge vertical gesture bars & seek HUD pill
    if (!isInPipMode && gestureHudType != GestureHudType.NONE) {
      when (gestureHudType) {
        GestureHudType.BRIGHTNESS -> {
          VerticalEdgeGestureGauge(
            icon = Icons.Rounded.BrightnessHigh,
            fraction = brightnessFraction,
            label = gestureHudLabel,
            contentDescription = "Brightness",
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp).testTag("video_gesture_hud"),
          )
        }
        GestureHudType.VOLUME -> {
          VerticalEdgeGestureGauge(
            icon =
              if (volumeFraction <= 0.01f) Icons.AutoMirrored.Rounded.VolumeOff
              else Icons.AutoMirrored.Rounded.VolumeUp,
            fraction = volumeFraction,
            label = gestureHudLabel,
            contentDescription = "Volume",
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp).testTag("video_gesture_hud"),
          )
        }
        GestureHudType.SEEK -> {
          Surface(
            color = Color.Black.copy(alpha = 0.78f),
            shape = CircleShape,
            modifier = Modifier.align(Alignment.Center).padding(16.dp).testTag("video_gesture_hud"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Forward10,
                contentDescription = "Seek",
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = gestureHudLabel,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
            }
          }
        }
        GestureHudType.NONE -> Unit
      }
    }

    if (!isInPipMode && isBuffering && errorMessage == null) {
      CircularProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.align(Alignment.Center).size(42.dp).testTag("video_buffering_indicator"),
      )
    }

    // Error state for unsupported codecs/corrupt files
    if (errorMessage != null && !isInPipMode) {
      Surface(
        color = Color(0xE6080F1F),
        shape = MaterialTheme.shapes.large,
        modifier =
          Modifier
            .align(Alignment.Center)
            .padding(24.dp)
            .testTag("video_error_overlay"),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(40.dp),
          )
          Text(
            text = "Unable to Play Video",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
          Text(
            text = errorMessage.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
              onClick = onBack,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Go Back", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
            Button(
              onClick = {
                errorMessage = null
                exoPlayer.prepare()
                exoPlayer.play()
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Retry", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // Minimal auto-hiding HUD controls
    AnimatedVisibility(
      visible = controlsVisible && !isInPipMode && errorMessage == null,
      enter = fadeIn(PlayBoxMotion.quickTween(reducedMotion)),
      exit = fadeOut(PlayBoxMotion.quickTween(reducedMotion)),
    ) {
      if (isLocked) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(16.dp),
        ) {
          FilledIconButton(
            onClick = { isLocked = false },
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(0.65f)),
            modifier =
              Modifier
                .align(Alignment.CenterStart)
                .minimumInteractiveComponentSize()
                .testTag("video_unlock_button"),
          ) {
            Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock controls", tint = Color.White)
          }
        }
      } else {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Black.copy(alpha = 0.72f),
                      Color.Transparent,
                      Color.Transparent,
                      Color.Black.copy(alpha = 0.8f),
                    )
                )
              )
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
          // Top bar
          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), totalDurationMs)
                onBack()
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("video_back_button"),
            ) {
              Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = folderName,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
              IconButton(
                onClick = {
                  val w = videoWidth.coerceAtLeast(1)
                  val h = videoHeight.coerceAtLeast(1)
                  val ratio = w.toFloat() / h.toFloat()
                  val rational =
                    when {
                      ratio > 2.39f -> Rational(239, 100)
                      ratio < 0.42f -> Rational(42, 100)
                      else -> Rational(w, h)
                    }
                  activity.enterPictureInPictureMode(
                    PictureInPictureParams.Builder().setAspectRatio(rational).build()
                  )
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("video_pip_button"),
              ) {
                Icon(
                  Icons.Rounded.PictureInPictureAlt,
                  contentDescription = "Picture-in-Picture",
                  tint = Color.White,
                )
              }
            }

            IconButton(
              onClick = { showInfoDialog = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("video_info_button"),
            ) {
              Icon(Icons.Rounded.Info, contentDescription = "Video info", tint = Color.White)
            }
          }

          // Center playback controls
          Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                exoPlayer.seekTo(target)
                currentPositionMs = target
              },
              modifier =
                Modifier
                  .size(56.dp)
                  .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                  .testTag("video_replay_10"),
            ) {
              Icon(
                Icons.Rounded.Replay10,
                contentDescription = "Rewind 10 seconds",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
              )
            }

            FilledIconButton(
              onClick = {
                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
              },
              colors =
                IconButtonDefaults.filledIconButtonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              shape = CircleShape,
              modifier = Modifier.size(68.dp).testTag("video_play_pause_button"),
            ) {
              Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(36.dp),
              )
            }

            IconButton(
              onClick = {
                val maxDur = exoPlayer.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                exoPlayer.seekTo(target)
                currentPositionMs = target
              },
              modifier =
                Modifier
                  .size(56.dp)
                  .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                  .testTag("video_forward_10"),
            ) {
              Icon(
                Icons.Rounded.Forward10,
                contentDescription = "Forward 10 seconds",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
              )
            }
          }

          // Bottom scrub & action bar
          Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
          ) {
            val maxDurFloat = totalDurationMs.coerceAtLeast(1L).toFloat()
            val sliderPos =
              if (isDraggingSeek) seekDragPositionMs.toFloat()
              else currentPositionMs.toFloat().coerceIn(0f, maxDurFloat)

            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = formatDurationMs(sliderPos.toLong()),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
              Text(
                text =
                  if (isStream && totalDurationMs <= 0L) "LIVE"
                  else formatDurationMs(totalDurationMs),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isStream && totalDurationMs <= 0L) MaterialTheme.colorScheme.tertiary
                  else Color.White.copy(alpha = 0.78f),
              )
            }

            Slider(
              value = sliderPos,
              onValueChange = {
                isDraggingSeek = true
                seekDragPositionMs = it.toLong()
              },
              onValueChangeFinished = {
                isDraggingSeek = false
                exoPlayer.seekTo(seekDragPositionMs)
                currentPositionMs = seekDragPositionMs
              },
              valueRange = 0f..maxDurFloat,
              colors =
                SliderDefaults.colors(
                  thumbColor = MaterialTheme.colorScheme.primary,
                  activeTrackColor = MaterialTheme.colorScheme.primary,
                  inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                ),
              modifier = Modifier.fillMaxWidth().testTag("video_seek_slider"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = { isLocked = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("video_lock_button"),
              ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Lock controls", tint = Color.White)
              }

              IconButton(
                onClick = {
                  isMuted = !isMuted
                  exoPlayer.volume = if (isMuted) 0f else 1f
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("video_mute_button"),
              ) {
                Icon(
                  imageVector =
                    if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                    else Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = if (isMuted) "Unmute" else "Mute",
                  tint = if (isMuted) MaterialTheme.colorScheme.tertiary else Color.White,
                )
              }

              TextButton(
                onClick = { showSpeedDialog = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("video_speed_button"),
              ) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("${playbackSpeed}x", style = MaterialTheme.typography.labelLarge, color = Color.White)
              }

              TextButton(
                onClick = {
                  val modes = VideoAspectMode.entries
                  aspectMode = modes[(modes.indexOf(aspectMode) + 1) % modes.size]
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("video_aspect_button"),
              ) {
                Icon(Icons.Rounded.AspectRatio, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(aspectMode.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
              }

              IconButton(
                onClick = { showSubtitleSheet = true },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("video_subtitles_button"),
              ) {
                Icon(
                  Icons.Rounded.ClosedCaption,
                  contentDescription = "Subtitles",
                  tint =
                    if (!subtitlesDisabled && (subtitleTracks.any { it.isSelected } || externalSubtitleUri != null)) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      Color.White
                    },
                )
              }

              IconButton(
                onClick = {
                  val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                  activity?.requestedOrientation =
                    if (isLandscape) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("video_rotate_button"),
              ) {
                Icon(
                  Icons.Rounded.ScreenRotation,
                  contentDescription = "Rotate screen",
                  tint = Color.White,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showSpeedDialog) {
    VideoSpeedDialog(
      currentSpeed = playbackSpeed,
      onDismiss = { showSpeedDialog = false },
      onSelectSpeed = { speed ->
        playbackSpeed = speed
        exoPlayer.setPlaybackSpeed(speed)
      },
    )
  }

  if (showSubtitleSheet) {
    SubtitleSelectionSheet(
      tracks = subtitleTracks,
      subtitlesDisabled = subtitlesDisabled,
      onDismiss = { showSubtitleSheet = false },
      onDisableSubtitles = {
        subtitlesDisabled = true
        exoPlayer.trackSelectionParameters =
          exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        showSubtitleSheet = false
      },
      onSelectTrack = { track ->
        subtitlesDisabled = false
        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
        if (group != null) {
          exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
              .buildUpon()
              .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
              .clearOverridesOfType(C.TRACK_TYPE_TEXT)
              .addOverride(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
              .build()
        }
        showSubtitleSheet = false
      },
      onPickExternalSubtitle = {
        showSubtitleSheet = false
        subtitlePickerLauncher.launch(arrayOf("*/*"))
      },
    )
  }

  if (showInfoDialog) {
    AlertDialog(
      onDismissRequest = { showInfoDialog = false },
      title = { Text("Video Information", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Title: $title", style = MaterialTheme.typography.bodyLarge)
          Text("Folder: $folderName", style = MaterialTheme.typography.bodyMedium)
          Text("Resolution: ${videoWidth}x${videoHeight}", style = MaterialTheme.typography.bodyMedium)
          Text("Duration: ${formatDurationMs(totalDurationMs)}", style = MaterialTheme.typography.bodyMedium)
          Text("Aspect Mode: ${aspectMode.label}", style = MaterialTheme.typography.bodyMedium)
          Text("Speed: ${playbackSpeed}x", style = MaterialTheme.typography.bodyMedium)
        }
      },
      confirmButton = {
        TextButton(onClick = { showInfoDialog = false }) {
          Text("Close", style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoSpeedDialog(
  currentSpeed: Float,
  onDismiss: () -> Unit,
  onSelectSpeed: (Float) -> Unit,
) {
  val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Video Speed", style = MaterialTheme.typography.titleLarge) },
    text = {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        speeds.forEach { speed ->
          FilterChip(
            selected = currentSpeed == speed,
            onClick = {
              onSelectSpeed(speed)
              onDismiss()
            },
            label = { Text("${speed}x", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubtitleSelectionSheet(
  tracks: List<SubtitleTrackUi>,
  subtitlesDisabled: Boolean,
  onDismiss: () -> Unit,
  onDisableSubtitles: () -> Unit,
  onSelectTrack: (SubtitleTrackUi) -> Unit,
  onPickExternalSubtitle: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Text(
        text = "Subtitles",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
      )
      ListItem(
        headlineContent = { Text("Off", style = MaterialTheme.typography.titleSmall) },
        supportingContent = {
          if (subtitlesDisabled) Text("Selected", style = MaterialTheme.typography.bodyMedium)
          else null
        },
        leadingContent = { Icon(Icons.Rounded.Subtitles, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onDisableSubtitles),
      )
      tracks.forEach { track ->
        ListItem(
          headlineContent = { Text(track.label, style = MaterialTheme.typography.titleSmall) },
          supportingContent = {
            if (!subtitlesDisabled && track.isSelected) {
              Text("Selected", style = MaterialTheme.typography.bodyMedium)
            } else {
              null
            }
          },
          leadingContent = { Icon(Icons.Rounded.ClosedCaption, contentDescription = null) },
          modifier = Modifier.clickable { onSelectTrack(track) },
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedButton(
        onClick = onPickExternalSubtitle,
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .minimumInteractiveComponentSize()
            .testTag("pick_external_subtitle_button"),
      ) {
        Text(
          text = "Load External Subtitle (.srt / .vtt / .ass)",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

private fun extractSubtitleTracks(tracks: Tracks): List<SubtitleTrackUi> {
  val list = mutableListOf<SubtitleTrackUi>()
  tracks.groups.forEachIndexed { groupIdx, group ->
    if (group.type == C.TRACK_TYPE_TEXT) {
      for (trackIdx in 0 until group.length) {
        val format = group.getTrackFormat(trackIdx)
        val label =
          buildString {
            append(format.label ?: format.language ?: "Subtitle Track ${list.size + 1}")
            if (!format.language.isNullOrBlank() && format.label != null) {
              append(" (${format.language})")
            }
          }
        list.add(
          SubtitleTrackUi(
            groupIndex = groupIdx,
            trackIndex = trackIdx,
            label = label,
            isSelected = group.isTrackSelected(trackIdx),
          )
        )
      }
    }
  }
  return list
}

private fun inferSubtitleMimeType(context: Context, uri: Uri): String {
  val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
  val path = uri.toString().lowercase()
  return when {
    mime.contains("vtt") || path.endsWith(".vtt") -> MimeTypes.TEXT_VTT
    mime.contains("ssa") || path.endsWith(".ssa") || path.endsWith(".ass") -> MimeTypes.TEXT_SSA
    else -> MimeTypes.APPLICATION_SUBRIP
  }
}

@Composable
private fun VerticalEdgeGestureGauge(
  icon: ImageVector,
  fraction: Float,
  label: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val clamped = fraction.coerceIn(0f, 1f)
  Surface(
    color = Color.Black.copy(alpha = 0.78f),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Box(
        modifier =
          Modifier
            .width(4.dp)
            .height(104.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.22f)),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .fillMaxHeight(clamped)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
      )
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
