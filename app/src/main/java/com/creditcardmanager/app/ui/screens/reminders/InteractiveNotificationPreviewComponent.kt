package com.creditcardmanager.app.ui.screens.reminders

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo600
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Data representation for simulated notifications in the testing laboratory.
 */
data class SimulatedAlert(
    val testType: String,
    val chipLabel: String,
    val icon: ImageVector,
    val iconColor: Color,
    val previewTitle: String,
    val previewBody: String,
    val channelName: String,
    val actions: List<String>
)

val simulatedAlertsList = listOf(
    SimulatedAlert(
        testType = "UPCOMING",
        chipLabel = "Upcoming Due (3d)",
        icon = Icons.Default.Alarm,
        iconColor = ElectricBlue,
        previewTitle = "HDFC Regalia Gold · Bill Due in 3 Days",
        previewBody = "Total bill of ₹14,250.00 is due on 28 Oct. Pay now to maintain your interest-free period.",
        channelName = "Payment Reminders",
        actions = listOf("Pay Bill", "Remind Later")
    ),
    SimulatedAlert(
        testType = "TODAY",
        chipLabel = "Due Today",
        icon = Icons.Default.CalendarToday,
        iconColor = Amber500,
        previewTitle = "🚨 Final Payment Due Today: ₹14,250.00",
        previewBody = "Payment deadline is 11:59 PM tonight. Settle your HDFC Card to avoid late fees & CIBIL score drops.",
        channelName = "Payment Reminders",
        actions = listOf("Pay Now", "Dismiss")
    ),
    SimulatedAlert(
        testType = "OVERDUE",
        chipLabel = "Overdue Warning",
        icon = Icons.Default.Warning,
        iconColor = Rose500,
        previewTitle = "⚠️ Critical Alert: Bill Overdue by 2 Days",
        previewBody = "Axis Magnus bill was due 2 days ago. Settle ₹24,800.00 immediately to avoid late charges.",
        channelName = "Critical Alerts",
        actions = listOf("Settle Immediately", "View Charges")
    ),
    SimulatedAlert(
        testType = "TRANSACTION",
        chipLabel = "Card Spend",
        icon = Icons.Default.CreditCard,
        iconColor = ElectricBlue,
        previewTitle = "Spent ₹4,250.00 at Amazon India",
        previewBody = "HDFC Bank Card ending 4321 · Avl Limit: ₹4,85,750.00 · Tap to categorize.",
        channelName = "Transactions & Spends",
        actions = listOf("Save Tx", "Dismiss")
    ),
    SimulatedAlert(
        testType = "PAYMENT",
        chipLabel = "Payment Received",
        icon = Icons.Default.CheckCircle,
        iconColor = Emerald500,
        previewTitle = "Payment Recorded: ₹14,250.00",
        previewBody = "Your payment to HDFC Regalia was successfully settled. Credit limit updated.",
        channelName = "Payment Reminders",
        actions = listOf("View Statement", "Dismiss")
    ),
    SimulatedAlert(
        testType = "STATEMENT",
        chipLabel = "Statement Ready",
        icon = Icons.AutoMirrored.Filled.ReceiptLong,
        iconColor = Purple500,
        previewTitle = "Monthly Statement Ready: ₹18,450.00",
        previewBody = "New statement compiled for SBI Cashback. Min due: ₹1,845.00 · Due date: 15 Nov.",
        channelName = "Statements & Billing",
        actions = listOf("View Breakdown", "Pay Now")
    ),
    SimulatedAlert(
        testType = "DUPLICATE",
        chipLabel = "Duplicate Warning",
        icon = Icons.Default.Security,
        iconColor = Amber500,
        previewTitle = "🛡️ Potential Duplicate Charge Detected",
        previewBody = "An identical charge of ₹1,999.00 at Uber India was detected within 4 minutes.",
        channelName = "Security & Fraud",
        actions = listOf("Review Charge", "Mark as Safe")
    ),
    SimulatedAlert(
        testType = "EMI",
        chipLabel = "EMI Due",
        icon = Icons.Default.AccountBalance,
        iconColor = Indigo600,
        previewTitle = "EMI Auto-Debit Tomorrow: ₹3,200.00",
        previewBody = "Installment #4 of 12 for Apple iPhone 15 will be auto-debited from your card.",
        channelName = "EMI & Loans",
        actions = listOf("Manage EMI", "Dismiss")
    ),
    SimulatedAlert(
        testType = "SYNC",
        chipLabel = "Cloud Sync",
        icon = Icons.Default.Sync,
        iconColor = ElectricBlue,
        previewTitle = "Background Sync Completed",
        previewBody = "Processed 12 new transactions and statements automatically from financial inbox.",
        channelName = "Background Sync",
        actions = listOf("Open Inbox", "Done")
    ),
    SimulatedAlert(
        testType = "BACKUP",
        chipLabel = "Backup Notice",
        icon = Icons.Default.CloudDone,
        iconColor = Emerald500,
        previewTitle = "Encrypted Cloud Backup Created",
        previewBody = "All card records, statements and expenses safely encrypted with AES-256.",
        channelName = "Cloud Backup",
        actions = listOf("Manage Backups", "Ok")
    )
)

/**
 * Modern, Interactive Notification Simulator & Live Push Studio.
 * Features an authentic floating Heads-Up Notification mockup with dynamic action pills
 * and a 1-tap real dispatch button to system notification shade.
 */
@Composable
fun InteractiveNotificationPreviewCard(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
    initialTab: Int = 0
) {
    val context = LocalContext.current
    var selectedIndex by remember { mutableIntStateOf(initialTab.coerceIn(0, simulatedAlertsList.lastIndex)) }
    val currentAlert = simulatedAlertsList[selectedIndex]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sleek Filter Chips Carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            simulatedAlertsList.forEachIndexed { index, alert ->
                val isSelected = index == selectedIndex
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) alert.iconColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) alert.iconColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { selectedIndex = index }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = alert.icon,
                            contentDescription = null,
                            tint = if (isSelected) alert.iconColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = alert.chipLabel,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) alert.iconColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 2. High-Tech Floating Heads-Up Notification Simulator
        AnimatedContent(
            targetState = currentAlert,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "NotificationSimulatorTransition"
        ) { alert ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, alert.iconColor.copy(alpha = 0.35f)),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // System Notification Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = alert.iconColor.copy(alpha = 0.2f),
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = alert.icon,
                                        contentDescription = null,
                                        tint = alert.iconColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Kapture",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "•",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                            Text(
                                text = alert.channelName,
                                fontSize = 11.sp,
                                color = alert.iconColor.copy(alpha = 0.9f)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Just now",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.45f)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Notification Body Content
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = alert.previewTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = alert.previewBody,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    // Interactive Action Pills (Matching Android 14/15 Notifications)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        alert.actions.forEach { actionName ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        Toast.makeText(context, "Action previewed: $actionName", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Text(
                                    text = actionName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Glowing Gradient Action Button to Trigger to Real Device Status Bar
        Button(
            onClick = {
                viewModel.sendTestBillNotification(context, currentAlert.testType)
                Toast.makeText(context, "🚀 Dispatched '${currentAlert.chipLabel}' to notification shade!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                currentAlert.iconColor,
                                ElectricBlue
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Dispatch Live Alert to Device",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * Full Dialog version of the Interactive Notification Testing studio.
 */
@Composable
fun InteractiveNotificationTestingDialog(
    viewModel: AppViewModel,
    onDismissRequest: () -> Unit,
    initialTab: Int = 0
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(20.dp),
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }
                InteractiveNotificationPreviewCard(
                    viewModel = viewModel,
                    initialTab = initialTab
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}
