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

import androidx.compose.material.icons.filled.Close

import androidx.compose.material.icons.filled.Delete

import androidx.compose.material.icons.filled.Edit

import androidx.compose.material.icons.filled.Lock

import androidx.compose.material.icons.filled.Visibility

import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.material.icons.outlined.AccountBalance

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

import com.creditcardmanager.app.ui.components.OfficialBankLogo

import com.creditcardmanager.app.ui.navigation.Screen

import com.creditcardmanager.app.ui.theme.*

import com.creditcardmanager.app.ui.util.AppHapticFeedback

import com.creditcardmanager.app.ui.viewmodel.AppViewModel

import java.util.UUID



private val SUPPORTED_BANKS = listOf(

    "HDFC Bank",

    "State Bank of India",

    "ICICI Bank",

    "Axis Bank",

    "Kotak Mahindra Bank",

    "Punjab National Bank",

    "Bank of Baroda",

    "Canara Bank",

    "Union Bank of India",

    "IndusInd Bank",

    "IDFC FIRST Bank",

    "Yes Bank",

    "Federal Bank",

    "Standard Chartered",

    "Citibank",

    "HSBC",

    "RBL Bank",

    "AU Small Finance Bank",

    "Bandhan Bank",

    "Indian Bank",

    "Central Bank of India",

    "Bank of India",

    "DBS Bank",

    "Other Bank"

)



