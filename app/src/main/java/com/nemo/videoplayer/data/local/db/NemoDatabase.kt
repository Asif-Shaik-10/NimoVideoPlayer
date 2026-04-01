package com.nemo.videoplayer.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database for Nemo Video Player.
 * Contains tables for videos, playback history, and favorites.
 */
@Database(
    entities = [VideoEntity::class, HistoryEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NemoDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun historyDao(): HistoryDao
    abstract fun favoriteDao(): FavoriteDao
}
