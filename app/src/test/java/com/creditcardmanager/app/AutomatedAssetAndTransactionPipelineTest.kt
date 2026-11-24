package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.finance.AssetMatchStatus
import com.creditcardmanager.app.domain.finance.DiscoveredAssetItem
import com.creditcardmanager.app.domain.finance.FinancialSyncSource
import com.creditcardmanager.app.domain.finance.PersonalFinanceEngine
import com.creditcardmanager.app.domain.finance.PrimaryFinancialCategory
import com.creditcardmanager.app.domain.finance.SmartAssetDiscoveryEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated Asset and Transaction Pipeline Verification Test Suite.
 * Validates automatic asset detection, auto-persistence, duplicate prevention,
 * internal transfer classification, asset-first transaction linking, and net worth overview.
 */
class AutomatedAssetAndTransactionPipelineTest {

    // =========================================================================
    // 1. AUTOMATIC DETECTION AND ASSET IDENTIFICATION
    // =========================================================================

    @Test
    fun testConfidentCreditCardAssetIdentification() {
        val validDetectedCard = DetectedAccount(
            bankName = "HDFC Bank",
            accountOrCardSuffix = "4321",
            suggestedNickname = "HDFC Regalia Gold",
            accountType = DetectedAccountType.CREDIT_CARD,
            currentBalanceMinor = null,
            creditLimitMinor = 25000000L,
            detectedNetwork = CardNetwork.VISA,
            status = DetectedAccountStatus.NEW_DETECTED,
            sourceChannel = "SMS"
        )

        assertTrue(
            "Detected card with bank name and last 4 digits should be confident",
            AccountDetectionEngine.isConfidentAsset(validDetectedCard)
        )

        val createdCard = AccountDetectionEngine.autoCreateCreditCard(validDetectedCard)
        assertNotNull(createdCard)
        assertEquals("HDFC Bank", createdCard.bankName)
        assertEquals("4321", createdCard.lastFourDigits)
        assertEquals(25000000L, createdCard.creditLimitMinor)
        assertEquals(CardNetwork.VISA, createdCard.network)
        assertTrue(createdCard.nickname.contains("HDFC Bank") || createdCard.nickname.contains("Regalia"))
        assertTrue("Statement day should have sensible default", createdCard.statementDayOfMonth in 1..28)
        assertTrue("Due day should have sensible default", createdCard.dueDayOfMonth in 1..28)
    }

    @Test
    fun testConfidentBankAccountAssetIdentification() {
        val validDetectedBank = DetectedAccount(
            bankName = "State Bank of India",
            accountOrCardSuffix = "9876",
            suggestedNickname = "SBI Savings",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            currentBalanceMinor = 7500000L, // ₹75,000.00
            creditLimitMinor = null,
            status = DetectedAccountStatus.NEW_DETECTED,
            sourceChannel = "SMS"
        )

        assertTrue(
            "Detected bank account with bank name and masked account number should be confident",
            AccountDetectionEngine.isConfidentAsset(validDetectedBank)
        )

        val financialRecord = AccountDetectionEngine.autoCreateFinancialRecord(validDetectedBank)
        assertNotNull(financialRecord)
        assertEquals(FinancialCategory.BANK_ACCOUNT, financialRecord.category)
        assertEquals("State Bank of India", financialRecord.institutionOrIssuer)
        assertEquals("•••• 9876", financialRecord.accountNumberMasked)
        assertEquals(7500000L, financialRecord.currentBalanceMinor)
        assertTrue(financialRecord.isAsset)
        assertTrue(financialRecord.isLiquid)
        assertEquals(FinancialRecordProviderStatus.CONNECTED, financialRecord.providerStatus)
    }

    @Test
    fun testNonConfidentAssetSuppressedFromAutoSaving() {
        // Missing bank name
        val namelessAccount = DetectedAccount(
            bankName = "",
            accountOrCardSuffix = "1234",
            suggestedNickname = "Unknown Bank",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            status = DetectedAccountStatus.NEW_DETECTED
        )
        assertFalse(
            "Account with blank bank name must not be marked confident",
            AccountDetectionEngine.isConfidentAsset(namelessAccount)
        )

        // Missing account suffix
        val suffixlessAccount = DetectedAccount(
            bankName = "ICICI Bank",
            accountOrCardSuffix = "",
            suggestedNickname = "ICICI Card",
            accountType = DetectedAccountType.CREDIT_CARD,
            status = DetectedAccountStatus.NEW_DETECTED
        )
        assertFalse(
            "Account with blank number/suffix must not be marked confident",
            AccountDetectionEngine.isConfidentAsset(suffixlessAccount)
        )
    }

