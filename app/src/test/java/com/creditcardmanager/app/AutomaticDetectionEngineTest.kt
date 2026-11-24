package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.StatementConfidenceLevel
import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomaticDetectionEngineTest {

    @Test
    fun testDetectPurchaseSms() {
        val sms = "Alert: Spent Rs. 2,450.00 on HDFC Bank Card ending 4321 at SWIGGY on 18-OCT-26. Avl Lmt: Rs 1,45,000."
        val detected = AutomaticDetectionEngine.detect(sms)

        assertNotNull("Should detect valid debit transaction", detected)
        assertEquals(245000L, detected!!.amountMinor)
        assertEquals("SWIGGY", detected.merchantName)
        assertEquals("4321", detected.cardSuffix)
        assertEquals("HDFC Bank", detected.bankName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertEquals("cat_food", detected.predictedCategory)
        assertTrue("Confidence should be high for complete fields", detected.confidenceScore >= 0.7f)
    }

    @Test
    fun testDetectRefundSms() {
        val sms = "Refund of INR 1,299.00 credited back to your ICICI Bank Credit Card ending with 9876 from AMAZON. Ref: TXN987123."
        val detected = AutomaticDetectionEngine.detect(sms)

        assertNotNull("Should detect refund alert", detected)
        assertEquals(129900L, detected!!.amountMinor)
        assertEquals(TransactionType.REFUND, detected.transactionType)
        assertEquals("9876", detected.cardSuffix)
        assertEquals("ICICI Bank", detected.bankName)
        assertEquals("AMAZON", detected.merchantName)
        assertEquals("cat_shopping", detected.predictedCategory)
    }

    @Test
    fun testDetectBillPayment() {
        val sms = "Thank you for payment of Rs 12,500.00 received towards your SBI Card ending 5432 on 18-Oct-26."
        val detected = AutomaticDetectionEngine.detect(sms)

        assertNotNull("Should detect bill payment alert", detected)
        assertEquals(1250000L, detected!!.amountMinor)
        assertEquals(TransactionType.PAYMENT, detected.transactionType)
        assertEquals("5432", detected.cardSuffix)
        assertEquals("SBI Card", detected.bankName)
    }

    @Test
    fun testDetectEmiTransaction() {
        val sms = "Monthly EMI of Rs. 3,500.00 debited for 6M EMI on your Axis Bank Card ending 1122. Ref: EMI9821."
        val detected = AutomaticDetectionEngine.detect(sms)

        assertNotNull("Should detect EMI installment alert", detected)
        assertEquals(350000L, detected!!.amountMinor)
        assertEquals(TransactionType.EMI_INSTALLMENT, detected.transactionType)
        assertEquals("1122", detected.cardSuffix)
        assertTrue(detected.isEmiDetected)
        assertEquals(6, detected.emiTenureMonths)
    }

    @Test
    fun testDetectAnnualFee() {
        val sms = "Annual fee of Rs. 2,999.00 + GST charged on your HDFC Bank Card ending 7777."
        val detected = AutomaticDetectionEngine.detect(sms)

        assertNotNull("Should detect fee alert", detected)
        assertEquals(299900L, detected!!.amountMinor)
        assertEquals(TransactionType.ANNUAL_FEE, detected.transactionType)
        assertEquals("7777", detected.cardSuffix)
    }

    @Test
    fun testCardVariantAndPortfolioResolution() {
        val sampleCard = CreditCard(
            id = "card_infinia",
            nickname = "Infinia Metal",
            bankName = "HDFC Bank",
            lastFourDigits = "9900",
            creditLimitMinor = 100000000L
        )

        val sms = "Spent Rs. 15,000.00 on your HDFC Bank Card ending 9900 at APPLE STORE."
        val detected = AutomaticDetectionEngine.detect(
            text = sms,
            cards = listOf(sampleCard)
        )

        assertNotNull(detected)
        assertEquals("card_infinia", detected!!.matchedCardId)
        assertEquals("Infinia Metal", detected.matchedCardName)
        assertNotNull(detected.detectedVariant)
        assertEquals("hdfc_infinia", detected.detectedVariant!!.id)
        assertEquals("INFINIA METAL", detected.detectedVariant!!.badgeLabel)
    }

    @Test
    fun testDuplicateDetection() {
        val now = System.currentTimeMillis()
        val existing = listOf(
            Transaction(
                id = "tx1",
                cardId = "card1",
                description = "UBER",
                merchantName = "UBER",
                amountMinor = 45000L,
                transactionDate = now - 10000L
            )
        )

        val sms = "Spent Rs. 450.00 on your SBI Card ending 5555 to UBER on 18-OCT."
        val detected = AutomaticDetectionEngine.detect(sms, existingTransactions = existing, currentTime = now)

        assertNotNull(detected)
        assertTrue("Should flag as potential duplicate within 24h window", detected!!.isPotentialDuplicate)
    }

    @Test
    fun testStatementIntelligenceParsing() {
        val alert = "Your SBI Card ending 1234 statement is generated. Total Due: Rs 18,450.00. Min Due: Rs 950.00. Payment Due Date: 05-Nov-2026."
        val detected = StatementIntelligenceEngine.parseStatementText(alert)

        assertNotNull("Should parse statement alert", detected)
        assertEquals(1845000L, detected!!.statementClosingBalanceMinor)
        assertEquals(95000L, detected.minimumAmountDueMinor)
        assertEquals("1234", detected.cardSuffix)
        assertEquals(StatementConfidenceLevel.HIGH, detected.confidence)
    }
}
