package com.creditcardmanager.app.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.creditcardmanager.app.domain.model.NotificationCategory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.screens.reminders.InteractiveNotificationPreviewCard
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

/**
 * Unified Single-Page "Notifications & Reminders" Screen.
 * Incorporates all schedule & timing, billing alerts, transaction notifications,
 * system sync alerts, lockscreen privacy, system notification channels, and
 * interactive testing studio into a single cohesive UI matching the original
 * settings menu design aesthetic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // OS Notification permission state
    var isNotificationGranted by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isNotificationGranted = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isNotificationGranted = granted
        if (granted) {
            Toast.makeText(context, "Notifications enabled", Toast.LENGTH_SHORT).show()
        }
    }

    // Schedule & Timing States
    val isDailyReminderTimeEnabled by viewModel.isDailyReminderTimeEnabled.collectAsState()
    val isAdvanceReminderDaysEnabled by viewModel.isAdvanceReminderDaysEnabled.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState()
    val reminderMinute by viewModel.reminderMinute.collectAsState()
    val advanceDays by viewModel.reminderAdvanceDays.collectAsState()


    // 8 Non-Duplicated Notification Category States
    val isTxDetectionEnabled by viewModel.isTxDetectionEnabled.collectAsState()
    val isPaymentConfirmationEnabled by viewModel.isPaymentConfirmationEnabled.collectAsState()
    val isStatementGenEnabled by viewModel.isStatementGenEnabled.collectAsState()
    val isDueDatesEnabled by viewModel.isDueDatesEnabled.collectAsState()
    val isOverdueBillsEnabled by viewModel.isOverdueBillsEnabled.collectAsState()
    val isEmiRemindersEnabled by viewModel.isEmiRemindersEnabled.collectAsState()
    val isSyncStatusEnabled by viewModel.isSyncStatusEnabled.collectAsState()
    val isBackupAlertsEnabled by viewModel.isBackupAlertsEnabled.collectAsState()
    val isUtilizationAlertsEnabled by viewModel.isUtilizationAlertsEnabled.collectAsState()
    val isAssetsLiabilitiesEnabled by viewModel.isAssetsLiabilitiesEnabled.collectAsState()
    val isRecommendationsEnabled by viewModel.isRecommendationsEnabled.collectAsState()

    // Quiet Hours States
    val isQuietHoursEnabled by viewModel.isQuietHoursEnabled.collectAsState()
    val quietHoursStartHour by viewModel.quietHoursStartHour.collectAsState()
    val quietHoursEndHour by viewModel.quietHoursEndHour.collectAsState()
    var isTimePickerExpanded by remember { mutableStateOf(false) }
    var isQuietHoursExpanded by remember { mutableStateOf(false) }

    // Lockscreen Privacy State
    val hideAmounts by viewModel.securityManager.hideSensitiveInNotificationsFlow.collectAsState(initial = true)

    // All Notifications for delivery tracking
    val allNotifications by viewModel.notifications.collectAsState()
    val lastDeliveryRecord = remember(allNotifications) {
        allNotifications.firstOrNull { it.isSystemDelivered || it.deliveryError != null }
    }

    // Advanced Diagnostics & Testing Studio Expand/Collapse State
    var showDiagnosticsStudio by remember { mutableStateOf(false) }

    // Profile active state checks
    val isSmartRecommendedActive = isDueDatesEnabled && isOverdueBillsEnabled &&
            isStatementGenEnabled && isPaymentConfirmationEnabled &&
            isTxDetectionEnabled && isUtilizationAlertsEnabled &&
            isEmiRemindersEnabled && isAssetsLiabilitiesEnabled &&
            !isRecommendationsEnabled && !isSyncStatusEnabled && !isBackupAlertsEnabled

    val isCriticalOnlyActive = isDueDatesEnabled && isOverdueBillsEnabled && isUtilizationAlertsEnabled &&
            !isStatementGenEnabled && !isPaymentConfirmationEnabled &&
            !isTxDetectionEnabled && !isEmiRemindersEnabled &&
            !isSyncStatusEnabled && !isBackupAlertsEnabled &&
            !isAssetsLiabilitiesEnabled && !isRecommendationsEnabled

    val isAllActive = isDueDatesEnabled && isOverdueBillsEnabled &&
            isStatementGenEnabled && isPaymentConfirmationEnabled &&
            isTxDetectionEnabled && isEmiRemindersEnabled &&
            isSyncStatusEnabled && isBackupAlertsEnabled &&
            isUtilizationAlertsEnabled && isAssetsLiabilitiesEnabled && isRecommendationsEnabled

    // Master Switch state: true if at least one category is enabled
    val isMasterNotificationsEnabled = isDueDatesEnabled || isOverdueBillsEnabled ||
            isStatementGenEnabled || isPaymentConfirmationEnabled ||
            isTxDetectionEnabled || isEmiRemindersEnabled ||
            isSyncStatusEnabled || isBackupAlertsEnabled ||
            isUtilizationAlertsEnabled || isAssetsLiabilitiesEnabled || isRecommendationsEnabled

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Notifications & Reminders",
                onBackClick = onNavigateUp
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. OS Notification Permission Warning Banner (if disabled at system level)
            if (!isNotificationGranted) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Rose500.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Rose500.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Rose500.copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Rose500,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notifications Disabled",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Rose500
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Enable system notifications to receive punctual payment due alerts & instant card updates.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Enable", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // 2. MASTER CONTROLS & PERMISSIONS HUB
            SettingsSectionHeader("PREFERENCES & PERMISSIONS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    // Master Notification Toggle
                    SettingsMasterToggleRow(
                        icon = Icons.Outlined.NotificationsActive,
                        iconTint = Rose500,
                        title = "Enable Notifications",
                        subtitle = if (isMasterNotificationsEnabled)
                            "All reminder channels and detection alerts active"
                        else
                            "Turn Kapture reminders & detection alerts on or off",
                        checked = isMasterNotificationsEnabled,
                        onCheckedChange = { enableAll ->
                            for (cat in 0..10) {
                                viewModel.setNotificationCategoryEnabled(cat, enableAll)
                            }
                        }
                    )

                    // 1-Tap Presets Selector (Revealed directly when Master Notifications is ON)
                    AnimatedVisibility(visible = isMasterNotificationsEnabled) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Choose a preset mode to configure all 11 categories in 1 tap:",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Profile 1: Smart Recommended
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                viewModel.setNotificationCategoryEnabled(0, true) // Tx Detection
                                                viewModel.setNotificationCategoryEnabled(1, true) // Payment Confirmations
                                                viewModel.setNotificationCategoryEnabled(2, true) // Statements
                                                viewModel.setNotificationCategoryEnabled(3, true) // Due Dates
                                                viewModel.setNotificationCategoryEnabled(4, true) // Overdue
                                                viewModel.setNotificationCategoryEnabled(5, true) // EMIs
                                                viewModel.setNotificationCategoryEnabled(6, false) // Sync Status
                                                viewModel.setNotificationCategoryEnabled(7, false) // Backup
                                                viewModel.setNotificationCategoryEnabled(8, true) // Utilization
                                                viewModel.setNotificationCategoryEnabled(9, true) // Assets
                                                viewModel.setNotificationCategoryEnabled(10, false) // Recommendations
                                                Toast.makeText(context, "Applied Smart Recommended profile", Toast.LENGTH_SHORT).show()
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSmartRecommendedActive) Emerald500.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            if (isSmartRecommendedActive) 1.5.dp else 1.dp,
                                            if (isSmartRecommendedActive) Emerald500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = if (isSmartRecommendedActive) Emerald500 else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Smart",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSmartRecommendedActive) Emerald500 else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Recommended",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Profile 2: Critical Only
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                for (cat in 0..10) {
                                                    val enable = (cat == 3 || cat == 4 || cat == 8)
                                                    viewModel.setNotificationCategoryEnabled(cat, enable)
                                                }
                                                Toast.makeText(context, "Applied Critical Only profile", Toast.LENGTH_SHORT).show()
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCriticalOnlyActive) Rose500.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            if (isCriticalOnlyActive) 1.5.dp else 1.dp,
                                            if (isCriticalOnlyActive) Rose500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Shield,
                                                contentDescription = null,
                                                tint = if (isCriticalOnlyActive) Rose500 else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Critical",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCriticalOnlyActive) Rose500 else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Bills & Limit",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Profile 3: All Alerts
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                for (cat in 0..10) {
                                                    viewModel.setNotificationCategoryEnabled(cat, true)
                                                }
                                                Toast.makeText(context, "Enabled all 11 notification categories", Toast.LENGTH_SHORT).show()
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isAllActive) ElectricBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            if (isAllActive) 1.5.dp else 1.dp,
                                            if (isAllActive) ElectricBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = null,
                                                tint = if (isAllActive) ElectricBlue else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "All Alerts",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAllActive) ElectricBlue else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Full Tracking",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Quick Navigation: Android System Notification Channels
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Tune,
                        iconTint = Amber500,
                        title = "Android System Channels",
                        subtitle = "Configure sounds, vibration, heads-up badges in OS settings",
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            runCatching { context.startActivity(intent) }
                        }
                    )
                }
            }



            // 4. SCHEDULE & TIMING (Matching Quiet Hours & Silent Delivery layout style)
            SettingsSectionHeader("SCHEDULE & TIMING")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    // Option 1: Daily Reminder Delivery Time
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.AccessTime,
                        iconTint = ElectricBlue,
                        title = "Daily Reminder Delivery Time",
                        subtitle = "Alerts dispatched each morning on scheduled days",
                        checked = isDailyReminderTimeEnabled,
                        onCheckedChange = { viewModel.setDailyReminderTimeEnabled(it) }
                    )
                    AnimatedVisibility(visible = isDailyReminderTimeEnabled) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isTimePickerExpanded = !isTimePickerExpanded }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Daily Delivery Time",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            val formattedTime = String.format(
                                                Locale.US,
                                                "%02d:%02d %s (Morning Delivery)",
                                                if (reminderHour % 12 == 0) 12 else reminderHour % 12,
                                                reminderMinute,
                                                if (reminderHour < 12) "AM" else "PM"
                                            )
                                            Text(
                                                text = formattedTime,
                                                fontSize = 12.sp,
                                                color = ElectricBlue,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isTimePickerExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = ElectricBlue
                                        )
                                    }

                                    AnimatedVisibility(visible = isTimePickerExpanded) {
                                        Column(modifier = Modifier.padding(top = 12.dp)) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Quick Presets:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val presets = listOf(
                                                8 to "08:00 AM",
                                                9 to "09:00 AM",
                                                10 to "10:00 AM",
                                                12 to "12:00 PM",
                                                18 to "06:00 PM",
                                                20 to "08:00 PM"
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                presets.take(3).forEach { (h, label) ->
                                                    val isSel = reminderHour == h && reminderMinute == 0
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = { viewModel.setReminderTime(h, 0) },
                                                        label = { Text(label, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue.copy(alpha = 0.2f), selectedLabelColor = ElectricBlue)
                                                    )
                                                }
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                presets.drop(3).forEach { (h, label) ->
                                                    val isSel = reminderHour == h && reminderMinute == 0
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = { viewModel.setReminderTime(h, 0) },
                                                        label = { Text(label, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue.copy(alpha = 0.2f), selectedLabelColor = ElectricBlue)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Option 2: Advance Reminder Days
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = Emerald500,
                        title = "Advance Reminder Days",
                        subtitle = "Alerts dispatched in advance before payment due dates",
                        checked = isAdvanceReminderDaysEnabled,
                        onCheckedChange = { viewModel.setAdvanceReminderDaysEnabled(it) }
                    )
                    AnimatedVisibility(visible = isAdvanceReminderDaysEnabled) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Advance Reminder Window",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            val activeSummary = if (advanceDays.isEmpty()) {
                                                "No advance alerts selected (Silenced)"
                                            } else {
                                                advanceDays.sortedDescending().joinToString(", ") {
                                                    if (it == 0) "Due Date" else "$it Days Prior"
                                                } + " (Pre-Due Alerts)"
                                            }
                                            Text(
                                                text = activeSummary,
                                                fontSize = 12.sp,
                                                color = Emerald500,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // 4-Column Advance Intervals Selector
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val intervalOptions = listOf(
                                            7 to ("7 Days" to "Prior"),
                                            3 to ("3 Days" to "Prior"),
                                            1 to ("1 Day" to "Prior"),
                                            0 to ("Due Date" to "Deadline")
                                        )

                                        intervalOptions.forEach { (days, labels) ->
                                            val isSelected = advanceDays.contains(days)
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) Emerald500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) Emerald500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { viewModel.toggleReminderAdvanceDay(days) }
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Emerald500,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    } else {
                                                        Spacer(modifier = Modifier.size(14.dp))
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = labels.first,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) Emerald500 else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = labels.second,
                                                        fontSize = 9.sp,
                                                        color = if (isSelected) Emerald500.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. QUIET HOURS (Night-time Silencing)
            SettingsSectionHeader("QUIET HOURS & SILENT DELIVERY")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.Alarm,
                        iconTint = ElectricBlue,
                        title = "Enable Quiet Hours",
                        subtitle = "Non-critical transactions & reminder notifications are delivered silently",
                        checked = isQuietHoursEnabled,
                        onCheckedChange = { viewModel.setQuietHoursEnabled(it) }
                    )
                    AnimatedVisibility(visible = isQuietHoursEnabled) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isQuietHoursExpanded = !isQuietHoursExpanded }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Quiet Window Interval",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            val startFormatted = String.format(Locale.US, "%02d:00 %s", if (quietHoursStartHour % 12 == 0) 12 else quietHoursStartHour % 12, if (quietHoursStartHour < 12) "AM" else "PM")
                                            val endFormatted = String.format(Locale.US, "%02d:00 %s", if (quietHoursEndHour % 12 == 0) 12 else quietHoursEndHour % 12, if (quietHoursEndHour < 12) "AM" else "PM")
                                            Text(
                                                text = "$startFormatted to $endFormatted (Low Priority & Silent)",
                                                fontSize = 12.sp,
                                                color = ElectricBlue,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isQuietHoursExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = ElectricBlue
                                        )
                                    }

                                    AnimatedVisibility(visible = isQuietHoursExpanded) {
                                        Column(modifier = Modifier.padding(top = 12.dp)) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Window Presets:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val windowPresets = listOf(
                                                (22 to 8) to "10:00 PM – 08:00 AM (Recommended)",
                                                (23 to 7) to "11:00 PM – 07:00 AM (Night)",
                                                (0 to 6) to "12:00 AM – 06:00 AM (Deep Hours)",
                                                (21 to 9) to "09:00 PM – 09:00 AM (Extended)"
                                            )
                                            windowPresets.forEach { (window, label) ->
                                                val (s, e) = window
                                                val isSel = quietHoursStartHour == s && quietHoursEndHour == e
                                                FilterChip(
                                                    selected = isSel,
                                                    onClick = { viewModel.setQuietHoursHours(s, e) },
                                                    label = { Text(label, fontSize = 11.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue.copy(alpha = 0.2f), selectedLabelColor = ElectricBlue),
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. BILL PAYMENT & DUE DATE ALERTS
            SettingsSectionHeader("BILL PAYMENTS & DUE DATES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = Rose500,
                        title = "Payment Due Date Reminders",
                        subtitle = "Alerts 7, 3, 1 days before and on the payment due date",
                        checked = isDueDatesEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(3, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.WarningAmber,
                        iconTint = Rose500,
                        title = "Overdue Bill Warnings",
                        subtitle = "Urgent local notifications if a bill remains unsettled after due date",
                        checked = isOverdueBillsEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(4, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        iconTint = ElectricBlue,
                        title = "Upcoming & Generated Statements",
                        subtitle = "Notifies when statement cutoff arrives and monthly bill is compiled",
                        checked = isStatementGenEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(2, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CheckCircleOutline,
                        iconTint = Emerald500,
                        title = "Bill Payment Confirmations",
                        subtitle = "Confirmation when a bill payment successfully settles a statement",
                        checked = isPaymentConfirmationEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(1, it) }
                    )
                }
            }

            // 6. SPENDING & CREDIT UTILIZATION
            SettingsSectionHeader("SPENDING & CREDIT UTILIZATION")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.WarningAmber,
                        iconTint = Amber500,
                        title = "Credit Limit Utilization Alerts",
                        subtitle = "Alerts when card utilization crosses 70% (moderate), 80% (high), or 90% (critical)",
                        checked = isUtilizationAlertsEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(8, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CreditCard,
                        iconTint = ElectricBlue,
                        title = "Transaction Detection Alerts",
                        subtitle = "Instant alert with 1-tap save when banking debit, credit, or OTP is parsed",
                        checked = isTxDetectionEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(0, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CreditCard,
                        iconTint = ElectricBlue,
                        title = "Daily Card Recommendations",
                        subtitle = "Suggests optimal credit card with maximum interest-free grace period today",
                        checked = isRecommendationsEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(10, it) }
                    )
                }
            }

            // 7. INSTALLMENTS & WEALTH ASSETS
            SettingsSectionHeader("INSTALLMENTS & WEALTH ASSETS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.Payments,
                        iconTint = Amber500,
                        title = "EMI Installment Reminders",
                        subtitle = "Reminders for scheduled active loan installments and conversions",
                        checked = isEmiRemindersEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(5, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = Emerald500,
                        title = "Fixed Deposit & Insurance Renewals",
                        subtitle = "Maturity reminders for FDs, RDs, and insurance policy premium due dates",
                        checked = isAssetsLiabilitiesEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(9, it) }
                    )
                }
            }

            // 8. SYNC, BACKUP & SECURITY
            SettingsSectionHeader("SYNC, BACKUP & PRIVACY")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.Sync,
                        iconTint = Amber500,
                        title = "Sync & Automation Failures",
                        subtitle = "Alerts if background sync, email parser, or reconciliation fails",
                        checked = isSyncStatusEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(6, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.CloudDone,
                        iconTint = Emerald500,
                        title = "Backup & Maintenance Alerts",
                        subtitle = "Reminders to create local encrypted database backups",
                        checked = isBackupAlertsEnabled,
                        onCheckedChange = { viewModel.setNotificationCategoryEnabled(7, it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryToggleRow(
                        icon = Icons.Outlined.Lock,
                        iconTint = Emerald500,
                        title = "Hide Balances on Lockscreen",
                        subtitle = "Prevents balances and sensitive transaction amounts from appearing on device lockscreen",
                        checked = hideAmounts,
                        onCheckedChange = {
                            scope.launch {
                                viewModel.securityManager.setHideSensitiveInNotifications(it)
                            }
                        }
                    )
                }
            }

            // 9. ADVANCED DIAGNOSTICS & TEST STUDIO (Collapsible at bottom)
            SettingsSectionHeader("ADVANCED DIAGNOSTICS & STUDIO")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Clickable Row to expand/collapse
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showDiagnosticsStudio = !showDiagnosticsStudio }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElectricBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Diagnostics & Testing Studio",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Background worker health, delivery logs & test alerts",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showDiagnosticsStudio) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = ElectricBlue
                        )
                    }

                    AnimatedVisibility(
                        visible = showDiagnosticsStudio,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                            // 1. Modern Bento Telemetry: Scheduler & OS Permission
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Engine Status Bento
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Emerald500)
                                            )
                                            Text(
                                                text = "Scheduler Active",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Emerald500
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "WorkManager + Exact Alarms",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Permission Status Bento
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (!isNotificationGranted) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    runCatching { context.startActivity(intent) }
                                                }
                                            }
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isNotificationGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (isNotificationGranted) Emerald500 else Rose500,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (isNotificationGranted) "Push Enabled" else "Enable Notifications",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isNotificationGranted) Emerald500 else Rose500
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isNotificationGranted) "Heads-Up & Tray Active" else "Tap to Allow Alerts",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // 2. Last System Delivery Capsule (Subtle, sleek)
                            val record = lastDeliveryRecord
                            if (record != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = (if (record.isSystemDelivered) Emerald500 else Rose500).copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, (if (record.isSystemDelivered) Emerald500 else Rose500).copy(alpha = 0.2f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (record.isSystemDelivered) Icons.Default.CheckCircle else Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (record.isSystemDelivered) Emerald500 else Rose500,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        val timeStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                                            .format(Date(record.systemDeliveredAt ?: record.timestamp))
                                        Text(
                                            text = if (record.isSystemDelivered) "Last Delivered ($timeStr): \"${record.title}\""
                                            else "Delivery Blocked: ${record.deliveryError ?: "Disabled in OS settings"}",
                                            fontSize = 11.sp,
                                            color = if (record.isSystemDelivered) Emerald500 else Rose500,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // 3. Futuristic Live Notification Simulation & Dispatch Studio
                            InteractiveNotificationPreviewCard(viewModel = viewModel)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// -------------------------------------------------------------
// DESIGN SYSTEM COMPONENTS (MATCHING ORIGINAL SETTINGS MENU UI/UX)
// -------------------------------------------------------------

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = ElectricBlue,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsMasterToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}

@Composable
private fun SettingsCategoryToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}

@Composable
private fun SettingsCategoryNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
