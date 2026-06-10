package com.example.campusmart.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.campusmart.ui.navigation.CampusMartDestinations

@Composable
fun BuyerBottomNav(
    currentRoute: String?,
    onHomeClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val homeSelected = currentRoute == CampusMartDestinations.BUYER_DASHBOARD_ROUTE
        NavigationBarItem(
            selected = homeSelected,
            onClick = onHomeClick,
            icon = { 
                Icon(
                    imageVector = if (homeSelected) Icons.Filled.Home else Icons.Outlined.Home, 
                    contentDescription = "Home"
                ) 
            },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF12A37B),
                selectedTextColor = Color(0xFF12A37B),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF12A37B).copy(alpha = 0.1f)
            )
        )
        
        val categorySelected = currentRoute == CampusMartDestinations.CATEGORIES_ROUTE
        NavigationBarItem(
            selected = categorySelected,
            onClick = onCategoriesClick,
            icon = { 
                Icon(
                    imageVector = if (categorySelected) Icons.Filled.Category else Icons.Outlined.Category, 
                    contentDescription = "Categories"
                ) 
            },
            label = { Text("Categories") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF12A37B),
                selectedTextColor = Color(0xFF12A37B),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF12A37B).copy(alpha = 0.1f)
            )
        )
        
        val cartSelected = currentRoute == CampusMartDestinations.CART_ROUTE
        NavigationBarItem(
            selected = cartSelected,
            onClick = onCartClick,
            icon = { 
                Icon(
                    imageVector = if (cartSelected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart, 
                    contentDescription = "Cart"
                ) 
            },
            label = { Text("Cart") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF12A37B),
                selectedTextColor = Color(0xFF12A37B),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF12A37B).copy(alpha = 0.1f)
            )
        )
        
        val profileSelected = currentRoute == CampusMartDestinations.BUYER_PROFILE_ROUTE
        NavigationBarItem(
            selected = profileSelected,
            onClick = onProfileClick,
            icon = { 
                Icon(
                    imageVector = if (profileSelected) Icons.Filled.Person else Icons.Outlined.Person, 
                    contentDescription = "Profile"
                ) 
            },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF12A37B),
                selectedTextColor = Color(0xFF12A37B),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF12A37B).copy(alpha = 0.1f)
            )
        )
    }
}
