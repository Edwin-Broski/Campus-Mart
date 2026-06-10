package com.example.campusmart.ui.buyer

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ContactSellerRoute(
    sellerId: String,
    onBackClick: () -> Unit
) {
    val viewModel: ContactSellerViewModel = viewModel()
    
    ContactSellerScreenWithViewModel(
        sellerId = sellerId,
        onBackClick = onBackClick,
        viewModel = viewModel
    )
}



