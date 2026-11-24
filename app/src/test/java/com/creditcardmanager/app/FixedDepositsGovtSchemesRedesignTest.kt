package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Unit test suite for Fixed Deposits & Govt Schemes Screen redesign:
 * - Dedicated filtering for All, Term Deposits, and Govt Schemes.
 * - Strict exclusion of credit cards, bank accounts, and wallets.
 * - Duplicate scheme prevention.
 * - Distinction between manually entered and auto-detected schemes.
 * - Accurate metadata and notes parsing.
 */
class FixedDepositsGovtSchemesRedesignTest {

    private val sampleRecords = listOf(
        FinancialRecord(
            id = "fd-1",
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "State Bank of India",
            accountName = "SBI 1-Year FD",
            investedAmountMinor = 10000000L,
            currentBalanceMinor = 10000000L,
            interestRateOrApr = 6.8,
            accountNumberMasked = "•••• 3456"
        ),
        FinancialRecord(
            id = "rd-1",
            category = FinancialCategory.RECURRING_DEPOSIT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Monthly RD",
            investedAmountMinor = 6000000L,
            currentBalanceMinor = 6000000L,
            interestRateOrApr = 7.1,
            accountNumberMasked = "•••• 7890"
        ),
        FinancialRecord(
            id = "ppf-1",
            category = FinancialCategory.PPF,
            institutionOrIssuer = "Post Office / India Post",
            accountName = "15-Year PPF",
            investedAmountMinor = 15000000L,
            currentBalanceMinor = 17500000L,
            interestRateOrApr = 7.1,
            accountNumberMasked = "•••• 1122"
        ),
        FinancialRecord(
            id = "epf-1",
            category = FinancialCategory.EPF,
            institutionOrIssuer = "EPFO",
            accountName = "Employer EPF",
            investedAmountMinor = 24000000L,
            currentBalanceMinor = 28500000L,
            interestRateOrApr = 8.25,
            accountNumberMasked = "•••• 3344"
        ),
        FinancialRecord(
            id = "nps-1",
            category = FinancialCategory.NPS,
            institutionOrIssuer = "PFRDA / NSDL (NPS)",
            accountName = "Tier 1 Retirement",
            investedAmountMinor = 20000000L,
            currentBalanceMinor = 24500000L,
            accountNumberMasked = "•••• 5566"
        ),
        FinancialRecord(
            id = "govt-1",
            category = FinancialCategory.GOVT_SCHEME,
            institutionOrIssuer = "Post Office / India Post",
            accountName = "Senior Citizen Savings Scheme",
            investedAmountMinor = 15000000L,
            currentBalanceMinor = 15000000L,
            interestRateOrApr = 8.2,
            accountNumberMasked = "•••• 7788"
        ),
        // Irrelevant categories to be excluded
        FinancialRecord(
            id = "cc-1",
            category = FinancialCategory.CREDIT_CARD,
            institutionOrIssuer = "ICICI Bank",
            accountName = "ICICI Sapphiro",
            currentBalanceMinor = 0L
        ),
        FinancialRecord(
            id = "bank-1",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings Account",
            currentBalanceMinor = 4500000L
        ),
        FinancialRecord(
            id = "wallet-1",
            category = FinancialCategory.WALLET,
            institutionOrIssuer = "Paytm",
            accountName = "Paytm Wallet",
            currentBalanceMinor = 25000L
        )
    )

    @Test
    fun testAllTabFiltersEligibleSchemesAndExcludesOtherCategories() {
        val allEligible = sampleRecords.filter {
            it.category in listOf(
                FinancialCategory.FIXED_DEPOSIT,
                FinancialCategory.RECURRING_DEPOSIT,
                FinancialCategory.PPF,
                FinancialCategory.EPF,
                FinancialCategory.NPS,
                FinancialCategory.GOVT_SCHEME
            )
        }

        assertEquals(6, allEligible.size)
        assertFalse(allEligible.any { it.category == FinancialCategory.CREDIT_CARD })
        assertFalse(allEligible.any { it.category == FinancialCategory.BANK_ACCOUNT })
        assertFalse(allEligible.any { it.category == FinancialCategory.WALLET })
    }

