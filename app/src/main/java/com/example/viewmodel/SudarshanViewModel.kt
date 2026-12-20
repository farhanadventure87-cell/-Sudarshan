package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppConstants
import com.example.core.FirebaseConfigInfo
import com.example.core.FirebaseConfigStatus
import com.example.core.Formatters
import com.example.data.AppPreferences
import com.example.data.CandlePoint
import com.example.data.ChartTimeframe
import com.example.data.HoldingEntity
import com.example.data.MarketCatalog
import com.example.data.MarketExchange
import com.example.data.MarketIndexSummary
import com.example.data.MarketInstrument
import com.example.data.NotificationEntity
import com.example.data.OrderHistoryEntity
import com.example.data.SessionPreferences
import com.example.data.SudarshanDatabase
import com.example.data.TradingRepository
import com.example.data.UserEntity
import com.example.data.WatchlistEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.sin

data class HoldingWithMarket(
    val holding: HoldingEntity,
    val currentPrice: Double,
    val marketValue: Double,
    val costBasis: Double,
    val unrealizedPnl: Double,
    val unrealizedPnlPercent: Double
)

data class PortfolioMetrics(
    val virtualCash: Double = AppConstants.DEFAULT_VIRTUAL_CASH_USD,
    val investedValue: Double = 0.0,
    val marketValue: Double = 0.0,
    val unrealizedPnl: Double = 0.0,
    val realizedPnl: Double = 0.0,
    val totalEquity: Double = AppConstants.DEFAULT_VIRTUAL_CASH_USD,
    val totalReturnPercent: Double = 0.0,
    val positions: List<HoldingWithMarket> = emptyList()
)

data class AppUiState(
    val isSessionLoaded: Boolean = false,
    val currentUser: UserEntity? = null,
    val preferences: AppPreferences = AppPreferences(),
    val firebaseConfig: FirebaseConfigInfo = FirebaseConfigInfo(
        isConfigured = false,
        statusTitle = "Firebase Not Connected (Local Mode)",
        statusDetail = "",
        expectedPackageId = AppConstants.APPLICATION_ID
    ),
    val instruments: List<MarketInstrument> = MarketCatalog.baseInstruments,
    val indexSummaries: List<MarketIndexSummary> = MarketCatalog.buildIndexSummaries(MarketCatalog.baseInstruments),
    val watchlistSymbols: Set<String> = emptySet(),
    val watchlistInstruments: List<MarketInstrument> = emptyList(),
    val portfolio: PortfolioMetrics = PortfolioMetrics(),
    val orders: List<OrderHistoryEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val selectedSymbol: String = "AAPL",
    val selectedTimeframe: ChartTimeframe = ChartTimeframe.ONE_MONTH,
    val activeCandles: List<CandlePoint> = emptyList(),
    val isBusy: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
) {
    val selectedInstrument: MarketInstrument
        get() = instruments.firstOrNull { it.symbol == selectedSymbol } ?: instruments.first()
}

