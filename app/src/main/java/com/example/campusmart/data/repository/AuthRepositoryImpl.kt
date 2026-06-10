package com.example.campusmart.data.repository

import android.util.Log
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class AuthRepositoryImpl : AuthRepository {

    private val auth = SupabaseModule.client.auth
    private val postgrest = SupabaseModule.client.postgrest
    private val storage = SupabaseModule.client.storage

    override suspend fun signUp(
        user: User,
        password: String,
        seller: Seller?,
        profileImageBytes: ByteArray?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d("AuthRepo", "Signup process started for ${user.email}")

            var finalProfilePhoto = user.profilePhoto
            if (profileImageBytes != null) {
                try {
                    finalProfilePhoto = uploadProfileImage(profileImageBytes)
                    Log.d("AuthRepo", "Profile image uploaded: $finalProfilePhoto")
                } catch (e: Exception) {
                    Log.e("AuthRepo", "Profile image upload failed, continuing with original path", e)
                }
            }

            // 1. Create Auth User with ALL data in metadata.
            val userInfo = auth.signUpWith<Email.Config, UserInfo, Email>(
                provider = Email,
                redirectUrl = "campusmart://login"
            ) {
                this.email = user.email
                this.password = password
                data = buildJsonObject {
                    put("full_name", user.fullName ?: "")
                    put("campus_location", user.campusLocation ?: "")
                    put("phone_number", user.phoneNumber ?: "")
                    put("profile_photo", finalProfilePhoto ?: "")
                    put("role", user.role)
                    
                    if (seller != null) {
                        put("store_name", seller.storeName)
                        put("category", seller.category)
                        put("store_description", seller.storeDescription ?: "")
                        put("whatsapp_number", seller.whatsappNumber ?: "")
                        put("instagram_handle", seller.instagramHandle ?: "")
                        put("twitter_handle", seller.twitterHandle ?: "")
                        put("tagline", seller.tagline ?: "")
                    }
                }
            }

            val uid = userInfo?.id ?: throw Exception("Failed to retrieve user ID from signup.")

            // 2. Attempt manual sync. 
            try {
                val userWithId = user.copy(userId = uid, profilePhoto = finalProfilePhoto)
                postgrest["users"].upsert(userWithId)
                if (seller != null) {
                    val sellerWithId = seller.copy(userId = uid)
                    postgrest["sellers"].upsert(sellerWithId)
                }
                Log.d("AuthRepo", "Initial manual sync successful.")
            } catch (e: Exception) {
                Log.w("AuthRepo", "Initial sync blocked (Expected if email confirmation is on). Data is safe in Metadata.")
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AuthRepo", "Signup failed completely", e)
            Result.failure(e)
        }
    }

    private suspend fun uploadProfileImage(bytes: ByteArray): String {
        val fileName = "profiles/${UUID.randomUUID()}.jpg"
        val bucket = storage["products"] // Reverted to 'products' bucket
        bucket.upload(fileName, bytes) {
            upsert = true
        }
        return bucket.publicUrl(fileName)
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<UserInfo> = withContext(Dispatchers.IO) {
        try {
            auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            val user = auth.currentUserOrNull() ?: throw Exception("Login succeeded but session is invalid.")
            Result.success(user)
        } catch (e: Exception) {
            Log.e("AuthRepo", "Login failed", e)
            val errorMsg = if (e.message?.contains("credentials", true) == true)
                "Incorrect email or password." else e.message ?: "Login failed."
            Result.failure(Exception(errorMsg))
        }
    }

    override suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkEmailExists(email: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["users"]
                .select { filter { eq("email", email) } }
                .decodeList<User>()
            Result.success(response.isNotEmpty())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkPhoneExists(phone: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest["users"]
                .select { filter { eq("phone_number", phone) } }
                .decodeList<User>()
            Result.success(response.isNotEmpty())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
