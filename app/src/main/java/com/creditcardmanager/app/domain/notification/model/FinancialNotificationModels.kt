package com.creditcardmanager.app.domain.notification.model

/**
 * Canonical Financial Event Types for Kapture's Unified Notification Pipeline.
 * Used consistently across Push Notifications, In-App Notifications, and Inbox.
 */
enum class FinancialEventType(
    val title: String,
    val classification: String,
    val isTransaction: Boolean = true
) {
    CARD_SPENDING("Card Spending", "Expense"),
    CARD_REPAYMENT("Card Repayment", "Repayment"),
    BANK_CREDIT("Money Received", "Credit"),
    BANK_DEBIT("Money Debited", "Debit"),
    WALLET_PAYMENT("Wallet Payment", "Expense"),
    WALLET_TOPUP("Wallet Top-Up", "Transfer"),
    REFUND("Refund Received", "Refund"),
    REVERSAL("Transaction Reversed", "Reversal"),
    FAILED_TRANSACTION("Transaction Failed", "Failed event"),
    PENDING_TRANSACTION("Transaction Pending", "Pending event"),
    DEPOSIT_CREATION("Deposit Detected", "Financial asset", isTransaction = false),
    INVESTMENT_PURCHASE("Investment Transaction", "Investment activity"),
    LOAN_DISBURSEMENT("Loan Disbursement", "Borrowing event"),
    LOAN_REPAYMENT("Loan Repayment", "Repayment"),
    INSURANCE_PREMIUM("Insurance Premium", "Insurance payment"),
    INTERNAL_TRANSFER("Internal Transfer", "Transfer"),
    BILL_REMINDER("Bill Reminder", "Reminder", isTransaction = false);

    val defaultTitle: String get() = title
}

/**
 * Authoritative Transaction Execution Status.
 * Only verified sources determine status; pending or failed transactions are never presented as successful.
 */
enum class FinancialEventStatus(val displayName: String) {
    SUCCESS("Successful"),
    PENDING("Pending"),
    FAILED("Failed"),
    REFUNDED("Refunded"),
    REVERSED("Reversed")
}

/**
 * 7 Canonical Inbox Categories for unified classification and organization.
 */
enum class CanonicalInboxCategory(val displayName: String, val badgeLabel: String) {
    ALL("All", "All"),
    TRANSACTIONS("Transactions", "Transactions"),
    CARDS("Cards", "Cards"),
    BANK_ACCOUNTS("Bank Accounts", "Bank"),
    PERSONAL_FINANCE("Personal Finance", "Finance"),
    BILLS_REMINDERS("Bills & Reminders", "Bills"),
    SYSTEM_PROCESSING("System & Processing", "System")
}

/**
 * Diagnostic record for uncertain messages that cannot be classified reliably.
 * Stored safely with detailed reasoning for review and rule improvement.
 */
data class UncertainMessageRecord(
    val id: String,
    val rawSnippet: String,
    val timestamp: Long,
    val channel: String,
    val sender: String? = null,
    val rejectionReason: String,
    val confidenceScore: Float = 0.0f,
    val detectedAmountMinor: Long? = null,
    val canRetry: Boolean = true
)
