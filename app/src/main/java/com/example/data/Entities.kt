package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val profilePhotoUri: String = "",
    val virtualCashUsd: Double,
    val realizedPnlUsd: Double = 0.0,
    val authProvider: String = "LOCAL_DEVICE",
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "holdings",
    primaryKeys = ["userId", "symbol"]
)
data class HoldingEntity(
    val userId: String,
    val symbol: String,
    val instrumentName: String,
    val exchangeId: String,
    val quantity: Int,
    val avgCostPrice: Double,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "order_history",
    indices = [Index(value = ["userId", "executedAtMillis"])]
)
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val orderId: Long = 0L,
    val userId: String,
    val symbol: String,
    val instrumentName: String,
    val exchangeId: String,
    val side: String, // "BUY" or "SELL"
    val orderType: String, // "MARKET" or "LIMIT"
    val quantity: Int,
    val executionPrice: Double,
    val totalValue: Double,
    val realizedPnl: Double = 0.0,
    val status: String = "SIMULATED_FILLED",
    val executedAtMillis: Long
)

@Entity(
    tableName = "watchlist",
    primaryKeys = ["userId", "symbol"]
)
data class WatchlistEntity(
    val userId: String,
    val symbol: String,
    val addedAtMillis: Long
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId", "createdAtMillis"])]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val notificationId: Long = 0L,
    val userId: String,
    val title: String,
    val body: String,
    val category: String, // "ORDER", "SYSTEM", "ACCOUNT"
    val isRead: Boolean = false,
    val createdAtMillis: Long
)
