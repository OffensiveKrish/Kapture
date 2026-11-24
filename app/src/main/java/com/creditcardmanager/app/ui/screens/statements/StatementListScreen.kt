package com.creditcardmanager.app.ui.screens.statements

import com.creditcardmanager.app.ui.components.AppDateField
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.SearchableCardSelectBottomSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch


import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class StatementFilterTab(val label: String) {
    ALL("All"),
    OUTSTANDING("Billed Outstanding"),
    OVERDUE("Overdue Statements")
}

data class StatementDisplayItem(
    val statement: Statement,
    val paymentSummary: com.creditcardmanager.app.domain.calculation.StatementPaymentSummary,
    val linkedTransactionCount: Int,
    val isOverdue: Boolean,
    val overdueDays: Int,
    val daysUntilDue: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementListScreen(
    filterCardId: String?,
    initialFilter: String? = null,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val statements by viewModel.statements.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val emis by viewModel.emis.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showGenerateDialog by remember { mutableStateOf(false) }
    var statementToDelete by remember { mutableStateOf<Statement?>(null) }
    var activeCardFilter by remember { mutableStateOf(filterCardId) }
    var cardDropdownExpanded by remember { mutableStateOf(false) }

    var activeTab by remember(initialFilter) {
        mutableStateOf(
            when (initialFilter?.uppercase()) {
                "OVERDUE" -> StatementFilterTab.OVERDUE
                "OUTSTANDING", "BILLED", "PENDING" -> StatementFilterTab.OUTSTANDING
                else -> StatementFilterTab.ALL
            }
        )
    }

    val now = System.currentTimeMillis()

    val activeCardIds = remember(cards) { cards.map { it.id }.toSet() }
    val baseStatements = remember(statements, activeCardFilter, activeCardIds) {
        val activeStatements = statements.filter { activeCardIds.contains(it.cardId) }
        if (activeCardFilter != null) {
            activeStatements.filter { it.cardId == activeCardFilter }
        } else {
            activeStatements
        }
    }

    val displayItems = remember(baseStatements, statements, payments, transactions, emis, now, activeCardIds) {
        val activeStatements = statements.filter { activeCardIds.contains(it.cardId) }
        val summariesByCard = activeStatements.groupBy { it.cardId }.mapValues { (cardId, cardStmts) ->
            BillingCycleStatementEngine.reconcileCardPayments(
                cardId = cardId,
                statements = cardStmts,
                payments = payments,
                transactions = transactions,
                emis = emis,
                currentTime = now
            ).statementSummaries
        }

        baseStatements.map { stmt ->
            val summary = summariesByCard[stmt.cardId]?.get(stmt.id)
                ?: BillingCycleStatementEngine.calculateStatementPaymentSummary(
                    statement = stmt,
                    payments = payments,
                    transactions = transactions,
                    emis = emis,
                    allStatements = statements.filter { it.cardId == stmt.cardId },
                    currentTime = now
                )
            val linkedCount = transactions.count { it.statementId == stmt.id }
            val isOverdue = summary.remainingDueMinor > 0L && BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, now)
            val overdueDays = if (isOverdue) {
                BillingCycleEngine.calendarDaysBetween(stmt.paymentDueDate, now).toInt().coerceAtLeast(1)
            } else 0
            val daysUntilDue = if (!isOverdue && summary.remainingDueMinor > 0L) {
                BillingCycleEngine.calendarDaysBetween(now, stmt.paymentDueDate).toInt().coerceAtLeast(0)
            } else 0
            StatementDisplayItem(
                statement = stmt,
                paymentSummary = summary,
                linkedTransactionCount = linkedCount,
                isOverdue = isOverdue,
                overdueDays = overdueDays,
                daysUntilDue = daysUntilDue
            )
        }
    }

    // 1. Overdue Statements: Only overdue bills, prioritized by longest overdue first (paymentDueDate ascending)
    val overdueItems = remember(displayItems) {
        displayItems.filter { it.isOverdue }.sortedBy { it.statement.paymentDueDate }
    }

    // 2. Billed Outstanding: Pending bills at the top sorted by nearest due date first (paymentDueDate ascending)
    val pendingItems = remember(displayItems) {
        displayItems.filter { it.paymentSummary.remainingDueMinor > 0L }.sortedBy { it.statement.paymentDueDate }
    }

    // Others billed (settled bills shown below pending bills)
    val settledItems = remember(displayItems) {
        displayItems.filter { it.paymentSummary.remainingDueMinor == 0L }.sortedByDescending { it.statement.statementDate }
    }

    // 3. All Historical: Sorted by statement date descending
    val allHistoricalItems = remember(displayItems) {
        displayItems.sortedByDescending { it.statement.statementDate }
    }

    val selectedCard = remember(cards, activeCardFilter) {
        if (activeCardFilter != null) {
            cards.firstOrNull { it.id == activeCardFilter }
        } else {
            null
        }
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Billing Statements", onBackClick = onNavigateUp)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Record Statement")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card Filter Selector (if multiple cards)
            if (cards.size > 1) {
                item(key = "card_filter_selector") {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { cardDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selectedCard != null) {
                                    OfficialBankLogo(
                                        bankName = selectedCard.bankName,
                                        cardName = selectedCard.nickname,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CreditCard,
                                        contentDescription = null,
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Filtering Statements For",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = selectedCard?.let { "${it.nickname.ifBlank { it.bankName }} (${it.displayIdentifier})" } ?: "All Cards",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        }


                    }
                }
            }

            // Filter Tabs Row
            item(key = "statement_filter_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val totalCount = displayItems.size
                    val pendingCount = pendingItems.size
                    val overdueCount = overdueItems.size

                    FilterChip(
                        selected = activeTab == StatementFilterTab.ALL,
                        onClick = { activeTab = StatementFilterTab.ALL },
                        label = { Text("All ($totalCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )

                    FilterChip(
                        selected = activeTab == StatementFilterTab.OUTSTANDING,
                        onClick = { activeTab = StatementFilterTab.OUTSTANDING },
                        label = {
                            Text(
                                text = "Billed Outstanding ($pendingCount)",
                                fontWeight = if (activeTab == StatementFilterTab.OUTSTANDING) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PendingActions,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (activeTab == StatementFilterTab.OUTSTANDING) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.15f),
                            selectedLabelColor = ElectricBlue
                        ),
                        border = if (activeTab == StatementFilterTab.OUTSTANDING) {
                            BorderStroke(1.dp, ElectricBlue)
                        } else null
                    )

                    FilterChip(
                        selected = activeTab == StatementFilterTab.OVERDUE,
                        onClick = { activeTab = StatementFilterTab.OVERDUE },
                        label = {
                            Text(
                                text = "Overdue Statements ($overdueCount)",
                                fontWeight = if (activeTab == StatementFilterTab.OVERDUE) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (activeTab == StatementFilterTab.OVERDUE || overdueCount > 0) Rose500 else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Rose500.copy(alpha = 0.15f),
                            selectedLabelColor = Rose500
                        ),
                        border = if (activeTab == StatementFilterTab.OVERDUE) {
                            BorderStroke(1.dp, Rose500)
                        } else null
                    )
                }
            }

            // Section 1: Active Billing Cycle (Unbilled Transactions & Upcoming EMIs)
            // Only displayed in ALL tab when a specific card is selected
            if (selectedCard != null && activeTab == StatementFilterTab.ALL) {
                item(key = "active_unbilled_cycle_card") {
                    ActiveBillingCycleCard(
                        card = selectedCard,
                        transactions = transactions,
                        statements = statements,
                        emis = emis,
                        currencySymbol = currency.symbol,
                        dateFormat = dateFormat,
                        onGenerateStatement = {
                            showGenerateDialog = true
                        }
                    )
                }
            }

            // Section 2: Statements Listing according to selected Filter Tab
            when (activeTab) {
                StatementFilterTab.OVERDUE -> {
                    // Overdue Statements: Only overdue bills, longest overdue first
                    if (overdueItems.isEmpty()) {
                        item(key = "empty_overdue_view") {
                            EmptyStateView(
                                icon = Icons.Default.CheckCircle,
                                title = "No Overdue Statements",
                                description = "All your credit card statement bills are settled or comfortably within their payment due dates!",
                                actionButtonText = "View All Statements",
                                onActionClick = { activeTab = StatementFilterTab.ALL }
                            )
                        }
                    } else {
                        item(key = "overdue_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Rose500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Overdue Statements (${overdueItems.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Rose500
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Rose500.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Longest Overdue First",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Rose500,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        items(overdueItems, key = { "overdue_${it.statement.id}" }) { item ->
                            val card = cards.firstOrNull { it.id == item.statement.cardId }
                            StatementItemCard(
                                statement = item.statement,
                                card = card,
                                paymentSummary = item.paymentSummary,
                                linkedTransactionCount = item.linkedTransactionCount,
                                isOverdue = true,
                                overdueDays = item.overdueDays,
                                daysUntilDue = item.daysUntilDue,
                                currencySymbol = currency.symbol,
                                dateFormat = dateFormat,
                                onClick = { onNavigate(Screen.StatementDetails.createRoute(item.statement.id)) },
                                onPayClick = { onNavigate(Screen.AddPayment.createRoute(item.statement.cardId, item.statement.id)) },
                                onDeleteClick = { statementToDelete = item.statement }
                            )
                        }
                    }
                }

                StatementFilterTab.OUTSTANDING -> {
                    // Billed Outstanding: Pending bills at top sorted by nearest due date, followed by settled bills
                    if (pendingItems.isEmpty() && settledItems.isEmpty()) {
                        item(key = "empty_outstanding_view") {
                            EmptyStateView(
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                title = "No Billed Statements",
                                description = "No statements have been recorded yet.",
                                actionButtonText = "Record Statement",
                                onActionClick = { showAddDialog = true }
                            )
                        }
                    } else {
                        if (pendingItems.isNotEmpty()) {
                            item(key = "pending_statements_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pending Bills (${pendingItems.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricBlue
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = ElectricBlue.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "Nearest Due Date First",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ElectricBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            items(pendingItems, key = { "pending_${it.statement.id}" }) { item ->
                                val card = cards.firstOrNull { it.id == item.statement.cardId }
                                StatementItemCard(
                                    statement = item.statement,
                                    card = card,
                                    paymentSummary = item.paymentSummary,
                                    linkedTransactionCount = item.linkedTransactionCount,
                                    isOverdue = item.isOverdue,
                                    overdueDays = item.overdueDays,
                                    daysUntilDue = item.daysUntilDue,
                                    currencySymbol = currency.symbol,
                                    dateFormat = dateFormat,
                                    onClick = { onNavigate(Screen.StatementDetails.createRoute(item.statement.id)) },
                                    onPayClick = { onNavigate(Screen.AddPayment.createRoute(item.statement.cardId, item.statement.id)) },
                                    onDeleteClick = { statementToDelete = item.statement }
                                )
                            }
                        }

                        if (settledItems.isNotEmpty()) {
                            item(key = "settled_statements_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Settled Statements (${settledItems.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Emerald500.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "Fully Paid",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald500,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            items(settledItems, key = { "settled_${it.statement.id}" }) { item ->
                                val card = cards.firstOrNull { it.id == item.statement.cardId }
                                StatementItemCard(
                                    statement = item.statement,
                                    card = card,
                                    paymentSummary = item.paymentSummary,
                                    linkedTransactionCount = item.linkedTransactionCount,
                                    isOverdue = item.isOverdue,
                                    overdueDays = item.overdueDays,
                                    daysUntilDue = item.daysUntilDue,
                                    currencySymbol = currency.symbol,
                                    dateFormat = dateFormat,
                                    onClick = { onNavigate(Screen.StatementDetails.createRoute(item.statement.id)) },
                                    onPayClick = { onNavigate(Screen.AddPayment.createRoute(item.statement.cardId, item.statement.id)) },
                                    onDeleteClick = { statementToDelete = item.statement }
                                )
                            }
                        }
                    }
                }

                StatementFilterTab.ALL -> {
                    // All Historical Statements
                    item(key = "all_statements_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Historical Statements (${allHistoricalItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (allHistoricalItems.isEmpty()) {
                        item(key = "empty_statements_view") {
                            EmptyStateView(
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                title = "No Statements Recorded",
                                description = "When a billing cycle closes, generate or record a statement to classify transactions into official statements and track reconciliation.",
                                actionButtonText = "Record Statement",
                                onActionClick = { showAddDialog = true }
                            )
                        }
                    } else {
                        items(allHistoricalItems, key = { "all_${it.statement.id}" }) { item ->
                            val card = cards.firstOrNull { it.id == item.statement.cardId }
                            StatementItemCard(
                                statement = item.statement,
                                card = card,
                                paymentSummary = item.paymentSummary,
                                linkedTransactionCount = item.linkedTransactionCount,
                                isOverdue = item.isOverdue,
                                overdueDays = item.overdueDays,
                                daysUntilDue = item.daysUntilDue,
                                currencySymbol = currency.symbol,
                                dateFormat = dateFormat,
                                onClick = { onNavigate(Screen.StatementDetails.createRoute(item.statement.id)) },
                                onPayClick = { onNavigate(Screen.AddPayment.createRoute(item.statement.cardId, item.statement.id)) },
                                onDeleteClick = { statementToDelete = item.statement }
                            )
                        }
                    }
                }
            }
        }
    }

    if (cardDropdownExpanded) {
        SearchableCardSelectBottomSheet(
            cards = cards,
            selectedCardId = activeCardFilter,
            showAllCardsOption = true,
            onSelectAll = {
                activeCardFilter = null
                cardDropdownExpanded = false
            },
            onCardSelected = { c ->
                activeCardFilter = c.id
                cardDropdownExpanded = false
            },
            onDismissRequest = { cardDropdownExpanded = false }
        )
    }

    if (cardDropdownExpanded) {
        SearchableCardSelectBottomSheet(
            cards = cards,
            selectedCardId = activeCardFilter,
            showAllCardsOption = true,
            onSelectAll = {
                activeCardFilter = null
                cardDropdownExpanded = false
            },
            onCardSelected = { c ->
                activeCardFilter = c.id
                cardDropdownExpanded = false
            },
            onDismissRequest = { cardDropdownExpanded = false }
        )
    }

    if (showAddDialog) {
        AddStatementDialog(
            cards = cards,
            existingStatements = statements,
            preselectedCardId = activeCardFilter,
            currencySymbol = currency.symbol,
            onDismiss = { showAddDialog = false },
            onConfirm = { newStmt ->
                viewModel.saveStatement(newStmt) {
                    showAddDialog = false
                    Toast.makeText(
                        context,
                        "Statement saved! Eligible unbilled items transferred.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (showGenerateDialog && selectedCard != null) {
        val currentCutoff = remember(selectedCard) {
            BillingCycleEngine.calculateCurrentStatementDate(selectedCard, isEndOfDay = true)
        }
        val latestStmt = statements.filter { it.cardId == selectedCard.id }.maxByOrNull { it.statementDate }
        val unbilledTxs = remember(selectedCard, transactions, latestStmt) {
            BillingCycleStatementEngine.getEligibleUnbilledTransactions(
                card = selectedCard,
                transactions = transactions,
                latestStatementDate = latestStmt?.statementDate
            )
        }
        val activeEmis = remember(selectedCard, emis) {
            emis.filter { it.cardId == selectedCard.id && it.status == EmiStatus.ACTIVE }
        }

        GenerateStatementConfirmDialog(
            card = selectedCard,
            currentCutoff = currentCutoff,
            unbilledTransactions = unbilledTxs,
            activeEmis = activeEmis,
            existingStatements = statements,
            currencySymbol = currency.symbol,
            dateFormat = dateFormat,
            onDismiss = { showGenerateDialog = false },
            onConfirm = { stmtDate, dueDate ->
                showGenerateDialog = false
                viewModel.generateStatementForCard(
                    cardId = selectedCard.id,
                    statementDate = stmtDate,
                    overrideDueDate = dueDate
                ) { genResult ->
                    Toast.makeText(
                        context,
                        "Statement generated for ${dateFormat.format(Date(genResult.statement.statementDate))}! ${genResult.transferredTransactions.size} transactions and ${genResult.newBilledInstallmentTransactions.size} EMIs billed.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    if (statementToDelete != null) {
        val stmt = statementToDelete!!
        AlertDialog(
            onDismissRequest = { statementToDelete = null },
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
                        val stmtId = stmt.id
                        statementToDelete = null
                        viewModel.deleteStatement(stmtId) { success ->
                            if (success) {
                                Toast.makeText(context, "Statement deleted. Transactions restored to unbilled.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to delete statement", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) {
                    Text("Delete Statement", color = androidx.compose.ui.graphics.Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { statementToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Top card showcasing the current active cycle and unbilled liabilities for a card.
 */
@Composable
private fun ActiveBillingCycleCard(
    card: CreditCard,
    transactions: List<com.creditcardmanager.app.domain.model.Transaction>,
    statements: List<Statement>,
    emis: List<com.creditcardmanager.app.domain.model.CreditCardEmi>,
    currencySymbol: String,
    dateFormat: SimpleDateFormat,
    onGenerateStatement: () -> Unit
) {
    val cardStatements = remember(card, statements) {
        statements.filter { it.cardId == card.id }
    }
    val latestStmt = remember(cardStatements) {
        cardStatements.maxByOrNull { it.statementDate }
    }
    val unbilledTransactions = remember(card, transactions, latestStmt) {
        BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = card,
            transactions = transactions,
            latestStatementDate = latestStmt?.statementDate
        )
    }
    val activeEmis = remember(card, emis) {
        emis.filter { it.cardId == card.id && it.status == EmiStatus.ACTIVE }
    }
    val unbilledTxsMinor = remember(unbilledTransactions) {
        unbilledTransactions.sumOf { it.balanceEffectMinor }
    }
    val upcomingEmiMinor = remember(activeEmis) {
        activeEmis.sumOf { it.monthlyInstallmentMinor }
    }
    val totalUnbilledMinor = unbilledTxsMinor + upcomingEmiMinor

    val currentCutoff = remember(card) {
        BillingCycleEngine.calculateCurrentStatementDate(card, isEndOfDay = true)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Amber500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PendingActions,
                            contentDescription = null,
                            tint = Amber500,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Current Billing Cycle",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cutoff: ${dateFormat.format(Date(currentCutoff))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Amber500.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "UNBILLED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Amber500,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Total Unbilled Display
            Text(
                text = "Unbilled Spending",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CurrencyFormatter.format(totalUnbilledMinor, currencySymbol, card.currencyCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-breakdown (Transactions + Upcoming EMIs)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unbilled Swipes (${unbilledTransactions.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(unbilledTxsMinor, currencySymbol, card.currencyCode),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Upcoming EMIs (${activeEmis.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(upcomingEmiMinor, currencySymbol, card.currencyCode),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Indigo500
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Transactions posted after cutoff (${dateFormat.format(Date(currentCutoff))}) remain unbilled until statement generation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            val isCutoffElapsed = remember(currentCutoff) {
                BillingCycleStatementEngine.isCutoffElapsed(currentCutoff)
            }

            if (isCutoffElapsed) {
                // Generate Statement CTA
                Button(
                    onClick = onGenerateStatement,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Statement for Cutoff",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Active Billing Cycle",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cycle completes at 23:59:59 on ${dateFormat.format(Date(currentCutoff))}. Statement will generate automatically at midnight cutoff.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Statement row item in the historical statement list.
 */
@Composable
private fun StatementItemCard(
    statement: Statement,
    card: CreditCard?,
    paymentSummary: com.creditcardmanager.app.domain.calculation.StatementPaymentSummary,
    linkedTransactionCount: Int,
    isOverdue: Boolean = false,
    overdueDays: Int = 0,
    daysUntilDue: Int = 0,
    currencySymbol: String,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
    onPayClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null
) {
    val isBankConfirmed = statement.notes.contains("Bank-Confirmed", ignoreCase = true)

    val (statusBg, statusFg, statusLabel) = when {
        statement.isReopened -> Triple(Amber500.copy(alpha = 0.18f), Amber500, "REOPENED")
        paymentSummary.status == StatementPaymentStatus.PAID -> Triple(Emerald500.copy(alpha = 0.15f), Emerald500, "PAID")
        isOverdue -> Triple(Rose500.copy(alpha = 0.18f), Rose500, "OVERDUE ($overdueDays d)")
        paymentSummary.status == StatementPaymentStatus.PARTIALLY_PAID -> Triple(Amber500.copy(alpha = 0.15f), Amber500, "PARTIALLY PAID")
        else -> Triple(Rose500.copy(alpha = 0.15f), Rose500, "UNPAID")
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (isOverdue) BorderStroke(1.dp, Rose500.copy(alpha = 0.5f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Card name & badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (card != null) {
                        OfficialBankLogo(
                            bankName = card.bankName,
                            cardName = card.nickname,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card?.fullName ?: "Credit Card",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Statement Date: ${dateFormat.format(Date(statement.statementDate))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Source badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isBankConfirmed) ElectricBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isBankConfirmed) "BANK CONFIRMED" else "ESTIMATED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isBankConfirmed) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Payment status badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = statusBg
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (onDeleteClick != null) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete Statement",
                                tint = Rose500,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Financial Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Balance",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(statement.statementClosingBalanceMinor, currencySymbol, card?.currencyCode ?: "INR"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Remaining Due",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(paymentSummary.remainingDueMinor, currencySymbol, card?.currencyCode ?: "INR"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (paymentSummary.remainingDueMinor == 0L) Emerald500 else Rose500
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary Details (Paid so far, Min Due, Due Date, Linked Txs)
            val dueText = when {
                paymentSummary.remainingDueMinor == 0L -> "Due: ${dateFormat.format(Date(statement.paymentDueDate))}"
                isOverdue -> "Past Due: ${dateFormat.format(Date(statement.paymentDueDate))}"
                daysUntilDue == 0 -> "Due: Today!"
                daysUntilDue <= 7 -> "Due: ${dateFormat.format(Date(statement.paymentDueDate))} (${daysUntilDue}d)"
                else -> "Due: ${dateFormat.format(Date(statement.paymentDueDate))}"
            }
            val dueColor = when {
                paymentSummary.remainingDueMinor == 0L -> MaterialTheme.colorScheme.onSurfaceVariant
                isOverdue -> Rose500
                daysUntilDue <= 3 -> Rose500
                daysUntilDue <= 7 -> Amber500
                else -> ElectricBlue
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paid: ${CurrencyFormatter.format(paymentSummary.totalPaidMinor, currencySymbol, card?.currencyCode ?: "INR")} • Min: ${CurrencyFormatter.format(statement.minimumAmountDueMinor, currencySymbol, card?.currencyCode ?: "INR")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.1f).padding(end = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = dueText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isOverdue || daysUntilDue <= 7) FontWeight.Bold else FontWeight.SemiBold,
                    color = dueColor,
                    modifier = Modifier.weight(0.9f, fill = false),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$linkedTransactionCount Billed Transactions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (paymentSummary.remainingDueMinor > 0L) {
                    OutlinedButton(
                        onClick = onPayClick,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pay Bill", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Settled", style = MaterialTheme.typography.labelSmall, color = Emerald500, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStatementDialog(
    cards: List<CreditCard>,
    existingStatements: List<Statement>,
    preselectedCardId: String?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (Statement) -> Unit
) {
    var selectedCardId by remember {
        mutableStateOf(preselectedCardId ?: cards.firstOrNull()?.id ?: "")
    }
    val selectedCard = remember(selectedCardId, cards) {
        cards.firstOrNull { it.id == selectedCardId }
    }

    var statementTimestamp by remember(selectedCard) {
        mutableLongStateOf(
            selectedCard?.let { BillingCycleEngine.calculateCurrentStatementDate(it, isEndOfDay = true) }
                ?: System.currentTimeMillis()
        )
    }

    var dueTimestamp by remember(selectedCard, statementTimestamp) {
        mutableLongStateOf(
            selectedCard?.let { BillingCycleEngine.calculatePaymentDueDate(it, statementDateMs = statementTimestamp) }
                ?: (System.currentTimeMillis() + 20L * 24 * 60 * 60 * 1000L)
        )
    }

    var balanceText by remember { mutableStateOf("") }
    var minDueText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Duplicate check
    val duplicateStatement = remember(selectedCardId, statementTimestamp, existingStatements) {
        existingStatements.firstOrNull { stmt ->
            stmt.cardId == selectedCardId &&
                    kotlin.math.abs(stmt.statementDate - statementTimestamp) < (7L * 24 * 60 * 60 * 1000L)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Record Card Statement",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Rose500.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = Rose500,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (duplicateStatement != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Amber500.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "A statement already exists for this billing period (${dateFormat.format(Date(duplicateStatement.statementDate))}). Saving will update it.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Card Selector
                com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                    selectedCard = selectedCard,
                    cards = cards,
                    onCardSelected = { c ->
                        selectedCardId = c.id
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Standardized Shared Statement Date Field
                AppDateField(
                    value = statementTimestamp,
                    onDateSelected = { newDate ->
                        statementTimestamp = newDate
                        selectedCard?.let {
                            dueTimestamp = BillingCycleEngine.calculatePaymentDueDate(it, statementDateMs = statementTimestamp)
                        }
                        errorMessage = null
                    },
                    label = "Statement / Billing Date *",
                    modifier = Modifier.fillMaxWidth()
                )

                // Standardized Shared Payment Due Date Field
                AppDateField(
                    value = dueTimestamp,
                    onDateSelected = { newDate ->
                        dueTimestamp = newDate
                        errorMessage = null
                    },
                    label = "Payment Due Date *",
                    modifier = Modifier.fillMaxWidth()
                )

                // Mandatory Closing Balance
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        balanceText = it
                        errorMessage = null
                    },
                    label = { Text("Statement Closing Balance ($currencySymbol) *") },
                    placeholder = { Text("e.g. 24500.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Minimum Amount Due
                OutlinedTextField(
                    value = minDueText,
                    onValueChange = {
                        minDueText = it
                        errorMessage = null
                    },
                    label = { Text("Minimum Amount Due ($currencySymbol)") },
                    placeholder = { Text("Defaults to 5% of balance") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Notes
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("e.g. Bank statement PDF import") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (selectedCard == null) {
                            errorMessage = "Please select a credit card."
                            return@Button
                        }
                        if (statementTimestamp <= 0L) {
                            errorMessage = "Statement / Billing Date is mandatory."
                            return@Button
                        }
                        if (!BillingCycleStatementEngine.isCutoffElapsed(statementTimestamp)) {
                            errorMessage = "Statement cannot be recorded before cutoff date completes at 23:59:59. Cycle is currently active."
                            return@Button
                        }
                        if (dueTimestamp < statementTimestamp) {
                            errorMessage = "Payment due date must be on or after the statement date."
                            return@Button
                        }
                        val bal = CurrencyFormatter.parseToMinor(balanceText)
                        if (bal <= 0L) {
                            errorMessage = "Please enter a valid statement closing balance greater than 0."
                            return@Button
                        }
                        val minDue = CurrencyFormatter.parseToMinor(minDueText)
                        if (minDue < 0L) {
                            errorMessage = "Minimum amount due cannot be negative."
                            return@Button
                        }
                        if (minDue > bal) {
                            errorMessage = "Minimum amount due cannot exceed the closing balance."
                            return@Button
                        }

                        val calculatedMinDue = if (minDue > 0L) {
                            minDue
                        } else {
                            ((bal * 0.05).toLong()).coerceAtLeast(50000L).coerceAtMost(bal)
                        }

                        val stmt = Statement(
                            id = duplicateStatement?.id ?: UUID.randomUUID().toString(),
                            cardId = selectedCard.id,
                            statementDate = statementTimestamp,
                            statementClosingBalanceMinor = bal,
                            minimumAmountDueMinor = calculatedMinDue,
                            paymentDueDate = dueTimestamp,
                            notes = notesText.trim().ifBlank { "Manually recorded statement." },
                            createdAt = duplicateStatement?.createdAt ?: System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                        onConfirm(stmt)
                    },
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text("Record Statement")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateStatementConfirmDialog(
    card: CreditCard,
    currentCutoff: Long,
    unbilledTransactions: List<Transaction>,
    activeEmis: List<CreditCardEmi>,
    existingStatements: List<Statement>,
    currencySymbol: String,
    dateFormat: SimpleDateFormat,
    onDismiss: () -> Unit,
    onConfirm: (statementDate: Long, dueDate: Long) -> Unit
) {
    var statementDate by remember { mutableLongStateOf(currentCutoff) }
    var dueDate by remember {
        mutableLongStateOf(BillingCycleEngine.calculatePaymentDueDate(card, statementDateMs = currentCutoff))
    }

    val unbilledTotalMinor = remember(unbilledTransactions) {
        unbilledTransactions.filter { it.transactionType == TransactionType.PURCHASE }
            .sumOf { it.amountMinor }
    }

    val duplicateStatement = remember(statementDate, existingStatements) {
        existingStatements.firstOrNull { stmt ->
            stmt.cardId == card.id &&
                    kotlin.math.abs(stmt.statementDate - statementDate) < (15L * 24 * 60 * 60 * 1000L)
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    val isCutoffElapsed = remember(statementDate) {
        BillingCycleStatementEngine.isCutoffElapsed(statementDate)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Generate Billing Statement",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Generate and close billing statement for ${card.fullName} (..${card.lastFourDigits ?: ""}).",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Rose500.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = Rose500,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!isCutoffElapsed) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Rose500.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Rose500.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Rose500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cutoff has not elapsed yet. Billing cycle completes at 23:59:59 on ${dateFormat.format(Date(statementDate))}. Statement will generate automatically at midnight cutoff.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Rose500
                            )
                        }
                    }
                }

                if (duplicateStatement != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Amber500.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "A statement already exists for this cycle (${dateFormat.format(Date(duplicateStatement.statementDate))}). Generating will update it with eligible unbilled items.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Standardized Cutoff Date Field
                AppDateField(
                    value = statementDate,
                    onDateSelected = { newDate ->
                        statementDate = newDate
                        dueDate = BillingCycleEngine.calculatePaymentDueDate(card, statementDateMs = statementDate)
                        errorMessage = null
                    },
                    label = "Statement / Cutoff Date *",
                    modifier = Modifier.fillMaxWidth()
                )

                // Standardized Due Date Field
                AppDateField(
                    value = dueDate,
                    onDateSelected = { newDate ->
                        dueDate = newDate
                        errorMessage = null
                    },
                    label = "Payment Due Date *",
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Billing Items Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Unbilled Swipes to Transfer", style = MaterialTheme.typography.bodyMedium)
                            Text("${unbilledTransactions.size} items", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Upcoming EMIs to Bill", style = MaterialTheme.typography.bodyMedium)
                            Text("${activeEmis.size} installments", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimated Statement Balance", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(
                                CurrencyFormatter.format(unbilledTotalMinor, currencySymbol, card.currencyCode),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (statementDate <= 0L) {
                            errorMessage = "Statement cutoff date is required."
                            return@Button
                        }
                        if (!BillingCycleStatementEngine.isCutoffElapsed(statementDate)) {
                            errorMessage = "Statement cannot be generated before cutoff date ends at 23:59:59. It will be generated automatically at cutoff midnight."
                            return@Button
                        }
                        if (dueDate < statementDate) {
                            errorMessage = "Payment due date must be on or after statement date."
                            return@Button
                        }
                        onConfirm(statementDate, dueDate)
                    },
                    enabled = isCutoffElapsed,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text("Generate Statement")
                }
            }
        }
    }
}
