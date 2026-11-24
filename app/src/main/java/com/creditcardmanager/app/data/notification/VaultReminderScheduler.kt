package com.creditcardmanager.app.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.domain.model.FinancialVaultDocument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar

object VaultReminderScheduler {

    private const val REQUEST_CODE_OFFSET = 7719

    fun getRequestCode(docId: String): Int {
        return Math.abs((docId.hashCode() * 31) + REQUEST_CODE_OFFSET)
    }

    fun scheduleDocumentReminder(context: Context, doc: FinancialVaultDocument) {
        if (!doc.hasReminder || doc.expiryDate == null) {
            cancelDocumentReminder(context, doc.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        // Reminder date defaults to 7 days before expiry at 9:00 AM
        val targetReminderTime = if (doc.reminderDate != null && doc.reminderDate > now) {
            doc.reminderDate
        } else {
            val cal = Calendar.getInstance().apply {
                timeInMillis = doc.expiryDate
                add(Calendar.DAY_OF_MONTH, -7)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            if (cal.timeInMillis <= now && doc.expiryDate > now) {
                // If 7 days before is already in the past but expiry is in future, remind tomorrow at 9 AM
                Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 9)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                }.timeInMillis
            } else {
                cal.timeInMillis
            }
        }

        if (targetReminderTime <= now) {
            // Already expired / past due
            return
        }

        val intent = Intent(context, VaultReminderReceiver::class.java).apply {
            putExtra("extra_vault_doc_id", doc.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            getRequestCode(doc.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetReminderTime,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    targetReminderTime,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                targetReminderTime,
                pendingIntent
            )
        }
    }

    fun cancelDocumentReminder(context: Context, docId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VaultReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            getRequestCode(docId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun rescheduleAll(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = CreditCardDatabase.getInstance(context)
                val allDocs = db.financialVaultDao().getAllDocuments()
                allDocs.firstOrNull()?.forEach { entity ->
                    val doc = entity.toDomain()
                    if (doc.hasReminder && doc.expiryDate != null) {
                        scheduleDocumentReminder(context, doc)
                    }
                }
            } catch (_: Exception) {}
        }
    }
}

class VaultReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val docId = intent.getStringExtra("extra_vault_doc_id") ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = CreditCardDatabase.getInstance(context)
                val entity = db.financialVaultDao().getDocumentById(docId) ?: return@launch
                val doc = entity.toDomain()

                if (!doc.hasReminder || doc.expiryDate == null) return@launch

                val exp = doc.getExpiryStatus()
                val daysRemaining = if (exp != null) {
                    when (exp) {
                        is com.creditcardmanager.app.domain.model.ExpiryStatus.EXPIRED -> -exp.daysAgo
                        is com.creditcardmanager.app.domain.model.ExpiryStatus.EXPIRING_CRITICAL -> exp.daysLeft
                        is com.creditcardmanager.app.domain.model.ExpiryStatus.EXPIRING_SOON -> exp.daysLeft
                        is com.creditcardmanager.app.domain.model.ExpiryStatus.VALID -> exp.daysLeft
                    }
                } else 0

                val notificationHelper = NotificationHelper(context)
                notificationHelper.showVaultReminderNotification(
                    docId = doc.id,
                    docTitle = doc.title,
                    institutionName = doc.institutionName,
                    daysRemaining = daysRemaining,
                    originalLocation = doc.originalLocation
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
