package com.example.campusmart.ui.buyer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Category
import com.example.campusmart.data.repository.ProductRepository
import com.example.campusmart.data.repository.ProductRepositoryImpl
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {

    private val postgrest = SupabaseModule.client.postgrest

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        fetchCategories()
    }

    private fun fetchCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // 1. Fetch all categories
                val categories = postgrest["categories"]
                    .select(Columns.ALL)
                    .decodeList<Category>()

                // 2. Fetch all products to calculate counts (Simplified for now)
                val productsResult = postgrest["products"].select(Columns.ALL).decodeList<com.example.campusmart.data.model.Product>()
                
                val categoriesWithCount = categories.map { category ->
                    val count = productsResult.count { it.category == category.name }
                    CategoryWithCount(category, count)
                }

                _uiState.update { it.copy(
                    categories = categoriesWithCount,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                Log.e("CategoryVM", "Failed to fetch data", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
