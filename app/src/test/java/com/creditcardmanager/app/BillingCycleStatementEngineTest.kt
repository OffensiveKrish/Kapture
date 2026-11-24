package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class BillingCycleStatementEngineTest {

    private val cardA = CreditCard(
        id = "card_hdfc_15",
        nickname = "HDFC Regalia",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 20000000L, // 200,000 INR
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private val cardB = CreditCard(
        id = "card_icici_25",
        nickname = "ICICI Sapphiro",
        bankName = "ICICI Bank",
        network = CardNetwork.MASTERCARD,
        creditLimitMinor = 30000000L, // 300,000 INR
        statementDayOfMonth = 25,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private fun createEpochDate(year: Int, monthZeroIndexed: Int, day: Int, hour: Int = 12, min: Int = 0): Long {
        return Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun testCutoffBoundary_transactionOn15thBilled_transactionOn16thUnbilled() {
        // Oct 15, 2026 statement
        val stmtDateOct15 = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)

        // Transaction on Oct 15 at 2:30 PM (before 23:59:59.999 of 15th)
        val txOct15 = Transaction(
            id = "tx_oct_15",
            cardId = cardA.id,
            description = "Groceries on statement day",
            amountMinor = 300000L, // 3,000 INR
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 15, 14, 30),
            transactionType = TransactionType.PURCHASE
        )

        // Transaction on Oct 16 at 10:00 AM (after 15th cutoff)
        val txOct16 = Transaction(
            id = "tx_oct_16",
            cardId = cardA.id,
            description = "Flight booked for next cycle",
            amountMinor = 750000L, // 7,500 INR
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 16, 10, 0),
            transactionType = TransactionType.PURCHASE
        )

        val transactions = listOf(txOct15, txOct16)

        // For October 15 statement generation, txOct15 must be eligible, txOct16 must NOT be eligible
        val eligibleForOct15 = BillingCycleStatementEngine.getEligibleTransactionsForStatement(
            card = cardA,
            statementCutoffDate = stmtDateOct15,
            transactions = transactions
        )

        assertEquals(1, eligibleForOct15.size)
        assertEquals("tx_oct_15", eligibleForOct15.first().id)

        // Unbilled transactions for the NEXT cycle (after Oct 15 statement)
        val unbilledAfterOct15 = BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = cardA,
            transactions = transactions,
            latestStatementDate = stmtDateOct15
        )

        assertEquals(1, unbilledAfterOct15.size)
        assertEquals("tx_oct_16", unbilledAfterOct15.first().id)
        assertEquals(750000L, unbilledAfterOct15.first().amountMinor)
    }

    @Test
    fun testPostingDateOverridesTransactionDate() {
        val stmtDateOct15 = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)

        // Swiped on Oct 14th evening, but settlement / posting confirmed on Oct 16th
        val txLatePost = Transaction(
            id = "tx_late_post",
            cardId = cardA.id,
            description = "International Merchant Swiped on 14th, posted on 16th",
            amountMinor = 500000L, // 5,000 INR
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 14, 22, 0),
            postingDate = createEpochDate(2026, Calendar.OCTOBER, 16, 9, 0),
            transactionType = TransactionType.PURCHASE
        )

        val eligibleForOct15 = BillingCycleStatementEngine.getEligibleTransactionsForStatement(
            card = cardA,
            statementCutoffDate = stmtDateOct15,
            transactions = listOf(txLatePost)
        )

        // Since postingDate is Oct 16th (after Oct 15th cutoff), issuer includes it in next cycle
        assertTrue(eligibleForOct15.isEmpty())

        val unbilled = BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = cardA,
            transactions = listOf(txLatePost),
            latestStatementDate = stmtDateOct15
        )
        assertEquals(1, unbilled.size)
        assertEquals("tx_late_post", unbilled.first().id)
    }

    @Test
    fun testAutomaticTransferToStatementWithoutDuplicates() {
        val stmtDate = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)
        val tx1 = Transaction(
            id = "tx_1",
            cardId = cardA.id,
            description = "Dining",
            amountMinor = 150000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 5, 13, 0),
            transactionType = TransactionType.PURCHASE
        )
        val tx2 = Transaction(
            id = "tx_2",
            cardId = cardA.id,
            description = "Fuel",
            amountMinor = 350000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 10, 15, 0),
            transactionType = TransactionType.PURCHASE
        )
        val txNextCycle = Transaction(
            id = "tx_next",
            cardId = cardA.id,
            description = "Gadget purchase next cycle",
            amountMinor = 1200000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 17, 11, 0),
            transactionType = TransactionType.PURCHASE
        )

        val allTxs = listOf(tx1, tx2, txNextCycle)

        // Generate Statement
        val result = BillingCycleStatementEngine.generateStatement(
            card = cardA,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = allTxs,
            emis = emptyList()
        )

        // Verification
        assertEquals(500000L, result.statement.statementClosingBalanceMinor)
        assertEquals(2, result.transferredTransactions.size)
        assertTrue(result.transferredTransactions.all { it.statementId == result.statement.id })

        // Check that txNextCycle was NOT transferred
        assertFalse(result.transferredTransactions.any { it.id == "tx_next" })

        // Check duplicate prevention: re-evaluating unbilled with updated transactions
        val updatedTxs = result.transferredTransactions + listOf(txNextCycle)
        val unbilledRemaining = BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = cardA,
            transactions = updatedTxs,
            latestStatementDate = stmtDate
        )

        assertEquals(1, unbilledRemaining.size)
        assertEquals("tx_next", unbilledRemaining.first().id)
    }

    @Test
    fun testPaymentStatusTransitions_Unpaid_PartiallyPaid_Paid() {
        val statement = Statement(
            id = "stmt_test_100",
            cardId = cardA.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            statementClosingBalanceMinor = 2000000L, // 20,000 INR
            minimumAmountDueMinor = 100000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 5)
        )

        // 1. Initial State: No payments recorded
        val summary1 = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, emptyList())
        assertEquals(StatementPaymentStatus.UNPAID, summary1.status)
        assertEquals(2000000L, summary1.remainingDueMinor)
        assertEquals(0L, summary1.totalPaidMinor)
        assertFalse(summary1.isFullySettled)

        // 2. Pending / Initiated payment: MUST NOT reduce reconciled due or mark as paid
        val initiatedPayment = Payment(
            id = "pay_pending",
            cardId = cardA.id,
            statementId = statement.id,
            amountMinor = 2000000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            paymentStatus = PaymentStatus.PENDING,
            paymentMethod = PaymentMethod.UPI
        )
        val summary2 = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(initiatedPayment))
        assertEquals(StatementPaymentStatus.UNPAID, summary2.status)
        assertEquals(2000000L, summary2.remainingDueMinor)
        assertEquals(0L, summary2.totalPaidMinor)

        // 3. Partial Payment Confirmed / Completed (e.g., 8,000 INR)
        val partialPayment = Payment(
            id = "pay_partial",
            cardId = cardA.id,
            statementId = statement.id,
            amountMinor = 800000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 22),
            paymentStatus = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.UPI
        )
        val summary3 = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(partialPayment))
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summary3.status)
        assertEquals(800000L, summary3.totalPaidMinor)
        assertEquals(1200000L, summary3.remainingDueMinor) // 12,000 remaining
        assertFalse(summary3.isFullySettled)

        // 4. Remaining Payment Completed (12,000 INR)
        val finalPayment = Payment(
            id = "pay_final",
            cardId = cardA.id,
            statementId = statement.id,
            amountMinor = 1200000L,
            paymentDate = createEpochDate(2026, Calendar.NOVEMBER, 1),
            paymentStatus = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.BANK_TRANSFER
        )
        val summary4 = BillingCycleStatementEngine.calculateStatementPaymentSummary(
            statement,
            listOf(partialPayment, finalPayment)
        )
        assertEquals(StatementPaymentStatus.PAID, summary4.status)
        assertEquals(2000000L, summary4.totalPaidMinor)
        assertEquals(0L, summary4.remainingDueMinor)
        assertTrue(summary4.isFullySettled)
    }

    @Test
    fun testEmiInstallmentAccounting_noDoubleCounting() {
        val stmtDate = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)

        // Original purchase converted to EMI (60,000 INR, 6 months tenure, 10,000/mo installment)
        // Note: emiId is set, which automatically makes balanceEffectMinor = 0L to prevent double counting
        val originalTx = Transaction(
            id = "tx_laptop",
            cardId = cardA.id,
            description = "MacBook Pro EMI Purchase",
            amountMinor = 6000000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 2),
            transactionType = TransactionType.PURCHASE,
            emiId = "emi_macbook"
        )

        assertEquals(0L, originalTx.balanceEffectMinor)

        val emi = CreditCardEmi(
            id = "emi_macbook",
            cardId = cardA.id,
            originalTransactionId = originalTx.id,
            merchantOrTitle = "Apple Store",
            totalPrincipalMinor = 6000000L,
            tenureMonths = 6,
            monthlyInstallmentMinor = 1000000L, // 10,000 INR / month
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE,
            emiType = EmiType.STANDARD_INTEREST,
            startDate = createEpochDate(2026, Calendar.OCTOBER, 2),
            nextDueDate = stmtDate
        )

        // 1. Before Statement Generation:
        // Eligible unbilled transactions should not include the 60,000 INR purchase
        val unbilledTxs = BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = cardA,
            transactions = listOf(originalTx),
            latestStatementDate = null
        )
        assertTrue(unbilledTxs.isEmpty())

        // 2. Statement Generation:
        val genResult = BillingCycleStatementEngine.generateStatement(
            card = cardA,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = listOf(originalTx),
            emis = listOf(emi)
        )

        // Billed Statement Closing Balance should equal ONLY the 1st installment amount (10,000 INR), NOT 60,000 or 70,000
        assertEquals(1000000L, genResult.statement.statementClosingBalanceMinor)
        assertEquals(1, genResult.newBilledInstallmentTransactions.size)

        val billedInstallmentTx = genResult.newBilledInstallmentTransactions.first()
        assertEquals(1000000L, billedInstallmentTx.amountMinor)
        assertEquals(TransactionType.EMI_INSTALLMENT, billedInstallmentTx.transactionType)
        assertEquals(genResult.statement.id, billedInstallmentTx.statementId)

        // 3. Verify EMI Schedule Advanced
        assertEquals(1, genResult.updatedEmis.size)
        val updatedEmi = genResult.updatedEmis.first()
        assertEquals(1, updatedEmi.installmentsPaid)
        assertEquals(5, updatedEmi.remainingInstallments)
    }

    @Test
    fun testMultiCardIndependence() {
        val stmtDate = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)

        val txCardA = Transaction(
            id = "tx_card_a",
            cardId = cardA.id,
            description = "Card A purchase",
            amountMinor = 200000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 10),
            transactionType = TransactionType.PURCHASE
        )

        val txCardB = Transaction(
            id = "tx_card_b",
            cardId = cardB.id,
            description = "Card B purchase",
            amountMinor = 500000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 10),
            transactionType = TransactionType.PURCHASE
        )

        val combinedTransactions = listOf(txCardA, txCardB)

        // Generating statement for Card A must only evaluate Card A transactions
        val genA = BillingCycleStatementEngine.generateStatement(
            card = cardA,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = combinedTransactions,
            emis = emptyList()
        )

        assertEquals(200000L, genA.statement.statementClosingBalanceMinor)
        assertEquals(1, genA.transferredTransactions.size)
        assertEquals("tx_card_a", genA.transferredTransactions.first().id)
        assertFalse(genA.transferredTransactions.any { it.cardId == cardB.id })
    }

    @Test
    fun testRefundReducesStatementAndUnbilled() {
        val stmtDate = createEpochDate(2026, Calendar.OCTOBER, 15, 12, 0)

        val purchase = Transaction(
            id = "tx_purchase",
            cardId = cardA.id,
            description = "Shoes",
            amountMinor = 600000L, // 6,000 INR
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 5),
            transactionType = TransactionType.PURCHASE
        )

        val refund = Transaction(
            id = "tx_refund",
            cardId = cardA.id,
            description = "Shoes Return Refund",
            amountMinor = 200000L, // 2,000 INR credit
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 8),
            transactionType = TransactionType.REFUND
        )

        val gen = BillingCycleStatementEngine.generateStatement(
            card = cardA,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = listOf(purchase, refund),
            emis = emptyList()
        )

        // Closing balance: 6,000 - 2,000 = 4,000 INR
        assertEquals(400000L, gen.statement.statementClosingBalanceMinor)
        assertEquals(2, gen.transferredTransactions.size)
    }

    @Test
    fun testReconcilePayments_fullyPaidStatement_becomesZeroOutstanding() {
        val stmtDate = createEpochDate(2026, Calendar.SEPTEMBER, 15, 12, 0)
        val stmt = Statement(
            id = "stmt_sep",
            cardId = cardA.id,
            statementDate = stmtDate,
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 5),
            statementClosingBalanceMinor = 1000000L, // 10,000 INR
            minimumAmountDueMinor = 50000L,
            isSettled = false
        )

        val payment = Payment(
            id = "pay_full",
            cardId = cardA.id,
            amountMinor = 1000000L, // 10,000 INR full payment
            paymentDate = createEpochDate(2026, Calendar.SEPTEMBER, 28),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED,
            statementId = stmt.id
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = cardA.id,
            statements = listOf(stmt),
            payments = listOf(payment)
        )

        val summary = reconciliation.statementSummaries[stmt.id]
        org.junit.Assert.assertNotNull(summary)
        assertEquals(0L, summary?.remainingDueMinor)
        assertEquals(1000000L, summary?.totalPaidMinor)
        assertEquals(StatementPaymentStatus.PAID, summary?.paymentStatus)
        assertEquals(0L, reconciliation.totalBilledOutstandingMinor)
        assertEquals(0L, reconciliation.unbilledAdvancePaymentsMinor)
    }

    @Test
    fun testReconcilePayments_partiallyPaidStatement_showsRemainingDue() {
        val stmtDate = createEpochDate(2026, Calendar.SEPTEMBER, 15, 12, 0)
        val stmt = Statement(
            id = "stmt_sep_partial",
            cardId = cardA.id,
            statementDate = stmtDate,
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 5),
            statementClosingBalanceMinor = 1500000L, // 15,000 INR
            minimumAmountDueMinor = 75000L,
            isSettled = false
        )

        val payment = Payment(
            id = "pay_partial",
            cardId = cardA.id,
            amountMinor = 600000L, // 6,000 INR partial payment
            paymentDate = createEpochDate(2026, Calendar.SEPTEMBER, 25),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED,
            statementId = stmt.id
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = cardA.id,
            statements = listOf(stmt),
            payments = listOf(payment)
        )

        val summary = reconciliation.statementSummaries[stmt.id]
        org.junit.Assert.assertNotNull(summary)
        assertEquals(900000L, summary?.remainingDueMinor) // 15,000 - 6,000 = 9,000 INR
        assertEquals(600000L, summary?.totalPaidMinor)
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summary?.paymentStatus)
        assertEquals(900000L, reconciliation.totalBilledOutstandingMinor)
    }

    @Test
    fun testReconcilePayments_advancePaymentReducesUnbilledSpending() {
        val stmtDate = createEpochDate(2026, Calendar.SEPTEMBER, 15, 12, 0)
        val stmt = Statement(
            id = "stmt_sep_done",
            cardId = cardA.id,
            statementDate = stmtDate,
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 5),
            statementClosingBalanceMinor = 500000L, // 5,000 INR
            minimumAmountDueMinor = 25000L,
            isSettled = true
        )

        val sepPayment = Payment(
            id = "pay_sep",
            cardId = cardA.id,
            statementId = stmt.id,
            amountMinor = 500000L,
            paymentDate = createEpochDate(2026, Calendar.SEPTEMBER, 25),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED
        )

        // User makes payment against unbilled spend
        val unbilledPayment = Payment(
            id = "pay_unbilled",
            cardId = cardA.id,
            amountMinor = 300000L, // 3,000 INR paid in advance
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 2),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED,
            statementId = "unbilled"
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = cardA.id,
            statements = listOf(stmt),
            payments = listOf(sepPayment, unbilledPayment)
        )

        assertEquals(0L, reconciliation.totalBilledOutstandingMinor)
        assertEquals(300000L, reconciliation.unbilledAdvancePaymentsMinor)
    }

    @Test
    fun testMultiStatementReconciliation_generalPaymentsChronologicalAllocation_overduePreserved() {
        // Two statements: Stmt 1 (Sept, due Oct 5), Stmt 2 (Oct, due Oct 20)
        // Current date: Oct 21, 2026 (both due dates past)
        val currentTime = createEpochDate(2026, Calendar.OCTOBER, 21, 12, 0)

        val stmt1 = Statement(
            id = "stmt_sep",
            cardId = cardA.id,
            statementDate = createEpochDate(2026, Calendar.SEPTEMBER, 15, 23, 59),
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 5, 23, 59),
            statementClosingBalanceMinor = 1000000L, // 10,000 INR
            minimumAmountDueMinor = 50000L,
            isSettled = false
        )

        val stmt2 = Statement(
            id = "stmt_oct",
            cardId = cardA.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 15, 23, 59),
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 20, 23, 59),
            statementClosingBalanceMinor = 1500000L, // 15,000 INR
            minimumAmountDueMinor = 75000L,
            isSettled = false
        )

        // General payment of 12,000 INR (more than Stmt 1, but less than Stmt 1 + Stmt 2)
        val generalPayment = Payment(
            id = "pay_gen",
            cardId = cardA.id,
            statementId = null,
            amountMinor = 1200000L, // 12,000 INR
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 2),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = cardA.id,
            statements = listOf(stmt1, stmt2),
            payments = listOf(generalPayment),
            currentTime = currentTime
        )

        val sum1 = reconciliation.statementSummaries[stmt1.id]!!
        val sum2 = reconciliation.statementSummaries[stmt2.id]!!

        // Stmt 1 is fully covered: 10,000 INR paid, 0 remaining
        assertEquals(1000000L, sum1.totalPaidMinor)
        assertEquals(0L, sum1.remainingDueMinor)
        assertEquals(StatementPaymentStatus.PAID, sum1.paymentStatus)
        assertTrue(sum1.isSettled)

        // Stmt 2 receives the remaining 2,000 INR: 2,000 paid, 13,000 remaining
        assertEquals(200000L, sum2.totalPaidMinor)
        assertEquals(1300000L, sum2.remainingDueMinor)
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, sum2.paymentStatus)
        assertFalse(sum2.isSettled)

        // Stmt 2 is overdue because remainingDue > 0 and Oct 21 > Oct 20
        val isOverdue = sum2.remainingDueMinor > 0L && BillingCycleEngine.isStatementOverdue(stmt2.paymentDueDate, currentTime)
        assertTrue(isOverdue)
        assertEquals(1300000L, reconciliation.totalOverdueMinor)
    }
}
