package com.example.campusmart.ui.register

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.campusmart.R
import com.example.campusmart.ui.theme.CampusMartTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onRoleChange: (Role) -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onInstagramUsernameChange: (String) -> Unit,
    onTwitterUsernameChange: (String) -> Unit,
    onWhatsappNumberChange: (String) -> Unit,
    onStoreNameChange: (String) -> Unit,
    onStoreDescriptionChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onOtherCategoryChange: (String) -> Unit,
    onLocationChange: (CampusLocation) -> Unit,
    onPhotoSelected: (String?) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onDismissSuccessDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onPhotoSelected(uri?.toString()) }
    )

    if (uiState.showSuccessDialog) {
        EmailVerificationDialog(onDismiss = onDismissSuccessDialog)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 48.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF12A37B)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.register_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(id = R.string.register_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Role Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(id = R.string.register_select_role),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoleButton(
                            isSelected = uiState.selectedRole == Role.BUYER,
                            onClick = { onRoleChange(Role.BUYER) },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.ShoppingCart,
                            label = stringResource(id = R.string.register_role_buyer)
                        )
                        RoleButton(
                            isSelected = uiState.selectedRole == Role.SELLER,
                            onClick = { onRoleChange(Role.SELLER) },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Person,
                            label = stringResource(id = R.string.register_role_seller)
                        )
                    }
                }

                // Base Fields
                FormField(
                    label = stringResource(id = R.string.register_full_name_label),
                    value = uiState.fullName,
                    onValueChange = onFullNameChange,
                    placeholder = stringResource(id = R.string.register_full_name_placeholder),
                    leadingIcon = Icons.Outlined.Person,
                    errorRes = uiState.fullNameErrorRes
                )

                FormField(
                    label = stringResource(id = R.string.register_email_label),
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    placeholder = stringResource(id = R.string.register_email_placeholder),
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    errorRes = uiState.emailErrorRes
                )

                FormField(
                    label = stringResource(id = R.string.register_contact_label),
                    value = uiState.contact,
                    onValueChange = onContactChange,
                    placeholder = stringResource(id = R.string.register_contact_placeholder),
                    leadingIcon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone,
                    errorRes = uiState.contactErrorRes
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FormField(
                        label = stringResource(id = R.string.register_password_label),
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        placeholder = stringResource(id = R.string.register_password_placeholder),
                        leadingIcon = Icons.Outlined.Lock,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisibility) {
                                Icon(
                                    imageVector = if (uiState.isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        errorRes = uiState.passwordErrorRes
                    )
                    
                    AnimatedVisibility(visible = uiState.password.isNotEmpty() && !uiState.isPasswordValid) {
                        PasswordRequirementsList(requirements = uiState.passwordRequirements)
                    }
                }

                // Seller Fields
                if (uiState.selectedRole == Role.SELLER) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Store Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12A37B)
                    )

                    FormField(
                        label = stringResource(id = R.string.register_store_name_label),
                        value = uiState.storeName,
                        onValueChange = onStoreNameChange,
                        placeholder = stringResource(id = R.string.register_store_name_placeholder),
                        leadingIcon = Icons.Outlined.Business
                    )

                    FormField(
                        label = stringResource(id = R.string.register_store_description_label),
                        value = uiState.storeDescription,
                        onValueChange = onStoreDescriptionChange,
                        placeholder = stringResource(id = R.string.register_store_description_placeholder),
                        leadingIcon = Icons.Outlined.Description
                    )

                    var expanded by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(id = R.string.register_category_label),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = uiState.selectedCategory,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text(text = stringResource(id = R.string.register_category_placeholder)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                uiState.categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(text = category.name) },
                                        onClick = {
                                            onCategoryChange(category.name)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.showOtherCategoryField) {
                        FormField(
                            label = stringResource(id = R.string.register_other_category_label),
                            value = uiState.otherCategory,
                            onValueChange = onOtherCategoryChange,
                            placeholder = stringResource(id = R.string.register_other_category_placeholder),
                            leadingIcon = Icons.Outlined.Category
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Socials & Contact",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12A37B)
                    )

                    FormField(
                        label = stringResource(id = R.string.register_whatsapp_label),
                        value = uiState.whatsappNumber,
                        onValueChange = onWhatsappNumberChange,
                        placeholder = stringResource(id = R.string.register_whatsapp_placeholder),
                        leadingIcon = Icons.Outlined.Phone,
                        keyboardType = KeyboardType.Phone,
                        errorRes = uiState.whatsappErrorRes
                    )

                    FormField(
                        label = stringResource(id = R.string.register_instagram_label),
                        value = uiState.instagramUsername,
                        onValueChange = onInstagramUsernameChange,
                        placeholder = stringResource(id = R.string.register_instagram_placeholder),
                        leadingIcon = Icons.Outlined.AlternateEmail
                    )

                    FormField(
                        label = stringResource(id = R.string.register_twitter_label),
                        value = uiState.twitterUsername,
                        onValueChange = onTwitterUsernameChange,
                        placeholder = stringResource(id = R.string.register_twitter_placeholder),
                        leadingIcon = Icons.Outlined.AlternateEmail
                    )
                }

                // Location
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            id = if (uiState.selectedRole == Role.BUYER) R.string.register_campus_location_label 
                                 else R.string.register_store_location_label
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(Modifier.selectableGroup()) {
                        LocationOption(
                            text = "Main Campus",
                            selected = uiState.location == CampusLocation.MAIN_CAMPUS,
                            onClick = { onLocationChange(CampusLocation.MAIN_CAMPUS) }
                        )
                        LocationOption(
                            text = "Kampala Campus",
                            selected = uiState.location == CampusLocation.KAMPALA_CAMPUS,
                            onClick = { onLocationChange(CampusLocation.KAMPALA_CAMPUS) }
                        )
                    }
                }

                // Profile Photo Upload
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(id = R.string.register_upload_photo_label),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { 
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.profilePhotoUri != null) {
                            AsyncImage(
                                model = uiState.profilePhotoUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Outlined.AddAPhoto, null, tint = Color(0xFF12A37B), modifier = Modifier.size(32.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    stringResource(id = R.string.register_upload_photo_placeholder),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onRegisterClick,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(Modifier.size(24.dp), Color.White, 2.dp)
                    } else {
                        Text(stringResource(id = R.string.register_button), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(id = R.string.register_already_have_account), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onLoginClick) {
                Text(stringResource(id = R.string.register_sign_in), color = Color(0xFF12A37B), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun EmailVerificationDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { /* Prevent dismiss on outside click */ },
        icon = {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color(0xFF12A37B).copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFF12A37B),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = "Confirm Your Email",
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "We've sent a verification link to your email address. Please check your inbox and also your spam folder to activate your account.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "You cannot sign in until you verify your email.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF12A37B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Got it, take me to Login")
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}

@Composable
fun PasswordRequirementsList(requirements: PasswordRequirements) {
    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequirementItem(label = "At least 8 characters", isMet = requirements.isLengthMet)
        RequirementItem(label = "Contains uppercase", isMet = requirements.hasUppercase)
        RequirementItem(label = "Contains lowercase", isMet = requirements.hasLowercase)
        RequirementItem(label = "Contains a number", isMet = requirements.hasDigit)
        RequirementItem(label = "Contains a special character", isMet = requirements.hasSpecialChar)
    }
}

@Composable
fun RequirementItem(label: String, isMet: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (isMet) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = if (isMet) Color(0xFF4CAF50) else Color.Gray
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = if (isMet) Color(0xFF4CAF50) else Color.Gray
        )
    }
}

@Composable
fun LocationOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = SemanticsRole.RadioButton
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected, 
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF12A37B))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
fun RoleButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color(0xFF12A37B) else Color.LightGray
    val contentColor = if (isSelected) Color(0xFF12A37B) else Color.Gray

    Surface(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        color = if (isSelected) Color(0xFF12A37B).copy(alpha = 0.05f) else Color.Transparent
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(24.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = contentColor, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    errorRes: Int? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = placeholder) },
            leadingIcon = { Icon(imageVector = leadingIcon, contentDescription = null, tint = if (value.isNotEmpty()) Color(0xFF12A37B) else Color.Gray) },
            trailingIcon = trailingIcon,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
            visualTransformation = visualTransformation,
            isError = errorRes != null,
            supportingText = errorRes?.let { { Text(text = stringResource(id = it)) } },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF12A37B),
                focusedLabelColor = Color(0xFF12A37B)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    CampusMartTheme {
        RegisterScreen(
            uiState = RegisterUiState(),
            onRoleChange = {},
            onFullNameChange = {},
            onEmailChange = {},
            onContactChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onInstagramUsernameChange = {},
            onTwitterUsernameChange = {},
            onWhatsappNumberChange = {},
            onStoreNameChange = {},
            onStoreDescriptionChange = {},
            onCategoryChange = {},
            onOtherCategoryChange = {},
            onLocationChange = {},
            onPhotoSelected = {},
            onRegisterClick = {},
            onLoginClick = {},
            onDismissSuccessDialog = {}
        )
    }
}
