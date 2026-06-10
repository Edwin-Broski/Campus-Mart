package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    @SerialName("id") val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("product_id") val productId: String,
    @SerialName("quantity") val quantity: Int = 1,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null // Added for tracking updates
)

@Serializable
data class CartItemWithProduct(
    val cartItem: CartItem,
    val product: Product,
    val sellerName: String
)
