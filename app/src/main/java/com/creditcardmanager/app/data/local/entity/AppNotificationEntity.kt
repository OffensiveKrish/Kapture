package com.creditcardmanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity

@Entity(
    tableName = "app_notifications",
    indices = [
        Index("dedupeKey", unique = true),
        Index("category"),
        Index("isRead"),
        Index("isDismissed"),
        Index("timestamp")
    ]
)
data class AppNotificationEntity(
    @PrimaryKey
    val id: String,
    val dedupeKey: String,
    val category: String,
    val severity: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean,
    val isActionRequired: Boolean,
    val cardId: String?,
    val cardBankName: String?,
    val cardNickname: String?,
    val cardLastFour: String?,
    val cardColorHex: String?,
    val amountMinor: Long?,
    val currencyCode: String,
    val deadlineTimestamp: Long?,
    val actionType: String,
    val actionLabel: String?,
    val actionTargetRoute: String?,
    val statementId: String?,
    val transactionId: String?,
    val emiId: String?,
    val isDismissed: Boolean = false,
    val isSystemDelivered: Boolean = false,
    val systemDeliveredAt: Long? = null,
    val deliveryError: String? = null,
    val eventClassification: String? = null,
    val transactionStatus: String? = null,
    val merchantOrSender: String? = null,
    val accountOrCardIdentifier: String? = null
)

fun AppNotificationEntity.toDomain(): AppNotification = AppNotification(
    id = id,
    dedupeKey = dedupeKey,
    category = runCatching { NotificationCategory.valueOf(category) }.getOrDefault(NotificationCategory.SYSTEM_SYNC),
    severity = runCatching { NotificationSeverity.valueOf(severity) }.getOrDefault(NotificationSeverity.INFO),
    title = title,
    message = message,
    timestamp = timestamp,
    isRead = isRead,
    isActionRequired = isActionRequired,
    cardId = cardId,
    cardBankName = cardBankName,
    cardNickname = cardNickname,
    cardLastFour = cardLastFour,
    cardColorHex = cardColorHex,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    deadlineTimestamp = deadlineTimestamp,
    actionType = runCatching { NotificationActionType.valueOf(actionType) }.getOrDefault(NotificationActionType.NONE),
    actionLabel = actionLabel,
    actionTargetRoute = actionTargetRoute,
    statementId = statementId,
    transactionId = transactionId,
    emiId = emiId,
    isDismissed = isDismissed,
    isSystemDelivered = isSystemDelivered,
    systemDeliveredAt = systemDeliveredAt,
    deliveryError = deliveryError,
    eventClassification = eventClassification,
    transactionStatus = transactionStatus,
    merchantOrSender = merchantOrSender,
    accountOrCardIdentifier = accountOrCardIdentifier
)

fun AppNotification.toEntity(): AppNotificationEntity = AppNotificationEntity(
    id = id,
    dedupeKey = dedupeKey,
    category = category.name,
    severity = severity.name,
    title = title,
    message = message,
    timestamp = timestamp,
    isRead = isRead,
    isActionRequired = isActionRequired,
    cardId = cardId,
    cardBankName = cardBankName,
    cardNickname = cardNickname,
    cardLastFour = cardLastFour,
    cardColorHex = cardColorHex,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    deadlineTimestamp = deadlineTimestamp,
    actionType = actionType.name,
    actionLabel = actionLabel,
    actionTargetRoute = actionTargetRoute,
    statementId = statementId,
    transactionId = transactionId,
    emiId = emiId,
    isDismissed = isDismissed,
    isSystemDelivered = isSystemDelivered,
    systemDeliveredAt = systemDeliveredAt,
    deliveryError = deliveryError,
    eventClassification = eventClassification,
    transactionStatus = transactionStatus,
    merchantOrSender = merchantOrSender,
    accountOrCardIdentifier = accountOrCardIdentifier
)
