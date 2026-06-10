package com.example.campusmart.ui.admin

data class AdminDashboardUiState(
    val totalUsers: Int = 0,
    val activeSellers: Int = 0,
    val activeBuyers: Int = 0,
    val newAccountsToday: Int = 0,
    val recentNewAccounts: List<RecentAccount> = emptyList(),
    val isLoading: Boolean = false,
    val selectedPeriod: TimePeriod = TimePeriod.TODAY,
    val showLogoutDialog: Boolean = false
)

data class RecentAccount(
    val userId: String,
    val fullName: String,
    val role: String,
    val email: String,
    val createdAt: String
)

enum class TimePeriod {
    TODAY, WEEK, MONTH
}
