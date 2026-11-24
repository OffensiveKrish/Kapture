package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.ui.components.BankBrandAssets
import com.creditcardmanager.app.ui.components.CardNetworkBrandAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BankAndNetworkAssetsTest {

    private val projectRoot = File(".").canonicalFile
    private val assetsBanksDir = File(projectRoot, "src/main/assets/banks")
    private val assetsCardsDir = File(projectRoot, "src/main/assets/cards")

    @Test
    fun allSupportedNetworks_mapToExistingPngAssets() {
        val supportedNetworks = CardNetworkBrandAssets.SUPPORTED_NETWORKS
        assertTrue("Should have supported card networks", supportedNetworks.isNotEmpty())

        val expectedNetworks = listOf(
            CardNetwork.VISA,
            CardNetwork.MASTERCARD,
            CardNetwork.RUPAY,
            CardNetwork.AMEX,
            CardNetwork.DINERS,
            CardNetwork.DISCOVER
        )

        val actualNetworks = supportedNetworks.map { it.network }
        assertEquals(expectedNetworks.toSet(), actualNetworks.toSet())

        for (item in supportedNetworks) {
            val assetPath = CardNetworkBrandAssets.getAssetPath(item.network)
            assertNotNull("Asset path for ${item.displayName} should not be null", assetPath)
            assertTrue("Asset path should start with cards/", assetPath!!.startsWith("cards/"))

            val fileName = assetPath.removePrefix("cards/")
            val file = File(assetsCardsDir, fileName)
            assertTrue("Asset file ${file.path} must exist on disk", file.exists())
            assertTrue("Asset file ${file.name} must not be empty", file.length() > 0)
        }
    }

    @Test
    fun allIndianBanks_haveValidCategoryAndBrandIdentity() {
        val allBanks = BankBrandAssets.ALL_INDIAN_BANKS
        assertTrue("ALL_INDIAN_BANKS must contain at least 50 recognized banks", allBanks.size >= 50)

        val expectedCategories = setOf(
            "Public Sector Banks",
            "Private Sector Banks",
            "Small Finance Banks",
            "Payments Banks",
            "Foreign Banks",
            "Regional Rural Banks"
        )

        val categoriesInBanks = allBanks.map { it.category }.toSet()
        assertTrue(
            "All categories must match the recognized Indian bank categories",
            expectedCategories.containsAll(categoriesInBanks)
        )

        // Verify each category has representatives
        for (category in expectedCategories) {
            val count = allBanks.count { it.category == category }
            assertTrue("Category '$category' must have banks populated (found $count)", count >= 5)
        }

        // Verify logo resolution for prominent banks
        val prominentBanks = listOf(
            "State Bank of India",
            "HDFC Bank Ltd.",
            "ICICI Bank Ltd.",
            "Axis Bank Ltd.",
            "Kotak Mahindra Bank Ltd.",
            "Punjab National Bank",
            "Bank of Baroda",
            "AU Small Finance Bank Ltd.",
            "Airtel Payments Bank Ltd.",
            "Standard Chartered Bank"
        )

        for (bankName in prominentBanks) {
            val branding = BankBrandAssets.resolve(bankName)
            assertNotNull("Branding for $bankName should resolve", branding)
            val slug = BankBrandAssets.getAssetSlug(branding.logoType)
            assertNotNull("Asset slug for $bankName should resolve", slug)

            val assetFile = if (slug!!.contains("/")) File(projectRoot, "src/main/assets/$slug.png") else File(assetsBanksDir, "$slug.png")
            assertTrue("Logo file for $bankName ($slug.png) must exist", assetFile.exists())
            assertTrue("Logo file for $bankName must not be empty", assetFile.length() > 0)
        }
    }

    @Test
    fun bankResolution_resolvesNicknamesAndCoBrands() {
        assertEquals("HDFC Bank", BankBrandAssets.resolve("HDFC").displayName)
        assertEquals("State Bank of India", BankBrandAssets.resolve("SBI").displayName)
        assertEquals("ICICI Bank", BankBrandAssets.resolve("ICICI").displayName)
        assertEquals("Axis Bank", BankBrandAssets.resolve("Axis").displayName)
        assertEquals("Kotak Mahindra Bank", BankBrandAssets.resolve("Kotak").displayName)
        assertEquals("OneCard", BankBrandAssets.resolve("OneCard").displayName)
    }

    @Test
    fun cardNetwork_assetPathsAreSeparatedFromBanks() {
        // Confirm bank and network logo paths are cleanly separated
        for (item in CardNetworkBrandAssets.SUPPORTED_NETWORKS) {
            val path = CardNetworkBrandAssets.getAssetPath(item.network)
            assertTrue("Network path must be in cards/ directory", path!!.startsWith("cards/"))
        }
    }
}
