package com.creditcardmanager.app.ui.screens.reconciliation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReconciliationDetailsScreen(
    reconciliationId: String,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val reconciliations by viewModel.reconciliations.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val rec = reconciliations.firstOrNull { it.id == reconciliationId }
    if (rec == null) {
        onNavigateUp()
        return
    }

    val card = cards.firstOrNull { it.id == rec.cardId }
    val cycleTxs = transactions.filter { it.cardId == rec.cardId }

    // Track verified checks locally
    val verifiedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            cycleTxs.forEach { put(it.id, it.reconciliationStatus == ReconciliationStatus.VERIFIED) }
        }
    }

    // Ledger balance of verified transactions
    val verifiedSum = cycleTxs.filter { verifiedMap[it.id] == true }.sumOf { it.balanceEffectMinor }
    val difference = rec.issuerReportedBalanceMinor - verifiedSum

    Scaffold(
        topBar = {
            AppTopBar(title = "Audit & Reconcile", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Discrepancy Header
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Bank Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(rec.issuerReportedBalanceMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Verified Ledger Sum", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(verifiedSum, currency.symbol, card?.currencyCode ?: "INR"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Unreconciled Difference:", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = CurrencyFormatter.format(difference, currency.symbol, card?.currencyCode ?: "INR"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (difference == 0L) Emerald500 else Rose500
                        )
                    }
                }
            }

            Text(
                text = "Check Transactions from Bank Statement (${cycleTxs.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cycleTxs) { tx ->
                    val isChecked = verifiedMap[tx.id] == true
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    verifiedMap[tx.id] = checked
                                    viewModel.saveTransaction(
                                        tx.copy(reconciliationStatus = if (checked) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED)
                                    ) {}
                                }
                            )
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = tx.merchantName.ifBlank { tx.description },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tx.transactionType.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val isCredit = tx.transactionType.isIncomeOrCredit
                            val amountColor = if (isCredit) Emerald500 else Rose500
                            val amountIcon = if (isCredit) Icons.Default.Add else Icons.Default.Remove

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = amountIcon,
                                    contentDescription = if (isCredit) "Credit (+)" else "Debit (-)",
                                    tint = amountColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    CurrencyFormatter.format(tx.amountMinor, currency.symbol, tx.currencyCode),
                                    fontWeight = FontWeight.Bold,
                                    color = amountColor
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Complete Action
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val updatedRec = rec.copy(
                            ledgerCalculatedBalanceMinor = verifiedSum,
                            differenceMinor = difference,
                            verifiedCount = verifiedMap.values.count { it },
                            isCompleted = difference == 0L,
                            completedAt = System.currentTimeMillis()
                        )
                        viewModel.saveReconciliation(updatedRec) {
                            onNavigateUp()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (difference == 0L) Emerald500 else MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (difference == 0L) "Complete Reconciliation (Balanced)" else "Save Reconciliation Progress",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
