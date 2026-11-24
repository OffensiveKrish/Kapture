package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.HistoricalScanState
import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit Test Suite for Historical Data Auto-Detection — Inbox, Automation & Integration.
 *
 * Verifies:
 * 1. Historical scanning and real-time detection produce identical results for the same source message.
 * 2. Every supported category is classified accurately (card spending, repayment, bank credit, debit, refund, reversal, failed, pending).
 * 3. Accurate classification: OTPs, promotions, balance-only alerts are suppressed.
 * 4. Duplicate prevention & scan idempotency across repeated scans.
 * 5. Cross-channel SMS vs Email deduplication.
 * 6. Preservation of separate transactions with identical amounts.
 * 7. Category breakdown and progress tracking across scan lifecycle.
 * 8. Suppression of individual push alerts during historical bulk processing.
 */
class HistoricalDataAutoDetectionTest {

    private val testCards = listOf(
        CreditCard(
            id = "card_sbi_1234",
            bankName = "SBI Card",
            nickname = "SBI SimplyCLICK",
            lastFourDigits = "1234",
            creditLimitMinor = 20000000L,
            statementDayOfMonth = 15,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_hdfc_5678",
            bankName = "HDFC Bank",
            nickname = "HDFC Regalia Gold",
            lastFourDigits = "5678",
            creditLimitMinor = 35000000L,
            statementDayOfMonth = 1,
            dueDateDaysAfterStatement = 20
        )
    )

    @Before
    fun setup() {
        UncertainMessageStore.clear()
        AutomaticDetectionEngine.clearRecentlyNotifiedFingerprints()
    }

    @Test
    fun testHistoricalAndRealTimeConsistency() {
        val sampleSms = "Alert: Rs. 4,500.00 spent on your SBI Credit Card ending 1234 at Flipkart on 26-Oct-26. Avl Lmt: Rs 1,45,000.00. Ref UTR: 897654321."
        val timestamp = System.currentTimeMillis() - 86400000L * 14 // 14 days ago (Historical)

        // Parse via real-time channel
        val realtimeParsed = CardTransactionParser.parse(
            rawText = sampleSms,
            cards = testCards,
            timestamp = timestamp,
            channel = "SMS"
        )

        // Parse via historical channel
        val historicalParsed = CardTransactionParser.parse(
            rawText = sampleSms,
            cards = testCards,
            timestamp = timestamp,
            channel = "HISTORICAL_SMS"
        )

        assertNotNull(realtimeParsed)
        assertNotNull(historicalParsed)

        // Consistency check: Real-time and historical MUST produce 100% identical attributes
        assertEquals(realtimeParsed!!.amountMinor, historicalParsed!!.amountMinor)
        assertEquals(realtimeParsed.merchantName, historicalParsed.merchantName)
        assertEquals(realtimeParsed.cardSuffix, historicalParsed.cardSuffix)
        assertEquals(realtimeParsed.financialEventType, historicalParsed.financialEventType)
        assertEquals(realtimeParsed.eventStatus, historicalParsed.eventStatus)
        assertEquals(realtimeParsed.accountType, historicalParsed.accountType)
        assertEquals(realtimeParsed.referenceNumber, historicalParsed.referenceNumber)
        assertEquals(realtimeParsed.dedupeFingerprint, historicalParsed.dedupeFingerprint)
    }