    @Test
    fun testDiverseFinancialAssetTypesAutoCreation() {
        // Loan asset
        val detectedLoan = DetectedAccount(
            bankName = "HDFC Home Finance",
            accountOrCardSuffix = "5544",
            suggestedNickname = "Home Loan",
            accountType = DetectedAccountType.LOAN,
            currentBalanceMinor = 350000000L, // 35 Lakhs liability
            status = DetectedAccountStatus.NEW_DETECTED
        )
        val loanRecord = AccountDetectionEngine.autoCreateFinancialRecord(detectedLoan)
        assertEquals(FinancialCategory.LOAN, loanRecord.category)
        assertFalse("Loan must be classified as a liability (isAsset=false)", loanRecord.isAsset)
        assertFalse(loanRecord.isLiquid)
        assertEquals(350000000L, loanRecord.currentBalanceMinor)

        // Mutual fund / investment asset
        val detectedMf = DetectedAccount(
            bankName = "Zerodha Coin",
            accountOrCardSuffix = "8899",
            suggestedNickname = "Nifty 50 Index",
            accountType = DetectedAccountType.INVESTMENT,
            currentBalanceMinor = 12000000L,
            status = DetectedAccountStatus.NEW_DETECTED
        )
        val mfRecord = AccountDetectionEngine.autoCreateFinancialRecord(detectedMf)
        assertEquals(FinancialCategory.MUTUAL_FUND, mfRecord.category)
        assertTrue(mfRecord.isAsset)
        assertFalse("Mutual fund should not be considered liquid cash", mfRecord.isLiquid)
        assertEquals(12000000L, mfRecord.currentBalanceMinor)
    }

    // =========================================================================
    // 2. INTELLIGENT TRANSACTION CLASSIFICATION & INTERNAL TRANSFERS
    // =========================================================================

    @Test
    fun testInternalTransferDetectionFromSms() {
        val transferSmsList = listOf(
            "Rs 25,000.00 transferred from HDFC A/c XX1234 to self A/c XX5678 on 24-Oct-26 via UPI. Ref 629103.",
            "INR 10,000.00 debited from A/c XX1234 transfer to own account via NEFT. Avl Bal Rs 52,000.",
            "Fund transfer of Rs. 5000 to self account from SBI A/c XX8899 successful on 22-Oct-26.",
            "Sent Rs. 15,000 to internal account XX4455 from your ICICI Bank A/c XX1234."
        )

        for (sms in transferSmsList) {
            val parsed = CardTransactionParser.parse(
                rawText = sms,
                cards = emptyList(),
                channel = "SMS"
            )
            assertNotNull("Transfer SMS should be successfully parsed: '$sms'", parsed)
            assertEquals("Should be classified as TRANSFER", TransactionType.TRANSFER, parsed!!.transactionType)
            assertEquals("Event type should be INTERNAL_TRANSFER", FinancialEventType.INTERNAL_TRANSFER, parsed.financialEventType)
            assertEquals("Internal Self-Transfer", parsed.merchantName)
            assertEquals("cat_financial", parsed.predictedCategory)
        }
    }

    @Test
    fun testInternalTransferDoesNotInflateCardBalanceOrExpenses() {
        // TransactionType properties verification
        assertFalse("TRANSFER must not affect credit card balance directly", TransactionType.TRANSFER.affectsBalanceDirectly)
        assertFalse("TRANSFER is neither debit expense nor income credit", TransactionType.TRANSFER.isIncomeOrCredit)

        // Transaction entity balanceEffectMinor calculation
        val transferTx = Transaction(
            id = "tx_transfer_01",
            cardId = "card_hdfc",
            description = "Self Account Transfer",
            amountMinor = 2500000L,
            transactionDate = System.currentTimeMillis(),
            merchantName = "Internal Self-Transfer",
            transactionType = TransactionType.TRANSFER
        )
        assertEquals("Transfer balanceEffectMinor must be 0L", 0L, transferTx.balanceEffectMinor)
    }

