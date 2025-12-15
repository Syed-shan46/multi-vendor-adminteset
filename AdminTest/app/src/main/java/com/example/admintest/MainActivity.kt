package com.example.admintest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.admintest.navigation.MainScaffold
import com.example.admintest.ui.theme.AdminTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdminTestTheme {
                val navController = rememberNavController()
                MainScaffold(navController)
            }
        }
    }
}
