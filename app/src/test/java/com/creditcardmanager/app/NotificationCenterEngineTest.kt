package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.NotificationCenterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationCenterEngineTest {

    private val now = 1792850000000L // arbitrary fixed timestamp

    private val sampleCard = CreditCard(
        id = "card_hdfc_regalia",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        lastFourDigits = "1234",
        creditLimitMinor = 20000000L, // 2 Lakhs
        network = CardNetwork.VISA,
        statementDayOfMonth = 15,
        dueDayOfMonth = 5,
        colorHex = "#0D47A1"
    )

    private val mockPortfolio = PortfolioSummary(
        activeCardCount = 1,
        totalCreditLimitMinor = 20000000L,
        totalEstimatedOutstandingMinor = 5000000L,
        totalAvailableCreditMinor = 15000000L,
        overallCreditUtilization = 25f,
        totalBilledStatementBalanceMinor = 5000000L,
        totalUnbilledTransactionsMinor = 0L,
        totalPaymentsPendingMinor = 5000000L,
        totalPaymentsCompletedMinor = 0L,
        upcomingPaymentObligationsMinor = 5000000L,
        overdueStatementBalanceMinor = 0L
    )

    @Test
    fun testPaymentOverdueNotification() {
        val overdueCycleInfo = BillingCycleInfo(
            cardId = sampleCard.id,
            currentCycleStartDate = now - 45L * 24 * 3600 * 1000L,
            currentCycleEndDate = now - 15L * 24 * 3600 * 1000L,
            paymentDueDate = now - 2L * 24 * 3600 * 1000L,
            nextStatementDate = now + 15L * 24 * 3600 * 1000L,
            nextPaymentDueDate = now - 2L * 24 * 3600 * 1000L,
            estimatedInterestFreeDaysRemaining = 0,
            unbilledTransactionsTotalMinor = 0L,
            billedStatementBalanceMinor = 2500000L,
            remainingStatementPayableMinor = 2500000L,
            isDueApproaching = false,
            isOverdue = true,
            overdueBalanceMinor = 2500000L,
            overdueStatementId = "stmt_hdfc_123"
        )

        val overdueInfo = CardBalanceInfo(
            card = sampleCard,
            creditLimitMinor = sampleCard.creditLimitMinor,
            estimatedCurrentBalanceMinor = 2500000L,
            availableCreditMinor = sampleCard.creditLimitMinor - 2500000L,
            creditUtilizationPercentage = 12.5f,
            billedStatementBalanceMinor = 2500000L,
            unbilledTransactionsMinor = 0L,
            remainingStatementPayableMinor = 2500000L, // 25,000 overdue
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = overdueCycleInfo
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = listOf(overdueInfo),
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

        val overdueNotif = notifs.firstOrNull { it.category == NotificationCategory.PAYMENTS && it.severity == NotificationSeverity.CRITICAL }
        assertNotNull("Overdue notification should be generated", overdueNotif)
        assertTrue(overdueNotif!!.isActionRequired)
        assertEquals(NotificationActionType.RECORD_PAYMENT, overdueNotif.actionType)
        assertEquals(2500000L, overdueNotif.amountMinor)
    }

    @Test
    fun testPendingTransactionsInboxNotification() {
        val detectedTx = DetectedTransaction(
            id = "det_tx_123",
            amountMinor = 150000L,
            currencyCode = "INR",
            merchantName = "Amazon",
            predictedCategory = "cat_shopping",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = sampleCard.id,
            matchedCardName = sampleCard.nickname,
            transactionType = TransactionType.PURCHASE,
            transactionDate = now,
            referenceNumber = "REF12345",
            rawText = "Spent Rs. 1500 on card 1234",
            confidenceScore = 0.95f,
            originChannel = "SMS",
            sourcePackage = null,
            status = DetectedTransactionStatus.PENDING,
            dedupeFingerprint = "fingerprint_123"
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = emptyList(),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = listOf(detectedTx),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val inboxNotif = notifs.firstOrNull { it.category == NotificationCategory.TRANSACTIONS && it.actionType == NotificationActionType.OPEN_TRANSACTION_INBOX }
        assertNotNull("Inbox notification should be generated", inboxNotif)
        assertTrue(inboxNotif!!.isActionRequired)
        assertTrue(inboxNotif.title.contains("1 Transactions Need Review"))
    }

    @Test
    fun testHighCreditUtilizationAlert() {
        val highUtilCard = sampleCard.copy(creditLimitMinor = 10000000L) // 1 Lakh limit
        val highUtilCycleInfo = BillingCycleInfo(
            cardId = highUtilCard.id,
            currentCycleStartDate = now - 15L * 24 * 3600 * 1000L,
            currentCycleEndDate = now + 15L * 24 * 3600 * 1000L,
            paymentDueDate = now + 35L * 24 * 3600 * 1000L,
            nextStatementDate = now + 15L * 24 * 3600 * 1000L,
            nextPaymentDueDate = now + 35L * 24 * 3600 * 1000L,
            estimatedInterestFreeDaysRemaining = 35,
            unbilledTransactionsTotalMinor = 8500000L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = false
        )

        val highUtilInfo = CardBalanceInfo(
            card = highUtilCard,
            creditLimitMinor = 10000000L,
            estimatedCurrentBalanceMinor = 8500000L, // 85% used!
            availableCreditMinor = 1500000L,
            creditUtilizationPercentage = 85.0f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 8500000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = highUtilCycleInfo
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(highUtilCard),
            cardBalanceInfos = listOf(highUtilInfo),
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

        val utilNotif = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION }
        assertNotNull("High utilization notification should be generated", utilNotif)
        assertEquals(NotificationSeverity.WARNING, utilNotif!!.severity)
        assertTrue(utilNotif.title.contains("High Utilization (85%)"))
    }

    @Test
    fun testCriticalCreditUtilizationAlert() {
        val critUtilCard = sampleCard.copy(creditLimitMinor = 10000000L) // 1 Lakh limit
        val critUtilInfo = CardBalanceInfo(
            card = critUtilCard,
            creditLimitMinor = 10000000L,
            estimatedCurrentBalanceMinor = 9500000L, // 95% used!
            availableCreditMinor = 500000L,
            creditUtilizationPercentage = 95.0f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 9500000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = BillingCycleInfo(
                cardId = critUtilCard.id,
                currentCycleStartDate = now - 15L * 24 * 3600 * 1000L,
                currentCycleEndDate = now + 15L * 24 * 3600 * 1000L,
                paymentDueDate = now + 35L * 24 * 3600 * 1000L,
                nextStatementDate = now + 15L * 24 * 3600 * 1000L,
                nextPaymentDueDate = now + 35L * 24 * 3600 * 1000L,
                estimatedInterestFreeDaysRemaining = 35,
                unbilledTransactionsTotalMinor = 9500000L,
                billedStatementBalanceMinor = 0L,
                remainingStatementPayableMinor = 0L,
                isDueApproaching = false,
                isOverdue = false
            )
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(critUtilCard),
            cardBalanceInfos = listOf(critUtilInfo),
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

        val utilNotif = notifs.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION }
        assertNotNull("Critical utilization notification should be generated", utilNotif)
        assertEquals(NotificationSeverity.CRITICAL, utilNotif!!.severity)
        assertTrue(utilNotif.isActionRequired)
        assertTrue(utilNotif.title.contains("Critical Limit Utilization (95%)"))
    }

    @Test
    fun testEmiInstallmentDueNotification() {
        val sampleEmi = CreditCardEmi(
            id = "emi_macbook",
            cardId = sampleCard.id,
            originalTransactionId = "tx_macbook",
            merchantOrTitle = "Apple Store MacBook Pro",
            totalPrincipalMinor = 12000000L,
            tenureMonths = 12,
            annualInterestRate = 14.0f,
            processingFeeMinor = 19900L,
            processingFeeGstMinor = 3582L,
            monthlyInstallmentMinor = 1077400L,
            totalInterestMinor = 928800L,
            totalGstMinor = 167184L,
            installmentsPaid = 3,
            startDate = now - 90L * 24 * 3600 * 1000L,
            nextDueDate = now + 2L * 24 * 3600 * 1000L, // Due in 2 days!
            status = EmiStatus.ACTIVE,
            emiType = EmiType.POST_PURCHASE_CONVERSION,
            notes = "Work Laptop"
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = emptyList(),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = listOf(sampleEmi),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList(),
            currentTimeMs = now
        )

        val emiNotif = notifs.firstOrNull { it.category == NotificationCategory.EMIS }
        assertNotNull("EMI notification should be generated", emiNotif)
        assertEquals(NotificationActionType.VIEW_EMI, emiNotif!!.actionType)
        assertEquals(1077400L, emiNotif.amountMinor)
        assertTrue(emiNotif.title.contains("EMI Installment Due"))
    }

    @Test
    fun testDeduplicationPreservesReadStatus() {
        val existingNotif = AppNotification(
            id = "custom_id_123",
            dedupeKey = "gmail_sync_disconnected_hint",
            category = NotificationCategory.SYSTEM_SYNC,
            title = "Connect Gmail for Automated E-Statements",
            message = "Connect your Google account",
            isRead = true, // User already read this
            timestamp = now - 5000L
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = emptyList(),
            cardBalanceInfos = emptyList(),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = false,
            isGmailConnected = false,
            existingNotifications = listOf(existingNotif)
        )

        val gmailNotif = notifs.firstOrNull { it.dedupeKey == "gmail_sync_disconnected_hint" }
        assertNotNull(gmailNotif)
        assertEquals("custom_id_123", gmailNotif!!.id)
        assertTrue("Read status must be preserved across re-evaluations", gmailNotif.isRead)
    }

    @Test
    fun testFixedDepositMaturityReminder() {
        val nowMs = System.currentTimeMillis()
        val maturityDateMs = nowMs + 3L * 24 * 3600 * 1000L // 3 days remaining

        val fdRecord = FinancialRecord(
            id = "fd_sbi_101",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "State Bank of India",
            accountName = "SBI Term Deposit",
            currentBalanceMinor = 50000000L, // 5 Lakhs
            maturityAmountMinor = 53500000L, // 5.35 Lakhs
            maturityOrDueDate = maturityDateMs,
            isArchived = false
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = emptyList(),
            cardBalanceInfos = emptyList(),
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
            existingNotifications = emptyList(),
            financialRecords = listOf(fdRecord)
        )

        val fdNotif = notifs.firstOrNull { it.dedupeKey == "deposit_maturity_${fdRecord.id}_$maturityDateMs" }
        assertNotNull("FD maturity notification must be generated", fdNotif)
        assertEquals(NotificationCategory.ASSETS_LIABILITIES, fdNotif!!.category)
        assertEquals(NotificationActionType.VIEW_ASSET, fdNotif.actionType)
        assertTrue(fdNotif.title.contains("Deposit Maturity in 3 Days"))
        assertTrue(fdNotif.message.contains("SBI Term Deposit"))
    }

    @Test
    fun testInsurancePremiumDueReminder() {
        val nowMs = System.currentTimeMillis()
        val premiumDueDateMs = nowMs + 2L * 24 * 3600 * 1000L // 2 days remaining

        val insuranceRecord = FinancialRecord(
            id = "ins_lic_202",
            category = FinancialCategory.INSURANCE,
            institutionOrIssuer = "LIC of India",
            accountName = "Jeevan Anand Policy",
            currentBalanceMinor = 2450000L, // Annual premium Rs. 24,500
            maturityOrDueDate = premiumDueDateMs,
            isArchived = false
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = emptyList(),
            cardBalanceInfos = emptyList(),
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
            existingNotifications = emptyList(),
            financialRecords = listOf(insuranceRecord)
        )

        val insNotif = notifs.firstOrNull { it.dedupeKey == "insurance_due_${insuranceRecord.id}_$premiumDueDateMs" }
        assertNotNull("Insurance premium notification must be generated", insNotif)
        assertEquals(NotificationCategory.ASSETS_LIABILITIES, insNotif!!.category)
        assertEquals(NotificationActionType.VIEW_ASSET, insNotif.actionType)
        assertTrue(insNotif.title.contains("Insurance Premium Due in 2 Days"))
        assertTrue(insNotif.isActionRequired)
    }

    @Test
    fun testStatementGenerationFailureNotification() {
        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = emptyList(),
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
            existingNotifications = emptyList(),
            failedStatementCardIds = listOf(sampleCard.id)
        )

        val failedNotif = notifs.firstOrNull { it.category == NotificationCategory.STATEMENTS && it.severity == NotificationSeverity.CRITICAL }
        assertNotNull("Statement failure notification must be generated", failedNotif)
        assertTrue(failedNotif!!.title.contains("Statement Generation Failed"))
        assertEquals(NotificationActionType.VIEW_CARD, failedNotif.actionType)
        assertTrue(failedNotif.isActionRequired)
    }

    @Test
    fun testStatementCutoffSuppressedWhenStatementAlreadyGenerated() {
        val nowMs = System.currentTimeMillis()
        val cycleKey = java.text.SimpleDateFormat("yyyyMM", java.util.Locale.US).format(java.util.Date(nowMs))
        val cutoffDate = nowMs + 2L * 24 * 3600 * 1000L

        val cutoffCycleInfo = BillingCycleInfo(
            cardId = sampleCard.id,
            currentCycleStartDate = nowMs - 28L * 24 * 3600 * 1000L,
            currentCycleEndDate = cutoffDate,
            paymentDueDate = cutoffDate + 20L * 24 * 3600 * 1000L,
            nextStatementDate = cutoffDate,
            nextPaymentDueDate = cutoffDate + 20L * 24 * 3600 * 1000L,
            nextBillingDaysLeft = 2,
            estimatedInterestFreeDaysRemaining = 22,
            unbilledTransactionsTotalMinor = 100000L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = false
        )

        val cardInfo = CardBalanceInfo(
            card = sampleCard,
            creditLimitMinor = sampleCard.creditLimitMinor,
            estimatedCurrentBalanceMinor = 100000L,
            availableCreditMinor = sampleCard.creditLimitMinor - 100000L,
            creditUtilizationPercentage = 0.5f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 100000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = cutoffCycleInfo
        )

        // Case A: No statement generated yet -> Cutoff notification generated
        val notifsBefore = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = listOf(cardInfo),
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
        assertTrue(notifsBefore.any { it.dedupeKey == "stmt_cutoff_upcoming_${sampleCard.id}_$cycleKey" })

        // Case B: Statement generated for this cycle -> Cutoff notification suppressed!
        val generatedStmt = Statement(
            id = "stmt_gen_now",
            cardId = sampleCard.id,
            statementDate = nowMs,
            statementClosingBalanceMinor = 100000L,
            paymentDueDate = cutoffDate + 20L * 24 * 3600 * 1000L
        )
        val notifsAfter = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = listOf(cardInfo),
            statements = listOf(generatedStmt),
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
        assertFalse("Cutoff reminder must be resolved/suppressed once statement is generated",
            notifsAfter.any { it.dedupeKey == "stmt_cutoff_upcoming_${sampleCard.id}_$cycleKey" })
    }

    @Test
    fun testEmiOverdueNotification() {
        val nowMs = System.currentTimeMillis()
        val overdueEmi = CreditCardEmi(
            id = "emi_macbook",
            cardId = sampleCard.id,
            merchantOrTitle = "Apple Store India",
            totalPrincipalMinor = 12000000L,
            monthlyInstallmentMinor = 2000000L,
            totalInterestMinor = 0L,
            tenureMonths = 6,
            installmentsPaid = 2,
            startDate = nowMs - 90L * 24 * 3600 * 1000L,
            nextDueDate = nowMs - 5L * 24 * 3600 * 1000L, // 5 days overdue
            status = EmiStatus.ACTIVE,
            emiType = EmiType.MERCHANT_NO_COST
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = emptyList(),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = listOf(overdueEmi),
            pendingDetectedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = emptyList()
        )

        val overdueNotif = notifs.firstOrNull { it.dedupeKey == "emi_overdue_emi_macbook_inst_3" }
        assertNotNull("Overdue EMI notification must be generated", overdueNotif)
        assertEquals(NotificationSeverity.CRITICAL, overdueNotif!!.severity)
        assertTrue(overdueNotif.title.contains("EMI Overdue"))
        assertTrue(overdueNotif.isActionRequired)
    }

    @Test
    fun testPastDueAssetsDoNotTriggerMaturityNotification() {
        val nowMs = System.currentTimeMillis()
        val pastDueFd = FinancialRecord(
            id = "rec_past_fd",
            institutionOrIssuer = "SBI",
            accountName = "Old Tax Saver FD",
            category = FinancialCategory.FIXED_DEPOSIT,
            currentBalanceMinor = 10000000L,
            maturityOrDueDate = nowMs - 15L * 24 * 3600 * 1000L // Matured 15 days ago
        )

        val notifs = NotificationCenterEngine.evaluateNotifications(
            cards = emptyList(),
            cardBalanceInfos = emptyList(),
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
            existingNotifications = emptyList(),
            financialRecords = listOf(pastDueFd)
        )

        assertFalse("Past matured FD must NOT trigger maturing today notification",
            notifs.any { it.dedupeKey.startsWith("deposit_maturity_rec_past_fd") })
    }

    @Test
    fun testPreserveDismissedStateAcrossEvaluations() {
        val nowMs = System.currentTimeMillis()
        val cycleKey = java.text.SimpleDateFormat("yyyyMM", java.util.Locale.US).format(java.util.Date(nowMs))
        val cutoffDate = nowMs + 2L * 24 * 3600 * 1000L

        val cutoffCycleInfo = BillingCycleInfo(
            cardId = sampleCard.id,
            currentCycleStartDate = nowMs - 28L * 24 * 3600 * 1000L,
            currentCycleEndDate = cutoffDate,
            paymentDueDate = cutoffDate + 20L * 24 * 3600 * 1000L,
            nextStatementDate = cutoffDate,
            nextPaymentDueDate = cutoffDate + 20L * 24 * 3600 * 1000L,
            nextBillingDaysLeft = 2,
            estimatedInterestFreeDaysRemaining = 22,
            unbilledTransactionsTotalMinor = 100000L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = false
        )

        val cardInfo = CardBalanceInfo(
            card = sampleCard,
            creditLimitMinor = sampleCard.creditLimitMinor,
            estimatedCurrentBalanceMinor = 100000L,
            availableCreditMinor = sampleCard.creditLimitMinor - 100000L,
            creditUtilizationPercentage = 0.5f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 100000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = cutoffCycleInfo
        )

        val dedupeKey = "stmt_cutoff_upcoming_${sampleCard.id}_$cycleKey"
        val dismissedNotif = AppNotification(
            id = "notif_dismissed_1",
            dedupeKey = dedupeKey,
            category = NotificationCategory.STATEMENTS,
            severity = NotificationSeverity.INFO,
            title = "Statement Cutoff in 2 Days",
            message = "Closing soon",
            isDismissed = true
        )

        val evaluated = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(sampleCard),
            cardBalanceInfos = listOf(cardInfo),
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
            existingNotifications = listOf(dismissedNotif)
        )

        val resultNotif = evaluated.firstOrNull { it.dedupeKey == dedupeKey }
        assertNotNull(resultNotif)
        assertTrue("Dismissed status must be preserved across evaluation rounds", resultNotif!!.isDismissed)
    }

    @Test
    fun testPendingTransactionsResetsReadStateWhenCountChanges() {
        val dt1 = DetectedTransaction(
            id = "dt1",
            amountMinor = 50000L,
            merchantName = "Swiggy",
            predictedCategory = "Food",
            cardSuffix = "1234",
            bankName = "HDFC",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF1",
            rawText = "spent 500",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )
        val existingNotif = AppNotification(
            id = "batch_notif",
            dedupeKey = "detected_txs_batch_pending_review",
            category = NotificationCategory.TRANSACTIONS,
            severity = NotificationSeverity.WARNING,
            title = "1 Transactions Need Review",
            message = "alerts",
            isRead = true
        )

        val dt2 = DetectedTransaction(
            id = "dt2",
            amountMinor = 20000L,
            merchantName = "Uber",
            predictedCategory = "Travel",
            cardSuffix = "1234",
            bankName = "HDFC",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF2",
            rawText = "spent 200",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )

        // When count increases to 2, isRead must reset to false
        val evaluated = NotificationCenterEngine.evaluateNotifications(
            cards = emptyList(),
            cardBalanceInfos = emptyList(),
            statements = emptyList(),
            transactions = emptyList(),
            payments = emptyList(),
            emis = emptyList(),
            pendingDetectedTransactions = listOf(dt1, dt2),
            detectedAccounts = emptyList(),
            portfolio = mockPortfolio,
            isSmsPermissionGranted = true,
            isAutoTrackEnabled = true,
            isGmailConnected = true,
            existingNotifications = listOf(existingNotif)
        )

        val batchNotif = evaluated.firstOrNull { it.dedupeKey == "detected_txs_batch_pending_review" }
        assertNotNull(batchNotif)
        assertEquals("2 Transactions Need Review", batchNotif!!.title)
        assertFalse("isRead must be reset to false when new transactions arrive", batchNotif.isRead)
    }

    @Test
    fun testUnifiedPaymentReminderIdMatchesDedupeKeyHash() {
        val cardId = "card_123"
        val statementId = "stmt_456"

        val upcomingId = NotificationHelper.getPaymentReminderNotificationId(cardId, statementId, "pay_upcoming")
        val expectedUpcomingDedupeKey = "pay_upcoming_${cardId}_stmt_${statementId}"
        val expectedUpcomingId = Math.abs(expectedUpcomingDedupeKey.hashCode()).let { if (it == 0) 1001 else it }
        assertEquals(expectedUpcomingId, upcomingId)

        val dueTodayId = NotificationHelper.getPaymentReminderNotificationId(cardId, statementId, "pay_due_today")
        val expectedDueTodayDedupeKey = "pay_due_today_${cardId}_stmt_${statementId}"
        val expectedDueTodayId = Math.abs(expectedDueTodayDedupeKey.hashCode()).let { if (it == 0) 1001 else it }
        assertEquals(expectedDueTodayId, dueTodayId)

        val overdueId = NotificationHelper.getPaymentReminderNotificationId(cardId, statementId, "pay_overdue")
        val expectedOverdueDedupeKey = "pay_overdue_${cardId}_stmt_${statementId}"
        val expectedOverdueId = Math.abs(expectedOverdueDedupeKey.hashCode()).let { if (it == 0) 1001 else it }
        assertEquals(expectedOverdueId, overdueId)

        // Verify quiet hours detection helper
        assertTrue(NotificationHelper.isQuietHoursActive(startHour = 22, endHour = 8, currentHour = 23))
        assertTrue(NotificationHelper.isQuietHoursActive(startHour = 22, endHour = 8, currentHour = 4))
        assertFalse(NotificationHelper.isQuietHoursActive(startHour = 22, endHour = 8, currentHour = 14))
    }

    @Test
    fun testRedundantUnbilledSpendAlertSuppressedWhenUtilizationHigh() {
        val card = sampleCard.copy(id = "card_util_test", creditLimitMinor = 10000000L) // 100,000 limit
        val bInfo = BillingCycleInfo(
            cardId = card.id,
            currentCycleStartDate = now - 30L * 24 * 3600 * 1000L,
            currentCycleEndDate = now,
            paymentDueDate = now + 15L * 24 * 3600 * 1000L,
            nextStatementDate = now + 10L * 24 * 3600 * 1000L,
            nextPaymentDueDate = now + 25L * 24 * 3600 * 1000L,
            estimatedInterestFreeDaysRemaining = 25,
            unbilledTransactionsTotalMinor = 8000000L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = false,
            overdueBalanceMinor = 0L,
            overdueStatementId = null
        )
        // 80% utilization with 80% unbilled transactions
        val infoHighUtil = CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = 8000000L,
            availableCreditMinor = 2000000L,
            creditUtilizationPercentage = 80.0f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 8000000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = bInfo
        )

        val evaluated = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(card),
            cardBalanceInfos = listOf(infoHighUtil),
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

        // Must have credit utilization warning
        val utilNotif = evaluated.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION }
        assertNotNull("Credit utilization warning should be present", utilNotif)
        assertTrue(utilNotif!!.title.contains("80%"))

        // Must NOT have unbilled_high alert because it is redundant with utilization alert
        val unbilledNotif = evaluated.firstOrNull { it.dedupeKey.startsWith("unbilled_high_") }
        assertNull("Redundant unbilled spend alert must be suppressed when utilization >= 70%", unbilledNotif)
    }

    @Test
    fun testRecommendationSuppressedForSingleCardPortfolio() {
        val card = sampleCard.copy(id = "card_single")
        val bInfo = BillingCycleInfo(
            cardId = card.id,
            currentCycleStartDate = now - 30L * 24 * 3600 * 1000L,
            currentCycleEndDate = now,
            paymentDueDate = now + 30L * 24 * 3600 * 1000L,
            nextStatementDate = now + 15L * 24 * 3600 * 1000L,
            nextPaymentDueDate = now + 30L * 24 * 3600 * 1000L,
            estimatedInterestFreeDaysRemaining = 30,
            unbilledTransactionsTotalMinor = 1000000L,
            billedStatementBalanceMinor = 0L,
            remainingStatementPayableMinor = 0L,
            isDueApproaching = false,
            isOverdue = false,
            overdueBalanceMinor = 0L,
            overdueStatementId = null
        )
        val info = CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = 1000000L,
            availableCreditMinor = 9000000L,
            creditUtilizationPercentage = 10.0f,
            billedStatementBalanceMinor = 0L,
            unbilledTransactionsMinor = 1000000L,
            remainingStatementPayableMinor = 0L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = bInfo
        )

        val evaluated = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(card),
            cardBalanceInfos = listOf(info),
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

        val recNotif = evaluated.firstOrNull { it.category == NotificationCategory.CARD_RECOMMENDATIONS }
        assertNull("Best Card Today recommendation must be suppressed for single-card users", recNotif)
    }

    @Test
    fun testNotificationCategoryFiltersSuppressEvaluatedNotifications() {
        val card = sampleCard.copy(id = "card_filter_test")
        val bInfo = BillingCycleInfo(
            cardId = card.id,
            currentCycleStartDate = now - 30L * 24 * 3600 * 1000L,
            currentCycleEndDate = now,
            paymentDueDate = now + 3L * 24 * 3600 * 1000L,
            nextStatementDate = now + 2L * 24 * 3600 * 1000L,
            nextPaymentDueDate = now + 3L * 24 * 3600 * 1000L,
            estimatedInterestFreeDaysRemaining = 3,
            unbilledTransactionsTotalMinor = 3500000L,
            billedStatementBalanceMinor = 5000000L,
            remainingStatementPayableMinor = 5000000L,
            isDueApproaching = true,
            isOverdue = false,
            overdueBalanceMinor = 0L,
            overdueStatementId = null
        )
        val info = CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = 8500000L,
            availableCreditMinor = 1500000L,
            creditUtilizationPercentage = 85.0f,
            billedStatementBalanceMinor = 5000000L,
            unbilledTransactionsMinor = 3500000L,
            remainingStatementPayableMinor = 5000000L,
            completedPaymentsMinor = 0L,
            pendingPaymentsMinor = 0L,
            billingCycleInfo = bInfo
        )

        // Disable due dates and utilization alerts
        val evaluated = NotificationCenterEngine.evaluateNotifications(
            cards = listOf(card),
            cardBalanceInfos = listOf(info),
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
            existingNotifications = emptyList(),
            isDueDatesEnabled = false,
            isUtilizationAlertsEnabled = false
        )

        val dueNotif = evaluated.firstOrNull { it.dedupeKey.startsWith("pay_upcoming_") }
        assertNull("Upcoming due date alerts must be suppressed when isDueDatesEnabled = false", dueNotif)

        val utilNotif = evaluated.firstOrNull { it.category == NotificationCategory.CREDIT_UTILIZATION }
        assertNull("Utilization alerts must be suppressed when isUtilizationAlertsEnabled = false", utilNotif)
    }
}
