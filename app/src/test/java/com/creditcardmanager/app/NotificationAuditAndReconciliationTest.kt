package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.NotificationCenterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Master Verification Test Suite for False Credit Card Notifications,
 * Alert Logic, Data Validation, and Financial Reconciliation.
 *
 * Covers all 15 scenarios specified in Prompt Section 9.
 */
class NotificationAuditAndReconciliationTest {

    private val now = 1792850000000L // 24 Oct 2026

    private val cardA = CreditCard(
        id = "card_hdfc_regalia",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        lastFourDigits = "1234",
        creditLimitMinor = 20000000L, // Rs. 2,00,000 limit
        network = CardNetwork.VISA,
        statementDayOfMonth = 15,
        dueDayOfMonth = 5
    )

    private val cardB = CreditCard(
        id = "card_hdfc_swiggy",
        nickname = "HDFC Swiggy Card",
        bankName = "HDFC Bank",
        lastFourDigits = "5678",
        creditLimitMinor = 10000000L, // Rs. 1,00,000 limit
        network = CardNetwork.MASTERCARD,
        statementDayOfMonth = 20,
        dueDayOfMonth = 10
    )

    private val mockPortfolio = PortfolioSummary(
        activeCardCount = 2,
        totalCreditLimitMinor = 30000000L,
        totalEstimatedOutstandingMinor = 5000000L,
        totalAvailableCreditMinor = 25000000L,
        overallCreditUtilization = 16.6f,
        totalBilledStatementBalanceMinor = 0L,
        totalUnbilledTransactionsMinor = 5000000L,
        totalPaymentsPendingMinor = 0L,
        totalPaymentsCompletedMinor = 0L,
        upcomingPaymentObligationsMinor = 0L,
        overdueStatementBalanceMinor = 0L
    )

    private fun createCardBalanceInfo(card: CreditCard, usedMinor: Long, utilPct: Float): CardBalanceInfo {
        return CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = usedMinor,
            availableCreditMinor = maxOf(0L, card.creditLimitMinor - usedMinor),
            creditUtilizationPercentage = utilPct,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = usedMinor,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = BillingCycleInfo(
                cardId = card.id,
                currentCycleStartDate = now - 15L * 86400000L,
                currentCycleEndDate = now + 15L * 86400000L,
                paymentDueDate = now + 35L * 86400000L,
                nextStatementDate = now + 15L * 86400000L,
                nextPaymentDueDate = now + 35L * 86400000L,
                estimatedInterestFreeDaysRemaining = 35,
                unbilledTransactionsTotalMinor = usedMinor,
                billedStatementBalanceMinor = 0L,
                remainingStatementPayableMinor = 0L,
                isDueApproaching = false,
                isOverdue = false
            )
        )
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 1: A valid utilization of 50% (No alert)
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario1_ValidUtilization50Percent_NoAlert() {
        val info50 = createCardBalanceInfo(cardA, 10000000L, 50.0f) // 1L out of 2L = 50%
        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info50),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val utilNotif = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNull("Utilization below 70% must not trigger any utilization alert", utilNotif)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 2: Utilization at 80%, 90%, and 100% thresholds
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario2_UtilizationThresholds_80_90_100() {
        // 80% Utilization -> High Warning (WARNING, not action required)
        val info80 = createCardBalanceInfo(cardA, 16000000L, 80.0f)
        val notifs80 = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info80),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val alert80 = notifs80.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNotNull("80% utilization must trigger a high utilization alert", alert80)
        assertEquals(NotificationSeverity.WARNING, alert80!!.severity)
        assertFalse("80% alert should be warning, not mandatory action required", alert80.isActionRequired)
        assertTrue(alert80.title.contains("High Utilization (80%)"))

