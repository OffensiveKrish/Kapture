package com.creditcardmanager.app.ui.screens.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.ui.components.ExpiryDateInputHandler
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.BankBrandAssets
import com.creditcardmanager.app.ui.components.BankSelectionModal
import com.creditcardmanager.app.ui.components.BankSelectorField
import com.creditcardmanager.app.ui.components.CardNetworkLogo
import com.creditcardmanager.app.ui.components.CardNetworkSelectionModal
import com.creditcardmanager.app.ui.components.CardNetworkSelectorField
import com.creditcardmanager.app.ui.components.CardVisual
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    cardId: String?,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val cards by viewModel.cards.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val localUserName by viewModel.localUserName.collectAsState()
    val existingCard = remember(cards, cardId) { cards.firstOrNull { it.id == cardId } }

    var nickname by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }
    var network by remember { mutableStateOf(CardNetwork.VISA) }
    var cardType by remember { mutableStateOf("Rewards") }
    var lastFourDigits by remember { mutableStateOf("") }
    var expiryFieldValue by remember {
        val initial = existingCard?.formattedExpiry ?: ""
        mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
    }
    var expiryText by remember { mutableStateOf(existingCard?.formattedExpiry ?: "") }
    var colorHex by remember { mutableStateOf("#1E3A8A") }
    var creditLimitText by remember { mutableStateOf("") }
    var statementDayText by remember { mutableStateOf("15") }
    var dueDateRule by remember { mutableStateOf(DueDateRuleType.DAYS_AFTER_STATEMENT) }
    var dueDaysAfterStmtText by remember { mutableStateOf("20") }
    var dueDayOfMonthText by remember { mutableStateOf("5") }
    var aprText by remember { mutableStateOf("42.0") }
    var annualFeeText by remember { mutableStateOf("0") }
    var annualFeeBillingMonth by remember { mutableStateOf(1) }
    var feeWaiverTargetText by remember { mutableStateOf("0") }
    var openingBalanceText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var remindersEnabled by remember { mutableStateOf(true) }

    var showBankPickerModal by remember { mutableStateOf(false) }
    var showNetworkPickerModal by remember { mutableStateOf(false) }
    var ruleExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingCard, userProfile, localUserName) {
        if (existingCard != null) {
            nickname = existingCard.nickname
            bankName = existingCard.bankName
            cardholderName = existingCard.cardholderName ?: ""
            network = existingCard.network
            cardType = existingCard.cardType
            lastFourDigits = existingCard.lastFourDigits ?: ""
            val formattedExp = existingCard.formattedExpiry ?: ""
            expiryText = formattedExp
            expiryFieldValue = TextFieldValue(formattedExp, TextRange(formattedExp.length))
            colorHex = existingCard.colorHex
            creditLimitText = (existingCard.creditLimitMinor / 100).toString()
            statementDayText = existingCard.statementDayOfMonth.toString()
            dueDateRule = existingCard.dueDateRuleType
            dueDaysAfterStmtText = existingCard.dueDateDaysAfterStatement.toString()
            dueDayOfMonthText = existingCard.dueDayOfMonth.toString()
            aprText = existingCard.aprPercentage.toString()
            annualFeeText = (existingCard.annualFeeMinor / 100).toString()
            annualFeeBillingMonth = existingCard.annualFeeBillingMonth
            feeWaiverTargetText = (existingCard.annualFeeWaiverTargetMinor / 100).toString()
            openingBalanceText = (existingCard.openingBalanceMinor / 100).toString()
            notes = existingCard.notes
            remindersEnabled = existingCard.remindersEnabled
        } else if (cardholderName.isBlank()) {
            val defaultName = userProfile?.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: localUserName.trim().takeIf { it.isNotBlank() }
                ?: ""
            cardholderName = defaultName
        }
    }

    val colorPresets = listOf(
        "#1E3A8A", // Navy Blue
        "#7E22CE", // Purple
        "#065F46", // Emerald
        "#991B1B", // Crimson
        "#B45309", // Amber
        "#374151", // Charcoal Slate
        "#0F172A"  // Obsidian Black
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (existingCard != null) "Edit Card" else "Add Credit Card",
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

            // 0. Live Interactive Card Showcase Preview
            val previewLimitMinor = CurrencyFormatter.parseToMinor(creditLimitText)
            val previewSpentMinor = CurrencyFormatter.parseToMinor(openingBalanceText)
            val (previewMonth, previewYear) = ExpiryDateInputHandler.parseExpiry(expiryText)
            val previewStmtDay = statementDayText.toIntOrNull()?.coerceIn(1, 31) ?: 15
            val previewDueDays = dueDaysAfterStmtText.toIntOrNull()?.coerceIn(1, 60) ?: 20
            val previewDueDayMonth = dueDayOfMonthText.toIntOrNull()?.coerceIn(1, 31) ?: 5
            val previewCard = remember(bankName, nickname, cardholderName, network, lastFourDigits, previewMonth, previewYear, colorHex, creditLimitText, statementDayText, dueDateRule, dueDaysAfterStmtText, dueDayOfMonthText) {
                CreditCard(
                    id = existingCard?.id ?: "preview",
                    nickname = nickname.ifBlank { "Card Name" },
                    bankName = bankName.ifBlank { "Select Bank" },
                    cardholderName = cardholderName.ifBlank { null },
                    lastFourDigits = lastFourDigits.ifBlank { null },
                    expiryMonth = previewMonth,
                    expiryYear = previewYear,
                    colorHex = colorHex,
                    network = network,
                    cardType = cardType,
                    creditLimitMinor = previewLimitMinor,
                    statementDayOfMonth = previewStmtDay,
                    dueDateRuleType = dueDateRule,
                    dueDateDaysAfterStatement = previewDueDays,
                    dueDayOfMonth = previewDueDayMonth
                )
            }

            CardVisual(
                card = previewCard,
                cardHolderName = cardholderName.ifBlank { null },
                availableCreditMinor = if (previewLimitMinor > 0) previewLimitMinor - previewSpentMinor else null,
                totalOutstandingMinor = previewSpentMinor,
                totalSpentMinor = previewSpentMinor,
                frontOnly = true,
                showExpiryOnFront = true,
                showActionsMenu = false,
                showFlipControl = false,
                modifier = Modifier.fillMaxWidth()
            )

            // 1. SELECT INDIAN BANK (Compact selector opening categorized search modal)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Bank / Issuer Name *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                BankSelectorField(
                    bankName = bankName,
                    onClick = { showBankPickerModal = true }
                )
            }

            // 2. CARD NICKNAME / VARIANT NAME
            OutlinedTextField(
                value = nickname,
                onValueChange = { input ->
                    nickname = input
                    val lower = input.lowercase()
                    if (lower.contains("rupay")) network = CardNetwork.RUPAY
                    else if (lower.contains("mastercard") || lower.contains("master card")) network = CardNetwork.MASTERCARD
                    else if (lower.contains("visa")) network = CardNetwork.VISA
                    else if (lower.contains("amex") || lower.contains("american express")) network = CardNetwork.AMEX
                    else if (lower.contains("diners")) network = CardNetwork.DINERS
                },
                label = { Text("Card Nickname / Variant Name *") },
                placeholder = { Text("e.g. Millennia, SimplyCLICK, Regalia, Amazon Pay") },
                modifier = Modifier.fillMaxWidth()
            )

            // CARDHOLDER NAME (Prefilled from profile, editable per card)
            OutlinedTextField(
                value = cardholderName,
                onValueChange = { cardholderName = it },
                label = { Text("Cardholder Name") },
                placeholder = { Text("e.g. Alex Morgan") },
                supportingText = {
                    Text(
                        text = "Prefilled from profile. Stored independently for this card.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            // 3. CARD NETWORK (Searchable dropdown selector using local assets/cards logos)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Card Network *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                CardNetworkSelectorField(
                    network = network,
                    onClick = { showNetworkPickerModal = true }
                )
            }

            // Last 4 Digits & Expiry (MM/YY)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = lastFourDigits,
                    onValueChange = { digits ->
                        if (digits.length <= 4) {
                            lastFourDigits = digits
                        }
                    },
                    label = { Text("Last 4 Digits") },
                    placeholder = { Text("e.g. 4521") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                val expiryError = remember(expiryFieldValue.text) {
                    val text = expiryFieldValue.text.trim()
                    if (text.isEmpty()) null
                    else {
                        val parts = text.split("/")
                        val mmStr = parts.getOrNull(0) ?: ""
                        val mm = mmStr.toIntOrNull()
                        if (mmStr.length == 2 && (mm == null || mm !in 1..12)) {
                            "Month must be 01-12"
                        } else if (text.length == 5) {
                            ExpiryDateInputHandler.validateExpiry(text)
                        } else null
                    }
                }

                OutlinedTextField(
                    value = expiryFieldValue,
                    onValueChange = { inputVal ->
                        expiryFieldValue = ExpiryDateInputHandler.formatInput(expiryFieldValue, inputVal)
                        expiryText = expiryFieldValue.text
                        errorMessage = null
                    },
                    label = { Text("Expiry (MM/YY)") },
                    placeholder = { Text("07/32") },
                    isError = expiryError != null,
                    supportingText = if (expiryError != null) {
                        { Text(expiryError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = cardType,
                onValueChange = { cardType = it },
                label = { Text("Card Type") },
                placeholder = { Text("Rewards, Cashback") },
                modifier = Modifier.fillMaxWidth()
            )

            // Credit Limit
            OutlinedTextField(
                value = creditLimitText,
                onValueChange = { creditLimitText = it },
                label = { Text("Credit Limit (₹) *") },
                placeholder = { Text("e.g. 150000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Color Themes
            Text(text = "Card Theme Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                colorPresets.forEach { hex ->
                    val color = Color(android.graphics.Color.parseColor(hex))
                    val isSelected = colorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { colorHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Billing Cycle & Due Date Configuration
            Text(text = "Billing Cycle & Due Date Rules", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = statementDayText,
                onValueChange = { statementDayText = it },
                label = { Text("Statement Date (Day of Month: 1-31) *") },
                placeholder = { Text("15") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = ruleExpanded,
                onExpandedChange = { ruleExpanded = it }
            ) {
                OutlinedTextField(
                    value = dueDateRule.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Due Date Calculation Rule") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ruleExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = ruleExpanded,
                    onDismissRequest = { ruleExpanded = false },
                    modifier = Modifier.heightIn(max = 240.dp)
                ) {
                    DueDateRuleType.values().forEach { rule ->
                        DropdownMenuItem(
                            text = { Text(rule.displayName) },
                            onClick = {
                                dueDateRule = rule
                                ruleExpanded = false
                            }
                        )
                    }
                }
            }

            if (dueDateRule == DueDateRuleType.DAYS_AFTER_STATEMENT) {
                OutlinedTextField(
                    value = dueDaysAfterStmtText,
                    onValueChange = { dueDaysAfterStmtText = it },
                    label = { Text("Grace Days After Statement") },
                    placeholder = { Text("20") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = dueDayOfMonthText,
                    onValueChange = { dueDayOfMonthText = it },
                    label = { Text("Fixed Due Day of Next Month") },
                    placeholder = { Text("5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Live Calculated Rule Explanation Banner
            val previewNextStmt = BillingCycleEngine.calculateNextStatementDate(previewCard)
            val previewNextDue = BillingCycleEngine.calculatePaymentDueDate(previewCard, previewNextStmt)
            val previewDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Next Statement: ${previewDateFormat.format(Date(previewNextStmt))} • Due: ${previewDateFormat.format(Date(previewNextDue))}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (dueDateRule == DueDateRuleType.DAYS_AFTER_STATEMENT) {
                                "Due date is set to exactly $previewDueDays days after each monthly statement."
                            } else {
                                "Due date falls on the ${com.creditcardmanager.app.ui.components.formatDayOrdinal(previewDueDayMonth)} of each month."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // APR & Fees
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = aprText,
                    onValueChange = { aprText = it },
                    label = { Text("APR (%)") },
                    placeholder = { Text("42.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = annualFeeText,
                    onValueChange = { annualFeeText = it },
                    label = { Text("Annual Fee (₹)") },
                    placeholder = { Text("500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = feeWaiverTargetText,
                onValueChange = { feeWaiverTargetText = it },
                label = { Text("Annual Fee Waiver Target (₹)") },
                placeholder = { Text("100000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Annual Fee Renewal Month
            val monthNames = listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
            ExposedDropdownMenuBox(
                expanded = monthExpanded,
                onExpandedChange = { monthExpanded = !monthExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = monthNames.getOrElse(annualFeeBillingMonth - 1) { "January" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Annual Fee Renewal Month") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = monthExpanded,
                    onDismissRequest = { monthExpanded = false },
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    monthNames.forEachIndexed { index, name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                annualFeeBillingMonth = index + 1
                                monthExpanded = false
                            }
                        )
                    }
                }
            }

            // Opening Balance
            OutlinedTextField(
                value = openingBalanceText,
                onValueChange = { openingBalanceText = it },
                label = { Text("Opening Outstanding Balance (₹)") },
                placeholder = { Text("0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Reminders Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Enable Local Reminders", style = MaterialTheme.typography.titleSmall)
                    Text(text = "Alerts 7d, 3d, 1d, and on due date", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = remindersEnabled, onCheckedChange = { remindersEnabled = it })
            }

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & Reward Terms") },
                placeholder = { Text("e.g. 5% cashback on Flipkart/Amazon, 4 lounge visits") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Save Button
            Button(
                onClick = {
                    if (bankName.isBlank() || nickname.isBlank()) {
                        errorMessage = "Bank Name and Card Nickname are required."
                        return@Button
                    }
                    val trimmedLast4 = lastFourDigits.trim().ifBlank { null }
                    val isDuplicate = cards.any { c ->
                        c.id != existingCard?.id &&
                        c.bankName.equals(bankName.trim(), ignoreCase = true) &&
                        (trimmedLast4 != null && c.lastFourDigits == trimmedLast4 || c.nickname.equals(nickname.trim(), ignoreCase = true))
                    }
                    if (isDuplicate) {
                        errorMessage = "A card from ${bankName.trim()} with this nickname or card digits already exists."
                        return@Button
                    }
                    val limit = CurrencyFormatter.parseToMinor(creditLimitText)
                    if (limit <= 0L) {
                        errorMessage = "Please enter a valid credit limit greater than 0."
                        return@Button
                    }
                    val stmtDay = statementDayText.toIntOrNull()?.coerceIn(1, 31) ?: 15
                    val dueDays = dueDaysAfterStmtText.toIntOrNull()?.coerceIn(1, 60) ?: 20
                    val dueDayMonth = dueDayOfMonthText.toIntOrNull()?.coerceIn(1, 31) ?: 5
                    val apr = aprText.toDoubleOrNull() ?: 36.0
                    val annualFee = CurrencyFormatter.parseToMinor(annualFeeText)
                    val waiverTarget = CurrencyFormatter.parseToMinor(feeWaiverTargetText)
                    val openingBal = CurrencyFormatter.parseToMinor(openingBalanceText)

                    if (expiryFieldValue.text.isNotBlank()) {
                        val expValidationErr = ExpiryDateInputHandler.validateExpiry(expiryFieldValue.text)
                        if (expValidationErr != null) {
                            errorMessage = expValidationErr
                            return@Button
                        }
                    }
                    val (expMonth, expYear) = ExpiryDateInputHandler.parseExpiry(expiryFieldValue.text)

                    val newCard = (existingCard ?: CreditCard(id = UUID.randomUUID().toString(), nickname = nickname, bankName = bankName, creditLimitMinor = limit)).copy(
                        nickname = nickname.trim(),
                        bankName = bankName.trim(),
                        cardholderName = cardholderName.trim().ifBlank { null },
                        network = network,
                        cardType = cardType.trim(),
                        lastFourDigits = lastFourDigits.trim().ifBlank { null },
                        expiryMonth = expMonth,
                        expiryYear = expYear,
                        colorHex = colorHex,
                        creditLimitMinor = limit,
                        statementDayOfMonth = stmtDay,
                        dueDateRuleType = dueDateRule,
                        dueDateDaysAfterStatement = dueDays,
                        dueDayOfMonth = dueDayMonth,
                        aprPercentage = apr,
                        annualFeeMinor = annualFee,
                        annualFeeBillingMonth = annualFeeBillingMonth,
                        annualFeeWaiverTargetMinor = waiverTarget,
                        openingBalanceMinor = openingBal,
                        notes = notes.trim(),
                        remindersEnabled = remindersEnabled,
                        updatedAt = System.currentTimeMillis()
                    )

                    viewModel.saveCard(newCard) {
                        onNavigateUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (existingCard != null) "Update Card" else "Save Card",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showBankPickerModal) {
        BankSelectionModal(
            selectedBankName = bankName,
            onSelectBank = { item ->
                bankName = item.bankName
                val branding = BankBrandAssets.resolve(item.bankName)
                val r = (branding.brandColor.red * 255).toInt()
                val g = (branding.brandColor.green * 255).toInt()
                val b = (branding.brandColor.blue * 255).toInt()
                colorHex = String.format("#%02X%02X%02X", r, g, b)
            },
            onDismissRequest = { showBankPickerModal = false }
        )
    }

    if (showNetworkPickerModal) {
        CardNetworkSelectionModal(
            selectedNetwork = network,
            onSelectNetwork = { chosenNet ->
                network = chosenNet
            },
            onDismissRequest = { showNetworkPickerModal = false }
        )
    }
}
