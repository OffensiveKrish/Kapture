package com.creditcardmanager.app.data.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.creditcardmanager.app.MainActivity
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialScanSummary
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Kapture Notification Design System & Dispatcher.
 * Complies with Android 8.0+ notification channels, Android 13+ runtime permissions,
 * lock-screen privacy guards, semantic styling, and functional PendingIntent deep-linking.
 */
class NotificationHelper(private val context: Context) {

    private val appLogoBitmap: Bitmap? by lazy {
        try {
            BitmapFactory.decodeResource(context.resources, R.drawable.app_logo)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        // Notification Channel Groups
        const val GROUP_ID_BILLS = "group_bills_reminders"
        const val GROUP_ID_ACTIVITY = "group_card_activity"
        const val GROUP_ID_SYSTEM = "group_system_maintenance"

        // Notification Channels (Google Play policy & granular user control compliant)
        const val CHANNEL_ID_CRITICAL_ALERTS = "channel_critical_alerts"
        const val CHANNEL_ID_DUE_DATES = "channel_due_dates"
        const val CHANNEL_ID_OVERDUE_BILLS = "channel_overdue_bills"
        const val CHANNEL_ID_STATEMENT_GENERATION = "channel_statement_generation"
        const val CHANNEL_ID_EMI_REMINDERS = "channel_emi_reminders"
        const val CHANNEL_ID_TX_DETECTION = "channel_tx_detection"
        const val CHANNEL_ID_PAYMENT_CONFIRMATIONS = "channel_payment_confirmations"
        const val CHANNEL_ID_SYNC_STATUS = "channel_sync_status_v2"
        const val CHANNEL_ID_BACKUP_ALERTS = "channel_backup_alerts"
        const val CHANNEL_ID_VAULT_REMINDERS = "channel_vault_reminders"
        const val CHANNEL_ID_APP_UPDATES = "channel_app_updates"

        // Legacy / Backward compatibility channel
        const val CHANNEL_ID_REMINDERS = "channel_cc_reminders"

        // Notification Grouping Keys (for neat collapsing in drawer)
        const val GROUP_KEY_BILLS = "com.creditcardmanager.app.NOTIF_GROUP_BILLS"
        const val GROUP_KEY_TX = "com.creditcardmanager.app.NOTIF_GROUP_TX"
        const val GROUP_KEY_ACTIVITY = "com.creditcardmanager.app.NOTIF_GROUP_ACTIVITY"
        const val GROUP_KEY_SYSTEM = "com.creditcardmanager.app.NOTIF_GROUP_SYSTEM"
        const val SUMMARY_NOTIFICATION_ID_BILLS = 9901
        const val SUMMARY_NOTIFICATION_ID_TX = 9902
        private val recentNotificationTimestamps = java.util.concurrent.ConcurrentHashMap<String, Long>()

        // Intent Actions for 1-Tap Notification Interactions
        const val ACTION_SAVE_DETECTED_TRANSACTION = "com.creditcardmanager.app.ACTION_SAVE_DETECTED_TRANSACTION"
        const val ACTION_DISMISS_DETECTED_TRANSACTION = "com.creditcardmanager.app.ACTION_DISMISS_DETECTED_TRANSACTION"
        const val ACTION_SNOOZE_REMINDER = "com.creditcardmanager.app.ACTION_SNOOZE_REMINDER"

        // Intent Extras
        const val EXTRA_RECOMMENDATION_ID = "extra_recommendation_id"
        const val EXTRA_TX_ID = "extra_tx_id"
        const val EXTRA_AMOUNT_MINOR = "extra_amount_minor"
        const val EXTRA_CURRENCY_CODE = "extra_currency_code"
        const val EXTRA_MERCHANT = "extra_merchant"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_CARD_ID = "extra_card_id"
        const val EXTRA_CARD_NAME = "extra_card_name"
        const val EXTRA_CARD_SUFFIX = "extra_card_suffix"
        const val EXTRA_TX_TYPE = "extra_tx_type"
        const val EXTRA_TX_DATE = "extra_tx_date"
        const val EXTRA_REF_NUMBER = "extra_ref_number"
        const val EXTRA_RAW_TEXT = "extra_raw_text"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_IS_EMI = "extra_is_emi"
        const val EXTRA_EMI_TENURE = "extra_emi_tenure"
        const val EXTRA_DAYS_BEFORE = "extra_days_before"
        const val EXTRA_STATEMENT_ID = "statement_id"

        // Kapture Brand & Semantic Accent Colors
        val COLOR_BRAND_NAVY = 0xFF7938F5.toInt()    // Kapture primary brand purple
        val COLOR_SUCCESS_EMERALD = 0xFF059669.toInt()
        val COLOR_WARNING_AMBER = 0xFFD97706.toInt()
        val COLOR_URGENT_CRIMSON = 0xFFDC2626.toInt()

        /**
         * Derives a stable notification ID for payment reminders consistent with NotificationCenterEngine dedupe keys.
         * Prevents dual notification drawer entries between ReminderScheduler alarms and NotificationRepository reconciliation.
         */
        fun getPaymentReminderNotificationId(cardId: String, statementId: String?, type: String): Int {
            val dedupeKey = "${type}_${cardId}_stmt_${statementId ?: "unlinked"}"
            return Math.abs(dedupeKey.hashCode()).let { if (it == 0) 1001 else it }
        }

        /**
         * Checks if current device time falls within the user-specified quiet hours interval.
         */
        fun isQuietHoursActive(
            startHour: Int = 22,
            endHour: Int = 8,
            currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        ): Boolean {
            return if (startHour <= endHour) {
                currentHour in startHour until endHour
            } else {
                currentHour >= startHour || currentHour < endHour
            }
        }
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Channel Groups
            val groupBills = NotificationChannelGroup(GROUP_ID_BILLS, "Bill Reminders & Payment Deadlines")
            val groupActivity = NotificationChannelGroup(GROUP_ID_ACTIVITY, "Transactions & Card Activity")
            val groupSystem = NotificationChannelGroup(GROUP_ID_SYSTEM, "System, Sync & Security")
            manager.createNotificationChannelGroups(listOf(groupBills, groupActivity, groupSystem))
            try {
                manager.deleteNotificationChannel("channel_sync_status")
            } catch (_: Exception) {}

            // 2. Granular Notification Channels
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ID_CRITICAL_ALERTS,
                    "Critical Financial Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Urgent alerts for credit limit overshoots, critical utilization (80%+), and severe card anomalies"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 400, 200, 400)
                    enableLights(true)
                    lightColor = COLOR_URGENT_CRIMSON
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_DUE_DATES,
                    "Upcoming Due Dates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Timely reminders for upcoming credit card bill due dates (7, 3, 1 days prior)"
                    enableVibration(true)
                    enableLights(true)
                    lightColor = COLOR_BRAND_NAVY
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_OVERDUE_BILLS,
                    "Overdue Bills",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Urgent high-priority alerts when payment due dates have lapsed"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 350, 150, 350)
                    enableLights(true)
                    lightColor = COLOR_URGENT_CRIMSON
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_STATEMENT_GENERATION,
                    "Statement Generation",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Alerts when a new monthly credit card billing statement is generated"
                    enableVibration(true)
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_EMI_REMINDERS,
                    "EMI Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Upcoming installment alerts, conversion notices, and amortization updates"
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_TX_DETECTION,
                    "Transaction Detection",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_ACTIVITY
                    description = "Instant heads-up notifications with 1-tap Save & Dismiss when a transaction is detected"
                    enableVibration(true)
                    enableLights(true)
                    lightColor = COLOR_BRAND_NAVY
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_PAYMENT_CONFIRMATIONS,
                    "Payment Confirmations",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = GROUP_ID_ACTIVITY
                    description = "Confirmations when credit card bill payments are recorded or reconciled"
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_SYNC_STATUS,
                    "Sync Status",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = GROUP_ID_SYSTEM
                    description = "Background cloud sync updates and reconciliation results"
                    setShowBadge(true)
                },
                NotificationChannel(
                    CHANNEL_ID_BACKUP_ALERTS,
                    "Backup Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = GROUP_ID_SYSTEM
                    description = "Automated Google Drive and local backup status alerts"
                },
                NotificationChannel(
                    CHANNEL_ID_VAULT_REMINDERS,
                    "Document & Policy Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Timely reminders for insurance policy renewals, fixed deposit maturities, and financial vault documents"
                    enableVibration(true)
                    enableLights(true)
                    lightColor = COLOR_BRAND_NAVY
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
                },
                NotificationChannel(
                    CHANNEL_ID_APP_UPDATES,
                    "App Updates & Releases",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    group = GROUP_ID_SYSTEM
                    description = "Alerts when a newer version of Kapture is available on GitHub"
                    enableLights(true)
                    lightColor = COLOR_BRAND_NAVY
                },
                NotificationChannel(
                    CHANNEL_ID_REMINDERS,
                    "General Reminders (Legacy)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    group = GROUP_ID_BILLS
                    description = "Due date reminders, statement dates, and annual fee waiver alerts"
                    enableVibration(true)
                }
            )

            manager.createNotificationChannels(channels)
        }
    }

    fun isQuietHoursActive(startHour: Int = 22, endHour: Int = 8): Boolean =
        Companion.isQuietHoursActive(startHour, endHour)

    fun getPaymentReminderNotificationId(cardId: String, statementId: String?, type: String): Int =
        Companion.getPaymentReminderNotificationId(cardId, statementId, type)

    // =========================================================================
    // CATEGORY A: CREDIT CARD BILL REMINDERS
    // =========================================================================

    /**
     * Shows a beautifully formatted upcoming due date reminder with "Pay Now", "View Bill", and "Remind in 2h" actions.
     */
    fun showUpcomingBillDueNotification(
        card: CreditCard,
        amountMinor: Long,
        minimumAmountMinor: Long = 0L,
        dueDateEpochMs: Long,
        daysBefore: Int,
        statementId: String? = null,
        hideSensitive: Boolean = false
    ) {
        val notificationId = getPaymentReminderNotificationId(card.id, statementId, "pay_upcoming")
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(amountMinor, card.currencyCode)
        val formattedMinDue = if (hideSensitive || minimumAmountMinor <= 0L) "" else CurrencyFormatter.format(minimumAmountMinor, card.currencyCode)
        val dueDateStr = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date(dueDateEpochMs))
        val shortDateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(dueDateEpochMs))

        val title = when (daysBefore) {
            1 -> "Payment Due Tomorrow: ${card.nickname}"
            else -> "Payment Due in $daysBefore Days: ${card.nickname}"
        }

        val summaryContent = buildString {
            append("Total Due: $formattedAmount")
            if (formattedMinDue.isNotBlank()) append(" (Min: $formattedMinDue)")
            append(" • Due $shortDateStr")
        }

        val expandedBody = buildString {
            append("Card: ${card.fullName} (••${card.lastFourDigits})\n")
            append("Total Amount Due: $formattedAmount\n")
            if (formattedMinDue.isNotBlank()) {
                append("Minimum Amount Due: $formattedMinDue\n")
            }
            append("Payment Due Date: $dueDateStr\n\n")
            append("Avoid late payment fees and maintain your credit score by clearing your bill before the due date.")
        }

        // 1. Content tap intent: Opens Card Details Screen
        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        // 2. Action 1: "Pay Now" -> Opens Add Payment Screen with pre-filled card & statement
        val payIntent = createNavigationPendingIntent(
            requestCode = notificationId + 100,
            navigateTo = "add_payment",
            cardId = card.id,
            statementId = statementId
        )

        // 3. Action 2: "View Bill" -> Opens Card Details Screen
        val viewIntent = createNavigationPendingIntent(
            requestCode = notificationId + 200,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        // 4. Action 3: "Remind in 2h" (Snooze Broadcast)
        val snoozeIntent = createSnoozePendingIntent(
            requestCode = notificationId + 300,
            notificationId = notificationId,
            cardId = card.id,
            cardName = card.nickname,
            daysBefore = daysBefore
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_DUE_DATES)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(summaryContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("Bill Due Reminder"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_pay, "Pay Now", payIntent)
            .addAction(R.drawable.ic_action_view, "View Bill", viewIntent)
            .addAction(R.drawable.ic_action_snooze, "Remind in 2h", snoozeIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        applyPrivacyGuard(builder, CHANNEL_ID_DUE_DATES, "Bill Payment Reminder", "Payment due soon for ${card.nickname}. Tap to unlock and view.", hideSensitive, R.drawable.ic_notif_kapture)

        postNotification(notificationId, builder.build())
    }

    /**
     * Shows an urgent heads-up notification for bills due today.
     */
    fun showDueTodayBillNotification(
        card: CreditCard,
        amountMinor: Long,
        minimumAmountMinor: Long = 0L,
        statementId: String? = null,
        hideSensitive: Boolean = false
    ) {
        // Cancel earlier upcoming reminder so they don't linger side-by-side
        val upcomingId = getPaymentReminderNotificationId(card.id, statementId, "pay_upcoming")
        try { NotificationManagerCompat.from(context).cancel(upcomingId) } catch (_: Exception) {}

        val notificationId = getPaymentReminderNotificationId(card.id, statementId, "pay_due_today")
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(amountMinor, card.currencyCode)
        val formattedMinDue = if (hideSensitive || minimumAmountMinor <= 0L) "" else CurrencyFormatter.format(minimumAmountMinor, card.currencyCode)

        val title = "⚠️ Payment Due Today: ${card.nickname}"
        val summaryContent = "Total Due: $formattedAmount • Settle before midnight"

        val expandedBody = buildString {
            append("Urgent Payment Deadline Today\n")
            append("Card: ${card.fullName} (••${card.lastFourDigits})\n")
            append("Total Amount Due: $formattedAmount\n")
            if (formattedMinDue.isNotBlank()) {
                append("Minimum Amount Due: $formattedMinDue\n")
            }
            append("Due Date: TODAY\n\n")
            append("Please settle your payment immediately to avoid late payment penalties and interest charges.")
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        val payIntent = createNavigationPendingIntent(
            requestCode = notificationId + 100,
            navigateTo = "add_payment",
            cardId = card.id,
            statementId = statementId
        )

        val viewIntent = createNavigationPendingIntent(
            requestCode = notificationId + 200,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        val snoozeIntent = createSnoozePendingIntent(
            requestCode = notificationId + 300,
            notificationId = notificationId,
            cardId = card.id,
            cardName = card.nickname,
            daysBefore = 0
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_DUE_DATES)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_WARNING_AMBER)
            .setContentTitle(title)
            .setContentText(summaryContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("Payment Due Today"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_pay, "Pay Now", payIntent)
            .addAction(R.drawable.ic_action_view, "View Bill", viewIntent)
            .addAction(R.drawable.ic_action_snooze, "Remind in 2h", snoozeIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        applyPrivacyGuard(builder, CHANNEL_ID_DUE_DATES, "Urgent Bill Due", "Payment due today for ${card.nickname}. Tap to unlock and view.", hideSensitive, R.drawable.ic_notif_kapture)

        postNotification(notificationId, builder.build())
    }

    /**
     * Shows a high-priority warning notification for overdue bills.
     */
    fun showOverdueBillNotification(
        card: CreditCard,
        amountMinor: Long,
        overdueDays: Int,
        statementId: String? = null,
        hideSensitive: Boolean = false
    ) {
        // Cancel earlier due-today reminder so only overdue warning remains active
        val dueTodayId = getPaymentReminderNotificationId(card.id, statementId, "pay_due_today")
        try { NotificationManagerCompat.from(context).cancel(dueTodayId) } catch (_: Exception) {}

        val notificationId = getPaymentReminderNotificationId(card.id, statementId, "pay_overdue")
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(amountMinor, card.currencyCode)
        val dayWord = if (overdueDays == 1) "day" else "days"

        val title = "🚨 Overdue Payment: ${card.nickname}"
        val summaryContent = "Outstanding: $formattedAmount • Overdue by $overdueDays $dayWord"

        val expandedBody = buildString {
            append("Immediate Settlement Required\n")
            append("Card: ${card.fullName} (••${card.lastFourDigits})\n")
            append("Total Overdue Balance: $formattedAmount\n")
            append("Overdue Status: $overdueDays $dayWord past due date\n\n")
            append("Finance charges, GST, and late payment penalties are actively accumulating. Tap Settle Now to clear your dues immediately.")
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        val payIntent = createNavigationPendingIntent(
            requestCode = notificationId + 100,
            navigateTo = "add_payment",
            cardId = card.id,
            statementId = statementId
        )

        val viewIntent = createNavigationPendingIntent(
            requestCode = notificationId + 200,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_OVERDUE_BILLS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_URGENT_CRIMSON)
            .setContentTitle(title)
            .setContentText(summaryContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("Bill Overdue Alert"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_pay, "Settle Now", payIntent)
            .addAction(R.drawable.ic_action_view, "View Statement", viewIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        applyPrivacyGuard(builder, CHANNEL_ID_OVERDUE_BILLS, "Overdue Bill Notice", "Overdue payment required for ${card.nickname}. Tap to settle.", hideSensitive, R.drawable.ic_notif_kapture)

        postNotification(notificationId, builder.build())
    }

    /**
     * Shows statement generated notification with cycle details and payment due date.
     */
    fun showStatementGeneratedNotification(
        card: CreditCard,
        statementBalanceMinor: Long,
        minimumDueMinor: Long = 0L,
        dueDateEpochMs: Long,
        statementDateEpochMs: Long,
        statementId: String? = null,
        hideSensitive: Boolean = false
    ) {
        val notificationId = (card.id.hashCode() * 31) + 9993
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(statementBalanceMinor, card.currencyCode)
        val formattedMinDue = if (hideSensitive || minimumDueMinor <= 0L) "" else CurrencyFormatter.format(minimumDueMinor, card.currencyCode)
        val dueDateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dueDateEpochMs))
        val stmtDateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(statementDateEpochMs))

        val title = "📄 Statement Generated: ${card.nickname}"
        val summaryContent = "New Balance: $formattedAmount • Due by $dueDateStr"

        val expandedBody = buildString {
            append("Monthly Statement Ready\n")
            append("Card: ${card.fullName} (••${card.lastFourDigits})\n")
            append("Statement Date: $stmtDateStr\n")
            append("Total Statement Balance: $formattedAmount\n")
            if (formattedMinDue.isNotBlank()) {
                append("Minimum Amount Due: $formattedMinDue\n")
            }
            append("Payment Due Date: $dueDateStr\n\n")
            append("Review your statement breakdown, verified transactions, and schedule payment in advance.")
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "statement_details",
            cardId = card.id,
            statementId = statementId
        )

        val viewIntent = createNavigationPendingIntent(
            requestCode = notificationId + 200,
            navigateTo = "card_details",
            cardId = card.id,
            statementId = statementId
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_STATEMENT_GENERATION)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(summaryContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("New Statement"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_view, "Review Statement", contentIntent)
            .addAction(R.drawable.ic_action_pay, "View Card", viewIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        applyPrivacyGuard(builder, CHANNEL_ID_STATEMENT_GENERATION, "New Statement Ready", "New statement generated for ${card.nickname}. Tap to view.", hideSensitive, R.drawable.ic_notif_kapture)

        postNotification(notificationId, builder.build())
    }

    /**
     * Shows payment confirmation notification when a payment is recorded or verified.
     */
    fun showPaymentConfirmationNotification(
        notificationId: Int,
        card: CreditCard?,
        amountMinor: Long,
        paymentRef: String? = null,
        hideSensitive: Boolean = false
    ) {
        val currencyCode = card?.currencyCode ?: "INR"
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(amountMinor, currencyCode)
        val cardName = card?.nickname ?: "Credit Card"
        val suffix = card?.lastFourDigits?.let { " (••$it)" } ?: ""

        val title = "✅ Payment Recorded: $formattedAmount"
        val summaryContent = "Payment applied to $cardName$suffix"

        val expandedBody = buildString {
            append("Payment Recorded Successfully\n")
            append("Amount Paid: $formattedAmount\n")
            append("Applied to Card: $cardName$suffix\n")
            if (!paymentRef.isNullOrBlank()) {
                append("Reference Number: $paymentRef\n")
            }
            append("Status: Reconciled & Applied to Outstanding Balance\n\n")
            append("Your statement and estimated available credit have been updated accordingly.")
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = if (card != null) "card_details" else "payments",
            cardId = card?.id
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_PAYMENT_CONFIRMATIONS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_SUCCESS_EMERALD)
            .setContentTitle(title)
            .setContentText(summaryContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("Payment Confirmed"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_ACTIVITY)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_action_view, "View Card", contentIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        applyPrivacyGuard(builder, CHANNEL_ID_PAYMENT_CONFIRMATIONS, "Payment Recorded", "Payment of $formattedAmount recorded. Tap to view.", hideSensitive, R.drawable.ic_notif_kapture)

        postNotification(notificationId, builder.build())
    }

    // =========================================================================
    // CATEGORY: FINANCIAL VAULT & DOCUMENT REMINDERS
    // =========================================================================

    /**
     * Shows upcoming document renewal, expiry, or maturity reminder for Financial Vault items.
     */
    fun showVaultReminderNotification(
        docId: String,
        docTitle: String,
        institutionName: String,
        daysRemaining: Int,
        originalLocation: String? = null
    ) {
        val notificationId = (docId.hashCode() * 31) + 8887
        val safeNotificationId = Math.abs(notificationId).let { if (it == 0) 1002 else it }

        val isExpired = daysRemaining < 0
        val title = when {
            daysRemaining < 0 -> "⚠️ Expired Document: $docTitle"
            daysRemaining == 0 -> "⚠️ Renewal Due Today: $docTitle"
            daysRemaining == 1 -> "⏰ Renews Tomorrow: $docTitle"
            else -> "⏰ Expiring in $daysRemaining Days: $docTitle"
        }

        val subtitle = if (institutionName.isNotBlank()) institutionName else "Financial Vault"
        val content = if (isExpired) {
            "$docTitle ($institutionName) expired ${Math.abs(daysRemaining)} days ago."
        } else {
            "$docTitle with $subtitle is due for renewal in $daysRemaining days."
        }

        val expandedBody = buildString {
            append(content)
            if (!originalLocation.isNullOrBlank()) {
                append("\n\n📍 Physical document: $originalLocation")
            }
            append("\nTap to view details in your Financial Vault.")
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "financial_vault")
            putExtra("target_route", "financial_vault")
            putExtra("document_id", docId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            safeNotificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_VAULT_REMINDERS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(if (daysRemaining <= 7) COLOR_URGENT_CRIMSON else COLOR_WARNING_AMBER)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText("Vault Renewal Alert"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(safeNotificationId, builder.build())
    }

    // =========================================================================
    // CATEGORY B: TRANSACTION DETECTION NOTIFICATIONS
    // =========================================================================

    /**
     * Shows an immediate heads-up notification in the mobile notification center
     * with transaction amount, merchant, card identifier, and 1-tap "Save" & "Dismiss" actions.
     */
    fun showDetectedTransactionNotification(
        detectedTx: DetectedTransaction,
        cardId: String? = detectedTx.matchedCardId,
        cardName: String? = detectedTx.matchedCardName,
        hideSensitive: Boolean = false,
        isQuietHours: Boolean = false
    ) {
        val notificationId = (detectedTx.id.hashCode() * 31) + (detectedTx.amountMinor.toInt())
        val safeNotificationId = Math.abs(notificationId).let { if (it == 0) 1001 else it }

        // 1. Content Intent - Opens the app to review detected transaction
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "detected_transactions_review")
            putExtra(EXTRA_RECOMMENDATION_ID, detectedTx.id)
            putExtra(EXTRA_TX_ID, detectedTx.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            safeNotificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Action Intent: "Save Transaction" (1-Tap Background Save)
        val isPayment = detectedTx.transactionType == TransactionType.PAYMENT
        val actionTitle = if (isPayment) "Save Payment" else "Save Transaction"

        val saveIntent = Intent(context, TransactionActionReceiver::class.java).apply {
            action = ACTION_SAVE_DETECTED_TRANSACTION
            putExtra(EXTRA_RECOMMENDATION_ID, detectedTx.id)
            putExtra(EXTRA_TX_ID, detectedTx.id)
            putExtra(EXTRA_AMOUNT_MINOR, detectedTx.amountMinor)
            putExtra(EXTRA_CURRENCY_CODE, detectedTx.currencyCode)
            putExtra(EXTRA_MERCHANT, detectedTx.merchantName)
            putExtra(EXTRA_CATEGORY, detectedTx.predictedCategory)
            putExtra(EXTRA_CARD_ID, cardId ?: "")
            putExtra(EXTRA_CARD_SUFFIX, detectedTx.cardSuffix ?: "")
            putExtra(EXTRA_TX_TYPE, detectedTx.transactionType.name)
            putExtra(EXTRA_TX_DATE, detectedTx.transactionDate)
            putExtra(EXTRA_REF_NUMBER, detectedTx.referenceNumber ?: "")
            putExtra(EXTRA_RAW_TEXT, detectedTx.rawText)
            putExtra(EXTRA_NOTIFICATION_ID, safeNotificationId)
            putExtra(EXTRA_IS_EMI, detectedTx.isEmiDetected)
            putExtra(EXTRA_EMI_TENURE, detectedTx.emiTenureMonths ?: 0)
        }
        val savePendingIntent = PendingIntent.getBroadcast(
            context,
            safeNotificationId + 1,
            saveIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Action Intent: "Dismiss" (1-Tap Dismiss)
        val dismissIntent = Intent(context, TransactionActionReceiver::class.java).apply {
            action = ACTION_DISMISS_DETECTED_TRANSACTION
            putExtra(EXTRA_RECOMMENDATION_ID, detectedTx.id)
            putExtra(EXTRA_NOTIFICATION_ID, safeNotificationId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            safeNotificationId + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Format Title & Text
        val formattedAmount = if (hideSensitive) "₹••••••" else CurrencyFormatter.format(detectedTx.amountMinor, currencyCode = detectedTx.currencyCode)
        val eventStatus = detectedTx.eventStatus
        val eventType = detectedTx.financialEventType

        val cardOrAccountLabel = when {
            detectedTx.accountType == "BANK_ACCOUNT" -> {
                val bank = detectedTx.bankName ?: "Bank"
                val suffix = detectedTx.cardSuffix ?: "Account"
                "$bank Account •••• $suffix"
            }
            detectedTx.accountType == "WALLET" -> {
                val wallet = detectedTx.bankName ?: "Wallet"
                "$wallet • Wallet"
            }
            cardName != null -> cardName
            !detectedTx.cardSuffix.isNullOrBlank() -> {
                val bank = detectedTx.bankName ?: "Credit"
                "$bank Credit Card •••• ${detectedTx.cardSuffix}"
            }
            else -> detectedTx.bankName?.let { "$it Card" } ?: "Credit Card"
        }

        val notifTitle: String
        val notifContent: String
        val notifSubtext: String

        when {
            eventStatus == com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.FAILED -> {
                notifTitle = "Kapture • Transaction Failed"
                notifContent = "$formattedAmount at ${detectedTx.merchantName}"
                notifSubtext = "No completed transaction recorded"
            }
            eventStatus == com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.PENDING -> {
                notifTitle = "Kapture • Transaction Pending"
                notifContent = "$formattedAmount at ${detectedTx.merchantName}"
                notifSubtext = "Awaiting confirmation"
            }
            eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.CARD_REPAYMENT -> {
                notifTitle = "Kapture • Card Repayment"
                notifContent = "$formattedAmount repayment detected"
                notifSubtext = cardOrAccountLabel
            }
            eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_CREDIT -> {
                val isCashbackAlert = detectedTx.predictedCategory.contains("cashback", ignoreCase = true) ||
                        detectedTx.merchantName.contains("cashback", ignoreCase = true) ||
                        detectedTx.merchantName.contains("paytm", ignoreCase = true) ||
                        detectedTx.rawText.contains("cashback", ignoreCase = true) ||
                        detectedTx.rawText.contains("one97", ignoreCase = true)
                if (isCashbackAlert) {
                    notifTitle = "Kapture • Cashback Received"
                    notifContent = "$formattedAmount cashback received from ${detectedTx.merchantName}"
                    notifSubtext = cardOrAccountLabel
                } else {
                    notifTitle = "Kapture • Money Received"
                    notifContent = "$formattedAmount credited to $cardOrAccountLabel"
                    notifSubtext = detectedTx.merchantName
                }
            }
            eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_DEBIT -> {
                notifTitle = "Kapture • Money Debited"
                notifContent = "$formattedAmount debited from $cardOrAccountLabel"
                notifSubtext = detectedTx.merchantName
            }
            eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.REFUND -> {
                notifTitle = "Kapture • Refund Received"
                notifContent = "$formattedAmount refunded by ${detectedTx.merchantName}"
                notifSubtext = cardOrAccountLabel
            }
            eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.REVERSAL -> {
                notifTitle = "Kapture • Transaction Reversed"
                notifContent = "$formattedAmount reversed for ${detectedTx.merchantName}"
                notifSubtext = cardOrAccountLabel
            }
            else -> {
                notifTitle = "Kapture • Card Spending"
                notifContent = "$formattedAmount spent at ${detectedTx.merchantName}"
                notifSubtext = cardOrAccountLabel
            }
        }

        val expandedBody = buildString {
            append("$notifTitle\n")
            append("Amount: $formattedAmount\n")
            append("Merchant: ${detectedTx.merchantName}\n")
            append("Account: $cardOrAccountLabel\n")
            append("Status: ${eventStatus.displayName}\n")
            if (!detectedTx.referenceNumber.isNullOrBlank()) {
                append("Reference Number: ${detectedTx.referenceNumber}\n")
            }
            append("Source: ${detectedTx.originChannel.replace("_", " ")}\n\n")
            if (eventStatus != com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.FAILED) {
                append("Tap '$actionTitle' to record instantly without opening the app.")
            }
        }

        val accentColor = when (eventStatus) {
            com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.FAILED -> COLOR_URGENT_CRIMSON
            com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.PENDING -> COLOR_WARNING_AMBER
            com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.REFUNDED,
            com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.REVERSED -> COLOR_SUCCESS_EMERALD
            com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.SUCCESS -> {
                if (eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.CARD_REPAYMENT ||
                    eventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_CREDIT
                ) {
                    COLOR_SUCCESS_EMERALD
                } else {
                    COLOR_BRAND_NAVY
                }
            }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_TX_DETECTION)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(accentColor)
            .setContentTitle(notifTitle)
            .setContentText(notifContent)
            .setSubText(notifSubtext)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody).setSummaryText(notifTitle))
            .setPriority(if (isQuietHours) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_TX)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)

        if (eventStatus != com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.FAILED) {
            builder.addAction(R.drawable.ic_action_pay, actionTitle, savePendingIntent)
        }
        builder.addAction(0, "Dismiss", dismissPendingIntent)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        if (isQuietHours) {
            builder.setSilent(true)
        }

        applyPrivacyGuard(
            builder = builder,
            channelId = CHANNEL_ID_TX_DETECTION,
            publicTitle = "Financial Alert",
            publicMessage = "Transaction alert available. Tap to unlock and view.",
            hideSensitive = hideSensitive,
            iconRes = R.drawable.ic_notif_kapture
        )

        postNotification(safeNotificationId, builder.build())
    }

    /**
     * Shows a potential duplicate transaction warning alert.
     */
    fun showDuplicateTransactionAlert(detectedTx: DetectedTransaction, cardName: String? = null) {
        val notificationId = Math.abs(detectedTx.id.hashCode() + 555)
        val formattedAmount = CurrencyFormatter.format(detectedTx.amountMinor, detectedTx.currencyCode)
        val title = "⚠️ Potential Duplicate Transaction"
        val message = "$formattedAmount at ${detectedTx.merchantName} appears to already be recorded for ${cardName ?: "your card"}."

        val openIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "detected_transactions_review",
            cardId = detectedTx.matchedCardId
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_TX_DETECTION)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_WARNING_AMBER)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$message\n\nTap to review transaction details in the Inbox."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_action_view, "Review Inbox", openIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(notificationId, builder.build())
    }

    // =========================================================================
    // CATEGORY C & D: EMI & ACCOUNT ALERTS
    // =========================================================================

    fun showEmiReminderNotification(
        notificationId: Int,
        cardName: String,
        amountMinor: Long,
        installmentNumber: Int,
        totalTenure: Int,
        dueDateStr: String
    ) {
        val formattedAmount = CurrencyFormatter.format(amountMinor, "INR")
        val title = "📅 EMI Installment Due: $cardName"
        val message = "Installment $installmentNumber of $totalTenure ($formattedAmount) due on $dueDateStr."

        val openIntent = createNavigationPendingIntent(requestCode = notificationId, navigateTo = "reminders")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_EMI_REMINDERS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$message\n\nTrack your active EMIs and remaining balance in Kapture."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setGroup(GROUP_KEY_BILLS)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_action_view, "View EMIs", openIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(notificationId, builder.build())
    }

    // =========================================================================
    // CATEGORY E: BACKGROUND PROCESSING & SYSTEM STATUS
    // =========================================================================

    fun showSyncStatusNotification(notificationId: Int, title: String, message: String) {
        val openIntent = createNavigationPendingIntent(requestCode = notificationId, navigateTo = "sync_status")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_SYNC_STATUS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setGroup(GROUP_KEY_SYSTEM)
            .setContentIntent(openIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(notificationId, builder.build())
    }

    fun showBackupAlertNotification(notificationId: Int, title: String, message: String) {
        val openIntent = createNavigationPendingIntent(requestCode = notificationId, navigateTo = "backup")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_BACKUP_ALERTS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_SUCCESS_EMERALD)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setGroup(GROUP_KEY_SYSTEM)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_action_view, "View Backups", openIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(notificationId, builder.build())
    }

    // =========================================================================
    // BACKWARD COMPATIBILITY OVERLOADS
    // =========================================================================

    fun showDueReminderNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_DUE_DATES, notificationId, title, message, "reminders")
    }

    fun showReminderNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_DUE_DATES, notificationId, title, message, "reminders")
    }

    fun showPaymentConfirmationNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_PAYMENT_CONFIRMATIONS, notificationId, title, message, "payments")
    }

    fun showStatementGeneratedNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_STATEMENT_GENERATION, notificationId, title, message, "statement_list")
    }

    fun showOverdueBillNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_OVERDUE_BILLS, notificationId, title, message, "reminders")
    }

    fun showEmiReminderNotification(notificationId: Int, title: String, message: String) {
        showGenericNotification(CHANNEL_ID_EMI_REMINDERS, notificationId, title, message, "reminders")
    }

    // =========================================================================
    // INTERNAL HELPERS & FACTORIES
    // =========================================================================

    private fun showGenericNotification(
        channelId: String,
        notificationId: Int,
        title: String,
        message: String,
        targetRoute: String
    ) {
        val openIntent = createNavigationPendingIntent(requestCode = notificationId, navigateTo = targetRoute)

        val iconRes = when (channelId) {
            CHANNEL_ID_DUE_DATES -> R.drawable.ic_notif_alarm
            CHANNEL_ID_OVERDUE_BILLS -> R.drawable.ic_notif_warning
            CHANNEL_ID_STATEMENT_GENERATION -> R.drawable.ic_notif_statement
            CHANNEL_ID_PAYMENT_CONFIRMATIONS -> R.drawable.ic_notif_payment_credit
            CHANNEL_ID_TX_DETECTION -> R.drawable.ic_notif_spend
            CHANNEL_ID_EMI_REMINDERS -> R.drawable.ic_notif_emi
            CHANNEL_ID_SYNC_STATUS -> R.drawable.ic_notif_sync
            CHANNEL_ID_BACKUP_ALERTS -> R.drawable.ic_notif_backup
            else -> R.drawable.ic_notif_alarm
        }

        val accentColor = when (channelId) {
            CHANNEL_ID_OVERDUE_BILLS -> COLOR_URGENT_CRIMSON
            CHANNEL_ID_PAYMENT_CONFIRMATIONS, CHANNEL_ID_BACKUP_ALERTS -> COLOR_SUCCESS_EMERALD
            else -> COLOR_BRAND_NAVY
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(accentColor)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(notificationId, builder.build())
    }

    /**
     * Requirement: Shows category-wise scan summary notification covering all financial categories:
     * - Transactions (Debits, Credits, Refunds, UPI, EMI)
     * - Statements
     * - Accounts
     * - Skipped items
     * Distinguishes newly identified items from previously existing items.
     */
    fun showCategoryWiseScanCompletedNotification(
        summary: FinancialScanSummary,
        isHistorical: Boolean = false
    ) {
        val notificationId = 99885
        val title = if (isHistorical) "Kapture — Historical Scan Complete" else "Kapture — Inbox Scan Complete"

        val categoryParts = mutableListOf<String>()
        if (summary.transactionsTotal > 0) {
            val subParts = mutableListOf<String>()
            if (summary.debitsCount > 0) subParts.add("${summary.debitsCount} Debits")
            if (summary.creditsCount > 0) subParts.add("${summary.creditsCount} Credits")
            if (summary.refundsCount > 0) subParts.add("${summary.refundsCount} Refunds")
            if (summary.upiCount > 0) subParts.add("${summary.upiCount} UPI")
            if (summary.emiCount > 0) subParts.add("${summary.emiCount} EMI")
            val subStr = if (subParts.isNotEmpty()) " (${subParts.joinToString(", ")})" else ""
            categoryParts.add("Transactions: ${summary.transactionsTotal} [${summary.transactionsNew} new]$subStr")
        }
        if (summary.statementsTotal > 0) {
            categoryParts.add("Statements: ${summary.statementsTotal} [${summary.statementsNew} new]")
        }
        if (summary.accountsTotal > 0) {
            categoryParts.add("Accounts: ${summary.accountsTotal} [${summary.accountsNew} new]")
        }

        val shortSummary = if (categoryParts.isNotEmpty()) {
            categoryParts.joinToString(" • ")
        } else {
            "0 new items across ${summary.totalScanned} messages. Portfolio up to date."
        }

        val bigText = buildString {
            appendLine("Scan Summary (${summary.totalScanned} messages examined):")
            appendLine("• Transactions: ${summary.transactionsTotal} (${summary.transactionsNew} new, ${summary.transactionsExisting} known)")
            if (summary.debitsCount > 0) appendLine("  - Debits: ${summary.debitsCount}")
            if (summary.creditsCount > 0) appendLine("  - Credits: ${summary.creditsCount}")
            if (summary.refundsCount > 0) appendLine("  - Refunds: ${summary.refundsCount}")
            if (summary.upiCount > 0) appendLine("  - UPI transactions: ${summary.upiCount}")
            if (summary.emiCount > 0) appendLine("  - EMI-related: ${summary.emiCount}")
            appendLine("• Credit Card Statements: ${summary.statementsTotal} (${summary.statementsNew} new, ${summary.statementsExisting} known)")
            appendLine("• Account-related alerts: ${summary.accountsTotal} (${summary.accountsNew} new, ${summary.accountsExisting} known)")
            if (summary.skippedCount > 0) {
                appendLine("• Skipped: ${summary.skippedCount} (irrelevant or non-financial)")
            }
            if (summary.failedCount > 0) {
                appendLine("• Failed: ${summary.failedCount}")
            }
        }.trimEnd()

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "unified_inbox"
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_TX_DETECTION)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(shortSummary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_SYSTEM)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        val inboxIntent = createNavigationPendingIntent(
            requestCode = notificationId + 30,
            navigateTo = "unified_inbox"
        )
        builder.addAction(R.drawable.ic_action_view, "Open Inbox", inboxIntent)

        postNotification(notificationId, builder.build())
    }

    /**
     * Requirement: Shows notification after historical SMS/email scan finishes:
     * "Account scan completed — X existing cards and Y accounts detected. Review matches to add or update your accounts."
     */
    fun showAccountScanCompletedNotification(
        existingMatches: Int,
        newCardsDetected: Int,
        newAccountsDetected: Int,
        totalScanned: Int
    ) {
        val notificationId = 99881
        val title = "Account Scan Completed"
        val totalDetected = newCardsDetected + newAccountsDetected
        
        val summaryText = if (totalDetected > 0 || existingMatches > 0) {
            "Account scan completed — $existingMatches existing cards and $totalDetected accounts detected. Review matches to add or update your accounts."
        } else {
            "Account scan completed — 0 new accounts detected across $totalScanned messages. Your portfolio is up to date."
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "detected_accounts_review"
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_SYNC_STATUS)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(summaryText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summaryText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_SYSTEM)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        if (totalDetected > 0) {
            val reviewIntent = createNavigationPendingIntent(
                requestCode = notificationId + 10,
                navigateTo = "detected_accounts_review"
            )
            builder.addAction(R.drawable.ic_action_view, "Review Matches", reviewIntent)
        }

        postNotification(notificationId, builder.build())
    }

    /**
     * Shows notification after historical data scan finishes:
     * Displays total financial transactions detected and breakdown across categories.
     */
    fun showHistoricalScanCompletedNotification(
        scannedCount: Int,
        detectedCount: Int,
        skippedCount: Int,
        failedCount: Int,
        categoryBreakdown: Map<String, Int> = emptyMap()
    ) {
        val notificationId = 99882
        val title = "Kapture • Historical Scan Completed"

        val summaryText = if (detectedCount > 0) {
            val breakdownStr = if (categoryBreakdown.isNotEmpty()) {
                categoryBreakdown.entries.joinToString(", ") { "${it.key}: ${it.value}" }
            } else ""
            if (breakdownStr.isNotBlank()) {
                "$detectedCount transactions detected ($breakdownStr). Tap to review in Inbox."
            } else {
                "$detectedCount transactions detected across $scannedCount messages. Tap to review in Inbox."
            }
        } else {
            "Historical scan completed — 0 new transactions detected across $scannedCount messages. All records are up to date."
        }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = "unified_inbox"
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_TX_DETECTION)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle(title)
            .setContentText(summaryText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summaryText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_SYSTEM)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        if (detectedCount > 0) {
            val inboxIntent = createNavigationPendingIntent(
                requestCode = notificationId + 20,
                navigateTo = "unified_inbox"
            )
            builder.addAction(R.drawable.ic_action_view, "Open Inbox", inboxIntent)
        }

        postNotification(notificationId, builder.build())
    }

    fun showAppUpdateNotification(
        versionName: String,
        releaseNotes: String,
        releaseUrl: String,
        downloadUrl: String?
    ) {
        val targetUrl = downloadUrl ?: releaseUrl
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            9999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanNotes = if (releaseNotes.isNotBlank()) {
            releaseNotes.lines().firstOrNull { it.isNotBlank() && !it.startsWith("#") } ?: "Tap to download the update."
        } else {
            "A new version of Kapture is ready. Tap to download."
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_APP_UPDATES)
            .setSmallIcon(R.drawable.ic_notif_sync)
            .setColor(COLOR_BRAND_NAVY)
            .setContentTitle("🎉 New Kapture Update: v$versionName")
            .setContentText(cleanNotes)
            .setStyle(NotificationCompat.BigTextStyle().bigText("Version $versionName is now available on GitHub.\n\n$cleanNotes"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(R.drawable.ic_action_view, "Download Update", pendingIntent)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        postNotification(9999, builder.build())
    }

    private fun createNavigationPendingIntent(
        requestCode: Int,
        navigateTo: String,
        cardId: String? = null,
        statementId: String? = null,
        notificationId: String? = null
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", navigateTo)
            putExtra("target_route", navigateTo)
            if (!cardId.isNullOrBlank()) putExtra("card_id", cardId)
            if (!statementId.isNullOrBlank()) putExtra("statement_id", statementId)
            if (!notificationId.isNullOrBlank()) {
                putExtra("notification_id", notificationId)
                putExtra("extra_app_notification_id", notificationId)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    data class NotificationDeliveryResult(
        val isSuccess: Boolean,
        val notificationId: Int,
        val errorMessage: String? = null
    )

    fun postSystemNotificationForAppNotification(
        notification: AppNotification,
        hideSensitive: Boolean = false,
        isQuietHours: Boolean = false
    ): NotificationDeliveryResult {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return NotificationDeliveryResult(false, 0, "System notifications disabled in OS settings")
        }

        val channelId = when (notification.category) {
            NotificationCategory.CREDIT_UTILIZATION -> CHANNEL_ID_CRITICAL_ALERTS
            NotificationCategory.PAYMENTS -> {
                when {
                    notification.severity == NotificationSeverity.CRITICAL || notification.dedupeKey.startsWith("pay_overdue") -> CHANNEL_ID_OVERDUE_BILLS
                    notification.severity == NotificationSeverity.SUCCESS || notification.dedupeKey.startsWith("pay_recorded") -> CHANNEL_ID_PAYMENT_CONFIRMATIONS
                    else -> CHANNEL_ID_DUE_DATES
                }
            }
            NotificationCategory.STATEMENTS -> CHANNEL_ID_STATEMENT_GENERATION
            NotificationCategory.EMIS -> CHANNEL_ID_EMI_REMINDERS
            NotificationCategory.TRANSACTIONS -> CHANNEL_ID_TX_DETECTION
            NotificationCategory.CARD_RECOMMENDATIONS -> CHANNEL_ID_STATEMENT_GENERATION
            NotificationCategory.ASSETS_LIABILITIES -> CHANNEL_ID_DUE_DATES
            NotificationCategory.SYSTEM_SYNC -> CHANNEL_ID_SYNC_STATUS
            else -> if (notification.severity == NotificationSeverity.CRITICAL) CHANNEL_ID_CRITICAL_ALERTS else CHANNEL_ID_SYNC_STATUS
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = manager.getNotificationChannel(channelId)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return NotificationDeliveryResult(false, 0, "Notification channel '${channel.name}' is disabled in settings")
            }
        }

        val notificationId = Math.abs(notification.dedupeKey.hashCode()).let { if (it == 0) 1001 else it }

        val contentIntent = createNavigationPendingIntent(
            requestCode = notificationId,
            navigateTo = notification.actionTargetRoute ?: "notifications_center",
            cardId = notification.cardId,
            statementId = notification.statementId,
            notificationId = notification.id
        )

        val iconRes = R.drawable.ic_notif_kapture

        val accentColor = when (notification.severity) {
            NotificationSeverity.CRITICAL -> COLOR_URGENT_CRIMSON
            NotificationSeverity.WARNING -> COLOR_WARNING_AMBER
            NotificationSeverity.SUCCESS -> COLOR_SUCCESS_EMERALD
            else -> COLOR_BRAND_NAVY
        }

        val groupKey = when (notification.category) {
            NotificationCategory.PAYMENTS, NotificationCategory.STATEMENTS, NotificationCategory.EMIS, NotificationCategory.CREDIT_UTILIZATION, NotificationCategory.ASSETS_LIABILITIES -> GROUP_KEY_BILLS
            NotificationCategory.TRANSACTIONS -> GROUP_KEY_TX
            else -> GROUP_KEY_SYSTEM
        }

        val isQuiet = isQuietHours && notification.severity != NotificationSeverity.CRITICAL
        val priority = when {
            isQuiet -> NotificationCompat.PRIORITY_LOW
            notification.severity == NotificationSeverity.CRITICAL -> NotificationCompat.PRIORITY_MAX
            notification.severity == NotificationSeverity.WARNING -> NotificationCompat.PRIORITY_HIGH
            else -> NotificationCompat.PRIORITY_DEFAULT
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_kapture)
            .setColor(accentColor)
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message).setSummaryText(notification.category.displayName))
            .setPriority(priority)
            .setGroup(groupKey)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        appLogoBitmap?.let { builder.setLargeIcon(it) }

        if (isQuiet) {
            builder.setSilent(true)
        }

        if (!notification.actionLabel.isNullOrBlank() && !notification.actionTargetRoute.isNullOrBlank()) {
            val actionIntent = createNavigationPendingIntent(
                requestCode = notificationId + 10,
                navigateTo = notification.actionTargetRoute,
                cardId = notification.cardId,
                statementId = notification.statementId,
                notificationId = notification.id
            )
            val actionIcon = when (notification.actionType) {
                NotificationActionType.RECORD_PAYMENT -> R.drawable.ic_action_pay
                NotificationActionType.VIEW_STATEMENT, NotificationActionType.VIEW_CARD, NotificationActionType.VIEW_EMI, NotificationActionType.REVIEW_TRANSACTIONS, NotificationActionType.OPEN_TRANSACTION_INBOX, NotificationActionType.REVIEW_DETECTED_ACCOUNTS -> R.drawable.ic_action_view
                else -> R.drawable.ic_action_view
            }
            builder.addAction(actionIcon, notification.actionLabel, actionIntent)
        }

        applyPrivacyGuard(
            builder = builder,
            channelId = channelId,
            publicTitle = "${notification.category.displayName} Alert",
            publicMessage = "Financial alert available. Tap to unlock and view.",
            hideSensitive = hideSensitive,
            iconRes = iconRes
        )

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            NotificationDeliveryResult(true, notificationId)
        } catch (e: SecurityException) {
            NotificationDeliveryResult(false, notificationId, "SecurityException: POST_NOTIFICATIONS permission not granted")
        } catch (e: Exception) {
            NotificationDeliveryResult(false, notificationId, e.message ?: "Unknown delivery error")
        }
    }

    fun cancelSystemNotificationByDedupeKey(dedupeKey: String) {
        val notificationId = Math.abs(dedupeKey.hashCode()).let { if (it == 0) 1001 else it }
        try {
            NotificationManagerCompat.from(context).cancel(notificationId)
        } catch (_: Exception) {}
    }

    fun cancelAllSystemNotifications() {
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (_: Exception) {}
    }

    private fun createSnoozePendingIntent(
        requestCode: Int,
        notificationId: Int,
        cardId: String,
        cardName: String,
        daysBefore: Int
    ): PendingIntent {
        val intent = Intent(context, TransactionActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_REMINDER
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_CARD_ID, cardId)
            putExtra(EXTRA_CARD_NAME, cardName)
            putExtra(EXTRA_DAYS_BEFORE, daysBefore)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun applyPrivacyGuard(
        builder: NotificationCompat.Builder,
        channelId: String,
        publicTitle: String,
        publicMessage: String,
        hideSensitive: Boolean,
        iconRes: Int = R.drawable.ic_notif_kapture
    ) {
        if (hideSensitive) {
            val publicNotification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(iconRes)
                .setColor(COLOR_BRAND_NAVY)
                .setContentTitle(publicTitle)
                .setContentText(publicMessage)
                .build()

            builder.setPublicVersion(publicNotification)
            builder.setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        } else {
            builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        }
    }

        private fun postNotification(
        notificationId: Int,
        notification: android.app.Notification
    ) {
        val now = System.currentTimeMillis()
        val dedupeKey = "notif_${notification.group ?: "none"}_$notificationId"
        val last = recentNotificationTimestamps[dedupeKey] ?: 0L
        if (now - last < 15_000L) {
            return
        }
        recentNotificationTimestamps[dedupeKey] = now

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(notificationId, notification)

            val groupKey = notification.group
            if (groupKey == GROUP_KEY_BILLS) {
                val summaryNotif = NotificationCompat.Builder(context, CHANNEL_ID_DUE_DATES)
                    .setSmallIcon(R.drawable.ic_notif_kapture)
                    .setColor(COLOR_BRAND_NAVY)
                    .setStyle(NotificationCompat.InboxStyle().setSummaryText("Bill Dues & Reminders"))
                    .setGroup(GROUP_KEY_BILLS)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .build()
                manager.notify(SUMMARY_NOTIFICATION_ID_BILLS, summaryNotif)
            } else if (groupKey == GROUP_KEY_TX) {
                val summaryNotif = NotificationCompat.Builder(context, CHANNEL_ID_TX_DETECTION)
                    .setSmallIcon(R.drawable.ic_notif_kapture)
                    .setColor(COLOR_BRAND_NAVY)
                    .setStyle(NotificationCompat.InboxStyle().setSummaryText("Card Activity"))
                    .setGroup(GROUP_KEY_TX)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .build()
                manager.notify(SUMMARY_NOTIFICATION_ID_TX, summaryNotif)
            }
        } catch (_: SecurityException) {
            // Handled when POST_NOTIFICATIONS runtime permission has not been granted
        }
    }
}
