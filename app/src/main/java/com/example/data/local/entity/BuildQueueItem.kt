package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "build_queue")
data class BuildQueueItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val buildingName: String,
    val buildingType: String,
    val targetLevel: Int,
    val woodCost: Int,
    val clayCost: Int,
    val ironCost: Int,
    val durationSeconds: Int,
    val progress: Float = 0f,
    val status: Int = 0 // 0 = Pending, 1 = Upgrading, 2 = Completed
)
