package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Statement
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Detailed recommendation result for a specific credit card on a target spending date.
 */
data class CardSpendRecommendation(
    val card: CreditCard,
    val cardBalanceInfo: CardBalanceInfo,
    val selectedDate: LocalDate,
    val targetStatementDate: LocalDate,
    val cycleStartDate: LocalDate,
    val configuredStatementDate: LocalDate = targetStatementDate,
    val preferredUseDate: LocalDate = configuredStatementDate.plusDays(1),
    val isPreferredUseDate: Boolean = false,
    val isNextCycle: Boolean,
    val isAwaitingConfirmation: Boolean = false,
    val isStatementConfirmed: Boolean = true,
    val isAlternativeBest: Boolean = false,
    val daysUntilStatement: Int,
    val paymentDueDate: LocalDate,
    val totalInterestFreeDays: Int,
    val availableCreditMinor: Long,
    val unbilledSpendingMinor: Long,
    val statementBalanceMinor: Long,
    val isOverdue: Boolean,
    val overdueAmountMinor: Long,
    val recommendationScore: Int,
    val ranking: Int = 0,
    val isTopRecommended: Boolean = false,
    val recommendationStatusTitle: String = "Best Card for Today",
    val recommendationReason: String,
    val warnings: List<String>,
    val isVerifiedBankData: Boolean = true
)

/**
 * Filter and sort options for the card recommendation and calendar dashboard.
 */
data class CardSpendFilter(
    val selectedDate: LocalDate = LocalDate.now(CardBillingSchedule.ZONE_KOLKATA),
    val statementDateFilter: StatementDateFilter = StatementDateFilter.ALL,
    val cycleFilter: CycleFilter = CycleFilter.ALL,
    val paymentStatusFilter: PaymentStatusFilter = PaymentStatusFilter.ALL,
    val statementStatusFilter: StatementStatusFilter = StatementStatusFilter.ALL,
    val bankNameFilter: String? = null,
    val onlyNextCycleEligible: Boolean = false,
    val minAvailableCreditMinor: Long? = null,
    val sortBy: SpendSortOption = SpendSortOption.RECOMMENDATION_SCORE
)

enum class StatementDateFilter(val displayName: String) {
    ALL("All Dates"),
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    NEXT_7_DAYS("Next 7 Days"),
    CUSTOM("Custom Date")
}

enum class CycleFilter(val displayName: String) {
    ALL("All Cycles"),
    NEXT_CYCLE_ONLY("Next Cycle Only"),
    CURRENT_CYCLE_ONLY("Current Cycle Only")
}

enum class PaymentStatusFilter(val displayName: String) {
    ALL("All Statuses"),
    PAID("Paid / Clear"),
    UNPAID("Unpaid"),
    OVERDUE("Overdue Only"),
    PARTIALLY_PAID("Partially Paid")
}

enum class StatementStatusFilter(val displayName: String) {
    ALL("All Statements"),
    GENERATED("Generated"),
    PENDING("Upcoming / Pending"),
    CORRECTED("Corrected / Reopened"),
    REQUIRES_VERIFICATION("Requires Verification")
}

enum class SpendSortOption(val displayName: String) {
    RECOMMENDATION_SCORE("Best Recommendation Score"),
    LONGEST_GRACE_PERIOD("Longest Grace Period"),
    NEXT_STATEMENT_DATE("Next Statement Date (Soonest)"),
    NEXT_DUE_DATE("Next Payment Due Date"),
    HIGHEST_AVAILABLE_CREDIT("Highest Available Credit"),
    OVERDUE_FIRST("Overdue First")
}

/**
 * Card billing cycle schedules, statement cutoff dates, and preferred-use date resolver.
 * Handles month-ends (e.g. Slice last day of month), February (leap & non-leap years), and year transitions.
 */
object CardBillingSchedule {
    val DEFAULT_ZONE: ZoneId = runCatching { ZoneId.systemDefault() }.getOrDefault(ZoneId.of("Asia/Kolkata"))
    val ZONE_KOLKATA: ZoneId = ZoneId.of("Asia/Kolkata")

