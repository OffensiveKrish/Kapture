package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import androidx.compose.ui.platform.LocalContext
import com.creditcardmanager.app.domain.finance.PrimaryFinancialCategory
import com.creditcardmanager.app.domain.finance.FinancialSyncSource
import com.creditcardmanager.app.domain.finance.SyncStatus
import com.creditcardmanager.app.domain.finance.SourceSyncState
import com.creditcardmanager.app.domain.finance.AssetMatchStatus
import com.creditcardmanager.app.domain.finance.DiscoveredAssetItem
import com.creditcardmanager.app.domain.finance.AccountAggregatorConsent
import com.creditcardmanager.app.domain.finance.SmartAssetDiscoveryEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.FinancialBrandAssets
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.components.OfficialCardNetworkLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalFinanceHubScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val netWorth by viewModel.netWorthSummary.collectAsState()
    val records by viewModel.activeFinancialRecords.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val cardBalances by viewModel.cardBalanceInfos.collectAsState()
    val cardBalanceMap = remember(cardBalances) { cardBalances.associateBy { it.card.id } }
    val currency by viewModel.currencyConfig.collectAsState()

    val discoveredCandidates by viewModel.discoveredAssetCandidates.collectAsState()
    val isScanning by viewModel.isAssetDiscoveryScanning.collectAsState()
    val syncStates by viewModel.sourceSyncStates.collectAsState()
    val aaConsent by viewModel.aaConsent.collectAsState()
    val syncMessage by viewModel.assetSyncMessage.collectAsState()

    var showAccountTypePicker by remember { mutableStateOf(false) }
    var showDiscoveredReviewSheet by remember { mutableStateOf(false) }
    var showAaConsentSheet by remember { mutableStateOf(false) }
    var selectedCategoryForDetail by remember { mutableStateOf<FinancialCategory?>(null) }
    var recordToQuickUpdate by remember { mutableStateOf<FinancialRecord?>(null) }
    var newBalanceInputText by remember { mutableStateOf("") }
    
    // 0: All, 1: Assets, 2: Liabilities, 3: Insights
    var selectedTabFilter by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSortOption by remember { mutableStateOf(0) } // 0: Highest, 1: Lowest, 2: A-Z, 3: Recent
    var selectedSourceFilter by remember { mutableStateOf("ALL") } // ALL, SYNCED, MANUAL

    val isMasked = false

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Net Worth Overview",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAccountTypePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Asset",
                            tint = MaterialTheme.colorScheme.primary
                        )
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
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Net Worth Executive Summary Card
            item {
                val hasDemoRecords = records.any { it.providerStatus == FinancialRecordProviderStatus.DEMO } || (aaConsent?.isConsentActive == true)
                NetWorthExecutiveCard(
                    netWorth = netWorth,
                    currencyCode = currency.code,
                    hasDemoData = hasDemoRecords
                )
            }

            // 2. Financial Synchronization Live Status Bar
            item {
                FinancialSyncStatusBar(
                    syncStates = syncStates,
                    isScanning = isScanning,
                    aaConsent = aaConsent,
                    onDiscoverClick = {
                        onNavigate(Screen.FinancialAccountDetection.route)
                    },
                    onManageAaClick = {
                        showAaConsentSheet = true
                    }
                )
            }

            // 3. Newly Discovered Records Banner (if any pending confirmation)
            if (discoveredCandidates.isNotEmpty()) {
                item {
                    DiscoveredRecordsHighlightBanner(
                        candidateCount = discoveredCandidates.size,
                        onReviewClick = { showDiscoveredReviewSheet = true }
                    )
                }
            }

            // 4. Sync Notification / Status Toast Banner
            syncMessage?.let { msg ->
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.clearAssetSyncMessage() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // 5. Modern Compact Segmented Nav Tabs: All / Assets / Liabilities / Insights
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SegmentedNavPill(
                        selected = selectedTabFilter == 0,
                        label = "All (${netWorth.assetCount + netWorth.liabilityCount})",
                        onClick = { selectedTabFilter = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedNavPill(
                        selected = selectedTabFilter == 1,
                        label = "Assets (${netWorth.assetCount})",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        iconTint = Emerald500,
                        onClick = { selectedTabFilter = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedNavPill(
                        selected = selectedTabFilter == 2,
                        label = "Liab. (${netWorth.liabilityCount})",
                        icon = Icons.AutoMirrored.Filled.TrendingDown,
                        iconTint = Rose500,
                        onClick = { selectedTabFilter = 2 },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedNavPill(
                        selected = selectedTabFilter == 3,
                        label = "Insights",
                        icon = Icons.Default.AutoAwesome,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = { selectedTabFilter = 3 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedTabFilter == 3) {
                // INSIGHTS VIEW
                item {
                    PersonalFinanceInsightsView(
                        netWorth = netWorth,
                        records = records,
                        cards = cards,
                        cardBalances = cardBalances,
                        currencyCode = currency.code,
                        isMasked = isMasked,
                        onNavigate = onNavigate
                    )
                }
            } else {
                // ACCOUNTS & CATEGORIES VIEW with Search & Filter
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Search & Sort Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { innerTextField ->
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "Search accounts, banks, notes...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                )
                                            }
                                            innerTextField()
                                        }
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(20.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }

                            // Sort dropdown
                            var showSortMenu by remember { mutableStateOf(false) }
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.clickable { showSortMenu = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = when (selectedSortOption) {
                                                0 -> "Highest"
                                                1 -> "Lowest"
                                                2 -> "A-Z"
                                                else -> "Recent"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                    DropdownMenuItem(text = { Text("Balance: High to Low") }, onClick = { selectedSortOption = 0; showSortMenu = false })
                                    DropdownMenuItem(text = { Text("Balance: Low to High") }, onClick = { selectedSortOption = 1; showSortMenu = false })
                                    DropdownMenuItem(text = { Text("Name: A to Z") }, onClick = { selectedSortOption = 2; showSortMenu = false })
                                    DropdownMenuItem(text = { Text("Recently Updated") }, onClick = { selectedSortOption = 3; showSortMenu = false })
                                }
                            }
                        }

                        // Source Filters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "ALL" to "All Sources",
                                "SYNCED" to "Synced / Detected",
                                "MANUAL" to "Manual Entry"
                            ).forEach { (code, label) ->
                                val isSel = selectedSourceFilter == code
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable { selectedSourceFilter = code }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Stale Accounts Warning if any
                if (netWorth.staleAccountsCount > 0) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Amber500.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${netWorth.staleAccountsCount} account balance${if (netWorth.staleAccountsCount > 1) "s haven't" else " hasn't"} been refreshed in > 60 days.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Filtered & Sorted Asset & Liability Categories
                val filteredRecords = records.filter { rec ->
                    val matchesSearch = searchQuery.isBlank() ||
                        rec.accountName.contains(searchQuery, ignoreCase = true) ||
                        rec.institutionOrIssuer.contains(searchQuery, ignoreCase = true) ||
                        rec.notes.contains(searchQuery, ignoreCase = true) ||
                        (rec.accountNumberMasked?.contains(searchQuery, ignoreCase = true) == true)
                    val matchesSource = when (selectedSourceFilter) {
                        "SYNCED" -> rec.source != FinancialRecordSource.MANUAL
                        "MANUAL" -> rec.source == FinancialRecordSource.MANUAL
                        else -> true
                    }
                    matchesSearch && matchesSource
                }.let { list ->
                    when (selectedSortOption) {
                        0 -> list.sortedByDescending { it.displayBalanceMinor }
                        1 -> list.sortedBy { it.displayBalanceMinor }
                        2 -> list.sortedBy { it.accountName.lowercase() }
                        else -> list.sortedByDescending { it.lastUpdatedTimestamp }
                    }
                }

                val filteredCards = cards.filter { card ->
                    val matchesSearch = searchQuery.isBlank() ||
                        card.nickname.contains(searchQuery, ignoreCase = true) ||
                        card.bankName.contains(searchQuery, ignoreCase = true) ||
                        (card.lastFourDigits?.contains(searchQuery, ignoreCase = true) == true)
                    val matchesSource = when (selectedSourceFilter) {
                        "MANUAL" -> false
                        else -> true
                    }
                    matchesSearch && matchesSource
                }.let { list ->
                    when (selectedSortOption) {
                        0 -> list.sortedByDescending { cardBalanceMap[it.id]?.estimatedCurrentBalanceMinor ?: it.creditLimitMinor }
                        1 -> list.sortedBy { cardBalanceMap[it.id]?.estimatedCurrentBalanceMinor ?: it.creditLimitMinor }
                        2 -> list.sortedBy { it.nickname.lowercase() }
                        else -> list.sortedByDescending { it.updatedAt }
                    }
                }

                val displayedCategories = getOrderedCategories(selectedTabFilter).filter { cat ->
                    if (searchQuery.isNotBlank() || selectedSourceFilter != "ALL") {
                        val hasRecs = filteredRecords.any { it.category == cat }
                        val hasCards = cat == FinancialCategory.CREDIT_CARD && filteredCards.isNotEmpty()
                        hasRecs || hasCards
                    } else {
                        true
                    }
                }

                if (displayedCategories.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("No matching accounts found", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Try clearing your search query or filter.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(onClick = { searchQuery = ""; selectedSourceFilter = "ALL" }) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    }
                } else {
                    items(displayedCategories) { cat ->
                        val categoryRecords = filteredRecords.filter { it.category == cat }
                        val isCreditCard = cat == FinancialCategory.CREDIT_CARD
                        val categoryTotal = if (isCreditCard) {
                            filteredCards.sumOf { cardBalanceMap[it.id]?.estimatedCurrentBalanceMinor ?: 0L }
                        } else {
                            categoryRecords.sumOf { it.currentBalanceMinor }
                        }
                        val itemCount = if (isCreditCard) filteredCards.size else categoryRecords.size

                        AssetCategoryPillCard(
                            category = cat,
                            records = categoryRecords,
                            cards = if (isCreditCard) filteredCards else emptyList(),
                            cardBalances = cardBalanceMap,
                            totalBalanceMinor = categoryTotal,
                            itemCount = itemCount,
                            currencyCode = currency.code,
                            isMasked = isMasked,
                            onAddOrConnect = {
                                if (isCreditCard) {
                                    onNavigate(Screen.AddCard.route)
                                } else {
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = cat.name))
                                }
                            },
                            onCategoryClick = {
                                if (itemCount > 0) {
                                    selectedCategoryForDetail = if (selectedCategoryForDetail == cat) null else cat
                                } else {
                                    if (isCreditCard) {
                                        onNavigate(Screen.AddCard.route)
                                    } else {
                                        onNavigate(Screen.AddEditFinancialRecord.createRoute(initialCategory = cat.name))
                                    }
                                }
                            },
                            isExpanded = selectedCategoryForDetail == cat,
                            onRecordQuickUpdate = { rec ->
                                recordToQuickUpdate = rec
                                newBalanceInputText = (rec.currentBalanceMinor / 100.0).toString()
                            },
                            onRecordEdit = { rec ->
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(recordId = rec.id))
                            },
                            onRecordDelete = { rec ->
                                viewModel.deleteFinancialRecord(rec.id)
                            },
                            onCardClick = { cardId ->
                                onNavigate(Screen.CardDetails.createRoute(cardId))
                            }
                        )
                    }
                }
            }
        }
    }

    // 1. Modal Bottom Sheet: Add Account Type Picker (6 Primary Categories)
    val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    if (showAccountTypePicker) {
        ModalBottomSheet(
            onDismissRequest = { showAccountTypePicker = false },
            sheetState = pickerSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AddAccountPickerSheet(
                onSelectType = { targetRoute ->
                    showAccountTypePicker = false
                    onNavigate(targetRoute)
                },
                onAutoDiscoverCategory = { primaryCategory ->
                    showAccountTypePicker = false
                    onNavigate(Screen.FinancialAccountDetection.route)
                },
                onImportStatement = {
                    showAccountTypePicker = false
                    onNavigate(Screen.ImportData.route)
                },
                onDismiss = { showAccountTypePicker = false }
            )
        }
    }

    // 2. Modal Bottom Sheet: Discovered Assets & Proposed Updates Review
    val reviewSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    if (showDiscoveredReviewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDiscoveredReviewSheet = false },
            sheetState = reviewSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DiscoveredAssetsReviewSheet(
                candidates = discoveredCandidates,
                isScanning = isScanning,
                onConfirm = { candidate, customNickname, customAmount, customCategory ->
                    viewModel.confirmDiscoveredAsset(candidate, customNickname, customAmount, customCategory)
                },
                onDismissCandidate = { candidateId ->
                    viewModel.dismissDiscoveredAsset(candidateId)
                },
                onConfirmAll = {
                    discoveredCandidates.forEach { candidate ->
                        viewModel.confirmDiscoveredAsset(candidate)
                    }
                    showDiscoveredReviewSheet = false
                },
                onDismissAll = {
                    viewModel.clearAllDiscoveredAssets()
                    showDiscoveredReviewSheet = false
                },
                onDismiss = { showDiscoveredReviewSheet = false }
            )
        }
    }

    // 3. Modal Bottom Sheet: RBI Account Aggregator (AA) Consent Setup
    val aaSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    if (showAaConsentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAaConsentSheet = false },
            sheetState = aaSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AccountAggregatorConsentSheet(
                currentConsent = aaConsent,
                onSubmitConsent = { mobile, pan, selectedCategories, handle ->
                    viewModel.initiateAccountAggregatorDiscovery(
                        context = context,
                        mobile = mobile,
                        pan = pan,
                        selectedCategories = selectedCategories,
                        userHandle = handle
                    )
                    showAaConsentSheet = false
                    showDiscoveredReviewSheet = true
                },
                onRevokeConsent = {
                    viewModel.revokeAccountAggregatorConsent()
                },
                onDismiss = { showAaConsentSheet = false }
            )
        }
    }

    // Quick Update Balance Dialog
    recordToQuickUpdate?.let { rec ->
        AlertDialog(
            onDismissRequest = { recordToQuickUpdate = null },
            title = { Text("Update Balance") },
            text = {
                Column {
                    Text(
                        text = "${rec.accountName} (${rec.institutionOrIssuer})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newBalanceInputText,
                        onValueChange = { newBalanceInputText = it },
                        label = { Text("Current Balance / Value (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = (newBalanceInputText.toDoubleOrNull() ?: 0.0) * 100.0
                        viewModel.updateFinancialRecordBalance(rec.id, amount.toLong())
                        recordToQuickUpdate = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToQuickUpdate = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NetWorthExecutiveCard(
    netWorth: com.creditcardmanager.app.domain.finance.NetWorthSummary,
    currencyCode: String,
    hasDemoData: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Label, MoM Growth Pill, Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ESTIMATED NET WORTH",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Month-over-Month Comparison Badge
                    if (netWorth.monthlyChangeMinor != null && netWorth.monthlyChangePercentage != null) {
                        val isPositive = netWorth.monthlyChangeMinor >= 0L
                        val momColor = if (isPositive) Emerald500 else Rose500
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = momColor.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(11.dp),
                                    tint = momColor
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${if (isPositive) "+" else ""}${"%.1f".format(netWorth.monthlyChangePercentage)}% MoM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = momColor
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Baseline period",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (hasDemoData) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Amber500.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "DEMO DATA",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Prominent Net Worth Amount
            val netWorthFormatted = CurrencyFormatter.format(netWorth.netWorthMinor, currencyCode)
            Text(
                text = netWorthFormatted,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (netWorth.netWorthMinor >= 0) MaterialTheme.colorScheme.onSurface else Rose500
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Transparent Calculation Equation Bar: Total Assets − Total Liabilities = Net Worth
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL ASSETS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyFormatter.format(netWorth.totalAssetsMinor, currencyCode),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                    }

                    Text(
                        text = "−",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column {
                        Text(
                            text = "TOTAL LIABILITIES",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyFormatter.format(netWorth.totalLiabilitiesMinor, currencyCode),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Rose500
                        )
                    }

                    Text(
                        text = "=",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "NET POSITION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyFormatter.format(netWorth.netWorthMinor, currencyCode),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (netWorth.netWorthMinor >= 0) MaterialTheme.colorScheme.primary else Rose500
                        )
                    }
                }
            }

            // Emergency Runway Banner (only shown when data is sufficient & meaningful)
            val runway = netWorth.liquidRunwayMonths
            if (runway != null && runway > 0.0) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Emerald500.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Emerald500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Emergency Runway: %.1f months of liquid expense coverage".format(runway),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald500
                            )
                            Text(
                                text = "Based on ₹%s liquid reserves vs avg monthly card spends".format(
                                    CurrencyFormatter.format(netWorth.totalLiquidAssetsMinor, currencyCode)
                                ),
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (hasDemoData) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Net worth includes demo simulated accounts (Account Aggregator sandbox).",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedNavPill(
    selected: Boolean,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = if (selected) Color.White else iconTint
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AssetCategoryPillCard(
    category: FinancialCategory,
    records: List<FinancialRecord>,
    cards: List<CreditCard> = emptyList(),
    cardBalances: Map<String, com.creditcardmanager.app.domain.model.CardBalanceInfo> = emptyMap(),
    totalBalanceMinor: Long,
    itemCount: Int,
    currencyCode: String,
    isMasked: Boolean,
    onAddOrConnect: () -> Unit,
    onCategoryClick: () -> Unit,
    isExpanded: Boolean,
    onRecordQuickUpdate: (FinancialRecord) -> Unit,
    onRecordEdit: (FinancialRecord) -> Unit,
    onRecordDelete: (FinancialRecord) -> Unit,
    onCardClick: (String) -> Unit = {}
) {
    val isCreditCard = category == FinancialCategory.CREDIT_CARD

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCategoryClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Category Badge with proper icon and curated category color
                    FinancialBrandAssets.FinancialCategoryBadge(
                        category = category,
                        size = 40.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val (chipLabel, chipBg, chipFg) = when {
                                isCreditCard -> Triple("Live", MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), MaterialTheme.colorScheme.primary)
                                itemCount == 0 -> Triple(null, Color.Transparent, Color.Transparent)
                                records.any { it.providerStatus == FinancialRecordProviderStatus.DEMO } -> Triple("Demo", Amber500.copy(alpha = 0.15f), Amber500)
                                records.any { it.providerStatus == FinancialRecordProviderStatus.STALE || it.isStale } -> Triple("Stale", Amber500.copy(alpha = 0.15f), Amber500)
                                records.any { it.providerStatus == FinancialRecordProviderStatus.CONNECTED } -> Triple("Synced", Emerald500.copy(alpha = 0.15f), Emerald500)
                                else -> Triple("Manual", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (chipLabel != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = chipBg
                                ) {
                                    Text(
                                        text = chipLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = chipFg,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        if (itemCount > 0) {
                            val countLabel = if (isCreditCard) {
                                "$itemCount card${if (itemCount > 1) "s" else ""}"
                            } else {
                                "$itemCount account${if (itemCount > 1) "s" else ""}"
                            }
                            Text(
                                text = countLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (itemCount == 0) {
                    OutlinedButton(
                        onClick = onAddOrConnect,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (category == FinancialCategory.MUTUAL_FUND || category == FinancialCategory.STOCK_ETF || category == FinancialCategory.NPS || category == FinancialCategory.EPF) "+ Connect" else "+ Track",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isMasked) "••••••" else CurrencyFormatter.format(totalBalanceMinor, currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (category.isAssetDefault) Emerald500 else Rose500
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expanded Accounts List in this category
            AnimatedVisibility(visible = isExpanded && itemCount > 0) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    if (isCreditCard) {
                        // Display credit cards
                        cards.forEach { card ->
                            val balanceInfo = cardBalances[card.id]
                            IndividualCreditCardRow(
                                card = card,
                                balanceInfo = balanceInfo,
                                currencyCode = currencyCode,
                                isMasked = isMasked,
                                onClick = { onCardClick(card.id) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    } else {
                        // Display financial records
                        records.forEach { record ->
                            IndividualAccountRow(
                                record = record,
                                currencyCode = currencyCode,
                                isMasked = isMasked,
                                onQuickUpdate = { onRecordQuickUpdate(record) },
                                onEdit = { onRecordEdit(record) },
                                onDelete = { onRecordDelete(record) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Add another account or card in this category
                    TextButton(
                        onClick = onAddOrConnect,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCreditCard) "Add another credit card" else "Add another ${category.displayName}",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IndividualCreditCardRow(
    card: CreditCard,
    balanceInfo: com.creditcardmanager.app.domain.model.CardBalanceInfo?,
    currencyCode: String,
    isMasked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                OfficialBankLogo(
                    bankName = card.bankName,
                    cardName = card.nickname,
                    modifier = Modifier.size(36.dp),
                    useContainer = false
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = card.nickname,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${card.bankName} •••• ${card.lastFourDigits}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    balanceInfo?.billingCycleInfo?.let { cycle ->
                        val dueText = if (cycle.paymentDueDate > 0L) {
                            val df = SimpleDateFormat("dd MMM", Locale.getDefault())
                            "Due " + df.format(Date(cycle.paymentDueDate))
                        } else "Active"
                        val statusText = if (cycle.isOverdue) "Overdue" else if (cycle.isDueApproaching) "Due Soon" else "Active"
                        Text(
                            text = "$dueText • $statusText",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (cycle.isOverdue) Rose500 else Amber500
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val currentBalance = balanceInfo?.estimatedCurrentBalanceMinor ?: 0L
                Text(
                    text = if (isMasked) "••••••" else CurrencyFormatter.format(currentBalance, currencyCode),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = Rose500
                )
                val availCredit = balanceInfo?.availableCreditMinor ?: card.creditLimitMinor
                Text(
                    text = "${if (isMasked) "••••" else CurrencyFormatter.format(availCredit, currencyCode)} left",
                    fontSize = 10.sp,
                    color = Emerald500
                )
                Spacer(modifier = Modifier.height(2.dp))
                OfficialCardNetworkLogo(
                    network = card.network,
                    modifier = Modifier.height(14.dp)
                )
            }
        }
    }
}

@Composable
private fun IndividualAccountRow(
    record: FinancialRecord,
    currencyCode: String,
    isMasked: Boolean,
    onQuickUpdate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (record.category == FinancialCategory.BANK_ACCOUNT) {
                    OfficialBankLogo(
                        bankName = record.institutionOrIssuer,
                        modifier = Modifier.size(36.dp),
                        useContainer = false
                    )
                } else {
                    FinancialBrandAssets.FinancialInstitutionLogo(
                        institutionName = record.institutionOrIssuer,
                        category = record.category,
                        size = 36.dp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.accountName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = listOfNotNull(
                        record.institutionOrIssuer.ifBlank { null },
                        record.accountNumberMasked?.ifBlank { null }
                    ).joinToString(" • ")
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Returns indicator for investments
                    val returns = record.returnsMinor
                    val returnsPct = record.returnsPercentage
                    if (returns != null && returnsPct != null) {
                        val isPos = returns >= 0L
                        val sign = if (isPos) "+" else ""
                        Text(
                            text = "$sign${CurrencyFormatter.format(returns, currencyCode)} ($sign${"%.1f".format(returnsPct)}%)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPos) Emerald500 else Rose500
                        )
                    }

                    if (record.interestRateOrApr != null && record.interestRateOrApr > 0.0) {
                        Text(
                            text = "Rate: %.2f%% p.a.".format(record.interestRateOrApr),
                            fontSize = 10.5.sp,
                            color = Indigo500,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (record.maturityOrDueDate != null) {
                        val dateFormatted = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.maturityOrDueDate))
                        Text(
                            text = "Matures: $dateFormatted",
                            fontSize = 10.sp,
                            color = Amber500
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isMasked) "••••••" else CurrencyFormatter.format(record.displayBalanceMinor, currencyCode),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = if (record.isAsset) Emerald500 else Rose500
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onQuickUpdate, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Quick Update", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Tune, contentDescription = "Edit Details", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose500, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialSyncStatusBar(
    syncStates: Map<FinancialSyncSource, SourceSyncState>,
    isScanning: Boolean,
    aaConsent: AccountAggregatorConsent?,
    onDiscoverClick: () -> Unit,
    onManageAaClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "FINANCIAL SYNCHRONIZATION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )
                }

                if (isScanning) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Syncing...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Source Connection Status Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SyncSourceMiniChip(
                    label = "SMS Alerts",
                    state = syncStates[FinancialSyncSource.SMS],
                    modifier = Modifier.weight(1f)
                )
                SyncSourceMiniChip(
                    label = "Gmail Sync",
                    state = syncStates[FinancialSyncSource.GMAIL],
                    modifier = Modifier.weight(1f)
                )
                SyncSourceMiniChip(
                    label = "RBI AA",
                    state = syncStates[FinancialSyncSource.ACCOUNT_AGGREGATOR],
                    customStatusText = if (syncStates[FinancialSyncSource.ACCOUNT_AGGREGATOR]?.status == SyncStatus.DEMO_MODE) "Demo" else null,
                    customDotColor = if (syncStates[FinancialSyncSource.ACCOUNT_AGGREGATOR]?.status == SyncStatus.DEMO_MODE) Amber500 else null,
                    modifier = Modifier.weight(1f)
                )
                SyncSourceMiniChip(
                    label = "Statements",
                    state = syncStates[FinancialSyncSource.MANUAL_IMPORT],
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDiscoverClick,
                    enabled = !isScanning,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isScanning) "Discovering..." else "Discover Accounts",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onManageAaClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (aaConsent?.isConsentActive == true) Amber500 else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (aaConsent?.isConsentActive == true) "AA (Demo)" else "Connect AA",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncSourceMiniChip(
    label: String,
    state: SourceSyncState?,
    customStatusText: String? = null,
    customDotColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val status = state?.status ?: SyncStatus.NOT_CONFIGURED
    val (defaultDotColor, defaultStatusText) = when (status) {
        SyncStatus.UP_TO_DATE -> Pair(Emerald500, "Active")
        SyncStatus.SYNCING -> Pair(MaterialTheme.colorScheme.primary, "Syncing")
        SyncStatus.ACTION_REQUIRED -> Pair(Amber500, "Action")
        SyncStatus.PERMISSION_DENIED -> Pair(Rose500, "Denied")
        SyncStatus.PROVIDER_UNAVAILABLE -> Pair(Color.Gray, "Offline")
        SyncStatus.SYNC_FAILED -> Pair(Rose500, "Failed")
        SyncStatus.CONNECTED -> Pair(MaterialTheme.colorScheme.primary, "Ready")
        SyncStatus.DEMO_MODE -> Pair(Amber500, "Demo")
        SyncStatus.NOT_CONFIGURED -> Pair(Color.Gray, "Off")
    }
    val dotColor = customDotColor ?: defaultDotColor
    val statusText = customStatusText ?: defaultStatusText

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = statusText,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PersonalFinanceInsightsView(
    netWorth: com.creditcardmanager.app.domain.finance.NetWorthSummary,
    records: List<FinancialRecord>,
    cards: List<CreditCard>,
    cardBalances: List<com.creditcardmanager.app.domain.model.CardBalanceInfo>,
    currencyCode: String,
    isMasked: Boolean,
    onNavigate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Asset Allocation Breakdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PieChart, contentDescription = null, tint = Emerald500, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Asset Allocation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (isMasked) "••••" else CurrencyFormatter.format(netWorth.totalAssetsMinor, currencyCode),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Emerald500
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (netWorth.totalAssetsMinor == 0L || netWorth.categoryBreakdown.isEmpty()) {
                    Text(
                        text = "No assets tracked yet. Link or add accounts to view your portfolio distribution.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // Proportional Visual Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        netWorth.categoryBreakdown.entries
                            .filter { it.value > 0L }
                            .sortedByDescending { it.value }
                            .forEach { (cat, amount) ->
                                val weight = (amount.toFloat() / netWorth.totalAssetsMinor.toFloat()).coerceAtLeast(0.01f)
                                Box(
                                    modifier = Modifier
                                        .weight(weight)
                                        .fillMaxHeight()
                                        .background(FinancialBrandAssets.getCategoryColor(cat))
                                )
                            }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Categorized breakdown list
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        netWorth.categoryBreakdown.entries
                            .filter { it.value > 0L }
                            .sortedByDescending { it.value }
                            .forEach { (cat, amount) ->
                                val pct = (amount.toDouble() / netWorth.totalAssetsMinor.toDouble()) * 100.0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(FinancialBrandAssets.getCategoryColor(cat))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = cat.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "%.1f%%".format(pct),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isMasked) "••••" else CurrencyFormatter.format(amount, currencyCode),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                    }
                }
            }
        }

        // 2. Liabilities Distribution Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = Rose500, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Liabilities Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (isMasked) "••••" else CurrencyFormatter.format(netWorth.totalLiabilitiesMinor, currencyCode),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Rose500
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (netWorth.totalLiabilitiesMinor == 0L) {
                    Text(
                        text = "Great job! You have zero outstanding credit card debt and zero active loans.",
                        fontSize = 12.sp,
                        color = Emerald500
                    )
                } else {
                    val cardShare = (netWorth.cardLiabilitiesMinor.toDouble() / netWorth.totalLiabilitiesMinor.toDouble()) * 100.0
                    val loanShare = 100.0 - cardShare

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        if (netWorth.cardLiabilitiesMinor > 0L) {
                            Box(modifier = Modifier.weight(cardShare.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(Rose500))
                        }
                        if (netWorth.loanLiabilitiesMinor > 0L) {
                            Box(modifier = Modifier.weight(loanShare.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(Amber500))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Rose500))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Credit Cards: ${if (isMasked) "••••" else CurrencyFormatter.format(netWorth.cardLiabilitiesMinor, currencyCode)} (%.1f%%)".format(cardShare), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (netWorth.loanLiabilitiesMinor > 0L) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Amber500))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Loans: ${if (isMasked) "••••" else CurrencyFormatter.format(netWorth.loanLiabilitiesMinor, currencyCode)} (%.1f%%)".format(loanShare), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // 3. Liquidity Health & Emergency Runway
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Emerald500, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Liquidity & Emergency Buffer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Liquid (Cash & Bank): %.1f%%".format(netWorth.liquidAssetPercentage), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Emerald500)
                    Text("Illiquid (Locked/Invested): %.1f%%".format(netWorth.illiquidAssetPercentage), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Box(modifier = Modifier.weight(netWorth.liquidAssetPercentage.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(Emerald500))
                    Box(modifier = Modifier.weight(netWorth.illiquidAssetPercentage.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                }

                Spacer(modifier = Modifier.height(14.dp))

                val runway = netWorth.liquidRunwayMonths
                if (runway != null && runway > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald500.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = Emerald500, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "%.1f Months of Emergency Coverage".format(runway),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Emerald500
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your liquid cash of %s can sustain your current lifestyle for %.1f months based on your avg monthly card spend of %s.".format(
                                    CurrencyFormatter.format(netWorth.totalLiquidAssetsMinor, currencyCode),
                                    runway,
                                    CurrencyFormatter.format(netWorth.avgMonthlyEssentialExpensesMinor, currencyCode)
                                ),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Emergency runway calculation requires active liquid bank/wallet assets and trailing card expense history.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // 4. Upcoming Obligations & Milestones (Due dates within 30 days & FDs maturing within 60 days)
        val now = System.currentTimeMillis()
        val upcomingCards = cardBalances.filter { it.billingCycleInfo.paymentDueDate > now && it.remainingStatementPayableMinor > 0L }
        val upcomingFds = records.filter { it.maturityOrDueDate != null && it.maturityOrDueDate in now..(now + 60L * 24 * 60 * 60 * 1000L) }

        if (upcomingCards.isNotEmpty() || upcomingFds.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Upcoming Payments & Maturities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    upcomingCards.forEach { info ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                val df = SimpleDateFormat("dd MMM", Locale.getDefault())
                                val dueText = if (info.billingCycleInfo.paymentDueDate > 0L) df.format(Date(info.billingCycleInfo.paymentDueDate)) else "Due Soon"
                                Text(info.card.nickname, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Due $dueText", fontSize = 11.sp, color = Amber500)
                            }
                            Text(
                                text = if (isMasked) "••••" else CurrencyFormatter.format(info.remainingStatementPayableMinor, currencyCode),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Rose500
                            )
                        }
                    }

                    upcomingFds.forEach { fd ->
                        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(fd.maturityOrDueDate ?: 0L))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(fd.accountName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Matures $dateStr", fontSize = 11.sp, color = Emerald500)
                            }
                            Text(
                                text = if (isMasked) "••••" else CurrencyFormatter.format(fd.maturityAmountMinor ?: fd.currentBalanceMinor, currencyCode),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Emerald500
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveredRecordsHighlightBanner(
    candidateCount: Int,
    onReviewClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Emerald500.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onReviewClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Emerald500.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Emerald500,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$candidateCount Financial Record${if (candidateCount > 1) "s" else ""} Discovered",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Review accounts, balances & limits before adding to portfolio.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onReviewClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500)
            ) {
                Text("Review", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun AddAccountPickerSheet(
    onSelectType: (String) -> Unit,
    onAutoDiscoverCategory: (PrimaryFinancialCategory) -> Unit,
    onImportStatement: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .fillMaxHeight(0.88f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Add Asset or Liability",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Choose from the six core financial categories.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(PrimaryFinancialCategory.entries.toTypedArray()) { primaryCat ->
                PrimaryCategoryPickerCard(
                    category = primaryCat,
                    onAutoDiscover = { onAutoDiscoverCategory(primaryCat) },
                    onImport = onImportStatement,
                    onManualEntry = {
                        if (primaryCat == PrimaryFinancialCategory.CREDIT_CARD) {
                            onSelectType(Screen.AddCard.route)
                        } else {
                            onSelectType(Screen.AddEditFinancialRecord.createRoute(initialCategory = primaryCat.defaultSpecificCategory.name))
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PrimaryCategoryPickerCard(
    category: PrimaryFinancialCategory,
    onAutoDiscover: () -> Unit,
    onImport: () -> Unit,
    onManualEntry: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                FinancialBrandAssets.FinancialCategoryBadge(
                    category = category.defaultSpecificCategory,
                    size = 40.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = category.description,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAutoDiscover,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-Discover", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = onImport,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onManualEntry,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Manual", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveredAssetsReviewSheet(
    candidates: List<DiscoveredAssetItem>,
    isScanning: Boolean,
    currencyCode: String = "INR",
    onConfirm: (candidate: DiscoveredAssetItem, customNickname: String?, customAmount: Long?, customCategory: FinancialCategory?) -> Unit,
    onDismissCandidate: (candidateId: String) -> Unit,
    onConfirmAll: () -> Unit,
    onDismissAll: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .fillMaxHeight(0.90f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Discovered Financial Records",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${candidates.size} pending records discovered from authorized sources.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (candidates.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismissAll,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Dismiss All", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Button(
                    onClick = onConfirmAll,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Confirm All (${candidates.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (candidates.any { it.source == FinancialSyncSource.ACCOUNT_AGGREGATOR }) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Amber500.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Demo Mode: Account Aggregator records are simulated samples. Live data requires backend server integration.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (candidates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (isScanning) Icons.Default.Sync else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isScanning) MaterialTheme.colorScheme.primary else Emerald500,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isScanning) "Scanning authorized channels..." else "No New Assets Pending Review",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isScanning) "Checking SMS, Gmail statements, and Account Aggregator..." else "All detected records have been confirmed into your portfolio.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(candidates, key = { it.candidateId }) { candidate ->
                    DiscoveredAssetCandidateCard(
                        candidate = candidate,
                        currencyCode = currencyCode,
                        onConfirm = { chosenCategory ->
                            onConfirm(candidate, null, null, chosenCategory)
                        },
                        onDismiss = { onDismissCandidate(candidate.candidateId) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DiscoveredAssetCandidateCard(
    candidate: DiscoveredAssetItem,
    currencyCode: String,
    onConfirm: (FinancialCategory) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember(candidate.candidateId, candidate.specificCategory) {
        mutableStateOf(candidate.specificCategory)
    }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val (statusLabel, statusColor) = when (candidate.matchStatus) {
        AssetMatchStatus.NEW_DISCOVERY -> Pair("NEW ASSET", Emerald500)
        AssetMatchStatus.PROPOSED_UPDATE -> Pair("UPDATE", Amber500)
        AssetMatchStatus.EXISTING_MATCH -> Pair("MATCHED", MaterialTheme.colorScheme.primary)
        AssetMatchStatus.CONFLICT -> Pair("CONFLICT", Rose500)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category Badge + Dropdown + Names + Match Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        onClick = { showCategoryMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            FinancialBrandAssets.FinancialCategoryBadge(
                                category = selectedCategory,
                                size = 28.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Change Category",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        FinancialCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        FinancialBrandAssets.FinancialCategoryBadge(
                                            category = cat,
                                            size = 20.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = cat.displayName,
                                            fontSize = 12.sp,
                                            fontWeight = if (cat == selectedCategory) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                },
                                onClick = {
                                    selectedCategory = cat
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = candidate.accountName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = candidate.institutionName,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        candidate.accountSuffixMasked?.let { sfx ->
                            Text(
                                text = " • $sfx",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Values & Diff Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    candidate.currentBalanceMinor?.let { bal ->
                        Text(
                            text = CurrencyFormatter.format(bal, currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (candidate.isAsset) Emerald500 else Rose500
                        )
                    }
                    candidate.creditLimitMinor?.let { limit ->
                        Text(
                            text = "Credit Limit: ${CurrencyFormatter.format(limit, currencyCode)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    candidate.interestRateOrApr?.let { apr ->
                        Text(
                            text = "Interest Rate: $apr% p.a.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                candidate.proposedUpdateDiffNote?.let { diffNote ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Amber500.copy(alpha = 0.12f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = diffNote,
                            fontSize = 10.sp,
                            color = Amber500,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Source Attribution
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Source: ${candidate.providerName}",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (candidate.source == FinancialSyncSource.ACCOUNT_AGGREGATOR) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = BorderStroke(0.5.dp, Amber500.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ Simulated demo data — not your live banking account",
                        fontSize = 10.sp,
                        color = Amber500,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Dismiss", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { onConfirm(selectedCategory) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (candidate.matchStatus == AssetMatchStatus.PROPOSED_UPDATE) Amber500 else Emerald500
                    )
                ) {
                    Icon(
                        imageVector = if (candidate.matchStatus == AssetMatchStatus.PROPOSED_UPDATE) Icons.Default.Sync else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (candidate.matchStatus == AssetMatchStatus.PROPOSED_UPDATE) "Apply Update" else "Confirm & Add",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountAggregatorConsentSheet(
    currentConsent: AccountAggregatorConsent?,
    onSubmitConsent: (mobile: String, pan: String, categories: List<PrimaryFinancialCategory>, handle: String?) -> Unit,
    onRevokeConsent: () -> Unit,
    onDismiss: () -> Unit
) {
    var mobileInput by remember { mutableStateOf("") }
    var panInput by remember { mutableStateOf("") }
    var handleInput by remember { mutableStateOf("anumati@aa") }
    var selectedCats by remember {
        mutableStateOf(
            setOf(
                PrimaryFinancialCategory.BANK_ACCOUNT,
                PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT,
                PrimaryFinancialCategory.INVESTMENTS_GOLD,
                PrimaryFinancialCategory.OTHER
            )
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .fillMaxHeight(0.88f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RBI Account Aggregator (Demo Mode)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Simulated FIP Integration — Demo Sandbox",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (currentConsent != null && currentConsent.isConsentActive) {
            // Already Consented View
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Emerald500.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Emerald500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Consent Active (Simulated Demo)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Amber500
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Linked Mobile: ${currentConsent.mobileNumberMasked}", fontSize = 12.sp)
                    Text(text = "Linked PAN: ${currentConsent.panMasked}", fontSize = 12.sp)
                    Text(text = "AA Handle: ${currentConsent.aaHandle}", fontSize = 12.sp)
                    Text(
                        text = "Authorized Categories: ${currentConsent.authorizedCategories.joinToString { it.displayName }}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRevokeConsent,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Revoke Account Aggregator Consent")
            }
        } else {
            // Setup & Authorization Form
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Demo Sandbox: Real RBI Account Aggregator flow requires an NBFC-AA server gateway (Setu, Finvu, Anumati). Authorizing below loads simulated sample accounts to demonstrate the aggregation experience safely.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = mobileInput,
                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) mobileInput = it },
                label = { Text("Registered Mobile Number") },
                placeholder = { Text("e.g. 9876543210") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = panInput,
                onValueChange = { if (it.length <= 10) panInput = it.uppercase() },
                label = { Text("PAN Number (Identity Verification)") },
                placeholder = { Text("e.g. ABCDE1234F") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = handleInput,
                onValueChange = { handleInput = it },
                label = { Text("AA Handle") },
                placeholder = { Text("user@anumati or user@finvu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            validationError?.let { err ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = err, color = Rose500, fontSize = 11.5.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Authorize Financial Categories",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            listOf(
                PrimaryFinancialCategory.BANK_ACCOUNT,
                PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT,
                PrimaryFinancialCategory.INVESTMENTS_GOLD,
                PrimaryFinancialCategory.OTHER
            ).forEach { cat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedCats = if (selectedCats.contains(cat)) selectedCats - cat else selectedCats + cat
                        }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = selectedCats.contains(cat),
                        onCheckedChange = { checked ->
                            selectedCats = if (checked) selectedCats + cat else selectedCats - cat
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = cat.displayName, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (mobileInput.length < 10) {
                        validationError = "Please enter a valid 10-digit mobile number."
                        return@Button
                    }
                    if (!SmartAssetDiscoveryEngine.isValidPan(panInput)) {
                        validationError = "Invalid PAN. Format must be 5 letters, 4 numbers, 1 letter (e.g. ABCDE1234F)."
                        return@Button
                    }
                    if (selectedCats.isEmpty()) {
                        validationError = "Please select at least one category to discover."
                        return@Button
                    }

                    validationError = null
                    onSubmitConsent(mobileInput, panInput, selectedCats.toList(), handleInput)
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Authorize & Discover Accounts (Demo)", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun getOrderedCategories(tabFilter: Int): List<FinancialCategory> {
    return when (tabFilter) {
        1 -> listOf(
            FinancialCategory.BANK_ACCOUNT,
            FinancialCategory.WALLET,
            FinancialCategory.FIXED_DEPOSIT,
            FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF,
            FinancialCategory.EPF,
            FinancialCategory.NPS,
            FinancialCategory.GOVT_SCHEME,
            FinancialCategory.MUTUAL_FUND,
            FinancialCategory.STOCK_ETF,
            FinancialCategory.GOLD,
            FinancialCategory.SILVER,
            FinancialCategory.INSURANCE,
            FinancialCategory.PROPERTY,
            FinancialCategory.VEHICLE,
            FinancialCategory.OTHER
        )
        2 -> listOf(
            FinancialCategory.CREDIT_CARD,
            FinancialCategory.LOAN,
            FinancialCategory.OTHER
        )
        else -> listOf(
            FinancialCategory.CREDIT_CARD,
            FinancialCategory.BANK_ACCOUNT,
            FinancialCategory.WALLET,
            FinancialCategory.FIXED_DEPOSIT,
            FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF,
            FinancialCategory.EPF,
            FinancialCategory.NPS,
            FinancialCategory.GOVT_SCHEME,
            FinancialCategory.MUTUAL_FUND,
            FinancialCategory.STOCK_ETF,
            FinancialCategory.GOLD,
            FinancialCategory.SILVER,
            FinancialCategory.INSURANCE,
            FinancialCategory.LOAN,
            FinancialCategory.PROPERTY,
            FinancialCategory.VEHICLE,
            FinancialCategory.OTHER
        )
    }
}

private fun getCategoryIcon(category: FinancialCategory): ImageVector =
    FinancialBrandAssets.getCategoryIcon(category)

private fun getCategoryColor(category: FinancialCategory): Color =
    FinancialBrandAssets.getCategoryColor(category)
