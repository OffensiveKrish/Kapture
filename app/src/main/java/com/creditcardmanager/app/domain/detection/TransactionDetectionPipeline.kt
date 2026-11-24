package com.creditcardmanager.app.domain.detection

import android.content.Context
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import com.creditcardmanager.app.ui.navigation.Screen
import kotlinx.coroutines.flow.first
import java.util.UUID

data class ScanSessionCache(
    val isDetectionEnabled: Boolean,
    val autoDetectAccounts: Boolean,
    val smartAiSuggestions: Boolean,
    val isCreditCardEnabled: Boolean,
    val isBankAccountEnabled: Boolean,
    val allCards: List<CreditCard>,
    val activeCards: List<CreditCard>,
    val archivedCards: List<CreditCard>,
    val existingFinancialRecords: List<com.creditcardmanager.app.domain.model.FinancialRecord>
)

sealed class PipelineResult {
    data class Success(val transaction: DetectedTransaction) : PipelineResult()
    data class Skipped(
        val reason: String,
        val isExistingKnown: Boolean = false,
        val existingTransaction: DetectedTransaction? = null
    ) : PipelineResult()
    data class Failed(val error: String) : PipelineResult()
}

/**
 * Unified Shared Notification & Transaction Detection Pipeline.
 *
 * Coordinates the full enterprise lifecycle:
 * SMS and email ingestion -> Message classification -> Transaction validation ->
 * Account/card matching -> Duplicate resolution (SMS vs Email) -> Database persistence ->
 * Unified Notification creation -> Android push and in-app inbox delivery.
 */
class TransactionDetectionPipeline(private val context: Context) {

    private val db = CreditCardDatabase.getInstance(context)
    private val settingsRepo = SettingsRepository(context)
    private val financialDetectionRepo = com.creditcardmanager.app.domain.detection.financial.FinancialDetectionRepository(context)

    companion object {
        const val MIN_CONFIDENCE_THRESHOLD = 0.50f
        // 15-minute window for resolving SMS vs Email delivery jitter
        const val CROSS_CHANNEL_DEDUPE_WINDOW_MS = 15 * 60 * 1000L
    }

