package com.creditcardmanager.app.ui.screens.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val cardInfos by viewModel.cardBalanceInfos.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val context = LocalContext.current
    val activeCards = cardInfos.filter { !it.card.isArchived && it.card.remindersEnabled }
    val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.US)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Payment Reminders",
                onBackClick = onNavigateUp,
                actions = {
                    IconButton(onClick = { onNavigate(Screen.ReminderSettings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Scheduled Due Dates & Reminders (${activeCards.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (activeCards.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No active cards with reminders enabled. Enable reminders in card details to see upcoming alerts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(activeCards) { info ->
                    val card = info.card
                    val cycle = info.billingCycleInfo

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(Screen.CardDetails.createRoute(card.id)) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Emerald500)
                                    Spacer(modifier = Modifier.padding(start = 8.dp))
                                    Text(
                                        text = card.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (cycle.isOverdue) "OVERDUE" else if (cycle.isDueApproaching) "DUE SOON" else "SCHEDULED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cycle.isOverdue) Rose500 else if (cycle.isDueApproaching) Amber500 else Emerald500
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (cycle.isOverdue) {
                                val overdueDate = cycle.overdueDueDate ?: cycle.paymentDueDate
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Past Due Date (${cycle.overdueDays} days ago)", color = Rose500, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp), maxLines = 1)
                                    Text(dateFormat.format(Date(overdueDate)), fontWeight = FontWeight.SemiBold, color = Rose500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val nextDueDaysText = when {
                                    cycle.isNextDueToday -> "Due Today"
                                    cycle.nextDueDaysLeft == 1 -> "1 day left"
                                    else -> "${cycle.nextDueDaysLeft} days left"
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Next Due Date ($nextDueDaysText)", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp), maxLines = 1)
                                    Text(dateFormat.format(Date(cycle.nextPaymentDueDate)), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            } else {
                                val hasUnpaidDue = cycle.remainingStatementPayableMinor > 0L
                                val dueDaysText = when {
                                    cycle.isNextDueToday -> "Due Today"
                                    cycle.nextDueDaysLeft == 1 -> "1 day left"
                                    else -> "${cycle.nextDueDaysLeft} days left"
                                }
                                val dueLabel = if (hasUnpaidDue) "Billed Due Date ($dueDaysText)" else "Next Due Date ($dueDaysText)"
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(dueLabel, color = if (cycle.isNextDueToday) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp), maxLines = 1)
                                    Text(dateFormat.format(Date(cycle.nextPaymentDueDate)), fontWeight = FontWeight.SemiBold, color = if (cycle.isNextDueToday) Amber500 else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Remaining Payable", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp), maxLines = 1)
                                Text(
                                    CurrencyFormatter.format(cycle.remainingStatementPayableMinor, currency.symbol, card.currencyCode),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Notification triggers at 9:00 AM on: 7 days before, 3 days before, 1 day before, and on due date.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Diagnostic Notification Delivery Check (at bottom)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Verify Notification Delivery", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Dispatches a local Android reminder notification to verify device delivery.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = {
                            viewModel.sendTestDueDateNotification(context)
                        }) {
                            Text("Test")
                        }
                    }
                }
            }
        }
    }
}
