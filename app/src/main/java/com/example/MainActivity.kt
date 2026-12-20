package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.MarketExchange
import com.example.ui.components.ConfirmationModal
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.ExchangeMarketScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MarketOverviewScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PaperTradingScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TradingChartsScreen
import com.example.ui.screens.TradingHistoryScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.SudarshanTheme
import com.example.ui.theme.TradeWithSudarshanTheme
import com.example.viewmodel.Routes
import com.example.viewmodel.SudarshanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeWithSudarshanTheme {
                TradeWithSudarshanApp()
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val primaryNavItems = listOf(
    BottomNavItem(Routes.HOME_DASHBOARD, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavItem(Routes.MARKET_OVERVIEW, "Markets", Icons.Filled.CandlestickChart, Icons.Outlined.CandlestickChart, "nav_markets"),
    BottomNavItem(Routes.PAPER_TRADING, "Trade", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz, "nav_trade"),
    BottomNavItem(Routes.PORTFOLIO, "Portfolio", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_portfolio"),
    BottomNavItem(Routes.USER_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun TradeWithSudarshanApp(
    viewModel: SudarshanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val showChrome = currentRoute in Routes.bottomNavRoutes

    fun navigateToExchange(exchange: MarketExchange) {
        val route = when (exchange) {
            MarketExchange.NASDAQ -> Routes.MARKET_NASDAQ
            MarketExchange.NYSE -> Routes.MARKET_NYSE
            MarketExchange.SP500 -> Routes.MARKET_SP500
            MarketExchange.DOW -> Routes.MARKET_DOW
        }
        navController.navigate(route)
    }

    fun navigateBottomTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp && showChrome

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = SudarshanTheme.extended.goldBright
                ) {
                    primaryNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateBottomTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.tag),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = SudarshanTheme.extended.goldBright,
                                indicatorColor = SudarshanTheme.extended.goldPrimary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            primaryNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateBottomTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = SudarshanTheme.extended.goldBright,
                                        indicatorColor = SudarshanTheme.extended.goldPrimary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() }
                    ) {
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                isSessionLoaded = state.isSessionLoaded,
                                isAuthenticated = state.currentUser != null,
                                onFinished = { authed ->
                                    val dest = if (authed) Routes.HOME_DASHBOARD else Routes.WELCOME
                                    navController.navigate(dest) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                firebaseConfig = state.firebaseConfig,
                                onCreateAccount = { navController.navigate(Routes.REGISTER) },
                                onSignIn = { navController.navigate(Routes.LOGIN) },
                                onOpenSupport = { navController.navigate(Routes.HELP_SUPPORT) }
                            )
                        }

                        composable(Routes.LOGIN) {
                            LoginScreen(
                                firebaseConfig = state.firebaseConfig,
                                isBusy = state.isBusy,
                                errorMessage = state.errorMessage,
                                onBack = { navController.popBackStack() },
                                onLogin = { email, password ->
                                    viewModel.login(email, password) {
                                        navController.navigate(Routes.HOME_DASHBOARD) {
                                            popUpTo(Routes.WELCOME) { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateRegister = {
                                    viewModel.clearFeedback()
                                    navController.navigate(Routes.REGISTER)
                                },
                                onNavigateForgotPassword = {
                                    viewModel.clearFeedback()
                                    navController.navigate(Routes.FORGOT_PASSWORD)
                                }
                            )
                        }

                        composable(Routes.REGISTER) {
                            RegisterScreen(
                                firebaseConfig = state.firebaseConfig,
                                isBusy = state.isBusy,
                                errorMessage = state.errorMessage,
                                onBack = { navController.popBackStack() },
                                onRegister = { name, email, phone, password ->
                                    viewModel.register(name, email, phone, password) {
                                        navController.navigate(Routes.HOME_DASHBOARD) {
                                            popUpTo(Routes.WELCOME) { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateLogin = {
                                    viewModel.clearFeedback()
                                    navController.navigate(Routes.LOGIN)
                                }
                            )
                        }

                        composable(Routes.FORGOT_PASSWORD) {
                            ForgotPasswordScreen(
                                firebaseConfig = state.firebaseConfig,
                                isBusy = state.isBusy,
                                errorMessage = state.errorMessage,
                                onBack = { navController.popBackStack() },
                                onResetPassword = { email, phone, newPassword ->
                                    viewModel.resetPassword(email, phone, newPassword) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(Routes.HOME_DASHBOARD) {
                            HomeDashboardScreen(
                                state = state,
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenExchange = ::navigateToExchange,
                                onOpenMarkets = { navigateBottomTab(Routes.MARKET_OVERVIEW) },
                                onOpenCharts = { navController.navigate(Routes.TRADING_CHARTS) },
                                onOpenPaperTrade = { navigateBottomTab(Routes.PAPER_TRADING) },
                                onOpenWatchlist = { navController.navigate(Routes.WATCHLIST) },
                                onOpenHistory = { navController.navigate(Routes.TRADING_HISTORY) },
                                onOpenPortfolio = { navigateBottomTab(Routes.PORTFOLIO) },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.MARKET_OVERVIEW) {
                            MarketOverviewScreen(
                                state = state,
                                onOpenExchange = ::navigateToExchange,
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.MARKET_NASDAQ) {
                            ExchangeMarketScreen(
                                exchange = MarketExchange.NASDAQ,
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onSelectInstrumentForTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.MARKET_NYSE) {
                            ExchangeMarketScreen(
                                exchange = MarketExchange.NYSE,
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onSelectInstrumentForTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.MARKET_SP500) {
                            ExchangeMarketScreen(
                                exchange = MarketExchange.SP500,
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onSelectInstrumentForTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.MARKET_DOW) {
                            ExchangeMarketScreen(
                                exchange = MarketExchange.DOW,
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onSelectInstrumentForTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.TRADING_CHARTS) {
                            TradingChartsScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectSymbol = viewModel::selectSymbol,
                                onSelectTimeframe = viewModel::selectTimeframe,
                                onToggleChartStyle = viewModel::setUseCandleChart,
                                onToggleMovingAverage = viewModel::setShowMovingAverage,
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onOpenPaperTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                }
                            )
                        }

                        composable(Routes.PAPER_TRADING) {
                            PaperTradingScreen(
                                state = state,
                                onSelectSymbol = viewModel::selectSymbol,
                                onOpenCharts = { navController.navigate(Routes.TRADING_CHARTS) },
                                onSubmitOrder = { side, orderType, qty, price ->
                                    viewModel.placePaperOrder(
                                        instrument = state.selectedInstrument,
                                        side = side,
                                        orderType = orderType,
                                        quantity = qty,
                                        executionPrice = price,
                                        onSuccess = { }
                                    )
                                }
                            )
                        }

                        composable(Routes.WATCHLIST) {
                            WatchlistScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onOpenMarkets = { navigateBottomTab(Routes.MARKET_OVERVIEW) },
                                onSelectInstrumentForChart = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navController.navigate(Routes.TRADING_CHARTS)
                                },
                                onToggleWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(Routes.PORTFOLIO) {
                            PortfolioScreen(
                                state = state,
                                onOpenPaperTrade = { symbol ->
                                    viewModel.selectSymbol(symbol)
                                    navigateBottomTab(Routes.PAPER_TRADING)
                                },
                                onOpenHistory = { navController.navigate(Routes.TRADING_HISTORY) },
                                onOpenMarkets = { navigateBottomTab(Routes.MARKET_OVERVIEW) }
                            )
                        }

                        composable(Routes.TRADING_HISTORY) {
                            TradingHistoryScreen(
                                state = state,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.USER_PROFILE) {
                            UserProfileScreen(
                                state = state,
                                onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenWatchlist = { navController.navigate(Routes.WATCHLIST) },
                                onOpenHistory = { navController.navigate(Routes.TRADING_HISTORY) },
                                onOpenSupport = { navController.navigate(Routes.HELP_SUPPORT) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onRequestLogout = { showLogoutConfirm = true }
                            )
                        }

                        composable(Routes.EDIT_PROFILE) {
                            EditProfileScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSave = { name, phone, uri ->
                                    viewModel.updateProfile(name, phone, uri) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onMarkRead = viewModel::markNotificationRead,
                                onClearAll = viewModel::clearNotifications
                            )
                        }

                        composable(Routes.HELP_SUPPORT) {
                            HelpSupportScreen(
                                onBack = { navController.popBackStack() },
                                onShowMessage = { msg ->
                                    // Trigger snackbar directly via ViewModel isn't needed; handle inline
                                    android.widget.Toast.makeText(
                                        navController.context,
                                        msg,
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onToggleCandleChart = viewModel::setUseCandleChart,
                                onToggleMovingAverage = viewModel::setShowMovingAverage,
                                onToggleAlerts = viewModel::setAlertsEnabled,
                                onToggleSimulatedReplay = viewModel::setSimulatedReplay,
                                onResetPortfolio = viewModel::resetPaperPortfolio,
                                onRequestLogout = { showLogoutConfirm = true },
                                onDeleteAccount = {
                                    viewModel.deleteLocalAccount {
                                        navController.navigate(Routes.WELCOME) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        ConfirmationModal(
            title = "Log Out?",
            message = "Your local paper trading records remain safely stored on this device. Sign back in anytime with your email and password.",
            confirmLabel = "Log Out",
            isDestructive = true,
            onConfirm = {
                showLogoutConfirm = false
                viewModel.logout {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}
