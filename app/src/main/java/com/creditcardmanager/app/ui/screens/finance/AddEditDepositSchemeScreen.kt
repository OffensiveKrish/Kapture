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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
import com.creditcardmanager.app.ui.components.BankSelectionModal
import com.creditcardmanager.app.ui.components.BankSelectorField
import com.creditcardmanager.app.ui.components.FinancialRecordVisualCard
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.pow

private data class SchemeTypeOption(
    val category: FinancialCategory,
    val label: String,
    val defaultRate: Double,
    val defaultTenureYears: Double,
    val defaultLockIn: Boolean
)

private val SCHEME_OPTIONS = listOf(
    SchemeTypeOption(FinancialCategory.FIXED_DEPOSIT, "Fixed Deposit (FD)", 7.10, 1.0, false),
    SchemeTypeOption(FinancialCategory.RECURRING_DEPOSIT, "Recurring Deposit (RD)", 6.80, 1.0, false),
    SchemeTypeOption(FinancialCategory.PPF, "Public Provident Fund (PPF)", 7.10, 15.0, true),
    SchemeTypeOption(FinancialCategory.EPF, "Employee PF (EPF)", 8.25, 20.0, true),
    SchemeTypeOption(FinancialCategory.NPS, "National Pension (NPS)", 9.50, 25.0, true),
    SchemeTypeOption(FinancialCategory.GOVT_SCHEME, "Govt / Post Office Scheme", 7.50, 5.0, true)
)

private val POPULAR_DEPOSIT_INSTITUTIONS = listOf(
    "State Bank of India",
    "Post Office",
    "HDFC Bank",
    "ICICI Bank",
    "EPFO",
    "Axis Bank",
    "Punjab National Bank",
    "Bank of Baroda",
    "Kotak Mahindra Bank",
    "Canara Bank"
)

