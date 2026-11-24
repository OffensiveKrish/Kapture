package com.creditcardmanager.app.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import com.creditcardmanager.app.ui.components.AppDateField
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CategoryVisuals
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import androidx.compose.material.icons.filled.LocationOn
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: String?,
    preselectedCardId: String?,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit,
    onNavigateToPayment: ((String?) -> Unit)? = null
) {
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val savedDetected by viewModel.savedDetectedTransactions.collectAsState()
    val pendingDetected by viewModel.pendingDetectedTransactions.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val activeBankAccounts = remember(financialRecords) {
        financialRecords.filter { !it.isArchived }
    }
    val bankAccountMap = remember(activeBankAccounts) {
        activeBankAccounts.associateBy { it.id }
    }

    val foundInTransactions = remember(transactions, transactionId) {
        transactions.firstOrNull { it.id == transactionId }
    }
    val foundInDetected = remember(savedDetected, pendingDetected, transactionId) {
        (savedDetected + pendingDetected).firstOrNull { it.id == transactionId }
    }
    val existingTx = foundInTransactions ?: foundInDetected?.let { dt ->
        Transaction(
            id = dt.id,
            cardId = dt.matchedCardId ?: "",
            description = dt.merchantName.ifBlank { if (dt.financialEventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_CREDIT || dt.transactionType.isIncomeOrCredit) "Deposit / Credit" else "Debit / Withdrawal" },
            merchantName = dt.merchantName,
            amountMinor = dt.amountMinor,
            currencyCode = dt.currencyCode,
            transactionDate = dt.transactionDate,
            transactionType = dt.transactionType,
            categoryId = dt.predictedCategory,
            notes = if (!dt.referenceNumber.isNullOrBlank()) "Ref: ${dt.referenceNumber}" else dt.rawText,
            createdAt = dt.createdAt,
            updatedAt = dt.updatedAt
        )
    }

    var accountModeIsBank by remember(existingTx, preselectedCardId, bankAccountMap) {
        val isBankPreselected = preselectedCardId != null && bankAccountMap.containsKey(preselectedCardId)
        val isExistingBank = existingTx != null && (
            bankAccountMap.containsKey(existingTx.cardId) ||
            (cards.none { it.id == existingTx.cardId } && activeBankAccounts.isNotEmpty())
        )
        mutableStateOf(isBankPreselected || isExistingBank)
    }

    var selectedCardId by remember {
        val initial = preselectedCardId ?: existingTx?.cardId ?: (
            if (accountModeIsBank) activeBankAccounts.firstOrNull()?.id ?: ""
            else cards.firstOrNull()?.id ?: ""
        )
        mutableStateOf(initial)
    }
    var description by remember { mutableStateOf("") }
    var merchantName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var txType by remember { mutableStateOf(TransactionType.PURCHASE) }
    var selectedCategoryId by remember { mutableStateOf("cat_shopping") }
    var notes by remember { mutableStateOf("") }
    var isExcludedFromWaiver by remember { mutableStateOf(false) }
    var receiptPath by remember { mutableStateOf<String?>(null) }
    var transactionTimestamp by remember { mutableStateOf(existingTx?.transactionDate ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val imagePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            try {
                val receiptsDir = java.io.File(context.filesDir, "receipts").apply { mkdirs() }
                val targetFile = java.io.File(receiptsDir, "receipt_${java.util.UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    java.io.FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
                receiptPath = targetFile.absolutePath
            } catch (_: Exception) {}
        }
    }

    val autoTagLocation by viewModel.autoTagLocation.collectAsState()
    var taggedLocation by remember { mutableStateOf<String?>(null) }

    fun fetchLocation(ctx: android.content.Context) {
        try {
            val locationManager = ctx.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager
            if (locationManager != null) {
                val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    val location = locationManager.getLastKnownLocation(android.location.LocationManager.PASSIVE_PROVIDER)
                        ?: locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
                        ?: locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
                    if (location != null) {
                        taggedLocation = "Lat: %.4f, Lon: %.4f".format(java.util.Locale.US, location.latitude, location.longitude)
                    }
                }
            }
        } catch (_: SecurityException) {
        } catch (_: Exception) {}
    }

    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fetchLocation(context)
        }
    }

    LaunchedEffect(autoTagLocation) {
        if (autoTagLocation && existingTx == null && taggedLocation == null) {
            val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (hasCoarse) {
                fetchLocation(context)
            } else {
                locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
    }

    var bankAccountDropdownExpanded by remember { mutableStateOf(false) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var emiDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val allEmis by viewModel.emis.collectAsState()
    val statements by viewModel.statements.collectAsState()
    var linkedEmiId by remember { mutableStateOf(existingTx?.emiId) }
    var selectedStatementId by remember { mutableStateOf<String?>(existingTx?.statementId) }
    var statementDropdownExpanded by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    LaunchedEffect(existingTx) {
        if (existingTx != null) {
            val isBank = bankAccountMap.containsKey(existingTx.cardId) || (cards.none { it.id == existingTx.cardId } && activeBankAccounts.isNotEmpty())
            accountModeIsBank = isBank

            selectedCardId = if (isBank) {
                if (bankAccountMap.containsKey(existingTx.cardId)) {
                    existingTx.cardId
                } else {
                    val matchByMask = activeBankAccounts.firstOrNull { acc ->
                        val suffix = acc.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                        suffix.isNotBlank() && (existingTx.description.contains(suffix) || existingTx.notes.contains(suffix))
                    }
                    matchByMask?.id ?: activeBankAccounts.firstOrNull()?.id ?: existingTx.cardId
                }
            } else {
                existingTx.cardId
            }

            description = existingTx.description
            merchantName = existingTx.merchantName
            amountText = if (existingTx.amountMinor % 100L == 0L) (existingTx.amountMinor / 100L).toString() else "%.2f".format(Locale.US, existingTx.amountMinor / 100.0)
            txType = existingTx.transactionType
            selectedCategoryId = existingTx.categoryId
            notes = existingTx.notes
            isExcludedFromWaiver = existingTx.isExcludedFromWaiver
            receiptPath = existingTx.receiptImagePath
            transactionTimestamp = existingTx.transactionDate
            linkedEmiId = existingTx.emiId
            selectedStatementId = existingTx.statementId
        }
    }

    val selectedCard = remember(cards, selectedCardId) { cards.firstOrNull { it.id == selectedCardId } }
    val selectedBankAccount = remember(bankAccountMap, activeBankAccounts, selectedCardId, existingTx) {
        bankAccountMap[selectedCardId]
            ?: activeBankAccounts.firstOrNull { it.id == existingTx?.cardId }
            ?: activeBankAccounts.firstOrNull()
    }
    val selectedCategory = remember(categories, selectedCategoryId) { categories.firstOrNull { it.id == selectedCategoryId } }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (existingTx != null) {
                    if (accountModeIsBank) "Edit Bank Transaction" else "Edit Transaction"
                } else {
                    if (accountModeIsBank) "Add Bank Transaction" else "Add Transaction"
                },
                onBackClick = onNavigateUp
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Account Type Toggle (Only for new manual entry when both cards & bank accounts exist)
            if (existingTx == null && activeBankAccounts.isNotEmpty() && cards.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                accountModeIsBank = false
                                if (selectedCardId.isBlank() || bankAccountMap.containsKey(selectedCardId)) {
                                    selectedCardId = cards.firstOrNull()?.id ?: ""
                                }
                                errorMessage = null
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!accountModeIsBank) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
                    ) {
                        Text(
                            text = "Credit Card",
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!accountModeIsBank) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                accountModeIsBank = true
                                if (selectedCardId.isBlank() || cards.any { it.id == selectedCardId }) {
                                    selectedCardId = activeBankAccounts.firstOrNull()?.id ?: ""
                                }
                                errorMessage = null
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (accountModeIsBank) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
                    ) {
                        Text(
                            text = "Bank Account",
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (accountModeIsBank) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Account Selector (Bank Account or Credit Card)
            if (accountModeIsBank) {
                ExposedDropdownMenuBox(
                    expanded = bankAccountDropdownExpanded,
                    onExpandedChange = { bankAccountDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedBankAccount?.let {
                            val num = it.accountNumberMasked?.takeIf { n -> n.isNotBlank() }?.let { n -> " ($n)" } ?: ""
                            "${it.accountName}$num"
                        } ?: "Select Bank Account",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Bank Account *") },
                        leadingIcon = {
                            OfficialBankLogo(
                                bankName = selectedBankAccount?.institutionOrIssuer ?: "Bank",
                                modifier = Modifier.size(22.dp),
                                useContainer = false
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bankAccountDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = bankAccountDropdownExpanded,
                        onDismissRequest = { bankAccountDropdownExpanded = false }
                    ) {
                        activeBankAccounts.forEach { acc ->
                            DropdownMenuItem(
                                leadingIcon = {
                                    OfficialBankLogo(
                                        bankName = acc.institutionOrIssuer,
                                        modifier = Modifier.size(22.dp),
                                        useContainer = false
                                    )
                                },
                                text = {
                                    Column {
                                        Text(acc.accountName, fontWeight = FontWeight.SemiBold)
                                        if (!acc.accountNumberMasked.isNullOrBlank()) {
                                            Text(
                                                acc.accountNumberMasked!!,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    selectedCardId = acc.id
                                    bankAccountDropdownExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }
            } else {
                com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                    selectedCard = selectedCard,
                    cards = cards,
                    onCardSelected = { card ->
                        selectedCardId = card.id
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Amount
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Transaction Amount (${currency.symbol}) *") },
                placeholder = { Text("e.g. 1499.50") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            // Quick Amount Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(100, 500, 1000, 2000, 5000).forEach { chipAmount ->
                    AssistChip(
                        onClick = {
                            val current = amountText.toDoubleOrNull() ?: 0.0
                            amountText = if (amountText.isBlank()) chipAmount.toString() else "%.2f".format(current + chipAmount)
                        },
                        label = { Text("+${currency.symbol}$chipAmount", fontSize = 11.sp) }
                    )
                }
            }

            // Standardized Shared Transaction Date Field
            AppDateField(
                value = transactionTimestamp,
                onDateSelected = { transactionTimestamp = it },
                label = "Transaction Date",
                modifier = Modifier.fillMaxWidth()
            )

            // Merchant & Description
            OutlinedTextField(
                value = merchantName,
                onValueChange = { merchantName = it },
                label = { Text("Merchant / Payee Name") },
                placeholder = { Text("e.g. Amazon, Swiggy, Netflix") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description / Purpose") },
                placeholder = { Text("e.g. Birthday dinner, Electronics") },
                modifier = Modifier.fillMaxWidth()
            )

            // Transaction Type Dropdown
            val allowedTypes = remember(txType, accountModeIsBank) {
                if (accountModeIsBank) {
                    val standardBank = listOf(
                        TransactionType.PURCHASE, // Bank Debit / Expense
                        TransactionType.REFUND,   // Bank Credit / Deposit
                        TransactionType.TRANSFER, // Account Transfer
                        TransactionType.CARD_FEE  // Bank Charge / Fee
                    )
                    if (txType !in standardBank) standardBank + txType else standardBank
                } else {
                    val standardCard = listOf(
                        TransactionType.PURCHASE,
                        TransactionType.REFUND,
                        TransactionType.CARD_FEE
                    )
                    if (txType !in standardCard) standardCard + txType else standardCard
                }
            }

            fun formatTypeLabel(t: TransactionType, isBank: Boolean): String {
                return if (isBank) {
                    when (t) {
                        TransactionType.PURCHASE -> "Bank Debit / Expense"
                        TransactionType.REFUND -> "Bank Credit / Deposit"
                        TransactionType.TRANSFER -> "Account Transfer"
                        TransactionType.CARD_FEE -> "Bank Charge / Fee"
                        TransactionType.PAYMENT -> "Account Deposit / Credit"
                        else -> t.displayName
                    }
                } else {
                    t.displayName
                }
            }

            ExposedDropdownMenuBox(
                expanded = typeDropdownExpanded,
                onExpandedChange = { typeDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = formatTypeLabel(txType, accountModeIsBank),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Transaction Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeDropdownExpanded,
                    onDismissRequest = { typeDropdownExpanded = false },
                    modifier = Modifier.heightIn(max = 240.dp)
                ) {
                    allowedTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(formatTypeLabel(type, accountModeIsBank)) },
                            onClick = {
                                txType = type
                                typeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Bill Payment Assist Banner (Credit Card only)
            if (!accountModeIsBank && onNavigateToPayment != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Emerald500.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Emerald500.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToPayment(selectedCardId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = null,
                                tint = Emerald500,
                                modifier = Modifier.size(18.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Looking to record a Credit Card Bill Payment?",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald500
                            )
                        }
                        Text(
                            text = "Record Bill Pay ➔",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                    }
                }
            }

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryDropdownExpanded,
                onExpandedChange = { categoryDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    leadingIcon = if (selectedCategory != null) {
                        {
                            CategoryVisuals.CategoryIconBadge(
                                iconKey = selectedCategory.iconKey,
                                categoryName = selectedCategory.name,
                                categoryId = selectedCategory.id,
                                colorHex = selectedCategory.colorHex,
                                size = 26.dp
                            )
                        }
                    } else null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false },
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            leadingIcon = {
                                CategoryVisuals.CategoryIconBadge(
                                    iconKey = cat.iconKey,
                                    categoryName = cat.name,
                                    categoryId = cat.id,
                                    colorHex = cat.colorHex,
                                    size = 28.dp
                                )
                            },
                            text = {
                                Text(cat.name)
                            },
                            onClick = {
                                selectedCategoryId = cat.id
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // EMI Connection / Link Section (Credit Card only)
            if (!accountModeIsBank) {
                val cardEmis = remember(allEmis, selectedCardId) {
                    allEmis.filter { it.cardId == selectedCardId && it.status == com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EMI Connection",
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (linkedEmiId != null) {
                                        val linked = allEmis.firstOrNull { it.id == linkedEmiId }
                                        "Connected to: ${linked?.merchantOrTitle ?: "Active EMI"}"
                                    } else {
                                        "Link this transaction to an EMI plan for installment tracking"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (linkedEmiId != null) {
                                TextButton(onClick = { linkedEmiId = null }) {
                                    Text("Unlink", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        if (cardEmis.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            ExposedDropdownMenuBox(
                                expanded = emiDropdownExpanded,
                                onExpandedChange = { emiDropdownExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = allEmis.firstOrNull { it.id == linkedEmiId }?.merchantOrTitle ?: "Select Active EMI Plan (Optional)",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Link to Active EMI") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = emiDropdownExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = emiDropdownExpanded,
                                    onDismissRequest = { emiDropdownExpanded = false },
                                    modifier = Modifier.heightIn(max = 260.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("None (Standalone Purchase)") },
                                        onClick = {
                                            linkedEmiId = null
                                            emiDropdownExpanded = false
                                        }
                                    )
                                    cardEmis.forEach { emi ->
                                        DropdownMenuItem(
                                            text = { Text("${emi.merchantOrTitle} (${emi.tenureMonths} mo • ${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currency.symbol, currency.code)}/mo)") },
                                            onClick = {
                                                linkedEmiId = emi.id
                                                emiDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Fee Waiver Exclusion Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isExcludedFromWaiver,
                        onCheckedChange = { isExcludedFromWaiver = it }
                    )
                    Text(
                        text = "Exclude from Annual Fee Waiver spending target",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Optional notes or transaction reference") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (autoTagLocation) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (taggedLocation != null) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (taggedLocation != null) "Location tagged: $taggedLocation" else "Auto-tagging location coordinates on save",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Receipt Photo Attachment
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Receipt Photo Attachment", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (receiptPath != null) "Receipt photo attached" else "No receipt attached",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (receiptPath != null) {
                        androidx.compose.material3.TextButton(onClick = { receiptPath = null }) {
                            Text("Remove", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        androidx.compose.material3.OutlinedButton(onClick = { imagePicker.launch("image/*") }) {
                            Text("Attach Photo")
                        }
                    }
                }
            }

            // Billing Statement & Cycle Association (Credit Card only)
            if (!accountModeIsBank) {
                val cardStatements = remember(statements, selectedCardId) {
                    statements.filter { it.cardId == selectedCardId }.sortedByDescending { it.statementDate }
                }
                val linkedStatement = cardStatements.firstOrNull { it.id == selectedStatementId }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Billing Statement Association",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (linkedStatement != null) {
                                "Billed to statement cutoff ${dateFormat.format(Date(linkedStatement.statementDate))} • ${linkedStatement.statementStatus.displayName}"
                            } else {
                                "Unbilled (Current Pending Billing Cycle)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (linkedStatement?.isReopened == true) Amber500 else if (linkedStatement != null) Emerald500 else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = statementDropdownExpanded,
                            onExpandedChange = { statementDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = when {
                                    linkedStatement != null -> "Statement: ${dateFormat.format(Date(linkedStatement.statementDate))} [${linkedStatement.statementStatus.displayName}]"
                                    else -> "Unbilled (Current Pending Cycle)"
                                },
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statementDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = statementDropdownExpanded,
                                onDismissRequest = { statementDropdownExpanded = false },
                                modifier = Modifier.heightIn(max = 260.dp)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Unbilled (Current Pending Cycle)") },
                                    onClick = {
                                        selectedStatementId = null
                                        statementDropdownExpanded = false
                                    }
                                )
                                cardStatements.forEach { stmt ->
                                    val dateStr = dateFormat.format(Date(stmt.statementDate))
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Statement: $dateStr")
                                                Text(
                                                    text = stmt.statementStatus.displayName,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (stmt.isReopened) Amber500 else if (stmt.isSettled) Emerald500 else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedStatementId = stmt.id
                                            statementDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val resolvedCardId = if (accountModeIsBank) {
                        if (selectedCardId.isNotBlank() && bankAccountMap.containsKey(selectedCardId)) selectedCardId
                        else activeBankAccounts.firstOrNull()?.id ?: ""
                    } else {
                        if (selectedCardId.isNotBlank() && cards.any { it.id == selectedCardId }) selectedCardId
                        else cards.firstOrNull()?.id ?: ""
                    }

                    if (resolvedCardId.isBlank()) {
                        errorMessage = if (accountModeIsBank) "Please select a bank account." else "Please select a credit card."
                        return@Button
                    }
                    val amountMinor = CurrencyFormatter.parseToMinor(amountText)
                    if (amountMinor <= 0L) {
                        errorMessage = "Please enter a valid amount greater than 0."
                        return@Button
                    }

                    val desc = description.trim().ifBlank {
                        merchantName.trim().ifBlank {
                            if (accountModeIsBank) "Bank Transaction" else "Card Transaction"
                        }
                    }

                    val tx = (existingTx ?: Transaction(
                        id = UUID.randomUUID().toString(),
                        cardId = resolvedCardId,
                        description = desc,
                        amountMinor = amountMinor,
                        transactionDate = transactionTimestamp
                    )).copy(
                        cardId = resolvedCardId,
                        statementId = if (accountModeIsBank) null else selectedStatementId,
                        description = desc,
                        merchantName = merchantName.trim(),
                        amountMinor = amountMinor,
                        transactionDate = transactionTimestamp,
                        transactionType = txType,
                        categoryId = selectedCategoryId,
                        receiptImagePath = receiptPath,
                        isExcludedFromWaiver = if (accountModeIsBank) false else isExcludedFromWaiver,
                        emiId = if (accountModeIsBank) null else linkedEmiId,
                        notes = if (taggedLocation != null && !notes.contains(taggedLocation!!)) {
                            if (notes.isBlank()) "📍 $taggedLocation" else "${notes.trim()}\n📍 $taggedLocation"
                        } else {
                            notes.trim()
                        },
                        reconciliationStatus = if (accountModeIsBank) ReconciliationStatus.VERIFIED else (if (selectedStatementId != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED),
                        updatedAt = System.currentTimeMillis()
                    )

                    viewModel.saveTransaction(tx) {
                        if (transactionId != null) {
                            viewModel.onTransactionSavedFromDetected(transactionId, tx.id)
                        }
                        if (linkedEmiId != null && !accountModeIsBank) {
                            viewModel.linkTransactionToEmi(tx.id, linkedEmiId) {
                                onNavigateUp()
                            }
                        } else {
                            onNavigateUp()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (existingTx != null) "Update Transaction" else "Save Transaction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
