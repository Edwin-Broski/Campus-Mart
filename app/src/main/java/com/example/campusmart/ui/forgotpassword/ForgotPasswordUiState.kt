package com.example.campusmart.ui.forgotpassword

data class ForgotPasswordUiState(
    val email: String = "",
    val emailErrorRes: Int? = null,
    val isLoading: Boolean = false
)
