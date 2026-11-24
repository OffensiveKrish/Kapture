package com.creditcardmanager.app.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CreditCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleCardReminders(
        card: CreditCard,
        hideAmounts: Boolean = false,
        reminderHour: Int = 9,
        reminderMinute: Int = 0,
        advanceDays: List<Int>? = null
    ) {
        val daysToSchedule = advanceDays ?: card.reminderDaysBeforeDue
        if (!card.remindersEnabled || card.isArchived) {
            cancelCardReminders(card.id, daysToSchedule)
            return
        }

        val currentStmtDate = BillingCycleEngine.calculateCurrentStatementDate(card)
        var dueDate = BillingCycleEngine.calculatePaymentDueDate(card, currentStmtDate)
        if (dueDate < System.currentTimeMillis()) {
            val nextStmtDate = BillingCycleEngine.calculateNextStatementDate(card, currentStmtDate)
            dueDate = BillingCycleEngine.calculatePaymentDueDate(card, nextStmtDate)
        }

        for (daysBefore in daysToSchedule) {
            val reminderCal = Calendar.getInstance().apply {
                timeInMillis = dueDate
                add(Calendar.DAY_OF_MONTH, -daysBefore)
                set(Calendar.HOUR_OF_DAY, reminderHour)
                set(Calendar.MINUTE, reminderMinute)
                set(Calendar.SECOND, 0)
            }

            if (reminderCal.timeInMillis > System.currentTimeMillis()) {
                val requestCode = (card.id.hashCode() * 31) + daysBefore
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("cardId", card.id)
                    putExtra("cardName", card.nickname)
                    putExtra("daysBefore", daysBefore)
                    putExtra("hideAmounts", hideAmounts)
                }

                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            reminderCal.timeInMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            reminderCal.timeInMillis,
                            pendingIntent
                        )
                    }
                } catch (_: SecurityException) {
                    // Fallback if SCHEDULE_EXACT_ALARM is restricted
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        reminderCal.timeInMillis,
                        pendingIntent
                    )
                }
            }
        }
    }

    fun cancelCardReminders(cardId: String, daysList: List<Int> = listOf(30, 21, 14, 10, 7, 5, 3, 2, 1, 0)) {
        for (daysBefore in daysList) {
            val requestCode = (cardId.hashCode() * 31) + daysBefore
            val intent = Intent(context, ReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val cardId = intent.getStringExtra("cardId") ?: ""
        val cardName = intent.getStringExtra("cardName") ?: "Credit Card"
        val daysBefore = intent.getIntExtra("daysBefore", 0)
        val hideAmounts = intent.getBooleanExtra("hideAmounts", false)

        val pendingResult = goAsync()
        // Check if latest statement is already settled or card has no balance before showing notification
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (cardId.isNotBlank()) {
                    val db = CreditCardDatabase.getInstance(context)
                    val cardEntity = db.creditCardDao().getCardById(cardId)
                    if (cardEntity == null || cardEntity.isArchived || !cardEntity.remindersEnabled) {
                        return@launch
                    }

                    val card = cardEntity.toDomain()
                    val payments = db.paymentDao().getPaymentsForCard(cardId).map { it.toDomain() }
                    val txs = db.transactionDao().getTransactionsForCard(cardId).map { it.toDomain() }

                    val currentBalance = com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
                        .calculateEstimatedCurrentBalance(card, txs, payments)

                    if (currentBalance <= 0L) {
                        // Card is fully paid / has zero outstanding balance; do not spam user
                        return@launch
                    }

                    var remainingAmount = currentBalance
                    var statementId: String? = null
                    var minDue = (currentBalance * 5) / 100 // standard 5% min due

                    val stmts = db.statementDao().getStatementsForCard(cardId)
                    val latest = stmts.maxByOrNull { it.statementDate }
                    if (latest != null) {
                        if (latest.isSettled) {
                            // Statement already marked settled
                            return@launch
                        }

                        val stmtPayments = payments.filter {
                            it.paymentStatus == com.creditcardmanager.app.domain.model.PaymentStatus.COMPLETED &&
                            (it.statementId == latest.id || it.paymentDate >= latest.statementDate)
                        }
                        val remaining = com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
                            .calculateRemainingStatementBalance(latest.toDomain(), stmtPayments)

                        if (remaining <= 0L) {
                            // Statement balance covered by payments; do not send reminder
                            return@launch
                        }
                        remainingAmount = remaining
                        statementId = latest.id
                        if (latest.minimumAmountDueMinor > 0L) {
                            minDue = latest.minimumAmountDueMinor
                        }
                    }

                    val currentStmtDate = BillingCycleEngine.calculateCurrentStatementDate(card)
                    val dueDate = BillingCycleEngine.calculatePaymentDueDate(card, currentStmtDate)

                    val helper = NotificationHelper(context)
                    when {
                        daysBefore < 0 -> {
                            helper.showOverdueBillNotification(
                                card = card,
                                amountMinor = remainingAmount,
                                overdueDays = Math.abs(daysBefore),
                                statementId = statementId,
                                hideSensitive = hideAmounts
                            )
                        }
                        daysBefore == 0 -> {
                            helper.showDueTodayBillNotification(
                                card = card,
                                amountMinor = remainingAmount,
                                minimumAmountMinor = minDue,
                                statementId = statementId,
                                hideSensitive = hideAmounts
                            )
                        }
                        else -> {
                            helper.showUpcomingBillDueNotification(
                                card = card,
                                amountMinor = remainingAmount,
                                minimumAmountMinor = minDue,
                                dueDateEpochMs = dueDate,
                                daysBefore = daysBefore,
                                statementId = statementId,
                                hideSensitive = hideAmounts
                            )
                        }
                    }
                } else {
                    val title = when (daysBefore) {
                        0 -> "Payment Due Today!"
                        1 -> "Payment Due Tomorrow!"
                        else -> "Payment Due in $daysBefore Days"
                    }
                    val message = "Upcoming bill payment due for $cardName. Tap to view details and settle."

                    val helper = NotificationHelper(context)
                    helper.showReminderNotification(
                        notificationId = cardName.hashCode() + daysBefore,
                        title = title,
                        message = message
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in listOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_TIME_CHANGED
            )
        ) {
            val pendingResult = goAsync()
            // Reschedule reminders for all active cards
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = CreditCardDatabase.getInstance(context)
                    val cards = db.creditCardDao().getAllCards().map { it.toDomain() }
                    val scheduler = ReminderScheduler(context)
                    for (card in cards) {
                        if (card.remindersEnabled && !card.isArchived) {
                            scheduler.scheduleCardReminders(card)
                        }
                    }

                    // Reschedule Financial Vault document reminders
                    VaultReminderScheduler.rescheduleAll(context)

                    // Enqueue immediate transaction recovery after reboot
                    val recoveryRequest = androidx.work.OneTimeWorkRequestBuilder<com.creditcardmanager.app.data.worker.TransactionRecoveryWorker>().build()
                    androidx.work.WorkManager.getInstance(context).enqueue(recoveryRequest)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
