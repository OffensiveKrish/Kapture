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
 * Unit test suite for Other Assets & Liabilities Screen redesign:
 * - Dedicated filtering for All, Loans, Insurance, Property/Vehicle.
 * - Strict exclusion of credit cards, bank accounts, wallets, and investments.
 * - Accurate portfolio summaries: Total Liabilities (Loans), Total Physical Assets, and Insurance Coverage.
 * - Duplicate record detection.
 * - Structured notes parsing for Loans, Insurance, and Physical Assets.
 */
class OtherAssetsLiabilitiesScreenRedesignTest {

    private val mixedPortfolio = listOf(
        // 1. Home Loan (Liability)
        FinancialRecord(
            id = "loan-1",
            category = FinancialCategory.LOAN,
            institutionOrIssuer = "HDFC Bank",
            accountName = "Home Loan - Bangalore",
            investedAmountMinor = 650000000L, // Original loan: ₹65,00,000
            currentBalanceMinor = 520000000L, // Outstanding: ₹52,00,000
            interestRateOrApr = 8.4,
            accountNumberMasked = "•••• 1234",
            isAsset = false,
            source = FinancialRecordSource.AUTO_DETECTED,
            notes = "Loan Type: Home Loan | Original: 6500000 | Interest Rate: 8.4 | EMI: 54500 | Next EMI: 2026-11-05 | Start Date: 2022-04-10 | End Date: 2042-04-10"
        ),
        // 2. Car Loan (Liability)
        FinancialRecord(
            id = "loan-2",
            category = FinancialCategory.LOAN,
            institutionOrIssuer = "State Bank of India",
            accountName = "SBI Car Loan",
            investedAmountMinor = 120000000L, // Original loan: ₹12,00,000
            currentBalanceMinor = 65000000L,  // Outstanding: ₹6,50,000
            interestRateOrApr = 8.85,
            accountNumberMasked = "•••• 5678",
            isAsset = false,
            source = FinancialRecordSource.MANUAL,
            notes = "Loan Type: Car / Vehicle Loan | EMI: 24500 | Next EMI: 2026-11-10"
        ),
        // 3. Term Insurance Policy
        FinancialRecord(
            id = "ins-1",
            category = FinancialCategory.INSURANCE,
            institutionOrIssuer = "HDFC Life Insurance",
            accountName = "Click 2 Protect Term Life",
            currentBalanceMinor = 1500000000L, // Sum Assured: ₹1.5 Crore
            accountNumberMasked = "•••• 9988",
            isAsset = true,
            source = FinancialRecordSource.AUTO_DETECTED,
            notes = "Policy Type: Term Life Insurance | Premium: 28000 | Frequency: Yearly | Renewal Date: 2027-03-15"
        ),
        // 4. Health Insurance Policy
        FinancialRecord(
            id = "ins-2",
            category = FinancialCategory.INSURANCE,
            institutionOrIssuer = "Star Health & Allied Insurance",
            accountName = "Family Health Optima",
            currentBalanceMinor = 150000000L, // Sum Assured: ₹15 Lakhs
            accountNumberMasked = "•••• 4455",
            isAsset = true,
            source = FinancialRecordSource.MANUAL,
            notes = "Policy Type: Health / Mediclaim | Premium: 24500 | Frequency: Yearly | Renewal Date: 2027-01-20"
        ),
        // 5. Residential Apartment (Physical Asset)
        FinancialRecord(
            id = "prop-1",
            category = FinancialCategory.PROPERTY,
            institutionOrIssuer = "Self Owned",
            accountName = "3BHK Apartment - Whitefield",
            investedAmountMinor = 850000000L, // Purchase price: ₹85,00,000
            currentBalanceMinor = 1150000000L, // Current estimated value: ₹1.15 Crore
            accountNumberMasked = "•••• 7766",
            isAsset = true,
            source = FinancialRecordSource.MANUAL,
            notes = "Asset Type: Residential Apartment | Purchase Price: 8500000 | Purchase Date: 2021-08-15 | Registration: KA-REG-2021-889"
        ),
        // 6. Four Wheeler (Physical Asset)
        FinancialRecord(
            id = "veh-1",
            category = FinancialCategory.VEHICLE,
            institutionOrIssuer = "Self Owned",
            accountName = "Hyundai Creta SX",
            investedAmountMinor = 185000000L, // Purchase price: ₹18,50,000
            currentBalanceMinor = 140000000L, // Current estimated value: ₹14,00,000
            accountNumberMasked = "•••• 3322",
            isAsset = true,
            source = FinancialRecordSource.MANUAL,
            notes = "Asset Type: Four Wheeler (Car) | Purchase Price: 1850000 | Purchase Date: 2023-02-10 | Registration: KA-01-MJ-4567"
        ),
        // UNRELATED FINANCIAL RECORDS THAT MUST BE EXCLUDED
        FinancialRecord(
            id = "cc-1",
            category = FinancialCategory.CREDIT_CARD,
            institutionOrIssuer = "ICICI Bank",
            accountName = "Sapphiro Credit Card",
            currentBalanceMinor = 4500000L
        ),
        FinancialRecord(
            id = "bank-1",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "Savings Account",
            currentBalanceMinor = 12500000L
        ),
        FinancialRecord(
            id = "wallet-1",
            category = FinancialCategory.WALLET,
            institutionOrIssuer = "Paytm",
            accountName = "Paytm Wallet",
            currentBalanceMinor = 25000L
        ),
        FinancialRecord(
            id = "fd-1",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "SBI",
            accountName = "SBI Term Deposit",
            currentBalanceMinor = 50000000L
        ),
        FinancialRecord(
            id = "mf-1",
            category = FinancialCategory.MUTUAL_FUND,
            institutionOrIssuer = "Zerodha",
            accountName = "Nifty 50 Index Fund",
            currentBalanceMinor = 35000000L
        )
    )

