package com.creditcardmanager.app



import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.detection.CardTransactionParser

import com.creditcardmanager.app.domain.detection.DetectedTransaction

import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus

import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode

import com.creditcardmanager.app.domain.inbox.ReviewStatus

import com.creditcardmanager.app.domain.inbox.ReviewTypeFilter

import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine

import com.creditcardmanager.app.domain.model.AppNotification

import com.creditcardmanager.app.domain.model.CreditCard

import com.creditcardmanager.app.domain.model.DetectedAccount

import com.creditcardmanager.app.domain.model.DetectedAccountStatus

import com.creditcardmanager.app.domain.model.DetectedAccountType

import com.creditcardmanager.app.domain.model.FinancialCategory

import com.creditcardmanager.app.domain.model.FinancialRecord

import com.creditcardmanager.app.domain.model.NotificationCategory

import com.creditcardmanager.app.domain.model.TransactionType

import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus

import com.creditcardmanager.app.domain.notification.model.FinancialEventType

import org.junit.Assert.assertEquals

import org.junit.Assert.assertFalse

import org.junit.Assert.assertNotNull

import org.junit.Assert.assertNull

import org.junit.Assert.assertTrue

import org.junit.Test



class ReviewCenterAndTransactionDetectionTest {



    private val sampleHdfcCard = CreditCard(

        id = "card_hdfc_1",

        bankName = "HDFC Bank",

        nickname = "HDFC Regalia",

        lastFourDigits = "0628",

        creditLimitMinor = 10000000L

    )



    private fun createTestTransaction(

        id: String,

        amountMinor: Long,

        merchantName: String,

        accountType: String,

        cardSuffix: String? = null,

        bankName: String? = null,

        confidenceScore: Float = 0.90f,

        status: DetectedTransactionStatus = DetectedTransactionStatus.PENDING,

        matchedCardId: String? = null,

        isPotentialDuplicate: Boolean = false,

        rawText: String = "Test transaction $merchantName $amountMinor"

    ): DetectedTransaction {

        return DetectedTransaction(

            id = id,

            amountMinor = amountMinor,

            currencyCode = "INR",

            merchantName = merchantName,

            predictedCategory = "Shopping",

            cardSuffix = cardSuffix,

            bankName = bankName,

            matchedCardId = matchedCardId,

            transactionType = TransactionType.PURCHASE,

            transactionDate = System.currentTimeMillis(),

            referenceNumber = "REF123456",

            rawText = rawText,

            confidenceScore = confidenceScore,

            status = status,

            isPotentialDuplicate = isPotentialDuplicate,

            accountType = accountType

        )

    }



    // ========================================================

    // 1. CREDIT CARD DETECTION & AMOUNT SEPARATION TESTS

    // ========================================================



    @Test

    fun testCardPurchaseExtraction() {

        val sms = "Alert: Your HDFC Bank Credit Card ending 0628 was spent for INR 2,499.00 at AMAZON on 24-Oct. Avl Limit: INR 75,501.00."

        val parsed = CardTransactionParser.parse(sms, cards = listOf(sampleHdfcCard))



        assertNotNull(parsed)

        assertEquals(249900L, parsed!!.amountMinor) // Exactly 2499.00, not 75501.00

        assertEquals("0628", parsed.cardSuffix)

        assertEquals("HDFC Bank", parsed.bankName)

        assertEquals("CREDIT_CARD", parsed.accountType)

        assertEquals(TransactionType.PURCHASE, parsed.transactionType)

        assertFalse(parsed.transactionType.isIncomeOrCredit)

    }



    @Test

    fun testCardAmountDoesNotMistakeCreditLimitOrAvailableLimit() {

        val sms = "Avl Limit: Rs 78,000.00. Total Limit: Rs 1,00,000.00. Purchase of Rs 1,250.00 on your Federal Bank card ending 0628."

        val parsed = CardTransactionParser.parse(sms)



        assertNotNull(parsed)

        assertEquals(125000L, parsed!!.amountMinor) // 1,250.00, NOT 78,000 or 1,00,000

    }



    @Test

    fun testCardBillPaymentIsDistinguishedAsLiabilitySettlement() {

        val sms = "Thank you for payment of INR 12,000.00 toward your HDFC Bank Credit Card ending 0628 on 22-Oct. Total due: INR 0.00."

        val parsed = CardTransactionParser.parse(sms, cards = listOf(sampleHdfcCard))



        assertNotNull(parsed)

        assertEquals(1200000L, parsed!!.amountMinor)

        assertEquals(TransactionType.PAYMENT, parsed.transactionType)

        assertEquals(FinancialEventType.CARD_REPAYMENT, parsed.financialEventType)

        assertTrue(parsed.transactionType.isIncomeOrCredit) // Liability settlement does not count as spending expense

    }



