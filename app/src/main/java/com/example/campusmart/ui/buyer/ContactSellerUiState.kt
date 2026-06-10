package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User

data class ContactSellerUiState(
    val seller: Seller? = null,
    val sellerUser: User? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

