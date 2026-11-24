package com.creditcardmanager.app.ui.screens.finance

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanConfigurationBottomSheet(
    onDismissRequest: () -> Unit,
    onStartScan: (
        scanType: FinancialScanType,
        startDate: Long?,
        endDate: Long?,
        includeCreditCards: Boolean,
        includeBankAccounts: Boolean,
        includeWallets: Boolean,
        includeDeposits: Boolean,
        includeInvestments: Boolean,
        includeOther: Boolean
    ) -> Unit,
    onNavigateToSettings: (() -> Unit)? = null,
    isGmailConnected: Boolean = false,
    defaultIncludeCreditCards: Boolean = true,
    defaultIncludeBankAccounts: Boolean = true,
    defaultIncludeWallets: Boolean = true,
    defaultIncludeDeposits: Boolean = true,
    defaultIncludeInvestments: Boolean = true,
    defaultIncludeOther: Boolean = true,
    lockedCategory: FinancialCategory? = null,
    sheetTitle: String? = null,
    sheetSubtitle: String? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val purplePrimary = Color(0xFF8B5CF6)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val emeraldSuccess = Color(0xFF10B981)
    val amberWarning = Color(0xFFF59E0B)

    // Permission states
    var isSmsPermissionGranted by remember {
        mutableStateOf(PlatformPermissionManager.isSmsReadGranted(context))
    }
    val isNotificationGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isSmsPermissionGranted = isGranted
    }

    val isCreditCardOnly = lockedCategory == FinancialCategory.CREDIT_CARD
    val isBankOnly = lockedCategory == FinancialCategory.BANK_ACCOUNT
    val isWalletOnly = lockedCategory == FinancialCategory.WALLET
    val isDepositOnly = lockedCategory == FinancialCategory.FIXED_DEPOSIT
    val isInvestmentOnly = lockedCategory == FinancialCategory.MUTUAL_FUND ||
            lockedCategory == FinancialCategory.STOCK_ETF ||
            lockedCategory == FinancialCategory.GOLD ||
            lockedCategory == FinancialCategory.SILVER
    val isOtherOnly = lockedCategory == FinancialCategory.LOAN ||
            lockedCategory == FinancialCategory.INSURANCE ||
            lockedCategory == FinancialCategory.OTHER ||
            lockedCategory == FinancialCategory.PROPERTY ||
            lockedCategory == FinancialCategory.VEHICLE
    val isCategoryLocked = isCreditCardOnly || isBankOnly || isWalletOnly || isDepositOnly || isInvestmentOnly || isOtherOnly

    // Category Multi-Select State
    var includeCreditCards by remember { mutableStateOf(if (isCreditCardOnly) true else if (isCategoryLocked) false else defaultIncludeCreditCards) }
    var includeBankAccounts by remember { mutableStateOf(if (isBankOnly) true else if (isCategoryLocked) false else defaultIncludeBankAccounts) }
    var includeWallets by remember { mutableStateOf(if (isWalletOnly) true else if (isCategoryLocked) false else defaultIncludeWallets) }
    var includeDeposits by remember { mutableStateOf(if (isDepositOnly) true else if (isCategoryLocked) false else defaultIncludeDeposits) }
    var includeInvestments by remember { mutableStateOf(if (isInvestmentOnly) true else if (isCategoryLocked) false else defaultIncludeInvestments) }
    var includeOther by remember { mutableStateOf(if (isOtherOnly) true else if (isCategoryLocked) false else defaultIncludeOther) }

    val anyCategorySelected = isCategoryLocked || includeCreditCards || includeBankAccounts || includeWallets ||
            includeDeposits || includeInvestments || includeOther

    // Custom Range State
    var showCustomRangeDialog by remember { mutableStateOf(false) }

    fun triggerScan(daysBack: Int) {
        AppHapticFeedback.performClick(view)
        if (!isSmsPermissionGranted) {
            smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
            return
        }

        val now = System.currentTimeMillis()
        val (scanType, startMillis, endMillis) = when (daysBack) {
            0 -> Triple(FinancialScanType.ALL_TIME, null, null)
            30 -> Triple(FinancialScanType.PRESET_30_DAYS, now - 30L * 86400000L, now)
            90 -> Triple(FinancialScanType.PRESET_90_DAYS, now - 90L * 86400000L, now)
            180 -> Triple(FinancialScanType.PRESET_180_DAYS, now - 180L * 86400000L, now)
            365 -> Triple(FinancialScanType.CUSTOM_RANGE, now - 365L * 86400000L, now)
            else -> Triple(FinancialScanType.CUSTOM_RANGE, now - daysBack.toLong() * 86400000L, now)
        }

        if (isCreditCardOnly) {
            onStartScan(scanType, startMillis, endMillis, true, false, false, false, false, false)
        } else if (isBankOnly) {
            onStartScan(scanType, startMillis, endMillis, false, true, false, false, false, false)
        } else if (isWalletOnly) {
            onStartScan(scanType, startMillis, endMillis, false, false, true, false, false, false)
        } else if (isDepositOnly) {
            onStartScan(scanType, startMillis, endMillis, false, false, false, true, false, false)
        } else if (isInvestmentOnly) {
            onStartScan(scanType, startMillis, endMillis, false, false, false, false, true, false)
        } else if (isOtherOnly) {
            onStartScan(scanType, startMillis, endMillis, false, false, false, false, false, true)
        } else {
            onStartScan(
                scanType,
                startMillis,
                endMillis,
                if (anyCategorySelected) includeCreditCards else true,
                if (anyCategorySelected) includeBankAccounts else true,
                if (anyCategorySelected) includeWallets else true,
                if (anyCategorySelected) includeDeposits else true,
                if (anyCategorySelected) includeInvestments else true,
                if (anyCategorySelected) includeOther else true
            )
        }
        onDismissRequest()
    }

    fun triggerDateRangeScan(startDate: LocalDate, endDate: LocalDate) {
        AppHapticFeedback.performClick(view)
        if (!isSmsPermissionGranted) {
            smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
            return
        }

        val sMillis = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val eMillis = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

        if (isCreditCardOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, true, false, false, false, false, false)
        } else if (isBankOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, false, true, false, false, false, false)
        } else if (isWalletOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, false, false, true, false, false, false)
        } else if (isDepositOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, false, false, false, true, false, false)
        } else if (isInvestmentOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, false, false, false, false, true, false)
        } else if (isOtherOnly) {
            onStartScan(FinancialScanType.CUSTOM_RANGE, sMillis, eMillis, false, false, false, false, false, true)
        } else {
            onStartScan(
                FinancialScanType.CUSTOM_RANGE,
                sMillis,
                eMillis,
                if (anyCategorySelected) includeCreditCards else true,
                if (anyCategorySelected) includeBankAccounts else true,
                if (anyCategorySelected) includeWallets else true,
                if (anyCategorySelected) includeDeposits else true,
                if (anyCategorySelected) includeInvestments else true,
                if (anyCategorySelected) includeOther else true
            )
        }
        onDismissRequest()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Icon, Title, and Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEDE9FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Radar,
                            contentDescription = null,
                            tint = purplePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = sheetTitle ?: when {
                                isCreditCardOnly -> "Discover Credit Cards"
                                isOtherOnly -> "Discover Loans & Insurance"
                                isInvestmentOnly -> "Discover Investments & Holdings"
                                isDepositOnly -> "Discover Deposits & Govt Schemes"
                                isWalletOnly -> "Discover Digital Wallets"
                                isBankOnly -> "Discover Bank Accounts"
                                else -> "Discover Financial Accounts"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = sheetSubtitle ?: when {
                                isCreditCardOnly -> "Tap a period to discover credit cards and statement alerts"
                                isOtherOnly -> "Tap a period to discover loan EMI & insurance premium alerts"
                                isInvestmentOnly -> "Tap a period to discover mutual funds, SIPs & demat holdings"
                                isDepositOnly -> "Tap a period to discover term deposits and scheme statements"
                                isWalletOnly -> "Tap a period to discover wallet balances and top-ups from alerts"
                                isBankOnly -> "Tap a period to discover accounts from your banking alerts"
                                else -> "Tap a period to discover accounts from your alerts"
                            },
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isCreditCardOnly) {
                val cardCyan = Color(0xFF0284C7)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cardCyan.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, cardCyan.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreditCard,
                            contentDescription = null,
                            tint = cardCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Credit Cards & Statement Cycles Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cardCyan
                        )
                    }
                }
            } else if (isOtherOnly) {
                val roseColor = Color(0xFFE11D48)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = roseColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, roseColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = roseColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Loans, Insurance & Other Liabilities Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = roseColor
                        )
                    }
                }
            } else if (isInvestmentOnly) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = purplePrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = purplePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Mutual Funds, Stocks, ETFs & Gold Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = purplePrimary
                        )
                    }
                }
            } else if (isDepositOnly) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = emeraldSuccess.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, emeraldSuccess.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = emeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Term Deposits & Govt Schemes Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = emeraldSuccess
                        )
                    }
                }
            } else if (isWalletOnly) {
                val walletCyan = Color(0xFF0284C7)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = walletCyan.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, walletCyan.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = walletCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Digital Wallets & Top-Up Alerts Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = walletCyan
                        )
                    }
                }
            } else if (isBankOnly) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = purplePrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalance,
                            contentDescription = null,
                            tint = purplePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scope: Bank Accounts & Banking Transactions Only",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = purplePrimary
                        )
                    }
                }
            } else {
                // Category Filter Pills (Horizontal Scrollable, Modern & Fast)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Categories to include:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary
                        )

                        val allSelected = includeCreditCards && includeBankAccounts && includeWallets &&
                                includeDeposits && includeInvestments && includeOther

                        Text(
                            text = if (allSelected) "All Selected" else "Tap chips to filter",
                            fontSize = 11.sp,
                            color = if (allSelected) purplePrimary else textSecondary,
                            fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ModernCategoryChip(
                            label = "Credit Cards",
                            isSelected = includeCreditCards,
                            isPrimary = true,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeCreditCards = !includeCreditCards
                            }
                        )
                        ModernCategoryChip(
                            label = "Bank Accounts",
                            isSelected = includeBankAccounts,
                            isPrimary = false,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeBankAccounts = !includeBankAccounts
                            }
                        )
                        ModernCategoryChip(
                            label = "Wallets",
                            isSelected = includeWallets,
                            isPrimary = false,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeWallets = !includeWallets
                            }
                        )
                        ModernCategoryChip(
                            label = "Fixed Deposits",
                            isSelected = includeDeposits,
                            isPrimary = false,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeDeposits = !includeDeposits
                            }
                        )
                        ModernCategoryChip(
                            label = "Investments",
                            isSelected = includeInvestments,
                            isPrimary = false,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeInvestments = !includeInvestments
                            }
                        )
                        ModernCategoryChip(
                            label = "Loans & Other",
                            isSelected = includeOther,
                            isPrimary = false,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                includeOther = !includeOther
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // 1-Tap Period Action List (Clean, Instant, Intuitive)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Option 1: Last 6 Months (RECOMMENDED)
                OneTapPeriodCard(
                    icon = Icons.Default.AccessTime,
                    iconBg = Color(0xFFF3E8FF),
                    iconTint = purplePrimary,
                    title = "Last 6 months",
                    badge = "RECOMMENDED",
                    subtitle = when {
                        isCreditCardOnly -> "Scan past 180 days • Discovers active credit cards, limits & statements"
                        isOtherOnly -> "Scan past 180 days • Discovers active loans, EMI deductions & insurance policies"
                        isInvestmentOnly -> "Scan past 180 days • Discovers active SIPs, Demat statements & gold purchases"
                        isDepositOnly -> "Scan past 180 days • Discovers active term deposits & scheme statements"
                        isWalletOnly -> "Scan past 180 days • Discovers active wallets, balances & top-ups"
                        isBankOnly -> "Scan past 180 days • Discovers active bank accounts, balances & deposits"
                        else -> "Scan past 180 days • Discovers all active cards & accounts"
                    },
                    onClick = { triggerScan(180) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                // Option 2: Last 3 Months (90 Days)
                OneTapPeriodCard(
                    icon = Icons.Default.CalendarToday,
                    iconBg = Color(0xFFEFF6FF),
                    iconTint = Color(0xFF3B82F6),
                    title = "Last 3 months",
                    badge = null,
                    subtitle = when {
                        isCreditCardOnly -> "Scan past 90 days of credit card statements & alerts"
                        isOtherOnly -> "Scan past 90 days of loan EMI alerts & insurance notices"
                        isInvestmentOnly -> "Scan past 90 days of SIP alerts, allotment notices & purchases"
                        isDepositOnly -> "Scan past 90 days of deposit confirmations & alerts"
                        isWalletOnly -> "Scan past 90 days of wallet top-ups & alerts"
                        else -> "Scan past 90 days of banking statements & alerts"
                    },
                    onClick = { triggerScan(90) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                // Option 3: Last 1 Month (30 Days)
                OneTapPeriodCard(
                    icon = Icons.Default.CalendarViewMonth,
                    iconBg = Color(0xFFECFDF5),
                    iconTint = Color(0xFF10B981),
                    title = "Last 1 month",
                    badge = null,
                    subtitle = when {
                        isCreditCardOnly -> "Fast scan of credit card messages from the past 30 days"
                        isOtherOnly -> "Fast scan of recent loan & insurance alerts from the past 30 days"
                        isInvestmentOnly -> "Fast scan of recent investment alerts from the past 30 days"
                        isDepositOnly -> "Fast scan of deposit booking alerts from the past 30 days"
                        isWalletOnly -> "Fast scan of wallet messages from the past 30 days"
                        else -> "Fast scan of messages from the past 30 days"
                    },
                    onClick = { triggerScan(30) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                // Option 4: All Time
                OneTapPeriodCard(
                    icon = Icons.Default.AllInclusive,
                    iconBg = Color(0xFFFAF5FF),
                    iconTint = Color(0xFF9333EA),
                    title = "All time",
                    badge = null,
                    subtitle = when {
                        isCreditCardOnly -> "Comprehensive scan across all historical credit card alerts"
                        isOtherOnly -> "Comprehensive scan across all historical loan & insurance alerts"
                        isInvestmentOnly -> "Comprehensive scan across all historical investment & demat alerts"
                        isDepositOnly -> "Comprehensive scan across all historical deposit & scheme alerts"
                        isWalletOnly -> "Comprehensive scan across all historical wallet alerts"
                        isBankOnly -> "Comprehensive scan across all historical banking alerts"
                        else -> "Comprehensive scan across all historical messages in inbox"
                    },
                    onClick = { triggerScan(0) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                // Option 5: Custom Range
                OneTapPeriodCard(
                    icon = Icons.Default.Tune,
                    iconBg = Color(0xFFFFFBEB),
                    iconTint = Color(0xFFD97706),
                    title = "Custom date range",
                    badge = null,
                    subtitle = "Specify custom dates or number of days to scan",
                    onClick = {
                        AppHapticFeedback.performClick(view)
                        showCustomRangeDialog = true
                    }
                )
            }

            // Trust & Readiness Footer
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSmsPermissionGranted && isGmailConnected) emeraldSuccess else amberWarning)
                        )
                        Text(
                            text = "SMS ${if (isSmsPermissionGranted) "✓" else "✕"} • Notif ${if (isNotificationGranted) "✓" else "✕"} • Gmail ${if (isGmailConnected) "✓" else "✕"}",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }

                    if (!isSmsPermissionGranted) {
                        Text(
                            text = "Authorize SMS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = purplePrimary,
                            modifier = Modifier.clickable {
                                smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                            }
                        )
                    } else if (!isGmailConnected && onNavigateToSettings != null) {
                        Text(
                            text = "Connect Gmail",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = purplePrimary,
                            modifier = Modifier.clickable {
                                onDismissRequest()
                                onNavigateToSettings()
                            }
                        )
                    } else {
                        Text(
                            text = "Ready",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldSuccess
                        )
                    }
                }
            }
        }
    }

    if (showCustomRangeDialog) {
        CustomDateRangeDialog(
            onDismissRequest = { showCustomRangeDialog = false },
            onConfirm = { startDate, endDate ->
                showCustomRangeDialog = false
                triggerDateRangeScan(startDate, endDate)
            }
        )
    }
}

