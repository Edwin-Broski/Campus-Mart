package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    @SerialName("product_id") val productId: String? = null,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("price") val price: Double,
    @SerialName("unit") val unit: String,
    @SerialName("condition") val condition: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("category") val category: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("location") val location: String? = null // Added to show on featured cards
)
