package com.example.campusmart.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.R
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.User
import com.example.campusmart.data.repository.AuthRepository
import com.example.campusmart.data.repository.AuthRepositoryImpl
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailErrorRes = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordErrorRes = null) }
    }

    fun onPasswordVisibilityToggle() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onUniversityEmailClicked() {
        viewModelScope.launch {
            _messages.emit("Login with university email will be available in a future update.")
        }
    }

    fun onLoginClicked(onLoginSuccess: (Boolean, String?, String?) -> Unit) {
        val state = _uiState.value

        val emailErrorRes = validateEmail(state.email)
        val passwordErrorRes = validatePassword(state.password)

        if (emailErrorRes != null || passwordErrorRes != null) {
            _uiState.update { it.copy(emailErrorRes = emailErrorRes, passwordErrorRes = passwordErrorRes) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val emailInput = state.email.trim()
            val passwordInput = state.password.trim()

            // 1. Check for Admin Login
            val adminCheck = checkAdminAccount(emailInput, passwordInput)
            if (adminCheck == AdminResult.MATCH) {
                _uiState.update { it.copy(isLoading = false) }
                onLoginSuccess(true, emailInput, passwordInput)
                return@launch
            } else if (adminCheck == AdminResult.WRONG_PASSWORD) {
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Incorrect password for admin account.")
                return@launch
            }

            // 2. Regular User Login via Supabase Auth
            val result = authRepository.signIn(email = emailInput, password = passwordInput)

            if (result.isSuccess) {
                Log.d("LoginVM", "Auth successful. Starting profile healing/sync...")
                
                // We perform the sync while the session is active to ensure RLS allows the write
                syncProfileAfterLogin()
                
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Login successful!")
                onLoginSuccess(false, null, null)
            } else {
                val e = result.exceptionOrNull()
                Log.e("LoginVM", "Login failed: ${e?.message}")
                _uiState.update { it.copy(isLoading = false) }
                val errorMsg = if (e?.message?.contains("invalid", true) == true || 
                    e?.message?.contains("credentials", true) == true) {
                    "Incorrect email or password."
                } else {
                    e?.message ?: "Login failed."
                }
                _messages.emit(errorMsg)
            }
        }
    }

    /**
     * Recovery Logic: If the initial signup sync failed due to RLS,
     * we perform it now while the user is authenticated.
     */
    private suspend fun syncProfileAfterLogin() {
        try {
            val user = SupabaseModule.client.auth.currentUserOrNull() ?: return
            val metadata = user.userMetadata ?: return
            val postgrest = SupabaseModule.client.postgrest
            val userId = user.id
            
            // Helper to safely extract strings from metadata
            fun getMeta(key: String): String? {
                val element = metadata[key] ?: return null
                return if (element is kotlinx.serialization.json.JsonNull) null else element.jsonPrimitive.content
            }

            val role = getMeta("role") ?: "buyer"
            
            // Fetch existing user from DB to check if photo is already good
            val existingUser = postgrest["users"]
                .select(Columns.list("profile_photo")) { filter { eq("user_id", userId) } }
                .decodeSingleOrNull<JsonObject>()
            
            val dbPhoto = existingUser?.get("profile_photo")?.jsonPrimitive?.content
            val metaPhoto = getMeta("profile_photo")

            // CRITICAL FIX: Only use metadata photo if DB photo is not a valid HTTPS link
            val finalPhoto = if (dbPhoto?.startsWith("https://") == true) dbPhoto else metaPhoto

            Log.d("LoginVM", "Healing profile for User: $userId, Role: $role")

            // 1. Sync public.users record
            val userData = User(
                userId = userId,
                email = user.email ?: "",
                fullName = getMeta("full_name"),
                campusLocation = getMeta("campus_location"),
                phoneNumber = getMeta("phone_number"),
                profilePhoto = finalPhoto,
                role = role
            )
            
            try {
                postgrest["users"].upsert(userData)
                Log.d("LoginVM", "User record healed successfully.")
            } catch (e: Exception) {
                Log.e("LoginVM", "Failed to heal User record: ${e.message}")
            }

            // 2. If the user is a seller, sync public.sellers record
            if (role == "seller") {
                val storeName = getMeta("store_name")
                if (storeName != null) {
                    val sellerData = buildJsonObject {
                        put("user_id", userId)
                        put("store_name", storeName)
                        put("category", getMeta("category") ?: "Others")
                        put("store_description", getMeta("store_description"))
                        put("whatsapp_number", getMeta("whatsapp_number"))
                        put("instagram_handle", getMeta("instagram_handle"))
                        put("twitter_handle", getMeta("twitter_handle"))
                        put("tagline", getMeta("tagline"))
                    }
                    
                    try {
                        postgrest["sellers"].upsert(sellerData)
                        Log.d("LoginVM", "Seller record healed successfully for store: $storeName")
                    } catch (e: Exception) {
                        Log.e("LoginVM", "Failed to heal Seller record: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LoginVM", "Critical error during profile healing: ${e.message}")
        }
    }

    private enum class AdminResult { MATCH, WRONG_PASSWORD, NO_MATCH }

    private suspend fun checkAdminAccount(email: String, password: String): AdminResult {
        return try {
            val postgrest = SupabaseModule.client.postgrest
            val response = postgrest["admins"]
                .select(Columns.list("email", "password_hash", "is_active")) {
                    filter { ilike("email", email) }
                }
                .decodeSingleOrNull<JsonObject>()
            
            if (response == null) return AdminResult.NO_MATCH
            val dbPass = response["password_hash"]?.jsonPrimitive?.content
            val isActive = response["is_active"]?.jsonPrimitive?.content?.toBoolean() ?: true
            if (!isActive) return AdminResult.NO_MATCH
            return if (dbPass == password) AdminResult.MATCH else AdminResult.WRONG_PASSWORD
        } catch (e: Exception) {
            AdminResult.NO_MATCH
        }
    }

    private fun validateEmail(value: String): Int? {
        if (value.isBlank()) return R.string.login_error_email_required
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()) return R.string.login_error_invalid_email
        return null
    }

    private fun validatePassword(value: String): Int? {
        if (value.isBlank()) return R.string.login_error_password_required
        return null
    }
}
