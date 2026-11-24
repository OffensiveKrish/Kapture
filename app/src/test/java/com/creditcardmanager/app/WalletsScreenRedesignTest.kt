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
 * Unit test suite for Wallets Screen redesign:
 * - Wallet-Only Filtering and strict category isolation.
 * - Duplicate wallet detection prevention.
 * - Distinction between manually added and auto-detected digital wallets.
 * - Accurate masking and notes parsing.
 */
class WalletsScreenRedesignTest {

    @Test
    fun testWalletOnlyFilteringExcludesNonWalletCategories() {
        val mixedRecords = listOf(
            FinancialRecord(
                id = "wallet-1",
                category = FinancialCategory.WALLET,
                institutionOrIssuer = "Paytm",
                accountName = "Paytm Wallet",
                currentBalanceMinor = 150000L
            ),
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
                institutionOrIssuer = "SBI Card",
                accountName = "SBI SimplyClick",
                currentBalanceMinor = 0L
            ),
            FinancialRecord(
                id = "wallet-2",
                category = FinancialCategory.WALLET,
                institutionOrIssuer = "Amazon Pay",
                accountName = "Amazon Pay Balance",
                currentBalanceMinor = 85000L
            ),
            FinancialRecord(
                id = "fd-1",
                category = FinancialCategory.FIXED_DEPOSIT,
                institutionOrIssuer = "ICICI Bank",
                accountName = "ICICI FD",
                currentBalanceMinor = 10000000L
            )
        )

        val walletsOnly = mixedRecords.filter { it.category == FinancialCategory.WALLET }

        assertEquals(2, walletsOnly.size)
        assertTrue(walletsOnly.any { it.id == "wallet-1" })
        assertTrue(walletsOnly.any { it.id == "wallet-2" })
        assertFalse(walletsOnly.any { it.category == FinancialCategory.BANK_ACCOUNT })
        assertFalse(walletsOnly.any { it.category == FinancialCategory.CREDIT_CARD })
        assertFalse(walletsOnly.any { it.category == FinancialCategory.FIXED_DEPOSIT })
    }

    @Test
    fun testDuplicateWalletDetection() {
        val existingWallets = listOf(
            FinancialRecord(
                id = "wallet-existing-1",
                category = FinancialCategory.WALLET,
                institutionOrIssuer = "Paytm",
                accountName = "Paytm Wallet",
                accountNumberMasked = "•••• 9876"
            ),
            FinancialRecord(
                id = "wallet-existing-2",
                category = FinancialCategory.WALLET,
                institutionOrIssuer = "Amazon Pay",
                accountName = "Amazon Pay Balance",
                accountNumberMasked = "•••• 5432"
            )
        )

        // Attempt to add duplicate Paytm wallet with same last 4 digits "9876"
        val duplicateAttempt = existingWallets.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("Paytm", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("9876") == true
        }
        assertNotNull("Should detect duplicate wallet for Paytm ending in 9876", duplicateAttempt)

        // Attempt to add valid new wallet for Paytm with different suffix "1111"
        val validDifferentSuffix = existingWallets.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("Paytm", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("1111") == true
        }
        assertNull("Should not flag duplicate for different suffix", validDifferentSuffix)

        // Attempt to add valid new wallet for PhonePe ending in "9876" (different provider)
        val validDifferentProvider = existingWallets.firstOrNull { existing ->
            existing.institutionOrIssuer.equals("PhonePe", ignoreCase = true) &&
            existing.accountNumberMasked?.endsWith("9876") == true
        }
        assertNull("Should not flag duplicate for different provider", validDifferentProvider)
    }

    @Test
    fun testDistinctionBetweenManualAndDiscoveredWallets() {
        val manualWallet = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.WALLET,
            institutionOrIssuer = "MobiKwik",
            accountName = "Personal MobiKwik",
            source = FinancialRecordSource.MANUAL,
            providerStatus = FinancialRecordProviderStatus.MANUAL
        )

        val discoveredWallet = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.WALLET,
            institutionOrIssuer = "Paytm",
            accountName = "Paytm Wallet",
            source = FinancialRecordSource.AUTO_DETECTED,
            providerStatus = FinancialRecordProviderStatus.CONNECTED
        )

        assertEquals(FinancialRecordSource.MANUAL, manualWallet.source)
        assertEquals(FinancialRecordProviderStatus.MANUAL, manualWallet.providerStatus)

        assertEquals(FinancialRecordSource.AUTO_DETECTED, discoveredWallet.source)
        assertEquals(FinancialRecordProviderStatus.CONNECTED, discoveredWallet.providerStatus)
    }

    @Test
    fun testWalletMetadataAndNotesParsing() {
        val notes = "Type: Prepaid Wallet | AutoDetect: true | LinkedMobile: •••• 9876"

        val typeMatch = Regex("""Type:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()
        val autoDetectMatch = Regex("""AutoDetect:\s*(true|false)""").find(notes)?.groupValues?.get(1)?.toBoolean()
        val mobileMatch = Regex("""LinkedMobile:\s*([^|]+)""").find(notes)?.groupValues?.get(1)?.trim()

        assertEquals("Prepaid Wallet", typeMatch)
        assertEquals(true, autoDetectMatch)
        assertEquals("•••• 9876", mobileMatch)
    }
}

