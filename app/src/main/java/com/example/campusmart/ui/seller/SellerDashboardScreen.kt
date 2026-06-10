package com.example.campusmart.ui.seller

import android.net.Uri
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.campusmart.data.model.Product
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import java.util.TimeZone
import java.util.Calendar
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(
    uiState: SellerDashboardUiState,
    onLogoutClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSaveProductClick: () -> Unit,
    onDeleteProductClick: (String) -> Unit,
    onEditProductClick: (Product) -> Unit,
    onProductNameChange: (String) -> Unit,
    onProductDescriptionChange: (String) -> Unit,
    onProductPriceChange: (String) -> Unit,
    onProductUnitChange: (String) -> Unit,
    onProductConditionChange: (ProductCondition) -> Unit,
    onProductCategoryChange: (String) -> Unit,
    onOtherCategoryChange: (String) -> Unit,
    onProductImageSelected: (String?) -> Unit,
    toggleAddProductDialog: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onToggleLogoutDialog: (Boolean) -> Unit = {},
    onSelectTab: (DashboardTab) -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize().background(Color(0xFFEAF3EE))) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderSection(
                userName = uiState.userName,
                userProfilePhoto = uiState.userProfilePhoto,
                onLogoutClick = { onToggleLogoutDialog(true) },
                onProfileClick = onProfileClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatisticsCard(activeListings = uiState.activeListingsCount)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSelectTab(DashboardTab.MY_PRODUCTS) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedTab == DashboardTab.MY_PRODUCTS) Color(0xFF12A37B) else Color.LightGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "My Products",
                            color = if (uiState.selectedTab == DashboardTab.MY_PRODUCTS) Color.White else Color.DarkGray
                        )
                    }
                    Button(
                        onClick = { onSelectTab(DashboardTab.PRODUCTS_VIEWED) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedTab == DashboardTab.PRODUCTS_VIEWED) Color(0xFF12A37B) else Color.LightGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Products Viewed",
                            color = if (uiState.selectedTab == DashboardTab.PRODUCTS_VIEWED) Color.White else Color.DarkGray
                        )
                    }
                }

                // Show content based on selected tab
                if (uiState.selectedTab == DashboardTab.MY_PRODUCTS) {
                    // My Products Tab
                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF12A37B))
                        }
                    } else if (uiState.products.isEmpty()) {
                        Text(
                            text = "No products found. Add your first product!",
                            modifier = Modifier.padding(top = 32.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        uiState.products.forEach { product ->
                            ProductItem(
                                product = product,
                                onEdit = { onEditProductClick(product) },
                                onDelete = { product.productId?.let { onDeleteProductClick(it) } }
                            )
                        }
                    }
                } else {
                    // Products Viewed Tab
                    if (uiState.productViews.isEmpty()) {
                        Text(
                            text = "No product views yet. Your products will show up here when buyers view them!",
                            modifier = Modifier.padding(top = 32.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        uiState.productViews.forEach { view ->
                            ProductViewNotificationItem(productView = view)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        FloatingActionButton(
            onClick = { toggleAddProductDialog(true) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = Color(0xFF12A37B),
            contentColor = Color.White
        ) { Icon(Icons.Default.Add, "Add Product") }

        if (uiState.showAddProductDialog) {
            AddProductDialog(
                uiState = uiState,
                onProductNameChange = onProductNameChange,
                onProductDescriptionChange = onProductDescriptionChange,
                onProductPriceChange = onProductPriceChange,
                onProductUnitChange = onProductUnitChange,
                onProductConditionChange = onProductConditionChange,
                onProductCategoryChange = onProductCategoryChange,
                onOtherCategoryChange = onOtherCategoryChange,
                onProductImageSelected = onProductImageSelected,
                onDismiss = { toggleAddProductDialog(false) },
                onConfirm = onSaveProductClick
            )
        }

        if (uiState.showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { onToggleLogoutDialog(false) },
                title = { Text("Logout", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to log out from your account?") },
                confirmButton = {
                    Button(
                        onClick = {
                            onToggleLogoutDialog(false)
                            onLogoutClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Logout", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onToggleLogoutDialog(false) }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun HeaderSection(
    userName: String,
    userProfilePhoto: String?,
    onLogoutClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        color = Color(0xFF12A37B),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Seller Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Welcome back, $userName!", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
                
                Surface(
                    onClick = onProfileClick,
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!userProfilePhoto.isNullOrEmpty()) {
                            AsyncImage(
                                model = userProfilePhoto,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color(0xFF12A37B),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Row(modifier = Modifier.clickable { onLogoutClick() }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Logout", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun StatisticsCard(activeListings: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Statistics", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth().background(Color(0xFFEAF3EE), RoundedCornerShape(8.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(48.dp).background(Color(0xFF12A37B), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Inventory, null, tint = Color.White)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("Active Listings", fontSize = 14.sp)
                    Text("$activeListings", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val formattedPrice = formatter.format(product.price.toInt())

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(product.category, color = Color.Gray, fontSize = 12.sp)
                Text(
                    text = "UGX: $formattedPrice",
                    color = Color(0xFF12A37B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp), tint = Color(0xFF12A37B))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", color = Color(0xFF12A37B), fontSize = 12.sp)
                    }
                }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = Color.Red)
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    uiState: SellerDashboardUiState,
    onProductNameChange: (String) -> Unit,
    onProductDescriptionChange: (String) -> Unit,
    onProductPriceChange: (String) -> Unit,
    onProductUnitChange: (String) -> Unit,
    onProductConditionChange: (ProductCondition) -> Unit,
    onProductCategoryChange: (String) -> Unit,
    onOtherCategoryChange: (String) -> Unit,
    onProductImageSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onProductImageSelected(uri?.toString()) }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isAddingProduct,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B))
            ) {
                if (uiState.isAddingProduct) CircularProgressIndicator(Modifier.size(20.dp), Color.White, 2.dp)
                else Text(if (uiState.editingProductId == null) "Create Listing" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = Color.Gray)
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (uiState.editingProductId == null) "New Listing" else "Update Listing",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Fill in the details below", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Media Section
                Text("Product Photo", style = MaterialTheme.typography.labelLarge, color = Color(0xFF12A37B), fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.productImageUri != null) {
                        AsyncImage(model = uiState.productImageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.FileUpload, null, tint = Color(0xFF12A37B), modifier = Modifier.size(32.dp))
                            Text("Select an image*", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                // Basic Info Section
                Text("Basic Information", style = MaterialTheme.typography.labelLarge, color = Color(0xFF12A37B), fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = uiState.productName,
                    onValueChange = onProductNameChange,
                    label = { Text("Product Name*") },
                    leadingIcon = { Icon(Icons.Default.Label, null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = uiState.productCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category*") },
                        leadingIcon = { Icon(Icons.Outlined.Category, null, tint = Color.Gray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        uiState.categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { onProductCategoryChange(cat.name); expanded = false })
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.showOtherCategoryField) {
                    OutlinedTextField(
                        value = uiState.otherCategory,
                        onValueChange = onOtherCategoryChange,
                        label = { Text("Specify Category*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                // Pricing Section
                Text("Pricing & Condition", style = MaterialTheme.typography.labelLarge, color = Color(0xFF12A37B), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.productPrice,
                        onValueChange = onProductPriceChange,
                        label = { Text("Price (UGX)*") },
                        leadingIcon = { Icon(Icons.Outlined.Payments, null, tint = Color.Gray) },
                        modifier = Modifier.weight(1.2f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = uiState.productUnit,
                        onValueChange = onProductUnitChange,
                        label = { Text("Unit*") },
                        placeholder = { Text("e.g. 2kg") },
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Column {
                    Text("Condition*", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConditionChip(
                            label = "First Hand",
                            selected = uiState.productCondition == ProductCondition.NEW,
                            onClick = { onProductConditionChange(ProductCondition.NEW) }
                        )
                        ConditionChip(
                            label = "Used",
                            selected = uiState.productCondition == ProductCondition.USED,
                            onClick = { onProductConditionChange(ProductCondition.USED) }
                        )
                    }
                }

                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                // Description Section
                Text("Additional Info", style = MaterialTheme.typography.labelLarge, color = Color(0xFF12A37B), fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = uiState.productDescription,
                    onValueChange = onProductDescriptionChange,
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConditionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF12A37B).copy(alpha = 0.1f),
            selectedLabelColor = Color(0xFF12A37B),
            selectedLeadingIconColor = Color(0xFF12A37B)
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun ProductViewNotificationItem(productView: com.example.campusmart.data.model.ProductView) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Robust time formatting logic
    val displayTime = remember(productView.viewedAt) {
        try {
            // 1. Standardize format for parsing (Supabase often uses 'T' and decimals)
            val cleanTimestamp = productView.viewedAt
                .replace("T", " ")
                .substringBefore(".")
                .let { if (it.endsWith("Z")) it.substringBefore("Z") else it }
            
            // 2. Parse as UTC (Assuming DB stores in UTC)
            val utcFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = utcFormat.parse(cleanTimestamp)
            
            if (date != null) {
                val now = System.currentTimeMillis()
                val viewingMillis = date.time
                
                // 3. Localized formats
                val localTimeFormat = android.text.format.DateFormat.getTimeFormat(context)
                val localDateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                
                val calendar = Calendar.getInstance()
                val currentDay = calendar.get(Calendar.DAY_OF_YEAR)
                calendar.time = date
                val viewDay = calendar.get(Calendar.DAY_OF_YEAR)
                
                val datePart = when {
                    currentDay == viewDay -> "Today"
                    currentDay - viewDay == 1 -> "Yesterday"
                    else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
                }
                
                val timePart = localTimeFormat.format(date)
                
                // 5. Relative time (e.g., "5 mins ago")
                val relative = DateUtils.getRelativeTimeSpanString(
                    Math.min(viewingMillis, now), // Clamp to now
                    now,
                    DateUtils.MINUTE_IN_MILLIS,
                    DateUtils.FORMAT_ABBREV_RELATIVE
                ).toString()
                
                "$datePart, $timePart ($relative)"
            } else {
                productView.viewedAt
            }
        } catch (e: Exception) {
            productView.viewedAt
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Product image instead of Eye icon
            if (!productView.productImageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = productView.productImageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.size(48.dp),
                    color = Color(0xFF12A37B).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Product viewed",
                            tint = Color(0xFF12A37B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Info
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    text = productView.productName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Viewed by ${productView.buyerName}",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = displayTime,
                    color = Color(0xFF12A37B),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
