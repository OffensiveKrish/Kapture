package com.creditcardmanager.app.domain.finance

import com.creditcardmanager.app.domain.model.FinancialCategory
import java.util.UUID

/**
 * The six consolidated primary financial categories required for centralized
 * discovery and portfolio management in Net Worth Overview.
 */
enum class PrimaryFinancialCategory(
    val id: String,
    val displayName: String,
    val description: String,
    val subCategories: List<FinancialCategory>,
    val supportedSources: List<String>,
    val defaultIsAsset: Boolean
) {
    BANK_ACCOUNT(
        id = "bank_account",
        displayName = "Bank Account",
        description = "Savings and Current accounts",
        subCategories = listOf(FinancialCategory.BANK_ACCOUNT),
        supportedSources = listOf("SMS Alerts", "E-Statements", "Account Aggregator (AA)"),
        defaultIsAsset = true
    ),
    CREDIT_CARD(
        id = "credit_card",
        displayName = "Credit Card",
        description = "Card limits, spends, statement & due dates",
        subCategories = listOf(FinancialCategory.CREDIT_CARD),
        supportedSources = listOf("SMS Alerts", "Gmail Statements", "PDF / CSV Import"),
        defaultIsAsset = false
    ),
    WALLET(
        id = "wallet",
        displayName = "Wallet",
        description = "Paytm, PhonePe, Amazon Pay & digital wallets",
        subCategories = listOf(FinancialCategory.WALLET),
        supportedSources = listOf("SMS Alerts", "App Notifications", "Statement Import"),
        defaultIsAsset = true
    ),
    FIXED_DEPOSIT_GOVT(
        id = "fd_govt",
        displayName = "Fixed Deposit & Govt Schemes",
        description = "FD, RD, PPF, EPF, NPS & Post Office schemes",
        subCategories = listOf(
            FinancialCategory.FIXED_DEPOSIT,
            FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF,
            FinancialCategory.EPF,
            FinancialCategory.NPS,
            FinancialCategory.GOVT_SCHEME
        ),
        supportedSources = listOf("Bank SMS / Email", "EPFO SMS", "PDF Statement", "Account Aggregator"),
        defaultIsAsset = true
    ),
    INVESTMENTS_GOLD(
        id = "investments_gold",
        displayName = "Investments & Gold",
        description = "Mutual funds, stocks, ETFs, Demat, SGB & gold",
        subCategories = listOf(
            FinancialCategory.MUTUAL_FUND,
            FinancialCategory.STOCK_ETF,
            FinancialCategory.GOLD,
            FinancialCategory.SILVER
        ),
        supportedSources = listOf("CAS / CAMS / KFintech Statements", "Broker SMS", "Account Aggregator"),
        defaultIsAsset = true
    ),
    OTHER(
        id = "other",
        displayName = "Other",
        description = "Loans, insurance, real estate, vehicles & others",
        subCategories = listOf(
            FinancialCategory.LOAN,
            FinancialCategory.INSURANCE,
            FinancialCategory.PROPERTY,
            FinancialCategory.VEHICLE,
            FinancialCategory.OTHER
        ),
        supportedSources = listOf("Loan / Insurance SMS", "Policy Statements", "Manual Entry"),
        defaultIsAsset = true
    );

    val defaultSpecificCategory: FinancialCategory
        get() = subCategories.first()

    companion object {
        fun fromFinancialCategory(category: FinancialCategory): PrimaryFinancialCategory {
            return entries.firstOrNull { it.subCategories.contains(category) } ?: OTHER
        }
    }
}

/**
 * Authorized synchronization sources supporting financial discovery.
 */
enum class FinancialSyncSource(val displayName: String, val shortLabel: String) {
    SMS("SMS Banking & Financial Alerts", "SMS"),
    GMAIL("Gmail OAuth E-Statements", "Gmail"),
    ACCOUNT_AGGREGATOR("Account Aggregator (RBI AA)", "Account Aggregator"),
    STATEMENT_IMPORT("Statement Import (PDF / CSV / Excel)", "Import"),
    MANUAL("Manual Entry", "Manual");

    companion object {
        val MANUAL_IMPORT: FinancialSyncSource get() = STATEMENT_IMPORT
    }
}

/**
 * State machine representing source-specific synchronization health.
 */
