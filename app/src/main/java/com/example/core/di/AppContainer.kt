package com.example.core.di

import android.content.Context
import com.example.ads.PlayBoxAdManager
import com.example.core.common.AppErrorHandler
import com.example.core.network.ConnectivityMonitor
import com.example.data.local.datastore.PlayBoxPreferencesDataSource
import com.example.data.local.db.PlayBoxDatabase
import com.example.data.mediastore.AndroidMediaStoreDataSource
import com.example.data.mediastore.MediaStoreDataSource
import com.example.data.repository.MediaLibraryRepositoryImpl
import com.example.data.repository.UserPreferencesRepositoryImpl
import com.example.domain.repository.MediaLibraryRepository
import com.example.domain.repository.PlaybackRepository
import com.example.domain.repository.UserPreferencesRepository
import com.example.media.audio.AudioEngineBridge
import com.example.media.controller.PlaybackControllerManager

class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  val errorHandler = AppErrorHandler()
  val connectivityMonitor = ConnectivityMonitor(appContext)
  val audioEngineBridge = AudioEngineBridge()
  val adManager by lazy { PlayBoxAdManager(appContext, connectivityMonitor) }

  val database: PlayBoxDatabase by lazy { PlayBoxDatabase.build(appContext) }

  private val preferencesDataSource by lazy { PlayBoxPreferencesDataSource(appContext) }
  private val mediaStoreDataSource: MediaStoreDataSource by lazy {
    AndroidMediaStoreDataSource(appContext)
  }

  val userPreferencesRepository: UserPreferencesRepository by lazy {
    UserPreferencesRepositoryImpl(preferencesDataSource)
  }

  val mediaLibraryRepository: MediaLibraryRepository by lazy {
    MediaLibraryRepositoryImpl(
      context = appContext,
      mediaStoreDataSource = mediaStoreDataSource,
      cachedMediaDao = database.cachedMediaDao(),
      mediaHistoryDao = database.mediaHistoryDao(),
      favouriteMediaDao = database.favouriteMediaDao(),
      playlistDao = database.playlistDao(),
      streamHistoryDao = database.streamHistoryDao(),
      preferencesDataSource = preferencesDataSource,
      errorHandler = errorHandler,
    )
  }

  val playbackRepository: PlaybackRepository by lazy {
    PlaybackControllerManager(
      context = appContext,
      queueDao = database.queueDao(),
      mediaHistoryDao = database.mediaHistoryDao(),
      preferencesDataSource = preferencesDataSource,
      audioEngineBridge = audioEngineBridge,
      errorHandler = errorHandler,
    )
  }
}
