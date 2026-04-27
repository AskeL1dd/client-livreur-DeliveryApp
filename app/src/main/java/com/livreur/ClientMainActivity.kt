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
import com.livreur.domain.model.UserRole
import com.livreur.ui.auth.LoginScreen
import com.livreur.ui.auth.SignUpScreen
import com.livreur.ui.client.*
import com.livreur.ui.history.ClientOrderHistoryScreen
import com.livreur.ui.navigation.Screen
import com.livreur.ui.theme.LivreurTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel

@AndroidEntryPoint
class ClientMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LivreurTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val clientViewModel: ClientViewModel = hiltViewModel()
                    
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.createRoute(UserRole.CLIENT.name)
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                role = UserRole.CLIENT,
                                onBack = { finish() },
                                onLoginSuccess = { email ->
                                    navController.navigate(Screen.ClientHome.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onSignUpClick = {
                                    navController.navigate(Screen.SignUp.createRoute(UserRole.CLIENT.name))
                                }
                            )
                        }
                        composable(Screen.SignUp.route) {
                            SignUpScreen(
                                role = UserRole.CLIENT,
                                onBack = { navController.popBackStack() },
                                onSignUpSuccess = { email ->
                                    navController.navigate(Screen.ClientHome.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.ClientHome.route) {
                            ClientHomeScreen(
                                viewModel = clientViewModel,
                                onRestaurantClick = { id -> navController.navigate(Screen.RestaurantDetails.createRoute(id)) },
                                onCartClick = { navController.navigate(Screen.Cart.route) },
                                onProfileClick = { navController.navigate(Screen.ClientHistory.route) }
                            )
                        }
                        composable(Screen.RestaurantDetails.route) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            RestaurantDetailsScreen(
                                restaurantId = id,
                                viewModel = clientViewModel,
                                onBack = { navController.popBackStack() },
                                onViewCart = { navController.navigate(Screen.Cart.route) },
                                onRateReview = { orderId ->
                                    navController.navigate(Screen.Rating.createRoute(orderId))
                                }
                            )
                        }
                        composable(Screen.Cart.route) {
                            CartScreen(
                                viewModel = clientViewModel,
                                onBack = { navController.popBackStack() },
                                onCheckout = { navController.navigate(Screen.Checkout.route) }
                            )
                        }
                        composable(Screen.Checkout.route) {
                            CheckoutScreen(
                                viewModel = clientViewModel,
                                onBack = { navController.popBackStack() },
                                onOrderPlaced = { orderId ->
                                    navController.navigate(Screen.LiveTracking.createRoute(orderId))
                                }
                            )
                        }
                        composable(Screen.LiveTracking.route) { backStackEntry ->
                            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
                            LiveTrackingScreen(
                                orderId = orderId,
                                viewModel = clientViewModel,
                                onBack = { navController.popBackStack() },
                                onRateExperience = {
                                    navController.navigate(Screen.Rating.createRoute(orderId))
                                }
                            )
                        }
                        composable(Screen.Rating.route) { backStackEntry ->
                            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
                            RatingScreen(
                                viewModel = clientViewModel,
                                orderId = orderId,
                                onFinish = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.ClientHistory.route) {
                            ClientOrderHistoryScreen(
                                viewModel = clientViewModel,
                                onRateOrder = { order ->
                                    navController.navigate(Screen.Rating.createRoute(order.id))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
