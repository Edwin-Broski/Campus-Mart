package com.example.campusmart.ui.register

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
fun RegisterRoute(
    modifier: Modifier = Modifier,
    onRegisterSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        RegisterScreen(
            uiState = uiState,
            onRoleChange = viewModel::onRoleChange,
            onFullNameChange = viewModel::onFullNameChange,
            onEmailChange = viewModel::onEmailChange,
            onContactChange = viewModel::onContactChange,
            onPasswordChange = viewModel::onPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onInstagramUsernameChange = viewModel::onInstagramUsernameChange,
            onTwitterUsernameChange = viewModel::onTwitterUsernameChange,
            onWhatsappNumberChange = viewModel::onWhatsappNumberChange,
            onStoreNameChange = viewModel::onStoreNameChange,
            onStoreDescriptionChange = viewModel::onStoreDescriptionChange,
            onCategoryChange = viewModel::onCategoryChange,
            onOtherCategoryChange = viewModel::onOtherCategoryChange,
            onLocationChange = viewModel::onLocationChange,
            onPhotoSelected = viewModel::onPhotoSelected,
            onRegisterClick = viewModel::onRegisterClick,
            onLoginClick = onLoginClick,
            onDismissSuccessDialog = {
                viewModel.dismissSuccessDialog()
                onRegisterSuccess()
            }
        )

        SnackbarHost(hostState = snackbarHostState)
    }
}
