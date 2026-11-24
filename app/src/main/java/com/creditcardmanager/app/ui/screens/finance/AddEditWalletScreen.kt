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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.FinancialBrandAssets
import com.creditcardmanager.app.ui.components.FinancialRecordVisualCard
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID

private val POPULAR_WALLET_PROVIDERS = listOf(
    "Paytm",
    "Amazon Pay",
    "PhonePe",
    "MobiKwik",
    "Google Pay",
    "JioMoney",
    "Airtel Money",
    "Freecharge",
    "Other Wallet"
)

private val WALLET_TYPE_OPTIONS = listOf(
    "Prepaid Wallet",
    "UPI Lite Wallet",
    "Transit & Metro",
    "Merchant Cash"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWalletScreen(
    viewModel: AppViewModel,
    recordId: String?,
    onBack: () -> Unit
) {
    val records by viewModel.financialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val existingRecord = remember(recordId, records) {
        records.firstOrNull { it.id == recordId }
    }

    var provider by remember { mutableStateOf(existingRecord?.institutionOrIssuer ?: "Paytm") }
    var customProvider by remember { mutableStateOf("") }
    var walletName by remember { mutableStateOf(existingRecord?.accountName ?: "Paytm Wallet") }
    var walletType by remember { mutableStateOf("Prepaid Wallet") }
    var linkedPhoneOrEmail by remember { mutableStateOf("") }
    var lastFourDigits by remember {
        mutableStateOf(existingRecord?.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: "")
    }
    var balanceText by remember {
        mutableStateOf(existingRecord?.let { (it.currentBalanceMinor / 100.0).toString() } ?: "")
    }
    var isLiquid by remember { mutableStateOf(existingRecord?.isLiquid ?: true) }
    var notes by remember { mutableStateOf("") }

    var isProviderDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingRecord) {
        if (existingRecord != null) {
            val inst = existingRecord.institutionOrIssuer
            if (POPULAR_WALLET_PROVIDERS.any { it.equals(inst, ignoreCase = true) }) {
                provider = inst
            } else {
                provider = "Other Wallet"
                customProvider = inst
            }
            walletName = existingRecord.accountName
            val digits = existingRecord.accountNumberMasked?.filter { it.isDigit() } ?: ""
            lastFourDigits = if (digits.length >= 4) digits.takeLast(4) else digits
            balanceText = (existingRecord.currentBalanceMinor / 100.0).toString()
            isLiquid = existingRecord.isLiquid

            val rawNotes = existingRecord.notes
            val typeMatch = Regex("""Type:\s*([^|]+)""").find(rawNotes)
            walletType = typeMatch?.groupValues?.get(1)?.trim() ?: "Prepaid Wallet"

            val contactMatch = Regex("""Contact:\s*([^|]+)""").find(rawNotes)
            linkedPhoneOrEmail = contactMatch?.groupValues?.get(1)?.trim() ?: ""

            val userNotes = rawNotes.substringAfterLast("|", "").trim()
            notes = if (userNotes.isNotBlank() && !userNotes.startsWith("Status:") && !userNotes.startsWith("Type:") && !userNotes.startsWith("Contact:")) userNotes else ""
        }
    }

    val finalProviderName = if (provider == "Other Wallet") customProvider.trim() else provider

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRecord != null) "Edit Digital Wallet" else "Add Digital Wallet",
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
            val previewBalMinor = (balanceText.toDoubleOrNull()?.times(100.0) ?: 0.0).toLong()
            val previewRecord = remember(finalProviderName, walletName, lastFourDigits, previewBalMinor) {
                FinancialRecord(
                    id = existingRecord?.id ?: "preview",
                    category = FinancialCategory.WALLET,
                    institutionOrIssuer = finalProviderName.ifBlank { "Paytm" },
                    accountName = walletName.ifBlank { "Digital Wallet" },
                    accountNumberMasked = lastFourDigits.ifBlank { "WALLET" },
                    currentBalanceMinor = previewBalMinor,
                    currencyCode = "INR"
                )
            }

            FinancialRecordVisualCard(
                record = previewRecord,
                holderName = userProfile?.displayName ?: "WALLET HOLDER",
                currencySymbol = currency.symbol,
                currencyCode = currency.code,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Wallet Provider Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Wallet Provider *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                ExposedDropdownMenuBox(
                    expanded = isProviderDropdownExpanded,
                    onExpandedChange = { isProviderDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = if (provider == "Other Wallet" && customProvider.isNotBlank()) customProvider else provider,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Provider") },
                        leadingIcon = {
                            Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                                FinancialBrandAssets.FinancialInstitutionLogo(
                                    institutionName = finalProviderName,
                                    category = FinancialCategory.WALLET,
                                    size = 28.dp
                                )
                            }
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isProviderDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = isProviderDropdownExpanded,
                        onDismissRequest = { isProviderDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 280.dp)
                    ) {
                        POPULAR_WALLET_PROVIDERS.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p, fontWeight = FontWeight.Medium) },
                                leadingIcon = {
                                    FinancialBrandAssets.FinancialInstitutionLogo(
                                        institutionName = p,
                                        category = FinancialCategory.WALLET,
                                        size = 24.dp
                                    )
                                },
                                onClick = {
                                    provider = p
                                    if (p != "Other Wallet" && (walletName.isBlank() || walletName.endsWith("Wallet"))) {
                                        walletName = "$p $walletType"
                                    }
                                    isProviderDropdownExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }

                if (provider == "Other Wallet") {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customProvider,
                        onValueChange = {
                            customProvider = it
                            errorMessage = null
                        },
                        label = { Text("Enter Custom Wallet Provider Name *") },
                        placeholder = { Text("e.g. Sodexo, Ola Money, PayZapp") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // 3. Wallet Type (Pills)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Wallet Type",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WALLET_TYPE_OPTIONS.forEach { opt ->
                        val isSelected = walletType.equals(opt, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    walletType = opt
                                    if (walletName.isBlank() || walletName.endsWith("Wallet") || walletName.endsWith("UPI Lite")) {
                                        walletName = "$finalProviderName $opt"
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 4. Wallet Name / Title
            OutlinedTextField(
                value = walletName,
                onValueChange = {
                    walletName = it
                    errorMessage = null
                },
                label = { Text("Wallet Name / Label *") },
                placeholder = { Text("e.g. Primary Paytm Wallet, Amazon Pay Balance") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 5. Linked Mobile Number or Email (Optional)
            OutlinedTextField(
                value = linkedPhoneOrEmail,
                onValueChange = {
                    linkedPhoneOrEmail = it
                    // Auto-fill last 4 digits if phone number has digits
                    val d = it.filter { ch -> ch.isDigit() }
                    if (d.length >= 4 && lastFourDigits.isBlank()) {
                        lastFourDigits = d.takeLast(4)
                    }
                },
                label = { Text("Linked Mobile Number / Email (Optional)") },
                placeholder = { Text("e.g. +91 98765 43210 or user@gmail.com") },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "Used to identify wallet top-up and debit alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 6. Last 4 Digits / Suffix (Optional)
            OutlinedTextField(
                value = lastFourDigits,
                onValueChange = { digits ->
                    if (digits.length <= 4 && digits.all { it.isDigit() }) {
                        lastFourDigits = digits
                    }
                },
                label = { Text("Last 4 Digits of Linked Phone / Account (Optional)") },
                placeholder = { Text("e.g. 3210") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = {
                    Text(
                        text = "Matches wallet notifications ending with these digits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 7. Current Balance
            OutlinedTextField(
                value = balanceText,
                onValueChange = {
                    balanceText = it
                    errorMessage = null
                },
                label = { Text("Current Wallet Balance (${currency.symbol}) *") },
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

            // 8. Liquid Funds Switch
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
                        Text("Liquid Available Funds", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Included in immediately spendable liquid cash balance",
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

            // 9. Notes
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
                    if (finalProviderName.isBlank()) {
                        errorMessage = "Please enter or select a wallet provider"
                        return@Button
                    }
                    if (walletName.isBlank()) {
                        errorMessage = "Please enter a wallet label or title"
                        return@Button
                    }
                    val balanceVal = balanceText.toDoubleOrNull()
                    if (balanceVal == null || balanceVal < 0) {
                        errorMessage = "Please enter a valid wallet balance"
                        return@Button
                    }

                    // Duplicate Wallet Prevention
                    val duplicate = records.firstOrNull { existing ->
                        existing.id != existingRecord?.id &&
                        existing.category == FinancialCategory.WALLET &&
                        existing.institutionOrIssuer.equals(finalProviderName, ignoreCase = true) &&
                        (lastFourDigits.isBlank() || existing.accountNumberMasked?.endsWith(lastFourDigits) == true) &&
                        existing.accountName.equals(walletName.trim(), ignoreCase = true)
                    }
                    if (duplicate != null) {
                        errorMessage = "A wallet for $finalProviderName ($walletName) already exists in your portfolio."
                        return@Button
                    }

                    val balanceMinor = (balanceVal * 100.0).toLong()

                    val notesMetadata = buildString {
                        append("Type: $walletType")
                        if (linkedPhoneOrEmail.isNotBlank()) {
                            append(" | Contact: ${linkedPhoneOrEmail.trim()}")
                        }
                        if (notes.isNotBlank()) {
                            append(" | ${notes.trim()}")
                        }
                    }

                    val recordToSave = FinancialRecord(
                        id = existingRecord?.id ?: UUID.randomUUID().toString(),
                        category = FinancialCategory.WALLET,
                        institutionOrIssuer = finalProviderName,
                        accountName = walletName.trim(),
                        accountNumberMasked = lastFourDigits.ifBlank { null },
                        currentBalanceMinor = balanceMinor,
                        investedAmountMinor = null,
                        interestRateOrApr = null,
                        currencyCode = currency.code,
                        isAsset = true,
                        isLiquid = isLiquid,
                        source = existingRecord?.source ?: FinancialRecordSource.MANUAL,
                        lastUpdatedTimestamp = System.currentTimeMillis(),
                        notes = notesMetadata.trim(),
                        isArchived = existingRecord?.isArchived ?: false,
                        balanceReportedByProvider = existingRecord?.balanceReportedByProvider,
                        balanceReportedAt = existingRecord?.balanceReportedAt,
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
                    text = if (existingRecord != null) "Update Wallet" else "Save Wallet",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
