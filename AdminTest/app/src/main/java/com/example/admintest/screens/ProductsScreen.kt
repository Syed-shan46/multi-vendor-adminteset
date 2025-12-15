package com.example.admintest.screens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.admintest.viewmodel.AppViewModel
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProductsScreen(navController: NavController, viewModel: AppViewModel = viewModel()) {
    LaunchedEffect(viewModel.vendorDetails) {
        if (viewModel.vendorDetails != null) {
            viewModel.fetchMyProducts()
        }
    }
    
    // State for delete dialog
    var showDeleteDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<com.example.admintest.data.model.ProductItem?>(null) }
    
    if (showDeleteDialog && productToDelete != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete '${productToDelete?.displayName}'?") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    productToDelete?.let { viewModel.deleteProduct(it) }
                    showDeleteDialog = false
                    productToDelete = null
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDeleteDialog = false }) {
                    Text("No")
                }
            }
        )
    }

    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        
        if (viewModel.vendorProducts.isEmpty()) {
            item {
                Text("No products found. Add some!")
            }
        }
        
        items(viewModel.vendorProducts) { product ->
            ProductItemCard(
                product = product, 
                onToggleStatus = { viewModel.toggleProductStatus(product) },
                onEdit = { navController.navigate("edit_product/${product._id}") },
                onDelete = {
                    productToDelete = product
                    showDeleteDialog = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ProductItemCard(product: com.example.admintest.data.model.ProductItem, onToggleStatus: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp), // Increased height for actions
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image
            if (!product.displayImage.isNullOrEmpty()) {
                AsyncImage(
                    model = product.displayImage,
                    contentDescription = product.displayName,
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                 androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth(0.3f).fillMaxSize().padding(8.dp), contentAlignment=Alignment.Center) {
                     Text("No Image")
                 }
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                Text(text = product.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text(text = "₹${product.displayPrice}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text(text = product.displaySubtitle, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.Gray)
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Action Buttons
                Row(verticalAlignment = Alignment.CenterVertically) {
                     androidx.compose.material3.IconButton(onClick = onEdit) {
                        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Edit", tint = androidx.compose.ui.graphics.Color.Blue)
                    }
                    androidx.compose.material3.IconButton(onClick = onDelete) {
                        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Delete", tint = androidx.compose.ui.graphics.Color.Red)
                    }
                }
            }
            
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Switch(
                    checked = product.isAvailable,
                    onCheckedChange = { onToggleStatus() }
                )
                Text(
                    text = if(product.isAvailable) "Active" else "Inactive", 
                    style = MaterialTheme.typography.labelSmall,
                    color = if(product.isAvailable) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Gray
                )
            }
        }
    }
}