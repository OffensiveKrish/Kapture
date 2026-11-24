package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Reconciliation
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.StatementLifecycleStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType

enum class DiscrepancyType(val displayName: String) {
    MISSING_TRANSACTION("Missing Eligible Transaction"),
    MISASSIGNED_TRANSACTION("Misassigned Transaction"),
    DUPLICATE_ASSOCIATION("Duplicate Transaction Association"),
    BALANCE_MISMATCH("Closing Balance Discrepancy"),
    UNBILLED_ELIGIBLE("Unbilled Item in Billing Period"),
    PAYMENT_MISALLOCATION("Payment Allocation Issue")
}

data class ReconciliationDiscrepancy(
    val type: DiscrepancyType,
    val description: String,
    val amountMinor: Long,
    val affectedTransaction: Transaction? = null
)

data class StatementReconciliationResult(
    val statement: Statement,
    val card: CreditCard?,
    val billedTransactions: List<Transaction>,
    val missingEligibleTransactions: List<Transaction>,
    val misassignedTransactions: List<Transaction>,
    val paymentsApplied: List<Payment>,
    val calculatedBilledMinor: Long,
    val statementClosingBalanceMinor: Long,
    val balanceDifferenceMinor: Long, // statementClosingBalanceMinor - calculatedBilledMinor
    val totalPaidMinor: Long,
    val remainingDueMinor: Long,
    val discrepancies: List<ReconciliationDiscrepancy>,
    val isBalanced: Boolean,
    val canFinalize: Boolean
)

data class ReconciliationAnalysis(
    val statement: Statement,
    val issuerReportedBalanceMinor: Long,
    val ledgerCalculatedBalanceMinor: Long,
    val differenceMinor: Long, // Reported - Ledger
    val verifiedTransactions: List<Transaction>,
    val unverifiedTransactions: List<Transaction>,
    val paymentsApplied: List<Payment>,
    val isBalanced: Boolean
)

/**
 * Authoritative reconciliation engine for credit card billing statements.
 * Compares selected statement against all eligible transactions, payments, EMIs,
 * identifies missing/misassigned/duplicate items, and recalculates totals.
 */
object ReconciliationEngine {

    /**
     * Legacy analysis method kept for existing screens.
     */
    fun analyzeReconciliation(
        statement: Statement,
        issuerReportedBalanceMinor: Long,
        transactionsInCycle: List<Transaction>,
        paymentsInCycle: List<Payment>
    ): ReconciliationAnalysis {
        var ledgerBalance = 0L

        for (tx in transactionsInCycle) {
            ledgerBalance += tx.balanceEffectMinor
        }

        for (p in paymentsInCycle) {
            if (p.paymentStatus == PaymentStatus.COMPLETED) {
                ledgerBalance -= p.amountMinor
            }
        }

        val difference = issuerReportedBalanceMinor - ledgerBalance
        val verified = transactionsInCycle.filter { it.reconciliationStatus == ReconciliationStatus.VERIFIED }
        val unverified = transactionsInCycle.filter { it.reconciliationStatus != ReconciliationStatus.VERIFIED }

        return ReconciliationAnalysis(
            statement = statement,
            issuerReportedBalanceMinor = issuerReportedBalanceMinor,
            ledgerCalculatedBalanceMinor = ledgerBalance,
            differenceMinor = difference,
            verifiedTransactions = verified,
            unverifiedTransactions = unverified,
            paymentsApplied = paymentsInCycle,
            isBalanced = difference == 0L
        )
    }

