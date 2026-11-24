package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Domain model representing a Recurring Transaction rule.
 */
data class RecurringTransaction(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val description: String,
    val merchantName: String = "",
    val amountMinor: Long,
    val categoryId: String = "cat_subscriptions",
    val transactionType: TransactionType = TransactionType.PURCHASE,
    val frequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY,
    val startDate: Long,
    val endDate: Long? = null,
    val nextScheduledDate: Long,
    val isEnabled: Boolean = true,
    val reminderDaysBefore: Int = 1,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
