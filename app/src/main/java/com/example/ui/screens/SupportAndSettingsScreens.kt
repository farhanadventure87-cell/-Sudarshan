package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.core.AppConstants
import com.example.ui.components.ConfirmationModal
import com.example.ui.components.FirebaseStatusCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SimulationNoticeBanner
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun HelpSupportScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val ext = SudarshanTheme.extended

    val faqs = listOf(
        "Is real money used in this app?" to
            "No. Trade With Sudarshan runs strictly as an educational Paper Trading simulation. Real-money orders, deposits, and withdrawals are disabled.",
        "Are market prices live exchange feeds?" to
            "No. Reference prices and OHLC candles are deterministic simulations until a licensed market-data provider is integrated.",
        "Is Firebase cloud sync active?" to
            "Not yet. Because no genuine google-services.json was supplied, your account and paper-trading records remain isolated locally on this device.",
        "How do I contact Founder Abhishek?" to
            "Tap Message on WhatsApp below or copy ${AppConstants.SUPPORT_WHATSAPP_NUMBER} to reach direct support."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Help & Support",
            subtitle = "Direct assistance from Founder ${AppConstants.FOUNDER_NAME}",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ext.goldBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = AppConstants.BRAND_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.goldBright
                        )
                        Text(
                            text = "Founder: ${AppConstants.FOUNDER_NAME}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Support WhatsApp: ${AppConstants.SUPPORT_WHATSAPP_NUMBER}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NumericMonoFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoldPrimaryButton(
                            text = "Message on WhatsApp",
                            icon = Icons.Default.Chat,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, AppConstants.SUPPORT_WHATSAPP_URL.toUri())
                                try {
                                    context.startActivity(intent)
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage("No WhatsApp or browser app found to open support link.")
                                }
                            },
                            testTag = "support_whatsapp_button"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldOutlinedButton(
                                text = "Copy Number",
                                icon = Icons.Default.ContentCopy,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    clipboard.setText(AnnotatedString(AppConstants.SUPPORT_WHATSAPP_NUMBER))
                                    onShowMessage("Copied ${AppConstants.SUPPORT_WHATSAPP_NUMBER}")
                                },
                                testTag = "support_copy_button"
                            )
                            GoldOutlinedButton(
                                text = "Send SMS",
                                icon = Icons.Default.Sms,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val smsIntent = Intent(Intent.ACTION_SENDTO, "smsto:${AppConstants.SUPPORT_WHATSAPP_DIGITS}".toUri())
                                    try {
                                        context.startActivity(smsIntent)
                                    } catch (_: ActivityNotFoundException) {
                                        onShowMessage("No SMS app available on this device.")
                                    }
                                },
                                testTag = "support_sms_button"
                            )
                        }
                    }
                }
            }

            item { SimulationNoticeBanner() }

            item {
                Text(
                    text = "Frequently Asked Questions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(faqs.size) { index ->
                val (question, answer) = faqs[index]
                FaqItem(question = question, answer = answer)
            }
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    val ext = SudarshanTheme.extended
    var expanded by rememberSaveable(question) { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = ext.goldBright
                )
            }
            if (expanded) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onToggleCandleChart: (Boolean) -> Unit,
    onToggleMovingAverage: (Boolean) -> Unit,
    onToggleAlerts: (Boolean) -> Unit,
    onToggleSimulatedReplay: (Boolean) -> Unit,
    onResetPortfolio: () -> Unit,
    onRequestLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val ext = SudarshanTheme.extended
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Settings",
            subtitle = "Workspace, simulation & Firebase checklist",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Chart & Paper Trading",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.goldBright
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        SettingSwitchRow(
                            title = "Candlestick Chart Default",
                            subtitle = "Show OHLC candlesticks instead of area curve",
                            checked = state.preferences.useCandleChart,
                            onCheckedChange = onToggleCandleChart,
                            tag = "setting_candle_toggle"
                        )
                        HorizontalDivider(color = ext.borderSubtle)
                        SettingSwitchRow(
                            title = "5-Period Moving Average",
                            subtitle = "Display gold MA5 trend overlay on charts",
                            checked = state.preferences.showMovingAverage,
                            onCheckedChange = onToggleMovingAverage,
                            tag = "setting_ma_toggle"
                        )
                        HorizontalDivider(color = ext.borderSubtle)
                        SettingSwitchRow(
                            title = "Order Fill Notifications",
                            subtitle = "Log in-app alerts when paper orders fill",
                            checked = state.preferences.alertsEnabled,
                            onCheckedChange = onToggleAlerts,
                            tag = "setting_alerts_toggle"
                        )
                        HorizontalDivider(color = ext.borderSubtle)
                        SettingSwitchRow(
                            title = "Simulated Price Replay",
                            subtitle = "Gently oscillate reference quotes for practice (not live data)",
                            checked = state.preferences.simulatedReplayEnabled,
                            onCheckedChange = onToggleSimulatedReplay,
                            tag = "setting_replay_toggle"
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Backend & Regulatory Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.goldBright
                )
            }

            item {
                FirebaseStatusCard(
                    isConfigured = state.firebaseConfig.isConfigured,
                    title = state.firebaseConfig.statusTitle,
                    detail = state.firebaseConfig.statusDetail
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Manual Firebase Setup Checklist",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ChecklistRow("Package ID: ${AppConstants.APPLICATION_ID}")
                        ChecklistRow("1. Create Firebase project & register Android app with package ID above")
                        ChecklistRow("2. Place genuine google-services.json inside app/")
                        ChecklistRow("3. Enable Google Sign-In / Email Auth & Cloud Firestore")
                        ChecklistRow("4. Uncomment Firebase dependencies in app/build.gradle.kts")
                        ChecklistRow("5. Deploy firestore.rules from project root")
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ext.warningContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Locked", tint = ext.warning, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Real-Money Trading: DISABLED pending licensed brokerage integration and regulatory permissions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.warning
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Account Actions",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.goldBright
                )
            }

            item {
                GoldOutlinedButton(
                    text = "Reset Paper Portfolio to $100,000",
                    icon = Icons.Default.RestartAlt,
                    onClick = { showResetDialog = true },
                    testTag = "setting_reset_portfolio"
                )
            }

            item {
                GoldOutlinedButton(
                    text = "Log Out",
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    onClick = onRequestLogout,
                    testTag = "setting_logout_button"
                )
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDeleteDialog = true }
                        .testTag("setting_delete_account"),
                    color = ext.lossContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.loss.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = "Delete account", tint = ext.loss, modifier = Modifier.size(18.dp))
                        Text(
                            text = "  Delete Local Account & Data",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.loss
                        )
                    }
                }
            }

            item {
                Text(
                    text = "${AppConstants.BRAND_NAME_TITLE} v${AppConstants.APP_VERSION} · ${AppConstants.APPLICATION_ID}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFont),
                    color = ext.textTertiary
                )
            }
        }
    }

    if (showResetDialog) {
        ConfirmationModal(
            title = "Reset Paper Portfolio?",
            message = "This clears all simulated holdings and order history, restoring virtual cash to $100,000.00.",
            confirmLabel = "Reset",
            isDestructive = true,
            onConfirm = {
                showResetDialog = false
                onResetPortfolio()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showDeleteDialog) {
        ConfirmationModal(
            title = "Delete Local Account?",
            message = "This permanently removes your local profile, watchlist, paper positions, and order history from this device.",
            confirmLabel = "Delete Account",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val ext = SudarshanTheme.extended
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = ext.goldPrimary
            )
        )
    }
}

@Composable
private fun ChecklistRow(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = NumericMonoFont),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
