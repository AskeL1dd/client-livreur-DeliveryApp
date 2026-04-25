package com.livreur

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.livreur.domain.model.OrderStatus
import com.livreur.domain.model.UserRole
import com.livreur.ui.auth.LoginScreen
import com.livreur.ui.auth.SignUpScreen
import com.livreur.ui.courier.*
import com.livreur.ui.history.CourierDeliveryHistoryScreen
import com.livreur.ui.navigation.Screen
import com.livreur.ui.theme.LivreurTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel

@AndroidEntryPoint
class CourierMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LivreurTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val courierViewModel: CourierViewModel = hiltViewModel()
                    
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.createRoute(UserRole.COURIER.name)
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                role = UserRole.COURIER,
                                onBack = { finish() },
                                onLoginSuccess = { email ->
                                    navController.navigate(Screen.CourierVerification.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onSignUpClick = {
                                    navController.navigate(Screen.SignUp.createRoute(UserRole.COURIER.name))
                                }
                            )
                        }
                        composable(Screen.SignUp.route) {
                            SignUpScreen(
                                role = UserRole.COURIER,
                                onBack = { navController.popBackStack() },
                                onSignUpSuccess = { email ->
                                    navController.navigate(Screen.CourierVerification.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.CourierVerification.route) {
                            CourierVerificationScreen(
                                viewModel = courierViewModel,
                                onBack = { navController.popBackStack() },
                                onSuccess = {
                                    navController.navigate(Screen.VerificationPending.route)
                                }
                            )
                        }
                        composable(Screen.VerificationPending.route) {
                            VerificationPendingScreen(
                                onFinish = {
                                    navController.navigate(Screen.CourierDashboard.route) {
                                        popUpTo(Screen.CourierVerification.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.CourierDashboard.route) {
                            CourierDashboardScreen(
                                viewModel = courierViewModel,
                                onProfileClick = { navController.navigate(Screen.CourierHistory.route) },
                                onIncomingRequest = { orderId ->
                                    navController.navigate(Screen.IncomingRequest.createRoute(orderId))
                                },
                                onResumeActiveOrder = { orderId, status ->
                                    val route = when (status) {
                                        OrderStatus.PENDING -> Screen.IncomingRequest.createRoute(orderId)
                                        OrderStatus.ACCEPTED, OrderStatus.PICKING_UP -> Screen.PickupDetails.createRoute(orderId)
                                        OrderStatus.DELIVERING -> Screen.DeliveryConfirmation.createRoute(orderId)
                                        else -> Screen.CourierDashboard.route
                                    }
                                    navController.navigate(route)
                                }
                            )
                        }
                        composable(Screen.IncomingRequest.route) { backStackEntry ->
                            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
                            IncomingRequestScreen(
                                orderId = orderId,
                                viewModel = courierViewModel,
                                onAccept = {
                                    navController.navigate(Screen.PickupDetails.createRoute(orderId))
                                },
                                onDecline = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.PickupDetails.route) { backStackEntry ->
                            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
                            PickupDetailsScreen(
                                orderId = orderId,
                                viewModel = courierViewModel,
                                onPickedUp = {
                                    navController.navigate(Screen.DeliveryConfirmation.createRoute(orderId))
                                }
                            )
                        }
                        composable(Screen.DeliveryConfirmation.route) { backStackEntry ->
                            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
                            DeliveryConfirmationScreen(
                                orderId = orderId,
                                viewModel = courierViewModel,
                                onSuccess = {
                                    navController.navigate(Screen.CourierDashboard.route) {
                                        popUpTo(Screen.CourierDashboard.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.CourierHistory.route) {
                            CourierDeliveryHistoryScreen(
                                viewModel = courierViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
