package com.creditcardmanager.app.ui.screens.payments

import com.creditcardmanager.app.ui.components.AppDateTimeField
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentSummary
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class UnpaidStatementOption(
    val statement: Statement,
    val summary: StatementPaymentSummary,
    val isOverdue: Boolean,
    val overdueDays: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentScreen(
    paymentId: String? = null,
    preselectedCardId: String? = null,
    preselectedStatementId: String? = null,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val cards by viewModel.cards.collectAsState()
    val allPayments by viewModel.payments.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val emis by viewModel.emis.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val existingPayment = remember(allPayments, paymentId) {
        if (!paymentId.isNullOrBlank()) {
            allPayments.firstOrNull { it.id == paymentId }
        } else {
            null
        }
    }
    val isEditMode = existingPayment != null

    var selectedCardId by remember {
        mutableStateOf(
            existingPayment?.cardId
                ?: preselectedCardId
                ?: preselectedStatementId?.let { sId -> statements.firstOrNull { it.id == sId }?.cardId }
                ?: cards.firstOrNull()?.id
                ?: ""
        )
    }
    var selectedStatementId by remember { mutableStateOf(existingPayment?.statementId ?: preselectedStatementId) }
    var amountText by remember {
        mutableStateOf(
            if (existingPayment != null) CurrencyFormatter.formatMinorToDecimal(existingPayment.amountMinor) else ""
        )
    }
    var paymentTimestamp by remember { mutableStateOf(existingPayment?.paymentDate ?: System.currentTimeMillis()) }
    var paymentMethod by remember { mutableStateOf(existingPayment?.paymentMethod ?: PaymentMethod.UPI) }
    var paymentStatus by remember { mutableStateOf(existingPayment?.paymentStatus ?: PaymentStatus.COMPLETED) }
    var reference by remember { mutableStateOf(existingPayment?.paymentReference ?: "") }
    var notes by remember { mutableStateOf(existingPayment?.notes ?: "") }

    var cardDropdownExpanded by remember { mutableStateOf(false) }
    var statementDropdownExpanded by remember { mutableStateOf(false) }
    var methodDropdownExpanded by remember { mutableStateOf(false) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDuplicateWarningDialog by remember { mutableStateOf(false) }
    var pendingPaymentToSave by remember { mutableStateOf<Payment?>(null) }

    LaunchedEffect(existingPayment) {
        if (existingPayment != null) {
            selectedCardId = existingPayment.cardId
            selectedStatementId = existingPayment.statementId
            amountText = CurrencyFormatter.formatMinorToDecimal(existingPayment.amountMinor)
            paymentTimestamp = existingPayment.paymentDate
            paymentMethod = existingPayment.paymentMethod
            paymentStatus = existingPayment.paymentStatus
            reference = existingPayment.paymentReference
            notes = existingPayment.notes
        }
    }

    // Synchronize initial card if cards state was populated after composition
    LaunchedEffect(cards, preselectedCardId, preselectedStatementId) {
        if (selectedCardId.isBlank() && cards.isNotEmpty()) {
            val matchedCardId = preselectedCardId?.takeIf { id -> cards.any { it.id == id } }
                ?: preselectedStatementId?.let { sId -> statements.firstOrNull { it.id == sId }?.cardId }
                ?: cards.firstOrNull()?.id
                ?: ""
            selectedCardId = matchedCardId
        }
    }

    val now = remember { System.currentTimeMillis() }
    val effectivePayments = remember(allPayments, existingPayment) {
        if (existingPayment != null) {
            allPayments.filter { it.id != existingPayment.id }
        } else {
            allPayments
        }
    }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
    val cardAllStatements = remember(statements, selectedCardId) {
        if (selectedCardId.isBlank()) emptyList()
        else statements.filter { it.cardId == selectedCardId }
    }

    // Display ONLY unpaid statements; never show fully paid / settled statements for auto-linking
    val unpaidStatements = remember(cardAllStatements, effectivePayments, transactions, emis, existingPayment, now) {
        cardAllStatements.mapNotNull { stmt ->
            val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
                statement = stmt,
                payments = effectivePayments,
                transactions = transactions,
                emis = emis,
                allStatements = cardAllStatements,
                currentTime = now
            )
            val isOverdue = summary.remainingDueMinor > 0L && BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, now)
            val overdueDays = if (isOverdue) {
                BillingCycleEngine.calendarDaysBetween(stmt.paymentDueDate, now).toInt().coerceAtLeast(1)
            } else 0
            val isUnpaid = summary.remainingDueMinor > 0L && !stmt.isSettled
            val isCurrentlyLinked = existingPayment != null && stmt.id == existingPayment.statementId
            if (isUnpaid || isCurrentlyLinked) {
                UnpaidStatementOption(
                    statement = stmt,
                    summary = summary,
                    isOverdue = isOverdue,
                    overdueDays = overdueDays
                )
            } else {
                null
            }
        }.sortedBy { it.statement.paymentDueDate } // Prioritize oldest due date / longest overdue first
    }

    val selectedStatementOption = remember(unpaidStatements, selectedStatementId) {
        unpaidStatements.firstOrNull { it.statement.id == selectedStatementId }
    }

    // Track card switches to auto-detect and auto-link unpaid statements
    var lastProcessedCardId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedCardId, unpaidStatements) {
        if (!isEditMode && selectedCardId.isNotBlank()) {
            if (selectedCardId != lastProcessedCardId) {
                lastProcessedCardId = selectedCardId
                val targetOption = if (preselectedStatementId != null) {
                    unpaidStatements.firstOrNull { it.statement.id == preselectedStatementId }
                        ?: unpaidStatements.firstOrNull()
                } else {
                    unpaidStatements.firstOrNull()
                }

                if (targetOption != null) {
                    selectedStatementId = targetOption.statement.id
                    amountText = CurrencyFormatter.formatMinorToDecimal(targetOption.summary.remainingDueMinor)
                } else {
                    // If no unpaid statement exists, allow the payment to be recorded as a general card payment without linking a statement
                    selectedStatementId = null
                    amountText = ""
                }
            }
        }
    }

    val dateTimeFormat = remember { SimpleDateFormat("EEEE, dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    fun executeSave(payment: Payment) {
        isSaving = true
        val originalCardId = existingPayment?.cardId
        viewModel.savePayment(payment, previousCardId = originalCardId) {
            isSaving = false
            onNavigateUp()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEditMode) "Edit Payment" else "Record Payment",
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Linked Credit Card
            com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                selectedCard = selectedCard,
                cards = cards,
                onCardSelected = { card ->
                    selectedCardId = card.id
                    errorMessage = null
                },
                label = "Linked Credit Card *",
                modifier = Modifier.fillMaxWidth()
            )

            // Payment Amount
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("Payment Amount (${currency.symbol}) *") },
                placeholder = { Text("e.g. 5000.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            // Standardized Shared Date & Time Field
            AppDateTimeField(
                value = paymentTimestamp,
                onDateTimeSelected = { paymentTimestamp = it },
                label = "Payment Date & Time",
                modifier = Modifier.fillMaxWidth()
            )

            // Smart Bill Payment Linking (Optional statement or General Payment)
            ExposedDropdownMenuBox(
                expanded = statementDropdownExpanded,
                onExpandedChange = { statementDropdownExpanded = it }
            ) {
                val stmtLabel = if (selectedStatementOption != null) {
                    val stmtDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val overdueNote = if (selectedStatementOption.isOverdue) " • OVERDUE (${selectedStatementOption.overdueDays}d)" else ""
                    "Statement of ${stmtDateFormat.format(Date(selectedStatementOption.statement.statementDate))} (${CurrencyFormatter.format(selectedStatementOption.summary.remainingDueMinor, currency.symbol, currency.code)}$overdueNote)"
                } else if (unpaidStatements.isEmpty()) {
                    "General Payment (No Unpaid Statement)"
                } else {
                    "General Payment (No Statement Linked)"
                }

                OutlinedTextField(
                    value = stmtLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Linked Billing Statement") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statementDropdownExpanded) },
                    supportingText = {
                        if (unpaidStatements.isEmpty()) {
                            Text(
                                text = "All statements settled. Recording as a general card payment.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (selectedStatementOption != null) {
                            Text(
                                text = if (selectedStatementOption.isOverdue) {
                                    "Auto-linked to overdue statement • Past due ${selectedStatementOption.overdueDays} days ago"
                                } else {
                                    "Auto-linked to unpaid statement • Due ${SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(selectedStatementOption.statement.paymentDueDate))}"
                                },
                                color = if (selectedStatementOption.isOverdue) Rose500 else Emerald500
                            )
                        } else {
                            Text(
                                text = "Recording as a general card payment without statement link.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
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
                        text = { Text("General Payment (No Statement Linked)") },
                        onClick = {
                            selectedStatementId = null
                            statementDropdownExpanded = false
                        }
                    )
                    unpaidStatements.forEach { opt ->
                        val sFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        val dueFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Statement: ${sFormat.format(Date(opt.statement.statementDate))}")
                                    Text(
                                        text = "Due: ${CurrencyFormatter.format(opt.summary.remainingDueMinor, currency.symbol, currency.code)}${if (opt.isOverdue) " • OVERDUE (${opt.overdueDays}d)" else " • Due: ${dueFormat.format(Date(opt.statement.paymentDueDate))}"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (opt.isOverdue) Rose500 else ElectricBlue
                                    )
                                }
                            },
                            onClick = {
                                selectedStatementId = opt.statement.id
                                amountText = CurrencyFormatter.formatMinorToDecimal(opt.summary.remainingDueMinor)
                                errorMessage = null
                                statementDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Payment Method Dropdown
            ExposedDropdownMenuBox(
                expanded = methodDropdownExpanded,
                onExpandedChange = { methodDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = paymentMethod.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Payment Method") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = methodDropdownExpanded,
                    onDismissRequest = { methodDropdownExpanded = false },
                    modifier = Modifier.heightIn(max = 240.dp)
                ) {
                    PaymentMethod.values().forEach { method ->
                        DropdownMenuItem(
                            text = { Text(method.displayName) },
                            onClick = {
                                paymentMethod = method
                                methodDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Payment Status Dropdown
            ExposedDropdownMenuBox(
                expanded = statusDropdownExpanded,
                onExpandedChange = { statusDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = paymentStatus.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Payment Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = statusDropdownExpanded,
                    onDismissRequest = { statusDropdownExpanded = false },
                    modifier = Modifier.heightIn(max = 220.dp)
                ) {
                    PaymentStatus.values().forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status.displayName) },
                            onClick = {
                                paymentStatus = status
                                statusDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Reference / UTR
            OutlinedTextField(
                value = reference,
                onValueChange = { reference = it },
                label = { Text("Reference / UTR / Transaction No.") },
                placeholder = { Text("e.g. UPI Ref 3290481239") },
                modifier = Modifier.fillMaxWidth()
            )

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Optional notes or receipt details") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (isSaving) return@Button

                    val amt = CurrencyFormatter.parseToMinor(amountText)
                    if (selectedCardId.isBlank()) {
                        errorMessage = "Please select a credit card."
                        return@Button
                    }
                    if (amt <= 0L) {
                        errorMessage = "Please enter a valid payment amount greater than 0."
                        return@Button
                    }

                    val paymentToSave = (existingPayment ?: Payment(
                        id = UUID.randomUUID().toString(),
                        cardId = selectedCardId,
                        amountMinor = amt,
                        paymentDate = paymentTimestamp
                    )).copy(
                        cardId = selectedCardId,
                        statementId = selectedStatementId,
                        amountMinor = amt,
                        paymentDate = paymentTimestamp,
                        paymentMethod = paymentMethod,
                        paymentReference = reference.trim(),
                        paymentStatus = paymentStatus,
                        notes = notes.trim()
                    )

                    // Duplicate payment prevention check
                    val calNew = Calendar.getInstance().apply { timeInMillis = paymentTimestamp }
                    val duplicateExists = allPayments.any { p ->
                        if (p.id == paymentToSave.id) return@any false
                        if (p.cardId != selectedCardId) return@any false
                        if (p.amountMinor != amt) return@any false

                        if (reference.isNotBlank() && p.paymentReference.isNotBlank() &&
                            reference.trim().equals(p.paymentReference.trim(), ignoreCase = true)
                        ) {
                            return@any true
                        }

                        val calExisting = Calendar.getInstance().apply { timeInMillis = p.paymentDate }
                        val sameDay = calNew.get(Calendar.YEAR) == calExisting.get(Calendar.YEAR) &&
                                      calNew.get(Calendar.DAY_OF_YEAR) == calExisting.get(Calendar.DAY_OF_YEAR)
                        sameDay
                    }

                    if (duplicateExists) {
                        pendingPaymentToSave = paymentToSave
                        showDuplicateWarningDialog = true
                    } else {
                        executeSave(paymentToSave)
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isSaving) "Saving..." else if (isEditMode) "Update Payment" else "Record Payment",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showDuplicateWarningDialog && pendingPaymentToSave != null) {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(pendingPaymentToSave!!.paymentDate))
        AlertDialog(
            onDismissRequest = {
                showDuplicateWarningDialog = false
                pendingPaymentToSave = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = Amber500,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Potential Duplicate Payment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "A payment of ${CurrencyFormatter.format(pendingPaymentToSave!!.amountMinor, currency.symbol, currency.code)} for this credit card is already recorded on $dateStr.\n\nAre you sure you want to save this payment?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = pendingPaymentToSave!!
                        showDuplicateWarningDialog = false
                        pendingPaymentToSave = null
                        executeSave(p)
                    }
                ) {
                    Text("Save Anyway")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDuplicateWarningDialog = false
                        pendingPaymentToSave = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
