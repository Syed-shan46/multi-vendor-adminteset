package com.example.admintest.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import com.example.admintest.data.model.Order
import com.example.admintest.viewmodel.AppViewModel

@Composable
fun OrdersScreen(navController: NavController, viewModel: AppViewModel = viewModel()) {
    
    LaunchedEffect(Unit) {
        viewModel.fetchVendorOrders()
    }

    val orders = viewModel.vendorOrders

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Orders", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Text("No orders received yet.", color = Color.Gray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(orders) { order ->
                    OrderItemCard(order, viewModel)
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(order: Order, viewModel: AppViewModel) {
    var showCancelDialog by remember { mutableStateOf(false) }

    if (showCancelDialog) {
        CancellationDialog(
            onDismiss = { showCancelDialog = false },
            onConfirm = { reason ->
                viewModel.updateOrderStatus(order._id, "Cancelled", reason)
                showCancelDialog = false
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Order #${order._id.takeLast(6)}", fontWeight = FontWeight.Bold)
                StatusBadge(order.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            // Items List
            order.items.forEach { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${item.quantity}x ${item.name}", style = MaterialTheme.typography.bodyMedium)
                    Text("₹${item.price * item.quantity}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Divider(Modifier.padding(vertical = 8.dp))
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", fontWeight = FontWeight.Bold)
                Text("₹${order.totalAmount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            if (order.cancellationReason != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Reason: ${order.cancellationReason}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            if (order.status == "Pending") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.updateOrderStatus(order._id, "Accepted") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Accept")
                    }
                    Button(
                        onClick = { showCancelDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Decline")
                    }
                }
            }
        }
    }
}

@Composable
fun CancellationDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val reasons = listOf("Out of Stock", "Shop Closed", "Too many orders", "Other")
    var selectedReason by remember { mutableStateOf(reasons[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Cancellation Reason") },
        text = {
            Column {
                reasons.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = (reason == selectedReason),
                            onClick = { selectedReason = reason }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = reason)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedReason) }) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun StatusBadge(status: String) {
    val color = when(status) {
        "Pending" -> Color(0xFFFFC107)
        "Accepted" -> Color(0xFF4CAF50)
        "Cancelled" -> Color(0xFFF44336)
        else -> Color.Gray
    }
    Surface(color = color.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small) {
        Text(
            text = status,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}