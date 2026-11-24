package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine
import com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.Statement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SpendOptimizerAndReconciliationTest {

    private val zoneId = ZoneId.of("Asia/Kolkata")

    // Reference Date: 21 October 2026
    private val oct21_2026 = LocalDate.of(2026, 10, 21)
    private val oct21_2026_ms = BillingCycleEngine.toStartOfDayMillis(oct21_2026, zoneId)

    // Tomorrow: 22 October 2026
    private val oct22_2026 = LocalDate.of(2026, 10, 22)
    private val oct22_2026_ms = BillingCycleEngine.toStartOfDayMillis(oct22_2026, zoneId)

    // 10 Authoritative Master Cards
    private val masterCards = listOf(
        CreditCard(
            id = "card_slice_9744",
            nickname = "Slice Super Card",
            bankName = "Slice",
            network = CardNetwork.RUPAY,
            cardType = "Credit Card",
            lastFourDigits = "9744",
            creditLimitMinor = 24800000L, // ₹2,48,000
            statementDayOfMonth = 31, // Last calendar day of month
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 15
        ),
        CreditCard(
            id = "card_rbl_2753",
            nickname = "RBL Bank",
            bankName = "RBL Bank",
            network = CardNetwork.MASTERCARD,
            cardType = "Credit Card",
            lastFourDigits = "2753",
            creditLimitMinor = 3800000L, // ₹38,000
            statementDayOfMonth = 12,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_hdfc_2502",
            nickname = "HDFC Bank",
            bankName = "HDFC Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "2502",
            creditLimitMinor = 7900000L, // ₹79,000
            statementDayOfMonth = 15,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_aubank_4621",
            nickname = "AU Small Finance Bank",
            bankName = "AU Small Finance Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "4621",
            creditLimitMinor = 5500000L, // ₹55,000
            statementDayOfMonth = 15,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_bob_0551",
            nickname = "Bank of Baroda",
            bankName = "BOBCARD",
            network = CardNetwork.RUPAY,
            cardType = "Credit Card",
            lastFourDigits = "0551",
            creditLimitMinor = 5000000L, // ₹50,000
            statementDayOfMonth = 16,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_bdn_8930",
            nickname = "Bandhan Bank",
            bankName = "Bandhan Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "8930",
            creditLimitMinor = 20000000L, // ₹2,00,000
            statementDayOfMonth = 18,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_idfc_3796",
            nickname = "IDFC FIRST Bank",
            bankName = "IDFC FIRST Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "3796",
            creditLimitMinor = 11500000L, // ₹1,15,000
            statementDayOfMonth = 19,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_fed_0628",
            nickname = "Federal Bank",
            bankName = "Federal Bank",
            network = CardNetwork.RUPAY,
            cardType = "Credit Card",
            lastFourDigits = "0628",
            creditLimitMinor = 8600000L, // ₹86,000
            statementDayOfMonth = 21,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_sbi_5072",
            nickname = "SBI Bank",
            bankName = "SBI Card",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "5072",
            creditLimitMinor = 3200000L, // ₹32,000
            statementDayOfMonth = 25,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "fd91745b-fef2-45ed-8799-cf323c3d97a0",
            nickname = "ICICI Bank",
            bankName = "ICICI Bank",
            network = CardNetwork.RUPAY,
            cardType = "Credit Card",
            lastFourDigits = "8007",
            creditLimitMinor = 7500000L, // ₹75,000
            statementDayOfMonth = 28,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_icici_3004",
            nickname = "ICICI Bank Visa",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "3004",
            creditLimitMinor = 7500000L, // ₹75,000
            statementDayOfMonth = 28,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_icici_7004",
            nickname = "ICICI Bank Visa",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "7004",
            creditLimitMinor = 7500000L, // ₹75,000
            statementDayOfMonth = 28,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        )
    )

    private fun createCardBalanceInfo(
        card: CreditCard,
        unbilledMinor: Long = 0L,
        billedMinor: Long = 0L,
        overdueMinor: Long = 0L,
        isOverdue: Boolean = false
    ): CardBalanceInfo {
        val used = unbilledMinor + billedMinor
        val available = (card.creditLimitMinor - used).coerceAtLeast(0L)
        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = emptyList(),
            currentTime = oct21_2026_ms,
            zoneId = zoneId
        ).copy(isOverdue = isOverdue)

        return CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = used,
            availableCreditMinor = available,
            creditUtilizationPercentage = if (card.creditLimitMinor > 0) (used.toFloat() / card.creditLimitMinor) * 100f else 0f,
            billedStatementBalanceMinor = billedMinor,
            unbilledTransactionsMinor = unbilledMinor,
            remainingStatementPayableMinor = billedMinor,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = cycleInfo,
            overdueBalanceMinor = overdueMinor
        )
    }

    @Test
    fun testSliceLastDayOfMonthResolution() {
        val slice = masterCards.first { it.id == "card_slice_9744" }
        assertEquals(31, slice.statementDayOfMonth)

        // February 2026 (non-leap year)
        val feb2026 = BillingCycleEngine.resolveStatementDate(2026, 2, slice.statementDayOfMonth, zoneId)
        assertEquals(LocalDate.of(2026, 2, 28), feb2026)

        // February 2028 (leap year)
        val feb2028 = BillingCycleEngine.resolveStatementDate(2028, 2, slice.statementDayOfMonth, zoneId)
        assertEquals(LocalDate.of(2028, 2, 29), feb2028)

        // April 2026 (30 days)
        val apr2026 = BillingCycleEngine.resolveStatementDate(2026, 4, slice.statementDayOfMonth, zoneId)
        assertEquals(LocalDate.of(2026, 4, 30), apr2026)

        // October 2026 (31 days)
        val oct2026 = BillingCycleEngine.resolveStatementDate(2026, 10, slice.statementDayOfMonth, zoneId)
        assertEquals(LocalDate.of(2026, 10, 31), oct2026)
    }

    @Test
    fun testBankOfBarodaEmiAmortization() {
        // Principal: 38,964.72, APR: 16%, Tenure: 18 months, 14 paid, 4 remaining
        val bobEmi = CreditCardEmi(
            id = "emi_bob_0551_pb",
            cardId = "card_bob_0551",
            merchantOrTitle = "POLICY BAZAAR INSURANCE",
            totalPrincipalMinor = 3896472L,
            tenureMonths = 18,
            annualInterestRate = 16.0f,
            processingFeeMinor = 0L,
            processingFeeGstMinor = 0L,
            monthlyInstallmentMinor = 244918L, // ₹2,449.18
            totalInterestMinor = 512052L,
            totalGstMinor = 0L,
            installmentsPaid = 14,
            startDate = 1755648000000L,
            nextDueDate = 1792195200000L,
            status = EmiStatus.ACTIVE,
            emiType = EmiType.STANDARD_INTEREST,
            notes = "PolicyBazaar EMI"
        )

        val remainingInstallments = bobEmi.tenureMonths - bobEmi.installmentsPaid
        assertEquals(4, remainingInstallments)

        val schedule = EmiAmortizationEngine.generateAmortizationSchedule(bobEmi)
        assertEquals(18, schedule.size)

        // 14 installments paid
        val paidList = schedule.take(14)
        assertTrue(paidList.all { it.isPaid })

        // 4 installments unpaid
        val remainingList = schedule.takeLast(4)
        assertFalse(remainingList.any { it.isPaid })

        // Verify remaining principal: ~₹9,478.73 (within 10 paise)
        val remainingPrincipalMinor = EmiAmortizationEngine.calculateRemainingPrincipalMinor(bobEmi)
        assertEquals(9478.73, remainingPrincipalMinor / 100.0, 0.10)

        // Verify total monthly installment amount matches ₹2,449.18
    }

    @Test
    fun testIciciPolicybazaarEmiAmortization() {
        // Principal: 39,827.87, APR: 16%, Tenure: 18 months, 14 paid, 4 remaining
        val iciciEmi = CreditCardEmi(
            id = "emi_icici_3004_pb",
            cardId = "card_icici_3004",
            merchantOrTitle = "Policybazaar Insurance",
            totalPrincipalMinor = 3982787L,
            tenureMonths = 18,
            annualInterestRate = 16.0f,
            processingFeeMinor = 0L,
            processingFeeGstMinor = 0L,
            monthlyInstallmentMinor = 250344L, // ₹2,503.44
            totalInterestMinor = 523401L,
            totalGstMinor = 0L,
            installmentsPaid = 14,
            startDate = 1755648000000L,
            nextDueDate = 1793232000000L,
            status = EmiStatus.ACTIVE,
            emiType = EmiType.STANDARD_INTEREST,
            notes = "Policybazaar Insurance EMI"
        )

        val remainingInstallments = iciciEmi.tenureMonths - iciciEmi.installmentsPaid
        assertEquals(4, remainingInstallments)

        val schedule = EmiAmortizationEngine.generateAmortizationSchedule(iciciEmi)
        assertEquals(18, schedule.size)

        // 14 installments paid
        val paidList = schedule.take(14)
        assertTrue(paidList.all { it.isPaid })

        // 4 installments unpaid
        val remainingList = schedule.takeLast(4)
        assertFalse(remainingList.any { it.isPaid })

        // Verify remaining principal: ~₹9,688.66 (within 10 paise)
        val remainingPrincipalMinor = EmiAmortizationEngine.calculateRemainingPrincipalMinor(iciciEmi)
        assertEquals(9688.66, remainingPrincipalMinor / 100.0, 0.10)

        // Verify monthly installment matches ₹2,503.44
        assertEquals(250344L, iciciEmi.monthlyInstallmentMinor)
    }

    @Test
    fun testBandhanOverduePenaltyAndWarning() {
        val bdn = masterCards.first { it.id == "card_bdn_8930" }
        // Bandhan has ₹10,000 spending with ₹3,000 overdue
        val bdnInfo = createCardBalanceInfo(
            card = bdn,
            unbilledMinor = 1000000L,
            billedMinor = 300000L,
            overdueMinor = 300000L,
            isOverdue = true
        )

        val rec = SpendOptimizerEngine.evaluateCardForDate(
            cardInfo = bdnInfo,
            purchaseDateMs = oct21_2026_ms,
            zoneId = zoneId
        )

        assertTrue(rec.isOverdue)
        assertEquals(300000L, rec.overdueAmountMinor)
        assertFalse(rec.isTopRecommended)
        assertTrue(rec.warnings.any { it.contains("OVERDUE") })
        assertTrue(rec.recommendationScore < -50000)
    }

    private val masterOctStatements = listOf(
        Statement(
            id = "stmt_idfc_oct19",
            cardId = "card_idfc_3796",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 19), zoneId),
            statementClosingBalanceMinor = 100000L,
            minimumAmountDueMinor = 5000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 8), zoneId),
            isSettled = true,
            isReopened = false
        ),
        Statement(
            id = "stmt_fed_oct21",
            cardId = "card_fed_0628",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 21), zoneId),
            statementClosingBalanceMinor = 1200000L,
            minimumAmountDueMinor = 60000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 10), zoneId),
            isSettled = false,
            isReopened = false
        )
    )

    @Test
    fun testTodayOctober21_2026_TopCardIsIDFC() {
        // On 21 Oct 2026:
        // IDFC (stmt day 19) cutoff has passed on 19 Oct with confirmed statement -> 49 days grace to ~9 Dec!
        // Bandhan (stmt day 18) cutoff passed, but is OVERDUE -> penalized!
        // Federal Bank (stmt day 21) statement cuts TODAY (21 Oct).
        val cardInfos = masterCards.map { card ->
            when (card.id) {
                "card_bdn_8930" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 300000L, overdueMinor = 300000L, isOverdue = true)
                "card_slice_9744" -> createCardBalanceInfo(card, unbilledMinor = 9972805L)
                else -> createCardBalanceInfo(card, unbilledMinor = 1000000L)
            }
        }

        val stmtsOn21Oct = masterOctStatements.filter { it.cardId == "card_idfc_3796" }

        val recs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = cardInfos,
            purchaseDateMs = oct21_2026_ms,
            existingStatements = stmtsOn21Oct,
            zoneId = zoneId
        )

        val topCard = recs.first()
        assertEquals("card_idfc_3796", topCard.card.id)
        assertEquals("3796", topCard.card.lastFourDigits)
        assertTrue(topCard.isNextCycle)
        assertTrue(topCard.totalInterestFreeDays >= 49)

        // Bandhan must be at the very bottom due to overdue balance
        val lastCard = recs.last()
        assertEquals("card_bdn_8930", lastCard.card.id)
        assertTrue(lastCard.isOverdue)
    }

    @Test
    fun testTomorrowOctober22_2026_TopCardIsFederal() {
        // On 22 Oct 2026:
        // Federal Bank (stmt day 21) cycle closed yesterday (21 Oct) with confirmed statement.
        // Purchases on 22 Oct fall into the next cycle closing on 21 Nov 2026, due 11 Dec 2026 -> 50 days grace!
        val cardInfos = masterCards.map { card ->
            when (card.id) {
                "card_bdn_8930" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 300000L, overdueMinor = 300000L, isOverdue = true)
                "card_slice_9744" -> createCardBalanceInfo(card, unbilledMinor = 9972805L)
                else -> createCardBalanceInfo(card, unbilledMinor = 1000000L)
            }
        }

        val recs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = cardInfos,
            purchaseDateMs = oct22_2026_ms,
            existingStatements = masterOctStatements,
            zoneId = zoneId
        )

        val topCard = recs.first()
        assertEquals("card_fed_0628", topCard.card.id)
        assertEquals("0628", topCard.card.lastFourDigits)
        assertTrue(topCard.isNextCycle)
        assertTrue(topCard.totalInterestFreeDays >= 50)
    }

    @Test
    fun testSevenDayForecastDeterminism() {
        val cardInfos = masterCards.map { card ->
            if (card.id == "card_bdn_8930") {
                createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 300000L, overdueMinor = 300000L, isOverdue = true)
            } else {
                createCardBalanceInfo(card, unbilledMinor = 1000000L)
            }
        }

        val forecast = SpendOptimizerEngine.getSevenDayForecast(
            cardInfos = cardInfos,
            startDate = oct21_2026,
            existingStatements = masterOctStatements,
            zoneId = zoneId
        )

        assertEquals(7, forecast.size)
        // Day 1 (21 Oct): IDFC
        assertEquals("card_idfc_3796", forecast[oct21_2026]?.first()?.card?.id)
        // Day 2 (22 Oct): Federal
        assertEquals("card_fed_0628", forecast[oct22_2026]?.first()?.card?.id)
    }

    @Test
    fun testSingleCanonicalStatementPerBillingCycle() {
        val card = masterCards.first { it.id == "card_bob_0551" }
        val octStmtDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 16), zoneId)

        // Existing statement in database
        val existingStmt = Statement(
            id = "stmt_5855_7",
            cardId = card.id,
            statementDate = octStmtDate,
            statementClosingBalanceMinor = 244918L,
            minimumAmountDueMinor = 12245L,
            paymentDueDate = octStmtDate + (20L * 86400000L),
            isSettled = true,
            isReopened = false
        )

        // Re-running statement generation for the same cycle
        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = octStmtDate,
            existingStatements = listOf(existingStmt)
        )

        // Must retain the same canonical statement ID, not generate a new UUID
        assertEquals("stmt_5855_7", genResult.statement.id)
        assertEquals(card.id, genResult.statement.cardId)
    }

    @Test
    fun testFederalBankCutoffAndStatementGenerationOnOct22_2026() {
        val fedCard = masterCards.first { it.id == "card_fed_0628" }
        assertEquals(21, fedCard.statementDayOfMonth)
        assertEquals(20, fedCard.dueDateDaysAfterStatement)

        // Previous September statement
        val sepStmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 9, 21), zoneId)
        val sepStmt = Statement(
            id = "stmt_fed_sep",
            cardId = fedCard.id,
            statementDate = sepStmtDate,
            statementClosingBalanceMinor = 2500000L,
            minimumAmountDueMinor = 125000L,
            paymentDueDate = BillingCycleEngine.calculatePaymentDueDate(fedCard, sepStmtDate),
            isSettled = true
        )

        // 5 Unbilled Transactions in the Oct cycle (Total Rs. 10,000)
        val txDates = listOf(
            LocalDate.of(2026, 9, 25),
            LocalDate.of(2026, 9, 26),
            LocalDate.of(2026, 9, 27),
            LocalDate.of(2026, 10, 5),
            LocalDate.of(2026, 10, 6)
        )
        val txs = txDates.mapIndexed { idx, d ->
            val ms = BillingCycleEngine.toStartOfDayMillis(d, zoneId) + 3600000L
            com.creditcardmanager.app.domain.model.Transaction(
                id = "tx_fed_$idx",
                cardId = fedCard.id,
                description = "Purchase $idx",
                amountMinor = 200000L, // Rs. 2,000
                transactionDate = ms,
                statementId = null
            )
        }

        // On Oct 22 (today), statement cutoff for Oct 21 has elapsed!
        val oct21Date = LocalDate.of(2026, 10, 21)
        val oct21CutoffMs = BillingCycleEngine.toEndOfDayMillis(oct21Date, zoneId)
        val oct22_0003_ms = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 22), zoneId) + 180000L // 00:03 AM

        assertTrue("Cutoff must have elapsed on Oct 22 00:03 AM", 
            BillingCycleStatementEngine.isCutoffElapsed(oct21CutoffMs, oct22_0003_ms, zoneId))

        // Generating statement for Oct 21 cutoff
        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = fedCard,
            statementDate = oct21CutoffMs,
            existingStatements = listOf(sepStmt),
            transactions = txs
        )

        assertEquals("Federal Bank statement closing balance should be 10,000 INR", 1000000L, genResult.statement.statementClosingBalanceMinor)
        assertEquals(5, genResult.updatedTransactions.size)
        assertTrue(genResult.updatedTransactions.all { it.statementId == genResult.statement.id })

        val dueLocalDate = BillingCycleEngine.toLocalDate(genResult.statement.paymentDueDate, zoneId)
        assertEquals("Due date should be 10 Nov 2026 (20 days after 21 Oct)", LocalDate.of(2026, 11, 10), dueLocalDate)
    }

    @Test
    fun testAllTwelveCardsScheduleAndPreferredUseDates() {
        assertEquals(12, masterCards.size)

        // 1. Slice Super Card XX9744: last calendar day of each month -> 1st of following month
        val slice = masterCards.first { it.id == "card_slice_9744" }
        assertEquals("9744", slice.lastFourDigits)
        val sliceOctStmt = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(slice, 2026, 10, zoneId)
        val sliceOctPref = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(slice, 2026, 10, zoneId)
        assertEquals(LocalDate.of(2026, 10, 31), sliceOctStmt)
        assertEquals(LocalDate.of(2026, 11, 1), sliceOctPref)

        // 2. RBL Bank XX2753: 12th -> 13th
        val rbl = masterCards.first { it.id == "card_rbl_2753" }
        assertEquals("2753", rbl.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 12), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(rbl, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 13), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(rbl, 2026, 10, zoneId))

        // 3. HDFC Bank XX2502: 15th -> 16th
        val hdfc = masterCards.first { it.id == "card_hdfc_2502" }
        assertEquals("2502", hdfc.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 15), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(hdfc, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 16), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(hdfc, 2026, 10, zoneId))

        // 4. AU Small Finance Bank XX4621: 15th -> 16th
        val au = masterCards.first { it.id == "card_aubank_4621" }
        assertEquals("4621", au.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 15), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(au, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 16), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(au, 2026, 10, zoneId))

        // 5. Bank of Baroda XX0551: 16th -> 17th
        val bob = masterCards.first { it.id == "card_bob_0551" }
        assertEquals("0551", bob.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 16), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(bob, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 17), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(bob, 2026, 10, zoneId))

        // 6. Bandhan Bank XX8930: 18th -> 19th
        val bdn = masterCards.first { it.id == "card_bdn_8930" }
        assertEquals("8930", bdn.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 18), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(bdn, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 19), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(bdn, 2026, 10, zoneId))

        // 7. IDFC FIRST Bank XX3796: 19th -> 20th
        val idfc = masterCards.first { it.id == "card_idfc_3796" }
        assertEquals("3796", idfc.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 19), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(idfc, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 20), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(idfc, 2026, 10, zoneId))

        // 8. Federal Bank XX0628: 21st -> 22nd
        val fed = masterCards.first { it.id == "card_fed_0628" }
        assertEquals("0628", fed.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 21), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(fed, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 22), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(fed, 2026, 10, zoneId))

        // 9. SBI Bank XX5072: 25th -> 26th
        val sbi = masterCards.first { it.id == "card_sbi_5072" }
        assertEquals("5072", sbi.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 25), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(sbi, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 26), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(sbi, 2026, 10, zoneId))

        // 10. ICICI Bank XX8007: 28th -> 29th
        val icici8007 = masterCards.first { it.lastFourDigits == "8007" }
        assertEquals("8007", icici8007.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 28), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(icici8007, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 29), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(icici8007, 2026, 10, zoneId))

        // 11. ICICI Bank Visa XX3004: 28th -> 29th
        val icici3004 = masterCards.first { it.id == "card_icici_3004" }
        assertEquals("3004", icici3004.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 28), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(icici3004, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 29), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(icici3004, 2026, 10, zoneId))

        // 12. ICICI Bank Visa XX7004: 28th -> 29th
        val icici7004 = masterCards.first { it.id == "card_icici_7004" }
        assertEquals("7004", icici7004.lastFourDigits)
        assertEquals(LocalDate.of(2026, 10, 28), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(icici7004, 2026, 10, zoneId))
        assertEquals(LocalDate.of(2026, 10, 29), com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(icici7004, 2026, 10, zoneId))
    }

    @Test
    fun testCurrentDateOctober22_2026_FederalBankIsDefinitiveBestCardToUse() {
        // Authoritative test for current date: 22 October 2026
        // Federal Bank (statement date 21 Oct) closed yesterday with statement generated.
        // Today (22 Oct) is the exact preferred-use date (Day 1 of new cycle).
        val fedStmtOct21 = Statement(
            id = "stmt_fed_oct21",
            cardId = "card_fed_0628",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 21), zoneId),
            statementClosingBalanceMinor = 1200000L, // ₹12,000.00
            minimumAmountDueMinor = 60000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 10), zoneId),
            isSettled = false,
            isReopened = false
        )

        val bobStmtOct16 = Statement(
            id = "stmt_bob_oct16",
            cardId = "card_bob_0551",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 16), zoneId),
            statementClosingBalanceMinor = 244918L,
            minimumAmountDueMinor = 12245L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 5), zoneId),
            isSettled = true,
            isReopened = false
        )

        val hdfcStmtOct15 = Statement(
            id = "stmt_hdfc_oct15",
            cardId = "card_hdfc_2502",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 15), zoneId),
            statementClosingBalanceMinor = 30000L,
            minimumAmountDueMinor = 1500L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 4), zoneId),
            isSettled = true,
            isReopened = false
        )

        val bandhanStmtOct18 = Statement(
            id = "stmt_bdn_oct18",
            cardId = "card_bdn_8930",
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 18), zoneId),
            statementClosingBalanceMinor = 300000L,
            minimumAmountDueMinor = 15000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 7), zoneId),
            isSettled = false,
            isReopened = false
        )

        val statements = listOf(fedStmtOct21, bobStmtOct16, hdfcStmtOct15, bandhanStmtOct18)

        val cardInfos = masterCards.map { card ->
            when (card.id) {
                "card_fed_0628" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 1200000L, overdueMinor = 0L, isOverdue = false)
                "card_bdn_8930" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 300000L, overdueMinor = 300000L, isOverdue = true)
                "card_slice_9744" -> createCardBalanceInfo(card, unbilledMinor = 9972805L)
                else -> createCardBalanceInfo(card, unbilledMinor = 1000000L)
            }
        }

        val recs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = cardInfos,
            purchaseDateMs = oct22_2026_ms,
            existingStatements = statements,
            zoneId = zoneId
        )

        val topCard = recs.first()
        // 1. Verify Federal Bank is #1 Best to Use
        assertEquals("Federal Bank XX0628 must be #1 Best Card to Use on 22 Oct 2026", "card_fed_0628", topCard.card.id)
        assertEquals("0628", topCard.card.lastFourDigits)
        assertEquals("Federal Bank", topCard.card.nickname)
        assertEquals(1, topCard.ranking)
        assertTrue("isTopRecommended must be true", topCard.isTopRecommended)
        assertFalse("isAlternativeBest must be false for single best card", topCard.isAlternativeBest)
        assertTrue("isPreferredUseDate must be true on Day 1 after statement", topCard.isPreferredUseDate)
        assertTrue("isNextCycle must be true", topCard.isNextCycle)
        assertFalse("isAwaitingConfirmation must be false", topCard.isAwaitingConfirmation)

        // 2. Verify all 6 required display fields:
        // - Card Name
        assertEquals("Federal Bank", topCard.card.nickname)
        // - Masked identifier
        assertEquals("0628", topCard.card.lastFourDigits)
        // - Statement Date
        assertEquals(LocalDate.of(2026, 10, 21), topCard.configuredStatementDate)
        // - Next-Cycle Start Date
        assertEquals(LocalDate.of(2026, 10, 22), topCard.cycleStartDate)
        // - Available Credit: ₹86,000 limit - ₹12,000 billed - ₹10,000 unbilled = ₹64,000
        assertEquals(6400000L, topCard.availableCreditMinor)
        // - Concise Reason
        assertTrue(topCard.recommendationReason.contains("Preferred day to use"))
        assertTrue(topCard.recommendationReason.contains("Day 1 of new cycle post-statement"))
        assertTrue(topCard.recommendationReason.contains("21 Nov 2026"))
        assertTrue(topCard.recommendationReason.contains("Est. payment due"))

        // Status title
        assertEquals("Best Card for Today • Preferred Today", topCard.recommendationStatusTitle)
    }

    @Test
    fun testAwaitingStatementConfirmationWhenCutoffUnconfirmed() {
        // Statement date has passed (e.g. RBL statement date 12 Oct), but NO statement exists in statements list
        val rbl = masterCards.first { it.id == "card_rbl_2753" }
        val rblInfo = createCardBalanceInfo(rbl, unbilledMinor = 500000L, billedMinor = 0L)

        // Existing statements list contains other cards, but NONE for RBL
        val existingStatements = listOf(
            Statement(
                id = "stmt_other",
                cardId = "card_fed_0628",
                statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 21), zoneId),
                statementClosingBalanceMinor = 1200000L,
                minimumAmountDueMinor = 60000L,
                paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 10), zoneId),
                isSettled = false,
                isReopened = false
            )
        )

        // Evaluate on 13 Oct 2026 (day after statement cutoff)
        val oct13_ms = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 13), zoneId)
        val rec = SpendOptimizerEngine.evaluateCardForDate(
            cardInfo = rblInfo,
            purchaseDateMs = oct13_ms,
            existingStatements = existingStatements,
            zoneId = zoneId
        )

        // Verification per Requirement 2:
        assertTrue("Must be marked Awaiting statement confirmation", rec.isAwaitingConfirmation)
        assertFalse("Must NOT assert that new cycle has started", rec.isNextCycle)
        assertFalse("Must NOT be marked preferred use when unconfirmed", rec.isPreferredUseDate)
        assertEquals("Awaiting statement confirmation", rec.recommendationStatusTitle)
        assertTrue(rec.recommendationReason.startsWith("Awaiting statement confirmation"))
        assertTrue(rec.warnings.any { it.contains("AWAITING CONFIRMATION") })
    }

    @Test
    fun testEquallySuitableCardsShownAsAlternativesNotDefinitivelyBest() {
        // Both HDFC (15th) and AU Small Finance Bank (15th) have statement cutoffs on 15 Oct.
        // On 16 Oct 2026, both are on Day 1 of their new cycles with confirmed statements!
        val hdfc = masterCards.first { it.id == "card_hdfc_2502" }
        val au = masterCards.first { it.id == "card_aubank_4621" }

        val hdfcStmt = Statement(
            id = "stmt_hdfc_oct15",
            cardId = hdfc.id,
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 15), zoneId),
            statementClosingBalanceMinor = 100000L,
            minimumAmountDueMinor = 5000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 4), zoneId),
            isSettled = true,
            isReopened = false
        )

        val auStmt = Statement(
            id = "stmt_au_oct15",
            cardId = au.id,
            statementDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 15), zoneId),
            statementClosingBalanceMinor = 100000L,
            minimumAmountDueMinor = 5000L,
            paymentDueDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 11, 4), zoneId),
            isSettled = true,
            isReopened = false
        )

        val oct16_ms = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 16), zoneId)
        val hdfcInfo = createCardBalanceInfo(hdfc, unbilledMinor = 500000L)
        val auInfo = createCardBalanceInfo(au, unbilledMinor = 500000L)

        val recs = SpendOptimizerEngine.getRecommendationsForDate(
            cardInfos = listOf(hdfcInfo, auInfo),
            purchaseDateMs = oct16_ms,
            existingStatements = listOf(hdfcStmt, auStmt),
            zoneId = zoneId
        )

        assertEquals(2, recs.size)
        // Requirement 4: If multiple cards are equally suitable, show them as alternatives rather than claiming one is definitively the best
        assertTrue("HDFC should be designated as alternative best", recs[0].isAlternativeBest)
        assertTrue("AU Bank should be designated as alternative best", recs[1].isAlternativeBest)
        assertFalse("HDFC should not claim definitive best", recs[0].isTopRecommended)
        assertFalse("AU Bank should not claim definitive best", recs[1].isTopRecommended)
        assertEquals("Top Alternative", recs[0].recommendationStatusTitle)
        assertEquals("Top Alternative", recs[1].recommendationStatusTitle)
    }

    @Test
    fun testSliceMonthEndLeapYearAndYearTransition() {
        val slice = masterCards.first { it.id == "card_slice_9744" }

        // February 2026 (non-leap year): 28 Feb -> 1 Mar
        val feb2026Stmt = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(slice, 2026, 2, zoneId)
        val feb2026Pref = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(slice, 2026, 2, zoneId)
        assertEquals(LocalDate.of(2026, 2, 28), feb2026Stmt)
        assertEquals(LocalDate.of(2026, 3, 1), feb2026Pref)

        // February 2028 (leap year): 29 Feb -> 1 Mar
        val feb2028Stmt = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(slice, 2028, 2, zoneId)
        val feb2028Pref = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(slice, 2028, 2, zoneId)
        assertEquals(LocalDate.of(2028, 2, 29), feb2028Stmt)
        assertEquals(LocalDate.of(2028, 3, 1), feb2028Pref)

        // April 2026 (30 days): 30 Apr -> 1 May
        val apr2026Stmt = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(slice, 2026, 4, zoneId)
        val apr2026Pref = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(slice, 2026, 4, zoneId)
        assertEquals(LocalDate.of(2026, 4, 30), apr2026Stmt)
        assertEquals(LocalDate.of(2026, 5, 1), apr2026Pref)

        // December 2026 (Year transition): 31 Dec 2026 -> 1 Jan 2027
        val dec2026Stmt = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolveConfiguredStatementDate(slice, 2026, 12, zoneId)
        val dec2026Pref = com.creditcardmanager.app.domain.calculation.CardBillingSchedule.resolvePreferredUseDate(slice, 2026, 12, zoneId)
        assertEquals(LocalDate.of(2026, 12, 31), dec2026Stmt)
        assertEquals(LocalDate.of(2027, 1, 1), dec2026Pref)
    }

    @Test
    fun testAuthoritativePortfolioBillingAndUtilizationReconciliation() {
        // Authoritative 12 cards portfolio as of 22 October 2026:
        val cardInfos = masterCards.map { card ->
            when (card.id) {
                "card_slice_9744" -> createCardBalanceInfo(card, unbilledMinor = 9972805L, billedMinor = 0L)
                "card_rbl_2753" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 0L)
                "card_hdfc_2502" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 0L)
                "card_aubank_4621" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 0L)
                "card_bob_0551" -> {
                    // Unbilled = Swipes (10,000) + EMI Monthly Installment (2,449.18) = 12,449.18
                    // Limit Utilized = Swipes (10,000) + EMI Remaining Principal (9,478.68) = 19,478.68
                    val used = 1947868L
                    val avail = card.creditLimitMinor - used
                    createCardBalanceInfo(card, unbilledMinor = 1244918L, billedMinor = 0L).copy(
                        availableCreditMinor = avail,
                        totalUsedCreditMinor = used,
                        monthlyEmiCommitmentMinor = 244918L,
                        remainingEmiPrincipalMinor = 947868L
                    )
                }
                "card_bdn_8930" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 300000L) // Billed 3k, Unbilled 10k
                "card_idfc_3796" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 0L)
                "card_fed_0628" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 1200000L) // Billed 12k, Unbilled 10k
                "card_sbi_5072" -> createCardBalanceInfo(card, unbilledMinor = 1000000L, billedMinor = 0L)
                "fd91745b-fef2-45ed-8799-cf323c3d97a0" -> createCardBalanceInfo(card, unbilledMinor = 221800L, billedMinor = 0L) // ICICI 8007
                "card_icici_3004" -> {
                    // Unbilled = EMI Monthly Installment (2,503.44)
                    // Limit Utilized = EMI Remaining Principal (9,688.66)
                    val used = 968866L
                    val avail = card.creditLimitMinor - used
                    createCardBalanceInfo(card, unbilledMinor = 250344L, billedMinor = 0L).copy(
                        availableCreditMinor = avail,
                        totalUsedCreditMinor = used,
                        monthlyEmiCommitmentMinor = 250344L,
                        remainingEmiPrincipalMinor = 968866L
                    )
                }
                "card_icici_7004" -> createCardBalanceInfo(card, unbilledMinor = 314582L, billedMinor = 0L)
                else -> createCardBalanceInfo(card)
            }
        }

        val portfolio = com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine.buildPortfolioSummary(cardInfos)

        // 1. Total Credit Limit: ₹11,28,000.00
        assertEquals(112800000L, portfolio.totalCreditLimitMinor)

        // 2. Total Billed Outstanding: ₹15,000.00 (Federal ₹12k + Bandhan ₹3k)
        assertEquals(1500000L, portfolio.totalBilledStatementBalanceMinor)

        // 3. Total Unbilled Spending: ₹1,90,044.49 (Swipes ₹1,85,091.87 + EMI Installments ₹4,952.62)
        assertEquals(19004449L, portfolio.totalUnbilledTransactionsMinor)

        // 4. Total Remaining EMI Principal: ₹19,167.34 (BOB ₹9,478.68 + ICICI ₹9,688.66)
        assertEquals(1916734L, portfolio.totalRemainingEmiPrincipalMinor)

        // 5. Total Outstanding / Used Credit: ₹2,19,259.21
        assertEquals(21925921L, portfolio.totalEstimatedOutstandingMinor)

        // 6. Available Credit Limit: ₹9,08,740.79
        assertEquals(90874079L, portfolio.totalAvailableCreditMinor)

        // 7. Invariant: Total Outstanding + Available Credit = Total Credit Limit
        assertEquals(portfolio.totalCreditLimitMinor, portfolio.totalEstimatedOutstandingMinor + portfolio.totalAvailableCreditMinor)

        // 8. Overall Credit Utilization: 19.4%
        assertEquals(19.44f, portfolio.overallCreditUtilization, 0.05f)
    }
}



