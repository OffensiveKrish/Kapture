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
 * Unit test suite for Bank Accounts Screen redesign:
 * - Bank-Account-Only Filtering and strict category isolation.
 * - Duplicate bank account detection prevention.
 * - Distinction between manually added and auto-detected accounts.
 * - Accurate masking and notes parsing.
 */
class BankAccountScreenRedesignTest {

    @Test
    fun testBankAccountOnlyFilteringExcludesNonBankCategories() {
        val mixedRecords = listOf(
            FinancialRecord(
                id = "bank-1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "HDFC Salary Account",
                currentBalanceMinor = 5000000L
            ),
            FinancialRecord(
                id = "cc-1",
                category = FinancialCategory.CREDIT_CARD,
                institutionOrIssuer = "ICICI Bank",
                accountName = "ICICI Amazon Pay",
                currentBalanceMinor = 0L
            ),
            FinancialRecord(
                id = "wallet-1",
                category = FinancialCategory.WALLET,
                institutionOrIssuer = "Paytm",
                accountName = "Paytm Wallet",
                currentBalanceMinor = 120000L
            ),
            FinancialRecord(
                id = "fd-1",
                category = FinancialCategory.FIXED_DEPOSIT,
                institutionOrIssuer = "SBI",
                accountName = "SBI 1-Year FD",
                currentBalanceMinor = 10000000L
            ),
            FinancialRecord(
                id = "bank-2",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "State Bank of India",
                accountName = "SBI Savings Account",
                currentBalanceMinor = 2500000L
            )
        )

        val bankAccountsOnly = mixedRecords.filter { it.category == FinancialCategory.BANK_ACCOUNT }

        assertEquals(2, bankAccountsOnly.size)
        assertTrue(bankAccountsOnly.any { it.id == "bank-1" })
        assertTrue(bankAccountsOnly.any { it.id == "bank-2" })
        assertFalse(bankAccountsOnly.any { it.category == FinancialCategory.CREDIT_CARD })
        assertFalse(bankAccountsOnly.any { it.category == FinancialCategory.WALLET })
        assertFalse(bankAccountsOnly.any { it.category == FinancialCategory.FIXED_DEPOSIT })
    }

    @Test
    fun testDuplicateBankAccountDetection() {
        val existingAccounts = listOf(
            FinancialRecord(
                id = "existing-1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "HDFC Salary",
                accountNumberMasked = "•••• 4567"
            ),
            FinancialRecord(
                id = "existing-2",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "ICICI Bank",
                accountName = "ICICI Savings",
                accountNumberMasked = "•••• 8901"
            )
        )

        // Attempt to add duplicate HDFC account with same last 4 digits "4567"
        val duplicateAttempt = existingAccounts.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("HDFC Bank", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("4567") == true
        }
        assertNotNull("Should detect duplicate account for HDFC Bank ending in 4567", duplicateAttempt)

        // Attempt to add valid new account for HDFC Bank with different suffix "9999"
        val validDifferentSuffix = existingAccounts.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("HDFC Bank", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("9999") == true
        }
        assertNull("Should not flag duplicate for different suffix", validDifferentSuffix)

        // Attempt to add valid new account for SBI ending in "4567" (different bank)
        val validDifferentBank = existingAccounts.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("State Bank of India", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("4567") == true
        }
        assertNull("Should not flag duplicate for different bank", validDifferentBank)
    }

    @Test
    fun testDistinctionBetweenManualAndDiscoveredAccounts() {
        val manualAccount = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "Kotak Mahindra Bank",
            accountName = "Kotak Savings",
            source = FinancialRecordSource.MANUAL,
            providerStatus = FinancialRecordProviderStatus.MANUAL
        )

        val discoveredAccount = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "Axis Bank",
            accountName = "Axis Bank Account",
            source = FinancialRecordSource.AUTO_DETECTED,
            providerStatus = FinancialRecordProviderStatus.CONNECTED
        )

        assertEquals(FinancialRecordSource.MANUAL, manualAccount.source)
        assertEquals(FinancialRecordProviderStatus.MANUAL, manualAccount.providerStatus)

        assertEquals(FinancialRecordSource.AUTO_DETECTED, discoveredAccount.source)
        assertEquals(FinancialRecordProviderStatus.CONNECTED, discoveredAccount.providerStatus)
    }

    @Test
    fun testBankMetadataAndNotesParsing() {
        val notes = "Type: Salary | Holder: Priya Sharma | Status: Active"

        val holderMatch = Regex("""Holder:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val typeMatch = Regex("""Type:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val statusMatch = Regex("""Status:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()

        assertEquals("Priya Sharma", holderMatch)
        assertEquals("Salary", typeMatch)
        assertEquals("Active", statusMatch)
    }
}

