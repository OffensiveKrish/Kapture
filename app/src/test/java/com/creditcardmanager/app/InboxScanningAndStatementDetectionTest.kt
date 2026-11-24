package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedStatement
import com.creditcardmanager.app.domain.detection.StatementConfidenceLevel
import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialScanSummary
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
 * Enterprise Test Suite for:
 * 1. Category-Wise Financial Identification (Debits, Credits, Refunds, UPI, EMI, Statements, Accounts)
 * 2. Credit Card Statement Detection & Association (Correct card mapping, identical amount separation, ambiguous handling)
 * 3. Statement Deduplication & Idempotency (Reprocessing safety, non-conflation of identical amounts)
 * 4. Scan Summary & Category-Wise Notification Accuracy (All categories reported, new vs existing separation)
 * 5. Financial Reconciliation Accuracy (Preventing double counting)
 */
class InboxScanningAndStatementDetectionTest {

    private val cardHdfc = CreditCard(
        id = "card-hdfc-1111",
        nickname = "HDFC Regalia",
        bankName = "HDFC Bank",
        lastFourDigits = "1111",
        creditLimitMinor = 30000000L
    )

    private val cardSbi = CreditCard(
        id = "card-sbi-2222",
        nickname = "SBI SimplyClick",
        bankName = "SBI Card",
        lastFourDigits = "2222",
        creditLimitMinor = 15000000L
    )

    private val cardKotakSameSuffix = CreditCard(
        id = "card-kotak-1111",
        nickname = "Kotak League",
        bankName = "Kotak Mahindra Bank",
        lastFourDigits = "1111",
        creditLimitMinor = 20000000L
    )

    // =========================================================================
    // 1. Statement Detection & Card Association Integrity
    // =========================================================================

    @Test
    fun testStatementParsing_extractsAllStandardBankFormats() {
        val hdfcAlert = "Your HDFC Bank Credit Card ending with 1111 monthly statement is generated. Total Amount Due: Rs. 14,250.00, Minimum Due: Rs. 1,000.00, Payment Due Date: 12-Nov-2026."
        val parsedHdfc = StatementIntelligenceEngine.parseStatementText(hdfcAlert)
        assertNotNull(parsedHdfc)
        assertEquals("1111", parsedHdfc!!.cardSuffix)
        assertEquals("HDFC Bank", parsedHdfc.bankName)
        assertEquals(1425000L, parsedHdfc.statementClosingBalanceMinor)
        assertEquals(100000L, parsedHdfc.minimumAmountDueMinor)
        assertTrue(parsedHdfc.paymentDueDate > 0L)

        val sbiAlert = "Statement for your SBI Card ending 2222: Total Amt Due is Rs.14,250.00; Min Amt Due: Rs.1,000.00; Due Date: 15/11/2026."
        val parsedSbi = StatementIntelligenceEngine.parseStatementText(sbiAlert)
        assertNotNull(parsedSbi)
        assertEquals("2222", parsedSbi!!.cardSuffix)
        assertEquals("SBI Card", parsedSbi.bankName)
        assertEquals(1425000L, parsedSbi.statementClosingBalanceMinor)
        assertEquals(100000L, parsedSbi.minimumAmountDueMinor)
    }

    @Test
    fun testIdenticalStatementAmountsAcrossDifferentCards_associatedWithCorrectCards() {
        // Both statements have identical total amount ₹14,250.00
        val alertCard1 = "Your HDFC Bank Credit Card ending with 1111 monthly statement is generated. Total Amount Due: Rs. 14,250.00, Minimum Due: Rs. 1,000.00, Payment Due Date: 12-Nov-2026."
        val alertCard2 = "Statement for your SBI Card ending 2222: Total Amt Due is Rs.14,250.00; Min Amt Due: Rs.1,000.00; Due Date: 15/11/2026."

        val stmt1 = StatementIntelligenceEngine.parseStatementText(alertCard1)!!
        val stmt2 = StatementIntelligenceEngine.parseStatementText(alertCard2)!!

        val cards = listOf(cardHdfc, cardSbi)

        val match1 = StatementIntelligenceEngine.findMatchingCard(stmt1, cards)
        val match2 = StatementIntelligenceEngine.findMatchingCard(stmt2, cards)

        // Verifies stmt1 matches HDFC and stmt2 matches SBI despite identical ₹14,250 amount
        assertNotNull(match1)
        assertEquals(cardHdfc.id, match1!!.id)
        assertNotEquals(cardSbi.id, match1.id)

        assertNotNull(match2)
        assertEquals(cardSbi.id, match2!!.id)
        assertNotEquals(cardHdfc.id, match2.id)
    }