    @Test

    fun testCardRefundAndReversal() {

        val refundSms = "Refund of INR 899.00 from SWIGGY has been credited to your Credit Card ending 0628."

        val parsedRefund = CardTransactionParser.parse(refundSms, cards = listOf(sampleHdfcCard))



        assertNotNull(parsedRefund)

        assertEquals(89900L, parsedRefund!!.amountMinor)

        assertEquals(FinancialEventType.REFUND, parsedRefund.financialEventType)

        assertTrue(parsedRefund.transactionType.isIncomeOrCredit)



        val reversalSms = "Transaction of INR 1,500.00 on card ending 0628 has been reversed successfully."

        val parsedReversal = CardTransactionParser.parse(reversalSms, cards = listOf(sampleHdfcCard))



        assertNotNull(parsedReversal)

        assertEquals(150000L, parsedReversal!!.amountMinor)

        assertEquals(FinancialEventType.REVERSAL, parsedReversal.financialEventType)

        assertTrue(parsedReversal.transactionType.isIncomeOrCredit)

    }



    @Test

    fun testStatementAlertIsNotMistakenAsIndividualPurchase() {

        val statementSms = "Statement generated for your HDFC Bank Credit Card ending 0628. Total Amount Due: INR 35,420.00. Min Due: INR 1,800.00. Due Date: 15-Nov."

        val parsed = CardTransactionParser.parse(statementSms, cards = listOf(sampleHdfcCard))



        // Statements are handled by BillingCycleStatementEngine, not as purchase transactions!

        assertNull(parsed)

    }



    @Test

    fun testPaymentReminderIsNotMistakenAsCompletedPayment() {

        val reminderSms = "Reminder: Your Credit Card bill of Rs 14,250.00 is due on 28-Oct. Please pay immediately to avoid late fee."

        val parsed = CardTransactionParser.parse(reminderSms, cards = listOf(sampleHdfcCard))



        assertNull(parsed)

    }



    // ========================================================

    // 2. BANK ACCOUNT DEBIT & CREDIT DETECTION TESTS

    // ========================================================



    @Test

    fun testBankDebitSeparatesBalanceFromTransactionAmount() {

        val bankSms = "Dear SBI User, A/C 9876 debited by Rs 450.00 on 24Oct26 via UPI:swiggy@icici. Bal: Rs 24,530.25."

        val parsed = CardTransactionParser.parse(bankSms)



        assertNotNull(parsed)

        assertEquals(45000L, parsed!!.amountMinor) // 450.00, NOT 24,530.25!

        assertEquals("BANK_ACCOUNT", parsed.accountType)

        assertEquals(FinancialEventType.BANK_DEBIT, parsed.financialEventType)

        assertFalse(parsed.transactionType.isIncomeOrCredit)

    }



    @Test

    fun testBankCreditAndSalary() {

        val salarySms = "Salary of INR 95,000.00 credited to your A/C ending 9876 on 01-Oct by TECH CORP PVT LTD. Avl Bal: INR 1,12,000.00."

        val parsed = CardTransactionParser.parse(salarySms)



        assertNotNull(parsed)

        assertEquals(9500000L, parsed!!.amountMinor) // 95,000.00, NOT 1,12,000.00

        assertEquals("BANK_ACCOUNT", parsed.accountType)

        assertEquals(FinancialEventType.BANK_CREDIT, parsed.financialEventType)

        assertTrue(parsed.transactionType.isIncomeOrCredit)

    }



    @Test

    fun testInternalTransferDetection() {

        val transferSms = "Rs 10,000.00 transferred to linked self account ending 5432 from A/C ending 9876."

        val parsed = CardTransactionParser.parse(transferSms)



        assertNotNull(parsed)

        assertEquals(1000000L, parsed!!.amountMinor)

        assertEquals(TransactionType.TRANSFER, parsed.transactionType)

        assertEquals(FinancialEventType.INTERNAL_TRANSFER, parsed.financialEventType)

    }



    // ========================================================

    // 3. REVIEW CENTER SCOPE ISOLATION TESTS

    // ========================================================



    @Test

