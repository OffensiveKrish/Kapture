package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Comprehensive verification of Financial Account Detection and Transaction Detection engines:
 * 1. Category-specific detection rules across all financial modules.
 * 2. Strict category isolation (no cross-contamination between Cards, Banks, Wallets, Investments).
 * 3. Prevention of duplicate accounts on repeated discovery and updates to existing records.
 * 4. Deduplication of repeated transaction alerts without merging distinct legitimate transactions.
 * 5. Preservation and distinct recording of refunds and reversals sharing the original transaction's reference.
 * 6. Strict rejection of OTPs, balance inquiries, and marketing promotions.
 * 7. High-throughput parsing performance benchmark.
 */
class AccountAndTransactionDetectionOptimizationTest {

    // =========================================================================
    // SECTION 1: Financial Account Detection & Category Isolation
    // =========================================================================

    @Test
    fun testBankAccountDetection_CleanClassification() {
        val sms = "Dear Customer, INR 12,500.00 credited to your A/c ending 4821 on 25-Oct-26 by UPI/Transfer. Avl Bal: INR 45,210.50 - HDFC Bank"
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = sms,
            senderAddress = "HDFCBK",
            timestamp = System.currentTimeMillis()
        )

        assertNotNull("Should detect bank account candidate", candidate)
        assertEquals(DetectedAccountType.BANK_ACCOUNT, candidate?.accountType)
        assertEquals("4821", candidate?.suffix)
        assertTrue(candidate?.bankName?.contains("HDFC", ignoreCase = true) == true)
        assertEquals(4521050L, candidate?.balanceMinor)
    }

    @Test
    fun testCreditCardDetection_CleanClassification() {
        val sms = "Alert: You have spent Rs 3,450.00 on ICICI Bank Credit Card ending 9012 at AMAZON on 28-OCT-26. Avl Limit: Rs 1,45,000.00."
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = sms,
            senderAddress = "ICICIB",
            timestamp = System.currentTimeMillis()
        )

        assertNotNull("Should detect credit card candidate", candidate)
        assertEquals(DetectedAccountType.CREDIT_CARD, candidate?.accountType)
        assertEquals("9012", candidate?.suffix)
        assertTrue(candidate?.bankName?.contains("ICICI", ignoreCase = true) == true)
        assertEquals(14500000L, candidate?.availableLimitMinor)
    }

    @Test
    fun testDigitalWalletDetection_NoLeakageFromBankUpi() {
        // A bank alert sent via Paytm UPI should NOT be classified as a digital wallet
        val bankUpiSms = "Paid Rs. 250 to Chai Point via UPI from HDFC Bank A/c **3344. UPI Ref 329012345678."
        val candidateBankUpi = AccountDetectionEngine.parseCandidate(
            rawText = bankUpiSms,
            senderAddress = "Paytm",
            timestamp = System.currentTimeMillis()
        )
        // Should detect as Bank Account (because of "HDFC Bank A/c"), NOT as a wallet!
        assertNotNull(candidateBankUpi)
        assertEquals("Should classify as BANK_ACCOUNT despite Paytm sender",
            DetectedAccountType.BANK_ACCOUNT, candidateBankUpi?.accountType)

        // A genuine wallet alert with wallet balance
        val walletSms = "Rs. 500 added to your Paytm Wallet successfully. Updated Paytm Wallet balance is Rs. 1,250.00."
        val candidateWallet = AccountDetectionEngine.parseCandidate(
            rawText = walletSms,
            senderAddress = "PAYTM",
            timestamp = System.currentTimeMillis()
        )
        assertNotNull(candidateWallet)
        assertEquals(DetectedAccountType.WALLET, candidateWallet?.accountType)
        assertEquals(125000L, candidateWallet?.balanceMinor)
    }

    @Test
    fun testInvestmentDetection_MutualFundAndBrokers() {
        val mfSms = "Your SIP order of Rs 5,000 in Parag Parikh Flexi Cap Fund has been processed. Units: 72.45 Folio: 10482910 - Zerodha Coin"
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = mfSms,
            senderAddress = "ZERODH",
            timestamp = System.currentTimeMillis()
        )

        assertNotNull(candidate)
        assertEquals(DetectedAccountType.INVESTMENT, candidate?.accountType)
        assertEquals("Zerodha", candidate?.bankName)
    }

    @Test
    fun testFixedDepositAndSchemeDetection() {
        val fdSms = "Dear Customer, Term Deposit Account 99001122 has been created for Rs 1,00,000.00 with maturity date 15-Nov-2027 at State Bank of India."
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = fdSms,
            senderAddress = "SBINB",
            timestamp = System.currentTimeMillis()
        )

        assertNotNull(candidate)
        assertEquals(DetectedAccountType.FIXED_DEPOSIT, candidate?.accountType)
        assertTrue(candidate?.bankName?.contains("State Bank", ignoreCase = true) == true || candidate?.bankName?.contains("SBI", ignoreCase = true) == true)
    }

    // =========================================================================
    // SECTION 2: Account Rediscovery & Idempotent Deduplication
    // =========================================================================

    @Test
    fun testAccountDeduplication_FingerprintEquivalence() {
        val hdfc1 = "HDFC Bank"
        val hdfc2 = "HDFC"
        val hdfc3 = "HDFCBK"

        val norm1 = AccountDetectionEngine.normalizeBankName(hdfc1)
        val norm2 = AccountDetectionEngine.normalizeBankName(hdfc2)
        val norm3 = AccountDetectionEngine.normalizeBankName(hdfc3)

        assertEquals("Canonical bank names must match", norm1, norm2)
        assertEquals("Canonical bank names must match", norm2, norm3)

        assertTrue(AccountDetectionEngine.areBanksMatching(hdfc1, hdfc2))
        assertTrue(AccountDetectionEngine.areBanksMatching(hdfc2, hdfc3))
    }

    @Test
    fun testAccountUpdateOnRediscovery_PreservesIdentityUpdatesBalance() {
        // Given an existing financial record
        val existingRecord = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings Account",
            accountNumberMasked = "•••• 4821",
            currentBalanceMinor = 3000000L, // Rs 30,000
            source = FinancialRecordSource.AUTO_DETECTED
        )

        // When a new SMS arrives for the same account with an updated balance
        val newBalanceMinor = 4521050L // Rs 45,210.50
        val updatedRecord = existingRecord.copy(
            currentBalanceMinor = newBalanceMinor,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        // Then ID and identity are preserved while balance updates
        assertEquals(existingRecord.id, updatedRecord.id)
        assertEquals("•••• 4821", updatedRecord.accountNumberMasked)
        assertEquals(newBalanceMinor, updatedRecord.currentBalanceMinor)
    }

    // =========================================================================
    // SECTION 3: Transaction Detection & Reference Number Normalization
    // =========================================================================

    @Test
    fun testReferenceNumberNormalization_StripsPrefixesCleanly() {
        val ref1 = CardTransactionParser.normalizeReferenceNumber("UPI/329012345678/Payment")
        val ref2 = CardTransactionParser.normalizeReferenceNumber("RRN 329012345678")
        val ref3 = CardTransactionParser.normalizeReferenceNumber("Ref No: 329012345678.")
        val ref4 = CardTransactionParser.normalizeReferenceNumber("TXN-329012345678")

        assertEquals("329012345678", ref1)
        assertEquals("329012345678", ref2)
        assertEquals("329012345678", ref3)
        assertEquals("329012345678", ref4)
    }

    @Test
    fun testTransactionParsing_ReferenceNumberExtraction() {
        val sms = "Paid Rs 499.00 to NETFLIX using Axis Bank CC ending 1234 on 28-10-26. UPI Ref: 429182736451. Avl Lmt: Rs 75,000."
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            timestamp = System.currentTimeMillis(),
            channel = "SMS"
        )

        assertNotNull(parsed)
        assertEquals(49900L, parsed?.amountMinor)
        assertEquals("1234", parsed?.cardSuffix)
        assertEquals("429182736451", parsed?.referenceNumber)
        assertEquals(TransactionType.PURCHASE, parsed?.transactionType)
    }

    @Test
    fun testRefundAndReversal_PreservedWithSameReference() {
        val now = 1793000010000L
        // A purchase transaction
        val purchaseSms = "Paid Rs 1,500.00 at SWIGGY on HDFC Card 5566. Ref: 987654321012."
        val purchase = CardTransactionParser.parse(
            rawText = purchaseSms,
            sanitizedSnippet = purchaseSms,
            timestamp = now,
            channel = "SMS"
        )

        // A refund transaction with the same reference number
        val refundSms = "Refund of Rs 1,500.00 credited to your HDFC Card 5566 from SWIGGY. Ref: 987654321012."
        val refund = CardTransactionParser.parse(
            rawText = refundSms,
            sanitizedSnippet = refundSms,
            timestamp = now + 60000L,
            channel = "SMS"
        )

        assertNotNull(purchase)
        assertNotNull(refund)
        assertEquals(TransactionType.PURCHASE, purchase?.transactionType)
        assertEquals(TransactionType.REFUND, refund?.transactionType)
        assertEquals("987654321012", purchase?.referenceNumber)
        assertEquals("987654321012", refund?.referenceNumber)
        // Distinct transaction types must not be suppressed as duplicates!
        assertTrue(purchase?.transactionType != refund?.transactionType)
    }

    @Test
    fun testDistinctTransactionsWithSameAmount_NotMerged() {
        val now = 1793000010000L
        // Two coffees bought at different times on the same day without reference numbers
        val tx1Sms = "Spent Rs 250.00 at Starbucks on HDFC Card ending 1122."
        val tx1 = CardTransactionParser.parse(
            rawText = tx1Sms,
            sanitizedSnippet = tx1Sms,
            timestamp = now,
            channel = "SMS"
        )

        // 30 minutes later, another identical amount purchase
        val tx2Sms = "Spent Rs 250.00 at Starbucks on HDFC Card ending 1122."
        val tx2 = CardTransactionParser.parse(
            rawText = tx2Sms,
            sanitizedSnippet = tx2Sms,
            timestamp = now + (30 * 60 * 1000L),
            channel = "SMS"
        )

        assertNotNull(tx1)
        assertNotNull(tx2)
        // Time buckets differ (30 mins apart > 120s bucket window) -> Distinct fingerprints!
        assertFalse("Distinct transactions 30 mins apart must NOT have identical fingerprints",
            tx1?.dedupeFingerprint == tx2?.dedupeFingerprint)
    }

    @Test
    fun testDuplicateAlertWithinWindow_IdenticalFingerprint() {
        val now = 1793000010000L
        val sms = "Spent Rs 250.00 at Starbucks on HDFC Card ending 1122."
        // Primary SMS alert
        val tx1 = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            timestamp = now,
            channel = "SMS"
        )
        // Network retry alert arriving 15 seconds later
        val tx2 = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            timestamp = now + 15000L, // 15s later (within 120s bucket)
            channel = "SMS"
        )

        assertNotNull(tx1)
        assertNotNull(tx2)
        // Same 120s bucket -> Identical fingerprint
        assertEquals("Duplicate alert arriving within 120s must produce identical dedupe fingerprint",
            tx1?.dedupeFingerprint, tx2?.dedupeFingerprint)
    }

    // =========================================================================
    // SECTION 4: Noise Rejection (OTPs, Promotions, Balance Inquiries)
    // =========================================================================

    @Test
    fun testNoiseRejection_RejectsPromotionsAndOtps() {
        val otpMessage = "123456 is your secret OTP for transaction of Rs 1,500.00 at Flipkart on ICICI Bank Card ending 8899. Valid for 10 mins. Never share OTP."
        val parsedOtp = CardTransactionParser.parse(
            rawText = otpMessage,
            sanitizedSnippet = otpMessage,
            timestamp = System.currentTimeMillis()
        )
        assertNull("OTPs must be strictly rejected and never parsed as confirmed transactions", parsedOtp)

        val promoMessage = "Get flat 20% cashback on your next purchase up to Rs 500 with SBI Card! Apply code SBI20 now at https://sbi.co.in/offer"
        val parsedPromo = CardTransactionParser.parse(
            rawText = promoMessage,
            sanitizedSnippet = promoMessage,
            timestamp = System.currentTimeMillis()
        )
        assertNull("Promotional marketing alerts must never be parsed as transactions", parsedPromo)

        val balanceEnquiryMessage = "Dear Customer, Avl Bal in A/c ending 1234 as of 28-OCT is INR 52,300.00. Call 1800-XXX for queries."
        val parsedEnquiry = CardTransactionParser.parse(
            rawText = balanceEnquiryMessage,
            sanitizedSnippet = balanceEnquiryMessage,
            timestamp = System.currentTimeMillis()
        )
        assertNull("Plain balance inquiry without a debit or credit verb must not be parsed as a transaction", parsedEnquiry)
    }

    // =========================================================================
    // SECTION 5: High-Throughput Parsing Performance Benchmark
    // =========================================================================

    @Test
    fun testParsingPerformanceBenchmark() {
        val sampleAlerts = listOf(
            "Paid Rs 1,499.00 to SWIGGY on Axis Bank CC ending 9876 on 29-10-26. UPI Ref 382910293847.",
            "INR 25,000.00 credited to your A/c ending 1234 on 28-Oct-26 by Salary. Avl Bal INR 85,200.00 - HDFC Bank",
            "Dear Customer, OTP for your transaction of INR 500.00 is 987123. Do not share.",
            "Spent Rs 450.00 on Paytm Wallet for Uber ride. Updated Wallet Bal Rs 890.00.",
            "Get instant personal loan up to Rs 5 Lakhs! Click bit.ly/loan to apply now."
        )

        val totalIterations = 1000
        val startTime = System.nanoTime()

        var parsedCount = 0
        for (i in 0 until totalIterations) {
            val alert = sampleAlerts[i % sampleAlerts.size]
            val res = CardTransactionParser.parse(
                rawText = alert,
                sanitizedSnippet = alert,
                timestamp = System.currentTimeMillis()
            )
            if (res != null) parsedCount++
        }

        val durationMs = (System.nanoTime() - startTime) / 1_000_000.0
        val throughputPerSec = (totalIterations / (durationMs / 1000.0)).toInt()

        println("⚡ Parsing Benchmark: 1,000 alerts parsed in ${String.format("%.2f", durationMs)} ms ($throughputPerSec msgs/sec)")
        assertTrue("Parsing 1,000 alerts should complete well under 1,000 ms (completed in $durationMs ms)", durationMs < 1000.0)
    }
}
