package com.creditcardmanager.app.ui.screens.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CardSortOption
import com.creditcardmanager.app.domain.calculation.InterestFreeEngine
import com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine
import com.creditcardmanager.app.domain.detection.CardVariantDetector
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.ui.components.CardVisual
import com.creditcardmanager.app.ui.components.FinancialRecordVisualCard
import com.creditcardmanager.app.ui.components.STANDARD_CARD_ASPECT_RATIO
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

/**
 * Filter cards by financial balance & EMI position.
 */
enum class CardPositionFilter(val displayName: String) {
    ALL("All Cards"),
    ACTIVE_EMIS("With Active EMIs"),
    BILLED_DUE("With Billed Balance"),
    UNBILLED("With Unbilled Spending"),
    OVERDUE("Past Due"),
    HIGH_UTILIZATION("High Util (>30%)")
}

/**
 * Resolves the display variant name for a card using CardVariantDetector
 * with graceful fallback to nickname, cardType, or bank-based description.
 */
private fun resolveCardVariantName(card: CreditCard): String {
    val detected = CardVariantDetector.detectVariant(
        bankName = card.bankName,
        nickname = card.nickname
    )
    if (detected != null) {
        return detected.variantName
    }
    if (card.nickname.isNotBlank()) {
        return card.nickname.trim()
    }
    if (card.cardType.isNotBlank() &&
        !card.cardType.equals("Rewards", ignoreCase = true) &&
        !card.cardType.equals("Credit", ignoreCase = true)
    ) {
        return card.cardType.trim()
    }
    return if (card.bankName.isNotBlank()) "${card.bankName} Card" else "Standard Card"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCardsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val cardInfos by viewModel.allCardBalanceInfos.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val selectedSpendRecommendationDate by viewModel.selectedSpendRecommendationDate.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    // ─────────────────────────────────────────────────────────────
    // Categorize Financial Records across all 6 financial modules
    // ─────────────────────────────────────────────────────────────
    val bankAccounts = remember(activeRecords) {
        activeRecords.filter { it.category == FinancialCategory.BANK_ACCOUNT }
    }

    val wallets = remember(activeRecords) {
        activeRecords.filter { it.category == FinancialCategory.WALLET }
    }

    val depositsAndSchemes = remember(activeRecords) {
        activeRecords.filter {
            it.category == FinancialCategory.FIXED_DEPOSIT ||
            it.category == FinancialCategory.RECURRING_DEPOSIT ||
            it.category == FinancialCategory.PPF ||
            it.category == FinancialCategory.EPF ||
            it.category == FinancialCategory.NPS ||
            it.category == FinancialCategory.GOVT_SCHEME
        }
    }

    val investmentsAndGold = remember(activeRecords) {
        activeRecords.filter {
            it.category == FinancialCategory.MUTUAL_FUND ||
            it.category == FinancialCategory.STOCK_ETF ||
            it.category == FinancialCategory.GOLD ||
            it.category == FinancialCategory.SILVER
        }
    }

    val otherAssetsAndLiabilities = remember(activeRecords) {
        activeRecords.filter {
            it.category == FinancialCategory.LOAN ||
            it.category == FinancialCategory.INSURANCE ||
            it.category == FinancialCategory.PROPERTY ||
            it.category == FinancialCategory.VEHICLE ||
            it.category == FinancialCategory.OTHER
        }
    }

    var showArchivedCards by remember { mutableStateOf(false) }
    var showAddAccountSheet by remember { mutableStateOf(false) }

    // Single unified Filter & Sort state for Credit Cards
    var showFilterSheet by remember { mutableStateOf(false) }
    var currentSort by remember { mutableStateOf(CardSortOption.LONGEST_GRACE_PERIOD) }
    var selectedBank by remember { mutableStateOf<String?>(null) }
    var selectedNetwork by remember { mutableStateOf<CardNetwork?>(null) }
    var selectedVariant by remember { mutableStateOf<String?>(null) }
    var selectedPositionFilter by remember { mutableStateOf(CardPositionFilter.ALL) }

    val scope = rememberCoroutineScope()
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Map card ID to its clean variant name
    val cardVariantMap = remember(cardInfos) {
        cardInfos.associate { it.card.id to resolveCardVariantName(it.card) }
    }

    // Dynamic card counts across entire portfolio
    val activeCardsCount = remember(cardInfos) { cardInfos.count { !it.card.isArchived } }
    val archivedCardsCount = remember(cardInfos) { cardInfos.count { it.card.isArchived } }

    // Cards in current active/archived scope
    val cardsInScope = remember(cardInfos, showArchivedCards) {
        cardInfos.filter { it.card.isArchived == showArchivedCards }
    }

    // Dynamic counts for financial balance & EMI position
    val cardsWithEmisCount = remember(cardsInScope) { cardsInScope.count { it.activeEmiCount > 0 || it.remainingEmiPrincipalMinor > 0L } }
    val cardsWithBilledCount = remember(cardsInScope) { cardsInScope.count { it.billedStatementBalanceMinor > 0L } }
    val cardsWithUnbilledCount = remember(cardsInScope) { cardsInScope.count { it.unbilledTransactionsMinor > 0L } }
    val cardsWithOverdueCount = remember(cardsInScope) { cardsInScope.count { it.overdueBalanceMinor > 0L } }
    val cardsWithHighUtilCount = remember(cardsInScope) { cardsInScope.count { it.creditUtilizationPercentage >= 30f } }

    // Available Networks with dynamic counts in current scope
    val availableNetworksWithCounts = remember(cardsInScope) {
        cardsInScope
            .groupBy { it.card.network }
            .map { (network, list) -> network to list.size }
            .sortedWith(compareByDescending<Pair<CardNetwork, Int>> { it.second }.thenBy { it.first.displayName })
    }

    // Available Banks with dynamic counts in current scope
    val availableBanksWithCounts = remember(cardsInScope) {
        cardsInScope
            .groupBy { it.card.bankName.ifBlank { "Other Bank" } }
            .map { (bank, list) -> bank to list.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
    }

    // Available Variants with dynamic counts in current scope
    val availableVariantsWithCounts = remember(cardsInScope, cardVariantMap) {
        cardsInScope
            .groupBy { cardVariantMap[it.card.id] ?: "Standard Card" }
            .map { (variant, list) -> variant to list.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
    }

    // Count of currently active filters
    val activeFilterCount = (if (selectedBank != null) 1 else 0) +
            (if (selectedNetwork != null) 1 else 0) +
            (if (selectedVariant != null) 1 else 0) +
            (if (selectedPositionFilter != CardPositionFilter.ALL) 1 else 0) +
            (if (currentSort != CardSortOption.LONGEST_GRACE_PERIOD) 1 else 0)

    // Filter cards by Bank, Network, Variant, and Financial/EMI Position
    val filteredCards = remember(cardsInScope, selectedBank, selectedNetwork, selectedVariant, selectedPositionFilter, cardVariantMap) {
        cardsInScope.filter { cardInfo ->
            val matchesBank = selectedBank == null || cardInfo.card.bankName.equals(selectedBank, ignoreCase = true)
            val matchesNetwork = selectedNetwork == null || cardInfo.card.network == selectedNetwork
            val matchesVariant = selectedVariant == null || cardVariantMap[cardInfo.card.id] == selectedVariant
            val matchesPosition = when (selectedPositionFilter) {
                CardPositionFilter.ALL -> true
                CardPositionFilter.ACTIVE_EMIS -> cardInfo.activeEmiCount > 0 || cardInfo.remainingEmiPrincipalMinor > 0L
                CardPositionFilter.BILLED_DUE -> cardInfo.billedStatementBalanceMinor > 0L
                CardPositionFilter.UNBILLED -> cardInfo.unbilledTransactionsMinor > 0L
                CardPositionFilter.OVERDUE -> cardInfo.overdueBalanceMinor > 0L
                CardPositionFilter.HIGH_UTILIZATION -> cardInfo.creditUtilizationPercentage >= 30f
            }
            matchesBank && matchesNetwork && matchesVariant && matchesPosition
        }
    }

    // Evaluate date-aware recommendations for filtered cards
    val recommendationsForDate = remember(filteredCards, statements, selectedSpendRecommendationDate) {
        val zoneKolkata = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.ZONE_KOLKATA
        val ts = BillingCycleEngine.toStartOfDayMillis(selectedSpendRecommendationDate, zoneKolkata)
        SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = filteredCards,
            purchaseDateMs = ts,
            existingStatements = statements,
            zoneId = zoneKolkata
        )
    }

    val recMap = remember(recommendationsForDate) {
        recommendationsForDate.associateBy { it.card.id }
    }

    // Sort cards according to currentSort
    val sortedCards = remember(filteredCards, currentSort, recommendationsForDate, showArchivedCards) {
        if (showArchivedCards) {
            filteredCards
        } else if (currentSort == CardSortOption.LONGEST_GRACE_PERIOD) {
            recommendationsForDate.map { it.cardBalanceInfo }
        } else {
            InterestFreeEngine.sortCards(filteredCards, currentSort)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Accounts & Cards",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    // Quick access to Financial Details & Discovery
                    IconButton(onClick = { onNavigate(Screen.FinancialDetails.route) }) {
                        Icon(
                            imageVector = Icons.Outlined.Radar,
                            contentDescription = "Discover Financial Assets",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Single unified Filter & Sort action button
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
                                    contentDescription = "Filter & Sort Cards",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filter & Sort Cards"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddAccountSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Financial Account"
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(top = 10.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // ─────────────────────────────────────────────────────────────
            // 1. CREDIT CARDS SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Filter Chips Bar (if active)
                    if (activeFilterCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedPositionFilter != CardPositionFilter.ALL) {
                                FilterChip(
                                    selected = true,
                                    onClick = { selectedPositionFilter = CardPositionFilter.ALL },
                                    label = { Text(selectedPositionFilter.displayName) },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                            if (selectedBank != null) {
                                FilterChip(
                                    selected = true,
                                    onClick = { selectedBank = null },
                                    label = { Text(selectedBank!!) },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                            if (selectedNetwork != null) {
                                FilterChip(
                                    selected = true,
                                    onClick = { selectedNetwork = null },
                                    label = { Text(selectedNetwork!!.displayName) },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                            if (selectedVariant != null) {
                                FilterChip(
                                    selected = true,
                                    onClick = { selectedVariant = null },
                                    label = { Text(selectedVariant!!) },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                            if (currentSort != CardSortOption.LONGEST_GRACE_PERIOD) {
                                FilterChip(
                                    selected = true,
                                    onClick = { currentSort = CardSortOption.LONGEST_GRACE_PERIOD },
                                    label = { Text(currentSort.displayName) },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                            TextButton(
                                onClick = {
                                    selectedBank = null
                                    selectedNetwork = null
                                    selectedVariant = null
                                    selectedPositionFilter = CardPositionFilter.ALL
                                    currentSort = CardSortOption.LONGEST_GRACE_PERIOD
                                }
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    CategoryCardCarousel(
                        title = "Credit Cards",
                        count = cardsInScope.size,
                        onSeeAllClick = { onNavigate(Screen.CreditCardsBillingSettings.route) },
                        onAddClick = { onNavigate(Screen.AddCard.route) },
                        emptyAddLabel = "Add Credit Card",
                        emptyDescription = "Add or scan your credit cards to monitor spending, limits, and billing cycles.",
                        items = sortedCards
                    ) { cardInfo, page ->
                        val rec = recMap[cardInfo.card.id]
                        val isTop = !showArchivedCards && page == 0 && sortedCards.size > 1 &&
                                currentSort == CardSortOption.LONGEST_GRACE_PERIOD &&
                                (rec?.isTopRecommended == true || (!cardInfo.billingCycleInfo.isOverdue && cardInfo.availableCreditMinor > 0L))
                        val rank = if (!showArchivedCards && currentSort == CardSortOption.LONGEST_GRACE_PERIOD) (rec?.ranking ?: (page + 1)) else null
                        val interestFreeDays = rec?.totalInterestFreeDays ?: cardInfo.billingCycleInfo.estimatedInterestFreeDaysRemaining

                        CardVisual(
                            card = cardInfo.card,
                            cardHolderName = userProfile?.displayName?.uppercase(),
                            availableCreditMinor = cardInfo.availableCreditMinor,
                            totalOutstandingMinor = cardInfo.totalUsedCreditMinor,
                            totalSpentMinor = cardInfo.unbilledTransactionsMinor + cardInfo.billedStatementBalanceMinor,
                            creditUtilizationPercentage = cardInfo.creditUtilizationPercentage,
                            billingCycleInfo = cardInfo.billingCycleInfo,
                            isTopSpendingCard = isTop,
                            spendingRank = rank,
                            overrideInterestFreeDays = interestFreeDays,
                            recommendation = if (showArchivedCards) null else rec,
                            onClick = { onNavigate(Screen.CardDetails.createRoute(cardInfo.card.id)) },
                            onNavigate = onNavigate,
                            onArchiveToggle = { archive -> viewModel.toggleCardArchive(cardInfo.card.id, archive) }
                        )
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 2. BANK ACCOUNTS SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                CategoryCardCarousel(
                    title = "Bank Accounts",
                    count = bankAccounts.size,
                    onSeeAllClick = { onNavigate(Screen.BankAccounts.route) },
                    onAddClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "BANK_ACCOUNT")) },
                    emptyAddLabel = "Add Bank Account",
                    emptyDescription = "Add savings or current accounts to monitor balances and debits.",
                    items = bankAccounts
                ) { account, _ ->
                    FinancialRecordVisualCard(
                        record = account,
                        holderName = userProfile?.displayName,
                        currencySymbol = currency.symbol,
                        currencyCode = currency.code,
                        onClick = { onNavigate(Screen.BankAccountDetails.createRoute(account.id)) }
                    )
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 3. DIGITAL WALLETS SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                CategoryCardCarousel(
                    title = "Digital Wallets",
                    count = wallets.size,
                    onSeeAllClick = { onNavigate(Screen.WalletsModule.route) },
                    onAddClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "WALLET")) },
                    emptyAddLabel = "Add Digital Wallet",
                    emptyDescription = "Track Paytm, Amazon Pay, PhonePe, and digital wallet balances.",
                    items = wallets
                ) { wallet, _ ->
                    FinancialRecordVisualCard(
                        record = wallet,
                        holderName = userProfile?.displayName,
                        currencySymbol = currency.symbol,
                        currencyCode = currency.code,
                        onClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(wallet.id, wallet.category.name)) }
                    )
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 4. FIXED DEPOSITS & GOVERNMENT SCHEMES SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                CategoryCardCarousel(
                    title = "Fixed Deposits & Govt Schemes",
                    count = depositsAndSchemes.size,
                    onSeeAllClick = { onNavigate(Screen.DepositsSchemesModule.route) },
                    onAddClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "FIXED_DEPOSIT")) },
                    emptyAddLabel = "Add Deposit / Scheme",
                    emptyDescription = "Track term deposits, PPF, EPF, NPS, and government savings schemes.",
                    items = depositsAndSchemes
                ) { scheme, _ ->
                    FinancialRecordVisualCard(
                        record = scheme,
                        holderName = userProfile?.displayName,
                        currencySymbol = currency.symbol,
                        currencyCode = currency.code,
                        onClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(scheme.id, scheme.category.name)) }
                    )
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 5. INVESTMENTS & GOLD SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                CategoryCardCarousel(
                    title = "Investments & Gold",
                    count = investmentsAndGold.size,
                    onSeeAllClick = { onNavigate(Screen.InvestmentsGoldModule.route) },
                    onAddClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "MUTUAL_FUND")) },
                    emptyAddLabel = "Add Investment",
                    emptyDescription = "Track mutual funds, Demat stocks, ETFs, and gold holdings.",
                    items = investmentsAndGold
                ) { holding, _ ->
                    FinancialRecordVisualCard(
                        record = holding,
                        holderName = userProfile?.displayName,
                        currencySymbol = currency.symbol,
                        currencyCode = currency.code,
                        onClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(holding.id, holding.category.name)) }
                    )
                }
            }

            // ─────────────────────────────────────────────────────────────
            // 6. OTHER ASSETS & LIABILITIES SECTION
            // ─────────────────────────────────────────────────────────────
            item {
                CategoryCardCarousel(
                    title = "Other Assets & Liabilities",
                    count = otherAssetsAndLiabilities.size,
                    onSeeAllClick = { onNavigate(Screen.OtherAssetsLiabilitiesModule.route) },
                    onAddClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "OTHER")) },
                    emptyAddLabel = "Add Asset / Liability",
                    emptyDescription = "Track active loans, insurance policies, property, and vehicle assets.",
                    items = otherAssetsAndLiabilities
                ) { asset, _ ->
                    FinancialRecordVisualCard(
                        record = asset,
                        holderName = userProfile?.displayName,
                        currencySymbol = currency.symbol,
                        currencyCode = currency.code,
                        onClick = { onNavigate(Screen.AddEditFinancialRecord.createRoute(asset.id, asset.category.name)) }
                    )
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Quick "Add Financial Account" Bottom Sheet
    // ─────────────────────────────────────────────────────────────
    if (showAddAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddAccountSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Financial Account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { showAddAccountSheet = false },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AddAccountTypeRow(
                            icon = Icons.Outlined.CreditCard,
                            title = "Credit Card",
                            subtitle = "Add credit card limits, bill dates & APR",
                            iconColor = Color(0xFF2563EB),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddCard.route)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        AddAccountTypeRow(
                            icon = Icons.Outlined.AccountBalance,
                            title = "Bank Account",
                            subtitle = "Savings, current, or salary bank account",
                            iconColor = Color(0xFF0284C7),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "BANK_ACCOUNT"))
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        AddAccountTypeRow(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            title = "Digital Wallet",
                            subtitle = "Paytm, PhonePe, Amazon Pay, or MobiKwik",
                            iconColor = Color(0xFF0D9488),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "WALLET"))
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        AddAccountTypeRow(
                            icon = Icons.Outlined.Savings,
                            title = "Fixed Deposit & Govt Scheme",
                            subtitle = "Term deposits, PPF, EPF, NPS, Post Office",
                            iconColor = Color(0xFF10B981),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "FIXED_DEPOSIT"))
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        AddAccountTypeRow(
                            icon = Icons.Outlined.PieChart,
                            title = "Investments & Gold",
                            subtitle = "Mutual funds, stocks, ETFs, Demat & gold",
                            iconColor = Color(0xFFF59E0B),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "MUTUAL_FUND"))
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        AddAccountTypeRow(
                            icon = Icons.Outlined.ReceiptLong,
                            title = "Other Assets & Liabilities",
                            subtitle = "Loans, insurance policies, property & assets",
                            iconColor = Color(0xFFF43F5E),
                            onClick = {
                                showAddAccountSheet = false
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = "OTHER"))
                            }
                        )
                    }
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Single Unified Filter & Sort Bottom Sheet for Credit Cards
    // ─────────────────────────────────────────────────────────────
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = filterSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Filter & Sort Credit Cards",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeFilterCount > 0) {
                            Text(
                                text = "$activeFilterCount active filters applied",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (activeFilterCount > 0) {
                        TextButton(
                            onClick = {
                                selectedBank = null
                                selectedNetwork = null
                                selectedVariant = null
                                selectedPositionFilter = CardPositionFilter.ALL
                                currentSort = CardSortOption.LONGEST_GRACE_PERIOD
                            }
                        ) {
                            Text("Reset", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                // Sort Options
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SORT ORDER",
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
                        CardSortOption.entries.forEach { option ->
                            val isSelected = currentSort == option
                            FilterChip(
                                selected = isSelected,
                                onClick = { currentSort = option },
                                label = { Text(option.displayName) },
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

                // Financial Balance & EMI Position Filter
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CARD FINANCIAL POSITION",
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
                        CardPositionFilter.entries.forEach { filter ->
                            val isSelected = selectedPositionFilter == filter
                            val count = when (filter) {
                                CardPositionFilter.ALL -> cardsInScope.size
                                CardPositionFilter.ACTIVE_EMIS -> cardsWithEmisCount
                                CardPositionFilter.BILLED_DUE -> cardsWithBilledCount
                                CardPositionFilter.UNBILLED -> cardsWithUnbilledCount
                                CardPositionFilter.OVERDUE -> cardsWithOverdueCount
                                CardPositionFilter.HIGH_UTILIZATION -> cardsWithHighUtilCount
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPositionFilter = filter },
                                label = { Text("${filter.displayName} ($count)") },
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

                // Bank Filter
                if (availableBanksWithCounts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ISSUING BANK",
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
                                selected = selectedBank == null,
                                onClick = { selectedBank = null },
                                label = { Text("All Banks (${cardsInScope.size})") }
                            )
                            availableBanksWithCounts.forEach { (bankName, count) ->
                                val isSelected = selectedBank == bankName
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedBank = if (isSelected) null else bankName
                                    },
                                    label = { Text("$bankName ($count)") },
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

                // Network Filter
                if (availableNetworksWithCounts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CARD NETWORK",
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
                                selected = selectedNetwork == null,
                                onClick = { selectedNetwork = null },
                                label = { Text("All Networks (${cardsInScope.size})") }
                            )
                            availableNetworksWithCounts.forEach { (network, count) ->
                                val isSelected = selectedNetwork == network
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedNetwork = if (isSelected) null else network
                                    },
                                    label = { Text("${network.displayName} ($count)") },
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

                // Variant Filter
                if (availableVariantsWithCounts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CARD VARIANT",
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
                                selected = selectedVariant == null,
                                onClick = { selectedVariant = null },
                                label = { Text("All Variants (${cardsInScope.size})") }
                            )
                            availableVariantsWithCounts.forEach { (variantName, count) ->
                                val isSelected = selectedVariant == variantName
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedVariant = if (isSelected) null else variantName
                                    },
                                    label = { Text("$variantName ($count)") },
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                // Action CTA
                Button(
                    onClick = {
                        scope.launch { filterSheetState.hide() }.invokeOnCompletion {
                            showFilterSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Show ${sortedCards.size} Cards",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Reusable Category Card Carousel showing one card at a time with smooth horizontal
 * swipe, pagination dots, left/right navigation arrows, and a clear category heading with count and "See All".
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun <T> CategoryCardCarousel(
    title: String,
    count: Int,
    onSeeAllClick: () -> Unit,
    onAddClick: () -> Unit,
    emptyAddLabel: String,
    emptyDescription: String,
    items: List<T>,
    cardContent: @Composable (item: T, page: Int) -> Unit
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Category Header: Title (Count) ────────── "See All >"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            TextButton(
                onClick = onSeeAllClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "See All",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (items.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { items.size })

            // Display ONE card at a time with full width & standard physical card aspect ratio
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                pageSpacing = 16.dp,
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) { page ->
                cardContent(items[page], page)
            }

            // Pagination Dots and Navigation Arrows
            if (items.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Card",
                            tint = if (pagerState.currentPage > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(items.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    }
                                    .size(
                                        width = if (isSelected) 18.dp else 6.dp,
                                        height = 6.dp
                                    )
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < items.size - 1) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        enabled = pagerState.currentPage < items.size - 1,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Card",
                            tint = if (pagerState.currentPage < items.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            // Elegant Empty Card preserving exact original physical dimensions
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(STANDARD_CARD_ASPECT_RATIO),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No $title Added Yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = emptyDescription,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onAddClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = emptyAddLabel,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable action row in the "Add Financial Account" sheet.
 */
@Composable
private fun AddAccountTypeRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
