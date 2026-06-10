package com.example.campusmart.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.data.model.Category
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object CategorySetup {

    private val storage = SupabaseModule.client.storage
    private val postgrest = SupabaseModule.client.postgrest

    /**
     * Call this once to upload local icons to Supabase and populate the categories table.
     */
    suspend fun initializeCategories(context: Context) = withContext(Dispatchers.IO) {
        val categoriesToSetup = listOf(
            Triple("Electronics", android.R.drawable.ic_menu_manage, "#DDE7F0"),
            Triple("Clothes", android.R.drawable.ic_menu_crop, "#EADCF5"),
            Triple("Books", android.R.drawable.ic_menu_agenda, "#DDF5E3"),
            Triple("Stationery", android.R.drawable.ic_menu_edit, "#F5EAD9"),
            Triple("Food", android.R.drawable.ic_menu_compass, "#F5DDDD")
        )

        try {
            categoriesToSetup.forEach { (name, iconRes, bgColor) ->
                // 1. Convert drawable to bytes
                val bytes = drawableToByteArray(context, iconRes)
                val fileName = "${name.lowercase()}.png"
                
                // 2. Upload to 'categories' bucket
                val bucket = storage["categories"]
                bucket.upload(fileName, bytes) { upsert = true }
                val publicUrl = bucket.publicUrl(fileName)

                // 3. Upsert into categories table
                val category = Category(
                    name = name,
                    iconUrl = publicUrl,
                    bgColor = bgColor
                )
                postgrest["categories"].upsert(category) {
                    onConflict = "name"
                }
                Log.d("CategorySetup", "Setup $name successfully with URL: $publicUrl")
            }
        } catch (e: Exception) {
            Log.e("CategorySetup", "Setup failed", e)
        }
    }

    private fun drawableToByteArray(context: Context, drawableId: Int): ByteArray {
        val drawable = ContextCompat.getDrawable(context, drawableId) ?: return byteArrayOf()
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth.coerceAtLeast(1),
            drawable.intrinsicHeight.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }
}