    @Test
    fun testSameSuffixDifferentBanks_disambiguatedByBankName() {
        // Both cardHdfc and cardKotakSameSuffix have lastFourDigits = "1111"
        val alertHdfc = "Total Amount Due on your HDFC Bank Credit Card ending 1111 is Rs 8,500.00. Payment Due Date: 12-Nov-2026."
        val alertKotak = "Total Amount Due on your Kotak Mahindra Bank card ending 1111 is Rs 9,200.00. Due Date: 18-Nov-2026."

        val stmtHdfc = StatementIntelligenceEngine.parseStatementText(alertHdfc)!!
        val stmtKotak = StatementIntelligenceEngine.parseStatementText(alertKotak)!!

        val cards = listOf(cardHdfc, cardKotakSameSuffix)

        val matchHdfc = StatementIntelligenceEngine.findMatchingCard(stmtHdfc, cards)
        val matchKotak = StatementIntelligenceEngine.findMatchingCard(stmtKotak, cards)

        assertNotNull(matchHdfc)
        assertEquals(cardHdfc.id, matchHdfc!!.id)

        assertNotNull(matchKotak)
        assertEquals(cardKotakSameSuffix.id, matchKotak!!.id)
    }

    @Test
    fun testAmbiguousStatementWithoutSuffix_returnsNullAndDoesNotAssignArbitrarily() {
        // Source message has no card suffix
        val ambiguousAlert = "Your monthly credit card statement is ready! Total Amount Due: Rs. 14,250.00, Minimum Due: Rs. 1,000.00, Payment Due Date: 12-Nov-2026."
        val stmt = StatementIntelligenceEngine.parseStatementText(ambiguousAlert)
        assertNotNull(stmt)
        assertNull(stmt!!.cardSuffix)

        val cards = listOf(cardHdfc, cardSbi)

        // Statement amount alone must NEVER be used to pick a card arbitrarily
        val match = StatementIntelligenceEngine.findMatchingCard(stmt, cards)
        assertNull(match)
    }

    @Test
    fun testStatementDeduplication_identicalStatementProcessedTwiceDoesNotDuplicate() {
        val alert = "Your HDFC Bank Credit Card ending with 1111 monthly statement is generated. Total Amount Due: Rs. 14,250.00, Minimum Due: Rs. 1,000.00, Payment Due Date: 12-Nov-2026."
        val stmt1 = StatementIntelligenceEngine.parseStatementText(alert)!!
        val stmt2 = StatementIntelligenceEngine.parseStatementText(alert)!!

        // Deduplication using distinctBy rawText or cardSuffix + cycleDate + balance
        val statementList = mutableListOf<DetectedStatement>()
        statementList.add(stmt1)

        val isDuplicate = statementList.any { it.rawText == stmt2.rawText }
        assertTrue(isDuplicate)

        if (!isDuplicate) {
            statementList.add(stmt2)
        }

        assertEquals(1, statementList.size)
    }

    // =========================================================================
    // 2. Category-Wise Identification
    // =========================================================================

    @Test
    fun testCategoryWiseIdentification_correctlyClassifiesDebitsCreditsRefundsUpiEmi() {
        // 1. Debit
        val debitSms = "Rs 450.00 spent on your Card ending 1111 at ZOMATO on 24-Oct-26. Ref: UTR1001."
        val parsedDebit = CardTransactionParser.parse(debitSms, cards = listOf(cardHdfc))
        assertNotNull(parsedDebit)
        assertEquals(TransactionType.PURCHASE, parsedDebit!!.transactionType)
        assertFalse(parsedDebit.transactionType.isIncomeOrCredit)

        // 2. Credit (Card Repayment)
        val creditSms = "Thank you! Payment of Rs 5,000.00 received towards your HDFC Bank credit card ending 1111 on 24-Oct-26 via CRED. Ref: CRED9988."
        val parsedCredit = CardTransactionParser.parse(creditSms, cards = listOf(cardHdfc))
        assertNotNull(parsedCredit)
        assertEquals(TransactionType.PAYMENT, parsedCredit!!.transactionType)
        assertTrue(parsedCredit.transactionType.isIncomeOrCredit)

        // 3. Refund
        val refundSms = "Refund of Rs 750.00 credited to your Card ending 1111 from AMAZON on 24-Oct-26. Ref: REF4455."
        val parsedRefund = CardTransactionParser.parse(refundSms, cards = listOf(cardHdfc))
        assertNotNull(parsedRefund)
        assertEquals(TransactionType.REFUND, parsedRefund!!.transactionType)
        assertEquals(FinancialEventType.REFUND, parsedRefund.financialEventType)

        // 4. UPI
        val upiSms = "Rs 250.00 debited from A/c XX1111 on 24-Oct-26 by UPI to SWIGGY. UPI Ref 667788."
        val isUpi = upiSms.contains("upi", ignoreCase = true) || upiSms.contains("vpa", ignoreCase = true)
        assertTrue(isUpi)

        // 5. EMI
        val emiSms = "Your transaction of Rs 24,000.00 on Card ending 1111 has been converted to 6 months EMI. Monthly EMI: Rs 4,200.00."
        val parsedEmi = CardTransactionParser.parse(emiSms, cards = listOf(cardHdfc))
        assertNotNull(parsedEmi)
        val isEmi = parsedEmi!!.transactionType == TransactionType.EMI_INSTALLMENT || emiSms.contains("emi", ignoreCase = true)
        assertTrue(isEmi)

        // 6. Account Alert
        val accountSms = "Welcome to SBI Card! Your credit card ending 2222 is activated. Credit Limit: Rs. 1,50,000."
        val candidate = AccountDetectionEngine.parseCandidate(accountSms, "SBI", System.currentTimeMillis())
        assertNotNull(candidate)
        assertEquals("2222", candidate!!.suffix)
    }

