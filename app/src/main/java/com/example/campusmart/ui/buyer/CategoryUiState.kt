package com.example.campusmart.ui.buyer

import com.example.campusmart.data.model.Category

data class CategoryUiState(
    val categories: List<CategoryWithCount> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)

data class CategoryWithCount(
    val category: Category,
    val itemCount: Int = 0
)
