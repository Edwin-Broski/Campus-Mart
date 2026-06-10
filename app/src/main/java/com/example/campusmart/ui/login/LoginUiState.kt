package com.example.campusmart.ui.login

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    val isAdmin: Boolean = false,
    val adminLoginStatus: AdminLoginStatus = AdminLoginStatus.NONE
)

enum class AdminLoginStatus {
    NONE, SUCCESS, FAILED
}
