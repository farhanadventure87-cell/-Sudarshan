package com.example

import com.example.core.Formatters
import com.example.core.PasswordHasher
import com.example.core.ValidationResult
import com.example.core.Validators
import com.example.data.ChartTimeframe
import com.example.data.MarketCatalog
import com.example.data.MarketExchange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun passwordHasher_createsSaltedHashAndVerifies() {
        val hash1 = PasswordHasher.hash("Sudarshan2026")
        val hash2 = PasswordHasher.hash("Sudarshan2026")
        assertNotEquals(hash1, hash2)
        assertTrue(PasswordHasher.verify("Sudarshan2026", hash1))
        assertFalse(PasswordHasher.verify("WrongPass123", hash1))
        assertFalse(PasswordHasher.verify("Sudarshan2026", "malformed-hash"))
    }

    @Test
    fun validators_acceptValidInputsAndRejectInvalid() {
        assertTrue(Validators.validateName("Abhishek") is ValidationResult.Valid)
        assertTrue(Validators.validateName("A") is ValidationResult.Invalid)
        assertTrue(Validators.validateEmail("trader@sudarshan.app") is ValidationResult.Valid)
        assertTrue(Validators.validateEmail("not-an-email") is ValidationResult.Invalid)
        assertTrue(Validators.validatePhone("+91 8955123624") is ValidationResult.Valid)
        assertTrue(Validators.validatePhone("123") is ValidationResult.Invalid)
        assertTrue(Validators.validatePassword("Strong123") is ValidationResult.Valid)
        assertTrue(Validators.validatePassword("weak") is ValidationResult.Invalid)
        assertTrue(Validators.validatePassword("12345678") is ValidationResult.Invalid)

        val (validQty, qtyErr) = Validators.validateOrderQuantity("25")
        assertEquals(25, validQty)
        assertNull(qtyErr)

        val (badQty, badQtyErr) = Validators.validateOrderQuantity("0")
        assertNull(badQty)
        assertNotNull(badQtyErr)

        val (badPrice, badPriceErr) = Validators.validateLimitPrice("-5.0")
        assertNull(badPrice)
        assertNotNull(badPriceErr)
    }

    @Test
    fun marketCatalog_containsAllFourExchangesAndValidCandles() {
        val exchanges = MarketCatalog.baseInstruments.map { it.exchange }.toSet()
        assertEquals(
            setOf(MarketExchange.NASDAQ, MarketExchange.NYSE, MarketExchange.SP500, MarketExchange.DOW),
            exchanges
        )

        val apple = MarketCatalog.baseInstruments.first { it.symbol == "AAPL" }
        val candles = MarketCatalog.generateCandles(apple, ChartTimeframe.ONE_MONTH)
        assertEquals(ChartTimeframe.ONE_MONTH.candleCount, candles.size)
        assertTrue(candles.all { it.high >= it.low && it.volume > 0L })
        assertEquals(apple.referencePrice, candles.last().close, 0.01)
    }

    @Test
    fun formatters_handleCurrencyAndSignsCorrectly() {
        assertEquals("$100,000.00", Formatters.currency(100_000.0))
        assertEquals("+$250.50", Formatters.signedCurrency(250.5))
        assertEquals("-$99.10", Formatters.signedCurrency(-99.1))
        assertEquals("+1.25%", Formatters.percent(1.25))
        assertEquals("-0.50%", Formatters.percent(-0.5))
    }
}
