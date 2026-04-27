package com.livreur.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val rating: Double,
    val reviewCount: Int = 0,
    val deliveryTime: String,
    val imageUrl: String,
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val socialMedia: String = "",
    val categories: List<String>,
    val menuItems: List<MenuItem>
)

data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String
)
