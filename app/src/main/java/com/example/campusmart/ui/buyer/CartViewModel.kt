package com.example.campusmart.ui.buyer

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.CartItemWithProduct
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.model.User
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

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadCart()
    }

    fun loadCart() {
        val user = auth.currentUserOrNull() ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Fetch cart items for current user
                val cartItems = postgrest["cart"]
                    .select(Columns.ALL) {
                        filter { eq("user_id", user.id) }
                    }
                    .decodeList<com.example.campusmart.data.model.CartItem>()

                val enrichedItems = mutableListOf<CartItemWithProduct>()
                var total = 0.0

                for (item in cartItems) {
                    // Fetch product details
                    val product = postgrest["products"]
                        .select(Columns.ALL) {
                            filter { eq("product_id", item.productId) }
                        }
                        .decodeSingleOrNull<Product>()

                    if (product != null) {
                        // Fetch seller name from users table
                        val seller = postgrest["users"]
                            .select(Columns.ALL) {
                                filter { eq("user_id", product.sellerId) }
                            }
                            .decodeSingleOrNull<User>()
                        
                        val sellerName = seller?.fullName ?: "Unknown Seller"
                        enrichedItems.add(CartItemWithProduct(item, product, sellerName))
                        total += product.price * item.quantity
                    }
                }

                _uiState.update { it.copy(
                    cartItems = enrichedItems,
                    totalAmount = total,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                Log.e("CartVM", "Failed to load cart", e)
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Error loading cart: ${e.message}")
            }
        }
    }

    fun updateQuantity(cartItemId: String, newQuantity: Int) {
        if (newQuantity < 1) return
        
        viewModelScope.launch {
            try {
                postgrest["cart"].update(
                    buildJsonObject { put("quantity", newQuantity) }
                ) {
                    filter { eq("id", cartItemId) }
                }
                loadCart() // Refresh
            } catch (e: Exception) {
                _messages.emit("Update failed: ${e.message}")
            }
        }
    }

    fun removeItem(cartItemId: String) {
        viewModelScope.launch {
            try {
                postgrest["cart"].delete {
                    filter { eq("id", cartItemId) }
                }
                loadCart() // Refresh
            } catch (e: Exception) {
                _messages.emit("Removal failed: ${e.message}")
            }
        }
    }
}
