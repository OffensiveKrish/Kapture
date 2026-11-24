package com.creditcardmanager.app.ui.screens.cards

import android.content.Intent
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Place

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.text.style.TextAlign
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.CurrencyConfig
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.formatDayOrdinal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CardVisual
import com.creditcardmanager.app.ui.components.ConfirmDeleteDialog
import com.creditcardmanager.app.ui.components.MetricTile
import com.creditcardmanager.app.ui.components.UnifiedTransactionCard
import com.creditcardmanager.app.ui.components.UtilizationProgressBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(
    cardId: String,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val cardInfos by viewModel.allCardBalanceInfos.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val allEmis by viewModel.emis.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val cardInfo = cardInfos.firstOrNull { it.card.id == cardId }

    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var statementToDelete by remember { mutableStateOf<Statement?>(null) }

    if (cardInfo == null) {
        Scaffold(topBar = { AppTopBar(title = "Card Not Found", onBackClick = onNavigateUp) }) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Card details not found or card deleted.")
            }
        }
        return
    }

    val card = cardInfo.card
    val cycle = cardInfo.billingCycleInfo

    // Accurate calculation directly from transaction and payment data for this card
    val cardTxs = remember(transactions, card.id) { transactions.filter { it.cardId == card.id } }
    val cardPayments = remember(payments, card.id) { payments.filter { it.cardId == card.id } }
    val cardStatements = remember(statements, card.id) { statements.filter { it.cardId == card.id } }
    val cardEmis = remember(allEmis, card.id) { allEmis.filter { it.cardId == card.id } }
    var selectedTabIndex by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(card.id) {
        viewModel.evaluateAndProcessBillingCutoffs()
    }

    // Authoritative balance and credit metrics from domain calculation engine
    val netOutstandingMinor = cardInfo.estimatedCurrentBalanceMinor
    val advanceCreditBalanceMinor = cardInfo.advanceCreditBalanceMinor

    Scaffold(
        topBar = {
            var showMoreMenu by remember { mutableStateOf(false) }
            AppTopBar(
                title = "Card Details",
                onBackClick = onNavigateUp,
                actions = {
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More card options")
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Card") },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    onNavigate(Screen.EditCard.createRoute(card.id))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("View Documents & Vault") },
                                leadingIcon = { Icon(Icons.Outlined.FolderShared, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    selectedTabIndex = 5
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("View Statements") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    selectedTabIndex = 1
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("View Transactions") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    selectedTabIndex = 2
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Record Payment") },
                                leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    onNavigate(Screen.AddPayment.createRoute(cardId = card.id))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Add EMI") },
                                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    onNavigate(Screen.AddEditEmi.createRoute(cardId = card.id))
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (card.isArchived) "Unarchive Card" else "Archive Card",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (card.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.toggleCardArchive(card.id, !card.isArchived)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Card", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val isTopCard = cardInfos.maxByOrNull { it.totalUsedCreditMinor }?.card?.id == cardId || cardInfos.size == 1
            var isCardFlipped by rememberSaveable { mutableStateOf(false) }

            // 1. Compact Physical-Card Preview (Preserving Standard 1.586:1 Ratio)
            CardVisual(
                card = card,
                cardHolderName = userProfile?.displayName?.uppercase(),
                availableCreditMinor = cardInfo.availableCreditMinor,
                totalOutstandingMinor = cardInfo.totalUsedCreditMinor,
                totalSpentMinor = cardInfo.unbilledTransactionsMinor + cardInfo.billedStatementBalanceMinor,
                creditUtilizationPercentage = cardInfo.creditUtilizationPercentage,
                billingCycleInfo = cardInfo.billingCycleInfo,
                isTopSpendingCard = isTopCard,
                frontOnly = false,
                showExpiryOnFront = true,
                showActionsMenu = true,
                showFlipControl = true,
                isFlippedControlled = isCardFlipped,
                onFlipToggle = { isCardFlipped = it },
                onNavigate = onNavigate,
                onArchiveToggle = { isArchived ->
                    viewModel.toggleCardArchive(card.id, isArchived)
                },
                onDeleteCard = { showDeleteDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(com.creditcardmanager.app.ui.components.STANDARD_CARD_ASPECT_RATIO)
            )

            // 2. Navigation Tabs (Immediately Below Card Preview)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf(
                    "Overview",
                    "Statements",
                    "Transactions",
                    "Payments",
                    "EMIs",
                    "Documents"
                )

                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 12.dp,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        )
                    }
                }
            }

            if (selectedTabIndex == 0) {
                // Card Expiry Alert Banner
                if (card.isExpired()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Card Has Expired (${card.formattedExpiry})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "This card reached its expiration date. Check with your bank if you haven't received a replacement, and update your details.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (card.isExpiringSoon()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Amber500.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Card Expiring Soon (${card.formattedExpiry})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                                Text(
                                    text = "This card expires within 30 days. Your bank should be dispatching a renewal card shortly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 1. HERO FINANCIAL DASHBOARD CARD: Balance, Available Credit & Utilization
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Outstanding Balance Row & Status Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "TOTAL OUTSTANDING BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 0.6.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyFormatter.format(netOutstandingMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (netOutstandingMinor > 0) MaterialTheme.colorScheme.onSurface else Emerald500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Status Pill
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    cycle.isOverdue -> Rose500.copy(alpha = 0.15f)
                                    netOutstandingMinor == 0L -> Emerald500.copy(alpha = 0.15f)
                                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                },
                                border = BorderStroke(
                                    0.8.dp,
                                    when {
                                        cycle.isOverdue -> Rose500.copy(alpha = 0.4f)
                                        netOutstandingMinor == 0L -> Emerald500.copy(alpha = 0.4f)
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            cycle.isOverdue -> Icons.Default.Warning
                                            netOutstandingMinor == 0L -> Icons.Default.CheckCircle
                                            else -> Icons.Default.CalendarToday
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            cycle.isOverdue -> Rose500
                                            netOutstandingMinor == 0L -> Emerald500
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = when {
                                            cycle.isOverdue -> "Past Due (${cycle.overdueDays}d)"
                                            netOutstandingMinor == 0L && advanceCreditBalanceMinor > 0L -> "+${CurrencyFormatter.format(advanceCreditBalanceMinor, currency.symbol, card.currencyCode)} Credit"
                                            netOutstandingMinor == 0L -> "Fully Settled"
                                            else -> "Due in ${cycle.nextDueDaysLeft}d"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            cycle.isOverdue -> Rose500
                                            netOutstandingMinor == 0L -> Emerald500
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Available Credit vs Total Credit Limit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "AVAILABLE CREDIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.format(cardInfo.availableCreditMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cardInfo.availableCreditMinor >= 0) Emerald500 else Rose500
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "LIMIT: ${CurrencyFormatter.format(card.creditLimitMinor, currency.symbol, card.currencyCode)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val formattedUtil = String.format(Locale.US, "%.1f", cardInfo.creditUtilizationPercentage)
                                Text(
                                    text = "$formattedUtil% utilized",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        cardInfo.creditUtilizationPercentage > 75 -> Rose500
                                        cardInfo.creditUtilizationPercentage > 40 -> Amber500
                                        else -> Emerald500
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Utilization Progress Bar
                        val utilProgress = (cardInfo.creditUtilizationPercentage / 100f).coerceIn(0f, 1f)
                        val barColor = when {
                            cardInfo.creditUtilizationPercentage > 75 -> Rose500
                            cardInfo.creditUtilizationPercentage > 40 -> Amber500
                            else -> Emerald500
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(3.5.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = utilProgress)
                                    .height(7.dp)
                                    .background(barColor, RoundedCornerShape(3.5.dp))
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Compact Cycle Breakdown (Billed Due, Unbilled Spend, APR / EMI)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Billed Due",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.format(cardInfo.billedStatementBalanceMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cardInfo.billedStatementBalanceMinor > 0L) Amber500 else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box(modifier = Modifier.height(20.dp).width(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))

                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Unbilled Spend",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.format(cardInfo.unbilledTransactionsMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box(modifier = Modifier.height(20.dp).width(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))

                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                val hasFinancedEmi = cardInfo.remainingEmiPrincipalMinor > 0L
                                Text(
                                    text = if (hasFinancedEmi) "EMI Principal" else "Purchase APR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasFinancedEmi) Indigo500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (hasFinancedEmi) CurrencyFormatter.format(cardInfo.remainingEmiPrincipalMinor, currency.symbol, card.currencyCode) else "${card.aprPercentage}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasFinancedEmi) Indigo500 else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 2. QUICK ACTIONS BAR (Directly below hero card for effortless access)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNavigate(Screen.AddTransaction.createRoute(card.id)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Transaction", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { onNavigate(Screen.AddPayment.createRoute(card.id)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald500,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pay Bill", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // 3. UNPAID / OVERDUE STATEMENT BANNER (If applicable)
                val hasUnpaidBilledStatement = cycle.isOverdue || cycle.remainingStatementPayableMinor > 0L
                if (hasUnpaidBilledStatement) {
                    val isPastDue = cycle.isOverdue
                    val pastDueDays = cycle.overdueDays
                    val stmtDate = cycle.overdueStatementDate ?: cycle.currentCycleEndDate
                    val histDueDate = cycle.overdueDueDate ?: cycle.paymentDueDate
                    val stmtDateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(stmtDate))
                    val histDueDateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(histDueDate))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (cycle.isOverdue) Rose500.copy(alpha = 0.12f) else Amber500.copy(alpha = 0.12f),
                        border = BorderStroke(1.2.dp, if (cycle.isOverdue) Rose500.copy(alpha = 0.50f) else Amber500.copy(alpha = 0.50f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (cycle.isOverdue) Rose500 else Amber500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (cycle.isOverdue) "Outstanding Overdue Statement" else "Unpaid Billed Statement",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cycle.isOverdue) Rose500 else Amber500
                                    )
                                }
                                if (isPastDue) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Rose500.copy(alpha = 0.20f)
                                    ) {
                                        Text(
                                            text = "Past due by $pastDueDays days",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Rose500,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                    Text(
                                        text = "Statement Date",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stmtDateStr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(modifier = Modifier.weight(1.2f).padding(horizontal = 4.dp)) {
                                    Text(
                                        text = "Historical Due Date",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = histDueDateStr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (cycle.isOverdue) Rose500 else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(modifier = Modifier.weight(1.1f), horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Outstanding Due",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(cycle.remainingStatementPayableMinor, currency.symbol, card.currencyCode),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cycle.isOverdue) Rose500 else Amber500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Historical statement remains unpaid. Not replaced by upcoming due date.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val latestStmt = cardStatements.maxByOrNull { it.statementDate }
                                    if (latestStmt != null) {
                                        OutlinedButton(
                                            onClick = { onNavigate(Screen.StatementDetails.createRoute(latestStmt.id)) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("View Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    Button(
                                        onClick = { onNavigate(Screen.AddPayment.createRoute(card.id)) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (cycle.isOverdue) Rose500 else Amber500),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Pay Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. BILLING & DUE DATES CARD
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Billing & Grace Period",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onNavigate(Screen.BillingCycleDetails.createRoute(card.id)) }) {
                                Text("Full Breakdown", color = ElectricBlue)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val nextBillTimestamp: Long = cycle.nextStatementDate
                        val billDateStr = SimpleDateFormat("dd MMM", Locale.US).format(Date(nextBillTimestamp))
                        val billDaysLeft = cycle.nextBillingDaysLeft

                        val paymentDueTimestamp: Long = cycle.nextPaymentDueDate
                        val dueDateStr = SimpleDateFormat("dd MMM", Locale.US).format(Date(paymentDueTimestamp))
                        val dueDaysLeft = cycle.nextDueDaysLeft
                        val isDueToday = cycle.isNextDueToday

                        val interestFreeDays = cycle.estimatedInterestFreeDaysRemaining

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Tile 1: Next Billing Date
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Next Statement",
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = billDateStr,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val billDaysText = when {
                                        billDaysLeft == 0 -> "Closing Today"
                                        billDaysLeft == 1 -> "1 day left"
                                        else -> "$billDaysLeft days left"
                                    }
                                    Text(
                                        text = billDaysText,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Tile 2: Payment Due Date
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                                border = BorderStroke(0.8.dp, Amber500.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Next Due Date",
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = dueDateStr,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val dueDaysText = when {
                                        isDueToday -> "Due Today"
                                        dueDaysLeft == 1 -> "1 day left"
                                        else -> "$dueDaysLeft days left"
                                    }
                                    Text(
                                        text = dueDaysText,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Amber500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Tile 3: Interest-Free Days
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                                border = BorderStroke(0.8.dp, Emerald500.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Grace Period",
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "$interestFreeDays Days",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Interest-Free",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Emerald500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. CARD DETAILS & BENEFITS SECTION (Structured reference section)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Card Information",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (card.isArchived) MaterialTheme.colorScheme.surfaceVariant else Emerald500.copy(alpha = 0.12f),
                                border = BorderStroke(0.8.dp, if (card.isArchived) MaterialTheme.colorScheme.outline else Emerald500.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (card.isArchived) "Archived" else "Active Card",
                                    color = if (card.isArchived) MaterialTheme.colorScheme.onSurfaceVariant else Emerald500,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        OverviewDetailRow("Card Name", card.nickname.ifBlank { card.fullName })
                        OverviewDetailRow(
                            "Card Number",
                            card.lastFourDigits?.takeIf { it.isNotBlank() }?.let { "•••• •••• •••• $it" } ?: "•••• •••• •••• ••••"
                        )
                        OverviewDetailRow("Network & Bank", "${card.network.displayName} • ${card.bankName}")
                        OverviewDetailRow("Valid Thru", card.formattedExpiry?.takeIf { it.isNotBlank() } ?: "—")
                        OverviewDetailRow("Credit Limit", CurrencyFormatter.format(card.creditLimitMinor, currency.symbol, card.currencyCode))
                        OverviewDetailRow("Purchase APR", "${card.aprPercentage}% APR")

                        // Annual Fee Waiver Tracker (Integrated neatly if present)
                        cardInfo.feeWaiver?.let { waiver ->
                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Annual Fee Waiver Tracker",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (waiver.isWaiverAchieved) "Achieved! 🎉" else "${waiver.daysRemaining} days left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (waiver.isWaiverAchieved) Emerald500 else Amber500,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Recorded ${CurrencyFormatter.format(waiver.eligibleSpendingRecordedMinor, currency.symbol, card.currencyCode)} of ${CurrencyFormatter.format(waiver.targetSpendingMinor, currency.symbol, card.currencyCode)} target",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(2.5.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (waiver.progressPercentage / 100f).coerceIn(0f, 1f))
                                        .height(5.dp)
                                        .background(Emerald500, RoundedCornerShape(2.5.dp))
                                )
                            }
                            Text(
                                text = "Remaining to spend: ${CurrencyFormatter.format(waiver.remainingSpendingMinor, currency.symbol, card.currencyCode)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Notes & Rewards (Integrated neatly if present)
                        if (card.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Notes & Reward Benefits",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = card.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
            // TABS 1-4: STATEMENTS, TRANSACTIONS, PAYMENTS, EMIS (Matching Reference Design 4)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    when (selectedTabIndex) {
                        1 -> CardStatementsTabContent(
                            statements = cardStatements,
                            payments = cardPayments,
                            transactions = cardTxs,
                            emis = cardEmis,
                            card = card,
                            currency = currency,
                            onNavigate = onNavigate,
                            onDeleteStatement = { stmt ->
                                statementToDelete = stmt
                            }
                        )
                        2 -> CardTransactionsTabContent(
                            transactions = cardTxs,
                            card = card,
                            categories = categories,
                            currency = currency,
                            onNavigate = onNavigate
                        )
                        3 -> CardPaymentsTabContent(
                            payments = cardPayments,
                            statements = cardStatements,
                            card = card,
                            currency = currency,
                            onNavigate = onNavigate
                        )
                        4 -> CardEmisTabContent(
                            emis = cardEmis,
                            card = card,
                            currency = currency,
                            onNavigate = onNavigate
                        )
                        5 -> CardDocumentsTabContent(
                            card = card,
                            viewModel = viewModel,
                            onNavigate = onNavigate
                        )
                    }
                }
            }
        }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Delete ${card.nickname}?",
            message = "Are you sure you want to delete this credit card? All associated transactions, statements, and payment records will be permanently removed.",
            onConfirm = {
                viewModel.deleteCard(card.id, deleteHistory = true) {
                    showDeleteDialog = false
                    onNavigateUp()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (statementToDelete != null) {
        val stmt = statementToDelete!!
        val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.US) }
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
                    Text("Delete Statement", color = Color.White)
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

// ─────────────────────────────────────────────────────────────────
// TAB 1: TRANSACTIONS TAB CONTENT
// ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardTransactionsTabContent(
    transactions: List<Transaction>,
    card: CreditCard,
    categories: List<Category>,
    currency: CurrencyConfig,
    onNavigate: (String) -> Unit
) {
    if (transactions.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Receipt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "No transactions recorded for this card",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = { onNavigate(Screen.AddTransaction.createRoute(card.id)) },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text("Add Transaction")
            }
        }
    } else {
        var billingFilter by rememberSaveable { mutableStateOf("ALL") }
        val filteredTxs = remember(transactions, billingFilter) {
            when (billingFilter) {
                "BILLED" -> transactions.filter { it.isBilled }
                "UNBILLED" -> transactions.filter { !it.isBilled }
                else -> transactions
            }.sortedByDescending { it.transactionDate }
        }
        val displayLimit = 15
        val recentTxs = filteredTxs.take(displayLimit)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transactions (${filteredTxs.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onNavigate(Screen.TransactionHistory.createRoute(card.id)) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("View Full Ledger")
                }
            }

            // Billing Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val billedCount = remember(transactions) { transactions.count { it.isBilled } }
                val unbilledCount = remember(transactions) { transactions.count { !it.isBilled } }

                FilterChip(
                    selected = billingFilter == "ALL",
                    onClick = { billingFilter = "ALL" },
                    label = { Text("All (${transactions.size})", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = billingFilter == "BILLED",
                    onClick = { billingFilter = "BILLED" },
                    label = { Text("Billed ($billedCount)", fontSize = 11.sp) },
                    leadingIcon = if (billingFilter == "BILLED") {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
                FilterChip(
                    selected = billingFilter == "UNBILLED",
                    onClick = { billingFilter = "UNBILLED" },
                    label = { Text("Unbilled ($unbilledCount)", fontSize = 11.sp) },
                    leadingIcon = if (billingFilter == "UNBILLED") {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
            }

            if (recentTxs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No ${billingFilter.lowercase()} transactions found for this card.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                recentTxs.forEach { tx ->
                    UnifiedTransactionCard(
                        transaction = tx,
                        card = card,
                        category = categories.firstOrNull { it.id == tx.categoryId },
                        currencySymbol = currency.symbol,
                        isBilled = tx.isBilled,
                        onClick = { onNavigate(Screen.TransactionDetails.createRoute(tx.id)) }
                    )
                }
            }

            if (filteredTxs.size > displayLimit) {
                OutlinedButton(
                    onClick = { onNavigate(Screen.TransactionHistory.createRoute(card.id)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Text("View All ${filteredTxs.size} Transactions")
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// TAB 2: STATEMENTS TAB CONTENT
// ─────────────────────────────────────────────────────────────────

@Composable
private fun CardStatementsTabContent(
    statements: List<Statement>,
    payments: List<Payment> = emptyList(),
    transactions: List<Transaction> = emptyList(),
    emis: List<CreditCardEmi> = emptyList(),
    card: CreditCard,
    currency: CurrencyConfig,
    onNavigate: (String) -> Unit,
    onDeleteStatement: ((Statement) -> Unit)? = null
) {
    if (statements.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "No statements generated yet for this card",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Statements will appear here on your billing date (${formatDayOrdinal(card.statementDayOfMonth)} of month).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        val sortedStatements = remember(statements) {
            statements.sortedByDescending { it.statementDate }
        }
        val statementSummaries = remember(card.id, statements, payments, transactions, emis) {
            BillingCycleStatementEngine.reconcileCardPayments(
                cardId = card.id,
                statements = statements,
                payments = payments,
                transactions = transactions,
                emis = emis
            ).statementSummaries
        }
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Billing Statements (${statements.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onNavigate(Screen.StatementList.createRoute(card.id)) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("All Statements")
                }
            }

            sortedStatements.forEach { stmt ->
                val summary = statementSummaries[stmt.id]
                val remainingMinor = summary?.remainingDueMinor ?: stmt.statementClosingBalanceMinor
                val isSettled = stmt.isSettled || (summary?.isSettled == true) || remainingMinor == 0L
                val isOverdue = !isSettled && stmt.paymentDueDate > 0L && BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, System.currentTimeMillis())
                val statusText = when {
                    isSettled -> "PAID"
                    isOverdue -> "OVERDUE"
                    summary?.paymentStatus == StatementPaymentStatus.PARTIALLY_PAID -> "PARTIAL"
                    else -> "UNPAID"
                }
                val statusBg = when {
                    isSettled -> Emerald500.copy(alpha = 0.12f)
                    isOverdue -> Rose500.copy(alpha = 0.12f)
                    else -> Amber500.copy(alpha = 0.12f)
                }
                val statusFg = when {
                    isSettled -> Emerald500
                    isOverdue -> Rose500
                    else -> Amber500
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Screen.StatementDetails.createRoute(stmt.id)) }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Statement: ${dateFormat.format(Date(stmt.statementDate))}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = statusBg
                                ) {
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = statusFg,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                                if (onDeleteStatement != null) {
                                    IconButton(
                                        onClick = { onDeleteStatement(stmt) },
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
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "View Details",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isSettled) "Statement Settled" else if (summary?.paymentStatus == StatementPaymentStatus.PARTIALLY_PAID) "Remaining Due" else "Statement Due",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = CurrencyFormatter.format(if (isSettled) stmt.statementClosingBalanceMinor else remainingMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSettled) Emerald500 else if (isOverdue) Rose500 else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Min Due",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = CurrencyFormatter.format(stmt.minimumAmountDueMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Due Date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = if (stmt.paymentDueDate > 0L) SimpleDateFormat("dd MMM", Locale.US).format(Date(stmt.paymentDueDate)) else "N/A",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOverdue) Rose500 else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onNavigate(Screen.StatementDetails.createRoute(stmt.id)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("View Details", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            if (!stmt.isSettled) {
                                Button(
                                    onClick = { onNavigate(Screen.AddPayment.createRoute(card.id, statementId = stmt.id)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isOverdue) Rose500 else Emerald500),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Pay Statement", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// TAB 3: PAYMENTS TAB CONTENT
// ─────────────────────────────────────────────────────────────────

@Composable
private fun CardPaymentsTabContent(
    payments: List<Payment>,
    statements: List<Statement>,
    card: CreditCard,
    currency: CurrencyConfig,
    onNavigate: (String) -> Unit
) {
    if (payments.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Payment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "No payments recorded yet for this card",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = { onNavigate(Screen.AddPayment.createRoute(card.id)) },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text("Record Payment")
            }
        }
    } else {
        val sortedPayments = remember(payments) {
            payments.sortedByDescending { it.paymentDate }
        }
        val displayLimit = 8
        val recentPayments = sortedPayments.take(displayLimit)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payment History (${payments.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onNavigate(Screen.Payments.createRoute(card.id)) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("View All")
                }
            }

            recentPayments.forEach { pmt ->
                val linkedStmt = pmt.statementId?.let { sId -> statements.firstOrNull { it.id == sId } }
                UnifiedTransactionCard(
                    payment = pmt,
                    card = card,
                    statement = linkedStmt,
                    currencySymbol = currency.symbol,
                    onClick = { onNavigate(Screen.PaymentDetails.createRoute(pmt.id)) }
                )
            }

            if (sortedPayments.size > displayLimit) {
                OutlinedButton(
                    onClick = { onNavigate(Screen.Payments.createRoute(card.id)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Text("View All ${sortedPayments.size} Payments")
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// TAB 4: EMIS TAB CONTENT
// ─────────────────────────────────────────────────────────────────

@Composable
private fun CardEmisTabContent(
    emis: List<CreditCardEmi>,
    card: CreditCard,
    currency: CurrencyConfig,
    onNavigate: (String) -> Unit
) {
    if (emis.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Payments,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "No active EMIs on this card",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Convert eligible purchases into flexible monthly installments with transparent interest tracking.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equated Monthly Installments (${emis.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onNavigate(Screen.EmiList.createRoute(card.id)) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("EMI Manager")
                }
            }

            emis.forEach { emi ->
                val isActive = emi.status == EmiStatus.ACTIVE
                val progress = (emi.installmentsPaid.toFloat() / emi.tenureMonths.coerceAtLeast(1)).coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Screen.EmiDetails.createRoute(emi.id)) }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = emi.merchantOrTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (isActive) Indigo500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant
                            ) {
                                Text(
                                    text = emi.status.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Indigo500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Installment",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = "${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currency.symbol, card.currencyCode)}/mo",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Remaining Principal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Amber500,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = CurrencyFormatter.format(emi.remainingPrincipalMinor, currency.symbol, card.currencyCode),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                            }
                        }

                        // Progress Bar & Tenure
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(5.dp),
                            color = Indigo500,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Paid ${emi.installmentsPaid} of ${emi.tenureMonths} Months (${emi.remainingInstallments} left)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                            Text(
                                text = if (emi.annualInterestRate > 0) "${emi.annualInterestRate}% APR" else "0% APR (No Cost)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (emi.annualInterestRate == 0f) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// CARD DETAILS HELPER COMPONENTS
// ─────────────────────────────────────────────────────────────────

@Composable
private fun OverviewDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}


@Composable
private fun CardDocumentsTabContent(
    card: CreditCard,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val documents by viewModel.getVaultDocumentsForAccount(cardId = card.id)
        .collectAsState(initial = emptyList())
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Card Documents & Vault",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${documents.size} attached documents & statements",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = {
                    onNavigate(Screen.AddEditVaultDocument.createRoute(cardId = card.id))
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Attach Document", fontSize = 12.sp)
            }
        }

        if (documents.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.FolderShared,
                        contentDescription = null,
                        tint = KapturePrimaryPurple,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        "No Documents Linked to This Card",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Store card statements, fee waiver approvals, cardholder agreements, or payment proofs securely encrypted in your vault.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            onNavigate(Screen.AddEditVaultDocument.createRoute(cardId = card.id))
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add First Document")
                    }
                }
            }
        } else {
            documents.forEach { doc ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNavigate(Screen.AddEditVaultDocument.createRoute(documentId = doc.id))
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = KapturePrimaryPurple,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        doc.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${doc.institutionName} â€¢ ${doc.documentType}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (!doc.fileUri.isNullOrBlank()) {
                                IconButton(
                                    onClick = {
                                        try {
                                            val file = java.io.File(doc.fileUri)
                                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                file
                                            )
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(
                                                    uri,
                                                    if (file.name.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/*"
                                                )
                                                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                                            }
                                            context.startActivity(Intent.createChooser(viewIntent, "View Document"))
                                        } catch (e: Exception) {
                                            android.widget.Toast.makeText(context, "Could not open document", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Outlined.AttachFile,
                                        contentDescription = "Open Attachment",
                                        tint = KapturePrimaryPurple
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (doc.originalLocation.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(doc.originalLocation, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            val exp = doc.getExpiryStatus()
                            if (exp != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (exp.isUrgent) Color(0xFFFEE2E2) else Color(0xFFF1F5F9)
                                ) {
                                    Text(
                                        exp.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (exp.isUrgent) Color(0xFFDC2626) else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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