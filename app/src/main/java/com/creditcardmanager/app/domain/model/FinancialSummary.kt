package com.creditcardmanager.app.domain.model

/**
 * Summary metrics for the user's overall credit card position.
 */
data class PortfolioSummary(
    val activeCardCount: Int,
    val totalCreditLimitMinor: Long,
    val totalEstimatedOutstandingMinor: Long,
    val totalAvailableCreditMinor: Long,
    val overallCreditUtilization: Float, // 0..100%
    val totalBilledStatementBalanceMinor: Long,
    val totalUnbilledTransactionsMinor: Long,
    val totalPaymentsPendingMinor: Long,
    val totalPaymentsCompletedMinor: Long,
    val upcomingPaymentObligationsMinor: Long,
    val overdueStatementBalanceMinor: Long,
    val totalMonthlyEmiCommitmentMinor: Long = 0L,
    val totalRemainingEmiPrincipalMinor: Long = 0L,
    val highestOutstandingCard: CreditCard? = null,
    val cardsApproachingLimit: List<CardBalanceInfo> = emptyList(),
    val totalAdvanceCreditBalanceMinor: Long = 0L,
    val currentMonthPaymentsCompletedMinor: Long = 0L
)

/**
 * Calculated balance and status information for a specific credit card.
 */
data class CardBalanceInfo(
    val card: CreditCard,
    val creditLimitMinor: Long,
    val estimatedCurrentBalanceMinor: Long,
    val availableCreditMinor: Long,
    val creditUtilizationPercentage: Float, // 0..100%
    val billedStatementBalanceMinor: Long,
    val unbilledTransactionsMinor: Long,
    val remainingStatementPayableMinor: Long,
    val completedPaymentsMinor: Long,
    val pendingPaymentsMinor: Long,
    val billingCycleInfo: BillingCycleInfo,
    val feeWaiver: AnnualFeeWaiver? = null,
    val activeEmiCount: Int = 0,
    val remainingEmiPrincipalMinor: Long = 0L,
    val monthlyEmiCommitmentMinor: Long = 0L,
    val advanceCreditBalanceMinor: Long = 0L,
    val overdueBalanceMinor: Long = 0L,
    val currentMonthPaymentsMinor: Long = 0L,
    val totalUsedCreditMinor: Long = (creditLimitMinor - availableCreditMinor).coerceAtLeast(0L),
    val lifetimeGrossChargesMinor: Long = 0L,
    val lifetimeRepaymentsMinor: Long = 0L,
    val lifetimeRefundsMinor: Long = 0L,
    val priorSettledCyclesMinor: Long = 0L,
    val totalTransactionsCount: Int = 0,
    val completedPaymentsCount: Int = 0,
    val refundTransactionsCount: Int = 0
)
