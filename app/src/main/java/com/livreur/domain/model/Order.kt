package com.livreur.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val id: String,
    val clientId: String,
    val courierId: String?,
    val restaurant: Restaurant,
    val items: List<CartItem>,
    val total: Double,
    val status: OrderStatus,
    val deliveryAddress: String = "",
    val orderNote: String = "",
    val deliveryNote: String = "",
    val otp: String = "1234"
)
