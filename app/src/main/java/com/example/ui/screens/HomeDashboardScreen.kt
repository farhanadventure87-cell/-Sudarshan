package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppConstants
import com.example.core.Formatters
import com.example.data.MarketExchange
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IndexSummaryCard
import com.example.ui.components.InstrumentRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.StatusChip
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun HomeDashboardScreen(
    state: AppUiState,
    onOpenNotifications: () -> Unit,
    onOpenExchange: (MarketExchange) -> Unit,
    onOpenMarkets: () -> Unit,
    onOpenCharts: () -> Unit,
    onOpenPaperTrade: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onSelectInstrumentForChart: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit
) {
    val ext = SudarshanTheme.extended
    val portfolio = state.portfolio
    val returnPositive = portfolio.totalReturnPercent >= 0.0
    val signalColor = if (returnPositive) ext.profit else ext.loss
    val signalBg = if (returnPositive) ext.profitContainer else ext.lossContainer

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_icon),
                        contentDescription = "Trade With Sudarshan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            text = AppConstants.BRAND_NAME,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = ext.goldBright,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Welcome, ${state.currentUser?.fullName?.substringBefore(" ") ?: "Trader"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (state.unreadNotificationCount > 0) {
                                Badge(
                                    containerColor = ext.goldPrimary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text(state.unreadNotificationCount.coerceAtMost(9).toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = ext.goldBright
                        )
                    }
                }
            }
        }

        // Simulation Disclosure Banner
        item {
            SimulationNoticeBanner(compact = true)
        }

        // Hero Virtual Portfolio Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenPortfolio)
                    .testTag("home_portfolio_hero_card"),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ext.goldBorder.copy(alpha = 0.8f)),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ext.goldSubtle.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.surfaceContainer,
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SIMULATED EQUITY (PAPER)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.goldBright
                            )
                            StatusChip(
                                label = Formatters.percent(portfolio.totalReturnPercent),
                                color = signalColor,
                                containerColor = signalBg
                            )
                        }
                        Text(
                            text = Formatters.currency(portfolio.totalEquity),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = NumericMonoFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HeroSubMetric(
                                label = "Virtual Cash",
                                value = Formatters.currency(portfolio.virtualCash),
                                modifier = Modifier.weight(1f)
                            )
                            HeroSubMetric(
                                label = "Unrealized P&L",
                                value = Formatters.signedCurrency(portfolio.unrealizedPnl),
                                valueColor = if (portfolio.unrealizedPnl >= 0) ext.profit else ext.loss,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Trade", Icons.Default.SwapHoriz, "qa_trade", onOpenPaperTrade, Modifier.weight(1f))
                QuickActionTile("Charts", Icons.Default.CandlestickChart, "qa_charts", onOpenCharts, Modifier.weight(1f))
                QuickActionTile("Watchlist", Icons.Default.Bookmark, "qa_watchlist", onOpenWatchlist, Modifier.weight(1f))
                QuickActionTile("History", Icons.Default.History, "qa_history", onOpenHistory, Modifier.weight(1f))
            }
        }

        // Market Indices Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "U.S. Market Indices",
                    actionLabel = "View All",
                    onAction = onOpenMarkets
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.indexSummaries.forEach { summary ->
                        IndexSummaryCard(
                            summary = summary,
                            onClick = { onOpenExchange(summary.exchange) }
                        )
                    }
                }
            }
        }

        // Watchlist Preview
        item {
            SectionHeader(
                title = "Your Watchlist",
                actionLabel = "Manage",
                onAction = onOpenWatchlist
            )
        }

        if (state.watchlistInstruments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Bookmark,
                    title = "Watchlist Empty",
                    message = "Bookmark NASDAQ, NYSE, S&P 500, or Dow Jones instruments to track them here.",
                    actionLabel = "Browse Markets",
                    onAction = onOpenMarkets
                )
            }
        } else {
            items(state.watchlistInstruments.take(4), key = { it.symbol }) { inst ->
                InstrumentRow(
                    instrument = inst,
                    isWatched = true,
                    onClick = { onSelectInstrumentForChart(inst.symbol) },
                    onToggleWatch = { onToggleWatchlist(inst.symbol) }
                )
            }
        }

        // Recent Simulated Activity
        item {
            Spacer(Modifier.height(2.dp))
            SectionHeader(
                title = "Recent Paper Orders",
                actionLabel = "Full Ledger",
                onAction = onOpenHistory
            )
        }

        if (state.orders.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Text(
                        text = "No simulated orders executed yet. Tap Trade to place your first paper BUY or SELL order.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.orders.take(3), key = { it.orderId }) { order ->
                val isBuy = order.side == "BUY"
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusChip(
                                    label = order.side,
                                    color = if (isBuy) ext.profit else ext.loss,
                                    containerColor = if (isBuy) ext.profitContainer else ext.lossContainer
                                )
                                Text(
                                    text = "${order.quantity} ${order.symbol}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericMonoFont),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${order.orderType} · ${Formatters.shortDate(order.executedAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.currency(order.totalValue),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericMonoFont),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "@ ${Formatters.currency(order.executionPrice)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSubMetric(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = NumericMonoFont,
                fontWeight = FontWeight.SemiBold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SudarshanTheme.extended
    Surface(
        modifier = modifier
            .height(74.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ext.goldSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = ext.goldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
