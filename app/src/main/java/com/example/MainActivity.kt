package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.ActiveChatScreen
import com.example.ui.AuthScreen
import com.example.ui.PrivateSalonsScreen
import com.example.ui.ProfileScreen
import com.example.ui.E2EECallScreen
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        
        // Immerse edge-to-edge window drawing
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme(darkTheme = true) { // Forced dark theme to deliver a highly distinct security cryptograph feel
                SecureAppNavigator()
            }
        }
    }
}

@Composable
fun SecureAppNavigator() {
    val navController = rememberNavController()
    val viewModel: ChatViewModel = viewModel()
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    val callSession by viewModel.callSession.collectAsStateWithLifecycle()

    // Observe account changes to auto redirect to authentications screen if logged out
    LaunchedEffect(currentAccount) {
        if (currentAccount == null) {
            navController.navigate("auth") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = "auth",
            modifier = Modifier.fillMaxSize()
        ) {
            composable("auth") {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = {
                        navController.navigate("salons") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                )
            }

            composable("salons") {
                PrivateSalonsScreen(
                    viewModel = viewModel,
                    onNavigateToChat = {
                        navController.navigate("chat")
                    },
                    onNavigateToProfile = {
                        navController.navigate("profile")
                    },
                    onLogout = {
                        navController.navigate("auth") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable("chat") {
                ActiveChatScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Overlay of the E2EE Secure Calling interface
        AnimatedVisibility(
            visible = callSession != null,
            enter = fadeIn() + scaleIn(initialScale = 0.95f),
            exit = fadeOut() + scaleOut(targetScale = 0.95f),
            modifier = Modifier.fillMaxSize()
        ) {
            callSession?.let { session ->
                E2EECallScreen(
                    viewModel = viewModel,
                    session = session
                )
            }
        }
    }
}
