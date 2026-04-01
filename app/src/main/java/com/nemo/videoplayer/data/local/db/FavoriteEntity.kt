package com.nemo.videoplayer.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for favorite videos.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val videoId: Long,
    val addedAt: Long = System.currentTimeMillis()
)