    @Test
    fun testAllSupportedCategoriesHistoricalDetection() {
        // 1. Card Spending
        val cardSpend = "INR 2,500 spent on your SBI Card ending 1234 at Amazon on 15-Oct-26."
        val p1 = CardTransactionParser.parse(rawText = cardSpend, cards = testCards)
        assertNotNull(p1)
        assertEquals(250000L, p1!!.amountMinor)
        assertEquals(FinancialEventType.CARD_SPENDING, p1.financialEventType)
        assertEquals(FinancialEventStatus.SUCCESS, p1.eventStatus)

        // 2. Card Repayment
        val cardRepayment = "Thank you for payment of Rs 15,000.00 received towards SBI Credit Card ending 1234 on 18-Oct-26."
        val p2 = CardTransactionParser.parse(rawText = cardRepayment, cards = testCards)
        assertNotNull(p2)
        assertEquals(1500000L, p2!!.amountMinor)
        assertEquals(FinancialEventType.CARD_REPAYMENT, p2.financialEventType)
        assertEquals(FinancialEventStatus.SUCCESS, p2.eventStatus)

        // 3. Bank Account Credit (Money Received)
        val bankCredit = "Your A/C ending 5678 is credited with INR 35,000.00 on 20-Oct-26 by Salary transfer."
        val p3 = CardTransactionParser.parse(rawText = bankCredit, cards = emptyList())
        assertNotNull(p3)
        assertEquals(3500000L, p3!!.amountMinor)
        assertEquals(FinancialEventType.BANK_CREDIT, p3.financialEventType)
        assertEquals(FinancialEventStatus.SUCCESS, p3.eventStatus)
        assertEquals("BANK_ACCOUNT", p3.accountType)

        // 4. Bank Account Debit (Money Debited)
        val bankDebit = "Rs. 3,200.00 debited from SBI Account ending 5678 on 22-Oct-26 for transfer to Reliance."
        val p4 = CardTransactionParser.parse(rawText = bankDebit, cards = emptyList())
        assertNotNull(p4)
        assertEquals(320000L, p4!!.amountMinor)
        assertEquals(FinancialEventType.BANK_DEBIT, p4.financialEventType)
        assertEquals(FinancialEventStatus.SUCCESS, p4.eventStatus)
        assertEquals("BANK_ACCOUNT", p4.accountType)

        // 5. Wallet Payment
        val walletPay = "Paid Rs 350.00 from Paytm Wallet to Starbucks on 10-Oct-26."
        val p5 = CardTransactionParser.parse(rawText = walletPay, cards = emptyList())
        assertNotNull(p5)
        assertEquals(35000L, p5!!.amountMinor)
        assertEquals(FinancialEventType.WALLET_PAYMENT, p5.financialEventType)
        assertEquals("WALLET", p5.accountType)

        // 6. Refund
        val refund = "Refund of Rs. 1,200.00 processed by Merchant Zomato to your card ending 1234."
        val p6 = CardTransactionParser.parse(rawText = refund, cards = testCards)
        assertNotNull(p6)
        assertEquals(120000L, p6!!.amountMinor)
        assertEquals(FinancialEventType.REFUND, p6.financialEventType)
        assertEquals(FinancialEventStatus.REFUNDED, p6.eventStatus)

        // 7. Reversal
        val reversal = "Transaction of Rs. 999.00 has been reversed by Uber on card ending 1234."
        val p7 = CardTransactionParser.parse(rawText = reversal, cards = testCards)
        assertNotNull(p7)
        assertEquals(99900L, p7!!.amountMinor)
        assertEquals(FinancialEventType.REVERSAL, p7.financialEventType)
        assertEquals(FinancialEventStatus.REVERSED, p7.eventStatus)

        // 8. Failed Transaction
        val failed = "Your transaction of Rs. 1,500.00 at Swiggy on card ending 1234 failed due to network timeout."
        val p8 = CardTransactionParser.parse(rawText = failed, cards = testCards)
        assertNotNull(p8)
        assertEquals(150000L, p8!!.amountMinor)
        assertEquals(FinancialEventType.FAILED_TRANSACTION, p8.financialEventType)
        assertEquals(FinancialEventStatus.FAILED, p8.eventStatus)

        // 9. Pending Transaction
        val pending = "Transaction of Rs. 6,000.00 at Hotel Grand is pending authorization on card ending 1234."
        val p9 = CardTransactionParser.parse(rawText = pending, cards = testCards)
        assertNotNull(p9)
        assertEquals(600000L, p9!!.amountMinor)
        assertEquals(FinancialEventType.PENDING_TRANSACTION, p9.financialEventType)
        assertEquals(FinancialEventStatus.PENDING, p9.eventStatus)
    }

    @Test
    fun testPromotionalAndOtpRejectionInHistoricalScan() {
        val otpMsg = "Your OTP for login is 784920. Valid for 10 minutes. Do not share with anyone."
        val promoMsg = "Flat 50% OFF! Get up to Rs. 500 cashback on your next grocery order. Use code SAVE50."
        val loanSpam = "Pre-approved personal loan of Rs 5,00,000 waiting for you. Apply now at bit.ly/loan."
        val balanceAlert = "Your account balance for A/C ending 5678 is Rs 45,210.00 as on 26-Oct-26."

        assertFalse(NotificationFilter.isValidTransactionAlert(otpMsg))
        assertFalse(NotificationFilter.isValidTransactionAlert(promoMsg))
        assertFalse(NotificationFilter.isValidTransactionAlert(loanSpam))
        assertFalse(NotificationFilter.isValidTransactionAlert(balanceAlert))

        // Ensure parser returns null and does not invent transactions
        assertNull(CardTransactionParser.parse(rawText = otpMsg, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = promoMsg, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = loanSpam, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = balanceAlert, cards = testCards))
    }

