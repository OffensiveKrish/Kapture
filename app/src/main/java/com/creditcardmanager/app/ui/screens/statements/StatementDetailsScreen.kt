package com.creditcardmanager.app.ui.screens.statements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementDetailsScreen(
    statementId: String,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val statements by viewModel.statements.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val emis by viewModel.emis.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }

    val stmt = statements.firstOrNull { it.id == statementId }
    if (stmt == null) {
        onNavigateUp()
        return
    }

    val card = cards.firstOrNull { it.id == stmt.cardId }
    val paymentSummary = remember(stmt, payments, statements, transactions, emis) {
        val cardStmts = statements.filter { it.cardId == stmt.cardId }
        BillingCycleStatementEngine.calculateStatementPaymentSummary(
            statement = stmt,
            payments = payments,
            transactions = transactions,
            emis = emis,
            allStatements = cardStmts
        )
    }
    val billedTransactions = remember(stmt, transactions) {
        transactions.filter { it.statementId == stmt.id }.sortedByDescending { it.transactionDate }
    }
    val appliedPayments = remember(stmt, payments) {
        payments.filter { it.statementId == stmt.id }.sortedByDescending { it.paymentDate }
    }

    val isBankConfirmed = stmt.notes.contains("Bank-Confirmed", ignoreCase = true)
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.US) }
    val txDateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    val (statusBg, statusFg, statusLabel) = when (paymentSummary.status) {
        StatementPaymentStatus.PAID -> Triple(Emerald500.copy(alpha = 0.15f), Emerald500, "PAID")
        StatementPaymentStatus.PARTIALLY_PAID -> Triple(Amber500.copy(alpha = 0.15f), Amber500, "PARTIALLY PAID")
        StatementPaymentStatus.UNPAID -> Triple(Rose500.copy(alpha = 0.15f), Rose500, "UNPAID")
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Statement Summary",
                onBackClick = onNavigateUp,
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Statement",
                            tint = Rose500
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Balance Hero & Payment Status
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status and Source Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isBankConfirmed) ElectricBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isBankConfirmed) "BANK-CONFIRMED STATEMENT" else "ESTIMATED STATEMENT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isBankConfirmed) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (stmt.isReopened) Amber500.copy(alpha = 0.18f) else statusBg
                        ) {
                            Text(
                                text = if (stmt.isReopened) "REOPENED (CORRECTIONS ACTIVE)" else statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (stmt.isReopened) Amber500 else statusFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (stmt.isReopened) "CORRECTED STATEMENT BALANCE" else "TOTAL STATEMENT BALANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.format(stmt.statementClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR"),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    // Historical Correction Banner if original balance differs from current closing balance
                    if (stmt.originalClosingBalanceMinor != null && stmt.originalClosingBalanceMinor != stmt.statementClosingBalanceMinor) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Amber500.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Historical Statement Correction",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Original Amount: ${CurrencyFormatter.format(stmt.originalClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    val diff = stmt.statementClosingBalanceMinor - stmt.originalClosingBalanceMinor
                                    Text(
                                        text = "Adjustment: ${if (diff > 0) "+" else ""}${CurrencyFormatter.format(diff, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (diff > 0) Rose500 else Emerald500
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Three columns: Paid So Far, Remaining Due, Minimum Due
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Paid So Far", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(paymentSummary.totalPaidMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500
                            )
                        }

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Remaining Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(paymentSummary.remainingDueMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (paymentSummary.remainingDueMinor == 0L) Emerald500 else Rose500
                            )
                        }

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Minimum Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(stmt.minimumAmountDueMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Card 2: Key Dates & Card Details
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Statement Information", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Card", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        com.creditcardmanager.app.ui.components.CreditCardIdentityBadge(
                            card = card,
                            compact = true,
                            showNetwork = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Statement Cutoff Date", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(dateFormat.format(Date(stmt.statementDate)), fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Deadline", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            dateFormat.format(Date(stmt.paymentDueDate)),
                            fontWeight = FontWeight.SemiBold,
                            color = if (paymentSummary.remainingDueMinor > 0L && BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, System.currentTimeMillis())) Rose500 else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (stmt.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Notes", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = stmt.notes,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Card 3: Billed Transactions & EMI Installments
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Billed Transactions & EMIs (${billedTransactions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Emerald500.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "BILLED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (billedTransactions.isEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No individual transactions are linked to this statement record yet. Use 'Reconcile with Transactions' to link transactions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            billedTransactions.forEach { tx ->
                                val category = categories.firstOrNull { it.id == tx.categoryId }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        com.creditcardmanager.app.ui.components.UnifiedTransactionCard(
                                            transaction = tx,
                                            card = card,
                                            category = category,
                                            currencySymbol = currency.symbol,
                                            isBilled = true,
                                            onClick = {
                                                if (tx.emiId != null) {
                                                    onNavigate(Screen.EmiDetails.createRoute(tx.emiId))
                                                } else {
                                                    onNavigate(Screen.TransactionDetails.createRoute(tx.id))
                                                }
                                            }
                                        )
                                    }
                                    if (stmt.isReopened) {
                                        IconButton(
                                            onClick = {
                                                viewModel.removeTransactionFromStatement(stmt.id, tx.id)
                                            },
                                            modifier = Modifier.size(36.dp).padding(start = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Unlink from statement",
                                                tint = Rose500,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 4: Payments Applied
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reconciled Payments (${appliedPayments.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (paymentSummary.isFullySettled) {
                            Text("SETTLED", color = Emerald500, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (appliedPayments.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No verified payments have been reconciled against this statement yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        appliedPayments.forEach { p ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigate(Screen.PaymentDetails.createRoute(p.id)) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, tint = Emerald500, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text(p.paymentMethod.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "${p.status.displayName} • ${txDateFormat.format(Date(p.paymentDate))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Text(
                                    CurrencyFormatter.format(p.amountMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald500
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onNavigate(Screen.AddPayment.createRoute(stmt.cardId, stmt.id)) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.Payment, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay Bill", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = { onNavigate(Screen.StatementSettlement.createRoute(stmt.id)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Settle Bill", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Reopen or Finalize Cycle Actions
            if (stmt.isReopened) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Cycle Currently Reopened for Corrections",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = Amber500
                        )
                        Text(
                            text = "You can add missing transactions, correct associations, and re-calculate balances. Payments previously applied remain intact.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.finalizeReopenedStatement(stmt.id) {
                                        // Finalized
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Finalize Cycle")
                            }
                            OutlinedButton(
                                onClick = { onNavigate(Screen.AddTransaction.createRoute(stmt.cardId)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ Add Tx")
                            }
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        viewModel.reopenStatement(stmt.id) {
                            // Reopened
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reopen Statement Cycle for Corrections")
                }
            }

            // Reconcile and fix discrepancies
            Button(
                onClick = {
                    viewModel.resolveReconciliationDiscrepancies(stmt.id) {
                        // Discrepancies resolved and statement balanced
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.PlaylistAddCheck, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reconcile & Auto-Link Cycle Transactions")
            }

            // Delete Statement Action
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500),
                border = BorderStroke(1.dp, Rose500.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = Rose500)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Delete Statement", color = Rose500)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text("Delete Statement?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Are you sure you want to delete the statement for ${dateFormat.format(Date(stmt.statementDate))}?\n\n" +
                    "• All billed transactions will return to unbilled spending in your active cycle.\n" +
                    "• Applied payments will be safely preserved and unlinked.\n" +
                    "• Any billed EMI installments will be safely rolled back."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteStatement(stmt.id) { success ->
                            if (success) {
                                Toast.makeText(context, "Statement deleted. Transactions restored to unbilled.", Toast.LENGTH_SHORT).show()
                                onNavigateUp()
                            } else {
                                Toast.makeText(context, "Failed to delete statement", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) {
                    Text("Delete Statement", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
