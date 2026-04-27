package com.livreur.domain.repository

import com.livreur.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface DeliveryRepository {
    val currentUser: StateFlow<User?>
    val currentOrder: StateFlow<Order?>
    val cartItems: StateFlow<List<CartItem>>

    suspend fun login(role: UserRole, email: String, password: String): Boolean
    suspend fun signUp(user: User): Boolean
    suspend fun getOrCreateGoogleUser(email: String, name: String, role: UserRole): User
    suspend fun logout()
    
    suspend fun getRestaurants(): List<Restaurant>
    suspend fun getRestaurantById(id: String): Restaurant?
    
    fun addToCart(menuItem: MenuItem)
    fun removeFromCart(menuItem: MenuItem)
    fun clearCart()
    
    suspend fun createOrder(
        restaurant: Restaurant,
        deliveryAddress: String,
        orderNote: String,
        deliveryNote: String
    ): String
    fun getAllUsers(): Flow<List<User>>
    fun getReviewForOrder(orderId: String): Flow<Review?>
    fun getReviewsForRestaurant(restaurantId: String): Flow<List<Review>>
    suspend fun submitReview(review: Review)
    suspend fun updateRestaurantRating(restaurantId: String)
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus)
    fun getOrderById(orderId: String): Flow<Order?>
    fun getClientOrders(clientId: String): Flow<List<Order>>

    // Courier specific
    fun getAvailableOrders(): Flow<List<Order>>
    fun getCourierOrders(courierId: String): Flow<List<Order>>
    suspend fun acceptOrder(orderId: String, courierId: String)
    suspend fun verifyCourier(userId: String)
}
