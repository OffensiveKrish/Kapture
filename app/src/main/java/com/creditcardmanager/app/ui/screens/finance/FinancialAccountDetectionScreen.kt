package com.creditcardmanager.app.ui.screens.finance

import android.Manifest
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.financial.FinancialDetectionHistoryItem
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialAccountDetectionScreen(
    viewModel: AppViewModel,
    onNavigate: ((String) -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current

    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val isContinuousEnabled by viewModel.isContinuousDetectionEnabled.collectAsState()
    val detectionState by viewModel.financialDetectionState.collectAsState()
    val scanHistory by viewModel.financialDetectionHistory.collectAsState()
    val txDetectionMode by viewModel.transactionDetectionMode.collectAsState()
    val isCreditCardTxEnabled by viewModel.isCreditCardTxDetectionEnabled.collectAsState()
    val isBankAccountTxEnabled by viewModel.isBankAccountTxDetectionEnabled.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isGmailConnected = userProfile != null && (userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope())

    var isSmsPermissionGranted by remember {
        mutableStateOf(PlatformPermissionManager.isSmsReadGranted(context))
    }
    val isNotificationGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)

    // Accurate continuous monitoring indicator: only active when continuous flag is on AND SMS permission is granted
    val isMonitoringActuallyActive = isContinuousEnabled && isSmsPermissionGranted

    // Modal sheet controls
    var showScanConfigBottomSheet by remember { mutableStateOf(false) }
    var selectedHistoryItemForDetail by remember { mutableStateOf<FinancialDetectionHistoryItem?>(null) }
    var accountToEdit by remember { mutableStateOf<DetectedAccount?>(null) }
    var accountSnippetToView by remember { mutableStateOf<DetectedAccount?>(null) }
    var showAllHistoryDialog by remember { mutableStateOf(false) }

    // 7 Tab Category Filter:
    // 0: All, 1: Credit Cards, 2: Bank Accounts, 3: Wallets, 4: Fixed Deposits, 5: Investments, 6: Other Assets
    var selectedReviewTab by remember { mutableIntStateOf(0) }

    val pendingAccounts = remember(detectedAccounts) {
        detectedAccounts.filter { it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT }
    }

    // Filter accounts by active tab
    val filteredCandidates = remember(pendingAccounts, selectedReviewTab) {
        when (selectedReviewTab) {
            1 -> pendingAccounts.filter { it.accountType == DetectedAccountType.CREDIT_CARD }
            2 -> pendingAccounts.filter { it.accountType == DetectedAccountType.BANK_ACCOUNT }
            3 -> pendingAccounts.filter { it.accountType == DetectedAccountType.WALLET }
            4 -> pendingAccounts.filter { it.accountType == DetectedAccountType.FIXED_DEPOSIT }
            5 -> pendingAccounts.filter { it.accountType == DetectedAccountType.INVESTMENT }
            6 -> pendingAccounts.filter {
                it.accountType != DetectedAccountType.CREDIT_CARD &&
                        it.accountType != DetectedAccountType.BANK_ACCOUNT &&
                        it.accountType != DetectedAccountType.WALLET &&
                        it.accountType != DetectedAccountType.FIXED_DEPOSIT &&
                        it.accountType != DetectedAccountType.INVESTMENT
            }
            else -> pendingAccounts
        }
    }

    // Actual saved records count from local DB
    val savedCreditCardsCount = cards.size
    val savedBankAccountsCount = financialRecords.count { it.category == FinancialCategory.BANK_ACCOUNT }
    val savedWalletsCount = financialRecords.count { it.category == FinancialCategory.WALLET }
    val savedDepositsCount = financialRecords.count {
        it.category in listOf(
            FinancialCategory.FIXED_DEPOSIT,
            FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF,
            FinancialCategory.EPF,
            FinancialCategory.NPS,
            FinancialCategory.GOVT_SCHEME
        )
    }
    val savedInvestmentsCount = financialRecords.count {
        it.category in listOf(
            FinancialCategory.MUTUAL_FUND,
            FinancialCategory.STOCK_ETF,
            FinancialCategory.GOLD,
            FinancialCategory.SILVER
        )
    }
    val savedOtherCount = financialRecords.count {
        it.category in listOf(
            FinancialCategory.LOAN,
            FinancialCategory.PROPERTY,
            FinancialCategory.VEHICLE,
            FinancialCategory.INSURANCE,
            FinancialCategory.OTHER
        )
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

    // Kapture theme colors
    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val purplePrimary = MaterialTheme.colorScheme.primary
    val emeraldSuccess = Color(0xFF10B981)
    val amberWarning = Color(0xFFF59E0B)
    val roseDanger = MaterialTheme.colorScheme.error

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Financial Account Detection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "Discover and organize your financial accounts",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBgColor)
            )
        },
        containerColor = lightBgColor
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ==========================================
            // CARD 1: Detection Status Overview Card
            // ==========================================
            item {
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

                        // Status Info Grid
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
                                    onNavigate?.invoke(Screen.GmailSync.route)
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

                        // Action Buttons: Scan Now & View Scan History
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
                                border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = purplePrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan History", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // CARD: Transaction Detection Preferences
            // ==========================================
            item {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDE9FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = purplePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Transaction Detection Preferences",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = "Dedicated monitoring for Review Center",
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                            }
                        }

                        Text(
                            text = "Choose which financial activity Kapture monitors for Review. Reviews are dedicated exclusively to credit card and bank account transactions.",
                            fontSize = 12.5.sp,
                            color = textSecondary,
                            lineHeight = 17.sp
                        )

                        // Independent module toggles (Credit Card & Bank Account)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Credit Card Transactions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textPrimary)
                                Text("Spending, purchases, refunds, and bill payments", fontSize = 12.sp, color = textSecondary)
                            }
                            Switch(
                                checked = isCreditCardTxEnabled,
                                onCheckedChange = { enable ->
                                    AppHapticFeedback.performClick(view)
                                    viewModel.setCreditCardTxDetectionEnabled(enable)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = purplePrimary)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bank Account Transactions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textPrimary)
                                Text("Account debits, credits, transfers, UPI, and salary", fontSize = 12.sp, color = textSecondary)
                            }
                            Switch(
                                checked = isBankAccountTxEnabled,
                                onCheckedChange = { enable ->
                                    AppHapticFeedback.performClick(view)
                                    viewModel.setBankAccountTxDetectionEnabled(enable)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = purplePrimary)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = purplePrimary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = purplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Changing configuration will never delete previously saved transactions. Reviews are dedicated exclusively to credit card and bank account transactions.",
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                    color = textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // CARD 2: Financial Categories Overview (6 Module Cards)
            // ==========================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Financial Categories",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = textPrimary
                    )

                    // 1. Credit Cards (Strongest Visual Emphasis - Primary)
                    CategoryOverviewCard(
                        title = "Credit Cards",
                        savedCount = savedCreditCardsCount,
                        pendingCount = pendingCardsCount,
                        isPrimary = true,
                        icon = Icons.Outlined.CreditCard,
                        iconBgColor = Color(0xFFEDE9FE),
                        iconTint = purplePrimary,
                        onClick = {
                            onNavigate?.invoke(Screen.MyCards.route)
                        }
                    )

                    // 2. Bank Accounts
                    CategoryOverviewCard(
                        title = "Bank Accounts",
                        savedCount = savedBankAccountsCount,
                        pendingCount = pendingBanksCount,
                        icon = Icons.Outlined.AccountBalance,
                        iconBgColor = Color(0xFFE0F2FE),
                        iconTint = Color(0xFF0284C7),
                        onClick = {
                            onNavigate?.invoke(Screen.BankAccounts.route)
                        }
                    )

                    // 3. Wallets
                    CategoryOverviewCard(
                        title = "Wallets & Prepaid Cards",
                        savedCount = savedWalletsCount,
                        pendingCount = pendingWalletsCount,
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconBgColor = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        onClick = {
                            onNavigate?.invoke(Screen.WalletsModule.route)
                        }
                    )

                    // 4. Fixed Deposits & Government Schemes
                    CategoryOverviewCard(
                        title = "Fixed Deposits & Govt Schemes",
                        savedCount = savedDepositsCount,
                        pendingCount = pendingDepositsCount,
                        icon = Icons.Outlined.Savings,
                        iconBgColor = Color(0xFFDCFCE7),
                        iconTint = Color(0xFF16A34A),
                        onClick = {
                            onNavigate?.invoke(Screen.DepositsSchemesModule.route)
                        }
                    )

                    // 5. Investments & Gold
                    CategoryOverviewCard(
                        title = "Investments & Gold",
                        savedCount = savedInvestmentsCount,
                        pendingCount = pendingInvestmentsCount,
                        icon = Icons.Outlined.TrendingUp,
                        iconBgColor = Color(0xFFFAE8FF),
                        iconTint = Color(0xFFA855F7),
                        onClick = {
                            onNavigate?.invoke(Screen.InvestmentsGoldModule.route)
                        }
                    )

                    // 6. Other Assets & Liabilities
                    CategoryOverviewCard(
                        title = "Other Assets & Liabilities",
                        savedCount = savedOtherCount,
                        pendingCount = pendingOtherCount,
                        icon = Icons.Outlined.HomeWork,
                        iconBgColor = MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            onNavigate?.invoke(Screen.OtherAssetsLiabilitiesModule.route)
                        }
                    )
                }
            }

            // ==========================================
            // CARD 3: Recent Scans Overview Card
            // ==========================================
            if (scanHistory.isNotEmpty()) {
                item {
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Recent Scans",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = textPrimary
                                )
                                TextButton(
                                    onClick = { showAllHistoryDialog = true },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("View All", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = purplePrimary)
                                }
                            }

                            // Show up to 2 recent scans
                            scanHistory.take(2).forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                    onClick = {
                                        selectedHistoryItemForDetail = item
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = item.dateRangeLabel,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                    color = textPrimary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (item.status == FinancialScanStatus.COMPLETED) Color(0xFFECFDF5) else Color(0xFFFFFBEB)
                                                ) {
                                                    Text(
                                                        text = item.status.name,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (item.status == FinancialScanStatus.COMPLETED) emeraldSuccess else amberWarning,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${item.scannedCount} alerts checked • ${item.detectedCount} discovered",
                                                fontSize = 11.sp,
                                                color = textSecondary
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Details",
                                            tint = textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // SCAN COMPLETION SUMMARY BANNER (if finished recently)
            // ==========================================
            if (detectionState.status == FinancialScanStatus.COMPLETED && detectionState.summaryMessage.isNotBlank()) {
                item {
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
            }

            // ==========================================
            // CATEGORY-WISE REVIEW INBOX
            // ==========================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Candidates Awaiting Review",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "${pendingAccounts.size} total items to confirm or dismiss",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }

                        // Bulk Confirm All for Active Tab
                        if (filteredCandidates.isNotEmpty()) {
                            Button(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.bulkConfirmDetectedAccounts(filteredCandidates)
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = "Confirm All (${filteredCandidates.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 7 Category Tabs with Count Badges
                    val tabs = listOf(
                        "All" to pendingAccounts.size,
                        "Credit Cards" to pendingCardsCount,
                        "Bank Accounts" to pendingBanksCount,
                        "Wallets" to pendingWalletsCount,
                        "Fixed Deposits" to pendingDepositsCount,
                        "Investments" to pendingInvestmentsCount,
                        "Other Assets" to pendingOtherCount
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(tabs.indices.toList()) { index ->
                            val (tabName, count) = tabs[index]
                            val isSelected = selectedReviewTab == index
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    selectedReviewTab = index
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = tabName,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (count > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isSelected) purplePrimary else Color(0xFFCBD5E1)
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEDE9FE),
                                    selectedLabelColor = purplePrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) purplePrimary else Color(0xFFE2E8F0)
                                )
                            )
                        }
                    }
                }
            }

            // Review Items List
            if (filteredCandidates.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, cardBorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DoneAll,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "No Pending Discoveries",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "All detected accounts for this category have been reviewed, confirmed, or dismissed.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredCandidates, key = { it.id }) { candidate ->
                    CandidateReviewCard(
                        candidate = candidate,
                        onConfirm = {
                            AppHapticFeedback.performClick(view)
                            viewModel.confirmDetectedAccount(candidate)
                        },
                        onEdit = {
                            AppHapticFeedback.performClick(view)
                            accountToEdit = candidate
                        },
                        onDismiss = {
                            AppHapticFeedback.performClick(view)
                            viewModel.dismissDetectedAccount(candidate.id)
                        },
                        onViewContext = {
                            AppHapticFeedback.performClick(view)
                            accountSnippetToView = candidate
                        }
                    )
                }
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
                onNavigate?.invoke(Screen.GmailSync.route)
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
                onNavigate?.invoke(Screen.GmailSync.route)
            },
            onDismiss = { selectedHistoryItemForDetail = null }
        )
    }

    // 4. Edit Detected Account Dialog
    accountToEdit?.let { candidate ->
        EditDetectedAccountDialog(
            account = candidate,
            onDismiss = { accountToEdit = null },
            onSave = { updatedNickname, updatedLimitMinor, updatedStmtDay, updatedDueDay ->
                viewModel.updateDetectedAccount(
                    original = candidate,
                    updatedNickname = updatedNickname,
                    updatedLimitMinor = updatedLimitMinor,
                    updatedStatementDay = updatedStmtDay,
                    updatedDueDay = updatedDueDay
                )
            }
        )
    }

    // 5. Source Snippet / Context Dialog
    accountSnippetToView?.let { candidate ->
        Dialog(onDismissRequest = { accountSnippetToView = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Detection Evidence",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = textPrimary
                    )
                    Text(
                        text = "${candidate.bankName} • ${candidate.accountOrCardSuffix}",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    candidate.detectionReason?.let { reason ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = reason,
                                fontSize = 12.sp,
                                color = textPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = candidate.sampleSnippet.ifBlank { "Full alert text unavailable." },
                            fontSize = 12.sp,
                            color = Color(0xFF334155),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Button(
                        onClick = { accountSnippetToView = null },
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
private fun CategoryOverviewCard(
    title: String,
    savedCount: Int,
    pendingCount: Int,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrimary) Color(0xFFFAF5FF) else Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (isPrimary) Color(0xFFC084FC) else Color(0xFFE8E5F3)
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isPrimary) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "PRIMARY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$savedCount saved records",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pendingCount > 0) {
                        Text(
                            text = " • $pendingCount new",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun CandidateReviewCard(
    candidate: DetectedAccount,
    onConfirm: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
    onViewContext: () -> Unit
) {
    val purplePrimary = MaterialTheme.colorScheme.primary
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val emeraldSuccess = Color(0xFF10B981)
    val amberWarning = Color(0xFFF59E0B)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Logo, Name, Category Pill, Confidence Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialBankLogo(
                    bankName = candidate.bankName,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = candidate.suggestedNickname,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${candidate.bankName} • •••• ${candidate.accountOrCardSuffix}",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                // Confidence Badge
                val isHighConfidence = candidate.confidenceLevel.equals("High", ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isHighConfidence) Color(0xFFECFDF5) else Color(0xFFFFFBEB)
                ) {
                    Text(
                        text = "${candidate.confidenceLevel} Match",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isHighConfidence) emeraldSuccess else amberWarning,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            // Detection Reason Row
            candidate.detectionReason?.let { reason ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Why detected: $reason",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Financial Metrics Pill (e.g. Limit or Balance)
            val metricText = when (candidate.accountType) {
                DetectedAccountType.CREDIT_CARD -> candidate.creditLimitMinor?.let {
                    "Limit: ${CurrencyFormatter.format(it, "INR")}"
                } ?: "Card ending ${candidate.accountOrCardSuffix}"
                else -> candidate.currentBalanceMinor?.let {
                    "Balance: ${CurrencyFormatter.format(it, "INR")}"
                } ?: "Account ending ${candidate.accountOrCardSuffix}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metricText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = purplePrimary
                )

                TextButton(
                    onClick = onViewContext,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("View Snippet", fontSize = 11.sp, color = textSecondary)
                }
            }

            HorizontalDivider(color = Color(0xFFF1F0F8))

            // Action Buttons: Confirm, Edit, Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Confirm", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = textSecondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, color = textPrimary)
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dismiss", fontSize = 12.sp)
                }
            }
        }
    }
}
