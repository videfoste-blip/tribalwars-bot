package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farm_targets")
data class FarmTarget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val x: Int,
    val y: Int,
    val distance: Double,
    val template: String, // "A", "B", "C"
    val isEnabled: Boolean = true,
    val lastAttackTime: Long = 0,
    val lootsCount: Int = 0,
    val lastLootWood: Int = 0,
    val lastLootClay: Int = 0,
    val lastLootIron: Int = 0
)
