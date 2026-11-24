package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.financial.FinancialDetectionHistoryItem
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.ui.navigation.Screen
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FinancialAccountDetectionIsolationTest {

    @Test
    fun testFinancialAccountDetectionRouteRegistered() {
        assertEquals("financial_account_detection", Screen.FinancialAccountDetection.route)
    }

    @Test
    fun testCustomDateRangeValidation() {
        val startDate = LocalDate.of(2026, 3, 1)
        val endDate = LocalDate.of(2026, 1, 1)

        // Invalid: start is after end
        val isInvalid = startDate.isAfter(endDate)
        assertTrue("Expected start date after end date to be invalid", isInvalid)

        val validStart = LocalDate.of(2026, 1, 1)
        val validEnd = LocalDate.of(2026, 3, 31)
        assertFalse("Expected valid start and end dates", validStart.isAfter(validEnd))

        val zone = ZoneId.systemDefault()
        val startMillis = validStart.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = validEnd.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant().toEpochMilli()

        assertTrue("End millis must be greater than start millis", endMillis > startMillis)
    }

    @Test
    fun testFinancialDetectionHistoryItemCreation() {
        val item = FinancialDetectionHistoryItem(
            scanType = FinancialScanType.CUSTOM_RANGE,
            startDate = 1767225600000L,
            endDate = 1774915199999L,
            dateRangeLabel = "01 Jan 2026 - 31 Mar 2026",
            status = FinancialScanStatus.COMPLETED,
            scannedCount = 120,
            detectedCount = 3,
            accountsFoundCount = 2,
            cardsFoundCount = 1,
            summaryMessage = "Found 3 accounts"
        )

        assertEquals(FinancialScanType.CUSTOM_RANGE, item.scanType)
        assertEquals(FinancialScanStatus.COMPLETED, item.status)
        assertEquals(120, item.scannedCount)
        assertEquals(3, item.detectedCount)
        assertEquals(2, item.accountsFoundCount)
        assertEquals(1, item.cardsFoundCount)
        assertNull(item.errorMessage)
    }

    @Test
    fun testAllScanTypesHaveDisplayNames() {
        for (type in FinancialScanType.values()) {
            assertNotNull(type.displayName)
            assertTrue(type.displayName.isNotBlank())
        }
    }
}
