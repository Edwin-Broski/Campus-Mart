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
fun CartRoute(
    onContactSeller: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CartScreen(
            uiState = uiState,
            onIncreaseQty = { id -> 
                val item = uiState.cartItems.find { it.cartItem.id == id }
                item?.let { viewModel.updateQuantity(id, it.cartItem.quantity + 1) }
            },
            onDecreaseQty = { id -> 
                val item = uiState.cartItems.find { it.cartItem.id == id }
                item?.let { if (it.cartItem.quantity > 1) viewModel.updateQuantity(id, it.cartItem.quantity - 1) }
            },
            onRemoveItem = viewModel::removeItem,
            onContactSeller = onContactSeller
        )
        
        SnackbarHost(hostState = snackbarHostState)
    }
}