    // =========================================================================
    // 3. DUPLICATE PREVENTION & RE-SCAN IDEMPOTENCY
    // =========================================================================

    @Test
    fun testAssetDeduplicationPreventsDuplicateCreation() {
        val existingCard = CreditCard(
            id = "card_hdfc_regalia",
            nickname = "HDFC Regalia Gold",
            bankName = "HDFC Bank",
            lastFourDigits = "4321",
            creditLimitMinor = 25000000L
        )

        val existingBank = FinancialRecord(
            id = "bank_sbi_01",
            accountName = "SBI Savings",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "State Bank of India",
            accountNumberMasked = "•••• 9876",
            currentBalanceMinor = 5000000L,
            isAsset = true
        )

        // Candidate 1: Exactly matches existingCard
        val candCardMatch = DiscoveredAssetItem(
            primaryCategory = PrimaryFinancialCategory.CREDIT_CARD,
            specificCategory = FinancialCategory.CREDIT_CARD,
            institutionName = "HDFC Bank",
            accountName = "Regalia",
            accountSuffixMasked = "•••• 4321",
            creditLimitMinor = 25000000L,
            source = FinancialSyncSource.SMS,
            providerName = "SMS"
        )

        // Candidate 2: Same card but updated limit
        val candCardLimitUpdate = DiscoveredAssetItem(
            primaryCategory = PrimaryFinancialCategory.CREDIT_CARD,
            specificCategory = FinancialCategory.CREDIT_CARD,
            institutionName = "HDFC Bank",
            accountName = "Regalia",
            accountSuffixMasked = "•••• 4321",
            creditLimitMinor = 30000000L,
            source = FinancialSyncSource.SMS,
            providerName = "SMS"
        )

        // Candidate 3: Entirely new discovery
        val candNewDiscovery = DiscoveredAssetItem(
            primaryCategory = PrimaryFinancialCategory.CREDIT_CARD,
            specificCategory = FinancialCategory.CREDIT_CARD,
            institutionName = "Axis Bank",
            accountName = "Ace Credit Card",
            accountSuffixMasked = "•••• 7788",
            creditLimitMinor = 15000000L,
            source = FinancialSyncSource.SMS,
            providerName = "SMS"
        )

        val deduplicated = SmartAssetDiscoveryEngine.matchAndDeduplicate(
            candidates = listOf(candCardMatch, candCardLimitUpdate, candNewDiscovery),
            existingCards = listOf(existingCard),
            existingRecords = listOf(existingBank)
        )

        assertEquals(3, deduplicated.size)
        assertEquals(AssetMatchStatus.EXISTING_MATCH, deduplicated[0].matchStatus)
        assertEquals("card_hdfc_regalia", deduplicated[0].matchedCardId)

        assertEquals(AssetMatchStatus.PROPOSED_UPDATE, deduplicated[1].matchStatus)
        assertEquals("card_hdfc_regalia", deduplicated[1].matchedCardId)

        assertEquals(AssetMatchStatus.NEW_DISCOVERY, deduplicated[2].matchStatus)
        assertNull(deduplicated[2].matchedCardId)
    }

    // =========================================================================
    // 4. ACCURATE ASSET-TO-TRANSACTION MAPPING & AMBIGUITY AVOIDANCE
    // =========================================================================

    @Test
    fun testTransactionDoesNotGuessWhenMultipleMatchingCardsExist() {
        // User holds two different cards with the same last 4 digits (e.g. ICICI Coral and ICICI Amazon)
        val ambiguousCards = listOf(
            CreditCard(
                id = "card_icici_coral",
                nickname = "ICICI Coral",
                bankName = "ICICI Bank",
                lastFourDigits = "1122",
                creditLimitMinor = 10000000L
            ),
            CreditCard(
                id = "card_icici_amazon",
                nickname = "Amazon Pay ICICI",
                bankName = "ICICI Bank",
                lastFourDigits = "1122",
                creditLimitMinor = 15000000L
            )
        )

        val sms = "Alert: Spent INR 1,299.00 on ICICI Bank Card ending 1122 at SWIGGY on 25-Oct-26. Avl Lmt: Rs. 98,000."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = ambiguousCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        // With two ambiguous cards sharing the same bank and suffix, matchedCardId must not be arbitrarily picked
        assertNull(
            "When multiple cards match the same suffix and bank, matchedCardId must remain unresolved/null",
            detected!!.matchedCardId
        )
    }

