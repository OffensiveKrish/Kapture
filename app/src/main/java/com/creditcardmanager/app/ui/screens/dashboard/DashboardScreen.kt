package com.creditcardmanager.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Purple500
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sync
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.text.style.TextAlign
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.creditcardmanager.app.data.auth.GoogleUserProfile
import com.creditcardmanager.app.data.sync.SyncStatus
import com.creditcardmanager.app.domain.model.CreditCard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import android.widget.Toast
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.UnifiedEntryType
import com.creditcardmanager.app.domain.model.EmiStatus
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.HorizontalDivider
import com.creditcardmanager.app.ui.viewmodel.AppViewModel.SettleOption
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CardSortOption
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.InterestFreeEngine
import com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.UnifiedTransactionItem
import com.creditcardmanager.app.ui.components.CardVisual
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.GoogleAccountAvatar
import com.creditcardmanager.app.ui.components.MerchantBrandAssets
import com.creditcardmanager.app.ui.components.MetricTile
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import androidx.compose.material.icons.filled.Star
import com.creditcardmanager.app.ui.components.UtilizationProgressBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.KaptureSecondaryPurple
import com.creditcardmanager.app.ui.theme.KaptureLightPurple
import com.creditcardmanager.app.ui.theme.KaptureTealSuccess
import com.creditcardmanager.app.ui.theme.KaptureAmberWarning
import com.creditcardmanager.app.ui.screens.reports.SpendingTrendLineChart
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val portfolio by viewModel.portfolioSummary.collectAsState()
    val cardInfos by viewModel.cardBalanceInfos.collectAsState()
    val unifiedTransactions by viewModel.unifiedTransactions.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val localUserName by viewModel.localUserName.collectAsState()
    val syncInfo by viewModel.syncInfo.collectAsState()
    val pendingTxs by viewModel.pendingDetectedTransactions.collectAsState()
    val detectedStmts by viewModel.detectedStatements.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()
    val isCreditCardTxEnabled by viewModel.isCreditCardTxDetectionEnabled.collectAsState()
    val isBankAccountTxEnabled by viewModel.isBankAccountTxDetectionEnabled.collectAsState()
    val categories by viewModel.categories.collectAsState()

    val selectedSpendRecommendationDate by viewModel.selectedSpendRecommendationDate.collectAsState()
    val cardSpendRecommendations by viewModel.cardSpendRecommendations.collectAsState()
    val isPersonalFinanceEnabled by viewModel.isPersonalFinanceEnabled.collectAsState()
    val isFinancialVaultEnabled by viewModel.isFinancialVaultEnabled.collectAsState()
    val vaultDocuments by viewModel.vaultDocuments.collectAsState()
    val partnerRecoveryProfile by viewModel.partnerRecoveryProfile.collectAsState()
    val urgentVaultCount = remember(vaultDocuments) {
        vaultDocuments.count { doc ->
            val exp = doc.getExpiryStatus()
            exp != null && exp.isUrgent
        }
    }
    val netWorthSummary by viewModel.netWorthSummary.collectAsState()
    val hideAmounts by viewModel.hideAmountsMode.collectAsState()

    val activeCardInfos = remember(cardInfos) {
        InterestFreeEngine.sortCards(
            cardInfos.filter { !it.card.isArchived },
            CardSortOption.LONGEST_GRACE_PERIOD
        )
    }

    val selectedCardFilterId: String? = null
    val displayedCardInfos = activeCardInfos

    val orderedSpendRecommendations = remember(cardSpendRecommendations, activeCardInfos, selectedSpendRecommendationDate, statements) {
        if (cardSpendRecommendations.isNotEmpty()) {
            cardSpendRecommendations
        } else {
            val zoneKolkata = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.ZONE_KOLKATA
            val ts = BillingCycleEngine.toStartOfDayMillis(selectedSpendRecommendationDate, zoneKolkata)
            SpendOptimizerEngine.getRecommendationsForDate(
                cardInfos = activeCardInfos,
                purchaseDateMs = ts,
                existingStatements = statements,
                zoneId = zoneKolkata
            )
        }
    }

    val displayedRecommendations = orderedSpendRecommendations

    val showTips = com.creditcardmanager.app.ui.theme.LocalShowTips.current

    val upcomingDueCard = remember(displayedCardInfos) {
        displayedCardInfos
            .filter { !it.billingCycleInfo.isOverdue && it.remainingStatementPayableMinor > 0L && it.estimatedCurrentBalanceMinor > 0L && (it.billingCycleInfo.isNextDueToday || it.billingCycleInfo.nextDueDaysLeft >= 0) }
            .minByOrNull { it.billingCycleInfo.nextDueDaysLeft }
    }

    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsState()
    val notificationCount = unreadNotificationCount

    val totalPendingInboxCount by viewModel.totalPendingInboxCount.collectAsState()
    val inboxCount = totalPendingInboxCount

    val isHomeOnboardingDismissed by viewModel.isHomeOnboardingDismissed.collectAsState()
    val homeOnboardingStep by viewModel.homeOnboardingStep.collectAsState()
    val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState()

    val listState = rememberLazyListState()
    var showSettleSheet by remember { mutableStateOf(false) }
    var showPersonalFinanceDisabledDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val isTrackingActive = remember(context) {
        androidx.core.app.NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }

    val now = System.currentTimeMillis()
    val startOfToday = remember(now) {
        Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val startOf7DaysAgo = remember(now) {
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -6)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val hasBankAccounts = remember(financialRecords) {
        financialRecords.any { it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT && !it.isArchived }
    }

    val todayExpenses = remember(unifiedTransactions, startOfToday) {
        unifiedTransactions.filter {
            it.date in startOfToday..now &&
            it.entryType != UnifiedEntryType.PAYMENT &&
            it.entryType != UnifiedEntryType.REFUND &&
            !it.isCredit
        }
    }
    val todaySpendMinor = remember(todayExpenses) { todayExpenses.sumOf { it.amountMinor } }
    val todayCount = todayExpenses.size

    val last7DaysExpenses = remember(unifiedTransactions, startOf7DaysAgo) {
        unifiedTransactions.filter {
            it.date in startOf7DaysAgo..now &&
            it.entryType != UnifiedEntryType.PAYMENT &&
            it.entryType != UnifiedEntryType.REFUND &&
            !it.isCredit
        }
    }
    val last7DaysSpendMinor = remember(last7DaysExpenses) { last7DaysExpenses.sumOf { it.amountMinor } }
    val last7DaysCount = last7DaysExpenses.size

    // 7-day spending trend data points
    val weeklyTrendPoints = remember(last7DaysExpenses, startOf7DaysAgo) {
        val cal = Calendar.getInstance().apply { timeInMillis = startOf7DaysAgo }
        val dayFormat = SimpleDateFormat("EEE", Locale.US)
        (0..6).map { i ->
            val dayStart = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }.timeInMillis
            val dayEnd = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i + 1) }.timeInMillis
            val label = dayFormat.format(Date(dayStart))
            val daySpend = last7DaysExpenses.filter { it.date in dayStart until dayEnd }.sumOf { it.amountMinor }
            Pair(label, daySpend)
        }
    }

    // Top Category in last 7 days
    val topCategoryInfo = remember(last7DaysExpenses, categories, last7DaysSpendMinor) {
        val grouped = last7DaysExpenses.groupBy { it.categoryId }
        val maxEntry = grouped.maxByOrNull { it.value.sumOf { tx -> tx.amountMinor } }
        if (maxEntry != null && last7DaysSpendMinor > 0L) {
            val cat = categories.find { it.id == maxEntry.key }
            val catName = cat?.name ?: "Other spending"
            val sum = maxEntry.value.sumOf { it.amountMinor }
            val pct = ((sum.toFloat() / last7DaysSpendMinor.toFloat()) * 100f).toInt()
            Triple(catName, sum, pct)
        } else {
            null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeDashboardHeader(
                userProfile = userProfile,
                localUserName = localUserName,
                syncStatus = syncInfo.status,
                inboxCount = inboxCount,
                notificationCount = notificationCount,
                onProfileClick = { onNavigate(Screen.Profile.route) },
                onInboxClick = { onNavigate(Screen.UnifiedInbox.route) },
                onNotificationsClick = { onNavigate(Screen.NotificationsCenter.route) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.AddTransaction.createRoute()) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Current Date & Automatic Tracking Status Card (Section 4)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = KapturePrimaryPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = SimpleDateFormat("EEEE, d MMMM", Locale.US).format(Date()),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }

                        // Automatic tracking status badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isTrackingActive) KaptureTealSuccess.copy(alpha = 0.15f) else Color(0xFFD97706).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (isTrackingActive) KaptureTealSuccess.copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.55f)),
                            modifier = Modifier.clickable {
                                if (!isTrackingActive) onNavigate(Screen.AutoTrackTransactions.route)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isTrackingActive) Color(0xFF34D399) else Color(0xFFFBBF24))
                                )
                                Text(
                                    text = if (isTrackingActive) "✓ Auto-tracking On" else "Permission needed",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTrackingActive) Color(0xFF34D399) else Color(0xFFFBBF24),
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Guided Setup Journey (First-Time Users) OR Personalized Recommendations
            if (!isHomeOnboardingDismissed && !isOnboardingCompleted) {
                item {
                    HomeOnboardingJourneyCard(
                        currentStep = homeOnboardingStep,
                        onStepChange = { step -> viewModel.setHomeOnboardingStep(step) },
                        onSkipOnboarding = { viewModel.setHomeOnboardingDismissed(true) },
                        onNavigate = onNavigate,
                        viewModel = viewModel
                    )
                }
            } else {
                item {
                    HomeRecommendationsSection(
                        viewModel = viewModel,
                        onNavigate = onNavigate,
                        onStartAccountDiscovery = {
                            viewModel.setHomeOnboardingDismissed(false)
                            viewModel.setHomeOnboardingStep(1)
                        },
                        onStartHistoricalScan = {
                            viewModel.setHomeOnboardingDismissed(false)
                            viewModel.setHomeOnboardingStep(2)
                        }
                    )
                }
            }

            // 3. Financial Accounts Empty State Card (when no cards added yet)
            if (activeCardInfos.isEmpty()) {
                item {
                    ImprovedCreditCardEmptyCard(
                        hasCards = activeCardInfos.isNotEmpty(),
                        hasBankAccounts = hasBankAccounts,
                        isCreditCardEnabled = isCreditCardTxEnabled,
                        isBankAccountEnabled = isBankAccountTxEnabled,
                        onDiscoverAccounts = {
                            onNavigate(Screen.FinancialAccountDetection.route)
                        },
                        onAddFinancialDetails = {
                            onNavigate(Screen.FinancialDetails.route)
                        },
                        onAddCardManually = {
                            onNavigate(Screen.FinancialDetails.route)
                        }
                    )
                }
            }

            if (activeCardInfos.isNotEmpty()) {
                // =========================================================================
                // 4. ACTION REQUIRED / HIGH-PRIORITY ATTENTION STRIP
                // =========================================================================
                // Overdue Statement Balances (Highest Priority Alert)
                if (portfolio.overdueStatementBalanceMinor > 0L) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Rose500.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Rose500.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Rose500.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = Rose500, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Statement Overdue!",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Rose500
                                        )
                                        Text(
                                            text = "${CurrencyFormatter.format(portfolio.overdueStatementBalanceMinor, currency.symbol, currency.code)} overdue. Settle immediately to avoid finance charges.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onNavigate(Screen.StatementList.createRoute(filter = "OVERDUE")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Settle Now")
                                }
                            }
                        }
                    }
                }

                // Upcoming Payment Due Banner (Due in 0..7 Days)
                if (upcomingDueCard != null) {
                    val daysRemaining = upcomingDueCard.billingCycleInfo.nextDueDaysLeft
                    val isDueToday = upcomingDueCard.billingCycleInfo.isNextDueToday
                    val isUrgent = isDueToday || daysRemaining <= 3

                    if (isDueToday || daysRemaining in 0..7) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isUrgent) Rose500.copy(alpha = 0.12f) else Amber500.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isUrgent) Rose500.copy(alpha = 0.6f) else Amber500.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background((if (isUrgent) Rose500 else Amber500).copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = null,
                                                tint = if (isUrgent) Rose500 else Amber500,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isDueToday || daysRemaining == 0) "Bill Due Today!" else "Bill Due in $daysRemaining Day${if (daysRemaining > 1) "s" else ""}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUrgent) Rose500 else Amber500,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${upcomingDueCard.card.nickname} • ${CurrencyFormatter.format(upcomingDueCard.remainingStatementPayableMinor, currency.symbol, currency.code)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onNavigate(Screen.AddPayment.createRoute(cardId = upcomingDueCard.card.id)) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isUrgent) Rose500 else Amber500
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Pay Now")
                                    }
                                }
                            }
                        }
                    }
                }

                // Unified Financial Inbox Review Banner (Alerts Captured by SMS/Email)
                if (totalPendingInboxCount > 0) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ElectricBlue.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(ElectricBlue.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Mail, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$totalPendingInboxCount Financial Item${if (totalPendingInboxCount > 1) "s" else ""} in Inbox",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Review detected banking transactions & statements.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onNavigate(Screen.UnifiedInbox.route) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Review")
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 5. UNIFIED PORTFOLIO CREDIT COMMAND CENTER (HERO CARD)
                // =========================================================================
                item {
                    val totalOutstandingMinor = portfolio.totalEstimatedOutstandingMinor
                    val utilizationPercentage = portfolio.overallCreditUtilization
                    val availableCreditMinor = portfolio.totalAvailableCreditMinor
                    val totalLimitMinor = portfolio.totalCreditLimitMinor

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "PORTFOLIO USED CREDIT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = CurrencyFormatter.format(
                                            totalOutstandingMinor,
                                            currency.symbol,
                                            currency.code
                                        ),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (portfolio.totalBilledStatementBalanceMinor > 0L) {
                                    Button(
                                        onClick = { showSettleSheet = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Settle Bill",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Utilization Progress Bar
                            UtilizationProgressBar(
                                utilizationPercentage = utilizationPercentage
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Limits row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Available Limit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(
                                            availableCreditMinor,
                                            currency.symbol,
                                            currency.code
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald500
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Total Credit Limit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(
                                            totalLimitMinor,
                                            currency.symbol,
                                            currency.code
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Consolidated Debt Breakdown Strip: Billed, Unbilled, EMIs
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 1. Billed Dues
                                val hasBilledDues = portfolio.totalBilledStatementBalanceMinor > 0L
                                val billedColor = if (hasBilledDues) ElectricBlue else Emerald500
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = billedColor.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, billedColor.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigate(Screen.StatementList.createRoute(filter = "OUTSTANDING")) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 9.dp, vertical = 9.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(billedColor.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                                    contentDescription = null,
                                                    tint = billedColor,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                            Text(
                                                text = "Billed",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = CurrencyFormatter.format(portfolio.totalBilledStatementBalanceMinor, currency.symbol, currency.code),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                letterSpacing = (-0.2).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = billedColor.copy(alpha = 0.12f),
                                            modifier = Modifier.wrapContentWidth()
                                        ) {
                                            Text(
                                                text = if (hasBilledDues) "Unpaid Bills" else "All Paid",
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = billedColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // 2. Unbilled Spends
                                val unbilledColor = Amber500
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = unbilledColor.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, unbilledColor.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigate(Screen.TransactionHistory.createRoute()) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 9.dp, vertical = 9.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(unbilledColor.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Payments,
                                                    contentDescription = null,
                                                    tint = unbilledColor,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                            Text(
                                                text = "Unbilled",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = CurrencyFormatter.format(portfolio.totalUnbilledTransactionsMinor, currency.symbol, currency.code),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                letterSpacing = (-0.2).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = unbilledColor.copy(alpha = 0.12f),
                                            modifier = Modifier.wrapContentWidth()
                                        ) {
                                            Text(
                                                text = "Current Cycle",
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = unbilledColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // 3. Active EMIs
                                val emiPrincipal = portfolio.totalRemainingEmiPrincipalMinor
                                val hasActiveEmis = emiPrincipal > 0L
                                val emiColor = if (hasActiveEmis) Indigo500 else Emerald500
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = emiColor.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, emiColor.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigate(Screen.EmiList.createRoute()) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 9.dp, vertical = 9.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(emiColor.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (hasActiveEmis) Icons.Default.CreditCard else Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = emiColor,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                            Text(
                                                text = "EMIs",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = CurrencyFormatter.format(emiPrincipal, currency.symbol, currency.code),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                letterSpacing = (-0.2).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = emiColor.copy(alpha = 0.12f),
                                            modifier = Modifier.wrapContentWidth()
                                        ) {
                                            Text(
                                                text = if (hasActiveEmis) "Financed" else "All Clear",
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = emiColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 6. ESSENTIAL QUICK SHORTCUTS (4 Core Utility Actions - Clean Single Row)
                // =========================================================================
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuickActionButton(
                                icon = Icons.Default.Add,
                                label = "Add Spend",
                                accentColor = KapturePrimaryPurple,
                                onClick = { onNavigate(Screen.AddTransaction.createRoute()) }
                            )
                            QuickActionButton(
                                icon = Icons.Default.Payment,
                                label = "Pay Bill",
                                accentColor = KaptureTealSuccess,
                                onClick = { onNavigate(Screen.AddPayment.createRoute()) }
                            )
                            QuickActionButton(
                                icon = Icons.Default.Receipt,
                                label = "Statements",
                                accentColor = ElectricBlue,
                                onClick = { onNavigate(Screen.StatementList.route) }
                            )
                            QuickActionButton(
                                icon = Icons.Default.AccountBalanceWallet,
                                label = "Net Worth",
                                accentColor = KaptureSecondaryPurple,
                                onClick = {
                                    if (isPersonalFinanceEnabled) {
                                        onNavigate(Screen.PersonalFinanceHub.route)
                                    } else {
                                        showPersonalFinanceDisabledDialog = true
                                    }
                                }
                            )
                        }
                    }
                }

                // =========================================================================
                // 7. SPEND OPTIMIZER SPOTLIGHT & INTERACTIVE CARDS CAROUSEL
                // =========================================================================
                item {
                    val topRec = displayedRecommendations.firstOrNull { it.isTopRecommended } ?: displayedRecommendations.firstOrNull()

                    // Spend Optimizer Spotlight Banner
                    if (topRec != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = KapturePrimaryPurple.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, KapturePrimaryPurple.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(Screen.CardDetails.createRoute(topRec.card.id)) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(KapturePrimaryPurple.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = KapturePrimaryPurple,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "SMART PICK TODAY • SWIPE FOR MAX GRACE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                letterSpacing = 0.7.sp
                                            ),
                                            color = KapturePrimaryPurple
                                        )
                                        Text(
                                            text = "${topRec.card.nickname} (••${topRec.card.lastFourDigits ?: ""})",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = KaptureTealSuccess.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "${topRec.totalInterestFreeDays}d Free",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = KaptureTealSuccess
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // My Cards Carousel Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Cards (${displayedRecommendations.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { onNavigate(Screen.MyCards.route) }) {
                            Text("See All >", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { displayedRecommendations.size })
                    var flippedCardIds by remember { mutableStateOf(setOf<String>()) }

                    androidx.compose.foundation.pager.HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val rec = displayedRecommendations[page]
                        val cardInfo = rec.cardBalanceInfo
                        val cardId = cardInfo.card.id
                        val isFlipped = flippedCardIds.contains(cardId)
                        val isTop = page == 0 && displayedRecommendations.size > 1 && rec.isTopRecommended
                        CardVisual(
                            card = cardInfo.card,
                            cardHolderName = userProfile?.displayName?.uppercase(),
                            availableCreditMinor = cardInfo.availableCreditMinor,
                            totalOutstandingMinor = cardInfo.totalUsedCreditMinor,
                            totalSpentMinor = cardInfo.unbilledTransactionsMinor + cardInfo.billedStatementBalanceMinor,
                            creditUtilizationPercentage = cardInfo.creditUtilizationPercentage,
                            billingCycleInfo = cardInfo.billingCycleInfo,
                            isTopSpendingCard = isTop,
                            spendingRank = page + 1,
                            overrideInterestFreeDays = rec.totalInterestFreeDays,
                            recommendation = rec,
                            onClick = { onNavigate(Screen.CardDetails.createRoute(cardId)) },
                            onNavigate = onNavigate,
                            onArchiveToggle = { archive -> viewModel.toggleCardArchive(cardId, archive) },
                            isFlippedControlled = isFlipped,
                            onFlipToggle = { nextFlipped ->
                                flippedCardIds = if (nextFlipped) flippedCardIds + cardId else flippedCardIds - cardId
                            }
                        )
                    }

                    // Carousel Indicators
                    if (displayedRecommendations.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(displayedRecommendations.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(if (isSelected) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }
                }
            }

                // =========================================================================
                // 8. OPTIONAL PERSONAL FINANCE / NET WORTH OVERVIEW
                // =========================================================================
                if (isPersonalFinanceEnabled && (netWorthSummary.assetCount > 0 || netWorthSummary.totalAssetsMinor > 0L)) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(Screen.PersonalFinanceHub.route) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Emerald500.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = Emerald500,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "PERSONAL FINANCE SNAPSHOT",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = "Net Worth Overview",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ElectricBlue.copy(alpha = 0.1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Hub",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricBlue
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "ESTIMATED NET WORTH",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (hideAmounts) "••••••••" else CurrencyFormatter.format(
                                                netWorthSummary.netWorthMinor,
                                                currency.symbol,
                                                currency.code
                                            ),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (netWorthSummary.netWorthMinor >= 0) MaterialTheme.colorScheme.onSurface else Rose500
                                        )
                                    }

                                    val runway = netWorthSummary.liquidRunwayMonths
                                    if (runway != null && runway > 0f) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Emerald500.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = "${"%.1f".format(runway)}m runway",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Emerald500,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 8B. OPTIONAL FINANCIAL VAULT & LEGACY RECOVERY OVERVIEW
                // =========================================================================
                if (isFinancialVaultEnabled) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(Screen.FinancialVault.route) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(KapturePrimaryPurple.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = KapturePrimaryPurple,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "FINANCIAL VAULT & RECOVERY",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = "Encrypted Documents & Nominee",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = KapturePrimaryPurple.copy(alpha = 0.1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Vault",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = KapturePrimaryPurple
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = null,
                                                tint = KapturePrimaryPurple,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "VAULT ASSETS & RECORDS",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${vaultDocuments.size} Documents",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        if (urgentVaultCount > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFEE2E2)
                                            ) {
                                                Text(
                                                    text = "$urgentVaultCount expiring soon!",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFDC2626),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFEFF6FF)
                                            ) {
                                                Text(
                                                    text = if (partnerRecoveryProfile.isConfigured) "Nominee Active" else "Nominate Partner",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1D4ED8),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent Transactions List
                item {
                    DashboardSectionLabel(title = "RECENT ACTIVITY")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Emerald500.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = Emerald500,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Recent Transactions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { onNavigate(Screen.TransactionHistory.createRoute()) }) {
                            Text("View All")
                        }
                    }
                }

                val recentActivity = unifiedTransactions
                    .filter { !it.isUpcomingEmiProjection && it.date <= System.currentTimeMillis() && (selectedCardFilterId == null || it.cardId == selectedCardFilterId) }
                    .sortedByDescending { it.date }
                    .take(5)
                if (recentActivity.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No transactions or payments recorded yet. Tap + to add activity or paste an SMS.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(recentActivity, key = { "${it.entryType.name}_${it.id}" }) { item ->
                        val card = cards.firstOrNull { it.id == item.cardId }
                        val category = categories.firstOrNull { it.id == item.categoryId }
                        com.creditcardmanager.app.ui.components.UnifiedTransactionCard(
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
                            }
                        )
                    }
                }
        }

        if (showSettleSheet && activeCardInfos.isNotEmpty()) {
            SettleNowBottomSheet(
                cardInfos = activeCardInfos,
                currencySymbol = currency.symbol,
                currencyCode = currency.code,
                onDismiss = { showSettleSheet = false },
                onConfirm = { cardId, amountMinor, option, method, notes ->
                    viewModel.quickSettleBalance(
                        cardId = cardId,
                        amountMinor = amountMinor,
                        settleOption = option,
                        paymentMethod = method,
                        notes = notes
                    ) { success ->
                        if (success) {
                            showSettleSheet = false
                        }
                    }
                }
            )
        }

        if (showPersonalFinanceDisabledDialog) {
            AlertDialog(
                onDismissRequest = { showPersonalFinanceDisabledDialog = false },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(KaptureSecondaryPurple.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = KaptureSecondaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Enable Personal Finance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        text = "The Personal Finance module lets you track bank accounts, investments, assets, liabilities, and net worth offline with 100% privacy.\n\nIt is currently turned off in Settings. Would you like to enable it now?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.setPersonalFinanceEnabled(true)
                            showPersonalFinanceDisabledDialog = false
                            onNavigate(Screen.PersonalFinanceHub.route)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KaptureSecondaryPurple)
                    ) {
                        Text("Enable & Open", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(
                            onClick = {
                                showPersonalFinanceDisabledDialog = false
                                onNavigate(Screen.Settings.route)
                            }
                        ) {
                            Text("Settings")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        TextButton(
                            onClick = { showPersonalFinanceDisabledDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    }
                },
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .defaultMinSize(minWidth = 60.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DashboardSectionLabel(title: String) {
    Text(
        text = title,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
        modifier = Modifier.padding(start = 2.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun TransactionRowItem(
    tx: Transaction,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    val isCredit = tx.transactionType.isIncomeOrCredit
    val amountColor = if (isCredit) Emerald500 else Rose500
    val amountIcon = if (isCredit) Icons.Default.Add else Icons.Default.Remove

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(amountColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = amountIcon,
                        contentDescription = if (isCredit) "Credit (+)" else "Debit (-)",
                        tint = amountColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = tx.merchantName.ifBlank { tx.description },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${tx.transactionType.displayName} • ${dateFormat.format(Date(tx.transactionDate))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = amountIcon,
                    contentDescription = null,
                    tint = amountColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = CurrencyFormatter.format(tx.amountMinor, currencySymbol, tx.currencyCode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleNowBottomSheet(
    cardInfos: List<com.creditcardmanager.app.domain.model.CardBalanceInfo>,
    currencySymbol: String,
    currencyCode: String,
    onDismiss: () -> Unit,
    onConfirm: (cardId: String, amountMinor: Long, option: SettleOption, method: PaymentMethod, notes: String) -> Unit
) {
    var selectedCardId by remember { mutableStateOf(cardInfos.firstOrNull()?.card?.id ?: "") }
    val selectedCardInfo: com.creditcardmanager.app.domain.model.CardBalanceInfo? = remember(selectedCardId, cardInfos) {
        cardInfos.find { it.card.id == selectedCardId } ?: cardInfos.firstOrNull()
    }

    var selectedOption by remember { mutableStateOf(SettleOption.BILLED_STATEMENT) }
    var customAmountText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }
    var notes by remember { mutableStateOf("") }

    val defaultAmountMinor = remember(selectedCardInfo, selectedOption) {
        if (selectedCardInfo == null) 0L
        else when (selectedOption) {
            SettleOption.BILLED_STATEMENT -> selectedCardInfo.billedStatementBalanceMinor.coerceAtLeast(0L)
            SettleOption.UNBILLED_SPENDING -> selectedCardInfo.unbilledTransactionsMinor.coerceAtLeast(0L)
            SettleOption.TOTAL_OUTSTANDING -> selectedCardInfo.totalUsedCreditMinor.coerceAtLeast(0L)
            SettleOption.CUSTOM_AMOUNT -> 0L
        }
    }

    val finalAmountMinor = if (selectedOption == SettleOption.CUSTOM_AMOUNT) {
        CurrencyFormatter.parseToMinor(customAmountText)
    } else {
        defaultAmountMinor
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Settle Balance",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }

            // Card Selector if multiple cards
            if (cardInfos.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Select Credit Card",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cardInfos.forEach { info ->
                            val isSelected = info.card.id == selectedCardId
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCardId = info.card.id },
                                label = {
                                    Text(
                                        text = "${info.card.bankName} (••${info.card.lastFourDigits})",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    OfficialBankLogo(
                                        bankName = info.card.bankName,
                                        cardName = info.card.nickname,
                                        modifier = Modifier.size(16.dp),
                                        useContainer = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Outstanding Balance Breakdown Card
            if (selectedCardInfo != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Billed Outstanding",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CurrencyFormatter.format(selectedCardInfo.billedStatementBalanceMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedCardInfo.billedStatementBalanceMinor > 0) Rose500 else Emerald500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Unbilled Spending",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CurrencyFormatter.format(selectedCardInfo.unbilledTransactionsMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Amber500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Total Outstanding",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CurrencyFormatter.format(selectedCardInfo.totalUsedCreditMinor, currencySymbol, currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Settle Option Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "What would you like to settle?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettleOption.values().forEach { option ->
                        val isSelected = selectedOption == option
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedOption = option
                                if (option != SettleOption.CUSTOM_AMOUNT && selectedCardInfo != null) {
                                    val amt = when (option) {
                                        SettleOption.BILLED_STATEMENT -> selectedCardInfo.billedStatementBalanceMinor
                                        SettleOption.UNBILLED_SPENDING -> selectedCardInfo.unbilledTransactionsMinor
                                        SettleOption.TOTAL_OUTSTANDING -> selectedCardInfo.totalUsedCreditMinor
                                        SettleOption.CUSTOM_AMOUNT -> 0L
                                    }
                                    customAmountText = "%.2f".format(amt / 100.0)
                                }
                            },
                            label = {
                                Text(
                                    text = option.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = if (selectedOption == SettleOption.CUSTOM_AMOUNT) customAmountText else "%.2f".format(finalAmountMinor / 100.0),
                onValueChange = {
                    if (selectedOption != SettleOption.CUSTOM_AMOUNT) {
                        selectedOption = SettleOption.CUSTOM_AMOUNT
                    }
                    customAmountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                },
                label = { Text("Settlement Amount ($currencySymbol)") },
                prefix = { Text("$currencySymbol ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            // Payment Method Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(PaymentMethod.UPI, PaymentMethod.BANK_TRANSFER, PaymentMethod.DEBIT_CARD, PaymentMethod.CASH).forEach { method ->
                        val isSelected = selectedMethod == method
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMethod = method },
                            label = { Text(method.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald500.copy(alpha = 0.2f),
                                selectedLabelColor = Emerald500
                            )
                        )
                    }
                }
            }

            // Action Button
            Button(
                onClick = {
                    if (selectedCardInfo != null && finalAmountMinor > 0L) {
                        onConfirm(selectedCardInfo.card.id, finalAmountMinor, selectedOption, selectedMethod, notes)
                    }
                },
                enabled = finalAmountMinor > 0L && selectedCardInfo != null,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirm & Settle ${CurrencyFormatter.format(finalAmountMinor, currencySymbol, currencyCode)}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Modern premium Home Dashboard Header.
 * Features:
 * - Dynamic time-based greeting above user's name ("Good morning,", "Good afternoon,", "Good evening,")
 * - Full dark mode compatibility using theme-aware colors
 * - Clickable circular profile avatar leading to Google Account screen
 * - Single Inbox icon button in soft surface circle with actual unread-count badge
 * - Single Notifications bell icon button in soft surface circle with actual unread notification count badge
 */
@Composable
private fun HomeDashboardHeader(
    userProfile: GoogleUserProfile?,
    localUserName: String = "",
    syncStatus: SyncStatus,
    inboxCount: Int,
    notificationCount: Int,
    onProfileClick: () -> Unit,
    onInboxClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    // 1. Preserve existing GreetingProvider implementation
    val greeting = com.creditcardmanager.app.domain.util.GreetingProvider.rememberDynamicGreeting()

    // 2. Display Name Priority: Google SSO -> Local name -> Default "Kapturer"
    val resolvedDisplayName = remember(userProfile, localUserName) {
        val googleName = userProfile?.displayName?.trim()?.takeIf { it.isNotBlank() }
        val local = localUserName.trim().takeIf { it.isNotBlank() }
        val rawName = googleName ?: local ?: "Kapturer"
        rawName.split(" ").firstOrNull()?.trim()?.ifBlank { rawName } ?: rawName
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Side: Profile Avatar + Greeting & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Clickable Profile Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), CircleShape)
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center
                ) {
                    GoogleAccountAvatar(
                        userProfile = userProfile,
                        localUserName = localUserName,
                        onClick = onProfileClick,
                        size = 44.dp,
                        showConnectedBadge = true,
                        syncStatus = syncStatus
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Greeting & Name matching screenshot layout
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = resolvedDisplayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 22.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Side: Single Inbox Icon + Single Notifications Bell Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(end = 4.dp, top = 2.dp)
            ) {
                // 1. Single Inbox icon with actual unread count badge
                Box(
                    modifier = Modifier.wrapContentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
                            .clickable(onClick = onInboxClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mail,
                            contentDescription = "Inbox",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (inboxCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-4).dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                                .padding(horizontal = if (inboxCount < 10) 0.dp else 5.dp, vertical = 1.dp)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inboxCount > 999) "999+" else inboxCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 2. Single Notifications bell icon with actual unread notification count
                Box(
                    modifier = Modifier.wrapContentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
                            .clickable(onClick = onNotificationsClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (notificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                                .padding(horizontal = if (notificationCount < 10) 0.dp else 4.dp, vertical = 1.dp)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (notificationCount > 99) "99+" else notificationCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