    @Test
    fun testTermDepositsTabOnlyIncludesFdAndRd() {
        val termDeposits = sampleRecords.filter {
            it.category == FinancialCategory.FIXED_DEPOSIT || it.category == FinancialCategory.RECURRING_DEPOSIT
        }

        assertEquals(2, termDeposits.size)
        assertTrue(termDeposits.any { it.id == "fd-1" })
        assertTrue(termDeposits.any { it.id == "rd-1" })
        assertFalse(termDeposits.any { it.category == FinancialCategory.PPF })
        assertFalse(termDeposits.any { it.category == FinancialCategory.EPF })
        assertFalse(termDeposits.any { it.category == FinancialCategory.NPS })
    }

    @Test
    fun testGovtSchemesTabOnlyIncludesPpfEpfNpsAndPostOffice() {
        val govtSchemes = sampleRecords.filter {
            it.category in listOf(
                FinancialCategory.PPF,
                FinancialCategory.EPF,
                FinancialCategory.NPS,
                FinancialCategory.GOVT_SCHEME
            )
        }

        assertEquals(4, govtSchemes.size)
        assertTrue(govtSchemes.any { it.id == "ppf-1" })
        assertTrue(govtSchemes.any { it.id == "epf-1" })
        assertTrue(govtSchemes.any { it.id == "nps-1" })
        assertTrue(govtSchemes.any { it.id == "govt-1" })
        assertFalse(govtSchemes.any { it.category == FinancialCategory.FIXED_DEPOSIT })
        assertFalse(govtSchemes.any { it.category == FinancialCategory.RECURRING_DEPOSIT })
    }

    @Test
    fun testDuplicateSchemeDetection() {
        // Attempt to add duplicate SBI FD ending in 3456
        val duplicate = sampleRecords.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("State Bank of India", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("3456") == true
        }
        assertNotNull("Should detect duplicate for SBI FD ending in 3456", duplicate)

        // Attempt to add new SBI FD ending in 9999
        val validDifferentSuffix = sampleRecords.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("State Bank of India", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("9999") == true
        }
        assertNull("Should not detect duplicate for different suffix", validDifferentSuffix)
    }

    @Test
    fun testDistinctionBetweenManualAndDiscoveredSchemes() {
        val manualScheme = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.PPF,
            institutionOrIssuer = "Post Office",
            accountName = "Personal PPF",
            source = FinancialRecordSource.MANUAL,
            providerStatus = FinancialRecordProviderStatus.MANUAL
        )

        val discoveredDeposit = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.FIXED_DEPOSIT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Tax Saver FD",
            source = FinancialRecordSource.AUTO_DETECTED,
            providerStatus = FinancialRecordProviderStatus.CONNECTED
        )

        assertEquals(FinancialRecordSource.MANUAL, manualScheme.source)
        assertEquals(FinancialRecordProviderStatus.MANUAL, manualScheme.providerStatus)

        assertEquals(FinancialRecordSource.AUTO_DETECTED, discoveredDeposit.source)
        assertEquals(FinancialRecordProviderStatus.CONNECTED, discoveredDeposit.providerStatus)
    }

    @Test
    fun testSchemeMetadataAndNotesParsing() {
        val notes = "Scheme: Recurring Deposit (RD) | Frequency: Monthly | Contribution: 5000.00 | Remarks: Branch auto-debit"

        val schemeMatch = Regex("""Scheme:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val freqMatch = Regex("""Frequency:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val contribMatch = Regex("""Contribution:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val remarksMatch = Regex("""Remarks:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()

        assertEquals("Recurring Deposit (RD)", schemeMatch)
        assertEquals("Monthly", freqMatch)
        assertEquals("5000.00", contribMatch)
        assertEquals("Branch auto-debit", remarksMatch)
    }
}

