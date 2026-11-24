package com.creditcardmanager.app.ui.screens.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FilterList
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Verified
import com.creditcardmanager.app.domain.security.PermissionStatus
import com.creditcardmanager.app.ui.components.MerchantBrandAssets
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.components.SmartPermissionRationaleDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class InboxFilterCategory(val label: String) {
    ALL("All"),
    PURCHASES("Purchases"),
    PAYMENTS_REFUNDS("Payments & Refunds"),
    EMIS("EMIs"),
    HIGH_VALUE("High Value")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectedTransactionsReviewScreen(
    viewModel: AppViewModel,
    highlightRecommendationId: String? = null,
    onNavigateToPermissions: () -> Unit = {},
    onNavigateToAddCard: ((bankName: String?, suffix: String?) -> Unit)? = null,
    onNavigateUp: () -> Unit
) {
    val pendingList by viewModel.pendingDetectedTransactions.collectAsState()
    val savedList by viewModel.savedDetectedTransactions.collectAsState()
    val dismissedList by viewModel.dismissedDetectedTransactions.collectAsState()

    val cards by viewModel.cards.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(InboxFilterCategory.ALL) }
    var showHelperBanner by remember { mutableStateOf(true) }
    val context = LocalContext.current
    var isNotificationListenerGranted by remember {
        mutableStateOf(
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        )
    }
    var isSmsPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isSmsPermissionGranted = granted
    }

    var showSimulateDialog by remember { mutableStateOf(false) }
    var showClearDismissedDialog by remember { mutableStateOf(false) }
    var showSmsRationaleDialog by remember { mutableStateOf(false) }
    var quickAddCardTargetDetected by remember { mutableStateOf<DetectedTransaction?>(null) }

    val listState = rememberLazyListState()

    // Automatically navigate & scroll to tapped notification alert item
    LaunchedEffect(highlightRecommendationId, pendingList) {
        if (!highlightRecommendationId.isNullOrBlank()) {
            val pendingIndex = pendingList.indexOfFirst { it.id == highlightRecommendationId }
            if (pendingIndex != -1) {
                selectedTabIndex = 0
                listState.animateScrollToItem(pendingIndex)
            } else {
                val savedIndex = savedList.indexOfFirst { it.id == highlightRecommendationId }
                if (savedIndex != -1) {
                    selectedTabIndex = 1
                }
            }
        }
    }

    val tabs = listOf("Pending", "Saved", "Dismissed")

    // Filter items based on active category filter
    val currentTabItems = when (selectedTabIndex) {
        0 -> pendingList
        1 -> savedList
        else -> dismissedList
    }

    val filteredItems = remember(currentTabItems, selectedFilter) {
        currentTabItems.filter { item ->
            when (selectedFilter) {
                InboxFilterCategory.ALL -> true
                InboxFilterCategory.PURCHASES -> item.transactionType == TransactionType.PURCHASE
                InboxFilterCategory.PAYMENTS_REFUNDS -> item.transactionType == TransactionType.PAYMENT ||
                        item.transactionType == TransactionType.REFUND ||
                        item.transactionType == TransactionType.REVERSAL ||
                        item.transactionType == TransactionType.CASHBACK
                InboxFilterCategory.EMIS -> item.isEmiDetected || item.transactionType == TransactionType.EMI_INSTALLMENT
                InboxFilterCategory.HIGH_VALUE -> item.amountMinor >= 500000L || item.confidenceScore >= 0.85f
            }
        }
    }

    // Group filtered items by friendly date bucket (Today, Yesterday, Earlier This Week, etc.)
    val groupedItems = remember(filteredItems) {
        filteredItems.groupBy { getRelativeDateGroup(it.transactionDate) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Transaction Inbox",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (pendingList.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElectricBlue
                                ) {
                                    Text(
                                        text = "${pendingList.size} new",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Review transactions detected from SMS & email",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate Back")
                    }
                },
                actions = {
                    if (selectedTabIndex == 2 && dismissedList.isNotEmpty()) {
                        IconButton(onClick = { showClearDismissedDialog = true }) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "Clear All Dismissed",
                                tint = MaterialTheme.colorScheme.error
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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Live Automatic Detection Setup Banner (if permissions are missing)
            if (!isSmsPermissionGranted || !isNotificationListenerGranted) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Automatic Detection Setup",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "To detect card transactions in real time as bank SMS and app alerts arrive, configure integrations below:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isSmsPermissionGranted) {
                                Button(
                                    onClick = { showSmsRationaleDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Opt-In SMS Alerts", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (!isNotificationListenerGranted) {
                                OutlinedButton(
                                    onClick = {
                                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        })
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Enable App Listener", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            OutlinedButton(
                                onClick = onNavigateToPermissions,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Integrations Hub", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Material 3 Full-Width Segmented Status Tabs: Pending, Saved, Dismissed
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.background,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = when (selectedTabIndex) {
                                0 -> ElectricBlue
                                1 -> Emerald500
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    val count = when (index) {
                        0 -> pendingList.size
                        1 -> savedList.size
                        else -> dismissedList.size
                    }

                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTabIndex == index) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (count > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when (index) {
                                            0 -> ElectricBlue.copy(alpha = 0.15f)
                                            1 -> Emerald500.copy(alpha = 0.15f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = count.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when (index) {
                                                0 -> ElectricBlue
                                                1 -> Emerald500
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            // Message Category / Type Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InboxFilterCategory.values().forEach { category ->
                    val isSelected = selectedFilter == category
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { selectedFilter = category }
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Tab Content
            when (selectedTabIndex) {
                0 -> {
                    // PENDING RECOMMENDATIONS TAB
                    if (pendingList.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.Default.DoneAll,
                            title = "All Caught Up!",
                            subtitle = "No pending card transaction alerts. As bank SMS and emails arrive on your device, they will appear here for 1-tap review.",
                            actionButton = {
                                Button(
                                    onClick = { showSimulateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test Alert Detection & Notification")
                                }
                            }
                        )
                    } else if (filteredItems.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.Default.FilterList,
                            title = "No Matches for Filter",
                            subtitle = "Try selecting 'All' to review all ${pendingList.size} pending alerts."
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Instructional banner
                            if (showHelperBanner) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ElectricBlue.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.22f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Review and save detected transactions.",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "Tap 'Save' to record into your offline financial ledger, or 'Dismiss' to ignore.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { showHelperBanner = false },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Dismiss Banner",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Grouped items by date
                            groupedItems.forEach { (dateHeader, itemsInGroup) ->
                                item(key = "header_$dateHeader") {
                                    DateSectionHeader(
                                        title = dateHeader,
                                        count = itemsInGroup.size
                                    )
                                }

                                items(itemsInGroup, key = { it.id }) { detected ->
                                    val isHighlighted = detected.id == highlightRecommendationId
                                    PendingRecommendationCard(
                                        detected = detected,
                                        cards = cards,
                                        categories = categories,
                                        isHighlighted = isHighlighted,
                                        onConfirm = { cardId, categoryId ->
                                            viewModel.confirmDetectedTransaction(detected, cardId, categoryId) {}
                                        },
                                        onDismiss = {
                                            viewModel.dismissDetectedTransaction(detected.id)
                                        },
                                        onPromptAddCard = { _, _ ->
                                            quickAddCardTargetDetected = detected
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // SAVED ITEMS TAB
                    if (savedList.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.Default.CheckCircle,
                            title = "No Saved Items Yet",
                            subtitle = "When you confirm transaction recommendations, they will appear here and in your transaction ledger."
                        )
                    } else if (filteredItems.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.Default.FilterList,
                            title = "No Matches for Filter",
                            subtitle = "Try selecting 'All' to view all ${savedList.size} saved transactions."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            groupedItems.forEach { (dateHeader, itemsInGroup) ->
                                item(key = "saved_header_$dateHeader") {
                                    DateSectionHeader(
                                        title = dateHeader,
                                        count = itemsInGroup.size
                                    )
                                }

                                items(itemsInGroup, key = { it.id }) { detected ->
                                    SavedRecommendationCard(detected = detected)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // DISMISSED ITEMS TAB
                    if (dismissedList.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.AutoMirrored.Filled.Message,
                            title = "No Dismissed Items",
                            subtitle = "Dismissed recommendations are safely preserved here so they never reappear unexpectedly, and can be restored if dismissed by mistake."
                        )
                    } else if (filteredItems.isEmpty()) {
                        EmptyInboxView(
                            icon = Icons.Default.FilterList,
                            title = "No Matches for Filter",
                            subtitle = "Try selecting 'All' to view all ${dismissedList.size} dismissed alerts."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            groupedItems.forEach { (dateHeader, itemsInGroup) ->
                                item(key = "dismissed_header_$dateHeader") {
                                    DateSectionHeader(
                                        title = dateHeader,
                                        count = itemsInGroup.size
                                    )
                                }

                                items(itemsInGroup, key = { it.id }) { detected ->
                                    DismissedRecommendationCard(
                                        detected = detected,
                                        onRestore = {
                                            viewModel.restoreDismissedTransaction(detected.id)
                                        },
                                        onDelete = {
                                            viewModel.deleteDetectedTransaction(detected.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDismissedDialog) {
        AlertDialog(
            onDismissRequest = { showClearDismissedDialog = false },
            title = { Text("Clear All Dismissed Alerts?") },
            text = { Text("This will permanently remove all dismissed alerts from your inbox history. Saved transactions and your ledger are not affected.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllDismissed()
                        showClearDismissedDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDismissedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSimulateDialog) {
        com.creditcardmanager.app.ui.screens.reminders.InteractiveNotificationTestingDialog(
            viewModel = viewModel,
            onDismissRequest = { showSimulateDialog = false },
            initialTab = 2
        )
    }

    if (showSmsRationaleDialog) {
        SmartPermissionRationaleDialog(
            title = "Bank SMS Transaction Alerts",
            icon = Icons.Default.Sms,
            status = if (isSmsPermissionGranted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
            purposeExplanation = "Detects card transactions, debits, reversals, and unbilled charges in real time as your bank sends SMS transaction alerts.",
            privacyGuarantee = "Google Play Policy Compliant: 100% On-Device Regex Parsing. Personal non-bank messages and OTPs are never read, stored, or transmitted.",
            fallbackExplanation = "If you decline, you can still use the Notification Listener, share SMS text into the app via the Share Sheet, or import bank statements.",
            primaryButtonText = "Allow SMS Alerts",
            onConfirm = {
                showSmsRationaleDialog = false
                smsPermissionLauncher.launch(Manifest.permission.RECEIVE_SMS)
            },
            onDismiss = { showSmsRationaleDialog = false }
        )
    }

    if (quickAddCardTargetDetected != null) {
        val target = quickAddCardTargetDetected!!
        QuickAddCardModal(
            detected = target,
            onDismiss = { quickAddCardTargetDetected = null },
            onCardCreated = { newCard ->
                viewModel.saveCard(newCard) {
                    viewModel.confirmDetectedTransaction(target, newCard.id, target.predictedCategory) {}
                }
                quickAddCardTargetDetected = null
            },
            onNavigateToFullForm = {
                val b = target.bankName
                val s = target.cardSuffix
                quickAddCardTargetDetected = null
                onNavigateToAddCard?.invoke(b, s)
            }
        )
    }
}

@Composable
private fun DateSectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "$count item${if (count > 1) "s" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PendingRecommendationCard(
    detected: DetectedTransaction,
    cards: List<CreditCard>,
    categories: List<Category>,
    isHighlighted: Boolean,
    onConfirm: (cardId: String, categoryId: String) -> Unit,
    onDismiss: () -> Unit,
    onPromptAddCard: (bankName: String?, suffix: String?) -> Unit
) {
    // Attempt auto-match card by suffix or existing matched card id
    val matchedCard = cards.firstOrNull { it.id == detected.matchedCardId }
        ?: cards.firstOrNull { !detected.cardSuffix.isNullOrBlank() && it.lastFourDigits == detected.cardSuffix }

    var selectedCardId by remember(detected.id, matchedCard) { mutableStateOf(matchedCard?.id ?: "") }
    var selectedCategoryId by remember(detected.id) { mutableStateOf(detected.predictedCategory) }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
    val isCardSuffixMatched = !detected.cardSuffix.isNullOrBlank() && cards.any { it.lastFourDigits == detected.cardSuffix }

    val isCredit = detected.transactionType == TransactionType.REFUND ||
            detected.transactionType == TransactionType.PAYMENT ||
            detected.transactionType == TransactionType.REVERSAL
    val isPayment = detected.transactionType == TransactionType.PAYMENT
    val amountColor = if (isCredit) Emerald500 else Rose500

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isHighlighted) 4.dp else 1.dp,
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) Amber500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Highlight Banner when opened from system notification tap
            if (isHighlighted) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Amber500.copy(alpha = 0.15f),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Amber500, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Selected from notification alert",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Amber500
                        )
                    }
                }
            }

            // Top Header: Merchant Avatar + Merchant Info & Pills + Relative Time & Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Merchant Logo Avatar
                MerchantBrandAssets.MerchantLogoAvatar(
                    merchantName = detected.merchantName,
                    category = detected.predictedCategory,
                    size = 44.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Middle Info Column: Name, Formatted Date, Badges
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = detected.merchantName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US).format(Date(detected.transactionDate)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    // Pills Row: Match % pill, Bank name pill, Suffix pill
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ElectricBlue.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${(detected.confidenceScore * 100).toInt()}% match",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        if (!detected.bankName.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = detected.bankName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (!detected.cardSuffix.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "••${detected.cardSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right Column: Relative time + More icon on top row, Amount below
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = formatFriendlyTimestamp(detected.transactionDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = (if (isCredit) "+ " else "- ") + CurrencyFormatter.format(detected.amountMinor, currencyCode = detected.currencyCode),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = amountColor
                    )
                }
            }

            // Unrecognized Card Banner
            if (!isCardSuffixMatched && !detected.cardSuffix.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Amber500.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPromptAddCard(detected.bankName, detected.cardSuffix) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OfficialBankLogo(
                            bankName = detected.bankName ?: "",
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "New card detected · ••${detected.cardSuffix}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "This card is not saved yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // EMI Info Banner if applicable
            if (detected.isEmiDetected) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElectricBlue.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EMI Installment: ${detected.emiTenureMonths ?: "?"} Months" +
                                    (detected.emiMonthlyAmountMinor?.let { " @ " + CurrencyFormatter.format(it, detected.currencyCode) + "/mo" } ?: ""),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card Selector
            com.creditcardmanager.app.ui.components.CreditCardSelectorField(
                selectedCard = selectedCard,
                cards = cards,
                onCardSelected = { c -> selectedCardId = c.id },
                label = "Target credit card",
                modifier = Modifier.fillMaxWidth()
            )

            // Expense Category Selector (only for purchases, not payments)
            if (!isPayment && categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                com.creditcardmanager.app.ui.components.AppDropdownField(
                    label = "Expense Category",
                    selectedValue = selectedCategory,
                    options = categories,
                    onOptionSelected = { cat -> selectedCategoryId = cat.id },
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
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Action Buttons: Dismiss & Dynamic Save / Add Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricBlue)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dismiss", maxLines = 1, style = MaterialTheme.typography.labelLarge, color = ElectricBlue)
                }

                if (selectedCard != null) {
                    Button(
                        onClick = { onConfirm(selectedCardId, selectedCategoryId) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save", maxLines = 1, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { onPromptAddCard(detected.bankName, detected.cardSuffix) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add card", maxLines = 1, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedRecommendationCard(detected: DetectedTransaction) {
    val isCredit = detected.transactionType == TransactionType.REFUND ||
            detected.transactionType == TransactionType.PAYMENT ||
            detected.transactionType == TransactionType.REVERSAL
    val isPayment = detected.transactionType == TransactionType.PAYMENT
    val amountColor = if (isCredit) Emerald500 else MaterialTheme.colorScheme.onSurface

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MerchantBrandAssets.MerchantLogoAvatar(
                    merchantName = detected.merchantName,
                    category = detected.predictedCategory,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = detected.merchantName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(detected.transactionDate))} • ${detected.matchedCardName ?: "Saved Card"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isPayment) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Emerald500.copy(alpha = 0.12f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "Credit Card Bill Payment",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald500,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (isCredit) "+" else "-") + CurrencyFormatter.format(detected.amountMinor, currencyCode = detected.currencyCode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Emerald500.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Saved to Ledger",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald500,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DismissedRecommendationCard(
    detected: DetectedTransaction,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MerchantBrandAssets.MerchantLogoAvatar(
                        merchantName = detected.merchantName,
                        category = detected.predictedCategory,
                        size = 36.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = detected.merchantName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(detected.transactionDate)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = CurrencyFormatter.format(detected.amountMinor, currencyCode = detected.currencyCode),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Dismissed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete Permanently",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }

                    OutlinedButton(
                        onClick = onRestore,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore to Pending", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyInboxView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionButton: @Composable (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Surface(
                shape = CircleShape,
                color = ElectricBlue.copy(alpha = 0.12f),
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            if (actionButton != null) {
                Spacer(modifier = Modifier.height(4.dp))
                actionButton()
            }
        }
    }
}

/**
 * Groups timestamps into human-readable buckets (Today, Yesterday, Earlier This Week, Month Year).
 */
private fun getRelativeDateGroup(timestamp: Long): String {
    val now = Calendar.getInstance()
    val txCal = Calendar.getInstance().apply { timeInMillis = timestamp }

    val isSameYear = now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR)
    val nowDay = now.get(Calendar.DAY_OF_YEAR)
    val txDay = txCal.get(Calendar.DAY_OF_YEAR)

    return when {
        isSameYear && nowDay == txDay -> "Today"
        isSameYear && nowDay - txDay == 1 -> "Yesterday"
        isSameYear && nowDay - txDay in 2..6 -> "Earlier This Week"
        else -> SimpleDateFormat("MMMM yyyy", Locale.US).format(Date(timestamp))
    }
}

/**
 * Returns human-friendly relative time (e.g. "Just now", "25m ago", "3h ago", "Today, 4:15 PM").
 */
private fun formatFriendlyTimestamp(timestamp: Long): String {
    val diffMillis = System.currentTimeMillis() - timestamp
    val diffMins = diffMillis / 60000L
    val diffHours = diffMins / 60L
    return when {
        diffMins < 1 -> "Just now"
        diffMins < 60 -> "${diffMins}m ago"
        diffHours < 24 -> "${diffHours}h ago"
        else -> SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(timestamp))
    }
}

@Composable
private fun SimulateBankAlertDialog(
    onDismissRequest: () -> Unit,
    onSimulate: (String) -> Unit
) {
    val presets = listOf(
        "HDFC Spend" to "Update: INR 1,250.00 debited from HDFC Bank Card ending 4321 on 19-Oct-26 at SWIGGY. Avl Lmt: INR 1,50,000.00.",
        "SBI Spend" to "Rs.2,499.00 spent on your SBI Card ending 5678 at AMAZON on 19-Oct-26. Avl Lmt: Rs.85,000.00.",
        "CRED Bill Pay" to "Your payment of INR 12,500.00 towards HDFC Bank Card ending 4321 is successful via CRED.",
        "Bank Bill Pay" to "Thank you for payment of Rs 15,000.00 received towards your HDFC Bank Card ending 4321 on 19-Oct-26.",
        "PhonePe Bill Pay" to "Bill payment of Rs 4,500.00 for your SBI Card ending 5678 was successful on PhonePe.",
        "ICICI Spend" to "ICICI Bank Card ending 9012 has been used for a transaction of INR 3,400.00 at RELIANCE DIGITAL on 19-Oct-26. Info: POS."
    )
    var selectedPresetIndex by remember { mutableIntStateOf(0) }
    var customText by remember { mutableStateOf(presets[0].second) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = ElectricBlue.copy(alpha = 0.15f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Test Transaction Detection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Simulate live SMS & push alerts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select a bank spend or bill payment preset to test inbox parsing & alerts:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEachIndexed { index, (label, text) ->
                        FilterChip(
                            selected = selectedPresetIndex == index,
                            onClick = {
                                selectedPresetIndex = index
                                customText = text
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    label = { Text("Bank Alert Message") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSimulate(customText)
                    onDismissRequest()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Test & Simulate Alert")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun QuickAddCardModal(
    detected: DetectedTransaction,
    onDismiss: () -> Unit,
    onCardCreated: (CreditCard) -> Unit,
    onNavigateToFullForm: () -> Unit
) {
    val initialBank = detected.bankName?.takeIf { it.isNotBlank() } ?: "HDFC Bank"
    var bankName by remember { mutableStateOf(initialBank) }
    var nickname by remember { mutableStateOf("${initialBank.split(" ").firstOrNull() ?: "Credit"} Card") }
    var lastFour by remember { mutableStateOf(detected.cardSuffix ?: "") }
    var selectedNetwork by remember {
        mutableStateOf(
            when {
                detected.rawText.contains("rupay", ignoreCase = true) -> CardNetwork.RUPAY
                detected.rawText.contains("master", ignoreCase = true) -> CardNetwork.MASTERCARD
                detected.rawText.contains("amex", ignoreCase = true) -> CardNetwork.AMEX
                else -> CardNetwork.VISA
            }
        )
    }
    var creditLimitStr by remember { mutableStateOf("50000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                    OfficialBankLogo(
                        bankName = detected.bankName ?: "",
                        modifier = Modifier.size(38.dp)
                    )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Quick Add Card",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "For alert ••${detected.cardSuffix ?: "????"} (${CurrencyFormatter.format(detected.amountMinor, detected.currencyCode)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bank Name & Last 4 Digits side-by-side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = bankName,
                        onValueChange = {
                            bankName = it
                            if (nickname.isBlank() || nickname.endsWith("Card")) {
                                nickname = "${it.split(" ").firstOrNull() ?: "Credit"} Card"
                            }
                        },
                        label = { Text("Bank Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.8f)
                    )

                    OutlinedTextField(
                        value = lastFour,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) lastFour = it },
                        label = { Text("Last 4") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                // Card Nickname
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Card Nickname") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Network Selector - Clean 2x2 Grid (Prevents text wrapping/clipping)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Card Network",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NetworkSelectBox(
                            label = "Visa",
                            isSelected = selectedNetwork == CardNetwork.VISA,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedNetwork = CardNetwork.VISA }
                        )
                        NetworkSelectBox(
                            label = "Mastercard",
                            isSelected = selectedNetwork == CardNetwork.MASTERCARD,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedNetwork = CardNetwork.MASTERCARD }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NetworkSelectBox(
                            label = "RuPay",
                            isSelected = selectedNetwork == CardNetwork.RUPAY,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedNetwork = CardNetwork.RUPAY }
                        )
                        NetworkSelectBox(
                            label = "American Express",
                            isSelected = selectedNetwork == CardNetwork.AMEX,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedNetwork = CardNetwork.AMEX }
                        )
                    }
                }

                // Credit Limit
                OutlinedTextField(
                    value = creditLimitStr,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) creditLimitStr = it },
                    label = { Text("Credit Limit (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick Limit Preset Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("₹50K" to "50000", "₹1L" to "100000", "₹2L" to "200000", "₹5L" to "500000").forEach { (display, raw) ->
                        val isSelected = creditLimitStr == raw
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) ElectricBlue.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (isSelected) ElectricBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clickable { creditLimitStr = raw }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = display,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onNavigateToFullForm,
                    modifier = Modifier.align(Alignment.End),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Open Full Add Card Form →", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limitVal = (creditLimitStr.toLongOrNull() ?: 50000L) * 100L
                    val newCard = CreditCard(
                        nickname = nickname.ifBlank { "Credit Card" },
                        bankName = bankName.ifBlank { "Bank" },
                        network = selectedNetwork,
                        lastFourDigits = lastFour.ifBlank { null },
                        creditLimitMinor = limitVal,
                        statementDayOfMonth = 15,
                        dueDayOfMonth = 5
                    )
                    onCardCreated(newCard)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                shape = RoundedCornerShape(10.dp),
                enabled = bankName.isNotBlank() && nickname.isNotBlank()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add & Link Card", maxLines = 1, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun NetworkSelectBox(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .height(38.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

