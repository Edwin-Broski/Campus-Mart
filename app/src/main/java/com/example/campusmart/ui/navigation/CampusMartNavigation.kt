package com.example.campusmart.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.ui.admin.AdminDashboardRoute
import com.example.campusmart.ui.admin.Admin2FARoute
import com.example.campusmart.ui.admin.AdminLoginRoute
import com.example.campusmart.ui.admin.AdminLoginViewModel
import com.example.campusmart.ui.admin.SystemLogsRoute
import com.example.campusmart.ui.buyer.*
import com.example.campusmart.ui.components.BuyerBottomNav
import com.example.campusmart.ui.login.LoginRoute
import com.example.campusmart.ui.register.RegisterRoute
import com.example.campusmart.ui.seller.SellerDashboardRoute
import com.example.campusmart.ui.seller.SellerProfileRoute
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.collectLatest

object CampusMartDestinations {
    const val LOGIN_ROUTE = "login"
    const val REGISTER_ROUTE = "register"
    const val SELLER_DASHBOARD_ROUTE = "seller_dashboard"
    const val BUYER_DASHBOARD_ROUTE = "buyer_dashboard"
    const val ADMIN_SECTION = "admin_section"
    const val ADMIN_LOGIN_ROUTE = "admin_login"
    const val ADMIN_2FA_ROUTE = "admin_2fa"
    const val ADMIN_DASHBOARD_ROUTE = "admin_dashboard"
    const val SYSTEM_LOGS_ROUTE = "system_logs"
    const val CATEGORIES_ROUTE = "categories"
    const val CATEGORY_PRODUCTS_ROUTE = "category_products"
    const val BUYER_PROFILE_ROUTE = "buyer_profile"
    const val SELLER_PROFILE_ROUTE = "seller_profile"
    const val CART_ROUTE = "cart"
    const val CONTACT_SELLER_ROUTE = "contact_seller"
    const val FEATURED_PRODUCTS_ROUTE = "featured_products"

    const val CATEGORY_NAME_ARG = "categoryName"
    const val SELLER_ID_ARG = "sellerId"
}

