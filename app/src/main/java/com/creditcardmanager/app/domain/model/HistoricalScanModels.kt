package com.creditcardmanager.app.domain.model

data class FinancialScanSummary(
    val totalScanned: Int = 0,
    val transactionsTotal: Int = 0,
    val transactionsNew: Int = 0,
    val transactionsExisting: Int = 0,
    val debitsCount: Int = 0,
    val creditsCount: Int = 0,
    val refundsCount: Int = 0,
    val upiCount: Int = 0,
    val emiCount: Int = 0,
    val statementsTotal: Int = 0,
    val statementsNew: Int = 0,
    val statementsExisting: Int = 0,
    val accountsTotal: Int = 0,
    val accountsNew: Int = 0,
    val accountsExisting: Int = 0,
    val skippedCount: Int = 0,
    val failedCount: Int = 0,
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val detectedStatements: List<com.creditcardmanager.app.domain.detection.DetectedStatement> = emptyList(),
    val detectedAccounts: List<DetectedAccount> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * State representation for historical data auto-detection across SMS, banking notifications, and email.
 */
sealed class HistoricalScanState {
    data object Idle : HistoricalScanState()

    data class Scanning(
        val source: String,
        val progress: Int,
        val total: Int,
        val scannedCount: Int,
        val detectedCount: Int,
        val skippedCount: Int,
        val failedCount: Int,
        val categoryBreakdown: Map<String, Int> = emptyMap(),
        val summary: FinancialScanSummary = FinancialScanSummary()
    ) : HistoricalScanState()

    data class Completed(
        val scannedCount: Int,
        val detectedCount: Int,
        val skippedCount: Int,
        val failedCount: Int,
        val categoryBreakdown: Map<String, Int> = emptyMap(),
        val timestamp: Long = System.currentTimeMillis(),
        val summary: FinancialScanSummary = FinancialScanSummary()
    ) : HistoricalScanState()

    data class Failed(
        val error: String,
        val timestamp: Long = System.currentTimeMillis()
    ) : HistoricalScanState()

    data class PermissionRequired(
        val requiredPermissions: List<String>
    ) : HistoricalScanState()
}

/**
 * Result data holder for historical data scanning.
 */
data class HistoricalScanResult(
    val totalScanned: Int,
    val newlyDetected: Int,
    val skippedDuplicatesOrIrrelevant: Int,
    val failedCount: Int,
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis(),
    val summary: FinancialScanSummary = FinancialScanSummary()
)
