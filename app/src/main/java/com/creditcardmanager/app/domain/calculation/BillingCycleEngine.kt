package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Statement
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.TimeZone

/**
 * Authoritative, deterministic engine for credit card billing cycles, statement dates,
 * payment due dates, calendar-date countdowns, and interest-free periods.
 *
 * Implements strict banking rules:
 * 1. Calendar-Date Subtraction: `daysRemaining = targetDate - currentDate` without hour/millisecond rounding.
 * 2. Next Billing Date: scheduled statement generation date that has not yet occurred (respects statement generation status).
 * 3. Next Due Date: nearest applicable payment deadline derived from actual generated statements and payment status.
 * 4. Separate Overdue Obligations: historical past-due statements are never conflated with upcoming cycle due dates.
 * 5. Interest-Free Period: independently calculated for eligible purchases made on any given date.
 */
object BillingCycleEngine {

    // ─────────────────────────────────────────────────────────────────
    // 1. DATE NORMALIZATION & CALENDAR-DATE SUBTRACTION
    // ─────────────────────────────────────────────────────────────────

    fun toLocalDate(timestampMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(timestampMs).atZone(zoneId).toLocalDate()
    }

    fun toStartOfDayMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun toEndOfDayMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atTime(23, 59, 59, 999_000_000).atZone(zoneId).toInstant().toEpochMilli()
    }

    /**
     * Pure calendar-date subtraction:
     * `daysRemaining = targetDate - currentDate`
     * E.g. 20 Oct -> 21 Oct = 1 day; 21 Oct -> 21 Oct = 0 days; 20 Oct -> 1 Nov = 12 days.
     */
    fun calendarDaysBetween(fromDate: LocalDate, toDate: LocalDate): Int {
        return ChronoUnit.DAYS.between(fromDate, toDate).toInt()
    }

    fun calendarDaysBetween(fromTimestampMs: Long, toTimestampMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): Int {
        val from = toLocalDate(fromTimestampMs, zoneId)
        val to = toLocalDate(toTimestampMs, zoneId)
        return calendarDaysBetween(from, to)
    }

    /**
     * Checks if a statement's payment deadline has passed.
     * Compares calendar dates: on the due date itself, the payment is due today (not overdue).
     * It is overdue strictly when currentDate > dueLocalDate.
     */
    fun isStatementOverdue(paymentDueDateMs: Long, currentTimeMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): Boolean {
        val dueLocalDate = toLocalDate(paymentDueDateMs, zoneId)
        val currentLocalDate = toLocalDate(currentTimeMs, zoneId)
        return currentLocalDate.isAfter(dueLocalDate)
    }

    /**
     * Resolves a valid statement date for a given year and month (1-indexed),
     * clamping targetDay to the maximum days in that month (e.g. Feb 28/29, Apr 30).
     */
    fun resolveStatementDate(year: Int, month: Int, targetDay: Int, @Suppress("UNUSED_PARAMETER") zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        val yearMonth = YearMonth.of(year, month)
        val validDay = targetDay.coerceIn(1, yearMonth.lengthOfMonth())
        return LocalDate.of(year, month, validDay)
    }

    /**
     * Backward-compatible Calendar-based resolver.
     */
    fun resolveValidDay(
        year: Int,
        monthZeroIndexed: Int,
        targetDay: Int,
        isEndOfDay: Boolean = false,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Calendar {
        val zoneId = timeZone.toZoneId()
        val localDate = resolveStatementDate(year, monthZeroIndexed + 1, targetDay, zoneId)
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(localDate.year, localDate.monthValue - 1, localDate.dayOfMonth)
            if (isEndOfDay) {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            } else {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        return cal
    }

    // ─────────────────────────────────────────────────────────────────
    // 2. PAYMENT DUE DATE RULES
    // ─────────────────────────────────────────────────────────────────

    /**
     * Calculates the payment due date for a specific statement date using the card's configured rule.
     */
    fun calculatePaymentDueDate(card: CreditCard, statementDate: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return when (card.dueDateRuleType) {
            DueDateRuleType.DAYS_AFTER_STATEMENT -> {
                statementDate.plusDays(card.dueDateDaysAfterStatement.toLong())
            }
            DueDateRuleType.FIXED_DAY_OF_MONTH -> {
                val targetDay = card.dueDayOfMonth
                if (targetDay > card.statementDayOfMonth) {
                    // Due within the same calendar month as statement
                    resolveStatementDate(statementDate.year, statementDate.monthValue, targetDay, zoneId)
                } else {
                    // Due in the following calendar month
                    val nextMonth = statementDate.plusMonths(1)
                    resolveStatementDate(nextMonth.year, nextMonth.monthValue, targetDay, zoneId)
                }
            }
        }
    }

    fun calculatePaymentDueDate(card: CreditCard, statementDateMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val zoneId = timeZone.toZoneId()
        val stmtDate = toLocalDate(statementDateMs, zoneId)
        val dueDate = calculatePaymentDueDate(card, stmtDate, zoneId)
        return toEndOfDayMillis(dueDate, zoneId)
    }

    // ─────────────────────────────────────────────────────────────────
    // 3. STATEMENT DATES & SCHEDULE
    // ─────────────────────────────────────────────────────────────────

    /**
     * Calculates the most recent statement date (closing date) relative to referenceTime.
     */
    fun calculateCurrentStatementDate(
        card: CreditCard,
        referenceTime: Long = System.currentTimeMillis(),
        isEndOfDay: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val zoneId = timeZone.toZoneId()
        val refDate = toLocalDate(referenceTime, zoneId)
        val thisMonthCandidate = resolveStatementDate(refDate.year, refDate.monthValue, card.statementDayOfMonth, zoneId)

        val stmtDate = if (!refDate.isBefore(thisMonthCandidate)) {
            thisMonthCandidate
        } else {
            val prevMonth = refDate.minusMonths(1)
            resolveStatementDate(prevMonth.year, prevMonth.monthValue, card.statementDayOfMonth, zoneId)
        }

        return if (isEndOfDay) toEndOfDayMillis(stmtDate, zoneId) else toStartOfDayMillis(stmtDate, zoneId)
    }

    /**
     * Calculates the next scheduled statement-generation date that has not yet occurred (Concept A).
     *
     * Rules:
     * - Before statement date in current month -> returns this month's statement date.
     * - On statement date:
     *     - If statement has already been generated -> advances to next month's statement date.
     *     - If statement has not yet been generated -> returns today's statement date (due for generation today).
     * - After statement date in current month -> returns next month's statement date.
     */
    fun calculateNextScheduledStatementDate(
        card: CreditCard,
        currentDate: LocalDate,
        existingStatements: List<Statement> = emptyList(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate {
        val thisMonthCandidate = resolveStatementDate(currentDate.year, currentDate.monthValue, card.statementDayOfMonth, zoneId)

        val isThisMonthGenerated = existingStatements.any { stmt ->
            if (stmt.cardId != card.id) return@any false
            val stmtDate = toLocalDate(stmt.statementDate, zoneId)
            stmtDate.year == thisMonthCandidate.year && stmtDate.monthValue == thisMonthCandidate.monthValue
        }

        return when {
            currentDate.isBefore(thisMonthCandidate) -> {
                thisMonthCandidate
            }
            currentDate.isEqual(thisMonthCandidate) -> {
                if (isThisMonthGenerated) {
                    val nextMonth = currentDate.plusMonths(1)
                    resolveStatementDate(nextMonth.year, nextMonth.monthValue, card.statementDayOfMonth, zoneId)
                } else {
                    thisMonthCandidate
                }
            }
            else -> {
                val nextMonth = currentDate.plusMonths(1)
                val nextMonthCandidate = resolveStatementDate(nextMonth.year, nextMonth.monthValue, card.statementDayOfMonth, zoneId)
                val isNextMonthGenerated = existingStatements.any { stmt ->
                    if (stmt.cardId != card.id) return@any false
                    val stmtDate = toLocalDate(stmt.statementDate, zoneId)
                    stmtDate.year == nextMonthCandidate.year && stmtDate.monthValue == nextMonthCandidate.monthValue
                }
                if (isNextMonthGenerated) {
                    val monthAfter = currentDate.plusMonths(2)
                    resolveStatementDate(monthAfter.year, monthAfter.monthValue, card.statementDayOfMonth, zoneId)
                } else {
                    nextMonthCandidate
                }
            }
        }
    }

    fun calculateNextStatementDate(
        card: CreditCard,
        referenceTime: Long = System.currentTimeMillis(),
        existingStatements: List<Statement> = emptyList(),
        isEndOfDay: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val zoneId = timeZone.toZoneId()
        val refDate = toLocalDate(referenceTime, zoneId)
        val thisMonthStmt = resolveStatementDate(refDate.year, refDate.monthValue, card.statementDayOfMonth, zoneId)

        val nextDate = if (refDate.isEqual(thisMonthStmt)) {
            // When referenceTime is on a statement date itself:
            // If explicit existingStatements are provided, check actual generation status
            val isGenerated = existingStatements.any { stmt ->
                if (stmt.cardId != card.id) return@any false
                val sDate = toLocalDate(stmt.statementDate, zoneId)
                sDate.year == thisMonthStmt.year && sDate.monthValue == thisMonthStmt.monthValue
            }
            if (isGenerated || existingStatements.isEmpty()) {
                // If already generated or advancing from a statement date (e.g. without explicit statements list),
                // advance to the next cycle's statement date
                val nextMonth = refDate.plusMonths(1)
                resolveStatementDate(nextMonth.year, nextMonth.monthValue, card.statementDayOfMonth, zoneId)
            } else {
                // Statements list provided and this month's statement is not yet generated
                thisMonthStmt
            }
        } else {
            calculateNextScheduledStatementDate(card, refDate, existingStatements, zoneId)
        }
        return if (isEndOfDay) toEndOfDayMillis(nextDate, zoneId) else toStartOfDayMillis(nextDate, zoneId)
    }

    /**
     * Backward-compatible overload without existingStatements.
     */
    fun calculateNextStatementDate(
        card: CreditCard,
        referenceTime: Long,
        isEndOfDay: Boolean,
        timeZone: TimeZone
    ): Long {
        return calculateNextStatementDate(card, referenceTime, emptyList(), isEndOfDay, timeZone)
    }

    /**
     * Determines the start date of the billing cycle that ends on currentStatementDate.
     * Cycle starts the next day (00:00:00) after the previous statement date.
     */
    fun calculateCycleStartDate(card: CreditCard, currentStatementDateMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val zoneId = timeZone.toZoneId()
        val stmtDate = toLocalDate(currentStatementDateMs, zoneId)
        val prevStmtDate = resolveStatementDate(stmtDate.minusMonths(1).year, stmtDate.minusMonths(1).monthValue, card.statementDayOfMonth, zoneId)
        val cycleStartDate = prevStmtDate.plusDays(1)
        return toStartOfDayMillis(cycleStartDate, zoneId)
    }

    // ─────────────────────────────────────────────────────────────────
    // 4. INTEREST-FREE PERIOD (Concept 4)
    // ─────────────────────────────────────────────────────────────────

    /**
     * Calculates remaining interest-free days for a purchase made on purchaseDateMs.
     *
     * Rules:
     * - If card has an active overdue balance, interest-free period is 0 (revolving credit rule).
     * - Otherwise, purchase will be billed on the next statement date following transaction date.
     * - Interest-free days = calendar days from purchaseDate to the payment due date of that statement.
     */
    fun estimateInterestFreeDays(
        card: CreditCard,
        purchaseDateMs: Long = System.currentTimeMillis(),
        hasOverdueBalance: Boolean = false,
        existingStatements: List<Statement> = emptyList(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int {
        if (hasOverdueBalance) return 0

        val purchaseDate = toLocalDate(purchaseDateMs, zoneId)
        val thisMonthCandidate = resolveStatementDate(purchaseDate.year, purchaseDate.monthValue, card.statementDayOfMonth, zoneId)

        val isThisMonthGenerated = existingStatements.any { stmt ->
            if (stmt.cardId != card.id) return@any false
            val sDate = toLocalDate(stmt.statementDate, zoneId)
            sDate.year == thisMonthCandidate.year && sDate.monthValue == thisMonthCandidate.monthValue
        }

        val billingStatementDate = when {
            purchaseDate.isAfter(thisMonthCandidate) -> {
                val nextMonth = purchaseDate.plusMonths(1)
                resolveStatementDate(nextMonth.year, nextMonth.monthValue, card.statementDayOfMonth, zoneId)
            }
            purchaseDate.isEqual(thisMonthCandidate) -> {
                if (isThisMonthGenerated) {
                    val nextMonth = purchaseDate.plusMonths(1)
                    resolveStatementDate(nextMonth.year, nextMonth.monthValue, card.statementDayOfMonth, zoneId)
                } else {
                    thisMonthCandidate
                }
            }
            else -> thisMonthCandidate
        }

        val dueDate = calculatePaymentDueDate(card, billingStatementDate, zoneId)
        return calendarDaysBetween(purchaseDate, dueDate).coerceAtLeast(0)
    }

    fun estimateInterestFreeDays(
        card: CreditCard,
        purchaseDate: Long,
        hasOverdueBalance: Boolean,
        timeZone: TimeZone
    ): Int {
        return estimateInterestFreeDays(card, purchaseDate, hasOverdueBalance, emptyList(), timeZone.toZoneId())
    }

    // ─────────────────────────────────────────────────────────────────
    // 5. AUTHORITATIVE BILLING CYCLE INFO RESOLUTION (Concepts A, B, C, & 5)
    // ─────────────────────────────────────────────────────────────────

    /**
     * Convenience overload that resolves statement payment summaries directly from card statements and payments.
     */
    fun computeBillingCycleInfo(
        card: CreditCard,
        statements: List<Statement>,
        payments: List<Payment> = emptyList(),
        currentTime: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): BillingCycleInfo {
        val cardStatements = statements.filter { it.cardId == card.id }
        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = cardStatements,
            payments = payments,
            currentTime = currentTime
        )
        return computeBillingCycleInfo(
            card = card,
            statements = cardStatements,
            statementSummaries = reconciliation.statementSummaries,
            currentTime = currentTime,
            unbilledTransactionsMinor = 0L,
            billedStatementBalanceMinor = reconciliation.totalBilledOutstandingMinor,
            zoneId = zoneId
        )
    }

    /**
     * Computes the complete, authoritative BillingCycleInfo for a card, reconciling
     * statements, payment statuses, countdowns, overdue obligations, and upcoming deadlines.
     */
    fun computeBillingCycleInfo(
        card: CreditCard,
        statements: List<Statement>,
        statementSummaries: Map<String, StatementPaymentSummary>,
        currentTime: Long,
        unbilledTransactionsMinor: Long,
        billedStatementBalanceMinor: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): BillingCycleInfo {
        val currentLocalDate = toLocalDate(currentTime, zoneId)
        val cardStatements = statements.filter { it.cardId == card.id }

        // A. Next Scheduled Statement Date
        val nextScheduledBillingLocalDate = calculateNextScheduledStatementDate(
            card = card,
            currentDate = currentLocalDate,
            existingStatements = cardStatements,
            zoneId = zoneId
        )
        val nextStatementDateMillis = toEndOfDayMillis(nextScheduledBillingLocalDate, zoneId)
        val nextBillingDaysLeft = calendarDaysBetween(currentLocalDate, nextScheduledBillingLocalDate).coerceAtLeast(0)

        // B. Reconcile Statements into Overdue vs. Upcoming
        data class ResolvedStmt(
            val stmt: Statement,
            val summary: StatementPaymentSummary?,
            val dueLocalDate: LocalDate,
            val remainingDue: Long,
            val isSettled: Boolean
        )

        val resolvedStatements = cardStatements.map { stmt ->
            val summary = statementSummaries[stmt.id]
            val remainingDue = summary?.remainingDueMinor ?: if (stmt.isSettled) 0L else stmt.statementClosingBalanceMinor
            val isSettled = stmt.isSettled || (summary?.isSettled == true) || remainingDue <= 0L
            val dueLocalDate = toLocalDate(stmt.paymentDueDate, zoneId)
            ResolvedStmt(stmt, summary, dueLocalDate, remainingDue, isSettled)
        }

        // Overdue: Unsettled and due date is strictly in the past (before today)
        val overdueStatements = resolvedStatements
            .filter { !it.isSettled && it.dueLocalDate.isBefore(currentLocalDate) }
            .sortedBy { it.dueLocalDate } // Longest overdue first

        val isOverdue = overdueStatements.isNotEmpty()
        val overdueBalanceMinor = overdueStatements.sumOf { it.remainingDue }
        val oldestOverdue = overdueStatements.firstOrNull()
        val overdueDays = if (oldestOverdue != null) {
            calendarDaysBetween(oldestOverdue.dueLocalDate, currentLocalDate).coerceAtLeast(1)
        } else 0
        val overdueStatementDate = oldestOverdue?.stmt?.statementDate
        val overdueDueDate = oldestOverdue?.stmt?.paymentDueDate
        val overdueStatementId = oldestOverdue?.stmt?.id

        // Upcoming Unpaid Statements: Unsettled and due date is today or in the future
        val upcomingUnpaidStatements = resolvedStatements
            .filter { !it.isSettled && !it.dueLocalDate.isBefore(currentLocalDate) }
            .sortedBy { it.dueLocalDate } // Nearest deadline first

        // C. Next Due Date (nearest applicable future payment deadline)
        val nearestUpcoming = upcomingUnpaidStatements.firstOrNull()
        val nextPaymentDueDateMillis: Long
        val nextDueDaysLeft: Int
        val isNextDueToday: Boolean
        val nextDueStatementId: String?
        val nextDueAmountMinor: Long
        val remainingStatementPayableMinor: Long

        val totalBilledRemaining = if (billedStatementBalanceMinor > 0L) {
            billedStatementBalanceMinor
        } else {
            resolvedStatements.sumOf { it.remainingDue }
        }

        if (nearestUpcoming != null) {
            nextPaymentDueDateMillis = nearestUpcoming.stmt.paymentDueDate
            nextDueDaysLeft = calendarDaysBetween(currentLocalDate, nearestUpcoming.dueLocalDate).coerceAtLeast(0)
            isNextDueToday = (nextDueDaysLeft == 0)
            nextDueStatementId = nearestUpcoming.stmt.id
            nextDueAmountMinor = nearestUpcoming.remainingDue
            remainingStatementPayableMinor = totalBilledRemaining
        } else {
            // No future unsettled statement exists; next deadline is for the upcoming billing cycle
            val upcomingCycleDueLocalDate = calculatePaymentDueDate(card, nextScheduledBillingLocalDate, zoneId)
            nextPaymentDueDateMillis = toEndOfDayMillis(upcomingCycleDueLocalDate, zoneId)
            nextDueDaysLeft = calendarDaysBetween(currentLocalDate, upcomingCycleDueLocalDate).coerceAtLeast(0)
            isNextDueToday = (nextDueDaysLeft == 0)
            nextDueStatementId = null
            nextDueAmountMinor = 0L
            remainingStatementPayableMinor = totalBilledRemaining
        }

        // D. Active / Historical Payment Due Date
        val latestStatement = cardStatements.maxByOrNull { it.statementDate }
        val paymentDueDateMillis: Long = when {
            nearestUpcoming != null -> nearestUpcoming.stmt.paymentDueDate
            oldestOverdue != null -> oldestOverdue.stmt.paymentDueDate
            latestStatement != null -> latestStatement.paymentDueDate
            else -> nextPaymentDueDateMillis
        }

        // E. Current Cycle Dates
        val currentCycleEndDateMillis: Long = latestStatement?.statementDate
            ?: calculateCurrentStatementDate(card, currentTime, isEndOfDay = true, timeZone = TimeZone.getTimeZone(zoneId))
        val currentCycleStartDateMillis: Long = calculateCycleStartDate(card, currentCycleEndDateMillis, TimeZone.getTimeZone(zoneId))

        // F. Interest-Free Days
        val interestFreeDays = estimateInterestFreeDays(
            card = card,
            purchaseDateMs = currentTime,
            hasOverdueBalance = isOverdue,
            existingStatements = cardStatements,
            zoneId = zoneId
        )

        // G. Is Due Approaching
        val isDueApproaching = nextDueDaysLeft in 1..7 && nextDueAmountMinor > 0L

        return BillingCycleInfo(
            cardId = card.id,
            currentCycleStartDate = currentCycleStartDateMillis,
            currentCycleEndDate = currentCycleEndDateMillis,
            paymentDueDate = paymentDueDateMillis,
            nextStatementDate = nextStatementDateMillis,
            nextPaymentDueDate = nextPaymentDueDateMillis,
            estimatedInterestFreeDaysRemaining = interestFreeDays,
            unbilledTransactionsTotalMinor = unbilledTransactionsMinor,
            billedStatementBalanceMinor = billedStatementBalanceMinor,
            remainingStatementPayableMinor = remainingStatementPayableMinor,
            isDueApproaching = isDueApproaching,
            isOverdue = isOverdue,
            overdueBalanceMinor = overdueBalanceMinor,
            nextBillingDaysLeft = nextBillingDaysLeft,
            nextDueDaysLeft = nextDueDaysLeft,
            isNextDueToday = isNextDueToday,
            nextDueStatementId = nextDueStatementId,
            nextDueAmountMinor = nextDueAmountMinor,
            overdueDays = overdueDays,
            overdueStatementDate = overdueStatementDate,
            overdueDueDate = overdueDueDate,
            overdueStatementId = overdueStatementId,
            overdueStatementsCount = overdueStatements.size
        )
    }
}
