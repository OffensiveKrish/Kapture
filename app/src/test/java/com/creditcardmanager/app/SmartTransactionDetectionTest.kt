package com.creditcardmanager.app

import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartTransactionDetectionTest {

    private val userCards = listOf(
        CreditCard(
            id = "card_hdfc_regalia",
            nickname = "Regalia Gold",
            bankName = "HDFC Bank",
            lastFourDigits = "1234",
            creditLimitMinor = 25000000L
        ),
        CreditCard(
            id = "card_sbi_simplyclick",
            nickname = "SimplyCLICK",
            bankName = "SBI Card",
            lastFourDigits = "8899",
            creditLimitMinor = 10000000L
        ),
        CreditCard(
            id = "card_icici_amazon",
            nickname = "Amazon Pay ICICI",
            bankName = "ICICI Bank",
            lastFourDigits = "5678",
            creditLimitMinor = 15000000L
        )
    )

    // ==========================================
    // 1. BANK SMS PARSING ACROSS MAJOR ISSUERS
    // ==========================================

    @Test
    fun testHdfcBankSmsParsing() {
        val sms = "Alert: Spent Rs. 3,499.00 on HDFC Bank Card ending 1234 at FLIPKART on 18-OCT-26 14:30. Avl Lmt: Rs. 1,50,000. Not you? Call 18002583838"
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("HDFC Card SMS should be parsed", detected)
        assertEquals(349900L, detected!!.amountMinor)
        assertEquals("1234", detected.cardSuffix)
        assertEquals("HDFC Bank", detected.bankName)
        assertEquals("FLIPKART", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertEquals("card_hdfc_regalia", detected.matchedCardId)
        assertEquals("Regalia Gold", detected.matchedCardName)
        assertTrue("Confidence should be high with card match", detected.confidenceScore >= 0.85f)
        assertEquals(DetectedTransactionStatus.PENDING, detected.status)
    }

    @Test
    fun testSbiCardSmsParsing() {
        val sms = "Rs.1,250.00 spent on your SBI Credit Card ending 8899 on 18-Oct-26 at RELIANCE RETAIL. Avl Lmt Rs 75,000. Ref: SBI98124."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("SBI Card SMS should be parsed", detected)
        assertEquals(125000L, detected!!.amountMinor)
        assertEquals("8899", detected.cardSuffix)
        assertEquals("SBI Card", detected.bankName)
        assertEquals("RELIANCE RETAIL", detected.merchantName)
        assertEquals("SBI98124", detected.referenceNumber)
        assertEquals("card_sbi_simplyclick", detected.matchedCardId)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertTrue(detected.confidenceScore >= 0.85f)
    }

    @Test
    fun testIciciBankSmsParsing() {
        val sms = "ICICI Bank Card 5678 debited for INR 4,890.50 on 18-Oct-26 at ZOMATO. Info: UPI/CC. Avl Limit: INR 80,000. RRN: 887216"
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("ICICI Bank Card SMS should be parsed", detected)
        assertEquals(489050L, detected!!.amountMinor)
        assertEquals("5678", detected.cardSuffix)
        assertEquals("ICICI Bank", detected.bankName)
        assertEquals("ZOMATO", detected.merchantName)
        assertEquals("card_icici_amazon", detected.matchedCardId)
        assertEquals("cat_food", detected.predictedCategory)
    }

    @Test
    fun testAxisBankSmsParsing() {
        val sms = "ALERT: Your Axis Bank Card no. XX4321 was used for INR 850.00 at UBER on 18-10-2026. Avail Limit: INR 65,000. Ref: AX89123."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = emptyList(), // Card not registered yet
            channel = "SMS"
        )

        assertNotNull("Axis Bank alert should be parsed", detected)
        assertEquals(85000L, detected!!.amountMinor)
        assertEquals("4321", detected.cardSuffix)
        assertEquals("Axis Bank", detected.bankName)
        assertEquals("UBER", detected.merchantName)
        assertEquals("AX89123", detected.referenceNumber)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertTrue(detected.confidenceScore >= 0.70f)
    }

    @Test
    fun testKotakBankSmsParsing() {
        val sms = "Kotak Card ending 3344 charged INR 2,100.00 at APOLLO PHARMACY on 18-Oct-2026. Avl bal: Rs 45,000."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = emptyList(),
            channel = "SMS"
        )

        assertNotNull("Kotak Card alert should be parsed", detected)
        assertEquals(210000L, detected!!.amountMinor)
        assertEquals("3344", detected.cardSuffix)
        assertEquals("Kotak Mahindra Bank", detected.bankName)
        assertEquals("APOLLO PHARMACY", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
    }

    @Test
    fun testAmexSmsParsing() {
        val sms = "Amex: You spent INR 12,000.00 on your Card ending 1005 at TAJ HOTELS on 18-Oct-2026."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = emptyList(),
            channel = "SMS"
        )

        assertNotNull("Amex Card alert should be parsed", detected)
        assertEquals(1200000L, detected!!.amountMinor)
        assertEquals("1005", detected.cardSuffix)
        assertEquals("American Express", detected.bankName)
        assertEquals("TAJ HOTELS", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
    }

    @Test
    fun testOneCardSmsParsing() {
        val sms = "You spent Rs. 750.00 on your OneCard ending 9012 at STARBUCKS. Ref: 102938."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = emptyList(),
            channel = "SMS"
        )

        assertNotNull("OneCard alert should be parsed", detected)
        assertEquals(75000L, detected!!.amountMinor)
        assertEquals("9012", detected.cardSuffix)
        assertEquals("OneCard", detected.bankName)
        assertEquals("STARBUCKS", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
    }

    @Test
    fun testRblBankSmsParsing() {
        val sms = "Rs. 999.00 spent on your RBL Bank Credit Card ending 7766 at BOOKMYSHOW on 18-OCT-26."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = emptyList(),
            channel = "SMS"
        )

        assertNotNull("RBL alert should be parsed", detected)
        assertEquals(99900L, detected!!.amountMinor)
        assertEquals("7766", detected.cardSuffix)
        assertEquals("RBL Bank", detected.bankName)
        assertEquals("BOOKMYSHOW", detected.merchantName)
    }

    @Test
    fun testCreditCardBillPaymentParsing() {
        val sms = "Thank you for payment of Rs 25,000.00 received towards your HDFC Bank Card ending 1234 on 18-Oct-26."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("Bill payment alert should be detected", detected)
        assertEquals(2500000L, detected!!.amountMinor)
        assertEquals(TransactionType.PAYMENT, detected.transactionType)
        assertEquals("1234", detected.cardSuffix)
        assertEquals("card_hdfc_regalia", detected.matchedCardId)
    }

    @Test
    fun testCardRefundParsing() {
        val sms = "Refund of Rs. 1,499.00 processed for your SBI Card ending 8899 from MYNTRA on 18-Oct-26."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("Refund alert should be detected", detected)
        assertEquals(149900L, detected!!.amountMinor)
        assertEquals(TransactionType.REFUND, detected.transactionType)
        assertEquals("8899", detected.cardSuffix)
        assertEquals("card_sbi_simplyclick", detected.matchedCardId)
        assertEquals("MYNTRA", detected.merchantName)
    }

    @Test
    fun testEmiInstallmentParsing() {
        val sms = "Monthly EMI of Rs. 4,500.00 for 12 months debited for your ICICI Card ending 5678."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull("EMI installment alert should be detected", detected)
        assertEquals(450000L, detected!!.amountMinor)
        assertEquals(TransactionType.EMI_INSTALLMENT, detected.transactionType)
        assertTrue(detected.isEmiDetected)
        assertEquals(12, detected.emiTenureMonths)
        assertEquals(450000L, detected.emiMonthlyAmountMinor)
    }

    // ==========================================
    // 2. EMAIL TRANSACTION NOTIFICATION PARSING
    // ==========================================

    @Test
    fun testEmailTransactionParsingFromGmail() {
        val emailBody = "Dear Customer, An amount of INR 5,499.00 has been debited from your HDFC Bank Credit Card ending with 1234 at AMAZON INDIA on 18-Oct-2026 15:45:00."
        val detected = CardTransactionParser.parse(
            rawText = emailBody,
            cards = userCards,
            channel = "EMAIL (Gmail)",
            sourcePackage = "com.google.android.gm"
        )

        assertNotNull("Email card transaction should be parsed", detected)
        assertEquals(549900L, detected!!.amountMinor)
        assertEquals("1234", detected.cardSuffix)
        assertEquals("HDFC Bank", detected.bankName)
        assertEquals("EMAIL (Gmail)", detected.originChannel)
        assertEquals("com.google.android.gm", detected.sourcePackage)
        assertEquals("card_hdfc_regalia", detected.matchedCardId)
    }

    @Test
    fun testEmailTransactionParsingFromOutlook() {
        val emailBody = "Transaction alert: INR 3,200.00 spent on ICICI Bank Credit Card ending 5678 at IKEA on 18-Oct-2026."
        val detected = CardTransactionParser.parse(
            rawText = emailBody,
            cards = userCards,
            channel = "EMAIL (Outlook)",
            sourcePackage = "com.microsoft.office.outlook"
        )

        assertNotNull("Outlook email transaction should be parsed", detected)
        assertEquals(320000L, detected!!.amountMinor)
        assertEquals("5678", detected.cardSuffix)
        assertEquals("ICICI Bank", detected.bankName)
        assertEquals("IKEA", detected.merchantName)
        assertEquals("card_icici_amazon", detected.matchedCardId)
    }

    // ==========================================
    // 3. SECURITY & IRRELEVANT NOTIFICATION FILTERING
    // ==========================================

    @Test
    fun testFilterRejectsOtpAndPin() {
        val otpSms1 = "Your OTP for transaction of Rs 500 on card ending 1234 is 482910. Do not share with anyone."
        val otpSms2 = "Use verification code 891234 to complete your login. Valid for 10 minutes."
        val otpSms3 = "Your ATM PIN is 1234. Never share your MPIN or CVV."

        assertFalse("OTP alerts must be rejected", NotificationFilter.isValidTransactionAlert(otpSms1))
        assertFalse("Verification code alerts must be rejected", NotificationFilter.isValidTransactionAlert(otpSms2))
        assertFalse("PIN alerts must be rejected", NotificationFilter.isValidTransactionAlert(otpSms3))
    }

    @Test
    fun testFilterRejectsPromotionalSpam() {
        val promo1 = "Pre-approved loan of Rs. 5 Lakhs on your HDFC credit card. Avail now at zero processing fee!"
        val promo2 = "Flat 50% off on your credit card at Swiggy! Apply coupon code FESTIVE50 now."
        val promo3 = "Congratulations! You won a scratch card with cashback up to Rs 1000. Click to claim."

        assertFalse("Loan marketing spam must be rejected", NotificationFilter.isValidTransactionAlert(promo1))
        assertFalse("Promotional coupon offers must be rejected", NotificationFilter.isValidTransactionAlert(promo2))
        assertFalse("Scratch card spam must be rejected", NotificationFilter.isValidTransactionAlert(promo3))
    }

    @Test
    fun testFilterRejectsPureBalanceAlerts() {
        val balanceAlert1 = "Available balance in your a/c is Rs. 45,200.00 as on 18-Oct-2026."
        val balanceAlert2 = "Avl bal in a/c **9812 is INR 1,20,500. Minimum balance required is Rs 10,000."

        assertFalse("Pure balance alerts must be rejected", NotificationFilter.isValidTransactionAlert(balanceAlert1))
        assertFalse("Account balance notification must be rejected", NotificationFilter.isValidTransactionAlert(balanceAlert2))
    }

    @Test
    fun testFilterRejectsNonCardUpiAndWallet() {
        val upiTransfer1 = "Paid Rs. 150 to Ramesh Sharma from your State Bank of India account via PhonePe."
        val upiTransfer2 = "Debited from a/c *1234 towards UPI transfer of Rs. 2,000 to merchant."
        val walletSms = "Added Rs. 500 to Paytm Wallet. Current wallet balance is Rs 750."

        assertFalse("Non-card UPI P2P transfer must be rejected in card-only mode", NotificationFilter.isValidTransactionAlert(upiTransfer1, creditCardOnly = true))
        assertFalse("Generic bank UPI debit must be rejected in card-only mode", NotificationFilter.isValidTransactionAlert(upiTransfer2, creditCardOnly = true))
        assertFalse("Wallet load without credit card must be rejected in card-only mode", NotificationFilter.isValidTransactionAlert(walletSms, creditCardOnly = true))
    }

    @Test
    fun testFilterRejectsGenericPaymentAppNotificationsWithoutCard() {
        // From PhonePe or Google Pay without card indication in card-only mode
        val gpayAlert = "You paid Rs. 350 to Chai Point on Google Pay."
        val phonepeAlert = "Payment of Rs 1,200 to Grocery Store successful."

        assertFalse(
            "GPay notification without card info must be rejected in card-only mode",
            NotificationFilter.isValidTransactionAlert(gpayAlert, sourcePackage = "com.google.android.apps.nbu.paisa.user", creditCardOnly = true)
        )
        assertFalse(
            "PhonePe notification without card info must be rejected in card-only mode",
            NotificationFilter.isValidTransactionAlert(phonepeAlert, sourcePackage = "com.phonepe.app", creditCardOnly = true)
        )
    }

    @Test
    fun testSanitizeRemovesOtpAndSensitiveNumbers() {
        val raw = "Spent Rs. 500 at Store. OTP 482910 sent to mobile. Reference 992812."
        val sanitized = NotificationFilter.sanitizeForStorage(raw)

        assertFalse("Sanitized text must not contain 6-digit OTP code", sanitized.contains("482910"))
        assertTrue("Sanitized text should contain mask replacement", sanitized.contains("******"))
    }

    // ==========================================
    // 4. CARD MATCHING & CONFIDENCE SCORING
    // ==========================================

    @Test
    fun testConfidenceScoringWithMatchedCard() {
        val sms = "Spent Rs. 1,000.00 on your HDFC Bank Card ending 1234 at CAFE COFFEE DAY."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals("card_hdfc_regalia", detected!!.matchedCardId)
        // Amount (+0.20), Suffix (+0.20), SuffixMatched (+0.25), Bank (+0.10), Merchant (+0.10) + base 0.20 = 1.05 -> clamped to 1.0f
        assertTrue("Confidence must exceed 0.85 when registered card matches", detected.confidenceScore >= 0.85f)
    }

    @Test
    fun testDetectionForUnmatchedNewCardSuffix() {
        // Alert has suffix 9999, but user only owns 1234, 8899, 5678
        val sms = "Spent Rs. 1,000.00 on your Axis Bank Card ending 9999 at RELIANCE DIGITAL."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertNull("Should not match user cards", detected!!.matchedCardId)
        assertEquals("9999", detected.cardSuffix)
        assertEquals("Axis Bank", detected.bankName)
        // New cards detected from alerts maintain high confidence so user can be prompted to add the card
        assertTrue("Confidence score should remain high to allow user to add new card", detected.confidenceScore >= 0.70f)
    }

    // ==========================================
    // 5. DEDUPLICATION & IN-MEMORY DEBOUNCER
    // ==========================================

    @Test
    fun testDeduplicationFingerprintConsistency() {
        val sms = "Spent Rs. 1,500.00 on HDFC Bank Card ending 1234 at ZOMATO on 18-Oct-26."
        val timestamp = 1729270000000L

        val detected1 = CardTransactionParser.parse(rawText = sms, cards = userCards, timestamp = timestamp)
        val detected2 = CardTransactionParser.parse(rawText = sms, cards = userCards, timestamp = timestamp + 1000L) // 1 second later

        assertNotNull(detected1)
        assertNotNull(detected2)
        assertEquals(
            "Dedupe fingerprints in the same 15-minute window must match",
            detected1!!.dedupeFingerprint,
            detected2!!.dedupeFingerprint
        )
    }

    @Test
    fun testInMemoryDebouncerSuppression() {
        val fingerprint = "150000:1234:zomato:19213"
        val now = System.currentTimeMillis()

        assertFalse("First call should not be debounced", AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, now))
        AutomaticDetectionEngine.recordFingerprint(fingerprint, now)
        assertTrue("Immediate subsequent call should be debounced", AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, now + 1000L))
        assertTrue("Call within 15 minutes should be debounced", AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, now + 500000L))
    }

    // ==========================================
    // 6. LIFECYCLE STATE TRANSITIONS & ROOM MAPPERS
    // ==========================================

    @Test
    fun testLifecycleStatusTransitions() {
        val sms = "Alert: Spent Rs. 2,000.00 on HDFC Bank Card ending 1234 at NIKE."
        val detected = CardTransactionParser.parse(rawText = sms, cards = userCards)
        assertNotNull(detected)

        // Initially PENDING
        assertEquals(DetectedTransactionStatus.PENDING, detected!!.status)
        assertNull(detected.savedTransactionId)

        // Transition to SAVED
        val saved = detected.copy(
            status = DetectedTransactionStatus.SAVED,
            savedTransactionId = "txn_saved_123"
        )
        assertEquals(DetectedTransactionStatus.SAVED, saved.status)
        assertEquals("txn_saved_123", saved.savedTransactionId)

        // Transition to DISMISSED
        val dismissed = detected.copy(
            status = DetectedTransactionStatus.DISMISSED
        )
        assertEquals(DetectedTransactionStatus.DISMISSED, dismissed.status)
    }

    @Test
    fun testEntityDomainMappersPreserveAllFields() {
        val sms = "Spent Rs. 4,500.00 on HDFC Bank Card ending 1234 at DECATHLON."
        val domain = CardTransactionParser.parse(rawText = sms, cards = userCards)!!
        val entity = domain.toEntity()

        assertEquals(domain.id, entity.id)
        assertEquals(domain.amountMinor, entity.amountMinor)
        assertEquals(domain.currencyCode, entity.currencyCode)
        assertEquals(domain.merchantName, entity.merchantName)
        assertEquals(domain.cardSuffix, entity.cardSuffix)
        assertEquals(domain.bankName, entity.bankName)
        assertEquals(domain.matchedCardId, entity.matchedCardId)
        assertEquals(domain.transactionType, entity.transactionType)
        assertEquals(domain.status, entity.status)
        assertEquals(domain.dedupeFingerprint, entity.dedupeFingerprint)

        val restoredDomain = entity.toDomain()
        assertEquals(domain.id, restoredDomain.id)
        assertEquals(domain.amountMinor, restoredDomain.amountMinor)
        assertEquals(domain.merchantName, restoredDomain.merchantName)
        assertEquals(domain.cardSuffix, restoredDomain.cardSuffix)
        assertEquals(domain.status, restoredDomain.status)
        assertEquals(domain.dedupeFingerprint, restoredDomain.dedupeFingerprint)
    }

    // ==========================================
    // 7. MULTIPLE CONSECUTIVE TRANSACTIONS & SBI APP TESTS
    // ==========================================

    @Test
    fun testMultipleConsecutiveIdenticalSbiTransactionsHaveUniqueFingerprints() {
        val refNumbers = listOf(
            "629911223341",
            "629911223342",
            "629911223343",
            "629911223344",
            "629911223345"
        )
        val timestamp = System.currentTimeMillis()

        val detectedList = refNumbers.mapIndexed { index, ref ->
            val sms = "Rs.2,000.00 spent on your SBI Credit Card ending 8899 on 26-Oct-26 at MOHAN SAMANTA. Avl Lmt Rs 90,000. Ref No. $ref."
            CardTransactionParser.parse(
                rawText = sms,
                cards = userCards,
                timestamp = timestamp + (index * 30_000L), // 30 seconds apart
                channel = "SMS"
            )
        }

        assertEquals(5, detectedList.size)
        detectedList.forEachIndexed { index, detected ->
            assertNotNull("Transaction $index must be parsed successfully", detected)
            assertEquals(200000L, detected!!.amountMinor)
            assertEquals("8899", detected.cardSuffix)
            assertEquals("MOHAN SAMANTA", detected.merchantName)
            assertEquals(refNumbers[index], detected.referenceNumber)
            assertEquals("card_sbi_simplyclick", detected.matchedCardId)
        }

        // All 5 must have distinct dedupe fingerprints
        val uniqueFingerprints = detectedList.map { it!!.dedupeFingerprint }.toSet()
        assertEquals("All 5 transactions with distinct ref numbers must have unique fingerprints", 5, uniqueFingerprints.size)
    }

    @Test
    fun testOfficialSbiCardAppPackageDetection() {
        val notificationText = "Transaction Alert: Rs 1,999.00 spent on card ending 8899 at CROMA."
        val detected = CardTransactionParser.parse(
            rawText = notificationText,
            cards = userCards,
            channel = "NOTIFICATION",
            sourcePackage = "com.ge.capital.konysbiapp"
        )

        assertNotNull("Notification from official SBI Card package should be parsed", detected)
        assertEquals("SBI Card", detected!!.bankName)
        assertEquals("card_sbi_simplyclick", detected.matchedCardId)
        assertEquals(199900L, detected.amountMinor)
        assertEquals("CROMA", detected.merchantName)
    }

    @Test
    fun testSenderAddressIdentificationForSbi() {
        // SMS body has no mention of "SBI", only card suffix and merchant
        val sms = "Alert: Spent Rs 2,500.00 on card ending 8899 at RELIANCE DIGITAL on 26-Oct-26."
        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = userCards,
            channel = "SMS",
            senderAddress = "VK-SBICRD-S"
        )

        assertNotNull("SMS with SBI sender address must be parsed", detected)
        assertEquals("SBI Card", detected!!.bankName)
        assertEquals("card_sbi_simplyclick", detected.matchedCardId)
        assertEquals(250000L, detected.amountMinor)
        assertEquals("RELIANCE DIGITAL", detected.merchantName)
    }

    @Test
    fun testReferencePatternVariants() {
        val patterns = listOf(
            "Rs.500 spent on SBI Card 8899 at SWIGGY. Ref No. 6299112233" to "6299112233",
            "Rs.500 spent on SBI Card 8899 at SWIGGY. Txn ID - E89123456" to "E89123456",
            "Rs.500 spent on SBI Card 8899 at SWIGGY. UPI Ref ID: 123456789" to "123456789",
            "Rs.500 spent on SBI Card 8899 at SWIGGY. RRN: 9912837465" to "9912837465",
            "Rs.500 spent on SBI Card 8899 at SWIGGY. SR No. 44123998" to "44123998"
        )

        for ((text, expectedRef) in patterns) {
            val detected = CardTransactionParser.parse(
                rawText = text,
                cards = userCards,
                channel = "SMS"
            )
            assertNotNull("Should parse for text: $text", detected)
            assertEquals("Reference number should match for text: $text", expectedRef, detected!!.referenceNumber)
        }
    }
}
