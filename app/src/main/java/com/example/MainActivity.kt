package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.ChatbotScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.HorrorViewModel

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission for Android 13+ (Required to display spooky push notifications)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(permission), 666)
            }
        }

        enableEdgeToEdge()
        setContent {
            val viewModel: HorrorViewModel = viewModel()
            val isNightMode by viewModel.isNightMode.collectAsState()
            MyApplicationTheme(darkTheme = isNightMode) {
                MainAppNavigation(viewModel)
            }
        }
    }
}

@Composable
fun MainAppNavigation(viewModel: HorrorViewModel) {
    val navController = rememberNavController()


    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Social Login Screen (Simulation OAuth)
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popenupto("login") { inclusive = true }
                    }
                }
            )
        }

        // 2. Home Dashboard (Stories list & countdown Release Schedule)
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToReader = { id ->
                    navController.navigate("reader/$id")
                },
                onNavigateToChat = {
                    navController.navigate("chat")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popenupto("home") { inclusive = true }
                    }
                }
            )
        }

        // 3. Immersive Reader Screen with Ambient togglers
        composable(
            route = "reader/{episodeId}",
            arguments = listOf(navArgument("episodeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val episodeId = backStackEntry.arguments?.getInt("episodeId") ?: 0
            ReaderScreen(
                episodeId = episodeId,
                viewModel = viewModel,
                onBack = {
                    navController.navigateUp()
                }
            )
        }

        // 4. Gemini Creepy Chatbot Assistant (Keeper of stories)
        composable("chat") {
            ChatbotScreen(
                viewModel = viewModel,
                onBack = {
                    navController.navigateUp()
                }
            )
        }
    }
}

// Inline helper for navigation inclusive builder pop
private fun androidx.navigation.NavOptionsBuilder.popenupto(route: String, builder: androidx.navigation.PopUpToBuilder.() -> Unit) {
    popUpTo(route, builder)
}
