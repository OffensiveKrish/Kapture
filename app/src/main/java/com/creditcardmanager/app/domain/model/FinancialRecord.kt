package com.creditcardmanager.app.domain.model

import java.util.UUID

enum class FinancialCategory(
    val displayName: String,
    val isAssetDefault: Boolean,
    val defaultIsLiquid: Boolean = false
) {
    CREDIT_CARD("Credit Card", isAssetDefault = false, defaultIsLiquid = false),
    BANK_ACCOUNT("Bank Account", isAssetDefault = true, defaultIsLiquid = true),
    WALLET("Cash & Wallets", isAssetDefault = true, defaultIsLiquid = true),
    FIXED_DEPOSIT("Fixed Deposits", isAssetDefault = true, defaultIsLiquid = false),
    RECURRING_DEPOSIT("Recurring Deposits", isAssetDefault = true, defaultIsLiquid = false),
    PPF("Public Provident Fund (PPF)", isAssetDefault = true, defaultIsLiquid = false),
    EPF("Employee Provident Fund (EPF)", isAssetDefault = true, defaultIsLiquid = false),
    NPS("National Pension System (NPS)", isAssetDefault = true, defaultIsLiquid = false),
    GOVT_SCHEME("Post Office & Govt Schemes", isAssetDefault = true, defaultIsLiquid = false),
    MUTUAL_FUND("Mutual Funds", isAssetDefault = true, defaultIsLiquid = false),
    STOCK_ETF("Stocks & ETFs", isAssetDefault = true, defaultIsLiquid = false),
    GOLD("Gold Portfolio", isAssetDefault = true, defaultIsLiquid = false),
    SILVER("Silver Portfolio", isAssetDefault = true, defaultIsLiquid = false),
    INSURANCE("Insurance Policies", isAssetDefault = true, defaultIsLiquid = false),
    LOAN("Loans & Mortgages", isAssetDefault = false, defaultIsLiquid = false),
    PROPERTY("Real Estate & Property", isAssetDefault = true, defaultIsLiquid = false),
    VEHICLE("Vehicles", isAssetDefault = true, defaultIsLiquid = false),
    OTHER("Other Assets & Liabilities", isAssetDefault = true, defaultIsLiquid = false)
}

enum class FinancialRecordSource {
    MANUAL,
    AUTO_DETECTED,
    IMPORTED,
    CALCULATED,
    ACCOUNT_AGGREGATOR
}

/**
 * Connection / sync lifecycle of a financial record.
 * MANUAL       — user-entered, no provider linked.
 * CONNECTED    — at least one successful provider sync recorded.
 * STALE        — connected but last balance confirmation is older than 3 days.
 * DISCONNECTED — provider was connected but consent/token has been revoked.
 * DEMO         — data is simulated; NOT real user account data.
 */
enum class FinancialRecordProviderStatus {
    MANUAL, CONNECTED, STALE, DISCONNECTED, DEMO
}

data class FinancialRecord(
    val id: String = UUID.randomUUID().toString(),
    val category: FinancialCategory,
    val institutionOrIssuer: String,
    val accountName: String,
    val accountNumberMasked: String? = null,
    val currentBalanceMinor: Long = 0L,
    val investedAmountMinor: Long? = null,
    val interestRateOrApr: Double? = null,
    val maturityOrDueDate: Long? = null,
    val maturityAmountMinor: Long? = null,
    val currencyCode: String = "INR",
    val isAsset: Boolean = true,
    val isLiquid: Boolean = false,
    val source: FinancialRecordSource = FinancialRecordSource.MANUAL,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis(),
    val notes: String = "",
    val isArchived: Boolean = false,
    /** Provider-confirmed balance (distinct from the user-entered currentBalanceMinor). */
    val balanceReportedByProvider: Long? = null,
    /** Epoch ms when the provider last confirmed the balance. */
    val balanceReportedAt: Long? = null,
    /** Connection lifecycle status for this record. */
    val providerStatus: FinancialRecordProviderStatus = FinancialRecordProviderStatus.MANUAL
) {
    val returnsMinor: Long?
        get() = if (investedAmountMinor != null && investedAmountMinor > 0L) {
            currentBalanceMinor - investedAmountMinor
        } else null

    val returnsPercentage: Double?
        get() = if (investedAmountMinor != null && investedAmountMinor > 0L) {
            ((currentBalanceMinor - investedAmountMinor).toDouble() / investedAmountMinor.toDouble()) * 100.0
        } else null

    /**
     * True when the balance has not been refreshed from ANY source in the last 60 days.
     * If a provider-confirmed balance exists, use that timestamp for freshness.
     */
    val isStale: Boolean
        get() {
            val referenceTimestamp = balanceReportedAt ?: lastUpdatedTimestamp
            return (System.currentTimeMillis() - referenceTimestamp) > (60L * 24 * 60 * 60 * 1000L) // 60 days
        }

    /**
     * The most authoritative balance to display: provider-reported if available, else user-entered.
     */
    val displayBalanceMinor: Long
        get() = balanceReportedByProvider ?: currentBalanceMinor

    /**
     * Human-readable label describing the source and freshness of the displayed balance.
     * Returns null when the record is manually maintained with no freshness info.
     */
    val balanceSourceLabel: String?
        get() = when {
            providerStatus == FinancialRecordProviderStatus.DEMO -> "Demo balance (Simulated)"
            balanceReportedByProvider != null && balanceReportedAt != null -> {
                val ageMs = System.currentTimeMillis() - balanceReportedAt
                val ageDays = (ageMs / (24 * 60 * 60 * 1000L)).toInt()
                when {
                    ageDays == 0 -> "Confirmed by provider — today"
                    ageDays == 1 -> "Confirmed by provider — yesterday"
                    ageDays <= 7 -> "Confirmed by provider — $ageDays days ago"
                    else -> "Provider balance — stale ($ageDays days ago)"
                }
            }
            source == FinancialRecordSource.AUTO_DETECTED -> "Auto-detected from SMS"
            source == FinancialRecordSource.IMPORTED -> "Imported from statement"
            source == FinancialRecordSource.ACCOUNT_AGGREGATOR -> "Via Account Aggregator (Demo)"
            else -> null
        }
}
