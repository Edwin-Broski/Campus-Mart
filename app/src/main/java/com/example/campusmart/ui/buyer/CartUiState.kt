package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.CartItemWithProduct

data class CartUiState(
    val cartItems: List<CartItemWithProduct> = emptyList(),
    val isLoading: Boolean = false,
    val totalAmount: Double = 0.0
)
