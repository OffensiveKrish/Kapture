package com.creditcardmanager.app.ui.screens.settings

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.AccountScanStatus
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.ui.screens.finance.FinancialAccountDetectionPreferencesBottomSheet
import com.creditcardmanager.app.ui.screens.finance.LiveScanProgressBottomSheet
import com.creditcardmanager.app.ui.screens.finance.ScanConfigurationBottomSheet
import com.creditcardmanager.app.ui.screens.finance.TransactionDetectionPreferencesBottomSheet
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
fun AutomationSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsState()
    val isGoogleConnected = userProfile != null
    val syncInfo by viewModel.syncInfo.collectAsState()

    val autoTrackTxs by viewModel.autoTrackTransactions.collectAsState()

    // Transaction Detection & Financial Account Discovery States
    val txDetectionMode by viewModel.transactionDetectionMode.collectAsState()

    val isCreditCardDetectionEnabled by viewModel.isCreditCardDetectionEnabled.collectAsState()
    val isBankAccountDetectionEnabled by viewModel.isBankAccountDetectionEnabled.collectAsState()
    val isWalletDetectionEnabled by viewModel.isWalletDetectionEnabled.collectAsState()
    val isDepositDetectionEnabled by viewModel.isDepositDetectionEnabled.collectAsState()
    val isInvestmentDetectionEnabled by viewModel.isInvestmentDetectionEnabled.collectAsState()
    val isOtherDetectionEnabled by viewModel.isOtherDetectionEnabled.collectAsState()

    val detectionState by viewModel.financialDetectionState.collectAsState()
    val isScanning = detectionState.status == FinancialScanStatus.SCANNING
    val isGmailConnected = userProfile != null && (userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope())

    var showTxDetectionPreferencesSheet by remember { mutableStateOf(false) }
    var showFinancialAccountDetectionSheet by remember { mutableStateOf(false) }
    var activeScanLockedCategory by remember { mutableStateOf<FinancialCategory?>(null) }
    var showScanSheet by remember { mutableStateOf(false) }

    var showPermissionRationaleDialog by remember { mutableStateOf(false) }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.setAutoDetectAccounts(true, context)
        } else {
            Toast.makeText(context, "SMS permission is required to detect cards and accounts", Toast.LENGTH_LONG).show()
            viewModel.setAutoDetectAccounts(false)
        }
    }

    if (showPermissionRationaleDialog) {
        AlertDialog(
            onDismissRequest = {
                showPermissionRationaleDialog = false
                viewModel.setAutoDetectAccounts(false)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "SMS Permission for Account Detection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Kapture inspects your on-device banking SMS messages (such as transaction alerts and statement notices) to automatically detect your credit cards, masked card numbers, credit limits, and bank accounts.\n\nAll scanning is strictly 100% on-device and private. Your messages and personal financial data are never uploaded anywhere.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionRationaleDialog = false
                        smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Enable Auto-Detection", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPermissionRationaleDialog = false
                        viewModel.setAutoDetectAccounts(false)
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    var isManualSyncing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Automations", onBackClick = onNavigateUp)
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
            // Notice Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElectricBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Cloud Sync & On-Device Intelligence work together for automated expense tracking. All banking parsing remains 100% private on your device.",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 1. SMS SYNC
            SettingsHeader("SMS SYNC")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Screen.AutoTrackTransactions.route) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (autoTrackTxs) Emerald500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = if (autoTrackTxs) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Auto-track Transactions",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (autoTrackTxs) Emerald500.copy(alpha = 0.15f) else Amber500.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (autoTrackTxs) "ACTIVE" else "DISABLED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (autoTrackTxs) Emerald500 else Amber500,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Read new banking alerts automatically",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. GMAIL SYNC
            SettingsHeader("GMAIL SYNC")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Screen.GmailSync.route) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isGoogleConnected) Emerald500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = if (isGoogleConnected) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Gmail Connection & Sync",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isGoogleConnected) Emerald500.copy(alpha = 0.15f) else Amber500.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (isGoogleConnected) "CONNECTED" else "DISCONNECTED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGoogleConnected) Emerald500 else Amber500,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isGoogleConnected) (userProfile?.email ?: "Connected") else "Setup required • Connect to automate",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. DETECTION & ANALYSIS
            SettingsHeader("DETECTION & ANALYSIS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    // 1. Transaction Detection Preferences
                    val txBadge = when {
                        isCreditCardDetectionEnabled && isBankAccountDetectionEnabled -> "BOTH\n(ACTIVE)"
                        isCreditCardDetectionEnabled -> "CARDS\n(ACTIVE)"
                        isBankAccountDetectionEnabled -> "BANKS\n(ACTIVE)"
                        else -> "DISABLED"
                    }
                    SettingsClickableRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        iconTint = ElectricBlue,
                        title = "Transaction Detection Preferences",
                        subtitle = "Choose which financial activity Kapture monitors for Review",
                        badge = txBadge,
                        onClick = { showTxDetectionPreferencesSheet = true }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                    // 2. Financial Account Detection
                    val enabledCategoriesCount = listOf(
                        isCreditCardDetectionEnabled,
                        isBankAccountDetectionEnabled,
                        isWalletDetectionEnabled,
                        isDepositDetectionEnabled,
                        isInvestmentDetectionEnabled,
                        isOtherDetectionEnabled
                    ).count { it }

                    SettingsClickableRow(
                        icon = Icons.Default.AccountBalance,
                        iconTint = ElectricBlue,
                        title = "Financial Account Detection",
                        subtitle = "Configure discovery for cards, banks, wallets, schemes & assets",
                        badge = "$enabledCategoriesCount/6 ENABLED",
                        onClick = { showFinancialAccountDetectionSheet = true }
                    )
                }
            }

            // 5. AUTOMATION STATUS & SYNC HUB
            SettingsHeader("AUTOMATION STATUS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val lastSyncText = if (syncInfo.lastSyncTimestamp > 0) {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(syncInfo.lastSyncTimestamp))
                    } else "Never synced"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Last Successful Sync", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(lastSyncText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                isManualSyncing = true
                                viewModel.performManualCloudSync { success, errorMsg ->
                                    isManualSyncing = false
                                    if (success) {
                                        Toast.makeText(context, "Synchronization complete", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, errorMsg ?: "Sync failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            enabled = !isManualSyncing,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isManualSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 6. ONBOARDING & FINANCIAL DISCOVERY SETUP
            SettingsHeader("ONBOARDING & DISCOVERY SETUP")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "First-Launch Setup Journey",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Restart or review the financial accounts discovery and past transaction detection workflow on your Home screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            viewModel.resetOnboardingJourney()
                            Toast.makeText(context, "Setup journey reset on Home screen", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restart Setup Journey on Home", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // -------------------------------------------------------------
    // BOTTOM SHEETS
    // -------------------------------------------------------------

    // 1. Transaction Detection Preferences Bottom Sheet (Matching Reference Image)
    if (showTxDetectionPreferencesSheet) {
        TransactionDetectionPreferencesBottomSheet(
            viewModel = viewModel,
            onDismissRequest = { showTxDetectionPreferencesSheet = false }
        )
    }

    // 2. Financial Account Detection Preferences Bottom Sheet
    if (showFinancialAccountDetectionSheet) {
        FinancialAccountDetectionPreferencesBottomSheet(
            viewModel = viewModel,
            onDismissRequest = { showFinancialAccountDetectionSheet = false },
            onNavigateToDetails = {
                onNavigate(Screen.FinancialDetails.route)
            },
            onTriggerCategoryScan = { category ->
                activeScanLockedCategory = category
                showScanSheet = true
            }
        )
    }

    // 3. Category-Locked Discovery Scan Bottom Sheet
    if (showScanSheet && activeScanLockedCategory != null) {
        ScanConfigurationBottomSheet(
            onDismissRequest = {
                showScanSheet = false
                activeScanLockedCategory = null
            },
            isGmailConnected = isGmailConnected,
            lockedCategory = activeScanLockedCategory,
            onStartScan = { scanType, startDate, endDate, incCards, incBanks, incWallets, incDeposits, incInvestments, incOther ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = incCards,
                    includeBankAccounts = incBanks,
                    includeWallets = incWallets,
                    includeDeposits = incDeposits,
                    includeInvestments = incInvestments,
                    includeOther = incOther,
                    isGmailConnected = isGmailConnected
                )
                showScanSheet = false
                activeScanLockedCategory = null
                Toast.makeText(context, "Scanning financial records...", Toast.LENGTH_SHORT).show()
            },
            onNavigateToSettings = {
                showScanSheet = false
                activeScanLockedCategory = null
                onNavigate(Screen.GmailSync.route)
            }
        )
    }

    // 4. Live Scan Progress Indicator
    if (isScanning) {
        LiveScanProgressBottomSheet(
            state = detectionState,
            onCancel = { viewModel.cancelFinancialDetectionScan() }
        )
    }
}

// -------------------------------------------------------------
// DESIGN SYSTEM COMPONENTS
// -------------------------------------------------------------

@Composable
private fun SettingsClickableRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 13.dp),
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

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
            if (badge != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF0F766E).copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.4f))
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2DD4BF),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 13.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsHeader(title: String) {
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
private fun SettingsSwitchRow(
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

        val view = androidx.compose.ui.platform.LocalView.current
        Switch(
            checked = checked,
            onCheckedChange = {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}

