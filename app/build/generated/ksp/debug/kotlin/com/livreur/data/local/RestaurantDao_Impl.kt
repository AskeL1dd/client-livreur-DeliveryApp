package com.livreur.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.livreur.domain.model.MenuItem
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
public class RestaurantDao_Impl(
  __db: RoomDatabase,
) : RestaurantDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfRestaurant: EntityInsertAdapter<Restaurant>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfRestaurant = object : EntityInsertAdapter<Restaurant>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `restaurants` (`id`,`name`,`description`,`rating`,`deliveryTime`,`imageUrl`,`categories`,`menuItems`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Restaurant) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindDouble(4, entity.rating)
        statement.bindText(5, entity.deliveryTime)
        statement.bindText(6, entity.imageUrl)
        val _tmp: String = __converters.fromStringList(entity.categories)
        statement.bindText(7, _tmp)
        val _tmp_1: String = __converters.fromMenuItemList(entity.menuItems)
        statement.bindText(8, _tmp_1)
      }
    }
  }

  public override suspend fun insertRestaurant(restaurant: Restaurant): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRestaurant.insert(_connection, restaurant)
  }

  public override fun getAllRestaurants(): Flow<List<Restaurant>> {
    val _sql: String = "SELECT * FROM restaurants"
    return createFlow(__db, false, arrayOf("restaurants")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _cursorIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _cursorIndexOfDeliveryTime: Int = getColumnIndexOrThrow(_stmt, "deliveryTime")
        val _cursorIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _cursorIndexOfCategories: Int = getColumnIndexOrThrow(_stmt, "categories")
        val _cursorIndexOfMenuItems: Int = getColumnIndexOrThrow(_stmt, "menuItems")
        val _result: MutableList<Restaurant> = mutableListOf()
        while (_stmt.step()) {
          val _item: Restaurant
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_cursorIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_cursorIndexOfDescription)
          val _tmpRating: Double
          _tmpRating = _stmt.getDouble(_cursorIndexOfRating)
          val _tmpDeliveryTime: String
          _tmpDeliveryTime = _stmt.getText(_cursorIndexOfDeliveryTime)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_cursorIndexOfImageUrl)
          val _tmpCategories: List<String>
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfCategories)
          _tmpCategories = __converters.toStringList(_tmp)
          val _tmpMenuItems: List<MenuItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfMenuItems)
          _tmpMenuItems = __converters.toMenuItemList(_tmp_1)
          _item =
              Restaurant(_tmpId,_tmpName,_tmpDescription,_tmpRating,_tmpDeliveryTime,_tmpImageUrl,_tmpCategories,_tmpMenuItems)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getRestaurantById(id: String): Restaurant? {
    val _sql: String = "SELECT * FROM restaurants WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _cursorIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _cursorIndexOfDeliveryTime: Int = getColumnIndexOrThrow(_stmt, "deliveryTime")
        val _cursorIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _cursorIndexOfCategories: Int = getColumnIndexOrThrow(_stmt, "categories")
        val _cursorIndexOfMenuItems: Int = getColumnIndexOrThrow(_stmt, "menuItems")
        val _result: Restaurant?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_cursorIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_cursorIndexOfDescription)
          val _tmpRating: Double
          _tmpRating = _stmt.getDouble(_cursorIndexOfRating)
          val _tmpDeliveryTime: String
          _tmpDeliveryTime = _stmt.getText(_cursorIndexOfDeliveryTime)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_cursorIndexOfImageUrl)
          val _tmpCategories: List<String>
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfCategories)
          _tmpCategories = __converters.toStringList(_tmp)
          val _tmpMenuItems: List<MenuItem>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_cursorIndexOfMenuItems)
          _tmpMenuItems = __converters.toMenuItemList(_tmp_1)
          _result =
              Restaurant(_tmpId,_tmpName,_tmpDescription,_tmpRating,_tmpDeliveryTime,_tmpImageUrl,_tmpCategories,_tmpMenuItems)
        } else {
          _result = null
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
