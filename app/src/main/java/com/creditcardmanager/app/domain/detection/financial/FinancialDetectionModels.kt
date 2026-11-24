package com.creditcardmanager.app.domain.detection.financial

import java.util.UUID

/**
 * Types of financial account detection scans supported by Kapture.
 */
enum class FinancialScanType(val displayName: String) {
    CONTINUOUS("Continuous Monitoring"),
    ALL_TIME("All Available History"),
    PRESET_30_DAYS("Last 30 Days"),
    PRESET_90_DAYS("Last 90 Days"),
    PRESET_180_DAYS("Last 6 Months"),
    CUSTOM_RANGE("Custom Date Range")
}

/**
 * Execution status for financial detection.
 */
enum class FinancialScanStatus {
    IDLE,
    SCANNING,
    COMPLETED,
    FAILED,
    CANCELLED,
    PERMISSION_REQUIRED
}

/**
 * Live state of an in-progress or recently completed financial detection scan.
 */
data class FinancialDetectionState(
    val status: FinancialScanStatus = FinancialScanStatus.IDLE,
    val scanType: FinancialScanType? = null,
    val currentSource: String = "",
    val currentStage: String = "",
    val scannedCount: Int = 0,
    val totalCount: Int = 0,
    val detectedCount: Int = 0,
    val accountsFoundCount: Int = 0,
    val cardsFoundCount: Int = 0,
    val walletsFoundCount: Int = 0,
    val depositsFoundCount: Int = 0,
    val investmentsFoundCount: Int = 0,
    val otherFoundCount: Int = 0,
    val sourcesChecked: List<String> = emptyList(),
    val incompleteSources: List<String> = emptyList(),
    val selectedCategories: List<String> = emptyList(),
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val summaryMessage: String = "",
    val errorMessage: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    val progressPercentage: Int
        get() = if (totalCount > 0) ((scannedCount.toFloat() / totalCount.toFloat()) * 100).toInt().coerceIn(0, 100) else 0
}

/**
 * Persistent historical record of a completed or failed financial detection scan.
 */
data class FinancialDetectionHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val scanType: FinancialScanType,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val dateRangeLabel: String,
    val status: FinancialScanStatus,
    val scannedCount: Int,
    val detectedCount: Int,
    val accountsFoundCount: Int,
    val cardsFoundCount: Int,
    val walletsFoundCount: Int = 0,
    val depositsFoundCount: Int = 0,
    val investmentsFoundCount: Int = 0,
    val otherFoundCount: Int = 0,
    val sourcesChecked: List<String> = emptyList(),
    val incompleteSources: List<String> = emptyList(),
    val categoriesChecked: List<String> = emptyList(),
    val summaryMessage: String,
    val errorMessage: String? = null
)
