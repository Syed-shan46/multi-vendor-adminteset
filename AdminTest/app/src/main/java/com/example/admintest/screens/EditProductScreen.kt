package com.example.admintest.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.admintest.data.model.Product
import com.example.admintest.data.model.RestaurantMenuItem
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.foundation.clickable
import com.example.admintest.viewmodel.AppViewModel
import androidx.compose.material.icons.Icons
import java.util.Locale

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(navController: NavController, viewModel: AppViewModel, productId: String) {
    val vendorType = viewModel.vendorDetails?.businessType ?: "grocery"
    
    // Ensure products are available (in case of refresh/direct nav)
    LaunchedEffect(Unit) {
        if (viewModel.vendorProducts.isEmpty()) {
            viewModel.fetchMyProducts()
        }
    }

    // Find product from VM list
    val productItem = viewModel.vendorProducts.find { it._id == productId }
    
    // States - Use remember(productItem) to update when data loads
    var productName by remember(productItem) { mutableStateOf(productItem?.displayName ?: "") }
    var productPrice by remember(productItem) { mutableStateOf(productItem?.displayPrice?.toString() ?: "") }
    var productCategory by remember(productItem) { mutableStateOf(
        if (productItem is Product) productItem.category 
        else if (productItem is RestaurantMenuItem) productItem.category 
        else ""
    ) }
    
    // Grocery Specific
    var productQuantity by remember(productItem) { mutableStateOf(
        if (productItem is Product) productItem.quantity ?: "" else ""
    )}
    
    // Restaurant Specific
    var vegType by remember(productItem) { mutableStateOf(
        if (productItem is RestaurantMenuItem) productItem.vegType else "Veg"
    )}
    var preparationTime by remember(productItem) { mutableStateOf(
        if (productItem is RestaurantMenuItem) productItem.preparationTime.toString() else "15"
    )}

    // Removed the manual LaunchedEffect since remember(productItem) handles the 'on load' update better for this case
    // We keep the fetch check
    LaunchedEffect(Unit) {
        if (viewModel.vendorProducts.isEmpty()) {
            viewModel.fetchMyProducts()
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Edit ${if (vendorType == "restaurant") "Item" else "Product"}", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(24.dp))
            
            // Note: Image editing skipped for simplicity in Edit Screen as requested, focused on details
            
            // Name
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Price
            OutlinedTextField(
                value = productPrice,
                onValueChange = { productPrice = it },
                label = { Text("Price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (vendorType == "restaurant") {
                // Prep Time
                OutlinedTextField(
                    value = preparationTime,
                    onValueChange = { preparationTime = it },
                    label = { Text("Prep Time (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Quantity (kept for grocery as it wasn't explicitly excluded like 'item screen' fields, but user said 'edit item screen... prep time' implying restaurant focus. I'll stick to preserving quantity for grocery as it's critical, but removing category/type for restaurant)
                OutlinedTextField(
                    value = productQuantity,
                    onValueChange = { productQuantity = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    val price = productPrice.toDoubleOrNull() ?: 0.0
                    if (vendorType == "restaurant") {
                        val prep = preparationTime.toIntOrNull() ?: 15
                        viewModel.updateRestaurantMenu(productId, productName, price, productCategory, vegType, prep) {
                            navController.popBackStack()
                        }
                    } else {
                        viewModel.updateGroceryProduct(productId, productName, price, productCategory, productQuantity) {
                             navController.popBackStack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isLoading
            ) {
                 if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = androidx.compose.ui.graphics.Color.White)
                } else {
                    Text("Update")
                }
            }
        }
    }
}
