package com.example.campusmart.ui.seller

import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User

data class SellerProfileUiState(
    val user: User? = null,
    val seller: Seller? = null,
    val isLoading: Boolean = false,
    
    // Editable fields
    val storeName: String = "",
    val tagline: String = "",
    val storeDescription: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val campusLocation: String = "",
    val instagramHandle: String = "",
    val twitterHandle: String = "",
    val whatsappNumber: String = "",
    val profilePhoto: String? = null,

    // Password Dialog State
    val showPasswordDialog: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val isChangingPassword: Boolean = false,

    val showLogoutDialog: Boolean = false
)
