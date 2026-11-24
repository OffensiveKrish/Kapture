package com.creditcardmanager.app.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clean, production-ready "Gmail Connection & Sync" Screen.
 * Focused directly on Gmail Automations: securely linking Gmail to fetch bank transaction
 * alerts and monthly statement notifications with 100% on-device privacy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GmailSyncScreen(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: (includeGmail: Boolean) -> Unit = {},
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val userProfile by viewModel.userProfile.collectAsState()
    val isGoogleConnected = userProfile != null
    val isGmailScopeGranted = userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope()

    val lastEmailScanTimestamp by viewModel.lastEmailScanTimestamp.collectAsState()

    var isNotificationListenerEnabled by remember {
        mutableStateOf(PlatformPermissionManager.isNotificationListenerEnabled(context))
    }
    var showDirectLinkDialog by remember { mutableStateOf(false) }
    var directEmailInput by remember { mutableStateOf("") }
    var isManualEmailSyncing by remember { mutableStateOf(false) }
    var scannedEmailCount by remember { mutableIntStateOf(0) }
    var totalEmailCount by remember { mutableIntStateOf(0) }

    var showHistoricalEmailSheet by remember { mutableStateOf(false) }
    var isCustomEmailDaysExpanded by remember { mutableStateOf(false) }
    var customEmailDaysText by remember { mutableStateOf("90") }

    var isStatementAlertsEnabled by remember { mutableStateOf(true) }

    fun startEmailScan(daysBack: Int) {
        isManualEmailSyncing = true
        scannedEmailCount = 0
        totalEmailCount = 0
        viewModel.scanHistoricalEmails(
            context = context,
            daysBack = daysBack,
            onProgress = { scanned, total, _ ->
                scannedEmailCount = scanned
                totalEmailCount = total
            },
            onComplete = { scanned, detected ->
                isManualEmailSyncing = false
                Toast.makeText(
                    context,
                    if (detected > 0) "Scan complete: $scanned emails checked, $detected statements & transactions detected!"
                    else "Scan complete: $scanned emails checked",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isNotificationListenerEnabled = PlatformPermissionManager.isNotificationListenerEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Gmail Connection & Sync",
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
            // 1. Confident Privacy & Security Guarantee Banner (No Beta / No Error Warning)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElectricBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "100% On-Device Privacy Guaranteed",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ElectricBlue
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Only financial transaction details and statements from verified bank senders are extracted. Your personal emails are never read, stored, or transmitted to external servers.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 2. GMAIL CONNECTION SECTION
            SectionHeader("GMAIL CONNECTION")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isGoogleConnected && isGmailScopeGranted)
                                    Emerald500.copy(alpha = 0.12f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = if (isGoogleConnected && isGmailScopeGranted) Emerald500 else ElectricBlue,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Link Gmail for Automations",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Securely connect your Gmail to automatically fetch transaction alerts and statement PDFs.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (!isGoogleConnected || !isGmailScopeGranted) {
                        Button(
                            onClick = { onLaunchGoogleSignIn(true) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Connect Gmail Account",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = { showDirectLinkDialog = true }
                        ) {
                            Text(
                                text = "Or Link Email Address Directly",
                                fontSize = 12.sp,
                                color = ElectricBlue
                            )
                        }
                    } else {
                        // Connected State Card Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Emerald500.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Emerald500.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Emerald500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = userProfile?.email ?: "Connected",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Active • Automated Bank Alert Sync",
                                        fontSize = 11.sp,
                                        color = Emerald500
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    showHistoricalEmailSheet = true
                                },
                                enabled = !isManualEmailSyncing,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isManualEmailSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Syncing...", fontSize = 12.sp)
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync Now", fontSize = 12.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        viewModel.googleAuthManager.setGmailSyncEnabled(false)
                                        Toast.makeText(context, "Gmail sync disconnected", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Disconnect", color = Rose500, fontSize = 12.sp)
                            }
                        }

                        // Inline Progress Section when scanning emails
                        if (isManualEmailSyncing) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (totalEmailCount > 0) {
                                    LinearProgressIndicator(
                                        progress = { (scannedEmailCount.toFloat() / totalEmailCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = ElectricBlue,
                                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = ElectricBlue,
                                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Processing $scannedEmailCount emails...",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val scanLabel = if (lastEmailScanTimestamp > 0) {
                            val formatted = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault())
                                .format(Date(lastEmailScanTimestamp))
                            "Last scan: $formatted"
                        } else {
                            "Never scanned"
                        }
                        Text(
                            text = scanLabel,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }

            // 3. REAL-TIME EMAIL DETECTION & AUTOMATIONS
            SectionHeader("EMAIL AUTOMATION PREFERENCES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    // Option 1: Real-time Bank Alert Emails
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Rose500.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = Rose500,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Real-Time Bank Email Alerts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Instant swipe detection when bank debit/credit emails arrive in Gmail",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isNotificationListenerEnabled,
                            onCheckedChange = {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ElectricBlue
                            )
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Option 2: Statement & Cutoff Email Notifications
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Statement & Billing Cutoff Alerts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Detects monthly card statement releases and total due amounts",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isStatementAlertsEnabled,
                            onCheckedChange = { isStatementAlertsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ElectricBlue
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Direct Google Email Connection Dialog
    if (showDirectLinkDialog) {
        AlertDialog(
            onDismissRequest = { showDirectLinkDialog = false },
            title = { Text("Link Google Email Directly", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Google account email to link it for automated email alerts and on-device parsing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = directEmailInput,
                        onValueChange = { directEmailInput = it },
                        label = { Text("Google Account Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = directEmailInput.trim()
                        if (trimmed.contains("@")) {
                            viewModel.linkGoogleAccountDirectly(trimmed)
                            showDirectLinkDialog = false
                            Toast.makeText(context, "Account linked: $trimmed", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Save & Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDirectLinkDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    // "Import historical Email?" ModalBottomSheet
    if (showHistoricalEmailSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showHistoricalEmailSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Import historical Email?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Option 1: Only new transactions & statements
                HistoricalEmailOptionItem(
                    icon = Icons.Default.FastForward,
                    iconTint = ElectricBlue,
                    title = "Only new transactions & statements",
                    subtitle = "Process emails received after today.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        viewModel.performManualCloudSync { success, errorMsg ->
                            if (success) Toast.makeText(context, "Email auto-sync enabled for new transactions.", Toast.LENGTH_SHORT).show()
                            else Toast.makeText(context, errorMsg ?: "Sync failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 2: Last 1 month
                HistoricalEmailOptionItem(
                    icon = Icons.Default.CalendarViewMonth,
                    iconTint = ElectricBlue,
                    title = "Last 1 month",
                    subtitle = "Scan banking emails & statements from past 30 days.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        startEmailScan(30)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 3: Last 2 months
                HistoricalEmailOptionItem(
                    icon = Icons.Default.CalendarToday,
                    iconTint = ElectricBlue,
                    title = "Last 2 months",
                    subtitle = "Scan banking emails & statements from past 60 days.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        startEmailScan(60)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 4: Last 6 months
                HistoricalEmailOptionItem(
                    icon = Icons.Default.AccessTime,
                    iconTint = ElectricBlue,
                    title = "Last 6 months",
                    subtitle = "Scan banking emails & statements from past 180 days.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        startEmailScan(180)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 5: Last 1 year
                HistoricalEmailOptionItem(
                    icon = Icons.Default.DateRange,
                    iconTint = ElectricBlue,
                    title = "Last 1 year",
                    subtitle = "Scan banking emails & statements from past 365 days.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        startEmailScan(365)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 6: All time
                HistoricalEmailOptionItem(
                    icon = Icons.Default.AllInclusive,
                    iconTint = ElectricBlue,
                    title = "All time",
                    subtitle = "Scan all historical banking emails & statements in your inbox.",
                    onClick = {
                        showHistoricalEmailSheet = false
                        startEmailScan(0)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Option 7: Custom range (Inline Expandable)
                HistoricalEmailOptionItem(
                    icon = Icons.Default.Tune,
                    iconTint = ElectricBlue,
                    title = "Custom range",
                    subtitle = "Specify custom number of days to scan.",
                    onClick = {
                        isCustomEmailDaysExpanded = !isCustomEmailDaysExpanded
                    }
                )

                AnimatedVisibility(visible = isCustomEmailDaysExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customEmailDaysText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 5) {
                                    customEmailDaysText = input
                                }
                            },
                            label = { Text("Days to Scan") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val d = customEmailDaysText.toIntOrNull() ?: 90
                                showHistoricalEmailSheet = false
                                isCustomEmailDaysExpanded = false
                                startEmailScan(d)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text("Scan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoricalEmailOptionItem(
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
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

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

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = ElectricBlue,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
    )
}
