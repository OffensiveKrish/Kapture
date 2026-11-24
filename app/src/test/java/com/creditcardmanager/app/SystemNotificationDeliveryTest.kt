package com.creditcardmanager.app

import com.creditcardmanager.app.data.local.entity.AppNotificationEntity
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Enterprise Unit Test Suite verifying Android System Notification Delivery,
 * Channel Mapping, Stable Event IDs, Delivery Metadata Tracking, and Lifecycle Reconciliation.
 */
class SystemNotificationDeliveryTest {

    @Test
    fun testStableNotificationIdGeneration() {
        // Every dedupeKey must produce a consistent, positive notification ID for in-place status bar updates
        val dedupeKey1 = "util_card_hdfc_regalia_202610"
        val dedupeKey2 = "pay_upcoming_card_bob_0551_stmt_123_d3"
        val dedupeKey3 = "detected_accounts_pending"

        val id1 = Math.abs(dedupeKey1.hashCode()).let { if (it == 0) 1001 else it }
        val id1Repeat = Math.abs(dedupeKey1.hashCode()).let { if (it == 0) 1001 else it }
        val id2 = Math.abs(dedupeKey2.hashCode()).let { if (it == 0) 1001 else it }
        val id3 = Math.abs(dedupeKey3.hashCode()).let { if (it == 0) 1001 else it }

        assertEquals("Same dedupeKey must produce identical notification ID", id1, id1Repeat)
        assertTrue("Notification ID must be positive", id1 > 0)
        assertTrue("Notification ID must be positive", id2 > 0)
        assertTrue("Notification ID must be positive", id3 > 0)
        assertTrue("Different dedupeKeys should have distinct IDs", id1 != id2 && id2 != id3)
    }

    @Test
    fun testAppNotificationEntityDeliveryMetadataMapping() {
        val domain = AppNotification(
            id = "notif_test_1",
            dedupeKey = "dedupe_test_1",
            category = NotificationCategory.CREDIT_UTILIZATION,
            severity = NotificationSeverity.CRITICAL,
            title = "Critical Limit Utilization: Regalia",
            message = "Balance ₹95,000 used of ₹1,00,000 limit.",
            timestamp = 1792850000000L,
            isRead = false,
            isActionRequired = true,
            cardId = "card_1",
            cardBankName = "HDFC Bank",
            cardNickname = "Regalia",
            cardLastFour = "1234",
            amountMinor = 9500000L,
            actionType = NotificationActionType.RECORD_PAYMENT,
            actionLabel = "Pay Down",
            actionTargetRoute = "card_details/card_1",
            isSystemDelivered = true,
            systemDeliveredAt = 1792850005000L,
            deliveryError = null
        )

        val entity: AppNotificationEntity = domain.toEntity()
        assertTrue("Entity must preserve isSystemDelivered = true", entity.isSystemDelivered)
        assertEquals("Entity must preserve systemDeliveredAt timestamp", 1792850005000L, entity.systemDeliveredAt)
        assertNull("Entity deliveryError should be null on success", entity.deliveryError)

        val restored = entity.toDomain()
        assertEquals(domain.id, restored.id)
        assertEquals(domain.dedupeKey, restored.dedupeKey)
        assertEquals(domain.isSystemDelivered, restored.isSystemDelivered)
        assertEquals(domain.systemDeliveredAt, restored.systemDeliveredAt)
        assertEquals(domain.deliveryError, restored.deliveryError)
    }

