package com.creditcardmanager.app.ui.screens.finance

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.window.Dialog
import com.creditcardmanager.app.domain.detection.financial.FinancialDetectionHistoryItem
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialDetailsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current

    val cards by viewModel.cards.collectAsState()
    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val latestSyncTime by viewModel.latestFinancialSyncTimestamp.collectAsState()
    val isSyncDismissed by viewModel.isFinancialSyncDismissed.collectAsState()
    val isHomeOnboardingDismissed by viewModel.isHomeOnboardingDismissed.collectAsState()
    val isAccountDiscoveryCompleted by viewModel.isAccountDiscoveryCompleted.collectAsState()
    val isHistoricalScanCompleted by viewModel.isHistoricalScanCompleted.collectAsState()

    // Financial Account Detection State & Preferences (Merged on same page)
    val isContinuousEnabled by viewModel.isContinuousDetectionEnabled.collectAsState()
    val detectionState by viewModel.financialDetectionState.collectAsState()
    val scanHistory by viewModel.financialDetectionHistory.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isGmailConnected = userProfile != null && (userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope())

    var isSmsPermissionGranted by remember {
        mutableStateOf(PlatformPermissionManager.isSmsReadGranted(context))
    }
    val isNotificationGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)

    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isSmsPermissionGranted = PlatformPermissionManager.isSmsReadGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Accurate continuous monitoring indicator: active only when flag is on AND SMS permission is granted
    val isMonitoringActuallyActive = isContinuousEnabled && isSmsPermissionGranted

    // Modal sheet and dialog states
    var showScanConfigBottomSheet by remember { mutableStateOf(false) }
    var selectedHistoryItemForDetail by remember { mutableStateOf<FinancialDetectionHistoryItem?>(null) }
    var showAllHistoryDialog by remember { mutableStateOf(false) }

    val pendingAccounts = remember(detectedAccounts) {
        detectedAccounts.filter {
            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT) &&
                    if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {
                        it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }
                    } else true
        }
    }

    // Pending counts per category
    val pendingCardsCount = pendingAccounts.count { it.accountType == DetectedAccountType.CREDIT_CARD }
    val pendingBanksCount = pendingAccounts.count { it.accountType == DetectedAccountType.BANK_ACCOUNT }
    val pendingWalletsCount = pendingAccounts.count { it.accountType == DetectedAccountType.WALLET }
    val pendingDepositsCount = pendingAccounts.count { it.accountType == DetectedAccountType.FIXED_DEPOSIT }
    val pendingInvestmentsCount = pendingAccounts.count { it.accountType == DetectedAccountType.INVESTMENT }
    val pendingOtherCount = pendingAccounts.count {
        it.accountType != DetectedAccountType.CREDIT_CARD &&
                it.accountType != DetectedAccountType.BANK_ACCOUNT &&
                it.accountType != DetectedAccountType.WALLET &&
                it.accountType != DetectedAccountType.FIXED_DEPOSIT &&
                it.accountType != DetectedAccountType.INVESTMENT
    }

    val isScanning = detectionState.status == FinancialScanStatus.SCANNING
    val lastScanItem = scanHistory.firstOrNull()

    val formattedLastScanTime = remember(lastScanItem) {
        lastScanItem?.let { item ->
            try {
                DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.getDefault())
                    .format(Instant.ofEpochMilli(item.timestamp).atZone(ZoneId.systemDefault()))
            } catch (e: Exception) {
                "Recent"
            }
        } ?: "Never"
    }

    // Counts for financial categories
    val bankAccountsCount = remember(activeRecords) {
        activeRecords.count { it.category == FinancialCategory.BANK_ACCOUNT }
    }
    val cardsCount = remember(cards) { cards.size }
    val walletsCount = remember(activeRecords) {
        activeRecords.count { it.category == FinancialCategory.WALLET }
    }
    val fdGovtCount = remember(activeRecords) {
        activeRecords.count {
            it.category in listOf(
                FinancialCategory.FIXED_DEPOSIT,
                FinancialCategory.RECURRING_DEPOSIT,
                FinancialCategory.PPF,
                FinancialCategory.EPF,
                FinancialCategory.NPS,
                FinancialCategory.GOVT_SCHEME
            )
        }
    }
    val investmentsCount = remember(activeRecords) {
        activeRecords.count {
            it.category in listOf(
                FinancialCategory.MUTUAL_FUND,
                FinancialCategory.STOCK_ETF,
                FinancialCategory.GOLD,
                FinancialCategory.SILVER
            )
        }
    }
    val otherAssetsCount = remember(activeRecords) {
        activeRecords.count {
            it.category in listOf(
                FinancialCategory.LOAN,
                FinancialCategory.INSURANCE,
                FinancialCategory.PROPERTY,
                FinancialCategory.VEHICLE,
                FinancialCategory.OTHER
            )
        }
    }

    // Styling matching MaterialTheme
    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val purplePrimary = MaterialTheme.colorScheme.primary
    val emeraldSuccess = Color(0xFF10B981)
    val amberWarning = Color(0xFFF59E0B)
    val roseDanger = MaterialTheme.colorScheme.error

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Financial Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        AppHapticFeedback.performClick(view)
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = lightBgColor
                )
            )
        },
        containerColor = lightBgColor
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Subtle ambient lavender gradient / curved accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                purplePrimary.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            radius = 650f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ==========================================
                // SECTION: Financial Details Sync Status
                // ==========================================
                if (latestSyncTime != null && !isSyncDismissed) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(emeraldSuccess.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Sync Success",
                                    tint = emeraldSuccess,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Financial details refreshed",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Last successful sync ${formatFinancialSyncTimestamp(latestSyncTime)}",
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                            }

                            TextButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.setFinancialSyncDismissed(true)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Dismiss",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textSecondary
                                )
                            }
                        }
                    }
                } else if (latestSyncTime == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Sync State",
                                    tint = textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Financial details not yet synced",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap 'Scan Now' below to discover your financial accounts",
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                            }
                        }
                    }
                }

                // Setup Journey Resume Card (if onboarding setup was skipped or incomplete)
                if (isHomeOnboardingDismissed && (!isAccountDiscoveryCompleted || !isHistoricalScanCompleted)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, Color(0xFF7C3AED).copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF3E8FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFF7C3AED),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Resume Financial Discovery Setup",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = textPrimary
                                    )
                                    Text(
                                        text = if (!isAccountDiscoveryCompleted)
                                            "Discover your credit cards and bank accounts with automatic detection."
                                        else
                                            "Scan past statements and messages to import historical transactions.",
                                        fontSize = 12.sp,
                                        color = textSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.setHomeOnboardingDismissed(false)
                                    viewModel.setHomeOnboardingStep(if (!isAccountDiscoveryCompleted) 1 else 2)
                                    onBack()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                            ) {
                                Text("Resume Setup on Home", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // ==========================================
                // SECTION 1: Financial Account Detection (First on screen)
                // ==========================================
                Column(modifier = Modifier.padding(start = 4.dp, top = 2.dp)) {
                    Text(
                        text = "Financial Account Detection",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = textPrimary
                    )
                    Text(
                        text = "Continuous monitoring, historical scans and account discovery",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                // Detection Status Overview Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Title & Live Status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isMonitoringActuallyActive) purplePrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isMonitoringActuallyActive) Icons.Outlined.Radar else Icons.Outlined.SensorsOff,
                                    contentDescription = null,
                                    tint = if (isMonitoringActuallyActive) purplePrimary else textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your Financial Detection",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = if (isMonitoringActuallyActive) "Continuous monitoring is active" else "Monitoring is inactive",
                                    fontSize = 12.sp,
                                    color = if (isMonitoringActuallyActive) emeraldSuccess else textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            // Monitoring Switch
                            Switch(
                                checked = isContinuousEnabled,
                                onCheckedChange = { enable ->
                                    AppHapticFeedback.performClick(view)
                                    viewModel.setContinuousDetectionEnabled(enable)
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Status Info Grid: Last Scan, Last Status, Pending Review
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Last Scan", fontSize = 11.sp, color = textSecondary)
                                Text(formattedLastScanTime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            }
                            Column {
                                Text("Last Status", fontSize = 11.sp, color = textSecondary)
                                val statusText = lastScanItem?.status?.name ?: "None"
                                Text(
                                    text = statusText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (statusText == "COMPLETED") emeraldSuccess else textPrimary
                                )
                            }
                            Column {
                                Text("Pending Review", fontSize = 11.sp, color = textSecondary)
                                Text(
                                    text = "${pendingAccounts.size} accounts",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pendingAccounts.isNotEmpty()) purplePrimary else textSecondary
                                )
                            }
                        }

                        // Source Readiness Summary pill (SMS, Notifications & Gmail sync status)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppHapticFeedback.performClick(view)
                                    onNavigate(Screen.GmailSync.route)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sources: SMS ${if (isSmsPermissionGranted) "✓" else "✕"} • Notif ${if (isNotificationGranted) "✓" else "✕"} • Gmail ${if (isGmailConnected) "✓" else "✕"}",
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )
                                Text(
                                    text = if (!isSmsPermissionGranted) "Permission needed" else if (isGmailConnected) "Sources ready" else "Setup Gmail",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isSmsPermissionGranted) amberWarning else if (isGmailConnected) emeraldSuccess else purplePrimary
                                )
                            }
                        }

                        // Action Buttons: Scan Now & Scan History
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    showScanConfigBottomSheet = true
                                },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Now", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    showAllHistoryDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan History", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // SCAN COMPLETION SUMMARY BANNER (if finished recently)
                if (detectionState.status == FinancialScanStatus.COMPLETED && detectionState.summaryMessage.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = emeraldSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Scan Completed Successfully",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF065F46)
                                )
                            }
                            Text(
                                text = detectionState.summaryMessage,
                                fontSize = 12.sp,
                                color = Color(0xFF047857),
                                lineHeight = 16.sp
                            )
                            if (detectionState.incompleteSources.isNotEmpty()) {
                                Text(
                                    text = "Excluded / Unavailable: ${detectionState.incompleteSources.joinToString(", ")}",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB45309),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                

                // ==========================================
                // SECTION 3: Your Financial Details
                // ==========================================
                Text(
                    text = "Your financial details",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = textPrimary,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    Column {
                        // 1. Bank Accounts
                        FinancialDetailItemRow(
                            icon = Icons.Outlined.AccountBalance,
                            iconContainerColor = purplePrimary.copy(alpha = 0.15f),
                            iconColor = Color(0xFFA78BFA),
                            title = "Bank Accounts",
                            subtitle = "Discover and manage your bank accounts.",
                            count = bankAccountsCount,
                            pendingReviewCount = pendingBanksCount,
                            onClick = {
                                onNavigate(Screen.BankAccounts.route)
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)

                        // 2. Credit Cards
                        FinancialDetailItemRow(
                            icon = Icons.Outlined.CreditCard,
                            iconContainerColor = Color(0xFF0284C7).copy(alpha = 0.15f),
                            iconColor = Color(0xFF38BDF8),
                            title = "Credit Cards",
                            subtitle = "Discover and manage your credit cards.",
                            count = cardsCount,
                            pendingReviewCount = pendingCardsCount,
                            onClick = {
                                onNavigate(Screen.CreditCardsBillingSettings.route)
                            }
                        )
                    }
                }

                // ==========================================
                // SECTION 4: Other Financial Modules
                // ==========================================
                Text(
                    text = "Other financial modules",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = textPrimary,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )

                // 1. Wallets Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    FinancialDetailItemRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconContainerColor = Color(0xFF0284C7).copy(alpha = 0.15f),
                        iconColor = Color(0xFF38BDF8),
                        title = "Wallets",
                        subtitle = "Discover and manage supported digital wallets.",
                        count = walletsCount,
                        pendingReviewCount = pendingWalletsCount,
                        onClick = {
                            onNavigate(Screen.WalletsModule.route)
                        }
                    )
                }

                // 2. Fixed Deposits & Govt Schemes Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    FinancialDetailItemRow(
                        icon = Icons.Outlined.Savings,
                        iconContainerColor = Color(0xFF16A34A).copy(alpha = 0.15f),
                        iconColor = Color(0xFF4ADE80),
                        title = "Fixed Deposits & Govt Schemes",
                        subtitle = "Discover and manage eligible deposits and savings schemes.",
                        count = fdGovtCount,
                        pendingReviewCount = pendingDepositsCount,
                        onClick = {
                            onNavigate(Screen.DepositsSchemesModule.route)
                        }
                    )
                }

                // 3. Investments & Gold Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    FinancialDetailItemRow(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        iconContainerColor = purplePrimary.copy(alpha = 0.15f),
                        iconColor = Color(0xFFA78BFA),
                        title = "Investments & Gold",
                        subtitle = "Discover and manage supported investments and gold holdings.",
                        count = investmentsCount,
                        pendingReviewCount = pendingInvestmentsCount,
                        onClick = {
                            onNavigate(Screen.InvestmentsGoldModule.route)
                        }
                    )
                }

                // 4. Other Assets & Liabilities Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    FinancialDetailItemRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        iconContainerColor = Color(0xFFE11D48).copy(alpha = 0.15f),
                        iconColor = Color(0xFFFB7185),
                        title = "Other Assets & Liabilities",
                        subtitle = "Discover and manage other supported financial assets and liabilities.",
                        count = otherAssetsCount,
                        pendingReviewCount = pendingOtherCount,
                        onClick = {
                            onNavigate(Screen.OtherAssetsLiabilitiesModule.route)
                        }
                    )
                }

                // ==========================================
                // SECTION 5: Private by Design Footer Card
                // ==========================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Privacy",
                        tint = textSecondary,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Private by design",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Financial identities stay on this phone and are used only to improve matching.",
                            fontSize = 12.sp,
                            color = textSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ==========================================
    // MODALS & DIALOGS
    // ==========================================

    // 1. Scan Configuration Bottom Sheet
    if (showScanConfigBottomSheet) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanConfigBottomSheet = false },
            isGmailConnected = isGmailConnected,
            onStartScan = { scanType, startDate, endDate, cardsFlag, banksFlag, walletsFlag, depositsFlag, investFlag, otherFlag ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = cardsFlag,
                    includeBankAccounts = banksFlag,
                    includeWallets = walletsFlag,
                    includeDeposits = depositsFlag,
                    includeInvestments = investFlag,
                    includeOther = otherFlag,
                    isGmailConnected = isGmailConnected
                )
            },
            onNavigateToSettings = {
                showScanConfigBottomSheet = false
                onNavigate(Screen.GmailSync.route)
            }
        )
    }

    // 2. Active Scan Progress Bottom Sheet
    if (isScanning) {
        LiveScanProgressBottomSheet(
            state = detectionState,
            onCancel = {
                viewModel.cancelFinancialDetectionScan()
            }
        )
    }

    // 3. Scan History Item Detail Dialog
    selectedHistoryItemForDetail?.let { item ->
        ScanHistoryDetailDialog(
            historyItem = item,
            onNavigateToGmail = {
                selectedHistoryItemForDetail = null
                onNavigate(Screen.GmailSync.route)
            },
            onDismiss = { selectedHistoryItemForDetail = null }
        )
    }

    // 6. View All History Sheet
    if (showAllHistoryDialog) {
        val historySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAllHistoryDialog = false },
            sheetState = historySheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scan History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = textPrimary
                    )
                    TextButton(
                        onClick = { viewModel.clearFinancialDetectionHistory() }
                    ) {
                        Text("Clear", color = roseDanger, fontSize = 12.sp)
                    }
                }

                if (scanHistory.isEmpty()) {
                    Text("No recorded scans yet.", fontSize = 13.sp, color = textSecondary)
                } else {
                    scanHistory.forEach { item ->
                        val timeStr = try {
                            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
                                .format(Instant.ofEpochMilli(item.timestamp).atZone(ZoneId.systemDefault()))
                        } catch (e: Exception) {
                            "Scan"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            onClick = {
                                showAllHistoryDialog = false
                                selectedHistoryItemForDetail = item
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(timeStr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                    Text(item.status.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (item.status == FinancialScanStatus.COMPLETED) emeraldSuccess else amberWarning)
                                }
                                Text("${item.dateRangeLabel} • ${item.scannedCount} alerts • ${item.detectedCount} found", fontSize = 11.sp, color = textSecondary)
                            }
                        }
                    }
                }

                Button(
                    onClick = { showAllHistoryDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FinancialDetailItemRow(
    icon: ImageVector,
    iconContainerColor: Color,
    iconColor: Color,
    title: String,
    subtitle: String,
    count: Int,
    pendingReviewCount: Int = 0,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (pendingReviewCount > 0) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFD97706).copy(alpha = 0.15f),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f))
            ) {
                Text(
                    text = "$pendingReviewCount to review",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBBF24),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = count.toString(),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DiscoveryActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeContainerColor: Color = Color(0xFFF3E8FF),
    badgeContentColor: Color = Color(0xFF7C3AED),
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeContainerColor,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeContentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

fun formatFinancialSyncTimestamp(timestamp: Long?): String {
    if (timestamp == null || timestamp <= 0L) return "Never"
    val zone = ZoneId.systemDefault()
    val syncDateTime = Instant.ofEpochMilli(timestamp).atZone(zone)
    val now = ZonedDateTime.now(zone)
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    val timeStr = syncDateTime.format(timeFormatter)

    val syncDate = syncDateTime.toLocalDate()
    val today = now.toLocalDate()
    return when {
        syncDate == today -> "Today, $timeStr"
        syncDate == today.minusDays(1) -> "Yesterday, $timeStr"
        syncDate.year == today.year -> syncDateTime.format(DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH))
        else -> syncDateTime.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH))
    }
}
