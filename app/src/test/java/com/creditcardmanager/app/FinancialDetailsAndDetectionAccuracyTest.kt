package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.FinancialCategoryResolver
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialDetailsAndDetectionAccuracyTest {

    // =========================================================================
    // 1. 20+ CREDIT CARD DETECTION & ACCURACY (INDIAN ISSUERS)
    // =========================================================================

    @Test
    fun testDetectMoreThanTwentyDistinctCreditCardsWithoutTruncation() {
        val testCardsData = listOf(
            Triple("VM-HDFCBK", "Welcome to your new HDFC Bank Regalia Gold Credit Card ending 4321. Total Limit: Rs. 4,00,000.", "HDFC Bank"),
            Triple("credit_cards@icicibank.com", "e-Statement for your ICICI Bank Credit Card ending with 8899. Total Credit Limit: INR 1,50,000. Due date: 15-Nov-2026.", "ICICI Bank"),
            Triple("AD-SBICRD", "Statement generated for your SBI Card ending 1122. Total Amount Due: Rs 24,500. Min amt due: Rs 1,200. Total Limit: Rs 2,50,000.", "SBI Card"),
            Triple("AXISBK", "Your new Axis Bank Credit Card ending 3344 has been dispatched. Credit Limit: Rs 3,00,000.", "Axis Bank"),
            Triple("KOTAKB", "e-Statement for Kotak League Credit Card ending 5566 for cycle Oct 2026. Total Amount Due: Rs. 14,300. Credit limit: Rs. 2,00,000.", "Kotak Mahindra Bank"),
            Triple("ONECRD", "Welcome to OneCard! Your metal credit card ending 7788 is activated. Credit limit: Rs 1,75,000.", "OneCard"),
            Triple("AMEXIN", "Statement for your American Express Credit Card ending 9900. Total amount due: Rs 32,000. Limit: Rs 5,00,000.", "American Express"),
            Triple("FEDBNK", "Your Scapia Federal Bank Credit Card ending 2233 is dispatched. Credit Limit: Rs 2,00,000.", "Federal Bank"),
            Triple("IDFCFB", "Welcome to your IDFC FIRST Millennia Credit Card ending 4455. Total Credit Limit: Rs 2,25,000.", "IDFC FIRST Bank"),
            Triple("RBLCRD", "Statement generated for RBL Bank Credit Card ending 6677. Total Due: Rs 8,400. Credit limit: Rs 1,80,000.", "RBL Bank"),
            Triple("INDUSB", "Your IndusInd Legend Credit Card ending 8800 has been issued. Total Limit: Rs 3,50,000.", "IndusInd Bank"),
            Triple("YESBNK", "e-Statement for your Yes Bank Credit Card ending 1212. Total Amount Due: Rs 6,500. Credit Limit: Rs 1,50,000.", "Yes Bank"),
            Triple("SCBSMS", "Statement for your Standard Chartered Credit Card ending 3434. Total Due: Rs 18,900. Total Limit: Rs 2,75,000.", "Standard Chartered"),
            Triple("BOBCRD", "Welcome to BOBCARD Premier Credit Card ending 5656. Credit Limit: Rs 1,60,000. Card dispatched.", "BOBCARD"),
            Triple("AUBANK", "Statement generated for AU Small Finance Bank Credit Card ending 7878. Total Amount Due: Rs 11,200. Limit: Rs 2,10,000.", "AU Small Finance Bank"),
            Triple("BDNSMS", "Your Bandhan Bank Credit Card ending 9090 is activated. Credit limit: Rs 1,20,000.", "Bandhan Bank"),
            Triple("SLCEIT", "Welcome to slice credit card ending 2323. Credit limit allocated: Rs 1,00,000.", "slice"),
            Triple("HSBCIN", "e-Statement for HSBC Credit Card ending 4545. Total Due: Rs 9,800. Credit Limit: Rs 3,20,000.", "HSBC"),
            Triple("CITIBK", "Statement for your Citi Credit Card ending 6767. Total Amount Due: Rs 15,400. Total Limit: Rs 4,50,000.", "Citi"),
            Triple("VM-HDFCBK", "Your Tata Neu Infinity HDFC Bank Credit Card ending 8989 is dispatched. Credit limit: Rs 3,00,000.", "HDFC Bank"),
            Triple("AD-SBICRD", "e-Statement for your SBI Card ending 3131. Total Amount Due: Rs 19,000. Credit limit: Rs 2,00,000.", "SBI Card"),
            Triple("AXISBK", "Welcome to Axis Bank Atlas Credit Card ending 5353. Card activated. Credit limit: Rs 5,00,000.", "Axis Bank")
        )

        assertEquals("Test must verify at least 22 distinct credit cards", 22, testCardsData.size)

        val candidates = mutableListOf<AccountDetectionEngine.RawDetectionCandidate>()
        for ((sender, body, expectedBank) in testCardsData) {
            val candidate = AccountDetectionEngine.parseCandidate(body, sender)
            assertNotNull("Candidate should be detected for $expectedBank with body: $body", candidate)
            assertEquals("Candidate account type must be CREDIT_CARD", DetectedAccountType.CREDIT_CARD, candidate!!.accountType)
            candidates.add(candidate)
        }

        assertEquals(22, candidates.size)

        // Consolidate against empty existing card portfolio
        val consolidated = AccountDetectionEngine.consolidateAndMatch(candidates, emptyList())

        // Verify that NO cards were lost or silently truncated to 10
        assertEquals("All 22 distinct credit cards must be preserved after consolidation", 22, consolidated.size)
        assertTrue("Detection must support more than 20 credit cards without hardcoded limits", consolidated.size >= 20)

        // All must be NEW_DETECTED and confident assets
        for (detected in consolidated) {
            assertEquals(DetectedAccountStatus.NEW_DETECTED, detected.status)
            assertEquals(DetectedAccountType.CREDIT_CARD, detected.accountType)
            assertTrue("Suffix must be 4 digits: ${detected.accountOrCardSuffix}", detected.accountOrCardSuffix.length == 4)
            assertTrue("Must have bank name: ${detected.bankName}", detected.bankName.isNotBlank())
            assertTrue("Detected card must be confident asset", AccountDetectionEngine.isConfidentAsset(detected))
        }

        // Check that distinct suffixes for same bank (e.g. HDFC 4321 and HDFC 8989) are both preserved
        val hdfcCards = consolidated.filter { AccountDetectionEngine.normalizeBankName(it.bankName) == "HDFC" }
        assertEquals(2, hdfcCards.size)
        val hdfcSuffixes = hdfcCards.map { it.accountOrCardSuffix }.toSet()
        assertTrue(hdfcSuffixes.contains("4321"))
        assertTrue(hdfcSuffixes.contains("8989"))

        // Check that SBI distinct cards (1122 and 3131) are both preserved
        val sbiCards = consolidated.filter { AccountDetectionEngine.normalizeBankName(it.bankName) == "SBI" }
        assertEquals(2, sbiCards.size)
        val sbiSuffixes = sbiCards.map { it.accountOrCardSuffix }.toSet()
        assertTrue(sbiSuffixes.contains("1122"))
        assertTrue(sbiSuffixes.contains("3131"))

        // Check that Axis distinct cards (3344 and 5353) are both preserved
        val axisCards = consolidated.filter { AccountDetectionEngine.normalizeBankName(it.bankName) == "AXIS" }
        assertEquals(2, axisCards.size)
        val axisSuffixes = axisCards.map { it.accountOrCardSuffix }.toSet()
        assertTrue(axisSuffixes.contains("3344"))
        assertTrue(axisSuffixes.contains("5353"))
    }

    // =========================================================================
    // 2. DEBIT CARD EXCLUSION AUDIT
    // =========================================================================

    @Test
    fun testDebitCardsStrictlyExcludedFromCreditCardsModule() {
        val debitCardAlerts = listOf(
            "Rs 1,500.00 debited from A/c ending 1234 via Debit Card ending 4321 at ATM CASH.",
            "Alert: Cash withdrawal of Rs 5,000 from ATM using DC ending 8899 on 25-Oct.",
            "Your Debit Card ending 5544 has been used for purchase of Rs 890 at RELIANCE RETAIL.",
            "Alert: INR 3,400 debited from SBI account 7890 via Debit Card xx6677."
        )

        for (alert in debitCardAlerts) {
            val isCC = AccountDetectionEngine.isCreditCardAlert(alert, "BANK")
            assertFalse("Debit card alert must NEVER be identified as credit card alert: $alert", isCC)

            val parsedCandidate = AccountDetectionEngine.parseCandidate(alert, "BANK")
            if (parsedCandidate != null) {
                assertNotEquals(
                    "Debit card message must NEVER be parsed as CREDIT_CARD: $alert",
                    DetectedAccountType.CREDIT_CARD,
                    parsedCandidate.accountType
                )
            }
        }
    }

    // =========================================================================
    // 3. BANK ACCOUNT DETECTION ISOLATION
    // =========================================================================

    @Test
    fun testBankAccountDetectionIndependentFromCards() {
        val bankAlerts = listOf(
            Triple("SBIINB", "Dear SBI User, your A/c ending 0987 has been credited by Rs. 50,000 on 24-Oct-26 by UPI. Avail Bal: Rs. 1,25,430.", "0987"),
            Triple("HDFCBK", "Your HDFC Bank A/c 5432 has been debited for Rs 1,200 via UPI. Avail Bal: Rs 48,000.", "5432"),
            Triple("ICICIB", "Your ICICI Bank account ending 9123 has received salary of INR 1,15,000. Balance is INR 2,40,500.", "9123")
        )

        for ((sender, body, expectedSuffix) in bankAlerts) {
            val candidate = AccountDetectionEngine.parseCandidate(body, sender)
            assertNotNull("Bank account candidate must be detected: $body", candidate)
            assertEquals(
                "Bank account must be parsed as BANK_ACCOUNT, never CREDIT_CARD",
                DetectedAccountType.BANK_ACCOUNT,
                candidate!!.accountType
            )
            assertEquals(expectedSuffix, candidate.suffix)
        }
    }

    // =========================================================================
    // 4. WALLET, DEPOSIT, INVESTMENT & OTHER ISOLATION
    // =========================================================================

    @Test
    fun testDigitalWalletsCategoryIsolation() {
        val walletAlert = "Welcome to Paytm! Your digital wallet account has been created and activated. Add money to get started."
        val resolution = FinancialCategoryResolver.resolve(walletAlert, "PAYTM")
        assertEquals(FinancialCategory.WALLET, resolution.category)

        val candidate = AccountDetectionEngine.parseCandidate(walletAlert, "PAYTM")
        assertNotNull(candidate)
        assertEquals(DetectedAccountType.WALLET, candidate!!.accountType)
    }

    @Test
    fun testFixedDepositsAndGovtSchemesIsolation() {
        val fdAlert = "Your Fixed Deposit FD A/C 4567 has been booked for INR 1,50,000.00 at 7.10% p.a. Maturity Date: 25-Oct-2027."
        val resolution = FinancialCategoryResolver.resolve(fdAlert, "HDFCBK")
        assertEquals(FinancialCategory.FIXED_DEPOSIT, resolution.category)

        val candidate = AccountDetectionEngine.parseCandidate(fdAlert, "HDFCBK")
        assertNotNull(candidate)
        assertEquals(DetectedAccountType.FIXED_DEPOSIT, candidate!!.accountType)
    }

    @Test
    fun testInvestmentsAndGoldIsolation() {
        val mfAlert = "Confirmation: Your SIP of Rs 5,000 in Axis Bluechip Fund has been processed. Folio no: 98765432. Units allocated: 94.25."
        val resolution = FinancialCategoryResolver.resolve(mfAlert, "AXISMUTUAL")
        assertEquals(FinancialCategory.MUTUAL_FUND, resolution.category)

        val goldAlert = "Order executed for 2.5 grams Digital Gold on MMTC-PAMP. Reference: GLD8899."
        val goldResolution = FinancialCategoryResolver.resolve(goldAlert, "MMTCPAMP")
        assertEquals(FinancialCategory.GOLD, goldResolution.category)
    }

    @Test
    fun testLoansAndLiabilitiesIsolation() {
        val loanAlert = "Disbursement Alert: Home Loan A/C HL-987654 of Rs 45,00,000 has been disbursed to your builder account. EMI: Rs 38,500."
        val resolution = FinancialCategoryResolver.resolve(loanAlert, "HDFCHOME")
        assertEquals(FinancialCategory.LOAN, resolution.category)

        val insuranceAlert = "Premium notice: Your LIC Life Insurance Policy 987654321 renewal premium of Rs 14,200 is due on 15-Nov-2026."
        val insResolution = FinancialCategoryResolver.resolve(insuranceAlert, "LICIND")
        assertEquals(FinancialCategory.INSURANCE, insResolution.category)
    }

    // =========================================================================
    // 5. NAVIGATION ROUTES FOR DEDICATED MODULES
    // =========================================================================

    @Test
    fun testDedicatedCategoryNavigationRoutes() {
        // Individual dedicated routes verified
        assertEquals("bank_accounts", Screen.BankAccounts.route)
        assertEquals("wallets_module", Screen.WalletsModule.route)
        assertEquals("deposits_schemes_module", Screen.DepositsSchemesModule.route)
        assertEquals("investments_gold_module", Screen.InvestmentsGoldModule.route)
        assertEquals("other_assets_liabilities_module", Screen.OtherAssetsLiabilitiesModule.route)
        assertEquals("credit_card_settings", Screen.CreditCardsBillingSettings.route)
        assertEquals("financial_account_detection", Screen.FinancialAccountDetection.route)
        assertEquals("previously_removed_financial", Screen.PreviouslyRemovedFinancial.route)
    }
}
