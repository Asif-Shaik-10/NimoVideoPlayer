package com.nemo.videoplayer.data.scanner

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.nemo.videoplayer.data.local.db.VideoEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Scans device storage for video files using MediaStore API.
 * Compatible with Android 10+ scoped storage.
 */
@Singleton
class MediaScanner @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * Queries MediaStore for all video files on the device.
     * Returns a list of VideoEntity objects ready for Room insertion.
     */
    suspend fun scanVideos(): List<VideoEntity> = withContext(Dispatchers.IO) {
        val videos = mutableListOf<VideoEntity>()

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.RESOLUTION,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )

        val sortOrder = "${MediaStore.Video.Media.DATE_MODIFIED} DESC"

        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val resolutionColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION)
            val bucketNameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                try {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn) ?: "Unknown"
                    val path = cursor.getString(dataColumn) ?: continue
                    val duration = cursor.getLong(durationColumn)
                    val size = cursor.getLong(sizeColumn)
                    val dateModified = cursor.getLong(dateColumn)
                    val mimeType = cursor.getString(mimeColumn) ?: "video/mp4"
                    val resolution = cursor.getString(resolutionColumn) ?: ""
                    val bucketName = cursor.getString(bucketNameColumn) ?: "Internal Storage"

                    // Relaxed filters: show all files that look like videos
                    if (size < 100) continue 

                    val file = File(path)
                    val folderPath = file.parent ?: continue

                    videos.add(
                        VideoEntity(
                            id = id,
                            title = name.substringBeforeLast('.'),
                            path = path,
                            duration = duration,
                            size = size,
                            dateModified = dateModified,
                            folderName = bucketName,
                            folderPath = folderPath,
                            mimeType = mimeType,
                            resolution = resolution
                        )
                    )
                } catch (e: Exception) {
                    continue
                }
            }
        }

        videos
    }

    fun getThumbnailUri(videoId: Long): String {
        return ContentUris.withAppendedId(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            videoId
        ).toString()
    }
}
