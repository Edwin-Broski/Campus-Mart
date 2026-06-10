package com.example.campusmart.ui.admin

data class Admin2FAUiState(
    val isLoading: Boolean = false,
    val verificationCode: String = "",
    val adminEmail: String = "",
    val errorMessage: String? = null,
    val canResend: Boolean = false,
    val resendCooldown: Int = 0, // seconds
    val isCodeSent: Boolean = false, // Track if we should navigate to 2FA screen
    val isVerified: Boolean = false  // Track if 2FA passed
)
