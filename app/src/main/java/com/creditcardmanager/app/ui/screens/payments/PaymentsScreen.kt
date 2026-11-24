package com.creditcardmanager.app.ui.screens.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.UnifiedTransactionCard
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    filterCardId: String?,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: (() -> Unit)? = null
) {
    val payments by viewModel.payments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    var activeCardFilter by remember(filterCardId) { mutableStateOf(filterCardId) }
    var statusFilter by remember { mutableStateOf<PaymentStatus?>(null) }

    val filtered = payments.filter { p ->
        val matchCard = activeCardFilter == null || p.cardId == activeCardFilter
        val matchStatus = statusFilter == null || p.paymentStatus == statusFilter
        matchCard && matchStatus
    }

    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)

    Scaffold(
        topBar = {
            AppTopBar(title = "Payment Tracking", onBackClick = onNavigateUp)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.AddPayment.createRoute(activeCardFilter ?: filterCardId)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Payment")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Card Filters (if multiple cards exist)
            if (cards.size > 1 && filterCardId == null) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = activeCardFilter == null,
                            onClick = { activeCardFilter = null },
                            label = { Text("All Cards") }
                        )
                    }
                    items(cards) { c ->
                        val isSelected = activeCardFilter == c.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeCardFilter = if (isSelected) null else c.id },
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
                            }
                        )
                    }
                }
            }

            // Status Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = statusFilter == PaymentStatus.COMPLETED,
                    onClick = { statusFilter = if (statusFilter == PaymentStatus.COMPLETED) null else PaymentStatus.COMPLETED },
                    label = { Text("Completed") }
                )
                FilterChip(
                    selected = statusFilter == PaymentStatus.PENDING,
                    onClick = { statusFilter = if (statusFilter == PaymentStatus.PENDING) null else PaymentStatus.PENDING },
                    label = { Text("Pending") }
                )
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.Payment,
                    title = "No Payments Recorded",
                    description = "Record credit card bill payments made via UPI, NetBanking, or Debit Card to track liability reduction.",
                    actionButtonText = "Record Payment",
                    onActionClick = { onNavigate(Screen.AddPayment.createRoute(filterCardId)) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { p ->
                        val card = cards.firstOrNull { it.id == p.cardId }
                        val linkedStmt = statements.firstOrNull { it.id == p.statementId }

                        UnifiedTransactionCard(
                            payment = p,
                            card = card,
                            statement = linkedStmt,
                            currencySymbol = currency.symbol,
                            onClick = { onNavigate(Screen.PaymentDetails.createRoute(p.id)) }
                        )
                    }
                }
            }
        }
    }
}
