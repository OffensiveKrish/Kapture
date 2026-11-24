package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class SmartBillPaymentLinkingTest {

    private val card1Id = "card-sbi-123"
    private val card2Id = "card-hdfc-456"

    private val testCard1 = CreditCard(
        id = card1Id,
        nickname = "SimplyCLICK",
        bankName = "SBI Card",
        creditLimitMinor = 100_000_00L
    )

    private val testCard2 = CreditCard(
        id = card2Id,
        nickname = "Millennia",
        bankName = "HDFC Bank",
        creditLimitMinor = 200_000_00L
    )

    @Test
    fun testAutoDetectsUnpaidStatementAndPrefillsDueAmount() {
        val now = System.currentTimeMillis()
        val oneDayMillis = 86_400_000L

        // Statement 1: Unpaid (Due 11,000)
        val stmt1 = Statement(
            id = "stmt-1",
            cardId = card1Id,
            statementDate = now - 30 * oneDayMillis,
            statementClosingBalanceMinor = 11_000_00L,
            paymentDueDate = now - 10 * oneDayMillis, // Overdue
            isSettled = false
        )

        // Statement 2: Fully paid / settled (Due 5,000, Paid 5,000)
        val stmt2 = Statement(
            id = "stmt-2",
            cardId = card1Id,
            statementDate = now - 60 * oneDayMillis,
            statementClosingBalanceMinor = 5_000_00L,
            paymentDueDate = now - 40 * oneDayMillis,
            isSettled = true
        )

        val paymentForStmt2 = Payment(
            id = "pay-1",
            cardId = card1Id,
            statementId = "stmt-2",
            amountMinor = 5_000_00L,
            paymentDate = now - 45 * oneDayMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val statements = listOf(stmt1, stmt2)
        val payments = listOf(paymentForStmt2)

        // Filter unpaid statements for card1
        val unpaidOptions = statements.filter { it.cardId == card1Id }.mapNotNull { stmt ->
            val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
                statement = stmt,
                payments = payments,
                allStatements = statements,
                currentTime = now
            )
            if (summary.remainingDueMinor > 0L && !stmt.isSettled) {
                Pair(stmt, summary)
            } else null
        }

        // Only unpaid statements should be present; fully paid statements must NEVER appear
        assertEquals(1, unpaidOptions.size)
        val (selectedStmt, summary) = unpaidOptions.first()
        assertEquals("stmt-1", selectedStmt.id)
        assertEquals(11_000_00L, summary.remainingDueMinor)

        // Check prefilled amount format
        val prefilledAmount = CurrencyFormatter.formatMinorToDecimal(summary.remainingDueMinor)
        assertEquals("11000", prefilledAmount)
    }

    @Test
    fun testMultipleUnpaidStatementsPrioritizesOldestDueDateFirst() {
        val now = System.currentTimeMillis()
        val oneDayMillis = 86_400_000L

        // Statement A: Due 5 days from now
        val stmtNewer = Statement(
            id = "stmt-newer",
            cardId = card1Id,
            statementDate = now - 15 * oneDayMillis,
            statementClosingBalanceMinor = 8_000_00L,
            paymentDueDate = now + 5 * oneDayMillis,
            isSettled = false
        )

        // Statement B: Overdue 15 days ago (older due date)
        val stmtOlder = Statement(
            id = "stmt-older",
            cardId = card1Id,
            statementDate = now - 45 * oneDayMillis,
            statementClosingBalanceMinor = 12_500_50L,
            paymentDueDate = now - 15 * oneDayMillis,
            isSettled = false
        )

        val statements = listOf(stmtNewer, stmtOlder)
        val unpaidOptions = statements.filter { it.cardId == card1Id }.mapNotNull { stmt ->
            val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
                statement = stmt,
                payments = emptyList(),
                allStatements = statements,
                currentTime = now
            )
            if (summary.remainingDueMinor > 0L && !stmt.isSettled) {
                Pair(stmt, summary)
            } else null
        }.sortedBy { it.first.paymentDueDate }

        assertEquals(2, unpaidOptions.size)
        // Most urgent (oldest due date) must be first
        assertEquals("stmt-older", unpaidOptions.first().first.id)
        assertEquals("12500.50", CurrencyFormatter.formatMinorToDecimal(unpaidOptions.first().second.remainingDueMinor))

        // Second is newer
        assertEquals("stmt-newer", unpaidOptions[1].first.id)
        assertEquals("8000", CurrencyFormatter.formatMinorToDecimal(unpaidOptions[1].second.remainingDueMinor))
    }

    @Test
    fun testNoUnpaidStatementsAllowsGeneralCardPaymentWithoutLinking() {
        val now = System.currentTimeMillis()
        val oneDayMillis = 86_400_000L

        // Card 2 has only settled statement
        val stmtSettled = Statement(
            id = "stmt-settled",
            cardId = card2Id,
            statementDate = now - 30 * oneDayMillis,
            statementClosingBalanceMinor = 15_000_00L,
            paymentDueDate = now - 10 * oneDayMillis,
            isSettled = true
        )

        val payments = listOf(
            Payment(
                id = "pay-settled",
                cardId = card2Id,
                statementId = "stmt-settled",
                amountMinor = 15_000_00L,
                paymentDate = now - 15 * oneDayMillis,
                paymentStatus = PaymentStatus.COMPLETED
            )
        )

        val statements = listOf(stmtSettled)
        val unpaidOptions = statements.filter { it.cardId == card2Id }.mapNotNull { stmt ->
            val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
                statement = stmt,
                payments = payments,
                allStatements = statements,
                currentTime = now
            )
            if (summary.remainingDueMinor > 0L && !stmt.isSettled) {
                Pair(stmt, summary)
            } else null
        }

        // Must be empty
        assertTrue(unpaidOptions.isEmpty())

        // General payment can be created with null statementId
        val generalPayment = Payment(
            id = UUID.randomUUID().toString(),
            cardId = card2Id,
            statementId = null,
            amountMinor = 2_500_00L,
            paymentDate = now,
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            paymentStatus = PaymentStatus.COMPLETED,
            notes = "General Advance Payment"
        )

        assertNull(generalPayment.statementId)
        assertEquals(card2Id, generalPayment.cardId)
        assertEquals(2_500_00L, generalPayment.amountMinor)
    }
}
