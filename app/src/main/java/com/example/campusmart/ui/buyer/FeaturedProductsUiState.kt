package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.Product

data class FeaturedProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val selectedProduct: Product? = null,
    val showProductOptions: Boolean = false,
    val isAddingToCart: Boolean = false
)