    suspend fun createScanSessionCache(): ScanSessionCache {
        val isDetectionEnabled = runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
        val autoDetectAccounts = runCatching { settingsRepo.autoDetectAccountsFlow.first() }.getOrDefault(true)
        val smartAiSuggestions = runCatching { settingsRepo.smartAiSuggestionsFlow.first() }.getOrDefault(true)
        val isCreditCardEnabled = runCatching { financialDetectionRepo.isCreditCardTxEnabledFlow.first() }.getOrDefault(true)
        val isBankAccountEnabled = runCatching { financialDetectionRepo.isBankAccountTxEnabledFlow.first() }.getOrDefault(true)
        val allCards = runCatching { db.creditCardDao().getAllCards().map { it.toDomain() } }.getOrDefault(emptyList())
        val activeCards = allCards.filter { !it.isArchived }
        val archivedCards = allCards.filter { it.isArchived }
        val existingRecords = runCatching { db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() } }.getOrDefault(emptyList())
        return ScanSessionCache(
            isDetectionEnabled = isDetectionEnabled,
            autoDetectAccounts = autoDetectAccounts,
            smartAiSuggestions = smartAiSuggestions,
            isCreditCardEnabled = isCreditCardEnabled,
            isBankAccountEnabled = isBankAccountEnabled,
            allCards = allCards,
            activeCards = activeCards,
            archivedCards = archivedCards,
            existingFinancialRecords = existingRecords
        )
    }

    /**
     * Executes the shared pipeline for an incoming alert (SMS, Email, Notification).
     *
     * @param rawText Content of the alert
     * @param timestamp Event post time or arrival time
     * @param channel Origin identifier (e.g. "SMS", "EMAIL (Gmail)", "NOTIFICATION (HDFC)")
     * @param sourcePackage Origin app package if applicable
     * @param senderAddress Sender identifier / phone / email if applicable
     * @param isHistorical Whether this event is from historical scanning (suppresses redundant push alerts)
     * @return DetectedTransaction if successfully parsed, validated, and persisted; null otherwise
     */
    suspend fun processIncomingAlert(
        rawText: String,
        timestamp: Long = System.currentTimeMillis(),
        channel: String,
        sourcePackage: String? = null,
        senderAddress: String? = null,
        isHistorical: Boolean = false
    ): DetectedTransaction? {
        val result = processIncomingAlertDetailed(
            rawText = rawText,
            timestamp = timestamp,
            channel = channel,
            sourcePackage = sourcePackage,
            senderAddress = senderAddress,
            isHistorical = isHistorical
        )
        return (result as? PipelineResult.Success)?.transaction
    }

    /**
     * Executes the shared pipeline with granular result classification (Success, Skipped, Failed).
     */
    suspend fun processIncomingAlertDetailed(
        rawText: String,
        timestamp: Long = System.currentTimeMillis(),
        channel: String,
        sourcePackage: String? = null,
        senderAddress: String? = null,
        isHistorical: Boolean = false,
        sessionCache: ScanSessionCache? = null
    ): PipelineResult {
        val trimmed = rawText.trim()
        if (trimmed.length < 15) {
            UncertainMessageStore.recordUncertainMessage(
                rawText = trimmed,
                timestamp = timestamp,
                channel = channel,
                sender = senderAddress,
                rejectionReason = "Message length below minimum threshold (<15 characters)"
            )
            return PipelineResult.Skipped("Message length below minimum threshold (<15 characters)")
        }

        // 1. Source Validation: Check user settings
        val isDetectionEnabled = sessionCache?.isDetectionEnabled
            ?: runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
        if (!isDetectionEnabled) return PipelineResult.Skipped("Transaction detection disabled in settings")

        // 2. Security, Privacy & Relevance Filtering
        if (!NotificationFilter.isValidTransactionAlert(trimmed, sourcePackage)) {
            val reason = NotificationFilter.getRejectionReason(trimmed, sourcePackage)
                ?: "Filtered by relevance / safety rules"
            UncertainMessageStore.recordUncertainMessage(
                rawText = trimmed,
                timestamp = timestamp,
                channel = channel,
                sender = senderAddress,
                rejectionReason = reason
            )
            return PipelineResult.Skipped(reason)
        }

        // 3. Card Transaction Parsing & Card Last-4 Matching
        val allCards = sessionCache?.allCards ?: db.creditCardDao().getAllCards().map { it.toDomain() }
        val archivedCards = sessionCache?.archivedCards ?: allCards.filter { it.isArchived }
        val activeCards = sessionCache?.activeCards ?: allCards.filter { !it.isArchived }

        // If this alert matches an archived (deactivated) card, drop it immediately and do not track
        if (archivedCards.isNotEmpty()) {
            val matchesArchived = archivedCards.any { card ->
                val suffix = card.lastFourDigits
                if (!suffix.isNullOrBlank()) {
                    val suffixRegex = Regex("(?i)(?:card|acct|a/c|ending|no\\.?)\\s*[:\\s]*[x*]*$suffix\\b|\\b[x*]+$suffix\\b|\\b$suffix\\b")
                    val hasSuffix = suffixRegex.containsMatchIn(trimmed)
                    val bankMatches = card.bankName.isBlank() ||
                            trimmed.contains(card.bankName, ignoreCase = true) ||
                            (senderAddress != null && senderAddress.contains(card.bankName, ignoreCase = true)) ||
                            (sourcePackage != null && CardTransactionParser.BANK_MATCHERS.any { it.bankName.equals(card.bankName, ignoreCase = true) && it.appPackages.contains(sourcePackage) })
                    hasSuffix && bankMatches
                } else false
            }
            if (matchesArchived) {
                return PipelineResult.Skipped("Matches archived card")
            }
        }

        val sanitizedSnippet = NotificationFilter.sanitizeForStorage(trimmed)
        val autoDetectAccounts = sessionCache?.autoDetectAccounts
            ?: runCatching { settingsRepo.autoDetectAccountsFlow.first() }.getOrDefault(true)
        val smartAiSuggestions = sessionCache?.smartAiSuggestions
            ?: runCatching { settingsRepo.smartAiSuggestionsFlow.first() }.getOrDefault(true)

        var parsed = CardTransactionParser.parse(
            rawText = trimmed,
            sanitizedSnippet = sanitizedSnippet,
            cards = activeCards,
            timestamp = timestamp,
            channel = channel,
            sourcePackage = sourcePackage,
            senderAddress = senderAddress,
            autoDetectAccounts = autoDetectAccounts,
            smartAiSuggestions = smartAiSuggestions
        )

        if (parsed == null) {
            return PipelineResult.Skipped("Could not parse valid transaction details")
        }

        // Check user detection preferences (Credit Cards vs Bank Accounts)
        val isCreditCardEnabled = sessionCache?.isCreditCardEnabled
            ?: runCatching { financialDetectionRepo.isCreditCardTxEnabledFlow.first() }.getOrDefault(true)
        val isBankAccountEnabled = sessionCache?.isBankAccountEnabled
            ?: runCatching { financialDetectionRepo.isBankAccountTxEnabledFlow.first() }.getOrDefault(true)

        if (parsed.accountType == "CREDIT_CARD" && !isCreditCardEnabled) {
            return PipelineResult.Skipped("Credit card transaction detection disabled in preferences")
        }
        if ((parsed.accountType == "BANK_ACCOUNT" || parsed.accountType == "WALLET") && !isBankAccountEnabled) {
            return PipelineResult.Skipped("Bank account transaction detection disabled in preferences")
        }

        // Asset-First Linking: If card is not yet linked, check if an asset can be matched or auto-created
        if (parsed.matchedCardId == null && autoDetectAccounts && parsed.accountType == "CREDIT_CARD") {
            val suffix = parsed.cardSuffix?.trim()
            val bank = parsed.bankName?.trim()
            if (!suffix.isNullOrBlank() && suffix.length == 4 && suffix.all { it.isDigit() } && !bank.isNullOrBlank()) {
                val candidateCards = activeCards.filter {
                    val s = it.lastFourDigits?.trim() ?: ""
                    (s == suffix || (s.length >= 4 && suffix.length >= 4 && s.takeLast(4) == suffix.takeLast(4))) &&
                    AccountDetectionEngine.areBanksMatching(it.bankName, bank)
                }
                if (candidateCards.size == 1) {
                    val matched = candidateCards.first()
                    parsed = parsed.copy(
                        matchedCardId = matched.id,
                        matchedCardName = matched.nickname
                    )
                } else if (candidateCards.isEmpty() && parsed.accountType == "CREDIT_CARD") {
                    val candidate = AccountDetectionEngine.parseCandidate(trimmed, senderAddress ?: channel, timestamp)
                    val candidateAccount = if (candidate != null) {
                        AccountDetectionEngine.consolidateAndMatch(listOf(candidate), emptyList(), emptyList()).firstOrNull()
                    } else null

                    if (candidateAccount != null && AccountDetectionEngine.isConfidentAsset(candidateAccount)) {
                        val newCard = AccountDetectionEngine.autoCreateCreditCard(candidateAccount)
                        db.creditCardDao().insert(newCard.toEntity())
                        parsed = parsed.copy(
                            matchedCardId = newCard.id,
                            matchedCardName = newCard.nickname
                        )
                    }
                }
            }
        }

        // Bank Account & Digital Wallet auto-discovery and balance reconciliation
        if ((parsed.accountType == "BANK_ACCOUNT" || parsed.accountType == "WALLET") && autoDetectAccounts) {
            val suffix = parsed.cardSuffix?.trim()
            val bank = parsed.bankName?.trim()
            if (!bank.isNullOrBlank()) {
                val targetCategory = if (parsed.accountType == "WALLET") {
                    com.creditcardmanager.app.domain.model.FinancialCategory.WALLET
                } else {
                    com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT
                }
                val existingRecords = sessionCache?.existingFinancialRecords ?: db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }
                val bankAccountsFromBank = existingRecords.filter { rec ->
                    rec.category == targetCategory && !rec.isArchived &&
                    AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, bank)
                }

                val matchingRecord = if (!suffix.isNullOrBlank()) {
                    bankAccountsFromBank.firstOrNull { rec ->
                        (rec.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == suffix) || rec.accountNumberMasked?.endsWith(suffix) == true
                    }
                } else if (bankAccountsFromBank.size == 1 && parsed.confidenceScore >= MIN_CONFIDENCE_THRESHOLD) {
                    // Single bank account in portfolio for this bank with high confidence
                    bankAccountsFromBank.first()
                } else null

                val candidate = AccountDetectionEngine.parseCandidate(trimmed, senderAddress ?: channel, timestamp)
                val newBal = candidate?.balanceMinor

                if (matchingRecord != null) {
                    parsed = parsed.copy(
                        matchedCardId = matchingRecord.id,
                        matchedCardName = matchingRecord.accountName
                    )
                    if (newBal != null && newBal >= 0L && newBal != matchingRecord.currentBalanceMinor) {
                        db.financialRecordDao().updateRecord(
                            matchingRecord.copy(
                                currentBalanceMinor = newBal,
                                balanceReportedByProvider = newBal,
                                balanceReportedAt = timestamp,
                                providerStatus = com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED,
                                lastUpdatedTimestamp = timestamp
                            ).toEntity()
                        )
                    }
                } else if (!suffix.isNullOrBlank() && suffix.length == 4 && suffix.all { it.isDigit() }) {
                    val candidateAccount = if (candidate != null) {
                        AccountDetectionEngine.consolidateAndMatch(listOf(candidate), emptyList(), emptyList()).firstOrNull()
                    } else null

                    if (candidateAccount != null && AccountDetectionEngine.isConfidentAsset(candidateAccount)) {
                        val newRecord = AccountDetectionEngine.autoCreateFinancialRecord(candidateAccount)
                        db.financialRecordDao().insertRecord(newRecord.toEntity())
                        parsed = parsed.copy(
                            matchedCardId = newRecord.id,
                            matchedCardName = newRecord.accountName
                        )
                    }
                }
            }
        }

        // Automatic Bank Account Transaction Matching (Bank Name + Last 4 Digits) when autoDetectAccounts is false or unlinked
        if (parsed.accountType == "BANK_ACCOUNT" && parsed.matchedCardId == null) {
            val suffix = parsed.cardSuffix?.trim()
            val bank = parsed.bankName?.trim()
            if (!bank.isNullOrBlank()) {
                val existingRecords = sessionCache?.existingFinancialRecords ?: db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }
                val bankAccountsFromBank = existingRecords.filter { rec ->
                    rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&
                    !rec.isArchived &&
                    AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, bank)
                }
                val matchingAccount = if (!suffix.isNullOrBlank()) {
                    bankAccountsFromBank.firstOrNull { rec ->
                        (rec.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == suffix) || rec.accountNumberMasked?.endsWith(suffix) == true
                    }
                } else if (bankAccountsFromBank.size == 1 && parsed.confidenceScore >= MIN_CONFIDENCE_THRESHOLD) {
                    bankAccountsFromBank.first()
                } else null
                if (matchingAccount != null) {
                    parsed = parsed.copy(
                        matchedCardId = matchingAccount.id,
                        matchedCardName = matchingAccount.accountName
                    )
                }
            }
        }

        val resolvedParsed = parsed
        val currentCardId = resolvedParsed.matchedCardId
        val currentSuffix = resolvedParsed.cardSuffix

        // Secondary check: if parsed suffix or matchedCardId matches an archived card, drop it completely
        if (archivedCards.any { it.id == currentCardId || (currentSuffix != null && (it.lastFourDigits == currentSuffix || it.lastFourDigits?.endsWith(currentSuffix) == true)) }) {
            return PipelineResult.Skipped("Matches archived card")
        }

        // 4. Confidence Threshold Check
        if (resolvedParsed.confidenceScore < MIN_CONFIDENCE_THRESHOLD) {
            UncertainMessageStore.recordUncertainMessage(
                rawText = trimmed,
                timestamp = timestamp,
                channel = channel,
                sender = senderAddress,
                rejectionReason = "Confidence score below threshold (${resolvedParsed.confidenceScore} < $MIN_CONFIDENCE_THRESHOLD)",
                confidenceScore = resolvedParsed.confidenceScore,
                detectedAmountMinor = resolvedParsed.amountMinor
            )
            return PipelineResult.Skipped("Confidence score below threshold (${resolvedParsed.confidenceScore} < $MIN_CONFIDENCE_THRESHOLD)")
        }

        // 5. In-Memory Debouncing (Prevent storms from simultaneous SMS + Notification)
        val fingerprint = resolvedParsed.dedupeFingerprint
        if (AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, timestamp)) {
            return PipelineResult.Skipped(
                reason = "Duplicate alert recently processed in memory",
                isExistingKnown = true,
                existingTransaction = resolvedParsed
            )
        }
        AutomaticDetectionEngine.recordFingerprint(fingerprint, timestamp)

        // Check if user has explicitly deleted / suppressed this alert
        if (AutomaticDetectionEngine.isSuppressed(fingerprint) ||
            (!resolvedParsed.referenceNumber.isNullOrBlank() && AutomaticDetectionEngine.isSuppressed(resolvedParsed.referenceNumber))
        ) {
            return PipelineResult.Skipped("Alert suppressed by user")
        }

        // 6. Cross-Channel (SMS vs Email vs Notification) Persistent Deduplication Check
        var potentialDuplicateFlag = resolvedParsed.isPotentialDuplicate
        val hasRef = !resolvedParsed.referenceNumber.isNullOrBlank()

        if (hasRef) {
            val ref = resolvedParsed.referenceNumber!!
            val existingByRef = db.detectedTransactionDao().findByReference(ref)
            if (existingByRef != null) {
                // If both represent the same event type (e.g. both PURCHASE or both PAYMENT), resolve duplicate
                if (existingByRef.transactionType == resolvedParsed.transactionType) {
                    // If previous was PENDING and incoming message confirms SUCCESS, update existing event
                    if (existingByRef.status == DetectedTransactionStatus.PENDING &&
                        resolvedParsed.eventStatus == FinancialEventStatus.SUCCESS
                    ) {
                        updateExistingPendingEvent(existingByRef.id, resolvedParsed)
                    }
                    return PipelineResult.Skipped(
                        reason = "Duplicate reference number: $ref",
                        isExistingKnown = true,
                        existingTransaction = existingByRef.toDomain()
                    )
                } else {
                    // Transaction types differ (e.g. original was PURCHASE, new is REFUND or REVERSAL)
                    // This is an authentic refund/reversal! Link to original record and proceed to save refund
                    handleRefundOrReversal(existingByRef, resolvedParsed)
                }
            }
        }

        // Check if exact fingerprint already exists
        val existingByFingerprint = db.detectedTransactionDao().findByFingerprint(fingerprint)
        if (existingByFingerprint != null) {
            return PipelineResult.Skipped(
                reason = "Duplicate fingerprint already recorded",
                isExistingKnown = true,
                existingTransaction = existingByFingerprint.toDomain()
            )
        }

        // Cross-channel window check (15 minutes):
        // Matches same amount, matching card/account suffix, AND compatible merchant across channels
        val similarRecent = db.detectedTransactionDao().findSimilarWithinWindow(
            amountMinor = resolvedParsed.amountMinor,
            cardSuffix = resolvedParsed.cardSuffix,
            txDate = resolvedParsed.transactionDate,
            windowMs = CROSS_CHANNEL_DEDUPE_WINDOW_MS
        )
        if (similarRecent != null && similarRecent.transactionType == resolvedParsed.transactionType) {
            val existingRef = similarRecent.referenceNumber
            val incomingRef = resolvedParsed.referenceNumber

            val areDifferentRefs = !existingRef.isNullOrBlank() && !incomingRef.isNullOrBlank() && existingRef != incomingRef

            if (areDifferentRefs) {
                // Different confirmed transaction IDs/reference numbers (e.g. TXN1001 vs TXN1002)!
                // RULE: Different confirmed transaction IDs must be treated as separate transactions,
                // even when the amounts and dates are identical. DO NOT SKIP!
            } else {
                val isDifferentChannel = !similarRecent.originChannel.equals(channel, ignoreCase = true)
                val isCompatibleMerchant = isCompatibleMerchant(similarRecent.merchantName, resolvedParsed.merchantName)
                val timeDiffMs = Math.abs(similarRecent.transactionDate - resolvedParsed.transactionDate)

                // Match duplicate alert if:
                // 1) Cross-channel (e.g. SMS vs Email) within 15-minute window for the same card/account and compatible merchant
                // 2) Same channel within 60-second immediate broadcast window with exact matching snippet or identical fingerprint
                val isCrossChannelDuplicate = isDifferentChannel && isCompatibleMerchant && timeDiffMs <= CROSS_CHANNEL_DEDUPE_WINDOW_MS
                val isSameChannelRebroadcast = !isDifferentChannel && (similarRecent.rawSnippet == resolvedParsed.rawText || (timeDiffMs < 60_000L && isCompatibleMerchant && existingRef.isNullOrBlank() && incomingRef.isNullOrBlank()))

                if (isCrossChannelDuplicate || isSameChannelRebroadcast) {
                    // Same transaction received across SMS and Email within the delivery window
                    if (similarRecent.status == DetectedTransactionStatus.PENDING &&
                        resolvedParsed.eventStatus == FinancialEventStatus.SUCCESS
                    ) {
                        updateExistingPendingEvent(similarRecent.id, resolvedParsed)
                    }
                    // Enrich existing record with reference number if available
                    if (similarRecent.referenceNumber.isNullOrBlank() && !resolvedParsed.referenceNumber.isNullOrBlank()) {
                        db.detectedTransactionDao().update(
                            similarRecent.copy(
                                referenceNumber = resolvedParsed.referenceNumber,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                    return PipelineResult.Skipped(
                        reason = "Duplicate alert within window (${similarRecent.originChannel} vs $channel)",
                        isExistingKnown = true,
                        existingTransaction = similarRecent.toDomain()
                    )
                } else if (isCompatibleMerchant && timeDiffMs <= CROSS_CHANNEL_DEDUPE_WINDOW_MS) {
                    // Cannot conclusively identify as duplicate; preserve both and flag for review!
                    potentialDuplicateFlag = true
                }
            }
        }

        // Check existing ledger transactions & payments
        val matchedCardId = resolvedParsed.matchedCardId
        if (matchedCardId != null) {
            if (resolvedParsed.transactionType == TransactionType.PAYMENT) {
                val existingPayments = db.paymentDao().getPaymentsForCard(matchedCardId)
                val duplicatePayment = existingPayments.any { p ->
                    p.amountMinor == resolvedParsed.amountMinor &&
                            (if (hasRef) (p.paymentReference == resolvedParsed.referenceNumber || p.notes.contains(resolvedParsed.referenceNumber!!))
                            else Math.abs(p.paymentDate - resolvedParsed.transactionDate) < 60_000L)
                }
                if (duplicatePayment) {
                    return PipelineResult.Skipped(
                        reason = "Payment already recorded in ledger",
                        isExistingKnown = true,
                        existingTransaction = resolvedParsed
                    )
                }
            } else {
                val existingTxs = db.transactionDao().getTransactionsForCard(matchedCardId)
                val duplicateTx = existingTxs.any { tx ->
                    if (tx.transactionType != resolvedParsed.transactionType) return@any false
                    if (hasRef) {
                        val txRef = CardTransactionParser.extractReferenceFromNotes(tx.notes)
                        if (!txRef.isNullOrBlank()) {
                            txRef == resolvedParsed.referenceNumber
                        } else {
                            tx.amountMinor == resolvedParsed.amountMinor && tx.notes.contains(resolvedParsed.referenceNumber!!)
                        }
                    } else {
                        tx.amountMinor == resolvedParsed.amountMinor &&
                                Math.abs(tx.transactionDate - resolvedParsed.transactionDate) < 60_000L &&
                                isCompatibleMerchant(tx.merchantName, resolvedParsed.merchantName) &&
                                tx.notes.contains("Auto-tracked")
                    }
                }
                if (duplicateTx) {
                    return PipelineResult.Skipped(
                        reason = "Transaction already recorded in ledger",
                        isExistingKnown = true,
                        existingTransaction = resolvedParsed
                    )
                }
            }
        }

        // Record in-memory debounce cache
        AutomaticDetectionEngine.recordFingerprint(fingerprint, timestamp)

        // 7. PERSISTENT FINANCIAL RECORD: Save validated detected transaction & ledger entry
        val autoTrack = runCatching { settingsRepo.autoTrackTransactionsFlow.first() }.getOrDefault(true)
        val shouldAutoRecord = autoTrack &&
                matchedCardId != null &&
                resolvedParsed.accountType != "UNCERTAIN" &&
                resolvedParsed.confidenceScore >= 0.75f && // Validated high confidence threshold for auto-saving
                resolvedParsed.eventStatus == FinancialEventStatus.SUCCESS

        val finalStatus: DetectedTransactionStatus
        val savedId: String?

        if (shouldAutoRecord && matchedCardId != null) {
            val cardId = matchedCardId
            val card = db.creditCardDao().getCardById(cardId)?.toDomain()
            val stmts = if (card != null) db.statementDao().getStatementsForCard(cardId).map { it.toDomain() } else emptyList()
            val matchingStmt = if (card != null) {
                BillingCycleStatementEngine.findMatchingStatementForTransaction(card, resolvedParsed.transactionDate, stmts)
            } else null

            if (resolvedParsed.accountType == "CREDIT_CARD" && card != null) {
                if (resolvedParsed.transactionType == TransactionType.PAYMENT) {
                    val payment = Payment(
                        id = UUID.randomUUID().toString(),
                        cardId = cardId,
                        statementId = matchingStmt?.id,
                        amountMinor = resolvedParsed.amountMinor,
                        paymentDate = resolvedParsed.transactionDate,
                        paymentMethod = PaymentMethod.UPI,
                        paymentReference = resolvedParsed.referenceNumber ?: "Detected",
                        paymentStatus = PaymentStatus.COMPLETED,
                        notes = "Auto-tracked payment from ${resolvedParsed.bankName ?: "Bank"}. Ref: ${resolvedParsed.referenceNumber ?: "N/A"}"
                    )
                    db.paymentDao().insert(payment.toEntity())
                    savedId = payment.id
                } else {
                    val tx = Transaction(
                        id = UUID.randomUUID().toString(),
                        cardId = cardId,
                        statementId = matchingStmt?.id,
                        description = resolvedParsed.merchantName,
                        merchantName = resolvedParsed.merchantName,
                        amountMinor = resolvedParsed.amountMinor,
                        currencyCode = resolvedParsed.currencyCode,
                        transactionDate = resolvedParsed.transactionDate,
                        transactionType = resolvedParsed.transactionType,
                        categoryId = resolvedParsed.predictedCategory,
                        reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED,
                        notes = "Auto-tracked from ${resolvedParsed.bankName ?: "Bank"}. Ref: ${resolvedParsed.referenceNumber ?: "N/A"}"
                    )
                    db.transactionDao().insert(tx.toEntity())
                    savedId = tx.id
                }
                finalStatus = DetectedTransactionStatus.SAVED
            } else if (resolvedParsed.accountType == "BANK_ACCOUNT" || resolvedParsed.accountType == "WALLET") {
                // Bank transactions remain saved under detected_transactions referencing matchedCardId (the bank account id),
                // and are NEVER inserted into the credit card payments or credit card ledger tables.
                finalStatus = DetectedTransactionStatus.SAVED
                savedId = null
            } else {
                finalStatus = DetectedTransactionStatus.PENDING
                savedId = null
            }
        } else {
            finalStatus = if (resolvedParsed.eventStatus == FinancialEventStatus.FAILED) {
                DetectedTransactionStatus.DISMISSED
            } else {
                DetectedTransactionStatus.PENDING
            }
            savedId = null
        }

        val toPersist = resolvedParsed.copy(
            status = finalStatus,
            savedTransactionId = savedId,
            isPotentialDuplicate = potentialDuplicateFlag
        )

        db.detectedTransactionDao().insert(toPersist.toEntity())

        // 8. UNIFIED NOTIFICATION CREATION & PERSISTENCE (In-App Inbox Entry)
        val formattedAmount = CurrencyFormatter.format(toPersist.amountMinor, currencyCode = toPersist.currencyCode)
        val cardOrAccountLabel = when {
            toPersist.accountType == "BANK_ACCOUNT" -> {
                val bank = toPersist.bankName ?: "Bank"
                val suffix = toPersist.cardSuffix ?: "Account"
                "$bank Account •••• $suffix"
            }
            toPersist.accountType == "WALLET" -> {
                val wallet = toPersist.bankName ?: "Wallet"
                "$wallet • Wallet"
            }
            toPersist.matchedCardName != null -> toPersist.matchedCardName
            !toPersist.cardSuffix.isNullOrBlank() -> {
                val bank = toPersist.bankName ?: "Credit"
                "$bank Credit Card •••• ${toPersist.cardSuffix}"
            }
            else -> toPersist.bankName?.let { "$it Card" } ?: "Credit Card"
        }

        val notifTitle = when {
            toPersist.eventStatus == FinancialEventStatus.FAILED -> "Kapture • Transaction Failed"
            toPersist.eventStatus == FinancialEventStatus.PENDING -> "Kapture • Transaction Pending"
            toPersist.financialEventType == FinancialEventType.INTERNAL_TRANSFER -> "Kapture • Internal Transfer"
            toPersist.financialEventType == FinancialEventType.CARD_REPAYMENT -> "Kapture • Card Repayment"
            toPersist.financialEventType == FinancialEventType.BANK_CREDIT -> "Kapture • Money Received"
            toPersist.financialEventType == FinancialEventType.BANK_DEBIT -> "Kapture • Money Debited"
            toPersist.financialEventType == FinancialEventType.REFUND -> "Kapture • Refund Received"
            toPersist.financialEventType == FinancialEventType.REVERSAL -> "Kapture • Transaction Reversed"
            else -> "Kapture • Card Spending"
        }

        val notifMessage = when {
            toPersist.eventStatus == FinancialEventStatus.FAILED -> "$formattedAmount at ${toPersist.merchantName}\nNo completed transaction recorded"
            toPersist.eventStatus == FinancialEventStatus.PENDING -> "$formattedAmount at ${toPersist.merchantName}\nAwaiting confirmation"
            toPersist.financialEventType == FinancialEventType.INTERNAL_TRANSFER -> "$formattedAmount internal transfer\n$cardOrAccountLabel"
            toPersist.financialEventType == FinancialEventType.CARD_REPAYMENT -> "$formattedAmount repayment detected\n$cardOrAccountLabel"
            toPersist.financialEventType == FinancialEventType.BANK_CREDIT -> "$formattedAmount credited to $cardOrAccountLabel"
            toPersist.financialEventType == FinancialEventType.BANK_DEBIT -> "$formattedAmount debited from $cardOrAccountLabel"
            toPersist.financialEventType == FinancialEventType.REFUND -> "$formattedAmount refunded by ${toPersist.merchantName}"
            toPersist.financialEventType == FinancialEventType.REVERSAL -> "$formattedAmount reversed for ${toPersist.merchantName}"
            else -> "$formattedAmount spent at ${toPersist.merchantName}\n$cardOrAccountLabel"
        }

        val appNotification = AppNotification(
            id = UUID.randomUUID().toString(),
            dedupeKey = "tx_event_${toPersist.id}",
            category = NotificationCategory.TRANSACTIONS,
            severity = when (toPersist.eventStatus) {
                FinancialEventStatus.FAILED -> NotificationSeverity.CRITICAL
                FinancialEventStatus.PENDING -> NotificationSeverity.WARNING
                FinancialEventStatus.REFUNDED, FinancialEventStatus.REVERSED -> NotificationSeverity.SUCCESS
                FinancialEventStatus.SUCCESS -> if (toPersist.financialEventType == FinancialEventType.CARD_REPAYMENT || toPersist.financialEventType == FinancialEventType.BANK_CREDIT) NotificationSeverity.SUCCESS else NotificationSeverity.INFO
            },
            title = notifTitle,
            message = notifMessage,
            timestamp = toPersist.transactionDate,
            isRead = false,
            isSystemDelivered = isHistorical, // For historical scans, suppress individual status bar alerts; consolidated summary is sent upon completion
            systemDeliveredAt = if (isHistorical) System.currentTimeMillis() else null,
            isActionRequired = toPersist.eventStatus != FinancialEventStatus.FAILED,
            cardId = toPersist.matchedCardId,
            cardBankName = toPersist.bankName,
            cardNickname = toPersist.matchedCardName,
            cardLastFour = toPersist.cardSuffix,
            amountMinor = toPersist.amountMinor,
            currencyCode = toPersist.currencyCode,
            transactionId = toPersist.id,
            actionType = NotificationActionType.OPEN_TRANSACTION_INBOX,
            actionLabel = "View in Inbox",
            actionTargetRoute = Screen.UnifiedInbox.createRoute(category = "TRANSACTIONS", recommendationId = toPersist.id),
            eventClassification = toPersist.financialEventType?.classification ?: "Expense",
            transactionStatus = toPersist.eventStatus.name,
            merchantOrSender = toPersist.merchantName,
            accountOrCardIdentifier = cardOrAccountLabel
        )

        // Durable persistence to Room DB for in-app history across restarts
        db.appNotificationDao().insertOrUpdate(appNotification.toEntity())

        // 9. ANDROID PUSH NOTIFICATION DELIVERY
        // Check user settings: push notifications toggle must be respected, and suppress individual alerts during historical scan
        val isTxPushEnabled = runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
        if (!isHistorical && isTxPushEnabled) {
            val securityManager = com.creditcardmanager.app.data.security.AppSecurityManager(context)
            val hideSensitive = securityManager.hideSensitiveInNotificationsFlow.first()
            val helper = NotificationHelper(context)
            val isQuietEnabled = settingsRepo.isQuietHoursEnabledFlow.first()
            val startHour = settingsRepo.quietHoursStartHourFlow.first()
            val endHour = settingsRepo.quietHoursEndHourFlow.first()
            val isQuietActive = isQuietEnabled && helper.isQuietHoursActive(startHour, endHour)

            try {
                helper.showDetectedTransactionNotification(
                    detectedTx = parsed,
                    cardId = parsed.matchedCardId,
                    cardName = parsed.matchedCardName,
                    hideSensitive = hideSensitive,
                    isQuietHours = isQuietActive
                )
                db.appNotificationDao().updateDeliveryStatus(
                    id = appNotification.id,
                    isDelivered = true,
                    deliveredAt = System.currentTimeMillis(),
                    error = null
                )
            } catch (e: Exception) {
                // Failure in system push must NEVER discard the valid transaction or in-app notification
                db.appNotificationDao().updateDeliveryStatus(
                    id = appNotification.id,
                    isDelivered = false,
                    deliveredAt = null,
                    error = e.message ?: "Failed to post system notification"
                )
            }
        }

        return PipelineResult.Success(toPersist)
    }

    private suspend fun updateExistingPendingEvent(existingId: String, newDetails: DetectedTransaction) {
        try {
            val existingEntity = db.detectedTransactionDao().getDetectedTransactionById(existingId)
            if (existingEntity != null) {
                db.detectedTransactionDao().update(
                    existingEntity.copy(
                        referenceNumber = newDetails.referenceNumber ?: existingEntity.referenceNumber,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            // Update existing in-app notification if found
            val existingNotif = db.appNotificationDao().getNotificationByDedupeKey("tx_event_$existingId")
            if (existingNotif != null) {
                val updatedNotif = existingNotif.copy(
                    title = "Kapture • Transaction Alert",
                    message = "${CurrencyFormatter.format(newDetails.amountMinor, newDetails.currencyCode)} spent at ${newDetails.merchantName}",
                    transactionStatus = FinancialEventStatus.SUCCESS.name,
                    timestamp = newDetails.transactionDate
                )
                db.appNotificationDao().insertOrUpdate(updatedNotif)
            }
        } catch (_: Exception) {}
    }

    private suspend fun handleRefundOrReversal(
        originalEntity: com.creditcardmanager.app.data.local.entity.DetectedTransactionEntity,
        refundParsed: DetectedTransaction
    ) {
        try {
            val statusLabel = if (refundParsed.transactionType == TransactionType.REFUND) "Refunded" else "Reversed"
            val updatedOriginal = originalEntity.copy(
                rawSnippet = "${originalEntity.rawSnippet} [$statusLabel: ${CurrencyFormatter.format(refundParsed.amountMinor, refundParsed.currencyCode)}]",
                updatedAt = System.currentTimeMillis()
            )
            db.detectedTransactionDao().update(updatedOriginal)

            val savedTxId = originalEntity.savedTransactionId
            if (!savedTxId.isNullOrBlank()) {
                val ledgerTx = db.transactionDao().getTransactionById(savedTxId)
                if (ledgerTx != null) {
                    db.transactionDao().update(
                        ledgerTx.copy(
                            notes = "${ledgerTx.notes} • $statusLabel",
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        } catch (_: Exception) {}
    }

    private fun isCompatibleMerchant(name1: String, name2: String): Boolean {
        if (name1.equals(name2, ignoreCase = true)) return true
        val n1 = name1.lowercase().replace(Regex("[^a-z0-9]"), "")
        val n2 = name2.lowercase().replace(Regex("[^a-z0-9]"), "")
        if (n1.isBlank() || n2.isBlank()) return false
        if (n1.contains(n2) || n2.contains(n1)) return true

        // 1. One97 Communications / Paytm alias matching
        val isPaytm1 = n1.contains("one97") || n1.contains("paytm")
        val isPaytm2 = n2.contains("one97") || n2.contains("paytm")
        if (isPaytm1 && isPaytm2) return true

        // 2. Swiggy / Bundl Technologies alias matching
        val isSwiggy1 = n1.contains("bundl") || n1.contains("swiggy")
        val isSwiggy2 = n2.contains("bundl") || n2.contains("swiggy")
        if (isSwiggy1 && isSwiggy2) return true

        // 3. Zomato / Blinkit alias matching
        val isZomato1 = n1.contains("zomato") || n1.contains("blinkit")
        val isZomato2 = n2.contains("zomato") || n2.contains("blinkit")
        if (isZomato1 && isZomato2) return true

        // 4. Amazon / Amazon Seller alias matching
        val isAmazon1 = n1.contains("amazon") || n1.contains("amzn")
        val isAmazon2 = n2.contains("amazon") || n2.contains("amzn")
        if (isAmazon1 && isAmazon2) return true

        // 5. Generic cashback / refund / rewards alerts
        val isCashback1 = n1.contains("cashback") || n1.contains("reward")
        val isCashback2 = n2.contains("cashback") || n2.contains("reward")
        if (isCashback1 && isCashback2) return true
        if ((isCashback1 || isCashback2) && (isPaytm1 || isPaytm2)) return true

        // 6. Generic card merchant / banking fallback
        val isGeneric1 = n1.contains("cardmerchant") || n1.contains("cardpurchase") || n1.contains("transaction")
        val isGeneric2 = n2.contains("cardmerchant") || n2.contains("cardpurchase") || n2.contains("transaction")
        if (isGeneric1 || isGeneric2) return true

        return false
    }
}
