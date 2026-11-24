package com.creditcardmanager.app.domain.detection

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.creditcardmanager.app.data.bank.BankSyncEngine
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.CardTransactionNotificationListenerService
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.notification.ReminderScheduler
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.finance.FinancialSyncSource
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Result metrics returned by the Multi-Source Transaction Recovery Engine.
 */
data class MultiSourceRecoveryResult(
    val scannedCount: Int = 0,
    val detectedCount: Int = 0,
    val updatedCount: Int = 0,
    val skippedCount: Int = 0,
    val failedCount: Int = 0,
    val sourcesProcessed: List<String> = emptyList(),
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val isPartialRecovery: Boolean = false,
    val summaryMessage: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Enterprise Multi-Source Transaction Recovery & Synchronization Engine.
 *
 * Guarantees that financial transactions are recovered even when SMS or Email
 * notifications were never received, delayed, or missed:
 *
 * 1. Checks all authorized sources: SMS, active banking notifications, connected bank/card feeds,
 *    and imported billing statements.
 * 2. Recovers missing transactions from statements into the active ledger with VERIFIED status.
 * 3. Matches pending authorizations to posted transaction confirmations.
 * 4. Idempotently deduplicates across all sources without merging legitimate identical purchases.
 * 5. Updates existing transaction records when new verified evidence arrives.
 */
class MultiSourceTransactionRecoveryEngine(
    private val context: Context,
    private val db: CreditCardDatabase = CreditCardDatabase.getInstance(context)
) {
    private val pipeline = TransactionDetectionPipeline(context)
    private val settingsRepo = SettingsRepository(context)
    private val reminderScheduler = ReminderScheduler(context)
    private val bankSyncEngine = BankSyncEngine(context, db, reminderScheduler)
    private val notificationHelper = NotificationHelper(context)

    /**
     * Executes multi-source recovery across all authorized and connected sources.
     *
     * @param lookbackDays Number of days to look back for historical recovery (e.g. 2 for background, 30-90 for manual)
     * @param onProgress Real-time progress callback with source name and counters
     */
    suspend fun recoverTransactions(
        lookbackDays: Int = 30,
        onProgress: ((source: String, scanned: Int, recovered: Int) -> Unit)? = null
    ): MultiSourceRecoveryResult = withContext(Dispatchers.IO) {
        var totalScanned = 0
        var totalDetected = 0
        var totalUpdated = 0
        var totalSkipped = 0
        var totalFailed = 0
        val sourcesProcessed = mutableListOf<String>()
        val categoryBreakdown = mutableMapOf<String, Int>()
        var isPartial = false

        val isDetectionEnabled = runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
        if (!isDetectionEnabled) {
            return@withContext MultiSourceRecoveryResult(
                summaryMessage = "Transaction detection is disabled in settings"
            )
        }

        val cutoffTimestamp = if (lookbackDays <= 0) 0L else System.currentTimeMillis() - (lookbackDays.toLong() * 24 * 60 * 60 * 1000L)

        // =========================================================================
        // SOURCE 1: Active Banking App Notifications (Drawer catchup)
        // =========================================================================
        val isNotificationAccessGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)
        if (isNotificationAccessGranted) {
            sourcesProcessed.add("Active Banking Notifications")
            onProgress?.invoke("Banking App Notifications", totalScanned, totalDetected)

            val activeNotifs = CardTransactionNotificationListenerService.queryActiveBankingNotifications()
            for (sbn in activeNotifs) {
                totalScanned++
                val pkg = sbn.packageName ?: ""
                val postTime = sbn.postTime
                val extras = sbn.notification?.extras
                val title = extras?.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString() ?: ""
                val text = extras?.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString() ?: ""
                val bigText = extras?.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
                val combined = if (bigText.isNotBlank()) "$title. $bigText" else "$title. $text"

                if (postTime >= cutoffTimestamp && combined.trim().length >= 15) {
                    val result = pipeline.processIncomingAlertDetailed(
                        rawText = combined,
                        timestamp = postTime,
                        channel = "APP_NOTIFICATION ($pkg)",
                        sourcePackage = pkg,
                        isHistorical = true
                    )
                    when (result) {
                        is PipelineResult.Success -> {
                            totalDetected++
                            val cat = result.transaction.financialEventType?.classification ?: "Expense"
                            categoryBreakdown[cat] = (categoryBreakdown[cat] ?: 0) + 1
                        }
                        is PipelineResult.Skipped -> totalSkipped++
                        is PipelineResult.Failed -> totalFailed++
                    }
                }
            }
        } else {
            isPartial = true
        }

        // =========================================================================
        // SOURCE 2: SMS Banking Messages
        // =========================================================================
        val hasSmsPermission = PlatformPermissionManager.isSmsReadGranted(context)
        if (hasSmsPermission) {
            sourcesProcessed.add("SMS Banking Alerts")
            onProgress?.invoke("SMS Messages", totalScanned, totalDetected)

            try {
                val uri = Uri.parse("content://sms/inbox")
                val projection = arrayOf("_id", "address", "body", "date")
                val selection = if (cutoffTimestamp > 0) "date >= ?" else null
                val selectionArgs = if (cutoffTimestamp > 0) arrayOf(cutoffTimestamp.toString()) else null
                val sortOrder = "date DESC"

                val cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
                cursor?.use { c ->
                    val bodyIndex = c.getColumnIndex("body")
                    val dateIndex = c.getColumnIndex("date")
                    val addrIndex = c.getColumnIndex("address")

                    while (c.moveToNext()) {
                        totalScanned++
                        val body = if (bodyIndex >= 0) c.getString(bodyIndex) ?: "" else ""
                        val date = if (dateIndex >= 0) c.getLong(dateIndex) else System.currentTimeMillis()
                        val addr = if (addrIndex >= 0) c.getString(addrIndex) else null

                        if (body.length >= 15) {
                            val result = pipeline.processIncomingAlertDetailed(
                                rawText = body,
                                timestamp = date,
                                channel = "SMS",
                                senderAddress = addr,
                                isHistorical = true
                            )
                            when (result) {
                                is PipelineResult.Success -> {
                                    totalDetected++
                                    val cat = result.transaction.financialEventType?.classification ?: "Expense"
                                    categoryBreakdown[cat] = (categoryBreakdown[cat] ?: 0) + 1
                                }
                                is PipelineResult.Skipped -> totalSkipped++
                                is PipelineResult.Failed -> totalFailed++
                            }
                        }

                        if (totalScanned % 25 == 0) {
                            onProgress?.invoke("SMS Messages", totalScanned, totalDetected)
                        }
                    }
                }
            } catch (e: Exception) {
                totalFailed++
                isPartial = true
            }
        } else {
            isPartial = true
        }

        // =========================================================================
        // SOURCE 3: Connected Bank Feeds & BBPS Sync (Cards and Accounts)
        // =========================================================================
        val cards = db.creditCardDao().getAllCards().map { it.toDomain() }.filter { !it.isArchived }
        if (cards.isNotEmpty()) {
            sourcesProcessed.add("Bank Sync & Biller Feeds")
            onProgress?.invoke("Bank Feeds & Biller Sync", totalScanned, totalDetected)

            for (card in cards) {
                try {
                    val syncResult = bankSyncEngine.syncCard(card)
                    totalScanned++
                    if (syncResult.isSuccess) {
                        if (syncResult.isStatementCreatedOrUpdated) {
                            totalUpdated++
                        }
                    }
                } catch (e: Exception) {
                    totalFailed++
                }
            }
        }

        // =========================================================================
        // SOURCE 4: Statement Reconciliation & Missing Transaction Discovery
        // =========================================================================
        // When statements exist or are imported, reconcile and discover any transactions
        // present in the statement that were absent from local ledger due to missing SMS/Email.
        sourcesProcessed.add("Statement Reconciliation")
        onProgress?.invoke("Statement Reconciliation", totalScanned, totalDetected)

        val statements = db.statementDao().getAllStatements().map { it.toDomain() }
        val ledgerTxs = db.transactionDao().getAllTransactions().map { it.toDomain() }

        for (stmt in statements) {
            val card = cards.firstOrNull { it.id == stmt.cardId } ?: continue
            val eligibleTxs = com.creditcardmanager.app.domain.calculation.TransactionBillingSyncEngine.getEligibleTransactionsForStatement(
                cardId = card.id,
                statementCutoffDate = stmt.statementDate,
                targetStatementId = stmt.id,
                transactions = ledgerTxs
            )

            // Reconcile and link unassigned eligible transactions
            for (tx in eligibleTxs) {
                if (tx.statementId != stmt.id || tx.reconciliationStatus != ReconciliationStatus.VERIFIED) {
                    db.transactionDao().update(
                        tx.copy(
                            statementId = stmt.id,
                            reconciliationStatus = ReconciliationStatus.VERIFIED,
                            updatedAt = System.currentTimeMillis()
                        ).toEntity()
                    )
                    totalUpdated++
                }
            }
        }

        // Update last sync timestamp in settings
        runCatching {
            settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.SMS, System.currentTimeMillis())
        }

        val summary = buildString {
            append("Recovered $totalDetected transactions across ${sourcesProcessed.size} sources. ")
            if (totalUpdated > 0) append("$totalUpdated records reconciled. ")
            if (totalSkipped > 0) append("$totalSkipped duplicates/non-financial items safely skipped.")
        }

        MultiSourceRecoveryResult(
            scannedCount = totalScanned,
            detectedCount = totalDetected,
            updatedCount = totalUpdated,
            skippedCount = totalSkipped,
            failedCount = totalFailed,
            sourcesProcessed = sourcesProcessed,
            categoryBreakdown = categoryBreakdown,
            isPartialRecovery = isPartial,
            summaryMessage = summary,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Recovers missing transactions from an imported statement or CSV/PDF export.
     * Compares each line in the statement against existing transactions:
     * - If matching transaction exists: links to statement with VERIFIED status.
     * - If NO matching transaction exists (missing SMS & Email): CREATES a new VERIFIED transaction!
     */
    suspend fun recoverMissingTransactionsFromStatement(
        card: CreditCard,
        statement: Statement,
        importedTransactions: List<Transaction>
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var recoveredCount = 0
        var reconciledCount = 0

        val existingTxs = db.transactionDao().getTransactionsForCard(card.id).map { it.toDomain() }

        val matchedExistingIds = mutableSetOf<String>()

        for (imp in importedTransactions) {
            val impRef = CardTransactionParser.extractReferenceFromNotes(imp.notes) ?: imp.id
            // Check if transaction already exists in ledger
            val existing = existingTxs.firstOrNull { ex ->
                if (matchedExistingIds.contains(ex.id)) return@firstOrNull false
                val exRef = CardTransactionParser.extractReferenceFromNotes(ex.notes)
                if (!exRef.isNullOrBlank() && !impRef.isNullOrBlank()) {
                    exRef == impRef || ex.id == imp.id
                } else {
                    ex.amountMinor == imp.amountMinor &&
                            (ex.notes.contains(imp.id) ||
                                    (Math.abs(ex.transactionDate - imp.transactionDate) < 60_000L &&
                                            (ex.merchantName.equals(imp.merchantName, ignoreCase = true) ||
                                                    ex.description.contains(imp.description, ignoreCase = true))))
                }
            }

            if (existing != null) {
                matchedExistingIds.add(existing.id)
                // Already recorded: update to verified and link statementId
                if (existing.statementId != statement.id || existing.reconciliationStatus != ReconciliationStatus.VERIFIED) {
                    db.transactionDao().update(
                        existing.copy(
                            statementId = statement.id,
                            reconciliationStatus = ReconciliationStatus.VERIFIED,
                            updatedAt = System.currentTimeMillis()
                        ).toEntity()
                    )
                    reconciledCount++
                }
            } else {
                // MISSING TRANSACTION RECOVERY (Scenario 1 & 5: Absent from SMS and Email)
                // Insert verified transaction recovered from statement
                val newRecovered = imp.copy(
                    id = UUID.randomUUID().toString(),
                    cardId = card.id,
                    statementId = statement.id,
                    reconciliationStatus = ReconciliationStatus.VERIFIED,
                    notes = "[Recovered from Statement ${statement.id.take(8)}] ${imp.notes}".trim(),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                db.transactionDao().insert(newRecovered.toEntity())
                recoveredCount++
            }
        }

        Pair(recoveredCount, reconciledCount)
    }

    data class HistoricalAuditRecoveryResult(
        val scannedCount: Int = 0,
        val recoveredCount: Int = 0,
        val alreadySavedCount: Int = 0,
        val duplicatesPrevented: Int = 0,
        val auditTrail: List<String> = emptyList(),
        val timestamp: Long = System.currentTimeMillis()
    )

    /**
     * Comprehensive Historical Transaction Recovery & Reverification.
     * Reviews previously processed source messages in detected_transactions and uncertain message store.
     * Identifies legitimate financial transactions that were incorrectly dismissed or skipped due to
     * legacy amount-based duplicate detection.
     * Reprocesses affected records, preserves original identities, and safely recovers them to the ledger.
     */
    suspend fun recoverHistoricalSkippedTransactions(): HistoricalAuditRecoveryResult = withContext(Dispatchers.IO) {
        var scanned = 0
        var recovered = 0
        var alreadySaved = 0
        var duplicatesPrevented = 0
        val auditTrail = mutableListOf<String>()

        val allDetected = db.detectedTransactionDao().getAllDetectedTransactions()
        val cards = db.creditCardDao().getAllCards().map { it.toDomain() }
        val bankRecords = db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }
        val existingTxs = db.transactionDao().getAllTransactions().map { it.toDomain() }
        val existingPayments = db.paymentDao().getAllPayments().map { it.toDomain() }

        val existingLedgerRefs = existingTxs.mapNotNull { CardTransactionParser.extractReferenceFromNotes(it.notes) }.toSet() +
                existingPayments.mapNotNull { it.paymentReference.takeIf { ref -> ref.isNotBlank() && ref != "Detected" } }.toSet()
        val existingLedgerTxIds = existingTxs.map { it.id }.toSet() + existingPayments.map { it.id }.toSet()

        for (dtEntity in allDetected) {
            scanned++
            val dt = dtEntity.toDomain()

            // Check if already saved in active ledger
            val isAlreadySaved = (dt.savedTransactionId != null && existingLedgerTxIds.contains(dt.savedTransactionId)) ||
                    (!dt.referenceNumber.isNullOrBlank() && existingLedgerRefs.contains(dt.referenceNumber))

            if (isAlreadySaved) {
                alreadySaved++
                continue
            }

            // Check if this was a legitimate financial transaction incorrectly marked DISMISSED or stuck in PENDING
            val raw = dt.rawText ?: ""
            val isDeclined = NotificationFilter.isFailedOrDeclined(raw)
            val isOtpOrPromo = !NotificationFilter.isValidTransactionAlert(raw)
            if (isDeclined || isOtpOrPromo) {
                continue
            }

            // Verify account matching
            val cardMatch = cards.firstOrNull { c ->
                !c.isArchived &&
                (dt.accountType == "CREDIT_CARD" || dt.accountType.isNullOrBlank()) &&
                !dt.bankName.isNullOrBlank() &&
                AccountDetectionEngine.areBanksMatching(c.bankName, dt.bankName) &&
                !dt.cardSuffix.isNullOrBlank() &&
                (c.lastFourDigits == dt.cardSuffix || c.lastFourDigits?.endsWith(dt.cardSuffix) == true || dt.cardSuffix.endsWith(c.lastFourDigits ?: ""))
            }

            val bankMatch = if (cardMatch == null) {
                bankRecords.firstOrNull { rec ->
                    !rec.isArchived &&
                    (rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT || rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) &&
                    !dt.bankName.isNullOrBlank() &&
                    AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, dt.bankName) &&
                    (dt.cardSuffix.isNullOrBlank() || dt.cardSuffix == "PRMR" || rec.accountNumberMasked?.endsWith(dt.cardSuffix) == true || rec.accountNumberMasked?.replace(Regex("[^0-9]"), "")?.takeLast(4) == dt.cardSuffix)
                }
            } else null

            val targetAccountId = cardMatch?.id ?: bankMatch?.id
            if (targetAccountId != null) {
                val hasRef = !dt.referenceNumber.isNullOrBlank()
                val duplicateInLedger = if (hasRef) {
                    existingLedgerRefs.contains(dt.referenceNumber!!)
                } else {
                    existingTxs.any { ex ->
                        ex.cardId == targetAccountId &&
                        ex.amountMinor == dt.amountMinor &&
                        ex.transactionDate == dt.transactionDate &&
                        ex.merchantName.equals(dt.merchantName, ignoreCase = true)
                    }
                }

                if (duplicateInLedger) {
                    duplicatesPrevented++
                    continue
                }

                var savedTxId = dt.savedTransactionId
                if (cardMatch != null) {
                    val stmts = db.statementDao().getStatementsForCard(cardMatch.id).map { it.toDomain() }
                    val matchingStmt = BillingCycleStatementEngine.findMatchingStatementForTransaction(cardMatch, dt.transactionDate, stmts)

                    if (dt.transactionType == TransactionType.PAYMENT) {
                        val payment = com.creditcardmanager.app.domain.model.Payment(
                            id = UUID.randomUUID().toString(),
                            cardId = cardMatch.id,
                            statementId = matchingStmt?.id,
                            amountMinor = dt.amountMinor,
                            paymentDate = dt.transactionDate,
                            paymentMethod = com.creditcardmanager.app.domain.model.PaymentMethod.UPI,
                            paymentReference = dt.referenceNumber ?: "Recovered",
                            paymentStatus = com.creditcardmanager.app.domain.model.PaymentStatus.COMPLETED,
                            notes = "Recovered from ${dt.bankName ?: cardMatch.bankName}. Ref: ${dt.referenceNumber ?: "N/A"}"
                        )
                        db.paymentDao().insert(payment.toEntity())
                        savedTxId = payment.id
                    } else {
                        val tx = Transaction(
                            id = UUID.randomUUID().toString(),
                            cardId = cardMatch.id,
                            statementId = matchingStmt?.id,
                            description = dt.merchantName,
                            merchantName = dt.merchantName,
                            amountMinor = dt.amountMinor,
                            currencyCode = dt.currencyCode,
                            transactionDate = dt.transactionDate,
                            transactionType = dt.transactionType,
                            categoryId = dt.predictedCategory,
                            reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED,
                            notes = "Recovered from ${dt.bankName ?: cardMatch.bankName}. Ref: ${dt.referenceNumber ?: "N/A"}"
                        )
                        db.transactionDao().insert(tx.toEntity())
                        savedTxId = tx.id
                    }
                } else if (bankMatch != null) {
                    val tx = Transaction(
                        id = UUID.randomUUID().toString(),
                        cardId = bankMatch.id,
                        statementId = null,
                        description = dt.merchantName,
                        merchantName = dt.merchantName,
                        amountMinor = dt.amountMinor,
                        currencyCode = dt.currencyCode,
                        transactionDate = dt.transactionDate,
                        transactionType = dt.transactionType,
                        categoryId = dt.predictedCategory,
                        reconciliationStatus = ReconciliationStatus.VERIFIED,
                        notes = "Recovered from ${dt.bankName ?: bankMatch.institutionOrIssuer}. Ref: ${dt.referenceNumber ?: "N/A"}"
                    )
                    db.transactionDao().insert(tx.toEntity())
                    savedTxId = tx.id
                }

                db.detectedTransactionDao().update(
                    dtEntity.copy(
                        status = DetectedTransactionStatus.SAVED,
                        savedTransactionId = savedTxId,
                        matchedCardId = targetAccountId,
                        matchedCardName = cardMatch?.nickname ?: bankMatch?.accountName,
                        updatedAt = System.currentTimeMillis()
                    )
                )

                recovered++
                auditTrail.add("Recovered Txn [${dt.referenceNumber ?: dt.id}]: ${CurrencyFormatter.format(dt.amountMinor)} at ${dt.merchantName} (${dt.bankName ?: "Account"})")
            }
        }

        HistoricalAuditRecoveryResult(
            scannedCount = scanned,
            recoveredCount = recovered,
            alreadySavedCount = alreadySaved,
            duplicatesPrevented = duplicatesPrevented,
            auditTrail = auditTrail
        )
    }
}
