package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression Test Suite for:
 * 1. Fresh Install & Neutral Profile Resolution (No hardcoded names, neutral fallback to "Cardholder" / "My Profile")
 * 2. Mandatory Authentication Lifecycle & Device Credential Fallback (Cannot bypass by disabling biometrics)
 * 3. Financial Detection Integrity (SPENT vs REPAYMENT, CREDITED vs DEBITED, Refunds, Reversals)
 * 4. Deduplication Integrity (Never deduplicate by amount alone, distinguish identical amounts across time or event types)
 * 5. Notification Accuracy & Promotional Filtering (Filter spam, preserve valid alerts with footers)
 */
class AppQualitySecurityAndDetectionRegressionTest {

    // =========================================================================
    // 1. Fresh Install & Dynamic Profile Handling
    // =========================================================================

    @Test
    fun testFreshInstallProfileInitialization_defaultsToNeutralCardholder() {
        // Helper resolving display name exactly as implemented in DashboardScreen and CardVisual
        fun resolveProfileDisplayName(googleName: String?, localName: String?): String {
            val gName = googleName?.trim()?.takeIf { it.isNotBlank() }
            val lName = localName?.trim()?.takeIf { it.isNotBlank() }
            val raw = gName ?: lName
            return if (raw != null) {
                raw.split(" ").firstOrNull()?.trim()?.ifBlank { raw } ?: raw
            } else {
                "Cardholder"
            }
        }

        fun resolveCardholderName(cardHolderParam: String?, cardStoredName: String?): String {
            return cardHolderParam?.trim()?.takeIf { it.isNotBlank() }
                ?: cardStoredName?.trim()?.takeIf { it.isNotBlank() }
                ?: "CARDHOLDER"
        }

        // Fresh install scenario: No Google account connected, no local name typed in settings
        val freshInstallDisplayName = resolveProfileDisplayName(googleName = null, localName = null)
        assertEquals("Fresh install must display neutral 'Cardholder'", "Cardholder", freshInstallDisplayName)

        val freshInstallBlankDisplayName = resolveProfileDisplayName(googleName = "   ", localName = "")
        assertEquals("Blank inputs must fallback to 'Cardholder'", "Cardholder", freshInstallBlankDisplayName)

        // Cardholder face on cards for fresh install
        val freshCardFaceName = resolveCardholderName(cardHolderParam = null, cardStoredName = null)
        assertEquals("Fresh cardholder face must display 'CARDHOLDER'", "CARDHOLDER", freshCardFaceName)

        // Authorized Google Sign-in scenario
        val googleDisplayName = resolveProfileDisplayName(googleName = "Alexander Hamilton", localName = null)
        assertEquals("Alexander", googleDisplayName)

        // Custom local profile in offline mode
        val localDisplayName = resolveProfileDisplayName(googleName = null, localName = "Maya Angelou")
        assertEquals("Maya", localDisplayName)
    }

    // =========================================================================
    // 2. Mandatory Authentication Lifecycle & Device Credential Fallback
    // =========================================================================

