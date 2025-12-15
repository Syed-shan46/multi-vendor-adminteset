package com.example.admintest.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.admintest.navigation.Screen
import com.example.admintest.viewmodel.AppViewModel

@Composable
fun VendorTypeScreen(navController: NavController, viewModel: AppViewModel) {
    var selectedType by remember { mutableStateOf("grocery") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Select Business Type", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        listOf("grocery", "restaurant", "supermarket").forEach { type ->
            Button(
                onClick = { selectedType = type },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedType == type) MaterialTheme.colorScheme.primary else Color.Gray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(type.replaceFirstChar { it.uppercase() })
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                viewModel.createVendor(selectedType) {
                    navController.navigate(Screen.VendorProfile.route)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (viewModel.isLoading) CircularProgressIndicator(color = Color.White)
            else Text("Continue")
        }

        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun VendorProfileScreen(navController: NavController, viewModel: AppViewModel) {
    var businessName by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Business Details", fontSize = 24.sp, modifier = Modifier.padding(vertical = 24.dp))

        OutlinedTextField(
            value = businessName,
            onValueChange = { businessName = it },
            label = { Text("Business Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = gstNumber,
            onValueChange = { gstNumber = it },
            label = { Text("GST Number") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                viewModel.createVendorProfile(businessName, gstNumber, description) {
                    navController.navigate(Screen.VendorLocation.route)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (viewModel.isLoading) CircularProgressIndicator(color = Color.White)
            else Text("Save & Next")
        }

        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun VendorLocationScreen(navController: NavController, viewModel: AppViewModel) {
    var address by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var deliveryRadius by remember { mutableStateOf("10") }
    var openTime by remember { mutableStateOf("09:00") }
    var closeTime by remember { mutableStateOf("21:00") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Location Details", fontSize = 24.sp, modifier = Modifier.padding(vertical = 24.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = pincode,
            onValueChange = { pincode = it },
            label = { Text("Pincode") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = deliveryRadius,
            onValueChange = { deliveryRadius = it },
            label = { Text("Delivery Radius (km)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeDropdown(
                label = "Opening Time",
                selectedTime = openTime,
                onTimeSelected = { openTime = it },
                modifier = Modifier.weight(1f)
            )
            TimeDropdown(
                label = "Closing Time",
                selectedTime = closeTime,
                onTimeSelected = { closeTime = it },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                // Mock Lat/Lng for now
                viewModel.createVendorLocation(address, pincode, deliveryRadius.toIntOrNull() ?: 10, openTime, closeTime) {
                    navController.navigate(Screen.VendorSubmit.route)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (viewModel.isLoading) CircularProgressIndicator(color = Color.White)
            else Text("Save & Next")
        }

        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun VendorSubmitScreen(navController: NavController, viewModel: AppViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Ready to Submit?", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text(
            "Your profile is complete. Submit for admin approval to start selling.",
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = {
                viewModel.submitVendor {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (viewModel.isLoading) CircularProgressIndicator(color = Color.White)
            else Text("Submit for Approval")
        }

        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
    }
}
