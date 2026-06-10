package com.example.campusmart.ui.seller

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.model.ProductView
import com.example.campusmart.data.model.User
import com.example.campusmart.data.repository.CategoryRepository
import com.example.campusmart.data.repository.CategoryRepositoryImpl
import com.example.campusmart.data.repository.ProductRepository
import com.example.campusmart.data.repository.ProductRepositoryImpl
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive

class SellerDashboardViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val productRepository: ProductRepository = ProductRepositoryImpl(application)
    private val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(SellerDashboardUiState())
    val uiState: StateFlow<SellerDashboardUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadData()
        loadCategories()
    }

    private fun loadData() {
        val currentUser = auth.currentUserOrNull()
        if (currentUser != null) {
            viewModelScope.launch {
                try {
                    // Fetch user details from public table instead of metadata for consistency
                    val user = postgrest["users"]
                        .select(Columns.ALL) { filter { eq("user_id", currentUser.id) } }
                        .decodeSingleOrNull<User>()
                    
                    _uiState.update { it.copy(
                        userName = user?.fullName ?: "Seller",
                        userProfilePhoto = user?.profilePhoto
                    ) }
                } catch (e: Exception) {
                    Log.e("SellerVM", "Failed to fetch user profile from DB", e)
                    // Fallback to metadata if DB fetch fails
                    val userName = currentUser.userMetadata?.get("full_name")?.jsonPrimitive?.content ?: "Seller"
                    val profilePhoto = currentUser.userMetadata?.get("profile_photo")?.jsonPrimitive?.content
                    _uiState.update { it.copy(
                        userName = userName,
                        userProfilePhoto = if (profilePhoto.isNullOrBlank()) null else profilePhoto
                    ) }
                }
            }
            refreshProducts(currentUser.id)
            refreshProductViews(currentUser.id)
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { categories ->
                val baseCategories = categories.toMutableList()
                if (baseCategories.none { it.name.equals("Others", ignoreCase = true) }) {
                    baseCategories.add(Category(name = "Others", iconUrl = ""))
                }
                _uiState.update { it.copy(categories = baseCategories) }
            }.onFailure { e ->
                Log.e("SellerVM", "Failed to load categories", e)
                _uiState.update { it.copy(categories = listOf(Category(name = "Others", iconUrl = ""))) }
            }
        }
    }

    fun refreshProducts(sellerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = productRepository.getSellerProducts(sellerId)
            result.onSuccess { products ->
                _uiState.update { it.copy(
                    products = products,
                    activeListingsCount = products.size,
                    isLoading = false
                ) }
                
                if (products.isEmpty() && !_uiState.value.showAddProductDialog) {
                    _uiState.update { it.copy(showAddProductDialog = true) }
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false) }
                viewModelScope.launch { _messages.emit("Failed to load products: ${e.message}") }
            }
        }
    }

    fun onProductNameChange(name: String) = _uiState.update { it.copy(productName = name) }
    fun onProductDescriptionChange(desc: String) = _uiState.update { it.copy(productDescription = desc) }
    fun onProductPriceChange(price: String) = _uiState.update { it.copy(productPrice = price) }
    fun onProductUnitChange(unit: String) = _uiState.update { it.copy(productUnit = unit) }
    fun onProductConditionChange(condition: ProductCondition) = _uiState.update { it.copy(productCondition = condition) }
    fun onProductCategoryChange(category: String) = _uiState.update { it.copy(productCategory = category) }
    fun onOtherCategoryChange(category: String) = _uiState.update { it.copy(otherCategory = category) }
    fun onProductImageSelected(uri: String?) = _uiState.update { it.copy(productImageUri = uri) }
    
    fun toggleAddProductDialog(show: Boolean) {
        if (!show) {
            _uiState.update { it.copy(
                showAddProductDialog = false,
                editingProductId = null,
                productName = "",
                productDescription = "",
                productPrice = "",
                productUnit = "",
                productCategory = "",
                otherCategory = "",
                productImageUri = null
            ) }
        } else {
            _uiState.update { it.copy(showAddProductDialog = true) }
        }
    }

    fun toggleLogoutDialog(show: Boolean) {
        _uiState.update { it.copy(showLogoutDialog = show) }
    }

    fun onEditProductClick(product: Product) {
        val currentCategories = _uiState.value.categories.map { it.name }
        _uiState.update { it.copy(
            showAddProductDialog = true,
            editingProductId = product.productId,
            productName = product.name,
            productDescription = product.description ?: "",
            productPrice = product.price.toInt().toString(),
            productUnit = product.unit,
            productCondition = if (product.condition == "new") ProductCondition.NEW else ProductCondition.USED,
            productCategory = if (currentCategories.contains(product.category)) product.category else "Others",
            otherCategory = if (!currentCategories.contains(product.category)) product.category else "",
            productImageUri = product.imageUrl
        ) }
    }

    fun onDeleteProductClick(productId: String) {
        viewModelScope.launch {
            val result = productRepository.deleteProduct(productId)
            result.onSuccess {
                _messages.emit("Product deleted successfully")
                auth.currentUserOrNull()?.id?.let { refreshProducts(it) }
            }.onFailure { e ->
                _messages.emit("Failed to delete: ${e.message}")
            }
        }
    }

    private fun getBytesFromUri(uriString: String?): ByteArray? {
        if (uriString == null || !uriString.startsWith("content://")) return null
        return try {
            val contentResolver = getApplication<Application>().contentResolver
            contentResolver.openInputStream(Uri.parse(uriString))?.use { it.readBytes() }
        } catch (e: Exception) {
            Log.e("ViewModel", "Failed to read bytes from URI", e)
            null
        }
    }

    fun onSaveProductClick() {
        val state = _uiState.value
        val user = auth.currentUserOrNull() ?: return

        val category = if (state.productCategory == "Others") state.otherCategory else state.productCategory

        if (state.productName.isBlank() || state.productPrice.isBlank() || 
            state.productUnit.isBlank() || category.isBlank() || state.productImageUri == null) {
            viewModelScope.launch { _messages.emit("Please fill all mandatory fields") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingProduct = true) }
            
            try {
                val imageBytes = getBytesFromUri(state.productImageUri)
                
                val product = Product(
                    productId = state.editingProductId,
                    sellerId = user.id,
                    name = state.productName,
                    description = state.productDescription.ifBlank { null },
                    price = state.productPrice.toDoubleOrNull() ?: 0.0,
                    unit = state.productUnit,
                    condition = state.productCondition.name.lowercase(),
                    imageUrl = state.productImageUri ?: "",
                    category = category,
                    location = user.userMetadata?.get("campus_location")?.jsonPrimitive?.content
                )

                val result = if (state.editingProductId == null) {
                    productRepository.addProduct(product, imageBytes)
                } else {
                    productRepository.updateProduct(product, imageBytes)
                }
                
                result.onSuccess {
                    _messages.emit(if (state.editingProductId == null) "Product added!" else "Product updated!")
                    toggleAddProductDialog(false)
                    refreshProducts(user.id)
                }.onFailure { e ->
                    Log.e("ViewModel", "DB Save Failed", e)
                    _messages.emit("Database Error: ${e.message}")
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "Process Failed", e)
                _messages.emit("Error: ${e.message}")
            } finally {
                _uiState.update { it.copy(isAddingProduct = false) }
            }
        }
    }

    private fun refreshProductViews(sellerId: String) {
        viewModelScope.launch {
            try {
                val views = postgrest["product_views"]
                    .select(Columns.ALL) {
                        filter { eq("seller_id", sellerId) }
                    }
                    .decodeList<ProductView>()
                    .sortedByDescending { it.viewedAt }
                _uiState.update { it.copy(productViews = views) }
            } catch (e: Exception) {
                Log.e("ViewModel", "Failed to load product views", e)
            }
        }
    }

    fun selectTab(tab: DashboardTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }
}
