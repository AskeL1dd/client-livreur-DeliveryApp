package com.livreur.domain.model

data class CartItem(
    val menuItem: MenuItem,
    var quantity: Int
)

enum class OrderStatus {
    PENDING,
    ACCEPTED,
    PICKING_UP,
    DELIVERING,
    COMPLETED,
    CANCELLED
}
