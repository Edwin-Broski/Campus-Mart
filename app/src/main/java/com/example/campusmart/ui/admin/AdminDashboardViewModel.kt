package com.example.campusmart.ui.admin

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.User
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
private data class DashboardResponse(
    val stats: Stats,
    @SerialName("recent_accounts") val recentAccounts: List<AccountJson>? = null
)

@Serializable
private data class Stats(
    @SerialName("total_users") val totalUsers: Int,
    @SerialName("active_sellers") val activeSellers: Int,
    @SerialName("active_buyers") val activeBuyers: Int,
    @SerialName("new_today") val newToday: Int
)

@Serializable
private data class AccountJson(
    @SerialName("user_id") val userId: String,
    @SerialName("full_name") val fullName: String? = null,
    val role: String,
    val email: String,
    @SerialName("join_date") val joinDate: String? = null
)

class AdminDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Call the secure RPC function to get all data at once
                val response = postgrest.rpc("get_admin_dashboard_data")
                    .decodeAs<DashboardResponse>()

                _uiState.update { it.copy(
                    totalUsers = response.stats.totalUsers,
                    activeSellers = response.stats.activeSellers,
                    activeBuyers = response.stats.activeBuyers,
                    newAccountsToday = response.stats.newToday,
                    recentNewAccounts = response.recentAccounts?.map { acc ->
                        RecentAccount(
                            userId = acc.userId,
                            fullName = acc.fullName ?: "Anonymous",
                            role = acc.role.replaceFirstChar { it.uppercase() },
                            email = acc.email,
                            createdAt = acc.joinDate?.take(10) ?: "Today"
                        )
                    } ?: emptyList(),
                    isLoading = false
                ) }
            } catch (e: Exception) {
                Log.e("AdminVM", "Failed to sync dashboard", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Update failed: Check your database RPC function.")
            }
        }
    }

    fun toggleLogoutDialog(show: Boolean) {
        _uiState.update { it.copy(showLogoutDialog = show) }
    }

    fun onPeriodChanged(period: TimePeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadDashboardData()
    }

    fun refreshData() {
        loadDashboardData()
    }
}
