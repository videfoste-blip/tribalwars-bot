package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.LogEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface LogEventDao {
    @Query("SELECT * FROM log_events ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<LogEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEvent)

    @Query("DELETE FROM log_events")
    suspend fun clearLogs()
}
