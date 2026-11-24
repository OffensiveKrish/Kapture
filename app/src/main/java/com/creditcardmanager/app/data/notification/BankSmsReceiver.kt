package com.creditcardmanager.app.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BankSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sb = StringBuilder()
        var sender = ""
        var timestamp = System.currentTimeMillis()

        for (msg in messages) {
            sb.append(msg.messageBody)
            if (sender.isBlank()) {
                sender = msg.originatingAddress ?: ""
                timestamp = msg.timestampMillis
            }
        }

        val fullText = sb.toString()
        if (fullText.length < 15) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val pipeline = com.creditcardmanager.app.domain.detection.TransactionDetectionPipeline(context)
                pipeline.processIncomingAlert(
                    rawText = fullText,
                    timestamp = timestamp,
                    channel = "SMS",
                    senderAddress = sender
                )
            } catch (_: Exception) {
                // Ignore transient exceptions in background receiver
            } finally {
                pendingResult.finish()
            }
        }
    }
}
