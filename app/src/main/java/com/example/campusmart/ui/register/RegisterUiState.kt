package com.example.campusmart.ui.register

import androidx.annotation.StringRes
import com.example.campusmart.data.model.Category

data class RegisterUiState(
    val selectedRole: Role = Role.BUYER,
    val fullName: String = "",
    val email: String = "",
    val contact: String = "",
    val password: String = "",
    val profilePhotoUri: String? = null,
    
    // Seller Specific Fields
    val instagramUsername: String = "",
    val twitterUsername: String = "",
    val whatsappNumber: String = "",
    val storeName: String = "",
    val storeDescription: String = "",
    val selectedCategory: String = "",
    val otherCategory: String = "",
    
    // Common/Location Fields
    val location: CampusLocation? = null,
    
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val showSuccessDialog: Boolean = false,
    
    @StringRes val fullNameErrorRes: Int? = null,
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null,
    @StringRes val contactErrorRes: Int? = null,
    @StringRes val whatsappErrorRes: Int? = null,
    
    val categories: List<Category> = emptyList(),

    // Password validation state
    val passwordRequirements: PasswordRequirements = PasswordRequirements()
) {
    val showOtherCategoryField: Boolean
        get() = selectedCategory == "Others"

    val isPasswordValid: Boolean
        get() = passwordRequirements.isAllMet()
}

data class PasswordRequirements(
    val isLengthMet: Boolean = false,
    val hasUppercase: Boolean = false,
    val hasLowercase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false
) {
    fun isAllMet() = isLengthMet && hasUppercase && hasLowercase && hasDigit && hasSpecialChar
}

enum class Role {
    BUYER, SELLER
}

enum class CampusLocation {
    MAIN_CAMPUS, KAMPALA_CAMPUS
}
