package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType

/**
 * Transparent, deterministic financial calculation engine.
 * All computations use exact integer arithmetic in minor currency units (paise/cents).
 */
object FinancialCalculationEngine {

    /**
     * Calculates the estimated current outstanding balance for a card based on:
     * Opening balance + all transactions (expenses positive, credits/refunds negative) - completed payments.
     */
    fun calculateEstimatedCurrentBalance(
        card: CreditCard,
        transactions: List<Transaction>,
        payments: List<Payment>
    ): Long {
        var balance = card.openingBalanceMinor

        // Add net transaction balance effects
        for (tx in transactions) {
            balance += tx.balanceEffectMinor
        }

        // Subtract completed payments
        for (payment in payments) {
            if (payment.paymentStatus == PaymentStatus.COMPLETED) {
                balance -= payment.amountMinor
            }
        }

        return balance
    }

    /**
     * Calculates available credit:
     * Credit Limit - Estimated Outstanding Balance.
     * Can be negative if card is over-limit.
     */
    fun calculateAvailableCredit(creditLimitMinor: Long, currentBalanceMinor: Long): Long {
        return creditLimitMinor - currentBalanceMinor
    }

    /**
     * Calculates credit utilization percentage:
     * (Current Outstanding Balance / Credit Limit) * 100.
     * Prevents division by zero.
     */
    fun calculateUtilizationPercentage(currentBalanceMinor: Long, creditLimitMinor: Long): Float {
        if (creditLimitMinor <= 0L) return 0f
        if (currentBalanceMinor <= 0L) return 0f
        val utilization = (currentBalanceMinor.toDouble() / creditLimitMinor.toDouble()) * 100.0
        return utilization.toFloat().coerceAtLeast(0f)
    }

    /**
     * Calculates unbilled transactions total:
     * All non-credit expenses posted strictly after the statement cutoff date, or without a linked statement,
     * plus upcoming unbilled EMI installments for active loans.
     */
    data class UnbilledSpendingResult(
        val unbilledSpendingMinor: Long,
        val advanceCreditBalanceMinor: Long,
        val netUnbilledPurchasesMinor: Long,
        val unbilledDebitsMinor: Long,
        val applicableCreditsMinor: Long,
        val activeEmiCommitmentMinor: Long
    )