    /**
     * Resolves the configured statement cutoff date for a given card in a given year and month.
     * Slice Super Card XX9744 statement date is always the last calendar day of each month.
     */
    fun resolveConfiguredStatementDate(
        card: CreditCard,
        year: Int,
        month: Int,
        zoneId: ZoneId = ZONE_KOLKATA
    ): LocalDate {
        val yearMonth = YearMonth.of(year, month)
        val isSlice = card.bankName.contains("slice", ignoreCase = true) ||
                card.nickname.contains("slice", ignoreCase = true) ||
                card.statementDayOfMonth >= 31

        val validDay = if (isSlice) {
            yearMonth.lengthOfMonth()
        } else {
            card.statementDayOfMonth.coerceIn(1, yearMonth.lengthOfMonth())
        }
        return LocalDate.of(year, month, validDay)
    }

    /**
     * Resolves the preferred day to use a card for the specified cycle.
     * The calendar day immediately after each card's configured statement date is the potential start
     * of its next billing cycle and is considered a preferred day to use that card.
     */
    fun resolvePreferredUseDate(
        card: CreditCard,
        year: Int,
        month: Int,
        zoneId: ZoneId = ZONE_KOLKATA
    ): LocalDate {
        val stmtDate = resolveConfiguredStatementDate(card, year, month, zoneId)
        return stmtDate.plusDays(1)
    }
}

/**
 * Authoritative, date-aware credit card recommendation engine.
 * Determines the optimal card to spend on for any selected date (Asia/Kolkata timezone).
 *
 * Core Rule: The calendar day immediately after each card's configured statement date
 * is the potential start of its next billing cycle and should be considered a preferred day
 * to use that card, provided the previous statement has been generated and cutoff verified.
 */
