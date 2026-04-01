package com.nemo.videoplayer.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history ORDER BY lastPlayed DESC")
    fun getAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history ORDER BY lastPlayed DESC LIMIT :limit")
    fun getRecent(limit: Int = 20): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: HistoryEntity)

    @Query("SELECT lastPosition FROM history WHERE videoId = :videoId")
    suspend fun getPosition(videoId: Long): Long?

    @Query("DELETE FROM history WHERE videoId = :videoId")
    suspend fun delete(videoId: Long)

    @Query("DELETE FROM history")
    suspend fun deleteAll()
}
