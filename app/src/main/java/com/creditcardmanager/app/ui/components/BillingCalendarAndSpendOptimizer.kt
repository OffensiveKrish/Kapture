package com.creditcardmanager.app.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.creditcardmanager.app.domain.calculation.CardSpendFilter
import com.creditcardmanager.app.domain.calculation.CardSpendRecommendation
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.CycleFilter
import com.creditcardmanager.app.domain.calculation.PaymentStatusFilter
import com.creditcardmanager.app.domain.calculation.SpendSortOption
import com.creditcardmanager.app.domain.calculation.StatementDateFilter
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthDayFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())
private val fullDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())

/**
 * Interactive Date Selector & Smart Card Recommendation Showcase.
 * Dynamically updates as the user selects Today (21 Oct 2026), Tomorrow (22 Oct 2026),
 * or subsequent dates across the next 7 days.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateAwareSpendRecommendationBanner(
    selectedDate: LocalDate,
    recommendations: List<CardSpendRecommendation>,
    onSelectDate: (LocalDate) -> Unit,
    onNavigateToCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val topCard = recommendations.firstOrNull { it.isTopRecommended } ?: recommendations.firstOrNull()

    // Reference dates starting from 21 October 2026
    val refDate = LocalDate.of(2026, 10, 21)
    val quickDates = remember {
        (0..7).map { refDate.plusDays(it.toLong()) }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title & Reference Date Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Smart Card Usage Recommendation",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElectricBlue.copy(alpha = 0.15f),
                    border = BorderStroke(0.5.dp, ElectricBlue.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Ref: 21 Oct 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date Selector Chips (Horizontal Scroll)
            Text(
                text = "Select Spending Date:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickDates.forEach { date ->
                    val isSelected = date.isEqual(selectedDate)
                    val label = when {
                        date.isEqual(refDate) -> "Today (21 Oct)"
                        date.isEqual(refDate.plusDays(1)) -> "Tomorrow (22 Oct)"
                        else -> date.format(monthDayFormatter)
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectDate(date) },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Top Recommended Card Showcase
            if (topCard != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (topCard.isOverdue) Rose500.copy(alpha = 0.1f) else Emerald500.copy(alpha = 0.08f),
                    border = BorderStroke(
                        1.dp,
                        if (topCard.isOverdue) Rose500.copy(alpha = 0.5f) else Emerald500.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCard(topCard.card.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Badge & Card Suffix
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OfficialBankLogo(
                                    bankName = topCard.card.bankName,
                                    cardName = topCard.card.nickname,
                                    modifier = Modifier.size(24.dp),
                                    useContainer = false
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (topCard.isOverdue) Rose500 else Emerald500
                                ) {
                                    Text(
                                        text = if (topCard.isOverdue) "OVERDUE" else "#1 BEST TO USE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${topCard.card.bankName} •••• ${topCard.card.lastFourDigits}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${topCard.totalInterestFreeDays} Days Grace",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (topCard.isOverdue) Rose500 else Emerald500
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Key Financial Figures Breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Available Credit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.format(topCard.availableCreditMinor, "₹", "INR"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald500
                                )
                            }
                            Column {
                                Text(
                                    text = "Unbilled Spending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.format(topCard.unbilledSpendingMinor, "₹", "INR"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Next Statement",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${topCard.targetStatementDate.format(monthDayFormatter)} (${topCard.daysUntilStatement}d)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ElectricBlue
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Clear Reason Explanation
                        Text(
                            text = topCard.recommendationReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )

                        // Warnings if present
                        if (topCard.warnings.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            topCard.warnings.forEach { warning ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Rose500,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = warning,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Rose500,
                                        fontWeight = FontWeight.SemiBold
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

/**
 * Comprehensive Chronological Billing Calendar & Timeline for all 10 cards.
 */
