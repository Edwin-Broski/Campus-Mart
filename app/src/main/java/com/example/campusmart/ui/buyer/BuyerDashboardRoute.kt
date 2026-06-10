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
fun BuyerDashboardRoute(
    onProductClick: (String) -> Unit,
    onCategoryItemClick: (String) -> Unit,
    onContactSeller: (String) -> Unit,
    onViewAllFeatured: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BuyerDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BuyerDashboardScreen(
            uiState = uiState,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onProductClick = viewModel::onProductClicked,
            onCategoryItemClick = { category ->
                onCategoryItemClick(category.name)
            },
            onAddToCart = { product -> viewModel.onAddToCart() }, // product is not used because VM uses selectedProduct
            onContactSeller = onContactSeller,
            onDismissOptions = viewModel::dismissProductOptions,
            onViewAllFeatured = onViewAllFeatured,
            onProfileClick = onProfileClick
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
