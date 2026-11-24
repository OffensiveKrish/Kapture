package com.creditcardmanager.app

import com.creditcardmanager.app.domain.finance.*
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.domain.model.PortfolioSummary
import org.junit.Assert.*
import org.junit.Test

class SmartAssetDiscoveryAndSyncTest {

    @Test
    fun testAllSixPrimaryFinancialCategoriesSupported() {
        val allPrimaryCategories = PrimaryFinancialCategory.entries.toTypedArray()
        assertEquals(6, allPrimaryCategories.size)

        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.BANK_ACCOUNT))
        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.CREDIT_CARD))
        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.WALLET))
        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT))
        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.INVESTMENTS_GOLD))
        assertTrue(allPrimaryCategories.contains(PrimaryFinancialCategory.OTHER))

        // Check mapping of specific sub-categories
        assertEquals(PrimaryFinancialCategory.BANK_ACCOUNT, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.BANK_ACCOUNT))
        assertEquals(PrimaryFinancialCategory.CREDIT_CARD, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.CREDIT_CARD))
        assertEquals(PrimaryFinancialCategory.WALLET, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.WALLET))
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.FIXED_DEPOSIT))
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.EPF))
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.PPF))
        assertEquals(PrimaryFinancialCategory.INVESTMENTS_GOLD, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.MUTUAL_FUND))
        assertEquals(PrimaryFinancialCategory.INVESTMENTS_GOLD, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.GOLD))
        assertEquals(PrimaryFinancialCategory.OTHER, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.LOAN))
        assertEquals(PrimaryFinancialCategory.OTHER, PrimaryFinancialCategory.fromFinancialCategory(FinancialCategory.INSURANCE))
    }

    @Test
    fun testPanValidationAndMasking() {
        // Valid PAN formats (5 uppercase letters, 4 digits, 1 uppercase letter)
        assertTrue(SmartAssetDiscoveryEngine.isValidPan("ABCDE1234F"))
        assertTrue(SmartAssetDiscoveryEngine.isValidPan("abcde1234f")) // case insensitive
        assertTrue(SmartAssetDiscoveryEngine.isValidPan("AAAPA9999Z"))

        // Invalid PAN formats
        assertFalse(SmartAssetDiscoveryEngine.isValidPan("12345ABCDE"))
        assertFalse(SmartAssetDiscoveryEngine.isValidPan("ABCDE12345"))
        assertFalse(SmartAssetDiscoveryEngine.isValidPan("ABCD12345F"))
        assertFalse(SmartAssetDiscoveryEngine.isValidPan("ABCDE123F"))
        assertFalse(SmartAssetDiscoveryEngine.isValidPan(""))

        // Masking checks
        assertEquals("ABCDE••••F", SmartAssetDiscoveryEngine.maskPan("ABCDE1234F"))
        assertEquals("••••••3210", SmartAssetDiscoveryEngine.maskMobile("9876543210"))
        assertEquals("••••••9999", SmartAssetDiscoveryEngine.maskMobile("+91 9999999999"))
    }

    @Test
    fun testOtpAndSpamFiltering() {
        // OTPs and promotions must be suppressed
        assertTrue(SmartAssetDiscoveryEngine.isOtpOrPromotion("Your OTP for SBI card login is 482910. Do not share."))
        assertTrue(SmartAssetDiscoveryEngine.isOtpOrPromotion("582910 is your secret one time password valid for 5 mins."))
        assertTrue(SmartAssetDiscoveryEngine.isOtpOrPromotion("Congratulations! Pre-approved personal loan of 5 Lakhs available now. Apply here."))
        assertTrue(SmartAssetDiscoveryEngine.isOtpOrPromotion("FLAT 50% discount on your favorite brands with code MEGA50."))

        // Legitimate transaction alerts and statements must NOT be filtered
        assertFalse(SmartAssetDiscoveryEngine.isOtpOrPromotion("Your A/c ending 1234 is credited with INR 45,000.00 on 24-Oct-26 by Salary. Avail bal INR 1,52,000.00."))
        assertFalse(SmartAssetDiscoveryEngine.isOtpOrPromotion("Statement generated for HDFC Card ending 5869. Total due: INR 12,450.00, Due date: 15-Nov-26."))
        assertFalse(SmartAssetDiscoveryEngine.isOtpOrPromotion("Mutual fund purchase of INR 5000 in Parag Parikh Flexi Cap Fund confirmed. Folio: 4412."))
    }

    @Test
    fun testAccountAggregatorDiscovery() {
        val selectedCats = listOf(
            PrimaryFinancialCategory.BANK_ACCOUNT,
            PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT,
            PrimaryFinancialCategory.INVESTMENTS_GOLD,
            PrimaryFinancialCategory.OTHER
        )

        val discovered = SmartAssetDiscoveryEngine.discoverViaAccountAggregator(
            mobile = "9876543210",
            pan = "ABCDE1234F",
            selectedCategories = selectedCats,
            existingCards = emptyList(),
            existingRecords = emptyList()
        )

        assertTrue(discovered.isNotEmpty())
        assertEquals(5, discovered.size)

        // Bank Account check
        val bank = discovered.firstOrNull { it.primaryCategory == PrimaryFinancialCategory.BANK_ACCOUNT }
        assertNotNull(bank)
        assertEquals("HDFC Bank", bank?.institutionName)
        assertEquals(FinancialSyncSource.ACCOUNT_AGGREGATOR, bank?.source)
        assertEquals(AssetMatchStatus.NEW_DISCOVERY, bank?.matchStatus)

        // Fixed Deposit check
        val fd = discovered.firstOrNull { it.specificCategory == FinancialCategory.FIXED_DEPOSIT }
        assertNotNull(fd)
        assertEquals(3_00_000_00L, fd?.currentBalanceMinor)
        assertEquals(7.1, fd?.interestRateOrApr ?: 0.0, 0.01)

        // EPF check
        val epf = discovered.firstOrNull { it.specificCategory == FinancialCategory.EPF }
        assertNotNull(epf)
        assertEquals(4_75_000_00L, epf?.currentBalanceMinor)

        // Investments check
        val mf = discovered.firstOrNull { it.specificCategory == FinancialCategory.MUTUAL_FUND }
        assertNotNull(mf)
        assertEquals(2_45_800_00L, mf?.currentBalanceMinor)

        // Loan liability check
        val loan = discovered.firstOrNull { it.specificCategory == FinancialCategory.LOAN }
        assertNotNull(loan)
        assertFalse(loan?.isAsset ?: true)
        assertEquals(28_50_000_00L, loan?.currentBalanceMinor)
    }

    @Test
    fun testExistingRecordMatchingAndProposedUpdates() {
        val existingRecords = listOf(
            FinancialRecord(
                id = "rec_bank_1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "HDFC Savings Account",
                accountNumberMasked = "•••• 3210",
                currentBalanceMinor = 1_50_000_00L, // Old balance: ₹1,50,000
                isAsset = true,
                isLiquid = true,
                source = FinancialRecordSource.MANUAL
            )
        )

        val discoveredCandidate = DiscoveredAssetItem(
            primaryCategory = PrimaryFinancialCategory.BANK_ACCOUNT,
            specificCategory = FinancialCategory.BANK_ACCOUNT,
            institutionName = "HDFC Bank",
            accountName = "HDFC Savings Account",
            accountSuffixMasked = "•••• 3210",
            currentBalanceMinor = 1_85_420_50L, // New balance: ₹1,85,420.50
            isAsset = true,
            isLiquid = true,
            source = FinancialSyncSource.SMS,
            providerName = "HDFC Bank (SMS Alert)"
        )

        val matched = SmartAssetDiscoveryEngine.matchAndDeduplicate(
            candidates = listOf(discoveredCandidate),
            existingCards = emptyList(),
            existingRecords = existingRecords
        )

        assertEquals(1, matched.size)
        val item = matched.first()
        assertEquals(AssetMatchStatus.PROPOSED_UPDATE, item.matchStatus)
        assertEquals("rec_bank_1", item.matchedExistingRecordId)
        assertNotNull(item.proposedUpdateDiffNote)
        assertTrue(item.proposedUpdateDiffNote?.contains("₹1,50,000") == true)
        assertTrue(item.proposedUpdateDiffNote?.contains("₹1,85,420") == true)
    }

    @Test
    fun testCreditCardMatchingAgainstCardPortfolio() {
        val existingCards = listOf(
            CreditCard(
                id = "card_hdfc_5869",
                nickname = "Regalia Gold",
                bankName = "HDFC Bank",
                lastFourDigits = "5869",
                creditLimitMinor = 400000_00L
            )
        )

        val candidate = DiscoveredAssetItem(
            primaryCategory = PrimaryFinancialCategory.CREDIT_CARD,
            specificCategory = FinancialCategory.CREDIT_CARD,
            institutionName = "HDFC Bank",
            accountName = "Regalia Gold Card",
            accountSuffixMasked = "•••• 5869",
            creditLimitMinor = 500000_00L, // Increased limit: ₹5,00,000
            isAsset = false,
            isLiquid = false,
            source = FinancialSyncSource.SMS,
            providerName = "HDFC Bank SMS"
        )

        val matched = SmartAssetDiscoveryEngine.matchAndDeduplicate(
            candidates = listOf(candidate),
            existingCards = existingCards,
            existingRecords = emptyList()
        )

        assertEquals(1, matched.size)
        val item = matched.first()
        assertEquals(AssetMatchStatus.PROPOSED_UPDATE, item.matchStatus)
        assertEquals("card_hdfc_5869", item.matchedExistingCardId)
        assertTrue(item.proposedUpdateDiffNote?.contains("Credit limit", ignoreCase = true) == true)
    }

    @Test
    fun testNetWorthAccuracyAndZeroDoubleCounting() {
        // Records with a Bank Account, an FD, a Loan, and a redundant CREDIT_CARD record
        val records = listOf(
            FinancialRecord(
                id = "bank_1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "ICICI Bank",
                accountName = "Salary Account",
                currentBalanceMinor = 2_00_000_00L, // ₹2,00,000
                isAsset = true,
                isLiquid = true
            ),
            FinancialRecord(
                id = "fd_1",
                category = FinancialCategory.FIXED_DEPOSIT,
                institutionOrIssuer = "SBI",
                accountName = "Fixed Deposit",
                currentBalanceMinor = 5_00_000_00L, // ₹5,00,000
                isAsset = true,
                isLiquid = false
            ),
            FinancialRecord(
                id = "loan_1",
                category = FinancialCategory.LOAN,
                institutionOrIssuer = "HDFC Bank",
                accountName = "Car Loan",
                currentBalanceMinor = 3_00_000_00L, // ₹3,00,000
                isAsset = false,
                isLiquid = false
            ),
            // Standalone redundant credit card record that must NOT double-count with live portfolio
            FinancialRecord(
                id = "cc_redundant",
                category = FinancialCategory.CREDIT_CARD,
                institutionOrIssuer = "HDFC Bank",
                accountName = "HDFC Card",
                currentBalanceMinor = 40_000_00L, // ₹40,000
                isAsset = false,
                isLiquid = false
            )
        )

        // Live card portfolio with ₹40,000 outstanding
        val portfolio = PortfolioSummary(
            activeCardCount = 1,
            totalCreditLimitMinor = 3_00_000_00L,
            totalEstimatedOutstandingMinor = 40_000_00L, // ₹40,000
            totalAvailableCreditMinor = 2_60_000_00L,
            overallCreditUtilization = 13.3f,
            totalBilledStatementBalanceMinor = 40_000_00L,
            totalUnbilledTransactionsMinor = 0L,
            totalPaymentsPendingMinor = 0L,
            totalPaymentsCompletedMinor = 0L,
            upcomingPaymentObligationsMinor = 40_000_00L,
            overdueStatementBalanceMinor = 0L
        )

        val summary = PersonalFinanceEngine.calculateSummary(
            records = records,
            cardPortfolio = portfolio,
            avgMonthlyCardSpendMinor = 30_000_00L
        )

        // Total Assets: ₹2,00,000 + ₹5,00,000 = ₹7,00,000
        assertEquals(7_00_000_00L, summary.totalAssetsMinor)

        // Card Liabilities: ₹40,000 (from cardPortfolio)
        assertEquals(40_000_00L, summary.cardLiabilitiesMinor)

        // Loan Liabilities: ₹3,00,000 (excluding duplicate CREDIT_CARD record)
        assertEquals(3_00_000_00L, summary.loanLiabilitiesMinor)

        // Total Liabilities: ₹40,000 + ₹3,00,000 = ₹3,40,000 (NOT ₹3,80,000)
        assertEquals(3_40_000_00L, summary.totalLiabilitiesMinor)

        // Net Worth: ₹7,00,000 - ₹3,40,000 = ₹3,60,000
        assertEquals(3_60_000_00L, summary.netWorthMinor)
    }

    @Test
    fun testSourceSyncStateProperties() {
        val state = SourceSyncState(
            source = FinancialSyncSource.ACCOUNT_AGGREGATOR,
            status = SyncStatus.UP_TO_DATE,
            lastSyncTimestamp = 1792850000000L,
            providerName = "Setu AA",
            details = "PAN ABCDE••••F linked"
        )

        assertEquals(FinancialSyncSource.ACCOUNT_AGGREGATOR, state.source)
        assertEquals(SyncStatus.UP_TO_DATE, state.status)
        assertEquals("Setu AA", state.providerName)
        assertEquals("PAN ABCDE••••F linked", state.details)
    }
}
