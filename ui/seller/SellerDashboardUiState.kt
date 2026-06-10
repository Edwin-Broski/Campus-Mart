package com.example.campusmart.ui.seller

import com.example.campusmart.data.model.Product

data class SellerDashboardUiState(
    val userName: String = "",
    val activeListingsCount: Int = 0,
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val showAddProductDialog: Boolean = false,
    
    // Add/Edit Product Form State
    val editingProductId: String? = null, // Null means adding new, non-null means editing
    val productName: String = "",
    val productDescription: String = "",
    val productPrice: String = "",
    val productUnit: String = "",
    val productCondition: ProductCondition = ProductCondition.NEW,
    val productCategory: String = "",
    val otherCategory: String = "",
    val productImageUri: String? = null,
    val isAddingProduct: Boolean = false,
    
    val categories: List<String> = listOf("Electronics", "Food", "Clothes", "Stationery", "Others")
) {
    val showOtherCategoryField: Boolean
        get() = productCategory == "Others"
}

enum class ProductCondition {
    NEW, USED
}
