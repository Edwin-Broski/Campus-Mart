package com.example.campusmart.ui.register

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.R
import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User
import com.example.campusmart.data.repository.AuthRepository
import com.example.campusmart.data.repository.AuthRepositoryImpl
import com.example.campusmart.data.repository.CategoryRepository
import com.example.campusmart.data.repository.CategoryRepositoryImpl
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { categories ->
                val baseCategories = categories.toMutableList()
                if (baseCategories.none { it.name.equals("Others", ignoreCase = true) }) {
                    baseCategories.add(Category(name = "Others", iconUrl = ""))
                }
                _uiState.update { it.copy(categories = baseCategories) }
            }.onFailure { e ->
                _messages.emit("Failed to load categories: ${e.message}")
                _uiState.update { it.copy(categories = listOf(Category(name = "Others", iconUrl = ""))) }
            }
        }
    }

    fun onRoleChange(role: Role) {
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun onFullNameChange(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, fullNameErrorRes = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailErrorRes = null) }
    }

    fun onContactChange(contact: String) {
        _uiState.update { it.copy(contact = contact, contactErrorRes = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { state ->
            val requirements = PasswordRequirements(
                isLengthMet = password.length >= 8,
                hasUppercase = password.any { it.isUpperCase() },
                hasLowercase = password.any { it.isLowerCase() },
                hasDigit = password.any { it.isDigit() },
                hasSpecialChar = password.any { !it.isLetterOrDigit() }
            )
            state.copy(
                password = password,
                passwordErrorRes = null,
                passwordRequirements = requirements
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onInstagramUsernameChange(username: String) {
        _uiState.update { it.copy(instagramUsername = username) }
    }

    fun onTwitterUsernameChange(username: String) {
        _uiState.update { it.copy(twitterUsername = username) }
    }

    fun onWhatsappNumberChange(number: String) {
        _uiState.update { it.copy(whatsappNumber = number, whatsappErrorRes = null) }
    }

    fun onStoreNameChange(name: String) {
        _uiState.update { it.copy(storeName = name) }
    }

    fun onStoreDescriptionChange(description: String) {
        _uiState.update { it.copy(storeDescription = description) }
    }

    fun onCategoryChange(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onOtherCategoryChange(otherCategory: String) {
        _uiState.update { it.copy(otherCategory = otherCategory) }
    }

    fun onLocationChange(location: CampusLocation) {
        _uiState.update { it.copy(location = location) }
    }

    fun onPhotoSelected(uri: String?) {
        _uiState.update { it.copy(profilePhotoUri = uri) }
    }

    private fun getBytesFromUri(uriString: String?): ByteArray? {
        if (uriString == null || !uriString.startsWith("content://")) return null
        return try {
            val contentResolver = getApplication<Application>().contentResolver
            contentResolver.openInputStream(Uri.parse(uriString))?.use { it.readBytes() }
        } catch (e: Exception) {
            Log.e("RegisterVM", "Failed to read bytes from URI", e)
            null
        }
    }

    fun dismissSuccessDialog() {
        _uiState.update { it.copy(showSuccessDialog = false) }
    }

    fun onRegisterClick() {
        val state = _uiState.value
        
        if (state.email.isBlank() || state.password.isBlank() || state.fullName.isBlank() || state.contact.isBlank()) {
            viewModelScope.launch { _messages.emit("Please fill all required fields") }
            return
        }

        if (!state.contact.startsWith("256")) {
            _uiState.update { it.copy(contactErrorRes = R.string.error_phone_must_start_with_256) }
            return
        }

        if (!state.isPasswordValid) {
            viewModelScope.launch { _messages.emit("Password does not meet requirements") }
            return
        }

        val location = state.location
        if (location == null) {
            viewModelScope.launch { _messages.emit("Please select your campus location") }
            return
        }

        if (state.selectedRole == Role.SELLER) {
            if (state.storeName.isBlank()) {
                viewModelScope.launch { _messages.emit("Store name is required") }
                return
            }
            if (state.selectedCategory.isBlank()) {
                viewModelScope.launch { _messages.emit("Please select a category") }
                return
            }
            if (state.selectedCategory == "Others" && state.otherCategory.isBlank()) {
                viewModelScope.launch { _messages.emit("Please specify the other category") }
                return
            }
            if (state.whatsappNumber.isBlank()) {
                _uiState.update { it.copy(whatsappErrorRes = R.string.error_whatsapp_required) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // 1. Check uniqueness
            val emailExists = authRepository.checkEmailExists(state.email).getOrElse { false }
            if (emailExists) {
                _uiState.update { it.copy(isLoading = false, emailErrorRes = R.string.error_email_already_exists) }
                return@launch
            }

            val phoneExists = authRepository.checkPhoneExists(state.contact).getOrElse { false }
            if (phoneExists) {
                _uiState.update { it.copy(isLoading = false, contactErrorRes = R.string.error_phone_already_exists) }
                return@launch
            }

            // 2. Prepare Data
            val user = User(
                email = state.email,
                fullName = state.fullName,
                campusLocation = when(location) {
                    CampusLocation.MAIN_CAMPUS -> "Main Campus"
                    CampusLocation.KAMPALA_CAMPUS -> "Kampala Campus"
                },
                phoneNumber = state.contact,
                profilePhoto = state.profilePhotoUri,
                role = state.selectedRole.name.lowercase()
            )

            val seller = if (state.selectedRole == Role.SELLER) {
                Seller(
                    userId = "", 
                    storeName = state.storeName,
                    storeDescription = if (state.storeDescription.isNotBlank()) state.storeDescription else null,
                    category = if (state.selectedCategory == "Others") state.otherCategory else state.selectedCategory,
                    whatsappNumber = state.whatsappNumber,
                    instagramHandle = if (state.instagramUsername.isNotBlank()) state.instagramUsername else null,
                    twitterHandle = if (state.twitterUsername.isNotBlank()) state.twitterUsername else null
                )
            } else null

            val imageBytes = getBytesFromUri(state.profilePhotoUri)

            // 3. Trigger Signup
            val result = authRepository.signUp(user, state.password, seller, imageBytes)
            
            _uiState.update { it.copy(isLoading = false) }
            
            result.onSuccess {
                _uiState.update { it.copy(showSuccessDialog = true) }
            }.onFailure { e ->
                _messages.emit(e.message ?: "Registration failed")
            }
        }
    }
}