object SpendOptimizerEngine {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())

    fun evaluateCardForDate(
        cardInfo: CardBalanceInfo,
        purchaseDateMs: Long,
        existingStatements: List<Statement> = emptyList(),
        zoneId: ZoneId = CardBillingSchedule.ZONE_KOLKATA
    ): CardSpendRecommendation {
        val card = cardInfo.card
        val selectedDate = Instant.ofEpochMilli(purchaseDateMs).atZone(zoneId).toLocalDate()

        // 1. Resolve statement candidates for current, previous, and next month
        val thisMonthCandidate = CardBillingSchedule.resolveConfiguredStatementDate(
            card, selectedDate.year, selectedDate.monthValue, zoneId
        )
        val thisMonthPreferredDate = thisMonthCandidate.plusDays(1)

        val prevMonth = selectedDate.minusMonths(1)
        val prevMonthCandidate = CardBillingSchedule.resolveConfiguredStatementDate(
            card, prevMonth.year, prevMonth.monthValue, zoneId
        )
        val prevMonthPreferredDate = prevMonthCandidate.plusDays(1)

        val nextMonth = selectedDate.plusMonths(1)
        val nextMonthCandidate = CardBillingSchedule.resolveConfiguredStatementDate(
            card, nextMonth.year, nextMonth.monthValue, zoneId
        )

        // Helper to check if a statement cutoff has been generated / confirmed in existing statements
        fun isStatementCutoffConfirmed(candidateDate: LocalDate): Boolean {
            val directMatch = existingStatements.any { stmt ->
                if (stmt.cardId != card.id) return@any false
                val sDate = Instant.ofEpochMilli(stmt.statementDate).atZone(zoneId).toLocalDate()
                (sDate.year == candidateDate.year && sDate.monthValue == candidateDate.monthValue && kotlin.math.abs(sDate.dayOfMonth - candidateDate.dayOfMonth) <= 3) ||
                        kotlin.math.abs(java.time.temporal.ChronoUnit.DAYS.between(sDate, candidateDate)) <= 3
            }
            if (directMatch) return true

            // If statements exist in portfolio, but none match this card's cutoff, it is strictly unconfirmed!
            if (existingStatements.isNotEmpty()) {
                return false
            }

            // Fallback for standalone tests without statements list
            return cardInfo.billedStatementBalanceMinor > 0L || cardInfo.billingCycleInfo.billedStatementBalanceMinor > 0L || cardInfo.billingCycleInfo.nextDueStatementId != null
        }

        // 2. Determine cycle boundaries, next-cycle eligibility, and confirmation status
        val (targetStatementDate, isNextCycle, cycleStartDate, configuredStatementDate, preferredUseDate, isPreferredUseDate, isAwaitingConfirmation, isStatementConfirmed) = when {
            selectedDate.isAfter(thisMonthCandidate) -> {
                // Statement date has passed in current month
                val confirmed = isStatementCutoffConfirmed(thisMonthCandidate)
                if (confirmed) {
                    // Confirmed: New billing cycle is active!
                    val isPref = selectedDate.isEqual(thisMonthPreferredDate)
                    Tuple8(
                        targetStatementDate = nextMonthCandidate,
                        isNextCycle = true,
                        cycleStartDate = thisMonthPreferredDate,
                        configuredStatementDate = thisMonthCandidate,
                        preferredUseDate = thisMonthPreferredDate,
                        isPreferredUseDate = isPref,
                        isAwaitingConfirmation = false,
                        isStatementConfirmed = true
                    )
                } else {
                    // Unconfirmed: Statement cutoff delayed or missing confirmation
                    Tuple8(
                        targetStatementDate = thisMonthCandidate,
                        isNextCycle = false,
                        cycleStartDate = prevMonthPreferredDate,
                        configuredStatementDate = thisMonthCandidate,
                        preferredUseDate = thisMonthPreferredDate,
                        isPreferredUseDate = false,
                        isAwaitingConfirmation = true,
                        isStatementConfirmed = false
                    )
                }
            }
            selectedDate.isEqual(thisMonthCandidate) -> {
                // On the statement date itself
                val confirmed = isStatementCutoffConfirmed(thisMonthCandidate)
                if (confirmed) {
                    // Statement was already generated earlier today; rolls to next cycle
                    Tuple8(
                        targetStatementDate = nextMonthCandidate,
                        isNextCycle = true,
                        cycleStartDate = thisMonthPreferredDate,
                        configuredStatementDate = thisMonthCandidate,
                        preferredUseDate = thisMonthPreferredDate,
                        isPreferredUseDate = false, // Preferred day is tomorrow (statement date + 1)
                        isAwaitingConfirmation = false,
                        isStatementConfirmed = true
                    )
                } else {
                    // Not yet generated; purchase appears on today's statement
                    Tuple8(
                        targetStatementDate = thisMonthCandidate,
                        isNextCycle = false,
                        cycleStartDate = prevMonthPreferredDate,
                        configuredStatementDate = thisMonthCandidate,
                        preferredUseDate = thisMonthPreferredDate,
                        isPreferredUseDate = false,
                        isAwaitingConfirmation = false,
                        isStatementConfirmed = false
                    )
                }
            }
            else -> {
                // Before statement date in current month -> regular current cycle
                Tuple8(
                    targetStatementDate = thisMonthCandidate,
                    isNextCycle = false,
                    cycleStartDate = prevMonthPreferredDate,
                    configuredStatementDate = thisMonthCandidate,
                    preferredUseDate = thisMonthPreferredDate,
                    isPreferredUseDate = false,
                    isAwaitingConfirmation = false,
                    isStatementConfirmed = true
                )
            }
        }

        // 3. Status and warnings
        val isOverdue = cardInfo.billingCycleInfo.isOverdue || cardInfo.overdueBalanceMinor > 0L
        val overdueAmount = if (isOverdue) {
            maxOf(cardInfo.overdueBalanceMinor, cardInfo.remainingStatementPayableMinor)
        } else 0L

        // 4. Calculate payment due date and days
        val paymentDueDate = BillingCycleEngine.calculatePaymentDueDate(card, targetStatementDate, zoneId)
        val daysUntilStatement = BillingCycleEngine.calendarDaysBetween(selectedDate, targetStatementDate).coerceAtLeast(0)
        val totalInterestFreeDays = if (isOverdue) 0 else BillingCycleEngine.calendarDaysBetween(selectedDate, paymentDueDate).coerceAtLeast(0)

        val warnings = mutableListOf<String>()
        if (isOverdue) {
            val formattedOverdue = CurrencyFormatter.format(overdueAmount, "₹", "INR")
            warnings.add("OVERDUE: Card has an unpaid overdue balance of $formattedOverdue. Finance charges apply immediately.")
        }
        if (cardInfo.availableCreditMinor <= 0L) {
            warnings.add("LIMIT EXHAUSTED: Zero available credit limit.")
        } else if (cardInfo.creditUtilizationPercentage >= 80f) {
            warnings.add("HIGH UTILIZATION: Credit limit is ${"%.1f".format(cardInfo.creditUtilizationPercentage)}% utilized.")
        }
        if (isAwaitingConfirmation) {
            warnings.add("AWAITING CONFIRMATION: Statement cutoff on ${configuredStatementDate.format(shortDateFormatter)} is unconfirmed. New cycle not yet verified.")
        }

        // 5. Multi-factor scoring
        var score = 0
        when {
            isOverdue -> {
                score -= 100000 + (overdueAmount / 10000L).toInt()
            }
            cardInfo.availableCreditMinor <= 0L -> {
                score -= 50000
            }
            isAwaitingConfirmation -> {
                // Penalize unconfirmed cards so they never rank above confirmed active cycles
                score -= 10000 + (30 - daysUntilStatement) * 10
            }
            else -> {
                // Primary: Cycle timing
                if (isPreferredUseDate) {
                    score += 6000 // Top priority: day immediately following statement cutoff
                } else if (isNextCycle) {
                    score += 4000
                }
                score += daysUntilStatement * 100 // Cycle timing is primary
                score += totalInterestFreeDays * 10

                // Secondary: Available credit boost
                val creditBoost = (cardInfo.availableCreditMinor / 500000L).toInt().coerceIn(0, 150)
                score += creditBoost

                // Penalty for heavy utilization
                score -= cardInfo.creditUtilizationPercentage.toInt()
            }
        }

        // 6. Build recommendation reason (Requirement 3: no absolute promises, realistic benefits)
        val stmtDateStr = targetStatementDate.format(dateFormatter)
        val dueDateStr = paymentDueDate.format(dateFormatter)
        val lastStmtStr = configuredStatementDate.format(dateFormatter)

        val reason = when {
            isOverdue -> {
                val formatted = CurrencyFormatter.format(overdueAmount, "₹", "INR")
                "Not recommended: Unpaid overdue balance of $formatted. Finance charges apply immediately without interest-free grace."
            }
            cardInfo.availableCreditMinor <= 0L -> {
                "Not recommended: Available credit limit is fully exhausted (₹0 available)."
            }
            isAwaitingConfirmation -> {
                "Awaiting statement confirmation: Configured statement date ($lastStmtStr) has passed, but statement cutoff is unconfirmed. New cycle not yet verified."
            }
            isPreferredUseDate -> {
                "Preferred day to use: Day 1 of new cycle post-statement ($lastStmtStr). Purchases fall into cycle closing $stmtDateStr (~$daysUntilStatement days interval). Est. payment due ~$dueDateStr upon full statement payment."
            }
            isNextCycle -> {
                "New cycle active post-cutoff ($lastStmtStr). Purchases fall into cycle closing $stmtDateStr (~$daysUntilStatement days away). Est. payment due ~$dueDateStr upon full statement payment."
            }
            else -> {
                "Current cycle closing on $stmtDateStr ($daysUntilStatement days away). Est. payment due ~$dueDateStr upon full statement payment."
            }
        }

        val statusTitle = when {
            isOverdue -> "Overdue Restricted"
            cardInfo.availableCreditMinor <= 0L -> "Limit Exhausted"
            isAwaitingConfirmation -> "Awaiting statement confirmation"
            isPreferredUseDate -> "Preferred Today"
            isNextCycle -> "New Cycle Active"
            else -> "Active Billing Cycle"
        }

        return CardSpendRecommendation(
            card = card,
            cardBalanceInfo = cardInfo,
            selectedDate = selectedDate,
            targetStatementDate = targetStatementDate,
            cycleStartDate = cycleStartDate,
            configuredStatementDate = configuredStatementDate,
            preferredUseDate = preferredUseDate,
            isPreferredUseDate = isPreferredUseDate,
            isNextCycle = isNextCycle,
            isAwaitingConfirmation = isAwaitingConfirmation,
            isStatementConfirmed = isStatementConfirmed,
            isAlternativeBest = false, // Set in multi-card ranking below
            daysUntilStatement = daysUntilStatement,
            paymentDueDate = paymentDueDate,
            totalInterestFreeDays = totalInterestFreeDays,
            availableCreditMinor = cardInfo.availableCreditMinor,
            unbilledSpendingMinor = cardInfo.unbilledTransactionsMinor,
            statementBalanceMinor = cardInfo.billedStatementBalanceMinor,
            isOverdue = isOverdue,
            overdueAmountMinor = overdueAmount,
            recommendationScore = score,
            recommendationStatusTitle = statusTitle,
            recommendationReason = reason,
            warnings = warnings,
            isVerifiedBankData = true
        )
    }

    /**
     * Evaluates and ranks all active cards for a specific purchase date.
     * Ranks using cycle timing first, followed by available credit.
     * If multiple cards are equally suitable, designates them as alternatives rather than claiming
     * one is definitively the best.
     */
    fun getRecommendationsForDate(
        cardInfos: List<CardBalanceInfo>,
        purchaseDateMs: Long,
        existingStatements: List<Statement> = emptyList(),
        zoneId: ZoneId = CardBillingSchedule.ZONE_KOLKATA
    ): List<CardSpendRecommendation> {
        val activeCards = cardInfos.filter { !it.card.isArchived }
        val evaluated = activeCards.map {
            evaluateCardForDate(it, purchaseDateMs, existingStatements, zoneId)
        }

        // Rank eligible cards using cycle timing first, followed by available credit
        val sorted = evaluated.sortedWith(
            compareByDescending<CardSpendRecommendation> { it.recommendationScore }
                .thenByDescending { it.isPreferredUseDate }
                .thenByDescending { it.daysUntilStatement }
                .thenByDescending { it.totalInterestFreeDays }
                .thenByDescending { it.availableCreditMinor }
                .thenBy { it.card.nickname.lowercase() }
        )

        val bestEligible = sorted.firstOrNull { !it.isOverdue && it.availableCreditMinor > 0L && !it.isAwaitingConfirmation }

        // Check if multiple cards are equally suitable (same cycle timing and preferred status)
        val equallySuitableCandidates = if (bestEligible != null) {
            sorted.filter { candidate ->
                !candidate.isOverdue &&
                        candidate.availableCreditMinor > 0L &&
                        !candidate.isAwaitingConfirmation &&
                        candidate.isPreferredUseDate == bestEligible.isPreferredUseDate &&
                        candidate.daysUntilStatement == bestEligible.daysUntilStatement &&
                        candidate.totalInterestFreeDays == bestEligible.totalInterestFreeDays
            }
        } else emptyList()

        val isMultiTie = equallySuitableCandidates.size > 1

        return sorted.mapIndexed { index, rec ->
            val isEligible = !rec.isOverdue && rec.availableCreditMinor > 0L && !rec.isAwaitingConfirmation
            val isTiedBest = isMultiTie && isEligible && equallySuitableCandidates.any { it.card.id == rec.card.id }
            val isDefinitiveBest = !isMultiTie && bestEligible != null && rec.card.id == bestEligible.card.id

            val title = when {
                rec.isOverdue -> "Overdue Restricted"
                rec.availableCreditMinor <= 0L -> "Limit Exhausted"
                rec.isAwaitingConfirmation -> "Awaiting statement confirmation"
                isTiedBest -> "Top Alternative"
                isDefinitiveBest && rec.isPreferredUseDate -> "Best Card for Today • Preferred Today"
                isDefinitiveBest -> "Best Card for Today"
                else -> if (rec.isNextCycle) "New Cycle Active" else "Active Billing Cycle"
            }

            rec.copy(
                ranking = index + 1,
                isTopRecommended = isDefinitiveBest,
                isAlternativeBest = isTiedBest,
                recommendationStatusTitle = title
            )
        }
    }

    /**
     * Forecasts recommendations for a sequence of 7 consecutive calendar days.
     */
    fun getSevenDayForecast(
        cardInfos: List<CardBalanceInfo>,
        startDate: LocalDate = LocalDate.now(CardBillingSchedule.ZONE_KOLKATA),
        existingStatements: List<Statement> = emptyList(),
        zoneId: ZoneId = CardBillingSchedule.ZONE_KOLKATA
    ): Map<LocalDate, List<CardSpendRecommendation>> {
        val result = mutableMapOf<LocalDate, List<CardSpendRecommendation>>()
        for (i in 0..6) {
            val date = startDate.plusDays(i.toLong())
            val timestamp = BillingCycleEngine.toStartOfDayMillis(date, zoneId)
            // A statement generated on a cutoff date becomes available to start the new cycle
            // only once that cutoff has occurred (on or after preferred date = stmtDate + 1)
            val stmtsForDate = existingStatements.filter { stmt ->
                val sDate = Instant.ofEpochMilli(stmt.statementDate).atZone(zoneId).toLocalDate()
                sDate.isBefore(date)
            }
            result[date] = getRecommendationsForDate(
                cardInfos,
                timestamp,
                if (stmtsForDate.isNotEmpty() || existingStatements.isEmpty()) stmtsForDate else existingStatements,
                zoneId
            )
        }
        return result
    }

    /**
     * Applies multi-criteria filters to card recommendations.
     */
    fun filterRecommendations(
        recommendations: List<CardSpendRecommendation>,
        filter: CardSpendFilter
    ): List<CardSpendRecommendation> {
        var list = recommendations

        // Bank name filter
        if (!filter.bankNameFilter.isNullOrBlank()) {
            list = list.filter {
                it.card.bankName.contains(filter.bankNameFilter, ignoreCase = true) ||
                        it.card.nickname.contains(filter.bankNameFilter, ignoreCase = true)
            }
        }

        // Cycle filter
        when (filter.cycleFilter) {
            CycleFilter.NEXT_CYCLE_ONLY -> list = list.filter { it.isNextCycle }
            CycleFilter.CURRENT_CYCLE_ONLY -> list = list.filter { !it.isNextCycle }
            CycleFilter.ALL -> { /* no op */ }
        }

        if (filter.onlyNextCycleEligible) {
            list = list.filter { it.isNextCycle }
        }

        // Payment status filter
        when (filter.paymentStatusFilter) {
            PaymentStatusFilter.OVERDUE -> list = list.filter { it.isOverdue }
            PaymentStatusFilter.PAID -> list = list.filter { !it.isOverdue && it.statementBalanceMinor <= 0L }
            PaymentStatusFilter.UNPAID -> list = list.filter { it.statementBalanceMinor > 0L }
            PaymentStatusFilter.PARTIALLY_PAID -> list = list.filter {
                it.statementBalanceMinor > 0L && it.cardBalanceInfo.currentMonthPaymentsMinor > 0L
            }
            PaymentStatusFilter.ALL -> { /* no op */ }
        }

        // Available credit filter
        filter.minAvailableCreditMinor?.let { minCredit ->
            list = list.filter { it.availableCreditMinor >= minCredit }
        }

        // Sorting
        return when (filter.sortBy) {
            SpendSortOption.RECOMMENDATION_SCORE -> list.sortedBy { it.ranking }
            SpendSortOption.LONGEST_GRACE_PERIOD -> list.sortedWith(
                compareByDescending<CardSpendRecommendation> { !it.isOverdue && !it.isAwaitingConfirmation }
                    .thenByDescending { it.totalInterestFreeDays }
            )
            SpendSortOption.NEXT_STATEMENT_DATE -> list.sortedBy { it.targetStatementDate }
            SpendSortOption.NEXT_DUE_DATE -> list.sortedBy { it.paymentDueDate }
            SpendSortOption.HIGHEST_AVAILABLE_CREDIT -> list.sortedByDescending { it.availableCreditMinor }
            SpendSortOption.OVERDUE_FIRST -> list.sortedWith(
                compareByDescending<CardSpendRecommendation> { it.isOverdue }
                    .thenByDescending { it.overdueAmountMinor }
            )
        }
    }

    private data class Tuple8<A, B, C, D, E, F, G, H>(
        val targetStatementDate: A,
        val isNextCycle: B,
        val cycleStartDate: C,
        val configuredStatementDate: D,
        val preferredUseDate: E,
        val isPreferredUseDate: F,
        val isAwaitingConfirmation: G,
        val isStatementConfirmed: H
    )
}
