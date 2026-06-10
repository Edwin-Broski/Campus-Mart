package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductView(
    @SerialName("id") val id: String? = null,
    @SerialName("product_id") val productId: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("buyer_id") val buyerId: String,
    @SerialName("buyer_name") val buyerName: String,
    @SerialName("product_name") val productName: String,
    @SerialName("product_image_url") val productImageUrl: String? = null,
    @SerialName("viewed_at") val viewedAt: String
)
