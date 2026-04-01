package com.nemo.videoplayer.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {

    @Query("SELECT * FROM videos ORDER BY title ASC")
    fun getAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE folderPath = :folderPath ORDER BY title ASC")
    fun getVideosByFolder(folderPath: String): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE title LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchVideos(query: String): Flow<List<VideoEntity>>

    @Query("SELECT DISTINCT folderName, folderPath FROM videos")
    suspend fun getFolderPaths(): List<FolderInfo>

    @Query("SELECT COUNT(*) FROM videos WHERE folderPath = :folderPath")
    suspend fun getVideoCountInFolder(folderPath: String): Int

    @Query("SELECT SUM(size) FROM videos WHERE folderPath = :folderPath")
    suspend fun getTotalSizeInFolder(folderPath: String): Long

    @Query("SELECT path FROM videos WHERE folderPath = :folderPath LIMIT 1")
    suspend fun getFirstVideoPathInFolder(folderPath: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(videos: List<VideoEntity>)

    @Query("DELETE FROM videos")
    suspend fun deleteAll()

    @Query("SELECT * FROM videos WHERE id = :id")
    suspend fun getVideoById(id: Long): VideoEntity?
}

data class FolderInfo(
    val folderName: String,
    val folderPath: String
)
