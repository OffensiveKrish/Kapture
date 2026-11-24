package com.creditcardmanager.app.ui.screens.emi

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Blue500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiListScreen(
    viewModel: AppViewModel,
    cardIdFilter: String? = null,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val emis by viewModel.emis.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: All, 1: Active, 2: Completed, 3: Foreclosed
    var selectedCardId by remember { mutableStateOf(cardIdFilter) }

    val activeCardIds = remember(cards) { cards.map { it.id }.toSet() }

    val filteredEmis = remember(emis, selectedTab, selectedCardId, activeCardIds) {
        emis.filter { emi ->
            val isCardActive = activeCardIds.contains(emi.cardId)
            val matchesCard = if (selectedCardId == null) isCardActive else (emi.cardId == selectedCardId && isCardActive)
            val matchesStatus = when (selectedTab) {
                1 -> emi.status == EmiStatus.ACTIVE
                2 -> emi.status == EmiStatus.COMPLETED
                3 -> emi.status == EmiStatus.FORECLOSED
                else -> true
            }
            matchesCard && matchesStatus
        }
    }

    val activeEmis = remember(emis, activeCardIds) { emis.filter { it.status == EmiStatus.ACTIVE && activeCardIds.contains(it.cardId) } }
    val totalRemainingPrincipal = remember(activeEmis) { activeEmis.sumOf { it.remainingPrincipalMinor } }
    val totalMonthlyCommitment = remember(activeEmis) { activeEmis.sumOf { it.monthlyInstallmentMinor } }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Credit Card EMIs",
                onBackClick = onNavigateUp
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.AddEditEmi.createRoute(cardId = selectedCardId)) },
                containerColor = Indigo500,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add EMI")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Portfolio Commitment Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active EMI Obligations",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Monthly Commitment",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CurrencyFormatter.format(totalMonthlyCommitment, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Indigo500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Remaining Principal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CurrencyFormatter.format(totalRemainingPrincipal, currency.symbol, currency.code),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Amber500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${activeEmis.size} active installment loans blocking credit limit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            // Status Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Indigo500
                    )
                }
            ) {
                val tabs = listOf("All", "Active (${activeEmis.size})", "Completed", "Foreclosed")
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Card filter row
            if (cards.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCardId == null,
                            onClick = { selectedCardId = null },
                            label = { Text("All Cards") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Indigo500.copy(alpha = 0.15f),
                                selectedLabelColor = Indigo500
                            )
                        )
                    }
                    items(cards) { c ->
                        FilterChip(
                            selected = selectedCardId == c.id,
                            onClick = { selectedCardId = if (selectedCardId == c.id) null else c.id },
                            label = {
                                val last4 = if (!c.lastFourDigits.isNullOrBlank()) " •••• ${c.lastFourDigits}" else ""
                                Text("${c.nickname.ifBlank { c.bankName }}$last4")
                            },
                            leadingIcon = {
                                OfficialBankLogo(
                                    bankName = c.bankName,
                                    cardName = c.nickname,
                                    modifier = Modifier.size(16.dp),
                                    useContainer = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Indigo500.copy(alpha = 0.15f),
                                selectedLabelColor = Indigo500
                            )
                        )
                    }
                }
            }

            // List of EMIs
            if (filteredEmis.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedTab == 1) "No active credit card EMIs" else "No EMIs found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add merchant EMIs or convert purchases to track monthly installments and remaining balances.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredEmis, key = { it.id }) { emi ->
                        val card = cards.firstOrNull { it.id == emi.cardId }
                        EmiCardItem(
                            emi = emi,
                            card = card,
                            currencySymbol = currency.symbol,
                            currencyCode = currency.code,
                            dateFormat = dateFormat,
                            onClick = { onNavigate(Screen.EmiDetails.createRoute(emi.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmiCardItem(
    emi: CreditCardEmi,
    card: CreditCard? = null,
    cardNickname: String = card?.nickname ?: card?.bankName ?: "Card",
    bankName: String = card?.bankName ?: "",
    currencySymbol: String,
    currencyCode: String,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Merchant & Status Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = emi.merchantOrTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    com.creditcardmanager.app.ui.components.CreditCardIdentityBadge(
                        card = card,
                        compact = true,
                        showNetwork = false,
                        customNickname = cardNickname
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (emi.status) {
                        EmiStatus.ACTIVE -> Indigo500.copy(alpha = 0.15f)
                        EmiStatus.COMPLETED -> Emerald500.copy(alpha = 0.15f)
                        EmiStatus.FORECLOSED -> Rose500.copy(alpha = 0.15f)
                        EmiStatus.CANCELLED -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = emi.status.displayName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = when (emi.status) {
                            EmiStatus.ACTIVE -> Indigo500
                            EmiStatus.COMPLETED -> Emerald500
                            EmiStatus.FORECLOSED -> Rose500
                            EmiStatus.CANCELLED -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar & Installment Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${emi.installmentsPaid} of ${emi.tenureMonths} installments paid",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${(emi.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { emi.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = when (emi.status) {
                    EmiStatus.ACTIVE -> Indigo500
                    EmiStatus.COMPLETED -> Emerald500
                    EmiStatus.FORECLOSED -> Amber500
                    EmiStatus.CANCELLED -> MaterialTheme.colorScheme.outline
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Financial Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Monthly Installment",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = "${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currencySymbol, currencyCode)}/mo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Indigo500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f, fill = false), horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (emi.status == EmiStatus.ACTIVE) "Remaining Principal" else "Total Principal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = CurrencyFormatter.format(
                            if (emi.status == EmiStatus.ACTIVE) emi.remainingPrincipalMinor else emi.totalPrincipalMinor,
                            currencySymbol,
                            currencyCode
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Additional Plan Details (Original Principal, APR, Remaining Total)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Original Principal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${CurrencyFormatter.format(emi.totalPrincipalMinor, currencySymbol, currencyCode)} @ ${emi.annualInterestRate}% p.a.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (emi.status == EmiStatus.ACTIVE) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Remaining (${emi.remainingInstallments} EMIs)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.format(emi.totalRemainingInstallmentsMinor, currencySymbol, currencyCode),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (emi.status == EmiStatus.ACTIVE) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Amber500
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Next: ${dateFormat.format(Date(emi.nextDueDate))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber500
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (emi.isLenderScheduleConfirmed) Emerald500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (emi.isLenderScheduleConfirmed) "✓ Lender Schedule Confirmed" else "Estimated Schedule",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (emi.isLenderScheduleConfirmed) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