private val COMPOUNDING_FREQUENCIES = listOf(
    "Quarterly (Standard FD)" to 4,
    "Cumulative at Maturity" to 1,
    "Half-Yearly" to 2,
    "Monthly (Payout)" to 12
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDepositSchemeScreen(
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
            ?: FinancialCategory.FIXED_DEPOSIT
    }

    var selectedSchemeCategory by remember { mutableStateOf(initialSelectedCat) }
    var institution by remember { mutableStateOf(existingRecord?.institutionOrIssuer ?: "") }
    var schemeName by remember { mutableStateOf(existingRecord?.accountName ?: "") }
    var accountOrFolioNumber by remember { mutableStateOf("") }
    var lastFourDigits by remember {
        mutableStateOf(existingRecord?.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: "")
    }
    var principalText by remember {
        mutableStateOf(
            existingRecord?.let {
                val amt = if (it.investedAmountMinor != null && it.investedAmountMinor > 0) {
                    it.investedAmountMinor / 100.0
                } else {
                    it.currentBalanceMinor / 100.0
                }
                amt.toString()
            } ?: ""
        )
    }
    var interestRateText by remember {
        mutableStateOf(existingRecord?.interestRateOrApr?.toString() ?: "7.10")
    }
    var tenureYearsText by remember { mutableStateOf("1") }
    var tenureMonthsText by remember { mutableStateOf("0") }
    var compoundingFreq by remember { mutableStateOf("Quarterly (Standard FD)") }
    var startDateText by remember { mutableStateOf("") }
    var maturityDateText by remember { mutableStateOf("") }
    var maturityValueText by remember {
        mutableStateOf(
            existingRecord?.maturityAmountMinor?.let { (it / 100.0).toString() } ?: ""
        )
    }
    var isLiquid by remember { mutableStateOf(existingRecord?.isLiquid ?: false) }
    var notes by remember { mutableStateOf("") }

    var showBankPickerModal by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    LaunchedEffect(existingRecord) {
        if (existingRecord != null) {
            selectedSchemeCategory = existingRecord.category
            institution = existingRecord.institutionOrIssuer
            schemeName = existingRecord.accountName
            val digits = existingRecord.accountNumberMasked?.filter { it.isDigit() } ?: ""
            lastFourDigits = if (digits.length >= 4) digits.takeLast(4) else digits
            accountOrFolioNumber = existingRecord.accountNumberMasked ?: ""
            interestRateText = existingRecord.interestRateOrApr?.toString() ?: "7.10"
            isLiquid = existingRecord.isLiquid

            if (existingRecord.maturityOrDueDate != null) {
                maturityDateText = dateFormat.format(Date(existingRecord.maturityOrDueDate))
            }
            if (existingRecord.maturityAmountMinor != null) {
                maturityValueText = (existingRecord.maturityAmountMinor / 100.0).toString()
            }

            val rawNotes = existingRecord.notes
            val tenureMatch = Regex("""Tenure:\s*([^|]+)""").find(rawNotes)
            if (tenureMatch != null) {
                val t = tenureMatch.groupValues[1].trim()
                if (t.contains("Yr", ignoreCase = true)) {
                    tenureYearsText = t.filter { it.isDigit() }
                }
            }
            val startMatch = Regex("""Start:\s*([^|]+)""").find(rawNotes)
            if (startMatch != null) {
                startDateText = startMatch.groupValues[1].trim()
            }

            val userNotes = rawNotes.substringAfterLast("|", "").trim()
            notes = if (userNotes.isNotBlank() && !userNotes.startsWith("Status:") && !userNotes.startsWith("Tenure:") && !userNotes.startsWith("Start:")) userNotes else ""
        } else {
            if (startDateText.isBlank()) {
                startDateText = dateFormat.format(Date())
            }
        }
    }

    // Auto-calculate maturity value when principal, rate, or tenure changes
    fun calculateMaturity(): Double {
        val p = principalText.toDoubleOrNull() ?: return 0.0
        val r = (interestRateText.toDoubleOrNull() ?: 0.0) / 100.0
        val y = tenureYearsText.toDoubleOrNull() ?: 0.0
        val m = tenureMonthsText.toDoubleOrNull() ?: 0.0
        val totalYears = y + (m / 12.0)
        if (totalYears <= 0.0 || p <= 0.0) return p

        return when (selectedSchemeCategory) {
            FinancialCategory.RECURRING_DEPOSIT -> {
                // Monthly recurring deposit calculation: n compounding
                val n = 4.0 // quarterly
                val totalMonths = (totalYears * 12).toInt()
                var maturity = 0.0
                for (i in 1..totalMonths) {
                    val monthsRemaining = totalMonths - i + 1
                    val t = monthsRemaining / 12.0
                    maturity += p * (1 + r / n).pow(n * t)
                }
                maturity
            }
            FinancialCategory.PPF, FinancialCategory.EPF -> {
                // Annual compound interest
                p * (1 + r).pow(totalYears)
            }
            else -> {
                // Compound interest A = P * (1 + r/n)^(n*t)
                val n = COMPOUNDING_FREQUENCIES.firstOrNull { it.first == compoundingFreq }?.second?.toDouble() ?: 4.0
                p * (1.0 + r / n).pow(n * totalYears)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRecord != null) "Edit Deposit / Scheme" else "Add Deposit / Scheme",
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
            val previewPrincipalMinor = (principalText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewMaturityMinor = (maturityValueText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewRecord = remember(
                selectedSchemeCategory,
                institution,
                schemeName,
                lastFourDigits,
                previewPrincipalMinor,
                previewMaturityMinor,
                interestRateText
            ) {
                FinancialRecord(
                    id = existingRecord?.id ?: "preview",
                    category = selectedSchemeCategory,
                    institutionOrIssuer = institution.ifBlank { "Institution / Bank" },
                    accountName = schemeName.ifBlank { selectedSchemeCategory.displayName },
                    accountNumberMasked = lastFourDigits.ifBlank { "0000" },
                    currentBalanceMinor = if (previewMaturityMinor > 0) previewMaturityMinor else previewPrincipalMinor,
                    investedAmountMinor = previewPrincipalMinor,
                    interestRateOrApr = interestRateText.toDoubleOrNull(),
                    maturityAmountMinor = previewMaturityMinor,
                    currencyCode = "INR"
                )
            }

            FinancialRecordVisualCard(
                record = previewRecord,
                holderName = userProfile?.displayName ?: localUserName.takeIf { it.isNotBlank() } ?: "PRIMARY HOLDER",
                currencySymbol = currency.symbol,
                currencyCode = currency.code,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Scheme Type Selection Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Deposit / Scheme Type *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(SCHEME_OPTIONS) { opt ->
                        val selected = selectedSchemeCategory == opt.category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSchemeCategory = opt.category
                                if (schemeName.isBlank() || SCHEME_OPTIONS.any { it.label == schemeName }) {
                                    schemeName = opt.label
                                }
                                interestRateText = opt.defaultRate.toString()
                                tenureYearsText = opt.defaultTenureYears.toInt().toString()
                                isLiquid = !opt.defaultLockIn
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

            // 3. Bank / Post Office / Institution Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Bank / Post Office / Institution *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                BankSelectorField(
                    bankName = institution,
                    placeholder = "Select or search Bank, Post Office or EPFO",
                    onClick = { showBankPickerModal = true }
                )

                // Quick preset pills for popular deposit providers
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(POPULAR_DEPOSIT_INSTITUTIONS) { inst ->
                        SuggestionChip(
                            onClick = {
                                institution = inst
                                if (schemeName.isBlank()) {
                                    schemeName = "$inst ${selectedSchemeCategory.displayName}"
                                }
                                errorMessage = null
                            },
                            label = { Text(inst, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // 4. Scheme Name / Nickname
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = schemeName,
                    onValueChange = {
                        schemeName = it
                        errorMessage = null
                    },
                    label = { Text("Scheme / Account Name *") },
                    placeholder = { Text("e.g. 5-Year Tax Saver FD, SBI PPF Account") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 5. Account / Certificate / UAN / Last 4 Digits
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = accountOrFolioNumber,
                    onValueChange = {
                        accountOrFolioNumber = it
                        val digits = it.filter { ch -> ch.isDigit() }
                        if (digits.length >= 4) {
                            lastFourDigits = digits.takeLast(4)
                        } else if (digits.isNotEmpty()) {
                            lastFourDigits = digits
                        }
                    },
                    label = { Text("Full / Masked Acc No.") },
                    placeholder = { Text("e.g. FD4892XXXXX") },
                    singleLine = true,
                    modifier = Modifier.weight(1.5f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = lastFourDigits,
                    onValueChange = {
                        val filtered = it.filter { ch -> ch.isDigit() }.take(4)
                        lastFourDigits = filtered
                    },
                    label = { Text("Last 4 *") },
                    placeholder = { Text("5224") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 6. Principal Amount & Interest Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = principalText,
                    onValueChange = {
                        principalText = it
                        errorMessage = null
                        val calc = calculateMaturity()
                        if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                    },
                    label = { Text("Principal Amount (${currency.symbol}) *") },
                    placeholder = { Text("e.g. 100000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = interestRateText,
                    onValueChange = {
                        interestRateText = it
                        val calc = calculateMaturity()
                        if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                    },
                    label = { Text("Interest Rate (% p.a.)") },
                    placeholder = { Text("7.10") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 7. Tenure (Years & Months)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = tenureYearsText,
                    onValueChange = {
                        tenureYearsText = it.filter { ch -> ch.isDigit() }
                        val calc = calculateMaturity()
                        if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                    },
                    label = { Text("Tenure (Years)") },
                    placeholder = { Text("1") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = tenureMonthsText,
                    onValueChange = {
                        tenureMonthsText = it.filter { ch -> ch.isDigit() }
                        val calc = calculateMaturity()
                        if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                    },
                    label = { Text("Tenure (Months)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 8. Compounding Frequency Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Compounding Frequency",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(COMPOUNDING_FREQUENCIES) { (freq, _) ->
                        FilterChip(
                            selected = compoundingFreq == freq,
                            onClick = {
                                compoundingFreq = freq
                                val calc = calculateMaturity()
                                if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                            },
                            label = { Text(freq, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // 9. Maturity Value & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = maturityValueText,
                    onValueChange = { maturityValueText = it },
                    label = { Text("Maturity Value (${currency.symbol})") },
                    placeholder = { Text("Auto-calculated or enter") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        val calc = calculateMaturity()
                        if (calc > 0) maturityValueText = String.format(Locale.US, "%.0f", calc)
                    },
                    modifier = Modifier.weight(0.7f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = "Calc", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Auto", fontSize = 12.sp)
                }
            }

            // Dates (Start Date and Maturity Date)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = startDateText,
                    onValueChange = { startDateText = it },
                    label = { Text("Start Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = maturityDateText,
                    onValueChange = { maturityDateText = it },
                    label = { Text("Maturity Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 10. Liquid Emergency / Premature Withdrawal Option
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
                            text = "Premature Liquidity / Non-locked",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Can be closed or withdrawn before maturity in emergencies",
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
                placeholder = { Text("e.g. Branch reference, auto-renewal settings") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            // Error Display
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

            // Save / Update Action Button
            Button(
                onClick = {
                    val inst = institution.trim()
                    if (inst.isBlank()) {
                        errorMessage = "Please enter or select the Institution / Bank."
                        return@Button
                    }
                    val name = schemeName.trim()
                    if (name.isBlank()) {
                        errorMessage = "Please enter the Scheme or Account Name."
                        return@Button
                    }
                    val pVal = principalText.toDoubleOrNull()
                    if (pVal == null || pVal <= 0.0) {
                        errorMessage = "Please enter a valid principal deposit amount."
                        return@Button
                    }

                    val rate = interestRateText.toDoubleOrNull()
                    val pMinor = (pVal * 100.0).toLong()
                    val matMinor = maturityValueText.toDoubleOrNull()?.let { (it * 100.0).toLong() }
                    val finalDigits = lastFourDigits.trim().takeIf { it.isNotBlank() } ?: "0000"

                    // Duplicate prevention check
                    val isDuplicate = records.any { rec ->
                        rec.id != existingRecord?.id &&
                            rec.category == selectedSchemeCategory &&
                            rec.institutionOrIssuer.equals(inst, ignoreCase = true) &&
                            (rec.accountNumberMasked?.endsWith(finalDigits) == true ||
                                rec.accountName.equals(name, ignoreCase = true))
                    }
                    if (isDuplicate) {
                        errorMessage = "A ${selectedSchemeCategory.displayName} for $inst with matching details already exists."
                        return@Button
                    }

                    val tenureDesc = if (tenureYearsText.isNotBlank()) "${tenureYearsText}Y" else ""
                    val metadataNotes = buildString {
                        if (tenureDesc.isNotBlank()) append("Tenure: $tenureDesc | ")
                        if (startDateText.isNotBlank()) append("Start: $startDateText | ")
                        if (notes.isNotBlank()) append(notes.trim())
                    }.trim().trimEnd('|').trim()

                    var matDateMs: Long? = null
                    if (maturityDateText.isNotBlank()) {
                        try {
                            matDateMs = dateFormat.parse(maturityDateText)?.time
                        } catch (_: Exception) {}
                    }

                    val recordToSave = existingRecord?.copy(
                        category = selectedSchemeCategory,
                        institutionOrIssuer = inst,
                        accountName = name,
                        accountNumberMasked = finalDigits,
                        currentBalanceMinor = matMinor ?: pMinor,
                        investedAmountMinor = pMinor,
                        interestRateOrApr = rate,
                        maturityAmountMinor = matMinor,
                        maturityOrDueDate = matDateMs,
                        isAsset = true,
                        isLiquid = isLiquid,
                        notes = metadataNotes,
                        lastUpdatedTimestamp = System.currentTimeMillis()
                    ) ?: FinancialRecord(
                        id = UUID.randomUUID().toString(),
                        category = selectedSchemeCategory,
                        institutionOrIssuer = inst,
                        accountName = name,
                        accountNumberMasked = finalDigits,
                        currentBalanceMinor = matMinor ?: pMinor,
                        investedAmountMinor = pMinor,
                        interestRateOrApr = rate,
                        maturityAmountMinor = matMinor,
                        maturityOrDueDate = matDateMs,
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
                    text = if (existingRecord != null) "Update Deposit / Scheme" else "Save Deposit / Scheme",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showBankPickerModal) {
        BankSelectionModal(
            selectedBankName = institution,
            onSelectBank = { item ->
                institution = item.bankName
                if (schemeName.isBlank()) {
                    schemeName = "${item.bankName} ${selectedSchemeCategory.displayName}"
                }
                errorMessage = null
                showBankPickerModal = false
            },
            onDismissRequest = { showBankPickerModal = false }
        )
    }
}
