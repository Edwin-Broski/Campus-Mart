package com.example.campusmart.ui.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.R
import com.example.campusmart.data.repository.AuthRepository
import com.example.campusmart.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _codeSent = MutableSharedFlow<String>() // Emit email when code sent
    val codeSent: SharedFlow<String> = _codeSent.asSharedFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                email = value,
                emailErrorRes = null
            )
        }
    }

    fun sendResetCode() {
        val state = _uiState.value

        val emailErrorRes = validateEmail(state.email)

        if (emailErrorRes != null) {
            _uiState.update {
                it.copy(emailErrorRes = emailErrorRes)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // TODO: Implement sendPasswordResetCode in AuthRepository
            // For now, mock success
            _uiState.update { it.copy(isLoading = false) }
            _messages.emit("Code sent to ${state.email}")
            _codeSent.emit(state.email)
        }
    }

    private fun validateEmail(value: String): Int? {
        if (value.isBlank()) {
            return R.string.login_error_email_required
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
            return R.string.register_error_invalid_email
        }
        return null
    }
}
