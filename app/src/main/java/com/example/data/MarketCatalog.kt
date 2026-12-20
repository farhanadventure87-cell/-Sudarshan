package com.example.data

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class MarketExchange(
    val id: String,
    val displayName: String,
    val shortName: String,
    val description: String,
    val tradingHoursLabel: String
) {
    NASDAQ(
        id = "NASDAQ",
        displayName = "NASDAQ",
        shortName = "NDX",
        description = "Technology, semiconductor, software, and growth equities (reference paper-trading universe).",
        tradingHoursLabel = "09:30–16:00 ET (Reference)"
    ),
    NYSE(
        id = "NYSE",
        displayName = "NYSE",
        shortName = "NYSE",
        description = "Global blue-chip financial, industrial, energy, and healthcare equities (reference universe).",
        tradingHoursLabel = "09:30–16:00 ET (Reference)"
    ),
    SP500(
        id = "SP500",
        displayName = "S&P 500",
        shortName = "SPX",
        description = "Broad large-cap U.S. equity benchmark and ETF proxy instruments (reference universe).",
        tradingHoursLabel = "09:30–16:00 ET (Reference)"
    ),
    DOW(
        id = "DOW",
        displayName = "Dow Jones",
        shortName = "DJI",
        description = "Price-weighted industrial leaders and benchmark ETF proxies (reference universe).",
        tradingHoursLabel = "09:30–16:00 ET (Reference)"
    )
}

enum class ChartTimeframe(val label: String, val candleCount: Int, val volatilityScale: Double) {
    ONE_DAY("1D", 32, 0.0045),
    ONE_WEEK("1W", 36, 0.009),
    ONE_MONTH("1M", 40, 0.015),
    THREE_MONTHS("3M", 44, 0.022),
    ONE_YEAR("1Y", 48, 0.032)
}

data class MarketInstrument(
    val symbol: String,
    val name: String,
    val exchange: MarketExchange,
    val sector: String,
    val referencePrice: Double,
    val changePercent: Double,
    val referenceVolume: Long,
    val dayHigh: Double,
    val dayLow: Double,
    val marketCapLabel: String,
    val isIndexProxy: Boolean = false
) {
    val changeAmount: Double
        get() = referencePrice * (changePercent / 100.0)
}

data class MarketIndexSummary(
    val exchange: MarketExchange,
    val code: String,
    val referencePoints: Double,
    val changePercent: Double,
    val constituentCount: Int,
    val sparkline: List<Double>
) {
    val changePoints: Double
        get() = referencePoints * (changePercent / 100.0)
}

data class CandlePoint(
    val index: Int,
    val label: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
)

/**
 * Deterministic reference catalog used strictly for educational paper trading.
 * This is NOT live market data from an exchange feed.
 */
object MarketCatalog {

