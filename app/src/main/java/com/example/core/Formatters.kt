package com.example.core

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val currencyFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    fun currency(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return currencyFormat.format(safe)
    }

    fun signedCurrency(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        val sign = if (safe > 0.0) "+" else if (safe < 0.0) "-" else ""
        return "$sign${currencyFormat.format(abs(safe))}"
    }

    fun percent(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        val sign = if (safe > 0.0) "+" else ""
        return String.format(Locale.US, "%s%.2f%%", sign, safe)
    }

    fun indexPoints(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return String.format(Locale.US, "%,.2f", safe)
    }

    fun compactVolume(value: Long): String {
        val absVal = abs(value)
        return when {
            absVal >= 1_000_000_000L -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
            absVal >= 1_000_000L -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
            absVal >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
            else -> value.toString()
        }
    }

    fun timestamp(epochMillis: Long): String {
        val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return fmt.format(Date(epochMillis))
    }

    fun shortDate(epochMillis: Long): String {
        val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.US)
        return fmt.format(Date(epochMillis))
    }
}
