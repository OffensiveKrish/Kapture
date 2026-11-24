package com.creditcardmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.creditcardmanager.app.data.local.entity.AppNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppNotificationDao {

    @Query("SELECT * FROM app_notifications WHERE isDismissed = 0 ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<AppNotificationEntity>>

    @Query("SELECT * FROM app_notifications WHERE isDismissed = 0 ORDER BY timestamp DESC")
    suspend fun getAllNotifications(): List<AppNotificationEntity>

    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    suspend fun getAllNotificationsIncludingDismissed(): List<AppNotificationEntity>

    @Query("SELECT COUNT(*) FROM app_notifications WHERE isRead = 0 AND isDismissed = 0")
    fun getUnreadCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(notification: AppNotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(notifications: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE isDismissed = 0")
    suspend fun markAllAsRead()

    @Query("UPDATE app_notifications SET isDismissed = 1 WHERE id = :id")
    suspend fun dismissNotification(id: String)

    @Query("UPDATE app_notifications SET isDismissed = 1 WHERE isDismissed = 0")
    suspend fun clearAllNotifications()

    @Query("DELETE FROM app_notifications WHERE dedupeKey = :dedupeKey")
    suspend fun deleteByDedupeKey(dedupeKey: String)

    @Query("DELETE FROM app_notifications WHERE dedupeKey LIKE :prefix || '%'")
    suspend fun deleteByDedupeKeyPrefix(prefix: String)

    @Query("DELETE FROM app_notifications WHERE dedupeKey IN (:dedupeKeys)")
    suspend fun deleteByDedupeKeys(dedupeKeys: List<String>)

    @Query("DELETE FROM app_notifications WHERE category = 'CREDIT_UTILIZATION' AND dedupeKey NOT IN (:activeKeys)")
    suspend fun deleteObsoleteUtilizationNotifications(activeKeys: List<String>)

    @Query("DELETE FROM app_notifications WHERE category = 'CREDIT_UTILIZATION'")
    suspend fun deleteAllUtilizationNotifications()

    @Query("UPDATE app_notifications SET isSystemDelivered = :isDelivered, systemDeliveredAt = :deliveredAt, deliveryError = :error WHERE id = :id")
    suspend fun updateDeliveryStatus(id: String, isDelivered: Boolean, deliveredAt: Long?, error: String?)

    @Query("DELETE FROM app_notifications WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)

    @Query("SELECT * FROM app_notifications WHERE id = :id")
    suspend fun getNotificationById(id: String): AppNotificationEntity?

    @Query("SELECT * FROM app_notifications WHERE dedupeKey = :dedupeKey LIMIT 1")
    suspend fun getNotificationByDedupeKey(dedupeKey: String): AppNotificationEntity?
}
