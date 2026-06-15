package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.FarmTarget
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmTargetDao {
    @Query("SELECT * FROM farm_targets ORDER BY id DESC")
    fun getAllTargets(): Flow<List<FarmTarget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: FarmTarget)

    @Update
    suspend fun updateTarget(target: FarmTarget)

    @Query("DELETE FROM farm_targets WHERE id = :id")
    suspend fun deleteTargetById(id: Int)

    @Query("DELETE FROM farm_targets")
    suspend fun deleteAllTargets()
}
