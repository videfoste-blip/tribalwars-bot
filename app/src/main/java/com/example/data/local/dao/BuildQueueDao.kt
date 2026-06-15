package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BuildQueueItem
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildQueueDao {
    @Query("SELECT * FROM build_queue ORDER BY id ASC")
    fun getQueue(): Flow<List<BuildQueueItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: BuildQueueItem)

    @Update
    suspend fun updateQueueItem(item: BuildQueueItem)

    @Query("DELETE FROM build_queue WHERE id = :id")
    suspend fun deleteQueueItemById(id: Int)

    @Query("DELETE FROM build_queue")
    suspend fun clearQueue()
}
