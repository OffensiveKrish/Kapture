package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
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
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class LedgerAndFinancialReconciliationTest {

    private val bandhanCard = CreditCard(
        id = "card_bdn_8930",
        nickname = "Bandhan Flash Credit Card",
        bankName = "Bandhan Bank",
        network = CardNetwork.RUPAY,
        creditLimitMinor = 200_000_00L, // ₹2,00,000.00
        statementDayOfMonth = 18,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 16,
        openingBalanceMinor = 0L
    )

    private fun createTx(
        id: String = UUID.randomUUID().toString(),
        cardId: String = bandhanCard.id,
        amountMinor: Long,
        type: TransactionType = TransactionType.PURCHASE,
        statementId: String? = null,
        txDate: Long = System.currentTimeMillis(),
        emiId: String? = null
    ): Transaction {
        return Transaction(
            id = id,
            cardId = cardId,
            description = "Tx $id",
            amountMinor = amountMinor,
            transactionType = type,
            transactionDate = txDate,
            postingDate = txDate,
            statementId = statementId,
            emiId = emiId
        )
    }

    @Test
    fun testBandhanFlashActualScenario_Reconciliation() {
        // Oct 18, 2026 23:59:59.999 statement cutoff
        val octStatementDate = 1792348200000L // 2026-10-18
        val septStatementDate = 1789756200000L // 2026-09-18

        // Statement 1: September (Settled historically, closing balance ₹4,000, 0 linked txs)
        val stmtSept = Statement(
            id = "stmt_5579_11",
            cardId = bandhanCard.id,
            statementDate = septStatementDate,
            paymentDueDate = septStatementDate + 16 * 86400000L,
            statementClosingBalanceMinor = 4_000_00L,
            isSettled = true
        )

        // Statement 2: October (Open, closing balance ₹10,000)
        val stmtOct = Statement(
            id = "stmt_1405b9de",
            cardId = bandhanCard.id,
            statementDate = octStatementDate,
            paymentDueDate = octStatementDate + 16 * 86400000L,
            statementClosingBalanceMinor = 10_000_00L,
            isSettled = false
        )

        val txList = mutableListOf<Transaction>()
        // 1. Sept 1 unbilled tx: ₹1,500.00
        txList.add(createTx(id = "tx_5299_163", amountMinor = 1_500_00L, txDate = 1788287400000L, statementId = null))

        // 2. 9 transactions in late Sept linked to Statement 2: ₹1,000 each = ₹9,000.00
        for (i in 1..9) {
            txList.add(createTx(id = "tx_sept_$i", amountMinor = 1_000_00L, txDate = 1790015400000L + i * 1000L, statementId = stmtOct.id))
        }

        // 3. 4 transactions on Oct 18 before cutoff linked to Statement 2: ₹15,000.00
        // (1x ₹10,000, 1x ₹2,000, 1x ₹1,500, 1x ₹1,500)
        txList.add(createTx(id = "tx_oct_1", amountMinor = 10_000_00L, txDate = octStatementDate - 100000L, statementId = stmtOct.id))
        txList.add(createTx(id = "tx_oct_2", amountMinor = 2_000_00L, txDate = octStatementDate - 80000L, statementId = stmtOct.id))
        txList.add(createTx(id = "tx_oct_3", amountMinor = 1_500_00L, txDate = octStatementDate - 60000L, statementId = stmtOct.id))
        txList.add(createTx(id = "tx_oct_4", amountMinor = 1_500_00L, txDate = octStatementDate - 40000L, statementId = stmtOct.id))

        // 4. 1 transaction on Oct 19 (strictly after Oct 18 cutoff): ₹10,000.00 unbilled
        txList.add(createTx(id = "tx_6160_1", amountMinor = 10_000_00L, txDate = octStatementDate + 2 * 86400000L, statementId = null))

        assertEquals(15, txList.size)
        assertEquals(35_500_00L, txList.sumOf { it.amountMinor })

        // 1 Payment of ₹7,000 completed
        val payment = Payment(
            id = "pay_d37d890b",
            cardId = bandhanCard.id,
            statementId = stmtOct.id,
            amountMinor = 7_000_00L,
            paymentDate = octStatementDate + 86400000L,
            paymentStatus = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.OTHER
        )

        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = bandhanCard,
            transactions = txList,
            payments = listOf(payment),
            statements = listOf(stmtSept, stmtOct),
            currentTime = octStatementDate + 3 * 86400000L
        )

        // Verify the exact displayed metrics
        assertEquals("Lifetime Gross Charges must be ₹39,500.00", 39_500_00L, balanceInfo.lifetimeGrossChargesMinor)
        assertEquals("Lifetime Repayments must be ₹7,000.00", 7_000_00L, balanceInfo.lifetimeRepaymentsMinor)
        assertEquals("Lifetime Refunds must be ₹0.00", 0L, balanceInfo.lifetimeRefundsMinor)
        assertEquals("Billed Due must be ₹3,000.00", 3_000_00L, balanceInfo.billedStatementBalanceMinor)
        assertEquals("Unbilled Cycle must be ₹10,000.00", 10_000_00L, balanceInfo.unbilledTransactionsMinor)
        assertEquals("Actual Due / Estimated Current Balance must be ₹13,000.00", 13_000_00L, balanceInfo.estimatedCurrentBalanceMinor)
        assertEquals("Available Credit must be ₹1,87,000.00", 187_000_00L, balanceInfo.availableCreditMinor)
        assertEquals("Prior Settled Cycles must be ₹19,500.00", 19_500_00L, balanceInfo.priorSettledCyclesMinor)
        assertEquals("Total transactions count must be 15", 15, balanceInfo.totalTransactionsCount)
        assertEquals("Completed payments count must be 1", 1, balanceInfo.completedPaymentsCount)
        assertEquals("Refund transactions count must be 0", 0, balanceInfo.refundTransactionsCount)

        // Mathematical Invariant 1: Current Outstanding Component Reconciliation
        // Billed Due + Unbilled Cycle = Actual Due
        assertEquals(
            "Current Due Component Reconciliation: Billed Due + Unbilled Cycle must equal Actual Due",
            balanceInfo.estimatedCurrentBalanceMinor,
            balanceInfo.billedStatementBalanceMinor + balanceInfo.unbilledTransactionsMinor
        )

        // Mathematical Invariant 2: All-Time Lifetime Balance Reconciliation
        // Lifetime Gross Charges = Prior Settled + Repayments + Refunds + Actual Due
        assertEquals(
            "All-Time Ledger Reconciliation: Lifetime Charges = Prior Settled + Repaid + Refunds + Actual Due",
            balanceInfo.lifetimeGrossChargesMinor,
            balanceInfo.priorSettledCyclesMinor + balanceInfo.lifetimeRepaymentsMinor + balanceInfo.lifetimeRefundsMinor + balanceInfo.estimatedCurrentBalanceMinor
        )
    }

    @Test
    fun testCardWithRefunds_NoDoubleCounting() {
        val txs = listOf(
            createTx(amountMinor = 5_000_00L, type = TransactionType.PURCHASE),
            createTx(amountMinor = 2_000_00L, type = TransactionType.PURCHASE),
            createTx(amountMinor = 1_500_00L, type = TransactionType.REFUND)
        )

        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = bandhanCard,
            transactions = txs,
            payments = emptyList(),
            statements = emptyList()
        )

        assertEquals("Gross charges should only sum debits", 7_000_00L, balanceInfo.lifetimeGrossChargesMinor)
        assertEquals("Refunds should be tracked accurately", 1_500_00L, balanceInfo.lifetimeRefundsMinor)
        assertEquals("Repayments should be 0", 0L, balanceInfo.lifetimeRepaymentsMinor)
        assertEquals("Net current balance should be 7,000 - 1,500 = 5,500", 5_500_00L, balanceInfo.estimatedCurrentBalanceMinor)
        assertEquals("Refund count should be 1", 1, balanceInfo.refundTransactionsCount)
        assertEquals("Prior settled should be 0 for new card without statements", 0L, balanceInfo.priorSettledCyclesMinor)
    }

    @Test
    fun testCardWithAdvanceCredit_Overpayment() {
        val txs = listOf(
            createTx(amountMinor = 5_000_00L, type = TransactionType.PURCHASE)
        )
        val payments = listOf(
            Payment(
                id = "pay_over",
                cardId = bandhanCard.id,
                statementId = null,
                amountMinor = 8_000_00L,
                paymentDate = System.currentTimeMillis(),
                paymentStatus = PaymentStatus.COMPLETED
            )
        )

        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = bandhanCard,
            transactions = txs,
            payments = payments,
            statements = emptyList()
        )

        assertEquals(5_000_00L, balanceInfo.lifetimeGrossChargesMinor)
        assertEquals(8_000_00L, balanceInfo.lifetimeRepaymentsMinor)
        assertEquals(0L, balanceInfo.estimatedCurrentBalanceMinor)
        assertEquals(3_000_00L, balanceInfo.advanceCreditBalanceMinor)
        assertTrue("Available credit exceeds base limit by advance credit", balanceInfo.availableCreditMinor >= bandhanCard.creditLimitMinor)
    }

    @Test
    fun testCardWithEmi_NoDoubleCounting() {
        val emi = CreditCardEmi(
            id = "emi_phone",
            cardId = bandhanCard.id,
            merchantOrTitle = "Flagship Smartphone",
            totalPrincipalMinor = 60_000_00L,
            monthlyInstallmentMinor = 5_000_00L,
            tenureMonths = 12,
            installmentsPaid = 2,
            startDate = System.currentTimeMillis() - 60 * 86400000L,
            nextDueDate = System.currentTimeMillis() + 10 * 86400000L,
            status = EmiStatus.ACTIVE
        )

        // Converted purchase has emiId so balanceEffectMinor is 0L
        val emiPurchaseTx = createTx(
            amountMinor = 60_000_00L,
            type = TransactionType.PURCHASE,
            emiId = emi.id
        )

        assertEquals("Converted EMI purchase must have 0L balance effect", 0L, emiPurchaseTx.balanceEffectMinor)

        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = bandhanCard,
            transactions = listOf(emiPurchaseTx),
            payments = emptyList(),
            statements = emptyList(),
            emis = listOf(emi)
        )

        // Active EMI adds monthly installment to unbilled cycle
        assertEquals(5_000_00L, balanceInfo.unbilledTransactionsMinor)
        assertEquals(0L, balanceInfo.estimatedCurrentBalanceMinor)
        // Blocked credit includes remaining principal
        assertEquals(50_000_00L, balanceInfo.remainingEmiPrincipalMinor)
    }
}
