package com.livreur.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.livreur.domain.model.Review
import javax.`annotation`.processing.Generated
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
public class ReviewDao_Impl(
  __db: RoomDatabase,
) : ReviewDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfReview: EntityInsertAdapter<Review>
  init {
    this.__db = __db
    this.__insertAdapterOfReview = object : EntityInsertAdapter<Review>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `reviews` (`orderId`,`clientId`,`restaurantId`,`rating`,`comment`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Review) {
        statement.bindText(1, entity.orderId)
        statement.bindText(2, entity.clientId)
        statement.bindText(3, entity.restaurantId)
        statement.bindLong(4, entity.rating.toLong())
        statement.bindText(5, entity.comment)
      }
    }
  }

  public override suspend fun insertOrUpdateReview(review: Review): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfReview.insert(_connection, review)
  }

  public override fun getReviewByOrderId(orderId: String): Flow<Review?> {
    val _sql: String = "SELECT * FROM reviews WHERE orderId = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("reviews")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, orderId)
        val _cursorIndexOfOrderId: Int = getColumnIndexOrThrow(_stmt, "orderId")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfRestaurantId: Int = getColumnIndexOrThrow(_stmt, "restaurantId")
        val _cursorIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _cursorIndexOfComment: Int = getColumnIndexOrThrow(_stmt, "comment")
        val _result: Review?
        if (_stmt.step()) {
          val _tmpOrderId: String
          _tmpOrderId = _stmt.getText(_cursorIndexOfOrderId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpRestaurantId: String
          _tmpRestaurantId = _stmt.getText(_cursorIndexOfRestaurantId)
          val _tmpRating: Int
          _tmpRating = _stmt.getLong(_cursorIndexOfRating).toInt()
          val _tmpComment: String
          _tmpComment = _stmt.getText(_cursorIndexOfComment)
          _result = Review(_tmpOrderId,_tmpClientId,_tmpRestaurantId,_tmpRating,_tmpComment)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getReviewsForRestaurant(restaurantId: String): Flow<List<Review>> {
    val _sql: String = "SELECT * FROM reviews WHERE restaurantId = ?"
    return createFlow(__db, false, arrayOf("reviews")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, restaurantId)
        val _cursorIndexOfOrderId: Int = getColumnIndexOrThrow(_stmt, "orderId")
        val _cursorIndexOfClientId: Int = getColumnIndexOrThrow(_stmt, "clientId")
        val _cursorIndexOfRestaurantId: Int = getColumnIndexOrThrow(_stmt, "restaurantId")
        val _cursorIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _cursorIndexOfComment: Int = getColumnIndexOrThrow(_stmt, "comment")
        val _result: MutableList<Review> = mutableListOf()
        while (_stmt.step()) {
          val _item: Review
          val _tmpOrderId: String
          _tmpOrderId = _stmt.getText(_cursorIndexOfOrderId)
          val _tmpClientId: String
          _tmpClientId = _stmt.getText(_cursorIndexOfClientId)
          val _tmpRestaurantId: String
          _tmpRestaurantId = _stmt.getText(_cursorIndexOfRestaurantId)
          val _tmpRating: Int
          _tmpRating = _stmt.getLong(_cursorIndexOfRating).toInt()
          val _tmpComment: String
          _tmpComment = _stmt.getText(_cursorIndexOfComment)
          _item = Review(_tmpOrderId,_tmpClientId,_tmpRestaurantId,_tmpRating,_tmpComment)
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
