package com.example.campusmart.ui.buyer

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.User
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class BuyerProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest
    private val storage = SupabaseModule.client.storage

    private val _uiState = MutableStateFlow(BuyerProfileUiState())
    val uiState: StateFlow<BuyerProfileUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val currentUser = auth.currentUserOrNull() ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val user = postgrest["users"]
                    .select(Columns.ALL) { filter { eq("user_id", currentUser.id) } }
                    .decodeSingleOrNull<User>()

                val cartItems = postgrest["cart"]
                    .select(Columns.ALL) {
                        filter { eq("user_id", currentUser.id) }
                    }
                    .decodeList<com.example.campusmart.data.model.CartItem>()

                _uiState.update { it.copy(
                    user = user,
                    cartItemCount = cartItems.size,
                    profilePhotoUri = user?.profilePhoto,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                Log.e("BuyerProfileVM", "Load failed", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Failed to load profile")
            }
        }
    }

    fun onEditFieldClick(field: EditField, initialValue: String) {
        _uiState.update { it.copy(
            showEditDialog = true,
            editField = field,
            editValue = initialValue
        ) }
    }

    fun onEditValueChange(newValue: String) {
        _uiState.update { it.copy(editValue = newValue) }
    }

    fun dismissEditDialog() {
        _uiState.update { it.copy(showEditDialog = false, editField = null, editValue = "") }
    }

    fun togglePasswordDialog(show: Boolean) {
        _uiState.update { it.copy(
            showPasswordDialog = show,
            currentPassword = "",
            newPassword = ""
        ) }
    }

    fun onCurrentPasswordChange(value: String) {
        _uiState.update { it.copy(currentPassword = value) }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { it.copy(newPassword = value) }
    }

    fun changePassword() {
        val state = _uiState.value
        val email = auth.currentUserOrNull()?.email ?: return
        
        if (state.currentPassword.isBlank() || state.newPassword.length < 6) {
            viewModelScope.launch { _messages.emit("Please enter valid passwords (min 6 chars)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isChangingPassword = true) }
            try {
                // Explicitly specify types to fix inference issues in Supabase 3.x
                auth.signInWith<Email.Config, UserInfo, Email>(Email) {
                    this.email = email
                    this.password = state.currentPassword
                }

                // Verification passed. Update to new password.
                auth.updateUser {
                    password = state.newPassword
                }

                _messages.emit("Password changed successfully!")
                togglePasswordDialog(false)
            } catch (e: Exception) {
                Log.e("BuyerProfileVM", "Password change failed", e)
                _messages.emit("Verification failed: Check your current password")
            } finally {
                _uiState.update { it.copy(isChangingPassword = false) }
            }
        }
    }

    fun contactAdmin() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("mugisha2edwin@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Campus Mart Support Request - Buyer")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            viewModelScope.launch { _messages.emit("Could not open email app") }
        }
    }

    fun toggleLogoutDialog(show: Boolean) {
        _uiState.update { it.copy(showLogoutDialog = show) }
    }

    fun saveFieldChange() {
        val state = _uiState.value
        val userId = auth.currentUserOrNull()?.id ?: return
        val field = state.editField ?: return
        val newValue = state.editValue

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val columnName = when (field) {
                    EditField.EMAIL -> "email"
                    EditField.PHONE -> "phone_number"
                    EditField.CAMPUS -> "campus_location"
                }

                val metadataKey = when (field) {
                    EditField.EMAIL -> "email"
                    EditField.PHONE -> "phone_number"
                    EditField.CAMPUS -> "campus_location"
                }
                
                // 1. Update Database
                postgrest["users"].update(
                    buildJsonObject { put(columnName, newValue) }
                ) { filter { eq("user_id", userId) } }

                // 2. Update Auth Metadata
                auth.updateUser {
                    data = buildJsonObject { put(metadataKey, newValue) }
                }

                _messages.emit("Profile updated successfully")
                dismissEditDialog()
                loadProfile()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Update failed: ${e.message}")
            }
        }
    }

    fun onPhotoSelected(uriString: String?) {
        if (uriString == null) return
        val userId = auth.currentUserOrNull()?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val inputStream = getApplication<Application>().contentResolver.openInputStream(Uri.parse(uriString))
                val bytes = inputStream?.use { it.readBytes() } ?: throw Exception("Could not read image")
                
                val fileName = "profiles/${UUID.randomUUID()}.jpg"
                val bucket = storage["products"]
                bucket.upload(fileName, bytes) { upsert = true }
                val publicUrl = bucket.publicUrl(fileName)

                // 1. Update Database
                postgrest["users"].update(
                    buildJsonObject { put("profile_photo", publicUrl) }
                ) { filter { eq("user_id", userId) } }

                // 2. Update Auth Metadata to prevent Healing Logic from overwriting with old local URI
                auth.updateUser {
                    data = buildJsonObject { put("profile_photo", publicUrl) }
                }

                _messages.emit("Photo updated!")
                loadProfile()
            } catch (e: Exception) {
                Log.e("BuyerProfileVM", "Photo upload failed", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Failed to upload photo")
            }
        }
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                auth.signOut()
                onLogoutSuccess()
            } catch (e: Exception) {
                _messages.emit("Logout failed")
            }
        }
    }
}
