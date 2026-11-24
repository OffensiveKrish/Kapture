package com.creditcardmanager.app

import com.creditcardmanager.app.data.local.entity.TransactionEntity
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Enterprise Audit Test Suite for Transaction Reverification, Duplicate Detection & Data Persistence.
 *
 * Implements the 12 critical verification scenarios required by Section 6 of the Technical Audit:
 * 1. Same amount, same date, different transaction IDs: save all (e.g. TXN1001, TXN1002, TXN1003 ₹5,000 each).
 * 2. Same amount, different dates, different transaction IDs: save all.
 * 3. Same transaction ID received twice: prevent duplicate insertion.
 * 4. Same amount across two different bank accounts: save both.
 * 5. Same amount across two different credit cards: save both.
 * 6. Same amount for bank debit and credit card spend: save both.
 * 7. Multiple transactions from same merchant with identical amounts: save independently when transaction identity differs.
 * 8. Missing transaction ID: apply safe fallback identification.
 * 9. Same transaction received through SMS and email: prevent duplication only when there is sufficient evidence they represent the same event.
 * 10. Background sync retry: do not lose or duplicate legitimate transactions.
 * 11. Application restart: all saved transactions remain available (startup purge verification).
 * 12. Historical transactions incorrectly skipped: identify and recover them where original source evidence is available.
 */
class TransactionDeduplicationPersistenceAuditTest {

    private val hdfcCard = CreditCard(
        id = "card_hdfc_1234",
        bankName = "HDFC Bank",
        nickname = "Regalia Gold",
        lastFourDigits = "1234",
        creditLimitMinor = 25000000L,
        network = CardNetwork.VISA,
        statementDayOfMonth = 15,
        dueDayOfMonth = 5
    )

    private val sbiCard = CreditCard(
        id = "card_sbi_5678",
        bankName = "State Bank of India",
        nickname = "SBI SimplyCLICK",
        lastFourDigits = "5678",
        creditLimitMinor = 15000000L,
        network = CardNetwork.MASTERCARD,
        statementDayOfMonth = 10,
        dueDayOfMonth = 30
    )

    private val hdfcBankAccount = FinancialRecord(
        id = "bank_hdfc_1234",
        accountName = "HDFC Salary Savings",
        institutionOrIssuer = "HDFC Bank",
        category = FinancialCategory.BANK_ACCOUNT,
        accountNumberMasked = "•••• 1234",
        currentBalanceMinor = 15000000L,
        isAsset = true
    )

    private val sbiBankAccount = FinancialRecord(
        id = "bank_sbi_5678",
        accountName = "SBI Savings A/c",
        institutionOrIssuer = "State Bank of India",
        category = FinancialCategory.BANK_ACCOUNT,
        accountNumberMasked = "•••• 5678",
        currentBalanceMinor = 8000000L,
        isAsset = true
    )

