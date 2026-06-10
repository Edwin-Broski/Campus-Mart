package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.Product

data class CategoryProductsUiState(
    val categoryName: String = "",
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false
)
