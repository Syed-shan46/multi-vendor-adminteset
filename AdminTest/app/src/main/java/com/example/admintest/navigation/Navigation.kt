package com.example.admintest.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.admintest.screens.AddProductScreen
import com.example.admintest.screens.CartScreen
import com.example.admintest.screens.EditScreen
import com.example.admintest.screens.EditProductScreen
import com.example.admintest.screens.EditProfileScreen
import com.example.admintest.screens.OrdersScreen
import com.example.admintest.screens.HomeScreen
import com.example.admintest.screens.LoginScreen
import com.example.admintest.screens.ProductsScreen
import com.example.admintest.screens.ProfileScreen
import com.example.admintest.screens.RegisterScreen
import com.example.admintest.screens.SearchScreen
import com.example.admintest.screens.VerifyOtpScreen
import com.example.admintest.screens.VendorTypeScreen
import com.example.admintest.screens.VendorProfileScreen
import com.example.admintest.screens.VendorLocationScreen
import com.example.admintest.screens.VendorSubmitScreen
import com.example.admintest.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val allScreens = bottomNavItems + Screen.Edit + Screen.AddProduct + Screen.Login + Screen.VerifyOtp + Screen.Register
    val currentScreen = allScreens.find { it.route == currentRoute?.split("/")?.get(0) }

    // Show back arrow on detail screens
    val canNavigateBack = navController.previousBackStackEntry != null
    val showBackArrow = canNavigateBack && (currentScreen == Screen.Edit || currentScreen == Screen.AddProduct || currentScreen == Screen.VerifyOtp || currentScreen == Screen.Register)

    // Hide TopAppBar and BottomBar on authentication screens
    val showBars = currentScreen != Screen.Login && currentScreen != Screen.VerifyOtp && currentScreen != Screen.Register

    // Shared ViewModel scoped to the parent (Activity/Fragment)
    val sharedViewModel: AppViewModel = viewModel()

    Scaffold(
        topBar = {
            if (showBars) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    title = { Text(currentScreen?.title ?: "") },
                    navigationIcon = {
                        if (showBackArrow) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentScreen == Screen.Products) {
                            IconButton(onClick = { navController.navigate(Screen.AddProduct.route) }) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Product",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                )
            }
        },
        bottomBar = { if (showBars) BottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (sharedViewModel.authToken != null) Screen.Home.route else Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) { LoginScreen(navController, sharedViewModel) }
            composable(Screen.Register.route) { RegisterScreen(navController, sharedViewModel) }
            composable(
                route = "${Screen.VerifyOtp.route}/{mobileNumber}",
                arguments = listOf(navArgument("mobileNumber") { type = NavType.StringType })
            ) { backStackEntry ->
                val mobileNumber = backStackEntry.arguments?.getString("mobileNumber") ?: ""
                VerifyOtpScreen(navController, mobileNumber) // VerifyOtp might need VM too if it does logic, assuming it's legacy or simple
            }
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Products.route) { ProductsScreen(navController) }
            composable(Screen.Cart.route) { CartScreen(navController) }
            composable(Screen.Profile.route) { ProfileScreen(navController, sharedViewModel) }
            composable(Screen.Edit.route) { EditScreen() }
            composable(Screen.AddProduct.route) { AddProductScreen(navController, sharedViewModel) }
            composable(
                route = Screen.EditProduct.route,
                arguments = listOf(androidx.navigation.navArgument("productId") { type = androidx.navigation.NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                EditProductScreen(navController, sharedViewModel, productId)
            }
            composable(Screen.EditProfile.route) { EditProfileScreen(navController, sharedViewModel) }
            
            // Onboarding Flow
            composable(Screen.VendorType.route) { VendorTypeScreen(navController, sharedViewModel) }
            composable(Screen.VendorProfile.route) { VendorProfileScreen(navController, sharedViewModel) }
            composable(Screen.VendorLocation.route) { VendorLocationScreen(navController, sharedViewModel) }
            composable(Screen.VendorSubmit.route) { VendorSubmitScreen(navController, sharedViewModel) }
            
            // Vendor Dashboard
            composable(Screen.Orders.route) { OrdersScreen(navController, sharedViewModel) }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
