package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.db.dao.CachedMediaDao
import com.example.data.local.db.dao.FavouriteMediaDao
import com.example.data.local.db.dao.MediaHistoryDao
import com.example.data.local.db.dao.PlaylistDao
import com.example.data.local.db.dao.QueueDao
import com.example.data.local.db.dao.StreamHistoryDao
import com.example.data.local.db.entity.CachedAudioEntity
import com.example.data.local.db.entity.CachedVideoEntity
import com.example.data.local.db.entity.FavouriteMediaEntity
import com.example.data.local.db.entity.MediaHistoryEntity
import com.example.data.local.db.entity.PlaylistEntity
import com.example.data.local.db.entity.PlaylistItemCrossRef
import com.example.data.local.db.entity.QueueItemEntity
import com.example.data.local.db.entity.StreamHistoryEntity

@Database(
  entities = [
    CachedAudioEntity::class,
    CachedVideoEntity::class,
    MediaHistoryEntity::class,
    FavouriteMediaEntity::class,
    PlaylistEntity::class,
    PlaylistItemCrossRef::class,
    QueueItemEntity::class,
    StreamHistoryEntity::class,
  ],
  version = 3,
  exportSchema = false,
)
abstract class PlayBoxDatabase : RoomDatabase() {
  abstract fun cachedMediaDao(): CachedMediaDao

  abstract fun mediaHistoryDao(): MediaHistoryDao

  abstract fun favouriteMediaDao(): FavouriteMediaDao

  abstract fun playlistDao(): PlaylistDao

  abstract fun queueDao(): QueueDao

  abstract fun streamHistoryDao(): StreamHistoryDao

  companion object {
    private const val DATABASE_NAME = "playbox.db"

    fun build(context: Context): PlayBoxDatabase =
      Room.databaseBuilder(
        context.applicationContext,
        PlayBoxDatabase::class.java,
        DATABASE_NAME,
      )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
  }
}