enum class SyncStatus(val displayName: String) {
    CONNECTED("Connected"),
    SYNCING("Syncing..."),
    UP_TO_DATE("Up to date"),
    ACTION_REQUIRED("Action required"),
    PERMISSION_DENIED("Permission denied"),
    PROVIDER_UNAVAILABLE("Provider unavailable"),
    SYNC_FAILED("Sync failed"),
    /**
     * The integration is simulated / sandboxed and does NOT use real user data.
     * Displayed when the Account Aggregator consent was created locally without a
     * genuine AA redirect flow, or when BBPS is running in sandbox mode.
     */
    DEMO_MODE("Demo mode — simulated data"),
    /**
     * The source has not been configured by the user (e.g. Gmail OAuth not granted,
     * AA consent never initiated).
     */
    NOT_CONFIGURED("Not configured")
}

/**
 * Snapshot of a data source's synchronization state.
 */
data class SourceSyncState(
    val source: FinancialSyncSource,
    val status: SyncStatus,
    val lastSyncTimestamp: Long?,
    val statusMessage: String = "",
    val providerName: String = "",
    val details: String? = null,
    val recordsCount: Int = 0,
    val isAvailable: Boolean = true
)

/**
 * Status of a candidate discovered record against existing portfolio entries.
 */
enum class AssetMatchStatus(val label: String) {
    NEW_DISCOVERY("New Discovery"),
    EXISTING_MATCH("Existing Match"),
    PROPOSED_UPDATE("Proposed Update"),
    CONFLICT("Conflict Detected")
}

/**
 * Candidate asset/liability discovered via authorized sources, ready for review.
 */
data class DiscoveredAssetItem(
    val id: String = UUID.randomUUID().toString(),
    val primaryCategory: PrimaryFinancialCategory,
    val specificCategory: FinancialCategory,
    val institutionName: String,
    val accountName: String,
    val accountSuffixMasked: String, // e.g. "•••• 1234"
    val currentBalanceMinor: Long? = null,
    val investedAmountMinor: Long? = null,
    val creditLimitMinor: Long? = null,
    val availableLimitMinor: Long? = null,
    val interestRateOrApr: Double? = null,
    val dueDateOrMaturity: Long? = null,
    val isAsset: Boolean = true,
    val isLiquid: Boolean = false,
    val source: FinancialSyncSource,
    val providerName: String, // e.g. "HDFC Bank", "CAMS CAS", "Anumati AA"
    val discoveryTimestamp: Long = System.currentTimeMillis(),
    val lastUpdatedSourceTimestamp: Long? = null,
    val matchStatus: AssetMatchStatus = AssetMatchStatus.NEW_DISCOVERY,
    val matchedRecordId: String? = null,
    val matchedCardId: String? = null,
    val proposedChangeSummary: String? = null,
    val rawSnippet: String = "",
    val confidence: Float = 0.95f,
    val isConfirmed: Boolean = false
) {
    val candidateId: String get() = id
    val matchedExistingRecordId: String? get() = matchedRecordId
    val matchedExistingCardId: String? get() = matchedCardId
    val proposedUpdateDiffNote: String? get() = proposedChangeSummary
}

/**
 * Representation of an authorized Account Aggregator consent workflow.
 * Uses strict privacy protections: PAN and Mobile are never stored unmasked.
 */
data class AccountAggregatorConsent(
    val consentHandle: String,
    val mobileMasked: String, // e.g. "••••••1234"
    val panMasked: String,   // e.g. "ABCDE••••F"
    val selectedFipCategories: List<String>,
    val consentStatus: String = "ACTIVE", // PENDING_OTP, ACTIVE, REVOKED, EXPIRED
    val authorizedTimestamp: Long = System.currentTimeMillis(),
    val expiryTimestamp: Long = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000L), // 1-year consent
    val linkedAccountsCount: Int = 0,
    val lastSyncTimestamp: Long? = null
) {
    val isConsentActive: Boolean get() = consentStatus == "ACTIVE" && expiryTimestamp > System.currentTimeMillis()
    val isRevoked: Boolean get() = consentStatus == "REVOKED"
    val aaHandle: String get() = consentHandle
    val mobileNumberMasked: String get() = mobileMasked
    val authorizedCategories: List<PrimaryFinancialCategory>
        get() = selectedFipCategories.mapNotNull { name ->
            PrimaryFinancialCategory.entries.firstOrNull { it.name == name || it.id == name }
        }
}
