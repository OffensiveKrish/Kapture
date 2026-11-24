package com.creditcardmanager.app.domain.model

import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CardVariant
import java.util.UUID

enum class DetectedAccountType(val displayName: String) {
    CREDIT_CARD("Credit Card"),
    BANK_ACCOUNT("Bank Account"),
    WALLET("Digital Wallet"),
    FIXED_DEPOSIT("Fixed / Term Deposit"),
    INVESTMENT("Investment & Gold"),
    LOAN("Loan & Liability"),
    INSURANCE("Insurance Policy"),
    OTHER_ASSET("Other Asset")
}

enum class DetectedAccountStatus {
    NEW_DETECTED,        // Found in scan, not yet in user portfolio
    EXISTING_MATCH,      // Already exists in user cards (matched by suffix + bank)
    CONFLICT,            // Matches existing card but has updated limit/balance
    CONFIRMED,           // User confirmed adding/updating
    DISMISSED,           // User rejected
    DELETED              // Deleted from Inbox queue
}

/**
 * Data structure representing an account, credit card, or financial asset identified through
 * permission-aware scanning of historical SMS messages and connected email sources.
 */
data class DetectedAccount(
    val id: String = UUID.randomUUID().toString(),
    val accountType: DetectedAccountType = DetectedAccountType.CREDIT_CARD,
    val bankName: String,
    val accountOrCardSuffix: String, // 4-digit masked identifier (e.g. "0628")
    val suggestedNickname: String,   // e.g. "ICICI Amazon Pay" or "Federal Bank Celesta"
    val detectedVariant: CardVariant? = null,
    val detectedNetwork: CardNetwork = CardNetwork.OTHER,
    val creditLimitMinor: Long? = null,
    val availableLimitMinor: Long? = null,
    val currentBalanceMinor: Long? = null,
    val statementDayOfMonth: Int? = null,
    val dueDayOfMonth: Int? = null,
    val aprPercentage: Double = 42.0,
    val annualFeeMinor: Long = 0L,
    val sourceChannel: String = "SMS", // "SMS" or "EMAIL"
    val senderAddress: String? = null,
    val sampleSnippet: String = "",
    val detectedTimestamp: Long = System.currentTimeMillis(),
    val messageCount: Int = 1,
    val status: DetectedAccountStatus = DetectedAccountStatus.NEW_DETECTED,
    val matchedExistingCardId: String? = null,
    val conflictDescription: String? = null,
    val financialCategory: FinancialCategory? = null,
    val interestRateOrApr: Double? = null,
    val maturityDate: Long? = null,
    val maturityAmountMinor: Long? = null,
    val investedAmountMinor: Long? = null,
    val confidenceLevel: String = "High",
    val detectionReason: String? = null
)

sealed class AccountScanStatus {
    object Idle : AccountScanStatus()
    data class PermissionRequired(val missingPermissions: List<String>) : AccountScanStatus()
    data class EmailConnectionRequired(val message: String) : AccountScanStatus()
    data class Scanning(
        val source: String,
        val progress: Int,
        val total: Int,
        val newCardsFound: Int = 0,
        val accountsFound: Int = 0
    ) : AccountScanStatus() {
        val processedCount: Int get() = progress
        val totalCount: Int get() = total
    }
    data class Completed(
        val totalScanned: Int,
        val newCardsDetected: Int,
        val existingCardsMatched: Int,
        val newAccountsDetected: Int,
        val timestamp: Long
    ) : AccountScanStatus() {
        val detectedCount: Int get() = newCardsDetected + existingCardsMatched + newAccountsDetected
        val newCount: Int get() = newCardsDetected
        val conflictCount: Int get() = 0
    }
    data class PartialScan(val message: String, val timestamp: Long) : AccountScanStatus()
    data class Failed(val error: String) : AccountScanStatus()
}