    /**
     * Calculates net unbilled spending and excess advance credit for the current cycle:
     * U = Unbilled debits - Applicable credits + Upcoming unbilled EMI monthly commitment.
     * Subtracts eligible refunds, credits, and advance repayments allocated to this balance.
     * If an advance payment exceeds existing dues, tracks the excess as an advance credit balance
     * rather than treating it as negative spending (guaranteeing U >= 0).
     */
    fun calculateUnbilledSpendingAndCredit(
        transactions: List<Transaction>,
        latestStatementDate: Long?,
        activeEmis: List<com.creditcardmanager.app.domain.model.CreditCardEmi> = emptyList(),
        advancePaymentsMinor: Long = 0L,
        openingBalanceMinor: Long = 0L
    ): UnbilledSpendingResult {
        val cutoff = latestStatementDate?.let { BillingCycleStatementEngine.resolveStatementCutoffTime(it) }
        var unbilledDebits = openingBalanceMinor.coerceAtLeast(0L)
        var applicableCredits = 0L
        val countedEmiIds = mutableSetOf<String>()

        for (tx in transactions) {
            val effectiveDate = BillingCycleStatementEngine.getEffectivePostingDate(tx)
            val isUnbilled = if (cutoff != null) {
                effectiveDate > cutoff && tx.statementId.isNullOrBlank()
            } else {
                tx.statementId.isNullOrBlank()
            }
            if (isUnbilled) {
                if (tx.balanceEffectMinor > 0L) {
                    unbilledDebits += tx.balanceEffectMinor
                } else if (tx.balanceEffectMinor < 0L) {
                    applicableCredits += (-tx.balanceEffectMinor)
                }
                if (tx.transactionType == TransactionType.EMI_INSTALLMENT && tx.emiId != null) {
                    countedEmiIds.add(tx.emiId)
                }
            }
        }

        // Active EMIs: Monthly commitment tracked for upcoming cycle information
        val activeEmiCommitment = activeEmis
            .filter { it.status == com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE && it.installmentsPaid < it.tenureMonths && !countedEmiIds.contains(it.id) }
            .sumOf { it.monthlyInstallmentMinor }

        // Net current cycle spending before repayments:
        // U = Eligible posted debits not yet included in a statement - Applicable credits.
        // Financed EMI principal is tracked separately to prevent double-counting.
        val netGrossCycle = (unbilledDebits - applicableCredits) + activeEmiCommitment

        val (unbilledSpending, advanceCredit) = if (netGrossCycle >= 0L) {
            if (advancePaymentsMinor <= netGrossCycle) {
                Pair(netGrossCycle - advancePaymentsMinor, 0L)
            } else {
                // Advance payment exceeds existing dues: track excess as advance credit balance
                // rather than treating it as negative spending (U >= 0).
                Pair(0L, advancePaymentsMinor - netGrossCycle)
            }
        } else {
            // Net credits exceed debits: unbilled spending is 0, credit adds to advance credit balance
            Pair(0L, advancePaymentsMinor + (-netGrossCycle))
        }

        val netPurchasesOnly = ((unbilledDebits - applicableCredits) - advancePaymentsMinor).coerceAtLeast(0L)

        return UnbilledSpendingResult(
            unbilledSpendingMinor = unbilledSpending,
            advanceCreditBalanceMinor = advanceCredit,
            netUnbilledPurchasesMinor = netPurchasesOnly,
            unbilledDebitsMinor = unbilledDebits,
            applicableCreditsMinor = applicableCredits,
            activeEmiCommitmentMinor = activeEmiCommitment
        )
    }

    /**
     * Calculates unbilled transactions total:
     * All non-credit expenses posted strictly after the statement cutoff date, or without a linked statement,
     * plus upcoming unbilled EMI installments for active loans, minus any advance payments applied against unbilled spending.
     */
    fun calculateUnbilledTransactions(
        transactions: List<Transaction>,
        latestStatementDate: Long?,
        activeEmis: List<com.creditcardmanager.app.domain.model.CreditCardEmi> = emptyList(),
        advancePaymentsMinor: Long = 0L,
        openingBalanceMinor: Long = 0L
    ): Long {
        return calculateUnbilledSpendingAndCredit(
            transactions,
            latestStatementDate,
            activeEmis,
            advancePaymentsMinor,
            openingBalanceMinor
        ).unbilledSpendingMinor
    }

    /**
     * Calculates remaining amount payable on a statement after applying completed payments.
     */
    fun calculateRemainingStatementBalance(
        statement: Statement,
        paymentsForStatement: List<Payment>
    ): Long {
        if (statement.isSettled) return 0L

        var paidSoFar = 0L
        for (p in paymentsForStatement) {
            if (p.paymentStatus == PaymentStatus.COMPLETED) {
                paidSoFar += p.amountMinor
            }
        }
        val remaining = statement.statementClosingBalanceMinor - paidSoFar
        return remaining.coerceAtLeast(0L)
    }

    /**
     * Calculates complete balance and billing cycle details for a single card.
     */
    fun buildCardBalanceInfo(
        card: CreditCard,
        transactions: List<Transaction>,
        payments: List<Payment>,
        statements: List<Statement>,
        emis: List<com.creditcardmanager.app.domain.model.CreditCardEmi> = emptyList(),
        currentTime: Long = System.currentTimeMillis()
    ): CardBalanceInfo {
        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = statements,
            payments = payments,
            transactions = transactions,
            emis = emis,
            currentTime = currentTime
        )

        val latestStatement = statements.maxByOrNull { it.statementDate }