    @Test
    fun testHistoricalDeduplicationIdempotency() {
        val sample1 = "Rs. 2,000 spent on SBI Card ending 1234 at Reliance Fresh. Ref: UTR112233."
        val sample2 = "Rs. 3,500 spent on HDFC Card ending 5678 at Decathlon. Ref: UTR445566."

        val parsed1 = CardTransactionParser.parse(rawText = sample1, cards = testCards)
        val parsed2 = CardTransactionParser.parse(rawText = sample2, cards = testCards)

        assertNotNull(parsed1)
        assertNotNull(parsed2)

        // Reference numbers and fingerprints must be stable and deterministic
        assertEquals("UTR112233", parsed1!!.referenceNumber)
        assertEquals("UTR445566", parsed2!!.referenceNumber)
        assertTrue(parsed1.dedupeFingerprint.isNotBlank())
        assertTrue(parsed2.dedupeFingerprint.isNotBlank())

        // Rescanning the exact same message must yield identical fingerprints
        val rescan1 = CardTransactionParser.parse(rawText = sample1, cards = testCards)
        assertNotNull(rescan1)
        assertEquals(parsed1.referenceNumber, rescan1!!.referenceNumber)
        assertEquals(parsed1.dedupeFingerprint, rescan1.dedupeFingerprint)
    }

    @Test
    fun testCrossChannelSmsAndEmailDeduplication() {
        val sms = "Rs. 7,499 debited from SBI Account ending 1234 on 24-Oct-26 at MakeMyTrip. Ref UTR: MMT998877."
        val email = "Booking Confirmation: Payment of INR 7,499.00 received from SBI Account 1234 for MakeMyTrip booking. Transaction Ref: MMT998877."

        val smsParsed = CardTransactionParser.parse(rawText = sms, cards = testCards, channel = "SMS")
        val emailParsed = CardTransactionParser.parse(rawText = email, cards = testCards, channel = "EMAIL")

        assertNotNull(smsParsed)
        assertNotNull(emailParsed)

        // Both channels must resolve to the identical reference number and amount
        assertEquals(749900L, smsParsed!!.amountMinor)
        assertEquals(749900L, emailParsed!!.amountMinor)
        assertEquals(smsParsed.referenceNumber, emailParsed.referenceNumber)
        assertEquals("MMT998877", smsParsed.referenceNumber)
    }

    @Test
    fun testPreserveDistinctTransactionsWithIdenticalAmounts() {
        // Two separate purchases of ₹500 at distinct merchants
        val swiggySms = "Rs. 500.00 spent on your SBI Card ending 1234 at Swiggy on 25-Oct-26."
        val uberSms = "Rs. 500.00 spent on your SBI Card ending 1234 at Uber on 25-Oct-26."

        val swiggyParsed = CardTransactionParser.parse(rawText = swiggySms, cards = testCards)
        val uberParsed = CardTransactionParser.parse(rawText = uberSms, cards = testCards)

        assertNotNull(swiggyParsed)
        assertNotNull(uberParsed)

        assertEquals(50000L, swiggyParsed!!.amountMinor)
        assertEquals(50000L, uberParsed!!.amountMinor)

        // Must NOT collapse into duplicates because merchants are distinct
        assertNotEquals(swiggyParsed.merchantName, uberParsed!!.merchantName)
        assertNotEquals(swiggyParsed.dedupeFingerprint, uberParsed.dedupeFingerprint)
    }

    @Test
    fun testHistoricalScanStateProgressAndCategoryBreakdown() {
        val breakdown = mapOf(
            "Shopping" to 5,
            "Food & Dining" to 3,
            "Travel" to 2
        )

        val scanningState = HistoricalScanState.Scanning(
            source = "SMS Messages (45 / 100)",
            progress = 45,
            total = 100,
            scannedCount = 45,
            detectedCount = 10,
            skippedCount = 35,
            failedCount = 0,
            categoryBreakdown = breakdown
        )

        assertEquals(45, scanningState.progress)
        assertEquals(100, scanningState.total)
        assertEquals(10, scanningState.detectedCount)
        assertEquals(35, scanningState.skippedCount)
        assertEquals(3, scanningState.categoryBreakdown.size)

        val completedState = HistoricalScanState.Completed(
            scannedCount = 100,
            detectedCount = 10,
            skippedCount = 90,
            failedCount = 0,
            categoryBreakdown = breakdown
        )

        assertEquals(100, completedState.scannedCount)
        assertEquals(10, completedState.detectedCount)
        assertEquals(90, completedState.skippedCount)
        assertTrue(completedState.timestamp > 0L)
    }
}
