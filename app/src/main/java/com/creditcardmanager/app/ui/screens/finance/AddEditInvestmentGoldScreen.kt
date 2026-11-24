package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.FinancialRecordVisualCard
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

private data class InvestGoldTypeOption(
    val category: FinancialCategory,
    val label: String,
    val unitLabel: String
)

private val INVESTMENT_TYPE_OPTIONS = listOf(
    InvestGoldTypeOption(FinancialCategory.MUTUAL_FUND, "Mutual Funds", "Units"),
    InvestGoldTypeOption(FinancialCategory.STOCK_ETF, "Stocks & ETFs", "Shares"),
    InvestGoldTypeOption(FinancialCategory.GOLD, "Gold (24K / 22K)", "Grams"),
    InvestGoldTypeOption(FinancialCategory.SILVER, "Silver", "Grams")
)

private val POPULAR_INVESTMENT_PLATFORMS = listOf(
    "Zerodha",
    "Groww",
    "Upstox",
    "Angel One",
    "ICICI Direct",
    "HDFC Sky",
    "SBI Mutual Fund",
    "Nippon India",
    "Tanishq / MMTC",
    "Physical Safe / Locker"
)

// Indicative benchmark market rates for gold & silver
private const val REF_24K_GOLD_PER_GRAM = 7850.0
private const val REF_22K_GOLD_PER_GRAM = 7200.0
private const val REF_SILVER_PER_GRAM = 96.0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInvestmentGoldScreen(
    viewModel: AppViewModel,
    recordId: String?,
    initialCategory: FinancialCategory? = null,
    onBack: () -> Unit
) {
    val records by viewModel.financialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val localUserName by viewModel.localUserName.collectAsState()

    val existingRecord = remember(recordId, records) {
        records.firstOrNull { it.id == recordId }
    }

    val initialSelectedCat = remember(existingRecord, initialCategory) {
        existingRecord?.category
            ?: initialCategory
            ?: FinancialCategory.MUTUAL_FUND
    }

    var selectedCategory by remember { mutableStateOf(initialSelectedCat) }
    var platform by remember { mutableStateOf(existingRecord?.institutionOrIssuer ?: "Zerodha") }
    var assetName by remember { mutableStateOf(existingRecord?.accountName ?: "") }
    var folioOrDematNumber by remember { mutableStateOf("") }
    var unitsQuantityText by remember { mutableStateOf("") }
    var buyPricePerUnitText by remember { mutableStateOf("") }
    var investedAmountText by remember {
        mutableStateOf(
            existingRecord?.investedAmountMinor?.let { (it / 100.0).toString() } ?: ""
        )
    }
    var currentValuationText by remember {
        mutableStateOf(
            existingRecord?.let { (it.currentBalanceMinor / 100.0).toString() } ?: ""
        )
    }
    var purchaseDateText by remember { mutableStateOf("") }
    var isLiquid by remember { mutableStateOf(existingRecord?.isLiquid ?: false) }
    var notes by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isPreciousMetal = selectedCategory == FinancialCategory.GOLD || selectedCategory == FinancialCategory.SILVER
    val unitLabel = remember(selectedCategory) {
        when (selectedCategory) {
            FinancialCategory.GOLD, FinancialCategory.SILVER -> "Grams"
            FinancialCategory.STOCK_ETF -> "Shares / Qty"
            FinancialCategory.MUTUAL_FUND -> "Units"
            else -> "Quantity"
        }
    }

    LaunchedEffect(existingRecord) {
        if (existingRecord != null) {
            selectedCategory = existingRecord.category
            platform = existingRecord.institutionOrIssuer
            assetName = existingRecord.accountName
            folioOrDematNumber = existingRecord.accountNumberMasked ?: ""
            investedAmountText = existingRecord.investedAmountMinor?.let { (it / 100.0).toString() } ?: ""
            currentValuationText = (existingRecord.currentBalanceMinor / 100.0).toString()
            isLiquid = existingRecord.isLiquid

            val rawNotes = existingRecord.notes
            val qtyMatch = Regex("""Qty:\s*([0-9.]+)""").find(rawNotes)
            if (qtyMatch != null) {
                unitsQuantityText = qtyMatch.groupValues[1]
            }
            val buyMatch = Regex("""BuyRate:\s*([0-9.]+)""").find(rawNotes)
            if (buyMatch != null) {
                buyPricePerUnitText = buyMatch.groupValues[1]
            }
            val dateMatch = Regex("""Date:\s*([^|]+)""").find(rawNotes)
            if (dateMatch != null) {
                purchaseDateText = dateMatch.groupValues[1].trim()
            }

            val userNotes = rawNotes.substringAfterLast("|", "").trim()
            notes = if (userNotes.isNotBlank() && !userNotes.startsWith("Qty:") && !userNotes.startsWith("BuyRate:") && !userNotes.startsWith("Date:")) userNotes else ""
        }
    }

    // Auto calculate invested amount if units and buy price are provided
    fun autoCalcInvested() {
        val qty = unitsQuantityText.toDoubleOrNull() ?: return
        val price = buyPricePerUnitText.toDoubleOrNull() ?: return
        if (qty > 0 && price > 0) {
            investedAmountText = String.format(Locale.US, "%.2f", qty * price)
        }
    }

    // Live Gain / Loss calculation
    val investedVal = investedAmountText.toDoubleOrNull() ?: 0.0
    val currentVal = currentValuationText.toDoubleOrNull() ?: 0.0
    val gainLoss = if (investedVal > 0 && currentVal > 0) currentVal - investedVal else 0.0
    val gainLossPct = if (investedVal > 0 && currentVal > 0) (gainLoss / investedVal) * 100.0 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRecord != null) "Edit ${selectedCategory.displayName}" else "Add Investment / Gold",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (existingRecord != null) {
                        IconButton(onClick = {
                            viewModel.deleteFinancialRecord(existingRecord.id)
                            onBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose500)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Interactive Visual Card Preview
            val previewCurrentMinor = (currentVal * 100.0).toLong()
            val previewInvestedMinor = (investedVal * 100.0).toLong()
            val previewRecord = remember(
                selectedCategory,
                platform,
                assetName,
                previewCurrentMinor,
                previewInvestedMinor,
                gainLossPct
            ) {
                FinancialRecord(
                    id = existingRecord?.id ?: "preview",
                    category = selectedCategory,
                    institutionOrIssuer = platform.ifBlank { "Broker / Platform" },
                    accountName = assetName.ifBlank { selectedCategory.displayName },
                    accountNumberMasked = folioOrDematNumber.ifBlank { "DEMAT" },
                    currentBalanceMinor = previewCurrentMinor,
                    investedAmountMinor = previewInvestedMinor,
                    interestRateOrApr = if (gainLossPct != 0.0) gainLossPct else null,
                    currencyCode = "INR"
                )
            }

            FinancialRecordVisualCard(
                record = previewRecord,
                holderName = userProfile?.displayName ?: localUserName.takeIf { it.isNotBlank() } ?: "PORTFOLIO HOLDER",
                currencySymbol = currency.symbol,
                currencyCode = currency.code,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Investment Category Selection Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Asset / Investment Category *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(INVESTMENT_TYPE_OPTIONS) { opt ->
                        val selected = selectedCategory == opt.category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategory = opt.category
                                if (opt.category == FinancialCategory.GOLD && (platform == "Zerodha" || platform.isBlank())) {
                                    platform = "Tanishq / MMTC"
                                    if (assetName.isBlank()) assetName = "24K Physical Gold"
                                } else if (opt.category == FinancialCategory.SILVER && (platform == "Zerodha" || platform.isBlank())) {
                                    platform = "Physical Safe / Locker"
                                    if (assetName.isBlank()) assetName = "Silver Bullion"
                                }
                                errorMessage = null
                            },
                            label = { Text(opt.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // 3. Platform / Broker / Provider
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = platform,
                    onValueChange = {
                        platform = it
                        errorMessage = null
                    },
                    label = { Text("Platform / Broker / AMC / Vault *") },
                    placeholder = { Text("e.g. Zerodha, Groww, Angel One, Tanishq") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(POPULAR_INVESTMENT_PLATFORMS) { p ->
                        SuggestionChip(
                            onClick = {
                                platform = p
                                errorMessage = null
                            },
                            label = { Text(p, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // 4. Asset / Fund Name
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = assetName,
                    onValueChange = {
                        assetName = it
                        errorMessage = null
                    },
                    label = { Text("Fund / Stock / Holding Name *") },
                    placeholder = {
                        Text(
                            when (selectedCategory) {
                                FinancialCategory.GOLD -> "e.g. 24K Gold Bar, Sovereign Gold Bond"
                                FinancialCategory.SILVER -> "e.g. 999 Silver Coin 100g"
                                FinancialCategory.MUTUAL_FUND -> "e.g. Parag Parikh Flexi Cap Direct Growth"
                                else -> "e.g. Reliance Industries, Nifty 50 ETF"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 5. Precious Metal Quick Helpers (if Gold or Silver)
            if (isPreciousMetal) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Market Reference Rates",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Tap a rate to set current valuation automatically for ${unitsQuantityText.ifBlank { "0" }} grams:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            if (selectedCategory == FinancialCategory.GOLD) {
                                OutlinedButton(
                                    onClick = {
                                        val g = unitsQuantityText.toDoubleOrNull() ?: 1.0
                                        currentValuationText = String.format(Locale.US, "%.0f", g * REF_24K_GOLD_PER_GRAM)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("24K (₹7,850/g)", fontSize = 11.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val g = unitsQuantityText.toDoubleOrNull() ?: 1.0
                                        currentValuationText = String.format(Locale.US, "%.0f", g * REF_22K_GOLD_PER_GRAM)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("22K (₹7,200/g)", fontSize = 11.sp)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        val g = unitsQuantityText.toDoubleOrNull() ?: 100.0
                                        currentValuationText = String.format(Locale.US, "%.0f", g * REF_SILVER_PER_GRAM)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Silver (₹96/g)", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 6. Units/Quantity & Buy Price per unit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = unitsQuantityText,
                    onValueChange = {
                        unitsQuantityText = it
                        autoCalcInvested()
                    },
                    label = { Text("Quantity ($unitLabel)") },
                    placeholder = { Text(if (isPreciousMetal) "e.g. 10.5" else "e.g. 250") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = buyPricePerUnitText,
                    onValueChange = {
                        buyPricePerUnitText = it
                        autoCalcInvested()
                    },
                    label = { Text("Buy Price / NAV (${currency.symbol})") },
                    placeholder = { Text(if (isPreciousMetal) "e.g. 7400" else "e.g. 154.20") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 7. Invested Amount & Current Valuation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = investedAmountText,
                    onValueChange = {
                        investedAmountText = it
                        errorMessage = null
                    },
                    label = { Text("Invested Amount (${currency.symbol}) *") },
                    placeholder = { Text("e.g. 50000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = currentValuationText,
                    onValueChange = {
                        currentValuationText = it
                        errorMessage = null
                    },
                    label = { Text("Current Value (${currency.symbol}) *") },
                    placeholder = { Text("e.g. 58000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 8. Live Returns & Gain / Loss Indicator
            if (investedVal > 0 && currentVal > 0) {
                val isPositive = gainLoss >= 0
                val accentColor = if (isPositive) Emerald500 else Rose500
                Surface(
                    color = accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isPositive) "Total Profit / Gain" else "Total Loss",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = accentColor
                            )
                        }

                        Text(
                            text = "${if (isPositive) "+" else ""}${currency.symbol}${String.format(Locale.US, "%,.2f", gainLoss)} (${if (isPositive) "+" else ""}${String.format(Locale.US, "%.2f", gainLossPct)}%)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = accentColor
                        )
                    }
                }
            }

            // 9. Folio / Demat ID & Purchase Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = folioOrDematNumber,
                    onValueChange = { folioOrDematNumber = it },
                    label = { Text("Folio / Demat No.") },
                    placeholder = { Text("e.g. 12081600XXXX") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = purchaseDateText,
                    onValueChange = { purchaseDateText = it },
                    label = { Text("Purchase Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 10. High Liquidity (Can be liquidated within 2 days)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Liquid Emergency Holding",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Can be quickly sold & settled to bank in 1-2 business days",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isLiquid,
                        onCheckedChange = { isLiquid = it }
                    )
                }
            }

            // 11. Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("e.g. SIP frequency, nominee, physical certificate location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            // Error Message Banner
            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Save / Update Button
            Button(
                onClick = {
                    val pName = platform.trim()
                    if (pName.isBlank()) {
                        errorMessage = "Please enter the Broker, Platform or AMC name."
                        return@Button
                    }
                    val aName = assetName.trim()
                    if (aName.isBlank()) {
                        errorMessage = "Please enter the Holding or Asset name."
                        return@Button
                    }
                    val cVal = currentValuationText.toDoubleOrNull()
                    val iVal = investedAmountText.toDoubleOrNull()
                    if ((cVal == null || cVal <= 0.0) && (iVal == null || iVal <= 0.0)) {
                        errorMessage = "Please enter either the Invested Amount or Current Valuation."
                        return@Button
                    }

                    val finalCurrentMinor = ((cVal ?: iVal ?: 0.0) * 100.0).toLong()
                    val finalInvestedMinor = ((iVal ?: cVal ?: 0.0) * 100.0).toLong()

                    // Check for duplicate
                    val isDuplicate = records.any { rec ->
                        rec.id != existingRecord?.id &&
                            rec.category == selectedCategory &&
                            rec.institutionOrIssuer.equals(pName, ignoreCase = true) &&
                            rec.accountName.equals(aName, ignoreCase = true)
                    }
                    if (isDuplicate) {
                        errorMessage = "An investment holding '$aName' under '$pName' already exists."
                        return@Button
                    }

                    val metadataNotes = buildString {
                        if (unitsQuantityText.isNotBlank()) append("Qty: $unitsQuantityText | ")
                        if (buyPricePerUnitText.isNotBlank()) append("BuyRate: $buyPricePerUnitText | ")
                        if (purchaseDateText.isNotBlank()) append("Date: $purchaseDateText | ")
                        if (notes.isNotBlank()) append(notes.trim())
                    }.trim().trimEnd('|').trim()

                    val maskedAcc = folioOrDematNumber.trim().takeIf { it.isNotBlank() } ?: "DEMAT"

                    val recordToSave = existingRecord?.copy(
                        category = selectedCategory,
                        institutionOrIssuer = pName,
                        accountName = aName,
                        accountNumberMasked = maskedAcc,
                        currentBalanceMinor = finalCurrentMinor,
                        investedAmountMinor = finalInvestedMinor,
                        interestRateOrApr = if (gainLossPct != 0.0) gainLossPct else null,
                        isAsset = true,
                        isLiquid = isLiquid,
                        notes = metadataNotes,
                        lastUpdatedTimestamp = System.currentTimeMillis()
                    ) ?: FinancialRecord(
                        id = UUID.randomUUID().toString(),
                        category = selectedCategory,
                        institutionOrIssuer = pName,
                        accountName = aName,
                        accountNumberMasked = maskedAcc,
                        currentBalanceMinor = finalCurrentMinor,
                        investedAmountMinor = finalInvestedMinor,
                        interestRateOrApr = if (gainLossPct != 0.0) gainLossPct else null,
                        isAsset = true,
                        isLiquid = isLiquid,
                        source = FinancialRecordSource.MANUAL,
                        notes = metadataNotes,
                        lastUpdatedTimestamp = System.currentTimeMillis()
                    )

                    viewModel.saveFinancialRecord(recordToSave)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (existingRecord != null) "Update Investment Holding" else "Save Investment Holding",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
