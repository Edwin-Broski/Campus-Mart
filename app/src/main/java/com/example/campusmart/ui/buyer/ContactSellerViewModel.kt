package com.example.campusmart.ui.buyer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Seller
import com.example.campusmart.data.model.User
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactSellerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ContactSellerUiState())
    val uiState: StateFlow<ContactSellerUiState> = _uiState

    fun loadSellerInfo(sellerId: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }

                val postgrest = SupabaseModule.client.postgrest

                // Fetch seller information
                val seller = postgrest["sellers"]
                    .select(Columns.ALL) { filter { eq("user_id", sellerId) } }
                    .decodeSingle<Seller>()

                // Fetch user information
                val sellerUser = postgrest["users"]
                    .select(Columns.ALL) { filter { eq("user_id", sellerId) } }
                    .decodeSingle<User>()

                _uiState.update {
                    it.copy(
                        seller = seller,
                        sellerUser = sellerUser,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Log.e("ContactSellerVM", "Failed to load seller info", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to load seller information"
                    )
                }
            }
        }
    }
}



