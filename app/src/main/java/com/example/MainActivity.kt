package com.example

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.permissions.MediaPermissionHelper
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.PlayBoxNavShell
import com.example.ui.theme.PlayBoxTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.LibraryViewModel

class MainActivity : ComponentActivity() {

  private val appContainer by lazy { (application as PlayBoxApplication).container }
  private val appViewModel: AppViewModel by viewModels { AppViewModel.factory(appContainer) }
  private val libraryViewModel: LibraryViewModel by viewModels {
    LibraryViewModel.factory(appContainer)
  }

  private val isInPipModeState = mutableStateOf(false)
  private var isVideoPlayerActive = false
  private var isVideoCurrentlyPlaying = false
  private var activeVideoWidth = 16
  private var activeVideoHeight = 9

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    appViewModel.refreshPermissionStatus(this)
    appContainer.adManager.initializeConsentAndAds(this)

    setContent {
      val context = LocalContext.current
      val preferences by appViewModel.userPreferences.collectAsStateWithLifecycle()
      val isOnline by appViewModel.isOnline.collectAsStateWithLifecycle()
      val isInPipMode by isInPipModeState
      val snackbarHostState = remember { SnackbarHostState() }

      val permissionLauncher =
        rememberLauncherForActivityResult(
          contract = ActivityResultContracts.RequestMultiplePermissions()
        ) {
          appViewModel.refreshPermissionStatus(context)
          libraryViewModel.refreshLibrary()
        }

      LaunchedEffect(isOnline) {
        if (isOnline) {
          appContainer.adManager.initializeConsentAndAds(this@MainActivity)
          appContainer.adManager.onNetworkBecameAvailable()
        }
      }

      LaunchedEffect(Unit) {
        appViewModel.errors.collect { error ->
          snackbarHostState.showSnackbar(error.message)
        }
      }

      val systemInDark = isSystemInDarkTheme()
      val resolvedDarkTheme =
        when (preferences.themeMode) {
          ThemeMode.SYSTEM -> systemInDark
          ThemeMode.DARK -> true
          ThemeMode.LIGHT -> false
        }

      SideEffect {
        val barStyle =
          if (resolvedDarkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
          }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
      }

      PlayBoxTheme(
        themeMode = preferences.themeMode,
        accentPalette = preferences.accentPalette,
      ) {
        PlayBoxNavShell(
          appViewModel = appViewModel,
          libraryViewModel = libraryViewModel,
          adManager = appContainer.adManager,
          isInPipMode = isInPipMode,
          onPipAvailabilityChanged = { active, playing, width, height ->
            isVideoPlayerActive = active
            isVideoCurrentlyPlaying = playing
            activeVideoWidth = width
            activeVideoHeight = height
            updatePipParams()
          },
          snackbarHostState = snackbarHostState,
          onRequestPermissions = {
            val permissions = buildList {
              addAll(MediaPermissionHelper.requiredMediaPermissions())
              MediaPermissionHelper.optionalNotificationPermission()?.let { add(it) }
            }
            permissionLauncher.launch(permissions.toTypedArray())
          },
        )
      }
    }
  }

  override fun onStart() {
    super.onStart()
    appContainer.playbackRepository.connect()
  }

  override fun onResume() {
    super.onResume()
    appViewModel.refreshPermissionStatus(this)
    libraryViewModel.refreshLibrary()
  }

  override fun onUserLeaveHint() {
    super.onUserLeaveHint()
    if (
      Build.VERSION.SDK_INT in Build.VERSION_CODES.O until Build.VERSION_CODES.S &&
        isVideoPlayerActive &&
        isVideoCurrentlyPlaying
    ) {
      val params =
        PictureInPictureParams.Builder()
          .setAspectRatio(safePipRational(activeVideoWidth, activeVideoHeight))
          .build()
      enterPictureInPictureMode(params)
    }
  }

  override fun onPictureInPictureModeChanged(
    isInPictureInPictureMode: Boolean,
    newConfig: Configuration,
  ) {
    super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
    isInPipModeState.value = isInPictureInPictureMode
  }

  override fun onStop() {
    appContainer.playbackRepository.disconnect()
    super.onStop()
  }

  override fun onDestroy() {
    appContainer.adManager.release()
    super.onDestroy()
  }

  private fun updatePipParams() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val params =
        PictureInPictureParams.Builder()
          .setAspectRatio(safePipRational(activeVideoWidth, activeVideoHeight))
          .setAutoEnterEnabled(isVideoPlayerActive && isVideoCurrentlyPlaying)
          .build()
      setPictureInPictureParams(params)
    }
  }

  private fun safePipRational(width: Int, height: Int): Rational {
    val w = width.coerceAtLeast(1)
    val h = height.coerceAtLeast(1)
    val ratio = w.toFloat() / h.toFloat()
    return when {
      ratio > 2.39f -> Rational(239, 100)
      ratio < 0.42f -> Rational(42, 100)
      else -> Rational(w, h)
    }
  }
}
