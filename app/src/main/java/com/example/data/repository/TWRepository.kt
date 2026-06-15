package com.example.data.repository

import com.example.data.local.dao.BuildQueueDao
import com.example.data.local.dao.FarmTargetDao
import com.example.data.local.dao.LogEventDao
import com.example.data.local.entity.BuildQueueItem
import com.example.data.local.entity.FarmTarget
import com.example.data.local.entity.LogEvent
import kotlinx.coroutines.flow.Flow

class TWRepository(
    private val farmTargetDao: FarmTargetDao,
    private val buildQueueDao: BuildQueueDao,
    private val logEventDao: LogEventDao
) {
    val allTargets: Flow<List<FarmTarget>> = farmTargetDao.getAllTargets()
    val buildQueue: Flow<List<BuildQueueItem>> = buildQueueDao.getQueue()
    val recentLogs: Flow<List<LogEvent>> = logEventDao.getRecentLogs()

    suspend fun insertTarget(target: FarmTarget) {
        farmTargetDao.insertTarget(target)
    }

    suspend fun updateTarget(target: FarmTarget) {
        farmTargetDao.updateTarget(target)
    }

    suspend fun deleteTargetById(id: Int) {
        farmTargetDao.deleteTargetById(id)
    }

    suspend fun deleteAllTargets() {
        farmTargetDao.deleteAllTargets()
    }

    suspend fun insertQueueItem(item: BuildQueueItem) {
        buildQueueDao.insertQueueItem(item)
    }

    suspend fun updateQueueItem(item: BuildQueueItem) {
        buildQueueDao.updateQueueItem(item)
    }

    suspend fun deleteQueueItemById(id: Int) {
        buildQueueDao.deleteQueueItemById(id)
    }

    suspend fun clearQueue() {
        buildQueueDao.clearQueue()
    }

    suspend fun insertLog(log: LogEvent) {
        logEventDao.insertLog(log)
    }

    suspend fun clearLogs() {
        logEventDao.clearLogs()
    }
}
