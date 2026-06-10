package com.example.campusmart.data.repository

import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.SystemLog
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemLogRepositoryImpl : SystemLogRepository {

    private val postgrest = SupabaseModule.client.postgrest

    override suspend fun logEvent(log: SystemLog) {
        withContext(Dispatchers.IO) {
            try {
                postgrest["system_logs"].insert(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override suspend fun getAllLogs(): Result<List<SystemLog>> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["system_logs"]
                .select(Columns.ALL) {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<SystemLog>()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteLog(logId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["system_logs"].delete {
                filter {
                    eq("id", logId)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteLogs(logIds: List<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["system_logs"].delete {
                filter {
                    isIn("id", logIds)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAllLogs(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["system_logs"].delete {
                filter {
                    neq("id", "00000000-0000-0000-0000-000000000000")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
