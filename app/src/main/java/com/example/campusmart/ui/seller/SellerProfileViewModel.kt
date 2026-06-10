package com.example.campusmart.ui.seller

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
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

class SellerProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SellerProfileUiState())
    val uiState: StateFlow<SellerProfileUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest
    private val storage = SupabaseModule.client.storage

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
                    .decodeSingle<User>()

                val seller = postgrest["sellers"]
                    .select(Columns.ALL) { filter { eq("user_id", currentUser.id) } }
                    .decodeSingleOrNull<Seller>()

                _uiState.update { it.copy(
                    user = user,
                    seller = seller,
                    storeName = seller?.storeName ?: "",
                    tagline = seller?.tagline ?: "",
                    storeDescription = seller?.storeDescription ?: "",
                    email = user.email,
                    phoneNumber = user.phoneNumber ?: "",
                    campusLocation = user.campusLocation ?: "",
                    instagramHandle = seller?.instagramHandle ?: "",
                    twitterHandle = seller?.twitterHandle ?: "",
                    whatsappNumber = seller?.whatsappNumber ?: "",
                    profilePhoto = user.profilePhoto,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                Log.e("ProfileVM", "Load failed", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Failed to load profile")
            }
        }
    }

    fun onStoreNameChange(value: String) = _uiState.update { it.copy(storeName = value) }
    fun onTaglineChange(value: String) = _uiState.update { it.copy(tagline = value) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(storeDescription = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phoneNumber = value) }
    fun onInstagramChange(value: String) = _uiState.update { it.copy(instagramHandle = value) }
    fun onTwitterChange(value: String) = _uiState.update { it.copy(twitterHandle = value) }
    fun onWhatsappChange(value: String) = _uiState.update { it.copy(whatsappNumber = value) }
    
    fun onPhotoSelected(uri: String?) = _uiState.update { it.copy(profilePhoto = uri) }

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
                auth.signInWith(Email) {
                    this.email = email
                    this.password = state.currentPassword
                }

                auth.updateUser {
                    password = state.newPassword
                }

                _messages.emit("Password changed successfully!")
                togglePasswordDialog(false)
            } catch (e: Exception) {
                Log.e("SellerProfileVM", "Password change failed", e)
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
            putExtra(Intent.EXTRA_SUBJECT, "Campus Mart Support Request - Seller")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            viewModelScope.launch { _messages.emit("Could not open email app") }
        }
    }

    private suspend fun uploadProfilePhoto(uriString: String): String {
        val bytes = getApplication<Application>().contentResolver.openInputStream(Uri.parse(uriString))?.use { it.readBytes() }
            ?: throw Exception("Could not read image data")
        
        val fileName = "profiles/${UUID.randomUUID()}.jpg"
        val bucket = storage["products"]
        bucket.upload(fileName, bytes) { upsert = true }
        return bucket.publicUrl(fileName)
    }

    fun saveChanges() {
        val state = _uiState.value
        val userId = auth.currentUserOrNull()?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                var finalPhotoUrl = state.profilePhoto
                val localPhotoUri = state.profilePhoto
                if (localPhotoUri != null && localPhotoUri.startsWith("content://")) {
                    finalPhotoUrl = uploadProfilePhoto(localPhotoUri)
                }

                // 1. Update Database (public tables)
                postgrest["users"].update(
                    buildJsonObject { 
                        put("phone_number", state.phoneNumber)
                        put("profile_photo", finalPhotoUrl ?: "")
                    }
                ) { filter { eq("user_id", userId) } }

                postgrest["sellers"].update(
                    buildJsonObject {
                        put("store_name", state.storeName)
                        put("tagline", state.tagline)
                        put("store_description", state.storeDescription)
                        put("whatsapp_number", state.whatsappNumber)
                        put("instagram_handle", state.instagramHandle)
                        put("twitter_handle", state.twitterHandle)
                    }
                ) { filter { eq("user_id", userId) } }

                // 2. CRITICAL: Update Auth Metadata to prevent stale data from overwriting DB
                auth.updateUser {
                    data = buildJsonObject {
                        put("phone_number", state.phoneNumber)
                        put("profile_photo", finalPhotoUrl ?: "")
                        put("store_name", state.storeName)
                        put("tagline", state.tagline)
                        put("store_description", state.storeDescription)
                        put("whatsapp_number", state.whatsappNumber)
                        put("instagram_handle", state.instagramHandle)
                        put("twitter_handle", state.twitterHandle)
                    }
                }

                _messages.emit("Profile updated successfully!")
                loadProfile()
            } catch (e: Exception) {
                Log.e("ProfileVM", "Update failed", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Update failed")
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

    fun toggleLogoutDialog(show: Boolean) {
        _uiState.update { it.copy(showLogoutDialog = show) }
    }
}
