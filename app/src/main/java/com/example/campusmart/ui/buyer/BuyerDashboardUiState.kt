package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Product

data class BuyerDashboardUiState(
    val userName: String = "",
    val userProfilePhoto: String? = null,
    val searchQuery: String = "",
    val categories: List<Category> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val popularProducts: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    
    // Product Options Dialog State
    val selectedProduct: Product? = null,
    val showProductOptions: Boolean = false,
    val isAddingToCart: Boolean = false
) {
    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    val searchResults: List<Product>
        get() = popularProducts.filter { 
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.category.contains(searchQuery, ignoreCase = true)
        }
}
