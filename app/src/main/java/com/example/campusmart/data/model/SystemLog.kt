package com.example.campusmart.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SystemLog(
    @SerialName("id") val id: String? = null,
    @SerialName("event_type") val eventType: String,
    @SerialName("message") val message: String,
    @SerialName("user_email") val userEmail: String? = null,
    @SerialName("user_role") val userRole: String? = null,
    @SerialName("status") val status: String = "info",
    @SerialName("created_at") val createdAt: String? = null
)

object LogEvents {
    const val LOGIN_FAIL = "LOGIN_FAIL"
    const val PRODUCT_UPLOAD = "PRODUCT_UPLOAD"
    const val PWD_RESET_REQ = "PWD_RESET_REQ"
    const val USER_REGISTER = "USER_REGISTER"
}
