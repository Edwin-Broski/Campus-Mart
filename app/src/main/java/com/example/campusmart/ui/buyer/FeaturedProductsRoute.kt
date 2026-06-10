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
fun FeaturedProductsRoute(
    onBackClick: () -> Unit,
    onContactSeller: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeaturedProductsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        FeaturedProductsScreen(
            uiState = uiState,
            onBackClick = onBackClick,
            onProductClick = viewModel::onProductClicked,
            onAddToCart = { viewModel.onAddToCart() },
            onContactSeller = onContactSeller,
            onDismissOptions = viewModel::dismissProductOptions
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
