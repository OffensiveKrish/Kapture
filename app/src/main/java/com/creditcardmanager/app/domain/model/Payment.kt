package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Domain model representing a Credit Card Payment.
 */
data class Payment(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val statementId: String? = null,
    val amountMinor: Long,
    val paymentDate: Long,
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val paymentReference: String = "",
    val paymentStatus: PaymentStatus = PaymentStatus.COMPLETED,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val status: PaymentStatus get() = paymentStatus
}
