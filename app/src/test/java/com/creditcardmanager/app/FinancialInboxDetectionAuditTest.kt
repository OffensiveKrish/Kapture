package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.inbox.InboxCategory
import com.creditcardmanager.app.domain.inbox.InboxStatus
import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Master Verification Test Suite for Financial Inbox Detection, Smart Categorization,
 * Cross-Module Synchronization & Duplicate Prevention.
 *
 * Validates:
 * 1. Transaction Classification (Spends, Debits, Credits, Refunds, Payments vs Rejection of Promos & Reminders)
 * 2. Account & Product Detection (Issuance, Activation, Opening vs Rejection of Ordinary Spends & Marketing)
 * 3. Exact Card & Bank Identification (Savings vs Current vs Card Not Identified)
 * 4. Deduplication & Accurate Category Counts across the entire Unified Inbox
 */
class FinancialInboxDetectionAuditTest {

    private val sampleCards = listOf(
        CreditCard(
            id = "card_amazon_icici",
            bankName = "ICICI Bank",
            nickname = "Amazon Pay ICICI",
            lastFourDigits = "3004",
            creditLimitMinor = 20000000L,
            statementDayOfMonth = 15,
            dueDayOfMonth = 5,
            network = CardNetwork.VISA
        ),
        CreditCard(
            id = "card_hdfc_regalia",
            bankName = "HDFC Bank",
            nickname = "HDFC Regalia",
            lastFourDigits = "1234",
            creditLimitMinor = 35000000L,
            statementDayOfMonth = 20,
            dueDayOfMonth = 10,
            network = CardNetwork.MASTERCARD
        )
    )

    private val sampleFinancialRecords = listOf(
        FinancialRecord(
            id = "bank_hdfc_savings",
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings Account",
            category = FinancialCategory.BANK_ACCOUNT,
            currentBalanceMinor = 8500000L,
            accountNumberMasked = "•••• 1234"
        ),
        FinancialRecord(
            id = "wallet_paytm",
            institutionOrIssuer = "Paytm",
            accountName = "Paytm Wallet",
            category = FinancialCategory.WALLET,
            currentBalanceMinor = 150000L,
            accountNumberMasked = "•••• 9988"
        )
    )

    // ==========================================
    // 1. TRANSACTION CLASSIFICATION TESTS
    // ==========================================

    @Test
    fun testGenuineCreditCardPurchase() {
        val sms = "Spent Rs. 2,499.00 on your Amazon Pay ICICI Credit Card ending 3004 at AMAZON on 25-Oct-2026. Avl Lmt: Rs 1,45,000."
        assertTrue("Genuine card purchase must pass filter", NotificationFilter.isValidTransactionAlert(sms))

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            cards = sampleCards
        )
        assertNotNull("Must parse credit card purchase", parsed)
        assertEquals(249900L, parsed!!.amountMinor)
        assertTrue(parsed.merchantName.equals("Amazon", ignoreCase = true))
        assertEquals("card_amazon_icici", parsed.matchedCardId)
        assertEquals(TransactionType.PURCHASE, parsed.transactionType)

