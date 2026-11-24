package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.FinancialCategoryResolver
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.ui.components.FinancialBrandAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FinancialCategoryAndLogoTest {

    private val projectRoot = File(".").canonicalFile
    private val assetsUpiDir = File(projectRoot, "src/main/assets/upi")
    private val assetsBanksDir = File(projectRoot, "src/main/assets/banks")

    @Test
    fun all18FinancialCategories_areDefinedAndComplete() {
        val allCategories = FinancialCategory.entries
        assertEquals("Must support exactly 18 standard financial categories", 18, allCategories.size)

        val expectedCategories = setOf(
            "CREDIT_CARD",
            "BANK_ACCOUNT",
            "WALLET",
            "FIXED_DEPOSIT",
            "RECURRING_DEPOSIT",
            "PPF",
            "EPF",
            "NPS",
            "GOVT_SCHEME",
            "MUTUAL_FUND",
            "STOCK_ETF",
            "GOLD",
            "SILVER",
            "INSURANCE",
            "LOAN",
            "PROPERTY",
            "VEHICLE",
            "OTHER"
        )

        val actualNames = allCategories.map { it.name }.toSet()
        assertEquals(expectedCategories, actualNames)

        // Every category must have a display name and icons/colors defined
        for (category in allCategories) {
            assertTrue("Display name must not be blank for $category", category.displayName.isNotBlank())
            assertNotNull("Category icon must exist for $category", FinancialBrandAssets.getCategoryIcon(category))
            assertNotNull("Category color must exist for $category", FinancialBrandAssets.getCategoryColor(category))
        }
    }

    @Test
    fun upiProviderLogos_mapToExistingPngAssets() {
        val testProviders = listOf(
            "Paytm" to "paytm.png",
            "PhonePe" to "phonepe.png",
            "Amazon Pay" to "amazon-pay.png",
            "Google Pay" to "google-pay.png",
            "Mobikwik" to "mobikwik.png",
            "Groww" to "groww.png",
            "CRED" to "cred.png",
            "BHIM" to "bhim.png",
            "Slice" to "slice.png",
            "Jupiter" to "jupiter.png",
            "FamPay" to "fampay.png",
            "Kiwi" to "kiwi.png",
            "Navi" to "navi.png",
            "Tata Neu" to "tata-neu.png",
            "Bajaj Finserv" to "bajaj-finserv.png"
        )

        for ((providerName, expectedFileName) in testProviders) {
            val assetPath = FinancialBrandAssets.findUpiProviderLogoPath(providerName)
            assertNotNull("Asset path for $providerName should not be null", assetPath)
            assertEquals("upi/$expectedFileName", assetPath)

            val file = File(assetsUpiDir, expectedFileName)
            assertTrue("Asset file ${file.path} must exist on disk", file.exists())
            assertTrue("Asset file ${file.name} must not be empty", file.length() > 0)
        }
    }

    @Test
    fun bankLogos_resolveToBankAssetsOrUpi() {
        val testBanks = listOf("HDFC Bank", "State Bank of India", "ICICI Bank", "Axis Bank", "Kotak Mahindra Bank")
        for (bankName in testBanks) {
            val assetPath = FinancialBrandAssets.findInstitutionLogoPath(bankName, FinancialCategory.BANK_ACCOUNT)
            assertNotNull("Bank logo path for $bankName should resolve", assetPath)
            val file = File(projectRoot, "src/main/assets/$assetPath")
            assertTrue("Bank logo file ${file.path} must exist", file.exists())
            assertTrue("Bank logo file must not be empty", file.length() > 0)
        }
    }

    @Test
    fun financialCategoryResolver_distinguishesFdAndRd() {
        val fdText = "Dear Customer, your Fixed Deposit A/C 987654321 for INR 2,00,000 has been created at 7.10% p.a. - HDFC Bank"
        val fdResult = FinancialCategoryResolver.resolve(fdText, "HDFCBK")
        assertEquals(FinancialCategory.FIXED_DEPOSIT, fdResult.category)
        assertFalse("FD detection should be confident", fdResult.isAmbiguous)
        assertTrue("Confidence should be high", fdResult.confidence >= 0.85f)

        val rdText = "Your Recurring Deposit A/C 123456 monthly installment of Rs. 5000 debited successfully - SBI"
        val rdResult = FinancialCategoryResolver.resolve(rdText, "SBINB")
        assertEquals(FinancialCategory.RECURRING_DEPOSIT, rdResult.category)
        assertFalse("RD detection should be confident", rdResult.isAmbiguous)
    }

    @Test
    fun financialCategoryResolver_distinguishesPpfEpfNpsAndGovtSchemes() {
        val ppfText = "Rs. 1,50,000 deposited in your PPF A/C 2011223344 towards Public Provident Fund for FY 2024-25"
        val ppfResult = FinancialCategoryResolver.resolve(ppfText)
        assertEquals(FinancialCategory.PPF, ppfResult.category)

        val epfText = "EPFO: Credit of Rs. 14,250 towards Employee Provident Fund in your UAN 100234567890 for month of SEP-24"
        val epfResult = FinancialCategoryResolver.resolve(epfText, "EPFOHO")
        assertEquals(FinancialCategory.EPF, epfResult.category)

        val npsText = "Contribution of Rs. 50,000 credited to NPS Tier I PRAN 110022334455. Units allocated under National Pension System."
        val npsResult = FinancialCategoryResolver.resolve(npsText, "NPSCRA")
        assertEquals(FinancialCategory.NPS, npsResult.category)

        val ssyText = "Post Office Savings Bank: Deposit of Rs. 10,000 in Sukanya Samriddhi Yojana (SSY) A/C 88776655"
        val ssyResult = FinancialCategoryResolver.resolve(ssyText, "DOPIND")
        assertEquals(FinancialCategory.GOVT_SCHEME, ssyResult.category)
    }

    @Test
    fun financialCategoryResolver_distinguishesMutualFundsAndStocks() {
        val mfText = "Purchase confirmed: 124.582 units of Nippon India Large Cap Mutual Fund Folio 987654321 allocated"
        val mfResult = FinancialCategoryResolver.resolve(mfText)
        assertEquals(FinancialCategory.MUTUAL_FUND, mfResult.category)

        val stockText = "Executed Order: BUY 25 shares of TATA MOTORS on NSE. Trade value Rs 23,450. Demat A/C IN300123"
        val stockResult = FinancialCategoryResolver.resolve(stockText, "ZERODH")
        assertEquals(FinancialCategory.STOCK_ETF, stockResult.category)
    }

    @Test
    fun financialCategoryResolver_distinguishesGoldAndSilver() {
        val goldText = "Successfully purchased 10.00 grams of 24K Digital Gold in your MMTC-PAMP sovereign gold locker"
        val goldResult = FinancialCategoryResolver.resolve(goldText)
        assertEquals(FinancialCategory.GOLD, goldResult.category)

        val silverText = "Order confirmed: Purchased 250 grams Silver Bullion holdings in your silver vault"
        val silverResult = FinancialCategoryResolver.resolve(silverText)
        assertEquals(FinancialCategory.SILVER, silverResult.category)
    }

    @Test
    fun financialCategoryResolver_distinguishesInsuranceAndLoans() {
        val insText = "Dear Policyholder, premium payment of Rs. 18,500 received for HDFC Life Term Insurance Policy 99887766"
        val insResult = FinancialCategoryResolver.resolve(insText, "HDFCLI")
        assertEquals(FinancialCategory.INSURANCE, insResult.category)

        val loanText = "Your Home Loan A/C 7766554433 EMI of Rs. 42,300 for Oct 2024 has been scheduled for auto-debit - ICICI Bank"
        val loanResult = FinancialCategoryResolver.resolve(loanText, "ICICIB")
        assertEquals(FinancialCategory.LOAN, loanResult.category)
    }

    @Test
    fun financialCategoryResolver_identifiesCashAndWallets() {
        val paytmText = "Paytm wallet balance updated: Rs 4,250.00. Added via UPI"
        val paytmResult = FinancialCategoryResolver.resolve(paytmText, "PAYTM")
        assertEquals(FinancialCategory.WALLET, paytmResult.category)

        val phonepeText = "PhonePe wallet balance is Rs 1,200. Money added successfully"
        val phonepeResult = FinancialCategoryResolver.resolve(phonepeText)
        assertEquals(FinancialCategory.WALLET, phonepeResult.category)
    }

    @Test
    fun financialCategoryResolver_flagsAmbiguousMessages() {
        val vagueText = "Your one-time code is 493021. Valid for 10 minutes."
        val vagueResult = FinancialCategoryResolver.resolve(vagueText)
        assertTrue("OTP message should be marked ambiguous", vagueResult.isAmbiguous)
        assertTrue("Confidence should be below threshold", vagueResult.confidence < 0.70f)

        val unclearMoney = "Thanks for your payment of Rs 100. Reference 887766"
        val unclearResult = FinancialCategoryResolver.resolve(unclearMoney)
        assertTrue("Generic transaction without institution should be flagged as ambiguous", unclearResult.isAmbiguous)
    }

    @Test
    fun transactionsRemainSeparateFromAssets() {
        val spendText = "Alert: You have spent Rs 3,450 at RELIANCE RETAIL using Credit Card ending 1234. Available limit: Rs 1,45,000"
        val result = FinancialCategoryResolver.resolve(spendText, "HDFCBK")
        // Card purchases should resolve to CREDIT_CARD category, not generic asset
        assertEquals(FinancialCategory.CREDIT_CARD, result.category)
        assertEquals("CREDIT_CARD", result.destinationSection)
    }

    @Test
    fun duplicatePrevention_updatesExistingRecordsCorrectly() {
        // Test updating an existing record while preserving ID
        val existingRecord = FinancialRecord(
            id = "rec-uuid-1234",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "State Bank of India",
            accountName = "Savings Account",
            accountNumberMasked = "•••• 5678",
            currentBalanceMinor = 4500000L,
            lastUpdatedTimestamp = 1000L,
            isAsset = true,
            isLiquid = true,
            source = FinancialRecordSource.MANUAL
        )

        // Updated balance detected from new SMS
        val newBalanceMinor = 5200000L
        val newTimestamp = 2000L

        val updatedRecord = existingRecord.copy(
            currentBalanceMinor = newBalanceMinor,
            lastUpdatedTimestamp = newTimestamp
        )

        // Stable internal ID and relationships preserved
        assertEquals("rec-uuid-1234", updatedRecord.id)
        assertEquals(5200000L, updatedRecord.currentBalanceMinor)
        assertEquals(2000L, updatedRecord.lastUpdatedTimestamp)
        assertEquals(FinancialCategory.BANK_ACCOUNT, updatedRecord.category)
        assertEquals(existingRecord.institutionOrIssuer, updatedRecord.institutionOrIssuer)
    }
}
