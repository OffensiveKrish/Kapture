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
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.BankSelectionModal
import com.creditcardmanager.app.ui.components.BankSelectorField
import com.creditcardmanager.app.ui.components.FinancialRecordVisualCard
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBankAccountScreen(
    viewModel: AppViewModel,
    recordId: String?,
    onBack: () -> Unit
) {
    val records by viewModel.financialRecords.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val localUserName by viewModel.localUserName.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val existingRecord = remember(recordId, records) {
        records.firstOrNull { it.id == recordId }
    }

    var bankName by remember { mutableStateOf(existingRecord?.institutionOrIssuer ?: "") }
    var accountName by remember { mutableStateOf(existingRecord?.accountName ?: "") }
    var lastFourDigits by remember {
        mutableStateOf(existingRecord?.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: "")
    }
    var accountHolderName by remember {
        mutableStateOf(userProfile?.displayName?.trim() ?: localUserName.trim())
    }
    var accountType by remember { mutableStateOf("Savings") }
    var ifscCode by remember { mutableStateOf("") }
    var branchName by remember { mutableStateOf("") }
    var balanceText by remember {
        mutableStateOf(
            existingRecord?.let {
                if (it.displayBalanceMinor % 100 == 0L) (it.displayBalanceMinor / 100).toString()
                else String.format(java.util.Locale.US, "%.2f", it.displayBalanceMinor / 100.0)
            } ?: ""
        )
    }
    var interestRateText by remember {
        mutableStateOf(existingRecord?.interestRateOrApr?.toString() ?: "")
    }
    var isLiquid by remember { mutableStateOf(existingRecord?.isLiquid ?: true) }
    var notes by remember { mutableStateOf("") }

    var showBankPickerModal by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingRecord, userProfile, localUserName) {
        if (existingRecord != null) {
            bankName = existingRecord.institutionOrIssuer
            accountName = existingRecord.accountName
            val digits = existingRecord.accountNumberMasked?.filter { it.isDigit() } ?: ""
            lastFourDigits = if (digits.length >= 4) digits.takeLast(4) else digits
            balanceText = if (existingRecord.displayBalanceMinor % 100 == 0L) {
                (existingRecord.displayBalanceMinor / 100).toString()
            } else {
                String.format(java.util.Locale.US, "%.2f", existingRecord.displayBalanceMinor / 100.0)
            }
            interestRateText = existingRecord.interestRateOrApr?.toString() ?: ""
            isLiquid = existingRecord.isLiquid

            val rawNotes = existingRecord.notes
            val holderMatch = Regex("""Holder:\s*([^|]+)""").find(rawNotes)
            accountHolderName = holderMatch?.groupValues?.get(1)?.trim()
                ?: userProfile?.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: localUserName.trim().takeIf { it.isNotBlank() }
                ?: ""

            val typeMatch = Regex("""Type:\s*([^|]+)""").find(rawNotes)
            accountType = typeMatch?.groupValues?.get(1)?.trim() ?: "Savings"

            val ifscMatch = Regex("""IFSC:\s*([^|]+)""").find(rawNotes)
            ifscCode = ifscMatch?.groupValues?.get(1)?.trim() ?: ""

            val branchMatch = Regex("""Branch:\s*([^|]+)""").find(rawNotes)
            branchName = branchMatch?.groupValues?.get(1)?.trim() ?: ""

            val userNotes = rawNotes.substringAfterLast("|", "").trim()
            notes = if (userNotes.isNotBlank() && !userNotes.startsWith("Status:") && !userNotes.startsWith("Holder:") && !userNotes.startsWith("Type:") && !userNotes.startsWith("IFSC:")) userNotes else ""
        } else {
            val defaultName = userProfile?.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: localUserName.trim().takeIf { it.isNotBlank() }
                ?: ""
            if (accountHolderName.isBlank()) {
                accountHolderName = defaultName
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRecord != null) "Edit Bank Account" else "Add Bank Account",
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
            val previewBalMinor = (balanceText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewBankRecord = remember(bankName, accountName, lastFourDigits, previewBalMinor) {
                FinancialRecord(
                    id = existingRecord?.id ?: "preview",
                    category = FinancialCategory.BANK_ACCOUNT,
                    institutionOrIssuer = bankName.ifBlank { "Select Bank" },
                    accountName = accountName.ifBlank { "Savings Account" },
                    accountNumberMasked = lastFourDigits.ifBlank { "5224" },
                    currentBalanceMinor = previewBalMinor,
                    currencyCode = "INR"
                )
            }

            FinancialRecordVisualCard(
                record = previewBankRecord,
                holderName = accountHolderName.ifBlank { userProfile?.displayName ?: "PRIMARY ACCOUNT" },
                currencySymbol = currency.symbol,
                currencyCode = currency.code,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Official Bank Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Bank / Issuer Name *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                BankSelectorField(
                    bankName = bankName,
                    placeholder = "Select from 122 Indian & Foreign Banks",
                    onClick = { showBankPickerModal = true }
                )
            }

            // 3. Account Name / Nickname
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = accountName,
                    onValueChange = {
                        accountName = it
                        errorMessage = null
                    },
                    label = { Text("Account Name / Nickname *") },
                    placeholder = { Text("e.g. Primary Salary Account, Savings Account") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Quick Preset Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val presets = listOf("Salary Account", "Primary Savings", "Emergency Fund", "Joint Account", "Current Account")
                    items(presets) { preset ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable {
                                accountName = if (bankName.isNotBlank()) "$bankName $preset" else preset
                                errorMessage = null
                            }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // 4. Account Holder Name
            OutlinedTextField(
                value = accountHolderName,
                onValueChange = { accountHolderName = it },
                label = { Text("Account Holder Name") },
                placeholder = { Text("e.g. Alex Morgan") },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "Prefilled from profile. Stored independently for this account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 5. Account Type
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Account Type",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Savings", "Current", "Salary", "NRI/NRE", "Other").forEach { typeOption ->
                        val isSelected = accountType.equals(typeOption, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    accountType = typeOption
                                    if (accountName.isBlank() || accountName.endsWith("Account")) {
                                        accountName = if (bankName.isNotBlank()) "$bankName $typeOption Account" else "$typeOption Account"
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = typeOption,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 6. Last 4 Digits
            OutlinedTextField(
                value = lastFourDigits,
                onValueChange = { digits ->
                    if (digits.length <= 4 && digits.all { it.isDigit() }) {
                        lastFourDigits = digits
                        errorMessage = null
                    }
                },
                label = { Text("Last 4 Digits *") },
                placeholder = { Text("e.g. 5224") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = {
                    Text(
                        text = "Bank name and last 4 digits are used to automatically match transactions & SMS alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 7. IFSC Code & Branch Details
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { input ->
                        val upper = input.uppercase().filter { it.isLetterOrDigit() }.take(11)
                        ifscCode = upper
                        errorMessage = null
                    },
                    label = { Text("IFSC Code (Optional)") },
                    placeholder = { Text("e.g. SBIN0001234") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = branchName,
                    onValueChange = { branchName = it },
                    label = { Text("Branch / City") },
                    placeholder = { Text("e.g. Indiranagar") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 8. Available Balance
            OutlinedTextField(
                value = balanceText,
                onValueChange = {
                    balanceText = it
                    errorMessage = null
                },
                label = { Text("Opening / Current Balance (${currency.symbol}) *") },
                placeholder = { Text("0.00") },
                leadingIcon = {
                    Text(
                        text = currency.symbol,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 9. Savings Interest Rate
            OutlinedTextField(
                value = interestRateText,
                onValueChange = { interestRateText = it },
                label = { Text("Savings Interest Rate (% p.a. Optional)") },
                placeholder = { Text("e.g. 3.50") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 10. Liquid Emergency Funds Switch
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Liquid Emergency Funds", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Available immediately to pay off credit card bills",
                            fontSize = 11.5.sp,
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            errorMessage?.let { err ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save CTA Button
            Button(
                onClick = {
                    if (bankName.isBlank()) {
                        errorMessage = "Please select or enter your bank name"
                        return@Button
                    }
                    if (accountName.isBlank()) {
                        errorMessage = "Please enter an account name or nickname"
                        return@Button
                    }
                    if (lastFourDigits.length != 4) {
                        errorMessage = "Please enter the last 4 digits (e.g. 5224) to match transactions"
                        return@Button
                    }
                    if (ifscCode.isNotBlank() && !ifscCode.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$"))) {
                        errorMessage = "Invalid IFSC format. Must be 4 letters, 0, then 6 letters/digits (e.g. SBIN0001234)"
                        return@Button
                    }
                    val balanceVal = balanceText.toDoubleOrNull()
                    if (balanceVal == null || balanceVal < 0) {
                        errorMessage = "Please enter a valid available balance"
                        return@Button
                    }

                    // Duplicate Account Prevention
                    val cleanLast4 = lastFourDigits.filter { it.isDigit() }.takeLast(4)
                    val duplicate = records.firstOrNull { existing ->
                        if (existing.id == existingRecord?.id || existing.category != FinancialCategory.BANK_ACCOUNT) return@firstOrNull false
                        if (!AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, bankName.trim())) return@firstOrNull false
                        val existingCleanLast4 = existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                        if (cleanLast4.isNotEmpty() && existingCleanLast4.isNotEmpty()) {
                            cleanLast4 == existingCleanLast4
                        } else if (cleanLast4.isEmpty() && existingCleanLast4.isEmpty()) {
                            existing.accountName.trim().equals(accountName.trim(), ignoreCase = true)
                        } else {
                            false
                        }
                    }
                    if (duplicate != null) {
                        val suffixMsg = if (cleanLast4.isNotEmpty()) " ending in $cleanLast4" else ""
                        errorMessage = "An account for ${bankName.trim()}$suffixMsg already exists in your portfolio."
                        return@Button
                    }

                    val balanceMinor = (balanceVal * 100.0).toLong()
                    val interestRate = interestRateText.toDoubleOrNull()

                    val notesMetadata = buildString {
                        append("Type: $accountType")
                        if (accountHolderName.isNotBlank()) {
                            append(" | Holder: ${accountHolderName.trim()}")
                        }
                        if (ifscCode.isNotBlank()) {
                            append(" | IFSC: ${ifscCode.trim()}")
                        }
                        if (branchName.isNotBlank()) {
                            append(" | Branch: ${branchName.trim()}")
                        }
                        if (notes.isNotBlank()) {
                            append(" | ${notes.trim()}")
                        }
                    }

                    val recordToSave = FinancialRecord(
                        id = existingRecord?.id ?: UUID.randomUUID().toString(),
                        category = FinancialCategory.BANK_ACCOUNT,
                        institutionOrIssuer = bankName.trim(),
                        accountName = accountName.trim(),
                        accountNumberMasked = if (cleanLast4.isNotEmpty()) "•••• $cleanLast4" else existingRecord?.accountNumberMasked,
                        currentBalanceMinor = balanceMinor,
                        investedAmountMinor = null,
                        interestRateOrApr = interestRate,
                        currencyCode = currency.code,
                        isAsset = true,
                        isLiquid = isLiquid,
                        source = existingRecord?.source ?: FinancialRecordSource.MANUAL,
                        lastUpdatedTimestamp = System.currentTimeMillis(),
                        notes = notesMetadata.trim(),
                        isArchived = existingRecord?.isArchived ?: false,
                        balanceReportedByProvider = balanceMinor,
                        balanceReportedAt = System.currentTimeMillis(),
                        providerStatus = existingRecord?.providerStatus ?: FinancialRecordProviderStatus.MANUAL
                    )

                    viewModel.saveFinancialRecord(recordToSave)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (existingRecord != null) "Update Bank Account" else "Save Bank Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }

    if (showBankPickerModal) {
        BankSelectionModal(
            selectedBankName = bankName,
            onSelectBank = { item ->
                bankName = item.bankName
                if (accountName.isBlank() || accountName.endsWith("Account")) {
                    accountName = "${item.bankName} $accountType Account"
                }
                errorMessage = null
                showBankPickerModal = false
            },
            onDismissRequest = { showBankPickerModal = false }
        )
    }
}