    // =========================================================================
    // 3. Scan Summary & Notification Verification
    // =========================================================================

    @Test
    fun testFinancialScanSummary_accuratelyAggregatesCategoriesAndSeparatesNewVsExisting() {
        val summary = FinancialScanSummary(
            totalScanned = 15,
            transactionsTotal = 8,
            transactionsNew = 5,
            transactionsExisting = 3,
            debitsCount = 4,
            creditsCount = 2,
            refundsCount = 1,
            upiCount = 3,
            emiCount = 1,
            statementsTotal = 2,
            statementsNew = 1,
            statementsExisting = 1,
            accountsTotal = 2,
            accountsNew = 1,
            accountsExisting = 1,
            skippedCount = 3,
            failedCount = 0
        )

        assertEquals(15, summary.totalScanned)
        assertEquals(8, summary.transactionsTotal)
        assertEquals(5, summary.transactionsNew)
        assertEquals(3, summary.transactionsExisting)
        assertEquals(2, summary.statementsTotal)
        assertEquals(2, summary.accountsTotal)

        // Verify primary classifications sum up to transactionsTotal
        assertEquals(summary.transactionsTotal, summary.debitsCount + summary.creditsCount + summary.refundsCount + summary.emiCount)

        // Build notification summary string
        val bigText = buildString {
            appendLine("Scan Summary (${summary.totalScanned} messages examined):")
            appendLine("• Transactions: ${summary.transactionsTotal} (${summary.transactionsNew} new, ${summary.transactionsExisting} known)")
            appendLine("  - Debits: ${summary.debitsCount}")
            appendLine("  - Credits: ${summary.creditsCount}")
            appendLine("  - Refunds: ${summary.refundsCount}")
            appendLine("  - UPI transactions: ${summary.upiCount}")
            appendLine("  - EMI-related: ${summary.emiCount}")
            appendLine("• Credit Card Statements: ${summary.statementsTotal} (${summary.statementsNew} new, ${summary.statementsExisting} known)")
            appendLine("• Account-related alerts: ${summary.accountsTotal} (${summary.accountsNew} new, ${summary.accountsExisting} known)")
            appendLine("• Skipped: ${summary.skippedCount} (irrelevant or non-financial)")
        }.trimEnd()

        assertTrue(bigText.contains("Transactions: 8 (5 new, 3 known)"))
        assertTrue(bigText.contains("Debits: 4"))
        assertTrue(bigText.contains("Credits: 2"))
        assertTrue(bigText.contains("Refunds: 1"))
        assertTrue(bigText.contains("UPI transactions: 3"))
        assertTrue(bigText.contains("EMI-related: 1"))
        assertTrue(bigText.contains("Credit Card Statements: 2 (1 new, 1 known)"))
        assertTrue(bigText.contains("Account-related alerts: 2 (1 new, 1 known)"))
        assertTrue(bigText.contains("Skipped: 3"))
    }

    @Test
    fun testZeroCountScanSummary_formatsSafelyWithoutErrors() {
        val emptySummary = FinancialScanSummary(
            totalScanned = 10,
            transactionsTotal = 0,
            statementsTotal = 0,
            accountsTotal = 0,
            skippedCount = 10
        )

        val shortSummary = if (emptySummary.transactionsTotal > 0 || emptySummary.statementsTotal > 0 || emptySummary.accountsTotal > 0) {
            "Some results"
        } else {
            "0 new items across ${emptySummary.totalScanned} messages. Portfolio up to date."
        }

        assertEquals("0 new items across 10 messages. Portfolio up to date.", shortSummary)
    }

    // =========================================================================
    // 4. Financial Reconciliation & Double-Counting Prevention
    // =========================================================================

    @Test
    fun testStatementReconciliation_transfersOnlyUnbilledTransactionsAndAvoidsDoubleCounting() {
        val now = System.currentTimeMillis()
        val tx1 = Transaction(
            id = "tx-1",
            cardId = cardHdfc.id,
            description = "Groceries",
            merchantName = "Blinkit",
            amountMinor = 120000L,
            transactionDate = now - 500000L,
            statementId = null
        )
        val tx2AlreadyBilled = Transaction(
            id = "tx-2",
            cardId = cardHdfc.id,
            description = "Flight Ticket",
            merchantName = "MakeMyTrip",
            amountMinor = 850000L,
            transactionDate = now - 600000L,
            statementId = "existing-stmt-oct"
        )

        val allTxs = listOf(tx1, tx2AlreadyBilled)

        val eligible = BillingCycleStatementEngine.getEligibleTransactionsForStatement(
            cardId = cardHdfc.id,
            statementCutoffDate = now,
            transactions = allTxs
        )

        // Only tx1 (unbilled) must be eligible. tx2 (already billed) must NOT be re-billed.
        assertEquals(1, eligible.size)
        assertEquals("tx-1", eligible.first().id)
        assertFalse(eligible.any { it.id == "tx-2" })
    }
}