    val baseInstruments: List<MarketInstrument> = listOf(
        // NASDAQ
        MarketInstrument("QQQ", "Invesco QQQ Trust (NASDAQ-100 ETF)", MarketExchange.NASDAQ, "Index ETF", 514.20, 0.84, 38_400_000L, 516.80, 509.10, "$310B", true),
        MarketInstrument("AAPL", "Apple Inc.", MarketExchange.NASDAQ, "Consumer Tech", 232.65, 1.12, 46_200_000L, 234.10, 229.90, "$3.51T"),
        MarketInstrument("MSFT", "Microsoft Corporation", MarketExchange.NASDAQ, "Software", 441.80, 0.65, 22_900_000L, 444.20, 437.50, "$3.28T"),
        MarketInstrument("NVDA", "NVIDIA Corporation", MarketExchange.NASDAQ, "Semiconductors", 138.45, 2.34, 194_500_000L, 140.20, 134.80, "$3.39T"),
        MarketInstrument("AMZN", "Amazon.com Inc.", MarketExchange.NASDAQ, "E-Commerce", 214.30, -0.42, 34_100_000L, 216.15, 212.90, "$2.25T"),
        MarketInstrument("GOOGL", "Alphabet Inc. Class A", MarketExchange.NASDAQ, "Internet", 186.10, 0.58, 25_600_000L, 187.40, 184.20, "$2.30T"),
        MarketInstrument("META", "Meta Platforms Inc.", MarketExchange.NASDAQ, "Social Media", 598.75, 1.45, 14_300_000L, 602.10, 589.60, "$1.51T"),
        MarketInstrument("TSLA", "Tesla Inc.", MarketExchange.NASDAQ, "Automotive", 342.90, -1.68, 71_800_000L, 350.40, 339.15, "$1.09T"),
        MarketInstrument("AVGO", "Broadcom Inc.", MarketExchange.NASDAQ, "Semiconductors", 224.15, 1.04, 19_200_000L, 226.40, 220.80, "$1.04T"),

        // NYSE
        MarketInstrument("JPM", "JPMorgan Chase & Co.", MarketExchange.NYSE, "Banking", 242.50, 0.92, 9_800_000L, 244.10, 239.75, "$685B"),
        MarketInstrument("V", "Visa Inc.", MarketExchange.NYSE, "Payments", 312.40, 0.41, 6_400_000L, 314.00, 310.10, "$612B"),
        MarketInstrument("WMT", "Walmart Inc.", MarketExchange.NYSE, "Retail", 92.35, 0.77, 16_900_000L, 93.10, 91.40, "$742B"),
        MarketInstrument("XOM", "Exxon Mobil Corporation", MarketExchange.NYSE, "Energy", 118.60, -0.88, 15_200_000L, 120.30, 117.90, "$518B"),
        MarketInstrument("JNJ", "Johnson & Johnson", MarketExchange.NYSE, "Healthcare", 156.20, -0.24, 7_100_000L, 157.30, 155.45, "$376B"),
        MarketInstrument("UNH", "UnitedHealth Group Inc.", MarketExchange.NYSE, "Healthcare", 584.10, 0.53, 3_600_000L, 588.00, 579.20, "$538B"),
        MarketInstrument("MA", "Mastercard Incorporated", MarketExchange.NYSE, "Payments", 522.85, 0.66, 2_800_000L, 525.10, 518.90, "$482B"),

        // S&P 500
        MarketInstrument("SPY", "SPDR S&P 500 ETF Trust", MarketExchange.SP500, "Index ETF", 596.40, 0.52, 54_700_000L, 598.10, 592.30, "$618B", true),
        MarketInstrument("VOO", "Vanguard S&P 500 ETF", MarketExchange.SP500, "Index ETF", 547.80, 0.51, 5_900_000L, 549.40, 544.10, "$575B", true),
        MarketInstrument("BRK.B", "Berkshire Hathaway Inc. B", MarketExchange.SP500, "Financials", 468.25, 0.38, 3_900_000L, 470.50, 465.40, "$1.01T"),
        MarketInstrument("LLY", "Eli Lilly and Company", MarketExchange.SP500, "Pharma", 812.40, 1.29, 3_100_000L, 818.60, 801.20, "$772B"),
        MarketInstrument("PG", "Procter & Gamble Co.", MarketExchange.SP500, "Consumer", 172.15, -0.19, 6_200_000L, 173.40, 171.50, "$405B"),
        MarketInstrument("COST", "Costco Wholesale Corp.", MarketExchange.SP500, "Retail", 948.60, 0.74, 2_100_000L, 953.20, 941.00, "$421B"),

        // Dow Jones
        MarketInstrument("DIA", "SPDR Dow Jones Industrial ETF", MarketExchange.DOW, "Index ETF", 438.90, 0.34, 4_200_000L, 440.80, 436.10, "$39B", true),
        MarketInstrument("GS", "Goldman Sachs Group Inc.", MarketExchange.DOW, "Banking", 588.30, 1.18, 2_400_000L, 592.10, 581.00, "$185B"),
        MarketInstrument("HD", "The Home Depot Inc.", MarketExchange.DOW, "Retail", 412.75, -0.35, 3_500_000L, 415.90, 410.40, "$410B"),
        MarketInstrument("CAT", "Caterpillar Inc.", MarketExchange.DOW, "Industrials", 386.45, 0.62, 2_700_000L, 389.20, 382.90, "$187B"),
        MarketInstrument("BA", "The Boeing Company", MarketExchange.DOW, "Aerospace", 162.80, -1.24, 9_100_000L, 165.40, 161.10, "$118B"),
        MarketInstrument("DIS", "The Walt Disney Company", MarketExchange.DOW, "Media", 114.25, 0.89, 10_400_000L, 115.60, 112.90, "$207B")
    )