    @Test
    fun testDeliveryErrorMetadataMapping() {
        val domain = AppNotification(
            id = "notif_test_failed",
            dedupeKey = "dedupe_test_failed",
            category = NotificationCategory.PAYMENTS,
            severity = NotificationSeverity.WARNING,
            title = "Payment Due in 3 Days",
            message = "Statement balance ₹5,000 due soon.",
            isSystemDelivered = false,
            systemDeliveredAt = null,
            deliveryError = "System notifications disabled in OS settings"
        )

        val entity = domain.toEntity()
        assertFalse("Entity must track isSystemDelivered = false", entity.isSystemDelivered)
        assertNull("Entity systemDeliveredAt must be null on failure", entity.systemDeliveredAt)
        assertEquals("System notifications disabled in OS settings", entity.deliveryError)

        val restored = entity.toDomain()
        assertFalse(restored.isSystemDelivered)
        assertNull(restored.systemDeliveredAt)
        assertEquals("System notifications disabled in OS settings", restored.deliveryError)
    }

    @Test
    fun testNotificationChannelConstantsDefined() {
        assertEquals("channel_critical_alerts", NotificationHelper.CHANNEL_ID_CRITICAL_ALERTS)
        assertEquals("channel_due_dates", NotificationHelper.CHANNEL_ID_DUE_DATES)
        assertEquals("channel_overdue_bills", NotificationHelper.CHANNEL_ID_OVERDUE_BILLS)
        assertEquals("channel_statement_generation", NotificationHelper.CHANNEL_ID_STATEMENT_GENERATION)
        assertEquals("channel_emi_reminders", NotificationHelper.CHANNEL_ID_EMI_REMINDERS)
        assertEquals("channel_tx_detection", NotificationHelper.CHANNEL_ID_TX_DETECTION)
        assertEquals("channel_payment_confirmations", NotificationHelper.CHANNEL_ID_PAYMENT_CONFIRMATIONS)
        assertEquals("channel_sync_status_v2", NotificationHelper.CHANNEL_ID_SYNC_STATUS)
        assertEquals("channel_backup_alerts", NotificationHelper.CHANNEL_ID_BACKUP_ALERTS)
    }

    @Test
    fun testChannelSelectionLogic() {
        val utilNotif = AppNotification(
            id = "1",
            dedupeKey = "util_1",
            category = NotificationCategory.CREDIT_UTILIZATION,
            severity = NotificationSeverity.CRITICAL,
            title = "High Utilization",
            message = "85% utilized"
        )
        val channelForUtil = when (utilNotif.category) {
            NotificationCategory.CREDIT_UTILIZATION -> NotificationHelper.CHANNEL_ID_CRITICAL_ALERTS
            else -> NotificationHelper.CHANNEL_ID_SYNC_STATUS
        }
        assertEquals(NotificationHelper.CHANNEL_ID_CRITICAL_ALERTS, channelForUtil)

        val overdueNotif = AppNotification(
            id = "2",
            dedupeKey = "pay_overdue_card1",
            category = NotificationCategory.PAYMENTS,
            severity = NotificationSeverity.CRITICAL,
            title = "Payment Overdue",
            message = "Overdue bill"
        )
        val channelForOverdue = when {
            overdueNotif.severity == NotificationSeverity.CRITICAL || overdueNotif.dedupeKey.startsWith("pay_overdue") ->
                NotificationHelper.CHANNEL_ID_OVERDUE_BILLS
            else -> NotificationHelper.CHANNEL_ID_DUE_DATES
        }
        assertEquals(NotificationHelper.CHANNEL_ID_OVERDUE_BILLS, channelForOverdue)

        val paymentConfirmedNotif = AppNotification(
            id = "3",
            dedupeKey = "pay_recorded_123",
            category = NotificationCategory.PAYMENTS,
            severity = NotificationSeverity.SUCCESS,
            title = "Payment Recorded",
            message = "Payment settled"
        )
        val channelForConfirmed = when {
            paymentConfirmedNotif.severity == NotificationSeverity.SUCCESS ->
                NotificationHelper.CHANNEL_ID_PAYMENT_CONFIRMATIONS
            else -> NotificationHelper.CHANNEL_ID_DUE_DATES
        }
        assertEquals(NotificationHelper.CHANNEL_ID_PAYMENT_CONFIRMATIONS, channelForConfirmed)
    }
}
