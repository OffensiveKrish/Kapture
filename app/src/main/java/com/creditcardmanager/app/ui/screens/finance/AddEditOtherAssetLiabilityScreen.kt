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
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

private data class AssetCategoryOption(
    val category: FinancialCategory,
    val title: String,
    val isAsset: Boolean
)

private val ASSET_CATEGORY_OPTIONS = listOf(
    AssetCategoryOption(FinancialCategory.LOAN, "Loan (Liability)", false),
    AssetCategoryOption(FinancialCategory.INSURANCE, "Insurance Policy", true),
    AssetCategoryOption(FinancialCategory.PROPERTY, "Real Estate & Property", true),
    AssetCategoryOption(FinancialCategory.VEHICLE, "Vehicle & Automobile", true),
    AssetCategoryOption(FinancialCategory.OTHER, "Other Asset / Liability", true)
)

private val LOAN_TYPES = listOf("Home Loan", "Personal Loan", "Auto / Car Loan", "Education Loan", "Business Loan", "Gold Loan")
private val INSURANCE_TYPES = listOf("Term Life", "Health & Mediclaim", "Motor / Vehicle", "Endowment / ULIP")
private val PROPERTY_TYPES = listOf("Apartment / Flat", "Villa / House", "Plot / Land", "Commercial Space")
private val VEHICLE_TYPES = listOf("Car / 4-Wheeler", "Motorcycle / Scooter", "Electric Vehicle (EV)", "Commercial Vehicle")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditOtherAssetLiabilityScreen(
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
            ?: FinancialCategory.LOAN
    }

    var selectedCategory by remember { mutableStateOf(initialSelectedCat) }
    var institutionOrProvider by remember { mutableStateOf(existingRecord?.institutionOrIssuer ?: "") }
    var titleOrName by remember { mutableStateOf(existingRecord?.accountName ?: "") }
    var accountNumberOrId by remember { mutableStateOf(existingRecord?.accountNumberMasked ?: "") }
    var lastFourDigits by remember {
        mutableStateOf(existingRecord?.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: "")
    }

    // Amount fields
    var balanceOrValueText by remember {
        mutableStateOf(existingRecord?.let { (it.currentBalanceMinor / 100.0).toString() } ?: "")
    }
    var originalOrCostText by remember {
        mutableStateOf(existingRecord?.investedAmountMinor?.let { (it / 100.0).toString() } ?: "")
    }
    var interestRateText by remember {
        mutableStateOf(existingRecord?.interestRateOrApr?.toString() ?: "")
    }

    // Specific subtype / tag
    var subTypeTag by remember { mutableStateOf("") }
    var monthlyEmiOrPremiumText by remember { mutableStateOf("") }
    var dueDateOrDayText by remember { mutableStateOf("") }
    var locationOrRegNumberText by remember { mutableStateOf("") }

    var isAsset by remember { mutableStateOf(existingRecord?.isAsset ?: (initialSelectedCat != FinancialCategory.LOAN)) }
    var isLiquid by remember { mutableStateOf(existingRecord?.isLiquid ?: false) }
    var notes by remember { mutableStateOf("") }

    var showBankPickerModal by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingRecord) {
        if (existingRecord != null) {
            selectedCategory = existingRecord.category
            institutionOrProvider = existingRecord.institutionOrIssuer
            titleOrName = existingRecord.accountName
            accountNumberOrId = existingRecord.accountNumberMasked ?: ""
            val digits = existingRecord.accountNumberMasked?.filter { it.isDigit() } ?: ""
            lastFourDigits = if (digits.length >= 4) digits.takeLast(4) else digits
            balanceOrValueText = (existingRecord.currentBalanceMinor / 100.0).toString()
            originalOrCostText = existingRecord.investedAmountMinor?.let { (it / 100.0).toString() } ?: ""
            interestRateText = existingRecord.interestRateOrApr?.toString() ?: ""
            isAsset = existingRecord.isAsset
            isLiquid = existingRecord.isLiquid

            val rawNotes = existingRecord.notes
            val emiMatch = Regex("""EMI:\s*([0-9.]+)""").find(rawNotes)
            if (emiMatch != null) monthlyEmiOrPremiumText = emiMatch.groupValues[1]

            val dueMatch = Regex("""Due:\s*([^|]+)""").find(rawNotes)
            if (dueMatch != null) dueDateOrDayText = dueMatch.groupValues[1].trim()

            val subMatch = Regex("""Type:\s*([^|]+)""").find(rawNotes)
            if (subMatch != null) subTypeTag = subMatch.groupValues[1].trim()

            val locMatch = Regex("""Info:\s*([^|]+)""").find(rawNotes)
            if (locMatch != null) locationOrRegNumberText = locMatch.groupValues[1].trim()

            val userNotes = rawNotes.substringAfterLast("|", "").trim()
            notes = if (userNotes.isNotBlank() && !userNotes.startsWith("EMI:") && !userNotes.startsWith("Due:") && !userNotes.startsWith("Type:") && !userNotes.startsWith("Info:")) userNotes else ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRecord != null) "Edit ${selectedCategory.displayName}" else "Add Asset / Liability",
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
            // 1. Live Interactive Card Visual Preview
            val previewBalanceMinor = (balanceOrValueText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewInvestedMinor = (originalOrCostText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewRecord = remember(
                selectedCategory,
                institutionOrProvider,
                titleOrName,
                lastFourDigits,
                previewBalanceMinor,
                previewInvestedMinor,
                isAsset
            ) {
                FinancialRecord(
                    id = existingRecord?.id ?: "preview",
                    category = selectedCategory,
                    institutionOrIssuer = institutionOrProvider.ifBlank { "Institution / Asset" },
                    accountName = titleOrName.ifBlank { selectedCategory.displayName },
                    accountNumberMasked = lastFourDigits.ifBlank { "0000" },
                    currentBalanceMinor = previewBalanceMinor,
                    investedAmountMinor = previewInvestedMinor,
                    interestRateOrApr = interestRateText.toDoubleOrNull(),
                    isAsset = isAsset,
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

            // 2. Category Selector Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category Type *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(ASSET_CATEGORY_OPTIONS) { opt ->
                        val selected = selectedCategory == opt.category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategory = opt.category
                                isAsset = opt.isAsset
                                subTypeTag = ""
                                errorMessage = null
                            },
                            label = { Text(opt.title, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // 3. Subtype chips based on category
            when (selectedCategory) {
                FinancialCategory.LOAN -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Loan Type", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(LOAN_TYPES) { lt ->
                                FilterChip(
                                    selected = subTypeTag == lt,
                                    onClick = { subTypeTag = lt },
                                    label = { Text(lt, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                FinancialCategory.INSURANCE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Policy Type", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(INSURANCE_TYPES) { it ->
                                FilterChip(
                                    selected = subTypeTag == it,
                                    onClick = { subTypeTag = it },
                                    label = { Text(it, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                FinancialCategory.PROPERTY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Property Type", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PROPERTY_TYPES) { pt ->
                                FilterChip(
                                    selected = subTypeTag == pt,
                                    onClick = { subTypeTag = pt },
                                    label = { Text(pt, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                FinancialCategory.VEHICLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Vehicle Type", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(VEHICLE_TYPES) { vt ->
                                FilterChip(
                                    selected = subTypeTag == vt,
                                    onClick = { subTypeTag = vt },
                                    label = { Text(vt, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                else -> {}
            }

            // 4. Institution / Lender / Insurer / Provider
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val instLabel = when (selectedCategory) {
                    FinancialCategory.LOAN -> "Lender / Bank Name *"
                    FinancialCategory.INSURANCE -> "Insurance Company / Provider *"
                    FinancialCategory.PROPERTY -> "Builder / Society / Registry Authority"
                    FinancialCategory.VEHICLE -> "Vehicle Manufacturer / Make *"
                    else -> "Institution / Issuer *"
                }
                val instPlaceholder = when (selectedCategory) {
                    FinancialCategory.LOAN -> "e.g. HDFC Bank, SBI, Bajaj Finance"
                    FinancialCategory.INSURANCE -> "e.g. LIC of India, HDFC Life, Star Health"
                    FinancialCategory.PROPERTY -> "e.g. Prestige Group, DLF, Municipal Authority"
                    FinancialCategory.VEHICLE -> "e.g. Honda, Hyundai, Tata Motors, Royal Enfield"
                    else -> "e.g. Institution Name"
                }

                if (selectedCategory == FinancialCategory.LOAN) {
                    BankSelectorField(
                        bankName = institutionOrProvider,
                        placeholder = "Select or type lending bank",
                        onClick = { showBankPickerModal = true }
                    )
                } else {
                    OutlinedTextField(
                        value = institutionOrProvider,
                        onValueChange = {
                            institutionOrProvider = it
                            errorMessage = null
                        },
                        label = { Text(instLabel) },
                        placeholder = { Text(instPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // 5. Account Name / Title
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val nameLabel = when (selectedCategory) {
                    FinancialCategory.LOAN -> "Loan Name / Description *"
                    FinancialCategory.INSURANCE -> "Policy Name / Plan *"
                    FinancialCategory.PROPERTY -> "Property Name / Identifier *"
                    FinancialCategory.VEHICLE -> "Vehicle Model & Nickname *"
                    else -> "Account / Asset Name *"
                }
                val namePlaceholder = when (selectedCategory) {
                    FinancialCategory.LOAN -> "e.g. Home Loan 3BHK, Car Loan Honda"
                    FinancialCategory.INSURANCE -> "e.g. Click 2 Protect Term Plan, Optima Restore"
                    FinancialCategory.PROPERTY -> "e.g. Whitefield 3BHK Apartment, Sector 62 Office"
                    FinancialCategory.VEHICLE -> "e.g. Honda City ZX (Silver), Hyundai Creta"
                    else -> "e.g. Gold Jewelry, Vintage Watch"
                }

                OutlinedTextField(
                    value = titleOrName,
                    onValueChange = {
                        titleOrName = it
                        errorMessage = null
                    },
                    label = { Text(nameLabel) },
                    placeholder = { Text(namePlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 6. Category-specific identification (Account No / Policy No / Reg No / Location)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val idLabel = when (selectedCategory) {
                    FinancialCategory.LOAN -> "Loan Account Number"
                    FinancialCategory.INSURANCE -> "Policy Number"
                    FinancialCategory.PROPERTY -> "Address / Location"
                    FinancialCategory.VEHICLE -> "License Plate Number"
                    else -> "Account / Reference Number"
                }
                val idPlaceholder = when (selectedCategory) {
                    FinancialCategory.LOAN -> "e.g. LN89320XXXX"
                    FinancialCategory.INSURANCE -> "e.g. POL992144XX"
                    FinancialCategory.PROPERTY -> "e.g. Bangalore, KA"
                    FinancialCategory.VEHICLE -> "e.g. MH 02 CD 4567"
                    else -> "e.g. REF-12345"
                }

                OutlinedTextField(
                    value = accountNumberOrId,
                    onValueChange = {
                        accountNumberOrId = it
                        val digits = it.filter { ch -> ch.isDigit() }
                        if (digits.length >= 4) {
                            lastFourDigits = digits.takeLast(4)
                        } else if (digits.isNotEmpty()) {
                            lastFourDigits = digits
                        }
                    },
                    label = { Text(idLabel) },
                    placeholder = { Text(idPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = lastFourDigits,
                    onValueChange = {
                        lastFourDigits = it.filter { ch -> ch.isDigit() }.take(4)
                    },
                    label = { Text("Last 4") },
                    placeholder = { Text("5224") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 7. Amount fields tailored to category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val primaryLabel = when (selectedCategory) {
                    FinancialCategory.LOAN -> "Outstanding Principal (${currency.symbol}) *"
                    FinancialCategory.INSURANCE -> "Surrender / Cash Value (${currency.symbol})"
                    FinancialCategory.PROPERTY -> "Estimated Market Value (${currency.symbol}) *"
                    FinancialCategory.VEHICLE -> "Estimated Resale Value (${currency.symbol}) *"
                    else -> "Current Valuation (${currency.symbol}) *"
                }

                OutlinedTextField(
                    value = balanceOrValueText,
                    onValueChange = {
                        balanceOrValueText = it
                        errorMessage = null
                    },
                    label = { Text(primaryLabel) },
                    placeholder = { Text("e.g. 500000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(12.dp)
                )

                val secondaryLabel = when (selectedCategory) {
                    FinancialCategory.LOAN -> "Original Loan (${currency.symbol})"
                    FinancialCategory.INSURANCE -> "Sum Assured (${currency.symbol})"
                    FinancialCategory.PROPERTY, FinancialCategory.VEHICLE -> "Purchase Cost (${currency.symbol})"
                    else -> "Original Cost (${currency.symbol})"
                }

                OutlinedTextField(
                    value = originalOrCostText,
                    onValueChange = { originalOrCostText = it },
                    label = { Text(secondaryLabel) },
                    placeholder = { Text("e.g. 800000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 8. EMI / Premium & Interest Rate
            if (selectedCategory == FinancialCategory.LOAN || selectedCategory == FinancialCategory.INSURANCE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val emiLabel = if (selectedCategory == FinancialCategory.LOAN) "Monthly EMI (${currency.symbol})" else "Premium Amount (${currency.symbol})"
                    OutlinedTextField(
                        value = monthlyEmiOrPremiumText,
                        onValueChange = { monthlyEmiOrPremiumText = it },
                        label = { Text(emiLabel) },
                        placeholder = { Text("e.g. 18500") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    )

                    val rateLabel = if (selectedCategory == FinancialCategory.LOAN) "Interest Rate (% APR)" else "Due Date / Day"
                    OutlinedTextField(
                        value = if (selectedCategory == FinancialCategory.LOAN) interestRateText else dueDateOrDayText,
                        onValueChange = {
                            if (selectedCategory == FinancialCategory.LOAN) interestRateText = it else dueDateOrDayText = it
                        },
                        label = { Text(rateLabel) },
                        placeholder = { Text(if (selectedCategory == FinancialCategory.LOAN) "8.50" else "5th of month") },
                        singleLine = true,
                        keyboardOptions = if (selectedCategory == FinancialCategory.LOAN) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
                        modifier = Modifier.weight(1.1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // 9. Asset vs Liability Toggle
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
                            text = if (isAsset) "Count as Positive Asset" else "Count as Liability / Debt",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isAsset) "Increases your total net worth" else "Deducted from your total net worth",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isAsset,
                        onCheckedChange = { isAsset = it }
                    )
                }
            }

            // 10. Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("e.g. Policy details, co-borrower, insurance renewal date") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            // Error Banner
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
                    val inst = institutionOrProvider.trim().ifBlank { selectedCategory.displayName }
                    val name = titleOrName.trim()
                    if (name.isBlank()) {
                        errorMessage = "Please enter an account or asset name."
                        return@Button
                    }
                    val primaryVal = balanceOrValueText.toDoubleOrNull()
                    val origVal = originalOrCostText.toDoubleOrNull()
                    if ((primaryVal == null || primaryVal <= 0.0) && (origVal == null || origVal <= 0.0)) {
                        errorMessage = "Please enter the current value or original amount."
                        return@Button
                    }

                    val finalBalMinor = ((primaryVal ?: origVal ?: 0.0) * 100.0).toLong()
                    val finalOrigMinor = ((origVal ?: primaryVal ?: 0.0) * 100.0).toLong()
                    val finalDigits = lastFourDigits.trim().takeIf { it.isNotBlank() } ?: "0000"

                    // Duplicate check
                    val isDuplicate = records.any { rec ->
                        rec.id != existingRecord?.id &&
                            rec.category == selectedCategory &&
                            rec.institutionOrIssuer.equals(inst, ignoreCase = true) &&
                            rec.accountName.equals(name, ignoreCase = true)
                    }
                    if (isDuplicate) {
                        errorMessage = "A record '$name' under '$inst' already exists."
                        return@Button
                    }

                    val metadataNotes = buildString {
                        if (subTypeTag.isNotBlank()) append("Type: $subTypeTag | ")
                        if (monthlyEmiOrPremiumText.isNotBlank()) append("EMI: $monthlyEmiOrPremiumText | ")
                        if (dueDateOrDayText.isNotBlank()) append("Due: $dueDateOrDayText | ")
                        if (accountNumberOrId.isNotBlank()) append("Info: $accountNumberOrId | ")
                        if (notes.isNotBlank()) append(notes.trim())
                    }.trim().trimEnd('|').trim()

                    val recordToSave = existingRecord?.copy(
                        category = selectedCategory,
                        institutionOrIssuer = inst,
                        accountName = name,
                        accountNumberMasked = finalDigits,
                        currentBalanceMinor = finalBalMinor,
                        investedAmountMinor = finalOrigMinor,
                        interestRateOrApr = interestRateText.toDoubleOrNull(),
                        isAsset = isAsset,
                        isLiquid = isLiquid,
                        notes = metadataNotes,
                        lastUpdatedTimestamp = System.currentTimeMillis()
                    ) ?: FinancialRecord(
                        id = UUID.randomUUID().toString(),
                        category = selectedCategory,
                        institutionOrIssuer = inst,
                        accountName = name,
                        accountNumberMasked = finalDigits,
                        currentBalanceMinor = finalBalMinor,
                        investedAmountMinor = finalOrigMinor,
                        interestRateOrApr = interestRateText.toDoubleOrNull(),
                        isAsset = isAsset,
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
                    text = if (existingRecord != null) "Update ${selectedCategory.displayName}" else "Save ${selectedCategory.displayName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showBankPickerModal) {
        BankSelectionModal(
            selectedBankName = institutionOrProvider,
            onSelectBank = { item ->
                institutionOrProvider = item.bankName
                if (titleOrName.isBlank()) {
                    titleOrName = "${item.bankName} Loan"
                }
                errorMessage = null
                showBankPickerModal = false
            },
            onDismissRequest = { showBankPickerModal = false }
        )
    }
}
