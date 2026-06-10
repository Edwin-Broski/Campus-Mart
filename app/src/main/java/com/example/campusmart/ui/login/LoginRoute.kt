package com.example.campusmart.ui.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginRoute(
    modifier: Modifier = Modifier,
    onLoginClick: (Boolean, String?, String?) -> Unit,
    onSignUpClick: () -> Unit = {},
    loginViewModel: LoginViewModel = viewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(loginViewModel) {
        loginViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LoginScreen(
            uiState = uiState,
            onEmailChange = loginViewModel::onEmailChanged,
            onPasswordChange = loginViewModel::onPasswordChanged,
            onTogglePasswordVisibility = loginViewModel::onPasswordVisibilityToggle,
            onLoginClick = {
                loginViewModel.onLoginClicked { isAdmin, email, password ->
                    onLoginClick(isAdmin, email, password)
                }
            },
            onSignUpClick = onSignUpClick,
            onUniversityEmailClick = loginViewModel::onUniversityEmailClicked
        )

        SnackbarHost(hostState = snackbarHostState)
    }
}
