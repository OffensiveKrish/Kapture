package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionBillingStatus
import com.creditcardmanager.app.domain.model.TransactionType

data class CardBillingSyncResult(
    val cardId: String,
    val synchronizedTransactions: List<Transaction>,
    val synchronizedStatements: List<Statement>,
    val newlyBilledCount: Int,
    val unlinkedOrphanCount: Int
)

/**
 * Authoritative service for synchronizing transaction billing statuses across statements and cycles.
 * Enforces single canonical billing per transaction, prevents duplicate billing,
 * and maintains atomic consistency between statements and transaction records.
 */
object TransactionBillingSyncEngine {

    /**
     * Resolves the authoritative billing status of a transaction against existing statement IDs.
     */
    fun getAuthoritativeBillingStatus(
        tx: Transaction,
        validStatementIds: Set<String>
    ): TransactionBillingStatus {
        if (tx.statementId.isNullOrBlank()) {
            return if (tx.notes.contains("Pending", ignoreCase = true) || tx.notes.contains("Processing", ignoreCase = true)) {
                TransactionBillingStatus.PENDING
            } else {
                TransactionBillingStatus.UNBILLED
            }
        }

        // If statementId is present, verify that the statement actually exists to prevent orphan billed states
        return if (validStatementIds.contains(tx.statementId)) {
            TransactionBillingStatus.BILLED
        } else {
            TransactionBillingStatus.UNBILLED
        }
    }

    /**
     * Identifies eligible transactions that belong to a statement cycle ending on [statementCutoffDate].
     *
     * Rules:
     * - Must belong to [cardId].
     * - Transactions already linked to a DIFFERENT valid statement are excluded (prevent double-billing).
     * - Direct converted purchase transactions with an active EMI plan are excluded (billed via installments).
     * - Effective posting date must be <= statementCutoffDate.
     * - If [previousStatementCutoffDate] is provided, effective posting date must be > previousStatementCutoffDate.
     */
    fun getEligibleTransactionsForStatement(
        cardId: String,
        statementCutoffDate: Long,
        previousStatementCutoffDate: Long? = null,
        targetStatementId: String? = null,
        transactions: List<Transaction>
    ): List<Transaction> {
        val cutoffNormalized = BillingCycleStatementEngine.resolveStatementCutoffTime(statementCutoffDate)
        val prevCutoffNormalized = previousStatementCutoffDate?.let {
            BillingCycleStatementEngine.resolveStatementCutoffTime(it)
        }

        return transactions.filter { tx ->
            if (tx.cardId != cardId) return@filter false

            // Converted purchases are billed through the EMI installment schedule, not directly
            if (tx.emiId != null && tx.transactionType != TransactionType.EMI_INSTALLMENT) return@filter false

            // Prevent double-billing: if already billed to another statement, exclude
            if (!tx.statementId.isNullOrBlank() && tx.statementId != targetStatementId) return@filter false

            val effectiveDate = BillingCycleStatementEngine.getEffectivePostingDate(tx)
            val isBeforeOrAtCutoff = effectiveDate <= cutoffNormalized
            val isAfterPrevCutoff = if (prevCutoffNormalized != null) effectiveDate > prevCutoffNormalized else true

            isBeforeOrAtCutoff && isAfterPrevCutoff
        }
    }

