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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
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

private val SUPPORTED_BROKERS_PLATFORMS = listOf(
    "Zerodha Kite",
    "Groww",
    "Angel One",
    "Upstox",
    "ICICI Direct",
    "HDFC Sky / Securities",
    "Kotak Securities / Cherry",
    "SBI Securities",
    "Paytm Money",
    "Dhan",
    "Motilal Oswal",
    "5paisa",
    "CAMS / CAMSKRA",
    "KFintech",
    "MMTC-PAMP",
    "SafeGold",
    "Tanishq / Titan Digigold",
    "Other Broker / Platform"
)

enum class InvestmentTypeOption(
    val label: String,
    val category: FinancialCategory,
    val unitName: String,
    val priceLabel: String,
    val nameHint: String,
    val idLabel: String
) {
    MUTUAL_FUND("Mutual Fund", FinancialCategory.MUTUAL_FUND, "Units", "NAV / Purchase Price (₹)", "e.g. Parag Parikh Flexi Cap Fund", "Folio Number"),
    STOCK("Stock / Equity", FinancialCategory.STOCK_ETF, "Shares", "Average Buy Price (₹)", "e.g. Reliance Industries", "Demat / DP ID"),
    ETF("ETF", FinancialCategory.STOCK_ETF, "Units", "Buy Price (₹)", "e.g. Nippon India Nifty 50 BeES", "Demat / DP ID"),
    DEMAT_HOLDING("Demat Holding", FinancialCategory.STOCK_ETF, "Units / Shares", "Buy Price (₹)", "e.g. Equity Demat Portfolio", "Demat Account No"),
    SGB("Sovereign Gold Bond", FinancialCategory.GOLD, "Grams", "Issue / Buy Price per Gram (₹)", "e.g. SGB 2023-24 Series III", "Certificate / DP Ref"),
    DIGITAL_GOLD("Digital Gold", FinancialCategory.GOLD, "Grams", "Purchase Price per Gram (₹)", "e.g. 24K 99.9% Digital Gold", "Account / Order ID"),
    SILVER_METALS("Silver / Metals", FinancialCategory.SILVER, "Grams / Kg", "Rate per Gram (₹)", "e.g. Fine Silver 999", "Ref / Invoice No"),
    OTHER("Other Investment", FinancialCategory.MUTUAL_FUND, "Units", "Cost per Unit (₹)", "e.g. Alternative Investment", "Reference ID")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentsGoldScreen(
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

    val detectedInvestments = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType == DetectedAccountType.INVESTMENT &&
            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)
        }
    }

    // 0: All, 1: Mutual Funds, 2: Stocks/ETFs, 3: Gold & Metals
    var selectedTab by remember { mutableIntStateOf(0) }

    // Persistent filter: Strictly Investment & Gold categories
    val allInvestmentRecords = remember(activeRecords) {
        activeRecords.filter {
            it.category in listOf(
                FinancialCategory.MUTUAL_FUND,
                FinancialCategory.STOCK_ETF,
                FinancialCategory.GOLD,
                FinancialCategory.SILVER
            )
        }
    }

    val filteredRecords = remember(allInvestmentRecords, selectedTab) {
        when (selectedTab) {
            1 -> allInvestmentRecords.filter { it.category == FinancialCategory.MUTUAL_FUND }
            2 -> allInvestmentRecords.filter { it.category == FinancialCategory.STOCK_ETF }
            3 -> allInvestmentRecords.filter { it.category == FinancialCategory.GOLD || it.category == FinancialCategory.SILVER }
            else -> allInvestmentRecords
        }
    }

    val totalPortfolioMinor = remember(filteredRecords) {
        filteredRecords.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
    }
    val totalInvestedMinor = remember(filteredRecords) {
        filteredRecords.filter { !it.isArchived }.sumOf { it.investedAmountMinor ?: it.displayBalanceMinor }
    }
    val totalReturnsMinor = remember(totalPortfolioMinor, totalInvestedMinor) {
        totalPortfolioMinor - totalInvestedMinor
    }
    val totalReturnsPercentage = remember(totalPortfolioMinor, totalInvestedMinor) {
        if (totalInvestedMinor > 0L) {
            ((totalPortfolioMinor - totalInvestedMinor).toDouble() / totalInvestedMinor.toDouble()) * 100.0
        } else 0.0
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
    val purplePrimary = Color(0xFF8B5CF6)
    val purpleLight = Color(0xFF8B5CF6).copy(alpha = 0.12f)
    val emeraldSuccess = Color(0xFF10B981)
    val crimsonError = Color(0xFFEF4444)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Investments & Gold",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "Mutual funds, stocks, ETFs, Demat & gold",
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
                        0 to "All (${allInvestmentRecords.size})",
                        1 to "Mutual Funds",
                        2 to "Stocks/ETFs",
                        3 to "Gold & Metals"
                    )
                    tabs.forEach { (index, title) ->
                        val isSelected = selectedTab == index
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) purplePrimary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) purplePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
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

            // Summary Card (Portfolio Valuation)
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
                            text = "PORTFOLIO VALUATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = purplePrimary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(totalPortfolioMinor, currency.symbol, currency.code),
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
                                text = "${filteredRecords.count { !it.isArchived }} ${if (filteredRecords.count { !it.isArchived } == 1) "holding" else "holdings"} recorded",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                            if (totalInvestedMinor > 0L && totalPortfolioMinor > 0L) {
                                val isPositive = totalReturnsMinor >= 0L
                                val retColor = if (isPositive) emeraldSuccess else crimsonError
                                val sign = if (isPositive) "+" else ""
                                Text(
                                    text = "$sign${CurrencyFormatter.format(totalReturnsMinor, currency.symbol, currency.code)} ($sign${String.format(Locale.getDefault(), "%.1f", totalReturnsPercentage)}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = retColor
                                )
                            }
                        }

                        if (totalInvestedMinor != totalPortfolioMinor && totalInvestedMinor > 0L) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Invested: ${CurrencyFormatter.format(totalInvestedMinor, currency.symbol, currency.code)}",
                                fontSize = 11.5.sp,
                                color = textSecondary
                            )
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
                                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Scan Portfolio",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, FinancialCategory.MUTUAL_FUND.name))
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

            // Honesty & Supported Investments Notice Card (Exact text from screenshot)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = purpleLight.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.2f))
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
                            tint = purplePrimary,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Supported Investments & Demat Holdings",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Mutual funds and Demat accounts are detected from broker SIP transaction alerts, allotment notices, and CAMS/KFintech statements. Live market valuations require authorized statement data; holdings can also be recorded and updated manually.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Detected Investments (In-category discovery review)
            if (detectedInvestments.isNotEmpty()) {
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
                                text = "DETECTED INVESTMENTS (${detectedInvestments.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = purplePrimary
                            )
                            TextButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    viewModel.bulkConfirmDetectedAccounts(detectedInvestments)
                                    Toast.makeText(context, "${detectedInvestments.size} investments added", Toast.LENGTH_SHORT).show()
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
                                detectedInvestments.forEachIndexed { index, detected ->
                                    DetectedFinancialAccountRow(
                                        detected = detected,
                                        categoryIcon = Icons.AutoMirrored.Filled.TrendingUp,
                                        accentColor = purplePrimary,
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
                                    if (index < detectedInvestments.size - 1) {
                                        HorizontalDivider(color = cardBorderColor.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Empty State (Matching Reference Screenshot)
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
                                    .background(purpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = purplePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "No Holdings Recorded Yet",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "Keep track of your mutual funds, equity portfolios, Sovereign Gold Bonds, or digital gold in one private overview using the options above.",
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
                    val returnDiffMinor = record.currentBalanceMinor - (record.investedAmountMinor ?: record.currentBalanceMinor)
                    val returnDiffPercent = if ((record.investedAmountMinor ?: 0L) > 0L) {
                        (returnDiffMinor.toDouble() / record.investedAmountMinor!!.toDouble()) * 100.0
                    } else null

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
                                    .background(purpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (record.category) {
                                        FinancialCategory.GOLD, FinancialCategory.SILVER -> Icons.Outlined.Diamond
                                        FinancialCategory.STOCK_ETF -> Icons.AutoMirrored.Outlined.ShowChart
                                        else -> Icons.AutoMirrored.Filled.TrendingUp
                                    },
                                    contentDescription = null,
                                    tint = purplePrimary,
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
                                        color = purpleLight
                                    ) {
                                        Text(
                                            text = record.category.displayName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = purplePrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isManual) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else emeraldSuccess.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (isManual) "Manually Added" else "Broker Synced",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isManual) textSecondary else emeraldSuccess,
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

                                // Units and Price if stored in notes
                                val unitsInfo = remember(record.notes) {
                                    record.notes?.let { note ->
                                        val u = Regex("""Units:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                        val p = Regex("""Price:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
                                        if (!u.isNullOrBlank() && !p.isNullOrBlank()) "$u units @ ₹$p" else u
                                    }
                                }
                                if (!unitsInfo.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = unitsInfo,
                                        fontSize = 11.sp,
                                        color = purplePrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(record.displayBalanceMinor, currency.symbol, currency.code),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = textPrimary
                                )

                                if (returnDiffPercent != null && returnDiffMinor != 0L) {
                                    val isPos = returnDiffMinor > 0L
                                    val retColor = if (isPos) emeraldSuccess else crimsonError
                                    val sign = if (isPos) "+" else ""
                                    Text(
                                        text = "$sign${String.format(Locale.getDefault(), "%.1f", returnDiffPercent)}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = retColor
                                    )
                                }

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
                                            tint = crimsonError,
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
    // DEDICATED ADD / EDIT HOLDING BOTTOM SHEET
    // ==========================================
    if (showAddDialog) {
        AddEditHoldingBottomSheet(
            holdingToEdit = recordToEdit,
            existingHoldings = allInvestmentRecords,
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
                val msg = if (recordToEdit != null) "Holding updated" else "Holding added"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Remove Confirmation Bottom Sheet
    if (recordToDelete != null) {
        val rec = recordToDelete!!
        KaptureConfirmationSheet(
            title = "Remove Holding?",
            message = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your active investments? You can restore it later from Previously Removed.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Delete,
            onConfirm = {
                viewModel.deleteFinancialRecord(rec.id)
                recordToDelete = null
                Toast.makeText(context, "Holding removed successfully", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { recordToDelete = null }
        )
    }

    // Investment Discovery Bottom Sheet (Strict Scope)
    if (showScanPopup) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanPopup = false },
            isGmailConnected = isGmailConnected,
            lockedCategory = FinancialCategory.MUTUAL_FUND,
            sheetTitle = "Discover Investments & Holdings",
            sheetSubtitle = "Tap a period to discover mutual funds, SIPs & demat holdings",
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
                    includeInvestments = true,
                    includeOther = false,
                    isGmailConnected = isGmailConnected
                )
                showScanPopup = false
                Toast.makeText(context, "Scanning investment alerts & SIPs...", Toast.LENGTH_SHORT).show()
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
 * Dedicated, Scheme-Adaptive Add / Edit Holding Bottom Sheet
 */
@Composable
private fun AddEditHoldingBottomSheet(
    holdingToEdit: FinancialRecord?,
    existingHoldings: List<FinancialRecord>,
    currencySymbol: String,
    currencyCode: String,
    onDismissRequest: () -> Unit,
    onDiscoverClick: () -> Unit,
    onSave: (FinancialRecord) -> Unit
) {
    val isEditing = holdingToEdit != null

    // Determine initial type option
    val initialType = remember(holdingToEdit) {
        when (holdingToEdit?.category) {
            FinancialCategory.STOCK_ETF -> InvestmentTypeOption.STOCK
            FinancialCategory.GOLD -> {
                if (holdingToEdit.accountName.contains("SGB", ignoreCase = true) || holdingToEdit.accountName.contains("Sovereign", ignoreCase = true)) {
                    InvestmentTypeOption.SGB
                } else {
                    InvestmentTypeOption.DIGITAL_GOLD
                }
            }
            FinancialCategory.SILVER -> InvestmentTypeOption.SILVER_METALS
            else -> InvestmentTypeOption.MUTUAL_FUND
        }
    }

    var selectedType by remember { mutableStateOf(initialType) }

    // Parse existing metadata from notes if present
    var unitsInput by remember {
        mutableStateOf(
            holdingToEdit?.notes?.let { note ->
                Regex("""Units:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var priceInput by remember {
        mutableStateOf(
            holdingToEdit?.notes?.let { note ->
                Regex("""Price:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }
    var purchaseDateInput by remember {
        mutableStateOf(
            holdingToEdit?.notes?.let { note ->
                Regex("""Purchase Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
    }
    var holdingNameInput by remember { mutableStateOf(holdingToEdit?.accountName ?: "") }
    var investedInput by remember {
        mutableStateOf(
            holdingToEdit?.investedAmountMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var valuationInput by remember {
        mutableStateOf(
            holdingToEdit?.currentBalanceMinor?.let {
                if (it > 0L) (it / 100.0).toString() else ""
            } ?: ""
        )
    }
    var referenceInput by remember {
        mutableStateOf(
            holdingToEdit?.accountNumberMasked?.replace(Regex("[^0-9A-Za-z]"), "") ?: ""
        )
    }
    var isRefMasked by remember { mutableStateOf(true) }
    var notesInput by remember {
        mutableStateOf(
            holdingToEdit?.notes?.let { note ->
                Regex("""Remarks:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
            } ?: ""
        )
    }

    // Platform / Broker Search State
    var isBrokerDropdownExpanded by remember { mutableStateOf(false) }
    var brokerSearchQuery by remember { mutableStateOf(holdingToEdit?.institutionOrIssuer ?: "") }

    // Validation & Error states
    var brokerError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var investedError by remember { mutableStateOf<String?>(null) }
    var duplicateError by remember { mutableStateOf<String?>(null) }

    val filteredBrokers = remember(brokerSearchQuery) {
        if (brokerSearchQuery.isBlank()) {
            SUPPORTED_BROKERS_PLATFORMS
        } else {
            val matches = SUPPORTED_BROKERS_PLATFORMS.filter {
                it.contains(brokerSearchQuery, ignoreCase = true)
            }
            if (matches.isEmpty()) listOf("Other Broker / Platform") else matches
        }
    }

    val purplePrimary = Color(0xFF8B5CF6)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    // Auto-update invested amount if units and price are entered
    fun recalculateInvestedIfApplicable() {
        val u = unitsInput.toDoubleOrNull()
        val p = priceInput.toDoubleOrNull()
        if (u != null && p != null && u > 0.0 && p > 0.0) {
            val calc = u * p
            investedInput = String.format(Locale.getDefault(), "%.2f", calc)
            if (valuationInput.isBlank()) {
                valuationInput = investedInput
            }
        }
    }

    KaptureBottomSheet(
        onDismissRequest = onDismissRequest,
        title = if (isEditing) "Edit Holding" else "Add Holding",
        subtitle = if (isEditing) "Update your investment details and valuation" else "Record mutual funds, equity portfolios, ETFs, or gold holdings"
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
                            text = "Auto-detect investments from broker SIP & demat alerts?",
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

            // 1. INVESTMENT TYPE SELECTOR
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Investment Type *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(InvestmentTypeOption.values()) { opt ->
                        val isSelected = selectedType == opt
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) purplePrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) purplePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable {
                                selectedType = opt
                                if (holdingNameInput.isBlank()) {
                                    holdingNameInput = opt.nameHint.removePrefix("e.g. ")
                                }
                            }
                        ) {
                            Text(
                                text = opt.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. PLATFORM / BROKER SEARCHABLE DROPDOWN
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Platform / Broker / AMC *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = brokerSearchQuery,
                        onValueChange = {
                            brokerSearchQuery = it
                            isBrokerDropdownExpanded = true
                            brokerError = null
                            duplicateError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search or select broker (e.g. Zerodha, Groww)", fontSize = 13.sp) },
                        trailingIcon = {
                            if (brokerSearchQuery.isNotBlank()) {
                                IconButton(onClick = {
                                    brokerSearchQuery = ""
                                    isBrokerDropdownExpanded = true
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        isError = brokerError != null
                    )

                    DropdownMenu(
                        expanded = isBrokerDropdownExpanded,
                        onDismissRequest = { isBrokerDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        filteredBrokers.forEach { broker ->
                            DropdownMenuItem(
                                text = { Text(broker, fontSize = 13.sp) },
                                onClick = {
                                    brokerSearchQuery = broker
                                    isBrokerDropdownExpanded = false
                                    brokerError = null
                                }
                            )
                        }
                    }
                }
                if (brokerError != null) {
                    Text(text = brokerError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }

            // 3. INVESTMENT / ASSET NAME
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Holding / Asset Name *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = holdingNameInput,
                    onValueChange = {
                        holdingNameInput = it
                        nameError = null
                        duplicateError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(selectedType.nameHint, fontSize = 13.sp) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = nameError != null
                )
                if (nameError != null) {
                    Text(text = nameError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }

            // 4. UNITS & PURCHASE PRICE (Auto-calculates Invested Amount)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${selectedType.unitName} (Quantity)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    OutlinedTextField(
                        value = unitsInput,
                        onValueChange = {
                            unitsInput = it
                            recalculateInvestedIfApplicable()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. 25.5", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Buy Price (₹)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = {
                            priceInput = it
                            recalculateInvestedIfApplicable()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. 142.50", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

            // 5. INVESTED AMOUNT & CURRENT VALUATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Invested Amount (₹) *",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    OutlinedTextField(
                        value = investedInput,
                        onValueChange = {
                            investedInput = it
                            investedError = null
                            if (valuationInput.isBlank()) {
                                valuationInput = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("0.00", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        isError = investedError != null
                    )
                    if (investedError != null) {
                        Text(text = investedError!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Current Valuation (₹)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    OutlinedTextField(
                        value = valuationInput,
                        onValueChange = { valuationInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("0.00", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

            // 6. FOLIO / DEMAT REFERENCE (Masked toggle)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${selectedType.idLabel} (Optional)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = referenceInput,
                    onValueChange = { referenceInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 12345678", fontSize = 13.sp) },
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

            // 7. PURCHASE DATE
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Purchase Date (YYYY-MM-DD)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = purchaseDateInput,
                    onValueChange = { purchaseDateInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("YYYY-MM-DD", fontSize = 13.sp) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = textSecondary
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // 8. NOTES & REMARKS
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Notes (Optional)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Long-term SIP, purchased on Akshaya Tritiya, etc.", fontSize = 13.sp) },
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
                        if (brokerSearchQuery.isBlank()) {
                            brokerError = "Please select or enter broker / platform"
                            hasError = true
                        }
                        if (holdingNameInput.isBlank()) {
                            nameError = "Please enter holding or asset name"
                            hasError = true
                        }
                        val invMinor = CurrencyFormatter.parseToMinor(investedInput)
                        if (invMinor <= 0L) {
                            investedError = "Please enter a valid invested amount"
                            hasError = true
                        }

                        if (hasError) return@Button

                        val valMinor = if (valuationInput.isNotBlank()) {
                            CurrencyFormatter.parseToMinor(valuationInput)
                        } else invMinor

                        // Duplicate prevention
                        val cleanBroker = brokerSearchQuery.trim()
                        val cleanName = holdingNameInput.trim()
                        val cleanRef = referenceInput.trim()

                        val isDuplicate = existingHoldings.any { existing ->
                            existing.id != holdingToEdit?.id &&
                                    existing.institutionOrIssuer.equals(cleanBroker, ignoreCase = true) &&
                                    (existing.accountName.equals(cleanName, ignoreCase = true) ||
                                            (cleanRef.isNotBlank() && existing.accountNumberMasked?.endsWith(cleanRef.takeLast(4)) == true))
                        }

                        if (isDuplicate && duplicateError == null) {
                            duplicateError = "A holding with similar name/reference at $cleanBroker already exists. Tap Save again to proceed."
                            return@Button
                        }

                        val structuredNotes = buildString {
                            append("Type: ${selectedType.label}")
                            if (unitsInput.isNotBlank()) append(" | Units: ${unitsInput.trim()}")
                            if (priceInput.isNotBlank()) append(" | Price: ${priceInput.trim()}")
                            if (purchaseDateInput.isNotBlank()) append(" | Purchase Date: ${purchaseDateInput.trim()}")
                            if (notesInput.isNotBlank()) append(" | Remarks: ${notesInput.trim()}")
                        }

                        val maskedRef = if (cleanRef.isNotBlank()) {
                            "•••• ${cleanRef.takeLast(4)}"
                        } else holdingToEdit?.accountNumberMasked

                        val updatedRecord = FinancialRecord(
                            id = holdingToEdit?.id ?: UUID.randomUUID().toString(),
                            category = selectedType.category,
                            institutionOrIssuer = cleanBroker,
                            accountName = cleanName,
                            accountNumberMasked = maskedRef,
                            currentBalanceMinor = valMinor,
                            investedAmountMinor = invMinor,
                            currencyCode = currencyCode.ifBlank { "INR" },
                            isAsset = true,
                            isLiquid = selectedType.category != FinancialCategory.GOLD && selectedType.category != FinancialCategory.SILVER,
                            source = holdingToEdit?.source ?: FinancialRecordSource.MANUAL,
                            providerStatus = holdingToEdit?.providerStatus ?: FinancialRecordProviderStatus.MANUAL,
                            balanceReportedByProvider = valMinor,
                            balanceReportedAt = System.currentTimeMillis(),
                            notes = structuredNotes
                        )
                        onSave(updatedRecord)
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                ) {
                    Text(
                        text = if (isEditing) "Save Changes" else "Save Holding",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
