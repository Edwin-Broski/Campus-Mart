package com.example.campusmart.ui.buyer

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.CartItem
import com.example.campusmart.data.model.Product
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
import kotlinx.serialization.json.put

class FeaturedProductsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val productRepository: ProductRepository = ProductRepositoryImpl(application)
    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(FeaturedProductsUiState())
    val uiState: StateFlow<FeaturedProductsUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadFeaturedProducts()
    }

    private fun loadFeaturedProducts() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = productRepository.getAllProducts()
            result.onSuccess { products ->
                // For now, featured products are just all products shuffled
                _uiState.update { it.copy(products = products.shuffled(), isLoading = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onProductClicked(product: Product) {
        _uiState.update { it.copy(selectedProduct = product, showProductOptions = true) }
        recordProductView(product)
    }

    private fun recordProductView(product: Product) {
        val buyer = auth.currentUserOrNull() ?: return
        val buyerName = buyer.userMetadata?.get("full_name")?.toString()?.removeSurrounding("\"") ?: "Unknown"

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
            } catch (e: Exception) {
                Log.e("FeaturedVM", "Failed to record product view", e)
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