private val ACCOUNT_TYPE_OPTIONS = listOf("Savings", "Current", "Salary", "Other")



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun BankAccountsScreen(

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



    // Persistent Filter: Bank accounts only

    val bankAccounts = remember(activeRecords) {

        activeRecords.filter { it.category == FinancialCategory.BANK_ACCOUNT }

    }



    val detectedBankAccounts = remember(detectedAccounts) {

        detectedAccounts.filter {

            it.accountType == DetectedAccountType.BANK_ACCOUNT &&

            it.financialCategory == FinancialCategory.BANK_ACCOUNT &&

            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() } &&

            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)

        }.distinctBy { "${com.creditcardmanager.app.domain.detection.AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" }

    }



    val totalBalanceMinor = remember(bankAccounts) {

        bankAccounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }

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

    val purplePrimary = MaterialTheme.colorScheme.primary



    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Column {

                        Text(

                            text = "Bank Accounts",

                            fontWeight = FontWeight.Bold,

                            fontSize = 19.sp,

                            color = textPrimary

                        )

                        Text(

                            text = "Discover and manage your bank accounts",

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

            // 1. TOTAL BANK BALANCE CARD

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

                            text = "TOTAL BANK BALANCE",

                            fontSize = 11.sp,

                            fontWeight = FontWeight.Bold,

                            color = purplePrimary,

                            letterSpacing = 1.sp

                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(

                            text = CurrencyFormatter.format(totalBalanceMinor, currency.symbol, currency.code),

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold,

                            color = textPrimary

                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(

                            text = "${bankAccounts.count { !it.isArchived }} active ${if (bankAccounts.count { !it.isArchived } == 1) "account" else "accounts"} linked to you",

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

                                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),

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

                                    text = "Discover Accounts",

                                    fontSize = 12.sp,

                                    fontWeight = FontWeight.Bold,

                                    maxLines = 1,

                                    softWrap = false

                                )

                            }

                            OutlinedButton(

                                onClick = {

                                    AppHapticFeedback.performClick(view)

                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, FinancialCategory.BANK_ACCOUNT.name))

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

                                    tint = purplePrimary

                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(

                                    text = "Add Manually",

                                    fontSize = 12.sp,

                                    fontWeight = FontWeight.SemiBold,

                                    color = purplePrimary,

                                    maxLines = 1,

                                    softWrap = false

                                )

                            }

                        }

                    }

                }

            }



            // 2. BANK ACCOUNT DISCOVERY & ISOLATION BANNER

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),

                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))

                ) {

                    Row(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(14.dp),

                        verticalAlignment = Alignment.Top

                    ) {

                        Icon(

                            imageVector = Icons.Outlined.Shield,

                            contentDescription = null,

                            tint = purplePrimary,

                            modifier = Modifier

                                .size(20.dp)

                                .padding(top = 1.dp)

                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {

                            Text(

                                text = "Strict Bank Account Isolation",

                                fontWeight = FontWeight.Bold,

                                fontSize = 13.sp,

                                color = textPrimary

                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(

                                text = "Bank accounts and balances are detected strictly from banking alerts and statements. Credit cards, wallets, and investments are completely separated.",

                                fontSize = 12.sp,

                                color = textSecondary,

                                lineHeight = 16.sp

                            )

                        }

                    }

                }

            }



            // 2.5 DETECTED BANK ACCOUNTS (In-category discovery review)

            if (detectedBankAccounts.isNotEmpty()) {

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

                                text = "DETECTED BANK ACCOUNTS (${detectedBankAccounts.size})",

                                fontSize = 11.sp,

                                fontWeight = FontWeight.Bold,

                                letterSpacing = 1.sp,

                                color = purplePrimary

                            )

                            TextButton(

                                onClick = {

                                    AppHapticFeedback.performClick(view)

                                    viewModel.bulkConfirmDetectedAccounts(detectedBankAccounts)

                                    Toast.makeText(context, "${detectedBankAccounts.size} bank accounts added", Toast.LENGTH_SHORT).show()

                                }

                            ) {

                                Text(

                                    text = "Confirm All",

                                    fontSize = 12.sp,

                                    fontWeight = FontWeight.Bold,

                                    color = purplePrimary

                                )

                            }

                        }



                        Card(

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(16.dp),

                            colors = CardDefaults.cardColors(containerColor = cardBgColor),

                            border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.25f))

                        ) {

                            Column {

                                detectedBankAccounts.forEachIndexed { index, detected ->

                                    DetectedFinancialAccountRow(

                                        detected = detected,

                                        categoryIcon = Icons.Outlined.AccountBalance,

                                        accentColor = purplePrimary,

                                        currencySymbol = currency.symbol,

                                        currencyCode = currency.code,

                                        onConfirm = {

                                            AppHapticFeedback.performClick(view)

                                            viewModel.confirmDetectedAccount(detected)

                                            Toast.makeText(context, "${detected.suggestedNickname} added to accounts", Toast.LENGTH_SHORT).show()

                                        },

                                        onDismiss = {

                                            AppHapticFeedback.performClick(view)

                                            viewModel.dismissDetectedAccount(detected.id)

                                        }

                                    )

                                    if (index < detectedBankAccounts.size - 1) {

                                        HorizontalDivider(color = cardBorderColor.copy(alpha = 0.5f))

                                    }

                                }

                            }

                        }

                    }

                }

            }



            // 3. BANK ACCOUNTS LIST OR EMPTY STATE

            if (bankAccounts.isEmpty()) {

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

                                    .background(purplePrimary.copy(alpha = 0.12f)),

                                contentAlignment = Alignment.Center

                            ) {

                                Icon(

                                    imageVector = Icons.Outlined.AccountBalance,

                                    contentDescription = null,

                                    tint = purplePrimary,

                                    modifier = Modifier.size(28.dp)

                                )

                            }

                            Text(

                                text = "No Bank Accounts Added Yet",

                                fontWeight = FontWeight.Bold,

                                fontSize = 16.sp,

                                color = textPrimary

                            )

                            Text(

                                text = "Discover your bank accounts automatically from authorized banking SMS alerts, or register your accounts manually using the options above.",

                                fontSize = 13.sp,

                                color = textSecondary,

                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,

                                lineHeight = 18.sp

                            )

                        }

                    }

                }

            } else {

                items(bankAccounts, key = { it.id }) { record ->

                    Card(

                        modifier = Modifier

                            .fillMaxWidth()

                            .clickable {

                                onNavigate(Screen.BankAccountDetails.createRoute(record.id))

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

                            OfficialBankLogo(

                                bankName = record.institutionOrIssuer,

                                modifier = Modifier.size(44.dp),

                                shape = RoundedCornerShape(12.dp)

                            )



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

    // DEDICATED ADD / EDIT BANK ACCOUNT BOTTOM SHEET

    // ==========================================

    if (showAddDialog) {

        AddEditBankAccountBottomSheet(

            accountToEdit = accountToEdit,

            existingAccounts = bankAccounts,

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

                val msg = if (accountToEdit != null) "Bank account updated" else "Bank account added"

                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

            }

        )

    }



    // Remove Confirmation Bottom Sheet

    if (recordToDelete != null) {

        val rec = recordToDelete!!

        KaptureConfirmationSheet(

            title = "Remove Bank Account?",

            message = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your active accounts? You can restore it later from Previously Removed.",

            confirmText = "Remove",

            dismissText = "Cancel",

            isDestructive = true,

            icon = Icons.Default.Delete,

            onConfirm = {

                viewModel.deleteFinancialRecord(rec.id)

                recordToDelete = null

                Toast.makeText(context, "Bank account removed", Toast.LENGTH_SHORT).show()

            },

            onDismiss = { recordToDelete = null }

        )

    }



    // Bank Account Discovery Bottom Sheet (Strict Bank Account Scope)

    if (showScanPopup) {

        ScanConfigurationBottomSheet(

            onDismissRequest = { showScanPopup = false },

            isGmailConnected = isGmailConnected,

            lockedCategory = FinancialCategory.BANK_ACCOUNT,

            sheetTitle = "Discover Bank Accounts",

            sheetSubtitle = "Tap a period to discover accounts from your banking alerts",

            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->

                viewModel.startFinancialDetectionScan(

                    context = context,

                    scanType = scanType,

                    startDate = startDate,

                    endDate = endDate,

                    includeCreditCards = false,

                    includeBankAccounts = true,

                    includeWallets = false,

                    includeDeposits = false,

                    includeInvestments = false,

                    includeOther = false,

                    isGmailConnected = isGmailConnected

                )

                showScanPopup = false

                Toast.makeText(context, "Scanning banking messages...", Toast.LENGTH_SHORT).show()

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

 * Dedicated, professional Add / Edit Bank Account Bottom Sheet.

 * Fulfills all field requirements, inline validation, and duplicate account prevention.

 */

@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun AddEditBankAccountBottomSheet(

    accountToEdit: FinancialRecord?,

    existingAccounts: List<FinancialRecord>,

    currencySymbol: String,

    currencyCode: String,

    onDismissRequest: () -> Unit,

    onDiscoverClick: () -> Unit,

    onSave: (FinancialRecord) -> Unit

) {

    val isEditing = accountToEdit != null

    var selectedBank by remember { mutableStateOf(accountToEdit?.institutionOrIssuer ?: "") }

    var customBankName by remember { mutableStateOf("") }

    var accountHolderName by remember {

        mutableStateOf(

            accountToEdit?.notes?.let { note ->

                Regex("""Holder:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()

            } ?: ""

        )

    }

    var accountType by remember {

        mutableStateOf(

            accountToEdit?.notes?.let { note ->

                Regex("""Type:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()

            } ?: "Savings"

        )

    }

    var accountNumberInput by remember {

        mutableStateOf(

            accountToEdit?.accountNumberMasked?.replace(Regex("[^0-9]"), "") ?: ""

        )

    }

    var isNumberMasked by remember { mutableStateOf(true) }

    var accountNickname by remember { mutableStateOf(accountToEdit?.accountName ?: "") }

    var balanceInput by remember {

        mutableStateOf(

            accountToEdit?.let {

                if (it.displayBalanceMinor > 0L) {
                    if (it.displayBalanceMinor % 100 == 0L) (it.displayBalanceMinor / 100).toString()
                    else String.format(java.util.Locale.US, "%.2f", it.displayBalanceMinor / 100.0)
                } else ""

            } ?: ""

        )

    }

    var isActive by remember { mutableStateOf(!(accountToEdit?.isArchived ?: false)) }



    // Dropdown state

    var isBankDropdownExpanded by remember { mutableStateOf(false) }

    var bankSearchQuery by remember { mutableStateOf(accountToEdit?.institutionOrIssuer ?: "") }



    // Validation & Error state

    var bankNameError by remember { mutableStateOf<String?>(null) }

    var duplicateError by remember { mutableStateOf<String?>(null) }



    val filteredBanks = remember(bankSearchQuery) {

        if (bankSearchQuery.isBlank()) {

            SUPPORTED_BANKS

        } else {

            val matches = SUPPORTED_BANKS.filter {

                it.contains(bankSearchQuery, ignoreCase = true)

            }

            if (matches.isEmpty()) listOf("Other Bank") else matches

        }

    }



    val purplePrimary = MaterialTheme.colorScheme.primary

    val textPrimary = MaterialTheme.colorScheme.onSurface

    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant



    KaptureBottomSheet(

        onDismissRequest = onDismissRequest,

        title = if (isEditing) "Edit Bank Account" else "Add Bank Account",

        subtitle = if (isEditing) "Update your bank account preferences" else "Register a new bank account or discover from banking alerts"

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

                color = purplePrimary.copy(alpha = 0.08f),

                border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.2f)),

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

                            tint = purplePrimary,

                            modifier = Modifier.size(18.dp)

                        )

                        Text(

                            text = "Auto-detect from banking SMS alerts?",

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

                            color = purplePrimary

                        )

                    }

                }

            }



            // 1. BANK NAME (Searchable dropdown with supported banks)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                Text(

                    text = "Bank Name *",

                    fontSize = 12.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = textPrimary

                )

                ExposedDropdownMenuBox(

                    expanded = isBankDropdownExpanded,

                    onExpandedChange = { isBankDropdownExpanded = it }

                ) {

                    OutlinedTextField(

                        value = bankSearchQuery,

                        onValueChange = {

                            bankSearchQuery = it

                            selectedBank = it

                            bankNameError = null

                            duplicateError = null

                            isBankDropdownExpanded = true

                        },

                        placeholder = { Text("Select or search bank (e.g. HDFC, SBI, ICICI)") },

                        modifier = Modifier

                            .fillMaxWidth()

                            .menuAnchor(),

                        shape = RoundedCornerShape(12.dp),

                        singleLine = true,

                        leadingIcon = {

                            if (selectedBank.isNotBlank() && selectedBank != "Other Bank") {

                                OfficialBankLogo(

                                    bankName = selectedBank,

                                    modifier = Modifier.size(24.dp),

                                    shape = RoundedCornerShape(6.dp)

                                )

                            } else {

                                Icon(

                                    imageVector = Icons.Outlined.AccountBalance,

                                    contentDescription = null,

                                    tint = purplePrimary,

                                    modifier = Modifier.size(20.dp)

                                )

                            }

                        },

                        trailingIcon = {

                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isBankDropdownExpanded)

                        },

                        isError = bankNameError != null

                    )



                    ExposedDropdownMenu(

                        expanded = isBankDropdownExpanded,

                        onDismissRequest = { isBankDropdownExpanded = false },

                        modifier = Modifier.heightIn(max = 240.dp)

                    ) {

                        filteredBanks.forEach { bankOption ->

                            DropdownMenuItem(

                                text = {

                                    Row(

                                        verticalAlignment = Alignment.CenterVertically,

                                        horizontalArrangement = Arrangement.spacedBy(10.dp)

                                    ) {

                                        if (bankOption != "Other Bank") {

                                            OfficialBankLogo(

                                                bankName = bankOption,

                                                modifier = Modifier.size(22.dp),

                                                shape = RoundedCornerShape(4.dp)

                                            )

                                        }

                                        Text(text = bankOption, fontSize = 14.sp)

                                    }

                                },

                                onClick = {

                                    selectedBank = bankOption

                                    bankSearchQuery = bankOption

                                    isBankDropdownExpanded = false

                                    bankNameError = null

                                    duplicateError = null

                                }

                            )

                        }

                    }

                }

                if (selectedBank == "Other Bank") {

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(

                        value = customBankName,

                        onValueChange = {

                            customBankName = it

                            bankNameError = null

                            duplicateError = null

                        },

                        label = { Text("Enter Custom Bank Name") },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp),

                        singleLine = true

                    )

                }

                bankNameError?.let {

                    Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)

                }

            }



            // 2. ACCOUNT HOLDER NAME (Optional)

            OutlinedTextField(

                value = accountHolderName,

                onValueChange = { accountHolderName = it },

                label = { Text("Account Holder Name (Optional)") },

                placeholder = { Text("e.g. John Doe") },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp),

                singleLine = true

            )



            // 3. ACCOUNT TYPE (Savings, Current, Salary, Other)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Text(

                    text = "Account Type",

                    fontSize = 12.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = textPrimary

                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    ACCOUNT_TYPE_OPTIONS.forEach { typeOption ->

                        val isSelected = accountType.equals(typeOption, ignoreCase = true)

                        Surface(

                            shape = RoundedCornerShape(20.dp),

                            color = if (isSelected) purplePrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),

                            border = BorderStroke(1.dp, if (isSelected) purplePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),

                            modifier = Modifier

                                .weight(1f)

                                .clickable { accountType = typeOption }

                        ) {

                            Box(

                                modifier = Modifier.padding(vertical = 8.dp),

                                contentAlignment = Alignment.Center

                            ) {

                                Text(

                                    text = typeOption,

                                    fontSize = 12.sp,

                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,

                                    color = if (isSelected) Color.White else textPrimary

                                )

                            }

                        }

                    }

                }

            }



            // 4. ACCOUNT NUMBER (Masked by default, never displays complete number unnecessarily)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                OutlinedTextField(

                    value = accountNumberInput,

                    onValueChange = { input ->

                        if (input.all { it.isDigit() } && input.length <= 18) {

                            accountNumberInput = input

                            duplicateError = null

                        }

                    },

                    label = { Text("Account Number or Last 4 Digits (Optional)") },

                    placeholder = { Text("e.g. 5678") },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    singleLine = true,

                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),

                    visualTransformation = if (isNumberMasked) PasswordVisualTransformation() else VisualTransformation.None,

                    trailingIcon = {

                        IconButton(onClick = { isNumberMasked = !isNumberMasked }) {

                            Icon(

                                imageVector = if (isNumberMasked) Icons.Default.VisibilityOff else Icons.Default.Visibility,

                                contentDescription = if (isNumberMasked) "Show account number" else "Mask account number",

                                tint = textSecondary,

                                modifier = Modifier.size(20.dp)

                            )

                        }

                    }

                )

                Text(

                    text = "Masked by default. Kapture stores and displays only the last 4 digits (•••• ${accountNumberInput.takeLast(4).ifBlank { "XXXX" }}).",

                    fontSize = 11.sp,

                    color = textSecondary

                )

            }



            // 5. ACCOUNT NICKNAME (Optional)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                OutlinedTextField(

                    value = accountNickname,

                    onValueChange = { accountNickname = it },

                    label = { Text("Account Nickname (Optional)") },

                    placeholder = { Text("e.g. Primary Salary Account, Savings Account") },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    singleLine = true

                )

                // Quick preset pills

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                    val presets = listOf("Salary Account", "Primary Savings", "Emergency Fund", "Joint Account")

                    items(presets) { preset ->

                        Surface(

                            shape = RoundedCornerShape(16.dp),

                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),

                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),

                            modifier = Modifier.clickable { accountNickname = preset }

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



            // 6. OPENING BALANCE

            OutlinedTextField(

                value = balanceInput,

                onValueChange = { balanceInput = it },

                label = { Text("Opening / Current Balance ($currencySymbol $currencyCode)") },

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

                        color = purplePrimary

                    )

                }

            )



            // 7. ACCOUNT STATUS (Active or Inactive)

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

                            text = if (isActive) "Active Account" else "Inactive / Dormant",

                            fontSize = 13.sp,

                            fontWeight = FontWeight.SemiBold,

                            color = textPrimary

                        )

                        Text(

                            text = if (isActive) "Included in total bank balance metrics" else "Hidden from active total balance",

                            fontSize = 11.sp,

                            color = textSecondary

                        )

                    }

                    Switch(

                        checked = isActive,

                        onCheckedChange = { isActive = it },

                        colors = SwitchDefaults.colors(

                            checkedThumbColor = Color.White,

                            checkedTrackColor = purplePrimary

                        )

                    )

                }

            }



            // DUPLICATE ACCOUNT ERROR BANNER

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



            // PRIVACY & CREDENTIALS PROTECTION NOTICE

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

                        text = "Zero Credentials Required: Kapture never requires your netbanking passwords, PINs, OTPs, or online banking logins. Manual accounts are stored purely on your device.",

                        fontSize = 11.sp,

                        color = textSecondary,

                        lineHeight = 15.sp

                    )

                }

            }



            Spacer(modifier = Modifier.height(4.dp))



            // ACTION BUTTONS: Save Account, Cancel, Discover Accounts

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

                        val finalBankName = if (selectedBank == "Other Bank") customBankName.trim() else selectedBank.trim()

                        if (finalBankName.isBlank()) {

                            bankNameError = "Please select or enter your bank name"

                            return@Button

                        }



                        val balMinor = CurrencyFormatter.parseToMinor(balanceInput)

                        val constructedName = when {
                            accountNickname.isNotBlank() -> accountNickname.trim()
                            accountType.isNotBlank() -> "$finalBankName $accountType Account"
                            else -> "$finalBankName Account"
                        }

                        val last4 = if (accountNumberInput.length >= 4) accountNumberInput.takeLast(4) else accountNumberInput.trim()
                        val cleanLast4 = last4.filter { it.isDigit() }

                        // Prevent accidental duplicate account creation
                        val duplicate = existingAccounts.firstOrNull { existing ->
                            if (existing.id == accountToEdit?.id) return@firstOrNull false
                            if (!com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, finalBankName)) return@firstOrNull false
                            val existingCleanLast4 = existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                            if (cleanLast4.isNotEmpty() && existingCleanLast4.isNotEmpty()) {
                                cleanLast4 == existingCleanLast4
                            } else if (cleanLast4.isEmpty() && existingCleanLast4.isEmpty()) {
                                existing.accountName.trim().equals(constructedName.trim(), ignoreCase = true)
                            } else {
                                false
                            }
                        }
                        if (duplicate != null) {
                            val suffixMsg = if (cleanLast4.isNotEmpty()) " ending in $cleanLast4" else ""
                            duplicateError = "An account for $finalBankName$suffixMsg already exists in your portfolio."
                            return@Button
                        }



                        val notesMeta = buildString {

                            append("Type: $accountType")

                            if (accountHolderName.isNotBlank()) {

                                append(" | Holder: ${accountHolderName.trim()}")

                            }

                            append(" | Status: ${if (isActive) "Active" else "Inactive"}")

                        }



                        val maskedNumber = if (cleanLast4.isNotEmpty()) "•••• $cleanLast4" else accountToEdit?.accountNumberMasked
                        val record = accountToEdit?.copy(
                            institutionOrIssuer = finalBankName,
                            accountName = constructedName,
                            accountNumberMasked = maskedNumber,
                            currentBalanceMinor = balMinor,
                            balanceReportedByProvider = balMinor,
                            balanceReportedAt = System.currentTimeMillis(),
                            currencyCode = currencyCode,
                            isArchived = !isActive,
                            notes = notesMeta,
                            lastUpdatedTimestamp = System.currentTimeMillis()
                        ) ?: FinancialRecord(
                            id = UUID.randomUUID().toString(),
                            category = FinancialCategory.BANK_ACCOUNT,
                            institutionOrIssuer = finalBankName,
                            accountName = constructedName,
                            accountNumberMasked = maskedNumber,
                            currentBalanceMinor = balMinor,
                            currencyCode = currencyCode,
                            isAsset = true,
                            isLiquid = true,
                            source = FinancialRecordSource.MANUAL,
                            balanceReportedByProvider = balMinor,
                            balanceReportedAt = System.currentTimeMillis(),
                            notes = notesMeta,
                            isArchived = !isActive,
                            providerStatus = FinancialRecordProviderStatus.MANUAL
                        )



                        onSave(record)

                    },

                    modifier = Modifier

                        .weight(1.2f)

                        .height(48.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)

                ) {

                    Icon(

                        imageVector = Icons.Default.Check,

                        contentDescription = null,

                        modifier = Modifier.size(16.dp)

                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(

                        text = if (isEditing) "Save Changes" else "Save Account",

                        fontWeight = FontWeight.Bold

                    )

                }

            }



            Spacer(modifier = Modifier.height(10.dp))

        }

    }

}

