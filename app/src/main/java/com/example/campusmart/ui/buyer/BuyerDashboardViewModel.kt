package com.example.campusmart.ui.buyer

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.CartItem
import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.model.User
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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class BuyerDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository: ProductRepository = ProductRepositoryImpl(application)
    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(BuyerDashboardUiState())
    val uiState: StateFlow<BuyerDashboardUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        refreshProfile()
        fetchCategories()
        fetchProducts()
    }

    fun refreshProfile() {
        val currentUser = auth.currentUserOrNull()
        if (currentUser != null) {
            viewModelScope.launch {
                try {
                    // Fetch user details from public table instead of metadata for consistency
                    val user = postgrest["users"]
                        .select(Columns.ALL) { filter { eq("user_id", currentUser.id) } }
                        .decodeSingleOrNull<User>()
                    
                    _uiState.update { it.copy(
                        userName = user?.fullName ?: "User",
                        userProfilePhoto = user?.profilePhoto
                    ) }
                } catch (e: Exception) {
                    Log.e("BuyerVM", "Failed to fetch user profile from DB", e)
                    // Fallback to metadata if DB fetch fails
                    val userName = currentUser.userMetadata?.get("full_name")?.jsonPrimitive?.content ?: "User"
                    val profilePhoto = currentUser.userMetadata?.get("profile_photo")?.jsonPrimitive?.content
                    _uiState.update { it.copy(
                        userName = userName,
                        userProfilePhoto = if (profilePhoto.isNullOrBlank()) null else profilePhoto
                    ) }
                }
            }
        }
    }

    private fun fetchCategories() {
        viewModelScope.launch {
            try {
                val categories = postgrest["categories"]
                    .select(Columns.ALL)
                    .decodeList<Category>()
                _uiState.update { it.copy(categories = categories) }
            } catch (e: Exception) {
                Log.e("BuyerVM", "Failed to fetch categories", e)
            }
        }
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = productRepository.getAllProducts()
            result.onSuccess { allProducts ->
                _uiState.update { it.copy(
                    featuredProducts = allProducts.shuffled().take(5),
                    popularProducts = allProducts,
                    isLoading = false
                ) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Failed to load products: ${e.message}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onProductClicked(product: Product) {
        _uiState.update { it.copy(selectedProduct = product, showProductOptions = true) }
        recordProductView(product)
    }

    private fun recordProductView(product: Product) {
        val buyer = auth.currentUserOrNull() ?: return
        val buyerName = _uiState.value.userName

        viewModelScope.launch {
            try {
                val productViewData = buildJsonObject {
                    put("product_id", product.productId)
                    put("seller_id", product.sellerId)
                    put("buyer_id", buyer.id)
                    put("buyer_name", buyerName)
                    put("product_name", product.name)
                    put("product_image_url", product.imageUrl)
                }
                
                postgrest["product_views"].insert(productViewData)
                Log.d("BuyerVM", "Product view recorded successfully")
            } catch (e: Exception) {
                Log.e("BuyerVM", "Failed to record product view", e)
            }
        }
    }

    fun dismissProductOptions() {
        _uiState.update { it.copy(showProductOptions = false, selectedProduct = null) }
    }

    fun onAddToCart() {
        val state = _uiState.value
        val product = state.selectedProduct ?: return
        val user = auth.currentUserOrNull()
        
        if (user == null) {
            viewModelScope.launch { _messages.emit("Please login to add to cart") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingToCart = true) }
            try {
                val existingItem = postgrest["cart"]
                    .select(Columns.ALL) {
                        filter {
                            eq("user_id", user.id)
                            eq("product_id", product.productId!!)
                        }
                    }
                    .decodeSingleOrNull<CartItem>()

                if (existingItem != null) {
                    postgrest["cart"].update(
                        buildJsonObject { put("quantity", existingItem.quantity + 1) }
                    ) { filter { eq("id", existingItem.id!!) } }
                    _messages.emit("Increased quantity in cart!")
                } else {
                    val cartItem = CartItem(userId = user.id, productId = product.productId!!, quantity = 1)
                    postgrest["cart"].insert(cartItem)
                    _messages.emit("Added to cart!")
                }
                dismissProductOptions()
            } catch (e: Exception) {
                _messages.emit("Cart error: ${e.message}")
            } finally {
                _uiState.update { it.copy(isAddingToCart = false) }
            }
        }
    }
}
