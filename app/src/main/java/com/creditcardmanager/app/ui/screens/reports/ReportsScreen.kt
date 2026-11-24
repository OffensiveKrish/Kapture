package com.creditcardmanager.app.ui.screens.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import com.creditcardmanager.app.domain.model.RecurringTransaction
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.CategoryVisuals
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.KaptureSecondaryPurple
import com.creditcardmanager.app.ui.theme.KaptureLightPurple
import com.creditcardmanager.app.ui.theme.KaptureTealSuccess
import com.creditcardmanager.app.ui.theme.KaptureAmberWarning
import com.creditcardmanager.app.ui.theme.KaptureOrangeAccent
import com.creditcardmanager.app.ui.theme.KapturePinkAccent
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val CHART_PALETTE = listOf(
    Color(0xFF2563EB), // Electric Blue
    Color(0xFF10B981), // Emerald
    Color(0xFF6366F1), // Indigo
    Color(0xFFF59E0B), // Amber
    Color(0xFFEC4899), // Pink
    Color(0xFF8B5CF6), // Purple
    Color(0xFF14B8A6), // Teal
    Color(0xFFF97316), // Orange
    Color(0xFF06B6D4)  // Cyan
)

enum class AnalyticsPeriodTab(val label: String) {
    MONTH("Month"),
    CYCLE("Billing Cycle"),
    THREE_MONTHS("3 Months"),
    SIX_MONTHS("6 Months"),
    ALL_TIME("All Time")
}

data class MonthSelectorItem(
    val year: Int,
    val monthZeroIndexed: Int,
    val label: String,       // e.g. "Oct 26"
    val fullLabel: String,   // e.g. "October 2026"
    val startTimestamp: Long,
    val endTimestamp: Long
)

enum class AnalyticsTypeFilter(val label: String, val icon: ImageVector) {
    ALL("All Types", Icons.Default.Tune),
    PURCHASES("Purchases", Icons.Default.ShoppingCart),
    PAYMENTS("Payments", Icons.Default.Payment),
    REFUNDS("Refunds", Icons.AutoMirrored.Filled.TrendingDown),
    EMIS("EMIs", Icons.Default.DateRange),
    FEES("Fees & Charges", Icons.Default.Receipt)
}

data class MonthlyDataPoint(
    val monthLabel: String,
    val yearMonthKey: String,
    val outflowMinor: Long,
    val inflowMinor: Long
)

data class FinancialInsight(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val tag: String,
    val actionText: String? = null,
    val actionRoute: String? = null
)

