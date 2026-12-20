package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TradingDao {

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE uid = :uid")
    suspend fun deleteUser(uid: String)

    // Holdings
    @Query("SELECT * FROM holdings WHERE userId = :uid ORDER BY symbol ASC")
    fun observeHoldings(uid: String): Flow<List<HoldingEntity>>

    @Query("SELECT * FROM holdings WHERE userId = :uid AND symbol = :symbol LIMIT 1")
    suspend fun getHolding(uid: String, symbol: String): HoldingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHolding(holding: HoldingEntity)

    @Query("DELETE FROM holdings WHERE userId = :uid AND symbol = :symbol")
    suspend fun deleteHolding(uid: String, symbol: String)

    @Query("DELETE FROM holdings WHERE userId = :uid")
    suspend fun deleteAllHoldingsForUser(uid: String)

    // Order History
    @Query("SELECT * FROM order_history WHERE userId = :uid ORDER BY executedAtMillis DESC")
    fun observeOrders(uid: String): Flow<List<OrderHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderHistoryEntity): Long

    @Query("DELETE FROM order_history WHERE userId = :uid")
    suspend fun deleteAllOrdersForUser(uid: String)

    // Watchlist
    @Query("SELECT * FROM watchlist WHERE userId = :uid ORDER BY addedAtMillis DESC")
    fun observeWatchlist(uid: String): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE userId = :uid AND symbol = :symbol")
    suspend fun deleteWatchlist(uid: String, symbol: String)

    @Query("DELETE FROM watchlist WHERE userId = :uid")
    suspend fun deleteAllWatchlistForUser(uid: String)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :uid")
    suspend fun markAllNotificationsRead(uid: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :uid AND notificationId = :id")
    suspend fun markNotificationRead(uid: String, id: Long)

    @Query("DELETE FROM notifications WHERE userId = :uid")
    suspend fun clearNotifications(uid: String)
}
