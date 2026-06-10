package com.example.campusmart.data.repository

import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Category
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CategoryRepositoryImpl : CategoryRepository {
    private val postgrest = SupabaseModule.client.postgrest

    override suspend fun getCategories(): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            val categories = postgrest["categories"]
                .select()
                .decodeList<Category>()
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
