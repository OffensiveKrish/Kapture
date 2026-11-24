package com.creditcardmanager.app.domain.model

/**
 * Domain model containing calculated billing cycle dates and grace periods.
 */
data class BillingCycleInfo(
    val cardId: String,
    val currentCycleStartDate: Long,
    val currentCycleEndDate: Long, // Statement date
    val paymentDueDate: Long,
    val nextStatementDate: Long,
    val nextPaymentDueDate: Long,
    val estimatedInterestFreeDaysRemaining: Int,
    val unbilledTransactionsTotalMinor: Long,
    val billedStatementBalanceMinor: Long,
    val remainingStatementPayableMinor: Long,
    val isDueApproaching: Boolean,
    val isOverdue: Boolean,
    val overdueBalanceMinor: Long = 0L,
    val nextBillingDaysLeft: Int = 0,
    val nextDueDaysLeft: Int = 0,
    val isNextDueToday: Boolean = false,
    val nextDueStatementId: String? = null,
    val nextDueAmountMinor: Long = 0L,
    val overdueDays: Int = 0,
    val overdueStatementDate: Long? = null,
    val overdueDueDate: Long? = null,
    val overdueStatementId: String? = null,
    val overdueStatementsCount: Int = 0
)
