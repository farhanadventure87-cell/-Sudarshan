package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.data.MarketExchange
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IndexSummaryCard
import com.example.ui.components.InstrumentRow
import com.example.ui.components.MetricCard
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.StatusChip
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun MarketOverviewScreen(
    state: AppUiState,
    onOpenExchange: (MarketExchange) -> Unit,
    onSelectInstrumentForChart: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit
) {
    val ext = SudarshanTheme.extended
    var query by rememberSaveable { mutableStateOf("") }
    var selectedSort by rememberSaveable { mutableStateOf("ALL") }

    val filtered = state.instruments.filter { inst ->
        query.isBlank() ||
            inst.symbol.contains(query, ignoreCase = true) ||
            inst.name.contains(query, ignoreCase = true) ||
            inst.sector.contains(query, ignoreCase = true)
    }.let { list ->
        when (selectedSort) {
            "GAINERS" -> list.sortedByDescending { it.changePercent }
            "LOSERS" -> list.sortedBy { it.changePercent }
            "VOLUME" -> list.sortedByDescending { it.referenceVolume }
            else -> list
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Market Overview",
            subtitle = "NASDAQ · NYSE · S&P 500 · Dow Jones (Reference)"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search ticker, company, or sector…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search markets") },
                    singleLine = true,
                    colors = sudarshanFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("market_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.indexSummaries.forEach { summary ->
                        IndexSummaryCard(
                            summary = summary,
                            onClick = { onOpenExchange(summary.exchange) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "ALL" to "All (${state.instruments.size})",
                        "GAINERS" to "Top Gainers",
                        "LOSERS" to "Top Decliners",
                        "VOLUME" to "By Volume"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = selectedSort == key,
                            onClick = { selectedSort = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("market_sort_$key"),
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
                        icon = Icons.Default.TrendingUp,
                        title = "No Matches Found",
                        message = "Try searching for AAPL, NVDA, JPM, SPY, or DIA."
                    )
                }
            } else {
                items(filtered, key = { it.symbol }) { inst ->
                    InstrumentRow(
                        instrument = inst,
                        isWatched = inst.symbol in state.watchlistSymbols,
                        onClick = { onSelectInstrumentForChart(inst.symbol) },
                        onToggleWatch = { onToggleWatchlist(inst.symbol) }
                    )
                }
            }
        }
    }
}

@Composable
fun ExchangeMarketScreen(
    exchange: MarketExchange,
    state: AppUiState,
    onBack: () -> Unit,
    onSelectInstrumentForChart: (String) -> Unit,
    onSelectInstrumentForTrade: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit
) {
    val ext = SudarshanTheme.extended
    val summary = state.indexSummaries.firstOrNull { it.exchange == exchange }
    val instruments = state.instruments.filter { it.exchange == exchange }
    val gainers = instruments.count { it.changePercent >= 0.0 }
    val decliners = instruments.size - gainers
    val avgChange = if (instruments.isNotEmpty()) instruments.map { it.changePercent }.average() else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = exchange.displayName,
            subtitle = exchange.tradingHoursLabel,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SimulationNoticeBanner(compact = true) }

            if (summary != null) {
                item {
                    val isPos = summary.changePercent >= 0.0
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ext.goldBorder.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${exchange.displayName} (${summary.code})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.goldBright
                                )
                                StatusChip(
                                    label = Formatters.percent(avgChange),
                                    color = if (isPos) ext.profit else ext.loss,
                                    containerColor = if (isPos) ext.profitContainer else ext.lossContainer
                                )
                            }
                            Text(
                                text = Formatters.indexPoints(summary.referencePoints),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = NumericMonoFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = exchange.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard("Advancing", "$gainers", ext.profit, "Ref. symbols", Modifier.weight(1f))
                    MetricCard("Declining", "$decliners", ext.loss, "Ref. symbols", Modifier.weight(1f))
                    MetricCard("Tracked", "${instruments.size}", ext.goldBright, exchange.shortName, Modifier.weight(1f))
                }
            }

            items(instruments, key = { it.symbol }) { inst ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InstrumentRow(
                        instrument = inst,
                        isWatched = inst.symbol in state.watchlistSymbols,
                        onClick = { onSelectInstrumentForChart(inst.symbol) },
                        onToggleWatch = { onToggleWatchlist(inst.symbol) }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Open Chart",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.goldBright,
                            modifier = Modifier
                                .clickable { onSelectInstrumentForChart(inst.symbol) }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                        Text(
                            text = "Paper Trade ${inst.symbol}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.profit,
                            modifier = Modifier
                                .clickable { onSelectInstrumentForTrade(inst.symbol) }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
