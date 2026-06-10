package com.example.campusmart.data.repository

import com.example.campusmart.data.model.Category

interface CategoryRepository {
    suspend fun getCategories(): Result<List<Category>>
}
