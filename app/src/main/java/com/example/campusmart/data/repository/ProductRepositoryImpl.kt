package com.example.campusmart.data.repository

import android.content.Context
import android.util.Log
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.LogEvents
import com.example.campusmart.data.model.Product
import com.example.campusmart.data.model.SystemLog
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class ProductRepositoryImpl(private val context: Context) : ProductRepository {

    private val postgrest = SupabaseModule.client.postgrest
    private val storage = SupabaseModule.client.storage
    private val systemLogRepository: SystemLogRepository = SystemLogRepositoryImpl()

    override suspend fun addProduct(product: Product, imageBytes: ByteArray?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            var finalImageUrl = product.imageUrl
            if (imageBytes != null) {
                finalImageUrl = uploadImage(imageBytes)
            }
            postgrest["products"].insert(product.copy(imageUrl = finalImageUrl))
            
            // Log successful product upload
            systemLogRepository.logEvent(
                SystemLog(
                    eventType = LogEvents.PRODUCT_UPLOAD,
                    message = "Product uploaded: ${product.name}",
                    userEmail = null, // Can fetch from current session if needed
                    userRole = "seller",
                    status = "success"
                )
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Add product failed", e)
            Result.failure(e)
        }
    }

    override suspend fun updateProduct(product: Product, imageBytes: ByteArray?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            var finalImageUrl = product.imageUrl
            if (imageBytes != null) {
                finalImageUrl = uploadImage(imageBytes)
            }
            postgrest["products"].update(product.copy(imageUrl = finalImageUrl)) {
                filter {
                    eq("product_id", product.productId!!)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Update product failed", e)
            Result.failure(e)
        }
    }

    private suspend fun uploadImage(bytes: ByteArray): String {
        val fileName = "products/${UUID.randomUUID()}.jpg"
        val bucket = storage["products"]
        bucket.upload(fileName, bytes) {
            upsert = true
        }
        return bucket.publicUrl(fileName)
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["products"].delete {
                filter {
                    eq("product_id", productId)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Delete failed", e)
            Result.failure(e)
        }
    }

    override suspend fun getSellerProducts(sellerId: String): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["products"]
                .select(Columns.ALL) {
                    filter {
                        eq("seller_id", sellerId)
                    }
                }
                .decodeList<Product>()
            Result.success(response)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Fetch failed", e)
            Result.failure(e)
        }
    }

    override suspend fun getAllProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["products"]
                .select(Columns.ALL)
                .decodeList<Product>()
            Result.success(response)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Fetch all failed", e)
            Result.failure(e)
        }
    }

    override suspend fun getProductsByCategory(categoryName: String): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["products"]
                .select(Columns.ALL) {
                    filter {
                        ilike("category", categoryName)
                    }
                }
                .decodeList<Product>()
            Result.success(response)
        } catch (e: Exception) {
            Log.e("ProductRepo", "Category fetch failed", e)
            Result.failure(e)
        }
    }
}