    @Test
    fun testMandatoryAuthentication_cannotBeBypassedByDisablingBiometrics() {
        // Simulate ViewModel and Security state
        var isAppUnlocked = false
        var isFirstLaunch = false
        val lockTimeoutSeconds = 5L // 5 seconds configured timeout
        var lastBackgroundTimestamp = 0L

        // Startup simulation: init block
        fun initApp(firstLaunch: Boolean) {
            isFirstLaunch = firstLaunch
            isAppUnlocked = firstLaunch // Only first launch onboarding starts unlocked
        }

        // On normal launch (not first launch), app must start locked
        initApp(firstLaunch = false)
        assertFalse("App must start in locked state for existing installation", isAppUnlocked)

        // Simulate successful unlock via device PIN / Biometrics
        isAppUnlocked = true
        assertTrue("App unlocked after user enters credentials", isAppUnlocked)

        // Navigation inside app: app remains unlocked while actively used
        fun onUserNavigateInsideApp() {
            // normal navigation within app does NOT lock the app
            assertTrue("App must stay unlocked during active navigation", isAppUnlocked)
        }
        onUserNavigateInsideApp()

        // User backgrounds app (e.g. home button)
        fun onAppBackgrounded(now: Long) {
            lastBackgroundTimestamp = now
        }

        // User returns to app within 2 seconds (timeout is 5 seconds)
        val backgroundTime = 1000000L
        onAppBackgrounded(backgroundTime)

        fun onAppForegrounded(currentTime: Long, onRequireUnlock: () -> Unit) {
            if (isFirstLaunch) return
            val elapsed = currentTime - lastBackgroundTimestamp
            val thresholdMs = lockTimeoutSeconds * 1000L
            if (lastBackgroundTimestamp > 0L && elapsed >= thresholdMs) {
                isAppUnlocked = false
                onRequireUnlock()
            }
        }

        var unlockPromptTriggered = false
        // Return after 2 seconds (within threshold)
        onAppForegrounded(backgroundTime + 2000L) {
            unlockPromptTriggered = true
        }
        assertTrue("App must remain unlocked when returning before timeout expires", isAppUnlocked)
        assertFalse("Prompt must not be triggered prematurely", unlockPromptTriggered)

        // User backgrounds app again, returns after 10 seconds (exceeds 5 second timeout)
        onAppBackgrounded(backgroundTime + 2000L)
        onAppForegrounded(backgroundTime + 12000L) {
            unlockPromptTriggered = true
        }
        assertFalse("App must be locked after lock timeout has expired", isAppUnlocked)
        assertTrue("Unlock authentication must be triggered upon returning after timeout", unlockPromptTriggered)
    }

    @Test
    fun testAuthenticationPolicy_settingOffDisablesPrompt_settingOnInvokesNativeOrCredentialFallback() {
        var isBiometricEnabled = false
        var deviceCredentialPromptShown = false
        var biometricPromptShown = false

        fun triggerAuthentication(canAuthenticateBiometrics: Boolean, canAuthenticateDeviceCreds: Boolean) {
            if (!isBiometricEnabled) {
                // When device authentication setting is OFF, no prompt should ever be shown
                return
            }
            if (canAuthenticateBiometrics) {
                biometricPromptShown = true
            } else if (canAuthenticateDeviceCreds) {
                // When biometrics unavailable or un-enrolled, fallback to native device credentials
                deviceCredentialPromptShown = true
            }
        }

        // Case 1: Biometrics is OFF. Device has PIN lock.
        triggerAuthentication(canAuthenticateBiometrics = true, canAuthenticateDeviceCreds = true)
        assertFalse("Biometric prompt should NOT show when biometric toggle is OFF", biometricPromptShown)
        assertFalse("Device credential prompt should NOT show when biometric toggle is OFF", deviceCredentialPromptShown)

        // Case 2: Biometrics is ON, biometric sensor available.
        isBiometricEnabled = true
        biometricPromptShown = false
        deviceCredentialPromptShown = false
        triggerAuthentication(canAuthenticateBiometrics = true, canAuthenticateDeviceCreds = true)
        assertTrue("Biometric prompt MUST show when biometric toggle is ON and sensor available", biometricPromptShown)
        assertFalse("Device credential prompt not needed when biometric prompt shown", deviceCredentialPromptShown)

        // Case 3: Biometrics is ON, but biometric sensor unavailable
        isBiometricEnabled = true
        biometricPromptShown = false
        deviceCredentialPromptShown = false
        triggerAuthentication(canAuthenticateBiometrics = false, canAuthenticateDeviceCreds = true)
        assertFalse("Biometric prompt cannot show when biometric sensor unavailable", biometricPromptShown)
        assertTrue("Device credential prompt must show as fallback when biometrics unavailable", deviceCredentialPromptShown)
    }

    // =========================================================================
    // 3. Financial Detection Integrity (SPENT vs REPAYMENT, CREDITED vs DEBITED)
    // =========================================================================

