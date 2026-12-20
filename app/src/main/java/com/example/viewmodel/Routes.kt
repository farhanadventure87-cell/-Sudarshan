package com.example.viewmodel

object Routes {
    // 1–5: Launch & Auth
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"

    // 6–16: Core Trading & Markets
    const val HOME_DASHBOARD = "home_dashboard"
    const val MARKET_OVERVIEW = "market_overview"
    const val MARKET_NASDAQ = "market_nasdaq"
    const val MARKET_NYSE = "market_nyse"
    const val MARKET_SP500 = "market_sp500"
    const val MARKET_DOW = "market_dow"
    const val TRADING_CHARTS = "trading_charts"
    const val PAPER_TRADING = "paper_trading"
    const val WATCHLIST = "watchlist"
    const val PORTFOLIO = "portfolio"
    const val TRADING_HISTORY = "trading_history"

    // 17–21: Account, Support & Settings (22: Logout handled via confirmation dialog)
    const val USER_PROFILE = "user_profile"
    const val EDIT_PROFILE = "edit_profile"
    const val NOTIFICATIONS = "notifications"
    const val HELP_SUPPORT = "help_support"
    const val SETTINGS = "settings"

    val bottomNavRoutes = setOf(
        HOME_DASHBOARD,
        MARKET_OVERVIEW,
        PAPER_TRADING,
        PORTFOLIO,
        USER_PROFILE
    )
}
