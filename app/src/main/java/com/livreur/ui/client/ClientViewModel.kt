package com.livreur.ui.client

import androidx.lifecycle.ViewModel
import com.livreur.domain.model.*
import com.livreur.domain.repository.DeliveryRepository
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RestaurantReviewItem(
    val review: Review,
    val authorName: String
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class ClientViewModel @Inject constructor(
    private val repository: DeliveryRepository
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _allRestaurants = MutableStateFlow<List<Restaurant>>(emptyList())
    val allRestaurants = _allRestaurants.asStateFlow()
    private val _cartConflict = MutableStateFlow<MenuItem?>(null)
    val cartConflict = _cartConflict.asStateFlow()
    private val allUsers = repository.getAllUsers().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    val restaurants = combine(_selectedCategory, _searchQuery, _allRestaurants) { category, query, all ->
        var filteredList = all
        
        if (category != null && category != "All") {
            filteredList = filteredList.filter { restaurant ->
                restaurant.categories.any { it.contains(category, ignoreCase = true) } || 
                (category == "Meals" && restaurant.categories.contains("Fast Food"))
            }
        }
        
        if (query.isNotEmpty()) {
            filteredList = filteredList.filter { restaurant ->
                restaurant.name.contains(query, ignoreCase = true) ||
                restaurant.description.contains(query, ignoreCase = true) ||
                restaurant.categories.any { it.contains(query, ignoreCase = true) }
            }
        }
        
        filteredList
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            _allRestaurants.value = repository.getRestaurants()
        }
    }

    val cartItems = repository.cartItems
    val currentOrder = repository.currentOrder
    val orderHistory = repository.currentUser
        .flatMapLatest { user ->
            val userId = user?.id
            if (userId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.getClientOrders(userId)
            }
        }
        .map { orders ->
            orders.sortedByDescending { extractOrderTimestamp(it.id) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectCategory(category: String?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearFilters() {
        _selectedCategory.value = null
        _searchQuery.value = ""
    }

    fun addToCart(menuItem: MenuItem) {
        val currentCartItems = cartItems.value
        if (currentCartItems.isNotEmpty()) {
            val currentRestaurantId = getRestaurantForMenuItem(currentCartItems.first().menuItem)?.id
            val targetRestaurantId = getRestaurantForMenuItem(menuItem)?.id

            if (
                currentRestaurantId != null &&
                targetRestaurantId != null &&
                currentRestaurantId != targetRestaurantId
            ) {
                _cartConflict.value = menuItem
                return
            }
        }
        repository.addToCart(menuItem)
    }

    fun confirmClearAndAdd(menuItem: MenuItem) {
        repository.clearCart()
        repository.addToCart(menuItem)
        _cartConflict.value = null
    }

    fun dismissCartConflict() {
        _cartConflict.value = null
    }

    fun removeFromCart(menuItem: MenuItem) {
        repository.removeFromCart(menuItem)
    }

    fun placeOrder(
        restaurant: Restaurant,
        deliveryAddress: String,
        orderNote: String,
        deliveryNote: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val orderId = repository.createOrder(
                restaurant = restaurant,
                deliveryAddress = deliveryAddress,
                orderNote = orderNote,
                deliveryNote = deliveryNote
            )
            onSuccess(orderId)
        }
    }

    fun getRestaurantById(id: String): Restaurant? {
        return _allRestaurants.value.find { it.id == id }
    }

    fun getRestaurantForMenuItem(menuItem: MenuItem): Restaurant? {
        return _allRestaurants.value.find { restaurant ->
            restaurant.menuItems.any { it.id == menuItem.id }
        }
    }

    fun observeOrder(orderId: String): Flow<Order?> {
        return repository.getOrderById(orderId)
    }

    fun observeReview(orderId: String): Flow<Review?> {
        return repository.getReviewForOrder(orderId)
    }

    fun observeRestaurantReviews(restaurantId: String): Flow<List<Review>> {
        return repository.getReviewsForRestaurant(restaurantId)
            .map { reviews ->
                reviews.sortedByDescending { extractOrderTimestamp(it.orderId) }
            }
    }

    fun observeRestaurantReviewItems(restaurantId: String): Flow<List<RestaurantReviewItem>> {
        return combine(
            observeRestaurantReviews(restaurantId),
            allUsers
        ) { reviews, users ->
            reviews.map { review ->
                RestaurantReviewItem(
                    review = review,
                    authorName = users.find { it.id == review.clientId }?.name ?: "Client"
                )
            }
        }
    }

    fun getOrderForRestaurant(restaurantId: String): Order? {
        return orderHistory.value.firstOrNull { order ->
            order.restaurant.id == restaurantId && order.status == OrderStatus.COMPLETED
        }
    }

    fun updateRestaurantRating(restaurantId: String) {
        viewModelScope.launch {
            refreshRestaurantRating(restaurantId)
        }
    }

    fun submitReview(
        orderId: String,
        restaurantId: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit
    ) {
        val currentClient = repository.currentUser.value ?: return
        viewModelScope.launch {
            repository.submitReview(
                Review(
                    orderId = orderId,
                    clientId = currentClient.id,
                    restaurantId = restaurantId,
                    rating = rating,
                    comment = comment.trim()
                )
            )
            refreshRestaurantRating(restaurantId)
            onSuccess()
        }
    }

    private suspend fun refreshRestaurantRating(restaurantId: String) {
        repository.updateRestaurantRating(restaurantId)
        _allRestaurants.value = repository.getRestaurants()
    }

    private fun extractOrderTimestamp(orderId: String): Long {
        return orderId.substringAfter("ORD-", "").toLongOrNull() ?: 0L
    }
}