        // Active EMIs block credit limit by their remaining unbilled principal
        val activeEmis = emis.filter { it.status == com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE }
        val remainingEmiPrincipal = activeEmis.sumOf { it.remainingPrincipalMinor }
        val monthlyEmiCommitment = activeEmis.sumOf { it.monthlyInstallmentMinor }

        val unbilledResult = calculateUnbilledSpendingAndCredit(
            transactions = transactions,
            latestStatementDate = latestStatement?.statementDate,
            activeEmis = activeEmis,
            advancePaymentsMinor = reconciliation.unbilledAdvancePaymentsMinor,
            openingBalanceMinor = if (statements.isEmpty()) card.openingBalanceMinor else 0L
        )

        val unbilledMinor = unbilledResult.unbilledSpendingMinor
        val advanceCreditMinor = unbilledResult.advanceCreditBalanceMinor

        val stmtSummary = latestStatement?.let { reconciliation.statementSummaries[it.id] }

        // Billed statement balance reflects the remaining unpaid obligation due across active statements (B)
        val billedStatementBalance = reconciliation.totalBilledOutstandingMinor
        val remainingStatementPayable = stmtSummary?.remainingDueMinor ?: 0L
        val overdueBalance = reconciliation.totalOverdueMinor

        // Ground-truth current balance:
        // When statements exist, ledger balance = unpaid billed statements + unbilled spending - advance credit balance.
        // Accounting formula: Total Card Outstanding = Billed Statement Balance + Unbilled Cycle Purchases + Separately Tracked Financed EMI Principal - Advance Credit.
        // When no statements exist, use net transaction ledger balance + remaining EMI principal.
        val currentBalanceMinor = if (statements.isNotEmpty()) {
            (billedStatementBalance + unbilledResult.netUnbilledPurchasesMinor - advanceCreditMinor).coerceAtLeast(0L)
        } else {
            calculateEstimatedCurrentBalance(card, transactions, payments).coerceAtLeast(0L)
        }

        // Available credit = Bank Credit Limit - Total Utilized Credit (Billed + Unbilled Purchases + Remaining EMI Principal) + Advance Credit Balance
        // Advance payments increase available credit limit (subject to bank rules).
        // Note: remainingEmiPrincipal already encompasses future EMI installments, so we use netUnbilledPurchasesMinor
        // to prevent double counting the EMI monthly installment against available credit.
        val totalGrossUtilizedMinor = if (statements.isNotEmpty()) {
            billedStatementBalance + (unbilledResult.unbilledDebitsMinor - unbilledResult.applicableCreditsMinor).coerceAtLeast(0L) + remainingEmiPrincipal
        } else {
            // Financed EMI principal is tracked via remainingEmiPrincipal; exclude EMI installments to prevent double-counting
            val grossDebits = transactions.filter { it.balanceEffectMinor > 0L && it.transactionType != TransactionType.EMI_INSTALLMENT }.sumOf { it.balanceEffectMinor } + card.openingBalanceMinor
            val totalRefunds = transactions.filter { it.balanceEffectMinor < 0L }.sumOf { -it.balanceEffectMinor }
            (grossDebits - totalRefunds).coerceAtLeast(0L) + remainingEmiPrincipal
        }

        val totalPaymentsForLimitMinor = if (statements.isNotEmpty()) {
            reconciliation.unbilledAdvancePaymentsMinor
        } else {
            payments.filter { it.paymentStatus == PaymentStatus.COMPLETED }.sumOf { it.amountMinor }
        }

        val netDebtMinor = totalGrossUtilizedMinor - totalPaymentsForLimitMinor

        val availableCreditMinor = if (netDebtMinor < 0L) {
            card.creditLimitMinor + (-netDebtMinor)
        } else {
            (card.creditLimitMinor - netDebtMinor).coerceAtLeast(0L)
        }

        // Total Utilized Credit counted against limit:
        val usedCreditMinor = if (netDebtMinor > 0L) netDebtMinor else 0L
        val totalCardSpending = usedCreditMinor
        val utilization = calculateUtilizationPercentage(usedCreditMinor, card.creditLimitMinor)

