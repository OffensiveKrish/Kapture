package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.finance.PrimaryFinancialCategory
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.screens.finance.formatFinancialSyncTimestamp
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class FinancialDetailsEnhancementTest {

    @Test
    fun testNavigationRoutesExistAndAreCorrect() {
        assertEquals("financial_details", Screen.FinancialDetails.route)
        assertEquals("financial_accounts?category=BANK_ACCOUNT", Screen.FinancialAccounts.createRoute("BANK_ACCOUNT"))
        assertEquals("financial_account_detection", Screen.FinancialAccountDetection.route)
        assertEquals("previously_removed_financial", Screen.PreviouslyRemovedFinancial.route)
    }

    @Test
    fun testExpectedNavigationHierarchyPreservesCreditCardSettings() {
        // Settings -> Financial Details -> Cards (Existing Credit Cards & Billing page)
        val cardsRoute = Screen.CreditCardsBillingSettings.route
        assertEquals("credit_card_settings", cardsRoute)
    }

    @Test
    fun testFormatFinancialSyncTimestamp() {
        // Null or <= 0 timestamp
        assertEquals("Never", formatFinancialSyncTimestamp(null))
        assertEquals("Never", formatFinancialSyncTimestamp(0L))

        // Today's timestamp
        val now = System.currentTimeMillis()
        val formattedToday = formatFinancialSyncTimestamp(now)
        assertTrue("Expected to start with 'Today, ' but got: $formattedToday", formattedToday.startsWith("Today, "))

        // Yesterday's timestamp
        val yesterday = now - (24L * 60 * 60 * 1000L)
        val formattedYesterday = formatFinancialSyncTimestamp(yesterday)
        assertTrue("Expected to start with 'Yesterday, ' or date, got: $formattedYesterday", formattedYesterday.startsWith("Yesterday, "))
    }

    @Test
    fun testAllSupportedFinancialCategoriesCovered() {
        val categories = listOf(
            FinancialCategory.BANK_ACCOUNT,
            FinancialCategory.CREDIT_CARD,
            FinancialCategory.WALLET,
            FinancialCategory.FIXED_DEPOSIT,
            FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF,
            FinancialCategory.EPF,
            FinancialCategory.NPS,
            FinancialCategory.GOVT_SCHEME,
            FinancialCategory.MUTUAL_FUND,
            FinancialCategory.STOCK_ETF,
            FinancialCategory.GOLD,
            FinancialCategory.SILVER,
            FinancialCategory.LOAN,
            FinancialCategory.INSURANCE,
            FinancialCategory.PROPERTY,
            FinancialCategory.VEHICLE,
            FinancialCategory.OTHER
        )

        // Verify all 18 categories resolve cleanly into primary groupings
        for (cat in categories) {
            val primary = PrimaryFinancialCategory.fromFinancialCategory(cat)
            assertNotNull(primary)
        }

        // Verify primary categories match requirements
        val bankAccount = PrimaryFinancialCategory.BANK_ACCOUNT
        assertEquals("Bank Account", bankAccount.displayName)
        assertTrue(bankAccount.subCategories.contains(FinancialCategory.BANK_ACCOUNT))

        val creditCard = PrimaryFinancialCategory.CREDIT_CARD
        assertEquals("Credit Card", creditCard.displayName)
        assertTrue(creditCard.subCategories.contains(FinancialCategory.CREDIT_CARD))

        val wallet = PrimaryFinancialCategory.WALLET
        assertEquals("Wallet", wallet.displayName)
        assertTrue(wallet.subCategories.contains(FinancialCategory.WALLET))

        val fdGovt = PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT
        assertEquals("Fixed Deposit & Govt Schemes", fdGovt.displayName)
        assertTrue(fdGovt.subCategories.contains(FinancialCategory.FIXED_DEPOSIT))
        assertTrue(fdGovt.subCategories.contains(FinancialCategory.PPF))
        assertTrue(fdGovt.subCategories.contains(FinancialCategory.EPF))

        val investments = PrimaryFinancialCategory.INVESTMENTS_GOLD
        assertEquals("Investments & Gold", investments.displayName)
        assertTrue(investments.subCategories.contains(FinancialCategory.MUTUAL_FUND))
        assertTrue(investments.subCategories.contains(FinancialCategory.GOLD))

        val other = PrimaryFinancialCategory.OTHER
        assertEquals("Other", other.displayName)
        assertTrue(other.subCategories.contains(FinancialCategory.LOAN))
        assertTrue(other.subCategories.contains(FinancialCategory.INSURANCE))
    }

    @Test
    fun testUpiIdRegexExtractionPattern() {
        val upiRegex = Regex("\\b[a-zA-Z0-9.\\-_]{2,64}@[a-zA-Z]{2,32}\\b")
        val sampleAlert = "Paid Rs 450 to merchant@okhdfcbank ref 123456 via UPI 9876543210@paytm"
        val matches = upiRegex.findAll(sampleAlert).map { it.value }.toList()

        assertEquals(2, matches.size)
        assertTrue(matches.contains("merchant@okhdfcbank"))
        assertTrue(matches.contains("9876543210@paytm"))
    }
}
