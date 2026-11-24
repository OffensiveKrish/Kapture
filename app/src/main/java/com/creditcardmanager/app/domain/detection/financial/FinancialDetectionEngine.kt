package com.creditcardmanager.app.domain.detection.financial

import android.Manifest
import android.app.Notification
import android.content.Context
import android.net.Uri
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.notification.CardTransactionNotificationListenerService
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.PipelineResult
import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine
import com.creditcardmanager.app.domain.detection.TransactionDetectionPipeline
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.coroutineContext

/**
 * Isolated Financial Account & Card Detection Engine.
 *
 * Dedicated to discovering financial accounts, bank accounts, cards, and supported financial instruments.
 * Strictly enforces date boundaries, handles cancellations, and does not execute globally or unprompted.
 */
class FinancialDetectionEngine(
    private val context: Context,
    private val db: CreditCardDatabase = CreditCardDatabase.getInstance(context),
    private val pipeline: TransactionDetectionPipeline = TransactionDetectionPipeline(context)
) {

    data class FinancialDetectionResult(
        val status: FinancialScanStatus,
        val detectedAccounts: List<DetectedAccount>,
        val scannedCount: Int,
        val detectedCount: Int,
        val accountsFoundCount: Int,
        val cardsFoundCount: Int,
        val walletsFoundCount: Int = 0,
        val depositsFoundCount: Int = 0,
        val investmentsFoundCount: Int = 0,
        val otherFoundCount: Int = 0,
        val sourcesChecked: List<String> = emptyList(),
        val incompleteSources: List<String> = emptyList(),
        val categoryBreakdown: Map<String, Int>,
        val summaryMessage: String,
        val errorMessage: String? = null
    )

    /**
     * Executes a strictly isolated financial detection scan.
     *
     * @param scanType Scan mode (All Time, 30 Days, 90 Days, 180 Days, Custom Range)
     * @param startDate Optional starting timestamp in milliseconds (inclusive)
     * @param endDate Optional ending timestamp in milliseconds (inclusive)
     * @param onProgress Real-time progress callback
     */
    suspend fun executeScan(
        scanType: FinancialScanType,
        startDate: Long? = null,
        endDate: Long? = null,
        includeCreditCards: Boolean = true,
        includeBankAccounts: Boolean = true,
        includeWallets: Boolean = false,
        includeDeposits: Boolean = false,
        includeInvestments: Boolean = false,
        includeOther: Boolean = false,
        isGmailConnected: Boolean = false,
        onProgress: (FinancialDetectionState) -> Unit = {}
    ): FinancialDetectionResult = withContext(Dispatchers.IO) {
        val selectedCategories = mutableListOf<String>().apply {
            if (includeCreditCards) add("Credit Cards")
            if (includeBankAccounts) add("Bank Accounts")
            if (includeWallets) add("Wallets")
            if (includeDeposits) add("Fixed Deposits & Govt Schemes")
            if (includeInvestments) add("Investments & Gold")
            if (includeOther) add("Other Assets & Liabilities")
        }

        // 1. Validate date ranges
        if (startDate != null && endDate != null && startDate > endDate) {
            val errorMsg = "Start date cannot be after end date"
            val state = FinancialDetectionState(
                status = FinancialScanStatus.FAILED,
                scanType = scanType,
                selectedCategories = selectedCategories,
                errorMessage = errorMsg
            )
            onProgress(state)
            return@withContext FinancialDetectionResult(
                status = FinancialScanStatus.FAILED,
                detectedAccounts = emptyList(),
                scannedCount = 0,
                detectedCount = 0,
                accountsFoundCount = 0,
                cardsFoundCount = 0,
                categoryBreakdown = emptyMap(),
                summaryMessage = errorMsg,
                errorMessage = errorMsg
            )
        }

        // 2. Source Readiness and Permission Check
        val hasSmsPermission = PlatformPermissionManager.isSmsReadGranted(context)
        val hasNotifPermission = PlatformPermissionManager.isNotificationListenerEnabled(context)

        val sourcesChecked = mutableListOf<String>()
        val incompleteSources = mutableListOf<String>()

        if (hasSmsPermission) {
            sourcesChecked.add("SMS Messages")
        } else {
            incompleteSources.add("SMS: Permission required")
        }

        if (hasNotifPermission) {
            sourcesChecked.add("Banking Notifications")
        } else {
            incompleteSources.add("Notifications: Access required")
        }

        // Gmail sync status verification (OAuth)
        if (isGmailConnected) {
            sourcesChecked.add("Gmail Statements")
        } else {
            incompleteSources.add("Gmail: Sync not configured")
        }

        if (!hasSmsPermission && !hasNotifPermission) {
            val state = FinancialDetectionState(
                status = FinancialScanStatus.PERMISSION_REQUIRED,
                scanType = scanType,
                selectedCategories = selectedCategories,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                errorMessage = "SMS read permission or notification access is required to detect financial accounts"
            )
            onProgress(state)
            return@withContext FinancialDetectionResult(
                status = FinancialScanStatus.PERMISSION_REQUIRED,
                detectedAccounts = emptyList(),
                scannedCount = 0,
                detectedCount = 0,
                accountsFoundCount = 0,
                cardsFoundCount = 0,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                categoryBreakdown = emptyMap(),
                summaryMessage = "Permissions required to access sources",
                errorMessage = "SMS or Notification permission required"
            )
        }

        var scannedCount = 0
        var statementsNew = 0
        val categoryBreakdown = mutableMapOf<String, Int>()
        val rawCandidates = mutableListOf<AccountDetectionEngine.RawDetectionCandidate>()

        val existingCards = runCatching { db.creditCardDao().getAllCards().map { it.toDomain() } }.getOrDefault(emptyList())
        val existingRecords = runCatching { db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() } }.getOrDefault(emptyList())

        try {
            onProgress(
                FinancialDetectionState(
                    status = FinancialScanStatus.SCANNING,
                    scanType = scanType,
                    currentStage = "Checking enabled detection sources...",
                    currentSource = "Verifying source permissions & readiness",
                    scannedCount = 0,
                    totalCount = 100,
                    selectedCategories = selectedCategories,
                    sourcesChecked = sourcesChecked,
                    incompleteSources = incompleteSources
                )
            )

            // Step 1: Scan Banking Status Bar Notifications within date window
            if (hasNotifPermission) {
                onProgress(
                    FinancialDetectionState(
                        status = FinancialScanStatus.SCANNING,
                        scanType = scanType,
                        currentStage = "Scanning active banking notifications...",
                        currentSource = "System Notification Listener",
                        scannedCount = scannedCount,
                        totalCount = 100,
                        selectedCategories = selectedCategories,
                        sourcesChecked = sourcesChecked,
                        incompleteSources = incompleteSources
                    )
                )

                val activeNotifs = CardTransactionNotificationListenerService.queryActiveBankingNotifications()
                val minTime = startDate ?: 0L
                val maxTime = endDate ?: Long.MAX_VALUE

                val eligibleNotifs = activeNotifs.filter { sbn ->
                    val pkg = sbn.packageName ?: ""
                    CardTransactionNotificationListenerService.MONITORED_PACKAGES.contains(pkg) &&
                            sbn.postTime in minTime..maxTime
                }

                for (sbn in eligibleNotifs) {
                    if (!coroutineContext.isActive) {
                        return@withContext buildCancelledResult(scannedCount, rawCandidates, existingCards, existingRecords, sourcesChecked, incompleteSources)
                    }
                    scannedCount++

                    val extras = sbn.notification?.extras
                    val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
                    val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
                    val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
                    val combined = if (bigText.isNotBlank()) "$title. $bigText" else "$title. $text"
                    val channel = "NOTIF_${sbn.packageName.substringAfterLast('.').uppercase()}"

                    // Parse account/card candidate
                    runCatching {
                        AccountDetectionEngine.parseCandidate(combined, channel, sbn.postTime)?.let { cand ->
                            val isCard = cand.accountType == DetectedAccountType.CREDIT_CARD
                            val isBank = cand.accountType == DetectedAccountType.BANK_ACCOUNT
                            val isWallet = cand.accountType == DetectedAccountType.WALLET
                            val isDeposit = cand.accountType == DetectedAccountType.FIXED_DEPOSIT
                            val isInvestment = cand.accountType == DetectedAccountType.INVESTMENT
                            val isOther = cand.accountType == DetectedAccountType.LOAN ||
                                    cand.accountType == DetectedAccountType.INSURANCE ||
                                    cand.accountType == DetectedAccountType.OTHER_ASSET

                            val isSelected = (isCard && includeCreditCards) ||
                                    (isBank && includeBankAccounts) ||
                                    (isWallet && includeWallets) ||
                                    (isDeposit && includeDeposits) ||
                                    (isInvestment && includeInvestments) ||
                                    (isOther && includeOther)

                            if (isSelected) {
                                rawCandidates.add(cand)
                            }
                        }
                    }
                }
            }

            // Step 2: Query SMS Inbox with precise SQL date filter
            if (hasSmsPermission) {
                val uri = Uri.parse("content://sms/inbox")
                val projection = arrayOf("_id", "address", "body", "date")

                val selectionClauses = mutableListOf<String>()
                val selectionArgs = mutableListOf<String>()

                if (startDate != null && startDate > 0L) {
                    selectionClauses.add("date >= ?")
                    selectionArgs.add(startDate.toString())
                }
                if (endDate != null && endDate > 0L) {
                    selectionClauses.add("date <= ?")
                    selectionArgs.add(endDate.toString())
                }

                val selection = if (selectionClauses.isEmpty()) null else selectionClauses.joinToString(" AND ")
                val selectionArgsArray = if (selectionArgs.isEmpty()) null else selectionArgs.toTypedArray()
                val sortOrder = "date DESC"

                val cursor = context.contentResolver.query(uri, projection, selection, selectionArgsArray, sortOrder)
                cursor?.use { c ->
                    val totalSms = c.count
                    val bodyIndex = c.getColumnIndex("body")
                    val dateIndex = c.getColumnIndex("date")
                    val addrIndex = c.getColumnIndex("address")

                    while (c.moveToNext() && coroutineContext.isActive) {
                        scannedCount++
                        val body = if (bodyIndex >= 0) c.getString(bodyIndex) ?: "" else ""
                        val date = if (dateIndex >= 0) c.getLong(dateIndex) else System.currentTimeMillis()
                        val addr = if (addrIndex >= 0) c.getString(addrIndex) else null

                        // Strict verification of date bounds (guarantees no leakage)
                        if (startDate != null && date < startDate) continue
                        if (endDate != null && date > endDate) continue

                        val trimmed = body.trim()
                        if (trimmed.length < 15) continue

                        // Parse candidate for financial accounts
                        runCatching {
                            AccountDetectionEngine.parseCandidate(trimmed, addr ?: "SMS", date)?.let { cand ->
                                val isCard = cand.accountType == DetectedAccountType.CREDIT_CARD
                                val isBank = cand.accountType == DetectedAccountType.BANK_ACCOUNT
                                val isWallet = cand.accountType == DetectedAccountType.WALLET
                                val isDeposit = cand.accountType == DetectedAccountType.FIXED_DEPOSIT
                                val isInvestment = cand.accountType == DetectedAccountType.INVESTMENT
                                val isOther = cand.accountType == DetectedAccountType.LOAN ||
                                        cand.accountType == DetectedAccountType.INSURANCE ||
                                        cand.accountType == DetectedAccountType.OTHER_ASSET

                                val isSelected = (isCard && includeCreditCards) ||
                                        (isBank && includeBankAccounts) ||
                                        (isWallet && includeWallets) ||
                                        (isDeposit && includeDeposits) ||
                                        (isInvestment && includeInvestments) ||
                                        (isOther && includeOther)

                                if (isSelected) {
                                    rawCandidates.add(cand)
                                    val catKey = when (cand.accountType) {
                                        DetectedAccountType.CREDIT_CARD -> "Credit Cards"
                                        DetectedAccountType.BANK_ACCOUNT -> "Bank Accounts"
                                        DetectedAccountType.WALLET -> "Wallets"
                                        DetectedAccountType.FIXED_DEPOSIT -> "Fixed Deposits"
                                        DetectedAccountType.INVESTMENT -> "Investments"
                                        else -> "Other Assets"
                                    }
                                    categoryBreakdown[catKey] = (categoryBreakdown[catKey] ?: 0) + 1
                                }
                            }
                        }

                        // Also check for statement notifications to help identify accounts (only if credit cards enabled)
                        if (includeCreditCards) {
                            runCatching {
                                val stmt = StatementIntelligenceEngine.parseStatementText(trimmed, date)
                                if (stmt != null) {
                                    statementsNew++
                                    categoryBreakdown["Statements"] = (categoryBreakdown["Statements"] ?: 0) + 1
                                }
                            }
                        }

                        // Progress update throttle (every 15 items or on completion)
                        if (scannedCount % 15 == 0 || scannedCount == totalSms) {
                            val stageText = when {
                                includeCreditCards && includeBankAccounts -> "Analyzing credit cards and bank accounts..."
                                includeCreditCards -> "Analyzing credit card alerts & transactions..."
                                includeBankAccounts -> "Analyzing bank account alerts..."
                                else -> "Analyzing financial alerts..."
                            }
                            onProgress(
                                FinancialDetectionState(
                                    status = FinancialScanStatus.SCANNING,
                                    scanType = scanType,
                                    currentStage = stageText,
                                    currentSource = "SMS Messages ($scannedCount / $totalSms)",
                                    scannedCount = scannedCount,
                                    totalCount = if (totalSms > 0) totalSms else 1,
                                    detectedCount = rawCandidates.size + statementsNew,
                                    accountsFoundCount = rawCandidates.count { it.accountType == DetectedAccountType.BANK_ACCOUNT },
                                    cardsFoundCount = rawCandidates.count { it.accountType == DetectedAccountType.CREDIT_CARD },
                                    walletsFoundCount = rawCandidates.count { it.accountType == DetectedAccountType.WALLET },
                                    depositsFoundCount = rawCandidates.count { it.accountType == DetectedAccountType.FIXED_DEPOSIT },
                                    investmentsFoundCount = rawCandidates.count { it.accountType == DetectedAccountType.INVESTMENT },
                                    otherFoundCount = rawCandidates.count {
                                        it.accountType == DetectedAccountType.LOAN ||
                                                it.accountType == DetectedAccountType.INSURANCE ||
                                                it.accountType == DetectedAccountType.OTHER_ASSET
                                    },
                                    selectedCategories = selectedCategories,
                                    sourcesChecked = sourcesChecked,
                                    incompleteSources = incompleteSources,
                                    categoryBreakdown = categoryBreakdown.toMap()
                                )
                            )
                            delay(2L)
                        }
                    }
                }
            }

            if (!coroutineContext.isActive) {
                return@withContext buildCancelledResult(scannedCount, rawCandidates, existingCards, existingRecords, sourcesChecked, incompleteSources)
            }

            // Step 3: Consolidate candidates into unique detected accounts and match with existing portfolio
            onProgress(
                FinancialDetectionState(
                    status = FinancialScanStatus.SCANNING,
                    scanType = scanType,
                    currentStage = "Deduplicating accounts and matching existing portfolio...",
                    currentSource = "Consolidating unique accounts",
                    scannedCount = scannedCount,
                    totalCount = scannedCount,
                    selectedCategories = selectedCategories,
                    sourcesChecked = sourcesChecked,
                    incompleteSources = incompleteSources
                )
            )

            val consolidatedAccounts = AccountDetectionEngine.consolidateAndMatch(
                candidates = rawCandidates,
                existingCards = existingCards,
                existingFinancialRecords = existingRecords
            )

            val cardsCount = consolidatedAccounts.count { it.accountType == DetectedAccountType.CREDIT_CARD }
            val accountsCount = consolidatedAccounts.count { it.accountType == DetectedAccountType.BANK_ACCOUNT }
            val walletsCount = consolidatedAccounts.count { it.accountType == DetectedAccountType.WALLET }
            val depositsCount = consolidatedAccounts.count { it.accountType == DetectedAccountType.FIXED_DEPOSIT }
            val investmentsCount = consolidatedAccounts.count { it.accountType == DetectedAccountType.INVESTMENT }
            val otherCount = consolidatedAccounts.count {
                it.accountType == DetectedAccountType.LOAN ||
                        it.accountType == DetectedAccountType.INSURANCE ||
                        it.accountType == DetectedAccountType.OTHER_ASSET
            }
            val newDiscovered = consolidatedAccounts.count { it.status == DetectedAccountStatus.NEW_DETECTED }

            val breakdownParts = mutableListOf<String>()
            if (cardsCount > 0) breakdownParts.add("$cardsCount cards")
            if (accountsCount > 0) breakdownParts.add("$accountsCount bank accounts")
            if (walletsCount > 0) breakdownParts.add("$walletsCount wallets")
            if (depositsCount > 0) breakdownParts.add("$depositsCount deposits")
            if (investmentsCount > 0) breakdownParts.add("$investmentsCount investments")
            if (otherCount > 0) breakdownParts.add("$otherCount other")

            val summaryMsg = if (consolidatedAccounts.isEmpty()) {
                "Scan complete. No matching financial accounts detected in the checked sources."
            } else {
                "Found ${consolidatedAccounts.size} account(s) (${breakdownParts.joinToString(", ")}). $newDiscovered new for review."
            }

            val finalState = FinancialDetectionState(
                status = FinancialScanStatus.COMPLETED,
                scanType = scanType,
                currentStage = "Scan completed",
                currentSource = "Completed",
                scannedCount = scannedCount,
                totalCount = scannedCount,
                detectedCount = consolidatedAccounts.size,
                accountsFoundCount = accountsCount,
                cardsFoundCount = cardsCount,
                walletsFoundCount = walletsCount,
                depositsFoundCount = depositsCount,
                investmentsFoundCount = investmentsCount,
                otherFoundCount = otherCount,
                selectedCategories = selectedCategories,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                categoryBreakdown = categoryBreakdown.toMap(),
                errorMessage = null
            )
            onProgress(finalState)

            FinancialDetectionResult(
                status = FinancialScanStatus.COMPLETED,
                detectedAccounts = consolidatedAccounts,
                scannedCount = scannedCount,
                detectedCount = consolidatedAccounts.size,
                accountsFoundCount = accountsCount,
                cardsFoundCount = cardsCount,
                walletsFoundCount = walletsCount,
                depositsFoundCount = depositsCount,
                investmentsFoundCount = investmentsCount,
                otherFoundCount = otherCount,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                categoryBreakdown = categoryBreakdown.toMap(),
                summaryMessage = summaryMsg,
                errorMessage = null
            )
        } catch (e: Exception) {
            val errorMsg = e.message ?: "An unexpected error occurred during detection"
            val state = FinancialDetectionState(
                status = FinancialScanStatus.FAILED,
                scanType = scanType,
                selectedCategories = selectedCategories,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                errorMessage = errorMsg
            )
            onProgress(state)
            FinancialDetectionResult(
                status = FinancialScanStatus.FAILED,
                detectedAccounts = emptyList(),
                scannedCount = scannedCount,
                detectedCount = 0,
                accountsFoundCount = 0,
                cardsFoundCount = 0,
                walletsFoundCount = 0,
                depositsFoundCount = 0,
                investmentsFoundCount = 0,
                otherFoundCount = 0,
                sourcesChecked = sourcesChecked,
                incompleteSources = incompleteSources,
                categoryBreakdown = categoryBreakdown.toMap(),
                summaryMessage = "Scan failed: $errorMsg",
                errorMessage = errorMsg
            )
        }
    }

    private fun buildCancelledResult(
        scannedCount: Int,
        rawCandidates: List<AccountDetectionEngine.RawDetectionCandidate>,
        existingCards: List<com.creditcardmanager.app.domain.model.CreditCard>,
        existingRecords: List<com.creditcardmanager.app.domain.model.FinancialRecord>,
        sourcesChecked: List<String> = emptyList(),
        incompleteSources: List<String> = emptyList()
    ): FinancialDetectionResult {
        val consolidated = AccountDetectionEngine.consolidateAndMatch(rawCandidates, existingCards, existingRecords)
        return FinancialDetectionResult(
            status = FinancialScanStatus.CANCELLED,
            detectedAccounts = consolidated,
            scannedCount = scannedCount,
            detectedCount = consolidated.size,
            accountsFoundCount = consolidated.count { it.accountType == DetectedAccountType.BANK_ACCOUNT },
            cardsFoundCount = consolidated.count { it.accountType == DetectedAccountType.CREDIT_CARD },
            walletsFoundCount = consolidated.count { it.accountType == DetectedAccountType.WALLET },
            depositsFoundCount = consolidated.count { it.accountType == DetectedAccountType.FIXED_DEPOSIT },
            investmentsFoundCount = consolidated.count { it.accountType == DetectedAccountType.INVESTMENT },
            otherFoundCount = consolidated.count {
                it.accountType == DetectedAccountType.LOAN ||
                        it.accountType == DetectedAccountType.INSURANCE ||
                        it.accountType == DetectedAccountType.OTHER_ASSET
            },
            sourcesChecked = sourcesChecked,
            incompleteSources = incompleteSources,
            categoryBreakdown = emptyMap(),
            summaryMessage = "Scan was cancelled by user.",
            errorMessage = null
        )
    }
}
