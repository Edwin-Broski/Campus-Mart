package com.example.campusmart.data.repository

import com.example.campusmart.data.model.Product

interface ProductRepository {
    suspend fun addProduct(product: Product, imageBytes: ByteArray?): Result<Unit>
    suspend fun updateProduct(product: Product, imageBytes: ByteArray?): Result<Unit>
    suspend fun deleteProduct(productId: String): Result<Unit>
    suspend fun getSellerProducts(sellerId: String): Result<List<Product>>
    suspend fun getAllProducts(): Result<List<Product>>
    suspend fun getProductsByCategory(categoryName: String): Result<List<Product>>
}
