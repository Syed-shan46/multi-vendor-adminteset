package com.example.admintest.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.admintest.navigation.Screen
import com.example.admintest.viewmodel.AppViewModel

@Composable
fun RegisterScreen(navController: NavController, viewModel: AppViewModel = viewModel()) {
    var ownerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Create Vendor Account",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isOtpSent) "Enter OTP to Verify" else "Register via Mobile OTP",
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Owner Name Input
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Owner Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isOtpSent
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Mobile Input
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10) mobile = it },
                    label = { Text("Mobile Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isOtpSent
                )
                
                // OTP Input (Visible only after sending)
                AnimatedVisibility(visible = isOtpSent) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = otp,
                            onValueChange = { if (it.length <= 4) otp = it },
                            label = { Text("Enter 4-Digit OTP") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        // Stage 1: Send OTP
                        if (!isOtpSent) {
                            if (mobile.length == 10 && ownerName.isNotBlank()) {
                                viewModel.sendOtp(mobile, isRegister = true) {
                                    isOtpSent = true
                                }
                            } else {
                                viewModel.errorMessage = "Please enter Name & 10-digit Mobile"
                            }
                        }
                        // Stage 2: Verify & Register with Name
                        else {
                            if (otp.length == 4) {
                                viewModel.verifyOtp(mobile, otp, "vendor", ownerName, isRegister = true) {
                                    // Check status to determine next screen
                                    viewModel.checkVendorStatus { step ->
                                        val route = when (step) {
                                            1 -> Screen.VendorType.route
                                            2 -> Screen.VendorProfile.route
                                            3 -> Screen.VendorLocation.route
                                            4 -> Screen.VendorSubmit.route
                                            else -> Screen.Home.route
                                        }
                                        navController.navigate(route) {
                                            popUpTo("login_screen") { inclusive = true }
                                        }
                                    }
                                }
                            } else {
                                viewModel.errorMessage = "Enter valid OTP"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = if (isOtpSent) "Verify & Register" else "Send OTP")
                    }
                }

                // Error Message
                if (viewModel.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = viewModel.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )
                }

                if (isOtpSent) {
                    TextButton(onClick = { isOtpSent = false; otp = "" }) {
                        Text("Change Details")
                    }
                } else {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Already have an account? Login")
                    }
                }
            }
        }
    }
}