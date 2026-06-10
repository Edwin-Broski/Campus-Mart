package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.User

data class BuyerProfileUiState(
    val user: User? = null,
    val cartItemCount: Int = 0,
    val notificationCount: Int = 0,
    val isLoading: Boolean = false,
    val profilePhotoUri: String? = null,
    
    // Edit Dialog State
    val showEditDialog: Boolean = false,
    val editField: EditField? = null,
    val editValue: String = "",

    // Password Dialog State
    val showPasswordDialog: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val isChangingPassword: Boolean = false,

    val showLogoutDialog: Boolean = false
)

enum class EditField {
    EMAIL, PHONE, CAMPUS
}