    /**
     * Authoritative full statement reconciliation.
     * Evaluates cycle boundaries, detects missing unbilled transactions,
     * misassigned transactions, balance discrepancies, and payment allocations.
     */
    fun reconcileStatement(
        statement: Statement,
        card: CreditCard,
        allTransactions: List<Transaction>,
        allPayments: List<Payment>,
        emis: List<CreditCardEmi> = emptyList(),
        allStatements: List<Statement> = emptyList()
    ): StatementReconciliationResult {
        val cycleStart = BillingCycleStatementEngine.resolveCycleStartTime(card, statement.statementDate)
        val cycleEnd = BillingCycleStatementEngine.resolveStatementCutoffTime(statement.statementDate)

        val cardTransactions = allTransactions.filter { it.cardId == card.id }
        val cardPayments = allPayments.filter { it.cardId == card.id }

        // Billed to this statement
        val billedTxs = cardTransactions.filter { it.statementId == statement.id }

        // Misassigned transactions: linked to this statement but transactionDate is outside cycle window
        val misassignedTxs = billedTxs.filter { tx ->
            if (tx.transactionType == TransactionType.EMI_INSTALLMENT) false
            else {
                val effectiveDate = BillingCycleStatementEngine.getEffectivePostingDate(tx)
                effectiveDate < cycleStart || effectiveDate > cycleEnd
            }
        }

        // Missing eligible transactions: card matches, statementId is null, and effective date is within cycle
        val missingEligibleTxs = cardTransactions.filter { tx ->
            tx.statementId.isNullOrBlank() &&
                    (tx.emiId == null || tx.transactionType == TransactionType.EMI_INSTALLMENT) &&
                    BillingCycleStatementEngine.getEffectivePostingDate(tx) in cycleStart..cycleEnd
        }

        // Duplicate transactions check (same amount, merchant, and timestamp within 5 minutes)
        val duplicates = billedTxs.groupBy { "${it.amountMinor}-${it.merchantName.lowercase()}-${it.transactionDate / 300000}" }
            .filter { it.value.size > 1 }
            .flatMap { it.value }

        // Calculate expected ledger balance
        val txNet = billedTxs.sumOf { it.balanceEffectMinor }
        val previousStatement = allStatements
            .filter { it.cardId == card.id && it.id != statement.id && it.statementDate < statement.statementDate }
            .maxByOrNull { it.statementDate }
        val opening = if (previousStatement == null) card.openingBalanceMinor else 0L
        val calculatedBilledMinor = (txNet + opening).coerceAtLeast(0L)

        val balanceDiff = statement.statementClosingBalanceMinor - calculatedBilledMinor

        // Payment calculation via authoritative BillingCycleStatementEngine
        val paymentSummary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
            statement = statement,
            payments = cardPayments,
            transactions = cardTransactions,
            emis = emis,
            allStatements = if (allStatements.isNotEmpty()) allStatements else listOf(statement)
        )

        // Construct discrepancies list
        val discrepancies = mutableListOf<ReconciliationDiscrepancy>()

        for (missing in missingEligibleTxs) {
            discrepancies.add(
                ReconciliationDiscrepancy(
                    type = DiscrepancyType.MISSING_TRANSACTION,
                    description = "Transaction '${missing.merchantName.ifBlank { missing.description }}' on ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date(missing.transactionDate))} belongs to this billing period but is unbilled.",
                    amountMinor = missing.amountMinor,
                    affectedTransaction = missing
                )
            )
        }

        for (misassigned in misassignedTxs) {
            discrepancies.add(
                ReconciliationDiscrepancy(
                    type = DiscrepancyType.MISASSIGNED_TRANSACTION,
                    description = "Transaction '${misassigned.merchantName.ifBlank { misassigned.description }}' has date outside this statement billing period [${java.text.SimpleDateFormat("dd MMM", java.util.Locale.US).format(java.util.Date(cycleStart))} - ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date(cycleEnd))}].",
                    amountMinor = misassigned.amountMinor,
                    affectedTransaction = misassigned
                )
            )
        }

        if (duplicates.isNotEmpty()) {
            discrepancies.add(
                ReconciliationDiscrepancy(
                    type = DiscrepancyType.DUPLICATE_ASSOCIATION,
                    description = "Detected ${duplicates.size} potentially duplicate transaction records billed to this statement.",
                    amountMinor = duplicates.sumOf { it.amountMinor }
                )
            )
        }

        if (balanceDiff != 0L) {
            discrepancies.add(
                ReconciliationDiscrepancy(
                    type = DiscrepancyType.BALANCE_MISMATCH,
                    description = "Statement closing balance (${statement.statementClosingBalanceMinor / 100}) differs from ledger transactions sum (${calculatedBilledMinor / 100}) by ${(kotlin.math.abs(balanceDiff)) / 100}.",
                    amountMinor = balanceDiff
                )
            )
        }

        val isBalanced = discrepancies.isEmpty() && balanceDiff == 0L
        val canFinalize = discrepancies.none { it.type == DiscrepancyType.DUPLICATE_ASSOCIATION }

        return StatementReconciliationResult(
            statement = statement,
            card = card,
            billedTransactions = billedTxs,
            missingEligibleTransactions = missingEligibleTxs,
            misassignedTransactions = misassignedTxs,
            paymentsApplied = paymentSummary.paymentsApplied,
            calculatedBilledMinor = calculatedBilledMinor,
            statementClosingBalanceMinor = statement.statementClosingBalanceMinor,
            balanceDifferenceMinor = balanceDiff,
            totalPaidMinor = paymentSummary.totalPaidMinor,
            remainingDueMinor = paymentSummary.remainingDueMinor,
            discrepancies = discrepancies,
            isBalanced = isBalanced,
            canFinalize = canFinalize
        )
    }
}
