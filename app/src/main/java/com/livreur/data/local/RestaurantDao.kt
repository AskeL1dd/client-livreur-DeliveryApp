package com.livreur.data.local

import androidx.room.*
import com.livreur.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurant(restaurant: Restaurant)

    @Query("SELECT * FROM restaurants")
    fun getAllRestaurants(): Flow<List<Restaurant>>

    @Query("SELECT * FROM restaurants WHERE id = :id")
    suspend fun getRestaurantById(id: String): Restaurant?

    @Query("UPDATE restaurants SET rating = :rating, reviewCount = :reviewCount WHERE id = :id")
    suspend fun updateRating(id: String, rating: Double, reviewCount: Int)
}
