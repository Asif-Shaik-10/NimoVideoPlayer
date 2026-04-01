package com.nemo.videoplayer.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for playback history / resume tracking.
 */
@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val videoId: Long,
    val lastPosition: Long,
    val lastPlayed: Long = System.currentTimeMillis()
)
