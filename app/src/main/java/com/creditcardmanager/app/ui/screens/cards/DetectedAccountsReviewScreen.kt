package com.creditcardmanager.app.ui.screens.cards

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.AccountScanStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CardNetworkLogo
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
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
fun DetectedAccountsReviewScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val scanStatus by viewModel.accountScanStatus.collectAsState()
    val lastScanTimestamp by viewModel.lastAccountScanTimestamp.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    val pendingNewCards = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType == DetectedAccountType.CREDIT_CARD && it.status == DetectedAccountStatus.NEW_DETECTED
        }
    }

    val matchesAndConflicts = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.status == DetectedAccountStatus.EXISTING_MATCH || it.status == DetectedAccountStatus.CONFLICT
        }
    }

    val pendingBankAccounts = remember(detectedAccounts) {
        detectedAccounts.filter {
            it.accountType == DetectedAccountType.BANK_ACCOUNT && it.status == DetectedAccountStatus.NEW_DETECTED
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Detected Accounts Review",
                onBackClick = onNavigateUp,
                actions = {
                    IconButton(onClick = { viewModel.startAccountDetectionScan(context) }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Rescan")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 && pendingNewCards.size > 1) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.confirmAllNewCards()
                        Toast.makeText(context, "Added all ${pendingNewCards.size} cards to your portfolio", Toast.LENGTH_SHORT).show()
                    },
                    icon = { Icon(Icons.Default.DoneAll, contentDescription = null) },
                    text = { Text("Add All (${pendingNewCards.size}) Cards") },
                    containerColor = ElectricBlue,
                    contentColor = Color.White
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
            // Summary Header Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Scan Results Overview",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val lastScanFormatted = if (lastScanTimestamp > 0) {
                                SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(lastScanTimestamp))
                            } else "Just now"
                            Text(
                                text = "Scanned: $lastScanFormatted • Verified offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (pendingNewCards.isNotEmpty()) Emerald500.copy(alpha = 0.12f) else ElectricBlue.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, if (pendingNewCards.isNotEmpty()) Emerald500.copy(alpha = 0.3f) else ElectricBlue.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${pendingNewCards.size} New • ${matchesAndConflicts.size} Matches",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (pendingNewCards.isNotEmpty()) Emerald500 else ElectricBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (scanStatus is AccountScanStatus.Scanning) {
                        val scanning = scanStatus as AccountScanStatus.Scanning
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ElectricBlue
                            )
                            Text(
                                text = "Scanning ${scanning.source} (${scanning.progress}/${scanning.total})...",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Tab Navigation
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ElectricBlue
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "New Cards (${pendingNewCards.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Matches & Conflicts (${matchesAndConflicts.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                if (pendingBankAccounts.isNotEmpty()) {
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = "Accounts (${pendingBankAccounts.size})",
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    // TAB 0: NEW CARDS TO ADD
                    if (pendingNewCards.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.AddCard,
                            title = "No New Credit Cards Pending",
                            description = "All detected cards have already been reviewed and linked to your portfolio.",
                            actionButtonText = "Scan Messages Again",
                            onActionClick = { viewModel.startAccountDetectionScan(context) }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(pendingNewCards, key = { it.id }) { item ->
                                NewDetectedCardItem(
                                    detected = item,
                                    onConfirm = { customName, customLimit ->
                                        viewModel.confirmAddDetectedCard(item, customName, customLimit)
                                        Toast.makeText(context, "Added ${customName ?: item.suggestedNickname} to My Cards", Toast.LENGTH_SHORT).show()
                                    },
                                    onDismiss = {
                                        viewModel.dismissDetectedAccount(item.id)
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // TAB 1: EXISTING MATCHES & CONFLICTS
                    if (matchesAndConflicts.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.Check,
                            title = "No Conflicts or Matched Records",
                            description = "None of your current cards have conflicting credit limits or billing cycles."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(matchesAndConflicts, key = { it.id }) { item ->
                                MatchedOrConflictCardItem(
                                    detected = item,
                                    onResolveConflict = { updateLimit, updateDates ->
                                        viewModel.resolveCardConflict(item, updateLimit, updateDates)
                                        Toast.makeText(context, "Card details successfully updated", Toast.LENGTH_SHORT).show()
                                    },
                                    onDismiss = {
                                        viewModel.dismissDetectedAccount(item.id)
                                    }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    // TAB 2: BANK ACCOUNTS
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(pendingBankAccounts, key = { it.id }) { item ->
                            BankAccountDetectedItem(detected = item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewDetectedCardItem(
    detected: DetectedAccount,
    onConfirm: (customNickname: String?, customLimitMinor: Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editedNickname by remember { mutableStateOf(detected.suggestedNickname) }
    var editedLimitText by remember {
        mutableStateOf(
            if ((detected.creditLimitMinor ?: 0L) > 0L) (detected.creditLimitMinor!! / 100).toString() else "100000"
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Bank Logo + Title + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialBankLogo(
                    bankName = detected.bankName,
                    cardName = detected.suggestedNickname,
                    modifier = Modifier.size(38.dp),
                    useContainer = false
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detected.suggestedNickname,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = detected.bankName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Emerald500.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "NEW DISCOVERY",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Emerald500,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card details preview pill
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "•••• ${detected.accountOrCardSuffix}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        if (detected.detectedNetwork != CardNetwork.OTHER) {
                            CardNetworkLogo(network = detected.detectedNetwork, modifier = Modifier.height(14.dp))
                        }
                    }
                    val formattedLimit = CurrencyFormatter.format(detected.creditLimitMinor ?: 10000000L, "INR")
                    Text(
                        text = "Limit: $formattedLimit",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElectricBlue
                    )
                }
            }

            // Editable Fields when expanded
            AnimatedVisibility(visible = isEditing) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    OutlinedTextField(
                        value = editedNickname,
                        onValueChange = { editedNickname = it },
                        label = { Text("Card Nickname") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editedLimitText,
                        onValueChange = { editedLimitText = it },
                        label = { Text("Credit Limit (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Billing dates indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Stmt Day: ${detected.statementDayOfMonth ?: 15}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Due Day: ${detected.dueDayOfMonth ?: 5}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Source: ${detected.messageCount} alerts",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Snippet preview
            if (detected.sampleSnippet.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sample: \"${detected.sampleSnippet}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dismiss", fontSize = 13.sp)
                }

                TextButton(
                    onClick = { isEditing = !isEditing }
                ) {
                    Text(if (isEditing) "Collapse" else "Edit", fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        val parsedLimit = CurrencyFormatter.parseToMinor(editedLimitText)
                        onConfirm(editedNickname, if (parsedLimit > 0) parsedLimit else null)
                    },
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Card", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MatchedOrConflictCardItem(
    detected: DetectedAccount,
    onResolveConflict: (applyNewLimit: Boolean, applyNewBillingDates: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isConflict = detected.status == DetectedAccountStatus.CONFLICT

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isConflict) Amber500.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialBankLogo(
                    bankName = detected.bankName,
                    cardName = detected.suggestedNickname,
                    modifier = Modifier.size(36.dp),
                    useContainer = false
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detected.suggestedNickname,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "•••• ${detected.accountOrCardSuffix} • ${detected.bankName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isConflict) Amber500.copy(alpha = 0.15f) else ElectricBlue.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isConflict) "UPDATE DETECTED" else "ALREADY LINKED",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (isConflict) Amber500 else ElectricBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (detected.conflictDescription != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isConflict) Amber500.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isConflict) Icons.Default.Warning else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isConflict) Amber500 else ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = detected.conflictDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isConflict) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Keep Current", fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onResolveConflict(true, true) },
                        modifier = Modifier.weight(1.5f),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Update Card Details", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BankAccountDetectedItem(detected: DetectedAccount) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.AccountBalance, contentDescription = null, tint = ElectricBlue)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = detected.suggestedNickname, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "•••• ${detected.accountOrCardSuffix} • ${detected.bankName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = ElectricBlue.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "BANK ACCOUNT",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = ElectricBlue,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
