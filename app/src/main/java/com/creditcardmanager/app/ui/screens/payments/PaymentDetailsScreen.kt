package com.creditcardmanager.app.ui.screens.payments

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.ConfirmDeleteDialog
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDetailsScreen(
    paymentId: String,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val payments by viewModel.payments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val payment = payments.firstOrNull { it.id == paymentId }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var hasNavigatedBack by remember { mutableStateOf(false) }

    fun safeNavigateUp() {
        if (!hasNavigatedBack) {
            hasNavigatedBack = true
            onNavigateUp()
        }
    }

    if (payment == null) {
        LaunchedEffect(Unit) {
            if (!isDeleting) {
                safeNavigateUp()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val card = cards.firstOrNull { it.id == payment.cardId }
    val linkedStatement = statements.firstOrNull { it.id == payment.statementId }
    val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy, hh:mm a", Locale.getDefault())
    val stmtDateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Payment Record",
                onBackClick = { safeNavigateUp() },
                actions = {
                    IconButton(onClick = { onNavigate(Screen.EditPayment.createRoute(payment.id)) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Payment")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose500)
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Hero Surface
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PAYMENT RECORDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormatter.format(payment.amountMinor, currency.symbol, card?.currencyCode ?: "INR"),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (payment.paymentStatus) {
                            com.creditcardmanager.app.domain.model.PaymentStatus.COMPLETED -> Emerald500
                            com.creditcardmanager.app.domain.model.PaymentStatus.PENDING -> Amber500
                            else -> Rose500
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = payment.paymentStatus.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (payment.paymentStatus) {
                            com.creditcardmanager.app.domain.model.PaymentStatus.COMPLETED -> Emerald500
                            com.creditcardmanager.app.domain.model.PaymentStatus.PENDING -> Amber500
                            else -> Rose500
                        }
                    )
                }
            }

            // Payment Details Surface
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Transaction Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Credit Card", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        com.creditcardmanager.app.ui.components.CreditCardIdentityBadge(
                            card = card,
                            compact = true,
                            showNetwork = true
                        )
                    }
                    DetailRow("Payment Method", payment.paymentMethod.displayName)
                    DetailRow("Date & Time", dateFormat.format(Date(payment.paymentDate)))
                    if (payment.paymentReference.isNotBlank()) {
                        DetailRow("Reference / UTR", payment.paymentReference)
                    }
                    if (payment.notes.isNotBlank()) {
                        DetailRow("Notes", payment.notes)
                    }
                }
            }

            // Statement Allocation Card
            var showAllocationDialog by remember { mutableStateOf(false) }
            val cardStatements = remember(statements, payment.cardId) {
                statements.filter { it.cardId == payment.cardId }.sortedByDescending { it.statementDate }
            }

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
                            text = "Statement Allocation",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { showAllocationDialog = true }) {
                            Text(if (linkedStatement != null) "Change" else "Allocate")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (linkedStatement != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(Screen.StatementDetails.createRoute(linkedStatement.id)) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Statement of ${stmtDateFormat.format(Date(linkedStatement.statementDate))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Bill: ${CurrencyFormatter.format(linkedStatement.statementClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Status: ${if (linkedStatement.isSettled) "Settled" else "Pending / Partial"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (linkedStatement.isSettled) Emerald500 else Amber500
                                    )
                                }
                                Button(
                                    onClick = { onNavigate(Screen.StatementDetails.createRoute(linkedStatement.id)) },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("View Statement", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Unallocated / Not Linked",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "This payment acts as a general credit balance on the card and is not assigned to a specific billing cycle statement.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (showAllocationDialog) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showAllocationDialog = false },
                    title = { Text("Allocate Payment to Statement") },
                    text = {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Select a statement cycle to link this payment to, or unallocate it as a general credit.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // Unallocate Option
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (payment.statementId == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    viewModel.allocatePaymentToStatement(payment.id, null)
                                    showAllocationDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "None (Unallocated / General)",
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            // Statement Options
                            cardStatements.forEach { stmt ->
                                val isSelected = payment.statementId == stmt.id
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        viewModel.allocatePaymentToStatement(payment.id, stmt.id)
                                        showAllocationDialog = false
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Stmt: ${stmtDateFormat.format(Date(stmt.statementDate))}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Closing Bill: ${CurrencyFormatter.format(stmt.statementClosingBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showAllocationDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Action Buttons: Edit and Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigate(Screen.EditPayment.createRoute(payment.id)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit")
                }

                Button(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete")
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Delete Payment?",
            message = "Deleting this payment will recalculate and increase the outstanding balance on your credit card.",
            onConfirm = {
                if (isDeleting) return@ConfirmDeleteDialog
                showDeleteDialog = false
                isDeleting = true
                viewModel.deletePayment(
                    paymentId = payment.id,
                    onSuccess = {
                        Toast.makeText(context, "Payment deleted successfully", Toast.LENGTH_SHORT).show()
                        safeNavigateUp()
                    },
                    onError = { error ->
                        isDeleting = false
                        Toast.makeText(
                            context,
                            error.ifBlank { "Failed to delete payment" },
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            },
            onDismiss = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f, fill = false).padding(end = 12.dp)
        )
        Text(
            text = value,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f, fill = false),
            textAlign = TextAlign.End
        )
    }
}
