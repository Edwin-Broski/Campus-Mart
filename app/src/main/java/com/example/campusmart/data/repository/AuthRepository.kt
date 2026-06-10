package com.example.campusmart.data.repository

import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User
import io.github.jan.supabase.auth.user.UserInfo

interface AuthRepository {
    suspend fun signUp(
        user: User,
        password: String,
        seller: Seller? = null,
        profileImageBytes: ByteArray? = null
    ): Result<Unit>

    suspend fun signIn(
        email: String,
        password: String
    ): Result<UserInfo>

    suspend fun signOut(): Result<Unit>

    suspend fun checkEmailExists(email: String): Result<Boolean>
    suspend fun checkPhoneExists(phone: String): Result<Boolean>
}
