package com.example.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

enum class MediaPermissionStatus {
  GRANTED,
  PARTIAL,
  DENIED,
}

object MediaPermissionHelper {
  fun requiredMediaPermissions(): Array<String> =
    when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
        arrayOf(
          Manifest.permission.READ_MEDIA_AUDIO,
          Manifest.permission.READ_MEDIA_VIDEO,
          Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
        arrayOf(
          Manifest.permission.READ_MEDIA_AUDIO,
          Manifest.permission.READ_MEDIA_VIDEO,
        )
      else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

  fun optionalNotificationPermission(): String? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      Manifest.permission.POST_NOTIFICATIONS
    } else {
      null
    }

  fun hasAudioPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      isGranted(context, Manifest.permission.READ_MEDIA_AUDIO)
    } else {
      isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE)
    }

  fun hasFullVideoPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      isGranted(context, Manifest.permission.READ_MEDIA_VIDEO)
    } else {
      isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE)
    }

  fun hasVideoPermission(context: Context): Boolean =
    when {
      hasFullVideoPermission(context) -> true
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
        isGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
      else -> false
    }

  fun checkMediaPermissionStatus(context: Context): MediaPermissionStatus {
    val audio = hasAudioPermission(context)
    val fullVideo = hasFullVideoPermission(context)
    val anyVideo = hasVideoPermission(context)
    return when {
      audio && fullVideo -> MediaPermissionStatus.GRANTED
      audio || anyVideo -> MediaPermissionStatus.PARTIAL
      else -> MediaPermissionStatus.DENIED
    }
  }

  private fun isGranted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