@Composable
fun ChronologicalBillingCalendar(
    recommendations: List<CardSpendRecommendation>,
    onNavigateToCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Billing Calendar & Status (${recommendations.size} Cards)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chronological list of cards
        recommendations.forEach { rec ->
            BillingCalendarCardItem(
                rec = rec,
                onClick = { onNavigateToCard(rec.card.id) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BillingCalendarCardItem(
    rec: CardSpendRecommendation,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(
            0.8.dp,
            if (rec.isOverdue) Rose500.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Row 1: Rank, Bank Name, Last 4 digits, Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (rec.ranking == 1 && !rec.isOverdue) Emerald500
                                else if (rec.isOverdue) Rose500
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rec.ranking.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (rec.ranking == 1 || rec.isOverdue) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    OfficialBankLogo(
                        bankName = rec.card.bankName,
                        cardName = rec.card.nickname,
                        modifier = Modifier.size(20.dp),
                        useContainer = false
                    )

                    Text(
                        text = "${rec.card.bankName} •••• ${rec.card.lastFourDigits}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        rec.isOverdue -> Rose500.copy(alpha = 0.15f)
                        rec.isNextCycle -> Emerald500.copy(alpha = 0.15f)
                        else -> ElectricBlue.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = when {
                            rec.isOverdue -> "Overdue (₹${rec.overdueAmountMinor / 100})"
                            rec.isNextCycle -> "Next Cycle (${rec.totalInterestFreeDays}d)"
                            else -> "Current Cycle (${rec.daysUntilStatement}d left)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            rec.isOverdue -> Rose500
                            rec.isNextCycle -> Emerald500
                            else -> ElectricBlue
                        },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Timeline Dates (Cycle start, Statement date, Due date)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Statement Date",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = rec.targetStatementDate.format(monthDayFormatter),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(
                        text = "Payment Due Date",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = rec.paymentDueDate.format(monthDayFormatter),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (rec.isOverdue) Rose500 else MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Available Credit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(rec.availableCreditMinor, "₹", "INR"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Emerald500
                    )
                }
            }

            // Warnings row if any
            if (rec.warnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                rec.warnings.forEach { w ->
                    Text(
                        text = "⚠ $w",
                        style = MaterialTheme.typography.labelSmall,
                        color = Rose500,
                        fontSize = 10.5.sp
                    )
                }
            }
        }
    }
}

/**
 * Filter & Sort Bar for recommendations and billing calendar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardSpendFilterBar(
    filter: CardSpendFilter,
    onFilterChange: (CardSpendFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sort Option Dropdown Chip
        Box {
            FilterChip(
                selected = true,
                onClick = { showSortMenu = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(filter.sortBy.displayName, fontSize = 11.5.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    selectedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
                modifier = Modifier.heightIn(max = 280.dp)
            ) {
                SpendSortOption.values().forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = {
                            onFilterChange(filter.copy(sortBy = option))
                            showSortMenu = false
                        }
                    )
                }
            }
        }

        // Quick Cycle Filter: Next Cycle Only
        FilterChip(
            selected = filter.cycleFilter == CycleFilter.NEXT_CYCLE_ONLY,
            onClick = {
                val next = if (filter.cycleFilter == CycleFilter.NEXT_CYCLE_ONLY) CycleFilter.ALL else CycleFilter.NEXT_CYCLE_ONLY
                onFilterChange(filter.copy(cycleFilter = next, onlyNextCycleEligible = next == CycleFilter.NEXT_CYCLE_ONLY))
            },
            label = { Text("Next Cycle Eligible", fontSize = 11.5.sp) }
        )

        // Quick Payment Status Filter: Overdue Only
        FilterChip(
            selected = filter.paymentStatusFilter == PaymentStatusFilter.OVERDUE,
            onClick = {
                val next = if (filter.paymentStatusFilter == PaymentStatusFilter.OVERDUE) PaymentStatusFilter.ALL else PaymentStatusFilter.OVERDUE
                onFilterChange(filter.copy(paymentStatusFilter = next))
            },
            label = { Text("Overdue Only", fontSize = 11.5.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Rose500.copy(alpha = 0.2f),
                selectedLabelColor = Rose500
            )
        )

        // Unpaid Statements Only
        FilterChip(
            selected = filter.paymentStatusFilter == PaymentStatusFilter.UNPAID,
            onClick = {
                val next = if (filter.paymentStatusFilter == PaymentStatusFilter.UNPAID) PaymentStatusFilter.ALL else PaymentStatusFilter.UNPAID
                onFilterChange(filter.copy(paymentStatusFilter = next))
            },
            label = { Text("Unpaid Bills", fontSize = 11.5.sp) }
        )
    }
}
