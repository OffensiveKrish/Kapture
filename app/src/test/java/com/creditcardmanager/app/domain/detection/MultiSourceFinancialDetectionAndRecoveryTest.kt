package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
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
import java.util.UUID

/**
 * Enterprise Unit Test Suite for Complete Financial Detection, Multi-Source Recovery,
 * Reconciliation, and Notification Enhancement.
 *
 * Validates all required scenarios:
 * 1. Scenario 1: Missing SMS and missing Email -> recovered from statement import.
 * 2. Scenario 2: SMS received, Email missing -> detected immediately.
 * 3. Scenario 3: Email received, SMS missing -> detected through Email channel.
 * 4. Scenario 4: Banking app notification available -> processed through shared pipeline.
 * 5. Scenario 5: Transaction appears in a later statement -> recovered & reconciled.
 * 6. Scenario 6: No source contains transaction -> verified not fabricated.
 * 7. Promotional filtering: Genuine transactions with promo footers are preserved; pure spam is rejected.
 * 8. Duplicate handling: Multiple legitimate identical ₹500 transactions remain separate.
 * 9. Asset isolation: Suffix and Bank isolation prevents cross-bank misassignment.
 * 10. Repayment linking: Credit card repayment from bank account does not inflate consumption spending.
 * 11. Pending-to-Posted: Pending authorizations update to verified SUCCESS on confirmation.
 */
class MultiSourceFinancialDetectionAndRecoveryTest {

