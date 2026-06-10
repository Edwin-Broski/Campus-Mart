package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Seller(
    @SerialName("user_id") val userId: String,
    @SerialName("store_name") val storeName: String,
    @SerialName("store_description") val storeDescription: String? = null,
    @SerialName("tagline") val tagline: String? = null,
    @SerialName("category") val category: String,
    @SerialName("whatsapp_number") val whatsappNumber: String? = null,
    @SerialName("instagram_handle") val instagramHandle: String? = null,
    @SerialName("twitter_handle") val twitterHandle: String? = null,
    @SerialName("rating") val rating: Double = 0.0,
    @SerialName("is_verified") val isVerified: Boolean = false
)
