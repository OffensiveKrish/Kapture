package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Lifecycle status of a credit card statement.
 */
enum class StatementLifecycleStatus(val displayName: String) {
    OPEN("Open"),
    FINALIZED("Finalized"),
    REOPENED("Reopened"),
    SETTLED("Settled")
}

/**
 * Domain model representing a Credit Card Billing Statement.
 */
data class Statement(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val statementDate: Long, // epoch millis (closing date)
    val statementClosingBalanceMinor: Long,
    val minimumAmountDueMinor: Long = 0L,
    val paymentDueDate: Long,
    val isSettled: Boolean = false,
    val isReconciled: Boolean = false,
    val isReopened: Boolean = false,
    val originalClosingBalanceMinor: Long? = null,
    val statementStatus: StatementLifecycleStatus = if (isReopened) StatementLifecycleStatus.REOPENED else if (isSettled) StatementLifecycleStatus.SETTLED else StatementLifecycleStatus.FINALIZED,
    val reopenedAt: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
