package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive Boundary and Regression Tests for Credit Card Billing Dates,
 * Due Dates, Countdowns, Statement Cycles, and Interest-Free Period Logic.
 *
 * Uses deterministic fixed clocks (fixed timestamps / LocalDates) across all tests.
 */
class BillingDatesAndCountdownComprehensiveTest {

    private val zoneKolkata: ZoneId = ZoneId.of("Asia/Kolkata")
    private val tzKolkata: TimeZone = TimeZone.getTimeZone(zoneKolkata)

    private fun localDateToMillis(date: LocalDate, hour: Int = 12, minute: Int = 0): Long {
        return date.atTime(hour, minute).atZone(zoneKolkata).toInstant().toEpochMilli()
    }

    private fun endOfDayMillis(date: LocalDate): Long {
        return date.atTime(23, 59, 59, 999_000_000).atZone(zoneKolkata).toInstant().toEpochMilli()
    }

    private fun createStandardCard(
        statementDay: Int = 1,
        dueDateRule: DueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        daysAfterStatement: Int = 20,
        fixedDueDay: Int = 21
    ): CreditCard {
        return CreditCard(
            id = "test_card_std",
            nickname = "Titanium Edge",
            bankName = "Apex Bank",
            network = CardNetwork.VISA,
            creditLimitMinor = 50000000L, // ₹5,00,000
            statementDayOfMonth = statementDay,
            dueDateRuleType = dueDateRule,
            dueDateDaysAfterStatement = daysAfterStatement,
            dueDayOfMonth = fixedDueDay
        )
    }

    // ─────────────────────────────────────────────────────────────────
    // 1. EXACT CALENDAR-DATE SUBTRACTION FORMULA VERIFICATION
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testCalendarDateSubtractionFormula() {
        // daysRemaining = dueDateCalendarDay - currentDateCalendarDay
        // 20 October -> 21 October = 1 day
        val oct20 = LocalDate.of(2026, 10, 20)
        val oct21 = LocalDate.of(2026, 10, 21)
        val nov01 = LocalDate.of(2026, 11, 1)
        val nov21 = LocalDate.of(2026, 11, 21)

        val oct20Ms = localDateToMillis(oct20, 14, 30)
        val oct21Ms = localDateToMillis(oct21, 9, 15)
        val nov01Ms = localDateToMillis(nov01, 23, 59)
        val nov21Ms = localDateToMillis(nov21, 23, 59)

        assertEquals("20 October -> 21 October = 1 day", 1, BillingCycleEngine.calendarDaysBetween(oct20Ms, oct21Ms, zoneKolkata))
        assertEquals("21 October -> 21 October = 0 days", 0, BillingCycleEngine.calendarDaysBetween(oct21Ms, oct21Ms, zoneKolkata))
        assertEquals("21 October -> 21 November = 31 days", 31, BillingCycleEngine.calendarDaysBetween(oct21Ms, nov21Ms, zoneKolkata))
        assertEquals("20 October -> 1 November = 12 days", 12, BillingCycleEngine.calendarDaysBetween(oct20Ms, nov01Ms, zoneKolkata))
        assertEquals("20 October -> 21 November = 32 days", 32, BillingCycleEngine.calendarDaysBetween(oct20Ms, nov21Ms, zoneKolkata))
    }

    // ─────────────────────────────────────────────────────────────────
    // 2. CONCEPT A: NEXT BILLING DATE & STATEMENT GENERATION STATUS
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testTheDayBeforeBillingDate() {
        val card = createStandardCard(statementDay = 1)
        // Current date: 31 October 2026. Statement date: 1st of month.
        val oct31 = localDateToMillis(LocalDate.of(2026, 10, 31), 16, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = emptyList(),
            payments = emptyList(),
            currentTime = oct31,
            zoneId = zoneKolkata
        )

        val expectedNextBillingDate = LocalDate.of(2026, 11, 1)
        val actualNextBillingDate = BillingCycleEngine.toLocalDate(cycleInfo.nextStatementDate, zoneKolkata)
        assertEquals("Next billing date is 1 November 2026", expectedNextBillingDate, actualNextBillingDate)
        assertEquals("Exact calendar days left is 1", 1, cycleInfo.nextBillingDaysLeft)
    }

    @Test
    fun testBillingDateBeforeStatementGeneration() {
        val card = createStandardCard(statementDay = 1)
        // Current date: 1 November 2026. November statement has NOT yet been generated.
        val nov01 = localDateToMillis(LocalDate.of(2026, 11, 1), 10, 30)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = emptyList(), // Not yet generated
            payments = emptyList(),
            currentTime = nov01,
            zoneId = zoneKolkata
        )

