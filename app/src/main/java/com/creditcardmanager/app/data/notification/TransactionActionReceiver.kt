package com.creditcardmanager.app.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.creditcardmanager.app.data.auth.GoogleAuthManager
import com.creditcardmanager.app.data.backup.BackupManager
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.sync.GoogleCloudSyncEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TransactionActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 0)
        val recommendationId = intent.getStringExtra(NotificationHelper.EXTRA_RECOMMENDATION_ID)
            ?: intent.getStringExtra(NotificationHelper.EXTRA_TX_ID)

        // Dismiss the notification shade item
        if (notificationId != 0) {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }

        if (action == NotificationHelper.ACTION_SNOOZE_REMINDER) {
            val cardId = intent.getStringExtra(NotificationHelper.EXTRA_CARD_ID) ?: ""
            val cardName = intent.getStringExtra(NotificationHelper.EXTRA_CARD_NAME) ?: "Credit Card"
            val daysBefore = intent.getIntExtra(NotificationHelper.EXTRA_DAYS_BEFORE, 0)

            if (cardId.isNotBlank()) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                val snoozeTime = System.currentTimeMillis() + (2 * 60 * 60 * 1000L) // 2 hours
                val reminderIntent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("cardId", cardId)
                    putExtra("cardName", cardName)
                    putExtra("daysBefore", daysBefore)
                    putExtra("isSnoozed", true)
                }
                val requestCode = (cardId.hashCode() * 31) + 8888
                val pendingIntent = android.app.PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    reminderIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    alarmManager?.setAndAllowWhileIdle(
                        android.app.AlarmManager.RTC_WAKEUP,
                        snoozeTime,
                        pendingIntent
                    )
                } catch (_: Exception) {
                    alarmManager?.set(
                        android.app.AlarmManager.RTC_WAKEUP,
                        snoozeTime,
                        pendingIntent
                    )
                }
            }
            return
        }

        if (action == NotificationHelper.ACTION_DISMISS_DETECTED_TRANSACTION) {
            if (!recommendationId.isNullOrBlank()) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = CreditCardDatabase.getInstance(context)
                        db.detectedTransactionDao().updateStatus(
                            id = recommendationId,
                            status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.DISMISSED
                        )
                    } catch (_: Exception) {
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            return
        }

        if (action == NotificationHelper.ACTION_SAVE_DETECTED_TRANSACTION) {
            val pendingResult = goAsync()
            val amountMinor = intent.getLongExtra(NotificationHelper.EXTRA_AMOUNT_MINOR, 0L)
            val currencyCode = intent.getStringExtra(NotificationHelper.EXTRA_CURRENCY_CODE) ?: "INR"
            val merchant = intent.getStringExtra(NotificationHelper.EXTRA_MERCHANT) ?: "Card Merchant"
            val category = intent.getStringExtra(NotificationHelper.EXTRA_CATEGORY) ?: "cat_shopping"
            val cardIdExtra = intent.getStringExtra(NotificationHelper.EXTRA_CARD_ID) ?: ""
            val cardSuffix = intent.getStringExtra(NotificationHelper.EXTRA_CARD_SUFFIX) ?: ""
            val txTypeName = intent.getStringExtra(NotificationHelper.EXTRA_TX_TYPE) ?: TransactionType.PURCHASE.name
            val txType = runCatching { TransactionType.valueOf(txTypeName) }.getOrDefault(TransactionType.PURCHASE)
            val txDate = intent.getLongExtra(NotificationHelper.EXTRA_TX_DATE, System.currentTimeMillis())
            val refNumber = intent.getStringExtra(NotificationHelper.EXTRA_REF_NUMBER) ?: ""
            val rawText = intent.getStringExtra(NotificationHelper.EXTRA_RAW_TEXT) ?: ""

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = CreditCardDatabase.getInstance(context)

                    // 1. Check if persistent recommendation exists
                    val existingRec = if (!recommendationId.isNullOrBlank()) {
                        db.detectedTransactionDao().getDetectedTransactionById(recommendationId)?.toDomain()
                    } else null

                    // If already saved, exit idempotently
                    if (existingRec != null && existingRec.status == com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED) {
                        return@launch
                    }

                    val effectiveAmountMinor = existingRec?.amountMinor ?: amountMinor
                    if (effectiveAmountMinor <= 0L) return@launch

                    val effectiveCurrency = existingRec?.currencyCode ?: currencyCode
                    val effectiveMerchant = existingRec?.merchantName ?: merchant
                    val effectiveTxType = existingRec?.transactionType ?: txType
                    val effectiveCategory = existingRec?.predictedCategory ?: category
                    val effectiveDate = existingRec?.transactionDate ?: txDate
                    val effectiveRef = existingRec?.referenceNumber ?: refNumber
                    val effectiveSuffix = existingRec?.cardSuffix ?: cardSuffix

                    val rawLower = (existingRec?.rawText ?: rawText).lowercase(java.util.Locale.ROOT)
                    val isExplicitBankTx = existingRec?.accountType == "BANK_ACCOUNT" ||
                            rawLower.contains("payments bank") ||
                            rawLower.contains("airtel payments bank") ||
                            rawLower.contains("airbnk") ||
                            rawLower.contains("debited from a/c") ||
                            rawLower.contains("savings a/c") ||
                            rawLower.contains("current a/c") ||
                            rawLower.contains("bank a/c")

                    if (isExplicitBankTx) {
                        // Strict financial account separation: Never save bank account transactions into credit card ledger!
                        val bankRecords = db.financialRecordDao().getAllFinancialRecords()
                        val matchingBank = if (effectiveSuffix.isNotBlank()) {
                            bankRecords.firstOrNull { rec ->
                                rec.accountNumberMasked?.contains(effectiveSuffix) == true ||
                                rec.accountNumberMasked?.endsWith(effectiveSuffix) == true
                            }
                        } else {
                            bankRecords.firstOrNull { rec ->
                                (existingRec?.bankName != null && rec.institutionOrIssuer.contains(existingRec.bankName, ignoreCase = true)) ||
                                (rawLower.contains("airtel") && rec.institutionOrIssuer.contains("airtel", ignoreCase = true))
                            }
                        }

                        if (!recommendationId.isNullOrBlank()) {
                            db.detectedTransactionDao().updateStatus(
                                id = recommendationId,
                                status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
                                savedTxId = matchingBank?.id
                            )
                        }
                        return@launch
                    }

                    val allCards = db.creditCardDao().getAllCards()

                    // Resolve Card ID
                    var targetCardId = existingRec?.matchedCardId ?: cardIdExtra

                    if (targetCardId.isBlank() && effectiveSuffix.isNotBlank()) {
                        val matched = allCards.firstOrNull { it.lastFourDigits == effectiveSuffix }
                        if (matched != null) {
                            targetCardId = matched.id
                        }
                    }

                    // Strict Financial Account Separation: NEVER silently default to first card!
                    if (targetCardId.isBlank()) {
                        // Account could not be identified confidently; require manual selection
                        return@launch
                    }

                    val cardStatements = db.statementDao().getStatementsForCard(targetCardId).map { it.toDomain() }
                    val targetCard = allCards.firstOrNull { it.id == targetCardId }?.toDomain()

                    val matchingStmt = if (targetCard != null) {
                        BillingCycleStatementEngine.findMatchingStatementForTransaction(
                            card = targetCard,
                            transactionDate = effectiveDate,
                            existingStatements = cardStatements
                        )
                    } else null

                    var createdId = ""

                    if (effectiveTxType == TransactionType.PAYMENT) {
                        // Check duplicate payments within 24 hours
                        val existingPayments = db.paymentDao().getPaymentsForCard(targetCardId)
                        val isDuplicate = existingPayments.any { p ->
                            p.amountMinor == effectiveAmountMinor &&
                                    Math.abs(p.paymentDate - effectiveDate) < (24 * 60 * 60 * 1000L)
                        }

                        if (!isDuplicate) {
                            val payment = Payment(
                                cardId = targetCardId,
                                statementId = matchingStmt?.id,
                                amountMinor = effectiveAmountMinor,
                                paymentDate = effectiveDate,
                                paymentMethod = PaymentMethod.UPI,
                                paymentReference = effectiveRef.ifBlank { "Detected" },
                                notes = "Saved with 1 tap from notification center. $rawText".take(250).trim(),
                                paymentStatus = PaymentStatus.COMPLETED
                            )
                            db.paymentDao().insert(payment.toEntity())
                            createdId = payment.id

                            val securityManager = com.creditcardmanager.app.data.security.AppSecurityManager(context)
                            val hideSensitive = securityManager.hideSensitiveInNotificationsFlow.first()

                            val helper = NotificationHelper(context)
                            helper.showPaymentConfirmationNotification(
                                notificationId = payment.id.hashCode(),
                                card = targetCard,
                                amountMinor = effectiveAmountMinor,
                                paymentRef = effectiveRef,
                                hideSensitive = hideSensitive
                            )
                        }
                    } else {
                        // Check duplicate transactions within 24 hours
                        val existingTxs = db.transactionDao().getTransactionsForCard(targetCardId)
                        val isDuplicate = existingTxs.any { tx ->
                            tx.amountMinor == effectiveAmountMinor &&
                                    Math.abs(tx.transactionDate - effectiveDate) < (24 * 60 * 60 * 1000L) &&
                                    (tx.merchantName.contains(effectiveMerchant, ignoreCase = true) || effectiveMerchant.contains(tx.merchantName, ignoreCase = true))
                        }

                        if (!isDuplicate) {
                            val transaction = Transaction(
                                cardId = targetCardId,
                                statementId = matchingStmt?.id,
                                description = effectiveMerchant,
                                merchantName = effectiveMerchant,
                                amountMinor = effectiveAmountMinor,
                                currencyCode = effectiveCurrency,
                                transactionDate = effectiveDate,
                                transactionType = effectiveTxType,
                                categoryId = effectiveCategory,
                                notes = "Saved with 1 tap from notification center. Ref: ${effectiveRef.ifBlank { "N/A" }}".trim(),
                                reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED
                            )
                            db.transactionDao().insert(transaction.toEntity())
                            createdId = transaction.id

                            // If linked to statement, recalculate statement totals atomically
                            if (matchingStmt != null) {
                                val allTxsForStmt = db.transactionDao().getTransactionsForCard(targetCardId).map { it.toDomain() }.filter { it.statementId == matchingStmt.id }
                                val txNet = allTxsForStmt.sumOf { it.balanceEffectMinor }
                                val updatedStmt = matchingStmt.copy(
                                    statementClosingBalanceMinor = txNet.coerceAtLeast(0L),
                                    originalClosingBalanceMinor = matchingStmt.originalClosingBalanceMinor ?: matchingStmt.statementClosingBalanceMinor,
                                    updatedAt = System.currentTimeMillis()
                                )
                                db.statementDao().update(updatedStmt.toEntity())
                            }

                            val securityManager = com.creditcardmanager.app.data.security.AppSecurityManager(context)
                            val hideSensitive = securityManager.hideSensitiveInNotificationsFlow.first()

                            val helper = NotificationHelper(context)
                            helper.showPaymentConfirmationNotification(
                                notificationId = transaction.id.hashCode(),
                                card = targetCard,
                                amountMinor = effectiveAmountMinor,
                                paymentRef = effectiveRef,
                                hideSensitive = hideSensitive
                            )
                        }
                    }

                    // Mark recommendation as SAVED in persistent database
                    if (!recommendationId.isNullOrBlank()) {
                        db.detectedTransactionDao().updateStatus(
                            id = recommendationId,
                            status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
                            savedTxId = createdId.ifBlank { null }
                        )
                    }

                    // Trigger cloud backup if user has connected Google Account
                    try {
                        val authManager = GoogleAuthManager(context)
                        val user = authManager.getCurrentUser()
                        if (user != null && user.isCloudSyncEnabled) {
                            val backupManager = BackupManager(context)
                            val syncEngine = GoogleCloudSyncEngine(context, authManager, backupManager, db)
                            syncEngine.performCloudSync()
                        }
                    } catch (_: Exception) {
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
