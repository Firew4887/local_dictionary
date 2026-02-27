package com.example.kaffinnono

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kaffinnono.mainscreen.MainScreenWithBottomNav
import com.example.kaffinnono.ui.theme.KaffinnonoTheme
import androidx.navigation.compose.rememberNavController
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KaffinnonoTheme {
                // Create the NavController and setup navigation
                val navController = rememberNavController()

                // Setup the navigation graph
                NavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        MainScreenWithBottomNav(navController)
                    }
                    // Add other destinations here
                }
            }
        }
    }
}