    /**
     * Synchronizes transactions for a specific statement.
     * Marks all eligible transactions as BILLED with statementId, and returns updated transactions.
     */
    fun syncTransactionsForStatement(
        card: CreditCard,
        statement: Statement,
        allStatements: List<Statement>,
        allTransactions: List<Transaction>
    ): List<Transaction> {
        val prevStmt = allStatements
            .filter { it.cardId == card.id && it.id != statement.id && it.statementDate < statement.statementDate }
            .maxByOrNull { it.statementDate }

        val eligible = getEligibleTransactionsForStatement(
            cardId = card.id,
            statementCutoffDate = statement.statementDate,
            previousStatementCutoffDate = prevStmt?.statementDate,
            targetStatementId = statement.id,
            transactions = allTransactions
        )

        return eligible.map { tx ->
            tx.copy(
                statementId = statement.id,
                reconciliationStatus = ReconciliationStatus.VERIFIED,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    /**
     * Unlinks all transactions from a statement, returning them to UNBILLED status.
     */
    fun unlinkTransactionsForStatement(
        statementId: String,
        transactions: List<Transaction>
    ): List<Transaction> {
        return transactions
            .filter { it.statementId == statementId }
            .map { tx ->
                tx.copy(
                    statementId = null,
                    reconciliationStatus = ReconciliationStatus.UNVERIFIED,
                    updatedAt = System.currentTimeMillis()
                )
            }
    }

    /**
     * Links a specific transaction to a statement, transitioning it from UNBILLED to BILLED.
     */
    fun linkTransactionToStatement(
        tx: Transaction,
        statement: Statement
    ): Transaction {
        require(tx.cardId == statement.cardId) { "Transaction card ID (${tx.cardId}) does not match statement card ID (${statement.cardId})" }
        return tx.copy(
            statementId = statement.id,
            reconciliationStatus = ReconciliationStatus.VERIFIED,
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Removes a specific transaction from a statement, transitioning it back to UNBILLED.
     */
    fun unlinkTransaction(tx: Transaction): Transaction {
        return tx.copy(
            statementId = null,
            reconciliationStatus = ReconciliationStatus.UNVERIFIED,
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Fully reconciles all transactions and statements for a card.
     * - Cleans up orphan statementIds (pointing to non-existent statements).
     * - Chronologically associates unbilled transactions into the correct statement cycles.
     * - Prevents double-billing across statements.
     */
    fun reconcileCardBillingHistory(
        card: CreditCard,
        statements: List<Statement>,
        transactions: List<Transaction>
    ): CardBillingSyncResult {
        val cardStatements = statements.filter { it.cardId == card.id }.sortedBy { it.statementDate }
        val validStatementIds = cardStatements.map { it.id }.toSet()
        val cardTxs = transactions.filter { it.cardId == card.id }

        var newlyBilled = 0
        var unlinkedOrphans = 0

        val txMap = cardTxs.associateBy { it.id }.toMutableMap()

        // 1. Clean up orphan statement associations
        for ((id, tx) in txMap) {
            if (!tx.statementId.isNullOrBlank() && tx.statementId !in validStatementIds) {
                txMap[id] = tx.copy(
                    statementId = null,
                    reconciliationStatus = ReconciliationStatus.UNVERIFIED,
                    updatedAt = System.currentTimeMillis()
                )
                unlinkedOrphans++
            }
        }

        // 2. Iterate statements chronologically and link eligible transactions
        for (i in cardStatements.indices) {
            val stmt = cardStatements[i]
            val prevStmt = if (i > 0) cardStatements[i - 1] else null

            val currentTxs = txMap.values.toList()
            val eligible = getEligibleTransactionsForStatement(
                cardId = card.id,
                statementCutoffDate = stmt.statementDate,
                previousStatementCutoffDate = prevStmt?.statementDate,
                targetStatementId = stmt.id,
                transactions = currentTxs
            )

            for (tx in eligible) {
                if (tx.statementId != stmt.id) {
                    txMap[tx.id] = tx.copy(
                        statementId = stmt.id,
                        reconciliationStatus = ReconciliationStatus.VERIFIED,
                        updatedAt = System.currentTimeMillis()
                    )
                    newlyBilled++
                }
            }
        }

        return CardBillingSyncResult(
            cardId = card.id,
            synchronizedTransactions = txMap.values.toList(),
            synchronizedStatements = cardStatements,
            newlyBilledCount = newlyBilled,
            unlinkedOrphanCount = unlinkedOrphans
        )
    }
}
