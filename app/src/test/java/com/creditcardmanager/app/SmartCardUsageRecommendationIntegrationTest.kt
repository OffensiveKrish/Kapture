package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CardSortOption
import com.creditcardmanager.app.domain.calculation.CardSpendFilter
import com.creditcardmanager.app.domain.calculation.InterestFreeEngine
import com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Statement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * End-to-end integration tests for smart card usage recommendations,
 * interest-free grace periods, daily dynamic updates, and filter behavior.
 */
class SmartCardUsageRecommendationIntegrationTest {

    private val zoneId = ZoneId.of("Asia/Kolkata")
    private val oct21_2026 = LocalDate.of(2026, 10, 21)
    private val oct21_2026_ms = BillingCycleEngine.toStartOfDayMillis(oct21_2026, zoneId)

    // Master Cards representing real portfolio
    private val federalCard = CreditCard(
        id = "card_fed_0628",
        nickname = "Federal Bank Celesta",
        bankName = "Federal Bank",
        network = CardNetwork.RUPAY,
        cardType = "Credit Card",
        lastFourDigits = "0628",
        creditLimitMinor = 8600000L, // ₹86,000
        statementDayOfMonth = 21,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val bandhanCard = CreditCard(
        id = "card_bdn_8930",
        nickname = "Bandhan Bank",
        bankName = "Bandhan Bank",
        network = CardNetwork.VISA,
        cardType = "Credit Card",
        lastFourDigits = "8930",
        creditLimitMinor = 20000000L,
        statementDayOfMonth = 18,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val bobCard = CreditCard(
        id = "card_bob_0551",
        nickname = "BOB Premier",
        bankName = "BOBCARD",
        network = CardNetwork.RUPAY,
        cardType = "Credit Card",
        lastFourDigits = "0551",
        creditLimitMinor = 5000000L,
        statementDayOfMonth = 16,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val hdfcCard = CreditCard(
        id = "card_hdfc_2502",
        nickname = "HDFC Regalia",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        cardType = "Credit Card",
        lastFourDigits = "2502",
        creditLimitMinor = 7900000L,
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val sliceCard = CreditCard(
        id = "card_slice_9744",
        nickname = "Slice Super Card",
        bankName = "Slice",
        network = CardNetwork.RUPAY,
        cardType = "Credit Card",
        lastFourDigits = "9744",
        creditLimitMinor = 24800000L,
        statementDayOfMonth = 31,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val kotakCard = CreditCard(
        id = "card_kotak_4112",
        nickname = "Kotak League",
        bankName = "Kotak Mahindra Bank",
        network = CardNetwork.VISA,
        cardType = "Credit Card",
        lastFourDigits = "4112",
        creditLimitMinor = 6500000L,
        statementDayOfMonth = 24,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private fun createStatement(card: CreditCard, date: LocalDate, balanceMinor: Long, isSettled: Boolean): Statement {
        val dateMs = BillingCycleEngine.toStartOfDayMillis(date, zoneId)
        val dueMs = dateMs + (card.dueDateDaysAfterStatement * 86400000L)
        return Statement(
            id = "stmt_${card.id}_${date.year}_${date.monthValue}",
            cardId = card.id,
            statementDate = dateMs,
            statementClosingBalanceMinor = balanceMinor,
            minimumAmountDueMinor = (balanceMinor * 0.05).toLong(),
            paymentDueDate = dueMs,
            isSettled = isSettled,
            isReopened = false
        )
    }

    private fun buildCardBalanceInfo(card: CreditCard, statements: List<Statement>, isOverdue: Boolean = false): CardBalanceInfo {
        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = statements,
            currentTime = oct21_2026_ms,
            zoneId = zoneId
        )
        return CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = 100000L + (if (isOverdue) 500000L else 0L),
            availableCreditMinor = card.creditLimitMinor - 100000L - (if (isOverdue) 500000L else 0L),
            creditUtilizationPercentage = 5f,
            billedStatementBalanceMinor = if (isOverdue) 500000L else 0L,
            unbilledTransactionsMinor = 100000L,
            remainingStatementPayableMinor = if (isOverdue) 500000L else 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = cycleInfo,
            overdueBalanceMinor = if (isOverdue) 500000L else 0L
        )
    }

    @Test
    fun testFederalBankRecommendedOnOctober21WhenStatementGenerated() {
        // Federal Bank statement generated today (21 Oct 2026)
        val fedOctStmt = createStatement(federalCard, LocalDate.of(2026, 10, 21), 250000L, isSettled = false)
        val bandhanOctStmt = createStatement(bandhanCard, LocalDate.of(2026, 10, 18), 300000L, isSettled = false)
        val bobOctStmt = createStatement(bobCard, LocalDate.of(2026, 10, 16), 200000L, isSettled = false)
        val hdfcOctStmt = createStatement(hdfcCard, LocalDate.of(2026, 10, 15), 150000L, isSettled = false)

        val statements = listOf(fedOctStmt, bandhanOctStmt, bobOctStmt, hdfcOctStmt)

        // 1. Verify BillingCycleEngine interest-free days calculation
        val fedDays = BillingCycleEngine.estimateInterestFreeDays(
            card = federalCard,
            purchaseDateMs = oct21_2026_ms,
            hasOverdueBalance = false,
            existingStatements = statements,
            zoneId = zoneId
        )
        // 21 Oct to 11 Dec (21 Nov stmt + 20 grace days) = 51 calendar days
        assertEquals(51, fedDays)

        // 2. Verify BillingCycleInfo calculation
        val fedInfo = buildCardBalanceInfo(federalCard, statements)
        assertEquals(51, fedInfo.billingCycleInfo.estimatedInterestFreeDaysRemaining)

        // 3. Verify SpendOptimizerEngine recommendation
        val rec = SpendOptimizerEngine.evaluateCardForDate(
            cardInfo = fedInfo,
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        assertEquals(51, rec.totalInterestFreeDays)
        assertTrue(rec.isNextCycle)
        assertEquals(LocalDate.of(2026, 11, 21), rec.targetStatementDate)
        assertEquals(LocalDate.of(2026, 12, 11), rec.paymentDueDate)

        // 4. Verify ranking among all cards: Federal Bank should be #1!
        val bdnInfo = buildCardBalanceInfo(bandhanCard, statements)
        val bobInfo = buildCardBalanceInfo(bobCard, statements)
        val hdfcInfo = buildCardBalanceInfo(hdfcCard, statements)

        val allRecs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(fedInfo, bdnInfo, bobInfo, hdfcInfo),
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )

        assertEquals("Federal Bank should be #1 recommended on 21 Oct", federalCard.id, allRecs[0].card.id)
        assertTrue(allRecs[0].isTopRecommended)
        assertEquals(1, allRecs[0].ranking)
        assertEquals(51, allRecs[0].totalInterestFreeDays)

        assertEquals("Bandhan Bank should be #2", bandhanCard.id, allRecs[1].card.id)
        assertEquals(48, allRecs[1].totalInterestFreeDays)

        assertEquals("BOB should be #3", bobCard.id, allRecs[2].card.id)
        assertEquals(46, allRecs[2].totalInterestFreeDays)

        assertEquals("HDFC should be #4", hdfcCard.id, allRecs[3].card.id)
        assertEquals(45, allRecs[3].totalInterestFreeDays)
    }

    @Test
    fun testOverdueCardsPenalizedAndExcludedFromTopRecommendation() {
        // Slice card has an overdue statement (generated 30 Sep, due 20 Oct, unpaid as of 21 Oct)
        val sliceOverdueStmt = createStatement(sliceCard, LocalDate.of(2026, 9, 30), 9972805L, isSettled = false)
        val fedOctStmt = createStatement(federalCard, LocalDate.of(2026, 10, 21), 250000L, isSettled = false)

        val sliceInfo = buildCardBalanceInfo(sliceCard, listOf(sliceOverdueStmt), isOverdue = true)
        val fedInfo = buildCardBalanceInfo(federalCard, listOf(fedOctStmt), isOverdue = false)

        val recs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(sliceInfo, fedInfo),
            purchaseDateMs = oct21_2026_ms,
            existingStatements = listOf(sliceOverdueStmt, fedOctStmt),
            zoneId = zoneId
        )

        val topRec = recs.first()
        val sliceRec = recs.first { it.card.id == sliceCard.id }

        // Federal Bank must be top card
        assertEquals(federalCard.id, topRec.card.id)
        assertTrue(topRec.isTopRecommended)

        // Slice must be excluded from top recommendation and have 0 interest-free days
        assertFalse(sliceRec.isTopRecommended)
        assertTrue(sliceRec.isOverdue)
        assertEquals(0, sliceRec.totalInterestFreeDays)
        assertTrue(sliceRec.warnings.any { it.contains("OVERDUE") })
        assertTrue(sliceRec.recommendationScore < 0)
    }

    @Test
    fun testDynamicDailyUpdatePriorities() {
        val fedOctStmt = createStatement(federalCard, LocalDate.of(2026, 10, 21), 250000L, isSettled = false)
        val kotakOctStmt = createStatement(kotakCard, LocalDate.of(2026, 10, 24), 100000L, isSettled = false)
        val statements = listOf(fedOctStmt, kotakOctStmt)

        val fedInfo = buildCardBalanceInfo(federalCard, statements)
        val kotakInfo = buildCardBalanceInfo(kotakCard, statements)

        // On 21 Oct: Federal Bank offers 51 days, Kotak statement is 3 days away (due 13 Nov = 23 days)
        val recs21Oct = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(fedInfo, kotakInfo),
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        assertEquals(federalCard.id, recs21Oct.first().card.id)
        assertEquals(51, recs21Oct.first().totalInterestFreeDays)

        // On 22 Oct (Tomorrow): Federal Bank offers 50 days (due 11 Dec)
        val oct22_ms = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 22), zoneId)
        val recs22Oct = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(fedInfo, kotakInfo),
            purchaseDateMs = oct22_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        assertEquals(federalCard.id, recs22Oct.first().card.id)
        assertEquals(50, recs22Oct.first().totalInterestFreeDays)

        // On 24 Oct (Kotak statement generated): Kotak now rolls over to 24 Nov statement, due 14 Dec = 51 days!
        val oct24_ms = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 24), zoneId)
        val recs24Oct = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(fedInfo, kotakInfo),
            purchaseDateMs = oct24_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        assertEquals(kotakCard.id, recs24Oct.first().card.id)
        assertEquals(51, recs24Oct.first().totalInterestFreeDays)
    }

    @Test
    fun testFiltersPreserveRecommendationRankingOrder() {
        val fedOctStmt = createStatement(federalCard, LocalDate.of(2026, 10, 21), 250000L, isSettled = false)
        val bobOctStmt = createStatement(bobCard, LocalDate.of(2026, 10, 16), 200000L, isSettled = false)
        val hdfcOctStmt = createStatement(hdfcCard, LocalDate.of(2026, 10, 15), 150000L, isSettled = false)
        val sliceOverdueStmt = createStatement(sliceCard, LocalDate.of(2026, 9, 30), 9972805L, isSettled = false)

        val statements = listOf(fedOctStmt, bobOctStmt, hdfcOctStmt, sliceOverdueStmt)

        val fedInfo = buildCardBalanceInfo(federalCard, statements)
        val bobInfo = buildCardBalanceInfo(bobCard, statements)
        val hdfcInfo = buildCardBalanceInfo(hdfcCard, statements)
        val sliceInfo = buildCardBalanceInfo(sliceCard, statements, isOverdue = true)

        val allInfos = listOf(fedInfo, bobInfo, hdfcInfo, sliceInfo)

        // Filter by Bank = "BOBCARD"
        val bobFilter = CardSpendFilter(bankNameFilter = "BOBCARD")
        val allRecs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = allInfos,
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        val filteredBob = SpendOptimizerEngine.filterRecommendations(allRecs, bobFilter)
        assertEquals(1, filteredBob.size)
        assertEquals(bobCard.id, filteredBob.first().card.id)
        assertEquals(46, filteredBob.first().totalInterestFreeDays)

        // Filter by RuPay cards (Federal Bank, BOB, Slice)
        val rupayCards = allInfos.filter { it.card.network == CardNetwork.RUPAY }
        val rupayRecs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = rupayCards,
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        // Must maintain priority order: Federal Bank (51d) > BOB (46d) > Slice (0d, overdue)
        assertEquals(3, rupayRecs.size)
        assertEquals(federalCard.id, rupayRecs[0].card.id)
        assertEquals(bobCard.id, rupayRecs[1].card.id)
        assertEquals(sliceCard.id, rupayRecs[2].card.id)
    }

    @Test
    fun testInterestFreeEngineAndSpendOptimizerAlignment() {
        val fedOctStmt = createStatement(federalCard, LocalDate.of(2026, 10, 21), 250000L, isSettled = false)
        val bandhanOctStmt = createStatement(bandhanCard, LocalDate.of(2026, 10, 18), 300000L, isSettled = false)
        val statements = listOf(fedOctStmt, bandhanOctStmt)

        val fedInfo = buildCardBalanceInfo(federalCard, statements)
        val bdnInfo = buildCardBalanceInfo(bandhanCard, statements)

        // Both engines sort Federal Bank first with longest grace period
        val sortedByInterestFreeEngine = InterestFreeEngine.sortCards(
            listOf(bdnInfo, fedInfo),
            CardSortOption.LONGEST_GRACE_PERIOD
        )
        assertEquals(federalCard.id, sortedByInterestFreeEngine.first().card.id)

        val sortedBySpendOptimizer = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(bdnInfo, fedInfo),
            purchaseDateMs = oct21_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )
        assertEquals(federalCard.id, sortedBySpendOptimizer.first().card.id)
    }
}
