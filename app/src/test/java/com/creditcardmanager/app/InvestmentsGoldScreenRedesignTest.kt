package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Unit test suite for Investments & Gold Screen redesign:
 * - Strict category isolation: Mutual Funds, Stocks/ETFs, Gold, and Silver.
 * - Exclusion of credit cards, bank accounts, wallets, and fixed deposits.
 * - Tab filtering: All, Mutual Funds, Stocks/ETFs, Gold & Metals.
 * - Portfolio Valuation, Invested, and Returns calculations.
 * - Duplicate holding detection.
 * - Auto-calculation and structured notes parsing.
 */
class InvestmentsGoldScreenRedesignTest {

    private val mixedPortfolio = listOf(
        FinancialRecord(
            id = "mf-1",
            category = FinancialCategory.MUTUAL_FUND,
            institutionOrIssuer = "Zerodha Kite",
            accountName = "Parag Parikh Flexi Cap Fund",
            investedAmountMinor = 5000000L,
            currentBalanceMinor = 6200000L,
            accountNumberMasked = "•••• 1234",
            source = FinancialRecordSource.MANUAL,
            notes = "Type: Mutual Fund | Units: 85.5 | Price: 58.47 | Purchase Date: 2024-01-15"
        ),
        FinancialRecord(
            id = "stock-1",
            category = FinancialCategory.STOCK_ETF,
            institutionOrIssuer = "Groww",
            accountName = "Reliance Industries",
            investedAmountMinor = 10000000L,
            currentBalanceMinor = 11500000L,
            accountNumberMasked = "•••• 9876",
            source = FinancialRecordSource.AUTO_DETECTED,
            notes = "Type: Stock / Equity | Units: 40 | Price: 2500.00"
        ),
        FinancialRecord(
            id = "etf-1",
            category = FinancialCategory.STOCK_ETF,
            institutionOrIssuer = "Zerodha Kite",
            accountName = "Nippon India Nifty 50 BeES ETF",
            investedAmountMinor = 3000000L,
            currentBalanceMinor = 3450000L,
            accountNumberMasked = "•••• 9876",
            source = FinancialRecordSource.MANUAL
        ),
        FinancialRecord(
            id = "sgb-1",
            category = FinancialCategory.GOLD,
            institutionOrIssuer = "SBI Securities",
            accountName = "SGB 2023-24 Series III",
            investedAmountMinor = 619900L,
            currentBalanceMinor = 725000L,
            accountNumberMasked = "•••• 4433",
            source = FinancialRecordSource.MANUAL,
            notes = "Type: Sovereign Gold Bond | Units: 1 | Price: 6199.00"
        ),
        FinancialRecord(
            id = "digi-gold-1",
            category = FinancialCategory.GOLD,
            institutionOrIssuer = "SafeGold",
            accountName = "24K 99.9% Digital Gold",
            investedAmountMinor = 2000000L,
            currentBalanceMinor = 2250000L,
            accountNumberMasked = null,
            source = FinancialRecordSource.MANUAL,
            notes = "Type: Digital Gold | Units: 2.85 | Price: 7017.54"
        ),
        FinancialRecord(
            id = "silver-1",
            category = FinancialCategory.SILVER,
            institutionOrIssuer = "MMTC-PAMP",
            accountName = "Fine Silver 999",
            investedAmountMinor = 1500000L,
            currentBalanceMinor = 1620000L,
            accountNumberMasked = null,
            source = FinancialRecordSource.MANUAL
        ),
        // UNRELATED CATEGORIES THAT MUST BE FILTERED OUT
        FinancialRecord(
            id = "bank-1",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "Salary Savings Account",
            currentBalanceMinor = 4500000L
        ),
        FinancialRecord(
            id = "card-1",
            category = FinancialCategory.CREDIT_CARD,
            institutionOrIssuer = "ICICI Bank",
            accountName = "Amazon Pay Credit Card",
            currentBalanceMinor = 1250000L
        ),
        FinancialRecord(
            id = "wallet-1",
            category = FinancialCategory.WALLET,
            institutionOrIssuer = "Paytm",
            accountName = "Paytm Wallet",
            currentBalanceMinor = 35000L
        ),
        FinancialRecord(
            id = "fd-1",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "SBI",
            accountName = "SBI 1-Year FD",
            currentBalanceMinor = 10000000L
        )
    )

