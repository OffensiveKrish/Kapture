package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.StatementLifecycleStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import java.time.ZoneId
import java.util.Calendar
import java.util.UUID

/**
 * Payment status of a credit card billing statement.
 */
enum class StatementPaymentStatus(val displayName: String) {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially Paid"),
    PAID("Paid")
}

/**
 * Source/authority of a billing statement.
 */
enum class StatementSource(val displayName: String) {
    BANK_CONFIRMED("Bank Confirmed"),
    BBPS_VERIFIED("BBPS Verified"),
    ESTIMATED_LOCAL("Estimated (Local Ledger)"),
    MANUAL_ENTRY("Manual Entry")
}

/**
 * Detailed reconciliation and payment breakdown for a statement.
 */
data class StatementPaymentSummary(
    val statementId: String,
    val paymentStatus: StatementPaymentStatus,
    val totalBilledMinor: Long,
    val totalPaidMinor: Long,
    val remainingDueMinor: Long,
    val minimumDueRemainingMinor: Long,
    val isSettled: Boolean,
    val paymentsApplied: List<Payment>,
    val billedTransactionsCount: Int,
    val billedEmisCount: Int,
    val source: StatementSource
) {
    val status: StatementPaymentStatus get() = paymentStatus
    val isFullySettled: Boolean get() = isSettled
}

/**
 * Result of generating a statement, transferring unbilled transactions, and advancing EMI schedules.
 */
data class StatementGenerationResult(
    val statement: Statement,
    val updatedTransactions: List<Transaction>,
    val newEmiInstallmentTransactions: List<Transaction>,
    val updatedEmis: List<CreditCardEmi>,
    val isDuplicatePrevented: Boolean,
    val summaryNotes: String
) {
    val transferredTransactions: List<Transaction> get() = updatedTransactions
    val newBilledInstallmentTransactions: List<Transaction> get() = newEmiInstallmentTransactions
}

/**
 * Comprehensive Billing-Cycle and Statement Accounting Engine.
 *
 * Enforces strict banking standards:
 * 1. Unbilled classification: Transactions posted strictly after statement cutoff appear as Unbilled.
 * 2. Cutoff adherence: Transactions posted on or before statement cutoff belong to that statement.
 * 3. Transfer on generation: When a statement is generated, eligible unbilled items move into the statement
 *    without creating duplicates.
 * 4. EMI installments: Upcoming EMI installments appear in Unbilled; upon statement generation, only the
 *    monthly installment is billed to the statement (never double-counting the original purchase amount).
 * 5. Payment reconciliation: Tracks Unpaid, Partially Paid, and Paid states using only confirmed payments.
 * 6. Multi-card independence: Each credit card maintains its own independent billing cycle and cutoff rules.
 */
object BillingCycleStatementEngine {

    /**
     * Determines the effective timestamp of a transaction for billing cutoff purposes.
     * Prefers posting date if available, otherwise falls back to transaction date.
     */
    fun getEffectivePostingDate(tx: Transaction): Long {
        return tx.postingDate ?: tx.transactionDate
    }

