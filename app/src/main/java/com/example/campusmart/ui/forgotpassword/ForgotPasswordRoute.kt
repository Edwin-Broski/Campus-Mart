package com.example.campusmart.ui.forgotpassword

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ForgotPasswordRoute(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onCodeSent: (String) -> Unit = {},
    forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by forgotPasswordViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(forgotPasswordViewModel) {
        forgotPasswordViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(forgotPasswordViewModel) {
        forgotPasswordViewModel.codeSent.collect { email ->
            onCodeSent(email)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ForgotPasswordScreen(
            uiState = uiState,
            onEmailChange = forgotPasswordViewModel::onEmailChanged,
            onSendCodeClick = forgotPasswordViewModel::sendResetCode,
            onBackClick = onBackClick
        )

        SnackbarHost(hostState = snackbarHostState)
    }
}
