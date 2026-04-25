package com.livreur.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    // Auth
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login/{role}") {
        fun createRoute(role: String) = "login/${Uri.encode(role)}"
    }
    object SignUp : Screen("signup/{role}") {
        fun createRoute(role: String) = "signup/${Uri.encode(role)}"
    }

    // Courier Verification
    object CourierVerification : Screen("courier_verification")
    object VerificationPending : Screen("verification_pending")

    // Client
    object ClientHome : Screen("client_home")
    object RestaurantDetails : Screen("restaurant_details/{id}") {
        fun createRoute(id: String) = "restaurant_details/${Uri.encode(id)}"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object LiveTracking : Screen("live_tracking/{orderId}") {
        fun createRoute(orderId: String) = "live_tracking/${Uri.encode(orderId)}"
    }
    object Rating : Screen("rating/{orderId}") {
        fun createRoute(orderId: String) = "rating/${Uri.encode(orderId)}"
    }
    object ClientHistory : Screen("client_history")
    object ClientProfile : Screen("client_profile")

    // Courier
    object CourierDashboard : Screen("courier_dashboard")
    object IncomingRequest : Screen("incoming_request/{orderId}") {
        fun createRoute(orderId: String) = "incoming_request/${Uri.encode(orderId)}"
    }
    object PickupDetails : Screen("pickup_details/{orderId}") {
        fun createRoute(orderId: String) = "pickup_details/${Uri.encode(orderId)}"
    }
    object DeliveryConfirmation : Screen("delivery_confirmation/{orderId}") {
        fun createRoute(orderId: String) = "delivery_confirmation/${Uri.encode(orderId)}"
    }
    object CourierEarnings : Screen("courier_earnings")
    object CourierHistory : Screen("courier_history")
    object CourierProfile : Screen("courier_profile")
}