@Composable
fun CampusMartNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = CampusMartDestinations.LOGIN_ROUTE
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    LaunchedEffect(Unit) {
        SupabaseModule.client.auth.sessionStatus.collectLatest { status ->
            if (status is SessionStatus.Authenticated) {
                val user = status.session.user
                val role = user?.userMetadata?.get("role")?.toString()?.removeSurrounding("\"")
                
                if (currentRoute == CampusMartDestinations.LOGIN_ROUTE || currentRoute == CampusMartDestinations.REGISTER_ROUTE) {
                    if (role == "seller") {
                        navController.navigate(CampusMartDestinations.SELLER_DASHBOARD_ROUTE) { popUpTo(0) }
                    } else if (role == "buyer") {
                        navController.navigate(CampusMartDestinations.BUYER_DASHBOARD_ROUTE) { popUpTo(0) }
                    }
                }
            }
        }
    }

    var isBottomBarVisible by remember { mutableStateOf(true) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -1) isBottomBarVisible = false
                else if (available.y > 1) isBottomBarVisible = true
                return Offset.Zero
            }
        }
    }

    val buyerRoutes = listOf(
        CampusMartDestinations.BUYER_DASHBOARD_ROUTE,
        CampusMartDestinations.CATEGORIES_ROUTE,
        CampusMartDestinations.CART_ROUTE,
        "${CampusMartDestinations.CATEGORY_PRODUCTS_ROUTE}/{${CampusMartDestinations.CATEGORY_NAME_ARG}}",
        CampusMartDestinations.BUYER_PROFILE_ROUTE,
        "${CampusMartDestinations.CONTACT_SELLER_ROUTE}/{${CampusMartDestinations.SELLER_ID_ARG}}",
        CampusMartDestinations.FEATURED_PRODUCTS_ROUTE
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute in buyerRoutes) {
                AnimatedVisibility(
                    visible = isBottomBarVisible,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    BuyerBottomNav(
                        currentRoute = currentRoute,
                        onHomeClick = { navController.navigate(CampusMartDestinations.BUYER_DASHBOARD_ROUTE) { popUpTo(CampusMartDestinations.BUYER_DASHBOARD_ROUTE) { inclusive = true } } },
                        onCategoriesClick = { navController.navigate(CampusMartDestinations.CATEGORIES_ROUTE) },
                        onCartClick = { navController.navigate(CampusMartDestinations.CART_ROUTE) },
                        onProfileClick = { navController.navigate(CampusMartDestinations.BUYER_PROFILE_ROUTE) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding).nestedScroll(nestedScrollConnection)
        ) {
            composable(CampusMartDestinations.LOGIN_ROUTE) {
                LoginRoute(
                    onSignUpClick = { navController.navigate(CampusMartDestinations.REGISTER_ROUTE) },
                    onLoginClick = { isAdmin, email, password ->
                        if (isAdmin && email != null && password != null) {
                            navController.currentBackStackEntry?.savedStateHandle?.set("admin_user", email)
                            navController.currentBackStackEntry?.savedStateHandle?.set("admin_pass", password)
                            navController.navigate(CampusMartDestinations.ADMIN_SECTION)
                        } else {
                            val user = SupabaseModule.client.auth.currentUserOrNull()
                            val role = user?.userMetadata?.get("role")?.toString()?.removeSurrounding("\"")
                            if (role == "seller") navController.navigate(CampusMartDestinations.SELLER_DASHBOARD_ROUTE) { popUpTo(0) }
                            else navController.navigate(CampusMartDestinations.BUYER_DASHBOARD_ROUTE) { popUpTo(0) }
                        }
                    }
                )
            }

            navigation(
                startDestination = CampusMartDestinations.ADMIN_LOGIN_ROUTE,
                route = CampusMartDestinations.ADMIN_SECTION
            ) {
                composable(CampusMartDestinations.ADMIN_LOGIN_ROUTE) { entry ->
                    val viewModel: AdminLoginViewModel = viewModel(entry)
                    val loginEntry = remember(entry) { navController.previousBackStackEntry }
                    val adminUser = loginEntry?.savedStateHandle?.get<String>("admin_user")
                    val adminPass = loginEntry?.savedStateHandle?.get<String>("admin_pass")
                    
                    LaunchedEffect(adminUser, adminPass) {
                        if (adminUser != null && adminPass != null) {
                            viewModel.loginAdmin(adminUser, adminPass)
                            loginEntry.savedStateHandle.remove<String>("admin_user")
                            loginEntry.savedStateHandle.remove<String>("admin_pass")
                        }
                    }

                    AdminLoginRoute(
                        onLoginSuccess = { navController.navigate(CampusMartDestinations.ADMIN_2FA_ROUTE) },
                        onBackClick = { navController.popBackStack() },
                        viewModel = viewModel
                    )
                }
                composable(CampusMartDestinations.ADMIN_2FA_ROUTE) {
                    val loginEntry = remember(it) { navController.getBackStackEntry(CampusMartDestinations.ADMIN_LOGIN_ROUTE) }
                    val viewModel: AdminLoginViewModel = viewModel(loginEntry)
                    Admin2FARoute(
                        onVerificationSuccess = {
                            navController.navigate(CampusMartDestinations.ADMIN_DASHBOARD_ROUTE) {
                                popUpTo(CampusMartDestinations.ADMIN_SECTION) { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() },
                        viewModel = viewModel
                    )
                }
            }

            composable(CampusMartDestinations.ADMIN_DASHBOARD_ROUTE) {
                AdminDashboardRoute(
                    onLogoutClick = { navController.navigate(CampusMartDestinations.LOGIN_ROUTE) { popUpTo(0) } },
                    onLogsClick = { navController.navigate(CampusMartDestinations.SYSTEM_LOGS_ROUTE) }
                )
            }

            composable(CampusMartDestinations.SYSTEM_LOGS_ROUTE) {
                SystemLogsRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(CampusMartDestinations.REGISTER_ROUTE) {
                RegisterRoute(onLoginClick = { navController.popBackStack() }, onRegisterSuccess = { navController.navigate(CampusMartDestinations.LOGIN_ROUTE) { popUpTo(0) } })
            }
            
            composable(CampusMartDestinations.SELLER_DASHBOARD_ROUTE) {
                SellerDashboardRoute(
                    onLogoutClick = { navController.navigate(CampusMartDestinations.LOGIN_ROUTE) { popUpTo(0) } },
                    onProfileClick = { navController.navigate(CampusMartDestinations.SELLER_PROFILE_ROUTE) }
                )
            }
            
            composable(CampusMartDestinations.BUYER_DASHBOARD_ROUTE) {
                BuyerDashboardRoute(
                    onProductClick = { /* details handled by dialog in screen */ },
                    onCategoryItemClick = { name -> navController.navigate("${CampusMartDestinations.CATEGORY_PRODUCTS_ROUTE}/$name") },
                    onContactSeller = { sellerId ->
                        navController.navigate("${CampusMartDestinations.CONTACT_SELLER_ROUTE}/$sellerId")
                    },
                    onViewAllFeatured = {
                        navController.navigate(CampusMartDestinations.FEATURED_PRODUCTS_ROUTE)
                    },
                    onProfileClick = {
                        navController.navigate(CampusMartDestinations.BUYER_PROFILE_ROUTE)
                    }
                )
            }

            composable(CampusMartDestinations.FEATURED_PRODUCTS_ROUTE) {
                FeaturedProductsRoute(
                    onBackClick = { navController.popBackStack() },
                    onContactSeller = { sellerId ->
                        navController.navigate("${CampusMartDestinations.CONTACT_SELLER_ROUTE}/$sellerId")
                    }
                )
            }

            composable(CampusMartDestinations.CATEGORIES_ROUTE) {
                val vm: CategoryViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                CategoryScreen(uiState = state, onSearchQueryChange = vm::onSearchQueryChange, onCategoryClick = { navController.navigate("${CampusMartDestinations.CATEGORY_PRODUCTS_ROUTE}/${it.name}") })
            }

            composable(CampusMartDestinations.CART_ROUTE) {
                CartRoute(onContactSeller = { sellerId ->
                    navController.navigate("${CampusMartDestinations.CONTACT_SELLER_ROUTE}/$sellerId")
                })
            }

            composable(
                route = "${CampusMartDestinations.CATEGORY_PRODUCTS_ROUTE}/{${CampusMartDestinations.CATEGORY_NAME_ARG}}",
                arguments = listOf(navArgument(CampusMartDestinations.CATEGORY_NAME_ARG) { type = NavType.StringType })
            ) { entry ->
                val name = entry.arguments?.getString(CampusMartDestinations.CATEGORY_NAME_ARG) ?: ""
                val vm: CategoryProductsViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(name) { vm.loadProducts(name) }
                CategoryProductsScreen(
                    uiState = state, 
                    onBackClick = { navController.popBackStack() }, 
                    onProductClick = { }
                )
            }

            composable(CampusMartDestinations.BUYER_PROFILE_ROUTE) {
                BuyerProfileRoute(
                    onLogoutSuccess = { navController.navigate(CampusMartDestinations.LOGIN_ROUTE) { popUpTo(0) } },
                    onCartClick = { navController.navigate(CampusMartDestinations.CART_ROUTE) }
                )
            }
            
            composable(CampusMartDestinations.SELLER_PROFILE_ROUTE) {
                SellerProfileRoute(onBackClick = { navController.popBackStack() })
            }

            composable(
                route = "${CampusMartDestinations.CONTACT_SELLER_ROUTE}/{${CampusMartDestinations.SELLER_ID_ARG}}",
                arguments = listOf(navArgument(CampusMartDestinations.SELLER_ID_ARG) { type = NavType.StringType })
            ) { entry ->
                val sellerId = entry.arguments?.getString(CampusMartDestinations.SELLER_ID_ARG) ?: ""
                ContactSellerRoute(
                    sellerId = sellerId,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