    fun buildIndexSummaries(instruments: List<MarketInstrument>): List<MarketIndexSummary> {
        return listOf(
            MarketIndexSummary(
                exchange = MarketExchange.NASDAQ,
                code = "IXIC",
                referencePoints = 19_482.65,
                changePercent = avgChange(instruments, MarketExchange.NASDAQ),
                constituentCount = instruments.count { it.exchange == MarketExchange.NASDAQ },
                sparkline = generateSparkline("IXIC", 19_482.65)
            ),
            MarketIndexSummary(
                exchange = MarketExchange.NYSE,
                code = "NYA",
                referencePoints = 19_865.10,
                changePercent = avgChange(instruments, MarketExchange.NYSE),
                constituentCount = instruments.count { it.exchange == MarketExchange.NYSE },
                sparkline = generateSparkline("NYA", 19_865.10)
            ),
            MarketIndexSummary(
                exchange = MarketExchange.SP500,
                code = "SPX",
                referencePoints = 5_984.30,
                changePercent = avgChange(instruments, MarketExchange.SP500),
                constituentCount = instruments.count { it.exchange == MarketExchange.SP500 },
                sparkline = generateSparkline("SPX", 5_984.30)
            ),
            MarketIndexSummary(
                exchange = MarketExchange.DOW,
                code = "DJI",
                referencePoints = 43_912.40,
                changePercent = avgChange(instruments, MarketExchange.DOW),
                constituentCount = instruments.count { it.exchange == MarketExchange.DOW },
                sparkline = generateSparkline("DJI", 43_912.40)
            )
        )
    }

    private fun avgChange(list: List<MarketInstrument>, exchange: MarketExchange): Double {
        val subset = list.filter { it.exchange == exchange }
        return if (subset.isEmpty()) 0.0 else subset.map { it.changePercent }.average()
    }

    private fun generateSparkline(seedText: String, endValue: Double): List<Double> {
        val seed = seedText.hashCode().toDouble()
        return List(20) { i ->
            val progress = i / 19.0
            val wave = sin(i * 0.55 + seed * 0.01) * 0.008 + cos(i * 0.31 + seed * 0.02) * 0.005
            endValue * (0.985 + progress * 0.015 + wave)
        }
    }

    fun generateCandles(
        instrument: MarketInstrument,
        timeframe: ChartTimeframe
    ): List<CandlePoint> {
        val seed = abs((instrument.symbol + timeframe.label).hashCode())
        val count = timeframe.candleCount
        val vol = timeframe.volatilityScale
        val targetEnd = instrument.referencePrice
        val driftSign = if (instrument.changePercent >= 0) 1.0 else -1.0
        var price = targetEnd * (1.0 - driftSign * vol * 3.5)
        val raw = mutableListOf<CandlePoint>()

        for (i in 0 until count) {
            val phase = (seed % 97) * 0.13 + i * 0.62
            val wave = sin(phase) * 0.65 + cos(phase * 1.9 + seed % 23) * 0.35
            val step = wave * vol * price + (driftSign * vol * price * 0.12)
            val open = price
            val close = max(1.0, open + step)
            val wickScale = (0.35 + abs(sin(phase * 2.1)) * 0.85) * vol * price
            val high = max(open, close) + wickScale
            val low = max(0.5, min(open, close) - wickScale * 0.9)
            val volumeFactor = 0.6 + abs(cos(phase * 1.4)) * 1.1
            val volume = ((instrument.referenceVolume / count.coerceAtLeast(1)) * volumeFactor).toLong().coerceAtLeast(1000L)
            raw.add(
                CandlePoint(
                    index = i,
                    label = when (timeframe) {
                        ChartTimeframe.ONE_DAY -> "${9 + (i * 6 / count)}:${String.format("%02d", (i * 15) % 60)}"
                        ChartTimeframe.ONE_WEEK -> "D${(i % 5) + 1} H${(i / 5) + 1}"
                        ChartTimeframe.ONE_MONTH -> "D${i + 1}"
                        ChartTimeframe.THREE_MONTHS -> "W${(i / 3) + 1}"
                        ChartTimeframe.ONE_YEAR -> "M${(i / 4) + 1}"
                    },
                    open = open,
                    high = high,
                    low = low,
                    close = close,
                    volume = volume
                )
            )
            price = close
        }

        // Anchor the last candle smoothly to the instrument's current reference price
        val last = raw.last()
        val scale = if (last.close > 0.0) targetEnd / last.close else 1.0
        return raw.map { c ->
            c.copy(
                open = c.open * scale,
                high = max(c.high, max(c.open, c.close)) * scale,
                low = min(c.low, min(c.open, c.close)) * scale,
                close = c.close * scale
            )
        }
    }
}
