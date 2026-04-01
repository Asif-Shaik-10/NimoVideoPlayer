package com.nemo.videoplayer.data.repository

import android.content.ContentUris
import android.provider.MediaStore
import com.nemo.videoplayer.data.local.db.*
import com.nemo.videoplayer.data.scanner.MediaScanner
import com.nemo.videoplayer.domain.model.SortOrder
import com.nemo.videoplayer.domain.model.VideoFolder
import com.nemo.videoplayer.domain.model.VideoItem
import com.nemo.videoplayer.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    private val videoDao: VideoDao,
    private val historyDao: HistoryDao,
    private val favoriteDao: FavoriteDao,
    private val mediaScanner: MediaScanner
) : VideoRepository {

    override fun getAllVideos(): Flow<List<VideoItem>> {
        return videoDao.getAllVideos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getVideosByFolder(folderPath: String): Flow<List<VideoItem>> {
        return videoDao.getVideosByFolder(folderPath).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun searchVideos(query: String): Flow<List<VideoItem>> {
        return videoDao.searchVideos(query).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getFolders(): Flow<List<VideoFolder>> {
        return videoDao.getAllVideos().map { videos ->
            videos.groupBy { it.folderPath }.map { (path, folderVideos) ->
                val first = folderVideos.first()
                VideoFolder(
                    name = first.folderName,
                    path = path,
                    videoCount = folderVideos.size,
                    totalSize = folderVideos.sumOf { it.size },
                    thumbnailUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        first.id
                    ).toString()
                )
            }.sortedBy { it.name }
        }
    }

    override fun getRecentlyPlayed(): Flow<List<VideoItem>> {
        return combine(
            historyDao.getRecent(20),
            videoDao.getAllVideos()
        ) { history, videos ->
            val videoMap = videos.associateBy { it.id }
            history.mapNotNull { h -> videoMap[h.videoId]?.toDomainModel() }
        }
    }

    override fun getFavorites(): Flow<List<VideoItem>> {
        return combine(
            favoriteDao.getAll(),
            videoDao.getAllVideos()
        ) { favorites, videos ->
            val videoMap = videos.associateBy { it.id }
            favorites.mapNotNull { f -> videoMap[f.videoId]?.toDomainModel() }
        }
    }

    override suspend fun scanVideos() {
        val videos = mediaScanner.scanVideos()
        videoDao.deleteAll()
        videoDao.insertAll(videos)
    }

    override suspend fun addToFavorites(videoId: Long) {
        favoriteDao.insert(FavoriteEntity(videoId = videoId))
    }

    override suspend fun removeFromFavorites(videoId: Long) {
        favoriteDao.delete(videoId)
    }

    override suspend fun isFavorite(videoId: Long): Boolean {
        return favoriteDao.isFavorite(videoId)
    }

    override suspend fun savePlaybackPosition(videoId: Long, position: Long) {
        historyDao.insert(HistoryEntity(videoId = videoId, lastPosition = position))
    }

    override suspend fun getPlaybackPosition(videoId: Long): Long {
        return historyDao.getPosition(videoId) ?: 0L
    }

    override suspend fun addToHistory(videoId: Long, position: Long) {
        historyDao.insert(
            HistoryEntity(
                videoId = videoId,
                lastPosition = position,
                lastPlayed = System.currentTimeMillis()
            )
        )
    }

    override fun sortVideos(videos: List<VideoItem>, sortOrder: SortOrder): List<VideoItem> {
        return when (sortOrder) {
            SortOrder.NAME_ASC -> videos.sortedBy { it.title.lowercase() }
            SortOrder.NAME_DESC -> videos.sortedByDescending { it.title.lowercase() }
            SortOrder.DATE_NEWEST -> videos.sortedByDescending { it.dateModified }
            SortOrder.DATE_OLDEST -> videos.sortedBy { it.dateModified }
            SortOrder.SIZE_LARGEST -> videos.sortedByDescending { it.size }
            SortOrder.SIZE_SMALLEST -> videos.sortedBy { it.size }
            SortOrder.DURATION_LONGEST -> videos.sortedByDescending { it.duration }
            SortOrder.DURATION_SHORTEST -> videos.sortedBy { it.duration }
        }
    }

    private fun VideoEntity.toDomainModel(): VideoItem {
        return VideoItem(
            id = id,
            title = title,
            path = path,
            duration = duration,
            size = size,
            dateModified = dateModified,
            folderName = folderName,
            folderPath = folderPath,
            mimeType = mimeType,
            resolution = resolution,
            thumbnailUri = ContentUris.withAppendedId(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                id
            ).toString()
        )
    }
}