        val completedPaymentsMinor = payments.filter { it.paymentStatus == PaymentStatus.COMPLETED }.sumOf { it.amountMinor }
        val pendingPaymentsMinor = payments.filter { it.paymentStatus == PaymentStatus.PENDING }.sumOf { it.amountMinor }

        val calNow = java.util.Calendar.getInstance().apply { timeInMillis = currentTime }
        val currentYear = calNow.get(java.util.Calendar.YEAR)
        val currentMonth = calNow.get(java.util.Calendar.MONTH)
        val pCal = java.util.Calendar.getInstance()
        val currentMonthPaymentsMinor = payments.filter { p ->
            p.paymentStatus == PaymentStatus.COMPLETED && run {
                pCal.timeInMillis = p.paymentDate
                pCal.get(java.util.Calendar.YEAR) == currentYear && pCal.get(java.util.Calendar.MONTH) == currentMonth
            }
        }.sumOf { it.amountMinor }

        val cycleInfo = BillingCycleEngine.computeBillingCycleInfo(
            card = card,
            statements = statements,
            statementSummaries = reconciliation.statementSummaries,
            currentTime = currentTime,
            unbilledTransactionsMinor = unbilledMinor,
            billedStatementBalanceMinor = billedStatementBalance
        )

        val feeWaiver = FeeWaiverEngine.calculateWaiverProgress(card, transactions, currentTime)

        // Lifetime Ledger Accounting & Historical Cycle Reconciliation:
        val debitTxs = transactions.filter { it.balanceEffectMinor > 0L }
        val refundTxs = transactions.filter { it.balanceEffectMinor < 0L }
        val txDebitsMinor = debitTxs.sumOf { it.balanceEffectMinor }
        val totalRefundsMinor = refundTxs.sumOf { -it.balanceEffectMinor }

        // Standalone statement debits (for statements where individual transactions were not imported)
        val standaloneStatementDebits = statements.sumOf { stmt ->
            val billedInTxs = transactions.filter { it.statementId == stmt.id }.sumOf { it.balanceEffectMinor }
            (stmt.statementClosingBalanceMinor - billedInTxs).coerceAtLeast(0L)
        }

        val lifetimeGrossChargesMinor = txDebitsMinor + card.openingBalanceMinor + standaloneStatementDebits
        val completedPayments = payments.filter { it.paymentStatus == PaymentStatus.COMPLETED }
        val lifetimeRepaymentsMinor = completedPayments.sumOf { it.amountMinor }

        // Mathematical invariant:
        // Lifetime Gross Charges = Prior Settled Cycles + Lifetime Repayments + Lifetime Refunds + Net Current Outstanding (or - Advance Credit)
        val priorSettledCyclesMinor = (lifetimeGrossChargesMinor + advanceCreditMinor - (lifetimeRepaymentsMinor + totalRefundsMinor + currentBalanceMinor)).coerceAtLeast(0L)