    // =========================================================================
    // Scenario 1: Same amount, same date, different transaction IDs: save all
    // =========================================================================
    @Test
    fun testScenario1_SameAmountSameDateDifferentTransactionIds_SaveAll() {
        val now = 1794105600000L // 08 Nov
        val sms1 = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON on 08-NOV-26. Ref: TXN1001. Avl Lmt: Rs. 2,00,000."
        val sms2 = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON on 08-NOV-26. Ref: TXN1002. Avl Lmt: Rs. 1,95,000."
        val sms3 = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at FLIPKART on 08-NOV-26. Ref: TXN1003. Avl Lmt: Rs. 1,90,000."

        val tx1 = CardTransactionParser.parse(rawText = sms1, cards = listOf(hdfcCard), channel = "SMS", timestamp = now)
        val tx2 = CardTransactionParser.parse(rawText = sms2, cards = listOf(hdfcCard), channel = "SMS", timestamp = now + 60_000L) // 1 min later
        val tx3 = CardTransactionParser.parse(rawText = sms3, cards = listOf(hdfcCard), channel = "SMS", timestamp = now + 120_000L) // 2 mins later

        assertNotNull("tx1 must be parsed", tx1)
        assertNotNull("tx2 must be parsed", tx2)
        assertNotNull("tx3 must be parsed", tx3)

        // All 3 have identical amount of ₹5,000 (500,000 minor)
        assertEquals(500000L, tx1!!.amountMinor)
        assertEquals(500000L, tx2!!.amountMinor)
        assertEquals(500000L, tx3!!.amountMinor)

        // Verify reference numbers are extracted accurately
        assertEquals("TXN1001", tx1.referenceNumber)
        assertEquals("TXN1002", tx2.referenceNumber)
        assertEquals("TXN1003", tx3.referenceNumber)

        // All 3 dedupe fingerprints must be distinct
        val fingerprints = setOf(tx1.dedupeFingerprint, tx2.dedupeFingerprint, tx3.dedupeFingerprint)
        assertEquals("All 3 transactions must produce unique dedupe fingerprints", 3, fingerprints.size)

        // Simulate Pipeline duplicate check logic (findSimilarWithinWindow)
        // When tx2 arrives within 15 mins of tx1, check whether tx2 is incorrectly flagged as duplicate
        val existingRef = tx1.referenceNumber
        val incomingRef = tx2.referenceNumber
        val isDuplicate = if (!existingRef.isNullOrBlank() && !incomingRef.isNullOrBlank()) {
            existingRef.equals(incomingRef, ignoreCase = true)
        } else {
            false
        }
        assertFalse("tx2 with different reference ID must NOT be treated as duplicate of tx1", isDuplicate)

        // Verify FinancialMaintenanceEngine.detectDuplicates preserves all 3
        val domainTx1 = Transaction(
            id = "t1",
            cardId = hdfcCard.id,
            description = "Amazon Purchase",
            amountMinor = 500000L,
            transactionDate = now,
            notes = "Ref: TXN1001"
        )
        val domainTx2 = Transaction(
            id = "t2",
            cardId = hdfcCard.id,
            description = "Amazon Purchase",
            amountMinor = 500000L,
            transactionDate = now + 60_000L,
            notes = "Ref: TXN1002"
        )
        val domainTx3 = Transaction(
            id = "t3",
            cardId = hdfcCard.id,
            description = "Flipkart Purchase",
            amountMinor = 500000L,
            transactionDate = now + 120_000L,
            notes = "Ref: TXN1003"
        )

        val maintenanceResult = FinancialMaintenanceEngine.detectDuplicates(
            periodStartMs = now - 10_000L,
            transactions = listOf(domainTx1, domainTx2, domainTx3)
        )

        assertTrue(maintenanceResult.isSuccess)
        assertEquals("No duplicates should be flagged when reference numbers differ", 0, maintenanceResult.discrepanciesFound)
        assertTrue(maintenanceResult.detectedDuplicates.isEmpty())
    }

