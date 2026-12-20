package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.Formatters
import com.example.data.MarketIndexSummary
import com.example.data.MarketInstrument
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme

@Composable
fun IndexSummaryCard(
    summary: MarketIndexSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SudarshanTheme.extended
    val isPositive = summary.changePercent >= 0.0
    val signalColor = if (isPositive) ext.profit else ext.loss
    val signalBg = if (isPositive) ext.profitContainer else ext.lossContainer

    Surface(
        modifier = modifier
            .width(168.dp)
            .clickable(onClick = onClick)
            .testTag("index_card_${summary.exchange.id}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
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
                Text(
                    text = summary.exchange.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.goldBright,
                    maxLines = 1
                )
                Text(
                    text = summary.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary
                )
            }
            Text(
                text = Formatters.indexPoints(summary.referencePoints),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = NumericMonoFont,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            MiniSparkline(
                values = summary.sparkline,
                lineColor = signalColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(
                    label = Formatters.percent(summary.changePercent),
                    color = signalColor,
                    containerColor = signalBg
                )
                Text(
                    text = "${summary.constituentCount} syms",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary
                )
            }
        }
    }
}

@Composable
fun InstrumentRow(
    instrument: MarketInstrument,
    isWatched: Boolean,
    onClick: () -> Unit,
    onToggleWatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SudarshanTheme.extended
    val isPositive = instrument.changePercent >= 0.0
    val signalColor = if (isPositive) ext.profit else ext.loss
    val signalBg = if (isPositive) ext.profitContainer else ext.lossContainer

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("instrument_row_${instrument.symbol}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.goldSubtle),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = instrument.symbol.take(3),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NumericMonoFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ext.goldBright
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = instrument.symbol,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericMonoFont),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = instrument.exchange.shortName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textTertiary
                    )
                }
                Text(
                    text = instrument.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = Formatters.currency(instrument.referencePrice),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFont,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusChip(
                    label = Formatters.percent(instrument.changePercent),
                    color = signalColor,
                    containerColor = signalBg
                )
            }
            IconButton(
                onClick = onToggleWatch,
                modifier = Modifier.testTag("watch_toggle_${instrument.symbol}")
            ) {
                Icon(
                    imageVector = if (isWatched) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isWatched) "Remove from watchlist" else "Add to watchlist",
                    tint = if (isWatched) ext.goldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ConfirmationModal(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SudarshanTheme.extended
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("dialog_confirm_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) ext.loss else ext.goldPrimary,
                    contentColor = if (isDestructive) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_dismiss_button")
            ) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