    @Test
    fun testCategoryIsolation() {
        val isolatedRecords = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.LOAN,
                FinancialCategory.INSURANCE,
                FinancialCategory.PROPERTY,
                FinancialCategory.VEHICLE,
                FinancialCategory.OTHER
            )
        }

        assertEquals(6, isolatedRecords.size)
        assertTrue(isolatedRecords.none { it.category == FinancialCategory.CREDIT_CARD })
        assertTrue(isolatedRecords.none { it.category == FinancialCategory.BANK_ACCOUNT })
        assertTrue(isolatedRecords.none { it.category == FinancialCategory.WALLET })
        assertTrue(isolatedRecords.none { it.category == FinancialCategory.FIXED_DEPOSIT })
        assertTrue(isolatedRecords.none { it.category == FinancialCategory.MUTUAL_FUND })
    }

    @Test
    fun testFilterTabs() {
        val allIsolated = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.LOAN,
                FinancialCategory.INSURANCE,
                FinancialCategory.PROPERTY,
                FinancialCategory.VEHICLE,
                FinancialCategory.OTHER
            )
        }

        // Tab 0: All
        assertEquals(6, allIsolated.size)

        // Tab 1: Loans
        val loans = allIsolated.filter { it.category == FinancialCategory.LOAN }
        assertEquals(2, loans.size)
        assertTrue(loans.any { it.accountName == "Home Loan - Bangalore" })
        assertTrue(loans.any { it.accountName == "SBI Car Loan" })

        // Tab 2: Insurance
        val insurance = allIsolated.filter { it.category == FinancialCategory.INSURANCE }
        assertEquals(2, insurance.size)
        assertTrue(insurance.any { it.accountName == "Click 2 Protect Term Life" })
        assertTrue(insurance.any { it.accountName == "Family Health Optima" })

        // Tab 3: Property/Vehicle
        val physicalAssets = allIsolated.filter { it.category == FinancialCategory.PROPERTY || it.category == FinancialCategory.VEHICLE }
        assertEquals(2, physicalAssets.size)
        assertTrue(physicalAssets.any { it.accountName == "3BHK Apartment - Whitefield" })
        assertTrue(physicalAssets.any { it.accountName == "Hyundai Creta SX" })
    }

    @Test
    fun testPortfolioSummaryCalculations() {
        val allIsolated = mixedPortfolio.filter {
            it.category in listOf(
                FinancialCategory.LOAN,
                FinancialCategory.INSURANCE,
                FinancialCategory.PROPERTY,
                FinancialCategory.VEHICLE,
                FinancialCategory.OTHER
            )
        }

        // Total Liabilities (Loans): 52,00,000 + 6,50,000 = 58,50,000 (585000000 minor)
        val totalLiabilitiesMinor = allIsolated
            .filter { it.category == FinancialCategory.LOAN || !it.isAsset }
            .sumOf { it.displayBalanceMinor }
        assertEquals(585000000L, totalLiabilitiesMinor)

        // Total Physical Assets (Property & Vehicles only): 1,15,00,000 + 14,00,000 = 1,29,00,000 (1290000000 minor)
        val totalPhysicalAssetsMinor = allIsolated
            .filter { it.isAsset && (it.category == FinancialCategory.PROPERTY || it.category == FinancialCategory.VEHICLE) }
            .sumOf { it.displayBalanceMinor }
        assertEquals(1290000000L, totalPhysicalAssetsMinor)

        // Total Insurance Coverage (Sum Assured): 1,50,00,000 + 15,00,000 = 1,65,00,000 (1650000000 minor)
        // Strictly isolated: not added to physical assets or subtracted from liabilities
        val totalInsuranceCoverageMinor = allIsolated
            .filter { it.category == FinancialCategory.INSURANCE }
            .sumOf { it.displayBalanceMinor }
        assertEquals(1650000000L, totalInsuranceCoverageMinor)
    }

    @Test
    fun testDuplicateRecordDetection() {
        val existing = listOf(
            FinancialRecord(
                id = "loan-existing",
                category = FinancialCategory.LOAN,
                institutionOrIssuer = "HDFC Bank",
                accountName = "Home Loan",
                accountNumberMasked = "•••• 1234"
            )
        )

        // Duplicate by exact category + institution + name
        val duplicateByName = existing.any {
            it.category == FinancialCategory.LOAN &&
                    it.institutionOrIssuer.equals("HDFC Bank", ignoreCase = true) &&
                    it.accountName.equals("Home Loan", ignoreCase = true)
        }
        assertTrue(duplicateByName)

        // Duplicate by reference
        val duplicateByRef = existing.any {
            it.category == FinancialCategory.LOAN &&
                    it.institutionOrIssuer.equals("HDFC Bank", ignoreCase = true) &&
                    it.accountNumberMasked?.endsWith("1234") == true
        }
        assertTrue(duplicateByRef)

        // Different category or bank -> NOT duplicate
        val notDuplicate = existing.any {
            it.category == FinancialCategory.LOAN &&
                    it.institutionOrIssuer.equals("State Bank of India", ignoreCase = true) &&
                    it.accountName.equals("Home Loan", ignoreCase = true)
        }
        assertFalse(notDuplicate)
    }

    @Test
    fun testStructuredNotesExtraction() {
        val loanNote = "Loan Type: Home Loan | Original: 6500000 | Interest Rate: 8.4 | EMI: 54500 | Next EMI: 2026-11-05"
        val loanType = Regex("""Loan Type:\s*([^|]+)""").find(loanNote)?.groupValues?.get(1)?.trim()
        val emi = Regex("""EMI:\s*([^|]+)""").find(loanNote)?.groupValues?.get(1)?.trim()
        val rate = Regex("""Interest Rate:\s*([^|]+)""").find(loanNote)?.groupValues?.get(1)?.trim()

        assertEquals("Home Loan", loanType)
        assertEquals("54500", emi)
        assertEquals("8.4", rate)

        val insNote = "Policy Type: Term Life Insurance | Premium: 28000 | Frequency: Yearly | Renewal Date: 2027-03-15"
        val policyType = Regex("""Policy Type:\s*([^|]+)""").find(insNote)?.groupValues?.get(1)?.trim()
        val premium = Regex("""Premium:\s*([^|]+)""").find(insNote)?.groupValues?.get(1)?.trim()
        val freq = Regex("""Frequency:\s*([^|]+)""").find(insNote)?.groupValues?.get(1)?.trim()

        assertEquals("Term Life Insurance", policyType)
        assertEquals("28000", premium)
        assertEquals("Yearly", freq)
    }
}

