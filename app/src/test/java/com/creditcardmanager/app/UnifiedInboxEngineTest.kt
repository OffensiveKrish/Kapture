package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.DetectedStatement
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.StatementConfidenceLevel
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedInboxEngineTest {

    @Test
    fun testWalletDetectionPaytm() {
        val message = "Paid Rs 350.00 from your Paytm Wallet to Blue Tokai Coffee. Updated wallet balance is Rs 1,420.50. Txn ID: 987654321."
        val detected = AccountDetectionEngine.parseCandidate(message, "PAYTM", 1792850000000L)

        assertNotNull("Wallet detection should succeed", detected)
        assertEquals(DetectedAccountType.WALLET, detected!!.accountType)
        assertEquals("Paytm", detected.bankName)
        assertEquals(142050L, detected.balanceMinor)
        assertEquals(FinancialCategory.WALLET, detected.financialCategory)
    }

    @Test
    fun testFixedDepositDetection() {
        val message = "Your Fixed Deposit FD A/C 99123456 has been booked for INR 2,00,000 at 7.25% p.a. Maturity Date: 24-Oct-2027. Maturity Amount: INR 2,15,000."
        val detected = AccountDetectionEngine.parseCandidate(message, "HDFCBK", 1792850000000L)

        assertNotNull("Fixed Deposit detection should succeed", detected)
        assertEquals(DetectedAccountType.FIXED_DEPOSIT, detected!!.accountType)
        assertEquals(FinancialCategory.FIXED_DEPOSIT, detected.financialCategory)
        assertEquals(20000000L, detected.investedAmountMinor)
        assertEquals(21500000L, detected.maturityAmountMinor)
        assertEquals(7.25, detected.interestRateOrApr ?: 0.0, 0.01)
    }

    @Test
    fun testInvestmentDetectionMutualFundSIP() {
        val message = "SIP of INR 5,000.00 executed in Parag Parikh Flexi Cap Fund - Direct Growth. 74.234 units allotted. Folio: 1234567/89. Nav: 67.35."
        val detected = AccountDetectionEngine.parseCandidate(message, "ZERODHA", 1792850000000L)

        assertNotNull("Mutual Fund detection should succeed", detected)
        assertEquals(DetectedAccountType.INVESTMENT, detected!!.accountType)
        assertEquals(FinancialCategory.MUTUAL_FUND, detected.financialCategory)
        assertTrue("Nickname should mention fund name", detected.customNickname?.contains("Parag Parikh") == true)
        assertEquals(500000L, detected.investedAmountMinor)
    }

    @Test
    fun testLoanDetectionHomeLoanEMI() {
        val message = "Dear Customer, Rs 38,450.00 has been debited towards your Home Loan EMI A/C HL-54321. Outstanding principal is Rs 42,50,000."
        val detected = AccountDetectionEngine.parseCandidate(message, "SBIINB", 1792850000000L)

        assertNotNull("Loan detection should succeed", detected)
        assertEquals(DetectedAccountType.LOAN, detected!!.accountType)
        assertEquals(FinancialCategory.LOAN, detected.financialCategory)
        assertEquals(425000000L, detected.balanceMinor)
    }

    @Test
    fun testInsuranceDetectionLICPremium() {
        val message = "Premium of Rs. 14,200 received for Life Insurance Policy No 876543210. Next premium due on 24-Oct-2027. LIC of India."
        val detected = AccountDetectionEngine.parseCandidate(message, "LICIND", 1792850000000L)

        assertNotNull("Insurance detection should succeed", detected)
        assertEquals(DetectedAccountType.INSURANCE, detected!!.accountType)
        assertEquals(FinancialCategory.INSURANCE, detected.financialCategory)
    }

    @Test
    fun testConsolidationAndMatchingWithExistingFinancialPortfolio() {
        val existingPortfolio = listOf(
            FinancialRecord(
                id = "fin_paytm_wallet",
                institutionOrIssuer = "Paytm",
                accountName = "Paytm Wallet",
                category = FinancialCategory.WALLET,
                currentBalanceMinor = 100000L,
                accountNumberMasked = "•••• 9988"
            ),
            FinancialRecord(
                id = "fin_sbi_home_loan",
                institutionOrIssuer = "SBI",
                accountName = "SBI Home Loan",
                category = FinancialCategory.LOAN,
                currentBalanceMinor = -430000000L,
                accountNumberMasked = "•••• 5432"
            )
        )

        val candidateWallet = AccountDetectionEngine.RawDetectionCandidate(
            bankName = "Paytm",
            suffix = "9988",
            accountType = DetectedAccountType.WALLET,
            snippet = "Paid Rs 350. Wallet balance Rs 1,420.50. Paytm",
            timestamp = 1792850000000L,
            senderAddress = "PAYTM",
            creditLimitMinor = null,
            availableLimitMinor = null,
            balanceMinor = 142050L,
            statementDay = null,
            dueDay = null,
            financialCategory = FinancialCategory.WALLET
        )

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidateWallet),
            existingCards = emptyList(),
            existingFinancialRecords = existingPortfolio
        )

        assertEquals(1, consolidated.size)
        val item = consolidated[0]
        assertEquals(DetectedAccountStatus.CONFLICT, item.status)
        assertEquals("fin_paytm_wallet", item.matchedExistingCardId)
        assertTrue("Difference should describe balance update", item.conflictDescription?.contains("Balance") == true)
    }

    @Test
    fun testUnifiedInboxAggregationAndFiltering() {
        val mockTx = DetectedTransaction(
            id = "tx_1",
            amountMinor = 129900L,
            currencyCode = "INR",
            merchantName = "Swiggy",
            predictedCategory = "Dining",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = "card_1",
            matchedCardName = "HDFC Millennia",
            transactionType = TransactionType.PURCHASE,
            transactionDate = 1792850000000L,
            referenceNumber = "REF123",
            rawText = "Spent Rs. 1,299 on Card ending 1234 at Swiggy",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.PENDING
        )

        val mockAccount = DetectedAccount(
            id = "acc_1",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            bankName = "ICICI Bank",
            accountOrCardSuffix = "5678",
            suggestedNickname = "ICICI Savings •••• 5678",
            currentBalanceMinor = 7500000L,
            sourceChannel = "SMS",
            status = DetectedAccountStatus.NEW_DETECTED,
            financialCategory = FinancialCategory.BANK_ACCOUNT
        )

        val mockStatement = DetectedStatement(
            id = "stmt_1",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            statementClosingBalanceMinor = 1850000L,
            minimumAmountDueMinor = 100000L,
            paymentDueDate = 1794000000000L,
            statementDate = 1792800000000L,
            availableCreditMinor = null,
            creditLimitMinor = null,
            confidence = StatementConfidenceLevel.HIGH,
            rawText = "HDFC Card 1234 statement generated"
        )

        val mockWallet = DetectedAccount(
            id = "wal_1",
            accountType = DetectedAccountType.WALLET,
            bankName = "PhonePe",
            accountOrCardSuffix = "PhonePe",
            suggestedNickname = "PhonePe Wallet",
            currentBalanceMinor = 55000L,
            sourceChannel = "SMS",
            status = DetectedAccountStatus.NEW_DETECTED,
            financialCategory = FinancialCategory.WALLET
        )

        val items = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(mockTx),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = listOf(mockAccount, mockWallet),
            detectedStatements = listOf(mockStatement),
            cards = emptyList(),
            financialRecords = emptyList(),
            categories = emptyList()
        )

        assertEquals(4, items.size)

        // Summary validation
        val summary = UnifiedInboxEngine.calculateSummary(items)
        assertEquals(3, summary.pendingReviewCount)
        assertEquals(1, summary.potentialMatchesCount)
        assertEquals(0, summary.confirmedCount)

        // Category filtering: Transactions
        val txFiltered = UnifiedInboxEngine.filterItems(items, categoryFilter = InboxCategory.TRANSACTIONS, statusFilter = InboxStatus.MATCHES)
        assertEquals(1, txFiltered.size)
        assertEquals("Swiggy", txFiltered[0].title)

        // Category filtering: Bank Accounts
        val bankFiltered = UnifiedInboxEngine.filterItems(items, categoryFilter = InboxCategory.BANK_ACCOUNTS, statusFilter = InboxStatus.PENDING)
        assertEquals(1, bankFiltered.size)
        assertEquals("ICICI Bank", bankFiltered[0].institutionOrBank)

        // Category filtering: Wallets
        val walletFiltered = UnifiedInboxEngine.filterItems(items, categoryFilter = InboxCategory.WALLETS, statusFilter = InboxStatus.PENDING)
        assertEquals(1, walletFiltered.size)
        assertEquals("PhonePe", walletFiltered[0].institutionOrBank)

        // Search query filter
        val searchFiltered = UnifiedInboxEngine.filterItems(items, categoryFilter = InboxCategory.ALL, statusFilter = InboxStatus.MATCHES, searchQuery = "Swiggy")
        assertEquals(1, searchFiltered.size)
        assertEquals("Swiggy", searchFiltered[0].title)
    }

    @Test
    fun testConflictAndMatchClassification() {
        val existingCard = CreditCard(
            id = "card_axis_ace",
            nickname = "Axis Ace",
            bankName = "Axis Bank",
            lastFourDigits = "7766",
            network = CardNetwork.VISA,
            creditLimitMinor = 10000000L
        )

        val detectedWithLimitUpgrade = AccountDetectionEngine.RawDetectionCandidate(
            bankName = "Axis Bank",
            suffix = "7766",
            accountType = DetectedAccountType.CREDIT_CARD,
            snippet = "Your credit limit on Axis Bank Credit Card ending 7766 has been enhanced to Rs. 2,00,000.",
            timestamp = 1792850000000L,
            senderAddress = "AXISBK",
            creditLimitMinor = 20000000L,
            availableLimitMinor = null,
            balanceMinor = null,
            statementDay = null,
            dueDay = null
        )

        val matched = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(detectedWithLimitUpgrade),
            existingCards = listOf(existingCard),
            existingFinancialRecords = emptyList()
        )

        assertEquals(1, matched.size)
        val item = matched[0]
        assertEquals(DetectedAccountStatus.CONFLICT, item.status)
        assertEquals("card_axis_ace", item.matchedExistingCardId)
        assertTrue(item.conflictDescription!!.contains("Credit limit changed"))
    }
}
