package com.example.campusmart.ui.buyer

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@Composable
fun ContactSellerScreenWithViewModel(
    sellerId: String,
    onBackClick: () -> Unit,
    viewModel: ContactSellerViewModel
) {
    LaunchedEffect(sellerId) {
        viewModel.loadSellerInfo(sellerId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContactSellerScreen(
        uiState = uiState,
        onBackClick = onBackClick
    )
}

@Composable
fun ContactSellerScreen(
    uiState: ContactSellerUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF12A37B))
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF12A37B), Color(0xFF0E8463))
                                ),
                                shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBackClick,
                                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Store Profile",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(28.dp)),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                modifier = Modifier.size(90.dp),
                                shape = CircleShape,
                                color = Color(0xFFF1F8F5),
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF12A37B).copy(alpha = 0.1f))
                            ) {
                                if (!uiState.sellerUser?.profilePhoto.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = uiState.sellerUser?.profilePhoto,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Default.Store, null, tint = Color(0xFF12A37B), modifier = Modifier.padding(20.dp))
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = uiState.seller?.storeName ?: "Official Store",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            if (uiState.seller?.isVerified == true) {
                                Surface(
                                    modifier = Modifier.padding(top = 6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF1ABC9C).copy(alpha = 0.1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Verified, null, tint = Color(0xFF1ABC9C), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Verified Seller", color = Color(0xFF1ABC9C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            
                            Text(
                                text = uiState.seller?.storeDescription ?: "No description provided.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                                Icon(Icons.Default.LocationOn, null, tint = Color(0xFF12A37B), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(uiState.sellerUser?.campusLocation ?: "Main Campus", color = Color.DarkGray, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Get in Touch",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2D312E)
                    )

                    uiState.seller?.whatsappNumber?.let { whatsapp ->
                        Button(
                            onClick = { openWhatsApp(context, whatsapp) },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(18.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, null)
                            Spacer(Modifier.width(12.dp))
                            Text("Chat on WhatsApp", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    uiState.sellerUser?.phoneNumber?.let { phone ->
                        ContactButton(
                            icon = Icons.Outlined.Phone,
                            label = "Direct Call",
                            subLabel = phone,
                            color = Color(0xFF12A37B),
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                context.startActivity(intent)
                            }
                        )
                    }

                    uiState.sellerUser?.email?.let { email ->
                        ContactButton(
                            icon = Icons.Outlined.Email,
                            label = "Send Email",
                            subLabel = email,
                            color = Color(0xFF4A90E2),
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                                context.startActivity(intent)
                            }
                        )
                    }

                    if (!uiState.seller?.instagramHandle.isNullOrEmpty() || !uiState.seller?.twitterHandle.isNullOrEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Social Handles", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            uiState.seller?.instagramHandle?.let { handle ->
                                SocialButton(Icons.Default.CameraAlt, "Instagram", Color(0xFFE1306C)) { openInstagram(context, handle) }
                            }
                            uiState.seller?.twitterHandle?.let { handle ->
                                SocialButton(Icons.Default.Public, "Twitter", Color(0xFF1DA1F2)) { openTwitter(context, handle) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactButton(icon: ImageVector, label: String, subLabel: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp), color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                Icon(icon, null, tint = color, modifier = Modifier.padding(10.dp))
            }
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subLabel, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun RowScope.SocialButton(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.weight(1f).height(50.dp).clickable { onClick() },
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

private fun openWhatsApp(context: Context, phoneNumber: String) {
    val cleanPhone = phoneNumber.replace(Regex("[^+\\d]"), "")
    val url = "https://wa.me/$cleanPhone"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.whatsapp")))
    }
}

private fun openInstagram(context: Context, handle: String) {
    val cleanHandle = handle.removePrefix("@")
    val url = "https://instagram.com/$cleanHandle"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        Log.e("ContactSeller", "Failed to open Instagram", e)
    }
}

private fun openTwitter(context: Context, handle: String) {
    val cleanHandle = handle.removePrefix("@")
    val url = "https://twitter.com/$cleanHandle"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        Log.e("ContactSeller", "Failed to open Twitter", e)
    }
}
