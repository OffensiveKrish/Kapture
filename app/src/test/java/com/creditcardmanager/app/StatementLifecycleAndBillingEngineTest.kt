package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.DiscrepancyType
import com.creditcardmanager.app.domain.calculation.ReconciliationEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.StatementLifecycleStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.TimeZone

/**
 * Authoritative financial test suite for Credit Card Billing Lifecycle:
 * - Statement Reopening & Finalization
 * - Historical Corrections After Payment (₹10,000 + ₹2,000 Acceptance Test)
 * - Automatic Cutoff & Timezone Midnight Boundary
 * - Authoritative Reconciliation & Discrepancy Detection
 * - Payment Allocation & Overpayment Handling
 * - Idempotency & Duplicate Prevention
 */
class StatementLifecycleAndBillingEngineTest {

    private val zoneId = ZoneId.of("Asia/Kolkata")
    private val timeZone = TimeZone.getTimeZone("Asia/Kolkata")

    private val testCard = CreditCard(
        id = "card_hdfc_regalia",
        nickname = "HDFC Regalia Gold",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 50000000L, // ₹500,000
        statementDayOfMonth = 21,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private fun createEpoch(year: Int, month: Int, day: Int, hour: Int = 12, min: Int = 0): Long {
        return Calendar.getInstance(timeZone).apply {
            set(year, month - 1, day, hour, min, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    // ─────────────────────────────────────────────────────────────────
    // 1. AUTOMATIC GENERATION & TIMEZONE MIDNIGHT BOUNDARY CUTOFF
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test1_AutomaticGenerationAfterConfiguredBillingCutoff() {
        val stmtDate21Oct = createEpoch(2026, 10, 21, 23, 59)
        val cutoffBoundary = BillingCycleStatementEngine.resolveBillingCutoffBoundary(stmtDate21Oct, zoneId)

        // Prior to cutoff boundary (e.g. 21st Oct 23:59:59), cutoff has NOT elapsed
        val beforeBoundary = createEpoch(2026, 10, 21, 23, 59)
        assertFalse(BillingCycleStatementEngine.isCutoffElapsed(stmtDate21Oct, beforeBoundary, zoneId))

        // Once the 21st ends, at the start of the 22nd (00:00:00.000), cutoff HAS elapsed
        val atBoundary = createEpoch(2026, 10, 22, 0, 0)
        assertTrue(BillingCycleStatementEngine.isCutoffElapsed(stmtDate21Oct, atBoundary, zoneId))
        assertTrue(BillingCycleStatementEngine.isCutoffElapsed(stmtDate21Oct, cutoffBoundary, zoneId))
    }

    @Test
    fun test2_CutoffAtCorrectTimezoneAwareMidnightBoundary() {
        // Oct 21 statement in Asia/Kolkata
        val stmtDate = createEpoch(2026, 10, 21, 12, 0)
        val boundaryMs = BillingCycleStatementEngine.resolveBillingCutoffBoundary(stmtDate, zoneId)
        val boundaryLocalDate = BillingCycleEngine.toLocalDate(boundaryMs, zoneId)

        // Boundary must strictly be Oct 22
        assertEquals(2026, boundaryLocalDate.year)
        assertEquals(10, boundaryLocalDate.monthValue)
        assertEquals(22, boundaryLocalDate.dayOfMonth)

        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = boundaryMs }
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(0, cal.get(Calendar.SECOND))
        assertEquals(0, cal.get(Calendar.MILLISECOND))
    }

    // ─────────────────────────────────────────────────────────────────
    // 2. MANUAL GENERATION & DUPLICATE PREVENTION
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test3_ManualGenerationOfEligibleBillingCycle() {
        val stmtDateOct21 = createEpoch(2026, 10, 21, 12, 0)

        val tx1 = Transaction(
            id = "tx_1",
            cardId = testCard.id,
            description = "Amazon India",
            amountMinor = 450000L, // ₹4,500
            transactionDate = createEpoch(2026, 10, 5, 14, 0),
            transactionType = TransactionType.PURCHASE
        )
        val tx2 = Transaction(
            id = "tx_2",
            cardId = testCard.id,
            description = "Flipkart",
            amountMinor = 550000L, // ₹5,500
            transactionDate = createEpoch(2026, 10, 18, 16, 0),
            transactionType = TransactionType.PURCHASE
        )
        val txNextCycle = Transaction(
            id = "tx_next",
            cardId = testCard.id,
            description = "Swiggy Next Cycle",
            amountMinor = 80000L, // ₹800
            transactionDate = createEpoch(2026, 10, 22, 10, 0),
            transactionType = TransactionType.PURCHASE
        )

        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = testCard,
            statementDate = stmtDateOct21,
            transactions = listOf(tx1, tx2, txNextCycle)
        )

        assertEquals(1000000L, genResult.statement.statementClosingBalanceMinor) // ₹10,000
        assertEquals(2, genResult.updatedTransactions.size)
        assertTrue(genResult.updatedTransactions.all { it.statementId == genResult.statement.id })
        assertFalse(genResult.isDuplicatePrevented)
    }

    @Test
    fun test4_PreventingDuplicateStatementsDuringRetries() {
        val stmtDateOct21 = createEpoch(2026, 10, 21, 12, 0)
        val tx = Transaction(
            id = "tx_1",
            cardId = testCard.id,
            description = "Retail Purchase",
            amountMinor = 500000L,
            transactionDate = createEpoch(2026, 10, 10, 10, 0),
            transactionType = TransactionType.PURCHASE
        )

        val firstRun = BillingCycleStatementEngine.generateStatementForCard(
            card = testCard,
            statementDate = stmtDateOct21,
            transactions = listOf(tx)
        )

        // Retry with existing statement in list
        val retryRun = BillingCycleStatementEngine.generateStatementForCard(
            card = testCard,
            statementDate = stmtDateOct21,
            existingStatements = listOf(firstRun.statement),
            transactions = firstRun.updatedTransactions
        )

        assertTrue(retryRun.isDuplicatePrevented)
        assertEquals(firstRun.statement.id, retryRun.statement.id)
        assertEquals(500000L, retryRun.statement.statementClosingBalanceMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // 3. STATEMENT REOPENING & HISTORICAL CORRECTION (THE ₹10k + ₹2k ACCEPTANCE TEST)
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test5_CriticalAcceptanceTest_HistoricalStatementCorrectionAfterPayment() {
        // Step 1: October statement generated for ₹10,000
        val stmtDateOct21 = createEpoch(2026, 10, 21, 12, 0)
        val dueDateNov10 = createEpoch(2026, 11, 10, 23, 59)

        val originalTx = Transaction(
            id = "tx_original_1",
            cardId = testCard.id,
            statementId = "stmt_oct_2026",
            description = "Electronics Store",
            amountMinor = 1000000L, // ₹10,000
            transactionDate = createEpoch(2026, 10, 10, 12, 0),
            transactionType = TransactionType.PURCHASE
        )

        val originalStatement = Statement(
            id = "stmt_oct_2026",
            cardId = testCard.id,
            statementDate = stmtDateOct21,
            statementClosingBalanceMinor = 1000000L, // ₹10,000
            minimumAmountDueMinor = 50000L,
            paymentDueDate = dueDateNov10,
            isSettled = false,
            isReconciled = true,
            statementStatus = StatementLifecycleStatus.FINALIZED
        )

        // Step 2: Payment of ₹10,000 is made and statement is settled
        val payment10k = Payment(
            id = "pay_oct_full",
            cardId = testCard.id,
            statementId = "stmt_oct_2026",
            amountMinor = 1000000L, // ₹10,000
            paymentDate = createEpoch(2026, 10, 28, 11, 0),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val preCorrectionSummary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
            statement = originalStatement,
            payments = listOf(payment10k),
            transactions = listOf(originalTx)
        )
        assertEquals(1000000L, preCorrectionSummary.totalBilledMinor)
        assertEquals(1000000L, preCorrectionSummary.totalPaidMinor)
        assertEquals(0L, preCorrectionSummary.remainingDueMinor)
        assertEquals(StatementPaymentStatus.PAID, preCorrectionSummary.status)
        assertTrue(preCorrectionSummary.isFullySettled)

        // Mark statement settled
        val settledStatement = originalStatement.copy(isSettled = true, statementStatus = StatementLifecycleStatus.SETTLED)

        // Step 3: Later, user discovers a missing ₹2,000 transaction belonging to October cycle
        val missingTx = Transaction(
            id = "tx_missing_2k",
            cardId = testCard.id,
            statementId = null, // unbilled initially
            description = "Missed Restaurant Bill",
            amountMinor = 200000L, // ₹2,000
            transactionDate = createEpoch(2026, 10, 15, 20, 0),
            transactionType = TransactionType.PURCHASE
        )

        // Step 4: User opens statement and invokes Reopen Statement Cycle
        val reopenedStatement = BillingCycleStatementEngine.reopenStatement(settledStatement)
        assertTrue(reopenedStatement.isReopened)
        assertFalse(reopenedStatement.isSettled)
        assertEquals(StatementLifecycleStatus.REOPENED, reopenedStatement.statementStatus)
        assertEquals(1000000L, reopenedStatement.originalClosingBalanceMinor) // Original ₹10,000 preserved!

        // Step 5: Recalculate / regenerate statement with missing transaction included
        val correctedResult = BillingCycleStatementEngine.generateStatementForCard(
            card = testCard,
            statementDate = stmtDateOct21,
            existingStatements = listOf(reopenedStatement),
            transactions = listOf(originalTx, missingTx)
        )

        val correctedStatement = correctedResult.statement
        assertEquals("stmt_oct_2026", correctedStatement.id) // Identity preserved!
        assertEquals(stmtDateOct21, correctedStatement.statementDate) // Cutoff date preserved!
        assertEquals(dueDateNov10, correctedStatement.paymentDueDate) // Contractual due date preserved!
        assertEquals(1000000L, correctedStatement.originalClosingBalanceMinor) // Original ₹10,000 tracked!
        assertEquals(1200000L, correctedStatement.statementClosingBalanceMinor) // Corrected ₹12,000!

        // Step 6: Verify payment reconciliation after correction
        val postCorrectionSummary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
            statement = correctedStatement,
            payments = listOf(payment10k),
            transactions = correctedResult.updatedTransactions
        )

        // ACCEPTANCE CRITERIA VERIFICATION:
        // Original ₹10,000 payment remains intact
        assertEquals(1, postCorrectionSummary.paymentsApplied.size)
        assertEquals(1000000L, postCorrectionSummary.totalPaidMinor) // ₹10,000 previously paid
        // Total statement amount becomes ₹12,000
        assertEquals(1200000L, postCorrectionSummary.totalBilledMinor) // ₹12,000 corrected amount
        // Remaining amount due becomes ₹2,000
        assertEquals(200000L, postCorrectionSummary.remainingDueMinor) // ₹2,000 remaining due!
        // Payment status becomes PARTIALLY_PAID
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, postCorrectionSummary.status)
        assertFalse(postCorrectionSummary.isFullySettled)

        // Step 7: Finalize corrected statement
        val finalizedStatement = BillingCycleStatementEngine.finalizeStatement(correctedStatement, isFullyPaid = false)
        assertFalse(finalizedStatement.isReopened)
        assertEquals(StatementLifecycleStatus.FINALIZED, finalizedStatement.statementStatus)
        assertEquals(1200000L, finalizedStatement.statementClosingBalanceMinor)
    }

    // ─────────────────────────────────────────────────────────────────
    // 4. TRANSACTION-TO-STATEMENT AUTO-LINKING
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test6_NotificationCreatedTransactionAutoLinksToReopenedStatement() {
        val stmtDateOct21 = createEpoch(2026, 10, 21, 12, 0)
        val statement = Statement(
            id = "stmt_oct_reopened",
            cardId = testCard.id,
            statementDate = stmtDateOct21,
            statementClosingBalanceMinor = 1000000L,
            paymentDueDate = createEpoch(2026, 11, 10),
            isReopened = true,
            statementStatus = StatementLifecycleStatus.REOPENED
        )

        val txDateInOctober = createEpoch(2026, 10, 14, 15, 30)
        val matchingStmt = BillingCycleStatementEngine.findMatchingStatementForTransaction(
            card = testCard,
            transactionDate = txDateInOctober,
            existingStatements = listOf(statement)
        )

        assertNotNull(matchingStmt)
        assertEquals("stmt_oct_reopened", matchingStmt?.id)
    }

    @Test
    fun test7_RejectingCrossCardAssignments() {
        val otherCard = testCard.copy(id = "card_axis_bank")
        val otherStmt = Statement(
            id = "stmt_axis",
            cardId = otherCard.id,
            statementDate = createEpoch(2026, 10, 21),
            statementClosingBalanceMinor = 500000L,
            paymentDueDate = createEpoch(2026, 11, 10)
        )

        val txDate = createEpoch(2026, 10, 10)
        val matching = BillingCycleStatementEngine.findMatchingStatementForTransaction(
            card = testCard,
            transactionDate = txDate,
            existingStatements = listOf(otherStmt)
        )

        // Cannot match a statement belonging to a different card
        assertEquals(null, matching)
    }

    // ─────────────────────────────────────────────────────────────────
    // 5. AUTHORITATIVE RECONCILIATION & DISCREPANCIES
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test8_ReconciliationDetectsMissingEligibleAndMisassignedTransactions() {
        val stmtDateOct21 = createEpoch(2026, 10, 21, 12, 0)
        val stmt = Statement(
            id = "stmt_rec_test",
            cardId = testCard.id,
            statementDate = stmtDateOct21,
            statementClosingBalanceMinor = 500000L, // ₹5,000
            paymentDueDate = createEpoch(2026, 11, 10)
        )

        // Billed transaction within cycle
        val txBilled = Transaction(
            id = "tx_billed",
            cardId = testCard.id,
            statementId = stmt.id,
            description = "Billed Shopping",
            amountMinor = 500000L,
            transactionDate = createEpoch(2026, 10, 10),
            transactionType = TransactionType.PURCHASE
        )

        // Missing unbilled transaction within cycle
        val txMissing = Transaction(
            id = "tx_missing",
            cardId = testCard.id,
            statementId = null,
            description = "Unbilled Grocery in Oct cycle",
            amountMinor = 150000L, // ₹1,500
            transactionDate = createEpoch(2026, 10, 15),
            transactionType = TransactionType.PURCHASE
        )

        // Misassigned transaction (linked to Oct statement, but dated in November!)
        val txMisassigned = Transaction(
            id = "tx_misassigned",
            cardId = testCard.id,
            statementId = stmt.id,
            description = "Nov Hotel linked mistakenly to Oct",
            amountMinor = 200000L,
            transactionDate = createEpoch(2026, 11, 2),
            transactionType = TransactionType.PURCHASE
        )

        val recResult = ReconciliationEngine.reconcileStatement(
            statement = stmt,
            card = testCard,
            allTransactions = listOf(txBilled, txMissing, txMisassigned),
            allPayments = emptyList()
        )

        // Missing transaction detected
        assertEquals(1, recResult.missingEligibleTransactions.size)
        assertEquals("tx_missing", recResult.missingEligibleTransactions.first().id)

        // Misassigned transaction detected
        assertEquals(1, recResult.misassignedTransactions.size)
        assertEquals("tx_misassigned", recResult.misassignedTransactions.first().id)

        // Discrepancies present
        assertFalse(recResult.isBalanced)
        assertTrue(recResult.discrepancies.any { it.type == DiscrepancyType.MISSING_TRANSACTION })
        assertTrue(recResult.discrepancies.any { it.type == DiscrepancyType.MISASSIGNED_TRANSACTION })
    }

    // ─────────────────────────────────────────────────────────────────
    // 6. MULTIPLE OUTSTANDING STATEMENTS & FIFO PAYMENT ALLOCATION
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun test9_MultipleOutstandingStatements_FIFOAllocation() {
        val sepStmtDate = createEpoch(2026, 9, 21, 12, 0)
        val octStmtDate = createEpoch(2026, 10, 21, 12, 0)

        val sepStmt = Statement(
            id = "stmt_sep",
            cardId = testCard.id,
            statementDate = sepStmtDate,
            statementClosingBalanceMinor = 500000L, // ₹5,000
            paymentDueDate = createEpoch(2026, 10, 10)
        )
        val octStmt = Statement(
            id = "stmt_oct",
            cardId = testCard.id,
            statementDate = octStmtDate,
            statementClosingBalanceMinor = 800000L, // ₹8,000
            paymentDueDate = createEpoch(2026, 11, 10)
        )

        // General unallocated payment of ₹7,000
        val payment = Payment(
            id = "pay_general_7k",
            cardId = testCard.id,
            statementId = null,
            amountMinor = 700000L, // ₹7,000
            paymentDate = createEpoch(2026, 10, 25),
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = testCard.id,
            statements = listOf(sepStmt, octStmt),
            payments = listOf(payment)
        )

        val sepSummary = reconciliation.statementSummaries["stmt_sep"]
        val octSummary = reconciliation.statementSummaries["stmt_oct"]

        // September statement gets ₹5,000 (fully satisfied)
        assertEquals(500000L, sepSummary?.totalPaidMinor)
        assertEquals(0L, sepSummary?.remainingDueMinor)
        assertEquals(StatementPaymentStatus.PAID, sepSummary?.status)

        // October statement gets remaining ₹2,000 (₹6,000 balance remaining)
        assertEquals(200000L, octSummary?.totalPaidMinor)
        assertEquals(600000L, octSummary?.remainingDueMinor)
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, octSummary?.status)

        // Total billed outstanding is ₹6,000
        assertEquals(600000L, reconciliation.totalBilledOutstandingMinor)
    }
}
