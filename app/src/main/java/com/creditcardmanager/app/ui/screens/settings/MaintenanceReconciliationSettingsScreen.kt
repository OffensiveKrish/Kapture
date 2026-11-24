package com.creditcardmanager.app.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine
import com.creditcardmanager.app.domain.calculation.MaintenanceReport
import com.creditcardmanager.app.domain.model.MaintenanceOperationType
import com.creditcardmanager.app.domain.model.MaintenancePeriod
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceReconciliationSettingsScreen(
    viewModel: AppViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var selectedPeriod by remember { mutableStateOf(MaintenancePeriod.THREE_MONTHS) }
    var runningOperation by remember { mutableStateOf<MaintenanceOperationType?>(null) }
    var lastReport by remember { mutableStateOf<MaintenanceReport?>(null) }
    var confirmOperation by remember { mutableStateOf<MaintenanceOperationType?>(null) }

    val transactions by viewModel.transactions.collectAsState()
    val cards by viewModel.cards.collectAsState()

    // Calculate approximate affected transaction count for selected period
    val periodCutoff = remember(selectedPeriod) {
        val now = System.currentTimeMillis()
        val days = when (selectedPeriod) {
            MaintenancePeriod.ONE_MONTH -> 30L
            MaintenancePeriod.THREE_MONTHS -> 90L
            MaintenancePeriod.SIX_MONTHS -> 180L
            MaintenancePeriod.ONE_YEAR -> 365L
            MaintenancePeriod.ALL_TIME -> Long.MAX_VALUE
        }
        if (days == Long.MAX_VALUE) 0L else now - (days * 24 * 60 * 60 * 1000L)
    }

    val eligibleTxCount = remember(transactions, periodCutoff) {
        transactions.count { it.transactionDate >= periodCutoff }
    }

    fun executeOperation(type: MaintenanceOperationType) {
        coroutineScope.launch {
            runningOperation = type
            val report = viewModel.runMaintenanceOperation(type, selectedPeriod)
            lastReport = report
            runningOperation = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Maintenance & Reconciliation", fontWeight = FontWeight.SemiBold) },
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
            // Description & Scope Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = ElectricBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Safe Data Maintenance", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Correct and audit derived financial data, categories, and balances without altering historical billing statements or manual edits.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // PROCESSING PERIOD SELECTOR
            item {
                SectionHeader("REPROCESS PERIOD")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MaintenancePeriod.values().toList()) { period ->
                        val isSelected = selectedPeriod == period
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPeriod = period },
                            label = { Text(period.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    text = "Scope: $eligibleTxCount transaction(s) across ${cards.size} card(s) in selected range",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            // STATUS / RESULT BANNER
            item {
                AnimatedVisibility(visible = runningOperation != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ElectricBlue.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp, color = ElectricBlue)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                "Running ${runningOperation?.title ?: "operation"}...",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = lastReport != null && runningOperation == null) {
                    lastReport?.let { report ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (report.success) Emerald500.copy(alpha = 0.12f) else Rose500.copy(alpha = 0.12f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (report.success) Icons.Default.CheckCircle else Icons.Default.Error,
                                        contentDescription = null,
                                        tint = if (report.success) Emerald500 else Rose500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${report.operationName}: ${if (report.success) "Success" else "Needs Attention"}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (report.success) Emerald500 else Rose500
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = report.summary,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (report.details.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = report.details.take(3).joinToString("\n") { "• $it" },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 1: CATEGORIZATION OPERATIONS
            item {
                SectionHeader("TRANSACTION CATEGORIZATION")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        MaintenanceActionRow(
                            icon = Icons.Outlined.AutoFixHigh,
                            iconTint = ElectricBlue,
                            title = "Categorize Uncategorised Only",
                            subtitle = "Assign rules only to transactions currently marked as 'Uncategorised'",
                            onClick = { executeOperation(MaintenanceOperationType.CATEGORIZE_UNCATEGORIZED) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        MaintenanceActionRow(
                            icon = Icons.Outlined.Psychology,
                            iconTint = Emerald500,
                            title = "Smart Recategorization",
                            subtitle = "Update automatic categories while strictly preserving your manual edits",
                            onClick = { executeOperation(MaintenanceOperationType.SMART_RECATEGORIZE) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        MaintenanceActionRow(
                            icon = Icons.Outlined.Replay,
                            iconTint = Amber500,
                            title = "Recategorize Everything",
                            subtitle = "Reset and re-assign categories for all transactions in period",
                            onClick = { confirmOperation = MaintenanceOperationType.RECATEGORIZE_EVERYTHING }
                        )
                    }
                }
            }

            // SECTION 2: BILLING & FINANCIAL ENGINE
            item {
                SectionHeader("CREDIT CARD BILLING & BALANCES")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        MaintenanceActionRow(
                            icon = Icons.Outlined.Sync,
                            iconTint = ElectricBlue,
                            title = "Rebuild Billing Cycles",
                            subtitle = "Recompute Billed vs Unbilled status using each card's distinct billing cycle",
                            onClick = { executeOperation(MaintenanceOperationType.REBUILD_BILLING_CYCLES) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        MaintenanceActionRow(
                            icon = Icons.Outlined.Calculate,
                            iconTint = Emerald500,
                            title = "Recalculate Outstanding Balances",
                            subtitle = "Recompute card balances and credit limits from verified transactions and payments",
                            onClick = { executeOperation(MaintenanceOperationType.RECALCULATE_BALANCES) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        MaintenanceActionRow(
                            icon = Icons.Outlined.FactCheck,
                            iconTint = Amber500,
                            title = "Reconcile Credit Card Statements",
                            subtitle = "Audit stored statement totals against transaction sums to catch discrepancies",
                            onClick = { executeOperation(MaintenanceOperationType.RECONCILE_STATEMENTS) }
                        )
                    }
                }
            }

            // SECTION 3: INTEGRITY & AUDIT
            item {
                SectionHeader("DATA INTEGRITY & EMIs")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        MaintenanceActionRow(
                            icon = Icons.Outlined.CopyAll,
                            iconTint = ElectricBlue,
                            title = "Detect Duplicate Transactions",
                            subtitle = "Scan for probable duplicate charges without automatically deleting them",
                            onClick = { executeOperation(MaintenanceOperationType.DETECT_DUPLICATES) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        MaintenanceActionRow(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            iconTint = Emerald500,
                            title = "Validate EMI Amortization Records",
                            subtitle = "Verify principal, interest, paid, remaining, and outstanding installments",
                            onClick = { executeOperation(MaintenanceOperationType.VALIDATE_EMI_RECORDS) }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Confirmation dialog for Recategorize Everything
    if (confirmOperation == MaintenanceOperationType.RECATEGORIZE_EVERYTHING) {
        AlertDialog(
            onDismissRequest = { confirmOperation = null },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500) },
            title = { Text("Recategorize Everything?") },
            text = {
                Text(
                    "This will re-evaluate all $eligibleTxCount transaction(s) in the selected ${selectedPeriod.displayName} " +
                    "period against current keyword rules. Any custom manual tags on those transactions will be overwritten."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmOperation = null
                        executeOperation(MaintenanceOperationType.RECATEGORIZE_EVERYTHING)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                ) {
                    Text("Proceed", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmOperation = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun MaintenanceActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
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
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Run",
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}
