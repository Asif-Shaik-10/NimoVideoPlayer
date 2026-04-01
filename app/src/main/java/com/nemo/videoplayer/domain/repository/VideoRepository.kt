package com.nemo.videoplayer.domain.repository

import com.nemo.videoplayer.domain.model.SortOrder
import com.nemo.videoplayer.domain.model.VideoFolder
import com.nemo.videoplayer.domain.model.VideoItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for video-related data operations.
 */
interface VideoRepository {
    fun getAllVideos(): Flow<List<VideoItem>>
    fun getVideosByFolder(folderPath: String): Flow<List<VideoItem>>
    fun searchVideos(query: String): Flow<List<VideoItem>>
    fun getFolders(): Flow<List<VideoFolder>>
    fun getRecentlyPlayed(): Flow<List<VideoItem>>
    fun getFavorites(): Flow<List<VideoItem>>
    suspend fun scanVideos()
    suspend fun addToFavorites(videoId: Long)
    suspend fun removeFromFavorites(videoId: Long)
    suspend fun isFavorite(videoId: Long): Boolean
    suspend fun savePlaybackPosition(videoId: Long, position: Long)
    suspend fun getPlaybackPosition(videoId: Long): Long
    suspend fun addToHistory(videoId: Long, position: Long)
    fun sortVideos(videos: List<VideoItem>, sortOrder: SortOrder): List<VideoItem>
}
