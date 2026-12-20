package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.core.Validators
import com.example.data.ChartTimeframe
import com.example.ui.components.ConfirmationModal
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveMarketChart
import com.example.ui.components.MetricCard
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.StatusChip
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun TradingChartsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSelectSymbol: (String) -> Unit,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onToggleChartStyle: (Boolean) -> Unit,
    onToggleMovingAverage: (Boolean) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onOpenPaperTrade: (String) -> Unit
) {
    val ext = SudarshanTheme.extended
    val inst = state.selectedInstrument
    val isWatched = inst.symbol in state.watchlistSymbols
    val isPositive = inst.changePercent >= 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "${inst.symbol} Chart",
            subtitle = "${inst.exchange.displayName} · Simulated OHLC",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { onToggleWatchlist(inst.symbol) },
                    modifier = Modifier.testTag("chart_watch_toggle")
                ) {
                    Icon(
                        imageVector = if (isWatched) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Toggle watchlist",
                        tint = if (isWatched) ext.goldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            // Quick Instrument Switcher
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.instruments.take(12).forEach { item ->
                        FilterChip(
                            selected = item.symbol == inst.symbol,
                            onClick = { onSelectSymbol(item.symbol) },
                            label = { Text(item.symbol, fontFamily = NumericMonoFont) },
                            modifier = Modifier.testTag("chart_symbol_${item.symbol}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.goldSubtle,
                                selectedLabelColor = ext.goldBright
                            )
                        )
                    }
                }
            }

            // Price Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = inst.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = Formatters.currency(inst.referencePrice),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = NumericMonoFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        StatusChip(
                            label = "${Formatters.signedCurrency(inst.changeAmount)} (${Formatters.percent(inst.changePercent)})",
                            color = if (isPositive) ext.profit else ext.loss,
                            containerColor = if (isPositive) ext.profitContainer else ext.lossContainer
                        )
                    }
                }
            }

            // Timeframe & Chart Type Controls
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartTimeframe.entries.forEach { tf ->
                        FilterChip(
                            selected = state.selectedTimeframe == tf,
                            onClick = { onSelectTimeframe(tf) },
                            label = { Text(tf.label, fontFamily = NumericMonoFont) },
                            modifier = Modifier.testTag("chart_tf_${tf.label}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.goldPrimary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    FilterChip(
                        selected = state.preferences.useCandleChart,
                        onClick = { onToggleChartStyle(!state.preferences.useCandleChart) },
                        label = { Text(if (state.preferences.useCandleChart) "Candles" else "Area") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.preferences.useCandleChart) Icons.Default.CandlestickChart else Icons.Default.ShowChart,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    FilterChip(
                        selected = state.preferences.showMovingAverage,
                        onClick = { onToggleMovingAverage(!state.preferences.showMovingAverage) },
                        label = { Text("MA5") }
                    )
                }
            }

            // Interactive Canvas Chart
            item {
                InteractiveMarketChart(
                    candles = state.activeCandles,
                    useCandles = state.preferences.useCandleChart,
                    showMovingAverage = state.preferences.showMovingAverage
                )
            }

            // Reference Instrument Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard("Ref. High", Formatters.currency(inst.dayHigh), modifier = Modifier.weight(1f))
                    MetricCard("Ref. Low", Formatters.currency(inst.dayLow), modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard("Ref. Volume", Formatters.compactVolume(inst.referenceVolume), modifier = Modifier.weight(1f))
                    MetricCard("Market Cap", inst.marketCapLabel, ext.goldBright, inst.sector, Modifier.weight(1f))
                }
            }

            // Trade Action
            item {
                Spacer(Modifier.height(4.dp))
                GoldPrimaryButton(
                    text = "Paper Trade ${inst.symbol}",
                    onClick = { onOpenPaperTrade(inst.symbol) },
                    testTag = "chart_trade_button"
                )
            }
        }
    }
}

