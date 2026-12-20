package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.R
import com.example.core.Formatters
import com.example.core.ValidationResult
import com.example.core.Validators
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FirebaseStatusCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.StatusChip
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.NumericMonoFont
import com.example.ui.theme.SudarshanTheme
import com.example.viewmodel.AppUiState

@Composable
fun UserProfileScreen(
    state: AppUiState,
    onEditProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val ext = SudarshanTheme.extended
    val user = state.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Profile",
            subtitle = "Account & workspace preferences"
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
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ext.goldBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ProfileAvatar(
                                photoUri = user?.profilePhotoUri.orEmpty(),
                                sizeDp = 72
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = user?.fullName ?: "Trader",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = user?.email ?: "—",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = user?.phone ?: "—",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textTertiary
                                )
                                StatusChip(
                                    label = "UID: ${user?.uid ?: "local"}",
                                    color = ext.goldBright,
                                    containerColor = ext.goldSubtle
                                )
                            }
                        }
                        GoldOutlinedButton(
                            text = "Edit Profile & Photo",
                            onClick = onEditProfile,
                            icon = Icons.Default.Edit,
                            testTag = "profile_edit_button"
                        )
                    }
                }
            }

            item {
                FirebaseStatusCard(
                    isConfigured = state.firebaseConfig.isConfigured,
                    title = state.firebaseConfig.statusTitle,
                    detail = state.firebaseConfig.statusDetail
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileMenuItem(
                        icon = Icons.Default.Notifications,
                        title = "Notifications",
                        subtitle = "${state.unreadNotificationCount} unread alerts",
                        tag = "menu_notifications",
                        onClick = onOpenNotifications
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Bookmark,
                        title = "Watchlist",
                        subtitle = "${state.watchlistInstruments.size} tracked symbols",
                        tag = "menu_watchlist",
                        onClick = onOpenWatchlist
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.History,
                        title = "Trading History",
                        subtitle = "${state.orders.size} simulated order(s)",
                        tag = "menu_history",
                        onClick = onOpenHistory
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.HelpOutline,
                        title = "Help & Support",
                        subtitle = "Founder Abhishek · WhatsApp Support",
                        tag = "menu_support",
                        onClick = onOpenSupport
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Settings,
                        title = "Settings & Firebase Setup",
                        subtitle = "Charts, simulation replay, security & config",
                        tag = "menu_settings",
                        onClick = onOpenSettings
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRequestLogout)
                        .testTag("profile_logout_button"),
                    color = ext.lossContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.loss.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Log out",
                            tint = ext.loss,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Log Out Securely",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.loss
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val user = state.currentUser
    var fullName by rememberSaveable(user?.uid) { mutableStateOf(user?.fullName.orEmpty()) }
    var phone by rememberSaveable(user?.uid) { mutableStateOf(user?.phone.orEmpty()) }
    var photoUri by rememberSaveable(user?.uid) { mutableStateOf(user?.profilePhotoUri.orEmpty()) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Edit Profile",
            subtitle = "Updates saved to your isolated account",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileAvatar(photoUri = photoUri, sizeDp = 96)
                GoldOutlinedButton(
                    text = "Choose Profile Photo",
                    icon = Icons.Default.PhotoLibrary,
                    modifier = Modifier.fillMaxWidth(0.75f),
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    testTag = "edit_profile_pick_photo"
                )
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; localError = null },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
            )

            OutlinedTextField(
                value = user?.email.orEmpty(),
                onValueChange = {},
                enabled = false,
                label = { Text("Email Address (Read-only)") },
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; localError = null },
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone_input")
            )

            if (!localError.isNullOrBlank()) {
                Text(localError.orEmpty(), color = SudarshanTheme.extended.loss, style = MaterialTheme.typography.bodySmall)
            }

            GoldPrimaryButton(
                text = "Save Profile Changes",
                isLoading = state.isBusy,
                onClick = {
                    val n = Validators.validateName(fullName)
                    val p = Validators.validatePhone(phone)
                    when {
                        n is ValidationResult.Invalid -> localError = n.message
                        p is ValidationResult.Invalid -> localError = p.message
                        else -> onSave(fullName, phone, photoUri)
                    }
                },
                testTag = "edit_profile_save_button"
            )
        }
    }
}

@Composable
fun NotificationsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkRead: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val ext = SudarshanTheme.extended

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudarshanTopBar(
            title = "Notifications",
            subtitle = "${state.unreadNotificationCount} unread",
            onBack = onBack,
            trailing = {
                Row {
                    IconButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notifications_mark_all_read")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Mark all read", tint = ext.goldBright)
                    }
                    IconButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("notifications_clear_all")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear notifications", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.notifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Notifications,
                        title = "All Caught Up",
                        message = "Paper order fills and important account notices will appear here."
                    )
                }
            } else {
                items(state.notifications, key = { it.notificationId }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!item.isRead) onMarkRead(item.notificationId) },
                        color = if (item.isRead) MaterialTheme.colorScheme.surfaceContainer else ext.goldSubtle.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (item.isRead) ext.borderSubtle else ext.goldBorder.copy(alpha = 0.8f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (item.isRead) MaterialTheme.colorScheme.onSurface else ext.goldBright,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusChip(
                                    label = item.category,
                                    color = if (item.isRead) MaterialTheme.colorScheme.onSurfaceVariant else ext.goldBright,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            }
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Formatters.timestamp(item.createdAtMillis),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFont),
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
fun ProfileAvatar(photoUri: String, sizeDp: Int) {
    val ext = SudarshanTheme.extended
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(1.5.dp, ext.goldPrimary, CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (photoUri.isNotBlank()) {
            AsyncImage(
                model = photoUri.toUri(),
                contentDescription = "Profile avatar",
                contentScale = ContentScale.Crop,
                error = painterResource(id = R.drawable.img_profile_emblem),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_profile_emblem),
                contentDescription = "Default profile emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    val ext = SudarshanTheme.extended
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ext.goldSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ext.goldBright, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}
