package com.livreur.ui.courier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livreur.domain.model.*
import com.livreur.domain.repository.DeliveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class CourierViewModel @Inject constructor(
    private val repository: DeliveryRepository
) : ViewModel() {
    private val _isOnline = MutableStateFlow(false)
    val isOnline = _isOnline.asStateFlow()

    val currentUser = repository.currentUser
    val currentOrder = repository.currentOrder
    val availableOrders = repository.getAvailableOrders().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    val activeOrder: StateFlow<Order?> = currentUser
        .flatMapLatest { user ->
            val userId = user?.id
            if (userId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.getCourierOrders(userId)
            }
        }
        .combine(currentOrder) { courierOrders, inMemoryCurrentOrder ->
            val persistedActive = courierOrders.firstOrNull {
                it.status == OrderStatus.ACCEPTED ||
                    it.status == OrderStatus.PICKING_UP ||
                    it.status == OrderStatus.DELIVERING
            }
            persistedActive ?: inMemoryCurrentOrder
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    val completedDeliveries = currentUser
        .flatMapLatest { user ->
            val userId = user?.id
            if (userId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.getCourierOrders(userId)
            }
        }
        .map { orders ->
            orders
                .filter { it.status == OrderStatus.COMPLETED }
                .sortedByDescending { extractOrderTimestamp(it.id) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleOnline() {
        _isOnline.value = !_isOnline.value
    }

    fun verifyCourier(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.verifyCourier(currentUser.value?.id ?: "")
            onSuccess()
        }
    }

    fun acceptOrder(orderId: String) {
        viewModelScope.launch {
            repository.acceptOrder(orderId, currentUser.value?.id ?: "")
        }
    }

    fun observeOrder(orderId: String) = repository.getOrderById(orderId)

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun completeOrder(orderId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, OrderStatus.COMPLETED)
            onSuccess()
        }
    }

    private fun extractOrderTimestamp(orderId: String): Long {
        return orderId.substringAfter("ORD-", "").toLongOrNull() ?: 0L
    }
}
