package com.creditcardmanager.app.domain.model

import java.util.UUID

/**
 * Domain model representing a Credit Card.
 * All monetary amounts are stored as Long in minor units (paise/cents) to ensure 100% decimal precision.
 */
data class CreditCard(
    val id: String = UUID.randomUUID().toString(),
    val nickname: String,
    val bankName: String,
    val network: CardNetwork = CardNetwork.VISA,
    val cardType: String = "Rewards",
    val lastFourDigits: String? = null,
    val colorHex: String = "#1E3A8A", // Deep Navy
    val creditLimitMinor: Long,
    val statementDayOfMonth: Int = 15,
    val dueDateRuleType: DueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
    val dueDateDaysAfterStatement: Int = 20,
    val dueDayOfMonth: Int = 5,
    val aprPercentage: Double = 36.0,
    val annualFeeMinor: Long = 0L,
    val annualFeeBillingMonth: Int = 1,
    val annualFeeWaiverTargetMinor: Long = 0L,
    val waiverEvaluationPeriodMonths: Int = 12,
    val openingBalanceMinor: Long = 0L,
    val notes: String = "",
    val isArchived: Boolean = false,
    val currencyCode: String = "INR",
    val remindersEnabled: Boolean = true,
    val reminderDaysBeforeDue: List<Int> = listOf(7, 3, 1, 0),
    val expiryMonth: Int? = null, // 1-12
    val expiryYear: Int? = null,  // Full 4-digit year, e.g. 2028
    val cardholderName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayIdentifier: String
        get() = if (!lastFourDigits.isNullOrBlank()) {
            "•••• $lastFourDigits"
        } else {
            nickname
        }

    val fullName: String
        get() = "$bankName $nickname"

    val formattedExpiry: String?
        get() = if (expiryMonth != null && expiryYear != null) {
            "%02d/%02d".format(expiryMonth, expiryYear % 100)
        } else null

    fun isExpired(currentTime: Long = System.currentTimeMillis()): Boolean {
        if (expiryMonth == null || expiryYear == null) return false
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = currentTime }
        val currentYear = cal.get(java.util.Calendar.YEAR)
        val currentMonth = cal.get(java.util.Calendar.MONTH) + 1
        return if (expiryYear < currentYear) {
            true
        } else if (expiryYear == currentYear) {
            expiryMonth < currentMonth
        } else {
            false
        }
    }

    fun isExpiringSoon(daysThreshold: Int = 30, currentTime: Long = System.currentTimeMillis()): Boolean {
        if (expiryMonth == null || expiryYear == null) return false
        if (isExpired(currentTime)) return false
        val expiryCal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, expiryYear)
            set(java.util.Calendar.MONTH, expiryMonth - 1)
            set(java.util.Calendar.DAY_OF_MONTH, getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
            set(java.util.Calendar.HOUR_OF_DAY, 23)
            set(java.util.Calendar.MINUTE, 59)
            set(java.util.Calendar.SECOND, 59)
            set(java.util.Calendar.MILLISECOND, 999)
        }
        val diffMillis = expiryCal.timeInMillis - currentTime
        val diffDays = diffMillis / (24 * 60 * 60 * 1000)
        return diffDays in 0..daysThreshold
    }
}