@Composable
private fun ModernCategoryChip(
    label: String,
    isSelected: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val purplePrimary = Color(0xFF8B5CF6)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Color(0xFFEDE9FE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (isSelected) purplePrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) purplePrimary else Color(0xFF94A3B8))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) purplePrimary else MaterialTheme.colorScheme.onSurface
            )
            if (isPrimary && isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "★",
                    fontSize = 10.sp,
                    color = purplePrimary
                )
            }
        }
    }
}

@Composable
private fun OneTapPeriodCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    badge: String?,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFEDE9FE)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8B5CF6),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDateRangeDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (startDate: LocalDate, endDate: LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }
    var startDate by remember { mutableStateOf(today.minusMonths(3)) }
    var endDate by remember { mutableStateOf(today) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val purplePrimary = Color(0xFF8B5CF6)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM yyyy") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(Icons.Default.DateRange, contentDescription = null, tint = purplePrimary, modifier = Modifier.size(28.dp))
        },
        title = {
            Text(text = "Select Date Range", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Choose the start and end dates to scan for financial alerts & account statements:",
                    fontSize = 12.5.sp,
                    color = textSecondary,
                    lineHeight = 16.sp
                )

                // Start Date & End Date Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Start Date Card
                    Surface(
                        onClick = { showStartDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEDE9FE).copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("START DATE", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = purplePrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = purplePrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = startDate.format(dateFormatter),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                            }
                        }
                    }

                    // End Date Card
                    Surface(
                        onClick = { showEndDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEDE9FE).copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("END DATE", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = purplePrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = purplePrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = endDate.format(dateFormatter),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 11.5.sp,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Quick Presets
                Text(
                    text = "Quick Presets:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "30 Days" to 30L,
                        "60 Days" to 60L,
                        "90 Days" to 90L,
                        "6 Months" to 180L,
                        "1 Year" to 365L
                    ).forEach { (label, days) ->
                        val isPresetActive = startDate == today.minusDays(days) && endDate == today
                        Surface(
                            onClick = {
                                startDate = today.minusDays(days)
                                endDate = today
                                errorMessage = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPresetActive) Color(0xFFEDE9FE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (isPresetActive) purplePrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isPresetActive) purplePrimary else textPrimary,
                                modifier = Modifier.padding(vertical = 7.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (startDate.isAfter(endDate)) {
                        errorMessage = "Start date cannot be after end date."
                        return@Button
                    }
                    if (startDate.isAfter(today)) {
                        errorMessage = "Start date cannot be in the future."
                        return@Button
                    }
                    onConfirm(startDate, endDate)
                },
                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Start Scan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel", color = textSecondary)
            }
        }
    )

    // Material 3 DatePickerDialog for Start Date
    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        startDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        errorMessage = null
                    }
                    showStartDatePicker = false
                }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = purplePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel", color = textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Material 3 DatePickerDialog for End Date
    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = endDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        endDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        errorMessage = null
                    }
                    showEndDatePicker = false
                }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = purplePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel", color = textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

