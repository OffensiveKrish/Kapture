package com.creditcardmanager.app.domain.model

/**
 * Domain model representing Annual Fee Waiver status and calculations.
 */
data class AnnualFeeWaiver(
    val cardId: String,
    val feeAmountMinor: Long,
    val targetSpendingMinor: Long,
    val eligibleSpendingRecordedMinor: Long,
    val remainingSpendingMinor: Long,
    val progressPercentage: Float, // 0..100
    val isWaiverAchieved: Boolean,
    val evaluationDeadlineDate: Long,
    val daysRemaining: Int,
    val evaluationStartDate: Long
)
