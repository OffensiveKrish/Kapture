package com.creditcardmanager.app.domain.bank

import java.util.UUID

/**
 * Bank-confirmed statement data fetched from BBPS, Account Aggregator, or Bank API.
 * All monetary amounts are held in integer minor currency units (paise/cents).
 */
data class BankConfirmedStatement(
    val id: String = UUID.randomUUID().toString(),
    val billerId: String,
    val billerName: String,
    val cardSuffix: String,
    val billNumber: String,
    val statementDate: Long, // epoch millis
    val paymentDueDate: Long, // epoch millis
    val billedAmountMinor: Long,
    val minAmountDueMinor: Long,
    val customerNameMasked: String? = null,
    val paymentStatus: String = "UNPAID", // "UNPAID", "PAID", "PARTIALLY_PAID"
    val outstandingBalanceMinor: Long? = null,
    val availableCreditMinor: Long? = null,
    val unbilledTransactionsMinor: Long? = null,
    val pendingTransactionsMinor: Long? = null,
    val channel: BankIntegrationChannel = BankIntegrationChannel.BBPS_BILLER_FETCH,
    val origin: InformationOrigin = InformationOrigin.BANK_CONFIRMED_BBPS,
    val fetchedTimestamp: Long = System.currentTimeMillis()
)

/**
 * Result of syncing a card with its banking provider / BBPS biller.
 */
data class CardSyncResult(
    val cardId: String,
    val bankName: String,
    val provider: BankProviderProfile?,
    val isSuccess: Boolean,
    val errorMessage: String? = null,
    val statementDetected: BankConfirmedStatement? = null,
    val isDuplicatePrevented: Boolean = false,
    val isStatementCreatedOrUpdated: Boolean = false,
    val discrepancyMinor: Long = 0L,
    val hasDiscrepancy: Boolean = false,
    val unbilledCount: Int = 0,
    val unbilledTotalMinor: Long = 0L,
    val pendingCount: Int = 0,
    val pendingTotalMinor: Long = 0L,
    val paymentReminderScheduled: Boolean = false,
    val syncTimestamp: Long = System.currentTimeMillis()
)

/**
 * Full reconciliation comparison between bank-reported metrics and local ledger calculations.
 */
data class BankReconciliationComparison(
    val cardId: String,
    val cardNickname: String,
    val bankName: String,
    val lastFourDigits: String?,
    // Billed Statement Comparison
    val bankBilledAmountMinor: Long,
    val localCalculatedBilledMinor: Long,
    val billedDiscrepancyMinor: Long,
    val isBilledReconciled: Boolean,
    // Minimum Amount Due Comparison
    val bankMinDueMinor: Long,
    val localMinDueMinor: Long,
    // Due Date Comparison
    val bankDueDate: Long,
    val localDueDate: Long,
    // Unbilled & Pending
    val unbilledTransactionsCount: Int,
    val unbilledTotalMinor: Long,
    val pendingTransactionsCount: Int,
    val pendingTotalMinor: Long,
    // Available Credit Comparison
    val bankAvailableCreditMinor: Long?,
    val localCalculatedAvailableMinor: Long,
    // Source Origin
    val statementOrigin: InformationOrigin,
    val timestamp: Long = System.currentTimeMillis()
)
