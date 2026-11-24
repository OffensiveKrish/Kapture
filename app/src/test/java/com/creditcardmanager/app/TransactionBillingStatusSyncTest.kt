package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.TransactionBillingSyncEngine
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.StatementLifecycleStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionBillingStatus
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class TransactionBillingStatusSyncTest {

    private val zoneId = ZoneId.of("Asia/Kolkata")

    private fun createTestCard(
        id: String = "card_test_1",
        nickname: String = "Test Card",
        statementDay: Int = 21,
        creditLimitMinor: Long = 100_000_00L
    ): CreditCard = CreditCard(
        id = id,
        bankName = "Test Bank",
        nickname = nickname,
        lastFourDigits = "1234",
        statementDayOfMonth = statementDay,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20,
        dueDayOfMonth = 11,
        creditLimitMinor = creditLimitMinor,
        colorHex = "#1E293B"
    )

    @Test
    fun test_unbilled_transaction_before_statement_generation() {
        val card = createTestCard(statementDay = 21)
        val txDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 10), zoneId) + (10 * 3600 * 1000)

        val tx = Transaction(
            id = "tx_101",
            cardId = card.id,
            description = "Amazon Purchase",
            amountMinor = 1500_00L,
            transactionDate = txDate,
            statementId = null
        )

        // 1. Transaction starts completely Unbilled
        assertFalse(tx.isBilled)
        assertEquals(TransactionBillingStatus.UNBILLED, tx.billingStatus)
        assertEquals("Unbilled", tx.billingStatusDisplay)
        assertNull(tx.statementId)
    }

    @Test
    fun test_successful_statement_generation_transitions_eligible_transactions_to_billed() {
        val card = createTestCard(statementDay = 21)
        val octStmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 10, 21), zoneId)

        // Eligible transaction posted on 15 Oct
        val txDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 15), zoneId) + 3600000
        val tx = Transaction(
            id = "tx_oct_15",
            cardId = card.id,
            description = "Groceries",
            amountMinor = 4500_00L,
            transactionDate = txDate,
            statementId = null
        )

        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = octStmtDate,
            existingStatements = emptyList(),
            transactions = listOf(tx)
        )

        // Verify statement was created
        assertNotNull(genResult.statement)
        assertEquals(4500_00L, genResult.statement.statementClosingBalanceMinor)

        // Verify transaction transitioned from Unbilled to Billed
        assertEquals(1, genResult.updatedTransactions.size)
        val billedTx = genResult.updatedTransactions.first()
        assertEquals("tx_oct_15", billedTx.id)
        assertTrue(billedTx.isBilled)
        assertEquals(genResult.statement.id, billedTx.statementId)
        assertEquals(TransactionBillingStatus.BILLED, billedTx.billingStatus)
        assertEquals("Billed", billedTx.billingStatusDisplay)
        assertEquals(ReconciliationStatus.VERIFIED, billedTx.reconciliationStatus)
    }

    @Test
    fun test_transactions_created_after_billing_cutoff_remain_unbilled() {
        val card = createTestCard(statementDay = 21)
        val octStmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 10, 21), zoneId)

        // Transaction inside cutoff (21 Oct 18:00)
        val inCycleDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 21), zoneId) + (18 * 3600 * 1000)
        val txInCycle = Transaction(
            id = "tx_in_cycle",
            cardId = card.id,
            description = "Inside Cycle",
            amountMinor = 2000_00L,
            transactionDate = inCycleDate
        )

        // Transaction after cutoff (22 Oct 00:05)
        val nextCycleDate = BillingCycleEngine.toStartOfDayMillis(LocalDate.of(2026, 10, 22), zoneId) + (5 * 60 * 1000)
        val txNextCycle = Transaction(
            id = "tx_next_cycle",
            cardId = card.id,
            description = "After Cutoff",
            amountMinor = 3500_00L,
            transactionDate = nextCycleDate
        )

        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = octStmtDate,
            existingStatements = emptyList(),
            transactions = listOf(txInCycle, txNextCycle)
        )

        // Only txInCycle is billed; txNextCycle remains strictly Unbilled
        assertEquals(1, genResult.updatedTransactions.size)
        assertEquals("tx_in_cycle", genResult.updatedTransactions.first().id)
        assertTrue(genResult.updatedTransactions.first().isBilled)

        // Verify txNextCycle is NOT in updatedTransactions and remains Unbilled
        assertFalse(txNextCycle.isBilled)
        assertEquals(TransactionBillingStatus.UNBILLED, txNextCycle.billingStatus)
    }

    @Test
    fun test_converted_emi_purchase_excluded_from_direct_billing() {
        val card = createTestCard(statementDay = 16)
        val stmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 10, 16), zoneId)

        // Full purchase converted to EMI
        val purchaseTx = Transaction(
            id = "tx_laptop_converted",
            cardId = card.id,
            description = "MacBook Air (Converted to EMI)",
            amountMinor = 90_000_00L,
            transactionDate = stmtDate - (5 * 24 * 3600 * 1000L),
            transactionType = TransactionType.PURCHASE,
            emiId = "emi_macbook_01"
        )

        val emi = CreditCardEmi(
            id = "emi_macbook_01",
            cardId = card.id,
            merchantOrTitle = "MacBook Air",
            originalTransactionId = purchaseTx.id,
            totalPrincipalMinor = 90_000_00L,
            annualInterestRate = 16.0f,
            tenureMonths = 6,
            monthlyInstallmentMinor = 15_700_00L,
            startDate = stmtDate - (30 * 24 * 3600 * 1000L),
            nextDueDate = stmtDate,
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE,
            emiType = EmiType.POST_PURCHASE_CONVERSION
        )

        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = listOf(purchaseTx),
            emis = listOf(emi)
        )

        // Purchase transaction itself must NOT be directly billed (balanceEffect is 0)
        assertTrue(genResult.updatedTransactions.none { it.id == purchaseTx.id })

        // Exactly one monthly installment transaction is generated and billed
        assertEquals(1, genResult.newEmiInstallmentTransactions.size)
        val emiTx = genResult.newEmiInstallmentTransactions.first()
        assertEquals(TransactionType.EMI_INSTALLMENT, emiTx.transactionType)
        assertTrue(emiTx.isBilled)
        assertEquals(genResult.statement.id, emiTx.statementId)
    }

    @Test
    fun test_reopening_statement_preserves_associations_and_allows_corrections() {
        val card = createTestCard(statementDay = 18)
        val stmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 10, 18), zoneId)
        val stmtId = "stmt_bdn_oct"

        val initialStatement = Statement(
            id = stmtId,
            cardId = card.id,
            statementDate = stmtDate,
            statementClosingBalanceMinor = 10_000_00L,
            minimumAmountDueMinor = 500_00L,
            paymentDueDate = stmtDate + (20 * 24 * 3600 * 1000L),
            statementStatus = StatementLifecycleStatus.FINALIZED
        )

        val tx1 = Transaction(
            id = "tx_1",
            cardId = card.id,
            description = "Store 1",
            amountMinor = 10_000_00L,
            transactionDate = stmtDate - (2 * 24 * 3600 * 1000L),
            statementId = stmtId
        )

        val missingTx = Transaction(
            id = "tx_missing",
            cardId = card.id,
            description = "Omitted Store 2",
            amountMinor = 3_000_00L,
            transactionDate = stmtDate - (1 * 24 * 3600 * 1000L),
            statementId = null
        )

        // 1. Reopen statement
        val reopenedStmt = BillingCycleStatementEngine.reopenStatement(initialStatement)
        assertTrue(reopenedStmt.isReopened)
        assertEquals(StatementLifecycleStatus.REOPENED, reopenedStmt.statementStatus)
        assertEquals(10_000_00L, reopenedStmt.originalClosingBalanceMinor)

        // 2. Add missing transaction using TransactionBillingSyncEngine
        val newlyBilledTx = TransactionBillingSyncEngine.linkTransactionToStatement(missingTx, reopenedStmt)
        assertTrue(newlyBilledTx.isBilled)
        assertEquals(stmtId, newlyBilledTx.statementId)
        assertEquals(TransactionBillingStatus.BILLED, newlyBilledTx.billingStatus)

        // 3. Unlink tx1 (revert to Unbilled)
        val unlinkedTx = TransactionBillingSyncEngine.unlinkTransaction(tx1)
        assertFalse(unlinkedTx.isBilled)
        assertNull(unlinkedTx.statementId)
        assertEquals(TransactionBillingStatus.UNBILLED, unlinkedTx.billingStatus)

        // 4. Finalize reopened statement
        val finalizedStmt = BillingCycleStatementEngine.finalizeStatement(reopenedStmt)
        assertFalse(finalizedStmt.isReopened)
        assertEquals(StatementLifecycleStatus.FINALIZED, finalizedStmt.statementStatus)
    }

    @Test
    fun test_idempotent_duplicate_generation_does_not_duplicate_statements_or_transactions() {
        val card = createTestCard(statementDay = 25)
        val stmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 10, 25), zoneId)

        val tx = Transaction(
            id = "tx_sbi_1",
            cardId = card.id,
            description = "Fuel",
            amountMinor = 2500_00L,
            transactionDate = stmtDate - 3600000,
            statementId = null
        )

        // Run 1: First generation
        val result1 = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = stmtDate,
            existingStatements = emptyList(),
            transactions = listOf(tx)
        )
        assertFalse(result1.isDuplicatePrevented)
        val createdStmt = result1.statement
        val billedTx1 = result1.updatedTransactions.first()

        // Run 2: Retry/re-generate same cycle
        val result2 = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = stmtDate,
            existingStatements = listOf(createdStmt),
            transactions = listOf(billedTx1)
        )

        // Verify idempotency: preserves identical canonical statement ID, no new duplicate
        assertTrue(result2.isDuplicatePrevented)
        assertEquals(createdStmt.id, result2.statement.id)
        assertEquals(1, result2.updatedTransactions.size)
        assertEquals(createdStmt.id, result2.updatedTransactions.first().statementId)
        assertEquals(2500_00L, result2.statement.statementClosingBalanceMinor)
    }

    @Test
    fun test_reconcile_card_billing_history_repairs_orphans_and_links_unbilled() {
        val card = createTestCard(id = "card_fed_0628", statementDay = 21)
        val aprStmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 4, 21), zoneId)
        val mayStmtDate = BillingCycleEngine.toEndOfDayMillis(LocalDate.of(2026, 5, 21), zoneId)

        val stmtApr = Statement(
            id = "stmt_fed_apr",
            cardId = card.id,
            statementDate = aprStmtDate,
            statementClosingBalanceMinor = 5000_00L,
            paymentDueDate = aprStmtDate + (20 * 24 * 3600 * 1000L)
        )

        val stmtMay = Statement(
            id = "stmt_fed_may",
            cardId = card.id,
            statementDate = mayStmtDate,
            statementClosingBalanceMinor = 8000_00L,
            paymentDueDate = mayStmtDate + (20 * 24 * 3600 * 1000L)
        )

        // 1. Transaction in April cycle, currently unbilled (statementId = null)
        val txInApr = Transaction(
            id = "tx_apr_unbilled",
            cardId = card.id,
            description = "April Purchase",
            amountMinor = 5000_00L,
            transactionDate = aprStmtDate - (5 * 24 * 3600 * 1000L),
            statementId = null
        )

        // 2. Transaction in May cycle, currently unbilled (statementId = null)
        val txInMay = Transaction(
            id = "tx_may_unbilled",
            cardId = card.id,
            description = "May Purchase",
            amountMinor = 8000_00L,
            transactionDate = mayStmtDate - (3 * 24 * 3600 * 1000L),
            statementId = null
        )

        // 3. Transaction pointing to a deleted / non-existent statement
        val txOrphan = Transaction(
            id = "tx_orphan",
            cardId = card.id,
            description = "Deleted Statement Tx",
            amountMinor = 1200_00L,
            transactionDate = mayStmtDate + (5 * 24 * 3600 * 1000L),
            statementId = "non_existent_statement_id_999"
        )

        val syncResult = TransactionBillingSyncEngine.reconcileCardBillingHistory(
            card = card,
            statements = listOf(stmtApr, stmtMay),
            transactions = listOf(txInApr, txInMay, txOrphan)
        )

        val txMap = syncResult.synchronizedTransactions.associateBy { it.id }

        // April tx linked to April statement
        assertEquals("stmt_fed_apr", txMap["tx_apr_unbilled"]?.statementId)
        assertTrue(txMap["tx_apr_unbilled"]?.isBilled == true)

        // May tx linked to May statement
        assertEquals("stmt_fed_may", txMap["tx_may_unbilled"]?.statementId)
        assertTrue(txMap["tx_may_unbilled"]?.isBilled == true)

        // Orphan tx cleaned up (statementId cleared to null, back to Unbilled)
        assertNull(txMap["tx_orphan"]?.statementId)
        assertFalse(txMap["tx_orphan"]?.isBilled == true)
        assertEquals(TransactionBillingStatus.UNBILLED, txMap["tx_orphan"]?.billingStatus)

        assertEquals(2, syncResult.newlyBilledCount)
        assertEquals(1, syncResult.unlinkedOrphanCount)
    }

    @Test
    fun test_authoritative_status_validation_against_persisted_statements() {
        val validStatements = setOf("stmt_active_1", "stmt_active_2")

        val txBilled = Transaction(
            id = "tx_1",
            cardId = "card_1",
            description = "Valid Billed",
            amountMinor = 100_00L,
            transactionDate = System.currentTimeMillis(),
            statementId = "stmt_active_1"
        )

        val txOrphan = Transaction(
            id = "tx_2",
            cardId = "card_1",
            description = "Ghost Statement",
            amountMinor = 200_00L,
            transactionDate = System.currentTimeMillis(),
            statementId = "stmt_deleted_99"
        )

        val txUnbilled = Transaction(
            id = "tx_3",
            cardId = "card_1",
            description = "Normal Unbilled",
            amountMinor = 300_00L,
            transactionDate = System.currentTimeMillis(),
            statementId = null
        )

        assertEquals(
            TransactionBillingStatus.BILLED,
            TransactionBillingSyncEngine.getAuthoritativeBillingStatus(txBilled, validStatements)
        )
        // Orphan statement ID must resolve to UNBILLED
        assertEquals(
            TransactionBillingStatus.UNBILLED,
            TransactionBillingSyncEngine.getAuthoritativeBillingStatus(txOrphan, validStatements)
        )
        assertEquals(
            TransactionBillingStatus.UNBILLED,
            TransactionBillingSyncEngine.getAuthoritativeBillingStatus(txUnbilled, validStatements)
        )
    }
}
