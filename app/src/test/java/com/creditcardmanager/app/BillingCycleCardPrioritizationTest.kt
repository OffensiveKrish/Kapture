package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CardSortOption
import com.creditcardmanager.app.domain.calculation.InterestFreeEngine
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.ui.components.formatDayOrdinal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Unit test suite verifying dynamic card prioritization based on billing cycle,
 * interest-free grace periods, statement closing dates, and real-time updates.
 */
class BillingCycleCardPrioritizationTest {

    private val tz = TimeZone.getTimeZone("Asia/Kolkata")

    private fun createCard(
        id: String,
        nickname: String,
        statementDay: Int,
        creditLimitMinor: Long = 100_000_00L,
        dueDaysAfter: Int = 20
    ): CreditCard {
        return CreditCard(
            id = id,
            nickname = nickname,
            bankName = "HDFC Bank",
            statementDayOfMonth = statementDay,
            creditLimitMinor = creditLimitMinor,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = dueDaysAfter
        )
    }

    private fun createBalanceInfo(
        card: CreditCard,
        currentTime: Long,
        availableCreditMinor: Long = 80_000_00L,
        isOverdue: Boolean = false,
        utilization: Float = 20.0f
    ): CardBalanceInfo {
        val interestFreeDays = BillingCycleEngine.estimateInterestFreeDays(
            card = card,
            purchaseDate = currentTime,
            hasOverdueBalance = isOverdue,
            timeZone = tz
        )

        val nextStmt = BillingCycleEngine.calculateNextStatementDate(card, currentTime, timeZone = tz)
        val nextDue = BillingCycleEngine.calculatePaymentDueDate(card, nextStmt, tz)
        val currentStmt = BillingCycleEngine.calculateCurrentStatementDate(card, currentTime, timeZone = tz)
        val cycleStart = BillingCycleEngine.calculateCycleStartDate(card, currentStmt, tz)

        val cycleInfo = BillingCycleInfo(
            cardId = card.id,
            currentCycleStartDate = cycleStart,
            currentCycleEndDate = currentStmt,
            paymentDueDate = BillingCycleEngine.calculatePaymentDueDate(card, currentStmt, tz),
            nextStatementDate = nextStmt,
            nextPaymentDueDate = nextDue,
            estimatedInterestFreeDaysRemaining = interestFreeDays,
            unbilledTransactionsTotalMinor = 20_000_00L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = isOverdue,
            overdueBalanceMinor = if (isOverdue) 5_000_00L else 0L
        )

        return CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = card.creditLimitMinor - availableCreditMinor,
            availableCreditMinor = availableCreditMinor,
            creditUtilizationPercentage = utilization,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 20_000_00L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = cycleInfo,
            totalUsedCreditMinor = card.creditLimitMinor - availableCreditMinor
        )
    }

    @Test
    fun `formatDayOrdinal formats calendar days correctly`() {
        assertEquals("1st", formatDayOrdinal(1))
        assertEquals("2nd", formatDayOrdinal(2))
        assertEquals("3rd", formatDayOrdinal(3))
        assertEquals("4th", formatDayOrdinal(4))
        assertEquals("11th", formatDayOrdinal(11))
        assertEquals("12th", formatDayOrdinal(12))
        assertEquals("13th", formatDayOrdinal(13))
        assertEquals("15th", formatDayOrdinal(15))
        assertEquals("18th", formatDayOrdinal(18))
        assertEquals("21st", formatDayOrdinal(21))
        assertEquals("22nd", formatDayOrdinal(22))
        assertEquals("23rd", formatDayOrdinal(23))
        assertEquals("30th", formatDayOrdinal(30))
        assertEquals("31st", formatDayOrdinal(31))
    }

    @Test
    fun `card whose statement generated most recently ranks at the top with longest grace period`() {
        // Oct 19, 2026, 12:00:00
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.OCTOBER, 19, 12, 0, 0)
        }
        val currentTime = cal.timeInMillis

        // Card A: Statement day 18 (statement generated yesterday, Oct 18) -> offers ~50 days interest-free
        val cardA = createCard("card-A", "Card Statement Yesterday", statementDay = 18)
        // Card B: Statement day 15 (statement generated 4 days ago, Oct 15) -> offers ~47 days interest-free
        val cardB = createCard("card-B", "Card Statement 4 Days Ago", statementDay = 15)
        // Card C: Statement day 20 (statement closing tomorrow, Oct 20) -> offers ~21 days interest-free
        val cardC = createCard("card-C", "Card Statement Tomorrow", statementDay = 20)
        // Card D: Statement day 28 (statement closing in 9 days, Oct 28) -> offers ~29 days interest-free
        val cardD = createCard("card-D", "Card Statement in 9 Days", statementDay = 28)

        val infoA = createBalanceInfo(cardA, currentTime)
        val infoB = createBalanceInfo(cardB, currentTime)
        val infoC = createBalanceInfo(cardC, currentTime)
        val infoD = createBalanceInfo(cardD, currentTime)

        // Verify individual estimated interest-free days
        assertTrue("Card A should have longest grace period (~50d)", infoA.billingCycleInfo.estimatedInterestFreeDaysRemaining >= 49)
        assertTrue("Card B should have ~46-47d", infoB.billingCycleInfo.estimatedInterestFreeDaysRemaining in 46..48)
        assertTrue("Card D should have ~28-30d", infoD.billingCycleInfo.estimatedInterestFreeDaysRemaining in 28..30)
        assertTrue("Card C should have shortest grace period (~20-22d)", infoC.billingCycleInfo.estimatedInterestFreeDaysRemaining in 20..22)

        val unsortedList = listOf(infoC, infoD, infoB, infoA)
        val sortedList = InterestFreeEngine.sortCards(unsortedList, CardSortOption.LONGEST_GRACE_PERIOD)

        // Card A (most recently generated statement) must be strictly at index 0 (#1 pick)
        assertEquals("card-A", sortedList[0].card.id)
        assertEquals("card-B", sortedList[1].card.id)
        assertEquals("card-D", sortedList[2].card.id)
        assertEquals("card-C", sortedList[3].card.id)
    }

    @Test
    fun `dynamic real-time reordering when new statement cycle is entered`() {
        // Oct 19, 2026: Card A (day 18) is top, Card C (day 20) is bottom
        val calOct19 = Calendar.getInstance(tz).apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }
        val cardA = createCard("card-A", "Card A (Day 18)", statementDay = 18)
        val cardC = createCard("card-C", "Card C (Day 20)", statementDay = 20)

        val infoA_oct19 = createBalanceInfo(cardA, calOct19.timeInMillis)
        val infoC_oct19 = createBalanceInfo(cardC, calOct19.timeInMillis)

        val sortedOct19 = InterestFreeEngine.sortCards(listOf(infoC_oct19, infoA_oct19), CardSortOption.LONGEST_GRACE_PERIOD)
        assertEquals("On Oct 19, Card A must be #1", "card-A", sortedOct19[0].card.id)

        // Time advances to Oct 21, 2026 (Card C's statement closed yesterday on Oct 20!)
        val calOct21 = Calendar.getInstance(tz).apply { set(2026, Calendar.OCTOBER, 21, 12, 0, 0) }
        val infoA_oct21 = createBalanceInfo(cardA, calOct21.timeInMillis)
        val infoC_oct21 = createBalanceInfo(cardC, calOct21.timeInMillis)

        // Now Card C's statement generated most recently (Oct 20)! It must dynamically become #1!
        val sortedOct21 = InterestFreeEngine.sortCards(listOf(infoA_oct21, infoC_oct21), CardSortOption.LONGEST_GRACE_PERIOD)
        assertEquals("On Oct 21, Card C must automatically become #1 spend pick", "card-C", sortedOct21[0].card.id)
        assertTrue("Card C has ~49+ days on Oct 21", sortedOct21[0].billingCycleInfo.estimatedInterestFreeDaysRemaining >= 49)
    }

    @Test
    fun `overdue card is demoted to bottom of spending order with 0 grace days`() {
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }
        val currentTime = cal.timeInMillis

        val cardGood = createCard("card-good", "Good Card", statementDay = 20) // ~21 days grace
        val cardOverdue = createCard("card-overdue", "Overdue Card", statementDay = 18) // would have 50d, but overdue!

        val infoGood = createBalanceInfo(cardGood, currentTime, isOverdue = false)
        val infoOverdue = createBalanceInfo(cardOverdue, currentTime, isOverdue = true)

        assertEquals("Overdue card loses grace period", 0, infoOverdue.billingCycleInfo.estimatedInterestFreeDaysRemaining)

        val sorted = InterestFreeEngine.sortCards(listOf(infoOverdue, infoGood), CardSortOption.LONGEST_GRACE_PERIOD)
        assertEquals("Non-overdue card must come first", "card-good", sorted[0].card.id)
        assertEquals("Overdue card must be demoted to bottom", "card-overdue", sorted[1].card.id)
    }

    @Test
    fun `tie breaker prioritizes card with higher available credit and lower utilization`() {
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }
        val currentTime = cal.timeInMillis

        // Both cards have statement on the 18th
        val card1 = createCard("card-1", "Card 1 High Limit", statementDay = 18, creditLimitMinor = 200_000_00L)
        val card2 = createCard("card-2", "Card 2 Lower Limit", statementDay = 18, creditLimitMinor = 50_000_00L)

        val info1 = createBalanceInfo(card1, currentTime, availableCreditMinor = 180_000_00L, utilization = 10.0f)
        val info2 = createBalanceInfo(card2, currentTime, availableCreditMinor = 20_000_00L, utilization = 60.0f)

        val sorted = InterestFreeEngine.sortCards(listOf(info2, info1), CardSortOption.LONGEST_GRACE_PERIOD)
        assertEquals("Card with higher available credit and lower utilization must win tie", "card-1", sorted[0].card.id)
    }
}
