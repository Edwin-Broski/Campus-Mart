package com.example.campusmart.ui.seller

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
fun SellerProfileRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SellerProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SellerProfileScreen(
            uiState = uiState,
            onBackClick = onBackClick,
            onSaveClick = viewModel::saveChanges,
            onStoreNameChange = viewModel::onStoreNameChange,
            onTaglineChange = viewModel::onTaglineChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onPhoneChange = viewModel::onPhoneChange,
            onInstagramChange = viewModel::onInstagramChange,
            onTwitterChange = viewModel::onTwitterChange,
            onWhatsappChange = viewModel::onWhatsappChange,
            onPhotoSelected = viewModel::onPhotoSelected,
            onCurrentPasswordChange = viewModel::onCurrentPasswordChange,
            onNewPasswordChange = viewModel::onNewPasswordChange,
            onChangePassword = viewModel::changePassword,
            onTogglePasswordDialog = viewModel::togglePasswordDialog,
            onContactAdmin = viewModel::contactAdmin
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