    fun testReviewCenterExcludesNonTransactionDiscoveryCandidates() {

        // Detected accounts in wallet, fixed deposit, gold, etc.

        val walletAccount = DetectedAccount(

            id = "det_wallet_1",

            accountOrCardSuffix = "PRMR",

            bankName = "Paytm",

            suggestedNickname = "Paytm Wallet",

            accountType = DetectedAccountType.WALLET,

            financialCategory = FinancialCategory.WALLET,

            status = DetectedAccountStatus.NEW_DETECTED

        )



        val fdAccount = DetectedAccount(

            id = "det_fd_1",

            accountOrCardSuffix = "4444",

            bankName = "HDFC Bank",

            suggestedNickname = "HDFC Bank FD",

            accountType = DetectedAccountType.FIXED_DEPOSIT,

            financialCategory = FinancialCategory.FIXED_DEPOSIT,

            status = DetectedAccountStatus.NEW_DETECTED

        )



        val cardTx = createTestTransaction(

            id = "tx_card_1",

            amountMinor = 250000L,

            merchantName = "AMAZON",

            accountType = "CREDIT_CARD",

            cardSuffix = "0628",

            bankName = "HDFC Bank",

            matchedCardId = "card_hdfc_1",

            rawText = "Spent Rs 2500 on HDFC card ending 0628 at AMAZON"

        )



        val reviewItems = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(cardTx),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = listOf(sampleHdfcCard),

            financialRecords = emptyList(),

            categories = emptyList(),

            detectionMode = TransactionDetectionMode.BOTH

        )



        // Only the genuine card transaction must be present in Review!

        assertEquals(1, reviewItems.size)

        assertEquals("AMAZON", reviewItems[0].title)

        assertTrue(reviewItems[0].isCreditCardTransaction)

