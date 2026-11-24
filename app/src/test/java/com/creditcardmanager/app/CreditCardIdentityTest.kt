package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.ui.components.BankBrandAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditCardIdentityTest {

    @Test
    fun testBankBrandAssetsResolvesMajorBanks() {
        val hdfc = BankBrandAssets.resolve("HDFC Bank", "Millennia")
        assertEquals(BankBrandAssets.BankLogoType.HDFC, hdfc.logoType)
        assertEquals("hdfc", BankBrandAssets.getAssetSlug(hdfc.logoType))

        val sbi = BankBrandAssets.resolve("State Bank of India", "SimplyCLICK")
        assertEquals(BankBrandAssets.BankLogoType.SBI, sbi.logoType)
        assertEquals("sbin", BankBrandAssets.getAssetSlug(sbi.logoType))

        val icici = BankBrandAssets.resolve("ICICI Bank", "Amazon Pay")
        assertEquals(BankBrandAssets.BankLogoType.ICICI, icici.logoType)
        assertEquals("icic", BankBrandAssets.getAssetSlug(icici.logoType))

        val axis = BankBrandAssets.resolve("Axis Bank", "Flipkart")
        assertEquals(BankBrandAssets.BankLogoType.AXIS, axis.logoType)
        assertEquals("utib", BankBrandAssets.getAssetSlug(axis.logoType))

        val amex = BankBrandAssets.resolve("American Express", "Platinum")
        assertEquals(BankBrandAssets.BankLogoType.AMEX, amex.logoType)
        assertEquals("amex", BankBrandAssets.getAssetSlug(amex.logoType))
    }

    @Test
    fun testSameBankCardsAreDistinguishable() {
        val card1 = CreditCard(
            id = "c1",
            nickname = "Regalia Gold",
            bankName = "HDFC Bank",
            lastFourDigits = "1234",
            creditLimitMinor = 50000000L
        )
        val card2 = CreditCard(
            id = "c2",
            nickname = "Swiggy HDFC",
            bankName = "HDFC Bank",
            lastFourDigits = "5678",
            creditLimitMinor = 15000000L
        )

        assertNotEquals(card1.id, card2.id)
        assertNotEquals(card1.displayIdentifier, card2.displayIdentifier)
        assertEquals("•••• 1234", card1.displayIdentifier)
        assertEquals("•••• 5678", card2.displayIdentifier)
        assertEquals("HDFC Bank Regalia Gold", card1.fullName)
        assertEquals("HDFC Bank Swiggy HDFC", card2.fullName)
    }

    @Test
    fun testSearchFilteringByMultipleDimensions() {
        val cards = listOf(
            CreditCard(id = "1", nickname = "Millennia", bankName = "HDFC Bank", lastFourDigits = "0628", network = CardNetwork.VISA, creditLimitMinor = 20000000L),
            CreditCard(id = "2", nickname = "Amazon Pay", bankName = "ICICI Bank", lastFourDigits = "9941", network = CardNetwork.VISA, creditLimitMinor = 30000000L),
            CreditCard(id = "3", nickname = "SimplyCLICK", bankName = "State Bank of India", lastFourDigits = "4412", network = CardNetwork.MASTERCARD, creditLimitMinor = 10000000L),
            CreditCard(id = "4", nickname = "Neo", bankName = "Axis Bank", lastFourDigits = "0628", network = CardNetwork.RUPAY, creditLimitMinor = 15000000L)
        )

        // 1. Search by last 4 digits "0628" matches both HDFC Millennia and Axis Neo
        val byDigits = cards.filter { card ->
            card.lastFourDigits?.contains("0628") == true
        }
        assertEquals(2, byDigits.size)
        assertTrue(byDigits.any { it.id == "1" })
        assertTrue(byDigits.any { it.id == "4" })

        // 2. Search by variant name "Amazon" matches only ICICI Amazon Pay
        val byVariant = cards.filter { card ->
            card.nickname.lowercase().contains("amazon")
        }
        assertEquals(1, byVariant.size)
        assertEquals("2", byVariant.first().id)

        // 3. Search by bank name "HDFC"
        val byBank = cards.filter { card ->
            card.bankName.lowercase().contains("hdfc")
        }
        assertEquals(1, byBank.size)
        assertEquals("1", byBank.first().id)

        // 4. Search by network "Rupay"
        val byNetwork = cards.filter { card ->
            card.network.displayName.lowercase().contains("rupay")
        }
        assertEquals(1, byNetwork.size)
        assertEquals("4", byNetwork.first().id)
    }

    @Test
    fun testStandardPhysicalCardAspectRatio() {
        // Physical credit card ratio standard: 85.60mm / 53.98mm ~= 1.58577
        assertEquals(1.586f, com.creditcardmanager.app.ui.components.STANDARD_CARD_ASPECT_RATIO, 0.001f)
    }

    @Test
    fun testDayOrdinalFormatting() {
        assertEquals("1st", com.creditcardmanager.app.ui.components.formatDayOrdinal(1))
        assertEquals("2nd", com.creditcardmanager.app.ui.components.formatDayOrdinal(2))
        assertEquals("3rd", com.creditcardmanager.app.ui.components.formatDayOrdinal(3))
        assertEquals("4th", com.creditcardmanager.app.ui.components.formatDayOrdinal(4))
        assertEquals("11th", com.creditcardmanager.app.ui.components.formatDayOrdinal(11))
        assertEquals("12th", com.creditcardmanager.app.ui.components.formatDayOrdinal(12))
        assertEquals("13th", com.creditcardmanager.app.ui.components.formatDayOrdinal(13))
        assertEquals("21st", com.creditcardmanager.app.ui.components.formatDayOrdinal(21))
        assertEquals("22nd", com.creditcardmanager.app.ui.components.formatDayOrdinal(22))
        assertEquals("23rd", com.creditcardmanager.app.ui.components.formatDayOrdinal(23))
        assertEquals("28th", com.creditcardmanager.app.ui.components.formatDayOrdinal(28))
    }

    @Test
    fun testEffectiveNetworkResolution() {
        val rupayCard = CreditCard(id = "c1", nickname = "Federal Bank Rupay Card", bankName = "Federal Bank", lastFourDigits = "0628", creditLimitMinor = 5000000L)
        assertEquals(CardNetwork.RUPAY, com.creditcardmanager.app.ui.components.resolveEffectiveNetwork(rupayCard))

        val mastercardCard = CreditCard(id = "c2", nickname = "HDFC Diners/MasterCard", bankName = "HDFC Bank", lastFourDigits = "1122", creditLimitMinor = 5000000L)
        assertEquals(CardNetwork.MASTERCARD, com.creditcardmanager.app.ui.components.resolveEffectiveNetwork(mastercardCard))

        val amexCard = CreditCard(id = "c3", nickname = "Membership Rewards", bankName = "American Express", lastFourDigits = "8899", creditLimitMinor = 5000000L)
        assertEquals(CardNetwork.AMEX, com.creditcardmanager.app.ui.components.resolveEffectiveNetwork(amexCard))
    }
}

