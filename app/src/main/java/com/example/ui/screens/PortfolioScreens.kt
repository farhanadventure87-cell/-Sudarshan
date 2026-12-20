package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.ui.components.AllocationDonutChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstrumentRow
import com.example.ui.components.MetricCard
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.StatusChip
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun WatchlistScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onOpenMarkets: () -> Unit,
    onSelectInstrumentForChart: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Watchlist",
            subtitle = "${state.watchlistInstruments.size} tracked reference symbols",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            if (state.watchlistInstruments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Bookmark,
                        title = "No Symbols Tracked",
                        message = "Tap the bookmark icon on any market instrument to monitor it in your watchlist.",
                        actionLabel = "Explore Markets",
                        onAction = onOpenMarkets
                    )
                }
            } else {
                items(state.watchlistInstruments, key = { it.symbol }) { inst ->
                    InstrumentRow(
                        instrument = inst,
                        isWatched = true,
                        onClick = { onSelectInstrumentForChart(inst.symbol) },
                        onToggleWatch = { onToggleWatchlist(inst.symbol) }
                    )
                }
            }
        }
    }
}

@Composable
fun PortfolioScreen(
    state: AppUiState,
    onOpenPaperTrade: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMarkets: () -> Unit
) {
    val ext = SudarshanTheme.extended
    val p = state.portfolio

    val sliceColors = listOf(
        ext.goldPrimary,
        ext.goldBright,
        ext.profit,
        ext.info,
        ext.warning,
        ext.goldMuted
    )

    val allocationSlices = buildList {
        add("Cash" to p.virtualCash.toFloat())
        p.positions.sortedByDescending { it.marketValue }.take(5).forEach { pos ->
            add(pos.holding.symbol to pos.marketValue.toFloat())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Paper Portfolio",
            subtitle = "Simulated holdings & P&L breakdown",
            trailing = {
                Text(
                    text = "History",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.goldBright,
                    modifier = Modifier
                        .clickable(onClick = onOpenHistory)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("portfolio_history_link")
                )
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard("Total Equity", Formatters.currency(p.totalEquity), ext.goldBright, "Paper Balance", Modifier.weight(1f))
                    MetricCard("Virtual Cash", Formatters.currency(p.virtualCash), MaterialTheme.colorScheme.onSurface, "Buying Power", Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        "Unrealized P&L",
                        Formatters.signedCurrency(p.unrealizedPnl),
                        if (p.unrealizedPnl >= 0) ext.profit else ext.loss,
                        "Open positions",
                        Modifier.weight(1f)
                    )
                    MetricCard(
                        "Realized P&L",
                        Formatters.signedCurrency(p.realizedPnl),
                        if (p.realizedPnl >= 0) ext.profit else ext.loss,
                        "Closed trades",
                        Modifier.weight(1f)
                    )
                }
            }

            // Allocation Donut Chart Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AllocationDonutChart(
                                slices = allocationSlices,
                                colors = sliceColors,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = Formatters.percent(p.totalReturnPercent),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NumericMonoFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (p.totalReturnPercent >= 0) ext.profit else ext.loss
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Allocation", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            val total = p.totalEquity.coerceAtLeast(1.0)
                            allocationSlices.forEachIndexed { idx, (label, value) ->
                                val pct = (value / total) * 100.0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(sliceColors[idx % sliceColors.size])
                                        )
                                        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f%%", pct),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Open Simulated Positions (${p.positions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (p.positions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "No Open Positions",
                        message = "Execute a simulated BUY order from Paper Trading or Markets to build your portfolio.",
                        actionLabel = "Browse Markets",
                        onAction = onOpenMarkets
                    )
                }
            } else {
                items(p.positions, key = { it.holding.symbol }) { pos ->
                    val isPos = pos.unrealizedPnl >= 0.0
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPaperTrade(pos.holding.symbol) }
                            .testTag("position_card_${pos.holding.symbol}"),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${pos.holding.symbol} · ${pos.holding.quantity} sh",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericMonoFont),
                                    color = ext.goldBright
                                )
                                Text(
                                    text = "Avg ${Formatters.currency(pos.holding.avgCostPrice)} · Ref ${Formatters.currency(pos.currentPrice)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = Formatters.currency(pos.marketValue),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericMonoFont),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                StatusChip(
                                    label = "${Formatters.signedCurrency(pos.unrealizedPnl)} (${Formatters.percent(pos.unrealizedPnlPercent)})",
                                    color = if (isPos) ext.profit else ext.loss,
                                    containerColor = if (isPos) ext.profitContainer else ext.lossContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TradingHistoryScreen(
    state: AppUiState,
    onBack: () -> Unit
) {
    val ext = SudarshanTheme.extended
    var filter by rememberSaveable { mutableStateOf("ALL") }

    val filtered = when (filter) {
        "BUY" -> state.orders.filter { it.side == "BUY" }
        "SELL" -> state.orders.filter { it.side == "SELL" }
        else -> state.orders
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Trading History",
            subtitle = "${state.orders.size} simulated order(s)",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL" to "All", "BUY" to "Buys", "SELL" to "Sells").forEach { (key, label) ->
                        FilterChip(
                            selected = filter == key,
                            onClick = { filter = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("history_filter_$key"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.goldSubtle,
                                selectedLabelColor = ext.goldBright
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.History,
                        title = "No Simulated Trades",
                        message = "Orders you execute inside Paper Trading will appear in this audit ledger."
                    )
                }
            } else {
                items(filtered, key = { it.orderId }) { order ->
                    val isBuy = order.side == "BUY"
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusChip(
                                        label = "${order.side} · ${order.orderType}",
                                        color = if (isBuy) ext.profit else ext.loss,
                                        containerColor = if (isBuy) ext.profitContainer else ext.lossContainer
                                    )
                                    Text(
                                        text = order.symbol,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericMonoFont),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = Formatters.currency(order.totalValue),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericMonoFont),
                                    color = ext.goldBright
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${order.quantity} sh @ ${Formatters.currency(order.executionPrice)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.timestamp(order.executedAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textTertiary
                                )
                            }
                            if (!isBuy) {
                                Text(
                                    text = "Simulated Realized P&L: ${Formatters.signedCurrency(order.realizedPnl)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFont),
                                    color = if (order.realizedPnl >= 0) ext.profit else ext.loss
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
