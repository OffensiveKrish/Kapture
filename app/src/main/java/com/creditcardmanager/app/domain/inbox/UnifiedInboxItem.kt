package com.creditcardmanager.app.domain.inbox

import com.creditcardmanager.app.domain.detection.DetectedStatement
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.TransactionType
import java.util.UUID

enum class InboxCategory(val displayName: String, val badgeLabel: String) {
    ALL("All", "All"),
    TRANSACTIONS("Transactions", "Transactions"),
    CREDIT_CARDS("Cards", "Cards"),
    BANK_ACCOUNTS("Bank Accounts", "Bank"),
    PERSONAL_FINANCE("Personal Finance", "Finance"),
    BILLS_REMINDERS("Bills & Reminders", "Bills"),
    SYSTEM_PROCESSING("System & Processing", "System"),
    WALLETS("Wallets", "Wallets"),
    DEPOSITS_SCHEMES("Deposits & Schemes", "Deposits"),
    INVESTMENTS_GOLD("Investments & Gold", "Investments"),
    LOANS_INSURANCE("Loans & Insurance", "Loans & Ins"),
    OTHER_ASSETS("Other Assets", "Assets")
}

enum class InboxStatus(val displayName: String) {
    PENDING("Pending"),
    MATCHES("Matches"),
    NEEDS_ATTENTION("Needs Attention"),
    CONFIRMED("Confirmed"),
    DISMISSED("Dismissed")
}

data class InboxSummary(
    val pendingReviewCount: Int = 0,
    val potentialMatchesCount: Int = 0,
    val needsAttentionCount: Int = 0,
    val confirmedCount: Int = 0,
    val dismissedCount: Int = 0,
    val totalActiveReview: Int = 0
)

enum class ReviewCategoryTab(val displayName: String) {
    CREDIT_CARD_TRANSACTIONS("Credit Card Transactions"),
    BANK_ACCOUNT_TRANSACTIONS("Bank Account Transactions")
}

enum class ReviewStatusFilter(val displayName: String) {
    PENDING_REVIEW("Pending Review"),
    NEEDS_ATTENTION("Needs Attention"),
    CONFIRMED("Confirmed")
}

enum class ReviewStatus(val displayName: String) {
    PENDING_REVIEW("Pending Review"),
    NEEDS_ATTENTION("Needs Attention"),
    CONFIRMED("Confirmed"),
    DISMISSED("Dismissed"),
    NEEDS_REVIEW("Needs Review"),
    AUTO_PROCESSED("Auto-Processed")
}

enum class ReviewTypeFilter(val displayName: String) {
    ALL_ENABLED("All Enabled"),
    CREDIT_CARDS("Credit Cards"),
    BANK_ACCOUNTS("Bank Accounts")
}

data class ReviewSummary(
    val pendingReviewCount: Int = 0,
    val needsAttentionCount: Int = 0,
    val confirmedCount: Int = 0,
    val dismissedCount: Int = 0,
    val totalCount: Int = 0,
    // Credit Card specific counts
    val ccPendingCount: Int = 0,
    val ccNeedsAttentionCount: Int = 0,
    val ccConfirmedCount: Int = 0,
    // Bank Account specific counts
    val bankPendingCount: Int = 0,
    val bankNeedsAttentionCount: Int = 0,
    val bankConfirmedCount: Int = 0,
    // Backward compatibility aliases
    val needsReviewCount: Int = pendingReviewCount + needsAttentionCount,
    val autoProcessedCount: Int = confirmedCount
)

data class UnifiedInboxItem(
    val id: String = UUID.randomUUID().toString(),
    val category: InboxCategory,
    val status: InboxStatus,
    val title: String,
    val subtitle: String,
    val institutionOrBank: String,
    val accountOrCardSuffix: String? = null,
    val amountMinor: Long? = null,
    val secondaryAmountMinor: Long? = null,
    val currencyCode: String = "INR",
    val timestamp: Long,
    val sourceChannel: String = "SMS",
    val explanation: String,
    val confidenceScore: Float? = null,
    val isNewDiscovery: Boolean = false,
    val matchedRecordId: String? = null,
    val matchedRecordName: String? = null,
    val conflictDescription: String? = null,
    val differenceSummary: String? = null,
    val rawSnippet: String = "",
    val itemType: String, // "TRANSACTION", "CREDIT_CARD", "BANK_ACCOUNT", "STATEMENT", "FINANCIAL_RECORD"
    val transactionType: TransactionType? = null,
    val suggestedCategoryName: String? = null,
    val underlyingTx: DetectedTransaction? = null,
    val underlyingAccount: DetectedAccount? = null,
    val underlyingStatement: DetectedStatement? = null,
    val underlyingFinancialRecord: FinancialRecord? = null,
    val eventClassification: String? = null,
    val eventStatus: String? = null,
    // Dedicated Review Center fields
    val reviewStatus: ReviewStatus = ReviewStatus.NEEDS_REVIEW,
    val reviewReason: String? = null,
    val isCreditCardTransaction: Boolean = false,
    val isBankAccountTransaction: Boolean = false,
    val isAutoProcessed: Boolean = false
) {
    val isIncomeOrCredit: Boolean
        get() = transactionType == TransactionType.PAYMENT ||
                transactionType == TransactionType.REFUND ||
                transactionType == TransactionType.REVERSAL

    val transactionTypeLabel: String?
        get() = transactionType?.name
}
