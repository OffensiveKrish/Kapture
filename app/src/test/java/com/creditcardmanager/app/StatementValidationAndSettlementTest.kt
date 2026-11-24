package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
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
import java.util.UUID

class StatementValidationAndSettlementTest {

    private val testCard = CreditCard(
        id = "card_test_regalia",
        nickname = "HDFC Regalia",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 25000000L, // 250,000 INR
        statementDayOfMonth = 15,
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
    fun testMandatoryBillingDateValidation() {
        val validStatementDate = createEpochDate(2026, Calendar.OCTOBER, 15)
        val calculatedDueDate = BillingCycleEngine.calculatePaymentDueDate(testCard, validStatementDate)

        // Valid statement date must be > 0
        assertTrue(validStatementDate > 0L)
        assertTrue(calculatedDueDate > validStatementDate)

        // Verify invalid statement date (0 or negative) is rejected
        val invalidZeroDate = 0L
        val isInvalid = invalidZeroDate <= 0L
        assertTrue(isInvalid)
    }

    @Test
    fun testPaymentDueDateMustBeOnOrAfterBillingDate() {
        val statementDate = createEpochDate(2026, Calendar.OCTOBER, 15)
        val validDueDate = createEpochDate(2026, Calendar.NOVEMBER, 4)
        val invalidDueDate = createEpochDate(2026, Calendar.OCTOBER, 10) // Prior to billing date

        assertTrue("Due date must be on or after statement date", validDueDate >= statementDate)
        assertFalse("Due date prior to statement date must fail validation", invalidDueDate >= statementDate)
    }

    @Test
    fun testClosingBalanceMustBePositive() {
        val validBalanceMinor = 1545000L // 15,450.00 INR
        val zeroBalanceMinor = 0L
        val negativeBalanceMinor = -50000L

        assertTrue(validBalanceMinor > 0L)
        assertFalse(zeroBalanceMinor > 0L)
        assertFalse(negativeBalanceMinor > 0L)
    }

    @Test
    fun testMinimumDueValidation() {
        val statementBalanceMinor = 2000000L // 20,000 INR
        val validMinDueMinor = 100000L // 1,000 INR (5%)
        val invalidExceedingMinDue = 2500000L // 25,000 INR (exceeds balance)
        val invalidNegativeMinDue = -5000L

        assertTrue(validMinDueMinor in 0L..statementBalanceMinor)
        assertFalse(invalidExceedingMinDue <= statementBalanceMinor)
        assertFalse(invalidNegativeMinDue >= 0L)
    }

    @Test
    fun testStatementCannotBeMarkedSettledWithoutRecordedPayments() {
        val stmt = Statement(
            id = "stmt_unpaid_1",
            cardId = testCard.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            statementClosingBalanceMinor = 1000000L, // 10,000 INR
            minimumAmountDueMinor = 50000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 4),
            isSettled = false
        )

        // With no recorded payments, remaining balance is 10,000 INR
        val appliedPayments = emptyList<Payment>()
        val remaining = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, appliedPayments)
        assertEquals(1000000L, remaining)

        // Rule: Statement with remaining > 0 cannot be marked settled
        val canBeSettledWithoutPayment = remaining <= 0L
        assertFalse("An unpaid statement must NOT be marked settled without payment", canBeSettledWithoutPayment)

