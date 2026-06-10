package com.example.campusmart.ui.seller

import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.model.ProductView

data class SellerDashboardUiState(
    val userName: String = "",
    val userProfilePhoto: String? = null,
    val activeListingsCount: Int = 0,
    val products: List<Product> = emptyList(),
    val productViews: List<ProductView> = emptyList(),
    val isLoading: Boolean = false,
    val showAddProductDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val selectedTab: DashboardTab = DashboardTab.MY_PRODUCTS,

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
    
    val categories: List<Category> = emptyList()
) {
    val showOtherCategoryField: Boolean
        get() = productCategory == "Others"
}

enum class ProductCondition {
    NEW, USED
}

enum class DashboardTab {
    MY_PRODUCTS, PRODUCTS_VIEWED
}
