package com.creditcardmanager.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

private enum class TrashFilterTab(val label: String) {
    ALL("All"),
    TRANSACTIONS("Transactions"),
    ACCOUNTS("Accounts"),
    ALERTS("Alerts")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    viewModel: AppViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val currency by viewModel.currencyConfig.collectAsState()
    val trashedTransactions by viewModel.trashedTransactions.collectAsState()
    val dismissedDetectedTransactions by viewModel.dismissedDetectedTransactions.collectAsState()
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()

    val dismissedAccounts = remember(detectedAccounts) {
        detectedAccounts.filter { it.status == DetectedAccountStatus.DISMISSED }
    }
    val archivedRecords = remember(financialRecords) {
        financialRecords.filter { it.isArchived }
    }

    val totalCount = trashedTransactions.size + dismissedAccounts.size + archivedRecords.size + dismissedDetectedTransactions.size

    var selectedTab by remember { mutableStateOf(TrashFilterTab.ALL) }
    var showEmptyTrashDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trash / Recycle Bin", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (totalCount > 0) {
                        TextButton(
                            onClick = {
                                viewModel.restoreAllTrash {
                                    Toast.makeText(context, "All items restored", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Restore All",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(onClick = { showEmptyTrashDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Empty Trash",
                                tint = Rose500
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (totalCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Recycle bin is empty",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Deleted transactions, accounts, and alerts will appear here for recovery",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Info and Filter Tabs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "$totalCount item(s) in recycle bin. Items can be safely restored or permanently removed.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )

                        // Filter Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTab == TrashFilterTab.ALL,
                                    onClick = { selectedTab = TrashFilterTab.ALL },
                                    label = { Text("All ($totalCount)") }
                                )
                            }
                            if (trashedTransactions.isNotEmpty()) {
                                item {
                                    FilterChip(
                                        selected = selectedTab == TrashFilterTab.TRANSACTIONS,
                                        onClick = { selectedTab = TrashFilterTab.TRANSACTIONS },
                                        label = { Text("Transactions (${trashedTransactions.size})") }
                                    )
                                }
                            }
                            val accountsTotal = dismissedAccounts.size + archivedRecords.size
                            if (accountsTotal > 0) {
                                item {
                                    FilterChip(
                                        selected = selectedTab == TrashFilterTab.ACCOUNTS,
                                        onClick = { selectedTab = TrashFilterTab.ACCOUNTS },
                                        label = { Text("Accounts ($accountsTotal)") }
                                    )
                                }
                            }
                            if (dismissedDetectedTransactions.isNotEmpty()) {
                                item {
                                    FilterChip(
                                        selected = selectedTab == TrashFilterTab.ALERTS,
                                        onClick = { selectedTab = TrashFilterTab.ALERTS },
                                        label = { Text("Alerts (${dismissedDetectedTransactions.size})") }
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. Trashed Transactions
                if (selectedTab == TrashFilterTab.ALL || selectedTab == TrashFilterTab.TRANSACTIONS) {
                    items(trashedTransactions, key = { "tx_${it.transaction.id}" }) { item ->
                        val tx = item.transaction
                        TrashedCard(
                            tag = "TRANSACTION",
                            tagColor = ElectricBlue,
                            title = tx.merchantName.ifBlank { tx.description },
                            subtitle = "Date: ${formatDate(tx.transactionDate)}",
                            amount = CurrencyFormatter.format(tx.amountMinor, currency.symbol, currency.code),
                            onRestore = {
                                viewModel.restoreTransactionFromTrash(tx.id)
                                Toast.makeText(context, "Restored '${tx.merchantName.ifBlank { tx.description }}'", Toast.LENGTH_SHORT).show()
                            },
                            onPermanentDelete = {
                                viewModel.permanentlyDeleteFromTrash(tx.id)
                                Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                // 2. Dismissed Accounts
                if (selectedTab == TrashFilterTab.ALL || selectedTab == TrashFilterTab.ACCOUNTS) {
                    items(dismissedAccounts, key = { "acc_${it.id}" }) { acc ->
                        val amountText = acc.currentBalanceMinor?.let { CurrencyFormatter.format(it, currency.symbol, currency.code) }
                            ?: acc.creditLimitMinor?.let { "Limit: ${CurrencyFormatter.format(it, currency.symbol, currency.code)}" }
                        TrashedCard(
                            tag = acc.accountType.displayName.uppercase(),
                            tagColor = MaterialTheme.colorScheme.primary,
                            title = acc.suggestedNickname.ifBlank { acc.bankName },
                            subtitle = if (acc.accountOrCardSuffix.isNotBlank()) "Ending in •••• ${acc.accountOrCardSuffix}" else acc.bankName,
                            amount = amountText,
                            onRestore = {
                                viewModel.restoreDetectedAccount(acc.id)
                                Toast.makeText(context, "Restored '${acc.suggestedNickname}'", Toast.LENGTH_SHORT).show()
                            },
                            onPermanentDelete = {
                                viewModel.permanentlyDeleteDetectedAccount(acc.id)
                                Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // Archived Financial Records
                    items(archivedRecords, key = { "fin_${it.id}" }) { rec ->
                        TrashedCard(
                            tag = rec.category.name.replace("_", " "),
                            tagColor = Color(0xFF10B981),
                            title = rec.accountName,
                            subtitle = if (!rec.accountNumberMasked.isNullOrBlank()) "Account: ${rec.accountNumberMasked}" else rec.institutionOrIssuer,
                            amount = CurrencyFormatter.format(rec.currentBalanceMinor, currency.symbol, currency.code),
                            onRestore = {
                                viewModel.setFinancialRecordArchived(rec.id, false)
                                Toast.makeText(context, "Restored '${rec.accountName}'", Toast.LENGTH_SHORT).show()
                            },
                            onPermanentDelete = {
                                viewModel.deleteFinancialRecord(rec.id)
                                Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                // 3. Dismissed Detected Alerts
                if (selectedTab == TrashFilterTab.ALL || selectedTab == TrashFilterTab.ALERTS) {
                    items(dismissedDetectedTransactions, key = { "alert_${it.id}" }) { dt ->
                        TrashedCard(
                            tag = "DETECTED ALERT",
                            tagColor = Color(0xFFF59E0B),
                            title = dt.merchantName.ifBlank { "Transaction Alert" },
                            subtitle = "Date: ${formatDate(dt.transactionDate)}${dt.cardSuffix?.let { " • Ending $it" } ?: ""}",
                            amount = CurrencyFormatter.format(dt.amountMinor, currency.symbol, currency.code),
                            onRestore = {
                                viewModel.restoreDismissedTransaction(dt.id)
                                Toast.makeText(context, "Restored alert to inbox", Toast.LENGTH_SHORT).show()
                            },
                            onPermanentDelete = {
                                viewModel.permanentlyDeleteDismissedTransaction(dt.id)
                                Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showEmptyTrashDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashDialog = false },
            icon = { Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Rose500) },
            title = { Text("Empty Trash?") },
            text = {
                Text("This will permanently delete all $totalCount items currently in the recycle bin. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.emptyAllTrash {
                            showEmptyTrashDialog = false
                            Toast.makeText(context, "Recycle bin emptied", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) {
                    Text("Empty Trash", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TrashedCard(
    tag: String,
    tagColor: Color,
    title: String,
    subtitle: String,
    amount: String?,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = tagColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = tag,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tagColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!amount.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = amount,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                // Restore button
                IconButton(
                    onClick = onRestore,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = "Restore",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Delete permanently button
                IconButton(
                    onClick = onPermanentDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete Permanently",
                        tint = Rose500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