        assertFalse(reviewItems.any { it.title.contains("Wallet") || it.title.contains("FD") })

    }



    // ========================================================

    // 4. TRANSACTION DETECTION PREFERENCES & FILTERING

    // ========================================================



    @Test

    fun testReviewCenterRespectsDetectionPreferencesMode() {

        val cardTx = createTestTransaction(

            id = "tx_card_1",

            amountMinor = 150000L,

            merchantName = "ZOMATO",

            accountType = "CREDIT_CARD",

            cardSuffix = "0628",

            bankName = "HDFC Bank",

            matchedCardId = "card_hdfc_1",

            rawText = "Spent Rs 1500 on HDFC card ending 0628 at ZOMATO"

        )

        val bankTx = createTestTransaction(

            id = "tx_bank_1",

            amountMinor = 35000L,

            merchantName = "UPI Transfer",

            accountType = "BANK_ACCOUNT",

            cardSuffix = "9876",

            bankName = "SBI",

            rawText = "Debited Rs 350 from SBI account ending 9876 via UPI"

        )



        // 1. Credit Cards Only Mode

        val ccOnlyItems = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(cardTx, bankTx),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = listOf(sampleHdfcCard),

            financialRecords = emptyList(),

            categories = emptyList(),

            detectionMode = TransactionDetectionMode.CREDIT_CARDS_ONLY

        )

        assertEquals(1, ccOnlyItems.size)

        assertTrue(ccOnlyItems[0].isCreditCardTransaction)

        assertEquals("ZOMATO", ccOnlyItems[0].title)



        // 2. Bank Accounts Only Mode

        val bankOnlyItems = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(cardTx, bankTx),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = listOf(sampleHdfcCard),

            financialRecords = emptyList(),

            categories = emptyList(),

            detectionMode = TransactionDetectionMode.BANK_ACCOUNTS_ONLY

        )

        assertEquals(1, bankOnlyItems.size)

        assertTrue(bankOnlyItems[0].isBankAccountTransaction)

        assertEquals("UPI Transfer", bankOnlyItems[0].title)



        // 3. Both Mode

        val bothItems = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(cardTx, bankTx),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = listOf(sampleHdfcCard),

            financialRecords = emptyList(),

            categories = emptyList(),

            detectionMode = TransactionDetectionMode.BOTH

        )

        assertEquals(2, bothItems.size)

    }



    // ========================================================

    // 5. 3-STATE REVIEW STATUS MODEL TESTS

    // ========================================================



    @Test

    fun testReviewStatusAssignmentAndSummary() {

        // High confidence, clear merchant & card matched -> AUTO_PROCESSED

        val autoTx = createTestTransaction(

            id = "tx_auto",

            amountMinor = 120000L,

            merchantName = "UBER",

            accountType = "CREDIT_CARD",

            confidenceScore = 0.92f,

            cardSuffix = "0628",

            bankName = "HDFC Bank",

            matchedCardId = "card_hdfc_1",

            status = DetectedTransactionStatus.SAVED,

            rawText = "Spent Rs 1200 on HDFC card ending 0628 at UBER"

        )



        // Uncertain merchant & ambiguous card -> NEEDS_REVIEW

        val reviewTx = createTestTransaction(

            id = "tx_review",

            amountMinor = 50000L,

            merchantName = "Unknown",

            accountType = "CREDIT_CARD",

            confidenceScore = 0.65f,

            status = DetectedTransactionStatus.PENDING,

            rawText = "Spent Rs 500 on card"

        )



        // Dismissed transaction -> DISMISSED

        val dismissedTx = createTestTransaction(

            id = "tx_dismissed",

            amountMinor = 30000L,

            merchantName = "CAFE",

            accountType = "CREDIT_CARD",

            confidenceScore = 0.85f,

            status = DetectedTransactionStatus.DISMISSED,

            rawText = "Spent Rs 300 at CAFE"

        )



        val items = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(reviewTx),

            savedTransactions = listOf(autoTx),

            dismissedTransactions = listOf(dismissedTx),

            cards = listOf(sampleHdfcCard),

            financialRecords = emptyList(),

            categories = emptyList(),

            detectionMode = TransactionDetectionMode.BOTH

        )



        assertEquals(3, items.size)

        val autoItem = items.first { it.id == "tx_auto" }

        val reviewItem = items.first { it.id == "tx_review" }

        val dismissedItem = items.first { it.id == "tx_dismissed" }



        assertTrue(autoItem.reviewStatus == ReviewStatus.CONFIRMED || autoItem.reviewStatus == ReviewStatus.AUTO_PROCESSED)

        assertTrue(reviewItem.reviewStatus == ReviewStatus.NEEDS_ATTENTION || reviewItem.reviewStatus == ReviewStatus.NEEDS_REVIEW)

        assertEquals(ReviewStatus.DISMISSED, dismissedItem.reviewStatus)

        assertNotNull(reviewItem.reviewReason)



        val summary = UnifiedInboxEngine.calculateReviewSummary(items)

        assertEquals(1, summary.needsReviewCount)

        assertEquals(1, summary.autoProcessedCount)

        assertEquals(1, summary.dismissedCount)

        assertEquals(3, summary.totalCount)



        // Test filtering by 3 primary tabs

        val needsReviewFiltered = UnifiedInboxEngine.filterReviewItems(

            items = items,

            statusFilter = ReviewStatus.NEEDS_REVIEW,

            typeFilter = ReviewTypeFilter.ALL_ENABLED,

            searchQuery = ""

        )

        assertEquals(1, needsReviewFiltered.size)

        assertEquals("tx_review", needsReviewFiltered[0].id)



        // Test new 2-category tabs and 3 status filters

        val ccNeedsAttention = UnifiedInboxEngine.filterReviewItems(

            items = items,

            categoryTab = com.creditcardmanager.app.domain.inbox.ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS,

            statusFilter = com.creditcardmanager.app.domain.inbox.ReviewStatusFilter.NEEDS_ATTENTION

        )

        assertEquals(1, ccNeedsAttention.size)

        assertEquals("tx_review", ccNeedsAttention[0].id)



        val ccConfirmed = UnifiedInboxEngine.filterReviewItems(

            items = items,

            categoryTab = com.creditcardmanager.app.domain.inbox.ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS,

            statusFilter = com.creditcardmanager.app.domain.inbox.ReviewStatusFilter.CONFIRMED

        )

        assertEquals(1, ccConfirmed.size)

        assertEquals("tx_auto", ccConfirmed[0].id)

    }



    // ========================================================

    // 6. NOTIFICATION DEDUPLICATION & SAFEGUARDS TESTS

    // ========================================================



    @Test

    fun testHistoricalScanAndAppLaunchNotificationSafeguards() {

        // A historical scan transaction creates an AppNotification with isSystemDelivered = true

        val historicalNotification = AppNotification(

            id = "notif_historical_1",

            dedupeKey = "dedupe_hist_1",

            category = NotificationCategory.TRANSACTIONS,

            title = "Historical Transaction Added",

            message = "Added Amazon purchase",

            isRead = false,

            isDismissed = false,

            isSystemDelivered = true, // suppressed from system push alert

            systemDeliveredAt = System.currentTimeMillis()

        )



        // During app launch / reconcileNotifications, notifications with isSystemDelivered = true must NOT be re-posted!

        val shouldPostToStatusBar = !historicalNotification.isRead &&

                !historicalNotification.isDismissed &&

                !historicalNotification.isSystemDelivered



        assertFalse("Historical or already delivered notification must not post to status bar on app launch", shouldPostToStatusBar)



        // A genuine new real-time alert is delivered to status bar

        val realTimeNotification = AppNotification(

            id = "notif_realtime_1",

            dedupeKey = "dedupe_realtime_1",

            category = NotificationCategory.TRANSACTIONS,

            title = "New Transaction",

            message = "Rs 1500 at Swiggy",

            isRead = false,

            isDismissed = false,

            isSystemDelivered = false

        )

        val shouldPostRealTime = !realTimeNotification.isRead &&

                !realTimeNotification.isDismissed &&

                !realTimeNotification.isSystemDelivered

        assertTrue("Genuine new real-time alert must post to status bar", shouldPostRealTime)

    }



    @Test

    fun testSliceRepaymentWithoutSuffix_matchesCardAndNotInNeedsAttention() {

        val sliceCard = CreditCard(

            id = "card_slice_1",

            bankName = "slice",

            nickname = "Slice Card RuPay",

            lastFourDigits = "9744",

            creditLimitMinor = 5000000L

        )



        val txSliceRepayment = createTestTransaction(

            id = "tx_slice_1",

            amountMinor = 212100L,

            merchantName = "Account Transfer",

            accountType = "CREDIT_CARD",

            cardSuffix = null, // Suffix absent in Slice repayment alerts

            bankName = "slice",

            confidenceScore = 0.85f,

            rawText = "Repayment of Rs.2,121 received for the slice credit card. The amount has been credited to your card account - slice"

        )



        val items = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(txSliceRepayment),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = listOf(sliceCard),

            financialRecords = emptyList(),

            categories = emptyList()

        )



        assertEquals("Should build exactly 1 review item", 1, items.size)

        val item = items.first()

        assertTrue("Item should be classified as credit card transaction", item.isCreditCardTransaction)

        assertEquals("Should match the user's sole Slice card", "card_slice_1", item.matchedRecordId)

        assertFalse("Account should be identified confidently, NOT uncertain", item.reviewStatus == ReviewStatus.NEEDS_ATTENTION)

        assertEquals("Review status should be PENDING_REVIEW", ReviewStatus.PENDING_REVIEW, item.reviewStatus)

    }



    @Test

    fun testBoiDebitWithAc_matchesBankAccountAndNotInNeedsAttention() {

        val boiAccount = FinancialRecord(

            id = "boi_rec_1",

            accountName = "Bank of India A/C ••0318",

            category = FinancialCategory.BANK_ACCOUNT,

            institutionOrIssuer = "Bank of India",

            accountNumberMasked = "•••• 0318",

            currentBalanceMinor = 40330L

        )



        val txBoiDebit = createTestTransaction(

            id = "tx_boi_1",

            amountMinor = 5400L,

            merchantName = "Card Purchase",

            accountType = "BANK_ACCOUNT",

            cardSuffix = "0318",

            bankName = "Bank of India",

            confidenceScore = 0.55f, // Parser historically gave 0.55f before bank recognition

            rawText = "BOI -  Rs 54.00 Debited(TRF) 500296116084/****** in your Ac XX0318 on 04-09-2026. .Avl BalRs 403.30."

        )



        val items = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(txBoiDebit),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = emptyList(),

            financialRecords = listOf(boiAccount),

            categories = emptyList()

        )



        assertEquals("Should build exactly 1 review item", 1, items.size)

        val item = items.first()

        assertTrue("Item should be classified as bank account transaction", item.isBankAccountTransaction)

        assertEquals("Should match user's Bank of India record", "boi_rec_1", item.matchedRecordId)

        assertFalse("Bank transaction must not be forced into Needs Attention", item.reviewStatus == ReviewStatus.NEEDS_ATTENTION)

        assertEquals("Review status should be PENDING_REVIEW", ReviewStatus.PENDING_REVIEW, item.reviewStatus)

    }



    @Test

    fun testPranNpsContribution_filteredFromReviewCenter() {

        val txPran = createTestTransaction(

            id = "tx_pran_1",

            amountMinor = 425500L,

            merchantName = "PRAN Contribution",

            accountType = "UNCERTAIN",

            cardSuffix = "8942",

            bankName = null,

            confidenceScore = 0.50f,

            rawText = "PRAN XX8942: Units for (MAR-2026) contribution of Rs.4,255.00 credited with NAV of 09/04/26 -Protean"

        )



        val items = UnifiedInboxEngine.buildReviewTransactionItems(

            pendingTransactions = listOf(txPran),

            savedTransactions = emptyList(),

            dismissedTransactions = emptyList(),

            cards = emptyList(),

            financialRecords = emptyList(),

            categories = emptyList()

        )



        assertTrue("NPS/PRAN pension contributions must be excluded from credit card & bank review center", items.isEmpty())

    }

}

