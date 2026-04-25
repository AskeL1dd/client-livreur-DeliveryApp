package com.livreur.data.local

import androidx.room.*
import com.livreur.domain.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: String): Order?

    @Query("SELECT * FROM orders WHERE id = :id")
    fun observeOrderById(id: String): Flow<Order?>

    @Query("SELECT * FROM orders WHERE clientId = :clientId")
    fun getOrdersForClient(clientId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE courierId = :courierId")
    fun getOrdersForCourier(courierId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE status = 'PENDING'")
    fun getPendingOrders(): Flow<List<Order>>
}
