package com.creditcardmanager.app.ui.screens.finance

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.*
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
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val SUPPORTED_LENDERS = listOf(
    "State Bank of India",
    "HDFC Bank",
    "ICICI Bank",
    "Axis Bank",
    "Kotak Mahindra Bank",
    "Punjab National Bank",
    "Bank of Baroda",
    "Canara Bank",
    "Bajaj Finance",
    "Tata Capital",
    "L&T Finance",
    "Aditya Birla Capital",
    "Other Lender"
)

private val SUPPORTED_INSURERS = listOf(
    "Life Insurance Corporation (LIC)",
    "HDFC Life Insurance",
    "ICICI Prudential Life",
    "SBI Life Insurance",
    "Max Life Insurance",
    "Tata AIA Life",
    "Star Health & Allied Insurance",
    "Care Health Insurance",
    "HDFC ERGO General Insurance",
    "ICICI Lombard",
    "Bajaj Allianz",
    "New India Assurance",
    "United India Insurance",
    "Other Insurer"
)

private val LOAN_TYPE_PRESETS = listOf(
    "Home Loan",
    "Personal Loan",
    "Car / Vehicle Loan",
    "Education Loan",
    "Gold Loan",
    "Business Loan",
    "Other Loan"
)

private val INSURANCE_TYPE_PRESETS = listOf(
    "Term Life Insurance",
    "Health / Mediclaim",
    "Motor / Car Insurance",
    "Two-Wheeler Insurance",
    "ULIP / Investment Plan",
    "Home / Property Insurance",
    "Other Policy"
)

private val PROPERTY_VEHICLE_TYPE_PRESETS = listOf(
    "Residential Apartment",
    "Independent House / Villa",
    "Commercial Property",
    "Residential Land / Plot",
    "Four Wheeler (Car)",
    "Two Wheeler (Bike)",
    "Commercial Vehicle",
    "Other Physical Asset"
)

