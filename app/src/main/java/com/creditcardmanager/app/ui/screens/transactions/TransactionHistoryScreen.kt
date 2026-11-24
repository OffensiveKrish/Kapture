package com.creditcardmanager.app.ui.screens.transactions

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.UnifiedEntryType
import com.creditcardmanager.app.domain.model.UnifiedTransactionItem
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CategoryVisuals
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.MerchantBrandAssets
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.components.UnifiedTransactionCard
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class AccountScopeFilter(val displayName: String) {
    ALL("All Accounts"),
    CREDIT_CARDS("Credit Cards"),
    BANK_ACCOUNTS("Bank Accounts")
}

private enum class BillingFilter(val displayName: String) {
    ALL("All"),
    UNBILLED("Unbilled"),
    BILLED("Billed")
}

private enum class ActivityFilter(val displayName: String) {
    ALL("All Types"),
    PURCHASES("Purchases"),
    PAYMENTS("Payments"),
    EMIS("EMIs"),
    REFUNDS("Refunds"),
    FEES("Fees")
}

private enum class AmountRangeFilter(val displayName: String) {
    ALL("Any Amount"),
    UNDER_500("< ₹500"),
    FROM_500_TO_2000("₹500 – ₹2,000"),
    FROM_2000_TO_10000("₹2,000 – ₹10,000"),
    ABOVE_10000("> ₹10,000")
}

