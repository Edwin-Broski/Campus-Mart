package com.example.campusmart.ui.forgotpassword

data class VerifyResetCodeUiState(
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val codeErrorRes: Int? = null,
    val passwordErrorRes: Int? = null,
    val confirmPasswordErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val email: String = ""
)
