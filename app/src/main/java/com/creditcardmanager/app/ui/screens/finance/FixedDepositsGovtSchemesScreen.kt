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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Savings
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val SUPPORTED_INSTITUTIONS = listOf(
    "State Bank of India",
    "HDFC Bank",
    "ICICI Bank",
    "Axis Bank",
    "Kotak Mahindra Bank",
    "Punjab National Bank",
    "Bank of Baroda",
    "Canara Bank",
    "Post Office / India Post",
    "EPFO (Employees' Provident Fund)",
    "PFRDA / NSDL (NPS)",
    "KFintech",
    "Other Institution"
)

private val SCHEME_TYPES = listOf(
    FinancialCategory.FIXED_DEPOSIT to "Fixed Deposit (FD)",
    FinancialCategory.RECURRING_DEPOSIT to "Recurring Deposit (RD)",
    FinancialCategory.PPF to "Public Provident Fund (PPF)",
    FinancialCategory.EPF to "Employees' Provident Fund (EPF)",
    FinancialCategory.NPS to "National Pension System (NPS)",
    FinancialCategory.GOVT_SCHEME to "Post Office Scheme",
    FinancialCategory.OTHER to "Other Scheme"
)

private val FREQUENCY_OPTIONS = listOf("Monthly", "Quarterly", "Yearly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixedDepositsGovtSchemesScreen(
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

    val detectedDeposits = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType == DetectedAccountType.FIXED_DEPOSIT &&
            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)
        }
    }

    // 0: All, 1: Term Deposits (FD/RD), 2: Govt Schemes (PPF/EPF/NPS/Post Office)
    var selectedTab by remember { mutableIntStateOf(0) }

    // Persistent filter: Strictly Deposit & Govt Scheme categories
    val allSchemeRecords = remember(activeRecords) {
        activeRecords.filter {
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

    val filteredRecords = remember(allSchemeRecords, selectedTab) {
        when (selectedTab) {
            1 -> allSchemeRecords.filter { it.category == FinancialCategory.FIXED_DEPOSIT || it.category == FinancialCategory.RECURRING_DEPOSIT }
            2 -> allSchemeRecords.filter { it.category in listOf(FinancialCategory.PPF, FinancialCategory.EPF, FinancialCategory.NPS, FinancialCategory.GOVT_SCHEME) }
            else -> allSchemeRecords
        }
    }

    val totalBalanceMinor = remember(filteredRecords) {
        filteredRecords.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
    }
    val totalMaturityMinor = remember(filteredRecords) {
        filteredRecords.filter { !it.isArchived }.sumOf { it.maturityAmountMinor ?: it.displayBalanceMinor }
    }

    var recordToDelete by remember { mutableStateOf<FinancialRecord?>(null) }
    var recordToEdit by remember { mutableStateOf<FinancialRecord?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showScanPopup by remember { mutableStateOf(false) }

    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val emeraldSuccess = Color(0xFF16A34A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Fixed Deposits & Govt Schemes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "FD, RD, PPF, EPF, NPS & Post Office schemes",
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
            // 1. FILTER TABS ROW (All, Term Deposits, Govt Schemes)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // All Pill
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            selectedTab = 0
                        },
                        label = { Text("All (${allSchemeRecords.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = emeraldSuccess,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    // Term Deposits Pill
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            selectedTab = 1
                        },
                        label = { Text("Term Deposits", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = emeraldSuccess,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    // Govt Schemes Pill
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            selectedTab = 2
                        },
                        label = { Text("Govt Schemes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = emeraldSuccess,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // 2. TOTAL INVESTED / DEPOSITED CARD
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
                            text = "TOTAL INVESTED / DEPOSITED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldSuccess,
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${filteredRecords.count { !it.isArchived }} ${if (filteredRecords.count { !it.isArchived } == 1) "deposit/scheme" else "deposits/schemes"} active",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                            if (totalMaturityMinor > totalBalanceMinor) {
                                Text(
                                    text = "Maturity: ${CurrencyFormatter.format(totalMaturityMinor, currency.symbol, currency.code)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldSuccess
                                )
                            }
                        }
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
                                colors = ButtonDefaults.buttonColors(containerColor = emeraldSuccess),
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
                                    text = "Discover Schemes",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, FinancialCategory.FIXED_DEPOSIT.name))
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
                                    tint = emeraldSuccess
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Manually",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = emeraldSuccess,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 3. ELIGIBLE DEPOSITS & GOVT SCHEMES BANNER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = emeraldSuccess.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, emeraldSuccess.copy(alpha = 0.2f))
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
                            tint = emeraldSuccess,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Eligible Deposits & Government Schemes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Term deposits are automatically detected when banks send booking confirmations or e-statements. Schemes without automated integration (e.g. physical PPF, NPS, Post Office) can be recorded and tracked accurately via manual entry.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // 3.5 DETECTED DEPOSITS & SCHEMES (In-category discovery review)
            if (detectedDeposits.isNotEmpty()) {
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
                                text = "DETECTED DEPOSITS & SCHEMES (${detectedDeposits.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = emeraldSuccess
                            )
                            TextButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.bulkConfirmDetectedAccounts(detectedDeposits)
                                    Toast.makeText(context, "${detectedDeposits.size} schemes added", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "Confirm All",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldSuccess
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            border = BorderStroke(1.dp, emeraldSuccess.copy(alpha = 0.25f))
                        ) {
                            Column {
                                detectedDeposits.forEachIndexed { index, detected ->
                                    DetectedFinancialAccountRow(
                                        detected = detected,
                                        categoryIcon = Icons.Outlined.Savings,
                                        accentColor = emeraldSuccess,
                                        currencySymbol = currency.symbol,
                                        currencyCode = currency.code,
                                        onConfirm = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.confirmDetectedAccount(detected)
                                            Toast.makeText(context, "${detected.suggestedNickname} added to schemes", Toast.LENGTH_SHORT).show()
                                        },
                                        onDismiss = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.dismissDetectedAccount(detected.id)
                                        }
                                    )
                                    if (index < detectedDeposits.size - 1) {
                                        HorizontalDivider(color = cardBorderColor.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. SCHEME LIST OR EMPTY STATE
            if (filteredRecords.isEmpty()) {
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
                                    .background(emeraldSuccess.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Savings,
                                    contentDescription = null,
                                    tint = emeraldSuccess,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "No Deposits or Schemes Found",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "Record your Fixed Deposits, PPF, EPF, NPS, or Post Office schemes to track balances, maturity dates, and returns in one secure place using the options above.",
                                fontSize = 13.sp,
                                color = textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.id }) { record ->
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
                                    .background(emeraldSuccess.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Savings,
                                    contentDescription = null,
                                    tint = emeraldSuccess,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = emeraldSuccess.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = record.category.displayName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldSuccess,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = record.accountName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = textPrimary,
                                        maxLines = 1
                                    )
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

                                val details = mutableListOf<String>()
                                if (record.interestRateOrApr != null && record.interestRateOrApr > 0.0) {
                                    details.add("${record.interestRateOrApr}% p.a.")
                                }
                                if (record.maturityOrDueDate != null && record.maturityOrDueDate > 0L) {
                                    val matDateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.maturityOrDueDate))
                                    details.add("Matures: $matDateStr")
                                }
                                if (details.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = details.joinToString(" • "),
                                        fontSize = 11.sp,
                                        color = textSecondary
                                    )
                                }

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
                                                text = "Manually Entered",
                                                fontSize = 10.sp,
                                                color = textSecondary,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = emeraldSuccess.copy(alpha = 0.12f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CheckCircle,
                                                    contentDescription = null,
                                                    tint = emeraldSuccess,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "SMS Confirmed",
                                                    fontSize = 10.sp,
                                                    color = emeraldSuccess,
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
    // DEDICATED ADD / EDIT SCHEME DETAILS BOTTOM SHEET
    // ==========================================
    if (showAddDialog) {
        AddEditSchemeBottomSheet(
            schemeToEdit = recordToEdit,
            existingSchemes = allSchemeRecords,
            currencySymbol = currency.symbol,
            currencyCode = currency.code,
            onDismissRequest = {
                showAddDialog = false
                recordToEdit = null
            },
            onDiscoverClick = {
                showAddDialog = false
                recordToEdit = null
                showScanPopup = true
            },
            onSave = { updatedRecord ->
                viewModel.saveFinancialRecord(updatedRecord)
                showAddDialog = false
                recordToEdit = null
                val msg = if (recordToEdit != null) "Scheme details updated" else "Scheme details added"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Remove Confirmation Bottom Sheet
    if (recordToDelete != null) {
        val rec = recordToDelete!!
        KaptureConfirmationSheet(
            title = "Remove Deposit/Scheme?",
            message = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your active portfolio? You can restore it later from Previously Removed.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Delete,
            onConfirm = {
                viewModel.deleteFinancialRecord(rec.id)
                recordToDelete = null
                Toast.makeText(context, "Scheme removed successfully", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { recordToDelete = null }
        )
    }

    // Deposit & Govt Scheme Discovery Bottom Sheet (Strict Scope)
    if (showScanPopup) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanPopup = false },
            isGmailConnected = isGmailConnected,
            lockedCategory = FinancialCategory.FIXED_DEPOSIT,
            sheetTitle = "Discover Deposits & Govt Schemes",
            sheetSubtitle = "Tap a period to discover term deposits and scheme statements",
            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = false,
                    includeBankAccounts = false,
                    includeWallets = false,
                    includeDeposits = true,
                    includeInvestments = false,
                    includeOther = false,
                    isGmailConnected = isGmailConnected
                )
                showScanPopup = false
                Toast.makeText(context, "Scanning deposit confirmations...", Toast.LENGTH_SHORT).show()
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
 * Dedicated, scheme-adaptive Add / Edit Scheme Details Bottom Sheet.
 * Adapts fields based on the selected Scheme Type (FD, RD, PPF, EPF, NPS, Post Office).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSchemeBottomSheet(
    schemeToEdit: FinancialRecord?,
    existingSchemes: List<FinancialRecord>,
    currencySymbol: String,
    currencyCode: String,
    onDismissRequest: () -> Unit,
    onDiscoverClick: () -> Unit,
    onSave: (FinancialRecord) -> Unit
) {
    val isEditing = schemeToEdit != null
    var selectedCategory by remember { mutableStateOf(schemeToEdit?.category ?: FinancialCategory.FIXED_DEPOSIT) }
    var selectedInstitution by remember { mutableStateOf(schemeToEdit?.institutionOrIssuer ?: "") }
    var customInstitutionName by remember { mutableStateOf("") }
    var schemeNameInput by remember { mutableStateOf(schemeToEdit?.accountName ?: "") }
    var investedAmountInput by remember {
        mutableStateOf(
            schemeToEdit?.let {
                val amt = it.investedAmountMinor ?: it.currentBalanceMinor
                if (amt > 0L) (amt / 100.0).toString() else ""
            } ?: ""
        )
    }
    var currentBalanceInput by remember {
        mutableStateOf(
            schemeToEdit?.let {
                if (it.currentBalanceMinor > 0L) (it.currentBalanceMinor / 100.0).toString() else ""
            } ?: ""
        )
    }
    var maturityAmountInput by remember {
        mutableStateOf(
            schemeToEdit?.maturityAmountMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var rateInput by remember {
        mutableStateOf(
            schemeToEdit?.interestRateOrApr?.let { it.toString() } ?: ""
        )
    }
    var depositFrequency by remember {
        mutableStateOf(
            schemeToEdit?.notes?.let { note ->
                Regex("""Frequency:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: "Monthly"
        )
    }
    var contributionInput by remember {
        mutableStateOf(
            schemeToEdit?.notes?.let { note ->
                Regex("""Contribution:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var referenceNumberInput by remember {
        mutableStateOf(
            schemeToEdit?.accountNumberMasked?.replace(Regex("[^0-9]"), "") ?: ""
        )
    }
    var isRefMasked by remember { mutableStateOf(true) }
    var tenureMonthsInput by remember { mutableStateOf("") }
    var notesInput by remember {
        mutableStateOf(
            schemeToEdit?.notes?.let { note ->
                Regex("""Remarks:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Dropdown state
    var isInstitutionDropdownExpanded by remember { mutableStateOf(false) }
    var institutionSearchQuery by remember { mutableStateOf(schemeToEdit?.institutionOrIssuer ?: "") }

    // Validation & Error state
    var institutionError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var duplicateError by remember { mutableStateOf<String?>(null) }

    val filteredInstitutions = remember(institutionSearchQuery) {
        if (institutionSearchQuery.isBlank()) {
            SUPPORTED_INSTITUTIONS
        } else {
            val matches = SUPPORTED_INSTITUTIONS.filter {
                it.contains(institutionSearchQuery, ignoreCase = true)
            }
            if (matches.isEmpty()) listOf("Other Institution") else matches
        }
    }

    val isTermDeposit = selectedCategory == FinancialCategory.FIXED_DEPOSIT || selectedCategory == FinancialCategory.RECURRING_DEPOSIT
    val isRecurring = selectedCategory == FinancialCategory.RECURRING_DEPOSIT || selectedCategory == FinancialCategory.PPF || selectedCategory == FinancialCategory.NPS

    val emeraldSuccess = Color(0xFF16A34A)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    KaptureBottomSheet(
        onDismissRequest = onDismissRequest,
        title = if (isEditing) "Edit Scheme Details" else "Add Scheme Details",
        subtitle = if (isEditing) "Update your deposit or government scheme information" else "Record fixed deposits, PPF, EPF, NPS, or Post Office schemes"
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
                color = emeraldSuccess.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, emeraldSuccess.copy(alpha = 0.2f)),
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
                            tint = emeraldSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Auto-detect deposits from bank SMS confirmations?",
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
                            color = emeraldSuccess
                        )
                    }
                }
            }

            // 1. SCHEME TYPE (FD, RD, PPF, EPF, NPS, Post Office, Other)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Scheme Type *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(SCHEME_TYPES) { (cat, label) ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) emeraldSuccess else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) emeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable {
                                selectedCategory = cat
                                if (schemeNameInput.isBlank() || SCHEME_TYPES.any { schemeNameInput.startsWith(it.second.substringBefore(" ")) }) {
                                    schemeNameInput = label.substringBefore(" (")
                                }
                            }
                        ) {
                            Text(
                                text = label.substringBefore(" ("),
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. BANK / FINANCIAL INSTITUTION (Searchable dropdown with Other option)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Bank / Institution *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                ExposedDropdownMenuBox(
                    expanded = isInstitutionDropdownExpanded,
                    onExpandedChange = { isInstitutionDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = institutionSearchQuery,
                        onValueChange = {
                            institutionSearchQuery = it
                            selectedInstitution = it
                            institutionError = null
                            duplicateError = null
                            isInstitutionDropdownExpanded = true
                        },
                        placeholder = { Text("Search bank / provider (e.g. SBI, HDFC, Post Office, EPFO)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isInstitutionDropdownExpanded)
                        },
                        isError = institutionError != null
                    )

                    ExposedDropdownMenu(
                        expanded = isInstitutionDropdownExpanded,
                        onDismissRequest = { isInstitutionDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 240.dp)
                    ) {
                        filteredInstitutions.forEach { instOption ->
                            DropdownMenuItem(
                                text = { Text(text = instOption, fontSize = 14.sp) },
                                onClick = {
                                    selectedInstitution = instOption
                                    institutionSearchQuery = instOption
                                    isInstitutionDropdownExpanded = false
                                    institutionError = null
                                    duplicateError = null
                                }
                            )
                        }
                    }
                }
                if (selectedInstitution == "Other Institution") {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customInstitutionName,
                        onValueChange = {
                            customInstitutionName = it
                            institutionError = null
                            duplicateError = null
                        },
                        label = { Text("Enter Custom Institution Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                institutionError?.let {
                    Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            // 3. SCHEME NAME / ACCOUNT NICKNAME (Optional)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = schemeNameInput,
                    onValueChange = { schemeNameInput = it },
                    label = { Text("Scheme / Account Nickname (Optional)") },
                    placeholder = { Text("e.g. Tax Saver FD 2024, Retirement PPF") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                // Adaptive Preset Suggestions
                val presets = when (selectedCategory) {
                    FinancialCategory.FIXED_DEPOSIT -> listOf("Tax Saver FD", "Cumulative FD", "Senior Citizen FD")
                    FinancialCategory.RECURRING_DEPOSIT -> listOf("Monthly Savings RD", "Goal RD")
                    FinancialCategory.PPF -> listOf("15-Year PPF", "Personal PPF")
                    FinancialCategory.EPF -> listOf("Employer EPF", "Previous EPF")
                    FinancialCategory.NPS -> listOf("Tier 1 Retirement", "Tier 2 Investment")
                    else -> listOf("Post Office MIS", "KVP Scheme", "NSC Certificate")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { preset ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable { schemeNameInput = preset }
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

            // 4. PRINCIPAL / INVESTED AMOUNT (Required where applicable)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = investedAmountInput,
                    onValueChange = {
                        investedAmountInput = it
                        amountError = null
                    },
                    label = { Text("Principal / Invested Amount * ($currencySymbol)") },
                    placeholder = { Text("e.g. 50000.00") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Text(
                            text = currencySymbol,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = emeraldSuccess
                        )
                    },
                    isError = amountError != null
                )
                amountError?.let {
                    Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            // 5. CURRENT BALANCE & MATURITY AMOUNT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = currentBalanceInput,
                    onValueChange = { currentBalanceInput = it },
                    label = { Text("Current Balance ($currencySymbol)") },
                    placeholder = { Text("Defaults to invested") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = maturityAmountInput,
                    onValueChange = { maturityAmountInput = it },
                    label = { Text("Maturity Value ($currencySymbol)") },
                    placeholder = { Text("Optional") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            // 6. INTEREST RATE (% p.a.) & TENURE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it },
                    label = { Text("Rate (% p.a.)") },
                    placeholder = { Text("e.g. 7.1") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                if (isTermDeposit) {
                    OutlinedTextField(
                        value = tenureMonthsInput,
                        onValueChange = { if (it.all { c -> c.isDigit() }) tenureMonthsInput = it },
                        label = { Text("Tenure (Months)") },
                        placeholder = { Text("e.g. 12, 36") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            // 7. RECURRING CONTRIBUTION & FREQUENCY (Only for Recurring schemes)
            if (isRecurring) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Recurring Deposit / Contribution",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FREQUENCY_OPTIONS.forEach { freq ->
                                val isSelected = depositFrequency == freq
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) emeraldSuccess else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (isSelected) emeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { depositFrequency = freq }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = freq,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else textPrimary
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = contributionInput,
                            onValueChange = { contributionInput = it },
                            label = { Text("Periodic Installment / Contribution ($currencySymbol)") },
                            placeholder = { Text("e.g. 5000.00") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                }
            }

            // 8. ACCOUNT / CERTIFICATE / UAN NUMBER (Masked by default)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = referenceNumberInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it.isLetter() }) {
                            referenceNumberInput = input
                            duplicateError = null
                        }
                    },
                    label = { Text("Account / Certificate / UAN No. (Optional)") },
                    placeholder = { Text("e.g. 12345678") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    visualTransformation = if (isRefMasked) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = {
                        IconButton(onClick = { isRefMasked = !isRefMasked }) {
                            Icon(
                                imageVector = if (isRefMasked) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isRefMasked) "Show account number" else "Mask account number",
                                tint = textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                Text(
                    text = "Masked by default. Kapture displays only the masked suffix (•••• ${referenceNumberInput.takeLast(4).ifBlank { "XXXX" }}) for your privacy.",
                    fontSize = 11.sp,
                    color = textSecondary
                )
            }

            // 9. NOTES / REMARKS (Optional)
            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it },
                label = { Text("Notes / Remarks (Optional)") },
                placeholder = { Text("e.g. Branch, auto-renewal preferences, maturity instructions") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // DUPLICATE RECORD WARNING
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
                        tint = emeraldSuccess,
                        modifier = Modifier.size(14.dp).padding(top = 2.dp)
                    )
                    Text(
                        text = "Zero Credentials Required: Kapture never requires netbanking passwords, EPFO UAN passwords, or scheme credentials. Your data is kept 100% on-device.",
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ACTION BUTTONS: Save Details, Cancel, Discover Deposits & Schemes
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
                        val finalInstitution = if (selectedInstitution == "Other Institution") customInstitutionName.trim() else selectedInstitution.trim()
                        if (finalInstitution.isBlank()) {
                            institutionError = "Please select or enter your institution"
                            return@Button
                        }
                        if (investedAmountInput.isBlank()) {
                            amountError = "Please enter principal or deposit amount"
                            return@Button
                        }

                        val last4 = if (referenceNumberInput.length >= 4) referenceNumberInput.takeLast(4) else referenceNumberInput.trim()

                        // Prevent accidental duplicate scheme creation
                        val duplicate = existingSchemes.firstOrNull { existing ->
                            existing.id != schemeToEdit?.id &&
                            existing.institutionOrIssuer.equals(finalInstitution, ignoreCase = true) &&
                            last4.isNotEmpty() &&
                            existing.accountNumberMasked?.endsWith(last4) == true
                        }
                        if (duplicate != null) {
                            duplicateError = "A record for $finalInstitution ending in $last4 already exists."
                            return@Button
                        }

                        val principalMinor = CurrencyFormatter.parseToMinor(investedAmountInput)
                        val balMinor = if (currentBalanceInput.isNotBlank()) CurrencyFormatter.parseToMinor(currentBalanceInput) else principalMinor
                        val matMinor = if (maturityAmountInput.isNotBlank()) CurrencyFormatter.parseToMinor(maturityAmountInput) else null
                        val rate = rateInput.toDoubleOrNull()

                        val constructedName = when {
                            schemeNameInput.isNotBlank() -> schemeNameInput.trim()
                            else -> "$finalInstitution ${selectedCategory.displayName}"
                        }

                        val notesMeta = buildString {
                            append("Scheme: ${selectedCategory.displayName}")
                            if (isRecurring) {
                                append(" | Frequency: $depositFrequency")
                                if (contributionInput.isNotBlank()) {
                                    append(" | Contribution: $contributionInput")
                                }
                            }
                            if (notesInput.isNotBlank()) {
                                append(" | Remarks: ${notesInput.trim()}")
                            }
                        }

                        val record = schemeToEdit?.copy(
                            category = selectedCategory,
                            institutionOrIssuer = finalInstitution,
                            accountName = constructedName,
                            accountNumberMasked = if (last4.isNotEmpty()) "•••• $last4" else null,
                            investedAmountMinor = principalMinor,
                            currentBalanceMinor = balMinor,
                            maturityAmountMinor = matMinor,
                            interestRateOrApr = rate,
                            currencyCode = currencyCode,
                            notes = notesMeta,
                            lastUpdatedTimestamp = System.currentTimeMillis()
                        ) ?: FinancialRecord(
                            id = UUID.randomUUID().toString(),
                            category = selectedCategory,
                            institutionOrIssuer = finalInstitution,
                            accountName = constructedName,
                            accountNumberMasked = if (last4.isNotEmpty()) "•••• $last4" else null,
                            investedAmountMinor = principalMinor,
                            currentBalanceMinor = balMinor,
                            maturityAmountMinor = matMinor,
                            interestRateOrApr = rate,
                            currencyCode = currencyCode,
                            isAsset = true,
                            isLiquid = false,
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
                    colors = ButtonDefaults.buttonColors(containerColor = emeraldSuccess)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEditing) "Save Changes" else "Save Details",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