        val inboxItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = sampleCards,
            financialRecords = sampleFinancialRecords,
            categories = emptyList()
        )
        assertEquals(1, inboxItems.size)
        assertEquals(InboxCategory.TRANSACTIONS, inboxItems[0].category)
        assertEquals(InboxStatus.MATCHES, inboxItems[0].status)
        assertTrue(inboxItems[0].subtitle.contains("Amazon Pay ICICI •••• 3004"))
    }

    @Test
    fun testGenuineSavingsAccountDebit() {
        val sms = "Dear Customer, INR 1,500.00 debited from HDFC Bank A/c ending 1234 via UPI to Swiggy on 25-Oct-26. Avl Bal INR 83,500."
        assertTrue("Genuine bank debit alert must pass filter", NotificationFilter.isValidTransactionAlert(sms))

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            cards = sampleCards
        )
        assertNotNull("Bank debit must parse as a transaction", parsed)
        assertEquals(150000L, parsed!!.amountMinor)
        assertEquals("Swiggy", parsed.merchantName)
        assertEquals(TransactionType.PURCHASE, parsed.transactionType)
        // Bank debit must NOT match a credit card even if bank or suffix is similar
        assertNull("Bank debit must not be assigned to credit card", parsed.matchedCardId)

        val inboxItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = sampleCards,
            financialRecords = sampleFinancialRecords,
            categories = emptyList()
        )
        assertEquals(1, inboxItems.size)
        assertEquals(InboxCategory.TRANSACTIONS, inboxItems[0].category)
        assertTrue("Must identify HDFC Savings Account", inboxItems[0].subtitle.contains("Savings Account •••• 1234"))
        assertTrue("Explanation must indicate Debit", inboxItems[0].explanation.contains("Debit"))
    }

    @Test
    fun testGenuineSavingsAccountSalaryCredit() {
        val sms = "Your HDFC Bank A/c ending 1234 has been credited with INR 75,000.00 on 25-Oct-26 towards Salary. Clear Bal: INR 1,58,500."
        assertTrue("Genuine salary credit must pass filter", NotificationFilter.isValidTransactionAlert(sms))

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            cards = sampleCards
        )
        assertNotNull("Salary credit must parse as transaction", parsed)
        assertEquals(7500000L, parsed!!.amountMinor)
        assertEquals("Salary Credit", parsed.merchantName)
        assertEquals(TransactionType.REFUND, parsed.transactionType)

        val inboxItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = sampleCards,
            financialRecords = sampleFinancialRecords,
            categories = emptyList()
        )
        assertEquals(1, inboxItems.size)
        assertEquals(InboxCategory.TRANSACTIONS, inboxItems[0].category)
        assertTrue("Explanation must indicate Credit", inboxItems[0].explanation.contains("Credit"))
    }

    @Test
    fun testGenuineCreditCardRefund() {
        val sms = "Refund of Rs. 1,299.00 has been credited back to your ICICI Bank Credit Card ending 3004 on 25-Oct. Updated Avl Lmt: Rs 1,46,299."
        assertTrue("Genuine refund alert must pass filter", NotificationFilter.isValidTransactionAlert(sms))

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            cards = sampleCards
        )
        assertNotNull(parsed)
        assertEquals(129900L, parsed!!.amountMinor)
        assertEquals(TransactionType.REFUND, parsed.transactionType)
        assertEquals("card_amazon_icici", parsed.matchedCardId)
    }

    @Test
    fun testConfirmedCardPayment() {
        val sms = "Thank you for payment of Rs. 15,400.00 received towards your HDFC Bank Credit Card ending 1234 on 25-Oct."
        assertTrue("Confirmed bill payment alert must pass filter", NotificationFilter.isValidTransactionAlert(sms))

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            cards = sampleCards
        )
        assertNotNull(parsed)
        assertEquals(1540000L, parsed!!.amountMinor)
        assertEquals(TransactionType.PAYMENT, parsed.transactionType)
        assertEquals("card_hdfc_regalia", parsed.matchedCardId)
    }

    @Test
    fun testPromotionalCreditCardOfferRejected() {
        val promo1 = "Congratulations! You are eligible for pre-approved HDFC Bank Credit Card with credit limit up to Rs 5,00,000. Apply now: https://bit.ly/hdfc"
        val promo2 = "Get flat 20% off on your next purchase using code HDFC20. Minimum spend Rs 1,000."
        val promo3 = "Exclusive credit limit increase offer! Upgrade your card limit to Rs 4,00,000 today."

        assertFalse("Pre-approved card offer must be rejected", NotificationFilter.isValidTransactionAlert(promo1))
        assertFalse("Coupon offer must be rejected", NotificationFilter.isValidTransactionAlert(promo2))
        assertFalse("Credit limit increase offer must be rejected", NotificationFilter.isValidTransactionAlert(promo3))

        assertNull("Promotional message must not create a card candidate", AccountDetectionEngine.parseCandidate(promo1, "HDFCBK"))
    }

    @Test
    fun testCashbackAdvertisementVersusActualCashbackCredit() {
        val promoCashback = "Earn up to Rs. 500 cashback on your next bill payment via Amazon Pay. Limited period offer!"
        val genuineCashback = "Rs. 500.00 cashback credited to your account for transaction on Amazon. Avl Bal Rs 5,500."

        assertFalse("Cashback advertisement must be rejected", NotificationFilter.isValidTransactionAlert(promoCashback))
        assertTrue("Actual cashback credit must pass filter", NotificationFilter.isValidTransactionAlert(genuineCashback))

        val parsed = CardTransactionParser.parse(rawText = genuineCashback, cards = sampleCards)
        assertNotNull("Actual cashback must parse as credit transaction", parsed)
        assertEquals(50000L, parsed!!.amountMinor)
        assertEquals("Cashback Credit", parsed.merchantName)
        assertEquals(TransactionType.CASHBACK, parsed.transactionType)
    }

    @Test
    fun testLoanAdvertisementVersusLoanDisbursement() {
        val loanPromo = "Instant cash loan! Congratulations! You are eligible for pre-approved personal loan of Rs 5,00,000 at low interest. Apply now."
        val loanDisbursement = "Rs. 5,00,000.00 disbursed to your A/c ending 1234 towards Personal Loan account PL-998811."

        assertFalse("Loan advertisement must be rejected", NotificationFilter.isValidTransactionAlert(loanPromo))
        assertNull("Loan advertisement must not create account candidate", AccountDetectionEngine.parseCandidate(loanPromo, "BAJAJ"))

        assertTrue("Loan disbursement must pass filter", NotificationFilter.isValidTransactionAlert(loanDisbursement))
        val parsed = CardTransactionParser.parse(rawText = loanDisbursement, cards = sampleCards)
        assertNotNull("Loan disbursement must parse as transaction", parsed)
        assertEquals(50000000L, parsed!!.amountMinor)
        assertEquals("Loan Disbursement", parsed.merchantName)
    }

    @Test
    fun testInsuranceMarketingVersusInsurancePremiumPayment() {
        val insurancePromo = "Protect your family with term insurance starting at Rs 490/month. Life cover of Rs 1 Crore. Buy insurance today."
        val insurancePayment = "Payment of Rs 12,000 towards LIC policy 987654 received successfully. Next premium due on 24-Oct-2027."

        assertFalse("Insurance marketing message must be rejected", NotificationFilter.isValidTransactionAlert(insurancePromo))
        assertNull("Insurance promo must not create policy candidate", AccountDetectionEngine.parseCandidate(insurancePromo, "LICIND"))

        assertTrue("Actual insurance premium payment must pass filter", NotificationFilter.isValidTransactionAlert(insurancePayment))
        val parsed = CardTransactionParser.parse(rawText = insurancePayment, cards = sampleCards)
        assertNotNull("Insurance premium payment must parse as transaction", parsed)
        assertEquals(1200000L, parsed!!.amountMinor)
        assertEquals("Insurance Premium Payment", parsed.merchantName)
    }

    @Test
    fun testPaymentReminderMustBeExcludedFromTransactions() {
        val reminder = "Reminder: Your credit card payment of Rs 5,000 is due on 28-Oct-2026. Pay now to avoid late fee and interest charges."
        assertFalse("Payment due reminder must be rejected from transaction queue", NotificationFilter.isValidTransactionAlert(reminder))

        val parsed = CardTransactionParser.parse(rawText = reminder, cards = sampleCards)
        assertNull("Payment due reminder must not parse into a transaction", parsed)
    }

    // ==========================================
    // 2. ACCOUNT & PRODUCT DETECTION TESTS
    // ==========================================

    @Test
    fun testNewlyIssuedCreditCardDetection() {
        val sms = "Welcome to your new HDFC Regalia Gold Credit Card ending 7890. Card dispatched to your address. Credit Limit: Rs 4,00,000."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "HDFCBK")

        assertNotNull("New card issuance must be detected as an account candidate", candidate)
        assertEquals("HDFC Bank", candidate!!.bankName)
        assertEquals("7890", candidate.suffix)
        assertEquals(DetectedAccountType.CREDIT_CARD, candidate.accountType)
        assertEquals(40000000L, candidate.creditLimitMinor)
    }

    @Test
    fun testOrdinaryCardTransactionDoesNotCreateNewCardDetection() {
        val spendSms = "Spent Rs 2,499.00 on your Amazon Pay ICICI Credit Card ending 3004 at AMAZON on 25-Oct. Avl Lmt Rs 1,45,000."
        val candidate = AccountDetectionEngine.parseCandidate(spendSms, "ICICIB")
        val accounts = if (candidate != null) AccountDetectionEngine.consolidateAndMatch(listOf(candidate), sampleCards) else emptyList()

        assertTrue(
            "Card already existing in cards list must match existing card, NOT be marked as NEW_DETECTED",
            accounts.all { it.status == DetectedAccountStatus.EXISTING_MATCH }
        )
    }

    @Test
    fun testNewSavingsAccountConfirmation() {
        val sms = "Welcome to HDFC Bank! Your new Savings Account A/C 9876 has been opened. Customer ID allocated."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "HDFCBK")

        assertNotNull("New savings account opening must be detected", candidate)
        assertEquals(DetectedAccountType.BANK_ACCOUNT, candidate!!.accountType)
        assertEquals("9876", candidate.suffix)
    }

    @Test
    fun testNewWalletRegistration() {
        val sms = "Welcome to Paytm! Your digital wallet account has been created and activated. Add money to get started."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "PAYTM")

        assertNotNull("New wallet registration must be detected", candidate)
        assertEquals(DetectedAccountType.WALLET, candidate!!.accountType)
    }

    @Test
    fun testFixedDepositBooking() {
        val sms = "Your Fixed Deposit FD A/C 4567 has been booked for INR 1,50,000.00 at 7.10% p.a. Maturity Date: 25-Oct-2027."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "HDFCBK")

        assertNotNull("Fixed deposit booking must be detected as deposit candidate", candidate)
        assertEquals(DetectedAccountType.FIXED_DEPOSIT, candidate!!.accountType)
        assertEquals(FinancialCategory.FIXED_DEPOSIT, candidate.financialCategory)
        assertEquals(15000000L, candidate.investedAmountMinor)
    }

    @Test
    fun testInvestmentDematOpening() {
        val sms = "Welcome to Zerodha! Your trading and Demat account 882910 has been opened successfully. Start investing today."
        val candidate = AccountDetectionEngine.parseCandidate(sms, "ZERODHA")

        assertNotNull("Demat opening must be detected as investment candidate", candidate)
        assertEquals(DetectedAccountType.INVESTMENT, candidate!!.accountType)
        assertEquals(FinancialCategory.STOCK_ETF, candidate.financialCategory)
    }

    // ==========================================
    // 3. UNIFIED INBOX CATEGORIZATION & COUNTS
    // ==========================================

    @Test
    fun testCreditCardTransactionCardNotIdentified() {
        val unknownCardSms = "Spent Rs. 3,500.00 on SBI Credit Card ending 9999 at CROMA on 25-Oct. Avl Lmt Rs 50,000."
        val parsed = CardTransactionParser.parse(unknownCardSms, cards = sampleCards)

        assertNotNull(parsed)
        assertNull("Unrecognized card suffix must NOT be assigned to an existing card", parsed!!.matchedCardId)

        val inboxItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = sampleCards,
            financialRecords = sampleFinancialRecords,
            categories = emptyList()
        )

        assertEquals(1, inboxItems.size)
        assertEquals(InboxCategory.TRANSACTIONS, inboxItems[0].category)
        assertTrue("Must be labeled Card Not Identified", inboxItems[0].subtitle.contains("Card Not Identified"))
        assertEquals(InboxStatus.PENDING, inboxItems[0].status)
    }

    @Test
    fun testAccurateCategoryCountsAcrossEntireInbox() {
        val tx1 = DetectedTransaction(
            id = "tx_1",
            amountMinor = 150000L,
            currencyCode = "INR",
            merchantName = "Swiggy",
            predictedCategory = "Dining",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = null,
            matchedCardName = null,
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF1",
            rawText = "Spent Rs 1,500 at Swiggy",
            confidenceScore = 0.90f,
            status = DetectedTransactionStatus.PENDING
        )
        val tx2 = DetectedTransaction(
            id = "tx_2",
            amountMinor = 250000L,
            currencyCode = "INR",
            merchantName = "Amazon",
            predictedCategory = "Shopping",
            cardSuffix = "3004",
            bankName = "ICICI Bank",
            matchedCardId = null,
            matchedCardName = null,
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF2",
            rawText = "Spent Rs 2,500 at Amazon",
            confidenceScore = 0.90f,
            status = DetectedTransactionStatus.PENDING
        )
        val newCard = DetectedAccount(
            id = "acc_card",
            accountType = DetectedAccountType.CREDIT_CARD,
            bankName = "Axis Bank",
            accountOrCardSuffix = "4444",
            suggestedNickname = "Axis Bank •••• 4444",
            status = DetectedAccountStatus.NEW_DETECTED,
            financialCategory = FinancialCategory.CREDIT_CARD
        )
        val newBank = DetectedAccount(
            id = "acc_bank",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            bankName = "SBI",
            accountOrCardSuffix = "5555",
            suggestedNickname = "SBI Savings •••• 5555",
            status = DetectedAccountStatus.NEW_DETECTED,
            financialCategory = FinancialCategory.BANK_ACCOUNT
        )

        val items = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(tx1, tx2),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = listOf(newCard, newBank),
            detectedStatements = emptyList(),
            cards = sampleCards,
            financialRecords = sampleFinancialRecords,
            categories = emptyList()
        )

        assertEquals(4, items.size)
        val categoryCounts = UnifiedInboxEngine.calculateCategoryCounts(items)

        assertEquals(4, categoryCounts[InboxCategory.ALL])
        assertEquals(2, categoryCounts[InboxCategory.TRANSACTIONS])
        assertEquals(1, categoryCounts[InboxCategory.CREDIT_CARDS])
        assertEquals(1, categoryCounts[InboxCategory.BANK_ACCOUNTS])
        assertEquals(0, categoryCounts[InboxCategory.WALLETS])
        assertEquals(0, categoryCounts[InboxCategory.DEPOSITS_SCHEMES])
    }
}
