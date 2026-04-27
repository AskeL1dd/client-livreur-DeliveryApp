package com.livreur.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey
    val orderId: String,
    val clientId: String,
    val restaurantId: String,
    val rating: Int,
    val comment: String = ""
)
