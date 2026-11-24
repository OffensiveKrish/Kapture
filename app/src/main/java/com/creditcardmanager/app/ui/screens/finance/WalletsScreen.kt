package com.creditcardmanager.app.ui.screens.finance

import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.DetectedFinancialAccountRow
import com.creditcardmanager.app.ui.components.KaptureBottomSheet
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID

private val SUPPORTED_WALLET_PROVIDERS = listOf(
    "Paytm",
    "Amazon Pay",
    "PhonePe",
    "MobiKwik",
    "Airtel Money",
    "JioPay",
    "Freecharge",
    "Ola Money",
    "Other Wallet"
)

private val WALLET_TYPE_OPTIONS = listOf(
    "Prepaid Wallet",
    "UPI-Linked Wallet",
    "Closed Merchant Wallet",
    "Transit / Gift Wallet"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isGmailConnected = userProfile != null && (userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope())
    val detectionState by viewModel.financialDetectionState.collectAsState()
    val isScanning = detectionState.status == FinancialScanStatus.SCANNING
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()

    // Persistent Filter: Wallets only
    val wallets = remember(activeRecords) {
        activeRecords.filter { it.category == FinancialCategory.WALLET }
    }

    val detectedWallets = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType == DetectedAccountType.WALLET &&
            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)
        }
    }

    val totalWalletBalanceMinor = remember(wallets) {
        wallets.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
    }

    var recordToDelete by remember { mutableStateOf<FinancialRecord?>(null) }
    var accountToEdit by remember { mutableStateOf<FinancialRecord?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showScanPopup by remember { mutableStateOf(false) }

    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val walletCyan = Color(0xFF0284C7)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Wallets",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "Discover and manage supported digital wallets",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. TOTAL WALLET BALANCE CARD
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
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "TOTAL WALLET BALANCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = walletCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(totalWalletBalanceMinor, currency.symbol, currency.code),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${wallets.count { !it.isArchived }} digital ${if (wallets.count { !it.isArchived } == 1) "wallet" else "wallets"} linked",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    showScanPopup = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = walletCyan),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Radar,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Discover Wallets",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, FinancialCategory.WALLET.name))
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = walletCyan
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Manually",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = walletCyan,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 2. SUPPORTED WALLETS & AUTO-DETECTION BANNER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE).copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, walletCyan.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = walletCyan,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Supported Wallets & Auto-Detection",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Automatic detection tracks Paytm and Amazon Pay wallet balances from official SMS transaction alerts. PhonePe and other digital wallet products can be managed via manual entry.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // 2.5 DETECTED DIGITAL WALLETS (In-category discovery review)
            if (detectedWallets.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DETECTED DIGITAL WALLETS (${detectedWallets.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = walletCyan
                            )
                            TextButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.bulkConfirmDetectedAccounts(detectedWallets)
                                    Toast.makeText(context, "${detectedWallets.size} wallets added", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "Confirm All",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = walletCyan
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            border = BorderStroke(1.dp, walletCyan.copy(alpha = 0.25f))
                        ) {
                            Column {
                                detectedWallets.forEachIndexed { index, detected ->
                                    DetectedFinancialAccountRow(
                                        detected = detected,
                                        categoryIcon = Icons.Outlined.AccountBalanceWallet,
                                        accentColor = walletCyan,
                                        currencySymbol = currency.symbol,
                                        currencyCode = currency.code,
                                        onConfirm = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.confirmDetectedAccount(detected)
                                            Toast.makeText(context, "${detected.suggestedNickname} added to wallets", Toast.LENGTH_SHORT).show()
                                        },
                                        onDismiss = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.dismissDetectedAccount(detected.id)
                                        }
                                    )
                                    if (index < detectedWallets.size - 1) {
                                        HorizontalDivider(color = cardBorderColor.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. WALLETS LIST OR EMPTY STATE
            if (wallets.isEmpty()) {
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
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = walletCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "No Wallets Discovered Yet",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "Add your Paytm, Amazon Pay, PhonePe, or other digital wallet balances manually, or scan SMS alerts to detect wallet top-ups using the options above.",
                                fontSize = 13.sp,
                                color = textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                items(wallets, key = { it.id }) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(record.id, record.category.name))
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = walletCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = record.accountName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = textPrimary
                                    )
                                    if (record.isArchived) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "Inactive",
                                                fontSize = 10.sp,
                                                color = textSecondary,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = listOfNotNull(
                                        record.institutionOrIssuer.ifBlank { null },
                                        record.accountNumberMasked?.ifBlank { null }
                                    ).joinToString(" • "),
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Distinction: Manually Added vs Auto-detected
                                    if (record.source == FinancialRecordSource.MANUAL) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "Manually Added",
                                                fontSize = 10.sp,
                                                color = textSecondary,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFF10B981).copy(alpha = 0.12f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "SMS Detected",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF10B981),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(record.displayBalanceMinor, currency.symbol, currency.code),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    IconButton(
                                        onClick = {
                                            AppHapticFeedback.performClick(view)
                                            onNavigate(Screen.AddEditFinancialRecord.createRoute(record.id, record.category.name))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            AppHapticFeedback.performClick(view)
                                            recordToDelete = record
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(16.dp)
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

    // ==========================================
    // DEDICATED ADD / EDIT WALLET BOTTOM SHEET
    // ==========================================
    if (showAddDialog) {
        AddEditWalletBottomSheet(
            walletToEdit = accountToEdit,
            existingWallets = wallets,
            currencySymbol = currency.symbol,
            currencyCode = currency.code,
            onDismissRequest = {
                showAddDialog = false
                accountToEdit = null
            },
            onDiscoverClick = {
                showAddDialog = false
                accountToEdit = null
                showScanPopup = true
            },
            onSave = { updatedRecord ->
                viewModel.saveFinancialRecord(updatedRecord)
                showAddDialog = false
                accountToEdit = null
                val msg = if (accountToEdit != null) "Wallet updated" else "Wallet added"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Remove Confirmation Bottom Sheet
    if (recordToDelete != null) {
        val rec = recordToDelete!!
        KaptureConfirmationSheet(
            title = "Remove Wallet?",
            message = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your wallets? You can restore it later from Previously Removed.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Delete,
            onConfirm = {
                viewModel.deleteFinancialRecord(rec.id)
                recordToDelete = null
                Toast.makeText(context, "Wallet removed", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { recordToDelete = null }
        )
    }

    // Wallet Discovery Bottom Sheet (Strict Wallet Scope)
    if (showScanPopup) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanPopup = false },
            isGmailConnected = isGmailConnected,
            lockedCategory = FinancialCategory.WALLET,
            sheetTitle = "Discover Digital Wallets",
            sheetSubtitle = "Tap a period to discover wallet balances and top-ups from alerts",
            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = false,
                    includeBankAccounts = false,
                    includeWallets = true,
                    includeDeposits = false,
                    includeInvestments = false,
                    includeOther = false,
                    isGmailConnected = isGmailConnected
                )
                showScanPopup = false
                Toast.makeText(context, "Scanning digital wallet alerts...", Toast.LENGTH_SHORT).show()
            },
            onNavigateToSettings = {
                showScanPopup = false
                onNavigate(Screen.GmailSync.route)
            }
        )
    }

    if (isScanning) {
        LiveScanProgressBottomSheet(
            state = detectionState,
            onCancel = {
                viewModel.cancelFinancialDetectionScan()
            }
        )
    }
}

/**
 * Dedicated, professional Add / Edit Wallet Bottom Sheet.
 * Satisfies all field requirements, inline validation, and duplicate wallet prevention.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWalletBottomSheet(
    walletToEdit: FinancialRecord?,
    existingWallets: List<FinancialRecord>,
    currencySymbol: String,
    currencyCode: String,
    onDismissRequest: () -> Unit,
    onDiscoverClick: () -> Unit,
    onSave: (FinancialRecord) -> Unit
) {
    val isEditing = walletToEdit != null
    var selectedProvider by remember { mutableStateOf(walletToEdit?.institutionOrIssuer ?: "Paytm") }
    var customProviderName by remember { mutableStateOf("") }
    var walletNameInput by remember { mutableStateOf(walletToEdit?.accountName ?: "") }
    var mobileInput by remember {
        mutableStateOf(
            walletToEdit?.accountNumberMasked?.replace(Regex("[^0-9]"), "") ?: ""
        )
    }
    var isMobileMasked by remember { mutableStateOf(true) }
    var walletType by remember {
        mutableStateOf(
            walletToEdit?.notes?.let { note ->
                Regex("""Type:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: "Prepaid Wallet"
        )
    }
    var autoDetectionEnabled by remember {
        mutableStateOf(
            walletToEdit?.notes?.let { note ->
                Regex("""AutoDetect:\s*(true|false)""").find(note)?.groupValues?.get(1)?.toBoolean()
            } ?: true
        )
    }
    var balanceInput by remember {
        mutableStateOf(
            walletToEdit?.let {
                if (it.currentBalanceMinor > 0L) (it.currentBalanceMinor / 100.0).toString() else ""
            } ?: ""
        )
    }

    // Dropdown state
    var isProviderDropdownExpanded by remember { mutableStateOf(false) }
    var providerSearchQuery by remember { mutableStateOf(walletToEdit?.institutionOrIssuer ?: "Paytm") }

    // Validation & Error state
    var providerError by remember { mutableStateOf<String?>(null) }
    var duplicateError by remember { mutableStateOf<String?>(null) }

    val filteredProviders = remember(providerSearchQuery) {
        if (providerSearchQuery.isBlank()) {
            SUPPORTED_WALLET_PROVIDERS
        } else {
            val matches = SUPPORTED_WALLET_PROVIDERS.filter {
                it.contains(providerSearchQuery, ignoreCase = true)
            }
            if (matches.isEmpty()) listOf("Other Wallet") else matches
        }
    }

    val walletCyan = Color(0xFF0284C7)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    KaptureBottomSheet(
        onDismissRequest = onDismissRequest,
        title = if (isEditing) "Edit Digital Wallet" else "Add Digital Wallet",
        subtitle = if (isEditing) "Update your wallet details and preferences" else "Register a digital wallet or discover from SMS top-up alerts"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Discovery Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = walletCyan.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, walletCyan.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Radar,
                            contentDescription = null,
                            tint = walletCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Auto-detect wallet top-ups from SMS?",
                            fontSize = 12.sp,
                            color = textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    TextButton(
                        onClick = onDiscoverClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Discover",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = walletCyan
                        )
                    }
                }
            }

            // 1. WALLET PROVIDER (Searchable dropdown with supported providers)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Wallet Provider *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                ExposedDropdownMenuBox(
                    expanded = isProviderDropdownExpanded,
                    onExpandedChange = { isProviderDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = providerSearchQuery,
                        onValueChange = {
                            providerSearchQuery = it
                            selectedProvider = it
                            providerError = null
                            duplicateError = null
                            isProviderDropdownExpanded = true
                        },
                        placeholder = { Text("Select or search wallet provider (e.g. Paytm, Amazon Pay)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = walletCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isProviderDropdownExpanded)
                        },
                        isError = providerError != null
                    )

                    ExposedDropdownMenu(
                        expanded = isProviderDropdownExpanded,
                        onDismissRequest = { isProviderDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 240.dp)
                    ) {
                        filteredProviders.forEach { providerOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(text = providerOption, fontSize = 14.sp)
                                },
                                onClick = {
                                    selectedProvider = providerOption
                                    providerSearchQuery = providerOption
                                    if (walletNameInput.isBlank() || walletNameInput.endsWith("Wallet")) {
                                        walletNameInput = if (providerOption == "Other Wallet") "My Wallet" else "$providerOption Wallet"
                                    }
                                    isProviderDropdownExpanded = false
                                    providerError = null
                                    duplicateError = null
                                }
                            )
                        }
                    }
                }
                if (selectedProvider == "Other Wallet") {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customProviderName,
                        onValueChange = {
                            customProviderName = it
                            providerError = null
                            duplicateError = null
                        },
                        label = { Text("Enter Custom Wallet Service") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                providerError?.let {
                    Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            // 2. WALLET NAME (Optional custom name, such as Personal Wallet)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = walletNameInput,
                    onValueChange = { walletNameInput = it },
                    label = { Text("Wallet Name (Optional)") },
                    placeholder = { Text("e.g. Personal Wallet, Amazon Pay Balance, Transit Wallet") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                // Quick preset pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val presets = listOf("Personal Wallet", "Daily Spends", "Transit & Commute", "Shopping Balance")
                    items(presets) { preset ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable { walletNameInput = preset }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.sp,
                                color = textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 3. REGISTERED MOBILE NUMBER (Optional and masked where displayed)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = mobileInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 10) {
                            mobileInput = input
                            duplicateError = null
                        }
                    },
                    label = { Text("Linked Mobile Number (Optional)") },
                    placeholder = { Text("e.g. 9876543210") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    visualTransformation = if (isMobileMasked) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = {
                        IconButton(onClick = { isMobileMasked = !isMobileMasked }) {
                            Icon(
                                imageVector = if (isMobileMasked) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isMobileMasked) "Show phone number" else "Mask phone number",
                                tint = textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                Text(
                    text = "Masked by default. Kapture displays only the last 4 digits (•••• ${mobileInput.takeLast(4).ifBlank { "XXXX" }}) for privacy.",
                    fontSize = 11.sp,
                    color = textSecondary
                )
            }

            // 4. CURRENT BALANCE (Optional manual entry)
            OutlinedTextField(
                value = balanceInput,
                onValueChange = { balanceInput = it },
                label = { Text("Current Wallet Balance ($currencySymbol $currencyCode)") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = {
                    Text(
                        text = currencySymbol,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = walletCyan
                    )
                }
            )

            // 5. WALLET TYPE (Categorize supported digital wallets)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Wallet Type",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WALLET_TYPE_OPTIONS.take(2).forEach { typeOption ->
                        val isSelected = walletType == typeOption
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) walletCyan else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) walletCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { walletType = typeOption }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = typeOption,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else textPrimary
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WALLET_TYPE_OPTIONS.drop(2).forEach { typeOption ->
                        val isSelected = walletType == typeOption
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) walletCyan else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) walletCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { walletType = typeOption }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = typeOption,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 6. DETECTION PREFERENCE (Enable or disable automatic detection where supported)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (autoDetectionEnabled) "Automatic Detection Active" else "Manual Tracking Only",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                        Text(
                            text = if (autoDetectionEnabled) "Parses wallet top-ups and balances from incoming alerts" else "Wallet balance is updated solely via manual entry",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                    Switch(
                        checked = autoDetectionEnabled,
                        onCheckedChange = { autoDetectionEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = walletCyan
                        )
                    )
                }
            }

            // DUPLICATE WALLET WARNING
            AnimatedVisibility(visible = duplicateError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = duplicateError ?: "",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // ZERO CREDENTIALS PRIVACY NOTICE
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Emerald500,
                        modifier = Modifier.size(14.dp).padding(top = 2.dp)
                    )
                    Text(
                        text = "Zero Credentials Required: Kapture never asks for your wallet passwords, MPINs, or OTPs. All wallet data is kept securely on your device.",
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ACTION BUTTONS: Save Wallet, Cancel, Discover Wallets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val finalProvider = if (selectedProvider == "Other Wallet") customProviderName.trim() else selectedProvider.trim()
                        if (finalProvider.isBlank()) {
                            providerError = "Please select or enter your wallet provider"
                            return@Button
                        }

                        val last4 = if (mobileInput.length >= 4) mobileInput.takeLast(4) else mobileInput.trim()

                        // Prevent duplicate wallet creation
                        val duplicate = existingWallets.firstOrNull { existing ->
                            existing.id != walletToEdit?.id &&
                            existing.institutionOrIssuer.equals(finalProvider, ignoreCase = true) &&
                            last4.isNotEmpty() &&
                            existing.accountNumberMasked?.endsWith(last4) == true
                        }
                        if (duplicate != null) {
                            duplicateError = "A wallet for $finalProvider ending in $last4 already exists."
                            return@Button
                        }

                        val balMinor = CurrencyFormatter.parseToMinor(balanceInput)
                        val constructedName = when {
                            walletNameInput.isNotBlank() -> walletNameInput.trim()
                            else -> "$finalProvider Wallet"
                        }

                        val notesMeta = buildString {
                            append("Type: $walletType")
                            append(" | AutoDetect: $autoDetectionEnabled")
                            if (mobileInput.isNotBlank()) {
                                append(" | LinkedMobile: •••• $last4")
                            }
                        }

                        val record = walletToEdit?.copy(
                            institutionOrIssuer = finalProvider,
                            accountName = constructedName,
                            accountNumberMasked = if (last4.isNotEmpty()) "•••• $last4" else null,
                            currentBalanceMinor = balMinor,
                            currencyCode = currencyCode,
                            notes = notesMeta,
                            lastUpdatedTimestamp = System.currentTimeMillis()
                        ) ?: FinancialRecord(
                            id = UUID.randomUUID().toString(),
                            category = FinancialCategory.WALLET,
                            institutionOrIssuer = finalProvider,
                            accountName = constructedName,
                            accountNumberMasked = if (last4.isNotEmpty()) "•••• $last4" else null,
                            currentBalanceMinor = balMinor,
                            currencyCode = currencyCode,
                            isAsset = true,
                            isLiquid = true,
                            source = FinancialRecordSource.MANUAL,
                            balanceReportedByProvider = balMinor,
                            balanceReportedAt = System.currentTimeMillis(),
                            notes = notesMeta,
                            providerStatus = FinancialRecordProviderStatus.MANUAL
                        )

                        onSave(record)
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = walletCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEditing) "Save Changes" else "Save Wallet",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
