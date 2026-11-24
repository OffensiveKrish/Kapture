package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Domain model representing a financial transaction.
 * Amount is stored as Long in minor currency units (paise/cents).
 */
data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val description: String,
    val merchantName: String = "",
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val transactionDate: Long, // epoch millis
    val postingDate: Long? = null,
    val transactionType: TransactionType = TransactionType.PURCHASE,
    val categoryId: String = "cat_shopping",
    val statementId: String? = null,
    val notes: String = "",
    val receiptImagePath: String? = null,
    val recurringRuleId: String? = null,
    val emiId: String? = null,
    val reconciliationStatus: ReconciliationStatus = ReconciliationStatus.UNVERIFIED,
    val isExcludedFromWaiver: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Signed effect on card balance:
     * Expenses increase balance (+amountMinor)
     * Credits/Refunds decrease balance (-amountMinor)
     * Converted purchases with emiId have 0 direct effect to prevent double-counting with monthly installments.
     */
    val balanceEffectMinor: Long
        get() = when (transactionType) {
            TransactionType.PURCHASE -> {
                if (emiId != null) 0L else amountMinor
            }
            TransactionType.EMI_INSTALLMENT,
            TransactionType.ANNUAL_FEE,
            TransactionType.CARD_FEE,
            TransactionType.INTEREST_CHARGE,
            TransactionType.CASH_ADVANCE -> amountMinor

            TransactionType.REFUND,
            TransactionType.REVERSAL,
            TransactionType.CASHBACK -> -amountMinor

            TransactionType.BALANCE_ADJUSTMENT -> amountMinor // Can be positive or negative
            TransactionType.PAYMENT,
            TransactionType.TRANSFER -> 0L // Payments and internal transfers do not change credit card balance directly
        }

    /**
     * Whether this transaction has been successfully billed to a generated statement.
     */
    val isBilled: Boolean get() = !statementId.isNullOrBlank()

    /**
     * Clear authoritative billing status.
     */
    val billingStatus: TransactionBillingStatus
        get() = when {
            isBilled -> TransactionBillingStatus.BILLED
            notes.contains("Pending", ignoreCase = true) || notes.contains("Processing", ignoreCase = true) -> TransactionBillingStatus.PENDING
            else -> TransactionBillingStatus.UNBILLED
        }

    val billingStatusDisplay: String get() = billingStatus.displayName
}