private enum class TransactionSortOrder(val displayName: String) {
    NEWEST_FIRST("Date (Newest)"),
    OLDEST_FIRST("Date (Oldest)"),
    AMOUNT_HIGH_TO_LOW("Amount (High to Low)"),
    AMOUNT_LOW_TO_HIGH("Amount (Low to High)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    filterCardId: String?,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val unifiedTransactions by viewModel.unifiedTransactions.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val activeFinancialRecords by viewModel.activeFinancialRecords.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val cardBalanceInfos by viewModel.cardBalanceInfos.collectAsState()
    val portfolio by viewModel.portfolioSummary.collectAsState()
    val excludeTransfers by viewModel.excludeTransfersFromExpenses.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var accountScopeFilter by rememberSaveable { mutableStateOf(AccountScopeFilter.ALL) }
    var selectedBankSnippet by remember { mutableStateOf<String?>(null) }
    var billingFilter by rememberSaveable { mutableStateOf(BillingFilter.ALL) }
    var activityFilter by rememberSaveable { mutableStateOf(ActivityFilter.ALL) }
    var selectedCategoryFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var amountRangeFilter by rememberSaveable { mutableStateOf(AmountRangeFilter.ALL) }
    var sortOrder by rememberSaveable { mutableStateOf(TransactionSortOrder.NEWEST_FIRST) }
    var activeCardFilter by rememberSaveable { mutableStateOf(filterCardId) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Quick Filter Toggles
    var isAllTimeMode by rememberSaveable { mutableStateOf(false) }

    // Month Selector: 0 = current month, -1 = last month, etc.
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    var showPeriodPickerSheet by remember { mutableStateOf(false) }

    // Quick Dialogs for Category & Notes
    var itemToEditCategory by remember { mutableStateOf<UnifiedTransactionItem?>(null) }
    var itemToEditNote by remember { mutableStateOf<UnifiedTransactionItem?>(null) }
    var noteDraftText by remember { mutableStateOf("") }

    LaunchedEffect(filterCardId) {
        if (filterCardId != null) {
            activeCardFilter = filterCardId
        }
    }

    val isFilterActive = activeCardFilter != null ||
            accountScopeFilter != AccountScopeFilter.ALL ||
            billingFilter != BillingFilter.ALL ||
            activityFilter != ActivityFilter.ALL ||
            selectedCategoryFilter != null ||
            amountRangeFilter != AmountRangeFilter.ALL ||
            sortOrder != TransactionSortOrder.NEWEST_FIRST

    val activeFilterCount = (if (activeCardFilter != null) 1 else 0) +
            (if (accountScopeFilter != AccountScopeFilter.ALL) 1 else 0) +
            (if (billingFilter != BillingFilter.ALL) 1 else 0) +
            (if (activityFilter != ActivityFilter.ALL) 1 else 0) +
            (if (selectedCategoryFilter != null) 1 else 0) +
            (if (amountRangeFilter != AmountRangeFilter.ALL) 1 else 0) +
            (if (sortOrder != TransactionSortOrder.NEWEST_FIRST) 1 else 0)

    var showActionSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Calculate month start & end timestamps
    val currentMonthRange = remember(monthOffset) {
        getMonthRange(monthOffset)
    }

    val currentMonthDisplay = remember(monthOffset, isAllTimeMode) {
        if (isAllTimeMode) {
            "All Time"
        } else {
            val d1 = SimpleDateFormat("d MMM", Locale.US).format(Date(currentMonthRange.first))
            val d2 = SimpleDateFormat("d MMM", Locale.US).format(Date(currentMonthRange.second))
            val year = SimpleDateFormat("yyyy", Locale.US).format(Date(currentMonthRange.second))
            val thisYear = SimpleDateFormat("yyyy", Locale.US).format(Date())
            if (year == thisYear) "$d1 — $d2" else "$d1 — $d2 $year"
        }
    }

    val periodTransactions = remember(unifiedTransactions, activeCardFilter, accountScopeFilter, isAllTimeMode, currentMonthRange) {
        unifiedTransactions.filter { item ->
            val matchesDate = isAllTimeMode || (item.date in currentMonthRange.first..currentMonthRange.second)
            val matchesAccount = when {
                activeCardFilter != null -> item.cardId == activeCardFilter
                accountScopeFilter == AccountScopeFilter.CREDIT_CARDS -> item.accountType != "BANK_ACCOUNT"
                accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS -> item.accountType == "BANK_ACCOUNT"
                else -> true
            }
            matchesDate && matchesAccount
        }
    }

    val quickUncategorisedCount = remember(periodTransactions) {
        periodTransactions.count {
            it.entryType != UnifiedEntryType.PAYMENT &&
            it.entryType != UnifiedEntryType.REFUND &&
            it.entryType != UnifiedEntryType.TRANSFER &&
            !it.isCredit &&
            (it.categoryId == null || it.categoryId == "cat_other" || it.categoryId.isBlank())
        }
    }

    // Filter transaction list across credit cards and bank accounts
    val filteredList = remember(
        unifiedTransactions, searchQuery, billingFilter, activityFilter,
        activeCardFilter, accountScopeFilter, selectedCategoryFilter, amountRangeFilter, sortOrder,
        isAllTimeMode, monthOffset, currentMonthRange
    ) {
        val baseList = unifiedTransactions.filter { item ->
            // Date / Period Filter
            val matchesDate = isAllTimeMode || (item.date in currentMonthRange.first..currentMonthRange.second)

            // Card & Account Scope Filter
            val matchesAccount = when {
                activeCardFilter != null -> item.cardId == activeCardFilter
                accountScopeFilter == AccountScopeFilter.CREDIT_CARDS -> item.accountType != "BANK_ACCOUNT"
                accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS -> item.accountType == "BANK_ACCOUNT"
                else -> true
            }

            // Billing Status Filter (applies to credit cards)
            val matchesBilling = when (billingFilter) {
                BillingFilter.ALL -> true
                BillingFilter.UNBILLED -> item.accountType != "BANK_ACCOUNT" && !item.isBilled
                BillingFilter.BILLED -> item.accountType != "BANK_ACCOUNT" && item.isBilled
            }

            // Activity Type Filter
            val matchesActivity = when (activityFilter) {
                ActivityFilter.ALL -> true
                ActivityFilter.PURCHASES -> item.entryType == UnifiedEntryType.PURCHASE || item.entryType == UnifiedEntryType.BANK_DEBIT
                ActivityFilter.PAYMENTS -> item.entryType == UnifiedEntryType.PAYMENT || item.entryType == UnifiedEntryType.BANK_CREDIT
                ActivityFilter.EMIS -> item.isEmiConverted || item.entryType == UnifiedEntryType.EMI_INSTALLMENT || item.linkedEmiId != null
                ActivityFilter.REFUNDS -> item.entryType == UnifiedEntryType.REFUND
                ActivityFilter.FEES -> item.entryType == UnifiedEntryType.FEE
            }

            // Category Filter
            val matchesCategory = when (selectedCategoryFilter) {
                null -> true
                "UNCATEGORISED" -> {
                    item.entryType != UnifiedEntryType.PAYMENT &&
                    item.entryType != UnifiedEntryType.REFUND &&
                    item.entryType != UnifiedEntryType.TRANSFER &&
                    !item.isCredit &&
                    (item.categoryId == null || item.categoryId == "cat_other" || item.categoryId.isBlank())
                }
                else -> item.categoryId == selectedCategoryFilter
            }

            // Amount Range Filter
            val matchesAmount = when (amountRangeFilter) {
                AmountRangeFilter.ALL -> true
                AmountRangeFilter.UNDER_500 -> item.amountMinor < 50_000L
                AmountRangeFilter.FROM_500_TO_2000 -> item.amountMinor in 50_000L..200_000L
                AmountRangeFilter.FROM_2000_TO_10000 -> item.amountMinor in 200_001L..1_000_000L
                AmountRangeFilter.ABOVE_10000 -> item.amountMinor > 1_000_000L
            }

            // Search Query
            val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.subtitle.contains(searchQuery, ignoreCase = true) ||
                    (item.accountName?.contains(searchQuery, ignoreCase = true) == true) ||
                    (item.institutionName?.contains(searchQuery, ignoreCase = true) == true) ||
                    (item.rawTransaction?.notes?.contains(searchQuery, ignoreCase = true) == true) ||
                    (item.rawPayment?.notes?.contains(searchQuery, ignoreCase = true) == true) ||
                    (item.linkedEmiTitle?.contains(searchQuery, ignoreCase = true) == true)

            matchesDate && matchesAccount && matchesBilling && matchesActivity && matchesCategory && matchesAmount && matchesSearch
        }

        when (sortOrder) {
            TransactionSortOrder.NEWEST_FIRST -> baseList.sortedByDescending { it.date }
            TransactionSortOrder.OLDEST_FIRST -> baseList.sortedBy { it.date }
            TransactionSortOrder.AMOUNT_HIGH_TO_LOW -> baseList.sortedByDescending { it.amountMinor }
            TransactionSortOrder.AMOUNT_LOW_TO_HIGH -> baseList.sortedBy { it.amountMinor }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // AUTHORITATIVE CREDIT CARD FINANCIAL METRICS CALCULATION
    // ─────────────────────────────────────────────────────────────
    // 1. Gross Debits (Purchases, Fees, and Billed EMI Installments; excluding converted lump sums and upcoming projections)
    val debitsMinor = remember(filteredList, excludeTransfers) {
        filteredList.filter { item ->
            val isConvertedLumpSum = item.isEmiConverted && item.rawTransaction?.balanceEffectMinor == 0L
            val isUpcomingEmi = item.isUpcomingEmiProjection
            val isTransfer = item.entryType == UnifiedEntryType.TRANSFER || item.categoryId == "cat_financial" || item.title.contains("transfer", ignoreCase = true) || item.subtitle.contains("transfer", ignoreCase = true)
            val shouldExcludeTransfer = excludeTransfers && isTransfer

            !isConvertedLumpSum && !isUpcomingEmi && !shouldExcludeTransfer && (
                item.entryType == UnifiedEntryType.PURCHASE ||
                item.entryType == UnifiedEntryType.BANK_DEBIT ||
                item.entryType == UnifiedEntryType.FEE ||
                item.entryType == UnifiedEntryType.EMI_INSTALLMENT
            )
        }.sumOf { it.amountMinor }
    }

    // 2. Refunds / Merchant Credits reducing card balance
    val refundsMinor = remember(filteredList) {
        filteredList.filter { it.entryType == UnifiedEntryType.REFUND }.sumOf { it.amountMinor }
    }

    // 3. Net Spends (Purchases + Bank Debits + EMIs + Fees minus Refunds)
    val totalSpentMinor = remember(debitsMinor, refundsMinor) {
        (debitsMinor - refundsMinor).coerceAtLeast(0L)
    }

    // 4. Total Bill Payments and Bank Credits in this scope
    val billPaymentsMinor = remember(filteredList) {
        filteredList.filter {
            (it.entryType == UnifiedEntryType.PAYMENT && (it.paymentStatus == null || it.paymentStatus == PaymentStatus.COMPLETED)) ||
            it.entryType == UnifiedEntryType.BANK_CREDIT
        }.sumOf { it.amountMinor }
    }

    // 5. Selected Card Balance Info (if filtered to a specific card)
    val selectedCardInfo = remember(cardBalanceInfos, activeCardFilter) {
        if (activeCardFilter != null) cardBalanceInfos.firstOrNull { it.card.id == activeCardFilter } else null
    }

    // 6. Authoritative Current Outstanding Balance (Total amount owed across active cards / selected card)
    val totalCurrentOutstandingMinor = remember(selectedCardInfo, portfolio, activeCardFilter) {
        if (selectedCardInfo != null) {
            selectedCardInfo.estimatedCurrentBalanceMinor
        } else {
            portfolio.totalEstimatedOutstandingMinor
        }
    }

    val currentBilledDueMinor = remember(selectedCardInfo, portfolio, activeCardFilter) {
        if (selectedCardInfo != null) {
            selectedCardInfo.billedStatementBalanceMinor
        } else {
            portfolio.totalBilledStatementBalanceMinor
        }
    }

    val currentUnbilledDueMinor = remember(selectedCardInfo, portfolio, activeCardFilter) {
        if (selectedCardInfo != null) {
            selectedCardInfo.unbilledTransactionsMinor
        } else {
            portfolio.totalUnbilledTransactionsMinor
        }
    }

    // Filtered Billed & Unbilled Spends for specific filter views
    val filteredBilledSpentMinor = remember(filteredList) {
        filteredList.filter {
            it.isBilled && (
                (it.entryType == UnifiedEntryType.PURCHASE && (!it.isEmiConverted || it.rawTransaction?.balanceEffectMinor != 0L)) ||
                it.entryType == UnifiedEntryType.FEE ||
                (it.entryType == UnifiedEntryType.EMI_INSTALLMENT && !it.isUpcomingEmiProjection)
            )
        }.sumOf { it.amountMinor }
    }

    val filteredUnbilledSpentMinor = remember(filteredList) {
        filteredList.filter {
            !it.isBilled && (
                (it.entryType == UnifiedEntryType.PURCHASE && (!it.isEmiConverted || it.rawTransaction?.balanceEffectMinor != 0L)) ||
                it.entryType == UnifiedEntryType.FEE ||
                (it.entryType == UnifiedEntryType.EMI_INSTALLMENT && !it.isUpcomingEmiProjection)
            )
        }.sumOf { it.amountMinor }
    }

    // Grouping by Date or Amount Ranking
    val groupedTransactions = remember(filteredList, sortOrder) {
        if (sortOrder == TransactionSortOrder.AMOUNT_HIGH_TO_LOW) {
            mapOf("Highest Amount First" to filteredList)
        } else if (sortOrder == TransactionSortOrder.AMOUNT_LOW_TO_HIGH) {
            mapOf("Lowest Amount First" to filteredList)
        } else {
            val dayFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
            val todayStr = dayFormat.format(Date())
            val yesterdayStr = dayFormat.format(Date(System.currentTimeMillis() - 86400000L))

            filteredList.groupBy { item ->
                val itemDateStr = dayFormat.format(Date(item.date))
                when (itemDateStr) {
                    todayStr -> "Today • $itemDateStr"
                    yesterdayStr -> "Yesterday • $itemDateStr"
                    else -> itemDateStr
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Unified Transactions",
                onBackClick = onNavigateUp,
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        if (activeFilterCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text("$activeFilterCount")
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Filter Transactions",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filter Transactions"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showActionSheet = true },
                containerColor = ElectricBlue,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction or Payment")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // ─────────────────────────────────────────────────────────────
            // 1. TOP METRICS BANNER (TOTAL SPENT | BILL PAYMENTS | OUTSTANDING)
            // ─────────────────────────────────────────────────────────────
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 0.5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // TILE 1: TOTAL SPENT (or UNBILLED SPENT / BILLED SPENT depending on filter)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            val spendLabel = when (billingFilter) {
                                BillingFilter.UNBILLED -> "UNBILLED SPENT"
                                BillingFilter.BILLED -> "BILLED SPENT"
                                else -> "TOTAL SPENT"
                            }
                            val spendValue = when (billingFilter) {
                                BillingFilter.UNBILLED -> filteredUnbilledSpentMinor
                                BillingFilter.BILLED -> filteredBilledSpentMinor
                                else -> totalSpentMinor
                            }
                            Text(
                                text = spendLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                letterSpacing = 0.6.sp,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.format(spendValue, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        )

                        // TILE 2: BILL PAYMENTS
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            val paymentLabel = when (billingFilter) {
                                BillingFilter.UNBILLED -> "ADVANCE PAID"
                                BillingFilter.BILLED -> "SETTLED PAID"
                                else -> "BILL PAYMENTS"
                            }
                            Text(
                                text = paymentLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                letterSpacing = 0.6.sp,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.format(billPaymentsMinor, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        )

                        // TILE 3: OUTSTANDING (or BILLED DUE / UNBILLED DUE / CYCLE NET)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            val isCurrentScope = isAllTimeMode || monthOffset == 0
                            val outstandingLabel = when {
                                billingFilter == BillingFilter.UNBILLED -> "UNBILLED DUE"
                                billingFilter == BillingFilter.BILLED -> "BILLED DUE"
                                isCurrentScope -> "OUTSTANDING"
                                else -> "CYCLE NET"
                            }
                            val outstandingValue = when {
                                billingFilter == BillingFilter.UNBILLED -> currentUnbilledDueMinor
                                billingFilter == BillingFilter.BILLED -> currentBilledDueMinor
                                isCurrentScope -> totalCurrentOutstandingMinor
                                else -> totalSpentMinor - billPaymentsMinor
                            }
                            val outstandingColor = when {
                                !isCurrentScope && billingFilter == BillingFilter.ALL -> {
                                    if (outstandingValue > 0) Rose500 else Emerald500
                                }
                                outstandingValue > 0L -> Amber500
                                else -> Emerald500
                            }

                            Text(
                                text = outstandingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                letterSpacing = 0.6.sp,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val prefix = if (!isCurrentScope && billingFilter == BillingFilter.ALL && outstandingValue > 0) "+" else ""
                            Text(
                                text = "$prefix${CurrencyFormatter.format(Math.abs(outstandingValue), currency.symbol, currency.code)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = outstandingColor,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Secondary Summary Row: Billed Due vs Unbilled Cycle breakdown
                    if (billingFilter == BillingFilter.ALL && (isAllTimeMode || monthOffset == 0)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Billed Due: ${CurrencyFormatter.format(currentBilledDueMinor, currency.symbol, currency.code)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (currentBilledDueMinor > 0L) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Unbilled Cycle: ${CurrencyFormatter.format(currentUnbilledDueMinor, currency.symbol, currency.code)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            if (refundsMinor > 0L) {
                                Text(
                                    text = "Refunds: ${CurrencyFormatter.format(refundsMinor, currency.symbol, currency.code)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald500,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 2. PERIOD SELECTOR CAPSULE (< 1 Oct — 31 Oct >)
            // ─────────────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.height(42.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                isAllTimeMode = false
                                monthOffset--
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous Month",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = currentMonthDisplay,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .clickable { showPeriodPickerSheet = true }
                        )

                        IconButton(
                            onClick = {
                                isAllTimeMode = false
                                monthOffset++
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next Month",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 3. SEARCH BAR + CSV EXPORT BUTTON
            // ─────────────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search remarks or category",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // ─────────────────────────────────────────────────────────────
            // 4. QUICK FILTER CHIPS ROW (ACCOUNTS & STATUS FILTERS)
            // ─────────────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Account Scope Chips: All Accounts | Cards | Bank A/Cs
                FilterChip(
                    selected = accountScopeFilter == AccountScopeFilter.ALL && activeCardFilter == null,
                    onClick = {
                        accountScopeFilter = AccountScopeFilter.ALL
                        activeCardFilter = null
                    },
                    label = { Text("All Accounts", fontSize = 12.sp) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                FilterChip(
                    selected = accountScopeFilter == AccountScopeFilter.CREDIT_CARDS && activeCardFilter == null,
                    onClick = {
                        accountScopeFilter = if (accountScopeFilter == AccountScopeFilter.CREDIT_CARDS) AccountScopeFilter.ALL else AccountScopeFilter.CREDIT_CARDS
                        activeCardFilter = null
                    },
                    label = { Text("Cards", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Indigo500.copy(alpha = 0.18f),
                        selectedLabelColor = Indigo500,
                        selectedLeadingIconColor = Indigo500
                    )
                )

                FilterChip(
                    selected = accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS && activeCardFilter == null,
                    onClick = {
                        accountScopeFilter = if (accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS) AccountScopeFilter.ALL else AccountScopeFilter.BANK_ACCOUNTS
                        activeCardFilter = null
                    },
                    label = { Text("Bank A/Cs", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald500.copy(alpha = 0.18f),
                        selectedLabelColor = Emerald500,
                        selectedLeadingIconColor = Emerald500
                    )
                )

                // 1. ⚡ Unbilled
                val isUnbilledSelected = billingFilter == BillingFilter.UNBILLED
                FilterChip(
                    selected = isUnbilledSelected,
                    onClick = {
                        billingFilter = if (isUnbilledSelected) BillingFilter.ALL else BillingFilter.UNBILLED
                    },
                    label = { Text("Unbilled", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Amber500.copy(alpha = 0.18f),
                        selectedLabelColor = Amber500,
                        selectedLeadingIconColor = Amber500
                    )
                )

                // 2. ✓ Billed
                val isBilledSelected = billingFilter == BillingFilter.BILLED
                FilterChip(
                    selected = isBilledSelected,
                    onClick = {
                        billingFilter = if (isBilledSelected) BillingFilter.ALL else BillingFilter.BILLED
                    },
                    label = { Text("Billed", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.18f),
                        selectedLabelColor = ElectricBlue,
                        selectedLeadingIconColor = ElectricBlue
                    )
                )

                // 3. 💳 Payments
                val isPaymentsSelected = activityFilter == ActivityFilter.PAYMENTS
                FilterChip(
                    selected = isPaymentsSelected,
                    onClick = {
                        activityFilter = if (isPaymentsSelected) ActivityFilter.ALL else ActivityFilter.PAYMENTS
                    },
                    label = { Text("Payments", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald500.copy(alpha = 0.18f),
                        selectedLabelColor = Emerald500,
                        selectedLeadingIconColor = Emerald500
                    )
                )

                // 4. 🛍️ Purchases
                val isPurchasesSelected = activityFilter == ActivityFilter.PURCHASES
                FilterChip(
                    selected = isPurchasesSelected,
                    onClick = {
                        activityFilter = if (isPurchasesSelected) ActivityFilter.ALL else ActivityFilter.PURCHASES
                    },
                    label = { Text("Purchases", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                    )
                )

                // 5. 📅 EMIs
                val isEmisSelected = activityFilter == ActivityFilter.EMIS
                FilterChip(
                    selected = isEmisSelected,
                    onClick = {
                        activityFilter = if (isEmisSelected) ActivityFilter.ALL else ActivityFilter.EMIS
                    },
                    label = { Text("EMIs", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Indigo500.copy(alpha = 0.18f),
                        selectedLabelColor = Indigo500,
                        selectedLeadingIconColor = Indigo500
                    )
                )

                // 6. ↩️ Refunds
                val isRefundsSelected = activityFilter == ActivityFilter.REFUNDS
                FilterChip(
                    selected = isRefundsSelected,
                    onClick = {
                        activityFilter = if (isRefundsSelected) ActivityFilter.ALL else ActivityFilter.REFUNDS
                    },
                    label = { Text("Refunds", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald500.copy(alpha = 0.18f),
                        selectedLabelColor = Emerald500,
                        selectedLeadingIconColor = Emerald500
                    )
                )

                // 7. ❓ Uncategorised
                val isUncategorisedSelected = selectedCategoryFilter == "UNCATEGORISED"
                FilterChip(
                    selected = isUncategorisedSelected,
                    onClick = {
                        selectedCategoryFilter = if (isUncategorisedSelected) null else "UNCATEGORISED"
                    },
                    label = {
                        Text(
                            text = if (quickUncategorisedCount > 0) "Uncategorised ($quickUncategorisedCount)" else "Uncategorised",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                    )
                )

                // 8. ⚙️ More Filters (Tune)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { showFilterSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "More Filters",
                            tint = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        if (activeFilterCount > 0) {
                            Text(
                                text = "$activeFilterCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 5. TRANSACTION LIST (GROUPED BY DATE)
            // ─────────────────────────────────────────────────────────────
            if (filteredList.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.Receipt,
                    title = "No Records Found",
                    description = if (searchQuery.isNotBlank() || isFilterActive || !isAllTimeMode) {
                        "No activity matches your filters in $currentMonthDisplay."
                    } else {
                        "Your transaction ledger is empty. Record purchases, swipes, or bill payments."
                    },
                    actionButtonText = "Record Activity",
                    onActionClick = { showActionSheet = true }
                )
            } else {
                val listState = rememberLazyListState()

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groupedTransactions.forEach { (dateHeader, itemsInDay) ->
                        item(key = "header_$dateHeader") {
                            Text(
                                text = dateHeader,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp)
                            )
                        }

                        items(itemsInDay, key = { "${it.entryType.name}_${it.id}" }) { item ->
                            val card = cards.firstOrNull { it.id == item.cardId }
                            val category = categories.firstOrNull { it.id == item.categoryId }

                            UnifiedTransactionCard(
                                item = item,
                                card = card,
                                category = category,
                                currencySymbol = currency.symbol,
                                onItemClick = {
                                    if (item.isUpcomingEmiProjection && item.linkedEmiId != null) {
                                        onNavigate(Screen.EmiDetails.createRoute(item.linkedEmiId))
                                    } else if (item.rawPayment != null) {
                                        onNavigate(Screen.PaymentDetails.createRoute(item.id))
                                    } else {
                                        onNavigate(Screen.TransactionDetails.createRoute(item.id))
                                    }
                                },
                                onCategoryClick = {
                                    itemToEditCategory = item
                                },
                                onNoteClick = {
                                    itemToEditNote = item
                                    noteDraftText = item.rawTransaction?.notes ?: item.rawPayment?.notes ?: ""
                                },
                                onManageTransferClick = {
                                    if (item.rawPayment != null) {
                                        onNavigate(Screen.PaymentDetails.createRoute(item.id))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedBankSnippet != null) {
        AlertDialog(
            onDismissRequest = { selectedBankSnippet = null },
            title = { Text("Transaction Alert Details") },
            text = { Text(selectedBankSnippet ?: "") },
            confirmButton = {
                TextButton(onClick = { selectedBankSnippet = null }) {
                    Text("Close")
                }
            }
        )
    }

    // ─────────────────────────────────────────────────────────────
    // BOTTOM SHEET: CATEGORY PICKER
    // ─────────────────────────────────────────────────────────────
    if (itemToEditCategory != null) {
        val catSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { itemToEditCategory = null },
            sheetState = catSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "Select Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Categorize \"${itemToEditCategory?.title}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = itemToEditCategory?.categoryId == cat.id

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val tx = itemToEditCategory?.rawTransaction
                                    val dt = itemToEditCategory?.rawDetectedTransaction
                                    if (tx != null) {
                                        viewModel.saveTransaction(
                                            tx.copy(categoryId = cat.id, updatedAt = System.currentTimeMillis())
                                        ) {}
                                    } else if (dt != null) {
                                        val newTx = com.creditcardmanager.app.domain.model.Transaction(
                                            id = dt.id,
                                            cardId = dt.matchedCardId ?: itemToEditCategory!!.cardId,
                                            description = dt.merchantName.ifBlank { "Bank Transaction" },
                                            merchantName = dt.merchantName,
                                            amountMinor = dt.amountMinor,
                                            currencyCode = dt.currencyCode,
                                            transactionDate = dt.transactionDate,
                                            transactionType = dt.transactionType,
                                            categoryId = cat.id,
                                            notes = if (!dt.referenceNumber.isNullOrBlank()) "Ref: ${dt.referenceNumber}" else dt.rawText,
                                            createdAt = dt.createdAt,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                        viewModel.saveTransaction(newTx) {
                                            viewModel.onTransactionSavedFromDetected(dt.id, newTx.id)
                                        }
                                    }
                                    itemToEditCategory = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CategoryVisuals.CategoryIconBadge(
                                        iconKey = cat.iconKey,
                                        categoryName = cat.name,
                                        categoryId = cat.id,
                                        colorHex = cat.colorHex,
                                        size = 36.dp
                                    )
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // BOTTOM SHEET: NOTE EDITOR
    // ─────────────────────────────────────────────────────────────
    if (itemToEditNote != null) {
        val noteSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { itemToEditNote = null },
            sheetState = noteSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Text(
                    text = "Transaction Note",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${itemToEditNote?.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = noteDraftText,
                    onValueChange = { noteDraftText = it },
                    placeholder = { Text("Add remark or note...") },
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val tx = itemToEditNote?.rawTransaction
                        val pay = itemToEditNote?.rawPayment
                        val dt = itemToEditNote?.rawDetectedTransaction
                        if (tx != null) {
                            viewModel.saveTransaction(
                                tx.copy(notes = noteDraftText.trim(), updatedAt = System.currentTimeMillis())
                            ) {}
                        } else if (pay != null) {
                            viewModel.savePayment(
                                pay.copy(notes = noteDraftText.trim())
                            ) {}
                        } else if (dt != null) {
                            val newTx = com.creditcardmanager.app.domain.model.Transaction(
                                id = dt.id,
                                cardId = dt.matchedCardId ?: itemToEditNote!!.cardId,
                                description = dt.merchantName.ifBlank { "Bank Transaction" },
                                merchantName = dt.merchantName,
                                amountMinor = dt.amountMinor,
                                currencyCode = dt.currencyCode,
                                transactionDate = dt.transactionDate,
                                transactionType = dt.transactionType,
                                categoryId = dt.predictedCategory,
                                notes = noteDraftText.trim(),
                                createdAt = dt.createdAt,
                                updatedAt = System.currentTimeMillis()
                            )
                            viewModel.saveTransaction(newTx) {
                                viewModel.onTransactionSavedFromDetected(dt.id, newTx.id)
                            }
                        }
                        itemToEditNote = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Note", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // BOTTOM SHEET: PERIOD / MONTH SELECTOR
    // ─────────────────────────────────────────────────────────────
    if (showPeriodPickerSheet) {
        val periodSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPeriodPickerSheet = false },
            sheetState = periodSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select Time Period",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                listOf(
                    Pair("This Month", 0),
                    Pair("Last Month", -1),
                    Pair("2 Months Ago", -2),
                    Pair("3 Months Ago", -3)
                ).forEach { (label, offset) ->
                    val isSelected = !isAllTimeMode && monthOffset == offset
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isAllTimeMode = false
                                monthOffset = offset
                                showPeriodPickerSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAllTimeMode) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (isAllTimeMode) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isAllTimeMode = true
                            showPeriodPickerSheet = false
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("All Time Activity", fontWeight = if (isAllTimeMode) FontWeight.Bold else FontWeight.Normal)
                        if (isAllTimeMode) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Modal Bottom Sheet for Filtering Transactions
    if (showFilterSheet) {
        val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scopeTransactions = remember(unifiedTransactions, activeCardFilter, isAllTimeMode, currentMonthRange) {
            unifiedTransactions.filter { item ->
                val matchesDate = isAllTimeMode || (item.date in currentMonthRange.first..currentMonthRange.second)
                val matchesCard = activeCardFilter == null || item.cardId == activeCardFilter
                matchesDate && matchesCard
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = filterSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Filter Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isFilterActive) {
                        TextButton(
                            onClick = {
                                activeCardFilter = null
                                accountScopeFilter = AccountScopeFilter.ALL
                                billingFilter = BillingFilter.ALL
                                activityFilter = ActivityFilter.ALL
                                selectedCategoryFilter = null
                                amountRangeFilter = AmountRangeFilter.ALL
                                sortOrder = TransactionSortOrder.NEWEST_FIRST
                            }
                        ) {
                            Text(
                                text = "Reset All",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Section 1: CARD / ACCOUNT
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CARD / ACCOUNT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val totalScopeCount = remember(unifiedTransactions, isAllTimeMode, currentMonthRange) {
                                unifiedTransactions.count {
                                    isAllTimeMode || (it.date in currentMonthRange.first..currentMonthRange.second)
                                }
                            }
                            val cardScopeCount = remember(unifiedTransactions, isAllTimeMode, currentMonthRange) {
                                unifiedTransactions.count {
                                    it.accountType != "BANK_ACCOUNT" && (isAllTimeMode || (it.date in currentMonthRange.first..currentMonthRange.second))
                                }
                            }
                            val bankScopeCount = remember(unifiedTransactions, isAllTimeMode, currentMonthRange) {
                                unifiedTransactions.count {
                                    it.accountType == "BANK_ACCOUNT" && (isAllTimeMode || (it.date in currentMonthRange.first..currentMonthRange.second))
                                }
                            }

                            FilterChip(
                                selected = activeCardFilter == null && accountScopeFilter == AccountScopeFilter.ALL,
                                onClick = {
                                    activeCardFilter = null
                                    accountScopeFilter = AccountScopeFilter.ALL
                                },
                                label = { Text("All Accounts ($totalScopeCount)") },
                                leadingIcon = if (activeCardFilter == null && accountScopeFilter == AccountScopeFilter.ALL) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                            )

                            FilterChip(
                                selected = activeCardFilter == null && accountScopeFilter == AccountScopeFilter.CREDIT_CARDS,
                                onClick = {
                                    activeCardFilter = null
                                    accountScopeFilter = AccountScopeFilter.CREDIT_CARDS
                                },
                                label = { Text("Credit Cards ($cardScopeCount)") },
                                leadingIcon = if (activeCardFilter == null && accountScopeFilter == AccountScopeFilter.CREDIT_CARDS) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                            )

                            FilterChip(
                                selected = activeCardFilter == null && accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS,
                                onClick = {
                                    activeCardFilter = null
                                    accountScopeFilter = AccountScopeFilter.BANK_ACCOUNTS
                                },
                                label = { Text("Bank Accounts ($bankScopeCount)") },
                                leadingIcon = if (activeCardFilter == null && accountScopeFilter == AccountScopeFilter.BANK_ACCOUNTS) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                            )

                            cards.forEach { card ->
                                val isSelected = activeCardFilter == card.id
                                val cardCount = remember(unifiedTransactions, card.id, isAllTimeMode, currentMonthRange) {
                                    unifiedTransactions.count { item ->
                                        item.cardId == card.id && (isAllTimeMode || (item.date in currentMonthRange.first..currentMonthRange.second))
                                    }
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        activeCardFilter = if (isSelected) null else card.id
                                        if (!isSelected) accountScopeFilter = AccountScopeFilter.ALL
                                    },
                                    label = {
                                        val last4 = if (!card.lastFourDigits.isNullOrBlank()) " •••• ${card.lastFourDigits}" else ""
                                        Text("${card.nickname.ifBlank { card.bankName }}$last4 ($cardCount)")
                                    },
                                    leadingIcon = {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            OfficialBankLogo(
                                                bankName = card.bankName,
                                                cardName = card.nickname,
                                                modifier = Modifier.size(16.dp),
                                                useContainer = false
                                            )
                                        }
                                    }
                                )
                            }

                            activeFinancialRecords.filter { !it.isArchived }.forEach { acc ->
                                val isSelected = activeCardFilter == acc.id
                                val accCount = remember(unifiedTransactions, acc.id, isAllTimeMode, currentMonthRange) {
                                    unifiedTransactions.count { item ->
                                        item.cardId == acc.id && (isAllTimeMode || (item.date in currentMonthRange.first..currentMonthRange.second))
                                    }
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        activeCardFilter = if (isSelected) null else acc.id
                                        if (!isSelected) accountScopeFilter = AccountScopeFilter.ALL
                                    },
                                    label = {
                                        Text("${acc.accountName.ifBlank { acc.institutionOrIssuer }} ($accCount)")
                                    },
                                    leadingIcon = {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            OfficialBankLogo(
                                                bankName = acc.institutionOrIssuer,
                                                modifier = Modifier.size(16.dp),
                                                useContainer = false
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Section 2: BILLING STATUS
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "BILLING STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BillingFilter.entries.forEach { bFilter ->
                                val isSelected = billingFilter == bFilter
                                val count = remember(scopeTransactions, bFilter) {
                                    when (bFilter) {
                                        BillingFilter.ALL -> scopeTransactions.size
                                        BillingFilter.UNBILLED -> scopeTransactions.count { !it.isBilled }
                                        BillingFilter.BILLED -> scopeTransactions.count { it.isBilled }
                                    }
                                }
                                val icon = when (bFilter) {
                                    BillingFilter.ALL -> null
                                    BillingFilter.UNBILLED -> Icons.Default.Bolt
                                    BillingFilter.BILLED -> Icons.Default.Check
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { billingFilter = bFilter },
                                    label = { Text("${bFilter.displayName} ($count)") },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else if (icon != null) {
                                        {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }

                    // Section 3: ACTIVITY TYPE
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ACTIVITY TYPE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActivityFilter.entries.forEach { aFilter ->
                                val isSelected = activityFilter == aFilter
                                val count = remember(scopeTransactions, aFilter) {
                                    when (aFilter) {
                                        ActivityFilter.ALL -> scopeTransactions.size
                                        ActivityFilter.PURCHASES -> scopeTransactions.count { it.entryType == UnifiedEntryType.PURCHASE }
                                        ActivityFilter.PAYMENTS -> scopeTransactions.count { it.entryType == UnifiedEntryType.PAYMENT }
                                        ActivityFilter.EMIS -> scopeTransactions.count { it.isEmiConverted || it.entryType == UnifiedEntryType.EMI_INSTALLMENT || it.linkedEmiId != null }
                                        ActivityFilter.REFUNDS -> scopeTransactions.count { it.entryType == UnifiedEntryType.REFUND }
                                        ActivityFilter.FEES -> scopeTransactions.count { it.entryType == UnifiedEntryType.FEE }
                                    }
                                }
                                val icon = when (aFilter) {
                                    ActivityFilter.ALL -> null
                                    ActivityFilter.PURCHASES -> Icons.Default.ShoppingCart
                                    ActivityFilter.PAYMENTS -> Icons.Default.Payment
                                    ActivityFilter.EMIS -> Icons.Default.DateRange
                                    ActivityFilter.REFUNDS -> Icons.AutoMirrored.Filled.TrendingDown
                                    ActivityFilter.FEES -> Icons.Default.Receipt
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { activityFilter = aFilter },
                                    label = { Text("${aFilter.displayName} ($count)") },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else if (icon != null) {
                                        {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }

                    // Section 4: SPENDING CATEGORY
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SPENDING CATEGORY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategoryFilter == null,
                                onClick = { selectedCategoryFilter = null },
                                label = { Text("All Categories") },
                                leadingIcon = if (selectedCategoryFilter == null) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                            )

                            val uncategorisedCount = remember(scopeTransactions) {
                                scopeTransactions.count {
                                    it.entryType != UnifiedEntryType.PAYMENT &&
                                    it.entryType != UnifiedEntryType.REFUND &&
                                    it.entryType != UnifiedEntryType.TRANSFER &&
                                    !it.isCredit &&
                                    (it.categoryId == null || it.categoryId == "cat_other" || it.categoryId.isBlank())
                                }
                            }
                            if (uncategorisedCount > 0) {
                                val isUncatSelected = selectedCategoryFilter == "UNCATEGORISED"
                                FilterChip(
                                    selected = isUncatSelected,
                                    onClick = {
                                        selectedCategoryFilter = if (isUncatSelected) null else "UNCATEGORISED"
                                    },
                                    label = { Text("Uncategorised ($uncategorisedCount)") },
                                    leadingIcon = {
                                        if (isUncatSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                )
                            }

                            categories.forEach { cat ->
                                val count = remember(scopeTransactions, cat.id) {
                                    scopeTransactions.count { it.categoryId == cat.id }
                                }
                                if (count > 0) {
                                    val isSelected = selectedCategoryFilter == cat.id
                                    val catIcon = CategoryVisuals.getCategoryIcon(cat.iconKey, cat.name, cat.id)
                                    val catColor = CategoryVisuals.getCategoryColor(cat.colorHex, cat.id, cat.name)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedCategoryFilter = if (isSelected) null else cat.id
                                        },
                                        label = { Text("${cat.name} ($count)") },
                                        leadingIcon = {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = catIcon,
                                                    contentDescription = null,
                                                    tint = catColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Section 5: AMOUNT RANGE
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "AMOUNT RANGE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AmountRangeFilter.entries.forEach { rFilter ->
                                val isSelected = amountRangeFilter == rFilter
                                val count = remember(scopeTransactions, rFilter) {
                                    when (rFilter) {
                                        AmountRangeFilter.ALL -> scopeTransactions.size
                                        AmountRangeFilter.UNDER_500 -> scopeTransactions.count { it.amountMinor < 50_000L }
                                        AmountRangeFilter.FROM_500_TO_2000 -> scopeTransactions.count { it.amountMinor in 50_000L..200_000L }
                                        AmountRangeFilter.FROM_2000_TO_10000 -> scopeTransactions.count { it.amountMinor in 200_001L..1_000_000L }
                                        AmountRangeFilter.ABOVE_10000 -> scopeTransactions.count { it.amountMinor > 1_000_000L }
                                    }
                                }
                                val label = when (rFilter) {
                                    AmountRangeFilter.ALL -> "Any Amount"
                                    AmountRangeFilter.UNDER_500 -> "< ${currency.symbol}500"
                                    AmountRangeFilter.FROM_500_TO_2000 -> "${currency.symbol}500 – ${currency.symbol}2,000"
                                    AmountRangeFilter.FROM_2000_TO_10000 -> "${currency.symbol}2,000 – ${currency.symbol}10,000"
                                    AmountRangeFilter.ABOVE_10000 -> "> ${currency.symbol}10,000"
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { amountRangeFilter = rFilter },
                                    label = { Text("$label ($count)") },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }

                    // Section 6: SORT BY
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SORT BY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TransactionSortOrder.entries.forEach { sOrder ->
                                val isSelected = sortOrder == sOrder
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { sortOrder = sOrder },
                                    label = { Text(sOrder.displayName) },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (filteredList.isEmpty()) "Close (No Matching Transactions)" else "Show ${filteredList.size} Transactions",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Modal Bottom Sheet for adding Expense vs Payment
    if (showActionSheet) {
        val actionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showActionSheet = false },
            sheetState = actionSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "Add Ledger Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showActionSheet = false
                            onNavigate(Screen.AddTransaction.createRoute(activeCardFilter))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Rose500.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Rose500)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Add Expense / Purchase / Refund",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Record card swipes, merchant shopping, or incoming refunds",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showActionSheet = false
                            onNavigate(Screen.AddPayment.createRoute(activeCardFilter))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Emerald500.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, tint = Emerald500)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Record Credit Card Bill Payment",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Paid statement dues via UPI, Net Banking, or Debit Card",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showActionSheet = false
                            onNavigate(Screen.SmsAssistedEntry.route)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null, tint = ElectricBlue)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMS Assisted Quick Entry",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Paste bank SMS text to auto-parse and record transaction",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showActionSheet = false
                            onNavigate(Screen.RecurringTransactions.route)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Amber500.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Repeat, contentDescription = null, tint = Amber500)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Subscriptions & Recurring Bills",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Manage repeating monthly/annual automated card charges",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// Helper to compute month date range [startMillis, endMillis]
private fun getMonthRange(monthOffset: Int): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, monthOffset)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val start = cal.timeInMillis

    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    val end = cal.timeInMillis
    return Pair(start, end)
}

// Helper to export CSV
private fun exportTransactionsCsv(
    context: Context,
    items: List<UnifiedTransactionItem>,
    cards: List<CreditCard>
) {
    if (items.isEmpty()) {
        Toast.makeText(context, "No transactions to export", Toast.LENGTH_SHORT).show()
        return
    }
    val csv = buildString {
        appendLine("Date,Merchant / Payee,Amount (INR),Type,Card / Account,Category,Notes,Status")
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        items.forEach { item ->
            val card = cards.firstOrNull { it.id == item.cardId }
            val cardName = card?.let { "${it.bankName} (${it.displayIdentifier})" } ?: "General"
            val sign = if (item.isCredit) "+" else "-"
            val amt = sign + String.format(Locale.US, "%.2f", item.amountMinor / 100.0)
            val cleanTitle = item.title.replace(",", " ")
            val notes = (item.rawTransaction?.notes ?: item.rawPayment?.notes ?: "").replace(",", " ")
            val cat = item.categoryId ?: item.entryType.displayName
            appendLine("${df.format(Date(item.date))},$cleanTitle,$amt,${item.entryType.displayName},$cardName,$cat,$notes,${item.billingStatusLabel}")
        }
    }
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Transactions_Export_${System.currentTimeMillis()}.csv")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        context.startActivity(Intent.createChooser(intent, "Export Transactions CSV"))
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to export: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}
