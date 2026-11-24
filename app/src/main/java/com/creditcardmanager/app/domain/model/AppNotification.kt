package com.creditcardmanager.app.domain.model

enum class NotificationCategory(val displayName: String) {
    ALL("All"),
    UNREAD("Unread"),
    ACTION_REQUIRED("Action Required"),
    PAYMENTS("Payments"),
    STATEMENTS("Statements"),
    TRANSACTIONS("Transactions"),
    EMIS("EMIs"),
    CARD_RECOMMENDATIONS("Card Recommendations"),
    CREDIT_UTILIZATION("Credit Utilization"),
    CARD_MANAGEMENT("Cards"),
    ASSETS_LIABILITIES("Assets & Liabilities"),
    SYSTEM_SYNC("System & Sync")
}

enum class NotificationSeverity {
    INFO,
    SUCCESS,
    WARNING,
    CRITICAL
}

enum class NotificationActionType {
    VIEW_CARD,
    VIEW_STATEMENT,
    RECORD_PAYMENT,
    REVIEW_TRANSACTIONS,
    OPEN_TRANSACTION_INBOX,
    VIEW_EMI,
    REVIEW_DETECTED_ACCOUNTS,
    FIX_SYNC_OR_PERMISSION,
    VIEW_ASSET,
    NONE
}

data class AppNotification(
    val id: String,
    val dedupeKey: String,
    val category: NotificationCategory,
    val severity: NotificationSeverity = NotificationSeverity.INFO,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isActionRequired: Boolean = false,
    val cardId: String? = null,
    val cardBankName: String? = null,
    val cardNickname: String? = null,
    val cardLastFour: String? = null,
    val cardColorHex: String? = null,
    val amountMinor: Long? = null,
    val currencyCode: String = "INR",
    val deadlineTimestamp: Long? = null,
    val actionType: NotificationActionType = NotificationActionType.NONE,
    val actionLabel: String? = null,
    val actionTargetRoute: String? = null,
    val statementId: String? = null,
    val transactionId: String? = null,
    val emiId: String? = null,
    val isDismissed: Boolean = false,
    val isSystemDelivered: Boolean = false,
    val systemDeliveredAt: Long? = null,
    val deliveryError: String? = null,
    val eventClassification: String? = null,
    val transactionStatus: String? = null,
    val merchantOrSender: String? = null,
    val accountOrCardIdentifier: String? = null
)
