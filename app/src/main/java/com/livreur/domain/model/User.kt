package com.livreur.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String,
    val name: String,
    val username: String,
    val password: String,
    val wilaya: String,
    val phone: String,
    val email: String,
    val role: UserRole,
    val isVerified: Boolean = false
)
