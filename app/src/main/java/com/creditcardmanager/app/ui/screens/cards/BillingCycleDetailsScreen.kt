package com.creditcardmanager.app.ui.screens.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.MetricTile
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BillingCycleDetailsScreen(
    cardId: String,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val cardInfos by viewModel.cardBalanceInfos.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val cardInfo = cardInfos.firstOrNull { it.card.id == cardId }

    if (cardInfo == null) {
        onNavigateUp()
        return
    }

    val card = cardInfo.card
    val cycle = cardInfo.billingCycleInfo
    val dateFormat = SimpleDateFormat("EEE, dd MMMM yyyy", Locale.US)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Billing Cycle & Grace Period",
                onBackClick = onNavigateUp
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
            // Header card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfficialBankLogo(
                        bankName = card.bankName,
                        cardName = card.nickname,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = card.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val ruleDescription = if (card.dueDateRuleType == DueDateRuleType.DAYS_AFTER_STATEMENT) {
                            "${card.dueDateDaysAfterStatement} days grace after statement"
                        } else {
                            "Fixed ${com.creditcardmanager.app.ui.components.formatDayOrdinal(card.dueDayOfMonth)} of month"
                        }
                        Text(
                            text = "Statement generates on ${com.creditcardmanager.app.ui.components.formatDayOrdinal(card.statementDayOfMonth)} of every month • Due $ruleDescription",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Key Timeline Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "Remaining Grace Period",
                    value = "${cycle.estimatedInterestFreeDaysRemaining} Days",
                    subtitle = "For Purchases Today",
                    accentColor = Emerald500,
                    modifier = Modifier.weight(1f)
                )

                MetricTile(
                    title = "Payment Status",
                    value = if (cycle.isOverdue) "OVERDUE" else if (cycle.isNextDueToday) "DUE TODAY" else if (cycle.remainingStatementPayableMinor == 0L && cycle.overdueBalanceMinor == 0L) "SETTLED" else "DUE",
                    subtitle = if (cycle.isOverdue) CurrencyFormatter.format(cycle.overdueBalanceMinor, currency.symbol, card.currencyCode) else CurrencyFormatter.format(cycle.remainingStatementPayableMinor, currency.symbol, card.currencyCode),
                    accentColor = if (cycle.isOverdue) Rose500 else if (cycle.remainingStatementPayableMinor == 0L && cycle.overdueBalanceMinor == 0L) Emerald500 else Amber500,
                    isWarning = cycle.isOverdue,
                    modifier = Modifier.weight(1f)
                )
            }

            // Full Date Breakdown Table
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Complete Cycle Dates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    CycleDateRow("Current Cycle Start Date", dateFormat.format(Date(cycle.currentCycleStartDate)))
                    if (cycle.isOverdue) {
                        val stmtDate = cycle.overdueStatementDate ?: cycle.currentCycleEndDate
                        val histDueDate = cycle.overdueDueDate ?: cycle.paymentDueDate
                        CycleDateRow("Last Month's Statement Date", dateFormat.format(Date(stmtDate)))
                        CycleDateRow("Historical Due Date (Past due by ${cycle.overdueDays} days)", dateFormat.format(Date(histDueDate)))
                    } else if (cycle.remainingStatementPayableMinor > 0L) {
                        CycleDateRow("Current Statement Date", dateFormat.format(Date(cycle.currentCycleEndDate)))
                        val dueLabel = if (cycle.isNextDueToday) "Billed Due Date (Due Today)" else "Billed Payment Due Date (${cycle.nextDueDaysLeft} days left)"
                        CycleDateRow(dueLabel, dateFormat.format(Date(cycle.paymentDueDate)))
                    }
                    val stmtDaysText = when (cycle.nextBillingDaysLeft) {
                        0 -> "Closing Today"
                        1 -> "1 day left"
                        else -> "${cycle.nextBillingDaysLeft} days left"
                    }
                    CycleDateRow("Upcoming Statement Date ($stmtDaysText)", dateFormat.format(Date(cycle.nextStatementDate)))
                    val dueDaysText = when {
                        cycle.isNextDueToday -> "Due Today"
                        cycle.nextDueDaysLeft == 1 -> "1 day left"
                        else -> "${cycle.nextDueDaysLeft} days left"
                    }
                    CycleDateRow("Current/Upcoming Due Date ($dueDaysText)", dateFormat.format(Date(cycle.nextPaymentDueDate)))
                }
            }

            // Unbilled & Billed Ledger Breakdown
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Accounting Balances", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    CycleDateRow("Current Statement Balance", CurrencyFormatter.format(cycle.billedStatementBalanceMinor, currency.symbol, card.currencyCode))
                    CycleDateRow("Remaining Unpaid on Statement", CurrencyFormatter.format(cycle.remainingStatementPayableMinor, currency.symbol, card.currencyCode))
                    CycleDateRow("Unbilled Transactions (Current Cycle)", CurrencyFormatter.format(cycle.unbilledTransactionsTotalMinor, currency.symbol, card.currencyCode))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    CycleDateRow(
                        "Total Estimated Balance",
                        CurrencyFormatter.format(cardInfo.estimatedCurrentBalanceMinor, currency.symbol, card.currencyCode),
                        isBold = true
                    )
                }
            }

            // Transparent Calculation Explanation
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "How Grace Period is Estimated",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Interest-free days represent the number of days until the due date of the next statement. If a purchase is made today, you will not incur interest until the payment deadline for that billing cycle. If an overdue balance exists, banks revoke the interest-free grace period.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CycleDateRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isBold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1.3f).padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            modifier = Modifier.weight(0.9f, fill = false),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}
