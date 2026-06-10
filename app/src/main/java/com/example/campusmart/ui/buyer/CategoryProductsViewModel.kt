package com.example.campusmart.ui.buyer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.repository.ProductRepository
import com.example.campusmart.data.repository.ProductRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryProductsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val productRepository: ProductRepository = ProductRepositoryImpl(application)

    private val _uiState = MutableStateFlow(CategoryProductsUiState())
    val uiState: StateFlow<CategoryProductsUiState> = _uiState.asStateFlow()

    fun loadProducts(categoryName: String) {
        _uiState.update { it.copy(categoryName = categoryName, isLoading = true) }
        viewModelScope.launch {
            val result = productRepository.getProductsByCategory(categoryName)
            result.onSuccess { products ->
                _uiState.update { it.copy(products = products, isLoading = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
