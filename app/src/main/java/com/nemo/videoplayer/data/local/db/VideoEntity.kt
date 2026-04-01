package com.nemo.videoplayer.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a video file discovered on the device.
 */
@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val path: String,
    val duration: Long,
    val size: Long,
    val dateModified: Long,
    val folderName: String,
    val folderPath: String,
    val mimeType: String,
    val resolution: String = ""
)
