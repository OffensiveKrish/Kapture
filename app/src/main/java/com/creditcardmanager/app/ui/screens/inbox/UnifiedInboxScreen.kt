package com.creditcardmanager.app.ui.screens.inbox

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import com.creditcardmanager.app.ui.screens.finance.TransactionDetectionPreferencesBottomSheet
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.inbox.InboxCategory
import com.creditcardmanager.app.domain.inbox.InboxStatus
import com.creditcardmanager.app.domain.inbox.ReviewCategoryTab
import com.creditcardmanager.app.domain.inbox.ReviewStatus
import com.creditcardmanager.app.domain.inbox.ReviewStatusFilter
import com.creditcardmanager.app.domain.inbox.ReviewSummary
import com.creditcardmanager.app.domain.inbox.ReviewTypeFilter
import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine
import com.creditcardmanager.app.domain.inbox.UnifiedInboxItem
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode
import com.creditcardmanager.app.domain.model.AccountScanStatus
import com.creditcardmanager.app.domain.model.HistoricalScanState
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.components.CardNetworkLogo
import com.creditcardmanager.app.ui.components.FinancialBrandAssets
import com.creditcardmanager.app.ui.components.MerchantBrandAssets
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.KaptureTealSuccess
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedInboxScreen(
    viewModel: AppViewModel,
    initialCategory: String? = null,
    initialStatus: String? = null,
    highlightRecommendationId: String? = null,
    onNavigateToPermissions: () -> Unit = {},
    onNavigateToAddCard: ((bankName: String?, suffix: String?) -> Unit)? = null,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategoryTab by remember {
        mutableStateOf(
            if (initialCategory?.equals("BANK_ACCOUNTS", ignoreCase = true) == true) {
                ReviewCategoryTab.BANK_ACCOUNT_TRANSACTIONS
            } else {
                ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS
            }
        )
    }

    var selectedStatusFilter by remember {
        mutableStateOf(
            when (initialStatus?.uppercase(Locale.ROOT)) {
                "NEEDS_ATTENTION", "MATCHES" -> ReviewStatusFilter.NEEDS_ATTENTION
                "CONFIRMED", "SAVED", "AUTO_PROCESSED" -> ReviewStatusFilter.CONFIRMED
                else -> ReviewStatusFilter.PENDING_REVIEW
            }
        )
    }

    val reviewItems by viewModel.reviewTransactionItems.collectAsState()
    val reviewSummary by viewModel.reviewSummary.collectAsState()
    val txDetectionMode by viewModel.transactionDetectionMode.collectAsState()
    val isCreditCardTxEnabled by viewModel.isCreditCardTxDetectionEnabled.collectAsState()
    val isBankAccountTxEnabled by viewModel.isBankAccountTxDetectionEnabled.collectAsState()
    val scanStatus by viewModel.accountScanStatus.collectAsState()
    val historicalScanState by viewModel.historicalScanState.collectAsState()
    val lastScanTimestamp by viewModel.lastAccountScanTimestamp.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val categories by viewModel.categories.collectAsState()

    // Background automatic auto-save for matching transactions whenever cards/records are available
    LaunchedEffect(cards.size, financialRecords.size) {
        if (cards.isNotEmpty() || financialRecords.isNotEmpty()) {
            viewModel.reconcileAndAutoSaveAllMatchingTransactions()
        }
    }

    var itemForQuickBankAccount by remember { mutableStateOf<UnifiedInboxItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var itemForDetailsReview by remember { mutableStateOf<UnifiedInboxItem?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showClearPendingDialog by remember { mutableStateOf(false) }
    var showClearDismissedDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var showDeleteSelectedDialog by remember { mutableStateOf(false) }
    var itemToDeleteSingle by remember { mutableStateOf<UnifiedInboxItem?>(null) }
    var showScanRangeSheet by remember { mutableStateOf(false) }
    var showCustomDaysDialog by remember { mutableStateOf(false) }
    var showDetectionPreferencesSheet by remember { mutableStateOf(false) }

    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedItemIds by remember { mutableStateOf(setOf<String>()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isSmsGranted = remember(scanStatus) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showScanRangeSheet = true
        }
    }

    val onTriggerScan = {
        showScanRangeSheet = true
    }

    val isScanning = scanStatus is AccountScanStatus.Scanning || historicalScanState is HistoricalScanState.Scanning
    val rotationTransition = rememberInfiniteTransition(label = "scan_spin")
    val spinAngle by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    val listState = rememberLazyListState()

    // Filter transaction review items based on 2 primary categories and 3 status filters
    val filteredReviewItems = remember(reviewItems, selectedCategoryTab, selectedStatusFilter, searchQuery) {
        UnifiedInboxEngine.filterReviewItems(
            items = reviewItems,
            categoryTab = selectedCategoryTab,
            statusFilter = selectedStatusFilter,
            searchQuery = searchQuery
        )
    }

    // Auto-scroll to highlighted item if passed
    LaunchedEffect(highlightRecommendationId, filteredReviewItems) {
        if (!highlightRecommendationId.isNullOrBlank()) {
            val idx = filteredReviewItems.indexOfFirst { it.id == highlightRecommendationId }
            if (idx != -1) {
                listState.animateScrollToItem(idx)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "${selectedItemIds.size} Selected",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Select detections to delete from Inbox",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSelectionMode = false
                            selectedItemIds = emptySet()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel selection")
                        }
                    },
                    actions = {
                        val allFilteredIds = remember(filteredReviewItems) { filteredReviewItems.map { it.id }.toSet() }
                        val isAllSelected = allFilteredIds.isNotEmpty() && selectedItemIds.containsAll(allFilteredIds)

                        TextButton(
                            onClick = {
                                selectedItemIds = if (isAllSelected) {
                                    selectedItemIds - allFilteredIds
                                } else {
                                    selectedItemIds + allFilteredIds
                                }
                            }
                        ) {
                            Text(
                                text = if (isAllSelected) "Deselect All" else "Select All",
                                color = ElectricBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        IconButton(
                            onClick = {
                                if (selectedItemIds.isNotEmpty()) {
                                    showDeleteSelectedDialog = true
                                }
                            },
                            enabled = selectedItemIds.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Selected",
                                tint = if (selectedItemIds.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Review",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (reviewSummary.needsReviewCount > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = KapturePrimaryPurple
                                    ) {
                                        Text(
                                            text = "${reviewSummary.needsReviewCount} pending",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Emerald500.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "All clear",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald500,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Review transactions that need your attention.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Search toggle
                        IconButton(onClick = { showSearchBar = !showSearchBar }) {
                            Icon(Icons.Default.Search, contentDescription = "Search Detections")
                        }

                        // Rescan button
                        IconButton(
                            onClick = onTriggerScan
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Scan for Updates",
                                modifier = if (isScanning) Modifier.rotate(spinAngle) else Modifier
                            )
                        }

                        // Transaction Detection Preferences
                        IconButton(onClick = { showDetectionPreferencesSheet = true }) {
                            Icon(Icons.Default.Tune, contentDescription = "Detection Preferences", tint = KapturePrimaryPurple)
                        }

                        // Overflow Menu
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More Options")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.heightIn(max = 400.dp)
                            ) {
                                val pendingNewAccounts = remember(detectedAccounts) {
                                    detectedAccounts.filter { it.status == com.creditcardmanager.app.domain.model.DetectedAccountStatus.NEW_DETECTED }
                                }

                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("⚡ Auto-Save Matched Transactions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("Link & save all transactions matching your cards/banks", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        viewModel.reconcileAndAutoSaveAllMatchingTransactions { saved ->
                                            coroutineScope.launch {
                                                if (saved > 0) {
                                                    snackbarHostState.showSnackbar("✨ Auto-saved $saved transaction(s) to your ledger!")
                                                } else {
                                                    snackbarHostState.showSnackbar("All matching transactions are already saved.")
                                                }
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricBlue)
                                    }
                                )

                                if (pendingNewAccounts.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text("Confirm All Accounts & Auto-Save", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Text("Save ${pendingNewAccounts.size} account(s) & auto-save matching transactions", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        },
                                        onClick = {
                                            showMenu = false
                                            viewModel.confirmAllDetectedAccountsAndAutoSaveTransactions { accCount, txCount ->
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Added $accCount account(s) and auto-saved $txCount transaction(s)!")
                                                }
                                            }
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.DoneAll, contentDescription = null, tint = Emerald500)
                                        }
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Scan Email & SMS History", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("Scan recent or custom period for transactions", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        onTriggerScan()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DateRange, contentDescription = null, tint = ElectricBlue)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Select Messages", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("Batch select and delete multiple detections", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        isSelectionMode = true
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Checklist, contentDescription = null, tint = ElectricBlue)
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Clear Pending Review", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            if (reviewSummary.needsReviewCount > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Amber500.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        text = "${reviewSummary.needsReviewCount}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Amber500,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showClearPendingDialog = true
                                    },
                                    enabled = reviewSummary.needsReviewCount > 0,
                                    leadingIcon = {
                                        Icon(Icons.Default.ClearAll, contentDescription = null, tint = Amber500)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Clear Dismissed Items", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            if (reviewSummary.dismissedCount > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        text = "${reviewSummary.dismissedCount}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showClearDismissedDialog = true
                                    },
                                    enabled = reviewSummary.dismissedCount > 0,
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Clear All Review Items", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            if (reviewItems.isNotEmpty()) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        text = "${reviewItems.size}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        showClearAllDialog = true
                                    },
                                    enabled = reviewItems.isNotEmpty(),
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Restore Suppressed / Hidden", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("Un-hide previously ignored SMS patterns", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        viewModel.restoreAllSuppressedDetectedTransactions { count ->
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Restored $count detected alerts for review")
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Restore, contentDescription = null, tint = Emerald500)
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Optional Search Field
            AnimatedVisibility(visible = showSearchBar) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by merchant, bank, suffix or amount...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Missing SMS Permission Banner
            if (!isSmsGranted) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Amber500, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMS Read Access Required",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Allow SMS access to automatically detect credit cards, bank accounts, and spends locally on device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { smsPermissionLauncher.launch(Manifest.permission.READ_SMS) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Enable", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Historical & Account Scanning Status Banner
            when (val hState = historicalScanState) {
                is HistoricalScanState.Scanning -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElectricBlue.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElectricBlue)
                                    Text(
                                        text = hState.source,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricBlue
                                    )
                                }
                                Text(
                                    text = "${hState.detectedCount} detected",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald500
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { if (hState.total > 0) (hState.progress.toFloat() / hState.total).coerceIn(0f, 1f) else 0.5f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = ElectricBlue,
                                trackColor = ElectricBlue.copy(alpha = 0.15f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${hState.scannedCount} scanned • ${hState.skippedCount} skipped",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (hState.failedCount > 0) {
                                    Text(
                                        text = "${hState.failedCount} failures",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
                is HistoricalScanState.Completed -> {
                    val s = hState.summary
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Emerald500.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text(
                                            text = if (hState.detectedCount > 0) "Scan Complete: ${hState.detectedCount} new items identified" else "Scan Complete: All records up to date",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${hState.scannedCount} scanned • ${hState.skippedCount} skipped • ${s.transactionsTotal} txs (${s.transactionsNew} new, ${s.transactionsExisting} known)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.dismissHistoricalScanState() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }

                            // Category-wise Breakdown Chips
                            Spacer(modifier = Modifier.height(8.dp))
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (s.debitsCount > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Rose500.copy(alpha = 0.12f)) {
                                            Text("Debits: ${s.debitsCount}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Rose500, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.creditsCount > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Emerald500.copy(alpha = 0.12f)) {
                                            Text("Credits: ${s.creditsCount}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Emerald500, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.refundsCount > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Amber500.copy(alpha = 0.15f)) {
                                            Text("Refunds: ${s.refundsCount}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Amber500, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.upiCount > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = ElectricBlue.copy(alpha = 0.12f)) {
                                            Text("UPI: ${s.upiCount}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ElectricBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.emiCount > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Indigo500.copy(alpha = 0.15f)) {
                                            Text("EMI: ${s.emiCount}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Indigo500, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.statementsTotal > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = ElectricBlue.copy(alpha = 0.18f)) {
                                            Text("Statements: ${s.statementsTotal} (${s.statementsNew} new)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                if (s.accountsTotal > 0) {
                                    item {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Emerald500.copy(alpha = 0.15f)) {
                                            Text("Accounts: ${s.accountsTotal} (${s.accountsNew} new)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Emerald500, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is HistoricalScanState.Failed -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Scan notice: ${hState.error}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { viewModel.dismissHistoricalScanState() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                else -> {
                    if (scanStatus is AccountScanStatus.Scanning) {
                        val scanning = scanStatus as AccountScanStatus.Scanning
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricBlue.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricBlue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Scanning ${scanning.source}...",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ElectricBlue
                                    )
                                    Text(
                                        text = "Processed ${scanning.progress} of ${scanning.total} messages",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1. Clean, Non-Redundant Overview Strip
            ReviewQueueSummaryStrip(
                reviewSummary = reviewSummary,
                selectedStatus = selectedStatusFilter,
                onSelectStatus = { selectedStatusFilter = it },
                lastScanTimestamp = lastScanTimestamp
            )

            // 2. Two Primary Category Tabs: Credit Cards & Bank Accounts
            ReviewCategoryTabsRow(
                selectedCategoryTab = selectedCategoryTab,
                reviewSummary = reviewSummary,
                onSelectCategoryTab = { selectedCategoryTab = it }
            )

            // 3. Status Filters Row: Pending Review, Needs Attention, Confirmed
            ReviewStatusFilterRow(
                selectedStatus = selectedStatusFilter,
                selectedCategory = selectedCategoryTab,
                reviewSummary = reviewSummary,
                onSelectStatus = { selectedStatusFilter = it }
            )

            // 4. Main Items List or Contextual Empty State
            if (filteredReviewItems.isEmpty()) {
                ReviewEmptyStateView(
                    categoryTab = selectedCategoryTab,
                    statusFilter = selectedStatusFilter,
                    lastScanTimestamp = lastScanTimestamp,
                    onScanClick = onTriggerScan,
                    onRestoreClick = if (reviewSummary.dismissedCount > 0) {
                        {
                            viewModel.restoreAllDismissedAlerts { count ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Restored $count dismissed alert(s)")
                                }
                            }
                        }
                    } else null
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredReviewItems, key = { it.id }) { item ->
                        ReviewTransactionCompactCard(
                            item = item,
                            cards = cards,
                            bankAccounts = financialRecords,
                            isSelectionMode = isSelectionMode,
                            isSelected = selectedItemIds.contains(item.id),
                            onToggleSelect = {
                                selectedItemIds = if (selectedItemIds.contains(item.id)) {
                                    selectedItemIds - item.id
                                } else {
                                    selectedItemIds + item.id
                                }
                            },
                            onConfirmWithAccount = { accountId, accountName, isCC ->
                                viewModel.confirmReviewTransactionWithAccount(item, accountId) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Saved to $accountName"
                                        )
                                    }
                                }
                            },
                            onQuickConfirm = {
                                viewModel.confirmReviewTransaction(item) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Confirmed and saved to ledger")
                                    }
                                }
                            },
                            onDismiss = {
                                viewModel.dismissReviewTransaction(item) {
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Transaction dismissed",
                                            actionLabel = "Undo"
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreDismissedReviewTransaction(item)
                                        }
                                    }
                                }
                            },
                            onDelete = {
                                itemToDeleteSingle = item
                            },
                            onRestore = {
                                viewModel.restoreDismissedReviewTransaction(item) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Restored to Pending Review")
                                    }
                                }
                            },
                            onAddNewCardClick = { bank, suffix ->
                                onNavigateToAddCard?.invoke(bank, suffix)
                            },
                            onAddNewBankAccountClick = { itm ->
                                itemForQuickBankAccount = itm
                            }
                        )
                    }
                }
            }
        }
    }

    // Quick Add Bank Account Dialog
    itemForQuickBankAccount?.let { item ->
        AddQuickBankAccountDialog(
            item = item,
            onDismissRequest = { itemForQuickBankAccount = null },
            onConfirm = { bankName, accountName, suffix, accType ->
                itemForQuickBankAccount = null
                viewModel.addNewBankAccountAndConfirm(item, bankName, accountName, suffix, accType) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Added $accountName and saved transaction!")
                    }
                }
            }
        )
    }

    // Detail Review Bottom Sheet
    itemForDetailsReview?.let { item ->
        InboxItemDetailBottomSheet(
            item = item,
            cards = cards,
            categories = categories,
            onDismissRequest = { itemForDetailsReview = null },
            onConfirmSave = { cardId, catId, nickname, amountMinor ->
                viewModel.confirmUnifiedInboxItem(
                    item = item,
                    cardId = cardId,
                    categoryId = catId,
                    customNickname = nickname,
                    customAmountMinor = amountMinor
                ) {
                    Toast.makeText(context, "Successfully confirmed update", Toast.LENGTH_SHORT).show()
                    itemForDetailsReview = null
                }
            }
        )
    }

    // Clear Pending Confirmation Dialog
    if (showClearPendingDialog) {
        val count = reviewSummary.needsReviewCount
        AlertDialog(
            onDismissRequest = { showClearPendingDialog = false },
            title = { Text("Clear Pending Review?") },
            text = {
                Text(
                    "This will remove $count pending transaction candidate(s) from your Review queue. " +
                    "Your saved credit cards, bank accounts, and confirmed transactions will NOT be affected."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearPendingDialog = false
                        val itemsToClear = reviewItems.filter { it.reviewStatus == ReviewStatus.NEEDS_REVIEW }
                        viewModel.clearPendingInbox { clearedCount ->
                            coroutineScope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Cleared $clearedCount pending review transaction(s)",
                                    actionLabel = "Undo"
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreDeletedInboxItems(itemsToClear)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Pending ($count)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearPendingDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear Dismissed Confirmation Dialog
    if (showClearDismissedDialog) {
        val count = reviewSummary.dismissedCount
        AlertDialog(
            onDismissRequest = { showClearDismissedDialog = false },
            title = { Text("Permanently Delete Dismissed Items?") },
            text = {
                Text(
                    "This will permanently delete $count dismissed transaction(s) from your Review history. " +
                    "This cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDismissedDialog = false
                        viewModel.clearDismissedInbox { clearedCount ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Permanently deleted $clearedCount dismissed transaction(s)"
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Permanently Delete ($count)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDismissedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear All Inbox Items Confirmation Dialog
    if (showClearAllDialog) {
        val count = reviewItems.size
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text("Clear All Review Items?") },
            text = {
                Text(
                    "Warning: This will clear all $count transactions from your Review queue. " +
                    "Your saved credit cards, bank accounts, and confirmed transactions will NOT be affected."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        val itemsToClear = reviewItems.toList()
                        viewModel.clearAllInboxItems { clearedCount ->
                            coroutineScope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Cleared all $clearedCount review item(s)",
                                    actionLabel = "Undo"
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreDeletedInboxItems(itemsToClear)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All ($count)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Selected Confirmation Dialog
    if (showDeleteSelectedDialog) {
        val selectedItems = remember(reviewItems, selectedItemIds) {
            reviewItems.filter { selectedItemIds.contains(it.id) }
        }
        val count = selectedItems.size
        AlertDialog(
            onDismissRequest = { showDeleteSelectedDialog = false },
            title = { Text("Permanently Delete Selected?") },
            text = {
                Text(
                    "Are you sure you want to permanently delete $count selected transaction(s) from Review? " +
                    "This action cannot be undone. To hide candidates without deleting, use 'Dismiss' instead."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteSelectedDialog = false
                        isSelectionMode = false
                        selectedItemIds = emptySet()
                        viewModel.deleteUnifiedInboxItems(selectedItems) { deletedCount ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Permanently deleted $deletedCount transaction(s)"
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Permanently Delete ($count)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Single Item Delete Confirmation Dialog
    itemToDeleteSingle?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDeleteSingle = null },
            title = { Text("Permanently Delete Alert?") },
            text = {
                Text(
                    "Permanently delete \"${item.title}\" from your Inbox? " +
                    "This cannot be undone. To hide it temporarily, use 'Dismiss' instead."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = item
                        itemToDeleteSingle = null
                        viewModel.deleteUnifiedInboxItem(toDelete) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Permanently deleted \"${toDelete.title}\""
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Permanently Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteSingle = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Scan Time Range Bottom Sheet
    if (showScanRangeSheet) {
        val unconfirmedAccounts = remember(detectedAccounts) {
            detectedAccounts.filter { it.status == com.creditcardmanager.app.domain.model.DetectedAccountStatus.NEW_DETECTED }
        }
        val bankAccountsCount = remember(financialRecords) {
            financialRecords.count { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }
        }
        ScanTimeRangeBottomSheet(
            onDismissRequest = { showScanRangeSheet = false },
            cardsCount = cards.size,
            bankAccountsCount = bankAccountsCount,
            unconfirmedAccountsCount = unconfirmedAccounts.size,
            onScanAccountsFirst = {
                showScanRangeSheet = false
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = FinancialScanType.ALL_TIME,
                    includeCreditCards = true,
                    includeBankAccounts = true,
                    includeWallets = true
                )
                Toast.makeText(context, "Scanning financial accounts & cards first...", Toast.LENGTH_SHORT).show()
            },
            onConfirmDetectedAccounts = {
                showScanRangeSheet = false
                viewModel.bulkConfirmDetectedAccounts(unconfirmedAccounts)
                Toast.makeText(context, "Confirmed accounts & auto-saved matching transactions!", Toast.LENGTH_SHORT).show()
            },
            onSelectRange = { days ->
                showScanRangeSheet = false
                viewModel.startHistoricalDataScan(context, daysBack = days)
                Toast.makeText(context, if (days == 0) "Scanning all messages, alerts & emails..." else "Scanning past $days days...", Toast.LENGTH_SHORT).show()
            },
            onCustomRangeClick = {
                showScanRangeSheet = false
                showCustomDaysDialog = true
            }
        )
    }

    // Detection Preferences Bottom Sheet
    if (showDetectionPreferencesSheet) {
        TransactionDetectionPreferencesBottomSheet(
            viewModel = viewModel,
            onDismissRequest = { showDetectionPreferencesSheet = false }
        )
    }
}

// ==========================================
// REVIEW CENTER OVERHAUL COMPONENTS
// ==========================================

@Composable
fun ReviewQueueSummaryStrip(
    reviewSummary: ReviewSummary,
    selectedStatus: ReviewStatusFilter,
    onSelectStatus: (ReviewStatusFilter) -> Unit,
    lastScanTimestamp: Long
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Review Queue Overview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                val scanTimeStr = if (lastScanTimestamp > 0) {
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(lastScanTimestamp))
                } else "Just now"
                Text(
                    text = "Updated: $scanTimeStr • Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewMetricCard(
                    title = "Pending Review",
                    count = reviewSummary.pendingReviewCount,
                    accentColor = KapturePrimaryPurple,
                    isSelected = selectedStatus == ReviewStatusFilter.PENDING_REVIEW,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(ReviewStatusFilter.PENDING_REVIEW) }
                )
                ReviewMetricCard(
                    title = "Needs Attention",
                    count = reviewSummary.needsAttentionCount,
                    accentColor = Amber500,
                    isSelected = selectedStatus == ReviewStatusFilter.NEEDS_ATTENTION,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(ReviewStatusFilter.NEEDS_ATTENTION) }
                )
                ReviewMetricCard(
                    title = "Confirmed",
                    count = reviewSummary.confirmedCount,
                    accentColor = Emerald500,
                    isSelected = selectedStatus == ReviewStatusFilter.CONFIRMED,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(ReviewStatusFilter.CONFIRMED) }
                )
            }
        }
    }
}

@Composable
fun ReviewCategoryTabsRow(
    selectedCategoryTab: ReviewCategoryTab,
    reviewSummary: ReviewSummary,
    onSelectCategoryTab: (ReviewCategoryTab) -> Unit
) {
    val tabs = listOf(
        ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS to (reviewSummary.ccPendingCount + reviewSummary.ccNeedsAttentionCount),
        ReviewCategoryTab.BANK_ACCOUNT_TRANSACTIONS to (reviewSummary.bankPendingCount + reviewSummary.bankNeedsAttentionCount)
    )
    val selectedIndex = if (selectedCategoryTab == ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS) 0 else 1

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = KapturePrimaryPurple,
                    height = 3.dp
                )
            }
        },
        divider = {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        },
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        tabs.forEachIndexed { index, (tab, count) ->
            val isSelected = selectedIndex == index
            Tab(
                selected = isSelected,
                onClick = { onSelectCategoryTab(tab) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (tab == ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS) Icons.Default.CreditCard else Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.displayName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (count > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ReviewStatusFilterRow(
    selectedStatus: ReviewStatusFilter,
    selectedCategory: ReviewCategoryTab,
    reviewSummary: ReviewSummary,
    onSelectStatus: (ReviewStatusFilter) -> Unit
) {
    val isCC = selectedCategory == ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS
    val filters = listOf(
        ReviewStatusFilter.PENDING_REVIEW to if (isCC) reviewSummary.ccPendingCount else reviewSummary.bankPendingCount,
        ReviewStatusFilter.NEEDS_ATTENTION to if (isCC) reviewSummary.ccNeedsAttentionCount else reviewSummary.bankNeedsAttentionCount,
        ReviewStatusFilter.CONFIRMED to if (isCC) reviewSummary.ccConfirmedCount else reviewSummary.bankConfirmedCount
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { (filter, count) ->
            val isSelected = selectedStatus == filter
            val activeColor = when (filter) {
                ReviewStatusFilter.PENDING_REVIEW -> KapturePrimaryPurple
                ReviewStatusFilter.NEEDS_ATTENTION -> Amber500
                ReviewStatusFilter.CONFIRMED -> Emerald500
            }

            FilterChip(
                selected = isSelected,
                onClick = { onSelectStatus(filter) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = filter.displayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (count > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color.White.copy(alpha = 0.25f) else activeColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else activeColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = activeColor,
                    selectedLabelColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun ReviewEmptyStateView(
    categoryTab: ReviewCategoryTab,
    statusFilter: ReviewStatusFilter,
    lastScanTimestamp: Long,
    onScanClick: () -> Unit,
    onRestoreClick: (() -> Unit)? = null
) {
    val categoryName = if (categoryTab == ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS) "credit card" else "bank account"

    val (title, description) = when (statusFilter) {
        ReviewStatusFilter.CONFIRMED -> {
            "No Confirmed Transactions Yet" to "Transactions you confirm or auto-save for your $categoryName will appear here."
        }
        ReviewStatusFilter.NEEDS_ATTENTION -> {
            "All Clear!" to "No $categoryName transactions require attention or account selection."
        }
        ReviewStatusFilter.PENDING_REVIEW -> {
            "You're all caught up!" to "No $categoryName transactions need your review right now."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = when (statusFilter) {
                    ReviewStatusFilter.CONFIRMED -> Emerald500.copy(alpha = 0.12f)
                    ReviewStatusFilter.NEEDS_ATTENTION -> Amber500.copy(alpha = 0.12f)
                    else -> KapturePrimaryPurple.copy(alpha = 0.12f)
                },
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (statusFilter) {
                            ReviewStatusFilter.CONFIRMED -> Icons.Default.CheckCircle
                            ReviewStatusFilter.NEEDS_ATTENTION -> Icons.Default.Warning
                            else -> Icons.Default.Check
                        },
                        contentDescription = null,
                        tint = when (statusFilter) {
                            ReviewStatusFilter.CONFIRMED -> Emerald500
                            ReviewStatusFilter.NEEDS_ATTENTION -> Amber500
                            else -> KapturePrimaryPurple
                        },
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan for Updates", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReviewMetricCard(
    title: String,
    count: Int,
    accentColor: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ReviewSummaryCard(
    reviewSummary: ReviewSummary,
    selectedStatus: ReviewStatus,
    onSelectStatus: (ReviewStatus) -> Unit,
    lastScanTimestamp: Long
) {
    ReviewQueueSummaryStrip(
        reviewSummary = reviewSummary,
        selectedStatus = when (selectedStatus) {
            ReviewStatus.NEEDS_ATTENTION -> ReviewStatusFilter.NEEDS_ATTENTION
            ReviewStatus.AUTO_PROCESSED, ReviewStatus.CONFIRMED -> ReviewStatusFilter.CONFIRMED
            else -> ReviewStatusFilter.PENDING_REVIEW
        },
        onSelectStatus = { filter ->
            onSelectStatus(
                when (filter) {
                    ReviewStatusFilter.NEEDS_ATTENTION -> ReviewStatus.NEEDS_ATTENTION
                    ReviewStatusFilter.CONFIRMED -> ReviewStatus.CONFIRMED
                    ReviewStatusFilter.PENDING_REVIEW -> ReviewStatus.PENDING_REVIEW
                }
            )
        },
        lastScanTimestamp = lastScanTimestamp
    )
}

@Composable
fun ReviewTypeFilterRow(
    detectionMode: TransactionDetectionMode,
    selectedTypeFilter: ReviewTypeFilter,
    allItems: List<UnifiedInboxItem>,
    onSelectFilter: (ReviewTypeFilter) -> Unit
) {
    val filters = when (detectionMode) {
        TransactionDetectionMode.CREDIT_CARDS_ONLY -> listOf(ReviewTypeFilter.CREDIT_CARDS)
        TransactionDetectionMode.BANK_ACCOUNTS_ONLY -> listOf(ReviewTypeFilter.BANK_ACCOUNTS)
        TransactionDetectionMode.BOTH -> listOf(
            ReviewTypeFilter.ALL_ENABLED,
            ReviewTypeFilter.CREDIT_CARDS,
            ReviewTypeFilter.BANK_ACCOUNTS
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { filter ->
            val count = when (filter) {
                ReviewTypeFilter.ALL_ENABLED -> allItems.size
                ReviewTypeFilter.CREDIT_CARDS -> allItems.count { it.isCreditCardTransaction }
                ReviewTypeFilter.BANK_ACCOUNTS -> allItems.count { it.isBankAccountTransaction }
            }
            val isSelected = filter == selectedTypeFilter
            val chipText = if (count > 0) "${filter.displayName} ($count)" else filter.displayName

            FilterChip(
                selected = isSelected,
                onClick = { onSelectFilter(filter) },
                label = {
                    Text(
                        text = chipText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KapturePrimaryPurple,
                    selectedLabelColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun ReviewStatusTabs(
    selectedStatus: ReviewStatus,
    summary: ReviewSummary,
    onSelectStatus: (ReviewStatus) -> Unit
) {
    val statuses = listOf(
        ReviewStatus.NEEDS_REVIEW to summary.needsReviewCount,
        ReviewStatus.AUTO_PROCESSED to summary.autoProcessedCount,
        ReviewStatus.DISMISSED to summary.dismissedCount
    )

    val selectedIndex = statuses.indexOfFirst { it.first == selectedStatus }.coerceAtLeast(0)

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = KapturePrimaryPurple
                )
            }
        },
        divider = {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        }
    ) {
        statuses.forEachIndexed { index, (status, count) ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onSelectStatus(status) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = status.displayName,
                            fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (selectedIndex == index) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (count > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedIndex == index) KapturePrimaryPurple else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedIndex == index) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ReviewTransactionCard(
    item: UnifiedInboxItem,
    cards: List<CreditCard>,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onConfirmSave: () -> Unit,
    onReviewDetails: () -> Unit,
    onMarkDuplicate: () -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit
) {
    val isNeedsReview = item.reviewStatus == ReviewStatus.NEEDS_REVIEW
    val isAutoProcessed = item.reviewStatus == ReviewStatus.AUTO_PROCESSED
    val isDismissed = item.reviewStatus == ReviewStatus.DISMISSED

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) KapturePrimaryPurple.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            when {
                isSelected -> KapturePrimaryPurple
                isNeedsReview -> Amber500.copy(alpha = 0.45f)
                isAutoProcessed -> Emerald500.copy(alpha = 0.25f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isSelectionMode, onClick = onToggleSelect)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Leading Logo + Title/Subtitle + Category Badge + Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = KapturePrimaryPurple,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Leading Institution / Merchant Avatar
                InboxLeadingIcon(item = item)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status or Module Tag
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        isAutoProcessed -> Emerald500.copy(alpha = 0.15f)
                        isDismissed -> Color.Gray.copy(alpha = 0.12f)
                        item.isCreditCardTransaction -> KapturePrimaryPurple.copy(alpha = 0.12f)
                        else -> ElectricBlue.copy(alpha = 0.12f)
                    }
                ) {
                    Text(
                        text = when {
                            isAutoProcessed -> "AUTO-PROCESSED"
                            isDismissed -> "DISMISSED"
                            item.isCreditCardTransaction -> "CREDIT CARD"
                            else -> "BANK ACCOUNT"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = when {
                            isAutoProcessed -> Emerald500
                            isDismissed -> Color.Gray
                            item.isCreditCardTransaction -> KapturePrimaryPurple
                            else -> ElectricBlue
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Three-dot Overflow Menu
                if (!isSelectionMode) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box {
                        var showCardMenu by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { showCardMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More actions",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showCardMenu,
                            onDismissRequest = { showCardMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Details") },
                                onClick = {
                                    showCardMenu = false
                                    onReviewDetails()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = KapturePrimaryPurple)
                                }
                            )
                            if (isNeedsReview) {
                                DropdownMenuItem(
                                    text = { Text("Mark as Duplicate") },
                                    onClick = {
                                        showCardMenu = false
                                        onMarkDuplicate()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DoneAll, contentDescription = null, tint = Amber500)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Dismiss") },
                                    onClick = {
                                        showCardMenu = false
                                        onDismiss()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                )
                            } else if (isAutoProcessed) {
                                DropdownMenuItem(
                                    text = { Text("Dismiss") },
                                    onClick = {
                                        showCardMenu = false
                                        onDismiss()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            DropdownMenuItem(
                                text = { Text("Delete Alert", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showCardMenu = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Amount, Direction & Card/Account Badge Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val amountDisplay = if (item.amountMinor != null && item.amountMinor > 0) {
                            CurrencyFormatter.format(item.amountMinor, item.currencyCode)
                        } else "Amount N/A"

                        val isGreen = item.isIncomeOrCredit
                        Text(
                            text = amountDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isGreen) Emerald500 else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.transactionTypeLabel ?: if (item.isCreditCardTransaction) "Card Transaction" else "Bank Transaction",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isGreen) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (item.accountOrCardSuffix != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "•••• ${item.accountOrCardSuffix}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Concise Review Reason Banner (if candidate needs review)
            if (isNeedsReview && !item.reviewReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Amber500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.reviewReason,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Explanation & Timestamp metadata
            Text(
                text = item.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val timeFormatted = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                Text(
                    text = "${item.sourceChannel} • $timeFormatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )

                if (isNeedsReview) {
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Dismiss", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Primary Action Buttons
            when {
                isDismissed -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = onRestore,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Restore to Review", fontSize = 12.sp)
                        }
                    }
                }
                isNeedsReview -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReviewDetails,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Edit Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = onConfirmSave,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Confirm & Save", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
                isAutoProcessed -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(14.dp))
                            Text("Automatically processed & saved", fontSize = 11.sp, color = Emerald500, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = onReviewDetails,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Edit", fontSize = 12.sp, color = KapturePrimaryPurple, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyReviewStateView(
    status: ReviewStatus,
    typeFilter: ReviewTypeFilter,
    lastScanTimestamp: Long,
    onScanClick: () -> Unit,
    onRestoreAllDismissed: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val (icon, tint) = when (status) {
                ReviewStatus.NEEDS_ATTENTION -> Icons.Default.Warning to Amber500
                ReviewStatus.AUTO_PROCESSED, ReviewStatus.CONFIRMED -> Icons.Default.CheckCircle to KapturePrimaryPurple
                ReviewStatus.DISMISSED -> Icons.Default.DeleteSweep to MaterialTheme.colorScheme.onSurfaceVariant
                else -> Icons.Default.CheckCircle to Emerald500
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            val title = when (status) {
                ReviewStatus.NEEDS_ATTENTION -> "No Attention Required"
                ReviewStatus.AUTO_PROCESSED, ReviewStatus.CONFIRMED -> "No Auto-Processed Transactions"
                ReviewStatus.DISMISSED -> "No Dismissed Transactions"
                else -> "You're all caught up!"
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            val subtitle = when (status) {
                ReviewStatus.NEEDS_ATTENTION -> "All flagged transactions have been resolved."
                ReviewStatus.AUTO_PROCESSED, ReviewStatus.CONFIRMED -> "High-confidence credit card and bank account transactions will appear here after automated processing."
                ReviewStatus.DISMISSED -> "Transactions you dismiss from Review will appear here and can be restored anytime."
                else -> "No financial transactions need your review right now. Reliable transactions are saved automatically."
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (lastScanTimestamp > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                val scanFormatted = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(lastScanTimestamp))
                Text(
                    text = "Last scan: $scanFormatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.85f).height(46.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan for Transactions", fontWeight = FontWeight.SemiBold)
            }

            if (onRestoreAllDismissed != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRestoreAllDismissed,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore Dismissed Transactions")
                }
            }
        }
    }
}

@Composable
fun InboxSummarySection(
    summary: com.creditcardmanager.app.domain.inbox.InboxSummary,
    selectedStatus: InboxStatus,
    onSelectStatus: (InboxStatus) -> Unit,
    lastScanTimestamp: Long
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Review Queue Overview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                val scanTimeStr = if (lastScanTimestamp > 0) {
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(lastScanTimestamp))
                } else "Just now"
                Text(
                    text = "Updated: $scanTimeStr • Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricCard(
                    title = "Pending",
                    count = summary.pendingReviewCount,
                    accentColor = ElectricBlue,
                    isSelected = selectedStatus == InboxStatus.PENDING,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(InboxStatus.PENDING) }
                )
                SummaryMetricCard(
                    title = "Matches",
                    count = summary.potentialMatchesCount,
                    accentColor = Emerald500,
                    isSelected = selectedStatus == InboxStatus.MATCHES,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(InboxStatus.MATCHES) }
                )
                SummaryMetricCard(
                    title = "Attention",
                    count = summary.needsAttentionCount,
                    accentColor = Amber500,
                    isSelected = selectedStatus == InboxStatus.NEEDS_ATTENTION,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(InboxStatus.NEEDS_ATTENTION) }
                )
                SummaryMetricCard(
                    title = "Confirmed",
                    count = summary.confirmedCount,
                    accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    isSelected = selectedStatus == InboxStatus.CONFIRMED,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(InboxStatus.CONFIRMED) }
                )
            }
        }
    }
}

@Composable
fun SummaryMetricCard(
    title: String,
    count: Int,
    accentColor: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InboxCategoryFilterRow(
    selectedCategory: InboxCategory,
    categoryCounts: Map<InboxCategory, Int> = emptyMap(),
    onSelectCategory: (InboxCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InboxCategory.entries.forEach { cat ->
            val isSelected = cat == selectedCategory
            val count = categoryCounts[cat] ?: 0
            val chipText = if (count > 0) "${cat.displayName} ($count)" else cat.displayName
            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(cat) },
                label = {
                    Text(
                        text = chipText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue,
                    selectedLabelColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun InboxStatusTabs(
    selectedStatus: InboxStatus,
    summary: com.creditcardmanager.app.domain.inbox.InboxSummary,
    onSelectStatus: (InboxStatus) -> Unit
) {
    val statuses = listOf(
        InboxStatus.PENDING to summary.pendingReviewCount,
        InboxStatus.MATCHES to summary.potentialMatchesCount,
        InboxStatus.NEEDS_ATTENTION to summary.needsAttentionCount,
        InboxStatus.CONFIRMED to summary.confirmedCount,
        InboxStatus.DISMISSED to summary.dismissedCount
    )

    val selectedIndex = statuses.indexOfFirst { it.first == selectedStatus }.coerceAtLeast(0)

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 16.dp,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = ElectricBlue
                )
            }
        },
        divider = {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        }
    ) {
        statuses.forEachIndexed { index, (status, count) ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onSelectStatus(status) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = status.displayName,
                            fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (selectedIndex == index) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (count > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedIndex == index) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedIndex == index) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun UnifiedDetectionCard(
    item: UnifiedInboxItem,
    cards: List<CreditCard>,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onQuickConfirm: () -> Unit,
    onReviewDetails: () -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit
) {
    val isNeedsAttention = item.status == InboxStatus.NEEDS_ATTENTION
    val isMatch = item.status == InboxStatus.MATCHES
    val isDismissed = item.status == InboxStatus.DISMISSED
    val isConfirmed = item.status == InboxStatus.CONFIRMED

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            when {
                isSelected -> ElectricBlue
                isNeedsAttention -> Amber500.copy(alpha = 0.5f)
                isMatch -> ElectricBlue.copy(alpha = 0.35f)
                isConfirmed -> Emerald500.copy(alpha = 0.25f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isSelectionMode, onClick = onToggleSelect)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Icon + Title/Subtitle + Category Badge + Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ElectricBlue,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Leading Icon
                InboxLeadingIcon(item = item)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Pill
                InboxStatusBadge(item = item)

                // Card Overflow Menu (visible when not selecting)
                if (!isSelectionMode) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box {
                        var showCardMenu by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { showCardMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Item actions",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showCardMenu,
                            onDismissRequest = { showCardMenu = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Review Details") },
                                onClick = {
                                    showCardMenu = false
                                    onReviewDetails()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = ElectricBlue)
                                }
                            )
                            if (!isConfirmed) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when {
                                                isNeedsAttention -> "Resolve Conflict"
                                                item.isNewDiscovery -> "Add to Portfolio"
                                                else -> "Confirm & Save"
                                            }
                                        )
                                    },
                                    onClick = {
                                        showCardMenu = false
                                        onQuickConfirm()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Emerald500)
                                    }
                                )
                            }
                            if (!isDismissed && !isConfirmed) {
                                DropdownMenuItem(
                                    text = { Text("Dismiss") },
                                    onClick = {
                                        showCardMenu = false
                                        onDismiss()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                )
                            }
                            if (isDismissed) {
                                DropdownMenuItem(
                                    text = { Text("Restore to Queue") },
                                    onClick = {
                                        showCardMenu = false
                                        onRestore()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Restore, contentDescription = null, tint = ElectricBlue)
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Delete from Inbox", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showCardMenu = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Financial Values & Category Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val amountText = if (item.amountMinor != null && item.amountMinor > 0L) {
                            CurrencyFormatter.format(item.amountMinor, item.currencyCode)
                        } else "Pending Evaluation"

                        val amountLabel = when (item.category) {
                            InboxCategory.CREDIT_CARDS -> if (item.itemType == "STATEMENT") "Statement Balance" else "Credit Limit"
                            InboxCategory.BANK_ACCOUNTS, InboxCategory.WALLETS -> "Current Balance"
                            InboxCategory.DEPOSITS_SCHEMES, InboxCategory.INVESTMENTS_GOLD -> "Valuation / Amount"
                            InboxCategory.LOANS_INSURANCE -> "EMI / Balance"
                            else -> if (item.transactionType == TransactionType.PAYMENT) "Payment Received" else "Amount"
                        }

                        Text(
                            text = amountText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.transactionType == TransactionType.PAYMENT) Emerald500 else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = amountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Secondary detail if present
                    if (item.secondaryAmountMinor != null && item.secondaryAmountMinor > 0L) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyFormatter.format(item.secondaryAmountMinor, item.currencyCode),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ElectricBlue
                            )
                            Text(
                                text = if (item.itemType == "STATEMENT") "Min Due" else "Available Limit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (item.accountOrCardSuffix != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "•••• ${item.accountOrCardSuffix}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Explanation & Source Tag
            Text(
                text = item.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Conflict Warning Box if needed
            if (!item.conflictDescription.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.conflictDescription,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Proposed Match Preview if matched
            if (!isNeedsAttention && !item.matchedRecordName.isNullOrBlank() && !isConfirmed && !isDismissed) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Matches portfolio: ${item.matchedRecordName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald500,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata & Dismiss Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val timeFormatted = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                Text(
                    text = "${item.sourceChannel} • $timeFormatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isDismissed && !isConfirmed) {
                        TextButton(
                            onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Dismiss", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete detection from Inbox",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Action Buttons Row
            if (isDismissed) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = onRestore,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore to Queue", fontSize = 12.sp)
                    }
                }
            } else if (!isConfirmed) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReviewDetails,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Review Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onQuickConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNeedsAttention) Amber500 else ElectricBlue
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                isNeedsAttention -> "Resolve"
                                item.isNewDiscovery -> "Add to Portfolio"
                                else -> "Confirm"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InboxLeadingIcon(item: UnifiedInboxItem) {
    when (item.category) {
        InboxCategory.TRANSACTIONS -> {
            MerchantBrandAssets.MerchantLogoAvatar(
                merchantName = item.title,
                size = 38.dp
            )
        }
        InboxCategory.CREDIT_CARDS -> {
            OfficialBankLogo(
                bankName = item.institutionOrBank,
                cardName = item.title,
                modifier = Modifier.size(38.dp),
                useContainer = false
            )
        }
        InboxCategory.BANK_ACCOUNTS -> {
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = FinancialCategory.BANK_ACCOUNT,
                size = 38.dp
            )
        }
        InboxCategory.WALLETS -> {
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = FinancialCategory.WALLET,
                size = 38.dp
            )
        }
        InboxCategory.DEPOSITS_SCHEMES -> {
            val resolvedCategory = item.underlyingAccount?.financialCategory ?: FinancialCategory.FIXED_DEPOSIT
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = resolvedCategory,
                size = 38.dp
            )
        }
        InboxCategory.INVESTMENTS_GOLD -> {
            val resolvedCategory = item.underlyingAccount?.financialCategory ?: FinancialCategory.MUTUAL_FUND
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = resolvedCategory,
                size = 38.dp
            )
        }
        InboxCategory.LOANS_INSURANCE -> {
            val resolvedCategory = item.underlyingAccount?.financialCategory ?: if (item.title.contains("loan", ignoreCase = true) || item.subtitle.contains("loan", ignoreCase = true)) {
                FinancialCategory.LOAN
            } else {
                FinancialCategory.INSURANCE
            }
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = resolvedCategory,
                size = 38.dp
            )
        }
        else -> {
            val resolvedCategory = item.underlyingAccount?.financialCategory ?: FinancialCategory.OTHER
            FinancialBrandAssets.FinancialInstitutionLogo(
                institutionName = item.institutionOrBank ?: item.title,
                category = resolvedCategory,
                size = 38.dp
            )
        }
    }
}

@Composable
fun InboxStatusBadge(item: UnifiedInboxItem) {
    val (label, bg, fg) = when {
        item.status == InboxStatus.CONFIRMED -> Triple("CONFIRMED", Emerald500.copy(alpha = 0.12f), Emerald500)
        item.status == InboxStatus.DISMISSED -> Triple("DISMISSED", Color.Gray.copy(alpha = 0.12f), Color.Gray)
        item.status == InboxStatus.NEEDS_ATTENTION -> Triple("NEEDS ATTENTION", Amber500.copy(alpha = 0.15f), Amber500)
        item.status == InboxStatus.MATCHES -> Triple("MATCHED", ElectricBlue.copy(alpha = 0.12f), ElectricBlue)
        item.isNewDiscovery -> Triple("NEW", Emerald500.copy(alpha = 0.15f), Emerald500)
        else -> Triple(item.category.badgeLabel.uppercase(), ElectricBlue.copy(alpha = 0.10f), ElectricBlue)
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxItemDetailBottomSheet(
    item: UnifiedInboxItem,
    cards: List<CreditCard>,
    categories: List<Category>,
    onDismissRequest: () -> Unit,
    onConfirmSave: (cardId: String?, categoryId: String?, customNickname: String?, customAmountMinor: Long?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var editedNickname by remember { mutableStateOf(item.title) }
    var editedAmountText by remember {
        mutableStateOf(if (item.amountMinor != null && item.amountMinor > 0) (item.amountMinor / 100).toString() else "")
    }

    var selectedTargetCardId by remember {
        mutableStateOf(item.matchedRecordId ?: cards.firstOrNull()?.id ?: "")
    }

    var selectedCategoryId by remember {
        mutableStateOf(categories.firstOrNull()?.id ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Review Detection Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Confirm details before saving to your financial ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Editable Nickname / Title
            OutlinedTextField(
                value = editedNickname,
                onValueChange = { editedNickname = it },
                label = { Text("Name / Merchant / Nickname") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Editable Amount
            OutlinedTextField(
                value = editedAmountText,
                onValueChange = { editedAmountText = it },
                label = { Text("Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Card Selector if Transaction or Statement
            if (cards.isNotEmpty() && (item.category == InboxCategory.TRANSACTIONS || item.category == InboxCategory.CREDIT_CARDS)) {
                val selectedCard = cards.firstOrNull { it.id == selectedTargetCardId } ?: cards.firstOrNull()

                com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                    selectedCard = selectedCard,
                    cards = cards,
                    onCardSelected = { card ->
                        selectedTargetCardId = card.id
                    },
                    label = "Linked Card",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Category Selector if Transaction
            if (categories.isNotEmpty() && item.category == InboxCategory.TRANSACTIONS) {
                val selectedCat = categories.firstOrNull { it.id == selectedCategoryId }
                com.creditcardmanager.app.ui.components.AppDropdownField(
                    label = "Category",
                    selectedValue = selectedCat,
                    options = categories,
                    onOptionSelected = { cat ->
                        selectedCategoryId = cat.id
                    },
                    itemText = { it.name },
                    itemLeadingIcon = { cat ->
                        com.creditcardmanager.app.ui.components.CategoryVisuals.CategoryIconBadge(
                            iconKey = cat.iconKey,
                            categoryName = cat.name,
                            categoryId = cat.id,
                            colorHex = cat.colorHex,
                            size = 22.dp
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Raw Snippet Preview Box
            if (item.rawSnippet.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ORIGINAL SOURCE MESSAGE (${item.sourceChannel.uppercase()})",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.rawSnippet,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val parsedAmountMinor = editedAmountText.toDoubleOrNull()?.let { (it * 100).toLong() } ?: item.amountMinor
                        onConfirmSave(
                            selectedTargetCardId,
                            selectedCategoryId,
                            editedNickname,
                            parsedAmountMinor
                        )
                    },
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Portfolio", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EmptyInboxStateView(
    category: InboxCategory,
    status: InboxStatus,
    lastScanTimestamp: Long,
    onScanClick: () -> Unit,
    onResetCategory: () -> Unit,
    onRestoreClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (status == InboxStatus.CONFIRMED) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val title = if (category == InboxCategory.ALL) {
                when (status) {
                    InboxStatus.PENDING -> "You're all caught up!"
                    InboxStatus.MATCHES -> "No Potential Matches"
                    InboxStatus.NEEDS_ATTENTION -> "No Items Needing Attention"
                    InboxStatus.CONFIRMED -> "No Confirmed Items Yet"
                    InboxStatus.DISMISSED -> "No Dismissed Items"
                }
            } else {
                "No ${category.displayName} in ${status.displayName}"
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            val subtitle = if (category == InboxCategory.ALL) {
                when (status) {
                    InboxStatus.PENDING -> "No financial items need your review right now."
                    InboxStatus.MATCHES -> "All detected items have been resolved or are new discoveries."
                    InboxStatus.NEEDS_ATTENTION -> "No limit discrepancies, duplicates, or ambiguous alerts detected."
                    InboxStatus.CONFIRMED -> "Confirmed financial items will appear here for historical reference."
                    InboxStatus.DISMISSED -> "Dismissed items can be restored to your pending queue anytime."
                }
            } else {
                "No ${category.displayName.lowercase()} items found matching this filter."
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            if (lastScanTimestamp > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                val scanFormatted = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(lastScanTimestamp))
                Text(
                    text = "Last scan: $scanFormatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = onScanClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(0.82f).height(46.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan for Updates", fontWeight = FontWeight.SemiBold)
                }

                if (category != InboxCategory.ALL || onRestoreClick != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (category != InboxCategory.ALL) {
                            OutlinedButton(
                                onClick = onResetCategory,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("View All Categories")
                            }
                        }

                        if (onRestoreClick != null) {
                            OutlinedButton(
                                onClick = onRestoreClick,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore Alerts")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanTimeRangeBottomSheet(
    onDismissRequest: () -> Unit,
    cardsCount: Int = 0,
    bankAccountsCount: Int = 0,
    unconfirmedAccountsCount: Int = 0,
    onScanAccountsFirst: () -> Unit = {},
    onConfirmDetectedAccounts: () -> Unit = {},
    onSelectRange: (daysBack: Int) -> Unit,
    onCustomRangeClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Import historical Email & SMS?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Scan banking SMS, emails & statements from past period:",
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Guidance & Prerequisite Callout: Scan Financial Accounts First
            if (cardsCount == 0 && bankAccountsCount == 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scan Accounts First Recommended",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = Amber500
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Before scanning historical transactions, scan and save your Credit Cards & Bank Accounts. Once saved, all transactions will be automatically matched and saved directly into each card or bank account.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onScanAccountsFirst,
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan Financial Accounts First", fontSize = 12.5.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (unconfirmedAccountsCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    color = KapturePrimaryPurple.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, KapturePrimaryPurple.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = KapturePrimaryPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$unconfirmedAccountsCount Detected Accounts Ready",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Save your detected cards & accounts now to automatically assign and save all matching transactions directly into each card or bank account.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onConfirmDetectedAccounts,
                            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Confirm Accounts & Auto-Save Transactions", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Option 1: Today's transactions & statements
            HistoricalScanOptionItem(
                icon = Icons.Default.FastForward,
                iconTint = ElectricBlue,
                title = "Today's transactions & statements",
                subtitle = "Scan messages & emails received in the last 24 hours.",
                onClick = {
                    onSelectRange(1)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 2: Last 1 month
            HistoricalScanOptionItem(
                icon = Icons.Default.CalendarViewMonth,
                iconTint = ElectricBlue,
                title = "Last 1 month",
                subtitle = "Scan banking emails & statements from past 30 days.",
                onClick = {
                    onSelectRange(30)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 3: Last 2 months
            HistoricalScanOptionItem(
                icon = Icons.Default.CalendarToday,
                iconTint = ElectricBlue,
                title = "Last 2 months",
                subtitle = "Scan banking emails & statements from past 60 days.",
                onClick = {
                    onSelectRange(60)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 4: Last 6 months
            HistoricalScanOptionItem(
                icon = Icons.Default.AccessTime,
                iconTint = ElectricBlue,
                title = "Last 6 months",
                subtitle = "Scan banking emails & statements from past 180 days.",
                onClick = {
                    onSelectRange(180)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 5: Last 1 year
            HistoricalScanOptionItem(
                icon = Icons.Default.DateRange,
                iconTint = ElectricBlue,
                title = "Last 1 year",
                subtitle = "Scan banking emails & statements from past 365 days.",
                onClick = {
                    onSelectRange(365)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 6: All time
            HistoricalScanOptionItem(
                icon = Icons.Default.AllInclusive,
                iconTint = ElectricBlue,
                title = "All time",
                subtitle = "Scan all historical banking emails & statements in your inbox.",
                onClick = {
                    onSelectRange(0)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Option 7: Custom range
            HistoricalScanOptionItem(
                icon = Icons.Default.Tune,
                iconTint = ElectricBlue,
                title = "Custom range",
                subtitle = "Specify custom number of days to scan.",
                onClick = {
                    onCustomRangeClick()
                }
            )
        }
    }
}

@Composable
private fun HistoricalScanOptionItem(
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
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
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
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun CustomScanDaysDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (days: Int) -> Unit
) {
    var daysText by remember { mutableStateOf("90") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(Icons.Default.Tune, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(28.dp))
        },
        title = {
            Text(text = "Custom Scan Range", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Enter the number of past days to scan for financial alerts from both SMS & Email:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = daysText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 5) {
                            daysText = input
                        }
                    },
                    label = { Text("Days back") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Quick Presets:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 45, 90, 180).forEach { pDays ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (daysText == pDays.toString()) ElectricBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (daysText == pDays.toString()) ElectricBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { daysText = pDays.toString() }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${pDays}d",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (daysText == pDays.toString()) ElectricBlue else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = daysText.toIntOrNull() ?: 30
                    onConfirm(days)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("Start Scan", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