        val expectedNextBillingDate = LocalDate.of(2026, 11, 1)
        val actualNextBillingDate = BillingCycleEngine.toLocalDate(cycleInfo.nextStatementDate, zoneKolkata)
        assertEquals("Next billing date remains 1 November 2026 before generation", expectedNextBillingDate, actualNextBillingDate)
        assertEquals("Days left must be 0 on generation date", 0, cycleInfo.nextBillingDaysLeft)
    }

    @Test
    fun testBillingDateAfterStatementGeneration() {
        val card = createStandardCard(statementDay = 1)
        // Current date: 1 November 2026. November statement HAS been generated.
        val nov01 = localDateToMillis(LocalDate.of(2026, 11, 1), 10, 30)
        val novStmt = Statement(
            id = "stmt_nov_2026",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 11, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 11, 21)),
            statementClosingBalanceMinor = 1500000L,
            minimumAmountDueMinor = 150000L
        )

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(novStmt),
            payments = emptyList(),
            currentTime = nov01,
            zoneId = zoneKolkata
        )

        val expectedNextBillingDate = LocalDate.of(2026, 12, 1)
        val actualNextBillingDate = BillingCycleEngine.toLocalDate(cycleInfo.nextStatementDate, zoneKolkata)
        assertEquals("Next billing date advances to 1 December 2026 after statement generated", expectedNextBillingDate, actualNextBillingDate)
        assertEquals("Days left to 1 December from 1 November is 30 days", 30, cycleInfo.nextBillingDaysLeft)
    }

    // ─────────────────────────────────────────────────────────────────
    // 3. CONCEPT B: PAYMENT DUE DATES & OVERDUE STATUS
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testTheDayBeforePaymentDueDate() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        // October statement generated on 1 Oct, due 21 Oct. Current date: 20 Oct 2026.
        val oct01Stmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 1000000L,
            minimumAmountDueMinor = 100000L
        )
        val oct20 = localDateToMillis(LocalDate.of(2026, 10, 20), 15, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(oct01Stmt),
            payments = emptyList(),
            currentTime = oct20,
            zoneId = zoneKolkata
        )

        assertEquals("Due date is 21 October", LocalDate.of(2026, 10, 21), BillingCycleEngine.toLocalDate(cycleInfo.nextPaymentDueDate, zoneKolkata))
        assertEquals("Days until due is 1 day left", 1, cycleInfo.nextDueDaysLeft)
        assertFalse("Not due today yet", cycleInfo.isNextDueToday)
        assertFalse("Not overdue on 20 Oct", cycleInfo.isOverdue)
        assertEquals("Overdue days is 0", 0, cycleInfo.overdueDays)
    }

    @Test
    fun testPaymentDueDateItself_MustNotBeMarkedOverdue() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        // Statement due 21 Oct. Current date: 21 Oct 2026 at 18:30 in the evening.
        val oct01Stmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 1000000L,
            minimumAmountDueMinor = 100000L
        )
        val oct21 = localDateToMillis(LocalDate.of(2026, 10, 21), 18, 30)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(oct01Stmt),
            payments = emptyList(),
            currentTime = oct21,
            zoneId = zoneKolkata
        )

        assertEquals("Next due date is 21 October", LocalDate.of(2026, 10, 21), BillingCycleEngine.toLocalDate(cycleInfo.nextPaymentDueDate, zoneKolkata))
        assertEquals("Days until due is 0 days", 0, cycleInfo.nextDueDaysLeft)
        assertTrue("Must be flagged as due today", cycleInfo.isNextDueToday)
        assertFalse("MUST NOT be marked overdue on the due date itself", cycleInfo.isOverdue)
        assertEquals("Overdue days must be 0", 0, cycleInfo.overdueDays)
    }

    @Test
    fun testDayAfterPaymentDueDate_WhenUnpaid_BecomesOverdue() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        // Statement due 21 Oct. Current date: 22 Oct 2026 (1 day past deadline).
        val oct01Stmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 1000000L,
            minimumAmountDueMinor = 100000L
        )
        val oct22 = localDateToMillis(LocalDate.of(2026, 10, 22), 10, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(oct01Stmt),
            payments = emptyList(),
            currentTime = oct22,
            zoneId = zoneKolkata
        )

        assertTrue("Must be marked overdue on 22 Oct", cycleInfo.isOverdue)
        assertEquals("Overdue days must be exactly 1", 1, cycleInfo.overdueDays)
        assertNotNull("Overdue due date is retained", cycleInfo.overdueDueDate)
        assertEquals(LocalDate.of(2026, 10, 21), BillingCycleEngine.toLocalDate(cycleInfo.overdueDueDate!!, zoneKolkata))

        // Next upcoming due date advances to upcoming cycle (21 November 2026)
        assertEquals(LocalDate.of(2026, 11, 21), BillingCycleEngine.toLocalDate(cycleInfo.nextPaymentDueDate, zoneKolkata))
        assertEquals("30 days left until November due date", 30, cycleInfo.nextDueDaysLeft)
    }

    @Test
    fun testDayAfterPaymentDueDate_WhenFullyPaid_AdvancesWithoutOverdue() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        val oct01Stmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 1000000L,
            minimumAmountDueMinor = 100000L
        )
        // Fully paid on 20 Oct
        val payment = Payment(
            cardId = card.id,
            statementId = oct01Stmt.id,
            amountMinor = 1000000L,
            paymentDate = localDateToMillis(LocalDate.of(2026, 10, 20), 12, 0),
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            paymentStatus = PaymentStatus.COMPLETED
        )
        val oct22 = localDateToMillis(LocalDate.of(2026, 10, 22), 10, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(oct01Stmt),
            payments = listOf(payment),
            currentTime = oct22,
            zoneId = zoneKolkata
        )

        assertFalse("Paid bill must not be overdue", cycleInfo.isOverdue)
        assertEquals("Overdue days is 0", 0, cycleInfo.overdueDays)
        assertEquals("Next due date advances to 21 November 2026", LocalDate.of(2026, 11, 21), BillingCycleEngine.toLocalDate(cycleInfo.nextPaymentDueDate, zoneKolkata))
        assertEquals(30, cycleInfo.nextDueDaysLeft)
    }

    // ─────────────────────────────────────────────────────────────────
    // 4. PARTIAL PAYMENTS AND MULTIPLE STATEMENTS
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testPartialPaymentBeforeAndAfterDueDate() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        val stmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 1000000L, // ₹10,000
            minimumAmountDueMinor = 100000L
        )

        // Case A: Partial payment of ₹4,000 before due date (on 20 Oct)
        val payment1 = Payment(
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 400000L,
            paymentDate = localDateToMillis(LocalDate.of(2026, 10, 20), 10, 0),
            paymentStatus = PaymentStatus.COMPLETED
        )
        val oct20 = localDateToMillis(LocalDate.of(2026, 10, 20), 15, 0)
        val cycleOct20 = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(stmt),
            payments = listOf(payment1),
            currentTime = oct20,
            zoneId = zoneKolkata
        )
        assertEquals("Remaining due is ₹6,000", 600000L, cycleOct20.remainingStatementPayableMinor)
        assertEquals(1, cycleOct20.nextDueDaysLeft)
        assertFalse(cycleOct20.isOverdue)

        // Case B: Day after due date (22 Oct) with partial payment of ₹3,000 more (₹7,000 total paid, ₹3,000 remaining)
        val payment2 = Payment(
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 300000L,
            paymentDate = localDateToMillis(LocalDate.of(2026, 10, 22), 9, 0),
            paymentStatus = PaymentStatus.COMPLETED
        )
        val oct22 = localDateToMillis(LocalDate.of(2026, 10, 22), 14, 0)
        val cycleOct22 = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(stmt),
            payments = listOf(payment1, payment2),
            currentTime = oct22,
            zoneId = zoneKolkata
        )
        assertTrue("Remains overdue because ₹3,000 is still unpaid", cycleOct22.isOverdue)
        assertEquals("1 day overdue", 1, cycleOct22.overdueDays)
        assertEquals("Remaining overdue amount is ₹3,000", 300000L, cycleOct22.remainingStatementPayableMinor)

        // Case C: Settle full remaining ₹3,000 on 23 Oct
        val payment3 = Payment(
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 300000L,
            paymentDate = localDateToMillis(LocalDate.of(2026, 10, 23), 10, 0),
            paymentStatus = PaymentStatus.COMPLETED
        )
        val oct23 = localDateToMillis(LocalDate.of(2026, 10, 23), 12, 0)
        val cycleOct23 = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(stmt),
            payments = listOf(payment1, payment2, payment3),
            currentTime = oct23,
            zoneId = zoneKolkata
        )
        assertFalse("Overdue resolved after full settlement", cycleOct23.isOverdue)
        assertEquals(0, cycleOct23.overdueDays)
        assertEquals(0L, cycleOct23.remainingStatementPayableMinor)
    }

    @Test
    fun testMultipleOutstandingStatements_SeparatesOverdueFromUpcoming() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)

        // September statement: Due 21 Sept 2026 (₹5,000 unpaid)
        val septStmt = Statement(
            id = "stmt_sept",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 9, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 9, 21)),
            statementClosingBalanceMinor = 500000L,
            minimumAmountDueMinor = 50000L
        )

        // October statement: Due 21 Oct 2026 (₹8,000 unpaid)
        val octStmt = Statement(
            id = "stmt_oct",
            cardId = card.id,
            statementDate = endOfDayMillis(LocalDate.of(2026, 10, 1)),
            paymentDueDate = endOfDayMillis(LocalDate.of(2026, 10, 21)),
            statementClosingBalanceMinor = 800000L,
            minimumAmountDueMinor = 80000L
        )

        // Current date: 20 October 2026
        val oct20 = localDateToMillis(LocalDate.of(2026, 10, 20), 12, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = listOf(septStmt, octStmt),
            payments = emptyList(),
            currentTime = oct20,
            zoneId = zoneKolkata
        )

        // Overdue details track September statement (29 days overdue: 21 Sept -> 20 Oct = 29 days)
        assertTrue("Must track September overdue obligation", cycleInfo.isOverdue)
        assertEquals(29, cycleInfo.overdueDays)
        assertEquals(septStmt.id, cycleInfo.overdueStatementId)
        assertEquals(LocalDate.of(2026, 9, 21), BillingCycleEngine.toLocalDate(cycleInfo.overdueDueDate!!, zoneKolkata))

        // Upcoming due date tracks October statement (nearest future deadline: 21 Oct = 1 day left)
        assertEquals(LocalDate.of(2026, 10, 21), BillingCycleEngine.toLocalDate(cycleInfo.nextPaymentDueDate, zoneKolkata))
        assertEquals("1 day left for October bill", 1, cycleInfo.nextDueDaysLeft)
        assertEquals(octStmt.id, cycleInfo.nextDueStatementId)
        assertEquals(800000L, cycleInfo.nextDueAmountMinor)

        // Verify total remaining statement payable includes both statements (₹5,000 + ₹8,000 = ₹13,000)
        assertEquals(1300000L, cycleInfo.remainingStatementPayableMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // 5. MONTH-END, FEBRUARY, LEAP YEARS, YEAR-END
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testFebruaryLeapYearAndNonLeapYear() {
        // Leap Year 2024: February has 29 days
        val feb2024Date = BillingCycleEngine.resolveStatementDate(2024, 2, 31, zoneKolkata)
        assertEquals(29, feb2024Date.dayOfMonth)
        assertEquals(2, feb2024Date.monthValue)
        assertEquals(2024, feb2024Date.year)

        // Non-Leap Year 2026: February has 28 days
        val feb2026Date = BillingCycleEngine.resolveStatementDate(2026, 2, 31, zoneKolkata)
        assertEquals(28, feb2026Date.dayOfMonth)
        assertEquals(2, feb2026Date.monthValue)
        assertEquals(2026, feb2026Date.year)

        // 30-Day month (April): Clamps to 30
        val aprDate = BillingCycleEngine.resolveStatementDate(2026, 4, 31, zoneKolkata)
        assertEquals(30, aprDate.dayOfMonth)
    }

    @Test
    fun testYearEndTransition() {
        val card = createStandardCard(statementDay = 15)
        // Current date: 20 December 2026. Next billing date should be 15 January 2027.
        val dec20 = localDateToMillis(LocalDate.of(2026, 12, 20), 12, 0)

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = emptyList(),
            payments = emptyList(),
            currentTime = dec20,
            zoneId = zoneKolkata
        )

        val nextBillingDate = BillingCycleEngine.toLocalDate(cycleInfo.nextStatementDate, zoneKolkata)
        assertEquals(LocalDate.of(2027, 1, 15), nextBillingDate)
        assertEquals("26 days from 20 Dec to 15 Jan", 26, cycleInfo.nextBillingDaysLeft)
    }

    // ─────────────────────────────────────────────────────────────────
    // 6. DIFFERENT STATEMENT DAYS & GRACE PERIOD RULES
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testDifferentStatementDaysAndFixedDayRule() {
        // Card with statement day 15, fixed due day 5 of next month
        val cardFixed = CreditCard(
            id = "card_fixed_rule",
            nickname = "Fixed Due Card",
            bankName = "HDFC Bank",
            creditLimitMinor = 20000000L,
            statementDayOfMonth = 15,
            dueDateRuleType = DueDateRuleType.FIXED_DAY_OF_MONTH,
            dueDayOfMonth = 5
        )

        val stmtDate = LocalDate.of(2026, 10, 15)
        val dueDate = BillingCycleEngine.calculatePaymentDueDate(cardFixed, stmtDate, zoneKolkata)
        assertEquals("Due day 5 after statement day 15 is in next month (5 Nov)", LocalDate.of(2026, 11, 5), dueDate)

        // Card with statement day 5, fixed due day 25 of same month
        val cardFixedSameMonth = CreditCard(
            id = "card_fixed_same_month",
            nickname = "Same Month Due Card",
            bankName = "SBI Card",
            creditLimitMinor = 15000000L,
            statementDayOfMonth = 5,
            dueDateRuleType = DueDateRuleType.FIXED_DAY_OF_MONTH,
            dueDayOfMonth = 25
        )
        val stmtDate5 = LocalDate.of(2026, 10, 5)
        val dueDate25 = BillingCycleEngine.calculatePaymentDueDate(cardFixedSameMonth, stmtDate5, zoneKolkata)
        assertEquals("Due day 25 after statement day 5 is in same month (25 Oct)", LocalDate.of(2026, 10, 25), dueDate25)
    }

    // ─────────────────────────────────────────────────────────────────
    // 7. INTEREST-FREE PERIOD CALCULATIONS
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testInterestFreePeriodCalculationsAcrossBillingCycle() {
        // Statement day: 1st. Due date rule: 20 days after statement (e.g. 21st). Total max interest-free = ~51 days.
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)

        // Purchase on 2 October 2026 (day after statement date)
        // Statement generated on 1 Nov 2026. Payment due on 21 Nov 2026.
        // Calendar days between 2 Oct 2026 and 21 Nov 2026 = 50 days!
        val oct02 = localDateToMillis(LocalDate.of(2026, 10, 2), 10, 0)
        val interestFreeOct02 = BillingCycleEngine.estimateInterestFreeDays(card, oct02, hasOverdueBalance = false, timeZone = tzKolkata)
        assertEquals("Purchase on 2 Oct has 50 interest-free days until 21 Nov", 50, interestFreeOct02)

        // Purchase on 31 October 2026 (day before statement date)
        // Statement generated on 1 Nov 2026. Payment due on 21 Nov 2026.
        // Calendar days between 31 Oct 2026 and 21 Nov 2026 = 21 days!
        val oct31 = localDateToMillis(LocalDate.of(2026, 10, 31), 10, 0)
        val interestFreeOct31 = BillingCycleEngine.estimateInterestFreeDays(card, oct31, hasOverdueBalance = false, timeZone = tzKolkata)
        assertEquals("Purchase on 31 Oct has 21 interest-free days until 21 Nov", 21, interestFreeOct31)

        // When card has overdue balance: interest-free days MUST be 0 (revoked due to revolving debt)
        val interestFreeOverdue = BillingCycleEngine.estimateInterestFreeDays(card, oct02, hasOverdueBalance = true, timeZone = tzKolkata)
        assertEquals("Interest-free period is 0 when overdue balance exists", 0, interestFreeOverdue)
    }

    // ─────────────────────────────────────────────────────────────────
    // 8. MISSING / INCONSISTENT STATEMENT RECORDS RECOVERY
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun testMissingStatementRecords_SynthesizesCleanlyWithoutCrashing() {
        val card = createStandardCard(statementDay = 1, daysAfterStatement = 20)
        val now = localDateToMillis(LocalDate.of(2026, 10, 20), 12, 0)

        // No statements ever recorded for this card
        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = emptyList(),
            statements = emptyList(),
            currentTime = now
        )

        assertNotNull(balanceInfo.billingCycleInfo)
        assertEquals(0L, balanceInfo.billingCycleInfo.remainingStatementPayableMinor)
        assertFalse(balanceInfo.billingCycleInfo.isOverdue)
        assertEquals(12, balanceInfo.billingCycleInfo.nextBillingDaysLeft) // 20 Oct -> 1 Nov = 12 days
        assertEquals(LocalDate.of(2026, 11, 1), BillingCycleEngine.toLocalDate(balanceInfo.billingCycleInfo.nextStatementDate, zoneKolkata))
        assertEquals(LocalDate.of(2026, 11, 21), BillingCycleEngine.toLocalDate(balanceInfo.billingCycleInfo.nextPaymentDueDate, zoneKolkata))
    }
}
