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
fun SellerDashboardRoute(
    onLogoutClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SellerDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SellerDashboardScreen(
            uiState = uiState,
            onLogoutClick = onLogoutClick,
            onProfileClick = onProfileClick,
            onSaveProductClick = viewModel::onSaveProductClick,
            onDeleteProductClick = viewModel::onDeleteProductClick,
            onEditProductClick = viewModel::onEditProductClick,
            onProductNameChange = viewModel::onProductNameChange,
            onProductDescriptionChange = viewModel::onProductDescriptionChange,
            onProductPriceChange = viewModel::onProductPriceChange,
            onProductUnitChange = viewModel::onProductUnitChange,
            onProductConditionChange = viewModel::onProductConditionChange,
            onProductCategoryChange = viewModel::onProductCategoryChange,
            onOtherCategoryChange = viewModel::onOtherCategoryChange,
            onProductImageSelected = viewModel::onProductImageSelected,
            toggleAddProductDialog = viewModel::toggleAddProductDialog,
            onToggleLogoutDialog = viewModel::toggleLogoutDialog,
            onSelectTab = viewModel::selectTab
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