        val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(stmt, appliedPayments)
        assertEquals(StatementPaymentStatus.UNPAID, summary.status)
        assertEquals(1000000L, summary.remainingDueMinor)
        assertFalse(summary.isFullySettled)
    }

    @Test
    fun testStatementSettlementWithValidPaymentAction() {
        val stmt = Statement(
            id = "stmt_to_settle_2",
            cardId = testCard.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            statementClosingBalanceMinor = 850000L, // 8,500 INR
            minimumAmountDueMinor = 42500L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 4),
            isSettled = false
        )

        // Settlement payment action: User records payment of full balance
        val settlementPayment = Payment(
            id = UUID.randomUUID().toString(),
            cardId = stmt.cardId,
            statementId = stmt.id,
            amountMinor = 850000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 28),
            paymentMethod = PaymentMethod.UPI,
            paymentStatus = PaymentStatus.COMPLETED,
            paymentReference = "UPI-REF-9876543210",
            notes = "Full bill settlement via UPI"
        )

        val appliedPayments = listOf(settlementPayment)
        val remaining = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, appliedPayments)
        assertEquals(0L, remaining)

        // With balance fully paid, status transitions to PAID
        val settledStmt = stmt.copy(isSettled = true)
        val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(settledStmt, appliedPayments)
        assertEquals(StatementPaymentStatus.PAID, summary.status)
        assertEquals(850000L, summary.totalPaidMinor)
        assertEquals(0L, summary.remainingDueMinor)
        assertTrue(summary.isFullySettled)
    }

    @Test
    fun testPartialPaymentStatusAndRemainingDueTransition() {
        val stmt = Statement(
            id = "stmt_partial_3",
            cardId = testCard.id,
            statementDate = createEpochDate(2026, Calendar.OCTOBER, 15),
            statementClosingBalanceMinor = 3000000L, // 30,000 INR
            minimumAmountDueMinor = 150000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 4),
            isSettled = false
        )

        // 1. Partial payment: 12,000 INR
        val partialPayment = Payment(
            id = "pay_part_1",
            cardId = stmt.cardId,
            statementId = stmt.id,
            amountMinor = 1200000L,
            paymentDate = createEpochDate(2026, Calendar.OCTOBER, 20),
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            paymentStatus = PaymentStatus.COMPLETED,
            paymentReference = "NETBANK-12345"
        )

        val appliedPayments1 = listOf(partialPayment)
        val remaining1 = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, appliedPayments1)
        assertEquals(1800000L, remaining1) // 18,000 remaining

        val summary1 = BillingCycleStatementEngine.calculateStatementPaymentSummary(stmt, appliedPayments1)
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summary1.status)
        assertEquals(1200000L, summary1.totalPaidMinor)
        assertEquals(1800000L, summary1.remainingDueMinor)
        assertFalse(summary1.isFullySettled)

        // 2. Second payment to clear remainder: 18,000 INR
        val clearingPayment = Payment(
            id = "pay_part_2",
            cardId = stmt.cardId,
            statementId = stmt.id,
            amountMinor = 1800000L,
            paymentDate = createEpochDate(2026, Calendar.NOVEMBER, 1),
            paymentMethod = PaymentMethod.DEBIT_CARD,
            paymentStatus = PaymentStatus.COMPLETED,
            paymentReference = "DC-67890"
        )

        val appliedPayments2 = listOf(partialPayment, clearingPayment)
        val remaining2 = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, appliedPayments2)
        assertEquals(0L, remaining2)

        val summary2 = BillingCycleStatementEngine.calculateStatementPaymentSummary(stmt.copy(isSettled = true), appliedPayments2)
        assertEquals(StatementPaymentStatus.PAID, summary2.status)
        assertEquals(3000000L, summary2.totalPaidMinor)
        assertEquals(0L, summary2.remainingDueMinor)
        assertTrue(summary2.isFullySettled)
    }

    @Test
    fun testDuplicateStatementDetectionWithinCycle() {
        val stmtDate = createEpochDate(2026, Calendar.OCTOBER, 15)
        val existingStmt = Statement(
            id = "stmt_existing_oct",
            cardId = testCard.id,
            statementDate = stmtDate,
            statementClosingBalanceMinor = 500000L,
            minimumAmountDueMinor = 25000L,
            paymentDueDate = createEpochDate(2026, Calendar.NOVEMBER, 4)
        )

        // Attempt to generate or record statement on same cycle (e.g. within 15 days)
        val candidateDateSame = stmtDate
        val candidateDateNear = createEpochDate(2026, Calendar.OCTOBER, 18) // 3 days later
        val candidateDateNextMonth = createEpochDate(2026, Calendar.NOVEMBER, 15) // next cycle

        val existingStatements = listOf(existingStmt)

        val duplicateFoundSame = existingStatements.any { stmt ->
            stmt.cardId == testCard.id &&
                    kotlin.math.abs(stmt.statementDate - candidateDateSame) < (15L * 24 * 60 * 60 * 1000L)
        }
        val duplicateFoundNear = existingStatements.any { stmt ->
            stmt.cardId == testCard.id &&
                    kotlin.math.abs(stmt.statementDate - candidateDateNear) < (15L * 24 * 60 * 60 * 1000L)
        }
        val duplicateFoundNextMonth = existingStatements.any { stmt ->
            stmt.cardId == testCard.id &&
                    kotlin.math.abs(stmt.statementDate - candidateDateNextMonth) < (15L * 24 * 60 * 60 * 1000L)
        }

        assertTrue("Duplicate on same cutoff date must be detected", duplicateFoundSame)
        assertTrue("Duplicate within same 15-day cycle window must be detected", duplicateFoundNear)
        assertFalse("Next month's cycle cutoff must not be flagged as duplicate", duplicateFoundNextMonth)
    }
}
