package com.livreur.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.livreur.domain.model.CartItem
import com.livreur.domain.model.Order
import com.livreur.domain.model.OrderStatus
import com.livreur.domain.model.Restaurant
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class OrderDao_Impl(
  __db: RoomDatabase,
) : OrderDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfOrder: EntityInsertAdapter<Order>

  private val __converters: Converters = Converters()

  private val __updateAdapterOfOrder: EntityDeleteOrUpdateAdapter<Order>
  init {
    this.__db = __db
    this.__insertAdapterOfOrder = object : EntityInsertAdapter<Order>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `orders` (`id`,`clientId`,`courierId`,`restaurant`,`items`,`total`,`status`,`deliveryAddress`,`orderNote`,`deliveryNote`,`otp`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Order) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.clientId)
        val _tmpCourierId: String? = entity.courierId
        if (_tmpCourierId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpCourierId)
        }
        val _tmp: String = __converters.fromRestaurant(entity.restaurant)
        statement.bindText(4, _tmp)
        val _tmp_1: String = __converters.fromCartItemList(entity.items)
        statement.bindText(5, _tmp_1)
        statement.bindDouble(6, entity.total)
        val _tmp_2: String = __converters.fromOrderStatus(entity.status)
        statement.bindText(7, _tmp_2)
        statement.bindText(8, entity.deliveryAddress)
        statement.bindText(9, entity.orderNote)
        statement.bindText(10, entity.deliveryNote)
        statement.bindText(11, entity.otp)
      }
    }
    this.__updateAdapterOfOrder = object : EntityDeleteOrUpdateAdapter<Order>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `orders` SET `id` = ?,`clientId` = ?,`courierId` = ?,`restaurant` = ?,`items` = ?,`total` = ?,`status` = ?,`deliveryAddress` = ?,`orderNote` = ?,`deliveryNote` = ?,`otp` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Order) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.clientId)
        val _tmpCourierId: String? = entity.courierId
        if (_tmpCourierId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpCourierId)
        }
        val _tmp: String = __converters.fromRestaurant(entity.restaurant)
        statement.bindText(4, _tmp)
        val _tmp_1: String = __converters.fromCartItemList(entity.items)
        statement.bindText(5, _tmp_1)
        statement.bindDouble(6, entity.total)
        val _tmp_2: String = __converters.fromOrderStatus(entity.status)
        statement.bindText(7, _tmp_2)
        statement.bindText(8, entity.deliveryAddress)
        statement.bindText(9, entity.orderNote)
        statement.bindText(10, entity.deliveryNote)
        statement.bindText(11, entity.otp)
        statement.bindText(12, entity.id)
      }
    }
  }

  public override suspend fun insertOrder(order: Order): Unit = performSuspending(__db, false, true)
      { _connection ->
    __insertAdapterOfOrder.insert(_connection, order)
  }

  public override suspend fun updateOrder(order: Order): Unit = performSuspending(__db, false, true)
      { _connection ->
    __updateAdapterOfOrder.handle(_connection, order)
  }

  public override suspend fun getOrderById(id: String): Order? {
    val _sql: String = "SELECT * FROM orders WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfCourierId: Int = getColumnIndexOrThrow(_stmt, "courierId")
        val _cursorIndexOfRestaurant: Int = getColumnIndexOrThrow(_stmt, "restaurant")
        val _cursorIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _cursorIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _cursorIndexOfOrderNote: Int = getColumnIndexOrThrow(_stmt, "orderNote")
        val _cursorIndexOfDeliveryNote: Int = getColumnIndexOrThrow(_stmt, "deliveryNote")
        val _cursorIndexOfOtp: Int = getColumnIndexOrThrow(_stmt, "otp")
        val _result: Order?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpCourierId: String?
          if (_stmt.isNull(_cursorIndexOfCourierId)) {
            _tmpCourierId = null
          } else {
            _tmpCourierId = _stmt.getText(_cursorIndexOfCourierId)
          }
          val _tmpRestaurant: Restaurant
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRestaurant)
          _tmpRestaurant = __converters.toRestaurant(_tmp)
          val _tmpItems: List<CartItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfItems)
          _tmpItems = __converters.toCartItemList(_tmp_1)
          val _tmpTotal: Double
          _tmpTotal = _stmt.getDouble(_cursorIndexOfTotal)
          val _tmpStatus: OrderStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toOrderStatus(_tmp_2)
          val _tmpDeliveryAddress: String
          _tmpDeliveryAddress = _stmt.getText(_cursorIndexOfDeliveryAddress)
          val _tmpOrderNote: String
          _tmpOrderNote = _stmt.getText(_cursorIndexOfOrderNote)
          val _tmpDeliveryNote: String
          _tmpDeliveryNote = _stmt.getText(_cursorIndexOfDeliveryNote)
          val _tmpOtp: String
          _tmpOtp = _stmt.getText(_cursorIndexOfOtp)
          _result =
              Order(_tmpId,_tmpClientId,_tmpCourierId,_tmpRestaurant,_tmpItems,_tmpTotal,_tmpStatus,_tmpDeliveryAddress,_tmpOrderNote,_tmpDeliveryNote,_tmpOtp)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeOrderById(id: String): Flow<Order?> {
    val _sql: String = "SELECT * FROM orders WHERE id = ?"
    return createFlow(__db, false, arrayOf("orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfCourierId: Int = getColumnIndexOrThrow(_stmt, "courierId")
        val _cursorIndexOfRestaurant: Int = getColumnIndexOrThrow(_stmt, "restaurant")
        val _cursorIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _cursorIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _cursorIndexOfOrderNote: Int = getColumnIndexOrThrow(_stmt, "orderNote")
        val _cursorIndexOfDeliveryNote: Int = getColumnIndexOrThrow(_stmt, "deliveryNote")
        val _cursorIndexOfOtp: Int = getColumnIndexOrThrow(_stmt, "otp")
        val _result: Order?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpCourierId: String?
          if (_stmt.isNull(_cursorIndexOfCourierId)) {
            _tmpCourierId = null
          } else {
            _tmpCourierId = _stmt.getText(_cursorIndexOfCourierId)
          }
          val _tmpRestaurant: Restaurant
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRestaurant)
          _tmpRestaurant = __converters.toRestaurant(_tmp)
          val _tmpItems: List<CartItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfItems)
          _tmpItems = __converters.toCartItemList(_tmp_1)
          val _tmpTotal: Double
          _tmpTotal = _stmt.getDouble(_cursorIndexOfTotal)
          val _tmpStatus: OrderStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toOrderStatus(_tmp_2)
          val _tmpDeliveryAddress: String
          _tmpDeliveryAddress = _stmt.getText(_cursorIndexOfDeliveryAddress)
          val _tmpOrderNote: String
          _tmpOrderNote = _stmt.getText(_cursorIndexOfOrderNote)
          val _tmpDeliveryNote: String
          _tmpDeliveryNote = _stmt.getText(_cursorIndexOfDeliveryNote)
          val _tmpOtp: String
          _tmpOtp = _stmt.getText(_cursorIndexOfOtp)
          _result =
              Order(_tmpId,_tmpClientId,_tmpCourierId,_tmpRestaurant,_tmpItems,_tmpTotal,_tmpStatus,_tmpDeliveryAddress,_tmpOrderNote,_tmpDeliveryNote,_tmpOtp)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getOrdersForClient(clientId: String): Flow<List<Order>> {
    val _sql: String = "SELECT * FROM orders WHERE clientId = ?"
    return createFlow(__db, false, arrayOf("orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, clientId)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfCourierId: Int = getColumnIndexOrThrow(_stmt, "courierId")
        val _cursorIndexOfRestaurant: Int = getColumnIndexOrThrow(_stmt, "restaurant")
        val _cursorIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _cursorIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _cursorIndexOfOrderNote: Int = getColumnIndexOrThrow(_stmt, "orderNote")
        val _cursorIndexOfDeliveryNote: Int = getColumnIndexOrThrow(_stmt, "deliveryNote")
        val _cursorIndexOfOtp: Int = getColumnIndexOrThrow(_stmt, "otp")
        val _result: MutableList<Order> = mutableListOf()
        while (_stmt.step()) {
          val _item: Order
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpCourierId: String?
          if (_stmt.isNull(_cursorIndexOfCourierId)) {
            _tmpCourierId = null
          } else {
            _tmpCourierId = _stmt.getText(_cursorIndexOfCourierId)
          }
          val _tmpRestaurant: Restaurant
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRestaurant)
          _tmpRestaurant = __converters.toRestaurant(_tmp)
          val _tmpItems: List<CartItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfItems)
          _tmpItems = __converters.toCartItemList(_tmp_1)
          val _tmpTotal: Double
          _tmpTotal = _stmt.getDouble(_cursorIndexOfTotal)
          val _tmpStatus: OrderStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toOrderStatus(_tmp_2)
          val _tmpDeliveryAddress: String
          _tmpDeliveryAddress = _stmt.getText(_cursorIndexOfDeliveryAddress)
          val _tmpOrderNote: String
          _tmpOrderNote = _stmt.getText(_cursorIndexOfOrderNote)
          val _tmpDeliveryNote: String
          _tmpDeliveryNote = _stmt.getText(_cursorIndexOfDeliveryNote)
          val _tmpOtp: String
          _tmpOtp = _stmt.getText(_cursorIndexOfOtp)
          _item =
              Order(_tmpId,_tmpClientId,_tmpCourierId,_tmpRestaurant,_tmpItems,_tmpTotal,_tmpStatus,_tmpDeliveryAddress,_tmpOrderNote,_tmpDeliveryNote,_tmpOtp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getOrdersForCourier(courierId: String): Flow<List<Order>> {
    val _sql: String = "SELECT * FROM orders WHERE courierId = ?"
    return createFlow(__db, false, arrayOf("orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, courierId)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfCourierId: Int = getColumnIndexOrThrow(_stmt, "courierId")
        val _cursorIndexOfRestaurant: Int = getColumnIndexOrThrow(_stmt, "restaurant")
        val _cursorIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _cursorIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _cursorIndexOfOrderNote: Int = getColumnIndexOrThrow(_stmt, "orderNote")
        val _cursorIndexOfDeliveryNote: Int = getColumnIndexOrThrow(_stmt, "deliveryNote")
        val _cursorIndexOfOtp: Int = getColumnIndexOrThrow(_stmt, "otp")
        val _result: MutableList<Order> = mutableListOf()
        while (_stmt.step()) {
          val _item: Order
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpCourierId: String?
          if (_stmt.isNull(_cursorIndexOfCourierId)) {
            _tmpCourierId = null
          } else {
            _tmpCourierId = _stmt.getText(_cursorIndexOfCourierId)
          }
          val _tmpRestaurant: Restaurant
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRestaurant)
          _tmpRestaurant = __converters.toRestaurant(_tmp)
          val _tmpItems: List<CartItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfItems)
          _tmpItems = __converters.toCartItemList(_tmp_1)
          val _tmpTotal: Double
          _tmpTotal = _stmt.getDouble(_cursorIndexOfTotal)
          val _tmpStatus: OrderStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toOrderStatus(_tmp_2)
          val _tmpDeliveryAddress: String
          _tmpDeliveryAddress = _stmt.getText(_cursorIndexOfDeliveryAddress)
          val _tmpOrderNote: String
          _tmpOrderNote = _stmt.getText(_cursorIndexOfOrderNote)
          val _tmpDeliveryNote: String
          _tmpDeliveryNote = _stmt.getText(_cursorIndexOfDeliveryNote)
          val _tmpOtp: String
          _tmpOtp = _stmt.getText(_cursorIndexOfOtp)
          _item =
              Order(_tmpId,_tmpClientId,_tmpCourierId,_tmpRestaurant,_tmpItems,_tmpTotal,_tmpStatus,_tmpDeliveryAddress,_tmpOrderNote,_tmpDeliveryNote,_tmpOtp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getPendingOrders(): Flow<List<Order>> {
    val _sql: String = "SELECT * FROM orders WHERE status = 'PENDING'"
    return createFlow(__db, false, arrayOf("orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfCourierId: Int = getColumnIndexOrThrow(_stmt, "courierId")
        val _cursorIndexOfRestaurant: Int = getColumnIndexOrThrow(_stmt, "restaurant")
        val _cursorIndexOfItems: Int = getColumnIndexOrThrow(_stmt, "items")
        val _cursorIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _cursorIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _cursorIndexOfOrderNote: Int = getColumnIndexOrThrow(_stmt, "orderNote")
        val _cursorIndexOfDeliveryNote: Int = getColumnIndexOrThrow(_stmt, "deliveryNote")
        val _cursorIndexOfOtp: Int = getColumnIndexOrThrow(_stmt, "otp")
        val _result: MutableList<Order> = mutableListOf()
        while (_stmt.step()) {
          val _item: Order
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpCourierId: String?
          if (_stmt.isNull(_cursorIndexOfCourierId)) {
            _tmpCourierId = null
          } else {
            _tmpCourierId = _stmt.getText(_cursorIndexOfCourierId)
          }
          val _tmpRestaurant: Restaurant
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRestaurant)
          _tmpRestaurant = __converters.toRestaurant(_tmp)
          val _tmpItems: List<CartItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfItems)
          _tmpItems = __converters.toCartItemList(_tmp_1)
          val _tmpTotal: Double
          _tmpTotal = _stmt.getDouble(_cursorIndexOfTotal)
          val _tmpStatus: OrderStatus
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_cursorIndexOfStatus)
          _tmpStatus = __converters.toOrderStatus(_tmp_2)
          val _tmpDeliveryAddress: String
          _tmpDeliveryAddress = _stmt.getText(_cursorIndexOfDeliveryAddress)
          val _tmpOrderNote: String
          _tmpOrderNote = _stmt.getText(_cursorIndexOfOrderNote)
          val _tmpDeliveryNote: String
          _tmpDeliveryNote = _stmt.getText(_cursorIndexOfDeliveryNote)
          val _tmpOtp: String
          _tmpOtp = _stmt.getText(_cursorIndexOfOtp)
          _item =
              Order(_tmpId,_tmpClientId,_tmpCourierId,_tmpRestaurant,_tmpItems,_tmpTotal,_tmpStatus,_tmpDeliveryAddress,_tmpOrderNote,_tmpDeliveryNote,_tmpOtp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
