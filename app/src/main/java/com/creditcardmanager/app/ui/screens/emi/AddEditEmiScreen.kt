package com.creditcardmanager.app.ui.screens.emi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Blue500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEmiScreen(
    viewModel: AppViewModel,
    cardId: String? = null,
    transactionId: String? = null,
    emiId: String? = null,
    onNavigateUp: () -> Unit
) {
    val cards by viewModel.cards.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    var selectedCard by remember {
        mutableStateOf(cards.firstOrNull { it.id == cardId } ?: cards.firstOrNull())
    }

    var selectedTransaction by remember {
        mutableStateOf(transactions.firstOrNull { it.id == transactionId })
    }

    var merchantOrTitle by remember {
        mutableStateOf(selectedTransaction?.merchantName?.ifBlank { selectedTransaction?.description } ?: "")
    }

    var principalInput by remember {
        mutableStateOf(
            if (selectedTransaction != null) {
                (selectedTransaction!!.amountMinor / 100.0).toString()
            } else ""
        )
    }

    var tenureMonths by remember { mutableIntStateOf(6) }
    var interestRateInput by remember { mutableStateOf("15.0") }
    var processingFeeInput by remember { mutableStateOf("199") }
    var emiType by remember { mutableStateOf(if (transactionId != null) EmiType.POST_PURCHASE_CONVERSION else EmiType.STANDARD_INTEREST) }
    var notes by remember { mutableStateOf("") }
    var cardDropdownExpanded by remember { mutableStateOf(false) }
    var txDropdownExpanded by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    // Prepopulate if editing existing EMI
    LaunchedEffect(emiId) {
        if (emiId != null) {
            val existing = viewModel.emiRepo.getEmiById(emiId)
            if (existing != null) {
                selectedCard = cards.firstOrNull { it.id == existing.cardId }
                if (existing.originalTransactionId != null) {
                    selectedTransaction = transactions.firstOrNull { it.id == existing.originalTransactionId }
                }
                merchantOrTitle = existing.merchantOrTitle
                principalInput = (existing.totalPrincipalMinor / 100.0).toString()
                tenureMonths = existing.tenureMonths
                interestRateInput = existing.annualInterestRate.toString()
                processingFeeInput = (existing.processingFeeMinor / 100.0).toString()
                emiType = existing.emiType
                notes = existing.notes
            }
        }
    }

    val principalMinor = remember(principalInput) {
        CurrencyFormatter.parseToMinor(principalInput)
    }

    val annualRatePercent = remember(interestRateInput) {
        interestRateInput.toFloatOrNull() ?: 0f
    }

    val processingFeeMinor = remember(processingFeeInput) {
        CurrencyFormatter.parseToMinor(processingFeeInput)
    }

    val processingFeeGstMinor = remember(processingFeeMinor) {
        (processingFeeMinor * 0.18).toLong()
    }

    // Live calculation via EmiAmortizationEngine
    val monthlyInstallmentMinor = remember(principalMinor, annualRatePercent, tenureMonths) {
        EmiAmortizationEngine.calculateMonthlyInstallment(principalMinor, annualRatePercent, tenureMonths)
    }

    val (totalInterestMinor, totalGstMinor) = remember(principalMinor, annualRatePercent, tenureMonths) {
        EmiAmortizationEngine.calculateTotalInterestAndGst(principalMinor, annualRatePercent, tenureMonths)
    }

    val totalLoanCostMinor = remember(principalMinor, totalInterestMinor, totalGstMinor, processingFeeMinor, processingFeeGstMinor) {
        principalMinor + totalInterestMinor + totalGstMinor + processingFeeMinor + processingFeeGstMinor
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (emiId != null) "Edit EMI" else "Add Credit Card EMI",
                onBackClick = onNavigateUp
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card Selector
            com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                selectedCard = selectedCard,
                cards = cards,
                onCardSelected = { card ->
                    selectedCard = card
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Linked Universal Transaction Selector
            val availableTxs = remember(transactions, selectedCard, emiId) {
                transactions.filter { tx ->
                    tx.cardId == selectedCard?.id && (tx.emiId == null || tx.emiId == emiId)
                }
            }
            if (availableTxs.isNotEmpty() || selectedTransaction != null) {
                Column {
                    Text(
                        text = "Linked Transaction (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { txDropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = Indigo500
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = selectedTransaction?.let { "${it.merchantName.ifBlank { it.description }} • ${CurrencyFormatter.format(it.amountMinor, currency.symbol, it.currencyCode)}" } ?: "None (Standalone Loan / EMI)",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selectedTransaction != null) {
                                    IconButton(
                                        onClick = { selectedTransaction = null },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Unlink", modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = txDropdownExpanded,
                            onDismissRequest = { txDropdownExpanded = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (Standalone Loan / EMI)") },
                                onClick = {
                                    selectedTransaction = null
                                    txDropdownExpanded = false
                                }
                            )
                            availableTxs.forEach { tx ->
                                DropdownMenuItem(
                                    text = { Text("${tx.merchantName.ifBlank { tx.description }} • ${CurrencyFormatter.format(tx.amountMinor, currency.symbol, tx.currencyCode)} • ${dateFormat.format(Date(tx.transactionDate))}") },
                                    onClick = {
                                        selectedTransaction = tx
                                        merchantOrTitle = tx.merchantName.ifBlank { tx.description }
                                        principalInput = (tx.amountMinor / 100.0).toString()
                                        emiType = EmiType.POST_PURCHASE_CONVERSION
                                        txDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // EMI Type Chips
            Column {
                Text(
                    text = "EMI Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = emiType == EmiType.STANDARD_INTEREST,
                            onClick = {
                                emiType = EmiType.STANDARD_INTEREST
                                if (interestRateInput == "0" || interestRateInput == "0.0") interestRateInput = "15.0"
                            },
                            label = { Text("Standard Interest") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = emiType == EmiType.MERCHANT_NO_COST,
                            onClick = {
                                emiType = EmiType.MERCHANT_NO_COST
                                interestRateInput = "0"
                            },
                            label = { Text("No-Cost EMI (0%)") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = emiType == EmiType.POST_PURCHASE_CONVERSION,
                            onClick = { emiType = EmiType.POST_PURCHASE_CONVERSION },
                            label = { Text("Card Conversion") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = emiType == EmiType.LOAN_ON_CARD,
                            onClick = { emiType = EmiType.LOAN_ON_CARD },
                            label = { Text("Loan on Card") }
                        )
                    }
                }
            }

            // Merchant / Title
            OutlinedTextField(
                value = merchantOrTitle,
                onValueChange = { merchantOrTitle = it },
                label = { Text("Merchant or Title (e.g. Apple MacBook, Amazon, TV)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Principal Amount
            OutlinedTextField(
                value = principalInput,
                onValueChange = { principalInput = it },
                label = { Text("Total Principal Amount (${currency.symbol})") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp)
            )

            // Tenure Chips
            Column {
                Text(
                    text = "Tenure (Months)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                val tenures = listOf(3, 6, 9, 12, 18, 24, 36)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tenures) { t ->
                        FilterChip(
                            selected = tenureMonths == t,
                            onClick = { tenureMonths = t },
                            label = { Text("$t M") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Indigo500,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Interest Rate & Processing Fee Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = interestRateInput,
                    onValueChange = { interestRateInput = it },
                    label = { Text("Interest Rate (% p.a.)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = processingFeeInput,
                    onValueChange = { processingFeeInput = it },
                    label = { Text("Processing Fee (${currency.symbol})") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Live Loan Breakdown Simulator Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = Indigo500
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Monthly Installment Preview",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${CurrencyFormatter.format(monthlyInstallmentMinor, currency.symbol, currency.code)} / month",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Indigo500
                    )
                    Text(
                        text = "Payable for $tenureMonths consecutive monthly statements",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Breakdown lines
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Loan Principal", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            CurrencyFormatter.format(principalMinor, currency.symbol, currency.code),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Bank Interest (${interestRateInput}%)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            CurrencyFormatter.format(totalInterestMinor, currency.symbol, currency.code),
                            fontWeight = FontWeight.SemiBold,
                            color = Amber500
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("18% GST on Interest & Fees", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            CurrencyFormatter.format(totalGstMinor + processingFeeGstMinor, currency.symbol, currency.code),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Processing Fee + GST", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            CurrencyFormatter.format(processingFeeMinor + processingFeeGstMinor, currency.symbol, currency.code),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Loan Outflow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            CurrencyFormatter.format(totalLoanCostMinor, currency.symbol, currency.code),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Indigo500
                        )
                    }
                }
            }

            // Accounting notice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Indigo500.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Indigo500,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Bank Accounting: The remaining principal will block your credit card limit, while only the monthly installment will be billed on statements to prevent double-counting.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Save Button
            Button(
                onClick = {
                    val card = selectedCard ?: return@Button
                    if (merchantOrTitle.isBlank() || principalMinor <= 0L) return@Button

                    val now = System.currentTimeMillis()
                    val dueTime = now + (30L * 24 * 60 * 60 * 1000)

                    val emi = CreditCardEmi(
                        id = emiId ?: UUID.randomUUID().toString(),
                        cardId = card.id,
                        originalTransactionId = selectedTransaction?.id,
                        merchantOrTitle = merchantOrTitle.trim(),
                        totalPrincipalMinor = principalMinor,
                        tenureMonths = tenureMonths,
                        annualInterestRate = annualRatePercent,
                        processingFeeMinor = processingFeeMinor,
                        processingFeeGstMinor = processingFeeGstMinor,
                        monthlyInstallmentMinor = monthlyInstallmentMinor,
                        totalInterestMinor = totalInterestMinor,
                        totalGstMinor = totalGstMinor + processingFeeGstMinor,
                        installmentsPaid = 0,
                        startDate = selectedTransaction?.transactionDate ?: now,
                        nextDueDate = dueTime,
                        status = EmiStatus.ACTIVE,
                        emiType = emiType,
                        notes = notes.trim()
                    )

                    if (emiId != null) {
                        viewModel.updateEmi(emi) { onNavigateUp() }
                    } else {
                        viewModel.saveEmi(emi) {
                            // If converted from an existing transaction, link emiId
                            val tx = selectedTransaction
                            if (tx != null) {
                                viewModel.saveTransaction(tx.copy(emiId = emi.id)) {
                                    onNavigateUp()
                                }
                            } else {
                                onNavigateUp()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                enabled = selectedCard != null && merchantOrTitle.isNotBlank() && principalMinor > 0L
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (emiId != null) "Update EMI" else "Save & Track EMI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
