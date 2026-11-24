package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.FinancialCategoryResolver
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine
import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectionSystemFullAuditTest {

    private val userCards = listOf(
        CreditCard(
            id = "card_hdfc_regalia",
            nickname = "HDFC Regalia",
            bankName = "HDFC Bank",
            lastFourDigits = "4321",
            creditLimitMinor = 30000000L
        )
    )

    // =========================================================================
    // 1. DEBIT CARD SPEND CLASSIFICATION AUDIT
    // =========================================================================

    @Test
    fun testDebitCardSpendIsNotClassifiedAsCreditCard() {
        val debitSms = "Alert: Rs 1,450.00 debited from a/c XX1234 on your Debit Card ending 4321 at RELIANCE RETAIL on 24-OCT-26."
        val detected = CardTransactionParser.parse(
            rawText = debitSms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("Debit card alert must be parsed", detected)
        assertEquals(145000L, detected!!.amountMinor)
        assertEquals("4321", detected.cardSuffix)
        assertEquals("BANK_ACCOUNT", detected.accountType)
        assertEquals(FinancialEventType.BANK_DEBIT, detected.financialEventType)
        // Crucial: Must NOT match the user's credit card despite matching the 4321 suffix!
        assertNull("Debit card must not match credit card portfolio", detected.matchedCardId)
    }

    @Test
    fun testDebitCardInboxItemDisplaysAsDebitCard() {
        val debitSms = "Alert: Rs 2,500.00 spent on Debit Card ending 8877 at SUPERMARKET."
        val detected = CardTransactionParser.parse(
            rawText = debitSms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals("BANK_ACCOUNT", detected!!.accountType)

        val inboxItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(detected),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = userCards,
            financialRecords = emptyList(),
            categories = emptyList()
        )

        assertEquals(1, inboxItems.size)
        val item = inboxItems.first()
        assertTrue("Subtitle should display Debit Card: ${item.subtitle}", item.subtitle.contains("Debit Card"))
        assertFalse("Subtitle must not say Credit Card", item.subtitle.contains("Credit Card"))
    }

    // =========================================================================
    // 2. GHOST CARD & AMBIGUOUS MATCH SUPPRESSION AUDIT
    // =========================================================================

    @Test
    fun testSpendAlertDoesNotCreateConfidentAccountAsset() {
        // An ordinary card spend SMS should NEVER qualify as confident new card issuance
        val spendAlert = "Alert: Spent INR 3,200.00 on ICICI Bank Card ending 9999 at SWIGGY."
        val candidate = AccountDetectionEngine.parseCandidate(spendAlert, "ICICI", System.currentTimeMillis())

        if (candidate != null) {
            val consolidated = AccountDetectionEngine.consolidateAndMatch(listOf(candidate), emptyList(), emptyList())
            val asset = consolidated.firstOrNull()
            if (asset != null) {
                assertFalse(
                    "Ordinary card spend alert must NOT be marked confident to prevent ghost card creation",
                    AccountDetectionEngine.isConfidentAsset(asset)
                )
            }
        }
    }

    @Test
    fun testSingleCardUserConflictProtection() {
        // User has only 1 HDFC card (ending 4321). Alert arrives for ICICI Bank Card ending 9999
        val iciciSms = "Alert: Spent Rs 999.00 on your ICICI Bank Credit Card ending 9999 at ZOMATO."
        val detected = CardTransactionParser.parse(
            rawText = iciciSms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals("9999", detected!!.cardSuffix)
        assertEquals("ICICI Bank", detected.bankName)
        assertNull("Must NOT bind to the user's only HDFC card", detected.matchedCardId)
    }

    // =========================================================================
    // 3. MERCHANT EXTRACTION & BANK KEYWORD ISOLATION AUDIT
    // =========================================================================

    @Test
    fun testBankNamesExcludedFromMerchant() {
        val transferSms = "Rs 5,000.00 debited from a/c XX1029 to Federal Bank a/c on 22-OCT-26 via UPI."
        val detected = CardTransactionParser.parse(rawText = transferSms, cards = emptyList())

        assertNotNull(detected)
        assertNotEquals("Federal Bank", detected!!.merchantName)
        assertFalse("Merchant name must not be a bank name", detected.merchantName.equals("Federal Bank", ignoreCase = true))
    }

    @Test
    fun testCleanMerchantNameForStandardVendors() {
        val sms = "Spent Rs. 850.00 on card ending 1234 at BLR*STARBUCKS COFFEE Bangalore on 20-OCT-26."
        val detected = CardTransactionParser.parse(rawText = sms, cards = emptyList())

        assertNotNull(detected)
        assertTrue(
            "Should extract clean merchant without trailing city: ${detected!!.merchantName}",
            detected.merchantName.contains("STARBUCKS", ignoreCase = true)
        )
    }

    // =========================================================================
    // 4. PROMOTIONS, OTPS & DUE REMINDER REJECTION AUDIT
    // =========================================================================

    @Test
    fun testOtpMessagesStrictlyRejected() {
        val otpSms = "Your OTP for transaction of Rs 1,500.00 on card ending 1234 is 482910. Do not share OTP with anyone."
        val isValid = NotificationFilter.isValidTransactionAlert(otpSms)
        assertFalse("OTP message must be strictly rejected", isValid)

        val parsed = CardTransactionParser.parse(rawText = otpSms)
        assertNull("Parser must reject OTP message", parsed)
    }

    @Test
    fun testPurePromotionsAndLoanOffersStrictlyRejected() {
        val loanPromo = "Congratulations! You are eligible for an instant personal loan of up to Rs. 5,00,000 at zero processing fee. Apply now!"
        val isValid = NotificationFilter.isValidTransactionAlert(loanPromo)
        assertFalse("Loan solicitation promo must be rejected", isValid)

        val parsed = CardTransactionParser.parse(rawText = loanPromo)
        assertNull("Parser must reject loan promo", parsed)
    }

    @Test
    fun testPureDueReminderWithoutPaymentRejected() {
        val reminderSms = "Reminder: Your Credit Card bill of Rs 18,450.00 is due on 25-OCT-26. Kindly pay your minimum due to avoid late fee."
        val parsed = CardTransactionParser.parse(rawText = reminderSms)
        assertNull("Pure payment due reminder without payment event must be rejected", parsed)
    }

    @Test
    fun testCompletedPaymentNotificationAccepted() {
        val paymentSms = "Thank you for payment of Rs 18,450.00 received towards your HDFC Bank Card ending 4321 on 25-OCT-26."
        val parsed = CardTransactionParser.parse(rawText = paymentSms, cards = userCards)
        assertNotNull("Completed payment notification must be parsed", parsed)
        assertEquals(TransactionType.PAYMENT, parsed!!.transactionType)
        assertEquals(1845000L, parsed.amountMinor)
    }

    // =========================================================================
    // 5. ASSET DETECTION & FINANCIAL RESOLVER AUDIT
    // =========================================================================

    @Test
    fun testMutualFundAndInvestmentClassification() {
        val mfSms = "NAV Allocation: Purchase of Nippon India Small Cap Fund Units 124.50 for Rs 10,000.00 confirmed. Folio: 9812401."
        val resolution = FinancialCategoryResolver.resolve(
            text = mfSms,
            sender = "Nippon India"
        )
        assertEquals(FinancialCategory.MUTUAL_FUND, resolution.category)
    }

    @Test
    fun testFixedDepositClassification() {
        val fdSms = "Fixed Deposit FD100982 for Rs 1,00,000.00 created with HDFC Bank at 7.25% p.a. Maturity Date: 20-OCT-2027."
        val resolution = FinancialCategoryResolver.resolve(
            text = fdSms,
            sender = "HDFC Bank"
        )
        assertEquals(FinancialCategory.FIXED_DEPOSIT, resolution.category)
    }

    @Test
    fun testDigitalWalletClassification() {
        val walletSms = "Rs 500.00 added to your Paytm Wallet from a/c XX1234. Updated wallet balance: Rs 1,500.00."
        val resolution = FinancialCategoryResolver.resolve(
            text = walletSms,
            sender = "Paytm"
        )
        assertEquals(FinancialCategory.WALLET, resolution.category)
    }

    // =========================================================================
    // 6. STATEMENT DUE DATE & DEDUPE FINGERPRINT AUDIT
    // =========================================================================

    @Test
    fun testStatementParsingAndDueDateIntegrity() {
        val stmtSms = "HDFC Bank Card 4321 e-statement generated. Total Amt Due: Rs 24,500.00, Min Due: Rs 1,250.00. Payment Due Date: 12-Nov-2026."
        val stmt = StatementIntelligenceEngine.parseStatementText(stmtSms, System.currentTimeMillis())

        assertNotNull("Statement must be parsed", stmt)
        assertEquals(2450000L, stmt!!.statementClosingBalanceMinor)
        assertEquals(125000L, stmt.minimumAmountDueMinor)
        assertEquals("4321", stmt.cardSuffix)
        assertEquals("HDFC Bank", stmt.bankName)
        assertTrue("Due date must be valid positive timestamp", stmt.paymentDueDate > 0L)
    }

    @Test
    fun testDedupeFingerprintStability() {
        val sms1 = "Spent Rs 500.00 on card ending 4321 at SWIGGY."
        val detected1 = CardTransactionParser.parse(rawText = sms1)
        val detected2 = CardTransactionParser.parse(rawText = sms1)

        assertNotNull(detected1)
        assertNotNull(detected2)
        assertEquals("Fingerprint must be deterministic and identical", detected1!!.dedupeFingerprint, detected2!!.dedupeFingerprint)
    }

    // =========================================================================
    // 7. DOUBLE-COUNTING & EXPENSE INTEGRITY AUDIT
    // =========================================================================

    @Test
    fun testSelfTransferIsNotClassifiedAsExpense() {
        val transferSms = "Rs 25,000.00 transferred from a/c XX1234 to self a/c XX5678 via IMPS."
        val detected = CardTransactionParser.parse(rawText = transferSms, cards = emptyList())

        assertNotNull(detected)
        assertEquals(TransactionType.TRANSFER, detected!!.transactionType)
        assertFalse("Self transfer must not be flagged as an expense", detected.transactionType.isExpense)
        assertFalse("Self transfer must not be flagged as income", detected.transactionType.isIncomeOrCredit)
        assertEquals(FinancialEventType.INTERNAL_TRANSFER, detected.financialEventType)
    }

    @Test
    fun testCardPaymentIsNotClassifiedAsExpense() {
        val paymentSms = "Thank you for payment of Rs 10,000.00 received towards your HDFC Bank Card ending 4321 on 26-OCT-26."
        val detected = CardTransactionParser.parse(rawText = paymentSms, cards = userCards)

        assertNotNull(detected)
        assertEquals(TransactionType.PAYMENT, detected!!.transactionType)
        assertFalse("Card payment must not be counted as expense in spend charts", detected.transactionType.isExpense)
        assertTrue("Card payment is credit/repayment", detected.transactionType.isIncomeOrCredit)
        assertEquals(FinancialEventType.CARD_REPAYMENT, detected.financialEventType)
    }

    // =========================================================================
    // 8. NON-MONITORED ASSET TYPE ISOLATION AUDIT
    // =========================================================================

    @Test
    fun testNonMonitoredAssetDoesNotTriggerCreditCardTransaction() {
        // Mutual Fund allocation notice must NOT be treated as a card spend or create ghost cards
        val mfAlert = "Confirmation: Your SIP of Rs 5,000 in Mirae Asset Large Cap Fund has been processed. 120.45 units allotted."
        val parsed = CardTransactionParser.parse(rawText = mfAlert, cards = userCards)

        // If parsed at all, it must not be a credit card purchase or match user credit cards
        if (parsed != null) {
            assertNotEquals("CREDIT_CARD", parsed.accountType)
            assertNull("Mutual fund alert must not link to credit card portfolio", parsed.matchedCardId)
        }

        // Must resolve to MUTUAL_FUND category for Net Worth Overview
        val resolution = FinancialCategoryResolver.resolve(mfAlert, "Mirae Asset")
        assertEquals(FinancialCategory.MUTUAL_FUND, resolution.category)
    }

    // =========================================================================
    // 9. LIVE BALANCE EXTRACTION FOR BANK & WALLET RECONCILIATION
    // =========================================================================

    @Test
    fun testBankBalanceExtractionFromSpendAlert() {
        val sms = "Alert: Rs 850.00 debited from a/c XX9012 at GROCERY STORE on 26-OCT-26. Avl Bal: Rs 54,230.00."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "HDFC", System.currentTimeMillis())

        assertNotNull(candidate)
        assertEquals(5423000L, candidate!!.balanceMinor)
        assertEquals("9012", candidate.suffix)
    }

    @Test
    fun testWalletBalanceExtractionFromTopupAlert() {
        val sms = "Rs 1,000.00 added to Paytm Wallet. Updated wallet balance: Rs 2,750.00."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "Paytm", System.currentTimeMillis())

        assertNotNull(candidate)
        assertEquals(275000L, candidate!!.balanceMinor)
    }

    // =========================================================================
    // 10. NOTIFICATION GROUP UNBUNDLING PARSING AUDIT
    // =========================================================================

    @Test
    fun testNotificationUnbundlingMultiLineSpendAlerts() {
        val line1 = "Alert: Spent Rs 350.00 on card ending 4321 at COFFEE HOUSE on 26-OCT-26."
        val line2 = "Alert: Spent Rs 1,450.00 on card ending 4321 at SUPERMARKET on 26-OCT-26."

        val tx1 = CardTransactionParser.parse(rawText = line1, cards = userCards)
        val tx2 = CardTransactionParser.parse(rawText = line2, cards = userCards)

        assertNotNull("Line 1 alert must parse independently", tx1)
        assertNotNull("Line 2 alert must parse independently", tx2)

        assertEquals(35000L, tx1!!.amountMinor)
        assertEquals("COFFEE HOUSE", tx1.merchantName)

        assertEquals(145000L, tx2!!.amountMinor)
        assertEquals("SUPERMARKET", tx2.merchantName)

        assertNotEquals("Each unbundled line must have a distinct fingerprint", tx1.dedupeFingerprint, tx2.dedupeFingerprint)
    }
}


