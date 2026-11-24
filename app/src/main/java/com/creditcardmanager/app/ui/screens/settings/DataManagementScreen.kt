package com.creditcardmanager.app.ui.screens.settings

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataManagementScreen(
    viewModel: AppViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToImport: () -> Unit,
    onNavigateToStatements: () -> Unit,
    onNavigateToMaintenance: () -> Unit,
    onNavigateToBackup: () -> Unit = {},
    onNavigateToRestore: () -> Unit = {},
    onNavigateToCloudSync: () -> Unit = {},
    onResetComplete: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val transactions by viewModel.transactions.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val trashedTransactions by viewModel.trashedTransactions.collectAsState()
    val dismissedDetectedTransactions by viewModel.dismissedDetectedTransactions.collectAsState()
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()

    val dismissedAccounts = remember(detectedAccounts) {
        detectedAccounts.filter { it.status == com.creditcardmanager.app.domain.model.DetectedAccountStatus.DISMISSED }
    }
    val archivedFinancialRecords = remember(financialRecords) {
        financialRecords.filter { it.isArchived }
    }
    val totalTrashCount = remember(trashedTransactions, dismissedAccounts, archivedFinancialRecords, dismissedDetectedTransactions) {
        trashedTransactions.size + dismissedAccounts.size + archivedFinancialRecords.size + dismissedDetectedTransactions.size
    }
    val cloudSyncEnabled by viewModel.cloudSyncEnabled.collectAsState()

    var showDeleteAllTransactionsDialog by remember { mutableStateOf(false) }
    var showDeleteAllDataDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // CSV File picker for Export
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        val writer = stream.bufferedWriter()
                        writer.write("ID,CardId,AmountMinor,Category,Merchant,Description,Date,ReconciliationStatus,IsExcludedFromWaiver\n")
                        transactions.forEach { tx ->
                            writer.write("${tx.id},${tx.cardId},${tx.amountMinor},${tx.categoryId},\"${tx.merchantName.replace("\"", "\"\"")}\",\"${tx.description.replace("\"", "\"\"")}\",${tx.transactionDate},${tx.reconciliationStatus},${tx.isExcludedFromWaiver}\n")
                        }
                        writer.flush()
                    }
                    Toast.makeText(context, "Exported ${transactions.size} transactions successfully", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Management", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Overview metrics card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        MetricItem(title = "Total Cards", value = cards.size.toString())
                        MetricItem(title = "Transactions", value = transactions.size.toString())
                        MetricItem(title = "In Trash", value = totalTrashCount.toString())
                    }
                }
            }

            // IMPORT & EXPORT
            item {
                SectionHeader("IMPORT & EXPORT")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        DataActionRow(
                            icon = Icons.Outlined.UploadFile,
                            iconTint = ElectricBlue,
                            title = "Import Transactions",
                            subtitle = "Import from PDF Statements, CSV, or SMS",
                            onClick = onNavigateToImport
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.PictureAsPdf,
                            iconTint = Amber500,
                            title = "Statement Documents",
                            subtitle = "View and match imported PDF/CSV statements",
                            onClick = onNavigateToStatements
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.FileDownload,
                            iconTint = Emerald500,
                            title = "Export Transactions (CSV)",
                            subtitle = "Download your full transaction history to a CSV spreadsheet",
                            onClick = {
                                exportCsvLauncher.launch("credit_card_transactions_${System.currentTimeMillis()}.csv")
                            }
                        )
                    }
                }
            }

            // RECYCLE BIN & AUDIT
            item {
                SectionHeader("RECYCLE BIN & RECOVERY")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        DataActionRow(
                            icon = Icons.Outlined.DeleteOutline,
                            iconTint = MaterialTheme.colorScheme.onSurface,
                            title = "Trash / Recycle Bin",
                            subtitle = if (trashedTransactions.isEmpty()) "Recycle bin is empty" else "${trashedTransactions.size} deleted transactions can be restored",
                            badgeText = if (trashedTransactions.isNotEmpty()) "${trashedTransactions.size}" else null,
                            onClick = onNavigateToTrash
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.BuildCircle,
                            iconTint = ElectricBlue,
                            title = "Financial Maintenance & Audit",
                            subtitle = "Recalculate balances, smart recategorize, detect duplicates",
                            onClick = onNavigateToMaintenance
                        )
                    }
                }
            }

            // LOCAL BACKUP & CLOUD
            item {
                SectionHeader("BACKUP & RESTORE")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        DataActionRow(
                            icon = Icons.Outlined.Backup,
                            iconTint = Emerald500,
                            title = "Encrypted Local Backup",
                            subtitle = "Export database snapshot to local storage",
                            onClick = onNavigateToBackup
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.Restore,
                            iconTint = ElectricBlue,
                            title = "Restore from Backup",
                            subtitle = "Restore database from encrypted snapshot file",
                            onClick = onNavigateToRestore
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.CloudSync,
                            iconTint = if (cloudSyncEnabled) ElectricBlue else Color.Gray,
                            title = "Secure Cloud Sync",
                            subtitle = if (cloudSyncEnabled) "Active • Offline-first end-to-end sync enabled" else "Disabled • Configure in Profile",
                            badgeText = if (cloudSyncEnabled) "SYNCED" else "OFFLINE",
                            onClick = onNavigateToCloudSync
                        )
                    }
                }
            }

            // DANGER ZONE
            item {
                SectionHeader("DANGER ZONE", color = Rose500)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        DataActionRow(
                            icon = Icons.Outlined.DeleteSweep,
                            iconTint = Rose500,
                            title = "Delete All Transactions",
                            subtitle = "Move all active transactions to trash (reversible)",
                            titleColor = Rose500,
                            onClick = { showDeleteAllTransactionsDialog = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        DataActionRow(
                            icon = Icons.Outlined.Dangerous,
                            iconTint = Rose500,
                            title = "Delete All Data",
                            subtitle = "Erase cards, transactions, and reset preferences",
                            titleColor = Rose500,
                            onClick = { showDeleteAllDataDialog = true }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Confirmation Bottom Sheet: Delete All Transactions
    if (showDeleteAllTransactionsDialog) {
        KaptureConfirmationSheet(
            title = "Delete All Transactions?",
            message = "This will move all ${transactions.size} transactions to the Trash. Your credit cards, billing cycles, and settings will NOT be removed. Transactions can be restored from the Trash.",
            confirmText = "Delete All",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Warning,
            onConfirm = {
                viewModel.deleteAllTransactions()
                showDeleteAllTransactionsDialog = false
                Toast.makeText(context, "All transactions moved to Trash", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showDeleteAllTransactionsDialog = false }
        )
    }

    // Confirmation Bottom Sheet: Delete All Data
    if (showDeleteAllDataDialog) {
        KaptureConfirmationSheet(
            title = "Permanently Erase Everything?",
            message = "WARNING: This will permanently delete all credit cards, historical statements, transactions, EMI schedules, and reset all custom preferences. This action CANNOT be undone.",
            confirmText = "Erase Everything",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Dangerous,
            onConfirm = {
                viewModel.deleteAllData {
                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.Main) {
                        showDeleteAllDataDialog = false
                        Toast.makeText(context, "All application data erased", Toast.LENGTH_LONG).show()
                        onResetComplete()
                    }
                }
            },
            onDismiss = { showDeleteAllDataDialog = false }
        )
    }
}

@Composable
private fun MetricItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ElectricBlue)
        Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SectionHeader(title: String, color: Color = MaterialTheme.colorScheme.primary) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = color,
        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun DataActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = titleColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElectricBlue.copy(alpha = 0.12f),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