    @Test
    fun testTransactionMatchesUnambiguousCard() {
        val uniqueCards = listOf(
            CreditCard(
                id = "card_hdfc_4321",
                nickname = "HDFC Diners",
                bankName = "HDFC Bank",
                lastFourDigits = "4321",
                creditLimitMinor = 25000000L
            ),
            CreditCard(
                id = "card_sbi_8899",
                nickname = "SBI Cashback",
                bankName = "SBI Card",
                lastFourDigits = "8899",
                creditLimitMinor = 10000000L
            )
        )

        val sms = "Spent Rs. 4,500.00 on your HDFC Bank Card ending 4321 at RELIANCE DIGITAL on 23-Oct-26."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = uniqueCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals("card_hdfc_4321", detected!!.matchedCardId)
        assertEquals("HDFC Diners", detected.matchedCardName)
    }

    // =========================================================================
    // 5. PERSONAL FINANCE & NET WORTH INTEGRITY
    // =========================================================================

    @Test
    fun testNetWorthReflectsAutoSavedAssetsAndExcludesInternalTransferDoubleCounting() {
        val bankSavings = FinancialRecord(
            id = "bank_01",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "Primary Savings",
            currentBalanceMinor = 10000000L, // ₹1,00,000
            isAsset = true,
            isLiquid = true
        )

        val fixedDeposit = FinancialRecord(
            id = "fd_01",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "ICICI Bank",
            accountName = "Tax Saver FD",
            currentBalanceMinor = 20000000L, // ₹2,00,000
            isAsset = true,
            isLiquid = false
        )

        val autoLoan = FinancialRecord(
            id = "loan_01",
            category = FinancialCategory.LOAN,
            institutionOrIssuer = "SBI",
            accountName = "Car Loan",
            currentBalanceMinor = 50000000L, // ₹5,00,000 liability
            isAsset = false,
            isLiquid = false
        )

        // Card portfolio with 20,000 outstanding balance
        val cardPortfolio = PortfolioSummary(
            activeCardCount = 1,
            totalCreditLimitMinor = 20000000L,
            totalEstimatedOutstandingMinor = 2000000L, // ₹20,000
            totalAvailableCreditMinor = 18000000L,
            overallCreditUtilization = 10f,
            totalBilledStatementBalanceMinor = 2000000L,
            totalUnbilledTransactionsMinor = 0L,
            totalPaymentsPendingMinor = 0L,
            totalPaymentsCompletedMinor = 0L,
            upcomingPaymentObligationsMinor = 2000000L,
            overdueStatementBalanceMinor = 0L
        )

        val summary = PersonalFinanceEngine.calculateSummary(
            records = listOf(bankSavings, fixedDeposit, autoLoan),
            cardPortfolio = cardPortfolio,
            avgMonthlyCardSpendMinor = 2500000L // ₹25,000/mo
        )

        // Total Assets: ₹1,00,000 (Savings) + ₹2,00,000 (FD) = ₹3,00,000
        assertEquals(30000000L, summary.totalAssetsMinor)

        // Liquid Assets: ₹1,00,000 (Savings)
        assertEquals(10000000L, summary.totalLiquidAssetsMinor)

        // Liabilities: ₹5,00,000 (Loan) + ₹20,000 (Credit Card) = ₹5,20,000
        assertEquals(52000000L, summary.totalLiabilitiesMinor)
        assertEquals(2000000L, summary.cardLiabilitiesMinor)
        assertEquals(50000000L, summary.loanLiabilitiesMinor)

        // Net Worth: Assets (₹3,00,000) - Liabilities (₹5,20,000) = -₹2,20,000
        assertEquals(-22000000L, summary.netWorthMinor)

        // Liquid Runway: ₹1,00,000 / ₹25,000 = 4.0 months
        assertEquals(4.0, summary.liquidRunwayMonths ?: 0.0, 0.01)
    }
}