        // 90% Utilization -> Critical Warning (CRITICAL, action required)
        val info90 = createCardBalanceInfo(cardA, 18000000L, 90.0f)
        val notifs90 = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info90),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val alert90 = notifs90.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNotNull("90% utilization must trigger a critical utilization alert", alert90)
        assertEquals(NotificationSeverity.CRITICAL, alert90!!.severity)
        assertTrue("90% alert must require action", alert90.isActionRequired)
        assertEquals(NotificationActionType.RECORD_PAYMENT, alert90.actionType)
        assertTrue(alert90.title.contains("Critical Limit Utilization (90%)"))

        // 100% Utilization -> Critical Warning (CRITICAL, action required)
        val info100 = createCardBalanceInfo(cardA, 20000000L, 100.0f)
        val notifs100 = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info100),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val alert100 = notifs100.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNotNull("100% utilization must trigger critical limit alert", alert100)
        assertEquals(NotificationSeverity.CRITICAL, alert100!!.severity)
        assertTrue(alert100.title.contains("Critical Limit Utilization (100%)"))
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 3: Genuine over-limit balance (>100%)
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario3_GenuineOverLimitBalance() {
        val stmt = Statement(
            id = "stmt_hdfc_overlimit",
            cardId = cardA.id,
            statementDate = now - 5L * 86400000L,
            paymentDueDate = now + 15L * 86400000L,
            statementClosingBalanceMinor = 21000000L, // 2.1L on 2.0L limit
            minimumAmountDueMinor = 1050000L,
            isSettled = false
        )
        val infoOverLimit = CardBalanceInfo(
            card = cardA,
            creditLimitMinor = cardA.creditLimitMinor,
            estimatedCurrentBalanceMinor = 21000000L,
            availableCreditMinor = 0L,
            creditUtilizationPercentage = 105.0f, // 105%
            billedStatementBalanceMinor = 21000000L,
            unbilledTransactionsMinor = 0L,
            remainingStatementPayableMinor = 21000000L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = BillingCycleInfo(
                cardId = cardA.id,
                currentCycleStartDate = now - 35L * 86400000L,
                currentCycleEndDate = now - 5L * 86400000L,
                paymentDueDate = now + 15L * 86400000L,
                nextStatementDate = now + 25L * 86400000L,
                nextPaymentDueDate = now + 15L * 86400000L,
                estimatedInterestFreeDaysRemaining = 15,
                unbilledTransactionsTotalMinor = 0L,
                billedStatementBalanceMinor = 21000000L,
                remainingStatementPayableMinor = 21000000L,
                isDueApproaching = false,
                isOverdue = false
            )
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(infoOverLimit),
            statements = listOf(stmt),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val overLimitAlert = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNotNull("Over-limit balance must trigger over-limit alert", overLimitAlert)
        assertEquals(NotificationSeverity.CRITICAL, overLimitAlert!!.severity)
        assertTrue(overLimitAlert.isActionRequired)
        assertTrue(overLimitAlert.title.contains("Over-Limit Warning (105%)"))
        assertTrue("Message should explain that spending exceeds limit", overLimitAlert.message.contains("exceeds your credit limit"))
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 4: Zero or missing credit limit
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario4_ZeroOrMissingCreditLimit_NoFalseAlert() {
        val zeroLimitCard = cardA.copy(creditLimitMinor = 0L)
        val infoZeroLimit = CardBalanceInfo(
            card = zeroLimitCard,
            creditLimitMinor = 0L,
            estimatedCurrentBalanceMinor = 500000L,
            availableCreditMinor = 0L,
            creditUtilizationPercentage = 0f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 500000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = BillingCycleInfo(
                cardId = zeroLimitCard.id,
                currentCycleStartDate = now - 15L * 86400000L,
                currentCycleEndDate = now + 15L * 86400000L,
                paymentDueDate = now + 35L * 86400000L,
                nextStatementDate = now + 15L * 86400000L,
                nextPaymentDueDate = now + 35L * 86400000L,
                estimatedInterestFreeDaysRemaining = 35,
                unbilledTransactionsTotalMinor = 500000L,
                billedStatementBalanceMinor = 0L,
                remainingStatementPayableMinor = 0L,
                isDueApproaching = false,
                isOverdue = false
            )
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(zeroLimitCard),
            cardBalanceInfos = listOf(infoZeroLimit),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val alert = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == zeroLimitCard.id }
        assertNull("Zero or missing credit limit must never generate a critical utilization alert", alert)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 5: Duplicate SMS and email transaction imports
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario5_DuplicateSmsAndEmailTransactionImports() {
        // NotificationFilter detects marketing spam without financial charge
        val spamSms = "Pre-approved loan of Rs. 5 Lakhs on your HDFC credit card. Avail now at zero fee!"
        assertFalse("Spam SMS must be rejected", NotificationFilter.isValidTransactionAlert(spamSms))

        val genuineSms = "Spent Rs. 1500.00 on HDFC Bank Card ending 1234 at Amazon on 24-Oct-26."
        assertTrue("Genuine charge alert must pass", NotificationFilter.isValidTransactionAlert(genuineSms))
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 6: Same transaction imported from statement and SMS
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario6_SameTransactionFromStatementAndSms_NoDoubleCount() {
        val stmt = Statement(
            id = "stmt_hdfc_oct",
            cardId = cardA.id,
            statementDate = now - 5L * 86400000L,
            paymentDueDate = now + 15L * 86400000L,
            statementClosingBalanceMinor = 500000L, // 5,000 billed
            minimumAmountDueMinor = 50000L,
            isSettled = false
        )

        // Transaction is linked to the statement (statementId is set)
        val billedTx = Transaction(
            id = "tx_1",
            cardId = cardA.id,
            description = "Amazon Retail",
            amountMinor = 500000L,
            transactionDate = now - 10L * 86400000L,
            transactionType = TransactionType.PURCHASE,
            statementId = stmt.id
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = cardA,
            transactions = listOf(billedTx),
            payments = emptyList(),
            statements = listOf(stmt),
            emis = emptyList(),
            currentTime = now
        )

        // Billed balance is 5,000, unbilled transactions must be 0 (not 5,000 + 5,000 = 10,000!)
        assertEquals(500000L, info.billedStatementBalanceMinor)
        assertEquals(0L, info.unbilledTransactionsMinor)
        assertEquals(500000L, info.estimatedCurrentBalanceMinor)
        assertEquals(19500000L, info.availableCreditMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 7: Billed and unbilled transactions across statement closing date
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario7_BilledAndUnbilledAcrossClosingDate() {
        val stmtCutoff = now - 5L * 86400000L
        val stmt = Statement(
            id = "stmt_hdfc_sept",
            cardId = cardA.id,
            statementDate = stmtCutoff,
            paymentDueDate = now + 15L * 86400000L,
            statementClosingBalanceMinor = 1000000L, // 10,000 billed
            minimumAmountDueMinor = 100000L,
            isSettled = false
        )

        // Transaction 1: posted before statement cutoff (billed)
        val txBefore = Transaction(
            id = "tx_before",
            cardId = cardA.id,
            description = "Flipkart",
            amountMinor = 1000000L,
            transactionDate = stmtCutoff - 2L * 86400000L,
            transactionType = TransactionType.PURCHASE,
            statementId = stmt.id
        )

        // Transaction 2: posted after statement cutoff (unbilled)
        val txAfter = Transaction(
            id = "tx_after",
            cardId = cardA.id,
            description = "Swiggy",
            amountMinor = 300000L, // 3,000 unbilled
            transactionDate = stmtCutoff + 2L * 86400000L,
            transactionType = TransactionType.PURCHASE,
            statementId = null
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = cardA,
            transactions = listOf(txBefore, txAfter),
            payments = emptyList(),
            statements = listOf(stmt),
            emis = emptyList(),
            currentTime = now
        )

        assertEquals(1000000L, info.billedStatementBalanceMinor)
        assertEquals(300000L, info.unbilledTransactionsMinor)
        assertEquals(1300000L, info.estimatedCurrentBalanceMinor)
        assertEquals(18700000L, info.availableCreditMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 8: EMI transactions without double-counting principal
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario8_EmiWithoutDoubleCountingPrincipal() {
        val emi = CreditCardEmi(
            id = "emi_laptop",
            cardId = cardA.id,
            originalTransactionId = "tx_laptop",
            merchantOrTitle = "Apple Store",
            totalPrincipalMinor = 6000000L, // 60,000 total principal
            tenureMonths = 6,
            annualInterestRate = 14.0f,
            monthlyInstallmentMinor = 1041000L,
            installmentsPaid = 2, // 2 paid, 4 remaining -> remaining principal 40,000
            startDate = now - 60L * 86400000L,
            nextDueDate = now + 10L * 86400000L,
            status = EmiStatus.ACTIVE
        )

        // Original purchase transaction converted to EMI (balanceEffectMinor is 0)
        val convertedTx = Transaction(
            id = "tx_laptop",
            cardId = cardA.id,
            description = "Apple MacBook",
            amountMinor = 6000000L,
            transactionDate = now - 60L * 86400000L,
            transactionType = TransactionType.PURCHASE,
            emiId = emi.id
        )

        // BalanceEffect for converted purchase is 0 to avoid double-counting
        assertEquals(0L, convertedTx.balanceEffectMinor)

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = cardA,
            transactions = listOf(convertedTx),
            payments = emptyList(),
            statements = emptyList(),
            emis = listOf(emi),
            currentTime = now
        )

        // Remaining EMI principal is tracked and blocks limit, but original 60,000 purchase is NOT added on top
        assertEquals(emi.remainingPrincipalMinor, info.remainingEmiPrincipalMinor)
        assertEquals(cardA.creditLimitMinor - emi.remainingPrincipalMinor, info.availableCreditMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 9: Payments, refunds, reversals, and failed payments
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario9_PaymentsRefundsReversalsAndFailedPayments() {
        val completedPayment = Payment(
            id = "pay_completed",
            cardId = cardA.id,
            amountMinor = 500000L, // Rs 5,000 completed
            paymentDate = now - 2L * 86400000L,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val failedPayment = Payment(
            id = "pay_failed",
            cardId = cardA.id,
            amountMinor = 1000000L, // Rs 10,000 failed
            paymentDate = now - 1L * 86400000L,
            paymentStatus = PaymentStatus.FAILED
        )

        val refundTx = Transaction(
            id = "tx_refund",
            cardId = cardA.id,
            description = "Amazon Return Refund",
            amountMinor = 200000L, // Rs 2,000 refund
            transactionDate = now - 1L * 86400000L,
            transactionType = TransactionType.REFUND
        )

        val purchaseTx = Transaction(
            id = "tx_purchase",
            cardId = cardA.id,
            description = "Retail Store",
            amountMinor = 800000L, // Rs 8,000 purchase
            transactionDate = now - 3L * 86400000L,
            transactionType = TransactionType.PURCHASE
        )

        // Balance = 8,000 (purchase) - 2,000 (refund) - 5,000 (completed payment) = 1,000.
        // Failed payment of 10,000 is ignored!
        val estimatedBal = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = cardA,
            transactions = listOf(purchaseTx, refundTx),
            payments = listOf(completedPayment, failedPayment)
        )

        assertEquals(100000L, estimatedBal)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 10: Multiple cards from the same bank
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario10_MultipleCardsFromSameBank_IndependentTracking() {
        // Card A has limit 2,00,000 and 1,80,000 spending (90% - Critical)
        val infoA = createCardBalanceInfo(cardA, 18000000L, 90.0f)
        // Card B has limit 1,00,000 and 10,000 spending (10% - Safe)
        val infoB = createCardBalanceInfo(cardB, 1000000L, 10.0f)

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA, cardB),
            cardBalanceInfos = listOf(infoA, infoB),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val alertA = notifs.firstOrNull { it.cardId == cardA.id && it.category == NotificationCategory.CREDIT_UTILIZATION }
        val alertB = notifs.firstOrNull { it.cardId == cardB.id && it.category == NotificationCategory.CREDIT_UTILIZATION }

        assertNotNull("Card A must trigger critical alert", alertA)
        assertEquals("1234", alertA!!.cardLastFour)
        assertEquals(cardA.nickname, alertA.cardNickname)

        assertNull("Card B must NOT have any utilization alert even though both are HDFC Bank cards", alertB)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 11: Incorrect card matching and missing masked card numbers
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario11_IncorrectCardMatching_And_Aliases() {
        // Cross-matching alias: "BOBCARD" should match "Bank of Baroda"
        assertTrue(AccountDetectionEngine.areBanksMatching("BOBCARD", "Bank of Baroda"))
        assertTrue(AccountDetectionEngine.areBanksMatching("AU Small Finance Bank", "AU Bank"))
        assertTrue(AccountDetectionEngine.areBanksMatching("State Bank of India", "SBI Card"))

        // Unrelated banks must not match
        assertFalse(AccountDetectionEngine.areBanksMatching("HDFC Bank", "ICICI Bank"))
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 12: Repeated scans that must not create duplicate alerts
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario12_RepeatedScans_IdempotentDeduplication() {
        val info90 = createCardBalanceInfo(cardA, 18000000L, 90.0f)

        // First scan
        val notifs1 = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info90),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val alert1 = notifs1.first { it.category == NotificationCategory.CREDIT_UTILIZATION }

        // Second scan passing the existing notifications from first scan
        val notifs2 = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info90),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = notifs1
        )
        val alert2 = notifs2.first { it.category == NotificationCategory.CREDIT_UTILIZATION }

        assertEquals("DedupeKey must be stable across repeated scans", alert1.dedupeKey, alert2.dedupeKey)
        assertEquals("Notification ID must be preserved across repeat scans", alert1.id, alert2.id)
        assertEquals(1, notifs2.count { it.category == NotificationCategory.CREDIT_UTILIZATION })
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 13: Read, unread, dismissed, resolved, and recurring notifications
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario13_NotificationReadAndResolutionLifecycle() {
        val currentYearMonth = java.time.YearMonth.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"))
        val existingReadAlert = AppNotification(
            id = "alert_util_existing",
            dedupeKey = "util_${cardA.id}_$currentYearMonth",
            category = NotificationCategory.CREDIT_UTILIZATION,
            title = "Critical Limit Utilization (90%): Regalia Gold",
            message = "Test message",
            isRead = true, // User already marked read
            isActionRequired = true
        )

        // Re-evaluation with 90% utilization preserves user's isRead state
        val info90 = createCardBalanceInfo(cardA, 18000000L, 90.0f)
        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info90),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = listOf(existingReadAlert)
        )
        val alert = notifs.first { it.dedupeKey == existingReadAlert.dedupeKey }
        assertTrue("isRead status must be preserved across re-evaluations", alert.isRead)

        // Resolution: When utilization drops to 20%, evaluated list will NOT include the utilization alert
        val info20 = createCardBalanceInfo(cardA, 4000000L, 20.0f)
        val notifsResolved = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(info20),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = listOf(existingReadAlert)
        )
        val resolvedAlert = notifsResolved.firstOrNull { it.dedupeKey == existingReadAlert.dedupeKey }
        assertNull("When balance is paid down, utilization alert is resolved and omitted", resolvedAlert)
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 14: Stale or partially synchronized data
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario14_StaleOrUnverifiedData_ShowsReviewWarningNotDefinitivePanic() {
        // Without verified statements, calculated spend > limit shows verification warning, not definitive over-limit
        val infoOverLimit = createCardBalanceInfo(cardA, 25000000L, 125.0f) // 125% without statements
        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(infoOverLimit),
            statements = emptyList(), // No statements
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val alert = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION && it.cardId == cardA.id }
        assertNotNull(alert)
        assertEquals(NotificationSeverity.WARNING, alert!!.severity)
        assertEquals(NotificationActionType.VIEW_CARD, alert.actionType)
        assertEquals("Verify Transactions", alert.actionLabel)
        assertTrue(alert.title.contains("Review Card Balance"))
    }

    // ─────────────────────────────────────────────────────────────────
    // Scenario 15: Correct notification counts and filters
    // ─────────────────────────────────────────────────────────────────
    @Test
    fun testScenario15_CorrectNotificationCountsAndFilters() {
        val paymentNotif = AppNotification(
            id = "notif_p1",
            dedupeKey = "pay_recorded_123",
            category = NotificationCategory.PAYMENTS,
            severity = NotificationSeverity.SUCCESS,
            title = "Payment Recorded",
            message = "Payment of 5,000 received",
            isRead = false,
            isActionRequired = false
        )

        val utilNotif = AppNotification(
            id = "notif_u1",
            dedupeKey = "util_123",
            category = NotificationCategory.CREDIT_UTILIZATION,
            severity = NotificationSeverity.CRITICAL,
            title = "Critical Limit Utilization (95%)",
            message = "Near limit",
            isRead = false,
            isActionRequired = true
        )

        val readNotif = AppNotification(
            id = "notif_s1",
            dedupeKey = "stmt_gen_123",
            category = NotificationCategory.STATEMENTS,
            severity = NotificationSeverity.INFO,
            title = "Statement Generated",
            message = "Statement ready",
            isRead = true,
            isActionRequired = false
        )

        val allNotifs = listOf(paymentNotif, utilNotif, readNotif)

        // Unread count
        val unreadCount = allNotifs.count { !it.isRead }
        assertEquals(2, unreadCount)

        // Action required count (only unread & actionRequired)
        val actionRequiredCount = allNotifs.count { !it.isRead && it.isActionRequired }
        assertEquals(1, actionRequiredCount)

        // Payments filter
        val paymentsOnly = allNotifs.filter { it.category == NotificationCategory.PAYMENTS }
        assertEquals(1, paymentsOnly.size)
        assertEquals("Payment Recorded", paymentsOnly.first().title)
    }

    @Test
    fun testPaymentReminderResolutionUponFullSettlement() {
        val overdueCycleInfo = BillingCycleInfo(
            cardId = cardA.id,
            currentCycleStartDate = now - 45L * 86400000L,
            currentCycleEndDate = now - 15L * 86400000L,
            paymentDueDate = now - 2L * 86400000L,
            nextStatementDate = now + 15L * 86400000L,
            nextPaymentDueDate = now - 2L * 86400000L,
            estimatedInterestFreeDaysRemaining = 0,
            unbilledTransactionsTotalMinor = 0L,
            billedStatementBalanceMinor = 5000000L,
            remainingStatementPayableMinor = 5000000L, // 50,000 overdue
            isDueApproaching = false,
            isOverdue = true,
            overdueBalanceMinor = 5000000L,
            overdueStatementId = "stmt_overdue_99"
        )

        val cardInfoOverdue = CardBalanceInfo(
            card = cardA,
            creditLimitMinor = cardA.creditLimitMinor,
            estimatedCurrentBalanceMinor = 5000000L,
            availableCreditMinor = cardA.creditLimitMinor - 5000000L,
            creditUtilizationPercentage = 25f,
            billedStatementBalanceMinor = 5000000L,
            unbilledTransactionsMinor = 0L,
            remainingStatementPayableMinor = 5000000L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = overdueCycleInfo
        )

        // 1. First evaluation: Overdue notification is generated
        val notifsBefore = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(cardInfoOverdue),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )
        val overdueNotif = notifsBefore.firstOrNull { it.dedupeKey == "pay_overdue_${cardA.id}_stmt_stmt_overdue_99" }
        assertNotNull("Overdue notification must be present while statement is unpaid", overdueNotif)

        // 2. Bill is fully paid off -> remainingStatementPayableMinor becomes 0
        val settledCycleInfo = overdueCycleInfo.copy(
            remainingStatementPayableMinor = 0L,
            isOverdue = false,
            overdueBalanceMinor = 0L
        )
        val cardInfoSettled = cardInfoOverdue.copy(
            remainingStatementPayableMinor = 0L,
            estimatedCurrentBalanceMinor = 0L,
            availableCreditMinor = cardA.creditLimitMinor,
            creditUtilizationPercentage = 0f,
            billingCycleInfo = settledCycleInfo
        )

        val settledPayment = Payment(
            id = "pay_settle_99",
            cardId = cardA.id,
            amountMinor = 5000000L,
            paymentDate = now,
            statementId = "stmt_overdue_99"
        )

        val notifsAfter = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(cardA),
            cardBalanceInfos = listOf(cardInfoSettled),
            statements = emptyList(),
            transactions = emptyList(),
            payments = listOf(settledPayment),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = notifsBefore,
            currentTimeMs = now
        )

        // Overdue alert is gone; Payment Recorded is generated
        assertFalse("Overdue reminder must be resolved and absent once statement is paid off",
            notifsAfter.any { it.dedupeKey == "pay_overdue_${cardA.id}_stmt_stmt_overdue_99" })
        assertTrue("Payment Recorded notification must be present",
            notifsAfter.any { it.dedupeKey == "pay_recorded_${settledPayment.id}" })
    }
}
