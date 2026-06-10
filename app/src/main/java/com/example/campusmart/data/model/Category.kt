package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    @SerialName("id") val id: Long? = null,
    @SerialName("name") val name: String,
    @SerialName("icon_url") val iconUrl: String,
    @SerialName("bg_color") val bgColor: String? = null
)