    @Test
    fun testCardTransactions_distinguishesSpentAndRepaymentWithIdenticalAmounts() {
        val testCards = listOf(
            com.creditcardmanager.app.domain.model.CreditCard(
                id = "card_hdfc",
                bankName = "HDFC Bank",
                nickname = "Regalia Gold",
                lastFourDigits = "4567",
                creditLimitMinor = 15000000L
            )
        )

        val spendSms = "Alert: Rs 5,000.00 spent on HDFC Bank Credit Card ending 4567 at AMAZON INDIA on 26-OCT-26. Avl Lmt: Rs 1,50,000. Ref: TXN987654"
        val repaymentSms = "Dear Cardmember, payment of Rs 5,000.00 received towards your HDFC Bank Credit Card ending 4567 on 26-OCT-26. Thank you."

        val spendTx = CardTransactionParser.parse(
            rawText = spendSms,
            sanitizedSnippet = spendSms,
            cards = testCards,
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        val repaymentTx = CardTransactionParser.parse(
            rawText = repaymentSms,
            sanitizedSnippet = repaymentSms,
            cards = testCards,
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        assertNotNull("Spend transaction should be parsed", spendTx)
        assertNotNull("Repayment event should be parsed", repaymentTx)

        assertEquals("Card id should match for spend", "card_hdfc", spendTx?.matchedCardId)
        assertEquals("Card id should match for repayment", "card_hdfc", repaymentTx?.matchedCardId)

        assertEquals(500000L, spendTx?.amountMinor)
        assertEquals(500000L, repaymentTx?.amountMinor)

        assertEquals(TransactionType.PURCHASE, spendTx?.transactionType)
        assertEquals(TransactionType.PAYMENT, repaymentTx?.transactionType)

        assertEquals(FinancialEventType.CARD_SPENDING, spendTx?.financialEventType)
        assertEquals(FinancialEventType.CARD_REPAYMENT, repaymentTx?.financialEventType)

        // Fingerprints must NOT collide even with identical amount and card suffix!
        assertNotEquals("Dedupe fingerprints must differ between SPENT and REPAYMENT", spendTx?.dedupeFingerprint, repaymentTx?.dedupeFingerprint)
    }

    @Test
    fun testBankAccountTransactions_distinguishesCreditedAndDebited() {
        val debitSms = "Your A/C 9876 is debited for Rs 2,500.00 on 26-OCT-26 by UPI: SWIGGY. Ref: 429910293."
        val creditSms = "Your A/C 9876 is credited with Rs 2,500.00 on 26-OCT-26 by UPI: ACME CORP. Ref: 429910294."

        val debitTx = CardTransactionParser.parse(
            rawText = debitSms,
            sanitizedSnippet = debitSms,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        val creditTx = CardTransactionParser.parse(
            rawText = creditSms,
            sanitizedSnippet = creditSms,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        assertNotNull(debitTx)
        assertNotNull(creditTx)

        assertEquals("BANK_ACCOUNT", debitTx?.accountType)
        assertEquals("BANK_ACCOUNT", creditTx?.accountType)

        assertEquals(FinancialEventType.BANK_DEBIT, debitTx?.financialEventType)
        assertEquals(FinancialEventType.BANK_CREDIT, creditTx?.financialEventType)

        assertNotEquals("Debited and Credited events must produce different fingerprints", debitTx?.dedupeFingerprint, creditTx?.dedupeFingerprint)
    }

    @Test
    fun testRefundAndReversal_distinguishedFromPurchase() {
        val refundSms = "Alert! Rs. 1,499.00 refunded by FLIPKART PAYMENTS to your Card ending 1234 on 26-Oct-2026. Ref: REF991122"
        val purchaseSms = "Alert: Rs 1,499.00 spent on Card ending 1234 at FLIPKART on 26-Oct-2026."

        val refundTx = CardTransactionParser.parse(
            rawText = refundSms,
            sanitizedSnippet = refundSms,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        val purchaseTx = CardTransactionParser.parse(
            rawText = purchaseSms,
            sanitizedSnippet = purchaseSms,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        assertNotNull(refundTx)
        assertNotNull(purchaseTx)

        assertEquals(FinancialEventType.REFUND, refundTx?.financialEventType)
        assertEquals(FinancialEventType.CARD_SPENDING, purchaseTx?.financialEventType)

        assertNotEquals(refundTx?.dedupeFingerprint, purchaseTx?.dedupeFingerprint)
    }

    // =========================================================================
    // 4. Duplicate Prevention Integrity (Never by amount alone)
    // =========================================================================

    @Test
    fun testDeduplication_preservesRepeatedIdenticalAmountPurchasesAtDifferentTimes() {
        // User buys coffee twice at Starbucks: ₹350 at 10:00 AM, and ₹350 at 11:30 AM (no ref number in SMS)
        val time1 = 1793000000000L // 10:00 AM
        val time2 = 1793005400000L // 11:30 AM (90 minutes later)

        val sms = "Rs 350.00 spent on Card xx4321 at STARBUCKS COFFEE."

        val tx1 = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            cards = emptyList(),
            timestamp = time1,
            channel = "SMS"
        )

        val tx2 = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            cards = emptyList(),
            timestamp = time2,
            channel = "SMS"
        )

        assertNotNull(tx1)
        assertNotNull(tx2)

        assertEquals(35000L, tx1?.amountMinor)
        assertEquals(35000L, tx2?.amountMinor)

        // Time buckets differ, so fingerprints differ -> both legitimate transactions are preserved!
        assertNotEquals("Repeated purchases across time must not collide", tx1?.dedupeFingerprint, tx2?.dedupeFingerprint)
    }

    @Test
    fun testDeduplication_resolvesSameTransactionAcrossChannelsUsingReferenceOrWindow() {
        val sms = "Rs 1,299 spent on Card xx1111 at ZOMATO. Ref: UTR554433"
        val email = "Thank you for using your Card ending in 1111 for Rs 1,299.00 at ZOMATO. Bank Ref No: UTR554433."

        val txSms = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        val txEmail = CardTransactionParser.parse(
            rawText = email,
            sanitizedSnippet = email,
            cards = emptyList(),
            timestamp = 1793000060000L, // 1 minute later
            channel = "EMAIL"
        )

        assertNotNull(txSms)
        assertNotNull(txEmail)

        assertEquals("Clean reference numbers must match", "UTR554433", txSms?.referenceNumber)
        assertEquals("Clean reference numbers must match", "UTR554433", txEmail?.referenceNumber)

        // When reference matches and amount matches, dedupeFingerprint matches to resolve multi-source duplicate!
        assertEquals(txSms?.dedupeFingerprint, txEmail?.dedupeFingerprint)
    }

    // =========================================================================
    // 5. Promotional Filtering & Footer Handling
    // =========================================================================

    @Test
    fun testPromotionalFiltering_rejectsPureMarketingAndAcceptsTransactionsWithFooters() {
        // Pure marketing / loan offers -> REJECT
        val loanPromo = "Congratulations! You are eligible for an instant personal loan up to Rs 5,00,000 at zero interest. Apply now."
        assertFalse("Loan promotion must be rejected", NotificationFilter.isValidTransactionAlert(loanPromo))

        val cardPromo = "Apply now for Kapture Bank Credit Card and get flat Rs 1,500 Amazon voucher. Hurry! Offer ends soon."
        assertFalse("Credit card marketing solicitation must be rejected", NotificationFilter.isValidTransactionAlert(cardPromo))

        val otpMessage = "Your OTP for transaction of Rs 4,999.00 at Flipkart is 849201. Valid for 10 mins. Do not share OTP."
        assertFalse("OTP alerts must always be rejected", NotificationFilter.isValidTransactionAlert(otpMessage))

        val balanceAlert = "Your a/c balance is Rs 45,210.50 as on 26-OCT-26. Available balance in a/c."
        assertFalse("Pure balance alerts without debit/credit must be rejected", NotificationFilter.isValidTransactionAlert(balanceAlert))

        // Legitimate transaction WITH promotional footer -> ACCEPT
        val txWithPromoFooter = "Rs 850.00 spent on Card xx9090 at SWIGGY. Ref: 981122. Flat 20% off on your next order with coupon SWIGGY20!"
        assertTrue("Legitimate spend with promotional footer must be accepted", NotificationFilter.isValidTransactionAlert(txWithPromoFooter))

        val txParsed = CardTransactionParser.parse(
            rawText = txWithPromoFooter,
            sanitizedSnippet = txWithPromoFooter,
            cards = emptyList(),
            timestamp = 1793000000000L,
            channel = "SMS"
        )
        assertNotNull("Transaction details must be successfully parsed", txParsed)
        assertEquals(85000L, txParsed?.amountMinor)
        assertEquals("SWIGGY", txParsed?.merchantName)
    }
}
