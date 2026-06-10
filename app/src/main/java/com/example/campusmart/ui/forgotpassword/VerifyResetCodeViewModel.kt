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

class VerifyResetCodeViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyResetCodeUiState())
    val uiState: StateFlow<VerifyResetCodeUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _resetSuccess = MutableSharedFlow<Unit>()
    val resetSuccess: SharedFlow<Unit> = _resetSuccess.asSharedFlow()

    fun setEmail(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onCodeChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                code = value,
                codeErrorRes = null
            )
        }
    }

    fun onNewPasswordChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                newPassword = value,
                passwordErrorRes = null
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                confirmPassword = value,
                confirmPasswordErrorRes = null
            )
        }
    }

    fun verifyAndReset() {
        val state = _uiState.value

        val codeErrorRes = validateCode(state.code)
        val passwordErrorRes = validatePassword(state.newPassword)
        val confirmPasswordErrorRes = validateConfirmPassword(state.newPassword, state.confirmPassword)

        if (codeErrorRes != null || passwordErrorRes != null || confirmPasswordErrorRes != null) {
            _uiState.update {
                it.copy(
                    codeErrorRes = codeErrorRes,
                    passwordErrorRes = passwordErrorRes,
                    confirmPasswordErrorRes = confirmPasswordErrorRes
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // TODO: Implement verifyResetCode and updatePassword in AuthRepository
            // For now, mock success
            _uiState.update { it.copy(isLoading = false) }
            _messages.emit("Password reset successful!")
            _resetSuccess.emit(Unit)
        }
    }

    private fun validateCode(value: String): Int? {
        if (value.isBlank()) {
            return R.string.login_error_code_required
        }
        if (value.length != 6 || !value.all { it.isDigit() }) {
            return R.string.login_error_invalid_code
        }
        return null
    }

    private fun validatePassword(value: String): Int? {
        if (value.isBlank()) {
            return R.string.login_error_password_required
        }
        if (value.length < 6) {
            return R.string.register_error_password_too_short
        }
        return null
    }

    private fun validateConfirmPassword(password: String, confirmPassword: String): Int? {
        if (confirmPassword.isBlank()) {
            return R.string.register_error_confirm_password_required
        }
        if (password != confirmPassword) {
            return R.string.register_error_passwords_do_not_match
        }
        return null
    }
}
