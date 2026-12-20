package com.example.data

import androidx.room.withTransaction
import com.example.core.AppConstants
import com.example.core.Formatters
import com.example.core.PasswordHasher
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TradingRepository(
    private val database: SudarshanDatabase,
    private val sessionPreferences: SessionPreferences
) {
    private val dao = database.tradingDao()

    val preferencesFlow: Flow<AppPreferences> = sessionPreferences.preferencesFlow

    fun observeUser(uid: String): Flow<UserEntity?> = dao.observeUser(uid)
    fun observeHoldings(uid: String): Flow<List<HoldingEntity>> = dao.observeHoldings(uid)
    fun observeOrders(uid: String): Flow<List<OrderHistoryEntity>> = dao.observeOrders(uid)
    fun observeWatchlist(uid: String): Flow<List<WatchlistEntity>> = dao.observeWatchlist(uid)
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>> = dao.observeNotifications(uid)

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserEntity> {
        return runCatching {
            val cleanEmail = email.trim().lowercase()
            val existing = dao.getUserByEmail(cleanEmail)
            if (existing != null) {
                throw IllegalArgumentException("An account with this email already exists on this device.")
            }
            val now = System.currentTimeMillis()
            val uid = "tws_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val newUser = UserEntity(
                uid = uid,
                fullName = fullName.trim(),
                email = cleanEmail,
                phone = phone.trim(),
                passwordHash = PasswordHasher.hash(password),
                virtualCashUsd = AppConstants.DEFAULT_VIRTUAL_CASH_USD,
                realizedPnlUsd = 0.0,
                authProvider = "LOCAL_DEVICE",
                createdAtMillis = now,
                updatedAtMillis = now
            )
            database.withTransaction {
                dao.insertUser(newUser)
                listOf("QQQ", "SPY", "AAPL", "NVDA").forEachIndexed { idx, symbol ->
                    dao.upsertWatchlist(WatchlistEntity(uid, symbol, now - idx * 1000L))
                }
                dao.insertNotification(
                    NotificationEntity(
                        userId = uid,
                        title = "Welcome to Trade With Sudarshan",
                        body = "Your paper trading account starts with ${Formatters.currency(AppConstants.DEFAULT_VIRTUAL_CASH_USD)} in virtual credit. Firebase is not connected — data is stored locally on this device.",
                        category = "ACCOUNT",
                        createdAtMillis = now
                    )
                )
            }
            sessionPreferences.setActiveUserId(uid)
            newUser
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserEntity> {
        return runCatching {
            val cleanEmail = email.trim().lowercase()
            val user = dao.getUserByEmail(cleanEmail)
                ?: throw IllegalArgumentException("Invalid email or password.")
            if (!PasswordHasher.verify(password, user.passwordHash)) {
                throw IllegalArgumentException("Invalid email or password.")
            }
            sessionPreferences.setActiveUserId(user.uid)
            user
        }
    }

    suspend fun resetLocalPassword(
        email: String,
        phone: String,
        newPassword: String
    ): Result<Unit> {
        return runCatching {
            val cleanEmail = email.trim().lowercase()
            val cleanPhone = phone.trim().filter { it.isDigit() }
            val user = dao.getUserByEmail(cleanEmail)
                ?: throw IllegalArgumentException("No local account matched that email address.")
            val storedDigits = user.phone.filter { it.isDigit() }
            if (storedDigits.isEmpty() || storedDigits != cleanPhone) {
                throw IllegalArgumentException("Phone number did not match our local account record.")
            }
            val now = System.currentTimeMillis()
            dao.updateUser(
                user.copy(
                    passwordHash = PasswordHasher.hash(newPassword),
                    updatedAtMillis = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    userId = user.uid,
                    title = "Password Updated",
                    body = "Your local account password was reset on ${Formatters.shortDate(now)}.",
                    category = "ACCOUNT",
                    createdAtMillis = now
                )
            )
        }
    }

    suspend fun updateProfile(
        uid: String,
        fullName: String,
        phone: String,
        profilePhotoUri: String
    ): Result<UserEntity> {
        return runCatching {
            val user = dao.getUserById(uid) ?: throw IllegalStateException("Account not found.")
            val updated = user.copy(
                fullName = fullName.trim(),
                phone = phone.trim(),
                profilePhotoUri = profilePhotoUri.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.updateUser(updated)
            updated
        }
    }

    suspend fun logout() {
        sessionPreferences.setActiveUserId(null)
    }

    suspend fun deleteLocalAccount(uid: String): Result<Unit> {
        return runCatching {
            database.withTransaction {
                dao.deleteAllHoldingsForUser(uid)
                dao.deleteAllOrdersForUser(uid)
                dao.deleteAllWatchlistForUser(uid)
                dao.clearNotifications(uid)
                dao.deleteUser(uid)
            }
            sessionPreferences.setActiveUserId(null)
        }
    }

    suspend fun resetPaperPortfolio(uid: String): Result<Unit> {
        return runCatching {
            val now = System.currentTimeMillis()
            database.withTransaction {
                val user = dao.getUserById(uid) ?: throw IllegalStateException("Account not found.")
                dao.deleteAllHoldingsForUser(uid)
                dao.deleteAllOrdersForUser(uid)
                dao.updateUser(
                    user.copy(
                        virtualCashUsd = AppConstants.DEFAULT_VIRTUAL_CASH_USD,
                        realizedPnlUsd = 0.0,
                        updatedAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        userId = uid,
                        title = "Paper Portfolio Reset",
                        body = "Virtual cash restored to ${Formatters.currency(AppConstants.DEFAULT_VIRTUAL_CASH_USD)}. All simulated positions cleared.",
                        category = "SYSTEM",
                        createdAtMillis = now
                    )
                )
            }
        }
    }

    suspend fun toggleWatchlist(uid: String, symbol: String, currentlyWatched: Boolean) {
        if (currentlyWatched) {
            dao.deleteWatchlist(uid, symbol)
        } else {
            dao.upsertWatchlist(WatchlistEntity(uid, symbol, System.currentTimeMillis()))
        }
    }

    suspend fun executePaperOrder(
        uid: String,
        instrument: MarketInstrument,
        side: String,
        orderType: String,
        quantity: Int,
        executionPrice: Double,
        alertsEnabled: Boolean
    ): Result<OrderHistoryEntity> {
        return runCatching {
            if (quantity <= 0 || quantity > AppConstants.MAX_ORDER_QUANTITY) {
                throw IllegalArgumentException("Quantity must be between 1 and ${AppConstants.MAX_ORDER_QUANTITY}.")
            }
            if (!executionPrice.isFinite() || executionPrice <= 0.0) {
                throw IllegalArgumentException("Execution price must be a positive number.")
            }

            val totalValue = quantity * executionPrice
            val now = System.currentTimeMillis()

            database.withTransaction {
                val user = dao.getUserById(uid) ?: throw IllegalStateException("Please sign in to place a paper order.")
                val existingHolding = dao.getHolding(uid, instrument.symbol)

                val realizedPnl: Double
                if (side == "BUY") {
                    if (user.virtualCashUsd < totalValue) {
                        throw IllegalArgumentException(
                            "Insufficient virtual buying power. Needed ${Formatters.currency(totalValue)}, available ${Formatters.currency(user.virtualCashUsd)}."
                        )
                    }
                    realizedPnl = 0.0
                    val newQty = (existingHolding?.quantity ?: 0) + quantity
                    val oldCost = (existingHolding?.quantity ?: 0) * (existingHolding?.avgCostPrice ?: 0.0)
                    val newAvgCost = (oldCost + totalValue) / newQty

                    dao.updateUser(
                        user.copy(
                            virtualCashUsd = (user.virtualCashUsd - totalValue).coerceAtLeast(0.0),
                            updatedAtMillis = now
                        )
                    )
                    dao.upsertHolding(
                        HoldingEntity(
                            userId = uid,
                            symbol = instrument.symbol,
                            instrumentName = instrument.name,
                            exchangeId = instrument.exchange.id,
                            quantity = newQty,
                            avgCostPrice = newAvgCost,
                            updatedAtMillis = now
                        )
                    )
                } else {
                    if (existingHolding == null || existingHolding.quantity < quantity) {
                        val held = existingHolding?.quantity ?: 0
                        throw IllegalArgumentException(
                            "Insufficient simulated shares of ${instrument.symbol}. You hold $held."
                        )
                    }
                    realizedPnl = (executionPrice - existingHolding.avgCostPrice) * quantity
                    val remaining = existingHolding.quantity - quantity
                    dao.updateUser(
                        user.copy(
                            virtualCashUsd = user.virtualCashUsd + totalValue,
                            realizedPnlUsd = user.realizedPnlUsd + realizedPnl,
                            updatedAtMillis = now
                        )
                    )
                    if (remaining == 0) {
                        dao.deleteHolding(uid, instrument.symbol)
                    } else {
                        dao.upsertHolding(
                            existingHolding.copy(
                                quantity = remaining,
                                updatedAtMillis = now
                            )
                        )
                    }
                }

                val order = OrderHistoryEntity(
                    userId = uid,
                    symbol = instrument.symbol,
                    instrumentName = instrument.name,
                    exchangeId = instrument.exchange.id,
                    side = side,
                    orderType = orderType,
                    quantity = quantity,
                    executionPrice = executionPrice,
                    totalValue = totalValue,
                    realizedPnl = realizedPnl,
                    status = "SIMULATED_FILLED",
                    executedAtMillis = now
                )
                val id = dao.insertOrder(order)
                if (alertsEnabled) {
                    val verb = if (side == "BUY") "Bought" else "Sold"
                    val pnlNote = if (side == "SELL") " · Realized ${Formatters.signedCurrency(realizedPnl)}" else ""
                    dao.insertNotification(
                        NotificationEntity(
                            userId = uid,
                            title = "Paper $side Filled: ${instrument.symbol}",
                            body = "$verb $quantity share(s) of ${instrument.symbol} at ${Formatters.currency(executionPrice)} ($orderType · Simulated)$pnlNote.",
                            category = "ORDER",
                            createdAtMillis = now
                        )
                    )
                }
                order.copy(orderId = id)
            }
        }
    }

    suspend fun markAllNotificationsRead(uid: String) = dao.markAllNotificationsRead(uid)
    suspend fun markNotificationRead(uid: String, id: Long) = dao.markNotificationRead(uid, id)
    suspend fun clearNotifications(uid: String) = dao.clearNotifications(uid)

    suspend fun setUseCandleChart(enabled: Boolean) = sessionPreferences.setUseCandleChart(enabled)
    suspend fun setShowMovingAverage(enabled: Boolean) = sessionPreferences.setShowMovingAverage(enabled)
    suspend fun setAlertsEnabled(enabled: Boolean) = sessionPreferences.setAlertsEnabled(enabled)
    suspend fun setSimulatedReplay(enabled: Boolean) = sessionPreferences.setSimulatedReplay(enabled)
}