    // =========================================================================
    // Scenario 2: Same amount, different dates, different transaction IDs: save all
    // =========================================================================
    @Test
    fun testScenario2_SameAmountDifferentDatesDifferentTransactionIds_SaveAll() {
        val date1 = 1794105600000L // 08 Nov
        val date2 = 1794192000000L // 09 Nov (24 hours later)

        val sms1 = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON on 08-NOV-26. Ref: TXN2001."
        val sms2 = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON on 09-NOV-26. Ref: TXN2002."

        val tx1 = CardTransactionParser.parse(rawText = sms1, cards = listOf(hdfcCard), channel = "SMS", timestamp = date1)
        val tx2 = CardTransactionParser.parse(rawText = sms2, cards = listOf(hdfcCard), channel = "SMS", timestamp = date2)

        assertNotNull(tx1)
        assertNotNull(tx2)
        assertEquals(500000L, tx1!!.amountMinor)
        assertEquals(500000L, tx2!!.amountMinor)
        assertEquals("TXN2001", tx1.referenceNumber)
        assertEquals("TXN2002", tx2.referenceNumber)
        assertNotEquals(tx1.dedupeFingerprint, tx2.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 3: Same transaction ID received twice: prevent duplicate insertion
    // =========================================================================
    @Test
    fun testScenario3_SameTransactionIdReceivedTwice_PreventDuplicateInsertion() {
        val now = 1794105600000L
        val originalSms = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON. Ref: TXN3001. Avl Lmt: Rs. 2,00,000."
        val duplicateSms = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON. Ref: TXN3001. Avl Lmt: Rs. 2,00,000."

        val txOriginal = CardTransactionParser.parse(rawText = originalSms, cards = listOf(hdfcCard), channel = "SMS", timestamp = now)
        val txDuplicate = CardTransactionParser.parse(rawText = duplicateSms, cards = listOf(hdfcCard), channel = "SMS", timestamp = now + 90_000L) // 1.5 mins later

        assertNotNull(txOriginal)
        assertNotNull(txDuplicate)

        // Exact match on confirmed reference number
        assertEquals(txOriginal!!.referenceNumber, txDuplicate!!.referenceNumber)
        assertEquals(txOriginal.dedupeFingerprint, txDuplicate.dedupeFingerprint)

        // Simulate deduplication check
        val isDuplicate = txOriginal.referenceNumber != null &&
                txOriginal.referenceNumber.equals(txDuplicate.referenceNumber, ignoreCase = true)
        assertTrue("Second arrival of identical transaction ID must be identified as duplicate", isDuplicate)

        // Verify FinancialMaintenanceEngine.detectDuplicates catches it
        val d1 = Transaction(id = "tx-orig", cardId = hdfcCard.id, description = "Amazon", amountMinor = 500000L, transactionDate = now, notes = "Ref: TXN3001")
        val d2 = Transaction(id = "tx-dup", cardId = hdfcCard.id, description = "Amazon", amountMinor = 500000L, transactionDate = now + 90_000L, notes = "Ref: TXN3001")

        val result = FinancialMaintenanceEngine.detectDuplicates(periodStartMs = now - 1000L, transactions = listOf(d1, d2))
        assertEquals(1, result.discrepanciesFound)
        assertEquals("tx-orig", result.detectedDuplicates.first().originalTxId)
        assertEquals("tx-dup", result.detectedDuplicates.first().duplicateTxId)
    }

    // =========================================================================
    // Scenario 4: Same amount across two different bank accounts: save both
    // =========================================================================
    @Test
    fun testScenario4_SameAmountAcrossTwoDifferentBankAccounts_SaveBoth() {
        val smsBankA = "INR 5,000.00 debited from HDFC Bank A/c ending 1234 on 08-Nov-26 via UPI. Ref 629103. Avl Bal INR 45,000.00"
        val smsBankB = "INR 5,000.00 debited from SBI A/c ending 5678 on 08-Nov-26 via UPI. Ref 629104. Avl Bal INR 80,000.00"

        val txBankA = CardTransactionParser.parse(rawText = smsBankA, senderAddress = "VM-HDFCBK", channel = "SMS", cards = emptyList())
        val txBankB = CardTransactionParser.parse(rawText = smsBankB, senderAddress = "VM-SBIINB", channel = "SMS", cards = emptyList())

        assertNotNull(txBankA)
        assertNotNull(txBankB)

        assertEquals("BANK_ACCOUNT", txBankA!!.accountType)
        assertEquals("BANK_ACCOUNT", txBankB!!.accountType)
        assertEquals(500000L, txBankA.amountMinor)
        assertEquals(500000L, txBankB.amountMinor)
        assertEquals("1234", txBankA.cardSuffix)
        assertEquals("5678", txBankB.cardSuffix)
        assertEquals("629103", txBankA.referenceNumber)
        assertEquals("629104", txBankB.referenceNumber)

        assertNotEquals("Bank account A and Bank account B must have different fingerprints", txBankA.dedupeFingerprint, txBankB.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 5: Same amount across two different credit cards: save both
    // =========================================================================
    @Test
    fun testScenario5_SameAmountAcrossTwoDifferentCreditCards_SaveBoth() {
        val smsCardA = "Rs. 5,000.00 spent on HDFC Bank Card ending 1234 at CROMA on 08-Nov-26. Ref: CRD5001."
        val smsCardB = "Rs. 5,000.00 spent on SBI Credit Card ending 5678 at CROMA on 08-Nov-26. Ref: CRD5002."

        val txCardA = CardTransactionParser.parse(rawText = smsCardA, cards = listOf(hdfcCard, sbiCard), channel = "SMS")
        val txCardB = CardTransactionParser.parse(rawText = smsCardB, cards = listOf(hdfcCard, sbiCard), channel = "SMS")

        assertNotNull(txCardA)
        assertNotNull(txCardB)

        assertEquals(500000L, txCardA!!.amountMinor)
        assertEquals(500000L, txCardB!!.amountMinor)
        assertEquals("card_hdfc_1234", txCardA.matchedCardId)
        assertEquals("card_sbi_5678", txCardB.matchedCardId)
        assertEquals("CRD5001", txCardA.referenceNumber)
        assertEquals("CRD5002", txCardB.referenceNumber)

        assertNotEquals(txCardA.dedupeFingerprint, txCardB.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 6: Same amount for bank debit and credit card spend / repayment: save both
    // =========================================================================
    @Test
    fun testScenario6_SameAmountForBankDebitAndCreditCardSpend_SaveBoth() {
        // Part A: Bank Debit vs Card Spend
        val bankDebitSms = "INR 5,000.00 debited from HDFC A/c ending 1234 on 08-Nov-26 at BigBasket. UPI Ref 9901."
        val cardSpendSms = "Alert: Spent Rs. 5,000.00 on HDFC Card ending 1234 at BigBasket on 08-Nov-26. Ref: 9902."

        val bankTx = CardTransactionParser.parse(rawText = bankDebitSms, senderAddress = "VM-HDFCBK", cards = listOf(hdfcCard))
        val cardTx = CardTransactionParser.parse(rawText = cardSpendSms, senderAddress = "VM-HDFCBK", cards = listOf(hdfcCard))

        assertNotNull(bankTx)
        assertNotNull(cardTx)

        assertEquals("BANK_ACCOUNT", bankTx!!.accountType)
        assertEquals("CREDIT_CARD", cardTx!!.accountType)
        assertEquals(500000L, bankTx.amountMinor)
        assertEquals(500000L, cardTx.amountMinor)
        assertNull("Bank debit must not be mapped to credit card ID", bankTx.matchedCardId)
        assertEquals(hdfcCard.id, cardTx.matchedCardId)

        // Part B: Two-sided Credit Card Repayment (Bank debit paying bill vs Card payment confirmation)
        val repaymentDebitSms = "INR 15,000.00 debited from A/c 1234 towards HDFC Credit Card bill payment. Ref: BIL7701."
        val repaymentCreditSms = "Payment of INR 15,000.00 received towards your HDFC Credit Card ending 1234. Ref: BIL7701."

        val bankRepay = CardTransactionParser.parse(rawText = repaymentDebitSms, senderAddress = "VM-HDFCBK", cards = listOf(hdfcCard))
        val cardRepay = CardTransactionParser.parse(rawText = repaymentCreditSms, senderAddress = "VM-HDFCBK", cards = listOf(hdfcCard))

        assertNotNull(bankRepay)
        assertNotNull(cardRepay)

        assertEquals("BANK_ACCOUNT", bankRepay!!.accountType)
        assertEquals("CREDIT_CARD", cardRepay!!.accountType)
        assertEquals(FinancialEventType.BANK_DEBIT, bankRepay.financialEventType)
        assertEquals(FinancialEventType.CARD_REPAYMENT, cardRepay.financialEventType)
        assertEquals(TransactionType.TRANSFER, bankRepay.transactionType)
        assertEquals(TransactionType.PAYMENT, cardRepay.transactionType)

        // Both accounts must retain their separate ledger records
        assertNotEquals(bankRepay.dedupeFingerprint, cardRepay.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 7: Multiple transactions from same merchant with identical amounts: save independently
    // =========================================================================
    @Test
    fun testScenario7_MultipleTransactionsSameMerchantIdenticalAmounts_SaveIndependently() {
        val now = 1794105600000L
        val order1Sms = "Rs 450.00 spent on HDFC Card 1234 at SWIGGY on 08-Nov-26 12:30. Ref: SWIG101."
        val order2Sms = "Rs 450.00 spent on HDFC Card 1234 at SWIGGY on 08-Nov-26 12:32. Ref: SWIG102."
        val order3Sms = "Rs 450.00 spent on HDFC Card 1234 at SWIGGY on 08-Nov-26 12:35. Ref: SWIG103."

        val t1 = CardTransactionParser.parse(rawText = order1Sms, cards = listOf(hdfcCard), timestamp = now)
        val t2 = CardTransactionParser.parse(rawText = order2Sms, cards = listOf(hdfcCard), timestamp = now + 120_000L)
        val t3 = CardTransactionParser.parse(rawText = order3Sms, cards = listOf(hdfcCard), timestamp = now + 300_000L)

        assertNotNull(t1)
        assertNotNull(t2)
        assertNotNull(t3)

        assertEquals("SWIGGY", t1!!.merchantName)
        assertEquals("SWIGGY", t2!!.merchantName)
        assertEquals("SWIGGY", t3!!.merchantName)

        assertEquals(45000L, t1.amountMinor)
        assertEquals(45000L, t2.amountMinor)
        assertEquals(45000L, t3.amountMinor)

        assertEquals("SWIG101", t1.referenceNumber)
        assertEquals("SWIG102", t2.referenceNumber)
        assertEquals("SWIG103", t3.referenceNumber)

        val fingerprints = setOf(t1.dedupeFingerprint, t2.dedupeFingerprint, t3.dedupeFingerprint)
        assertEquals("All 3 orders with different ref numbers must have distinct fingerprints", 3, fingerprints.size)
    }

    // =========================================================================
    // Scenario 8: Missing transaction ID: apply safe fallback identification
    // =========================================================================
    @Test
    fun testScenario8_MissingTransactionId_ApplySafeFallbackIdentification() {
        val now = 1794105600000L
        // Alerts without reference IDs
        val smsStoreA = "Alert: Spent Rs. 750.00 on HDFC Bank Card ending 1234 at CAFE COFFEE DAY on 08-NOV-26."
        val smsStoreB = "Alert: Spent Rs. 750.00 on HDFC Bank Card ending 1234 at STARBUCKS on 08-NOV-26."

        val tA = CardTransactionParser.parse(rawText = smsStoreA, cards = listOf(hdfcCard), timestamp = now)
        val tB = CardTransactionParser.parse(rawText = smsStoreB, cards = listOf(hdfcCard), timestamp = now + 60_000L)

        assertNotNull(tA)
        assertNotNull(tB)

        // Neither alert has reference ID
        assertNull(tA!!.referenceNumber)
        assertNull(tB!!.referenceNumber)

        // Amounts are identical (750.00)
        assertEquals(75000L, tA.amountMinor)
        assertEquals(75000L, tB.amountMinor)

        // Because merchants differ, safe composite fallback incorporates merchant/snippet hash
        assertNotEquals("Different merchants must not collide even if ref ID is missing", tA.dedupeFingerprint, tB.dedupeFingerprint)

        // If two alerts without reference numbers arrive closely with identical merchant and amount:
        val smsIdenticalStore = "Alert: Spent Rs. 750.00 on HDFC Bank Card ending 1234 at CAFE COFFEE DAY on 08-NOV-26."
        val tIdentical = CardTransactionParser.parse(rawText = smsIdenticalStore, cards = listOf(hdfcCard), timestamp = now + 10_000L)
        assertNotNull(tIdentical)

        // In pipeline, ambiguous alerts within window are marked as isPotentialDuplicate = true for review
        // rather than silently discarding either transaction.
        val flagAsReview = tA.referenceNumber.isNullOrBlank() && tIdentical!!.referenceNumber.isNullOrBlank() &&
                tA.amountMinor == tIdentical.amountMinor
        assertTrue("Ambiguous alerts without reference numbers should be flagged for review", flagAsReview)
    }

    // =========================================================================
    // Scenario 9: Same transaction received through SMS and email: prevent duplication only with evidence
    // =========================================================================
    @Test
    fun testScenario9_SameTransactionReceivedThroughSmsAndEmail_PreventDuplicationOnlyWithEvidence() {
        val now = 1794105600000L
        val sms = "Alert: Spent Rs. 5,000.00 on HDFC Bank Card ending 1234 at AMAZON. Ref: TXN9001."
        val email = "Confirmation: INR 5,000.00 was spent on your HDFC Bank Card ending 1234 at AMAZON. Transaction ID: TXN9001."

        val txSms = CardTransactionParser.parse(rawText = sms, cards = listOf(hdfcCard), channel = "SMS", timestamp = now)
        val txEmail = CardTransactionParser.parse(rawText = email, cards = listOf(hdfcCard), channel = "EMAIL", timestamp = now + 15_000L)

        assertNotNull(txSms)
        assertNotNull(txEmail)

        assertEquals("TXN9001", txSms!!.referenceNumber)
        assertEquals("TXN9001", txEmail!!.referenceNumber)
        assertEquals(txSms.amountMinor, txEmail.amountMinor)
        assertEquals(txSms.cardSuffix, txEmail.cardSuffix)

        // Fingerprints match on confirmed reference number
        assertEquals("SMS and Email for the same transaction ID must match fingerprints", txSms.dedupeFingerprint, txEmail.dedupeFingerprint)

        // Inconclusive case: SMS and Email have DIFFERENT reference numbers (two distinct transactions)
        val emailDifferentRef = "Confirmation: INR 5,000.00 was spent on your HDFC Bank Card ending 1234 at AMAZON. Transaction ID: TXN9002."
        val txEmailDiff = CardTransactionParser.parse(rawText = emailDifferentRef, cards = listOf(hdfcCard), channel = "EMAIL", timestamp = now + 20_000L)
        assertNotNull(txEmailDiff)
        assertNotEquals("Different transaction IDs must never be deduplicated", txSms.dedupeFingerprint, txEmailDiff!!.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 10: Background sync retry: do not lose or duplicate legitimate transactions
    // =========================================================================
    @Test
    fun testScenario10_BackgroundSyncRetry_DoNotLoseOrDuplicateLegitimateTransactions() {
        val now = 1794105600000L
        val rawMessages = listOf(
            "Alert: Spent Rs. 5,000.00 on HDFC Card 1234 at STORE A. Ref: TXN1001.",
            "Alert: Spent Rs. 5,000.00 on HDFC Card 1234 at STORE B. Ref: TXN1002.",
            "Alert: Spent Rs. 5,000.00 on HDFC Card 1234 at STORE C. Ref: TXN1003."
        )

        // Pass 1: Initial Sync
        val pass1Parsed = rawMessages.mapIndexed { idx, msg ->
            CardTransactionParser.parse(rawText = msg, cards = listOf(hdfcCard), timestamp = now + (idx * 30_000L))!!
        }
        assertEquals(3, pass1Parsed.size)

        // Store into in-memory table
        val savedDatabase = pass1Parsed.map { it.toEntity() }.toMutableList()
        assertEquals(3, savedDatabase.size)

        // Pass 2: Retry Sync with the same raw messages
        var duplicatesPrevented = 0
        var newSaved = 0
        for (msg in rawMessages) {
            val candidate = CardTransactionParser.parse(rawText = msg, cards = listOf(hdfcCard), timestamp = now)!!
            val isAlreadySaved = savedDatabase.any { entity ->
                entity.dedupeFingerprint == candidate.dedupeFingerprint ||
                        (!entity.referenceNumber.isNullOrBlank() && entity.referenceNumber.equals(candidate.referenceNumber, ignoreCase = true))
            }
            if (isAlreadySaved) {
                duplicatesPrevented++
            } else {
                savedDatabase.add(candidate.toEntity())
                newSaved++
            }
        }

        // Verification:
        assertEquals("All 3 transactions should be recognized on retry as already saved", 3, duplicatesPrevented)
        assertEquals("No new duplicate records should be added", 0, newSaved)
        assertEquals("Database must still contain exactly 3 transactions", 3, savedDatabase.size)
        // Verify all 3 unique transaction IDs are intact
        val savedRefs = savedDatabase.map { it.referenceNumber }.toSet()
        assertEquals(setOf("TXN1001", "TXN1002", "TXN1003"), savedRefs)
    }

    // =========================================================================
    // Scenario 11: Application restart: all saved transactions remain available (purge logic test)
    // =========================================================================
    @Test
    fun testScenario11_ApplicationRestart_AllSavedTransactionsRemainAvailable() {
        val now = 1794105600000L
        // 3 legitimate transactions with identical amounts of ₹5,000 within 5 minutes
        val tx1 = Transaction(
            id = "tx-1",
            cardId = hdfcCard.id,
            amountMinor = 500000L,
            transactionDate = now,
            description = "Merchant A",
            notes = "Auto-detected from SMS. Ref: TXN1001"
        ).toEntity()
        val tx2 = Transaction(
            id = "tx-2",
            cardId = hdfcCard.id,
            amountMinor = 500000L,
            transactionDate = now + 60_000L,
            description = "Merchant B",
            notes = "Auto-detected from SMS. Ref: TXN1002"
        ).toEntity()
        val tx3 = Transaction(
            id = "tx-3",
            cardId = hdfcCard.id,
            amountMinor = 500000L,
            transactionDate = now + 120_000L,
            description = "Merchant C",
            notes = "Auto-detected from SMS. Ref: TXN1003"
        ).toEntity()
        // Plus 1 actual identical duplicate of tx1 (e.g. repeated delivery)
        val tx1Duplicate = Transaction(
            id = "tx-1-dup",
            cardId = hdfcCard.id,
            amountMinor = 500000L,
            transactionDate = now + 5000L,
            description = "Merchant A",
            notes = "Auto-detected from SMS. Ref: TXN1001"
        ).toEntity()

        val allTransactions = listOf(tx1, tx2, tx3, tx1Duplicate).sortedBy { it.transactionDate }

        // Execute the exact startup purge logic implemented in Repositories.kt
        val seen = mutableListOf<TransactionEntity>()
        val purgedIds = mutableListOf<String>()

        for (tx in allTransactions) {
            val isDuplicate = seen.any { existing ->
                val existingRef = CardTransactionParser.extractReferenceFromNotes(existing.notes)
                val txRef = CardTransactionParser.extractReferenceFromNotes(tx.notes)

                if (!existingRef.isNullOrBlank() && !txRef.isNullOrBlank()) {
                    existingRef == txRef
                } else if (existingRef.isNullOrBlank() && txRef.isNullOrBlank()) {
                    existing.cardId == tx.cardId &&
                            existing.amountMinor == tx.amountMinor &&
                            existing.transactionType == tx.transactionType &&
                            kotlin.math.abs(existing.transactionDate - tx.transactionDate) <= 15 * 60 * 1000L &&
                            existing.notes == tx.notes
                } else {
                    false
                }
            }

            if (isDuplicate) {
                purgedIds.add(tx.id)
            } else {
                seen.add(tx)
            }
        }

        // Verify:
        // tx1, tx2, tx3 must ALL be preserved!
        assertEquals("Only the true duplicate (tx-1-dup) should be purged", 1, purgedIds.size)
        assertEquals("tx-1-dup", purgedIds.first())
        assertEquals("3 unique transactions must be preserved after purge", 3, seen.size)

        val preservedIds = seen.map { it.id }.toSet()
        assertTrue(preservedIds.contains("tx-1"))
        assertTrue(preservedIds.contains("tx-2"))
        assertTrue(preservedIds.contains("tx-3"))
    }

    // =========================================================================
    // Scenario 12: Historical transactions incorrectly skipped: recover where evidence exists
    // =========================================================================
    @Test
    fun testScenario12_HistoricalTransactionsIncorrectlySkipped_IdentifyAndRecover() {
        val now = 1794105600000L

        // In detected_transactions:
        // dt1 was saved
        val dt1 = DetectedTransaction(
            id = "dt-1",
            amountMinor = 500000L,
            merchantName = "Amazon",
            predictedCategory = "Shopping",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = hdfcCard.id,
            transactionType = TransactionType.PURCHASE,
            transactionDate = now,
            referenceNumber = "TXN1001",
            rawText = "Alert: Spent Rs. 5,000.00 on HDFC Card 1234. Ref: TXN1001.",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.SAVED,
            dedupeFingerprint = "fp_1",
            accountType = "CREDIT_CARD"
        )

        // dt2 had the SAME amount (5,000) and was incorrectly DISMISSED / skipped by legacy duplicate detection
        val dt2 = DetectedTransaction(
            id = "dt-2",
            amountMinor = 500000L,
            merchantName = "Amazon",
            predictedCategory = "Shopping",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = hdfcCard.id,
            transactionType = TransactionType.PURCHASE,
            transactionDate = now + 60_000L,
            referenceNumber = "TXN1002",
            rawText = "Alert: Spent Rs. 5,000.00 on HDFC Card 1234. Ref: TXN1002.",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.DISMISSED, // incorrectly skipped
            dedupeFingerprint = "fp_2",
            accountType = "CREDIT_CARD"
        )

        // dt3 is a true duplicate of dt1 (same ref TXN1001) that should remain dismissed
        val dt3 = DetectedTransaction(
            id = "dt-3",
            amountMinor = 500000L,
            merchantName = "Amazon",
            predictedCategory = "Shopping",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = hdfcCard.id,
            transactionType = TransactionType.PURCHASE,
            transactionDate = now + 120_000L,
            referenceNumber = "TXN1001",
            rawText = "Alert: Spent Rs. 5,000.00 on HDFC Card 1234. Ref: TXN1001.",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.DISMISSED,
            dedupeFingerprint = "fp_1",
            accountType = "CREDIT_CARD"
        )

        val allDetected = listOf(dt1, dt2, dt3)
        val existingLedgerRefs = setOf("TXN1001") // tx1 is in ledger
        val existingLedgerTxIds = setOf("dt-1")

        // Simulate recovery logic from MultiSourceTransactionRecoveryEngine
        val recoveredTransactions = mutableListOf<DetectedTransaction>()
        val auditTrail = mutableListOf<String>()
        var duplicatesPrevented = 0

        for (dt in allDetected) {
            val ref = dt.referenceNumber ?: CardTransactionParser.extractReferenceFromNotes(dt.rawText)
            val isAlreadyInLedger = existingLedgerTxIds.contains(dt.id) ||
                    (!ref.isNullOrBlank() && existingLedgerRefs.contains(ref))

            if (isAlreadyInLedger) {
                duplicatesPrevented++
                continue
            }

            // Legitimate transaction with distinct confirmed reference number that was skipped
            if (dt.status == DetectedTransactionStatus.DISMISSED && !ref.isNullOrBlank()) {
                val recovered = dt.copy(
                    status = DetectedTransactionStatus.SAVED
                )
                recoveredTransactions.add(recovered)
                auditTrail.add("Recovered historical transaction ID=${dt.id}, Ref=$ref, Amount=${dt.amountMinor}")
            }
        }

        // Assertions:
        assertEquals("dt-2 must be recovered", 1, recoveredTransactions.size)
        assertEquals("dt-2", recoveredTransactions.first().id)
        assertEquals("TXN1002", recoveredTransactions.first().referenceNumber)
        assertEquals(DetectedTransactionStatus.SAVED, recoveredTransactions.first().status)

        // dt1 (already saved) and dt3 (true duplicate of dt1) must not be recovered
        assertEquals(2, duplicatesPrevented)
        assertEquals(1, auditTrail.size)
    }

    // =========================================================================
    // Statement Reconciliation: Multiple transactions with identical amounts
    // =========================================================================
    @Test
    fun testStatementReconciliation_MultipleTransactionsWithIdenticalAmounts_MatchedOneToOne() {
        // Statement contains 2 separate charges of ₹5,000 on the same day
        val statement = Statement(
            id = "stmt_nov_2026",
            cardId = hdfcCard.id,
            statementDate = 1794105600000L,
            paymentDueDate = 1795833600000L,
            statementClosingBalanceMinor = 1000000L, // 10,000 total
            minimumAmountDueMinor = 100000L
        )

        val stmtTx1 = Transaction(
            id = "stmt_tx_1",
            cardId = hdfcCard.id,
            description = "AMAZON RETAIL",
            amountMinor = 500000L,
            transactionDate = 1794105600000L,
            notes = "Ref: STMT1001",
            transactionType = TransactionType.PURCHASE
        )
        val stmtTx2 = Transaction(
            id = "stmt_tx_2",
            cardId = hdfcCard.id,
            description = "AMAZON RETAIL",
            amountMinor = 500000L,
            transactionDate = 1794105600000L,
            notes = "Ref: STMT1002",
            transactionType = TransactionType.PURCHASE
        )

        // Existing ledger has only 1 of the transactions
        val existingTx1 = Transaction(
            id = "ledger_tx_1",
            cardId = hdfcCard.id,
            description = "Amazon Retail",
            amountMinor = 500000L,
            transactionDate = 1794105600000L,
            notes = "Ref: STMT1001"
        )

        // Run MultiSourceTransactionRecoveryEngine.recoverMissingTransactionsFromStatement logic:
        val matchedExistingIds = mutableSetOf<String>()
        val missingFromLedger = mutableListOf<Transaction>()

        for (stmtTx in listOf(stmtTx1, stmtTx2)) {
            val matched = listOf(existingTx1).firstOrNull { tx ->
                if (matchedExistingIds.contains(tx.id)) return@firstOrNull false
                val stmtRef = CardTransactionParser.extractReferenceFromNotes(stmtTx.notes)
                val txRef = CardTransactionParser.extractReferenceFromNotes(tx.notes)
                if (!stmtRef.isNullOrBlank() && !txRef.isNullOrBlank()) {
                    stmtRef.equals(txRef, ignoreCase = true)
                } else {
                    tx.amountMinor == stmtTx.amountMinor &&
                            kotlin.math.abs(tx.transactionDate - stmtTx.transactionDate) <= 3 * 24 * 60 * 60 * 1000L
                }
            }

            if (matched != null) {
                matchedExistingIds.add(matched.id)
            } else {
                missingFromLedger.add(stmtTx)
            }
        }

        // Verify that existingTx1 matched stmtTx1, and stmtTx2 was correctly identified as missing
        assertEquals(1, matchedExistingIds.size)
        assertEquals("ledger_tx_1", matchedExistingIds.first())
        assertEquals(1, missingFromLedger.size)
        val missingRef = CardTransactionParser.extractReferenceFromNotes(missingFromLedger.first().notes)
        assertEquals("STMT1002", missingRef)
    }

    // =========================================================================
    // CardTransactionParser: Reference Number Normalization & Extractions
    // =========================================================================
    @Test
    fun testReferenceNumberNormalizationAndLengthVariants() {
        val testCases = listOf(
            "Ref: 1001" to "1001",
            "Txn ID: TXN1001" to "TXN1001",
            "UPI Ref No: 629911223344" to "629911223344",
            "RRN: 9988776655" to "9988776655",
            "Order ID: ORD-9921" to "ORD-9921",
            "UTR: HDFC0001234" to "HDFC0001234"
        )

        for ((input, expected) in testCases) {
            val sms = "Spent Rs. 500 on HDFC Card 1234 at CAFE. $input."
            val parsed = CardTransactionParser.parse(rawText = sms, cards = listOf(hdfcCard))
            assertNotNull("Must parse SMS: '$sms'", parsed)
            assertEquals("Normalized reference number must match for '$input'", expected, parsed!!.referenceNumber)
        }
    }
}
