package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.YemeniCardViewModel
import com.example.ui.YemeniCardViewModelFactory
import com.example.ui.screens.AddCardScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FirebaseLoginScreen
import com.example.ui.screens.VerificationScannerScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Safely extract the Singleton repository from application context
        val app = application as YemeniIdApplication
        val repository = app.repository

        setContent {
            val viewModel: YemeniCardViewModel = viewModel(
                factory = YemeniCardViewModelFactory(application, repository)
            )

            val isEnglish by viewModel.isEnglish.collectAsState()
            val isAppDarkMode by viewModel.isAppDarkMode.collectAsState()
            
            // Apply Locale and LayoutDirection for both the main interface and soft keyboard
            val context = androidx.compose.ui.platform.LocalContext.current
            val locale = if (isEnglish) java.util.Locale("en") else java.util.Locale("ar")
            java.util.Locale.setDefault(locale)
            val resources = context.resources
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)

            val layoutDirection = if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                MyApplicationTheme(darkTheme = isAppDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()

                        val isFirebaseLoggedIn by viewModel.isFirebaseLoggedIn.collectAsState()
                        val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
                        val isUserAuthenticated by viewModel.isUserAuthenticated.collectAsState()

                        if (!isFirebaseLoggedIn) {
                            FirebaseLoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    // Login successful, user session created
                                }
                            )
                        } else if (isBiometricEnabled && !isUserAuthenticated) {
                            com.example.ui.components.BiometricLockOverlay(viewModel = viewModel)
                        } else {
                            NavHost(
                                navController = navController,
                                startDestination = "dashboard"
                            ) {
                                composable("dashboard") {
                                    DashboardScreen(
                                        viewModel = viewModel,
                                        onNavigateToAddCard = { navController.navigate("add_card") },
                                        onNavigateToVerify = { cardId -> navController.navigate("verify/$cardId") }
                                    )
                                }

                                composable("add_card") {
                                    AddCardScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = "verify/{cardId}",
                                    arguments = listOf(
                                        navArgument("cardId") { type = NavType.IntType }
                                    )
                                ) { backStackEntry ->
                                    val cardId = backStackEntry.arguments?.getInt("cardId") ?: 0
                                    VerificationScannerScreen(
                                        cardId = cardId,
                                        viewModel = viewModel,
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