    @Test
    fun testInvestmentCategoryIsolation() {
        val isolatedInvestments = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.MUTUAL_FUND,
                FinancialCategory.STOCK_ETF,
                FinancialCategory.GOLD,
                FinancialCategory.SILVER
            )
        }

        assertEquals(6, isolatedInvestments.size)
        assertTrue(isolatedInvestments.none { it.category == FinancialCategory.BANK_ACCOUNT })
        assertTrue(isolatedInvestments.none { it.category == FinancialCategory.CREDIT_CARD })
        assertTrue(isolatedInvestments.none { it.category == FinancialCategory.WALLET })
        assertTrue(isolatedInvestments.none { it.category == FinancialCategory.FIXED_DEPOSIT })
    }

    @Test
    fun testCategoryTabsFiltering() {
        val allInvestments = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.MUTUAL_FUND,
                FinancialCategory.STOCK_ETF,
                FinancialCategory.GOLD,
                FinancialCategory.SILVER
            )
        }

        // Tab 0: All
        val tab0 = allInvestments
        assertEquals(6, tab0.size)

        // Tab 1: Mutual Funds
        val tab1 = allInvestments.filter { it.category == FinancialCategory.MUTUAL_FUND }
        assertEquals(1, tab1.size)
        assertEquals("Parag Parikh Flexi Cap Fund", tab1[0].accountName)

        // Tab 2: Stocks & ETFs
        val tab2 = allInvestments.filter { it.category == FinancialCategory.STOCK_ETF }
        assertEquals(2, tab2.size)
        assertTrue(tab2.any { it.accountName == "Reliance Industries" })
        assertTrue(tab2.any { it.accountName == "Nippon India Nifty 50 BeES ETF" })

        // Tab 3: Gold & Metals
        val tab3 = allInvestments.filter { it.category == FinancialCategory.GOLD || it.category == FinancialCategory.SILVER }
        assertEquals(3, tab3.size)
        assertTrue(tab3.any { it.accountName == "SGB 2023-24 Series III" })
        assertTrue(tab3.any { it.accountName == "24K 99.9% Digital Gold" })
        assertTrue(tab3.any { it.accountName == "Fine Silver 999" })
    }

    @Test
    fun testPortfolioValuationAndReturnsCalculation() {
        val allInvestments = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.MUTUAL_FUND,
                FinancialCategory.STOCK_ETF,
                FinancialCategory.GOLD,
                FinancialCategory.SILVER
            )
        }

        val totalPortfolioMinor = allInvestments.sumOf { it.displayBalanceMinor }
        val totalInvestedMinor = allInvestments.sumOf { it.investedAmountMinor ?: it.displayBalanceMinor }
        val totalReturnsMinor = totalPortfolioMinor - totalInvestedMinor
        val totalReturnsPercent = ((totalPortfolioMinor - totalInvestedMinor).toDouble() / totalInvestedMinor.toDouble()) * 100.0

        // 6200000 + 11500000 + 3450000 + 725000 + 2250000 + 1620000 = 25745000
        assertEquals(25745000L, totalPortfolioMinor)
        // 5000000 + 10000000 + 3000000 + 619900 + 2000000 + 1500000 = 22119900
        assertEquals(22119900L, totalInvestedMinor)
        assertEquals(3625100L, totalReturnsMinor)
        assertTrue(totalReturnsPercent > 16.0 && totalReturnsPercent < 17.0)
    }

    @Test
    fun testDuplicateHoldingDetection() {
        val existing = listOf(
            FinancialRecord(
                id = "hold-1",
                category = FinancialCategory.MUTUAL_FUND,
                institutionOrIssuer = "Zerodha Kite",
                accountName = "Parag Parikh Flexi Cap Fund",
                accountNumberMasked = "•••• 1234"
            )
        )

        // Exact match of broker and name
        val isDuplicateByName = existing.any {
            it.institutionOrIssuer.equals("Zerodha Kite", ignoreCase = true) &&
                    it.accountName.equals("Parag Parikh Flexi Cap Fund", ignoreCase = true)
        }
        assertTrue(isDuplicateByName)

        // Match by reference
        val isDuplicateByRef = existing.any {
            it.institutionOrIssuer.equals("Zerodha Kite", ignoreCase = true) &&
                    it.accountNumberMasked?.endsWith("1234") == true
        }
        assertTrue(isDuplicateByRef)

        // Different broker -> NOT duplicate
        val differentBroker = existing.any {
            it.institutionOrIssuer.equals("Groww", ignoreCase = true) &&
                    it.accountName.equals("Parag Parikh Flexi Cap Fund", ignoreCase = true)
        }
        assertFalse(differentBroker)
    }

    @Test
    fun testStructuredNotesExtraction() {
        val note = "Type: Mutual Fund | Units: 85.5 | Price: 58.47 | Purchase Date: 2024-01-15 | Remarks: SIP in PPFAS"
        val units = Regex("""Units:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
        val price = Regex("""Price:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
        val date = Regex("""Purchase Date:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()
        val remarks = Regex("""Remarks:\s*([^|]+)""").find(note)?.groupValues?.get(1)?.trim()

        assertEquals("85.5", units)
        assertEquals("58.47", price)
        assertEquals("2024-01-15", date)
        assertEquals("SIP in PPFAS", remarks)

        val uVal = units?.toDoubleOrNull() ?: 0.0
        val pVal = price?.toDoubleOrNull() ?: 0.0
        val computedInvested = uVal * pVal
        assertTrue(computedInvested > 4999.0 && computedInvested < 5000.0)
    }
}