    /**
     * Resolves the statement cutoff timestamp for a specific statement date.
     * Normalized to the final millisecond of the statement day (23:59:59.999).
     */
    fun resolveStatementCutoffTime(statementDate: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = statementDate
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    /**
     * Resolves the cycle start cutoff time for a billing cycle ending on statementDate.
     * Normalized to 00:00:00.000 of the day following the previous statement date.
     */
    fun resolveCycleStartTime(card: CreditCard, statementDate: Long): Long {
        return BillingCycleEngine.calculateCycleStartDate(card, statementDate)
    }

    /**
     * Resolves the midnight boundary timestamp (00:00:00.000 of the day AFTER statement cutoff date)
     * in the specified timezone.
     * E.g. Statement on 21st Oct -> billing cutoff boundary is 22nd Oct 00:00:00.000.
     */
    fun resolveBillingCutoffBoundary(statementDate: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val localDate = BillingCycleEngine.toLocalDate(statementDate, zoneId)
        val nextDay = localDate.plusDays(1)
        return BillingCycleEngine.toStartOfDayMillis(nextDay, zoneId)
    }

    /**
     * Checks if the automatic statement cutoff has elapsed for [statementDate].
     */
    fun isCutoffElapsed(statementDate: Long, currentTime: Long = System.currentTimeMillis(), zoneId: ZoneId = ZoneId.systemDefault()): Boolean {
        return currentTime >= resolveBillingCutoffBoundary(statementDate, zoneId)
    }

    /**
     * Checks if a transaction date falls within a statement's billing cycle.
     */
    fun isTransactionInBillingCycle(
        card: CreditCard,
        statement: Statement,
        transactionDate: Long
    ): Boolean {
        val cycleStart = resolveCycleStartTime(card, statement.statementDate)
        val cycleEnd = resolveStatementCutoffTime(statement.statementDate)
        return transactionDate in cycleStart..cycleEnd
    }

    /**
     * Finds the matching statement for a transaction based on card and transaction date.
     * Priority:
     * 1. Reopened statement covering this date.
     * 2. Any active statement whose billing cycle window covers this date.
     */
    fun findMatchingStatementForTransaction(
        card: CreditCard,
        transactionDate: Long,
        existingStatements: List<Statement>
    ): Statement? {
        val cardStatements = existingStatements.filter { it.cardId == card.id }
        // 1. Reopened statements get first priority for corrections
        val reopened = cardStatements.firstOrNull { stmt ->
            stmt.isReopened && isTransactionInBillingCycle(card, stmt, transactionDate)
        }
        if (reopened != null) return reopened

        // 2. Active matching cycle
        return cardStatements.firstOrNull { stmt ->
            isTransactionInBillingCycle(card, stmt, transactionDate)
        }
    }

    /**
     * Reopens a statement for corrections, recording original balance and setting status.
     */
    fun reopenStatement(statement: Statement): Statement {
        return statement.copy(
            isReopened = true,
            isSettled = false,
            statementStatus = StatementLifecycleStatus.REOPENED,
            originalClosingBalanceMinor = statement.originalClosingBalanceMinor ?: statement.statementClosingBalanceMinor,
            reopenedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Finalizes a reopened or corrected statement.
     */
    fun finalizeStatement(statement: Statement, isFullyPaid: Boolean = false): Statement {
        return statement.copy(
            isReopened = false,
            isSettled = isFullyPaid,
            statementStatus = if (isFullyPaid) StatementLifecycleStatus.SETTLED else StatementLifecycleStatus.FINALIZED,
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Checks if a transaction is currently billed to a statement.
     */
    fun isTransactionBilled(tx: Transaction): Boolean {
        return !tx.statementId.isNullOrBlank()
    }

    /**
     * Filters transactions that are eligible to be transferred into a statement for [statementCutoffDate].
     *
     * Rules:
     * - Card ID must match.
     * - Must not already be billed to an existing statement (statementId == null).
     * - Effective posting date must be <= statementCutoffDate.
     * - If [previousStatementCutoffDate] is provided, must be > previousStatementCutoffDate (or unlinked carryover).
     */
    fun getEligibleTransactionsForStatement(
        cardId: String,
        statementCutoffDate: Long,
        previousStatementCutoffDate: Long? = null,
        transactions: List<Transaction>
    ): List<Transaction> {
        val cutoffNormalized = resolveStatementCutoffTime(statementCutoffDate)
        val prevCutoff = previousStatementCutoffDate?.let { resolveStatementCutoffTime(it) }

        return transactions.filter { tx ->
            if (tx.cardId != cardId) return@filter false
            if (!tx.statementId.isNullOrBlank()) return@filter false
            // Converted purchases are billed through the EMI installment schedule, not directly
            if (tx.emiId != null && tx.transactionType != TransactionType.EMI_INSTALLMENT) return@filter false

            val effectiveDate = getEffectivePostingDate(tx)
            val isBeforeCutoff = effectiveDate <= cutoffNormalized
            val isAfterPrev = if (prevCutoff != null) effectiveDate > prevCutoff else true

            isBeforeCutoff && isAfterPrev
        }
    }

    fun getEligibleTransactionsForStatement(
        card: CreditCard,
        statementCutoffDate: Long,
        transactions: List<Transaction>
    ): List<Transaction> = getEligibleTransactionsForStatement(card.id, statementCutoffDate, null, transactions)

    /**
     * Finds all unbilled transactions for a card relative to its latest statement date.
     * Includes any unbilled transactions posted after the latest statement cutoff.
     */
    fun getUnbilledTransactionsForCard(
        card: CreditCard,
        transactions: List<Transaction>,
        latestStatementDate: Long?
    ): List<Transaction> {
        val cutoff = latestStatementDate?.let { resolveStatementCutoffTime(it) }

        return transactions.filter { tx ->
            if (tx.cardId != card.id) return@filter false
            if (!tx.statementId.isNullOrBlank()) return@filter false
            // Converted purchases with active emiId are represented via upcoming installments
            if (tx.emiId != null && tx.transactionType != TransactionType.EMI_INSTALLMENT) return@filter false

            if (cutoff != null) {
                getEffectivePostingDate(tx) > cutoff
            } else {
                true
            }
        }
    }

    fun getEligibleUnbilledTransactions(
        card: CreditCard,
        transactions: List<Transaction>,
        latestStatementDate: Long?
    ): List<Transaction> = getUnbilledTransactionsForCard(card, transactions, latestStatementDate)

    /**
     * Calculates the payment status and reconciliation summary for a statement.
     *
     * Only completed and reconciled payments count towards settling the statement.
     */
    /**
     * Calculates the payment status and reconciliation summary for a statement.
     *
     * Only completed and reconciled payments count towards settling the statement.
     */
    fun calculateStatementPaymentSummary(
        statement: Statement,
        payments: List<Payment>,
        transactions: List<Transaction> = emptyList(),
        emis: List<CreditCardEmi> = emptyList(),
        allStatements: List<Statement> = emptyList(),
        currentTime: Long = System.currentTimeMillis()
    ): StatementPaymentSummary {
        val stmts = if (allStatements.isNotEmpty()) allStatements else listOf(statement)
        val reconciliation = reconcileCardPayments(
            cardId = statement.cardId,
            statements = stmts,
            payments = payments,
            transactions = transactions,
            emis = emis,
            currentTime = currentTime
        )
        return reconciliation.statementSummaries[statement.id] ?: calculateSingleStatementPaymentSummaryFallback(statement, payments, transactions)
    }

    private fun calculateSingleStatementPaymentSummaryFallback(
        statement: Statement,
        payments: List<Payment>,
        transactions: List<Transaction>
    ): StatementPaymentSummary {
        val appliedPayments = payments.filter { p ->
            p.paymentStatus == PaymentStatus.COMPLETED &&
                    (p.statementId == statement.id ||
                            (p.cardId == statement.cardId &&
                                    p.statementId.isNullOrBlank() &&
                                    !p.notes.contains("unbilled", ignoreCase = true) &&
                                    p.paymentDate >= statement.statementDate))
        }

        val totalPaidMinor = appliedPayments.sumOf { it.amountMinor }
        val remainingDueMinor = (statement.statementClosingBalanceMinor - totalPaidMinor).coerceAtLeast(0L)

        val paymentStatus = when {
            !statement.isReopened && (remainingDueMinor == 0L && (statement.statementClosingBalanceMinor == 0L || totalPaidMinor > 0L)) -> StatementPaymentStatus.PAID
            totalPaidMinor > 0L -> StatementPaymentStatus.PARTIALLY_PAID
            else -> StatementPaymentStatus.UNPAID
        }

        val minDue = statement.minimumAmountDueMinor
        val minDueRemaining = if (paymentStatus == StatementPaymentStatus.PAID) 0L else (minDue - totalPaidMinor).coerceAtLeast(0L)

        val billedTxs = transactions.filter { it.statementId == statement.id }
        val billedTxsCount = billedTxs.count { it.transactionType != TransactionType.EMI_INSTALLMENT }
        val billedEmisCount = billedTxs.count { it.transactionType == TransactionType.EMI_INSTALLMENT }

        val source = when {
            statement.notes.contains("BBPS", ignoreCase = true) -> StatementSource.BBPS_VERIFIED
            statement.notes.contains("Bank-Confirmed", ignoreCase = true) -> StatementSource.BANK_CONFIRMED
            statement.notes.contains("Manual", ignoreCase = true) -> StatementSource.MANUAL_ENTRY
            else -> StatementSource.ESTIMATED_LOCAL
        }

        return StatementPaymentSummary(
            statementId = statement.id,
            paymentStatus = paymentStatus,
            totalBilledMinor = statement.statementClosingBalanceMinor,
            totalPaidMinor = totalPaidMinor,
            remainingDueMinor = remainingDueMinor,
            minimumDueRemainingMinor = minDueRemaining,
            isSettled = paymentStatus == StatementPaymentStatus.PAID,
            paymentsApplied = appliedPayments,
            billedTransactionsCount = billedTxsCount,
            billedEmisCount = billedEmisCount,
            source = source
        )
    }

    /**
     * Comprehensive reconciliation of payments between billed statements and unbilled spending for a card.
     * Prevents advance payments from incorrectly settling future statements or double counting,
     * while properly reducing unbilled liabilities when payments are made against unbilled balances.
     */
    fun reconcileCardPayments(
        cardId: String,
        statements: List<Statement>,
        payments: List<Payment>,
        transactions: List<Transaction> = emptyList(),
        @Suppress("UNUSED_PARAMETER") emis: List<CreditCardEmi> = emptyList(),
        currentTime: Long = System.currentTimeMillis()
    ): CardPaymentReconciliation {
        val completedPayments = payments.filter { it.cardId == cardId && it.paymentStatus == PaymentStatus.COMPLETED }
        val sortedStatements = statements.filter { it.cardId == cardId }.sortedBy { it.statementDate }

        // Specific statement payments
        val specificPaymentsByStmt = completedPayments.filter { !it.statementId.isNullOrBlank() && it.statementId != "unbilled" }
            .groupBy { it.statementId!! }

        // Explicit unbilled payments
        val explicitUnbilledPayments = completedPayments.filter {
            it.statementId == "unbilled" || (it.statementId.isNullOrBlank() && it.notes.contains("unbilled", ignoreCase = true))
        }

        // General / unallocated payments
        val generalPayments = completedPayments.filter {
            it.statementId.isNullOrBlank() && !it.notes.contains("unbilled", ignoreCase = true)
        }.sortedBy { it.paymentDate }

        var availableGeneralMinor = generalPayments.sumOf { it.amountMinor }
        var totalOverpaymentMinor = 0L

        val stmtSummaries = mutableMapOf<String, StatementPaymentSummary>()
        val latestStatement = sortedStatements.lastOrNull()
        for (stmt in sortedStatements) {
            val isPriorSettledStatement = stmt.isSettled && !stmt.isReopened &&
                    latestStatement != null && latestStatement.id != stmt.id && latestStatement.statementDate > stmt.statementDate

            val specificForStmt = specificPaymentsByStmt[stmt.id] ?: emptyList()
            var paidForStmt = specificForStmt.sumOf { it.amountMinor }
            val appliedList = specificForStmt.toMutableList()

            if (isPriorSettledStatement) {
                // Prior settled statements absorb general payments that were made to settle them
                val priorNeeded = (stmt.statementClosingBalanceMinor - paidForStmt).coerceAtLeast(0L)
                if (priorNeeded > 0L && availableGeneralMinor > 0L) {
                    val take = kotlin.math.min(priorNeeded, availableGeneralMinor)
                    paidForStmt += take
                    availableGeneralMinor -= take
                }
            } else {
                val needed = (stmt.statementClosingBalanceMinor - paidForStmt).coerceAtLeast(0L)
                if (needed > 0L && availableGeneralMinor > 0L) {
                    val takeFromGeneral = kotlin.math.min(needed, availableGeneralMinor)
                    paidForStmt += takeFromGeneral
                    availableGeneralMinor -= takeFromGeneral
                }
            }

            if (paidForStmt > stmt.statementClosingBalanceMinor && !stmt.isSettled) {
                totalOverpaymentMinor += (paidForStmt - stmt.statementClosingBalanceMinor)
            }

            val remainingDue = if (isPriorSettledStatement) 0L else (stmt.statementClosingBalanceMinor - paidForStmt).coerceAtLeast(0L)

            val status = when {
                isPriorSettledStatement -> StatementPaymentStatus.PAID
                !stmt.isReopened && (remainingDue == 0L && (stmt.statementClosingBalanceMinor == 0L || paidForStmt > 0L)) -> StatementPaymentStatus.PAID
                paidForStmt > 0L -> StatementPaymentStatus.PARTIALLY_PAID
                else -> StatementPaymentStatus.UNPAID
            }
            val minDueRem = if (status == StatementPaymentStatus.PAID) 0L else (stmt.minimumAmountDueMinor - paidForStmt).coerceAtLeast(0L)

            val billedTxs = transactions.filter { it.statementId == stmt.id }
            val billedTxsCount = billedTxs.count { it.transactionType != TransactionType.EMI_INSTALLMENT }
            val billedEmisCount = billedTxs.count { it.transactionType == TransactionType.EMI_INSTALLMENT }

            val source = when {
                stmt.notes.contains("BBPS", ignoreCase = true) -> StatementSource.BBPS_VERIFIED
                stmt.notes.contains("Bank-Confirmed", ignoreCase = true) -> StatementSource.BANK_CONFIRMED
                stmt.notes.contains("Manual", ignoreCase = true) -> StatementSource.MANUAL_ENTRY
                else -> StatementSource.ESTIMATED_LOCAL
            }

            stmtSummaries[stmt.id] = StatementPaymentSummary(
                statementId = stmt.id,
                paymentStatus = status,
                totalBilledMinor = stmt.statementClosingBalanceMinor,
                totalPaidMinor = paidForStmt,
                remainingDueMinor = remainingDue,
                minimumDueRemainingMinor = minDueRem,
                isSettled = isPriorSettledStatement || (status == StatementPaymentStatus.PAID && !stmt.isReopened),
                paymentsApplied = appliedList,
                billedTransactionsCount = billedTxsCount,
                billedEmisCount = billedEmisCount,
                source = source
            )
        }

        // Advance payments applied to unbilled spending:
        // Only payments eligible for the current cycle:
        // 1. Explicit unbilled payments
        // 2. Overpayments on existing statements
        // 3. Unallocated general payments made on or after the latest statement date (or if no statements, excess general payments)
        val unbilledAdvanceGeneral = if (sortedStatements.isNotEmpty()) {
            val latestStatementDate = sortedStatements.last().statementDate
            val eligibleCurrentCycleGeneral = generalPayments.filter { it.paymentDate >= latestStatementDate }.sumOf { it.amountMinor }
            kotlin.math.min(availableGeneralMinor, eligibleCurrentCycleGeneral)
        } else {
            availableGeneralMinor
        }
        val advancePaymentsForUnbilled = explicitUnbilledPayments.sumOf { it.amountMinor } + unbilledAdvanceGeneral + totalOverpaymentMinor
        val totalBilledOutstanding = stmtSummaries.values.sumOf { it.remainingDueMinor }

        // Overdue calculation:
        // Portion of billed payment obligations remaining unpaid after applicable due date.
        // Overdue is strictly a subset of billed outstanding (O ⊆ B).
        val totalOverdue = sortedStatements.sumOf { stmt ->
            val summary = stmtSummaries[stmt.id]
            val remaining = summary?.remainingDueMinor ?: 0L
            if (BillingCycleEngine.isStatementOverdue(stmt.paymentDueDate, currentTime) && remaining > 0L) {
                remaining
            } else {
                0L
            }
        }

        return CardPaymentReconciliation(
            statementSummaries = stmtSummaries,
            unbilledAdvancePaymentsMinor = advancePaymentsForUnbilled,
            totalBilledOutstandingMinor = totalBilledOutstanding,
            totalOverdueMinor = totalOverdue
        )
    }

    data class CardPaymentReconciliation(
        val statementSummaries: Map<String, StatementPaymentSummary>,
        val unbilledAdvancePaymentsMinor: Long,
        val totalBilledOutstandingMinor: Long,
        val totalOverdueMinor: Long = 0L,
        val advanceCreditBalanceMinor: Long = 0L
    )

    /**
     * Generates a statement for a card, transfers eligible unbilled transactions into the statement,
     * bills applicable EMI installments, and prevents duplicate statements.
     */
    fun generateStatementForCard(
        card: CreditCard,
        statementDate: Long,
        existingStatements: List<Statement> = emptyList(),
        transactions: List<Transaction> = emptyList(),
        emis: List<CreditCardEmi> = emptyList(),
        overrideClosingBalanceMinor: Long? = null,
        overrideMinDueMinor: Long? = null,
        overrideDueDate: Long? = null,
        isBankConfirmed: Boolean = false,
        sourceLabel: String = "Estimated (Local Ledger)"
    ): StatementGenerationResult {
        val cutoffTime = resolveStatementCutoffTime(statementDate)

        // Duplicate prevention: check if statement already exists within 15 days of this statement cutoff
        val duplicateStatement = existingStatements.firstOrNull { stmt ->
            stmt.cardId == card.id &&
                    kotlin.math.abs(stmt.statementDate - statementDate) < (15L * 24 * 60 * 60 * 1000L)
        }

        val targetStatementId = duplicateStatement?.id ?: UUID.randomUUID().toString()
        val previousStatement = existingStatements
            .filter { it.cardId == card.id && it.id != targetStatementId && it.statementDate < statementDate }
            .maxByOrNull { it.statementDate }

        // 1. Existing linked transactions (for updates/corrections) + eligible unbilled transactions
        val existingLinkedTxs = transactions.filter {
            it.cardId == card.id && it.statementId == targetStatementId && it.transactionType != TransactionType.EMI_INSTALLMENT
        }

        val eligibleTxs = getEligibleTransactionsForStatement(
            cardId = card.id,
            statementCutoffDate = statementDate,
            previousStatementCutoffDate = previousStatement?.statementDate,
            transactions = transactions
        )

        val allCycleTxs = (existingLinkedTxs + eligibleTxs).distinctBy { it.id }

        val updatedTransactions = allCycleTxs.map { tx ->
            tx.copy(
                statementId = targetStatementId,
                reconciliationStatus = ReconciliationStatus.VERIFIED,
                updatedAt = System.currentTimeMillis()
            )
        }

        // 2. Process Active EMIs: bill only monthly installment, avoiding duplicates if already billed
        val existingBilledEmis = transactions.filter {
            it.cardId == card.id && it.statementId == targetStatementId && it.transactionType == TransactionType.EMI_INSTALLMENT
        }
        val newEmiInstallmentTransactions = mutableListOf<Transaction>()
        val updatedEmis = mutableListOf<CreditCardEmi>()

        val allBilledEmisForCard = transactions.filter {
            it.cardId == card.id && !it.statementId.isNullOrBlank() && it.transactionType == TransactionType.EMI_INSTALLMENT
        }

        val activeEmis = emis.filter {
            it.cardId == card.id && it.status == EmiStatus.ACTIVE
        }

        for (emi in activeEmis) {
            val alreadyBilledOnTarget = existingBilledEmis.any { it.emiId == emi.id }
            if (alreadyBilledOnTarget) continue

            // Count how many installments have already been billed to other statements
            val billedCountForEmi = allBilledEmisForCard.count { it.emiId == emi.id && it.statementId != targetStatementId }
            if (billedCountForEmi >= emi.tenureMonths) continue

            val nextInstallmentNumber = billedCountForEmi + 1
            val schedule = EmiAmortizationEngine.generateAmortizationSchedule(emi)
            val installmentAmount = if (nextInstallmentNumber <= schedule.size) {
                schedule[nextInstallmentNumber - 1].totalInstallmentMinor
            } else {
                emi.monthlyInstallmentMinor
            }

            val installmentTx = Transaction(
                id = UUID.randomUUID().toString(),
                cardId = card.id,
                description = "EMI Installment (${nextInstallmentNumber}/${emi.tenureMonths}): ${emi.merchantOrTitle}",
                merchantName = emi.merchantOrTitle,
                amountMinor = installmentAmount,
                currencyCode = card.currencyCode,
                transactionDate = cutoffTime,
                postingDate = cutoffTime,
                transactionType = TransactionType.EMI_INSTALLMENT,
                categoryId = "cat_shopping",
                statementId = targetStatementId,
                emiId = emi.id,
                notes = "Installment #$nextInstallmentNumber of ${emi.tenureMonths} automatically billed to statement.",
                reconciliationStatus = ReconciliationStatus.VERIFIED,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            newEmiInstallmentTransactions.add(installmentTx)

            // When billed on a statement, advance the EMI schedule count by 1 (up to tenure)
            // Note: emi.status remains ACTIVE until payments verify settlement
            val nextDueCal = Calendar.getInstance().apply {
                timeInMillis = if (emi.nextDueDate <= cutoffTime) cutoffTime else emi.nextDueDate
                add(Calendar.MONTH, 1)
            }

            val updatedEmi = emi.copy(
                installmentsPaid = (emi.installmentsPaid + 1).coerceAtMost(emi.tenureMonths),
                nextDueDate = nextDueCal.timeInMillis,
                updatedAt = System.currentTimeMillis()
            )
            updatedEmis.add(updatedEmi)
        }

        // 3. Compute Closing Balance and Min Due
        val calculatedBilledMinor = if (overrideClosingBalanceMinor != null) {
            overrideClosingBalanceMinor
        } else {
            val txNet = allCycleTxs.sumOf { it.balanceEffectMinor }
            val existingEmiNet = existingBilledEmis.sumOf { it.amountMinor }
            val newEmiNet = newEmiInstallmentTransactions.sumOf { it.amountMinor }
            val opening = if (previousStatement == null) card.openingBalanceMinor else 0L
            (txNet + existingEmiNet + newEmiNet + opening).coerceAtLeast(0L)
        }

        val calculatedDueDate = overrideDueDate ?: (duplicateStatement?.paymentDueDate ?: BillingCycleEngine.calculatePaymentDueDate(card, statementDate))
        val calculatedMinDue = overrideMinDueMinor ?: when {
            calculatedBilledMinor <= 50000L -> calculatedBilledMinor // Below ₹500, full amount is min due
            else -> ((calculatedBilledMinor * 0.05).toLong()).coerceAtLeast(50000L).coerceAtMost(calculatedBilledMinor)
        }

        val origClosingBalance = if (duplicateStatement == null) {
            calculatedBilledMinor
        } else {
            duplicateStatement.originalClosingBalanceMinor ?: duplicateStatement.statementClosingBalanceMinor
        }

        val noteText = buildString {
            if (isBankConfirmed) {
                append("[Bank-Confirmed] ")
            } else {
                append("[$sourceLabel] ")
            }
            append("${updatedTransactions.size} transactions & ${(existingBilledEmis.size + newEmiInstallmentTransactions.size)} EMI installments billed.")
            if (duplicateStatement != null) {
                append(" (Updated existing statement record)")
            }
        }.trim()

        val isReopened = if (sourceLabel == "Automated Cutoff") false else (duplicateStatement?.isReopened ?: false)
        val status = if (isReopened) {
            StatementLifecycleStatus.REOPENED
        } else if (duplicateStatement?.isSettled == true && calculatedBilledMinor == duplicateStatement.statementClosingBalanceMinor) {
            StatementLifecycleStatus.SETTLED
        } else {
            StatementLifecycleStatus.FINALIZED
        }

        val statement = Statement(
            id = targetStatementId,
            cardId = card.id,
            statementDate = duplicateStatement?.statementDate ?: statementDate,
            statementClosingBalanceMinor = calculatedBilledMinor,
            minimumAmountDueMinor = calculatedMinDue,
            paymentDueDate = calculatedDueDate,
            isSettled = if (isReopened) false else (duplicateStatement?.isSettled ?: false),
            isReconciled = isBankConfirmed || (duplicateStatement?.isReconciled ?: false),
            isReopened = isReopened,
            originalClosingBalanceMinor = origClosingBalance,
            statementStatus = status,
            reopenedAt = duplicateStatement?.reopenedAt,
            notes = noteText,
            createdAt = duplicateStatement?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        return StatementGenerationResult(
            statement = statement,
            updatedTransactions = updatedTransactions,
            newEmiInstallmentTransactions = newEmiInstallmentTransactions,
            updatedEmis = updatedEmis,
            isDuplicatePrevented = duplicateStatement != null,
            summaryNotes = noteText
        )
    }

    /**
     * Alias for [generateStatementForCard] with default arguments.
     */
    fun generateStatement(
        card: CreditCard,
        statementDate: Long,
        existingStatements: List<Statement> = emptyList(),
        transactions: List<Transaction> = emptyList(),
        emis: List<CreditCardEmi> = emptyList()
    ): StatementGenerationResult = generateStatementForCard(
        card = card,
        statementDate = statementDate,
        existingStatements = existingStatements,
        transactions = transactions,
        emis = emis
    )
}
