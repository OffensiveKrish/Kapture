package com.creditcardmanager.app.ui.screens.statements

import com.creditcardmanager.app.ui.components.AppDateTimeField
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.model.PaymentMethod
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementSettlementScreen(
    statementId: String,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val statements by viewModel.statements.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val stmt = statements.firstOrNull { it.id == statementId }
    if (stmt == null) {
        onNavigateUp()
        return
    }

    val card = cards.firstOrNull { it.id == stmt.cardId }
    val appliedPayments = payments.filter { it.statementId == stmt.id }
    val remaining = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, appliedPayments)

    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.US) }
    val dateTimeFormat = remember { SimpleDateFormat("EEEE, dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    // Settlement Payment Form State
    var amountText by remember(remaining) {
        mutableStateOf(if (remaining > 0L) CurrencyFormatter.formatMinorToDecimal(remaining) else "")
    }
    var paymentTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }
    var methodDropdownExpanded by remember { mutableStateOf(false) }
    var referenceText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var formErrorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Statement Settlement", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Card & Statement Overview
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (card != null) {
                                OfficialBankLogo(
                                    bankName = card.bankName,
                                    cardName = card.nickname,
                                    modifier = Modifier.size(36.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ElectricBlue.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = card?.nickname ?: "Credit Card",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!card?.lastFourDigits.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                        ) {
                                            Text(
                                                text = "•••• ${card!!.lastFourDigits}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Statement: ${dateFormat.format(Date(stmt.statementDate))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (stmt.isSettled) Emerald500.copy(alpha = 0.15f) else Amber500.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (stmt.isSettled) "SETTLED" else if (remaining == 0L) "PAID" else "UNPAID",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (stmt.isSettled || remaining == 0L) Emerald500 else Amber500,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Billed Closing Balance", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            CurrencyFormatter.format(stmt.statementClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR"),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val totalPaid = appliedPayments.sumOf { it.amountMinor }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Verified Payments Applied", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            CurrencyFormatter.format(totalPaid, currency.symbol, card?.currencyCode ?: "INR"),
                            fontWeight = FontWeight.SemiBold,
                            color = Emerald500
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Remaining Unpaid Balance", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                        Text(
                            CurrencyFormatter.format(remaining, currency.symbol, card?.currencyCode ?: "INR"),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (remaining == 0L) Emerald500 else Rose500
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Due Date", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            dateFormat.format(Date(stmt.paymentDueDate)),
                            fontWeight = FontWeight.Normal,
                            color = if (remaining > 0L && BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, System.currentTimeMillis())) Rose500 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Section A: If remaining > 0, Require recording payment details (strictly enforce no unbacked settled flag)
            if (remaining > 0L) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Amber500)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Financial Integrity Rule: Bills cannot be marked settled without recording valid payment details. Enter your payment information below to settle this balance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Record Settlement Payment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (formErrorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Rose500.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formErrorMessage!!,
                                    color = Rose500,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Settlement Amount
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                formErrorMessage = null
                            },
                            label = { Text("Payment Amount (${currency.symbol}) *") },
                            placeholder = { Text("e.g. ${CurrencyFormatter.formatMinorToDecimal(remaining)}") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Standardized Shared Payment Date & Time Field
                        AppDateTimeField(
                            value = paymentTimestamp,
                            onDateTimeSelected = {
                                paymentTimestamp = it
                                formErrorMessage = null
                            },
                            label = "Payment Date & Time *",
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Payment Method Dropdown
                        ExposedDropdownMenuBox(
                            expanded = methodDropdownExpanded,
                            onExpandedChange = { methodDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedMethod.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Payment Method *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = methodDropdownExpanded,
                                onDismissRequest = { methodDropdownExpanded = false },
                                modifier = Modifier.heightIn(max = 280.dp)
                            ) {
                                PaymentMethod.values().forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m.displayName) },
                                        onClick = {
                                            selectedMethod = m
                                            methodDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Reference / UTR Number
                        OutlinedTextField(
                            value = referenceText,
                            onValueChange = { referenceText = it },
                            label = { Text("Reference / UTR / Transaction ID") },
                            placeholder = { Text("e.g. UPI Ref 4109827364") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Notes
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Notes (Optional)") },
                            placeholder = { Text("e.g. Full settlement for statement") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                val amtMinor = CurrencyFormatter.parseToMinor(amountText)
                                if (amtMinor <= 0L) {
                                    formErrorMessage = "Please enter a valid payment amount greater than 0."
                                    return@Button
                                }
                                isSubmitting = true
                                viewModel.settleStatementWithPayment(
                                    statementId = stmt.id,
                                    amountMinor = amtMinor,
                                    paymentDate = paymentTimestamp,
                                    paymentMethod = selectedMethod,
                                    paymentReference = referenceText,
                                    notes = notesText
                                ) { success ->
                                    isSubmitting = false
                                    if (success) {
                                        Toast.makeText(context, "Payment recorded and statement settled!", Toast.LENGTH_SHORT).show()
                                        onNavigateUp()
                                    } else {
                                        formErrorMessage = "Failed to record settlement payment. Please verify inputs."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSubmitting) "Processing..." else "Record Payment & Settle Statement",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Section B: Remaining balance is 0 (Already paid in full by verified payments)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Emerald500.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Emerald500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Statement Fully Reconciled",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald500
                                )
                                Text(
                                    text = "All liabilities have been satisfied with verified payment records.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (appliedPayments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Applied Payments (${appliedPayments.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            appliedPayments.forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Payment, contentDescription = null, tint = Emerald500, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${p.paymentMethod.displayName} • ${dateFormat.format(Date(p.paymentDate))}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(p.amountMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald500
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!stmt.isSettled) {
                    Button(
                        onClick = {
                            viewModel.markStatementSettled(stmt.id, true) { success ->
                                if (success) {
                                    Toast.makeText(context, "Statement marked as settled in ledger.", Toast.LENGTH_SHORT).show()
                                    onNavigateUp()
                                } else {
                                    Toast.makeText(context, "Cannot settle statement with unpaid balance.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm Settlement (Close Billing Cycle)", fontWeight = FontWeight.Bold)
                    }
                } else if (stmt.isReopened) {
                    Button(
                        onClick = {
                            viewModel.finalizeReopenedStatement(stmt.id) {
                                Toast.makeText(context, "Statement cycle finalized.", Toast.LENGTH_SHORT).show()
                                onNavigateUp()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Finalize Statement Corrections", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            viewModel.reopenStatement(stmt.id) {
                                Toast.makeText(context, "Statement cycle reopened for corrections.", Toast.LENGTH_SHORT).show()
                                onNavigateUp()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reopen Statement Cycle for Corrections")
                    }
                }
            }
        }
    }
}
