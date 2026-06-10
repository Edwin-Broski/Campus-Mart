package com.example.campusmart.ui.admin

import com.example.campusmart.data.model.SystemLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LogFilter(val displayName: String) {
    ALL("All Logs"),
    TODAY("Today"),
    PRODUCT_UPLOAD("Product Uploads"),
    USER_REGISTER("New Users"),
    LOGIN_FAIL("Failed Logins")
}

data class SystemLogsUiState(
    val logs: List<SystemLog> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedLogIds: Set<String> = emptySet(),
    val isMultiSelectMode: Boolean = false,
    val selectedFilter: LogFilter = LogFilter.ALL
) {
    val filteredLogs: List<SystemLog>
        get() {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val today = sdf.format(Date())
            
            return logs.filter { log ->
                // Apply Search Query
                val matchesSearch = log.message.contains(searchQuery, ignoreCase = true) ||
                        log.userEmail?.contains(searchQuery, ignoreCase = true) ?: false ||
                        log.eventType.contains(searchQuery, ignoreCase = true)
                
                if (!matchesSearch) return@filter false

                // Apply Filter
                when (selectedFilter) {
                    LogFilter.ALL -> true
                    LogFilter.TODAY -> log.createdAt?.startsWith(today) ?: false
                    LogFilter.PRODUCT_UPLOAD -> log.eventType == "PRODUCT_UPLOAD"
                    LogFilter.USER_REGISTER -> log.eventType == "USER_REGISTER"
                    LogFilter.LOGIN_FAIL -> log.eventType == "LOGIN_FAIL"
                }
            }
        }
}
