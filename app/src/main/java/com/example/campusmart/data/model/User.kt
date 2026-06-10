package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("email") val email: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("campus_location") val campusLocation: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("profile_photo") val profilePhoto: String? = null,
    @SerialName("role") val role: String = "buyer",
    @SerialName("join_date") val joinDate: String? = null
)