@Composable
fun PaperTradingScreen(
    state: AppUiState,
    onSelectSymbol: (String) -> Unit,
    onOpenCharts: () -> Unit,
    onSubmitOrder: (side: String, orderType: String, quantity: Int, executionPrice: Double) -> Unit
) {
    val ext = SudarshanTheme.extended
    val inst = state.selectedInstrument
    val holding = state.portfolio.positions.firstOrNull { it.holding.symbol == inst.symbol }

    var side by rememberSaveable { mutableStateOf("BUY") }
    var orderType by rememberSaveable { mutableStateOf("MARKET") }
    var qtyText by rememberSaveable { mutableStateOf("10") }
    var limitPriceText by rememberSaveable(inst.symbol) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", inst.referencePrice))
    }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    val parsedQty = Validators.validateOrderQuantity(qtyText).first ?: 0
    val parsedLimit = Validators.validateLimitPrice(limitPriceText).first ?: inst.referencePrice
    val effectivePrice = if (orderType == "MARKET") inst.referencePrice else parsedLimit
    val estimatedTotal = parsedQty * effectivePrice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Paper Trading",
            subtitle = "Simulated execution · Zero real money"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner() }

            // Symbol picker
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.instruments.forEach { item ->
                        FilterChip(
                            selected = item.symbol == inst.symbol,
                            onClick = { onSelectSymbol(item.symbol); localError = null },
                            label = { Text(item.symbol, fontFamily = NumericMonoFont) },
                            modifier = Modifier.testTag("trade_symbol_${item.symbol}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.goldSubtle,
                                selectedLabelColor = ext.goldBright
                            )
                        )
                    }
                }
            }

            // Selected quote card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.goldBorder.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${inst.symbol} · ${inst.exchange.shortName}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericMonoFont),
                                color = ext.goldBright
                            )
                            Text(
                                text = inst.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Held (Paper): ${holding?.holding?.quantity ?: 0} shares",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textTertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.currency(inst.referencePrice),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = NumericMonoFont),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusChip(
                                label = Formatters.percent(inst.changePercent),
                                color = if (inst.changePercent >= 0) ext.profit else ext.loss,
                                containerColor = if (inst.changePercent >= 0) ext.profitContainer else ext.lossContainer
                            )
                        }
                    }
                }
            }

            // Buy / Sell Segmented Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { side = "BUY"; localError = null },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("order_side_buy"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (side == "BUY") ext.profit else MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = if (side == "BUY") Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("BUY (Paper)", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { side = "SELL"; localError = null },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("order_side_sell"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (side == "SELL") ext.loss else MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = if (side == "SELL") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("SELL (Paper)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Order Type
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("MARKET", "LIMIT").forEach { type ->
                        FilterChip(
                            selected = orderType == type,
                            onClick = { orderType = type; localError = null },
                            label = { Text("$type (Simulated)") },
                            modifier = Modifier.testTag("order_type_$type"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.goldSubtle,
                                selectedLabelColor = ext.goldBright
                            )
                        )
                    }
                }
            }

            // Quantity input & steppers
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = (parsedQty - 1).coerceAtLeast(1)
                            qtyText = next.toString()
                            localError = null
                        },
                        modifier = Modifier.testTag("qty_minus_button")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", tint = ext.goldBright)
                    }
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; localError = null },
                        label = { Text("Shares Quantity") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sudarshanFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("order_qty_input")
                    )
                    IconButton(
                        onClick = {
                            val next = (parsedQty + 1).coerceAtMost(10_000)
                            qtyText = next.toString()
                            localError = null
                        },
                        modifier = Modifier.testTag("qty_plus_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase quantity", tint = ext.goldBright)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 5, 10, 25, 50).forEach { preset ->
                        FilterChip(
                            selected = parsedQty == preset,
                            onClick = { qtyText = preset.toString(); localError = null },
                            label = { Text("$preset", fontFamily = NumericMonoFont) },
                            modifier = Modifier.testTag("qty_preset_$preset")
                        )
                    }
                }
            }

            // Limit Price field if LIMIT selected
            if (orderType == "LIMIT") {
                item {
                    OutlinedTextField(
                        value = limitPriceText,
                        onValueChange = { limitPriceText = it; localError = null },
                        label = { Text("Simulated Limit Price (USD)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = sudarshanFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("order_limit_price_input")
                    )
                }
            }

            // Order Summary Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryLine("Available Virtual Cash", Formatters.currency(state.portfolio.virtualCash))
                        SummaryLine("Order Price", Formatters.currency(effectivePrice))
                        SummaryLine("Quantity", "$parsedQty shares")
                        HorizontalDivider(color = ext.borderSubtle)
                        SummaryLine(
                            label = "Estimated Simulated Total",
                            value = Formatters.currency(estimatedTotal),
                            highlight = true
                        )
                    }
                }
            }

            val err = localError ?: state.errorMessage
            if (!err.isNullOrBlank()) {
                item {
                    Surface(
                        color = ext.lossContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.loss.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(err, color = ext.loss, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                GoldPrimaryButton(
                    text = "Review Paper $side Order",
                    isLoading = state.isBusy,
                    onClick = {
                        val (validQty, qtyErr) = Validators.validateOrderQuantity(qtyText)
                        val (validPrice, priceErr) = if (orderType == "LIMIT") {
                            Validators.validateLimitPrice(limitPriceText)
                        } else inst.referencePrice to null

                        when {
                            validQty == null -> localError = qtyErr
                            validPrice == null -> localError = priceErr
                            side == "BUY" && state.portfolio.virtualCash < validQty * validPrice ->
                                localError = "Insufficient virtual cash for this simulated order."
                            side == "SELL" && (holding?.holding?.quantity ?: 0) < validQty ->
                                localError = "Insufficient simulated shares of ${inst.symbol} to sell."
                            else -> showConfirm = true
                        }
                    },
                    testTag = "review_order_button"
                )
            }

            item {
                GoldOutlinedButton(
                    text = "View ${inst.symbol} Chart",
                    onClick = onOpenCharts,
                    icon = Icons.Default.CandlestickChart,
                    testTag = "trade_open_chart_button"
                )
            }

            item {
                Text(
                    text = "Real-money trading is permanently disabled in this build until licensed brokerage integrations and regulatory approvals are completed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textTertiary
                )
            }
        }
    }

    if (showConfirm) {
        ConfirmationModal(
            title = "Confirm Paper $side Order",
            message = "Simulate $side $parsedQty share(s) of ${inst.symbol} at ${Formatters.currency(effectivePrice)} ($orderType)? Total simulated value: ${Formatters.currency(estimatedTotal)}.",
            confirmLabel = "Execute Simulation",
            onConfirm = {
                showConfirm = false
                onSubmitOrder(side, orderType, parsedQty, effectivePrice)
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (highlight) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = (if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
                .copy(fontFamily = NumericMonoFont, fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium),
            color = if (highlight) SudarshanTheme.extended.goldBright else MaterialTheme.colorScheme.onSurface
        )
    }
}
