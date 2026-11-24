package com.creditcardmanager.app.ui.screens.transactions

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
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
import com.creditcardmanager.app.ui.components.CategoryVisuals
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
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
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.ConfirmDeleteDialog
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailsScreen(
    transactionId: String,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val transactions by viewModel.transactions.collectAsState()
    val savedDetected by viewModel.savedDetectedTransactions.collectAsState()
    val pendingDetected by viewModel.pendingDetectedTransactions.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val foundInTransactions = remember(transactions, transactionId) {
        transactions.firstOrNull { it.id == transactionId }
    }
    val foundInDetected = remember(savedDetected, pendingDetected, transactionId) {
        (savedDetected + pendingDetected).firstOrNull { it.id == transactionId }
    }
    val tx = foundInTransactions ?: foundInDetected?.let { dt ->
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

    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var hasNavigatedBack by remember { mutableStateOf(false) }

    fun safeNavigateUp() {
        if (!hasNavigatedBack) {
            hasNavigatedBack = true
            onNavigateUp()
        }
    }

    if (tx == null) {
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

    val card = remember(cards, tx.cardId) { cards.firstOrNull { it.id == tx.cardId } }
    val bankAccount = remember(financialRecords, tx.cardId, tx.description, tx.notes) {
        financialRecords.firstOrNull { it.id == tx.cardId }
            ?: if (card == null) {
                financialRecords.firstOrNull { acc ->
                    val suffix = acc.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                    suffix.isNotBlank() && (tx.description.contains(suffix) || tx.notes.contains(suffix))
                }
            } else null
    }
    val isBankAccount = bankAccount != null || (card == null && (foundInDetected?.accountType == "BANK_ACCOUNT" || tx.transactionType == TransactionType.TRANSFER))

    val category = remember(categories, tx.categoryId) { categories.firstOrNull { it.id == tx.categoryId } }
    val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy, hh:mm a", Locale.US)

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isBankAccount) "Bank Transaction Details" else "Transaction Details",
                onBackClick = { safeNavigateUp() },
                actions = {
                    IconButton(onClick = { onNavigate(Screen.EditTransaction.createRoute(tx.id)) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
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
                    val isCredit = tx.transactionType.isIncomeOrCredit
                    val amountColor = if (isCredit) Emerald500 else Rose500
                    val amountIcon = if (isCredit) Icons.Default.Add else Icons.Default.Remove

                    val typeLabel = if (isBankAccount) {
                        if (isCredit) "BANK CREDIT" else "BANK DEBIT"
                    } else {
                        tx.transactionType.displayName.uppercase()
                    }

                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = amountColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = amountIcon,
                            contentDescription = if (isCredit) "Credit (+)" else "Debit (-)",
                            tint = amountColor,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = CurrencyFormatter.format(tx.amountMinor, currency.symbol, tx.currencyCode),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = amountColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tx.merchantName.ifBlank { tx.description },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (!isBankAccount) {
                        val linkedStmt = statements.firstOrNull { it.id == tx.statementId }
                        val isBilled = tx.isBilled && linkedStmt != null
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isBilled) Emerald500.copy(alpha = 0.15f) else Amber500.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isBilled) "BILLED" else "UNBILLED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isBilled) Emerald500 else Amber500,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isCredit) Emerald500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isCredit) "BANK CREDIT" else "BANK DEBIT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCredit) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Ledger Details Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                val linkedStmt = statements.firstOrNull { it.id == tx.statementId }
                val isBilled = tx.isBilled && linkedStmt != null
                val shortDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Information", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isBankAccount) "Bank Account" else "Card", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (card != null) {
                            com.creditcardmanager.app.ui.components.CreditCardIdentityBadge(
                                card = card,
                                compact = true,
                                showNetwork = true
                            )
                        } else if (bankAccount != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.clickable { onNavigate(Screen.BankAccountDetails.createRoute(bankAccount.id)) }
                            ) {
                                OfficialBankLogo(
                                    bankName = bankAccount.institutionOrIssuer,
                                    modifier = Modifier.size(20.dp),
                                    useContainer = false
                                )
                                Text(
                                    text = listOfNotNull(
                                        bankAccount.accountName.ifBlank { bankAccount.institutionOrIssuer },
                                        bankAccount.accountNumberMasked?.takeIf { it.isNotBlank() }
                                    ).joinToString(" "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Text(
                                text = foundInDetected?.matchedCardName ?: foundInDetected?.bankName ?: "Bank Account",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (!isBankAccount) {
                        DetailItem(
                            "Billing Status",
                            if (isBilled) {
                                "Billed (Statement Cutoff: ${shortDateFormat.format(Date(linkedStmt!!.statementDate))})"
                            } else {
                                "Unbilled (Current Pending Cycle)"
                            }
                        )
                    } else {
                        val isCredit = tx.transactionType.isIncomeOrCredit
                        DetailItem(
                            "Account Type",
                            "Bank Account (${if (isCredit) "Credit" else "Debit"})"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryVisuals.CategoryIconBadge(
                                iconKey = category?.iconKey,
                                categoryName = category?.name ?: "Shopping",
                                categoryId = category?.id ?: tx.categoryId,
                                colorHex = category?.colorHex,
                                size = 24.dp
                            )
                            Text(
                                text = category?.name ?: "Shopping",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    DetailItem("Date & Time", dateFormat.format(Date(tx.transactionDate)))
                    DetailItem("Reconciliation Status", tx.reconciliationStatus.displayName)
                    if (!isBankAccount) {
                        DetailItem("Fee Waiver Eligible", if (!tx.isExcludedFromWaiver) "Yes" else "No (Excluded)")
                    }

                    if (tx.notes.isNotBlank()) {
                        DetailItem("Notes", tx.notes)
                    }
                }
            }

            // Original Alert Context (if available and different from notes)
            val rawSnippet = foundInDetected?.rawText
            if (!rawSnippet.isNullOrBlank() && rawSnippet != tx.notes) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Original Alert Context", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rawSnippet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Receipt Photo Attachment Card
            if (tx.receiptImagePath != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Receipt Photo Attached", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { onNavigate(Screen.ReceiptViewer.createRoute(tx.receiptImagePath)) }) {
                            Text("View Receipt Image")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // EMI Information & Actions (Credit Card Only)
            val isEmiRelated = !isBankAccount && (tx.transactionType == com.creditcardmanager.app.domain.model.TransactionType.EMI_INSTALLMENT || tx.emiId != null || tx.transactionType == com.creditcardmanager.app.domain.model.TransactionType.PURCHASE)
            if (isEmiRelated) {
                if (tx.emiId != null) {
                    val emis by viewModel.emis.collectAsState()
                    val linkedEmi = emis.firstOrNull { it.id == tx.emiId }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.creditcardmanager.app.ui.theme.Indigo500.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Payments,
                                        contentDescription = null,
                                        tint = com.creditcardmanager.app.ui.theme.Indigo500
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Linked EMI Plan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (linkedEmi != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = com.creditcardmanager.app.ui.theme.Indigo500.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = linkedEmi.status.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = com.creditcardmanager.app.ui.theme.Indigo500,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (linkedEmi != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailItem("Plan", linkedEmi.merchantOrTitle)
                                DetailItem("Progress", "${linkedEmi.installmentsPaid} of ${linkedEmi.tenureMonths} paid (${(linkedEmi.progress * 100).toInt()}%)")
                                DetailItem("Monthly Payable", CurrencyFormatter.format(linkedEmi.monthlyInstallmentMinor, currency.symbol, tx.currencyCode))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onNavigate(Screen.EmiDetails.createRoute(tx.emiId)) },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = com.creditcardmanager.app.ui.theme.Indigo500),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("View EMI Plan Details", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else if (tx.transactionType == com.creditcardmanager.app.domain.model.TransactionType.PURCHASE) {
                    Button(
                        onClick = { onNavigate(Screen.AddEditEmi.createRoute(cardId = tx.cardId, transactionId = tx.id)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = com.creditcardmanager.app.ui.theme.Indigo500),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Convert to EMI Installments", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Action Buttons: Edit and Delete for all transactions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onNavigate(Screen.EditTransaction.createRoute(tx.id)) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Edit Transaction")
                }

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Delete")
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = if (isBankAccount) "Delete Bank Transaction?" else "Delete Transaction?",
            message = if (isBankAccount) "Are you sure you want to delete this bank account transaction from your ledger?" else "Are you sure you want to delete this transaction from your ledger?",
            onConfirm = {
                if (isDeleting) return@ConfirmDeleteDialog
                showDeleteDialog = false
                isDeleting = true
                viewModel.deleteTransaction(
                    transactionId = tx.id,
                    onSuccess = {
                        Toast.makeText(context, "Transaction deleted successfully", Toast.LENGTH_SHORT).show()
                        safeNavigateUp()
                    },
                    onError = { error ->
                        isDeleting = false
                        Toast.makeText(
                            context,
                            error.ifBlank { "Failed to delete transaction" },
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
private fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f, fill = false).padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f, fill = false),
            textAlign = TextAlign.End
        )
    }
}