        return CardBalanceInfo(
            card = card,
            creditLimitMinor = card.creditLimitMinor,
            estimatedCurrentBalanceMinor = currentBalanceMinor,
            availableCreditMinor = availableCreditMinor,
            creditUtilizationPercentage = utilization,
            billedStatementBalanceMinor = billedStatementBalance,
            unbilledTransactionsMinor = unbilledMinor,
            remainingStatementPayableMinor = remainingStatementPayable,
            completedPaymentsMinor = completedPaymentsMinor,
            pendingPaymentsMinor = pendingPaymentsMinor,
            billingCycleInfo = cycleInfo,
            feeWaiver = feeWaiver,
            activeEmiCount = activeEmis.size,
            remainingEmiPrincipalMinor = remainingEmiPrincipal,
            monthlyEmiCommitmentMinor = monthlyEmiCommitment,
            advanceCreditBalanceMinor = advanceCreditMinor,
            overdueBalanceMinor = overdueBalance,
            currentMonthPaymentsMinor = currentMonthPaymentsMinor,
            totalUsedCreditMinor = totalCardSpending,
            lifetimeGrossChargesMinor = lifetimeGrossChargesMinor,
            lifetimeRepaymentsMinor = lifetimeRepaymentsMinor,
            lifetimeRefundsMinor = totalRefundsMinor,
            priorSettledCyclesMinor = priorSettledCyclesMinor,
            totalTransactionsCount = transactions.size,
            completedPaymentsCount = completedPayments.size,
            refundTransactionsCount = refundTxs.size
        )
    }

    /**
     * Builds the aggregate summary across all active cards.
     *
     * Invariant Rules:
     * 1. Total Outstanding = Total Credit Limit - Total Available Credit Limit.
     * 2. Reconciles directly with actual card balances: Total Billed Outstanding + Total Unbilled Spending.
     * 3. Never displays 0.00 when credit is utilized (totalBilled + totalUnbilled > 0).
     */
    fun buildPortfolioSummary(cardInfos: List<CardBalanceInfo>): PortfolioSummary {
        val activeCards = cardInfos.filter { !it.card.isArchived }

        val totalLimit = activeCards.sumOf { it.creditLimitMinor }
        val totalBilled = activeCards.sumOf { it.billedStatementBalanceMinor }
        val totalUnbilled = activeCards.sumOf { it.unbilledTransactionsMinor }
        val totalEmiPrincipal = activeCards.sumOf { it.remainingEmiPrincipalMinor }

        // Total Outstanding / Used Credit:
        // Formula: Total Outstanding = sum of used credit across all active cards.
        // Reconciles with: Billed Outstanding + Unbilled Purchases + Financed EMI Principal.
        val sumCardUsed = activeCards.sumOf { it.totalUsedCreditMinor }
        val totalSpending = sumCardUsed

        // Total Available Credit Limit:
        // Must satisfy: Total Outstanding = Total Credit Limit - Total Available Credit Limit.
        // Therefore: Available Credit Limit = Total Credit Limit - Total Outstanding.
        val totalAvailable = (totalLimit - totalSpending).coerceIn(0L, totalLimit)

        val overallUtilization = calculateUtilizationPercentage(totalSpending, totalLimit)

        val totalPending = activeCards.sumOf { it.pendingPaymentsMinor }
        val totalCompleted = activeCards.sumOf { it.completedPaymentsMinor }
        val totalCurrentMonthCompleted = activeCards.sumOf { it.currentMonthPaymentsMinor }
        val totalUpcoming = activeCards.sumOf { it.remainingStatementPayableMinor }
        val totalOverdue = activeCards.sumOf { it.overdueBalanceMinor }
        val totalEmiCommitment = activeCards.sumOf { it.monthlyEmiCommitmentMinor }
        val totalAdvanceCredit = activeCards.sumOf { it.advanceCreditBalanceMinor }

        val highestOutstanding = activeCards.maxByOrNull { it.totalUsedCreditMinor }?.card
        val approachingLimit = activeCards.filter { it.creditUtilizationPercentage >= 75f }

        return PortfolioSummary(
            activeCardCount = activeCards.size,
            totalCreditLimitMinor = totalLimit,
            totalEstimatedOutstandingMinor = totalSpending,
            totalAvailableCreditMinor = totalAvailable,
            overallCreditUtilization = overallUtilization,
            totalBilledStatementBalanceMinor = totalBilled,
            totalUnbilledTransactionsMinor = totalUnbilled,
            totalPaymentsPendingMinor = totalPending,
            totalPaymentsCompletedMinor = totalCompleted,
            upcomingPaymentObligationsMinor = totalUpcoming,
            overdueStatementBalanceMinor = totalOverdue,
            totalMonthlyEmiCommitmentMinor = totalEmiCommitment,
            totalRemainingEmiPrincipalMinor = totalEmiPrincipal,
            highestOutstandingCard = highestOutstanding,
            cardsApproachingLimit = approachingLimit,
            totalAdvanceCreditBalanceMinor = totalAdvanceCredit,
            currentMonthPaymentsCompletedMinor = totalCurrentMonthCompleted
        )
    }
}
