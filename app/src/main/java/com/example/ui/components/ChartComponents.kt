package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.data.CandlePoint
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun InteractiveMarketChart(
    candles: List<CandlePoint>,
    useCandles: Boolean,
    showMovingAverage: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = SudarshanTheme.extended
    val surfaceBorder = ext.borderSubtle
    val goldColor = ext.goldPrimary
    val profitColor = ext.profit
    val lossColor = ext.loss
    val textTertiary = ext.textTertiary

    var selectedIndex by remember(candles) { mutableStateOf<Int?>(null) }
    val activeCandle = selectedIndex?.let { idx -> candles.getOrNull(idx) } ?: candles.lastOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (activeCandle != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedIndex != null) "Bar ${activeCandle.label}" else "Latest Simulated Bar",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.goldBright
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OhlcTag("O", activeCandle.open, MaterialTheme.colorScheme.onSurfaceVariant)
                    OhlcTag("H", activeCandle.high, profitColor)
                    OhlcTag("L", activeCandle.low, lossColor)
                    OhlcTag("C", activeCandle.close, MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        if (candles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No reference chart data available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(candles) {
                            detectTapGestures { offset ->
                                val idx = ((offset.x / size.width.coerceAtLeast(1)) * (candles.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, candles.lastIndex)
                                selectedIndex = idx
                            }
                        }
                        .pointerInput(candles) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, _ ->
                                    val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (candles.size - 1))
                                        .roundToInt()
                                        .coerceIn(0, candles.lastIndex)
                                    selectedIndex = idx
                                },
                                onDragEnd = { selectedIndex = null },
                                onDragCancel = { selectedIndex = null }
                            )
                        }
                ) {
                    val priceHeight = size.height * 0.78f
                    val volumeTop = size.height * 0.84f
                    val volumeHeight = size.height - volumeTop

                    val maxPrice = candles.maxOf { it.high }
                    val minPrice = candles.minOf { it.low }
                    val priceSpan = (maxPrice - minPrice).coerceAtLeast(0.01)
                    val maxVol = candles.maxOf { it.volume }.coerceAtLeast(1L)

                    fun yForPrice(p: Double): Float {
                        val normalized = ((p - minPrice) / priceSpan).toFloat()
                        return (priceHeight - normalized * (priceHeight - 12f)) - 6f
                    }

                    // Horizontal dashed gridlines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    for (g in 0..4) {
                        val gy = (priceHeight / 4f) * g
                        drawLine(
                            color = surfaceBorder.copy(alpha = 0.65f),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1f,
                            pathEffect = dashEffect
                        )
                    }

                    val stepX = size.width / candles.size.coerceAtLeast(1)

                    // Volume histogram
                    candles.forEachIndexed { idx, c ->
                        val vh = (c.volume.toFloat() / maxVol.toFloat()) * volumeHeight
                        val x = idx * stepX + stepX * 0.18f
                        val isBull = c.close >= c.open
                        drawRoundRect(
                            color = (if (isBull) profitColor else lossColor).copy(alpha = 0.30f),
                            topLeft = Offset(x, size.height - vh),
                            size = Size(max(stepX * 0.64f, 2f), vh),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }

                    if (useCandles) {
                        // Candlestick mode
                        candles.forEachIndexed { idx, c ->
                            val centerX = idx * stepX + stepX / 2f
                            val isBull = c.close >= c.open
                            val color = if (isBull) profitColor else lossColor
                            val highY = yForPrice(c.high)
                            val lowY = yForPrice(c.low)
                            val openY = yForPrice(c.open)
                            val closeY = yForPrice(c.close)

                            drawLine(
                                color = color,
                                start = Offset(centerX, highY),
                                end = Offset(centerX, lowY),
                                strokeWidth = 2f
                            )

                            val topY = min(openY, closeY)
                            val bodyH = max(abs(closeY - openY), 3f)
                            val bodyW = max(stepX * 0.56f, 4f)
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(centerX - bodyW / 2f, topY),
                                size = Size(bodyW, bodyH),
                                cornerRadius = CornerRadius(2f, 2f)
                            )
                        }
                    } else {
                        // Smooth gold area line mode
                        val linePath = Path()
                        val fillPath = Path()
                        candles.forEachIndexed { idx, c ->
                            val x = idx * stepX + stepX / 2f
                            val y = yForPrice(c.close)
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, priceHeight)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            if (idx == candles.lastIndex) {
                                fillPath.lineTo(x, priceHeight)
                                fillPath.close()
                            }
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(goldColor.copy(alpha = 0.34f), Color.Transparent),
                                startY = 0f,
                                endY = priceHeight
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = goldColor,
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )
                    }

                    // Simple 5-period moving average overlay
                    if (showMovingAverage && candles.size >= 5) {
                        val maPath = Path()
                        var started = false
                        for (i in 4 until candles.size) {
                            val avg = candles.subList(i - 4, i + 1).map { it.close }.average()
                            val x = i * stepX + stepX / 2f
                            val y = yForPrice(avg)
                            if (!started) {
                                maPath.moveTo(x, y)
                                started = true
                            } else {
                                maPath.lineTo(x, y)
                            }
                        }
                        drawPath(
                            path = maPath,
                            color = goldColor.copy(alpha = if (useCandles) 0.9f else 0.45f),
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )
                    }

                    // Crosshair indicator when scrubbing
                    selectedIndex?.let { idx ->
                        val c = candles.getOrNull(idx) ?: return@let
                        val cx = idx * stepX + stepX / 2f
                        val cy = yForPrice(c.close)
                        drawLine(
                            color = goldColor.copy(alpha = 0.85f),
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height),
                            strokeWidth = 2f,
                            pathEffect = dashEffect
                        )
                        drawLine(
                            color = goldColor.copy(alpha = 0.6f),
                            start = Offset(0f, cy),
                            end = Offset(size.width, cy),
                            strokeWidth = 1.5f,
                            pathEffect = dashEffect
                        )
                        drawCircle(color = goldColor, radius = 8f, center = Offset(cx, cy))
                        drawCircle(color = Color.Black, radius = 3.5f, center = Offset(cx, cy))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Low ${Formatters.currency(candles.minOf { it.low })}",
                    style = MaterialTheme.typography.labelSmall,
                    color = textTertiary
                )
                Text(
                    text = "Tap or drag chart to inspect OHLC",
                    style = MaterialTheme.typography.labelSmall,
                    color = textTertiary
                )
                Text(
                    text = "High ${Formatters.currency(candles.maxOf { it.high })}",
                    style = MaterialTheme.typography.labelSmall,
                    color = textTertiary
                )
            }
        }
    }
}

@Composable
private fun OhlcTag(label: String, value: Double, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SudarshanTheme.extended.textTertiary)
        Text(
            text = String.format(java.util.Locale.US, "%.2f", value),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFont),
            color = color
        )
    }
}

@Composable
fun MiniSparkline(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 1.0
        val span = (maxVal - minVal).coerceAtLeast(0.01)
        val path = Path()
        values.forEachIndexed { idx, v ->
            val x = (idx.toFloat() / (values.size - 1)) * size.width
            val y = size.height - (((v - minVal) / span).toFloat() * (size.height - 6f) + 3f)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AllocationDonutChart(
    slices: List<Pair<String, Float>>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val bgTrack = SudarshanTheme.extended.borderSubtle
    Canvas(modifier = modifier) {
        val strokeWidth = 26f
        val diameter = min(size.width, size.height) - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        val total = slices.sumOf { it.second.toDouble() }.toFloat()

        if (total <= 0f) {
            drawArc(
                color = bgTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            return@Canvas
        }

        var startAngle = -90f
        slices.forEachIndexed { idx, (_, value) ->
            val sweep = (value / total) * 360f
            drawArc(
                color = colors[idx % colors.size],
                startAngle = startAngle,
                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}