@OptIn(ExperimentalCoroutinesApi::class)
class SudarshanViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: TradingRepository = TradingRepository(
        SudarshanDatabase.getInstance(application),
        SessionPreferences(application)
    )
) : AndroidViewModel(application) {

    private val _instruments = MutableStateFlow(MarketCatalog.baseInstruments)
    private val _selectedSymbol = MutableStateFlow("AAPL")
    private val _selectedTimeframe = MutableStateFlow(ChartTimeframe.ONE_MONTH)
    private val _isBusy = MutableStateFlow(false)
    private val _bannerMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _isSessionLoaded = MutableStateFlow(false)
    private val _replayTick = MutableStateFlow(0)

    private var replayJob: Job? = null
    private val firebaseConfig = FirebaseConfigStatus.inspect(application)

    private val prefsFlow = repository.preferencesFlow

    private val userFlow = prefsFlow.flatMapLatest { prefs ->
        _isSessionLoaded.value = true
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid)
    }

    private val holdingsFlow = prefsFlow.flatMapLatest { prefs ->
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeHoldings(uid)
    }

    private val ordersFlow = prefsFlow.flatMapLatest { prefs ->
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeOrders(uid)
    }

    private val watchlistFlow = prefsFlow.flatMapLatest { prefs ->
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeWatchlist(uid)
    }

    private val notificationsFlow = prefsFlow.flatMapLatest { prefs ->
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeNotifications(uid)
    }

    private val coreDataFlow = combine(
        userFlow,
        holdingsFlow,
        ordersFlow,
        watchlistFlow,
        notificationsFlow
    ) { user, holdings, orders, watchlist, notifications ->
        UserDataBundle(user, holdings, orders, watchlist, notifications)
    }

    private val marketStateFlow = combine(
        _instruments,
        _selectedSymbol,
        _selectedTimeframe,
        prefsFlow
    ) { instruments, symbol, timeframe, prefs ->
        MarketBundle(instruments, symbol, timeframe, prefs)
    }

    private val transientFlow = combine(
        _isBusy,
        _bannerMessage,
        _errorMessage,
        _isSessionLoaded
    ) { busy, banner, error, loaded ->
        TransientBundle(busy, banner, error, loaded)
    }

    val uiState: StateFlow<AppUiState> = combine(
        coreDataFlow,
        marketStateFlow,
        transientFlow
    ) { data, market, transient ->
        val priceMap = market.instruments.associateBy { it.symbol }
        val selectedInst = priceMap[market.symbol] ?: market.instruments.first()
        val candles = MarketCatalog.generateCandles(selectedInst, market.timeframe)
        val watchedSet = data.watchlist.map { it.symbol }.toSet()
        val watchedInst = data.watchlist.mapNotNull { priceMap[it.symbol] }

        val positions = data.holdings.map { holding ->
            val current = priceMap[holding.symbol]?.referencePrice ?: holding.avgCostPrice
            val marketVal = current * holding.quantity
            val cost = holding.avgCostPrice * holding.quantity
            val pnl = marketVal - cost
            val pnlPct = if (cost > 0.0) (pnl / cost) * 100.0 else 0.0
            HoldingWithMarket(holding, current, marketVal, cost, pnl, pnlPct)
        }

        val virtualCash = data.user?.virtualCashUsd ?: AppConstants.DEFAULT_VIRTUAL_CASH_USD
        val invested = positions.sumOf { it.costBasis }
        val marketVal = positions.sumOf { it.marketValue }
        val unrealized = positions.sumOf { it.unrealizedPnl }
        val realized = data.user?.realizedPnlUsd ?: 0.0
        val totalEquity = virtualCash + marketVal
        val returnPct = if (AppConstants.DEFAULT_VIRTUAL_CASH_USD > 0.0) {
            ((totalEquity - AppConstants.DEFAULT_VIRTUAL_CASH_USD) / AppConstants.DEFAULT_VIRTUAL_CASH_USD) * 100.0
        } else 0.0

        AppUiState(
            isSessionLoaded = transient.isSessionLoaded,
            currentUser = data.user,
            preferences = market.prefs,
            firebaseConfig = firebaseConfig,
            instruments = market.instruments,
            indexSummaries = MarketCatalog.buildIndexSummaries(market.instruments),
            watchlistSymbols = watchedSet,
            watchlistInstruments = watchedInst,
            portfolio = PortfolioMetrics(
                virtualCash = virtualCash,
                investedValue = invested,
                marketValue = marketVal,
                unrealizedPnl = unrealized,
                realizedPnl = realized,
                totalEquity = totalEquity,
                totalReturnPercent = returnPct,
                positions = positions
            ),
            orders = data.orders,
            notifications = data.notifications,
            unreadNotificationCount = data.notifications.count { !it.isRead },
            selectedSymbol = selectedInst.symbol,
            selectedTimeframe = market.timeframe,
            activeCandles = candles,
            isBusy = transient.isBusy,
            bannerMessage = transient.bannerMessage,
            errorMessage = transient.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppUiState(firebaseConfig = firebaseConfig)
    )

    init {
        viewModelScope.launch {
            prefsFlow.collect { prefs ->
                updateSimulatedReplayJob(prefs.simulatedReplayEnabled)
            }
        }
    }

    private fun updateSimulatedReplayJob(enabled: Boolean) {
        if (!enabled) {
            replayJob?.cancel()
            replayJob = null
            _instruments.value = MarketCatalog.baseInstruments
            return
        }
        if (replayJob?.isActive == true) return
        replayJob = viewModelScope.launch {
            while (true) {
                delay(2_500L)
                val step = _replayTick.value + 1
                _replayTick.value = step
                _instruments.value = MarketCatalog.baseInstruments.mapIndexed { idx, inst ->
                    val drift = sin((step * 0.45) + idx * 1.13) * 0.0042
                    val simulatedPrice = (inst.referencePrice * (1.0 + drift)).coerceAtLeast(1.0)
                    val deltaPct = inst.changePercent + drift * 100.0
                    inst.copy(
                        referencePrice = simulatedPrice,
                        changePercent = deltaPct,
                        dayHigh = maxOf(inst.dayHigh, simulatedPrice),
                        dayLow = minOf(inst.dayLow, simulatedPrice)
                    )
                }
            }
        }
    }

    fun selectSymbol(symbol: String) {
        _selectedSymbol.value = symbol
    }

    fun selectTimeframe(timeframe: ChartTimeframe) {
        _selectedTimeframe.value = timeframe
    }

    fun clearFeedback() {
        _bannerMessage.value = null
        _errorMessage.value = null
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = repository.registerUser(fullName, email, phone, password)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Account created with ${Formatters.currency(AppConstants.DEFAULT_VIRTUAL_CASH_USD)} virtual paper credit."
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to create account."
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = repository.loginUser(email, password)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Welcome back, ${it.fullName}."
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to sign in."
            }
        }
    }

    fun resetPassword(
        email: String,
        phone: String,
        newPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = repository.resetLocalPassword(email, phone, newPassword)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Local password reset complete. You can now sign in."
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to reset password."
            }
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        photoUri: String,
        onSuccess: () -> Unit
    ) {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = repository.updateProfile(uid, fullName, phone, photoUri)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Profile updated successfully."
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to save profile."
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _bannerMessage.value = "You have been securely logged out."
            onComplete()
        }
    }

    fun deleteLocalAccount(onComplete: () -> Unit) {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteLocalAccount(uid)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Local account and paper-trading records deleted."
                onComplete()
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to delete local account."
            }
        }
    }

    fun resetPaperPortfolio() {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.resetPaperPortfolio(uid)
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "Paper trading portfolio reset to ${Formatters.currency(AppConstants.DEFAULT_VIRTUAL_CASH_USD)}."
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to reset paper portfolio."
            }
        }
    }

    fun toggleWatchlist(symbol: String) {
        val uid = uiState.value.currentUser?.uid ?: return
        val currentlyWatched = symbol in uiState.value.watchlistSymbols
        viewModelScope.launch {
            repository.toggleWatchlist(uid, symbol, currentlyWatched)
            _bannerMessage.value = if (currentlyWatched) {
                "$symbol removed from watchlist."
            } else {
                "$symbol added to watchlist."
            }
        }
    }

    fun placePaperOrder(
        instrument: MarketInstrument,
        side: String,
        orderType: String,
        quantity: Int,
        executionPrice: Double,
        onSuccess: (OrderHistoryEntity) -> Unit
    ) {
        val state = uiState.value
        val uid = state.currentUser?.uid ?: run {
            _errorMessage.value = "Please sign in first to submit paper orders."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val result = repository.executePaperOrder(
                uid = uid,
                instrument = instrument,
                side = side,
                orderType = orderType,
                quantity = quantity,
                executionPrice = executionPrice,
                alertsEnabled = state.preferences.alertsEnabled
            )
            _isBusy.value = false
            result.onSuccess { order ->
                _bannerMessage.value = "Paper $side filled: ${order.quantity} ${order.symbol} @ ${Formatters.currency(order.executionPrice)}"
                onSuccess(order)
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Order validation failed."
            }
        }
    }

    fun markAllNotificationsRead() {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(uid)
            _bannerMessage.value = "All notifications marked as read."
        }
    }

    fun markNotificationRead(id: Long) {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch { repository.markNotificationRead(uid, id) }
    }

    fun clearNotifications() {
        val uid = uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.clearNotifications(uid)
            _bannerMessage.value = "Notifications cleared."
        }
    }

    fun setUseCandleChart(enabled: Boolean) {
        viewModelScope.launch { repository.setUseCandleChart(enabled) }
    }

    fun setShowMovingAverage(enabled: Boolean) {
        viewModelScope.launch { repository.setShowMovingAverage(enabled) }
    }

    fun setAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAlertsEnabled(enabled) }
    }

    fun setSimulatedReplay(enabled: Boolean) {
        viewModelScope.launch { repository.setSimulatedReplay(enabled) }
    }

    private data class UserDataBundle(
        val user: UserEntity?,
        val holdings: List<HoldingEntity>,
        val orders: List<OrderHistoryEntity>,
        val watchlist: List<WatchlistEntity>,
        val notifications: List<NotificationEntity>
    )

    private data class MarketBundle(
        val instruments: List<MarketInstrument>,
        val symbol: String,
        val timeframe: ChartTimeframe,
        val prefs: AppPreferences
    )

    private data class TransientBundle(
        val isBusy: Boolean,
        val bannerMessage: String?,
        val errorMessage: String?,
        val isSessionLoaded: Boolean
    )

    override fun onCleared() {
        replayJob?.cancel()
        super.onCleared()
    }
}
