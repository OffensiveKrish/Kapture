package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.calculation.InstallmentLifecycleStatus
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class EmiAndPaymentIntegrityTest {

    private val card = CreditCard(
        id = "card_hdfc_regalia",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 50000000L, // 500,000 INR
        statementDayOfMonth = 20,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private fun createEpochDate(year: Int, monthZeroIndexed: Int, day: Int): Long {
        return Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun testEmiStatementGenerationBillsInstallmentWithoutMarkingItPaid() {
        val emiStartDate = createEpochDate(2026, Calendar.SEPTEMBER, 1)
        val emi = CreditCardEmi(
            id = "emi_iphone",
            cardId = card.id,
            merchantOrTitle = "Apple Store iPhone",
            totalPrincipalMinor = 6000000L, // 60,000 INR
            tenureMonths = 6,
            annualInterestRate = 0f, // No-cost EMI: 10,000 INR/month
            monthlyInstallmentMinor = 1000000L,
            startDate = emiStartDate,
            nextDueDate = emiStartDate + 30L * 24 * 60 * 60 * 1000L,
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE
        )

        // Generate statement for cycle Sept 21 -> Oct 20, 2026
        val statementDate = createEpochDate(2026, Calendar.OCTOBER, 20)
        val existingTxns = emptyList<Transaction>()
        val existingStatements = emptyList<Statement>()

        val generated = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = statementDate,
            existingStatements = existingStatements,
            transactions = existingTxns,
            emis = listOf(emi)
        )

        val stmt = generated.statement
        val generatedTxns = generated.newBilledInstallmentTransactions

        // 1 installment should be generated
        assertEquals(1, generatedTxns.size)
        val installmentTx = generatedTxns.first()
        assertEquals(TransactionType.EMI_INSTALLMENT, installmentTx.transactionType)
        assertEquals(1000000L, installmentTx.amountMinor)
        assertEquals(stmt.id, installmentTx.statementId)
        assertEquals(emi.id, installmentTx.emiId)

        // Statement closing balance must reflect the installment
        assertEquals(1000000L, stmt.statementClosingBalanceMinor)
        assertFalse("Newly generated statement must NOT be settled", stmt.isSettled)

        // Verify that installment is billed but NOT paid
        val detailedInstallments = EmiAmortizationEngine.resolveDetailedInstallments(
            emi = emi,
            transactions = listOf(installmentTx),
            statements = listOf(stmt),
            payments = emptyList(),
            currentTime = statementDate
        )

        val firstInst = detailedInstallments.first()
        assertEquals(1, firstInst.installmentNumber)
        assertTrue(firstInst.isBilled)
        assertEquals(stmt.id, firstInst.linkedStatementId)
        assertEquals(InstallmentLifecycleStatus.BILLED, firstInst.status)
        assertFalse("Installment must NOT be paid without payment records", firstInst.isPaid)
    }

    @Test
    fun testInstallmentGenerationStopsWhenTenureIsComplete() {
        val emiStartDate = createEpochDate(2026, Calendar.JANUARY, 1)
        val emi = CreditCardEmi(
            id = "emi_laptop",
            cardId = card.id,
            merchantOrTitle = "Dell XPS",
            totalPrincipalMinor = 3000000L,
            tenureMonths = 3,
            annualInterestRate = 0f,
            monthlyInstallmentMinor = 1000000L,
            startDate = emiStartDate,
            nextDueDate = emiStartDate + 90L * 24 * 60 * 60 * 1000L,
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE
        )

        // Simulate 3 already-billed installments
        val existingTxns = (1..3).map { idx ->
            Transaction(
                id = "tx_inst_$idx",
                cardId = card.id,
                description = "EMI Installment #$idx",
                statementId = "stmt_$idx",
                amountMinor = 1000000L,
                transactionDate = createEpochDate(2026, idx - 1, 20),
                transactionType = TransactionType.EMI_INSTALLMENT,
                emiId = emi.id
            )
        }

        // Attempting to generate statement for 4th month
        val statementDate = createEpochDate(2026, Calendar.APRIL, 20)
        val generated = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = statementDate,
            existingStatements = emptyList(),
            transactions = existingTxns,
            emis = listOf(emi)
        )

        // No new installment transactions should be generated because tenure is 3 months
        val newInstallmentTxns = generated.newBilledInstallmentTransactions.filter { it.emiId == emi.id }
        assertEquals("No new installments should be generated after tenure completes", 0, newInstallmentTxns.size)
    }

    @Test
    fun testStatementCannotBeMarkedSettledWithoutValidPaymentRecords() {
        val stmt = Statement(
            id = "stmt_test_unpaid",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            statementClosingBalanceMinor = 1500000L, // 15,000 INR
            minimumAmountDueMinor = 75000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 9),
            isSettled = true // Falsely set flag in DB
        )

        // Reconcile payments on this card with empty payments list
        val result = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmt),
            payments = emptyList()
        )

        val summary = result.statementSummaries[stmt.id]
        assertNotNull(summary)
        assertEquals(StatementPaymentStatus.UNPAID, summary!!.status)
        assertEquals(1500000L, summary.remainingDueMinor)
        assertEquals(0L, summary.totalPaidMinor)
        assertFalse(summary.isFullySettled)
    }

    @Test
    fun testPartialPaymentLeavesStatementPartiallyPaidAndInstallmentPartiallyPaid() {
        val stmt = Statement(
            id = "stmt_partial",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            statementClosingBalanceMinor = 1000000L, // 10,000 INR
            minimumAmountDueMinor = 50000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 9),
            isSettled = false
        )

        val partialPayment = Payment(
            id = "pmt_part_1",
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 400000L, // 4,000 INR
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 25),
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val result = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmt),
            payments = listOf(partialPayment)
        )

        val summary = result.statementSummaries[stmt.id]!!
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summary.status)
        assertEquals(400000L, summary.totalPaidMinor)
        assertEquals(600000L, summary.remainingDueMinor)
        assertFalse(summary.isFullySettled)

        // Verify EMI installment status with partial payment
        val emi = CreditCardEmi(
            id = "emi_partial_test",
            cardId = card.id,
            merchantOrTitle = "Electronics",
            totalPrincipalMinor = 3000000L,
            tenureMonths = 3,
            annualInterestRate = 0f,
            monthlyInstallmentMinor = 1000000L,
            startDate = createEpochDate(2026, Calendar.SEPTEMBER, 1),
            nextDueDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE
        )

        val installmentTx = Transaction(
            id = "tx_inst_part",
            cardId = card.id,
            description = "EMI Installment #1",
            statementId = stmt.id,
            amountMinor = 1000000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            transactionType = TransactionType.EMI_INSTALLMENT,
            emiId = emi.id
        )

        val detailed = EmiAmortizationEngine.resolveDetailedInstallments(
            emi = emi,
            transactions = listOf(installmentTx),
            statements = listOf(stmt),
            payments = listOf(partialPayment)
        )

        val inst = detailed.first()
        assertEquals(InstallmentLifecycleStatus.PARTIALLY_PAID, inst.status)
        assertFalse(inst.isPaid)
    }

    @Test
    fun testFullPaymentSettlesStatementAndMarksInstallmentPaid() {
        val stmt = Statement(
            id = "stmt_full",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            statementClosingBalanceMinor = 1000000L, // 10,000 INR
            minimumAmountDueMinor = 50000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 9),
            isSettled = false
        )

        val fullPayment = Payment(
            id = "pmt_full_1",
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 1000000L, // 10,000 INR
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 25),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val result = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmt),
            payments = listOf(fullPayment)
        )

        val summary = result.statementSummaries[stmt.id]!!
        assertEquals(StatementPaymentStatus.PAID, summary.status)
        assertEquals(1000000L, summary.totalPaidMinor)
        assertEquals(0L, summary.remainingDueMinor)
        assertTrue(summary.isFullySettled)

        val emi = CreditCardEmi(
            id = "emi_full_test",
            cardId = card.id,
            merchantOrTitle = "Electronics",
            totalPrincipalMinor = 3000000L,
            tenureMonths = 3,
            annualInterestRate = 0f,
            monthlyInstallmentMinor = 1000000L,
            startDate = createEpochDate(2026, Calendar.SEPTEMBER, 1),
            nextDueDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE
        )

        val installmentTx = Transaction(
            id = "tx_inst_full",
            cardId = card.id,
            description = "EMI Installment #1",
            statementId = stmt.id,
            amountMinor = 1000000L,
            transactionDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            transactionType = TransactionType.EMI_INSTALLMENT,
            emiId = emi.id
        )

        val detailed = EmiAmortizationEngine.resolveDetailedInstallments(
            emi = emi,
            transactions = listOf(installmentTx),
            statements = listOf(stmt),
            payments = listOf(fullPayment)
        )

        val inst = detailed.first()
        assertEquals(InstallmentLifecycleStatus.PAID, inst.status)
        assertTrue(inst.isPaid)
    }

    @Test
    fun testFailedOrPendingPaymentsDoNotSettleStatement() {
        val stmt = Statement(
            id = "stmt_pending_test",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            statementClosingBalanceMinor = 500000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 9),
            isSettled = false
        )

        val pendingPayment = Payment(
            id = "pmt_pend",
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 500000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 22),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.PENDING
        )

        val failedPayment = Payment(
            id = "pmt_failed",
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 500000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 23),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.FAILED
        )

        val result = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmt),
            payments = listOf(pendingPayment, failedPayment)
        )

        val summary = result.statementSummaries[stmt.id]!!
        assertEquals("Failed and pending payments must not reduce balance", 500000L, summary.remainingDueMinor)
        assertEquals(0L, summary.totalPaidMinor)
    }

    @Test
    fun testReallocatingPaymentUpdatesBothStatementsAtomically() {
        val stmtA = Statement(
            id = "stmt_A",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.SEPTEMBER, 20),
            statementClosingBalanceMinor = 1000000L,
            paymentDueDate = createEpochDate(2026, Calendar.OCTOBER, 9),
            isSettled = false
        )

        val stmtB = Statement(
            id = "stmt_B",
            cardId = card.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            statementClosingBalanceMinor = 1000000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 9),
            isSettled = false
        )

        // Payment initially allocated to stmt A
        val payment = Payment(
            id = "pmt_realloc",
            cardId = card.id,
            statementId = stmtA.id,
            amountMinor = 1000000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 1),
            paymentStatus = PaymentStatus.COMPLETED
        )

        val resultInitial = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmtA, stmtB),
            payments = listOf(payment)
        )

        assertTrue(resultInitial.statementSummaries[stmtA.id]!!.isFullySettled)
        assertFalse(resultInitial.statementSummaries[stmtB.id]!!.isFullySettled)

        // Reallocate payment from stmtA to stmtB
        val reallocatedPayment = payment.copy(statementId = stmtB.id)

        val resultAfter = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmtA, stmtB),
            payments = listOf(reallocatedPayment)
        )

        // stmtA is now unpaid, stmtB is now settled
        assertFalse("Statement A must revert to unpaid after payment was moved", resultAfter.statementSummaries[stmtA.id]!!.isFullySettled)
        assertEquals(1000000L, resultAfter.statementSummaries[stmtA.id]!!.remainingDueMinor)

        assertTrue("Statement B must be settled by reallocated payment", resultAfter.statementSummaries[stmtB.id]!!.isFullySettled)
        assertEquals(0L, resultAfter.statementSummaries[stmtB.id]!!.remainingDueMinor)
    }
}
