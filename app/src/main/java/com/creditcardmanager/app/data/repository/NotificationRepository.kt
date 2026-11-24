package com.creditcardmanager.app.data.repository

import android.content.Context
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NotificationRepository(
    private val db: CreditCardDatabase,
    private val context: Context? = null
) {

    val notificationsFlow: Flow<List<AppNotification>> = db.appNotificationDao()
        .getAllNotificationsFlow()
        .map { list -> list.map { it.toDomain() } }

    val unreadCountFlow: Flow<Int> = db.appNotificationDao().getUnreadCountFlow()

    suspend fun getAllNotifications(includeDismissed: Boolean = false): List<AppNotification> {
        val entities = if (includeDismissed) {
            db.appNotificationDao().getAllNotificationsIncludingDismissed()
        } else {
            db.appNotificationDao().getAllNotifications()
        }
        return entities.map { it.toDomain() }
    }

    suspend fun saveNotification(notification: AppNotification) {
        val finalNotif = if (context != null && !notification.isRead && !notification.isDismissed) {
            val result = NotificationHelper(context).postSystemNotificationForAppNotification(notification)
            if (result.isSuccess) {
                notification.copy(
                    isSystemDelivered = true,
                    systemDeliveredAt = System.currentTimeMillis(),
                    deliveryError = null
                )
            } else {
                notification.copy(
                    isSystemDelivered = false,
                    deliveryError = result.errorMessage
                )
            }
        } else {
            notification
        }
        db.appNotificationDao().insertOrUpdate(finalNotif.toEntity())
    }

    suspend fun saveNotifications(notifications: List<AppNotification>) {
        val helper = context?.let { NotificationHelper(it) }
        val finalNotifications = notifications.map { notif ->
            if (helper != null && !notif.isRead && !notif.isDismissed) {
                val result = helper.postSystemNotificationForAppNotification(notif)
                if (result.isSuccess) {
                    notif.copy(
                        isSystemDelivered = true,
                        systemDeliveredAt = System.currentTimeMillis(),
                        deliveryError = null
                    )
                } else {
                    notif.copy(
                        isSystemDelivered = false,
                        deliveryError = result.errorMessage
                    )
                }
            } else {
                notif
            }
        }
        db.appNotificationDao().insertOrUpdateAll(finalNotifications.map { it.toEntity() })
    }

    suspend fun markAsRead(id: String) {
        db.appNotificationDao().markAsRead(id)
    }

    suspend fun markAllAsRead() {
        db.appNotificationDao().markAllAsRead()
    }

    suspend fun dismissNotification(id: String) {
        val entity = db.appNotificationDao().getNotificationById(id)
        if (entity != null && context != null) {
            NotificationHelper(context).cancelSystemNotificationByDedupeKey(entity.dedupeKey)
        }
        db.appNotificationDao().dismissNotification(id)
    }

    suspend fun clearAll() {
        context?.let { NotificationHelper(it).cancelAllSystemNotifications() }
        db.appNotificationDao().clearAllNotifications()
    }

    suspend fun deleteByDedupeKey(dedupeKey: String) {
        context?.let { NotificationHelper(it).cancelSystemNotificationByDedupeKey(dedupeKey) }
        db.appNotificationDao().deleteByDedupeKey(dedupeKey)
    }

    suspend fun reconcileNotifications(
        evaluated: List<AppNotification>,
        allowSystemNotifications: Boolean = false
    ) {
        val helper = context?.let { NotificationHelper(it) }

        val activeUtilizationKeys = evaluated
            .filter { it.category == NotificationCategory.CREDIT_UTILIZATION }
            .map { it.dedupeKey }

        // 1. Resolve obsolete or false utilization alerts:
        // Any credit utilization notification in the database whose dedupeKey is NOT in the currently active evaluated list
        // (e.g. utilization dropped below threshold or was false legacy util_crit_*) is purged from DB and cancelled from system tray.
        if (activeUtilizationKeys.isEmpty()) {
            if (helper != null) {
                val existingUtil = db.appNotificationDao().getAllNotifications()
                    .filter { it.category == NotificationCategory.CREDIT_UTILIZATION.name }
                for (notif in existingUtil) {
                    helper.cancelSystemNotificationByDedupeKey(notif.dedupeKey)
                }
            }
            db.appNotificationDao().deleteAllUtilizationNotifications()
        } else {
            if (helper != null) {
                val existingUtil = db.appNotificationDao().getAllNotifications()
                    .filter { it.category == NotificationCategory.CREDIT_UTILIZATION.name && it.dedupeKey !in activeUtilizationKeys }
                for (notif in existingUtil) {
                    helper.cancelSystemNotificationByDedupeKey(notif.dedupeKey)
                }
            }
            db.appNotificationDao().deleteObsoleteUtilizationNotifications(activeUtilizationKeys)
        }

        // 2. Resolve obsolete detected accounts notifications if no pending accounts remain:
        val hasPendingAccounts = evaluated.any { it.dedupeKey == "detected_accounts_pending" }
        if (!hasPendingAccounts) {
            helper?.cancelSystemNotificationByDedupeKey("detected_accounts_pending")
            db.appNotificationDao().deleteByDedupeKeyPrefix("detected_accounts_pending")
        }

        // 2a. Resolve batch pending transactions notification if all inbox items are reviewed / cleared:
        val hasPendingTxs = evaluated.any { it.dedupeKey == "detected_txs_batch_pending_review" }
        if (!hasPendingTxs) {
            helper?.cancelSystemNotificationByDedupeKey("detected_txs_batch_pending_review")
            db.appNotificationDao().deleteByDedupeKey("detected_txs_batch_pending_review")
        }

        // 2b. Cleanup legacy redundant multi-day upcoming payment reminders and obsolete batch alerts:
        val allExisting = db.appNotificationDao().getAllNotifications()
        val legacyKeysToDelete = allExisting.filter { entity ->
            (entity.dedupeKey.contains("_stmt_") && entity.dedupeKey.matches(Regex(".*_d\\d+$"))) ||
            (entity.dedupeKey.startsWith("detected_txs_batch_") && entity.dedupeKey != "detected_txs_batch_pending_review")
        }.map { it.dedupeKey }

        // 2c. Resolve obsolete payment reminders when statements are settled / paid off:
        val activePaymentReminderKeys = evaluated
            .filter { it.category == NotificationCategory.PAYMENTS && (it.dedupeKey.startsWith("pay_overdue_") || it.dedupeKey.startsWith("pay_due_today_") || it.dedupeKey.startsWith("pay_upcoming_")) }
            .map { it.dedupeKey }
            .toSet()
        val obsoletePaymentKeys = allExisting.filter { entity ->
            entity.category == NotificationCategory.PAYMENTS.name &&
            (entity.dedupeKey.startsWith("pay_overdue_") || entity.dedupeKey.startsWith("pay_due_today_") || entity.dedupeKey.startsWith("pay_upcoming_")) &&
            entity.dedupeKey !in activePaymentReminderKeys
        }.map { it.dedupeKey }

        // 2d. Resolve obsolete statement cutoff reminders when statement is generated or cutoff has passed:
        val activeCutoffKeys = evaluated
            .filter { it.dedupeKey.startsWith("stmt_cutoff_") }
            .map { it.dedupeKey }
            .toSet()
        val obsoleteCutoffKeys = allExisting.filter { entity ->
            entity.dedupeKey.startsWith("stmt_cutoff_") && entity.dedupeKey !in activeCutoffKeys
        }.map { it.dedupeKey }

        // 2e. Resolve obsolete asset and deposit maturity reminders when matured or archived:
        val activeAssetKeys = evaluated
            .filter { it.category == NotificationCategory.ASSETS_LIABILITIES }
            .map { it.dedupeKey }
            .toSet()
        val obsoleteAssetKeys = allExisting.filter { entity ->
            entity.category == NotificationCategory.ASSETS_LIABILITIES.name && entity.dedupeKey !in activeAssetKeys
        }.map { it.dedupeKey }

        // 2f. Purge aged payment recorded and refund notifications older than 7 days:
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000L
        val agedConfirmationKeys = allExisting.filter { entity ->
            (entity.dedupeKey.startsWith("pay_recorded_") || entity.dedupeKey.startsWith("refund_tx_")) &&
            entity.timestamp < sevenDaysAgo
        }.map { it.dedupeKey }

        // 2g. Resolve obsolete EMI installment reminders when paid or completed:
        val activeEmiKeys = evaluated
            .filter { it.category == NotificationCategory.EMIS && (it.dedupeKey.startsWith("emi_due_") || it.dedupeKey.startsWith("emi_overdue_")) }
            .map { it.dedupeKey }
            .toSet()
        val obsoleteEmiKeys = allExisting.filter { entity ->
            entity.category == NotificationCategory.EMIS.name &&
            (entity.dedupeKey.startsWith("emi_due_") || entity.dedupeKey.startsWith("emi_overdue_")) &&
            entity.dedupeKey !in activeEmiKeys
        }.map { it.dedupeKey }

        val allObsoleteKeys = (legacyKeysToDelete + obsoletePaymentKeys + obsoleteCutoffKeys + obsoleteAssetKeys + agedConfirmationKeys + obsoleteEmiKeys).distinct()
        if (allObsoleteKeys.isNotEmpty()) {
            for (key in allObsoleteKeys) {
                helper?.cancelSystemNotificationByDedupeKey(key)
            }
            db.appNotificationDao().deleteByDedupeKeys(allObsoleteKeys)
        }

        // 3. Post / update system notifications and record delivery metadata in the database:
        val settingsRepo = context?.let { SettingsRepository(it) }
        val isQuietEnabled = settingsRepo?.isQuietHoursEnabledFlow?.first() ?: false
        val startHour = settingsRepo?.quietHoursStartHourFlow?.first() ?: 22
        val endHour = settingsRepo?.quietHoursEndHourFlow?.first() ?: 8
        val isQuietActive = isQuietEnabled && (helper?.isQuietHoursActive(startHour, endHour) ?: false)

        val undeliveredNotifs = if (allowSystemNotifications && helper != null) {
            evaluated.filter { !it.isRead && !it.isDismissed && !it.isSystemDelivered }
        } else {
            emptyList()
        }

        // Apply rate-limiting & batch throttling:
        // Never blast more than 2 individual notifications in a single cycle!
        val maxIndividualAlerts = 2
        val toDeliverIndividually = undeliveredNotifs
            .sortedWith(compareByDescending<com.creditcardmanager.app.domain.model.AppNotification> { it.severity.ordinal }.thenByDescending { it.timestamp })
            .take(maxIndividualAlerts)
            .toSet()

        val deliveredIds = mutableSetOf<String>()
        val deliveryErrors = mutableMapOf<String, String>()

        for (notif in toDeliverIndividually) {
            val result = helper?.postSystemNotificationForAppNotification(notif, isQuietHours = isQuietActive)
            if (result?.isSuccess == true) {
                deliveredIds.add(notif.id)
            } else if (result != null) {
                deliveryErrors[notif.id] = result.errorMessage ?: "Delivery failed"
            }
        }

        // If there were additional pending notifications beyond the cap, post a single digest alert
        val remainingUndelivered = undeliveredNotifs.filter { it.id !in deliveredIds && it.id !in deliveryErrors }
        if (remainingUndelivered.size > 1 && helper != null) {
            val summaryDedupeKey = "consolidated_batch_summary"
            val summaryNotif = com.creditcardmanager.app.domain.model.AppNotification(
                id = java.util.UUID.randomUUID().toString(),
                dedupeKey = summaryDedupeKey,
                category = NotificationCategory.SYSTEM_SYNC,
                severity = NotificationSeverity.INFO,
                title = "Kapture Notifications",
                message = "${undeliveredNotifs.size} financial updates require your attention. Tap to view Notification Center.",
                timestamp = System.currentTimeMillis(),
                isRead = false,
                isDismissed = false,
                isSystemDelivered = true,
                systemDeliveredAt = System.currentTimeMillis(),
                actionType = NotificationActionType.NONE,
                actionLabel = "Open",
                actionTargetRoute = "notifications_center"
            )
            helper.postSystemNotificationForAppNotification(summaryNotif, isQuietHours = isQuietActive)
            // Mark remaining as delivered so they do not spam future background cycles
            for (rem in remainingUndelivered) {
                deliveredIds.add(rem.id)
            }
        }

        val finalEvaluated = evaluated.map { notif ->
            if (notif.id in deliveredIds) {
                notif.copy(
                    isSystemDelivered = true,
                    systemDeliveredAt = System.currentTimeMillis(),
                    deliveryError = null
                )
            } else if (notif.id in deliveryErrors) {
                notif.copy(
                    isSystemDelivered = false,
                    deliveryError = deliveryErrors[notif.id]
                )
            } else {
                notif
            }
        }

        if (finalEvaluated.isNotEmpty()) {
            db.appNotificationDao().insertOrUpdateAll(finalEvaluated.map { it.toEntity() })
        }
    }

    suspend fun deleteNotificationsForCard(cardId: String) {
        val notifications = db.appNotificationDao().getAllNotificationsIncludingDismissed().filter { it.cardId == cardId }
        val helper = context?.let { NotificationHelper(it) }
        for (notif in notifications) {
            helper?.cancelSystemNotificationByDedupeKey(notif.dedupeKey)
        }
        db.appNotificationDao().deleteByCardId(cardId)
    }
}

