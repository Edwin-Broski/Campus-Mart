package com.example.campusmart.ui.buyer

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
fun BuyerProfileRoute(
    onLogoutSuccess: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BuyerProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BuyerProfileScreen(
            uiState = uiState,
            onLogoutClick = { viewModel.logout(onLogoutSuccess) },
            onCartClick = onCartClick,
            onPasswordClick = { viewModel.togglePasswordDialog(true) },
            onPhotoClick = { uriString -> viewModel.onPhotoSelected(uriString) },
            onEditFieldClick = { field, initialValue -> viewModel.onEditFieldClick(field, initialValue) },
            onEditValueChange = { newValue -> viewModel.onEditValueChange(newValue) },
            onSaveFieldChange = { viewModel.saveFieldChange() },
            onDismissEditDialog = { viewModel.dismissEditDialog() },
            onCurrentPasswordChange = { viewModel.onCurrentPasswordChange(it) },
            onNewPasswordChange = { viewModel.onNewPasswordChange(it) },
            onChangePassword = { viewModel.changePassword() },
            onDismissPasswordDialog = { viewModel.togglePasswordDialog(false) },
            onContactAdmin = { viewModel.contactAdmin() },
            onToggleLogoutDialog = { show -> viewModel.toggleLogoutDialog(show) }
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