data class MerchantSpendItem(
    val merchantName: String,
    val totalAmountMinor: Long,
    val count: Int,
    val percentageOfPurchases: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: AppViewModel,
    onNavigate: ((String) -> Unit)? = null,
    onNavigateUp: (() -> Unit)? = null
) {
    val view = LocalView.current
    val transactions by viewModel.transactions.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val portfolio by viewModel.portfolioSummary.collectAsState()
    val cardInfos by viewModel.cardBalanceInfos.collectAsState()
    val emis by viewModel.emis.collectAsState()
    val recurringTransactions by viewModel.recurringTransactions.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val spendRecommendations by viewModel.cardSpendRecommendations.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()

    // 1. Period Selector State
    var selectedPeriodTab by remember { mutableStateOf(AnalyticsPeriodTab.MONTH) }

    // Generate recent 12 months for the month selector row (matching user screenshot)
    val availableMonths = remember {
        val list = mutableListOf<MonthSelectorItem>()
        val cal = Calendar.getInstance()
        val formatShort = SimpleDateFormat("MMM yy", Locale.US)
        val formatFull = SimpleDateFormat("MMMM yyyy", Locale.US)

        for (i in 0..11) {
            val mCal = (cal.clone() as Calendar).apply {
                add(Calendar.MONTH, -i)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startMs = mCal.timeInMillis
            val endCal = (mCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            val endMs = endCal.timeInMillis

            list.add(
                MonthSelectorItem(
                    year = mCal.get(Calendar.YEAR),
                    monthZeroIndexed = mCal.get(Calendar.MONTH),
                    label = formatShort.format(Date(startMs)),
                    fullLabel = formatFull.format(Date(startMs)),
                    startTimestamp = startMs,
                    endTimestamp = endMs
                )
            )
        }
        list
    }

    var selectedMonthItem by remember { mutableStateOf(availableMonths.first()) }

    // 2. Drill-down Filters
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var selectedNetwork by remember { mutableStateOf<CardNetwork?>(null) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedTypeFilter by remember { mutableStateOf(AnalyticsTypeFilter.ALL) }
    var selectedMonthIndex by remember { mutableStateOf<Int?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val activeCards = remember(cards) { cards.filter { !it.isArchived } }
    val availableNetworks = remember(activeCards) { activeCards.map { it.network }.distinct() }
    val cardMap = remember(cards) { cards.associateBy { it.id } }
    val bankMap = remember(financialRecords) { financialRecords.associateBy { it.id } }

    // Determine current range timestamps
    val (rangeStartTimestamp, rangeEndTimestamp) = remember(selectedPeriodTab, selectedMonthItem) {
        val currentTime = System.currentTimeMillis()
        when (selectedPeriodTab) {
            AnalyticsPeriodTab.MONTH -> Pair(selectedMonthItem.startTimestamp, selectedMonthItem.endTimestamp)
            AnalyticsPeriodTab.CYCLE -> Pair(0L, Long.MAX_VALUE) // Gated by cycle logic per card
            AnalyticsPeriodTab.THREE_MONTHS -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = currentTime
                    add(Calendar.MONTH, -3)
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                Pair(cal.timeInMillis, currentTime)
            }
            AnalyticsPeriodTab.SIX_MONTHS -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = currentTime
                    add(Calendar.MONTH, -6)
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                Pair(cal.timeInMillis, currentTime)
            }
            AnalyticsPeriodTab.ALL_TIME -> Pair(0L, Long.MAX_VALUE)
        }
    }

    // Filter transactions
    val filteredTransactions = remember(
        transactions, selectedPeriodTab, rangeStartTimestamp, rangeEndTimestamp,
        selectedCardId, selectedNetwork, selectedCategoryId, selectedTypeFilter, cardMap
    ) {
        transactions.filter { tx ->
            val matchesDate = if (selectedPeriodTab == AnalyticsPeriodTab.CYCLE) {
                // If filtering by current billing cycle, transaction is unbilled (not linked to closed statement)
                tx.statementId.isNullOrBlank()
            } else {
                tx.transactionDate in rangeStartTimestamp until rangeEndTimestamp
            }
            val matchesCard = selectedCardId == null || tx.cardId == selectedCardId
            val card = cardMap[tx.cardId]
            val matchesNetwork = selectedNetwork == null || card?.network == selectedNetwork
            val matchesCategory = selectedCategoryId == null || tx.categoryId == selectedCategoryId
            val matchesType = when (selectedTypeFilter) {
                AnalyticsTypeFilter.ALL -> true
                AnalyticsTypeFilter.PURCHASES -> tx.transactionType == TransactionType.PURCHASE
                AnalyticsTypeFilter.PAYMENTS -> tx.transactionType == TransactionType.PAYMENT
                AnalyticsTypeFilter.REFUNDS -> tx.transactionType in listOf(TransactionType.REFUND, TransactionType.REVERSAL, TransactionType.CASHBACK)
                AnalyticsTypeFilter.EMIS -> tx.transactionType == TransactionType.EMI_INSTALLMENT
                AnalyticsTypeFilter.FEES -> tx.transactionType in listOf(
                    TransactionType.ANNUAL_FEE, TransactionType.CARD_FEE, TransactionType.INTEREST_CHARGE
                )
            }
            matchesDate && matchesCard && matchesNetwork && matchesCategory && matchesType
        }
    }

    // Filter payments
    val filteredPayments = remember(
        payments, selectedPeriodTab, rangeStartTimestamp, rangeEndTimestamp,
        selectedCardId, selectedNetwork, selectedTypeFilter, selectedCategoryId, cardMap
    ) {
        if (selectedCategoryId != null) {
            emptyList()
        } else if (selectedTypeFilter != AnalyticsTypeFilter.ALL && selectedTypeFilter != AnalyticsTypeFilter.PAYMENTS) {
            emptyList()
        } else {
            payments.filter { pay ->
                val matchesDate = if (selectedPeriodTab == AnalyticsPeriodTab.CYCLE) {
                    pay.statementId.isNullOrBlank()
                } else {
                    pay.paymentDate in rangeStartTimestamp until rangeEndTimestamp
                }
                val matchesCard = selectedCardId == null || pay.cardId == selectedCardId
                val card = cardMap[pay.cardId]
                val matchesNetwork = selectedNetwork == null || card?.network == selectedNetwork
                matchesDate && matchesCard && matchesNetwork
            }
        }
    }

    // Purchase calculations (strictly excludes card bill payments to prevent double-counting)
    val purchaseTransactions = remember(filteredTransactions) {
        filteredTransactions.filter {
            it.transactionType == TransactionType.PURCHASE && (it.emiId.isNullOrBlank() || it.transactionType == TransactionType.EMI_INSTALLMENT)
        }
    }
    val totalDirectPurchasesMinor = remember(purchaseTransactions) {
        purchaseTransactions.sumOf { it.amountMinor }
    }

    val totalEmisMinor = remember(filteredTransactions) {
        filteredTransactions.filter { it.transactionType == TransactionType.EMI_INSTALLMENT }.sumOf { it.amountMinor }
    }

    val totalFeesMinor = remember(filteredTransactions) {
        filteredTransactions.filter {
            it.transactionType in listOf(TransactionType.ANNUAL_FEE, TransactionType.CARD_FEE, TransactionType.INTEREST_CHARGE)
        }.sumOf { it.amountMinor }
    }

    val totalRefundsMinor = remember(filteredTransactions) {
        filteredTransactions.filter {
            it.transactionType in listOf(TransactionType.REFUND, TransactionType.REVERSAL, TransactionType.CASHBACK)
        }.sumOf { it.amountMinor }
    }

    // Net Outflows = Gross Purchases + EMIs + Fees - Refunds
    val grossSpendingMinor = totalDirectPurchasesMinor + totalEmisMinor + totalFeesMinor
    val netSpendingMinor = (grossSpendingMinor - totalRefundsMinor).coerceAtLeast(0L)

    val totalPaymentsMadeMinor = remember(filteredPayments) {
        filteredPayments.filter { it.paymentStatus == PaymentStatus.COMPLETED }.sumOf { it.amountMinor }
    }

    // Merchant Breakdown
    val topMerchants = remember(filteredTransactions, netSpendingMinor) {
        val eligible = filteredTransactions.filter { it.transactionType.isExpense && !it.merchantName.isNullOrBlank() }
        val grouped = eligible.groupBy { it.merchantName.trim().ifBlank { it.description.trim() } }
        grouped.map { (name, txs) ->
            val sum = txs.sumOf { it.amountMinor }
            val count = txs.size
            val pct = if (netSpendingMinor > 0L) (sum.toFloat() / netSpendingMinor.toFloat()) * 100f else 0f
            MerchantSpendItem(
                merchantName = name,
                totalAmountMinor = sum,
                count = count,
                percentageOfPurchases = pct
            )
        }.sortedByDescending { it.totalAmountMinor }.take(5)
    }

    // Category Distribution
    val categoryTotals = remember(filteredTransactions, categories) {
        val relevantTxs = filteredTransactions.filter {
            it.transactionType.isExpense && (it.emiId.isNullOrBlank() || it.transactionType == TransactionType.EMI_INSTALLMENT)
        }
        val known = categories.map { cat ->
            val sum = relevantTxs.filter { it.categoryId == cat.id }.sumOf { it.amountMinor }
            Pair(cat, sum)
        }.filter { it.second > 0L }

        val uncategorizedSum = relevantTxs
            .filter { categories.none { cat -> cat.id == it.categoryId } }
            .sumOf { it.amountMinor }

        (if (uncategorizedSum > 0L) {
            val uncategorizedCat = Category(id = "cat_uncategorized", name = "General / Other", iconKey = "Receipt", colorHex = "#64748B")
            known + Pair(uncategorizedCat, uncategorizedSum)
        } else {
            known
        }).sortedByDescending { it.second }
    }

    // Spending by Card breakdown
    val cardTotals = remember(filteredTransactions, activeCards, netSpendingMinor) {
        activeCards.map { card ->
            val cardTxs = filteredTransactions.filter {
                it.cardId == card.id && it.transactionType.isExpense &&
                        (it.emiId.isNullOrBlank() || it.transactionType == TransactionType.EMI_INSTALLMENT)
            }
            val sum = cardTxs.sumOf { it.amountMinor }
            Triple(card, sum, cardTxs.size)
        }.filter { it.second > 0L }.sortedByDescending { it.second }
    }

    // Monthly historical comparison data points (past 6 months)
    val monthlyDataPoints = remember(transactions, payments, selectedCardId, selectedNetwork, selectedTypeFilter, cardMap) {
        val result = mutableListOf<MonthlyDataPoint>()
        val cal = Calendar.getInstance()
        val monthFormat = SimpleDateFormat("MMM", Locale.US)
        val keyFormat = SimpleDateFormat("yyyy-MM", Locale.US)

        for (i in 5 downTo 0) {
            val monthCal = Calendar.getInstance().apply {
                timeInMillis = cal.timeInMillis
                add(Calendar.MONTH, -i)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startMs = monthCal.timeInMillis
            val endCal = (monthCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            val endMs = endCal.timeInMillis

            val mOutflow = transactions.filter { tx ->
                val inDate = tx.transactionDate in startMs until endMs
                val matchesCard = selectedCardId == null || tx.cardId == selectedCardId
                val matchesNetwork = selectedNetwork == null || cardMap[tx.cardId]?.network == selectedNetwork
                val matchesType = tx.transactionType.isExpense && (tx.emiId.isNullOrBlank() || tx.transactionType == TransactionType.EMI_INSTALLMENT)
                inDate && matchesCard && matchesNetwork && matchesType
            }.sumOf { it.amountMinor }

            val mInflow = payments.filter { pay ->
                val inDate = pay.paymentDate in startMs until endMs
                val matchesCard = selectedCardId == null || pay.cardId == selectedCardId
                val matchesNetwork = selectedNetwork == null || cardMap[pay.cardId]?.network == selectedNetwork
                inDate && matchesCard && matchesNetwork && pay.paymentStatus == PaymentStatus.COMPLETED
            }.sumOf { it.amountMinor }

            result.add(
                MonthlyDataPoint(
                    monthLabel = monthFormat.format(Date(startMs)),
                    yearMonthKey = keyFormat.format(Date(startMs)),
                    outflowMinor = mOutflow,
                    inflowMinor = mInflow
                )
            )
        }
        result
    }

    // Largest purchases in period
    val largestPurchases = remember(filteredTransactions) {
        filteredTransactions
            .filter { it.transactionType == TransactionType.PURCHASE }
            .sortedByDescending { it.amountMinor }
            .take(5)
    }

    // Upcoming Obligations Calendar List (Sorted by due days left)
    val upcomingObligations = remember(cardInfos) {
        cardInfos
            .filter { !it.card.isArchived && it.remainingStatementPayableMinor > 0L }
            .sortedWith(
                compareBy<CardBalanceInfo> { !it.billingCycleInfo.isOverdue }
                    .thenBy { it.billingCycleInfo.nextDueDaysLeft }
            )
    }

    // Active EMI Commitments
    val activeEmis = remember(emis) {
        emis.filter { it.status == EmiStatus.ACTIVE }
    }

    // Actionable Financial Insights
    val insights = remember(
        categoryTotals, cardTotals, netSpendingMinor, totalPaymentsMadeMinor,
        totalEmisMinor, totalFeesMinor, portfolio, activeEmis, upcomingObligations, cardInfos
    ) {
        val list = mutableListOf<FinancialInsight>()

        // 1. High Utilization Alert
        val highUtilCard = cardInfos.firstOrNull { it.creditUtilizationPercentage > 75f }
        if (highUtilCard != null) {
            list.add(
                FinancialInsight(
                    title = "High Utilization on ${highUtilCard.card.nickname}",
                    description = "Credit usage is at ${"%.1f".format(highUtilCard.creditUtilizationPercentage)}% (Limit: ${CurrencyFormatter.format(highUtilCard.card.creditLimitMinor, currency.symbol, currency.code)}). Settle balance to protect your credit score.",
                    icon = Icons.Default.Warning,
                    accentColor = Rose500,
                    tag = "High Alert",
                    actionText = "Settle Card",
                    actionRoute = Screen.AddPayment.createRoute(cardId = highUtilCard.card.id)
                )
            )
        }

        // 2. Approaching Payment Due Dates
        val urgentObligation = upcomingObligations.firstOrNull { it.billingCycleInfo.isOverdue || it.billingCycleInfo.nextDueDaysLeft in 0..5 }
        if (urgentObligation != null) {
            val isOverdue = urgentObligation.billingCycleInfo.isOverdue
            list.add(
                FinancialInsight(
                    title = if (isOverdue) "Overdue Bill: ${urgentObligation.card.nickname}" else "Due in ${urgentObligation.billingCycleInfo.nextDueDaysLeft} Days: ${urgentObligation.card.nickname}",
                    description = "${CurrencyFormatter.format(urgentObligation.remainingStatementPayableMinor, currency.symbol, currency.code)} due on ${urgentObligation.card.nickname} (•••• ${urgentObligation.card.lastFourDigits}). Pay before due date to avoid interest.",
                    icon = Icons.Default.Schedule,
                    accentColor = if (isOverdue) Rose500 else Amber500,
                    tag = if (isOverdue) "Immediate Action" else "Upcoming Bill",
                    actionText = "Pay Bill",
                    actionRoute = Screen.AddPayment.createRoute(cardId = urgentObligation.card.id)
                )
            )
        }

        // 3. Category Concentration
        if (categoryTotals.isNotEmpty() && netSpendingMinor > 0L) {
            val topCat = categoryTotals.first()
            val pct = ((topCat.second.toFloat() / netSpendingMinor.toFloat()) * 100f).toInt()
            if (pct >= 40) {
                list.add(
                    FinancialInsight(
                        title = "${topCat.first.name} Dominates Spending",
                        description = "${topCat.first.name} accounted for $pct% of your net purchases (${CurrencyFormatter.format(topCat.second, currency.symbol, currency.code)}).",
                        icon = CategoryVisuals.getCategoryIcon(topCat.first.iconKey),
                        accentColor = ElectricBlue,
                        tag = "Spending Lead"
                    )
                )
            }
        }

        // 4. Single Accounting Reconciliation
        val unbilledSwipesMinor = (portfolio.totalUnbilledTransactionsMinor - portfolio.totalMonthlyEmiCommitmentMinor).coerceAtLeast(0L)
        list.add(
            FinancialInsight(
                title = "Verified Financial Reconciliation",
                description = "Total Outstanding (${CurrencyFormatter.format(portfolio.totalEstimatedOutstandingMinor, currency.symbol, currency.code)}) = Billed (${CurrencyFormatter.format(portfolio.totalBilledStatementBalanceMinor, currency.symbol, currency.code)}) + Unbilled Swipes (${CurrencyFormatter.format(unbilledSwipesMinor, currency.symbol, currency.code)}) + Financed EMI Principal (${CurrencyFormatter.format(portfolio.totalRemainingEmiPrincipalMinor, currency.symbol, currency.code)}).",
                icon = Icons.Default.CheckCircle,
                accentColor = Emerald500,
                tag = "100% Reconciled"
            )
        )

        // 5. Active Financed EMIs
        if (activeEmis.isNotEmpty()) {
            list.add(
                FinancialInsight(
                    title = "${activeEmis.size} Active EMI Plan${if (activeEmis.size > 1) "s" else ""}",
                    description = "Monthly installment commitment: ${CurrencyFormatter.format(portfolio.totalMonthlyEmiCommitmentMinor, currency.symbol, currency.code)}. Remaining principal of ${CurrencyFormatter.format(portfolio.totalRemainingEmiPrincipalMinor, currency.symbol, currency.code)} blocks available credit until amortized.",
                    icon = Icons.Default.Payments,
                    accentColor = Indigo500,
                    tag = "EMI Commitments"
                )
            )
        }

        list
    }

    val activeFilterCount = (if (selectedPeriodTab != AnalyticsPeriodTab.MONTH) 1 else 0) +
            (if (selectedCardId != null) 1 else 0) +
            (if (selectedNetwork != null) 1 else 0) +
            (if (selectedCategoryId != null) 1 else 0) +
            (if (selectedTypeFilter != AnalyticsTypeFilter.ALL) 1 else 0)
    val isFilterActive = activeFilterCount > 0

    val activeCard = remember(cards, selectedCardId) { cards.find { it.id == selectedCardId } }
    val periodDisplayLabel = when (selectedPeriodTab) {
        AnalyticsPeriodTab.MONTH -> selectedMonthItem.fullLabel
        AnalyticsPeriodTab.CYCLE -> "Current Billing Cycle"
        AnalyticsPeriodTab.THREE_MONTHS -> "Last 3 Months"
        AnalyticsPeriodTab.SIX_MONTHS -> "Last 6 Months"
        AnalyticsPeriodTab.ALL_TIME -> "All Time"
    }

    // Kapture Insights Tabs & Period Pills State (matching Screenshots 2 & 3)
    var selectedInsightsTab by remember { mutableIntStateOf(0) } // 0: Overview, 1: Regular payments, 2: Where you spend
    var selectedPeriodPill by remember { mutableStateOf(InsightsPeriodPill.SEVEN_DAYS) }
    var showAskMeSheet by remember { mutableStateOf(false) }

    // Dynamic Range for Insights Period
    val (insightsRangeStart, insightsRangeEnd) = remember(selectedPeriodPill) {
        val cal = Calendar.getInstance()
        val endMs = cal.timeInMillis
        when (selectedPeriodPill) {
            InsightsPeriodPill.SEVEN_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -6)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, endMs)
            }
            InsightsPeriodPill.FOUR_WEEKS -> {
                cal.add(Calendar.DAY_OF_YEAR, -27)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, endMs)
            }
            InsightsPeriodPill.THREE_MONTHS -> {
                cal.add(Calendar.MONTH, -3)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, endMs)
            }
            InsightsPeriodPill.SIX_MONTHS -> {
                cal.add(Calendar.MONTH, -6)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, endMs)
            }
            InsightsPeriodPill.ONE_YEAR -> {
                cal.add(Calendar.YEAR, -1)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                Pair(cal.timeInMillis, endMs)
            }
        }
    }

    // Transactions in Insights Period
    val periodTransactions = remember(transactions, insightsRangeStart, insightsRangeEnd) {
        transactions.filter {
            it.transactionDate in insightsRangeStart..insightsRangeEnd &&
                    it.transactionType.isExpense &&
                    (it.emiId.isNullOrBlank() || it.transactionType == TransactionType.EMI_INSTALLMENT)
        }
    }

    val periodSpendMinor = remember(periodTransactions) {
        periodTransactions.sumOf { it.amountMinor }
    }

    // Trend points generation
    val trendDataPoints = remember(periodTransactions, selectedPeriodPill, insightsRangeStart, insightsRangeEnd) {
        when (selectedPeriodPill) {
            InsightsPeriodPill.SEVEN_DAYS -> {
                val cal = Calendar.getInstance().apply { timeInMillis = insightsRangeStart }
                val dayFormat = SimpleDateFormat("EEE", Locale.US)
                (0..6).map { i ->
                    val dayStart = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }.timeInMillis
                    val dayEnd = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i + 1) }.timeInMillis
                    val label = dayFormat.format(Date(dayStart))
                    val daySpend = periodTransactions.filter { it.transactionDate in dayStart until dayEnd }.sumOf { it.amountMinor }
                    Pair(label, daySpend)
                }
            }
            InsightsPeriodPill.FOUR_WEEKS -> {
                val cal = Calendar.getInstance(TimeZone.getDefault(), Locale.getDefault()).apply { timeInMillis = insightsRangeStart }
                (0..3).map { i ->
                    val wStartCal = (cal.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, i) }
                    val wStart = wStartCal.timeInMillis
                    val wEnd = (wStartCal.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, 1) }.timeInMillis
                    val label = "W${i + 1}"
                    val wSpend = periodTransactions.filter { it.transactionDate in wStart until wEnd }.sumOf { it.amountMinor }
                    Pair(label, wSpend)
                }
            }
            InsightsPeriodPill.THREE_MONTHS, InsightsPeriodPill.SIX_MONTHS, InsightsPeriodPill.ONE_YEAR -> {
                val monthCount = if (selectedPeriodPill == InsightsPeriodPill.THREE_MONTHS) 3 else if (selectedPeriodPill == InsightsPeriodPill.SIX_MONTHS) 6 else 12
                val cal = Calendar.getInstance().apply { timeInMillis = insightsRangeStart }
                val monthFormat = SimpleDateFormat("MMM", Locale.US)
                (0 until monthCount).map { i ->
                    val mCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, i) }
                    val mStart = mCal.timeInMillis
                    val mEndCal = (mCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                    val mEnd = mEndCal.timeInMillis
                    val label = monthFormat.format(Date(mStart))
                    val mSpend = periodTransactions.filter { it.transactionDate in mStart until mEnd }.sumOf { it.amountMinor }
                    Pair(label, mSpend)
                }
            }
        }
    }

    // Highest day calculation
    val (highestDaySpendMinor, highestDayLabel) = remember(periodTransactions) {
        val groupedByDay = periodTransactions.groupBy {
            val c = Calendar.getInstance().apply {
                timeInMillis = it.transactionDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            c.timeInMillis
        }
        val maxEntry = groupedByDay.maxByOrNull { it.value.sumOf { tx -> tx.amountMinor } }
        if (maxEntry != null) {
            val sum = maxEntry.value.sumOf { tx -> tx.amountMinor }
            val label = SimpleDateFormat("EEE, d MMM", Locale.US).format(Date(maxEntry.key))
            Pair(sum, label)
        } else {
            Pair(0L, "—")
        }
    }

    // Weekdays vs Weekends average
    val (weekdaysAvgMinor, weekendsAvgMinor) = remember(periodTransactions, insightsRangeStart, insightsRangeEnd) {
        var weekdaysSum = 0L
        var weekdaysCount = 0
        var weekendsSum = 0L
        var weekendsCount = 0

        val cal = Calendar.getInstance().apply { timeInMillis = insightsRangeStart }
        while (cal.timeInMillis <= insightsRangeEnd) {
            val dayStart = cal.timeInMillis
            val nextDayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val dayEnd = nextDayCal.timeInMillis
            val daySpend = periodTransactions.filter { it.transactionDate in dayStart until dayEnd }.sumOf { it.amountMinor }

            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow in Calendar.MONDAY..Calendar.FRIDAY) {
                weekdaysSum += daySpend
                weekdaysCount++
            } else if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                weekendsSum += daySpend
                weekendsCount++
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val wAvg = if (weekdaysCount > 0) weekdaysSum / weekdaysCount else 0L
        val weAvg = if (weekendsCount > 0) weekendsSum / weekendsCount else 0L
        Pair(wAvg, weAvg)
    }

    // Category distribution for current insights period
    val insightsCategoryTotals = remember(periodTransactions, categories) {
        val known = categories.map { cat ->
            val sum = periodTransactions.filter { it.categoryId == cat.id }.sumOf { it.amountMinor }
            Pair(cat, sum)
        }.filter { it.second > 0L }

        val uncategorizedSum = periodTransactions
            .filter { categories.none { cat -> cat.id == it.categoryId } }
            .sumOf { it.amountMinor }

        (if (uncategorizedSum > 0L) {
            val uncategorizedCat = Category(id = "cat_uncategorized", name = "Other spending", iconKey = "Receipt", colorHex = "#965CFF")
            known + Pair(uncategorizedCat, uncategorizedSum)
        } else {
            known
        }).sortedByDescending { it.second }
    }

    val topTransactionsInPeriod = remember(periodTransactions) {
        periodTransactions.sortedByDescending { it.amountMinor }.take(8)
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Kapture Insights",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 24.sp
                                )
                            )
                            Text(
                                text = "Understand your spending clearly.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.5.sp
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // "Ask me" Robot Pill Button
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = KaptureLightPurple.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, KapturePrimaryPurple.copy(alpha = 0.35f)),
                                modifier = Modifier.clickable {
                                    AppHapticFeedback.performClick(view)
                                    showAskMeSheet = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Ask me",
                                        tint = KapturePrimaryPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Ask me",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = KapturePrimaryPurple,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                }
                            }

                            // Filter Button with Badge
                            IconButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    showFilterSheet = true
                                }
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (activeFilterCount > 0) {
                                            Badge(
                                                containerColor = KapturePrimaryPurple,
                                                contentColor = Color.White
                                            ) {
                                                Text("$activeFilterCount")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Filter Options",
                                        tint = if (isFilterActive) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Navigation Tabs: Overview, Regular payments, Where you spend
                    TabRow(
                        selectedTabIndex = selectedInsightsTab,
                        containerColor = Color.Transparent,
                        contentColor = KapturePrimaryPurple,
                        indicator = { tabPositions ->
                            TabRowDefaults.Indicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedInsightsTab]),
                                color = KapturePrimaryPurple,
                                height = 2.5.dp
                            )
                        },
                        divider = {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        }
                    ) {
                        val tabs = listOf("Overview", "Regular payments", "Where you spend")
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedInsightsTab == index,
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    selectedInsightsTab = index
                                },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (selectedInsightsTab == index) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selectedInsightsTab == index) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.5.sp
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedInsightsTab) {
                // ─────────────────────────────────────────────────────────────
                // TAB 0: OVERVIEW (Matching Screenshots 2 & 3)
                // ─────────────────────────────────────────────────────────────
                0 -> {
                    // Header text: "Your spending"
                    item {
                        Column {
                            Text(
                                text = "Your spending",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 20.sp
                                )
                            )
                            Text(
                                text = "See how much you spent and where it went.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }

                    // Period Selector Pills (7D, 4W, 3M, 6M, 1Y)
                    item {
                        InsightsPeriodSelector(
                            selectedPeriod = selectedPeriodPill,
                            onPeriodSelected = {
                                AppHapticFeedback.performClick(view)
                                selectedPeriodPill = it
                            }
                        )
                    }

                    // Card 1: "Your spending" with Trend Line Chart
                    item {
                        YourSpendingCard(
                            totalSpendMinor = periodSpendMinor,
                            periodSubtitle = selectedPeriodPill.subtitle,
                            highestDaySpendMinor = highestDaySpendMinor,
                            highestDayLabel = highestDayLabel,
                            trendPoints = trendDataPoints,
                            currencySymbol = currency.symbol,
                            currencyCode = currency.code
                        )
                    }

                    // Card 2: "Weekdays and weekends"
                    item {
                        WeekdaysWeekendsCard(
                            weekdaysAvgSpendMinor = weekdaysAvgMinor,
                            weekendsAvgSpendMinor = weekendsAvgMinor,
                            currencySymbol = currency.symbol,
                            currencyCode = currency.code
                        )
                    }

                    // Card 3: "Where your money went"
                    item {
                        WhereYourMoneyWentCard(
                            categoryTotals = insightsCategoryTotals,
                            totalPurchasesMinor = periodSpendMinor,
                            periodLabel = selectedPeriodPill.subtitle,
                            onSeeAllCategories = { selectedInsightsTab = 2 }
                        )
                    }

                    // Contextual note
                    item {
                        Text(
                            text = "• Some spending is still grouped together. As categories become more detailed, insights get sharper.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // Actionable Insights
                    if (insights.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Key Financial Alerts",
                                subtitle = "Observations from your active portfolio"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(insights) { insight ->
                                    InsightItemCard(
                                        insight = insight,
                                        onAction = { insight.actionRoute?.let { onNavigate?.invoke(it) } }
                                    )
                                }
                            }
                        }
                    }

                    // Portfolio Overview Hero Card (Total Limits, Utilized, Billed & Unbilled)
                    item {
                        PortfolioOverviewHeroCard(
                            portfolio = portfolio,
                            currencySymbol = currency.symbol,
                            currencyCode = currency.code,
                            onBilledClick = { onNavigate?.invoke(Screen.StatementList.createRoute()) },
                            onUnbilledClick = { onNavigate?.invoke(Screen.TransactionHistory.createRoute()) },
                            onCardsClick = { onNavigate?.invoke(Screen.MyCards.route) }
                        )
                    }
                }

                // ─────────────────────────────────────────────────────────────
                // TAB 1: REGULAR PAYMENTS (EMIs, Subscriptions, Due Dates)
                // ─────────────────────────────────────────────────────────────
                1 -> {
                    item {
                        SectionHeader(
                            title = "Regular Payments & Commitments",
                            subtitle = "Financed loans, recurring installments, and upcoming dues"
                        )
                    }

                    // Upcoming statement bills & due dates
                    if (upcomingObligations.isNotEmpty()) {
                        item {
                            Text(
                                text = "Upcoming Statement Bills (${upcomingObligations.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        items(upcomingObligations) { info ->
                            UpcomingObligationCard(
                                info = info,
                                currencySymbol = currency.symbol,
                                currencyCode = currency.code,
                                onSettle = { onNavigate?.invoke(Screen.AddPayment.createRoute(cardId = info.card.id)) }
                            )
                        }
                    }

                    // Active EMIs
                    if (activeEmis.isNotEmpty()) {
                        item {
                            Text(
                                text = "Active Financed EMIs (${activeEmis.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        items(activeEmis) { emi ->
                            val linkedCard = cardMap[emi.cardId]
                            EmiPlanItemCard(
                                emi = emi,
                                card = linkedCard,
                                currencySymbol = currency.symbol,
                                currencyCode = currency.code,
                                onClick = { onNavigate?.invoke(Screen.TransactionHistory.createRoute(cardId = emi.cardId)) }
                            )
                        }
                    }

                    // Recurring Subscriptions
                    if (recurringTransactions.isNotEmpty()) {
                        item {
                            Text(
                                text = "Active Subscriptions (${recurringTransactions.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        items(recurringTransactions) { rule ->
                            val linkedCard = cardMap[rule.cardId]
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigate?.invoke(Screen.RecurringTransactions.route) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(KaptureSecondaryPurple.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Repeat,
                                                contentDescription = null,
                                                tint = KaptureSecondaryPurple,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = rule.merchantName.ifBlank { rule.description },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${rule.frequency.displayName} • ${linkedCard?.nickname ?: "Any Card"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = CurrencyFormatter.format(rule.amountMinor, currency.symbol, currency.code),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (rule.isEnabled) KaptureTealSuccess.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = if (rule.isEnabled) "Active" else "Paused",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (rule.isEnabled) KaptureTealSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Best card recommendation
                    if (spendRecommendations.isNotEmpty()) {
                        val topRec = spendRecommendations.first()
                        item {
                            SectionHeader(
                                title = "Best Card to Use Today",
                                subtitle = "Maximized interest-free window based on billing cutoff rules"
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BestCardRecommendationCard(
                                recommendation = topRec,
                                currencySymbol = currency.symbol,
                                currencyCode = currency.code,
                                onCardClick = { onNavigate?.invoke(Screen.CardDetails.createRoute(topRec.cardBalanceInfo.card.id)) }
                            )
                        }
                    }

                    if (upcomingObligations.isEmpty() && activeEmis.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.Payments,
                                title = "No Regular Payments Detected",
                                description = "You have no active EMI commitments or unpaid bills due.",
                                actionButtonText = null,
                                onActionClick = {}
                            )
                        }
                    }
                }

                // ─────────────────────────────────────────────────────────────
                // TAB 2: WHERE YOU SPEND (Merchants, Cards & Categories)
                // ─────────────────────────────────────────────────────────────
                2 -> {
                    item {
                        SectionHeader(
                            title = "Where You Spend",
                            subtitle = "Highest volume merchants, categories and card spend"
                        )
                    }

                    // Top Merchants
                    if (topMerchants.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Top Spending Merchants",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Highest volume merchants in $periodDisplayLabel",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Storefront,
                                            contentDescription = null,
                                            tint = KapturePrimaryPurple,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    topMerchants.forEachIndexed { idx, m ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = CHART_PALETTE[idx % CHART_PALETTE.size].copy(alpha = 0.12f),
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "${idx + 1}",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = CHART_PALETTE[idx % CHART_PALETTE.size]
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = m.merchantName,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${m.count} swipe${if (m.count > 1) "s" else ""} • ${"%.1f".format(m.percentageOfPurchases)}% of purchases",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Text(
                                                text = CurrencyFormatter.format(m.totalAmountMinor, currency.symbol, currency.code),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (idx < topMerchants.size - 1) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(vertical = 2.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Spending by Category Donut Chart & List
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Spending by Category",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${categoryTotals.size} active categories in $periodDisplayLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.PieChart,
                                        contentDescription = null,
                                        tint = KapturePrimaryPurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                if (categoryTotals.isEmpty()) {
                                    Text(
                                        text = "No categorized transactions recorded for this period.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 24.dp)
                                    )
                                } else {
                                    CategoryDonutChart(
                                        categoryTotals = categoryTotals,
                                        totalPurchases = netSpendingMinor,
                                        currencySymbol = currency.symbol,
                                        currencyCode = currency.code
                                    )
                                }
                            }
                        }
                    }

                    // Spending by Card
                    if (cardTotals.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Spending by Credit Card",
                                subtitle = "Card share of total purchases in $periodDisplayLabel"
                            )
                        }

                        items(cardTotals) { (card, sum, txCount) ->
                            val percentage = if (netSpendingMinor > 0L) (sum.toFloat() / netSpendingMinor.toFloat()) * 100f else 0f
                            val cardColor = try {
                                Color(android.graphics.Color.parseColor(card.colorHex))
                            } catch (_: Exception) {
                                KapturePrimaryPurple
                            }
                            val avgMinor = if (txCount > 0) sum / txCount else sum

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, cardColor.copy(alpha = 0.25f)),
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigate?.invoke(Screen.CardDetails.createRoute(card.id)) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            OfficialBankLogo(
                                                bankName = card.bankName,
                                                cardName = card.nickname,
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = card.nickname,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${card.bankName} •••• ${card.lastFourDigits}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = CurrencyFormatter.format(sum, currency.symbol, currency.code),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = cardColor.copy(alpha = 0.15f)
                                            ) {
                                                Text(
                                                    text = "${"%.1f".format(percentage)}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = cardColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction = (percentage / 100f).coerceIn(0.01f, 1f))
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Brush.horizontalGradient(listOf(cardColor.copy(alpha = 0.7f), cardColor)))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$txCount transaction${if (txCount > 1) "s" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Avg ${CurrencyFormatter.format(avgMinor, currency.symbol, currency.code)} / swipe",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Billed vs Unbilled Analysis
                    if (cardInfos.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Billed vs Unbilled Analysis",
                                subtitle = "Current cycle charges and statement obligations by card"
                            )
                        }

                        items(cardInfos.filter { !it.card.isArchived }) { info ->
                            CardBilledUnbilledItem(
                                info = info,
                                currencySymbol = currency.symbol,
                                currencyCode = currency.code,
                                onViewStatements = { onNavigate?.invoke(Screen.StatementList.createRoute()) },
                                onViewUnbilled = { onNavigate?.invoke(Screen.TransactionHistory.createRoute(cardId = info.card.id)) }
                            )
                        }
                    }

                    // Top Transactions in Period
                    if (topTransactionsInPeriod.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Top Transactions in Period",
                                subtitle = "Largest purchases during $periodDisplayLabel"
                            )
                        }

                        items(topTransactionsInPeriod) { tx ->
                            val linkedCard = cardMap[tx.cardId]
                            val linkedBank = bankMap[tx.cardId]
                            val isBankTx = linkedBank != null || (linkedCard == null && tx.transactionType == TransactionType.TRANSFER)
                            val last4 = linkedBank?.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                            val accountLabel = linkedCard?.nickname
                                ?: linkedBank?.let { "${it.accountName}${if (last4.isNotBlank()) " ••$last4" else ""}" }
                                ?: if (isBankTx) "Bank Account" else tx.description

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                tonalElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigate?.invoke(Screen.TransactionDetails.createRoute(tx.id)) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(if (isBankTx) KaptureTealSuccess.copy(alpha = 0.12f) else KapturePrimaryPurple.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isBankTx) Icons.Default.AccountBalance else Icons.Default.Receipt,
                                                contentDescription = null,
                                                tint = if (isBankTx) KaptureTealSuccess else KapturePrimaryPurple,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = tx.merchantName.ifBlank { tx.description },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${SimpleDateFormat("d MMM", Locale.US).format(Date(tx.transactionDate))} • $accountLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Text(
                                        text = CurrencyFormatter.format(tx.amountMinor, currency.symbol, tx.currencyCode),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAskMeSheet) {
        val topCat = insightsCategoryTotals.firstOrNull()
        val topPct = if (periodSpendMinor > 0L && topCat != null) {
            ((topCat.second.toFloat() / periodSpendMinor.toFloat()) * 100f).toInt()
        } else 0
        val urgentBill = upcomingObligations.firstOrNull()?.let {
            "${CurrencyFormatter.format(it.remainingStatementPayableMinor, currency.symbol, currency.code)} due on ${it.card.nickname} (${if (it.billingCycleInfo.nextDueDaysLeft == 0) "Today" else "${it.billingCycleInfo.nextDueDaysLeft} days left"})"
        }
        val bestCard = spendRecommendations.firstOrNull()?.cardBalanceInfo?.card?.nickname

        AskMeAssistantBottomSheet(
            onDismiss = { showAskMeSheet = false },
            totalSpendingFormatted = CurrencyFormatter.format(periodSpendMinor, currency.symbol, currency.code),
            highestCategoryName = topCat?.first?.name ?: "All spending",
            highestCategoryPercentage = topPct,
            creditUtilizationPercentage = portfolio.overallCreditUtilization,
            urgentBillText = urgentBill,
            bestCardNickname = bestCard
        )
    }

    if (showFilterSheet) {
        ReportsFilterBottomSheet(
            selectedPeriodTab = selectedPeriodTab,
            onSelectPeriodTab = { selectedPeriodTab = it },
            selectedNetwork = selectedNetwork,
            onSelectNetwork = {
                selectedNetwork = it
                if (it != null && selectedCardId != null && activeCards.find { c -> c.id == selectedCardId }?.network != it) {
                    selectedCardId = null
                }
            },
            availableNetworks = availableNetworks,
            selectedCardId = selectedCardId,
            onSelectCardId = { selectedCardId = it },
            cards = activeCards,
            selectedTypeFilter = selectedTypeFilter,
            onSelectTypeFilter = { selectedTypeFilter = it },
            onResetAll = {
                selectedPeriodTab = AnalyticsPeriodTab.MONTH
                selectedCardId = null
                selectedNetwork = null
                selectedCategoryId = null
                selectedTypeFilter = AnalyticsTypeFilter.ALL
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

// ==========================================
// COMPONENT IMPLEMENTATIONS
// ==========================================

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp
            )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.5.sp
            )
        )
    }
}

/**
 * Concise Portfolio Overview Hero Card at the top of the Insights page.
 */
@Composable
private fun PortfolioOverviewHeroCard(
    portfolio: PortfolioSummary,
    currencySymbol: String,
    currencyCode: String,
    onBilledClick: () -> Unit,
    onUnbilledClick: () -> Unit,
    onCardsClick: () -> Unit
) {
    val util = portfolio.overallCreditUtilization
    val utilColor = when {
        util <= 30f -> Emerald500
        util <= 75f -> Amber500
        else -> Rose500
    }
    val utilBadgeText = when {
        util <= 30f -> "Safe (< 30%)"
        util <= 75f -> "Moderate (30-75%)"
        else -> "High (> 75%)"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Active Cards Badge + Utilization Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable(onClick = onCardsClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${portfolio.activeCardCount} Active Card${if (portfolio.activeCardCount > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = utilColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Utilization: ${"%.1f".format(util)}% • $utilBadgeText",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = utilColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Limit & Available Split
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL CREDIT LIMIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = CurrencyFormatter.format(portfolio.totalCreditLimitMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "AVAILABLE CREDIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = CurrencyFormatter.format(portfolio.totalAvailableCreditMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Emerald500
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Visual Utilization Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (util / 100f).coerceIn(0.01f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(utilColor.copy(alpha = 0.8f), utilColor)
                            )
                        )
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Billed Outstanding vs Unbilled Spending Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Billed Outstanding (Tap opens Statements)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBilledClick)
                        .padding(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Indigo500))
                        Text("Billed Outstanding", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = CurrencyFormatter.format(portfolio.totalBilledStatementBalanceMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("From generated statements ↗", style = MaterialTheme.typography.labelSmall, color = Indigo500, fontSize = 10.5.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Unbilled Spending (Tap opens Transactions)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onUnbilledClick)
                        .padding(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Amber500))
                        Text("Unbilled Spending", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = CurrencyFormatter.format(portfolio.totalUnbilledTransactionsMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("New cycle charges ↗", style = MaterialTheme.typography.labelSmall, color = Amber500, fontSize = 10.5.sp)
                }
            }
        }
    }
}

/**
 * Card Billed and Unbilled Analysis Breakdown Card.
 */
@Composable
private fun CardBilledUnbilledItem(
    info: CardBalanceInfo,
    currencySymbol: String,
    currencyCode: String,
    onViewStatements: () -> Unit,
    onViewUnbilled: () -> Unit
) {
    val card = info.card
    val cardColor = try {
        Color(android.graphics.Color.parseColor(card.colorHex))
    } catch (_: Exception) {
        ElectricBlue
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card Identity Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    OfficialBankLogo(bankName = card.bankName, cardName = card.nickname, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = card.nickname, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(text = "${card.bankName} •••• ${card.lastFourDigits}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "Stmt: ${card.statementDayOfMonth}th",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Two-box Billed vs Unbilled row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Billed box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onViewStatements)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("BILLED", style = MaterialTheme.typography.labelSmall, color = Indigo500, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Icon(Icons.Default.Receipt, contentDescription = null, tint = Indigo500, modifier = Modifier.size(13.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(info.billedStatementBalanceMinor, currencySymbol, currencyCode),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (info.remainingStatementPayableMinor > 0L) {
                            Text(
                                text = "Due: ${info.billingCycleInfo.nextDueDaysLeft}d left",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (info.billingCycleInfo.isOverdue) Rose500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.5.sp
                            )
                        } else {
                            Text("Fully Settled ✓", style = MaterialTheme.typography.labelSmall, color = Emerald500, fontSize = 10.5.sp)
                        }
                    }
                }

                // Unbilled box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onViewUnbilled)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("UNBILLED", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Amber500, modifier = Modifier.size(13.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(info.unbilledTransactionsMinor, currencySymbol, currencyCode),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text("New cycle swipes", style = MaterialTheme.typography.labelSmall, color = Amber500, fontSize = 10.5.sp)
                    }
                }
            }
        }
    }
}

/**
 * Practical Credit Utilization Section with modern, premium UI/UX.
 */
@Composable
private fun CreditUtilizationSection(
    portfolio: PortfolioSummary,
    cardInfos: List<CardBalanceInfo>,
    currencySymbol: String,
    currencyCode: String,
    onCardClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header: Title & Badged Card Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Credit Limits & Utilization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Monitor credit health & credit line distribution",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricBlue.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${cardInfos.size} Cards",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Portfolio Overview Card (Total Limit, Total Utilized, Available Credit + Overall Health Gauge)
            val overallUtil = portfolio.overallCreditUtilization
            val overallHealthColor = when {
                overallUtil <= 30f -> Emerald500
                overallUtil <= 75f -> Amber500
                else -> Rose500
            }
            val overallStatusLabel = when {
                overallUtil <= 30f -> "Safe · Healthy"
                overallUtil <= 75f -> "Caution · Moderate"
                else -> "High Utilization"
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "OVERALL PORTFOLIO RATIO",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${"%.1f".format(overallUtil)}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = overallHealthColor
                                )
                                Text(
                                    text = "utilized",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = overallHealthColor.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, overallHealthColor.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(overallHealthColor)
                                )
                                Text(
                                    text = overallStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = overallHealthColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Overall Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (overallUtil / 100f).coerceIn(0.01f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(overallHealthColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3 Metric Blocks: Total Limit, Total Spent, Available
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOTAL LIMIT",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = CurrencyFormatter.format(portfolio.totalCreditLimitMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "TOTAL SPENT",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = CurrencyFormatter.format(portfolio.totalEstimatedOutstandingMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "AVAILABLE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald500
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = CurrencyFormatter.format(portfolio.totalAvailableCreditMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Benchmark Legend Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Emerald500.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Emerald500))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Safe <30%", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Emerald500, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Amber500.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Amber500))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Caution 30-75%", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Amber500, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Rose500.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Rose500))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "High >75%", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Rose500, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card Breakdown List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cardInfos.forEach { info ->
                    val card = info.card
                    val util = info.creditUtilizationPercentage
                    val utilColor = when {
                        util <= 30f -> Emerald500
                        util <= 75f -> Amber500
                        else -> Rose500
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onCardClick(card.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Top Row: Bank Logo + Card Name & Digits + Utilization Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OfficialBankLogo(
                                        bankName = card.bankName,
                                        cardName = card.nickname,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = card.nickname.ifBlank { card.bankName },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            val lastDigits = card.lastFourDigits?.trim()
                                            if (!lastDigits.isNullOrBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Text(
                                                        text = "••$lastDigits",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (card.nickname.isNotBlank() && card.bankName.isNotBlank() &&
                                            !card.nickname.equals(card.bankName, ignoreCase = true) &&
                                            !card.nickname.startsWith(card.bankName, ignoreCase = true)
                                        ) {
                                            Text(
                                                text = card.bankName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = utilColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, utilColor.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(utilColor)
                                        )
                                        Text(
                                            text = "${"%.1f".format(util)}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = utilColor
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(3.5.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (util / 100f).coerceIn(0.01f, 1f))
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(3.5.dp))
                                        .background(utilColor)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Bottom Details: Utilized Balance & Credit Limit / Available
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Spent:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(info.estimatedCurrentBalanceMinor, currencySymbol, currencyCode),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Limit:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(card.creditLimitMinor, currencySymbol, currencyCode),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (info.availableCreditMinor > 0L) {
                                        Text(
                                            text = "(${CurrencyFormatter.format(info.availableCreditMinor, currencySymbol, currencyCode)} left)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald500,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Spending Analytics Summary Card for the chosen period.
 */
@Composable
private fun SpendingAnalyticsSummaryCard(
    periodLabel: String,
    grossSpendingMinor: Long,
    netSpendingMinor: Long,
    totalRefundsMinor: Long,
    transactionCount: Int,
    currencySymbol: String,
    currencyCode: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "PURCHASE SPENDING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
                    Text(text = periodLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "$transactionCount Purchases",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = CurrencyFormatter.format(netSpendingMinor, currencySymbol, currencyCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (totalRefundsMinor > 0L) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gross: ${CurrencyFormatter.format(grossSpendingMinor, currencySymbol, currencyCode)} minus ${CurrencyFormatter.format(totalRefundsMinor, currencySymbol, currencyCode)} in refunds/credits",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald500,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Upcoming Obligation Payment Card.
 */
@Composable
private fun UpcomingObligationCard(
    info: CardBalanceInfo,
    currencySymbol: String,
    currencyCode: String,
    onSettle: () -> Unit
) {
    val card = info.card
    val isOverdue = info.billingCycleInfo.isOverdue
    val daysLeft = info.billingCycleInfo.nextDueDaysLeft
    val statusColor = if (isOverdue) Rose500 else if (daysLeft <= 3) Amber500 else ElectricBlue
    val statusText = if (isOverdue) "Overdue!" else if (daysLeft == 0) "Due Today" else "Due in $daysLeft Days"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                OfficialBankLogo(bankName = card.bankName, cardName = card.nickname, modifier = Modifier.size(38.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = card.nickname, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Bill: ${CurrencyFormatter.format(info.remainingStatementPayableMinor, currencySymbol, currencyCode)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = statusColor)
                    Text(text = statusText, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onSettle,
                colors = ButtonDefaults.buttonColors(containerColor = statusColor),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Pay Bill", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * EMI Plan Item Card.
 */
@Composable
private fun EmiPlanItemCard(
    emi: CreditCardEmi,
    card: CreditCard?,
    currencySymbol: String,
    currencyCode: String,
    onClick: () -> Unit
) {
    val progressFrac = if (emi.tenureMonths > 0) {
        (emi.installmentsPaid.toFloat() / emi.tenureMonths.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (card != null) {
                        OfficialBankLogo(bankName = card.bankName, cardName = card.nickname, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column {
                        Text(text = emi.merchantOrTitle.ifBlank { "Financed EMI Plan" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(text = "${card?.nickname ?: "Card"} •••• ${card?.lastFourDigits ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currencySymbol, currencyCode)} / mo",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Principal: ${CurrencyFormatter.format(emi.remainingPrincipalMinor, currencySymbol, currencyCode)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progressFrac)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Indigo500)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "${emi.installmentsPaid} of ${emi.tenureMonths} installments paid",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                Text(
                    text = "${emi.remainingInstallments} remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = Indigo500,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

/**
 * Smart Card Recommendation Card (Best Card to Use Today).
 */
@Composable
private fun BestCardRecommendationCard(
    recommendation: com.creditcardmanager.app.domain.calculation.CardSpendRecommendation,
    currencySymbol: String,
    currencyCode: String,
    onCardClick: () -> Unit
) {
    val info = recommendation.cardBalanceInfo
    val card = info.card

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OfficialBankLogo(bankName = card.bankName, cardName = card.nickname, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = card.nickname, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(text = "${card.bankName} •••• ${card.lastFourDigits}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary) {
                    Text(
                        text = "#1 RECOMMENDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rationale badge
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Text(
                        text = recommendation.recommendationReason,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Available: ${CurrencyFormatter.format(info.availableCreditMinor, currencySymbol, currencyCode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Statement on ${card.statementDayOfMonth}th",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Actionable Insight Carousel Item Card.
 */
@Composable
private fun InsightItemCard(
    insight: FinancialInsight,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, insight.accentColor.copy(alpha = 0.25f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .width(290.dp)
            .height(160.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = insight.accentColor.copy(alpha = 0.12f), modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = insight.icon, contentDescription = null, tint = insight.accentColor, modifier = Modifier.size(17.dp))
                    }
                }
                Surface(shape = RoundedCornerShape(6.dp), color = insight.accentColor.copy(alpha = 0.10f)) {
                    Text(
                        text = insight.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = insight.accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = insight.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = insight.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }

            if (insight.actionText != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "${insight.actionText} →",
                        style = MaterialTheme.typography.labelSmall,
                        color = insight.accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onAction)
                    )
                }
            }
        }
    }
}

/**
 * Filter Pill for active filter chips.
 */
@Composable
private fun FilterPill(
    text: String,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElectricBlue.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = ElectricBlue, fontWeight = FontWeight.SemiBold)
            Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = ElectricBlue, modifier = Modifier.size(12.dp).clickable { onRemove() })
        }
    }
}

/**
 * Interactive Dual-Bar Comparative Chart (Outflow vs Inflow).
 */
@Composable
private fun InteractiveDualBarChart(
    dataPoints: List<MonthlyDataPoint>,
    selectedIndex: Int?,
    onSelectIndex: (Int?) -> Unit,
    currencySymbol: String,
    currencyCode: String
) {
    val maxVal = remember(dataPoints) {
        dataPoints.maxOfOrNull { Math.max(it.outflowMinor, it.inflowMinor) }?.coerceAtLeast(1L) ?: 1L
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = selectedIndex != null && selectedIndex in dataPoints.indices,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            selectedIndex?.let { idx ->
                val p = dataPoints[idx]
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${p.monthLabel} Detail", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Spent: ${CurrencyFormatter.format(p.outflowMinor, currencySymbol, currencyCode)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Rose500)
                            Text("Repaid: ${CurrencyFormatter.format(p.inflowMinor, currencySymbol, currencyCode)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Emerald500)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            dataPoints.forEachIndexed { index, point ->
                val isSelected = selectedIndex == index
                val outflowFrac = (point.outflowMinor.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
                val inflowFrac = (point.inflowMinor.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else Color.Transparent)
                        .clickable { onSelectIndex(if (isSelected) null else index) }
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight(fraction = outflowFrac)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(Rose500)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight(fraction = inflowFrac)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(Emerald500)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = point.monthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Category Donut Chart & Ranked List.
 */
@Composable
fun CategoryDonutChart(
    categoryTotals: List<Pair<Category, Long>>,
    totalPurchases: Long,
    currencySymbol: String,
    currencyCode: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "donutChartAnim"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(170.dp)) {
                val strokeWidth = 24.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2f
                val centerOffset = Offset(size.width / 2f, size.height / 2f)

                var currentAngle = -90f

                categoryTotals.forEachIndexed { index, (_, sum) ->
                    val color = CHART_PALETTE[index % CHART_PALETTE.size]
                    val sweep = if (totalPurchases > 0L) {
                        (sum.toFloat() / totalPurchases.toFloat()) * 360f * animatedProgress
                    } else 0f

                    if (sweep > 0.5f) {
                        drawArc(
                            color = color,
                            startAngle = currentAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        currentAngle += sweep
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "TOTAL SPENT", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Text(text = CurrencyFormatter.format(totalPurchases, currencySymbol, currencyCode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Ranked Category List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categoryTotals.forEachIndexed { index, (cat, sum) ->
                val color = CHART_PALETTE[index % CHART_PALETTE.size]
                val percentage = if (totalPurchases > 0L) (sum.toFloat() / totalPurchases.toFloat()) * 100f else 0f

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                CategoryVisuals.CategoryIconBadge(
                                    iconKey = cat.iconKey,
                                    categoryName = cat.name,
                                    categoryId = cat.id,
                                    colorHex = cat.colorHex,
                                    size = 30.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = cat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "${"%.1f".format(percentage)}% of total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(text = CurrencyFormatter.format(sum, currencySymbol, currencyCode), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = (percentage / 100f).coerceIn(0.01f, 1f))
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(color)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Filter Bottom Sheet for deep multi-dimensional drilling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportsFilterBottomSheet(
    selectedPeriodTab: AnalyticsPeriodTab,
    onSelectPeriodTab: (AnalyticsPeriodTab) -> Unit,
    selectedNetwork: CardNetwork?,
    onSelectNetwork: (CardNetwork?) -> Unit,
    availableNetworks: List<CardNetwork>,
    selectedCardId: String?,
    onSelectCardId: (String?) -> Unit,
    cards: List<CreditCard>,
    selectedTypeFilter: AnalyticsTypeFilter,
    onSelectTypeFilter: (AnalyticsTypeFilter) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    Text(text = "Insights & Analytics Filters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onResetAll) {
                    Text("Reset All", color = Rose500, fontWeight = FontWeight.Bold)
                }
            }

            // Card selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Credit Card Account", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selectedCardId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { onSelectCardId(null) }
                    ) {
                        Text(text = "All Cards", color = if (selectedCardId == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                    }
                    cards.forEach { c ->
                        val isSel = selectedCardId == c.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onSelectCardId(c.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OfficialBankLogo(
                                    bankName = c.bankName,
                                    cardName = c.nickname,
                                    modifier = Modifier.size(16.dp),
                                    useContainer = false
                                )
                                val last4 = if (!c.lastFourDigits.isNullOrBlank()) " •••• ${c.lastFourDigits}" else ""
                                Text(
                                    text = "${c.nickname.ifBlank { c.bankName }}$last4",
                                    color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Transaction Type selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Activity Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalyticsTypeFilter.values().forEach { tf ->
                        val isSel = selectedTypeFilter == tf
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onSelectTypeFilter(tf) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(imageVector = tf.icon, contentDescription = null, tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Text(text = tf.label, color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("Apply & View Analytics", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