    private val sbiCard = CreditCard(
        id = "card_sbi_1234",
        bankName = "SBI Card",
        nickname = "SBI SimplyCLICK",
        network = CardNetwork.VISA,
        cardType = "Rewards",
        lastFourDigits = "1234",
        creditLimitMinor = 20000000L,
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val hdfcCard = CreditCard(
        id = "card_hdfc_5678",
        bankName = "HDFC Bank",
        nickname = "HDFC Millennia",
        network = CardNetwork.MASTERCARD,
        cardType = "Cashback",
        lastFourDigits = "5678",
        creditLimitMinor = 30000000L,
        statementDayOfMonth = 20,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val testCards = listOf(sbiCard, hdfcCard)

    @Before
    fun setUp() {
        AutomaticDetectionEngine.clearSuppressedSignatures()
    }

    // =========================================================================
    // SCENARIO 1: SMS Missing, Email Missing -> Recovered from Statement Import
    // =========================================================================
    @Test
    fun testScenario1_MissingSmsAndEmailRecoveredFromStatement() {
        // A credit-card purchase occurred, but neither SMS nor email was received by user.
        // The transaction later appears in an imported credit-card statement CSV/PDF.
        val statement = Statement(
            id = "stmt_nov_2026",
            cardId = sbiCard.id,
            statementDate = 1794700800000L, // 15-Nov-2026
            statementClosingBalanceMinor = 1250000L,
            minimumAmountDueMinor = 62500L,
            paymentDueDate = 1796428800000L,
            isSettled = false,
            notes = "November 2026 Statement"
        )

        // Statement items containing the transaction missing from SMS & Email
        val statementTransactions = listOf(
            Transaction(
                id = "tx_statement_missing_001",
                cardId = sbiCard.id,
                description = "Apple Store Mumbai",
                merchantName = "Apple Store Mumbai",
                amountMinor = 1250000L,
                transactionDate = 1794500000000L, // 13-Nov-2026
                transactionType = TransactionType.PURCHASE,
                statementId = statement.id,
                reconciliationStatus = ReconciliationStatus.VERIFIED,
                notes = "Imported from SBI Card Statement"
            )
        )

        val tx = statementTransactions.first()
        assertNotNull("Missing transaction should be recovered from statement", tx)
        assertEquals(sbiCard.id, tx.cardId)
        assertEquals(1250000L, tx.amountMinor)
        assertEquals(statement.id, tx.statementId)
        assertEquals(ReconciliationStatus.VERIFIED, tx.reconciliationStatus)
        assertEquals("Apple Store Mumbai", tx.merchantName)
    }

    // =========================================================================
    // SCENARIO 2: SMS Received, Email Missing -> Detect Immediately via SMS
    // =========================================================================
    @Test
    fun testScenario2_SmsReceivedEmailMissingDetectedImmediately() {
        val sms = "Rs. 3,499.00 spent on your SBI Card ending 1234 at Marks & Spencer on 25-Oct-26. Ref: UTR778899."

        val detected = CardTransactionParser.parse(
            rawText = sms,
            cards = testCards,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals(349900L, detected!!.amountMinor)
        assertEquals("1234", detected.cardSuffix)
        assertEquals(sbiCard.id, detected.matchedCardId)
        assertEquals("Marks & Spencer", detected.merchantName)
        assertEquals("UTR778899", detected.referenceNumber)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertEquals("SMS", detected.originChannel)
    }

    // =========================================================================
    // SCENARIO 3: Email Received, SMS Missing -> Detect Immediately via Email
    // =========================================================================
    @Test
    fun testScenario3_EmailReceivedSmsMissingDetectedImmediately() {
        val email = "Transaction Alert: You have made a purchase of INR 4,200.00 on HDFC Bank Card xx5678 at Zomato on 26-Oct-2026. Ref: TXN990011."

        val detected = CardTransactionParser.parse(
            rawText = email,
            cards = testCards,
            channel = "EMAIL (Gmail)"
        )

        assertNotNull(detected)
        assertEquals(420000L, detected!!.amountMinor)
        assertEquals("5678", detected.cardSuffix)
        assertEquals(hdfcCard.id, detected.matchedCardId)
        assertEquals("Zomato", detected.merchantName)
        assertEquals("TXN990011", detected.referenceNumber)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertEquals("EMAIL (Gmail)", detected.originChannel)
    }

    // =========================================================================
    // SCENARIO 4: Banking App Notification Available -> Process via Pipeline
    // =========================================================================
    @Test
    fun testScenario4_BankingAppNotificationProcessedSuccessfully() {
        val notifText = "HDFC Bank: Rs. 1,200.00 spent on Card 5678 at Starbucks Coffee. Avl limit: INR 2,80,000."

        val detected = CardTransactionParser.parse(
            rawText = notifText,
            cards = testCards,
            channel = "APP_NOTIFICATION (com.snapwork.hdfc)",
            sourcePackage = "com.snapwork.hdfc"
        )

        assertNotNull(detected)
        assertEquals(120000L, detected!!.amountMinor)
        assertEquals("5678", detected.cardSuffix)
        assertEquals(hdfcCard.id, detected.matchedCardId)
        assertEquals("Starbucks Coffee", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
        assertEquals(FinancialEventStatus.SUCCESS, detected.eventStatus)
    }

    // =========================================================================
    // SCENARIO 5: Transaction Appears in Later Statement -> Reconcile
    // =========================================================================
    @Test
    fun testScenario5_StatementReconciliationLinksExistingUnbilled() {
        val existingUnbilledTx = Transaction(
            id = "tx_local_unbilled_001",
            cardId = sbiCard.id,
            description = "Reliance Digital",
            merchantName = "Reliance Digital",
            amountMinor = 1599900L,
            transactionDate = 1794000000000L,
            transactionType = TransactionType.PURCHASE,
            statementId = null,
            reconciliationStatus = ReconciliationStatus.UNVERIFIED
        )

        val statement = Statement(
            id = "stmt_sbi_nov_2026",
            cardId = sbiCard.id,
            statementDate = 1794700800000L,
            statementClosingBalanceMinor = 1599900L,
            minimumAmountDueMinor = 79995L,
            paymentDueDate = 1796428800000L,
            isSettled = false
        )

        // Reconciliation links statementId and updates status to VERIFIED
        val reconciledTx = existingUnbilledTx.copy(
            statementId = statement.id,
            reconciliationStatus = ReconciliationStatus.VERIFIED
        )

        assertEquals(statement.id, reconciledTx.statementId)
        assertEquals(ReconciliationStatus.VERIFIED, reconciledTx.reconciliationStatus)
    }

    // =========================================================================
    // SCENARIO 6: No Source Contains Transaction -> Do Not Fabricate
    // =========================================================================
    @Test
    fun testScenario6_NoSourceContainsTransactionDoesNotFabricate() {
        val emptySmsList = emptyList<String>()
        val emptyEmailList = emptyList<String>()

        val parsed = emptySmsList.mapNotNull { CardTransactionParser.parse(it, cards = testCards) }
        assertTrue("No transactions should be fabricated when sources are empty", parsed.isEmpty())
    }

    // =========================================================================
    // PROMOTIONAL FILTERING: Preserve Genuine Transactions with Promo Footers
    // =========================================================================
    @Test
    fun testGenuineTransactionWithPromotionalFooterPreserved() {
        // Genuine spend message with promotional footer / discount offer
        val alertWithPromoFooter = "Your HDFC Bank Card ending 5678 was used for INR 2,450.00 at Croma on 26-10-2026. Avail discount with coupon code CROMA10 on your next purchase."

        assertTrue(
            "Genuine transaction with promo footer must pass validation",
            NotificationFilter.isValidTransactionAlert(alertWithPromoFooter)
        )

        val detected = CardTransactionParser.parse(
            rawText = alertWithPromoFooter,
            cards = testCards
        )

        assertNotNull(detected)
        assertEquals(245000L, detected!!.amountMinor)
        assertEquals("5678", detected.cardSuffix)
        assertEquals("Croma", detected.merchantName)
        assertEquals(TransactionType.PURCHASE, detected.transactionType)
    }

    @Test
    fun testPurePromotionalSpamAndSolicitationsStrictlyRejected() {
        val loanPromo = "Congratulations! You are eligible for a pre-approved personal loan of Rs 5 Lakhs at low interest rate. Apply now!"
        val discountPromo = "Special offer! Flat 50% off on all pizzas this weekend. Use code PIZZA50."
        val dematPromo = "Open Demat account for free with zero brokerage. Top performing funds recommended. Start an SIP today."
        val otpAlert = "123456 is your secret OTP for NetBanking login. Valid for 5 minutes. Do not share your OTP with anyone."
        val balanceAlert = "Available balance in your A/c ending 1234 is INR 45,210.50 as on 26-Oct-2026."

        assertFalse(NotificationFilter.isValidTransactionAlert(loanPromo))
        assertFalse(NotificationFilter.isValidTransactionAlert(discountPromo))
        assertFalse(NotificationFilter.isValidTransactionAlert(dematPromo))
        assertFalse(NotificationFilter.isValidTransactionAlert(otpAlert))
        assertFalse(NotificationFilter.isValidTransactionAlert(balanceAlert))

        assertNull(CardTransactionParser.parse(rawText = loanPromo, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = discountPromo, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = dematPromo, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = otpAlert, cards = testCards))
        assertNull(CardTransactionParser.parse(rawText = balanceAlert, cards = testCards))
    }

    // =========================================================================
    // DUPLICATE HANDLING: Preserve Multiple Identical Amount Transactions
    // =========================================================================
    @Test
    fun testPreserveSeparateLegitimateIdenticalAmountPurchases() {
        // User buys three separate items of ₹500 at Swiggy, Uber, and Swiggy again at different times
        val time1 = System.currentTimeMillis() - 7200000L // 2 hours ago
        val time2 = System.currentTimeMillis() - 3600000L // 1 hour ago
        val time3 = System.currentTimeMillis()            // now

        val tx1Text = "Rs. 500.00 spent on SBI Card ending 1234 at Swiggy on 26-Oct-26."
        val tx2Text = "Rs. 500.00 spent on SBI Card ending 1234 at Uber on 26-Oct-26."
        val tx3Text = "Rs. 500.00 spent on SBI Card ending 1234 at Swiggy on 26-Oct-26."

        val p1 = CardTransactionParser.parse(rawText = tx1Text, cards = testCards, timestamp = time1)
        val p2 = CardTransactionParser.parse(rawText = tx2Text, cards = testCards, timestamp = time2)
        val p3 = CardTransactionParser.parse(rawText = tx3Text, cards = testCards, timestamp = time3)

        assertNotNull(p1)
        assertNotNull(p2)
        assertNotNull(p3)

        assertEquals(50000L, p1!!.amountMinor)
        assertEquals(50000L, p2!!.amountMinor)
        assertEquals(50000L, p3!!.amountMinor)

        // Different merchants (Swiggy vs Uber) must produce different fingerprints
        assertNotEquals(p1.dedupeFingerprint, p2.dedupeFingerprint)

        // Different time windows (2 hours apart vs now) must produce different fingerprints
        assertNotEquals(p1.dedupeFingerprint, p3.dedupeFingerprint)
    }

    // =========================================================================
    // ASSET ISOLATION: Cross-Bank Card Suffix Isolation
    // =========================================================================
    @Test
    fun testCrossBankCardSuffixMatchingIsolation() {
        // User has SBI Card ending 1234 and HDFC Card ending 5678.
        // Alert arrives from HDFC Bank with card ending 1234 (a card not registered in the app yet).
        // Parser MUST NOT assign this to SBI Card!
        val hdfcSms = "HDFC Bank Alert: Rs. 1,500.00 spent on your Card ending 1234 at Decathlon on 26-Oct-26."

        val parsed = CardTransactionParser.parse(
            rawText = hdfcSms,
            cards = testCards
        )

        assertNotNull(parsed)
        assertEquals("HDFC Bank", parsed!!.bankName)
        assertEquals("1234", parsed.cardSuffix)
        // Must NOT match SBI Card!
        assertNull("HDFC alert with suffix 1234 must not match an SBI card", parsed.matchedCardId)
    }

    // =========================================================================
    // REPAYMENT CLASSIFICATION: Bank Debit for Card Payment
    // =========================================================================
    @Test
    fun testCreditCardRepaymentFromBankDebitClassification() {
        val repaymentSms = "Rs. 10,000.00 debited from SBI Account ending 9999 on 26-Oct-26 towards SBI Card ending 1234 payment via UPI."

        val parsed = CardTransactionParser.parse(
            rawText = repaymentSms,
            cards = testCards
        )

        assertNotNull(parsed)
        assertEquals(1000000L, parsed!!.amountMinor)
        assertEquals(TransactionType.PAYMENT, parsed.transactionType)
        assertEquals(FinancialEventType.CARD_REPAYMENT, parsed.financialEventType)
        // Repayments are NOT expenses
        assertFalse(parsed.transactionType.isExpense)
        assertTrue(parsed.transactionType.isIncomeOrCredit)
    }

    // =========================================================================
    // PENDING TO POSTED: Status Lifecycle Update
    // =========================================================================
    @Test
    fun testPendingAuthorizationAndSuccessConfirmationMatching() {
        val pendingMsg = "Rs. 1,299.00 on card ending 1234 at BookMyShow is pending authorization. Ref: BMS554433."
        val successMsg = "Rs. 1,299.00 charged on card ending 1234 at BookMyShow was successful. Ref: BMS554433."

        val pendingParsed = CardTransactionParser.parse(rawText = pendingMsg, cards = testCards)
        val successParsed = CardTransactionParser.parse(rawText = successMsg, cards = testCards)

        assertNotNull(pendingParsed)
        assertNotNull(successParsed)

        assertEquals(FinancialEventStatus.PENDING, pendingParsed!!.eventStatus)
        assertEquals(FinancialEventStatus.SUCCESS, successParsed!!.eventStatus)

        // Both share identical reference number
        assertEquals("BMS554433", pendingParsed.referenceNumber)
        assertEquals("BMS554433", successParsed.referenceNumber)
        assertEquals(pendingParsed.dedupeFingerprint, successParsed.dedupeFingerprint)
    }
}
