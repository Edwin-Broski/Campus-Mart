package com.example.campusmart.ui.admin

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

class AdminLoginViewModel(application: Application) : AndroidViewModel(application) {

    private val postgrest = SupabaseModule.client.postgrest
    
    // Configured HTTP client for Resend API
    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    private val _uiState = MutableStateFlow(Admin2FAUiState())
    val uiState: StateFlow<Admin2FAUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _codeSent = MutableSharedFlow<Unit>()
    val codeSent: SharedFlow<Unit> = _codeSent.asSharedFlow()

    private val _loginSuccess = MutableSharedFlow<String>()
    val loginSuccess: SharedFlow<String> = _loginSuccess.asSharedFlow()

    private var currentAdminId: String? = null

    // 🔑 Resend API Key
    private val RESEND_API_KEY = "re_Eiujzr4X_NhP5p1i2B112PNPBivrQwRwy" 

    fun loginAdmin(emailInput: String, passwordInput: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isCodeSent = false) }
            try {
                // Query admin by email - matching your table schema columns: admin_id, password_hash
                val response = postgrest["admins"]
                    .select(Columns.list("admin_id", "email", "password_hash", "is_active")) {
                        filter {
                            ilike("email", emailInput.trim())
                        }
                    }
                    .decodeSingleOrNull<JsonObject>()

                if (response == null) {
                    _uiState.update { it.copy(isLoading = false) }
                    _messages.emit("Admin account not found")
                    return@launch
                }

                val dbPass = response["password_hash"]?.jsonPrimitive?.content
                val isActive = response["is_active"]?.jsonPrimitive?.content?.toBoolean() ?: true

                if (dbPass != passwordInput || !isActive) {
                    _uiState.update { it.copy(isLoading = false) }
                    _messages.emit("Invalid password or account disabled")
                    return@launch
                }

                currentAdminId = response["admin_id"]?.jsonPrimitive?.content
                val email = response["email"]?.jsonPrimitive?.content ?: ""

                if (currentAdminId == null) throw Exception("Admin ID is missing in database")

                sendVerificationCode(email)

            } catch (e: Exception) {
                Log.e("AdminLoginVM", "Login query failed", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Database Error: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun sendVerificationCode(email: String) {
        try {
            val code = generateCode()
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.add(Calendar.MINUTE, 10)

            val expiresAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.format(calendar.time)

            // 1. Store the code in database
            postgrest["admin_verification_codes"].insert(
                buildJsonObject {
                    put("admin_id", currentAdminId!!)
                    put("code", code)
                    put("expires_at", expiresAt)
                    put("used", false)
                }
            )

            // 2. Send Real Email via Resend
            if (RESEND_API_KEY.startsWith("re_")) {
                sendEmailViaResend(email, code)
            }

            // LOG THE CODE: Look for Tag "Admin2FA" in Logcat
            Log.d("Admin2FA", "***************************************")
            Log.d("Admin2FA", "VERIFICATION CODE FOR $email: $code")
            Log.d("Admin2FA", "***************************************")

            _uiState.update { it.copy(
                isLoading = false,
                adminEmail = email,
                isCodeSent = true,
                canResend = false,
                verificationCode = ""
            ) }

            _codeSent.emit(Unit)
            _messages.emit("Verification code sent to $email")

            startResendCooldown()

        } catch (e: Exception) {
            Log.e("AdminLoginVM", "2FA Storage/Email Failed", e)
            _uiState.update { it.copy(isLoading = false) }
            _messages.emit("2FA Error: ${e.localizedMessage}")
        }
    }

    private suspend fun sendEmailViaResend(toEmail: String, code: String) {
        try {
            val response = httpClient.post("https://api.resend.com/emails") {
                header("Authorization", "Bearer $RESEND_API_KEY")
                contentType(ContentType.Application.Json)
                setBody(buildJsonObject {
                    put("from", "Campus Mart <onboarding@resend.dev>")
                    putJsonArray("to") { add(toEmail) }
                    put("subject", "Admin Security Code")
                    put("html", """
                        <div style="font-family: sans-serif; padding: 20px; border: 1px solid #e2e8f0; border-radius: 12px; max-width: 500px;">
                            <h2 style="color: #1ABC9C; margin-bottom: 20px;">Campus Mart Security</h2>
                            <p>Hello Admin,</p>
                            <p>Your verification code for the Admin Console is:</p>
                            <div style="background: #f7fafc; padding: 20px; text-align: center; border-radius: 8px; margin: 20px 0;">
                                <span style="font-size: 32px; font-weight: bold; letter-spacing: 5px; color: #333; padding: 10px 0;">$code</span>
                            </div>
                            <p>This code will expire in 10 minutes. If you did not request this code, please secure your account immediately.</p>
                        </div>
                    """.trimIndent())
                })
            }
            Log.d("AdminEmail", "Resend API status: ${response.status}")
        } catch (e: Exception) {
            Log.e("AdminEmail", "Failed to send email", e)
        }
    }

    fun verifyCode(enteredCode: String) {
        if (enteredCode.length != 5) {
            _uiState.update { it.copy(errorMessage = "Enter the 5-digit code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val adminId = currentAdminId ?: throw Exception("Session expired. Please log in again.")

                val codes = postgrest["admin_verification_codes"]
                    .select(Columns.ALL) {
                        filter {
                            eq("admin_id", adminId)
                            eq("code", enteredCode)
                            eq("used", false)
                        }
                    }
                    .decodeList<JsonObject>()

                // Use XXX format to parse +00:00 timezone
                val validCode = codes.find { codeObj ->
                    val expiresAtStr = codeObj["expires_at"]?.jsonPrimitive?.content ?: return@find false
                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", java.util.Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val expiresAt = try {
                        sdf.parse(expiresAtStr)?.time ?: 0L
                    } catch (e: Exception) {
                        Log.e("AdminLoginVM", "Date parsing failed for: $expiresAtStr", e)
                        0L
                    }
                    expiresAt > System.currentTimeMillis()
                }

                if (validCode != null) {
                    val codeId = validCode["code_id"]?.jsonPrimitive?.content
                    if (codeId != null) {
                        postgrest["admin_verification_codes"].update(
                            buildJsonObject { put("used", true) }
                        ) { filter { eq("code_id", codeId) } }
                    }

                    _uiState.update { it.copy(isLoading = false, isVerified = true) }
                    _loginSuccess.emit(_uiState.value.adminEmail)
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Invalid or expired code") }
                }

            } catch (e: Exception) {
                Log.e("AdminLoginVM", "Verification failed", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Connection error: ${e.message}") }
            }
        }
    }

    fun resendCode() {
        if (_uiState.value.canResend) {
            viewModelScope.launch { sendVerificationCode(_uiState.value.adminEmail) }
        }
    }

    private fun startResendCooldown() {
        viewModelScope.launch {
            _uiState.update { it.copy(canResend = false, resendCooldown = 30) }
            repeat(30) {
                delay(1000)
                _uiState.update { it.copy(resendCooldown = it.resendCooldown - 1) }
            }
            _uiState.update { it.copy(canResend = true, resendCooldown = 0) }
        }
    }

    private fun generateCode(): String = Random.nextInt(10000, 99999).toString()

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(verificationCode = code, errorMessage = null) }
    }
}
