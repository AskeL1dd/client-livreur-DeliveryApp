package com.livreur.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.livreur.domain.repository.DeliveryRepository
import com.livreur.domain.model.OrderStatus
import com.livreur.domain.model.UserRole
import com.livreur.ui.auth.*
import com.livreur.ui.client.*
import com.livreur.ui.courier.*

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: DeliveryRepository
) {
    val clientViewModel = remember { ClientViewModel(repository) }
    val courierViewModel = remember { CourierViewModel(repository) }

    NavHost(
        navController = navController,
        startDestination = Screen.RoleSelection.route
    ) {
        // Auth
        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen { role ->
                navController.navigate(Screen.Login.createRoute(role.name))
            }
        }
        
        composable(Screen.Login.route) { backStackEntry ->
            val roleName = Uri.decode(backStackEntry.arguments?.getString("role") ?: UserRole.CLIENT.name)
            val role = UserRole.valueOf(roleName)
            LoginScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onLoginSuccess = { phone ->
                    if (role == UserRole.COURIER) {
                        navController.navigate(Screen.CourierDashboard.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.ClientHome.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.createRoute(roleName))
                }
            )
        }

        composable(Screen.SignUp.route) { backStackEntry ->
            val roleName = Uri.decode(backStackEntry.arguments?.getString("role") ?: UserRole.CLIENT.name)
            val role = UserRole.valueOf(roleName)
            SignUpScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onSignUpSuccess = { phone ->
                    if (role == UserRole.COURIER) {
                        navController.navigate(Screen.CourierVerification.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.ClientHome.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Courier Verification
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
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            )
        }

        // Client Flow
        composable(Screen.ClientHome.route) {
            ClientHomeScreen(
                viewModel = clientViewModel,
                onRestaurantClick = { id ->
                    navController.navigate(Screen.RestaurantDetails.createRoute(id))
                },
                onCartClick = { navController.navigate(Screen.Cart.route) },
                onProfileClick = { /* Navigate to Profile */ }
            )
        }

        composable(Screen.RestaurantDetails.route) { backStackEntry ->
            val id = Uri.decode(backStackEntry.arguments?.getString("id") ?: "")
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
                    navController.navigate(Screen.LiveTracking.createRoute(orderId)) {
                        popUpTo(Screen.ClientHome.route) { inclusive = false }
                    }
                }
            )
        }

        composable(Screen.LiveTracking.route) { backStackEntry ->
            val orderId = Uri.decode(backStackEntry.arguments?.getString("orderId") ?: "")
            LiveTrackingScreen(
                orderId = orderId,
                viewModel = clientViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Courier Flow
        composable(Screen.CourierDashboard.route) {
            CourierDashboardScreen(
                viewModel = courierViewModel,
                onProfileClick = { /* Navigate to Profile */ },
                onIncomingRequest = { orderId ->
                    navController.navigate(Screen.IncomingRequest.createRoute(orderId))
                },
                onResumeActiveOrder = { orderId, status ->
                    when (status) {
                        OrderStatus.PENDING -> navController.navigate(Screen.IncomingRequest.createRoute(orderId))
                        OrderStatus.ACCEPTED, OrderStatus.PICKING_UP -> navController.navigate(Screen.PickupDetails.createRoute(orderId))
                        OrderStatus.DELIVERING -> navController.navigate(Screen.DeliveryConfirmation.createRoute(orderId))
                        else -> Unit
                    }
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
    }
}
