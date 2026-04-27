package com.livreur.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.livreur.domain.model.Review
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateReview(review: Review)

    @Query("SELECT * FROM reviews WHERE orderId = :orderId LIMIT 1")
    fun getReviewByOrderId(orderId: String): Flow<Review?>

    @Query("SELECT * FROM reviews WHERE restaurantId = :restaurantId")
    fun getReviewsForRestaurant(restaurantId: String): Flow<List<Review>>
}
