package com.creditcardmanager.app.ui.screens.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsCenterScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadNotificationCount.collectAsState()
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }
    var showOnlyUnread by remember { mutableStateOf(false) }
    var showOnlyActionRequired by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Filter Notifications
    val filteredNotifications = remember(notifications, selectedCategory, showOnlyUnread, showOnlyActionRequired) {
        notifications.filter { notif ->
            if (showOnlyUnread && notif.isRead) return@filter false
            if (showOnlyActionRequired && !notif.isActionRequired) return@filter false
            if (selectedCategory != null && selectedCategory != NotificationCategory.ALL) {
                if (notif.category != selectedCategory) return@filter false
            }
            true
        }
    }

    val actionRequiredCount = remember(notifications) {
        notifications.count { !it.isRead && it.isActionRequired }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            icon = {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Rose500)
            },
            title = {
                Text("Clear All Notifications?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("This will remove all notifications from your Notifications Center. Actionable financial records like pending statements or payments will remain unaffected in their respective sections.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllNotifications()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) {
                    Text("Clear All", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Notifications",
                onBackClick = onNavigateUp,
                actions = {
                    if (unreadCount > 0) {
                        IconButton(
                            onClick = { viewModel.markAllNotificationsAsRead() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "Mark All Read",
                                tint = ElectricBlue
                            )
                        }
                    }
                    if (notifications.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirmDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear All",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // All Chip
                FilterChip(
                    selected = selectedCategory == null && !showOnlyUnread && !showOnlyActionRequired,
                    onClick = {
                        selectedCategory = null
                        showOnlyUnread = false
                        showOnlyActionRequired = false
                    },
                    label = {
                        Text("All (${notifications.size})", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = Color.White
                    )
                )

                // Unread Chip
                FilterChip(
                    selected = showOnlyUnread,
                    onClick = {
                        showOnlyUnread = !showOnlyUnread
                        showOnlyActionRequired = false
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Unread", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            if (unreadCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (showOnlyUnread) Color.White else ElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = unreadCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (showOnlyUnread) ElectricBlue else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = Color.White
                    )
                )

                // Action Required Chip
                FilterChip(
                    selected = showOnlyActionRequired,
                    onClick = {
                        showOnlyActionRequired = !showOnlyActionRequired
                        showOnlyUnread = false
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Action Required", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            if (actionRequiredCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (showOnlyActionRequired) Color.White else Rose500,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = actionRequiredCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (showOnlyActionRequired) Rose500 else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Rose500,
                        selectedLabelColor = Color.White
                    )
                )

                // Category Chips
                val categoryFilters = listOf(
                    NotificationCategory.PAYMENTS,
                    NotificationCategory.STATEMENTS,
                    NotificationCategory.TRANSACTIONS,
                    NotificationCategory.EMIS,
                    NotificationCategory.CARD_RECOMMENDATIONS,
                    NotificationCategory.CREDIT_UTILIZATION,
                    NotificationCategory.ASSETS_LIABILITIES,
                    NotificationCategory.SYSTEM_SYNC
                )

                for (cat in categoryFilters) {
                    val count = notifications.count { it.category == cat }
                    if (count > 0) {
                        FilterChip(
                            selected = selectedCategory == cat && !showOnlyUnread && !showOnlyActionRequired,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                                showOnlyUnread = false
                                showOnlyActionRequired = false
                            },
                            label = {
                                Text("${cat.displayName} ($count)", fontSize = 12.sp)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Action Required Banner (if any)
            if (actionRequiredCount > 0 && !showOnlyActionRequired) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Rose500.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Rose500.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { showOnlyActionRequired = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Rose500,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (actionRequiredCount == 1) "1 item requires your attention" else "$actionRequiredCount items require your attention",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Rose500
                            )
                            Text(
                                text = "Overdue payments, pending inbox items, or critical alerts.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Rose500,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Notification List
            if (filteredNotifications.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.NotificationsNone,
                    title = "You're All Caught Up",
                    description = if (showOnlyUnread) "No unread notifications."
                    else if (showOnlyActionRequired) "No actions currently required."
                    else "No notifications matching your filter.",
                    actionButtonText = if (selectedCategory != null || showOnlyUnread || showOnlyActionRequired) "Show All Notifications" else null,
                    onActionClick = {
                        selectedCategory = null
                        showOnlyUnread = false
                        showOnlyActionRequired = false
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { item ->
                        NotificationItemCard(
                            notification = item,
                            onCardClick = {
                                viewModel.markNotificationAsRead(item.id)
                                if (!item.actionTargetRoute.isNullOrBlank()) {
                                    onNavigate(item.actionTargetRoute)
                                }
                            },
                            onActionClick = {
                                viewModel.markNotificationAsRead(item.id)
                                if (!item.actionTargetRoute.isNullOrBlank()) {
                                    onNavigate(item.actionTargetRoute)
                                }
                            },
                            onDismissClick = {
                                viewModel.dismissNotification(item.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItemCard(
    notification: AppNotification,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    val severityColor = when (notification.severity) {
        NotificationSeverity.CRITICAL -> Rose500
        NotificationSeverity.WARNING -> Amber500
        NotificationSeverity.SUCCESS -> Emerald500
        NotificationSeverity.INFO -> ElectricBlue
    }

    val categoryIcon: ImageVector = when (notification.category) {
        NotificationCategory.PAYMENTS -> Icons.Default.Payments
        NotificationCategory.STATEMENTS -> Icons.Default.Receipt
        NotificationCategory.TRANSACTIONS -> Icons.AutoMirrored.Filled.ReceiptLong
        NotificationCategory.EMIS -> Icons.Default.CreditCard
        NotificationCategory.CARD_RECOMMENDATIONS -> Icons.Default.AutoAwesome
        NotificationCategory.CREDIT_UTILIZATION -> Icons.Default.AccountBalance
        NotificationCategory.CARD_MANAGEMENT -> Icons.Default.CreditCard
        NotificationCategory.ASSETS_LIABILITIES -> Icons.Default.CalendarToday
        NotificationCategory.SYSTEM_SYNC -> Icons.Default.Sync
        else -> Icons.Default.Notifications
    }

    val relativeTime = remember(notification.timestamp) {
        val now = System.currentTimeMillis()
        val diff = now - notification.timestamp
        when {
            diff < 60 * 1000L -> "Just now"
            diff < 60 * 60 * 1000L -> "${diff / (60 * 1000L)}m ago"
            diff < 24 * 60 * 60 * 1000L -> "${diff / (60 * 60 * 1000L)}h ago"
            diff < 7 * 24 * 60 * 60 * 1000L -> "${diff / (24 * 60 * 60 * 1000L)}d ago"
            else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(notification.timestamp))
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.isRead) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            }
        ),
        border = BorderStroke(
            1.dp,
            if (!notification.isRead) {
                severityColor.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Logo / Icon, Bank & Suffix, Time, Unread Dot & Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bank Logo or Category Icon
                if (!notification.cardBankName.isNullOrBlank()) {
                    OfficialBankLogo(
                        bankName = notification.cardBankName,
                        modifier = Modifier.size(28.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = severityColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!notification.cardNickname.isNullOrBlank()) {
                            Text(
                                text = notification.cardNickname,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!notification.cardLastFour.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "•••• ${notification.cardLastFour}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = notification.category.displayName.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = severityColor
                            )
                        }
                    }
                    Text(
                        text = relativeTime,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Unread dot indicator
                if (!notification.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(severityColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                // Dismiss button
                IconButton(
                    onClick = onDismissClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Notification Title
            Text(
                text = notification.title,
                fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Notification Message Body
            Text(
                text = notification.message,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val hasBadges = (notification.amountMinor != null && notification.amountMinor > 0L) ||
                    notification.deadlineTimestamp != null ||
                    notification.isActionRequired
            val hasAction = !notification.actionLabel.isNullOrBlank() && !notification.actionTargetRoute.isNullOrBlank()

            if (hasBadges || hasAction) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        if (notification.amountMinor != null && notification.amountMinor > 0L) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = CurrencyFormatter.format(notification.amountMinor, notification.currencyCode),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (notification.deadlineTimestamp != null) {
                            val deadlineStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(notification.deadlineTimestamp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = severityColor.copy(alpha = 0.12f),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = severityColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Due $deadlineStr",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = severityColor
                                    )
                                }
                            }
                        }

                        if (notification.isActionRequired) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose500.copy(alpha = 0.15f),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ACTION REQUIRED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Rose500,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (hasAction) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onActionClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = severityColor
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(
                                text = notification.actionLabel!!,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
