package com.example.campusmart.ui.buyer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage

@Composable
fun BuyerProfileScreen(
    uiState: BuyerProfileUiState,
    onLogoutClick: () -> Unit,
    onCartClick: () -> Unit,
    onPasswordClick: () -> Unit,
    onPhotoClick: (String?) -> Unit,
    onEditFieldClick: (EditField, String) -> Unit,
    onEditValueChange: (String) -> Unit,
    onSaveFieldChange: () -> Unit,
    onDismissEditDialog: () -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
    onDismissPasswordDialog: () -> Unit,
    onContactAdmin: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleLogoutDialog: (Boolean) -> Unit = {}
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onPhotoClick(uri?.toString()) }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF12A37B), Color(0xFF0E8463))
                            ),
                            shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier
                                .size(110.dp)
                                .shadow(8.dp, CircleShape)
                                .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            shape = CircleShape,
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(3.dp, Color.White)
                        ) {
                            if (uiState.profilePhotoUri != null) {
                                AsyncImage(
                                    model = uiState.profilePhotoUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, null, tint = Color(0xFF12A37B), modifier = Modifier.size(50.dp))
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = Color(0xFF12A37B),
                            shadowElevation = 4.dp
                        ) {
                            Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.padding(8.dp).size(16.dp))
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    
                    Text(
                        uiState.user?.fullName ?: "Campus User",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2D312E)
                    )
                    Text(
                        uiState.user?.email ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ProfileCard(title = "Personal Information") {
                    ProfileInfoRow(
                        icon = Icons.Default.Email,
                        label = "Email Address",
                        value = uiState.user?.email ?: "Not set",
                        onClick = { onEditFieldClick(EditField.EMAIL, uiState.user?.email ?: "") }
                    )
                    ProfileInfoRow(
                        icon = Icons.Default.Phone,
                        label = "Phone Number",
                        value = uiState.user?.phoneNumber ?: "Not set",
                        onClick = { onEditFieldClick(EditField.PHONE, uiState.user?.phoneNumber ?: "") }
                    )
                    ProfileInfoRow(
                        icon = Icons.Default.LocationOn,
                        label = "Campus Location",
                        value = uiState.user?.campusLocation ?: "Not set",
                        onClick = { onEditFieldClick(EditField.CAMPUS, uiState.user?.campusLocation ?: "") }
                    )
                }

                ProfileCard(title = "Account Activities") {
                    ProfileActionRow(
                        icon = Icons.Default.ShoppingCart,
                        label = "My Cart",
                        badge = if (uiState.cartItemCount > 0) "${uiState.cartItemCount}" else null,
                        onClick = onCartClick
                    )
                    ProfileActionRow(
                        icon = Icons.Default.Lock,
                        label = "Security & Password",
                        onClick = onPasswordClick
                    )
                }

                ProfileCard(title = "Support") {
                    ProfileActionRow(
                        icon = Icons.Default.SupportAgent,
                        label = "Contact Admin",
                        onClick = onContactAdmin
                    )
                }

                Button(
                    onClick = { onToggleLogoutDialog(true) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFEBEE))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color(0xFFE57373))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Sign Out", color = Color(0xFFE57373), fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (uiState.showEditDialog) {
        Dialog(onDismissRequest = onDismissEditDialog) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Update ${uiState.editField?.name?.lowercase()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = uiState.editValue,
                        onValueChange = onEditValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissEditDialog) { Text("Cancel") }
                        Button(
                            onClick = onSaveFieldChange,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B))
                        ) { Text("Update") }
                    }
                }
            }
        }
    }

    if (uiState.showPasswordDialog) {
        Dialog(onDismissRequest = onDismissPasswordDialog) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Change Password",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Verify your current password to set a new one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = uiState.currentPassword,
                        onValueChange = onCurrentPasswordChange,
                        label = { Text("Current Password") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.newPassword,
                        onValueChange = onNewPasswordChange,
                        label = { Text("New Password") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissPasswordDialog) { Text("Cancel") }
                        Button(
                            onClick = onChangePassword,
                            enabled = !uiState.isChangingPassword,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B))
                        ) {
                            if (uiState.isChangingPassword) CircularProgressIndicator(Modifier.size(20.dp), Color.White, 2.dp)
                            else Text("Save Password")
                        }
                    }
                }
            }
        }
    }

    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { onToggleLogoutDialog(false) },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Logging Out?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Are you sure you want to sign out of Campus Mart?") },
            confirmButton = {
                Button(
                    onClick = { onToggleLogoutDialog(false); onLogoutClick() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Yes, Logout", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { onToggleLogoutDialog(false) }) { Text("Stay Connected", color = Color.Gray) }
            }
        )
    }
}

@Composable
fun ProfileCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.Gray)
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun ProfileInfoRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(modifier = Modifier.size(40.dp), color = Color(0xFFF1F8F5), shape = RoundedCornerShape(12.dp)) {
            Icon(icon, null, tint = Color(0xFF12A37B), modifier = Modifier.padding(10.dp))
        }
        Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
            Text(label, color = Color.Gray, fontSize = 11.sp)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2D312E))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
    }
}

@Composable
fun ProfileActionRow(icon: ImageVector, label: String, badge: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(modifier = Modifier.size(40.dp), color = Color(0xFFF1F8F5), shape = RoundedCornerShape(12.dp)) {
            Icon(icon, null, tint = Color(0xFF12A37B), modifier = Modifier.padding(10.dp))
        }
        Text(label, modifier = Modifier.padding(start = 16.dp).weight(1f), fontWeight = FontWeight.Bold, color = Color(0xFF2D312E))
        if (badge != null) {
            Surface(color = Color(0xFFE57373), shape = CircleShape) {
                Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
            Spacer(Modifier.width(8.dp))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
    }
}
