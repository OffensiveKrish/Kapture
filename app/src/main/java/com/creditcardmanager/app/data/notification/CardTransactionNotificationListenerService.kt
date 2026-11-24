package com.creditcardmanager.app.data.notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CardTransactionNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        @Volatile
        var instance: CardTransactionNotificationListenerService? = null

        fun queryActiveBankingNotifications(): List<StatusBarNotification> {
            return runCatching {
                instance?.activeNotifications?.toList() ?: emptyList()
            }.getOrDefault(emptyList())
        }

        // Known banking, financial, email, and messaging apps
        val MONITORED_PACKAGES = setOf(
            // Email clients (Supported for bank transaction alert emails)
            "com.google.android.gm",               // Gmail
            "com.microsoft.office.outlook",        // Microsoft Outlook
            "com.samsung.android.email.provider",  // Samsung Email
            "com.yahoo.mobile.client.android.mail",// Yahoo Mail
            "ch.protonmail.android",               // ProtonMail
            "com.zoho.mail",                       // Zoho Mail
            "com.trtf.blue",                       // Blue Mail
            "com.fsck.k9",                         // K-9 Mail
            "net.thunderbird.android",             // Thunderbird
            "com.syntomo.email",                   // Spark Mail
            "com.my.mail",                         // myMail

            // SMS & Messaging Apps across OEMs
            "com.google.android.apps.messaging",   // Google Messages
            "com.samsung.android.messaging",       // Samsung Messages
            "com.android.mms",                     // AOSP / Xiaomi / Vivo / Moto SMS
            "com.oneplus.mms",                     // OnePlus Messages
            "com.coloros.mms",                     // Oppo / Realme Messages
            "com.vivo.mms",                        // Vivo Messages
            "com.motorola.messaging",              // Motorola Messages
            "com.truecaller",                      // Truecaller SMS

            // Banking Apps
            "com.snapwork.hdfc",                   // HDFC Bank
            "com.csam.icici.bank.imobile",         // ICICI iMobile
            "com.sbi.SBICard",                     // SBI Card
            "com.ge.capital.konysbiapp",           // SBI Card (Official App)
            "com.sbi.lotusintouch",                // SBI YONO
            "com.sbi.SBIFreedomPlus",              // SBI YONO Lite
            "com.sbi.quick",                       // SBI Quick
            "com.axis.mobile",                     // Axis Mobile
            "com.msf.kbank.mobile",                // Kotak Mobile
            "com.americanexpress.android.acctsvc.in", // Amex India
            "com.citibank.mobile.in",              // Citi India
            "com.rblbank.mobank",                  // RBL MoBank
            "com.yesbank",                         // Yes Bank
            "com.indusind",                        // IndusInd
            "co.onecard",                          // OneCard
            "com.fpl.onecard",                     // OneCard Alternate
            "com.idfcfirstbank.optimus",           // IDFC FIRST Bank
            "com.sc.mobile.in",                    // Standard Chartered India
            "com.federalbank.fedmobile",           // Federal Bank
            "co.jupiter.app",                      // Jupiter Money
            "com.epifi.paisa",                     // Fi Money
            "com.aufin.aubank",                    // AU Small Finance Bank
            "com.bankofbaroda.mconnect",           // Bank of Baroda
            "indwin.c3.shareapp",                  // Slice (Official App)

            // Payment and card aggregator apps
            "com.dreamplug.androidapp",             // CRED
            "com.amazon.mShop.android.shopping",    // Amazon Pay
            "com.phonepe.app",                     // PhonePe
            "com.google.android.apps.nbu.paisa.user", // Google Pay
            "net.one97.paytm",                     // Paytm
            "in.org.npci.upiapp"                   // BHIM
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val pkgName = sbn.packageName ?: return
        if (pkgName == packageName) return // Prevent recursive capture of own notifications

        val notification = sbn.notification ?: return

        // 1. Notification Group Unbundling:
        // When receiving a bundled group summary notification, unbundle and iterate through all active child notifications
        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        val groupKey = sbn.groupKey

        if (isGroupSummary && !groupKey.isNullOrBlank()) {
            val children = runCatching {
                activeNotifications?.filter { child ->
                    child != null &&
                    child.packageName == pkgName &&
                    child.groupKey == groupKey &&
                    (child.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0
                }
            }.getOrNull()

            if (!children.isNullOrEmpty()) {
                for (child in children) {
                    processNotificationPayload(child)
                }
                return
            }
        }

        // Process individual notification or summary when no separate children are active
        processNotificationPayload(sbn)
    }

    private fun processNotificationPayload(sbn: StatusBarNotification) {
        val pkgName = sbn.packageName ?: return
        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
        val ticker = sbn.notification?.tickerText?.toString() ?: ""

        val isMonitoredPackage = MONITORED_PACKAGES.contains(pkgName)

        val channelLabel = when {
            pkgName == "com.google.android.gm" -> "EMAIL (Gmail)"
            pkgName == "com.microsoft.office.outlook" -> "EMAIL (Outlook)"
            pkgName.contains("email") || pkgName.contains("mail") -> "EMAIL"
            pkgName.contains("messaging") || pkgName.contains("mms") -> "SMS"
            else -> "NOTIFICATION (${pkgName.substringAfterLast('.').uppercase()})"
        }

        // Infer sender candidate from notification title or subText (e.g. "SBI Card", "alerts@sbicard.com", "VK-SBICRD-S")
        val senderCandidate = when {
            title.isNotBlank() && !title.contains(" spent", ignoreCase = true) &&
                    !title.contains(" debited", ignoreCase = true) &&
                    !title.contains(" credited", ignoreCase = true) -> title
            subText.isNotBlank() -> subText
            else -> null
        }

        // Check if multiple individual lines are present in an InboxStyle bundle
        val distinctLines = textLines?.mapNotNull { it?.toString()?.trim() }?.filter { it.length >= 10 } ?: emptyList()
        val hasMultipleTransactionsInLines = distinctLines.size > 1 && distinctLines.count { isLikelyAlert(it) } > 1

        if (hasMultipleTransactionsInLines) {
            // Unbundle multi-line InboxStyle summary into individual transaction alerts
            for (line in distinctLines) {
                if (isLikelyAlert(line) || isMonitoredPackage) {
                    dispatchAlert(
                        text = if (title.isNotBlank()) "$title. $line" else line,
                        timestamp = sbn.postTime,
                        channel = channelLabel,
                        sourcePackage = pkgName,
                        sender = senderCandidate
                    )
                }
            }
            return
        }

        val parts = mutableListOf<String>()
        if (title.isNotBlank()) parts.add(title)
        if (bigText.isNotBlank()) {
            parts.add(bigText)
        } else if (text.isNotBlank()) {
            parts.add(text)
        }
        if (!textLines.isNullOrEmpty()) {
            parts.addAll(textLines.mapNotNull { it?.toString() }.filter { it.isNotBlank() })
        }
        if (subText.isNotBlank()) parts.add(subText)
        if (ticker.isNotBlank() && !parts.contains(ticker)) parts.add(ticker)

        val combined = parts.joinToString(". ").trim()
        if (combined.length < 10) return

        if (!isMonitoredPackage && !isLikelyAlert(combined)) {
            return
        }

        dispatchAlert(
            text = combined,
            timestamp = sbn.postTime,
            channel = channelLabel,
            sourcePackage = pkgName,
            sender = senderCandidate
        )
    }

    private fun isLikelyAlert(raw: String): Boolean {
        val lower = raw.lowercase()
        val hasAmount = lower.contains("rs") || lower.contains("inr") || lower.contains("₹") ||
                lower.contains("$") || lower.contains("usd") || lower.contains("eur") || lower.contains("€") ||
                lower.contains("gbp") || lower.contains("£") ||
                raw.contains(Regex("""(?i)(?:rs\.?|inr|₹|\$|usd|eur|€)?\s*([0-9,]+(?:\.[0-9]{1,2})?)\s*(?:rs\.?|inr|₹|\$|usd|eur|€)?"""))
        val hasCardCue = lower.contains("card") || lower.contains("credit card") || lower.contains("debit card") ||
                lower.contains("a/c") || lower.contains("acct") || lower.contains("••") || lower.contains("**") ||
                lower.contains("ending") || lower.contains("sbi card") || lower.contains("onecard") ||
                lower.contains("amex") || lower.contains("hdfc") || lower.contains("icici") ||
                lower.contains("axis") || lower.contains("kotak") || lower.contains("visa") ||
                lower.contains("mastercard") || lower.contains("rupay")
        val hasActionCue = lower.contains("spent") || lower.contains("debited") || lower.contains("charged") ||
                lower.contains("paid") || lower.contains("txn") || lower.contains("transaction") ||
                lower.contains("payment") || lower.contains("refund") || lower.contains("reversal") ||
                lower.contains("emi") || lower.contains("swiped") || lower.contains("used at") || lower.contains("used for") ||
                lower.contains("credited") || lower.contains("purchase") || lower.contains("alert")
        return hasAmount && (hasCardCue || hasActionCue)
    }

    private fun dispatchAlert(
        text: String,
        timestamp: Long,
        channel: String,
        sourcePackage: String,
        sender: String?
    ) {
        scope.launch {
            try {
                val pipeline = com.creditcardmanager.app.domain.detection.TransactionDetectionPipeline(applicationContext)
                pipeline.processIncomingAlert(
                    rawText = text,
                    timestamp = timestamp,
                    channel = channel,
                    sourcePackage = sourcePackage,
                    senderAddress = sender
                )
            } catch (_: Exception) {
                // Ignore transient parsing exceptions
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (instance == this) instance = null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) instance = null
    }
}