private val PREMIUM_FREQUENCIES = listOf("Yearly", "Monthly", "Half-Yearly", "Quarterly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherAssetsLiabilitiesScreen(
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

    val detectedOther = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType in listOf(
                DetectedAccountType.LOAN,
                DetectedAccountType.INSURANCE,
                DetectedAccountType.OTHER_ASSET
            ) && (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)
        }
    }

    // 0: All, 1: Loans, 2: Insurance, 3: Property/Vehicle
    var selectedTab by remember { mutableIntStateOf(0) }

    // Persistent filter: Strictly Loan, Insurance, Property, Vehicle, and Other
    val allOtherRecords = remember(activeRecords) {
        activeRecords.filter {
            it.category in listOf(
                FinancialCategory.LOAN,
                FinancialCategory.INSURANCE,
                FinancialCategory.PROPERTY,
                FinancialCategory.VEHICLE,
                FinancialCategory.OTHER
            )
        }
    }

    val filteredRecords = remember(allOtherRecords, selectedTab) {
        when (selectedTab) {
            1 -> allOtherRecords.filter { it.category == FinancialCategory.LOAN }
            2 -> allOtherRecords.filter { it.category == FinancialCategory.INSURANCE }
            3 -> allOtherRecords.filter { it.category == FinancialCategory.PROPERTY || it.category == FinancialCategory.VEHICLE }
            else -> allOtherRecords
        }
    }

    // Accurate portfolio summaries:
    // 1. Total Liabilities (Loans)
    val totalLiabilitiesMinor = remember(allOtherRecords) {
        allOtherRecords.filter { !it.isArchived && (it.category == FinancialCategory.LOAN || !it.isAsset) }
            .sumOf { it.displayBalanceMinor }
    }
    // 2. Total Physical Assets (Property & Vehicles only)
    val totalPhysicalAssetsMinor = remember(allOtherRecords) {
        allOtherRecords.filter { !it.isArchived && it.isAsset && (it.category == FinancialCategory.PROPERTY || it.category == FinancialCategory.VEHICLE) }
            .sumOf { it.displayBalanceMinor }
    }
    // 3. Total Insurance Coverage (Sum Assured, strictly separated from asset valuation)
    val totalInsuranceCoverageMinor = remember(allOtherRecords) {
        allOtherRecords.filter { !it.isArchived && it.category == FinancialCategory.INSURANCE }
            .sumOf { it.displayBalanceMinor }
    }

    var recordToDelete by remember { mutableStateOf<FinancialRecord?>(null) }
    var recordToEdit by remember { mutableStateOf<FinancialRecord?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showScanPopup by remember { mutableStateOf(false) }

    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val roseAccent = Color(0xFFE11D48)
    val roseLight = Color(0xFFE11D48).copy(alpha = 0.10f)
    val emeraldGreen = Color(0xFF10B981)
    val blueInsurance = Color(0xFF2563EB)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Other Assets & Liabilities",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "Loans, insurance, real estate & vehicles",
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
            // Category Filter Tabs (Matching Reference Screenshot)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        0 to "All (${allOtherRecords.size})",
                        1 to "Loans",
                        2 to "Insurance",
                        3 to "Property/Vehicle"
                    )
                    tabs.forEach { (index, title) ->
                        val isSelected = selectedTab == index
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) roseAccent else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) roseAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.clickable {
                                AppHapticFeedback.performClick(view)
                                selectedTab = index
                            }
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Summary Card (Portfolio Liabilities & Physical Assets - Exact Screenshot Layout)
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
                            text = "PORTFOLIO LIABILITIES & PHYSICAL ASSETS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = roseAccent,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Liabilities (Loans)",
                                    fontSize = 11.5.sp,
                                    color = textSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyFormatter.format(totalLiabilitiesMinor, currency.symbol, currency.code),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = roseAccent
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Physical Assets (Property/Vehicle)",
                                    fontSize = 11.5.sp,
                                    color = textSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyFormatter.format(totalPhysicalAssetsMinor, currency.symbol, currency.code),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldGreen
                                )
                            }
                        }

                        // Distinct Insurance Coverage banner (Never conflated with asset valuation)
                        if (totalInsuranceCoverageMinor > 0L) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = blueInsurance,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Active Insurance Protection:",
                                        fontSize = 11.5.sp,
                                        color = textSecondary
                                    )
                                }
                                Text(
                                    text = "Sum Assured: ${CurrencyFormatter.format(totalInsuranceCoverageMinor, currency.symbol, currency.code)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueInsurance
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
                                colors = ButtonDefaults.buttonColors(containerColor = roseAccent),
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
                                    text = "Discover Details",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, FinancialCategory.LOAN.name))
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
                                    tint = roseAccent
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Manually",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = roseAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Honesty & Notice Card (Exact text from screenshot)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = roseLight.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, roseAccent.copy(alpha = 0.2f))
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
                            tint = roseAccent,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Other Assets, Loans & Insurance Tracking",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Loans and insurance policy updates are discovered from lender disbursement alerts and premium notices. Physical assets like real estate and vehicles are not auto-detected and can be tracked manually with complete privacy.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Detected Assets & Liabilities (In-category discovery review)
            if (detectedOther.isNotEmpty()) {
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
                                text = "DETECTED ASSETS & LIABILITIES (${detectedOther.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = roseAccent
                            )
                            TextButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.bulkConfirmDetectedAccounts(detectedOther)
                                    Toast.makeText(context, "${detectedOther.size} items added", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    text = "Confirm All",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = roseAccent
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            border = BorderStroke(1.dp, roseAccent.copy(alpha = 0.25f))
                        ) {
                            Column {
                                detectedOther.forEachIndexed { index, detected ->
                                    val icon = when (detected.accountType) {
                                        DetectedAccountType.INSURANCE -> Icons.Outlined.Shield
                                        else -> Icons.AutoMirrored.Outlined.ReceiptLong
                                    }
                                    DetectedFinancialAccountRow(
                                        detected = detected,
                                        categoryIcon = icon,
                                        accentColor = roseAccent,
                                        currencySymbol = currency.symbol,
                                        currencyCode = currency.code,
                                        onConfirm = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.confirmDetectedAccount(detected)
                                            Toast.makeText(context, "${detected.suggestedNickname} added to portfolio", Toast.LENGTH_SHORT).show()
                                        },
                                        onDismiss = {
                                            AppHapticFeedback.performClick(view)
                                            viewModel.dismissDetectedAccount(detected.id)
                                        }
                                    )
                                    if (index < detectedOther.size - 1) {
                                        HorizontalDivider(color = cardBorderColor.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Empty State (Exact text and icon from screenshot)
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
                                    .background(roseLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = roseAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "No Assets or Liabilities Added",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "Track home loans, personal loans, life/health insurance policies, or physical property and vehicle assets using the options above.",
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
                    val isManual = record.source == FinancialRecordSource.MANUAL
                    val isLiability = record.category == FinancialCategory.LOAN || !record.isAsset
                    val isInsurance = record.category == FinancialCategory.INSURANCE

                    val categoryColor = when {
                        isLiability -> roseAccent
                        isInsurance -> blueInsurance
                        else -> emeraldGreen
                    }
                    val categoryBg = categoryColor.copy(alpha = 0.12f)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                AppHapticFeedback.performClick(view)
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
                                    .background(categoryBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (record.category) {
                                        FinancialCategory.LOAN -> Icons.Outlined.MoneyOff
                                        FinancialCategory.INSURANCE -> Icons.Outlined.Shield
                                        FinancialCategory.PROPERTY -> Icons.Outlined.Home
                                        FinancialCategory.VEHICLE -> Icons.Outlined.DirectionsCar
                                        else -> Icons.AutoMirrored.Outlined.ReceiptLong
                                    },
                                    contentDescription = null,
                                    tint = categoryColor,
                                    modifier = Modifier.size(22.dp)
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
                                        color = categoryBg
                                    ) {
                                        Text(
                                            text = when (record.category) {
                                                FinancialCategory.LOAN -> "Loan (Liability)"
                                                FinancialCategory.INSURANCE -> "Insurance Policy"
                                                FinancialCategory.PROPERTY -> "Real Estate"
                                                FinancialCategory.VEHICLE -> "Vehicle"
                                                else -> record.category.displayName
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = categoryColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isManual) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else emeraldGreen.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (isManual) "Manually Added" else "Alert Detected",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isManual) textSecondary else emeraldGreen,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = record.accountName,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    color = textPrimary,
                                    maxLines = 1
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                val subtitleParts = listOfNotNull(
                                    record.institutionOrIssuer.ifBlank { null },
                                    record.accountNumberMasked?.ifBlank { null }
                                )
                                Text(
                                    text = subtitleParts.joinToString(" • "),
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )

                                // Additional extracted details from notes
                                val extraInfo = remember(record.notes) {
                                    record.notes?.let { note ->
                                        when (record.category) {
                                            FinancialCategory.LOAN -> {
                                                val emi = Regex("""EMI:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                val rate = Regex("""Interest Rate:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                listOfNotNull(emi?.let { "EMI: ₹$it" }, rate?.let { "$it% p.a." }).joinToString(" • ")
                                            }
                                            FinancialCategory.INSURANCE -> {
                                                val prem = Regex("""Premium:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                val freq = Regex("""Frequency:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                listOfNotNull(prem?.let { "Premium: ₹$it" }, freq).joinToString(" • ")
                                            }
                                            else -> {
                                                val reg = Regex("""Registration:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                val pPrice = Regex("""Purchase Price:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                                listOfNotNull(reg, pPrice?.let { "Bought: ₹$it" }).joinToString(" • ")
                                            }
                                        }
                                    }
                                }
                                if (!extraInfo.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = extraInfo,
                                        fontSize = 11.sp,
                                        color = categoryColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(record.displayBalanceMinor, currency.symbol, currency.code),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = categoryColor
                                )

                                Text(
                                    text = when {
                                        isLiability -> "Outstanding"
                                        isInsurance -> "Sum Assured"
                                        else -> "Est. Value"
                                    },
                                    fontSize = 10.5.sp,
                                    color = textSecondary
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
                                            tint = roseAccent,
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
    // DEDICATED ADD / EDIT ASSET OR LIABILITY BOTTOM SHEET
    // ==========================================
    if (showAddDialog) {
        AddEditAssetLiabilityBottomSheet(
            recordToEdit = recordToEdit,
            existingRecords = allOtherRecords,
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
                val msg = if (recordToEdit != null) "Details updated successfully" else "Record added successfully"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Remove Confirmation Bottom Sheet
    if (recordToDelete != null) {
        val rec = recordToDelete!!
        KaptureConfirmationSheet(
            title = "Remove ${rec.category.displayName}?",
            message = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your active portfolio? You can restore it later from Previously Removed.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Delete,
            onConfirm = {
                viewModel.deleteFinancialRecord(rec.id)
                recordToDelete = null
                Toast.makeText(context, "Record removed successfully", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { recordToDelete = null }
        )
    }

    // Discovery Bottom Sheet (Strict Scope)
    if (showScanPopup) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanPopup = false },
            isGmailConnected = isGmailConnected,
            lockedCategory = FinancialCategory.LOAN,
            sheetTitle = "Discover Loans & Insurance",
            sheetSubtitle = "Tap a period to discover loan EMI & insurance premium alerts",
            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = false,
                    includeBankAccounts = false,
                    includeWallets = false,
                    includeDeposits = false,
                    includeInvestments = false,
                    includeOther = true,
                    isGmailConnected = isGmailConnected
                )
                showScanPopup = false
                Toast.makeText(context, "Scanning loan & insurance alerts...", Toast.LENGTH_SHORT).show()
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
 * Dedicated, Dynamic Add / Edit Asset or Liability Bottom Sheet
 */
@Composable
private fun AddEditAssetLiabilityBottomSheet(
    recordToEdit: FinancialRecord?,
    existingRecords: List<FinancialRecord>,
    currencySymbol: String,
    currencyCode: String,
    onDismissRequest: () -> Unit,
    onDiscoverClick: () -> Unit,
    onSave: (FinancialRecord) -> Unit
) {
    val isEditing = recordToEdit != null

    // Category options
    val categoryOptions = listOf(
        FinancialCategory.LOAN to "Loan (Liability)",
        FinancialCategory.INSURANCE to "Insurance Policy",
        FinancialCategory.PROPERTY to "Real Estate / Property",
        FinancialCategory.VEHICLE to "Vehicle",
        FinancialCategory.OTHER to "Other Asset"
    )

    var selectedCategory by remember {
        mutableStateOf(recordToEdit?.category ?: FinancialCategory.LOAN)
    }

    // Common inputs
    var providerSearchQuery by remember { mutableStateOf(recordToEdit?.institutionOrIssuer ?: "") }
    var isProviderDropdownExpanded by remember { mutableStateOf(false) }
    var accountNameInput by remember { mutableStateOf(recordToEdit?.accountName ?: "") }
    var amountInput by remember {
        mutableStateOf(
            recordToEdit?.currentBalanceMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var refNumberInput by remember {
        mutableStateOf(
            recordToEdit?.accountNumberMasked?.replace(Regex("[^0-9A-Za-z]"), "") ?: ""
        )
    }
    var isRefMasked by remember { mutableStateOf(true) }
    var notesInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Remarks:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Loan-specific fields
    var loanTypeInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Loan Type:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: LOAN_TYPE_PRESETS.first()
        )
    }
    var originalLoanAmountInput by remember {
        mutableStateOf(
            recordToEdit?.investedAmountMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var interestRateInput by remember {
        mutableStateOf(
            recordToEdit?.interestRateOrApr?.let { it.toString() } ?: (
                recordToEdit?.notes?.let { note ->
                    Regex("""Interest Rate:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                } ?: ""
            )
        )
    }
    var loanStartDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Start Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
    }
    var loanEndDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""End Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var emiAmountInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""EMI:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var nextPaymentDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Next EMI:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Insurance-specific fields
    var insuranceTypeInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Policy Type:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: INSURANCE_TYPE_PRESETS.first()
        )
    }
    var premiumAmountInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Premium:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var premiumFrequencyInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Frequency:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: PREMIUM_FREQUENCIES.first()
        )
    }
    var policyStartDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Policy Start:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
    }
    var renewalDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Renewal Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Property / Vehicle-specific fields
    var propVehicleTypeInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Asset Type:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: if (selectedCategory == FinancialCategory.PROPERTY) PROPERTY_VEHICLE_TYPE_PRESETS.first() else PROPERTY_VEHICLE_TYPE_PRESETS[4]
        )
    }
    var purchasePriceInput by remember {
        mutableStateOf(
            recordToEdit?.investedAmountMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var purchaseDateInput by remember {
        mutableStateOf(
            recordToEdit?.notes?.let { note ->
                Regex("""Purchase Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Validation & Error states
    var providerError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var duplicateError by remember { mutableStateOf<String?>(null) }

    val roseAccent = Color(0xFFE11D48)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    val currentProviderList = remember(selectedCategory) {
        when (selectedCategory) {
            FinancialCategory.LOAN -> SUPPORTED_LENDERS
            FinancialCategory.INSURANCE -> SUPPORTED_INSURERS
            else -> listOf("Self Owned / Direct Purchase", "Other Entity")
        }
    }

    val filteredProviders = remember(providerSearchQuery, currentProviderList) {
        if (providerSearchQuery.isBlank()) {
            currentProviderList
        } else {
            val matches = currentProviderList.filter {
                it.contains(providerSearchQuery, ignoreCase = true)
            }
            if (matches.isEmpty()) listOf("Other Provider / Lender") else matches
        }
    }

    KaptureBottomSheet(
        onDismissRequest = onDismissRequest,
        title = if (isEditing) "Edit Details" else "Add Asset or Liability",
        subtitle = if (isEditing) "Update loan, policy, or physical asset information" else "Track loans, insurance policies, property, and vehicle valuations"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Discovery Banner (for loans & insurance)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = roseAccent.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, roseAccent.copy(alpha = 0.2f)),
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
                            tint = roseAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Auto-detect loans & policies from SMS alerts?",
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
                            color = roseAccent
                        )
                    }
                }
            }

            // 1. CATEGORY SELECTOR CHIPS
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(categoryOptions) { (cat, label) ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) roseAccent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) roseAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable {
                                selectedCategory = cat
                                providerError = null
                                nameError = null
                                amountError = null
                                duplicateError = null
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. SUB-TYPE SELECTION (Loan Type / Insurance Type / Property Type)
            when (selectedCategory) {
                FinancialCategory.LOAN -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Loan Type *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(LOAN_TYPE_PRESETS) { type ->
                                val isSel = loanTypeInput == type
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) roseAccent.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, if (isSel) roseAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier.clickable {
                                        loanTypeInput = type
                                        if (accountNameInput.isBlank() || LOAN_TYPE_PRESETS.any { accountNameInput.startsWith(it) }) {
                                            accountNameInput = type
                                        }
                                    }
                                ) {
                                    Text(
                                        text = type,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) roseAccent else textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                FinancialCategory.INSURANCE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Insurance Type *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(INSURANCE_TYPE_PRESETS) { type ->
                                val isSel = insuranceTypeInput == type
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) Color(0xFF2563EB).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, if (isSel) Color(0xFF2563EB) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier.clickable {
                                        insuranceTypeInput = type
                                        if (accountNameInput.isBlank() || INSURANCE_TYPE_PRESETS.any { accountNameInput.startsWith(it) }) {
                                            accountNameInput = type
                                        }
                                    }
                                ) {
                                    Text(
                                        text = type,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) Color(0xFF2563EB) else textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Asset Classification *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PROPERTY_VEHICLE_TYPE_PRESETS) { type ->
                                val isSel = propVehicleTypeInput == type
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, if (isSel) Color(0xFF10B981) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier.clickable {
                                        propVehicleTypeInput = type
                                        if (accountNameInput.isBlank() || PROPERTY_VEHICLE_TYPE_PRESETS.any { accountNameInput.startsWith(it) }) {
                                            accountNameInput = type
                                        }
                                    }
                                ) {
                                    Text(
                                        text = type,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) Color(0xFF10B981) else textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }

            // 3. PROVIDER / LENDER / INSURER (Searchable Dropdown)
            if (selectedCategory == FinancialCategory.LOAN || selectedCategory == FinancialCategory.INSURANCE) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (selectedCategory == FinancialCategory.LOAN) "Lending Institution / Bank *" else "Insurance Provider *",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = providerSearchQuery,
                            onValueChange = {
                                providerSearchQuery = it
                                isProviderDropdownExpanded = true
                                providerError = null
                                duplicateError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    if (selectedCategory == FinancialCategory.LOAN) "Search or select bank (e.g. HDFC, SBI)" else "Search or select insurer (e.g. LIC, Star Health)",
                                    fontSize = 13.sp
                                )
                            },
                            trailingIcon = {
                                if (providerSearchQuery.isNotBlank()) {
                                    IconButton(onClick = {
                                        providerSearchQuery = ""
                                        isProviderDropdownExpanded = true
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            isError = providerError != null
                        )

                        DropdownMenu(
                            expanded = isProviderDropdownExpanded,
                            onDismissRequest = { isProviderDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            filteredProviders.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item, fontSize = 13.sp) },
                                    onClick = {
                                        providerSearchQuery = item
                                        isProviderDropdownExpanded = false
                                        providerError = null
                                    }
                                )
                            }
                        }
                    }
                    if (providerError != null) {
                        Text(text = providerError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            }

            // 4. NAME / NICKNAME / LABEL
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when (selectedCategory) {
                        FinancialCategory.LOAN -> "Loan Nickname / Label *"
                        FinancialCategory.INSURANCE -> "Policy Name *"
                        FinancialCategory.PROPERTY -> "Property Name / Description *"
                        FinancialCategory.VEHICLE -> "Vehicle Name / Model *"
                        else -> "Record Name / Description *"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = accountNameInput,
                    onValueChange = {
                        accountNameInput = it
                        nameError = null
                        duplicateError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            when (selectedCategory) {
                                FinancialCategory.LOAN -> "e.g. Home Loan - HDFC"
                                FinancialCategory.INSURANCE -> "e.g. Click 2 Protect Life"
                                FinancialCategory.PROPERTY -> "e.g. 3BHK Flat - Whitefield"
                                FinancialCategory.VEHICLE -> "e.g. Hyundai Creta SX"
                                else -> "e.g. Asset Label"
                            },
                            fontSize = 13.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = nameError != null
                )
                if (nameError != null) {
                    Text(text = nameError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }

            // 5. MAIN AMOUNT (Outstanding Balance / Sum Assured / Estimated Value)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when (selectedCategory) {
                        FinancialCategory.LOAN -> "Outstanding Balance (₹) *"
                        FinancialCategory.INSURANCE -> "Sum Assured / Coverage Amount (₹) *"
                        else -> "Current Estimated Value (₹) *"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = {
                        amountInput = it
                        amountError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("0.00", fontSize = 13.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = amountError != null
                )
                if (amountError != null) {
                    Text(text = amountError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }

            // 6. CATEGORY-SPECIFIC DETAILS
            when (selectedCategory) {
                FinancialCategory.LOAN -> {
                    // Original Loan Amount & Interest Rate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Original Loan Amount (₹)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = originalLoanAmountInput,
                                onValueChange = { originalLoanAmountInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. 5000000", fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Interest Rate (% p.a.)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = interestRateInput,
                                onValueChange = { interestRateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. 8.5", fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    // EMI Amount & Next Payment Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Monthly EMI (₹)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = emiAmountInput,
                                onValueChange = { emiAmountInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. 42500", fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Next Payment Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = nextPaymentDateInput,
                                onValueChange = { nextPaymentDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    // Loan Start Date & End Date / Tenure
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Loan Start Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = loanStartDateInput,
                                onValueChange = { loanStartDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "End Date / Maturity", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = loanEndDateInput,
                                onValueChange = { loanEndDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }
                }
                FinancialCategory.INSURANCE -> {
                    // Premium Amount & Frequency
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Premium Amount (₹)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = premiumAmountInput,
                                onValueChange = { premiumAmountInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. 15000", fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Frequency", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                var freqExpanded by remember { mutableStateOf(false) }
                                OutlinedTextField(
                                    value = premiumFrequencyInput,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth().clickable { freqExpanded = true },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                DropdownMenu(expanded = freqExpanded, onDismissRequest = { freqExpanded = false }) {
                                    PREMIUM_FREQUENCIES.forEach { f ->
                                        DropdownMenuItem(
                                            text = { Text(f, fontSize = 13.sp) },
                                            onClick = {
                                                premiumFrequencyInput = f
                                                freqExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Policy Start Date & Renewal / Expiry Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Policy Start Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = policyStartDateInput,
                                onValueChange = { policyStartDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Renewal / Expiry Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = renewalDateInput,
                                onValueChange = { renewalDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }
                }
                FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> {
                    // Purchase Price & Purchase Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Purchase Price (₹)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = purchasePriceInput,
                                onValueChange = { purchasePriceInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("e.g. 7500000", fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Purchase Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            OutlinedTextField(
                                value = purchaseDateInput,
                                onValueChange = { purchaseDateInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }
                }
                else -> Unit
            }

            // 7. REFERENCE / ACCOUNT / POLICY / REGISTRATION NUMBER (Optional, Masked)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when (selectedCategory) {
                        FinancialCategory.LOAN -> "Loan Account Number (Optional)"
                        FinancialCategory.INSURANCE -> "Policy Number (Optional)"
                        FinancialCategory.VEHICLE -> "Vehicle Registration No. (Optional)"
                        else -> "Document / Registration Reference (Optional)"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = refNumberInput,
                    onValueChange = { refNumberInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            when (selectedCategory) {
                                FinancialCategory.LOAN -> "e.g. LN-987654321"
                                FinancialCategory.INSURANCE -> "e.g. POL-12345678"
                                FinancialCategory.VEHICLE -> "e.g. KA-01-AB-1234"
                                else -> "e.g. DOC-9876"
                            },
                            fontSize = 13.sp
                        )
                    },
                    visualTransformation = if (isRefMasked) PasswordVisualTransformation() else VisualTransformation.None,
                    trailingIcon = {
                        IconButton(onClick = { isRefMasked = !isRefMasked }) {
                            Icon(
                                imageVector = if (isRefMasked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isRefMasked) "Show" else "Hide",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // 8. NOTES & REMARKS (Optional)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Notes (Optional)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Joint home loan with spouse, cashless hospital card, etc.", fontSize = 13.sp) },
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 2
                )
            }

            // DUPLICATE WARNING
            if (duplicateError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = duplicateError!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // ACTION BUTTONS
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", color = textSecondary)
                }

                Button(
                    onClick = {
                        // Validation
                        var hasError = false
                        if ((selectedCategory == FinancialCategory.LOAN || selectedCategory == FinancialCategory.INSURANCE) && providerSearchQuery.isBlank()) {
                            providerError = "Please select or enter provider / institution"
                            hasError = true
                        }
                        if (accountNameInput.isBlank()) {
                            nameError = "Please enter a name / label"
                            hasError = true
                        }
                        val amtMinor = CurrencyFormatter.parseToMinor(amountInput)
                        if (amtMinor <= 0L) {
                            amountError = "Please enter a valid amount"
                            hasError = true
                        }

                        if (hasError) return@Button

                        val cleanProvider = providerSearchQuery.trim().ifBlank {
                            when (selectedCategory) {
                                FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> "Self Owned"
                                else -> selectedCategory.displayName
                            }
                        }
                        val cleanName = accountNameInput.trim()
                        val cleanRef = refNumberInput.trim()

                        // Duplicate prevention
                        val isDuplicate = existingRecords.any { existing ->
                            existing.id != recordToEdit?.id &&
                                    existing.category == selectedCategory &&
                                    existing.institutionOrIssuer.equals(cleanProvider, ignoreCase = true) &&
                                    (existing.accountName.equals(cleanName, ignoreCase = true) ||
                                            (cleanRef.isNotBlank() && existing.accountNumberMasked?.endsWith(cleanRef.takeLast(4)) == true))
                        }

                        if (isDuplicate && duplicateError == null) {
                            duplicateError = "A record with similar name or reference already exists. Tap Save again to proceed."
                            return@Button
                        }

                        val isAsset = selectedCategory != FinancialCategory.LOAN

                        val structuredNotes = buildString {
                            when (selectedCategory) {
                                FinancialCategory.LOAN -> {
                                    append("Loan Type: ${loanTypeInput.trim()}")
                                    if (originalLoanAmountInput.isNotBlank()) append(" | Original: ${originalLoanAmountInput.trim()}")
                                    if (interestRateInput.isNotBlank()) append(" | Interest Rate: ${interestRateInput.trim()}")
                                    if (emiAmountInput.isNotBlank()) append(" | EMI: ${emiAmountInput.trim()}")
                                    if (nextPaymentDateInput.isNotBlank()) append(" | Next EMI: ${nextPaymentDateInput.trim()}")
                                    if (loanStartDateInput.isNotBlank()) append(" | Start Date: ${loanStartDateInput.trim()}")
                                    if (loanEndDateInput.isNotBlank()) append(" | End Date: ${loanEndDateInput.trim()}")
                                }
                                FinancialCategory.INSURANCE -> {
                                    append("Policy Type: ${insuranceTypeInput.trim()}")
                                    if (premiumAmountInput.isNotBlank()) append(" | Premium: ${premiumAmountInput.trim()}")
                                    append(" | Frequency: ${premiumFrequencyInput.trim()}")
                                    if (policyStartDateInput.isNotBlank()) append(" | Policy Start: ${policyStartDateInput.trim()}")
                                    if (renewalDateInput.isNotBlank()) append(" | Renewal Date: ${renewalDateInput.trim()}")
                                }
                                FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> {
                                    append("Asset Type: ${propVehicleTypeInput.trim()}")
                                    if (purchasePriceInput.isNotBlank()) append(" | Purchase Price: ${purchasePriceInput.trim()}")
                                    if (purchaseDateInput.isNotBlank()) append(" | Purchase Date: ${purchaseDateInput.trim()}")
                                    if (cleanRef.isNotBlank()) append(" | Registration: $cleanRef")
                                }
                                else -> Unit
                            }
                            if (notesInput.isNotBlank()) append(" | Remarks: ${notesInput.trim()}")
                        }

                        val maskedRef = if (cleanRef.isNotBlank()) {
                            "•••• ${cleanRef.takeLast(4)}"
                        } else recordToEdit?.accountNumberMasked

                        val investedMinor = when (selectedCategory) {
                            FinancialCategory.LOAN -> originalLoanAmountInput.takeIf { it.isNotBlank() }?.let { CurrencyFormatter.parseToMinor(it) }
                            FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> purchasePriceInput.takeIf { it.isNotBlank() }?.let { CurrencyFormatter.parseToMinor(it) }
                            else -> null
                        }

                        val updatedRecord = FinancialRecord(
                            id = recordToEdit?.id ?: UUID.randomUUID().toString(),
                            category = selectedCategory,
                            institutionOrIssuer = cleanProvider,
                            accountName = cleanName,
                            accountNumberMasked = maskedRef,
                            currentBalanceMinor = amtMinor,
                            investedAmountMinor = investedMinor,
                            interestRateOrApr = interestRateInput.toDoubleOrNull(),
                            currencyCode = currencyCode.ifBlank { "INR" },
                            isAsset = isAsset,
                            isLiquid = false,
                            source = recordToEdit?.source ?: FinancialRecordSource.MANUAL,
                            providerStatus = recordToEdit?.providerStatus ?: FinancialRecordProviderStatus.MANUAL,
                            balanceReportedByProvider = amtMinor,
                            balanceReportedAt = System.currentTimeMillis(),
                            notes = structuredNotes
                        )
                        onSave(updatedRecord)
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = roseAccent)
                ) {
                    Text(
                        text = if (isEditing) "Save Details" else "Save Details",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
