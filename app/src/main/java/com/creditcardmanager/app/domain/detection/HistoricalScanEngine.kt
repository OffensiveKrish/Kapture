package com.creditcardmanager.app.domain.detection

import android.Manifest
import android.app.Notification
import android.content.Context
import android.net.Uri
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.CardTransactionNotificationListenerService
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialScanSummary
import com.creditcardmanager.app.domain.model.HistoricalScanState
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.coroutineContext

private data class ScanRawItem(
    val text: String,
    val timestamp: Long,
    val channel: String,
    val sourcePackage: String?,
    val sender: String?
)

/**
 * Historical Data Auto-Detection Engine.
 *
 * Coordinates scanning across previously available SMS messages, banking status bar
 * notifications, and supported email data.
 *
 * Uses the exact same detection, parsing, validation, classification, and deduplication
 * pipeline as real-time alerts.
 * Identifies and reports all supported financial categories:
 * Transactions, Debits, Credits, Refunds, UPI transactions, EMI installments,
 * Statements, and Account Alerts.
 */
class HistoricalScanEngine(
    private val context: Context,
    private val db: CreditCardDatabase = CreditCardDatabase.getInstance(context),
    private val pipeline: TransactionDetectionPipeline = TransactionDetectionPipeline(context),
    private val settingsRepo: SettingsRepository = SettingsRepository(context)
) {

    /**
     * Executes the historical data auto-detection scan.
     *
     * @param daysBack Number of past days to scan (0 = All time)
     * @param onProgress Callback receiving real-time scanning progress updates
     * @return Final HistoricalScanState (Completed, PermissionRequired, or Failed)
     */
    suspend fun executeHistoricalScan(
        daysBack: Int = 0,
        startDate: Long? = null,
        endDate: Long? = null,
        includeCreditCards: Boolean = true,
        includeBankAccounts: Boolean = true,
        onProgress: (HistoricalScanState) -> Unit = {}
    ): HistoricalScanState = withContext(Dispatchers.IO) {
        // 1. Permission Check
        if (!PlatformPermissionManager.isSmsReadGranted(context)) {
            val state = HistoricalScanState.PermissionRequired(listOf(Manifest.permission.READ_SMS))
            onProgress(state)
            return@withContext state
        }

        val minTime: Long? = when {
            startDate != null && startDate > 0L -> startDate
            daysBack > 0 -> System.currentTimeMillis() - (daysBack.toLong() * 24 * 60 * 60 * 1000L)
            else -> null
        }
        val maxTime: Long? = when {
            endDate != null && endDate > 0L -> endDate
            else -> null
        }
        var scannedCount = 0
        var transactionsTotal = 0
        var transactionsNew = 0
        var transactionsExisting = 0
        var debitsCount = 0
        var creditsCount = 0
        var refundsCount = 0
        var upiCount = 0
        var emiCount = 0
        var statementsTotal = 0
        var statementsNew = 0
        var statementsExisting = 0
        var skippedCount = 0
        var failedCount = 0
        val rawItems = mutableListOf<ScanRawItem>()
        val categoryBreakdown = mutableMapOf<String, Int>()
        val candidates = mutableListOf<AccountDetectionEngine.RawDetectionCandidate>()
        val detectedStatementsList = mutableListOf<DetectedStatement>()
        val existingDbStatements = runCatching { db.statementDao().getAllStatements() }.getOrDefault(emptyList())

        try {
            // Initial progress notification
            onProgress(
                HistoricalScanState.Scanning(
                    source = "Initializing historical scan...",
                    progress = 0,
                    total = 100,
                    scannedCount = 0,
                    detectedCount = 0,
                    skippedCount = 0,
                    failedCount = 0,
                    categoryBreakdown = emptyMap()
                )
            )

            // Step 1: Query Active / Recent Banking Notifications (if Notification Access is enabled)
            if (PlatformPermissionManager.isNotificationListenerEnabled(context)) {
                val activeNotifs = CardTransactionNotificationListenerService.queryActiveBankingNotifications()
                val bankingNotifs = activeNotifs.filter { sbn ->
                    val pkg = sbn.packageName ?: ""
                    val inTimeWindow = (minTime == null || sbn.postTime >= minTime) && (maxTime == null || sbn.postTime <= maxTime)
                    CardTransactionNotificationListenerService.MONITORED_PACKAGES.contains(pkg) && inTimeWindow
                }

                if (bankingNotifs.isNotEmpty()) {
                    for (sbn in bankingNotifs) {
                        val extras = sbn.notification?.extras
                        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
                        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
                        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
                        val combined = if (bigText.isNotBlank()) "$title. $bigText" else "$title. $text"
                        val channel = "NOTIFICATION (${sbn.packageName.substringAfterLast('.').uppercase()})"
                        rawItems.add(ScanRawItem(combined, sbn.postTime, channel, sbn.packageName, null))
                    }
                }
            }

            // Step 2: Query SMS Messages via ContentResolver
            val uri = Uri.parse("content://sms/inbox")
            val projection = arrayOf("_id", "address", "body", "date")

            val selectionClauses = mutableListOf<String>()
            val selectionArgs = mutableListOf<String>()

            if (minTime != null && minTime > 0L) {
                selectionClauses.add("date >= ?")
                selectionArgs.add(minTime.toString())
            }
            if (maxTime != null && maxTime > 0L) {
                selectionClauses.add("date <= ?")
                selectionArgs.add(maxTime.toString())
            }

            val selection = if (selectionClauses.isEmpty()) null else selectionClauses.joinToString(" AND ")
            val selectionArgsArray = if (selectionArgs.isEmpty()) null else selectionArgs.toTypedArray()
            val sortOrder = "date DESC"

            val cursor = context.contentResolver.query(uri, projection, selection, selectionArgsArray, sortOrder)
            cursor?.use { c ->
                val bodyIndex = c.getColumnIndex("body")
                val dateIndex = c.getColumnIndex("date")
                val addrIndex = c.getColumnIndex("address")

                while (c.moveToNext() && coroutineContext.isActive) {
                    val body = if (bodyIndex >= 0) c.getString(bodyIndex) ?: "" else ""
                    val date = if (dateIndex >= 0) c.getLong(dateIndex) else System.currentTimeMillis()
                    val addr = if (addrIndex >= 0) c.getString(addrIndex) else null

                    if (minTime != null && date < minTime) continue
                    if (maxTime != null && date > maxTime) continue

                    rawItems.add(ScanRawItem(body, date, "SMS", null, addr))
                }
            }

            // Step 3: Phase 1 - Financial Account & Card Discovery FIRST
            onProgress(
                HistoricalScanState.Scanning(
                    source = "Discovering cards & accounts...",
                    progress = 5,
                    total = 100,
                    scannedCount = 0,
                    detectedCount = 0,
                    skippedCount = 0,
                    failedCount = 0,
                    categoryBreakdown = emptyMap()
                )
            )

            for (item in rawItems) {
                val trimmed = item.text.trim()
                if (trimmed.length < 15) continue
                try {
                    val cand = AccountDetectionEngine.parseCandidate(trimmed, item.sender ?: item.channel, item.timestamp)
                    if (cand != null) {
                        val isCard = cand.accountType == DetectedAccountType.CREDIT_CARD
                        val isBank = cand.accountType == DetectedAccountType.BANK_ACCOUNT
                        if ((isCard && includeCreditCards) || (isBank && includeBankAccounts) || (!isCard && !isBank)) {
                            candidates.add(cand)
                        }
                    }
                } catch (_: Exception) {}
            }

            val existingCards = db.creditCardDao().getAllCards().map { it.toDomain() }
            val existingRecords = db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }
            val consolidatedAccounts = AccountDetectionEngine.consolidateAndMatch(candidates, existingCards, existingRecords)
                .filter {
                    if (it.accountType == com.creditcardmanager.app.domain.model.DetectedAccountType.CREDIT_CARD ||
                        it.accountType == com.creditcardmanager.app.domain.model.DetectedAccountType.BANK_ACCOUNT) {
                        it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }
                    } else true
                }

            val autoDetectAccounts = runCatching { settingsRepo.autoDetectAccountsFlow.first() }.getOrDefault(true)
            val updatedAccounts = if (autoDetectAccounts) {
                consolidatedAccounts.map { acc ->
                    if (acc.status == DetectedAccountStatus.NEW_DETECTED && AccountDetectionEngine.isConfidentAsset(acc)) {
                        if (acc.accountType == DetectedAccountType.CREDIT_CARD) {
                            val card = AccountDetectionEngine.autoCreateCreditCard(acc)
                            db.creditCardDao().insert(card.toEntity())
                            acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = card.id)
                        } else {
                            val record = AccountDetectionEngine.autoCreateFinancialRecord(acc)
                            db.financialRecordDao().insertRecord(record.toEntity())
                            acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = record.id)
                        }
                    } else if (acc.status == DetectedAccountStatus.CONFLICT && acc.matchedExistingCardId != null) {
                        if (acc.accountType == DetectedAccountType.CREDIT_CARD) {
                            val existing = existingCards.firstOrNull { it.id == acc.matchedExistingCardId }
                            if (existing != null && acc.creditLimitMinor != null && acc.creditLimitMinor > 0L && acc.creditLimitMinor != existing.creditLimitMinor) {
                                db.creditCardDao().update(existing.copy(creditLimitMinor = acc.creditLimitMinor, updatedAt = System.currentTimeMillis()).toEntity())
                            }
                        } else {
                            val existingRec = existingRecords.firstOrNull { it.id == acc.matchedExistingCardId }
                            if (existingRec != null && acc.currentBalanceMinor != null && acc.currentBalanceMinor > 0L && acc.currentBalanceMinor != existingRec.currentBalanceMinor) {
                                db.financialRecordDao().updateRecord(existingRec.copy(currentBalanceMinor = acc.currentBalanceMinor, lastUpdatedTimestamp = System.currentTimeMillis()).toEntity())
                            }
                        }
                        acc
                    } else {
                        acc
                    }
                }
            } else {
                consolidatedAccounts
            }

            // Step 4: Phase 2 - Transaction Detection with fresh Session Cache
            val sessionCache = pipeline.createScanSessionCache()

            suspend fun processItem(
                text: String,
                timestamp: Long,
                channel: String,
                sourcePackage: String?,
                sender: String?
            ) {
                val trimmed = text.trim()
                if (trimmed.length < 15) {
                    skippedCount++
                    return
                }

                if (minTime != null && timestamp < minTime) return
                if (maxTime != null && timestamp > maxTime) return

                // 1. Check for Credit Card Statement alert
                if (includeCreditCards) {
                    try {
                        val stmt = StatementIntelligenceEngine.parseStatementText(trimmed, timestamp)
                        if (stmt != null) {
                            val isDuplicateStmt = detectedStatementsList.any { it.rawText == stmt.rawText } ||
                                    existingDbStatements.any { s ->
                                        stmt.cardSuffix != null &&
                                                s.statementClosingBalanceMinor == stmt.statementClosingBalanceMinor &&
                                                kotlin.math.abs(s.statementDate - stmt.statementDate) < (15L * 24 * 60 * 60 * 1000L)
                                    }
                            if (isDuplicateStmt) {
                                statementsExisting++
                            } else {
                                statementsNew++
                                detectedStatementsList.add(stmt)
                            }
                            statementsTotal++
                            categoryBreakdown["Credit Card Statements"] = (categoryBreakdown["Credit Card Statements"] ?: 0) + 1
                        }
                    } catch (_: Exception) {}
                }

                // 2. Process through unified transaction detection pipeline
                try {
                    val result = pipeline.processIncomingAlertDetailed(
                        rawText = trimmed,
                        timestamp = timestamp,
                        channel = channel,
                        sourcePackage = sourcePackage,
                        senderAddress = sender,
                        isHistorical = true,
                        sessionCache = sessionCache
                    )
                    when (result) {
                        is PipelineResult.Success -> {
                            transactionsNew++
                            transactionsTotal++
                            val tx = result.transaction
                            val lower = trimmed.lowercase(Locale.ROOT)
                            val isUpi = lower.contains("upi") || lower.contains("vpa") || tx.merchantName.contains("upi", ignoreCase = true)
                            val isEmi = tx.transactionType == TransactionType.EMI_INSTALLMENT || lower.contains("emi")
                            val isRefund = tx.transactionType == TransactionType.REFUND || lower.contains("refund") || lower.contains("reversed")
                            val isCredit = tx.transactionType == TransactionType.PAYMENT ||
                                    tx.financialEventType == FinancialEventType.BANK_CREDIT ||
                                    tx.financialEventType == FinancialEventType.WALLET_TOPUP ||
                                    tx.financialEventType == FinancialEventType.CARD_REPAYMENT ||
                                    lower.contains("credited")

                            if (isUpi) {
                                upiCount++
                                categoryBreakdown["UPI Transactions"] = (categoryBreakdown["UPI Transactions"] ?: 0) + 1
                            }
                            if (isEmi) {
                                emiCount++
                                categoryBreakdown["EMI Transactions"] = (categoryBreakdown["EMI Transactions"] ?: 0) + 1
                            }

                            if (isRefund) {
                                refundsCount++
                                categoryBreakdown["Refunds"] = (categoryBreakdown["Refunds"] ?: 0) + 1
                            } else if (isCredit) {
                                creditsCount++
                                categoryBreakdown["Credits"] = (categoryBreakdown["Credits"] ?: 0) + 1
                            } else {
                                debitsCount++
                                categoryBreakdown["Debits"] = (categoryBreakdown["Debits"] ?: 0) + 1
                            }

                            categoryBreakdown[tx.predictedCategory] = (categoryBreakdown[tx.predictedCategory] ?: 0) + 1
                        }
                        is PipelineResult.Skipped -> {
                            if (result.isExistingKnown) {
                                transactionsExisting++
                                transactionsTotal++
                                val lower = trimmed.lowercase(Locale.ROOT)
                                val isUpi = lower.contains("upi") || lower.contains("vpa") || result.existingTransaction?.merchantName?.contains("upi", ignoreCase = true) == true
                                val isEmi = result.existingTransaction?.transactionType == TransactionType.EMI_INSTALLMENT || lower.contains("emi")
                                val isRefund = result.existingTransaction?.transactionType == TransactionType.REFUND || lower.contains("refund") || lower.contains("reversed")
                                val isCredit = result.existingTransaction?.transactionType == TransactionType.PAYMENT ||
                                        result.existingTransaction?.financialEventType == FinancialEventType.BANK_CREDIT ||
                                        result.existingTransaction?.financialEventType == FinancialEventType.WALLET_TOPUP ||
                                        result.existingTransaction?.financialEventType == FinancialEventType.CARD_REPAYMENT ||
                                        lower.contains("credited")

                                if (isUpi) {
                                    upiCount++
                                    categoryBreakdown["UPI Transactions"] = (categoryBreakdown["UPI Transactions"] ?: 0) + 1
                                }
                                if (isEmi) {
                                    emiCount++
                                    categoryBreakdown["EMI Transactions"] = (categoryBreakdown["EMI Transactions"] ?: 0) + 1
                                }

                                if (isRefund) {
                                    refundsCount++
                                    categoryBreakdown["Refunds"] = (categoryBreakdown["Refunds"] ?: 0) + 1
                                } else if (isCredit) {
                                    creditsCount++
                                    categoryBreakdown["Credits"] = (categoryBreakdown["Credits"] ?: 0) + 1
                                } else {
                                    debitsCount++
                                    categoryBreakdown["Debits"] = (categoryBreakdown["Debits"] ?: 0) + 1
                                }
                            } else {
                                skippedCount++
                            }
                        }
                        is PipelineResult.Failed -> {
                            failedCount++
                        }
                    }
                } catch (_: Exception) {
                    failedCount++
                }
            }

            val totalItems = rawItems.size
            for (item in rawItems) {
                if (!coroutineContext.isActive) break
                scannedCount++
                processItem(
                    text = item.text,
                    timestamp = item.timestamp,
                    channel = item.channel,
                    sourcePackage = item.sourcePackage,
                    sender = item.sender
                )

                // Progress reporting throttle (every 8 messages or on final item)
                if (scannedCount % 8 == 0 || scannedCount == totalItems) {
                    val currentDetected = transactionsNew + statementsNew
                    onProgress(
                        HistoricalScanState.Scanning(
                            source = "Analyzing messages ($scannedCount / $totalItems)",
                            progress = scannedCount,
                            total = if (totalItems > 0) totalItems else 1,
                            scannedCount = scannedCount,
                            detectedCount = currentDetected,
                            skippedCount = skippedCount,
                            failedCount = failedCount,
                            categoryBreakdown = categoryBreakdown.toMap()
                        )
                    )
                    delay(2L) // Cooperative yield for UI smoothness
                }
            }

            val accountsNew = updatedAccounts.count { it.status == DetectedAccountStatus.CONFIRMED || it.status == DetectedAccountStatus.NEW_DETECTED }
            val accountsExisting = updatedAccounts.count { it.status == DetectedAccountStatus.EXISTING_MATCH || it.status == DetectedAccountStatus.CONFLICT }
            val accountsTotal = accountsNew + accountsExisting
            if (accountsTotal > 0) {
                categoryBreakdown["Account Alerts"] = accountsTotal
            }

            val summary = FinancialScanSummary(
                totalScanned = scannedCount,
                transactionsTotal = transactionsTotal,
                transactionsNew = transactionsNew,
                transactionsExisting = transactionsExisting,
                debitsCount = debitsCount,
                creditsCount = creditsCount,
                refundsCount = refundsCount,
                upiCount = upiCount,
                emiCount = emiCount,
                statementsTotal = statementsTotal,
                statementsNew = statementsNew,
                statementsExisting = statementsExisting,
                accountsTotal = accountsTotal,
                accountsNew = accountsNew,
                accountsExisting = accountsExisting,
                skippedCount = skippedCount,
                failedCount = failedCount,
                categoryBreakdown = categoryBreakdown.toMap(),
                detectedStatements = detectedStatementsList.toList(),
                detectedAccounts = updatedAccounts,
                timestamp = System.currentTimeMillis()
            )

            // Step 4: Reconcile and auto-save matching transactions for confirmed accounts
            try {
                val liveCards = db.creditCardDao().getAllCards().map { it.toDomain() }
                val liveRecords = db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }
                val pendingEntities = db.detectedTransactionDao().getAllDetectedTransactions()
                    .filter { it.status == DetectedTransactionStatus.PENDING }

                for (pending in pendingEntities) {
                    val dt = pending.toDomain()
                    val cardMatch = liveCards.firstOrNull { card ->
                        !card.isArchived &&
                        (dt.accountType == "CREDIT_CARD" || dt.accountType.isNullOrBlank()) &&
                        !dt.bankName.isNullOrBlank() &&
                        AccountDetectionEngine.areBanksMatching(card.bankName, dt.bankName) &&
                        !dt.cardSuffix.isNullOrBlank() &&
                        (card.lastFourDigits == dt.cardSuffix || card.lastFourDigits?.endsWith(dt.cardSuffix) == true || dt.cardSuffix.endsWith(card.lastFourDigits ?: ""))
                    }

                    if (cardMatch != null) {
                        val stmts = db.statementDao().getStatementsForCard(cardMatch.id).map { it.toDomain() }
                        val matchingStmt = BillingCycleStatementEngine.findMatchingStatementForTransaction(cardMatch, dt.transactionDate, stmts)
                        var savedId = pending.savedTransactionId
                        if (savedId.isNullOrBlank() || db.transactionDao().getTransactionById(savedId) == null) {
                            if (dt.transactionType == TransactionType.PAYMENT) {
                                val pay = com.creditcardmanager.app.domain.model.Payment(
                                    id = java.util.UUID.randomUUID().toString(),
                                    cardId = cardMatch.id,
                                    statementId = matchingStmt?.id,
                                    amountMinor = dt.amountMinor,
                                    paymentDate = dt.transactionDate,
                                    paymentMethod = com.creditcardmanager.app.domain.model.PaymentMethod.UPI,
                                    paymentReference = dt.referenceNumber ?: "Detected",
                                    paymentStatus = com.creditcardmanager.app.domain.model.PaymentStatus.COMPLETED,
                                    notes = "Auto-tracked payment from ${dt.bankName ?: cardMatch.bankName}. Ref: ${dt.referenceNumber ?: "N/A"}"
                                )
                                db.paymentDao().insert(pay.toEntity())
                                savedId = pay.id
                            } else {
                                val tx = com.creditcardmanager.app.domain.model.Transaction(
                                    id = java.util.UUID.randomUUID().toString(),
                                    cardId = cardMatch.id,
                                    statementId = matchingStmt?.id,
                                    description = dt.merchantName,
                                    merchantName = dt.merchantName,
                                    amountMinor = dt.amountMinor,
                                    currencyCode = dt.currencyCode,
                                    transactionDate = dt.transactionDate,
                                    transactionType = dt.transactionType,
                                    categoryId = dt.predictedCategory,
                                    reconciliationStatus = if (matchingStmt != null) com.creditcardmanager.app.domain.model.ReconciliationStatus.VERIFIED else com.creditcardmanager.app.domain.model.ReconciliationStatus.UNVERIFIED,
                                    notes = "Auto-tracked from ${dt.bankName ?: cardMatch.bankName}. Ref: ${dt.referenceNumber ?: "N/A"}"
                                )
                                db.transactionDao().insert(tx.toEntity())
                                savedId = tx.id
                            }
                        }
                        db.detectedTransactionDao().update(
                            pending.copy(
                                status = DetectedTransactionStatus.SAVED,
                                savedTransactionId = savedId,
                                matchedCardId = cardMatch.id,
                                matchedCardName = cardMatch.nickname,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    } else {
                        val bankMatch = liveRecords.firstOrNull { rec ->
                            !rec.isArchived &&
                            (rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT || rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) &&
                            (dt.accountType == "BANK_ACCOUNT" || dt.accountType == "WALLET") &&
                            !dt.bankName.isNullOrBlank() &&
                            AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, dt.bankName) &&
                            (dt.cardSuffix.isNullOrBlank() || dt.cardSuffix == "PRMR" || rec.accountNumberMasked?.endsWith(dt.cardSuffix) == true || rec.accountNumberMasked?.replace(Regex("[^0-9]"), "")?.takeLast(4) == dt.cardSuffix)
                        }

                        if (bankMatch != null) {
                            var savedId = pending.savedTransactionId
                            if (savedId.isNullOrBlank() || db.transactionDao().getTransactionById(savedId) == null) {
                                val tx = com.creditcardmanager.app.domain.model.Transaction(
                                    id = java.util.UUID.randomUUID().toString(),
                                    cardId = bankMatch.id,
                                    statementId = null,
                                    description = dt.merchantName,
                                    merchantName = dt.merchantName,
                                    amountMinor = dt.amountMinor,
                                    currencyCode = dt.currencyCode,
                                    transactionDate = dt.transactionDate,
                                    transactionType = dt.transactionType,
                                    categoryId = dt.predictedCategory,
                                    reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.VERIFIED,
                                    notes = "Auto-tracked from ${dt.bankName ?: bankMatch.institutionOrIssuer}. Ref: ${dt.referenceNumber ?: "N/A"}"
                                )
                                db.transactionDao().insert(tx.toEntity())
                                savedId = tx.id
                            }
                            db.detectedTransactionDao().update(
                                pending.copy(
                                    status = DetectedTransactionStatus.SAVED,
                                    savedTransactionId = savedId,
                                    matchedCardId = bankMatch.id,
                                    matchedCardName = bankMatch.accountName,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {}

            val totalNewlyDetected = transactionsNew + statementsNew + accountsNew

            // Step 5: Emit completion & Category-Specific Notification
            val helper = NotificationHelper(context)
            val isTxPushEnabled = runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
            if (isTxPushEnabled && (summary.transactionsTotal > 0 || summary.statementsTotal > 0 || summary.accountsTotal > 0 || summary.skippedCount > 0)) {
                try {
                    helper.showCategoryWiseScanCompletedNotification(summary, isHistorical = true)
                } catch (_: Exception) {}
            }

            val finalState = HistoricalScanState.Completed(
                scannedCount = scannedCount,
                detectedCount = totalNewlyDetected,
                skippedCount = skippedCount,
                failedCount = failedCount,
                categoryBreakdown = categoryBreakdown.toMap(),
                timestamp = System.currentTimeMillis(),
                summary = summary
            )
            onProgress(finalState)
            return@withContext finalState

        } catch (e: Exception) {
            val failedState = HistoricalScanState.Failed(e.message ?: "Historical scan failed unexpectedly")
            onProgress(failedState)
            return@withContext failedState
        }
    }
}
