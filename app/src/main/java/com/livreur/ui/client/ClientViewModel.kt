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
        repository.addToCart(menuItem)
    }

    fun removeFromCart(menuItem: MenuItem) {
        repository.removeFromCart(menuItem)
    }

    fun placeOrder(restaurant: Restaurant, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val orderId = repository.createOrder(restaurant)
            onSuccess(orderId)
        }
    }

    fun getRestaurantById(id: String): Restaurant? {
        return _allRestaurants.value.find { it.id == id }
    }

    fun observeOrder(orderId: String): Flow<Order?> {
        return repository.getOrderById(orderId)
    }

    private fun extractOrderTimestamp(orderId: String): Long {
        return orderId.substringAfter("ORD-", "").toLongOrNull() ?: 0L
    }
}
