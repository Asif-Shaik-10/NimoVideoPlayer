package com.nemo.videoplayer.ui.videos

import android.app.Application
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nemo.videoplayer.domain.model.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class VideosViewModel(application: Application) : AndroidViewModel(application) {

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos

    // ✅ Dummy states to avoid red errors
    private val _isGridView = MutableStateFlow(false)
    val isGridView: StateFlow<Boolean> = _isGridView

    private val _favoriteIds = MutableStateFlow<Set<Long>>(emptySet())
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds

    fun toggleGridView() {
        _isGridView.value = !_isGridView.value
    }

    fun toggleFavorite(id: Long) {
        _favoriteIds.value =
            if (_favoriteIds.value.contains(id)) {
                _favoriteIds.value - id
            } else {
                _favoriteIds.value + id
            }
    }

    fun loadVideos() {
        viewModelScope.launch {
            val videoList = mutableListOf<VideoItem>()

            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE
            )

            val cursor = getApplication<Application>().contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )

            cursor?.use {
                val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val pathColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateModifiedColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
                val bucketColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val mimeTypeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)

                while (it.moveToNext()) {
                    val id = it.getLong(idColumn)
                    val name = it.getString(nameColumn) ?: "Unknown"
                    val path = it.getString(pathColumn) ?: ""
                    val duration = it.getLong(durationColumn)
                    val size = it.getLong(sizeColumn)
                    val dateModified = it.getLong(dateModifiedColumn)
                    val folderName = it.getString(bucketColumn) ?: "Internal"
                    val mimeType = it.getString(mimeTypeColumn) ?: "video/*"
                    
                    val folderPath = try {
                        File(path).parent ?: ""
                    } catch (e: Exception) {
                        ""
                    }

                    videoList.add(
                        VideoItem(
                            id = id,
                            title = name,
                            path = path,
                            duration = duration,
                            size = size,
                            dateModified = dateModified,
                            folderName = folderName,
                            folderPath = folderPath,
                            mimeType = mimeType
                        )
                    )
                }
            }

            _videos.value = videoList
        }
    }
}