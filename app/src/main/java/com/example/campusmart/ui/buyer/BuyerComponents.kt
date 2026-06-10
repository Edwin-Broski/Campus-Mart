package com.example.campusmart.ui.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.campusmart.data.model.Category
import com.example.campusmart.data.model.Product
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SectionHeader(title: String, onViewAllClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2D312E)
        )
        TextButton(onClick = onViewAllClick) {
            Text("View All", color = Color(0xFF12A37B), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CategoryItem(category: Category, onClick: () -> Unit) {
    val bgColor = try { Color(category.bgColor?.toColorInt() ?: 0xFFEAF3EE.toInt()) } catch (e: Exception) { Color(0xFFEAF3EE) }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(22.dp),
            color = bgColor.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = category.iconUrl,
                    contentDescription = category.name,
                    modifier = Modifier.size(38.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            category.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A4A4A)
        )
    }
}

@Composable
fun ProductCardSmall(product: Product, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val formattedPrice = NumberFormat.getNumberInstance(Locale.US).format(product.price.toInt())
    
    Card(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(24.dp), spotColor = Color(0xFF12A37B))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box(modifier = Modifier.padding(8.dp)) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(
                    text = product.name, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 15.sp, 
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.Gray, modifier = Modifier.size(11.dp))
                    Text(text = product.location ?: "Main Campus", color = Color.Gray, fontSize = 11.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UGX $formattedPrice", 
                        color = Color(0xFF0E8463), 
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 15.sp
                    )
                    
                    Surface(
                        modifier = Modifier.size(34.dp),
                        color = Color(0xFF12A37B),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.padding(7.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItemHorizontal(product: Product, onClick: () -> Unit) {
    val formattedPrice = NumberFormat.getNumberInstance(Locale.US).format(product.price.toInt())

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(85.dp).clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp).weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("UGX $formattedPrice", color = Color(0xFF12A37B), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.Gray, modifier = Modifier.size(13.dp))
                    Text(product.location ?: "Kampala", color = Color.Gray, fontSize = 11.sp)
                }
            }
            IconButton(
                onClick = onClick,
                modifier = Modifier.background(Color(0xFFF1F8F5), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color(0xFF12A37B))
            }
        }
    }
}

@Composable
fun ProductOptionsDialog(
    product: Product,
    isAdding: Boolean,
    onAddToCart: () -> Unit,
    onContactSeller: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = { Text(product.name, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) },
        text = { Text("Secure this deal now. Add to your cart or chat with the seller.") },
        confirmButton = {
            Button(
                onClick = onAddToCart,
                enabled = !isAdding,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B))
            ) {
                if (isAdding) CircularProgressIndicator(Modifier.size(20.dp), Color.White, 2.dp)
                else Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add to Cart")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onContactSeller()
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Contact Seller", color = Color(0xFF12A37B))
            }
        }
    )
}
