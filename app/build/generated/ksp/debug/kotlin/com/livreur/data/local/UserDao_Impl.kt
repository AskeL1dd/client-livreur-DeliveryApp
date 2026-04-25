package com.livreur.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.livreur.domain.model.User
import com.livreur.domain.model.UserRole
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class UserDao_Impl(
  __db: RoomDatabase,
) : UserDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUser: EntityInsertAdapter<User>

  private val __converters: Converters = Converters()

  private val __deleteAdapterOfUser: EntityDeleteOrUpdateAdapter<User>

  private val __updateAdapterOfUser: EntityDeleteOrUpdateAdapter<User>
  init {
    this.__db = __db
    this.__insertAdapterOfUser = object : EntityInsertAdapter<User>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `users` (`id`,`name`,`username`,`password`,`wilaya`,`phone`,`email`,`role`,`isVerified`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: User) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.username)
        statement.bindText(4, entity.password)
        statement.bindText(5, entity.wilaya)
        statement.bindText(6, entity.phone)
        statement.bindText(7, entity.email)
        val _tmp: String = __converters.fromUserRole(entity.role)
        statement.bindText(8, _tmp)
        val _tmp_1: Int = if (entity.isVerified) 1 else 0
        statement.bindLong(9, _tmp_1.toLong())
      }
    }
    this.__deleteAdapterOfUser = object : EntityDeleteOrUpdateAdapter<User>() {
      protected override fun createQuery(): String = "DELETE FROM `users` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: User) {
        statement.bindText(1, entity.id)
      }
    }
    this.__updateAdapterOfUser = object : EntityDeleteOrUpdateAdapter<User>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `users` SET `id` = ?,`name` = ?,`username` = ?,`password` = ?,`wilaya` = ?,`phone` = ?,`email` = ?,`role` = ?,`isVerified` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: User) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.username)
        statement.bindText(4, entity.password)
        statement.bindText(5, entity.wilaya)
        statement.bindText(6, entity.phone)
        statement.bindText(7, entity.email)
        val _tmp: String = __converters.fromUserRole(entity.role)
        statement.bindText(8, _tmp)
        val _tmp_1: Int = if (entity.isVerified) 1 else 0
        statement.bindLong(9, _tmp_1.toLong())
        statement.bindText(10, entity.id)
      }
    }
  }

  public override suspend fun insertUser(user: User): Unit = performSuspending(__db, false, true) {
      _connection ->
    __insertAdapterOfUser.insert(_connection, user)
  }

  public override suspend fun deleteUser(user: User): Unit = performSuspending(__db, false, true) {
      _connection ->
    __deleteAdapterOfUser.handle(_connection, user)
  }

  public override suspend fun updateUser(user: User): Unit = performSuspending(__db, false, true) {
      _connection ->
    __updateAdapterOfUser.handle(_connection, user)
  }

  public override suspend fun getUserByEmail(email: String): User? {
    val _sql: String = "SELECT * FROM users WHERE email = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, email)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _cursorIndexOfUsername: Int = getColumnIndexOrThrow(_stmt, "username")
        val _cursorIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _cursorIndexOfWilaya: Int = getColumnIndexOrThrow(_stmt, "wilaya")
        val _cursorIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _cursorIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _cursorIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _cursorIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _result: User?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_cursorIndexOfName)
          val _tmpUsername: String
          _tmpUsername = _stmt.getText(_cursorIndexOfUsername)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_cursorIndexOfPassword)
          val _tmpWilaya: String
          _tmpWilaya = _stmt.getText(_cursorIndexOfWilaya)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_cursorIndexOfPhone)
          val _tmpEmail: String
          _tmpEmail = _stmt.getText(_cursorIndexOfEmail)
          val _tmpRole: UserRole
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRole)
          _tmpRole = __converters.toUserRole(_tmp)
          val _tmpIsVerified: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_cursorIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_1 != 0
          _result =
              User(_tmpId,_tmpName,_tmpUsername,_tmpPassword,_tmpWilaya,_tmpPhone,_tmpEmail,_tmpRole,_tmpIsVerified)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllUsers(): Flow<List<User>> {
    val _sql: String = "SELECT * FROM users"
    return createFlow(__db, false, arrayOf("users")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _cursorIndexOfUsername: Int = getColumnIndexOrThrow(_stmt, "username")
        val _cursorIndexOfPassword: Int = getColumnIndexOrThrow(_stmt, "password")
        val _cursorIndexOfWilaya: Int = getColumnIndexOrThrow(_stmt, "wilaya")
        val _cursorIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _cursorIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _cursorIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _cursorIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _result: MutableList<User> = mutableListOf()
        while (_stmt.step()) {
          val _item: User
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_cursorIndexOfName)
          val _tmpUsername: String
          _tmpUsername = _stmt.getText(_cursorIndexOfUsername)
          val _tmpPassword: String
          _tmpPassword = _stmt.getText(_cursorIndexOfPassword)
          val _tmpWilaya: String
          _tmpWilaya = _stmt.getText(_cursorIndexOfWilaya)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_cursorIndexOfPhone)
          val _tmpEmail: String
          _tmpEmail = _stmt.getText(_cursorIndexOfEmail)
          val _tmpRole: UserRole
          val _tmp: String
          _tmp = _stmt.getText(_cursorIndexOfRole)
          _tmpRole = __converters.toUserRole(_tmp)
          val _tmpIsVerified: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_cursorIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_1 != 0
          _item =
              User(_tmpId,_tmpName,_tmpUsername,_tmpPassword,_tmpWilaya,_tmpPhone,_tmpEmail,_tmpRole,_tmpIsVerified)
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
