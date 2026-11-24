package com.creditcardmanager.app.domain.model

import java.util.UUID

enum class EmiStatus(val displayName: String) {
    ACTIVE("Active"),
    COMPLETED("Completed"),
    FORECLOSED("Foreclosed / Preclosed"),
    CANCELLED("Cancelled")
}

enum class EmiType(val displayName: String) {
    MERCHANT_NO_COST("No-Cost EMI (0% APR)"),
    STANDARD_INTEREST("Standard Interest EMI"),
    POST_PURCHASE_CONVERSION("Post-Purchase Conversion"),
    LOAN_ON_CARD("Loan on Credit Card")
}

/**
 * Domain model representing an Equated Monthly Installment (EMI) on a credit card.
 * Financial values are stored in minor currency units (paise/cents) as Long.
 */
data class CreditCardEmi(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val originalTransactionId: String? = null,
    val merchantOrTitle: String,
    val totalPrincipalMinor: Long,
    val tenureMonths: Int,
    val annualInterestRate: Float = 0f, // e.g. 14.5f for 14.5% APR
    val processingFeeMinor: Long = 0L,
    val processingFeeGstMinor: Long = 0L, // Usually 18% of processing fee
    val monthlyInstallmentMinor: Long, // Pre-calculated monthly payable
    val totalInterestMinor: Long = 0L,
    val totalGstMinor: Long = 0L,
    val installmentsPaid: Int = 0,
    val startDate: Long, // epoch millis
    val nextDueDate: Long, // epoch millis
    val status: EmiStatus = EmiStatus.ACTIVE,
    val emiType: EmiType = EmiType.STANDARD_INTEREST,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Remaining tenure in months.
     */
    val remainingInstallments: Int
        get() = (tenureMonths - installmentsPaid).coerceAtLeast(0)

    /**
     * Exact remaining principal blocking card credit limit based on amortization schedule.
     */
    val remainingPrincipalMinor: Long
        get() {
            if (status != EmiStatus.ACTIVE || installmentsPaid >= tenureMonths) return 0L
            return com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine.calculateRemainingPrincipalMinor(this)
        }

    /**
     * Repayment progress (0.0f to 1.0f).
     */
    val progress: Float
        get() {
            if (tenureMonths <= 0) return 1f
            return (installmentsPaid.toFloat() / tenureMonths).coerceIn(0f, 1f)
        }

    val isFinished: Boolean
        get() = status == EmiStatus.COMPLETED || status == EmiStatus.FORECLOSED || installmentsPaid >= tenureMonths

    /**
     * Total sum of all remaining installments payable over the rest of the tenure.
     */
    val totalRemainingInstallmentsMinor: Long
        get() {
            if (status != EmiStatus.ACTIVE || remainingInstallments <= 0) return 0L
            return remainingInstallments * monthlyInstallmentMinor
        }

    val isLenderScheduleConfirmed: Boolean
        get() = false
}

/**
 * Month-by-month breakdown of an EMI repayment schedule.
 */
data class EmiInstallmentSchedule(
    val installmentNumber: Int,
    val dueDate: Long,
    val principalComponentMinor: Long,
    val interestComponentMinor: Long,
    val gstComponentMinor: Long,
    val totalInstallmentMinor: Long,
    val remainingPrincipalAfterMinor: Long,
    val isPaid: Boolean
)

/**
 * Quote for foreclosing (pre-closing) an active EMI loan early.
 */
data class ForeclosureQuote(
    val emiId: String,
    val remainingPrincipalMinor: Long,
    val foreclosureFeePercentage: Float,
    val foreclosureFeeMinor: Long,
    val gstOnForeclosureFeeMinor: Long,
    val totalSettlementPayableMinor: Long,
    val interestSavingsMinor: Long
)
