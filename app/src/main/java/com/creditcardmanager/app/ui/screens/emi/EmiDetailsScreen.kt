package com.creditcardmanager.app.ui.screens.emi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.DetailedEmiInstallment
import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine
import com.creditcardmanager.app.domain.calculation.InstallmentLifecycleStatus
import com.creditcardmanager.app.domain.model.EmiInstallmentSchedule
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.ForeclosureQuote
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Blue500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiDetailsScreen(
    viewModel: AppViewModel,
    emiId: String,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val emis by viewModel.emis.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val emi = emis.firstOrNull { it.id == emiId }
    val card = emi?.let { e -> cards.firstOrNull { it.id == e.cardId } }
    val connectedTransaction = emi?.let { e ->
        transactions.firstOrNull { it.id == e.originalTransactionId || (e.id.isNotBlank() && it.emiId == e.id) }
    }

    var showForecloseDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMarkPaidDialog by remember { mutableStateOf(false) }
    var selectedInstallmentToLink by remember { mutableStateOf<DetailedEmiInstallment?>(null) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    if (emi == null) {
        Scaffold(
            topBar = { AppTopBar(title = "EMI Details", onBackClick = onNavigateUp) }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("EMI record not found.")
            }
        }
        return
    }

    val detailedSchedule = remember(emi, transactions, statements, payments) {
        EmiAmortizationEngine.resolveDetailedInstallments(emi, transactions, statements, payments)
    }

    val schedule = remember(emi) {
        EmiAmortizationEngine.generateAmortizationSchedule(emi)
    }

    val foreclosureQuote = remember(emi) {
        if (emi.status == EmiStatus.ACTIVE) {
            EmiAmortizationEngine.calculateForeclosureQuote(emi)
        } else null
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = emi.merchantOrTitle,
                onBackClick = onNavigateUp,
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete EMI", tint = Rose500)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Status & Card Badge
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.creditcardmanager.app.ui.components.CreditCardIdentityBadge(
                                card = card,
                                compact = true,
                                showNetwork = true
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (emi.status) {
                                    EmiStatus.ACTIVE -> Indigo500.copy(alpha = 0.15f)
                                    EmiStatus.COMPLETED -> Emerald500.copy(alpha = 0.15f)
                                    EmiStatus.FORECLOSED -> Rose500.copy(alpha = 0.15f)
                                    EmiStatus.CANCELLED -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Text(
                                    text = emi.status.displayName,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (emi.status) {
                                        EmiStatus.ACTIVE -> Indigo500
                                        EmiStatus.COMPLETED -> Emerald500
                                        EmiStatus.FORECLOSED -> Rose500
                                        EmiStatus.CANCELLED -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Repayment progress
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Installment ${emi.installmentsPaid} of ${emi.tenureMonths}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(emi.progress * 100).toInt()}% Paid",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Indigo500
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { emi.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Indigo500,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Type: ${emi.emiType.displayName} • APR: ${emi.annualInterestRate}% p.a.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Connected Purchase Transaction Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (connectedTransaction != null) Indigo500.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, if (connectedTransaction != null) Indigo500.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (connectedTransaction != null) Indigo500.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Receipt,
                                            contentDescription = null,
                                            tint = if (connectedTransaction != null) Indigo500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CONNECTED TRANSACTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (connectedTransaction != null) Indigo500 else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (connectedTransaction != null) "Linked Purchase" else "No Transaction Linked",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (connectedTransaction != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Indigo500.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Active Link",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Indigo500,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (connectedTransaction != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onNavigate(Screen.TransactionDetails.createRoute(connectedTransaction.id)) },
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = connectedTransaction.merchantName.ifBlank { connectedTransaction.description.ifBlank { "Card Purchase" } },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val categoryName = categories.firstOrNull { it.id == connectedTransaction.categoryId }?.name ?: "Card Purchase"
                                        Text(
                                            text = "${dateFormat.format(Date(connectedTransaction.transactionDate))} • $categoryName",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = CurrencyFormatter.format(connectedTransaction.amountMinor, currency.symbol, currency.code),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Indigo500
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "View",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Indigo500,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = null,
                                                tint = Indigo500,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Link this plan to a card purchase in Edit Transaction or Edit EMI for unified balance and installment reconciliation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Key Financial Metrics Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Monthly Installment",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.format(emi.monthlyInstallmentMinor, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Indigo500
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Remaining Principal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.format(emi.remainingPrincipalMinor, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Amber500
                            )
                        }
                    }
                }
            }

            // Interest & GST Breakdown Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Loan Financial Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Principal Borrowed", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyFormatter.format(emi.totalPrincipalMinor, currency.symbol, currency.code), fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Bank Interest", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyFormatter.format(emi.totalInterestMinor, currency.symbol, currency.code), fontWeight = FontWeight.SemiBold, color = Amber500)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total 18% GST", style = MaterialTheme.typography.bodyMedium)
                            Text(CurrencyFormatter.format(emi.totalGstMinor, currency.symbol, currency.code), fontWeight = FontWeight.SemiBold)
                        }
                        if (emi.processingFeeMinor > 0L) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Processing Fee (+ GST)", style = MaterialTheme.typography.bodyMedium)
                                Text(CurrencyFormatter.format(emi.processingFeeMinor + emi.processingFeeGstMinor, currency.symbol, currency.code), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Action Buttons (Only if Active)
            if (emi.status == EmiStatus.ACTIVE) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showMarkPaidDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Paid", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = { showForecloseDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.HourglassBottom, contentDescription = null, tint = Amber500)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Foreclose", fontWeight = FontWeight.Bold, color = Amber500)
                        }
                    }
                }
            }

            // Amortization Schedule Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Amortization Schedule (${detailedSchedule.size} Months)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Schedule Table Rows
            items(detailedSchedule, key = { it.installmentNumber }) { item ->
                AmortizationRowItem(
                    installment = item,
                    card = card,
                    currencySymbol = currency.symbol,
                    currencyCode = card?.currencyCode ?: currency.code,
                    dateFormat = dateFormat,
                    onNavigateToStatement = { stmtId -> onNavigate(Screen.StatementDetails.createRoute(stmtId)) },
                    onLinkOrReassignStatement = { inst -> selectedInstallmentToLink = inst }
                )
            }
        }
    }

    // Mark Installment Paid Dialog
    if (showMarkPaidDialog) {
        val nextNumber = emi.installmentsPaid + 1
        AlertDialog(
            onDismissRequest = { showMarkPaidDialog = false },
            title = { Text("Confirm Installment Payment") },
            text = {
                Text("Mark installment #$nextNumber of ${emi.tenureMonths} (${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currency.symbol, currency.code)}) as billed & paid on your card? This will also post an installment transaction to your card history.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.markEmiInstallmentPaid(emi.id, createTransaction = true)
                        showMarkPaidDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500)
                ) {
                    Text("Confirm Payment", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkPaidDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Foreclosure Dialog
    if (showForecloseDialog && foreclosureQuote != null) {
        AlertDialog(
            onDismissRequest = { showForecloseDialog = false },
            title = { Text("Foreclose / Pre-close EMI Early") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Banks allow early payoff of EMI loans with a small pre-closure fee.")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Remaining Principal:")
                        Text(CurrencyFormatter.format(foreclosureQuote.remainingPrincipalMinor, currency.symbol, currency.code), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pre-closure Fee (${foreclosureQuote.foreclosureFeePercentage}%):")
                        Text(CurrencyFormatter.format(foreclosureQuote.foreclosureFeeMinor, currency.symbol, currency.code))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("18% GST on Fee:")
                        Text(CurrencyFormatter.format(foreclosureQuote.gstOnForeclosureFeeMinor, currency.symbol, currency.code))
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Settlement Payoff:", fontWeight = FontWeight.Bold)
                        Text(CurrencyFormatter.format(foreclosureQuote.totalSettlementPayableMinor, currency.symbol, currency.code), fontWeight = FontWeight.Bold, color = Amber500)
                    }
                    Text(
                        text = "🎉 You will save ${CurrencyFormatter.format(foreclosureQuote.interestSavingsMinor, currency.symbol, currency.code)} in future scheduled interest!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald500,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.forecloseEmi(emi.id, foreclosureQuote, createSettlementTransaction = true)
                        showForecloseDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                ) {
                    Text("Pay & Foreclose", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForecloseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete EMI Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete EMI") },
            text = { Text("Are you sure you want to remove this EMI? This will unblock its remaining principal from your card limit.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEmi(emi.id) {
                            showDeleteDialog = false
                            onNavigateUp()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Link or Reassign Installment Dialog
    if (selectedInstallmentToLink != null) {
        val targetInst = selectedInstallmentToLink!!
        val cardStatements = remember(statements, emi.cardId) {
            statements.filter { it.cardId == emi.cardId }.sortedByDescending { it.statementDate }
        }

        AlertDialog(
            onDismissRequest = { selectedInstallmentToLink = null },
            title = { Text("Link Installment #${targetInst.installmentNumber} to Statement") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Assign this EMI installment (${CurrencyFormatter.format(targetInst.totalInstallmentMinor, currency.symbol, card?.currencyCode ?: "INR")}) to a billing cycle statement.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    if (targetInst.isBilled && targetInst.linkedTransactionId != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Rose500.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.unlinkEmiInstallmentFromStatement(targetInst.linkedTransactionId)
                                selectedInstallmentToLink = null
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Unlink / Remove from Statement",
                                    color = Rose500,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    if (cardStatements.isEmpty()) {
                        Text(
                            text = "No statements found for this card yet. Please generate or wait for a statement cycle.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        cardStatements.forEach { stmt ->
                            val isCurrentTarget = stmt.id == targetInst.linkedStatementId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isCurrentTarget) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    viewModel.linkEmiInstallmentToStatement(
                                        emiId = emi.id,
                                        installmentNumber = targetInst.installmentNumber,
                                        targetStatementId = stmt.id
                                    )
                                    selectedInstallmentToLink = null
                                }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Statement of ${dateFormat.format(Date(stmt.statementDate))}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Due: ${dateFormat.format(Date(stmt.paymentDueDate))} • Total Bill: ${CurrencyFormatter.format(stmt.statementClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedInstallmentToLink = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AmortizationRowItem(
    installment: DetailedEmiInstallment,
    card: com.creditcardmanager.app.domain.model.CreditCard?,
    currencySymbol: String,
    currencyCode: String,
    dateFormat: SimpleDateFormat,
    onNavigateToStatement: (String) -> Unit,
    onLinkOrReassignStatement: (DetailedEmiInstallment) -> Unit
) {
    val statusColor = when (installment.status) {
        InstallmentLifecycleStatus.PAID -> Emerald500
        InstallmentLifecycleStatus.BILLED -> Blue500
        InstallmentLifecycleStatus.PARTIALLY_PAID -> Amber500
        InstallmentLifecycleStatus.OVERDUE -> Rose500
        InstallmentLifecycleStatus.CANCELLED -> MaterialTheme.colorScheme.outline
        InstallmentLifecycleStatus.SCHEDULED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (installment.isPaid) {
                Emerald500.copy(alpha = 0.06f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (installment.isPaid) Emerald500 else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (installment.isPaid) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            } else {
                                Text(
                                    text = "${installment.installmentNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Month #${installment.installmentNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = installment.status.displayName.uppercase(),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                        Text(
                            text = "Due: ${dateFormat.format(Date(installment.dueDate))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.format(installment.totalInstallmentMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (installment.isPaid) Emerald500 else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "P: ${CurrencyFormatter.format(installment.principalMinor, currencySymbol, currencyCode)} • Int: ${CurrencyFormatter.format(installment.interestMinor + installment.gstOnInterestMinor, currencySymbol, currencyCode)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(6.dp))

            // Statement Association Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (installment.linkedStatementId != null) {
                    Row(
                        modifier = Modifier.clickable { onNavigateToStatement(installment.linkedStatementId) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val stmtDateText = installment.linkedStatementDate?.let { dateFormat.format(Date(it)) } ?: "Statement"
                        Text(
                            text = "Billed in: Stmt of $stmtDateText",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    TextButton(
                        onClick = { onLinkOrReassignStatement(installment) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Reassign", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Text(
                        text = "Not Billed / Unlinked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { onLinkOrReassignStatement(installment) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Link to Stmt", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
