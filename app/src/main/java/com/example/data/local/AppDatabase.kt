package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.BuildQueueDao
import com.example.data.local.dao.FarmTargetDao
import com.example.data.local.dao.LogEventDao
import com.example.data.local.entity.BuildQueueItem
import com.example.data.local.entity.FarmTarget
import com.example.data.local.entity.LogEvent

@Database(entities = [FarmTarget::class, BuildQueueItem::class, LogEvent::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun farmTargetDao(): FarmTargetDao
    abstract fun buildQueueDao(): BuildQueueDao
    abstract fun logEventDao(): LogEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tw_bot_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
