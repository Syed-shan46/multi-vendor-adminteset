package com.example.admintest.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.ui.graphics.vector.ImageVector

// 1. Centralized Navigation Definitions
sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {

    object Login : Screen("login", "Login", Icons.Default.Lock)
    object VerifyOtp : Screen("verifyOtp", "Verify OTP")
    object Register : Screen("register", "Register")

    object Home : Screen("home", "Home", Icons.Default.Home)
    object Products : Screen("products", "Products", Icons.Default.Store)
    object Cart : Screen("cart", "Cart", Icons.Default.ShoppingCart)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Edit : Screen("edit", "Edit Product")
    object AddProduct : Screen("addProduct", "Add Product")
    
    data object EditProduct : Screen("edit_product/{productId}", "Edit Product") {
        fun createRoute(productId: String) = "edit_product/$productId"
    }
    object EditProfile : Screen("edit_profile", "Edit Profile")

    // Onboarding
    object VendorType : Screen("vendor_type", "Business Type")
    object VendorProfile : Screen("vendor_profile", "Complete Profile")
    object VendorLocation : Screen("vendor_location", "Location Setup")
    object VendorSubmit : Screen("vendor_submit", "Submit for Approval")
    
    // Vendor Dashboard
    object Orders : Screen("vendor_orders", "Orders", Icons.Default.List)
}

// 2. Easy-to-Customize Bottom Navigation Items
val bottomNavItems = listOf(
    Screen.Home,
    Screen.Products,
    Screen.Orders,
    Screen.Cart,
    Screen.Profile
)
