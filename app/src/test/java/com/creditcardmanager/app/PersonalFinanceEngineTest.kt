package com.creditcardmanager.app

import com.creditcardmanager.app.domain.finance.PersonalFinanceEngine
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.PortfolioSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalFinanceEngineTest {

    @Test
    fun testNetWorthCalculation_withLiveCardsAndLoans() {
        val records = listOf(
            FinancialRecord(
                id = "bank_1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "Salary Savings",
                currentBalanceMinor = 1_50_000_00L, // ₹1,50,000
                isAsset = true,
                isLiquid = true
            ),
            FinancialRecord(
                id = "mf_1",
                category = FinancialCategory.MUTUAL_FUND,
                institutionOrIssuer = "Zerodha Coin",
                accountName = "Nifty 50 Index",
                currentBalanceMinor = 3_00_000_00L, // ₹3,00,000
                investedAmountMinor = 2_50_000_00L, // ₹2,50,000
                isAsset = true,
                isLiquid = false
            ),
            FinancialRecord(
                id = "loan_1",
                category = FinancialCategory.LOAN,
                institutionOrIssuer = "SBI",
                accountName = "Home Loan",
                currentBalanceMinor = 10_00_000_00L, // ₹10,00,000
                isAsset = false,
                isLiquid = false
            )
        )

        // Simulated credit card portfolio with ₹50,000 outstanding
        val portfolio = PortfolioSummary(
            activeCardCount = 2,
            totalCreditLimitMinor = 5_00_000_00L,
            totalEstimatedOutstandingMinor = 50_000_00L, // ₹50,000
            totalAvailableCreditMinor = 4_50_000_00L,
            overallCreditUtilization = 10f,
            totalBilledStatementBalanceMinor = 30_000_00L,
            totalUnbilledTransactionsMinor = 20_000_00L,
            totalPaymentsPendingMinor = 0L,
            totalPaymentsCompletedMinor = 0L,
            upcomingPaymentObligationsMinor = 30_000_00L,
            overdueStatementBalanceMinor = 0L
        )

        val summary = PersonalFinanceEngine.calculateSummary(
            records = records,
            cardPortfolio = portfolio,
            avgMonthlyCardSpendMinor = 50_000_00L // ₹50,000 / month
        )

        // Total Assets = ₹1,50,000 + ₹3,00,000 = ₹4,50,000 (45000000 minor)
        assertEquals(4_50_000_00L, summary.totalAssetsMinor)

        // Liquid Assets = ₹1,50,000 (15000000 minor)
        assertEquals(1_50_000_00L, summary.totalLiquidAssetsMinor)

        // Credit Card Liabilities = ₹50,000
        assertEquals(50_000_00L, summary.cardLiabilitiesMinor)

        // Loan Liabilities = ₹10,00,000
        assertEquals(10_00_000_00L, summary.loanLiabilitiesMinor)

        // Total Liabilities = ₹10,50,000 (105000000 minor)
        assertEquals(10_50_000_00L, summary.totalLiabilitiesMinor)

        // Net Worth = ₹4,50,000 - ₹10,50,000 = -₹6,00,000 (-60000000 minor)
        assertEquals(-6_00_000_00L, summary.netWorthMinor)

        // Liquid Runway = ₹1,50,000 / ₹50,000 = 3.0 months
        assertEquals(3.0, summary.liquidRunwayMonths ?: 0.0, 0.01)

        // Category breakdown verification
        assertEquals(1_50_000_00L, summary.categoryBreakdown[FinancialCategory.BANK_ACCOUNT])
        assertEquals(3_00_000_00L, summary.categoryBreakdown[FinancialCategory.MUTUAL_FUND])
    }

    @Test
    fun testPositiveNetWorthAndReturnsCalculation() {
        val mf = FinancialRecord(
            id = "mf_parag",
            category = FinancialCategory.MUTUAL_FUND,
            institutionOrIssuer = "Groww",
            accountName = "Parag Parikh Flexi Cap",
            currentBalanceMinor = 1_25_000_00L, // ₹1,25,000
            investedAmountMinor = 1_00_000_00L, // ₹1,00,000
            isAsset = true,
            isLiquid = false
        )

        // Absolute gain: ₹25,000
        assertEquals(25_000_00L, mf.returnsMinor)

        // Returns percentage: ((125000 - 100000) / 100000) * 100 = 25.0%
        assertEquals(25.0, mf.returnsPercentage ?: 0.0, 0.01)

        val summary = PersonalFinanceEngine.calculateSummary(
            records = listOf(mf),
            cardPortfolio = null
        )

        assertEquals(1_25_000_00L, summary.totalAssetsMinor)
        assertEquals(0L, summary.totalLiabilitiesMinor)
        assertEquals(1_25_000_00L, summary.netWorthMinor)
        assertTrue(summary.isPartialPortfolio) // Only 1 category present
    }

    @Test
    fun testStaleRecordDetection() {
        val eightyDaysAgo = System.currentTimeMillis() - (80L * 24L * 60L * 60L * 1000L)
        val tenDaysAgo = System.currentTimeMillis() - (10L * 24L * 60L * 60L * 1000L)

        val staleRecord = FinancialRecord(
            id = "stale_fd",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "Axis Bank",
            accountName = "1-Year FD",
            currentBalanceMinor = 2_00_000_00L,
            lastUpdatedTimestamp = eightyDaysAgo
        )

        val freshRecord = FinancialRecord(
            id = "fresh_bank",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "ICICI Bank",
            accountName = "Salary",
            currentBalanceMinor = 50_000_00L,
            lastUpdatedTimestamp = tenDaysAgo
        )

        assertTrue(staleRecord.isStale)
        assertFalse(freshRecord.isStale)

        val summary = PersonalFinanceEngine.calculateSummary(
            records = listOf(staleRecord, freshRecord),
            cardPortfolio = null
        )

        assertEquals(1, summary.staleAccountsCount)
    }

    @Test
    fun testZeroDoubleCounting_CreditCardLiabilities() {
        // When user has zero manual loans and ₹1,20,000 credit card balance,
        // liabilities must be solely the credit card balance without manual duplication.
        val records = listOf(
            FinancialRecord(
                id = "bank_primary",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "SBI",
                accountName = "Savings Account",
                currentBalanceMinor = 2_00_000_00L,
                isAsset = true,
                isLiquid = true
            )
        )

        val portfolio = PortfolioSummary(
            activeCardCount = 2,
            totalCreditLimitMinor = 3_00_000_00L,
            totalEstimatedOutstandingMinor = 1_20_000_00L,
            totalAvailableCreditMinor = 1_80_000_00L,
            overallCreditUtilization = 40f,
            totalBilledStatementBalanceMinor = 80_000_00L,
            totalUnbilledTransactionsMinor = 40_000_00L,
            totalPaymentsPendingMinor = 0L,
            totalPaymentsCompletedMinor = 0L,
            upcomingPaymentObligationsMinor = 80_000_00L,
            overdueStatementBalanceMinor = 0L
        )

        val summary = PersonalFinanceEngine.calculateSummary(records, portfolio)

        assertEquals(2_00_000_00L, summary.totalAssetsMinor)
        assertEquals(1_20_000_00L, summary.totalLiabilitiesMinor)
        assertEquals(1_20_000_00L, summary.cardLiabilitiesMinor)
        assertEquals(0L, summary.loanLiabilitiesMinor)
        assertEquals(80_000_00L, summary.netWorthMinor) // 200000 - 120000 = 80000
    }

    @Test
    fun testInsightsBreakdownAndMaturities() {
        val now = System.currentTimeMillis()
        val maturityIn30Days = now + (30L * 24L * 60L * 60L * 1000L)
        val maturityIn90Days = now + (90L * 24L * 60L * 60L * 1000L)

        val records = listOf(
            FinancialRecord(
                id = "bank_1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC",
                accountName = "Savings",
                currentBalanceMinor = 60_000_00L,
                isAsset = true,
                isLiquid = true
            ),
            FinancialRecord(
                id = "fd_1",
                category = FinancialCategory.FIXED_DEPOSIT,
                institutionOrIssuer = "SBI",
                accountName = "Tax Saver FD",
                currentBalanceMinor = 40_000_00L,
                maturityOrDueDate = maturityIn30Days,
                isAsset = true,
                isLiquid = false
            ),
            FinancialRecord(
                id = "fd_2",
                category = FinancialCategory.FIXED_DEPOSIT,
                institutionOrIssuer = "ICICI",
                accountName = "Long Term FD",
                currentBalanceMinor = 50_000_00L,
                maturityOrDueDate = maturityIn90Days,
                isAsset = true,
                isLiquid = false
            ),
            FinancialRecord(
                id = "loan_1",
                category = FinancialCategory.LOAN,
                institutionOrIssuer = "HDFC",
                accountName = "Personal Loan",
                currentBalanceMinor = 25_000_00L,
                isAsset = false,
                isLiquid = false
            )
        )

        val portfolio = PortfolioSummary(
            activeCardCount = 1,
            totalCreditLimitMinor = 1_00_000_00L,
            totalEstimatedOutstandingMinor = 15_000_00L,
            totalAvailableCreditMinor = 85_000_00L,
            overallCreditUtilization = 15f,
            totalBilledStatementBalanceMinor = 10_000_00L,
            totalUnbilledTransactionsMinor = 5_000_00L,
            totalPaymentsPendingMinor = 0L,
            totalPaymentsCompletedMinor = 0L,
            upcomingPaymentObligationsMinor = 10_000_00L,
            overdueStatementBalanceMinor = 0L
        )

        val summary = PersonalFinanceEngine.calculateSummary(
            records = records,
            cardPortfolio = portfolio,
            avgMonthlyCardSpendMinor = 30_000_00L
        )

        // Total Assets = 60k + 40k + 50k = 150k
        assertEquals(150_000_00L, summary.totalAssetsMinor)
        // Liquid Asset percentage = 60k / 150k = 40%
        assertEquals(40.0, summary.liquidAssetPercentage.toDouble(), 0.1)
        assertEquals(60.0, summary.illiquidAssetPercentage.toDouble(), 0.1)

        // Liabilities: Card = 15k, Loan = 25k -> Total = 40k
        assertEquals(40_000_00L, summary.totalLiabilitiesMinor)
        assertEquals(15_000_00L, summary.liabilityBreakdown["Credit Cards"])
        assertEquals(25_000_00L, summary.liabilityBreakdown["Loans & Borrowings"])

        // Upcoming maturity within 60 days: fd_1 only
        assertEquals(1, summary.upcomingMaturitiesCount)

        // Liquid runway: 60k liquid / 30k monthly spend = 2.0 months
        assertEquals(2.0, summary.liquidRunwayMonths ?: 0.0, 0.01)
    }

    @Test
    fun testEmergencyRunway_missingSpendDataReturnsNull() {
        val records = listOf(
            FinancialRecord(
                id = "bank_1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC",
                accountName = "Savings",
                currentBalanceMinor = 50_000_00L,
                isAsset = true,
                isLiquid = true
            )
        )

        // Zero avg spend provided: runway must be null (strict data requirement)
        val summary = PersonalFinanceEngine.calculateSummary(
            records = records,
            cardPortfolio = null,
            avgMonthlyCardSpendMinor = 0L
        )

        assertEquals(null, summary.liquidRunwayMonths)
    }
}

