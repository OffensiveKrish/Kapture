package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Domain model representing a Reconciliation session.
 */
data class Reconciliation(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val statementId: String,
    val issuerReportedBalanceMinor: Long,
    val ledgerCalculatedBalanceMinor: Long,
    val differenceMinor: Long,
    val verifiedCount: Int = 0,
    val unverifiedCount: Int = 0,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
