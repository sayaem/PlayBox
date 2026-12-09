package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object HomeRoute

@Serializable data object MusicRoute

@Serializable data object StreamRoute

@Serializable data object SearchRoute

@Serializable data object SettingsRoute

@Serializable
data class CollectionDetailRoute(
  val kind: String,
  val key: String,
  val title: String,
)

@Serializable
data class VideoPlayerRoute(
  val videoId: Long,
  val contentUri: String,
  val title: String,
  val folderName: String,
  val startPositionMs: Long = 0L,
  val durationMs: Long = 0L,
  val isStream: Boolean = false,
)
