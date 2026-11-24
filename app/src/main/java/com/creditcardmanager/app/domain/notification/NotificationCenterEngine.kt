package com.creditcardmanager.app.domain.notification

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.model.AppNotification
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardBalanceInfo
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PortfolioSummary
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object NotificationCenterEngine {

    /**
     * Gathers all verifiable notifications across all application modules.
     * Uses stable dedupeKeys so existing notifications are not re-inserted or reset.
     */
    fun evaluateNotifications(
        cards: List<CreditCard>,
        cardBalanceInfos: List<CardBalanceInfo>,
        statements: List<Statement>,
        transactions: List<Transaction>,
        payments: List<Payment>,
        emis: List<CreditCardEmi>,
        pendingDetectedTransactions: List<DetectedTransaction>,
        detectedAccounts: List<DetectedAccount>,
        portfolio: PortfolioSummary,
        isSmsPermissionGranted: Boolean,
        isAutoTrackEnabled: Boolean,
        isGmailConnected: Boolean,
        existingNotifications: List<AppNotification>,
        financialRecords: List<FinancialRecord> = emptyList(),
        failedStatementCardIds: List<String> = emptyList(),
        detectedStatements: List<com.creditcardmanager.app.domain.detection.DetectedStatement> = emptyList(),
        isDueDatesEnabled: Boolean = true,
        isOverdueBillsEnabled: Boolean = true,
        isStatementGenEnabled: Boolean = true,
        isPaymentConfirmationEnabled: Boolean = true,
        isTxDetectionEnabled: Boolean = true,
        isEmiRemindersEnabled: Boolean = true,
        isUtilizationAlertsEnabled: Boolean = true,
        isAssetsLiabilitiesEnabled: Boolean = true,
        isRecommendationsEnabled: Boolean = true,
        isSyncStatusEnabled: Boolean = true,
        advanceReminderDays: Set<Int> = setOf(1, 2, 3, 5, 7),
        currentTimeMs: Long = System.currentTimeMillis()
    ): List<AppNotification> {
        val now = currentTimeMs
        val generated = mutableListOf<AppNotification>()
        val existingByDedupeKey = existingNotifications.associateBy { it.dedupeKey }

        val activeCards = cards.filter { !it.isArchived }
        val cardMap = cards.associateBy { it.id }
        val recordMap = financialRecords.associateBy { it.id }
        val infoMap = cardBalanceInfos.associateBy { it.card.id }

        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
        val monthFmt = SimpleDateFormat("MMM yyyy", Locale.US)
        val cycleKeyFmt = SimpleDateFormat("yyyyMM", Locale.US)
        val currentCycleKey = cycleKeyFmt.format(Date(now))
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))

        // =========================================================================
        // 1. CREDIT CARD BILLING & STATEMENTS
        // =========================================================================
        if (isStatementGenEnabled) {
            for (info in cardBalanceInfos) {
                val card = info.card
            if (card.isArchived) continue

            val bInfo = info.billingCycleInfo
            val daysUntilCutoff = bInfo.nextBillingDaysLeft
            val cutoffDate = bInfo.nextStatementDate
            val hasGeneratedStatementForCycle = statements.any {
                it.cardId == card.id && cycleKeyFmt.format(Date(it.statementDate)) == currentCycleKey
            }

            // 1.1 Upcoming statement cutoff (1..3 days before)
            if (daysUntilCutoff in 1..3 && !hasGeneratedStatementForCycle) {
                val dedupeKey = "stmt_cutoff_upcoming_${card.id}_$currentCycleKey"
                val existing = existingByDedupeKey[dedupeKey]
                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.STATEMENTS,
                        severity = NotificationSeverity.INFO,
                        title = "Statement Cutoff in $daysUntilCutoff Days",
                        message = "${card.nickname} billing cycle closes on ${dateFmt.format(Date(cutoffDate))}. New transactions after this date will post to the next statement.",
                        timestamp = existing?.timestamp ?: now,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        deadlineTimestamp = cutoffDate,
                        actionType = NotificationActionType.VIEW_CARD,
                        actionLabel = "View Card",
                        actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                    )
                )
            }

            // 1.2 Statement cutoff today
            if (daysUntilCutoff == 0 && cutoffDate > 0L && !hasGeneratedStatementForCycle) {
                val dedupeKey = "stmt_cutoff_today_${card.id}_$currentCycleKey"
                val existing = existingByDedupeKey[dedupeKey]
                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.STATEMENTS,
                        severity = NotificationSeverity.INFO,
                        title = "Statement Cutoff Today: ${card.nickname}",
                        message = "Today is statement cutoff day. Your billing cycle for this month is finalizing.",
                        timestamp = existing?.timestamp ?: now,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        deadlineTimestamp = cutoffDate,
                        actionType = NotificationActionType.VIEW_STATEMENT,
                        actionLabel = "View Statements",
                        actionTargetRoute = Screen.StatementList.createRoute(card.id)
                    )
                )
            }
        }

        // 1.3 Generated Statements (within last 30 days)
        val recentStatements = statements.filter { (now - it.statementDate) <= 30L * 24 * 60 * 60 * 1000L }
        for (stmt in recentStatements) {
            val card = cardMap[stmt.cardId] ?: continue
            val dedupeKey = "stmt_gen_${stmt.id}"
            val existing = existingByDedupeKey[dedupeKey]
            val amountFormatted = CurrencyFormatter.format(stmt.statementClosingBalanceMinor, card.currencyCode)
            val dueFormatted = dateFmt.format(Date(stmt.paymentDueDate))

            generated.add(
                AppNotification(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    dedupeKey = dedupeKey,
                    category = NotificationCategory.STATEMENTS,
                    severity = NotificationSeverity.INFO,
                    title = "Statement Generated: ${card.nickname}",
                    message = "Statement for ${monthFmt.format(Date(stmt.statementDate))} generated. Total Due: $amountFormatted, Payment Due: $dueFormatted.",
                    timestamp = existing?.timestamp ?: stmt.statementDate,
                    isRead = existing?.isRead ?: false,
                    cardId = card.id,
                    cardBankName = card.bankName,
                    cardNickname = card.nickname,
                    cardLastFour = card.lastFourDigits,
                    cardColorHex = card.colorHex,
                    amountMinor = stmt.statementClosingBalanceMinor,
                    currencyCode = card.currencyCode,
                    deadlineTimestamp = stmt.paymentDueDate,
                    statementId = stmt.id,
                    actionType = NotificationActionType.VIEW_STATEMENT,
                    actionLabel = "View Statement",
                    actionTargetRoute = Screen.StatementDetails.createRoute(stmt.id)
                )
            )
        }

        // 1.4 Statement Generation Failures
        for (failedCardId in failedStatementCardIds) {
            val card = cardMap[failedCardId] ?: continue
            val dedupeKey = "stmt_gen_failed_${card.id}_$currentCycleKey"
            val existing = existingByDedupeKey[dedupeKey]
            generated.add(
                AppNotification(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    dedupeKey = dedupeKey,
                    category = NotificationCategory.STATEMENTS,
                    severity = NotificationSeverity.CRITICAL,
                    title = "Statement Generation Failed: ${card.nickname}",
                    message = "Automatic statement generation failed for the current billing cycle. Tap to inspect transactions and retry.",
                    timestamp = existing?.timestamp ?: now,
                    isRead = existing?.isRead ?: false,
                    isActionRequired = true,
                    cardId = card.id,
                    cardBankName = card.bankName,
                    cardNickname = card.nickname,
                    cardLastFour = card.lastFourDigits,
                    cardColorHex = card.colorHex,
                    actionType = NotificationActionType.VIEW_CARD,
                    actionLabel = "Inspect Card",
                    actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                )
            )
        }
        }

        // 1.3 Newly Detected / Unconfirmed Statements
        if (isStatementGenEnabled && detectedStatements.isNotEmpty()) {
            for (detected in detectedStatements) {
                val matchedCard = com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine.findMatchingCard(detected, activeCards)
                val dedupeKey = "stmt_detected_${detected.id}"
                val existing = existingByDedupeKey[dedupeKey]
                val amountStr = CurrencyFormatter.format(detected.statementClosingBalanceMinor, "INR")
                val dueStr = dateFmt.format(Date(detected.paymentDueDate))
                val cardName = matchedCard?.nickname ?: detected.bankName ?: "Credit Card"

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.STATEMENTS,
                        severity = NotificationSeverity.INFO,
                        title = "New Statement Detected: $cardName",
                        message = "Billing statement for $amountStr has been detected (Due: $dueStr). Confirm statement to reconcile balances.",
                        timestamp = existing?.timestamp ?: detected.statementDate,
                        isRead = existing?.isRead ?: false,
                        isActionRequired = true,
                        cardId = matchedCard?.id,
                        cardBankName = matchedCard?.bankName ?: detected.bankName,
                        cardNickname = matchedCard?.nickname,
                        cardLastFour = detected.cardSuffix ?: matchedCard?.lastFourDigits,
                        cardColorHex = matchedCard?.colorHex,
                        amountMinor = detected.statementClosingBalanceMinor,
                        currencyCode = "INR",
                        actionType = NotificationActionType.VIEW_STATEMENT,
                        actionLabel = "Review Statement",
                        actionTargetRoute = Screen.DetectedStatementsReview.route
                    )
                )
            }
        }

        // =========================================================================
        // 2. PAYMENT REMINDERS (Overdue, Due Today, Upcoming 1/3/7 Days, Recorded)
        // =========================================================================
        for (info in cardBalanceInfos) {
            val card = info.card
            if (card.isArchived) continue

            val payableMinor = info.remainingStatementPayableMinor
            val bInfo = info.billingCycleInfo

            if (payableMinor > 0L) {
                val amountFormatted = CurrencyFormatter.format(payableMinor, card.currencyCode)
                val dueDateStr = dateFmt.format(Date(bInfo.nextPaymentDueDate))
                val targetStatementId = bInfo.overdueStatementId ?: bInfo.nextDueStatementId

                // 2.1 Overdue payment
                if (bInfo.isOverdue && isOverdueBillsEnabled) {
                    val dedupeKey = "pay_overdue_${card.id}_stmt_${targetStatementId ?: "unlinked"}"
                    val existing = existingByDedupeKey[dedupeKey]
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.PAYMENTS,
                            severity = NotificationSeverity.CRITICAL,
                            title = "Payment Overdue: ${card.nickname}",
                            message = "Statement balance of $amountFormatted was due on $dueDateStr. Settle immediately to avoid finance charges and preserve your credit score.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = true,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = payableMinor,
                            currencyCode = card.currencyCode,
                            deadlineTimestamp = bInfo.nextPaymentDueDate,
                            statementId = targetStatementId,
                            actionType = NotificationActionType.RECORD_PAYMENT,
                            actionLabel = "Pay Overdue",
                            actionTargetRoute = Screen.AddPayment.createRoute(card.id, targetStatementId)
                        )
                    )
                }
                // 2.2 Payment due today
                else if (bInfo.isNextDueToday && isDueDatesEnabled) {
                    val dedupeKey = "pay_due_today_${card.id}_stmt_${targetStatementId ?: "unlinked"}"
                    val existing = existingByDedupeKey[dedupeKey]
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.PAYMENTS,
                            severity = NotificationSeverity.WARNING,
                            title = "Payment Due Today: ${card.nickname}",
                            message = "$amountFormatted is due today ($dueDateStr). Complete payment before cutoff to prevent late fees.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = true,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = payableMinor,
                            currencyCode = card.currencyCode,
                            deadlineTimestamp = bInfo.nextPaymentDueDate,
                            statementId = targetStatementId,
                            actionType = NotificationActionType.RECORD_PAYMENT,
                            actionLabel = "Pay Today",
                            actionTargetRoute = Screen.AddPayment.createRoute(card.id, targetStatementId)
                        )
                    )
                }
                // 2.3 Upcoming payments
                else if (isDueDatesEnabled && bInfo.nextDueDaysLeft in advanceReminderDays) {
                    val days = bInfo.nextDueDaysLeft
                    val dedupeKey = "pay_upcoming_${card.id}_stmt_${targetStatementId ?: "unlinked"}"
                    val existing = existingByDedupeKey[dedupeKey]
                        ?: existingByDedupeKey["${dedupeKey}_d$days"]
                        ?: existingNotifications.firstOrNull { it.dedupeKey.startsWith("${dedupeKey}_d") }
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.PAYMENTS,
                            severity = if (days <= 3) NotificationSeverity.WARNING else NotificationSeverity.INFO,
                            title = "Payment Due in $days Days: ${card.nickname}",
                            message = "Payment of $amountFormatted is scheduled on $dueDateStr ($days days remaining).",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = days <= 3,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = payableMinor,
                            currencyCode = card.currencyCode,
                            deadlineTimestamp = bInfo.nextPaymentDueDate,
                            statementId = targetStatementId,
                            actionType = NotificationActionType.RECORD_PAYMENT,
                            actionLabel = "Pay Now",
                            actionTargetRoute = Screen.AddPayment.createRoute(card.id, targetStatementId)
                        )
                    )
                }
            }
        }

        // 2.4 Payments successfully recorded (in last 7 days)
        if (isPaymentConfirmationEnabled) {
            val recentPayments = payments.filter { (now - it.paymentDate) <= 7L * 24 * 60 * 60 * 1000L }
            for (payment in recentPayments) {
                val card = cardMap[payment.cardId] ?: continue
                val dedupeKey = "pay_recorded_${payment.id}"
                val existing = existingByDedupeKey[dedupeKey]
                val amtFormatted = CurrencyFormatter.format(payment.amountMinor, card.currencyCode)

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.PAYMENTS,
                        severity = NotificationSeverity.SUCCESS,
                        title = "Payment Recorded: $amtFormatted",
                        message = "Payment of $amtFormatted on ${dateFmt.format(Date(payment.paymentDate))} recorded for ${card.nickname}. Statement balance updated.",
                        timestamp = existing?.timestamp ?: payment.paymentDate,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        amountMinor = payment.amountMinor,
                        currencyCode = card.currencyCode,
                        actionType = NotificationActionType.VIEW_CARD,
                        actionLabel = "View Card",
                        actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                    )
                )
            }
        }

        // =========================================================================
        // 3. BEST CARD TO USE TODAY
        // =========================================================================
        if (isRecommendationsEnabled && activeCards.size > 1) {
            val topRec = SpendOptimizerEngine.getRecommendationsForDate(
                cardInfos = cardBalanceInfos.filter { !it.card.isArchived },
                purchaseDateMs = now,
                existingStatements = statements
            ).firstOrNull()

            if (topRec != null) {
                val card = topRec.cardBalanceInfo.card
                val dedupeKey = "best_card_today_$todayStr"
                val existing = existingByDedupeKey[dedupeKey]
                val closeDateStr = topRec.targetStatementDate.toString()

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.CARD_RECOMMENDATIONS,
                        severity = NotificationSeverity.INFO,
                        title = "Best Card Today: ${card.nickname}",
                        message = "Offers ${topRec.totalInterestFreeDays} days interest-free until statement cutoff on $closeDateStr. Optimal for purchases today.",
                        timestamp = existing?.timestamp ?: now,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        actionType = NotificationActionType.VIEW_CARD,
                        actionLabel = "View Card",
                        actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                    )
                )
            }
        }

        // =========================================================================
        // 4. TRANSACTIONS & DETECTED INBOX
        // =========================================================================
        if (isTxDetectionEnabled) {
            if (pendingDetectedTransactions.isNotEmpty()) {
                val count = pendingDetectedTransactions.size
                val dedupeKey = "detected_txs_batch_pending_review"
                val existing = existingByDedupeKey[dedupeKey]
                    ?: existingNotifications.firstOrNull { it.dedupeKey.startsWith("detected_txs_batch_") }

                val isNewCount = existing != null && existing.title != "$count Transactions Need Review"
                val isRead = if (isNewCount) false else existing?.isRead ?: false

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.TRANSACTIONS,
                        severity = NotificationSeverity.WARNING,
                        title = "$count Transactions Need Review",
                        message = "Newly captured SMS/Email banking alerts are waiting in your Transaction Inbox. Confirm matches to record them.",
                        timestamp = if (isNewCount) now else existing?.timestamp ?: now,
                        isRead = isRead,
                        isActionRequired = true,
                        actionType = NotificationActionType.OPEN_TRANSACTION_INBOX,
                        actionLabel = "Open Inbox",
                        actionTargetRoute = Screen.UnifiedInbox.createRoute(category = "TRANSACTIONS")
                    )
                )
            }

            // 4.2 Refunds, Cashbacks & Credits in last 7 days
            val recentCredits = transactions.filter {
                (now - it.transactionDate) <= 7L * 24 * 60 * 60 * 1000L &&
                        (it.transactionType == TransactionType.REFUND || 
                         it.transactionType == TransactionType.REVERSAL ||
                         it.transactionType == TransactionType.CASHBACK ||
                         it.transactionType.isIncomeOrCredit)
            }
            val seenCreditKeys = mutableSetOf<String>()
            for (txItem in recentCredits) {
                // Deduplicate credit notification cards by account ID, amount, and transaction day bucket
                val dayBucket = txItem.transactionDate / (24 * 60 * 60 * 1000L)
                val semanticKey = "${txItem.cardId}_${txItem.amountMinor}_$dayBucket"
                if (!seenCreditKeys.add(semanticKey)) {
                    continue // Suppress duplicate notification cards for identical credit events
                }

                val card = cardMap[txItem.cardId]
                val record = recordMap[txItem.cardId]
                if (card == null && record == null) {
                    continue // Do not generate notifications for unmapped/orphan account records
                }
                val dedupeKey = "credit_tx_${txItem.cardId}_${txItem.amountMinor}_$dayBucket"
                val existing = existingByDedupeKey[dedupeKey] ?: existingByDedupeKey["credit_tx_${txItem.id}"] ?: existingByDedupeKey["refund_tx_${txItem.id}"]
                val currency = card?.currencyCode ?: record?.currencyCode ?: "INR"
                val amtFormatted = CurrencyFormatter.format(txItem.amountMinor, currency)

                val targetAccountName = when {
                    card != null -> card.nickname.ifBlank { "Card ending ${card.lastFourDigits}" }
                    record != null -> "${record.institutionOrIssuer} account (${record.accountNumberMasked?.takeLast(4) ?: ""})"
                    else -> "your account"
                }

                val isCashbackItem = txItem.transactionType == TransactionType.CASHBACK ||
                        txItem.description.contains("cashback", ignoreCase = true) ||
                        txItem.merchantName.contains("cashback", ignoreCase = true) ||
                        txItem.merchantName.contains("paytm", ignoreCase = true)

                val (notifTitle, notifMessage) = when {
                    isCashbackItem -> {
                        val name = if (txItem.merchantName.isNotBlank()) txItem.merchantName else txItem.description
                        "Cashback Received: $amtFormatted" to "$name of $amtFormatted received in $targetAccountName."
                    }
                    txItem.transactionType == TransactionType.REVERSAL -> {
                        val name = if (txItem.merchantName.isNotBlank()) txItem.merchantName else txItem.description
                        "Reversal Credited: $amtFormatted" to "$name reversal of $amtFormatted credited to $targetAccountName."
                    }
                    txItem.transactionType == TransactionType.REFUND && card != null -> {
                        val name = if (txItem.merchantName.isNotBlank()) txItem.merchantName else txItem.description
                        "Refund Credited: $amtFormatted" to "$name refund of $amtFormatted credited to $targetAccountName."
                    }
                    else -> {
                        val name = if (txItem.merchantName.isNotBlank()) txItem.merchantName else txItem.description
                        "Money Received: $amtFormatted" to "$name credit of $amtFormatted received in $targetAccountName."
                    }
                }

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.TRANSACTIONS,
                        severity = NotificationSeverity.SUCCESS,
                        title = notifTitle,
                        message = notifMessage,
                        timestamp = existing?.timestamp ?: txItem.transactionDate,
                        isRead = existing?.isRead ?: false,
                        cardId = card?.id,
                        cardBankName = card?.bankName ?: record?.institutionOrIssuer,
                        cardNickname = card?.nickname ?: record?.accountName,
                        cardLastFour = card?.lastFourDigits ?: record?.accountNumberMasked?.takeLast(4),
                        cardColorHex = card?.colorHex ?: "#10B981",
                        amountMinor = txItem.amountMinor,
                        transactionId = txItem.id,
                        actionType = NotificationActionType.REVIEW_TRANSACTIONS,
                        actionLabel = "View Transactions",
                        actionTargetRoute = if (card != null) Screen.TransactionHistory.createRoute(card.id) else Screen.PersonalFinanceHub.route
                    )
                )
            }
        }

        // =========================================================================
        // 5. BILLED & UNBILLED ACTIVITY
        // =========================================================================
        if (isStatementGenEnabled) {
            for (info in cardBalanceInfos) {
                val card = info.card
                if (card.isArchived || card.creditLimitMinor <= 0L) continue

                // Suppress redundant unbilled spend alert if utilization warning already triggers (>= 70%)
                if (info.creditUtilizationPercentage >= 70.0) continue

                val unbilled = info.unbilledTransactionsMinor
                val unbilledPct = ((unbilled.toDouble() / card.creditLimitMinor) * 100).toInt()

            if (unbilledPct >= 40) {
                val dedupeKey = "unbilled_high_${card.id}_$currentCycleKey"
                val existing = existingByDedupeKey[dedupeKey]
                val unbilledFormatted = CurrencyFormatter.format(unbilled, card.currencyCode)

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.STATEMENTS,
                        severity = NotificationSeverity.INFO,
                        title = "Unbilled Spend Alert: ${card.nickname}",
                        message = "Current cycle unbilled spending has reached $unbilledFormatted ($unbilledPct% of limit).",
                        timestamp = existing?.timestamp ?: now,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        amountMinor = unbilled,
                        currencyCode = card.currencyCode,
                        actionType = NotificationActionType.REVIEW_TRANSACTIONS,
                        actionLabel = "View Unbilled",
                        actionTargetRoute = Screen.TransactionHistory.createRoute(card.id)
                    )
                )
            }
        }
        }

        // =========================================================================
        // 6. CREDIT UTILIZATION (< 70% Normal, 70-79% Info, 80-89% High, 90-100% Critical, >100% Over-Limit)
        // =========================================================================
        if (isUtilizationAlertsEnabled) {
            for (info in cardBalanceInfos) {
            val card = info.card
            // 3. Strict validation: card must be active with a positive sanctioned credit limit
            if (card.isArchived || card.creditLimitMinor <= 0L) continue

            val creditLimit = card.creditLimitMinor
            val currentBal = info.estimatedCurrentBalanceMinor
            val availLimit = info.availableCreditMinor
            val utilPct = info.creditUtilizationPercentage.toInt()

            val availFormatted = CurrencyFormatter.format(availLimit, card.currencyCode)
            val balFormatted = CurrencyFormatter.format(currentBal, card.currencyCode)
            val limitFormatted = CurrencyFormatter.format(creditLimit, card.currencyCode)

            // Stable dedupe key per card per cycle to prevent duplicate/repeated alerts
            val dedupeKey = "util_${card.id}_$currentCycleKey"
            val existing = existingByDedupeKey[dedupeKey]
                ?: existingByDedupeKey["util_crit_${card.id}_$currentCycleKey"]
                ?: existingByDedupeKey["util_high_${card.id}_$currentCycleKey"]

            // 4. Sensible Configurable Thresholds:
            when {
                // Below 70%: Healthy utilization - no critical/warning alert generated
                utilPct < 70 -> {
                    // Normal status: No alert created. Obsolete alerts will be purged during reconciliation.
                }

                // 70% to below 80%: Optional Informational Alert
                utilPct in 70..79 -> {
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.CREDIT_UTILIZATION,
                            severity = NotificationSeverity.INFO,
                            title = "Moderate Utilization ($utilPct%): ${card.nickname}",
                            message = "You have used $balFormatted of your $limitFormatted limit ($utilPct%). Remaining available credit: $availFormatted.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = false,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = currentBal,
                            currencyCode = card.currencyCode,
                            actionType = NotificationActionType.VIEW_CARD,
                            actionLabel = "View Card",
                            actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                        )
                    )
                }

                // 80% to below 90%: High Utilization Warning
                utilPct in 80..89 -> {
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.CREDIT_UTILIZATION,
                            severity = NotificationSeverity.WARNING,
                            title = "High Utilization ($utilPct%): ${card.nickname}",
                            message = "You have used $balFormatted of your $limitFormatted limit ($utilPct%). High utilization may impact your credit score. Available credit: $availFormatted.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = false,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = currentBal,
                            currencyCode = card.currencyCode,
                            actionType = NotificationActionType.VIEW_CARD,
                            actionLabel = "Review Card Balance",
                            actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                        )
                    )
                }

                // 90% to 100%: Critical Utilization Warning
                utilPct in 90..100 -> {
                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.CREDIT_UTILIZATION,
                            severity = NotificationSeverity.CRITICAL,
                            title = "Critical Limit Utilization ($utilPct%): ${card.nickname}",
                            message = "You have used $balFormatted of your $limitFormatted limit ($utilPct%). Only $availFormatted available credit left. High utilization may hurt your credit score.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = true,
                            cardId = card.id,
                            cardBankName = card.bankName,
                            cardNickname = card.nickname,
                            cardLastFour = card.lastFourDigits,
                            cardColorHex = card.colorHex,
                            amountMinor = currentBal,
                            currencyCode = card.currencyCode,
                            actionType = NotificationActionType.RECORD_PAYMENT,
                            actionLabel = "Pay Down Balance",
                            actionTargetRoute = Screen.AddPayment.createRoute(card.id)
                        )
                    )
                }

                // Above 100%: Potential Over-Limit Warning after validating data
                else -> {
                    val hasVerifiedStatements = statements.any { it.cardId == card.id }
                    val overLimitMinor = (currentBal - creditLimit).coerceAtLeast(0L)
                    val overLimitFormatted = CurrencyFormatter.format(overLimitMinor, card.currencyCode)

                    if (hasVerifiedStatements) {
                        // Genuine verified over-limit condition
                        generated.add(
                            AppNotification(
                                id = existing?.id ?: UUID.randomUUID().toString(),
                                dedupeKey = dedupeKey,
                                category = NotificationCategory.CREDIT_UTILIZATION,
                                severity = NotificationSeverity.CRITICAL,
                                title = "Over-Limit Warning ($utilPct%): ${card.nickname}",
                                message = "Outstanding balance of $balFormatted exceeds your credit limit ($limitFormatted) by $overLimitFormatted. Settle balance immediately to avoid over-limit penalties.",
                                timestamp = existing?.timestamp ?: now,
                                isRead = existing?.isRead ?: false,
                                isActionRequired = true,
                                cardId = card.id,
                                cardBankName = card.bankName,
                                cardNickname = card.nickname,
                                cardLastFour = card.lastFourDigits,
                                cardColorHex = card.colorHex,
                                amountMinor = currentBal,
                                currencyCode = card.currencyCode,
                                actionType = NotificationActionType.RECORD_PAYMENT,
                                actionLabel = "Pay Down Balance",
                                actionTargetRoute = Screen.AddPayment.createRoute(card.id)
                            )
                        )
                    } else {
                        // Unverified / estimated over-limit: display verification warning instead of definitive false claim
                        generated.add(
                            AppNotification(
                                id = existing?.id ?: UUID.randomUUID().toString(),
                                dedupeKey = dedupeKey,
                                category = NotificationCategory.CREDIT_UTILIZATION,
                                severity = NotificationSeverity.WARNING,
                                title = "Review Card Balance: ${card.nickname}",
                                message = "Estimated balance ($balFormatted) exceeds credit limit ($limitFormatted). Reconcile statements or verify ledger entries to confirm actual balance.",
                                timestamp = existing?.timestamp ?: now,
                                isRead = existing?.isRead ?: false,
                                isActionRequired = true,
                                cardId = card.id,
                                cardBankName = card.bankName,
                                cardNickname = card.nickname,
                                cardLastFour = card.lastFourDigits,
                                cardColorHex = card.colorHex,
                                amountMinor = currentBal,
                                currencyCode = card.currencyCode,
                                actionType = NotificationActionType.VIEW_CARD,
                                actionLabel = "Verify Transactions",
                                actionTargetRoute = Screen.CardDetails.createRoute(card.id)
                            )
                        )
                    }
                }
            }
        }
        }

        // =========================================================================
        // 7. EMIS (Upcoming installments, Completion)
        // =========================================================================
        if (isEmiRemindersEnabled) {
            for (emi in emis) {
            val card = cardMap[emi.cardId]

            // 7.1 Active EMI installment
            if (emi.status == EmiStatus.ACTIVE) {
                val isToday = dateFmt.format(Date(emi.nextDueDate)) == todayStr
                val daysDiff = (emi.nextDueDate - now).toDouble() / (1000.0 * 60 * 60 * 24)
                val daysUntilEmiDue = if (isToday) 0 else Math.ceil(daysDiff).toInt()
                val instNum = emi.installmentsPaid + 1
                val amtFormatted = CurrencyFormatter.format(emi.monthlyInstallmentMinor, card?.currencyCode ?: "INR")

                // 7.1a Upcoming installment due within 5 days or due today
                if (daysUntilEmiDue in 0..5 && (isToday || emi.nextDueDate >= now)) {
                    val dedupeKey = "emi_due_${emi.id}_inst_$instNum"
                    val existing = existingByDedupeKey[dedupeKey]

                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.EMIS,
                            severity = if (daysUntilEmiDue <= 1) NotificationSeverity.WARNING else NotificationSeverity.INFO,
                            title = if (daysUntilEmiDue == 0) "EMI Due Today: ${emi.merchantOrTitle}" else "EMI Installment Due: ${emi.merchantOrTitle}",
                            message = "$amtFormatted monthly installment is due on ${dateFmt.format(Date(emi.nextDueDate))} (Installment $instNum of ${emi.tenureMonths}).",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            cardId = card?.id,
                            cardBankName = card?.bankName,
                            cardNickname = card?.nickname,
                            cardLastFour = card?.lastFourDigits,
                            cardColorHex = card?.colorHex,
                            amountMinor = emi.monthlyInstallmentMinor,
                            deadlineTimestamp = emi.nextDueDate,
                            emiId = emi.id,
                            actionType = NotificationActionType.VIEW_EMI,
                            actionLabel = "View EMI",
                            actionTargetRoute = Screen.EmiList.route
                        )
                    )
                }
                // 7.1b Overdue EMI installment
                else if (emi.nextDueDate < now && !isToday && daysUntilEmiDue in -60..-1) {
                    val overdueDays = Math.abs(daysUntilEmiDue)
                    val dedupeKey = "emi_overdue_${emi.id}_inst_$instNum"
                    val existing = existingByDedupeKey[dedupeKey]

                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.EMIS,
                            severity = NotificationSeverity.CRITICAL,
                            title = "EMI Overdue: ${emi.merchantOrTitle}",
                            message = "$amtFormatted monthly installment was due on ${dateFmt.format(Date(emi.nextDueDate))} ($overdueDays days ago). Settle immediately to avoid penalty charges.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = true,
                            cardId = card?.id,
                            cardBankName = card?.bankName,
                            cardNickname = card?.nickname,
                            cardLastFour = card?.lastFourDigits,
                            cardColorHex = card?.colorHex,
                            amountMinor = emi.monthlyInstallmentMinor,
                            deadlineTimestamp = emi.nextDueDate,
                            emiId = emi.id,
                            actionType = NotificationActionType.VIEW_EMI,
                            actionLabel = "View EMI",
                            actionTargetRoute = Screen.EmiList.route
                        )
                    )
                }
            }

            // 7.2 Completed EMI (within last 14 days)
            if (emi.status == EmiStatus.COMPLETED || emi.installmentsPaid >= emi.tenureMonths) {
                val dedupeKey = "emi_completed_${emi.id}"
                val existing = existingByDedupeKey[dedupeKey]
                val principalFormatted = CurrencyFormatter.format(emi.totalPrincipalMinor, card?.currencyCode ?: "INR")

                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.EMIS,
                        severity = NotificationSeverity.SUCCESS,
                        title = "EMI Completed: ${emi.merchantOrTitle}",
                        message = "All ${emi.tenureMonths} installments totaling $principalFormatted have been fully paid off.",
                        timestamp = existing?.timestamp ?: emi.updatedAt,
                        isRead = existing?.isRead ?: false,
                        cardId = card?.id,
                        cardBankName = card?.bankName,
                        cardNickname = card?.nickname,
                        cardLastFour = card?.lastFourDigits,
                        cardColorHex = card?.colorHex,
                        amountMinor = emi.totalPrincipalMinor,
                        emiId = emi.id,
                        actionType = NotificationActionType.VIEW_EMI,
                        actionLabel = "View EMIs",
                        actionTargetRoute = Screen.EmiList.route
                    )
                )
            }
        }
        }

        // =========================================================================
        // 8. CREDIT CARD MANAGEMENT (Missing Limit)
        // =========================================================================
        for (card in activeCards) {
            if (card.creditLimitMinor <= 0L) {
                val dedupeKey = "card_missing_limit_${card.id}"
                val existing = existingByDedupeKey[dedupeKey]
                generated.add(
                    AppNotification(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        dedupeKey = dedupeKey,
                        category = NotificationCategory.CARD_MANAGEMENT,
                        severity = NotificationSeverity.WARNING,
                        title = "Credit Limit Not Set: ${card.nickname}",
                        message = "Set your credit limit to activate utilization monitoring, alerts, and card recommendations.",
                        timestamp = existing?.timestamp ?: now,
                        isRead = existing?.isRead ?: false,
                        cardId = card.id,
                        cardBankName = card.bankName,
                        cardNickname = card.nickname,
                        cardLastFour = card.lastFourDigits,
                        cardColorHex = card.colorHex,
                        actionType = NotificationActionType.VIEW_CARD,
                        actionLabel = "Set Limit",
                        actionTargetRoute = Screen.EditCard.createRoute(card.id)
                    )
                )
            }
        }

        // =========================================================================
        // 9. ASSETS & LIABILITIES (Fixed Deposits, Recurring Deposits, Insurance)
        // =========================================================================
        if (isAssetsLiabilitiesEnabled) {
            val activeFinancialRecords = financialRecords.filter { !it.isArchived }
        for (record in activeFinancialRecords) {
            val dueDateMs = record.maturityOrDueDate ?: continue
            val recordDateStr = dateFmt.format(Date(dueDateMs))
            val isToday = recordDateStr == todayStr
            val daysDiff = (dueDateMs - now).toDouble() / (1000.0 * 60 * 60 * 24)
            val daysUntilDue = if (isToday) 0 else Math.ceil(daysDiff).toInt()

            // Past-due records have already matured or lapsed; do not trigger upcoming reminder
            if (!isToday && dueDateMs < now) continue

            // 9.1 Fixed Deposit & Recurring Deposit Maturity Reminder (0..7 days)
            if (record.category == FinancialCategory.FIXED_DEPOSIT || record.category == FinancialCategory.RECURRING_DEPOSIT) {
                if (daysUntilDue in 0..7) {
                    val dedupeKey = "deposit_maturity_${record.id}_$dueDateMs"
                    val existing = existingByDedupeKey[dedupeKey]
                    val matAmount = record.maturityAmountMinor?.let { CurrencyFormatter.format(it, record.currencyCode) }
                        ?: CurrencyFormatter.format(record.currentBalanceMinor, record.currencyCode)
                    val dateFormatted = dateFmt.format(Date(dueDateMs))

                    val (title, severity) = if (daysUntilDue == 0) {
                        "Deposit Maturing Today: ${record.accountName}" to NotificationSeverity.WARNING
                    } else {
                        "Deposit Maturity in $daysUntilDue Days: ${record.accountName}" to (if (daysUntilDue <= 2) NotificationSeverity.WARNING else NotificationSeverity.INFO)
                    }

                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.ASSETS_LIABILITIES,
                            severity = severity,
                            title = title,
                            message = "${record.accountName} (${record.institutionOrIssuer}) matures on $dateFormatted. Maturity value: $matAmount.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = daysUntilDue <= 2,
                            amountMinor = record.maturityAmountMinor ?: record.currentBalanceMinor,
                            currencyCode = record.currencyCode,
                            deadlineTimestamp = dueDateMs,
                            actionType = NotificationActionType.VIEW_ASSET,
                            actionLabel = "View Deposit",
                            actionTargetRoute = Screen.PersonalFinanceHub.route
                        )
                    )
                }
            }

            // 9.2 Insurance Policy Premium / Renewal Due Reminder (0..7 days)
            if (record.category == FinancialCategory.INSURANCE) {
                if (daysUntilDue in 0..7) {
                    val dedupeKey = "insurance_due_${record.id}_$dueDateMs"
                    val existing = existingByDedupeKey[dedupeKey]
                    val dateFormatted = dateFmt.format(Date(dueDateMs))
                    val premAmount = if (record.currentBalanceMinor > 0L) {
                        " (${CurrencyFormatter.format(record.currentBalanceMinor, record.currencyCode)})"
                    } else ""

                    val (title, severity) = if (daysUntilDue == 0) {
                        "Insurance Premium Due Today: ${record.accountName}" to NotificationSeverity.CRITICAL
                    } else {
                        "Insurance Premium Due in $daysUntilDue Days: ${record.accountName}" to (if (daysUntilDue <= 3) NotificationSeverity.WARNING else NotificationSeverity.INFO)
                    }

                    generated.add(
                        AppNotification(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            dedupeKey = dedupeKey,
                            category = NotificationCategory.ASSETS_LIABILITIES,
                            severity = severity,
                            title = title,
                            message = "Premium renewal for ${record.accountName} (${record.institutionOrIssuer})$premAmount is due on $dateFormatted.",
                            timestamp = existing?.timestamp ?: now,
                            isRead = existing?.isRead ?: false,
                            isActionRequired = true,
                            amountMinor = if (record.currentBalanceMinor > 0L) record.currentBalanceMinor else null,
                            currencyCode = record.currencyCode,
                            deadlineTimestamp = dueDateMs,
                            actionType = NotificationActionType.VIEW_ASSET,
                            actionLabel = "View Policy",
                            actionTargetRoute = Screen.PersonalFinanceHub.route
                        )
                    )
                }
            }
        }
        }

        // =========================================================================
        // 10. AUTOMATION & SYNCHRONIZATION
        // =========================================================================
        if (isSyncStatusEnabled) {
            // 9.1 Detected Accounts awaiting confirmation
        val pendingAccounts = detectedAccounts.filter {
            it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT
        }
        if (pendingAccounts.isNotEmpty()) {
            val count = pendingAccounts.size
            val dedupeKey = "detected_accounts_pending"
            val existing = existingByDedupeKey[dedupeKey] ?: existingNotifications.firstOrNull { it.dedupeKey.startsWith("detected_accounts_pending") }

            generated.add(
                AppNotification(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    dedupeKey = dedupeKey,
                    category = NotificationCategory.SYSTEM_SYNC,
                    severity = NotificationSeverity.INFO,
                    title = "$count Accounts Detected from Scans",
                    message = "Historical SMS/email scan detected $count accounts & cards. Review matches to confirm or update.",
                    timestamp = existing?.timestamp ?: now,
                    isRead = existing?.isRead ?: false,
                    isActionRequired = true,
                    actionType = NotificationActionType.REVIEW_DETECTED_ACCOUNTS,
                    actionLabel = "Review Accounts",
                    actionTargetRoute = Screen.UnifiedInbox.createRoute(category = "CREDIT_CARDS")
                )
            )
        }

        // 9.2 SMS Permission missing while Auto-Track is enabled
        if (isAutoTrackEnabled && !isSmsPermissionGranted) {
            val dedupeKey = "auto_track_sms_permission_missing"
            val existing = existingByDedupeKey[dedupeKey]

            generated.add(
                AppNotification(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    dedupeKey = dedupeKey,
                    category = NotificationCategory.SYSTEM_SYNC,
                    severity = NotificationSeverity.WARNING,
                    title = "SMS Access Required",
                    message = "Auto-track transactions is enabled, but SMS access is disabled. Allow access to automatically track bank and card alerts.",
                    timestamp = existing?.timestamp ?: now,
                    isRead = existing?.isRead ?: false,
                    isActionRequired = true,
                    actionType = NotificationActionType.FIX_SYNC_OR_PERMISSION,
                    actionLabel = "Allow Access",
                    actionTargetRoute = Screen.AutoTrackTransactions.route
                )
            )
        }

        // 9.3 Gmail disconnected notification (if not connected)
        if (!isGmailConnected) {
            val dedupeKey = "gmail_sync_disconnected_hint"
            val existing = existingByDedupeKey[dedupeKey]

            generated.add(
                AppNotification(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    dedupeKey = dedupeKey,
                    category = NotificationCategory.SYSTEM_SYNC,
                    severity = NotificationSeverity.INFO,
                    title = "Connect Gmail for Automated E-Statements",
                    message = "Connect your Google account to automatically import monthly PDF statements and transaction alerts.",
                    timestamp = existing?.timestamp ?: now,
                    isRead = existing?.isRead ?: false,
                    actionType = NotificationActionType.FIX_SYNC_OR_PERMISSION,
                    actionLabel = "Connect Gmail",
                    actionTargetRoute = Screen.GmailSync.route
                )
            )
        }
        }

        // Preserve individual real-time transaction events created by TransactionDetectionPipeline
        val realTimeTxNotifications = existingNotifications.filter { it.dedupeKey.startsWith("tx_event_") }
        for (realTimeNotif in realTimeTxNotifications) {
            if (generated.none { it.dedupeKey == realTimeNotif.dedupeKey }) {
                generated.add(realTimeNotif)
            }
        }

        return generated.map { notif ->
            val existing = existingByDedupeKey[notif.dedupeKey]
            if (existing != null) {
                // If severity escalated to CRITICAL, un-dismiss to alert user of urgent risk
                val shouldUnDismiss = notif.severity == NotificationSeverity.CRITICAL && existing.severity != NotificationSeverity.CRITICAL
                val isCountChanged = notif.dedupeKey == "detected_txs_batch_pending_review" && notif.title != existing.title
                val isDismissed = if (shouldUnDismiss || isCountChanged) false else existing.isDismissed
                val isSystemDelivered = if (shouldUnDismiss || isCountChanged) false else existing.isSystemDelivered
                val systemDeliveredAt = if (shouldUnDismiss || isCountChanged) null else existing.systemDeliveredAt

                notif.copy(
                    isDismissed = isDismissed,
                    isSystemDelivered = isSystemDelivered,
                    systemDeliveredAt = systemDeliveredAt
                )
            } else {
                notif
            }
        }
    }
}
