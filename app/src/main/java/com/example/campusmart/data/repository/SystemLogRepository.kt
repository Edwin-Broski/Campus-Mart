package com.example.campusmart.data.repository

import com.example.campusmart.data.model.SystemLog

interface SystemLogRepository {
    suspend fun logEvent(log: SystemLog)
    suspend fun getAllLogs(): Result<List<SystemLog>>
    suspend fun deleteLog(logId: String): Result<Unit>
    suspend fun deleteLogs(logIds: List<String>): Result<Unit>
    suspend fun deleteAllLogs(): Result<Unit>
}
