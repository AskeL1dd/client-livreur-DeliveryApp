package com.livreur.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.livreur.domain.model.*

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name

    @TypeConverter
    fun toUserRole(role: String): UserRole = UserRole.valueOf(role)

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(status: String): OrderStatus = OrderStatus.valueOf(status)

    @TypeConverter
    fun fromStringList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return gson.fromJson(value, Array<String>::class.java).toList()
    }

    @TypeConverter
    fun fromMenuItemList(value: List<MenuItem>): String = gson.toJson(value)

    @TypeConverter
    fun toMenuItemList(value: String): List<MenuItem> {
        return gson.fromJson(value, Array<MenuItem>::class.java).toList()
    }

    @TypeConverter
    fun fromCartItemList(value: List<CartItem>): String = gson.toJson(value)

    @TypeConverter
    fun toCartItemList(value: String): List<CartItem> {
        return gson.fromJson(value, Array<CartItem>::class.java).toList()
    }

    @TypeConverter
    fun fromRestaurant(value: Restaurant): String = gson.toJson(value)

    @TypeConverter
    fun toRestaurant(value: String): Restaurant = gson.fromJson(value, Restaurant::class.java)
}
