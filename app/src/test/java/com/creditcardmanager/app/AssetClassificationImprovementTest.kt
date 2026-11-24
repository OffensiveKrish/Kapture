package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.FinancialCategoryResolver
import com.creditcardmanager.app.domain.finance.PrimaryFinancialCategory
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AssetClassificationImprovementTest {

    @Test
    fun testBankAccountSmsVariationsDoNotFallIntoOther() {
        val testCases = listOf(
            // Variation 1: "account ending" with UPI transfer and Avl Bal
            Pair("VM-HDFCBK", "Rs. 2,500.00 debited from account ending 4567 on 25-Oct-26 via UPI ref 123456. Avl Bal: Rs. 48,200.00."),
            // Variation 2: "acct" with credit and balance
            Pair("AXISBK", "Dear Customer, your Acct ...8901 is credited with INR 75,000.00 on 24-OCT-26 by NEFT. Bal: INR 1,12,000.00."),
            // Variation 3: ATM Cash withdrawal
            Pair("SBISMS", "Rs. 5,000 withdrawn at ATM from your A/c ending 1234 on 26-Oct-26. Avail Bal: Rs. 21,300. SBI"),
            // Variation 4: Bank header with short acc notation
            Pair("KOTAKB", "Sent Rs 1200 from Kotak Bank Acc XX3421 to merchant via UPI. Clear Bal: Rs 15000."),
            // Variation 5: Debit Card spend on bank account
            Pair("ICICIB", "Your ICICI Bank Debit Card 9901 has been used for purchase of Rs 1,499 at Flipkart. Avail Bal in A/c: Rs 34,000.")
        )

        for ((sender, message) in testCases) {
            val resolution = FinancialCategoryResolver.resolve(message, sender)
            assertEquals("Message should resolve to BANK_ACCOUNT: '$message'", FinancialCategory.BANK_ACCOUNT, resolution.category)
            assertEquals(PrimaryFinancialCategory.BANK_ACCOUNT, PrimaryFinancialCategory.fromFinancialCategory(resolution.category))

            val detected = AccountDetectionEngine.parseMessageForAccount(
                sender = sender,
                body = message,
                timestamp = 1792850000000L,
                source = "SMS"
            )
            assertNotNull("Detected candidate should not be null for: '$message'", detected)
            assertEquals(DetectedAccountType.BANK_ACCOUNT, detected!!.accountType)
            assertEquals(FinancialCategory.BANK_ACCOUNT, detected.financialCategory)
        }
    }

    @Test
    fun testCreditCardSmsClassification() {
        val spendAlerts = listOf(
            Pair("VM-HDFCBK", "Alert: Rs 3,250 spent on HDFC Bank Credit Card ending 7712 at RELIANCE RETAIL on 26-OCT-26. Avl Limit: Rs 1,80,000."),
            Pair("AMEXIN", "Charge of INR 12,000.00 approved on American Express Card ending 1002 on 26-Oct.")
        )
        for ((sender, message) in spendAlerts) {
            val resolution = FinancialCategoryResolver.resolve(message, sender)
            assertEquals("Credit card spend message should resolve to CREDIT_CARD: '$message'", FinancialCategory.CREDIT_CARD, resolution.category)
            assertEquals(PrimaryFinancialCategory.CREDIT_CARD, PrimaryFinancialCategory.fromFinancialCategory(resolution.category))
        }

        val accountProductMessages = listOf(
            Pair("VM-HDFCBK", "e-Statement for your HDFC Bank Credit Card ending 7712. Total amount due: Rs 3,250. Total Limit: Rs 2,00,000, Avl Limit: Rs 1,80,000."),
            Pair("SBI-CARD", "Spent Rs. 4,500 on your SBI Card ending 5543. Avail limit: Rs 95,000. Total limit: Rs 1,00,000."),
            Pair("AMEXIN", "Welcome to American Express! Your new Credit Card ending 1002 has been activated. Total credit limit is Rs 5,00,000.")
        )

        for ((sender, message) in accountProductMessages) {
            val resolution = FinancialCategoryResolver.resolve(message, sender)
            assertEquals("Credit card message should resolve to CREDIT_CARD: '$message'", FinancialCategory.CREDIT_CARD, resolution.category)
            assertEquals(PrimaryFinancialCategory.CREDIT_CARD, PrimaryFinancialCategory.fromFinancialCategory(resolution.category))

            val detected = AccountDetectionEngine.parseMessageForAccount(
                sender = sender,
                body = message,
                timestamp = 1792850000000L,
                source = "SMS"
            )
            assertNotNull("Detected candidate should not be null for: '$message'", detected)
            assertEquals(DetectedAccountType.CREDIT_CARD, detected!!.accountType)
            assertEquals(FinancialCategory.CREDIT_CARD, detected.financialCategory)
        }
    }

    @Test
    fun testDepositsAndInvestmentsClassification() {
        // Fixed Deposit
        val fdMsg = "Your Fixed Deposit FD12345 with HDFC Bank of Rs. 1,00,000 has been renewed for 1 year at 7.1% p.a."
        val fdRes = FinancialCategoryResolver.resolve(fdMsg, "HDFCBK")
        assertEquals(FinancialCategory.FIXED_DEPOSIT, fdRes.category)
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(fdRes.category))

        // Recurring Deposit
        val rdMsg = "Monthly installment of Rs. 5,000 debited for your Recurring Deposit RD9988 at ICICI Bank."
        val rdRes = FinancialCategoryResolver.resolve(rdMsg, "ICICIB")
        assertEquals(FinancialCategory.RECURRING_DEPOSIT, rdRes.category)
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(rdRes.category))

        // Mutual Fund SIP
        val mfMsg = "SIP purchase of Rs. 5,000 in Nippon India Small Cap Fund confirmed for Folio 987654. Units allotted: 34.21."
        val mfRes = FinancialCategoryResolver.resolve(mfMsg, "CAMSON")
        assertEquals(FinancialCategory.MUTUAL_FUND, mfRes.category)
        assertEquals(PrimaryFinancialCategory.INVESTMENTS_GOLD, PrimaryFinancialCategory.fromFinancialCategory(mfRes.category))

        // Stocks / Demat
        val stockMsg = "Zerodha: Executed BUY 10 shares of INFY at Rs. 1,850 in Demat 12081600."
        val stockRes = FinancialCategoryResolver.resolve(stockMsg, "ZERODH")
        assertEquals(FinancialCategory.STOCK_ETF, stockRes.category)
        assertEquals(PrimaryFinancialCategory.INVESTMENTS_GOLD, PrimaryFinancialCategory.fromFinancialCategory(stockRes.category))

        // Gold ETF / Sovereign Gold Bond
        val goldMsg = "Sovereign Gold Bond tranche 4 allotted 5 units. Digital gold holdings updated."
        val goldRes = FinancialCategoryResolver.resolve(goldMsg, "RBI-SGB")
        assertEquals(FinancialCategory.GOLD, goldRes.category)
        assertEquals(PrimaryFinancialCategory.INVESTMENTS_GOLD, PrimaryFinancialCategory.fromFinancialCategory(goldRes.category))
    }

    @Test
    fun testRetirementAndGovernmentSchemesClassification() {
        // EPF
        val epfMsg = "EPFO: Your monthly contribution of Rs. 3,600 has been credited to UAN 100987654321 for member ID MH123."
        val epfRes = FinancialCategoryResolver.resolve(epfMsg, "EPFOHO")
        assertEquals(FinancialCategory.EPF, epfRes.category)
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(epfRes.category))

        // PPF
        val ppfMsg = "Public Provident Fund account PPF-4567 credited with annual interest of Rs. 42,500."
        val ppfRes = FinancialCategoryResolver.resolve(ppfMsg, "SBIINB")
        assertEquals(FinancialCategory.PPF, ppfRes.category)
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(ppfRes.category))

        // NPS
        val npsMsg = "NPS contribution of Rs. 10,000 credited under PRAN 110098765432. Net asset value units credited."
        val npsRes = FinancialCategoryResolver.resolve(npsMsg, "CRANPS")
        assertEquals(FinancialCategory.NPS, npsRes.category)
        assertEquals(PrimaryFinancialCategory.FIXED_DEPOSIT_GOVT, PrimaryFinancialCategory.fromFinancialCategory(npsRes.category))
    }

    @Test
    fun testLoansAndInsuranceClassification() {
        // Home Loan EMI
        val loanMsg = "Dear Customer, Home Loan EMI of Rs. 38,400 debited towards Loan Account HL-887766. Outstanding balance: Rs. 32,50,000."
        val loanRes = FinancialCategoryResolver.resolve(loanMsg, "HDFCBK")
        assertEquals(FinancialCategory.LOAN, loanRes.category)
        assertEquals(PrimaryFinancialCategory.OTHER, PrimaryFinancialCategory.fromFinancialCategory(loanRes.category))

        // Insurance Premium
        val insMsg = "Premium of Rs. 18,200 received for Life Insurance Policy 987654321. Next due date: 24-Oct-2027. HDFC Life"
        val insRes = FinancialCategoryResolver.resolve(insMsg, "HDFCLI")
        assertEquals(FinancialCategory.INSURANCE, insRes.category)
        assertEquals(PrimaryFinancialCategory.OTHER, PrimaryFinancialCategory.fromFinancialCategory(insRes.category))
    }

    @Test
    fun testWalletClassification() {
        val walletMsg = "Added Rs. 1,000 to Paytm Wallet. Current Wallet Balance is Rs. 1,450."
        val walletRes = FinancialCategoryResolver.resolve(walletMsg, "PAYTM")
        assertEquals(FinancialCategory.WALLET, walletRes.category)
        assertEquals(PrimaryFinancialCategory.WALLET, PrimaryFinancialCategory.fromFinancialCategory(walletRes.category))
    }

    @Test
    fun testSpamOrPromotionalMessagesDoNotCreateOtherAssetCandidate() {
        // Generic promo text without financial record evidence should NOT be created as OTHER_ASSET
        val promo = "Get up to 50% off on your next purchase at Dominos! Use code PIZZA50 now."
        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = "DOMINO",
            body = promo,
            timestamp = 1792850000000L,
            source = "SMS"
        )
        assertNull("Promotional message without financial evidence must not be detected as an asset", detected)
    }
}
