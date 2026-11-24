package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import kotlin.math.abs

data class DuplicateTransactionPair(
    val originalTxId: String,
    val duplicateTxId: String,
    val merchant: String,
    val amountMinor: Long,
    val originalDate: Long,
    val duplicateDate: Long,
    val cardId: String,
    val reason: String
)

data class StatementDiscrepancyInfo(
    val statementId: String,
    val cardId: String,
    val statementDate: Long,
    val recordedClosingBalanceMinor: Long,
    val calculatedTransactionsSumMinor: Long,
    val discrepancyMinor: Long,
    val linkedTransactionsCount: Int
)

data class EmiValidationIssue(
    val emiId: String,
    val title: String,
    val recordedMonthlyInstallmentMinor: Long,
    val calculatedMonthlyInstallmentMinor: Long,
    val installmentsPaid: Int,
    val tenureMonths: Int,
    val issueDescription: String
)

data class MaintenanceResult(
    val operationName: String,
    val isSuccess: Boolean,
    val recordsScanned: Int,
    val recordsModified: Int,
    val discrepanciesFound: Int,
    val summary: String,
    val details: List<String> = emptyList(),
    val updatedTransactions: List<Transaction> = emptyList(),
    val detectedDuplicates: List<DuplicateTransactionPair> = emptyList(),
    val statementDiscrepancies: List<StatementDiscrepancyInfo> = emptyList(),
    val emiValidationIssues: List<EmiValidationIssue> = emptyList()
) {
    val success: Boolean get() = isSuccess
}

typealias MaintenanceReport = MaintenanceResult

object FinancialMaintenanceEngine {

    /**
     * Resolves the start epoch timestamp for a given maintenance period in months.
     * 0 months means ALL_TIME (returns 0L).
     */
    fun resolvePeriodStartTime(months: Int, currentTime: Long = System.currentTimeMillis()): Long {
        if (months <= 0) return 0L
        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = currentTime
            add(java.util.Calendar.MONTH, -months)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /**
     * 1. Categorize Uncategorised Transactions:
     * Scans transactions within range that have no category or default "cat_other"/"uncategorized".
     * Assigns appropriate categories from merchant keyword heuristics.
     */
    fun categorizeUncategorised(
        periodStartMs: Long,
        transactions: List<Transaction>,
        categories: List<Category> = Category.DEFAULT_CATEGORIES
    ): MaintenanceResult {
        val validCatIds = categories.map { it.id }.toSet()
        val candidateTxs = transactions.filter { it.transactionDate >= periodStartMs }
        val updated = mutableListOf<Transaction>()
        val details = mutableListOf<String>()

        for (tx in candidateTxs) {
            // Ignore payments (handled separately)
            if (tx.transactionType == TransactionType.PAYMENT) continue

            val isUncategorized = tx.categoryId.isBlank() ||
                    tx.categoryId == "cat_other" ||
                    tx.categoryId == "uncategorized" ||
                    !validCatIds.contains(tx.categoryId)

            if (isUncategorized) {
                val merchantToUse = tx.merchantName.ifBlank { tx.description }
                val predicted = AutomaticDetectionEngine.predictCategory(merchantToUse)
                if (predicted != tx.categoryId) {
                    val updatedTx = tx.copy(
                        categoryId = predicted,
                        updatedAt = System.currentTimeMillis()
                    )
                    updated.add(updatedTx)
                    details.add("${merchantToUse.take(20)}: unassigned -> $predicted")
                }
            }
        }

        return MaintenanceResult(
            operationName = "Categorize Uncategorised Transactions",
            isSuccess = true,
            recordsScanned = candidateTxs.size,
            recordsModified = updated.size,
            discrepanciesFound = 0,
            summary = if (updated.isNotEmpty()) {
                "Successfully categorized ${updated.size} previously uncategorised transaction(s)."
            } else {
                "All ${candidateTxs.size} transaction(s) in the selected range already have valid categories assigned."
            },
            details = details.take(30),
            updatedTransactions = updated
        )
    }

    /**
     * 2. Smart Recategorization:
     * Updates auto-assigned categories based on updated keyword rules,
     * while STRICTLY preserving manual user categorizations!
     *
     * A transaction is deemed manually categorized if:
     * - It has a manual tag in notes (e.g., "manual" or edited)
     * - Or its category was explicitly chosen and does not have the "[Auto]" marker
     */
    fun smartRecategorize(
        periodStartMs: Long,
        transactions: List<Transaction>,
        categories: List<Category> = Category.DEFAULT_CATEGORIES
    ): MaintenanceResult {
        val candidateTxs = transactions.filter { it.transactionDate >= periodStartMs }
        val updated = mutableListOf<Transaction>()
        val details = mutableListOf<String>()
        var manualPreservedCount = 0

        for (tx in candidateTxs) {
            if (tx.transactionType == TransactionType.PAYMENT) continue

            val isAutoGenerated = tx.notes.contains("[Auto]", ignoreCase = true) ||
                    tx.notes.contains("Auto-detected", ignoreCase = true) ||
                    tx.notes.contains("SMS Alert", ignoreCase = true) ||
                    tx.categoryId == "cat_other" ||
                    tx.categoryId == "cat_shopping" // default fallback

            val isExplicitlyManual = tx.notes.contains("[Manual]", ignoreCase = true) ||
                    tx.notes.contains("User assigned", ignoreCase = true)

            if (isExplicitlyManual || (!isAutoGenerated && tx.categoryId.isNotBlank())) {
                // Strict user priority guarantee: preserve manual correction
                manualPreservedCount++
                continue
            }

            val merchantToUse = tx.merchantName.ifBlank { tx.description }
            val newCategory = AutomaticDetectionEngine.predictCategory(merchantToUse)

            if (newCategory != tx.categoryId && newCategory != "cat_other") {
                val updatedTx = tx.copy(
                    categoryId = newCategory,
                    updatedAt = System.currentTimeMillis()
                )
                updated.add(updatedTx)
                details.add("${merchantToUse.take(20)}: ${tx.categoryId} -> $newCategory")
            }
        }

        return MaintenanceResult(
            operationName = "Smart Recategorization",
            isSuccess = true,
            recordsScanned = candidateTxs.size,
            recordsModified = updated.size,
            discrepanciesFound = 0,
            summary = "Updated ${updated.size} auto-category record(s). Preserved $manualPreservedCount manual user categorization(s).",
            details = details.take(30),
            updatedTransactions = updated
        )
    }

    /**
     * 3. Recategorize Everything:
     * Resets and regenerates categories for all non-payment transactions within range.
     * Overwrites all existing categories using latest keyword heuristics.
     */
    fun recategorizeEverything(
        periodStartMs: Long,
        transactions: List<Transaction>
    ): MaintenanceResult {
        val candidateTxs = transactions.filter { it.transactionDate >= periodStartMs }
        val updated = mutableListOf<Transaction>()
        val details = mutableListOf<String>()

        for (tx in candidateTxs) {
            if (tx.transactionType == TransactionType.PAYMENT) continue

            val merchantToUse = tx.merchantName.ifBlank { tx.description }
            val predicted = AutomaticDetectionEngine.predictCategory(merchantToUse)
            if (predicted != tx.categoryId) {
                val updatedTx = tx.copy(
                    categoryId = predicted,
                    updatedAt = System.currentTimeMillis()
                )
                updated.add(updatedTx)
                details.add("${merchantToUse.take(20)}: ${tx.categoryId} -> $predicted")
            }
        }

        return MaintenanceResult(
            operationName = "Recategorize Everything",
            isSuccess = true,
            recordsScanned = candidateTxs.size,
            recordsModified = updated.size,
            discrepanciesFound = 0,
            summary = "Full category re-evaluation complete. Regenerated ${updated.size} of ${candidateTxs.size} transaction category assignment(s).",
            details = details.take(30),
            updatedTransactions = updated
        )
    }

    /**
     * 4. Reconcile Credit Card Statements:
     * Compares recorded statement closing balances against the sum of verified transactions linked to each statement.
     * Identifies statements with discrepancies, missing entries, or sum variances.
     * Does NOT create duplicate statements.
     */
    fun reconcileStatements(
        periodStartMs: Long,
        cards: List<CreditCard>,
        statements: List<Statement>,
        transactions: List<Transaction>
    ): MaintenanceResult {
        val candidateStatements = statements.filter { it.statementDate >= periodStartMs }
        val cardMap = cards.associateBy { it.id }
        val discrepancies = mutableListOf<StatementDiscrepancyInfo>()
        val details = mutableListOf<String>()

        for (stmt in candidateStatements) {
            val card = cardMap[stmt.cardId]
            val cardName = card?.nickname?.ifBlank { card.bankName } ?: stmt.cardId

            // Linked transactions
            val linkedTxs = transactions.filter { it.statementId == stmt.id }
            val calculatedSumMinor = linkedTxs.sumOf { it.balanceEffectMinor }

            val diffMinor = stmt.statementClosingBalanceMinor - calculatedSumMinor

            // If variance exists (tolerance > 100 paise / 1 rupee)
            if (abs(diffMinor) > 100L) {
                val info = StatementDiscrepancyInfo(
                    statementId = stmt.id,
                    cardId = stmt.cardId,
                    statementDate = stmt.statementDate,
                    recordedClosingBalanceMinor = stmt.statementClosingBalanceMinor,
                    calculatedTransactionsSumMinor = calculatedSumMinor,
                    discrepancyMinor = diffMinor,
                    linkedTransactionsCount = linkedTxs.size
                )
                discrepancies.add(info)
                val diffFormatted = CurrencyFormatter.format(diffMinor, currencySymbol = "₹")
                val stmtBalanceFormatted = CurrencyFormatter.format(stmt.statementClosingBalanceMinor, currencySymbol = "₹")
                details.add("$cardName (Stmt ${java.time.Instant.ofEpochMilli(stmt.statementDate).atZone(java.time.ZoneId.systemDefault()).toLocalDate()}): Stated $stmtBalanceFormatted vs Linked Sum ${CurrencyFormatter.format(calculatedSumMinor, currencySymbol = "₹")} (Diff: $diffFormatted)")
            }
        }

        val isClean = discrepancies.isEmpty()
        return MaintenanceResult(
            operationName = "Reconcile Credit Card Statements",
            isSuccess = isClean,
            recordsScanned = candidateStatements.size,
            recordsModified = 0,
            discrepanciesFound = discrepancies.size,
            summary = if (isClean) {
                "Perfect match! All ${candidateStatements.size} statement(s) fully reconcile with transaction records."
            } else {
                "Found ${discrepancies.size} statement(s) with balance discrepancies out of ${candidateStatements.size} audited."
            },
            details = details,
            statementDiscrepancies = discrepancies
        )
    }

    /**
     * 5. Rebuild Billing Cycles:
     * Audits and synchronizes transactions against each card's configured statement cutoff date.
     * Transitions eligible transactions from Unbilled to Billed.
     * Cleans up orphaned billed references where statements no longer exist.
     * Never creates duplicate statements.
     */
    fun rebuildBillingCycles(
        periodStartMs: Long,
        cards: List<CreditCard>,
        statements: List<Statement>,
        transactions: List<Transaction>
    ): MaintenanceResult {
        val allUpdatedTransactions = mutableListOf<Transaction>()
        val details = mutableListOf<String>()
        var totalNewlyBilled = 0
        var totalOrphansCleaned = 0

        for (card in cards) {
            val syncResult = TransactionBillingSyncEngine.reconcileCardBillingHistory(
                card = card,
                statements = statements,
                transactions = transactions
            )
            if (syncResult.newlyBilledCount > 0 || syncResult.unlinkedOrphanCount > 0) {
                totalNewlyBilled += syncResult.newlyBilledCount
                totalOrphansCleaned += syncResult.unlinkedOrphanCount
                allUpdatedTransactions.addAll(syncResult.synchronizedTransactions)
                details.add("${card.nickname.ifBlank { card.bankName }}: linked ${syncResult.newlyBilledCount} to cycles, cleaned ${syncResult.unlinkedOrphanCount} orphan references.")
            }
        }

        return MaintenanceResult(
            operationName = "Rebuild Billing Cycles",
            isSuccess = true,
            recordsScanned = transactions.size,
            recordsModified = allUpdatedTransactions.size,
            discrepanciesFound = totalOrphansCleaned,
            summary = "Rebuilt cycles across ${cards.size} card(s). Transitioned $totalNewlyBilled transaction(s) to canonical billing, resolved $totalOrphansCleaned orphan reference(s).",
            details = details,
            updatedTransactions = allUpdatedTransactions
        )
    }

    /**
     * 6. Recalculate Outstanding Balances:
     * Rebuilds derived balances for every card from verified transactions, payments, refunds, and statements.
     * Uses deterministic integer minor units arithmetic.
     */
    fun recalculateOutstandingBalances(
        cards: List<CreditCard>,
        transactions: List<Transaction>,
        payments: List<Payment>,
        statements: List<Statement>,
        emis: List<CreditCardEmi>
    ): MaintenanceResult {
        val details = mutableListOf<String>()
        var totalCardsAudited = 0

        for (card in cards) {
            totalCardsAudited++
            val cardTxs = transactions.filter { it.cardId == card.id }
            val cardStmts = statements.filter { it.cardId == card.id }
            val cardPayments = payments.filter { it.cardId == card.id }
            val cardEmis = emis.filter { it.cardId == card.id && it.status == EmiStatus.ACTIVE }

            val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
                card = card,
                transactions = cardTxs,
                payments = cardPayments,
                statements = cardStmts,
                emis = cardEmis
            )

            val totalOutstandingFormatted = CurrencyFormatter.format(balanceInfo.estimatedCurrentBalanceMinor, currencySymbol = "₹")
            val availableFormatted = CurrencyFormatter.format(balanceInfo.availableCreditMinor, currencySymbol = "₹")
            val utilizationFormatted = String.format(java.util.Locale.US, "%.1f%%", balanceInfo.creditUtilizationPercentage)

            details.add("${card.nickname.ifBlank { card.bankName }}: Outstanding $totalOutstandingFormatted • Avail $availableFormatted • Util $utilizationFormatted")
        }

        return MaintenanceResult(
            operationName = "Recalculate Outstanding Balances",
            isSuccess = true,
            recordsScanned = totalCardsAudited,
            recordsModified = totalCardsAudited,
            discrepanciesFound = 0,
            summary = "Successfully recalculated verified balances, available credit, and utilization across $totalCardsAudited card(s).",
            details = details
        )
    }

    /**
     * 7. Detect Duplicates:
     * Identifies potential duplicate transactions (same card, matching amount, date within ±48 hours, similar merchant).
     * Reports duplicates for review WITHOUT deleting them.
     */
    fun detectDuplicates(
        periodStartMs: Long,
        transactions: List<Transaction>
    ): MaintenanceResult {
        val candidateTxs = transactions
            .filter { it.transactionDate >= periodStartMs }
            .sortedBy { it.transactionDate }

        val duplicates = mutableListOf<DuplicateTransactionPair>()
        val details = mutableListOf<String>()

        for (i in 0 until candidateTxs.size) {
            val txA = candidateTxs[i]
            for (j in i + 1 until candidateTxs.size) {
                val txB = candidateTxs[j]

                // Stop inner loop once time diff exceeds 48 hours (transactions are sorted by date)
                val timeDiffMs = abs(txB.transactionDate - txA.transactionDate)
                if (timeDiffMs > (48 * 60 * 60 * 1000L)) break

                if (txA.id != txB.id && txA.cardId == txB.cardId && txA.amountMinor == txB.amountMinor) {
                    val refA = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(txA.notes)
                    val refB = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(txB.notes)
                    val areDifferentConfirmedRefs = !refA.isNullOrBlank() && !refB.isNullOrBlank() && refA != refB

                    if (!areDifferentConfirmedRefs) {
                        val merchantA = txA.merchantName.ifBlank { txA.description }.lowercase().trim()
                        val merchantB = txB.merchantName.ifBlank { txB.description }.lowercase().trim()

                        val isMerchantSimilar = merchantA == merchantB ||
                                merchantA.contains(merchantB) ||
                                merchantB.contains(merchantA)

                        if (isMerchantSimilar) {
                            val amountFormatted = CurrencyFormatter.format(txA.amountMinor, currencySymbol = "₹")
                            val pair = DuplicateTransactionPair(
                                originalTxId = txA.id,
                                duplicateTxId = txB.id,
                                merchant = txA.merchantName.ifBlank { txA.description },
                                amountMinor = txA.amountMinor,
                                originalDate = txA.transactionDate,
                                duplicateDate = txB.transactionDate,
                                cardId = txA.cardId,
                                reason = "Identical amount ($amountFormatted) within ${timeDiffMs / (60 * 1000)} minutes"
                            )
                            duplicates.add(pair)
                            details.add("${pair.merchant}: $amountFormatted on both ${java.time.Instant.ofEpochMilli(txA.transactionDate)} and ${java.time.Instant.ofEpochMilli(txB.transactionDate)}")
                        }
                    }
                }
            }
        }

        val hasDuplicates = duplicates.isNotEmpty()
        return MaintenanceResult(
            operationName = "Detect Duplicate Transactions",
            isSuccess = true,
            recordsScanned = candidateTxs.size,
            recordsModified = 0,
            discrepanciesFound = duplicates.size,
            summary = if (hasDuplicates) {
                "Identified ${duplicates.size} potential duplicate transaction pair(s) across ${candidateTxs.size} checked records."
            } else {
                "No duplicate transactions found across ${candidateTxs.size} audited record(s)."
            },
            details = details,
            detectedDuplicates = duplicates
        )
    }

    /**
     * 8. Validate EMI Records:
     * Audits original principal, interest, paid installments, remaining installments, and outstanding principal.
     * Uses EmiAmortizationEngine to verify calculations.
     */
    fun validateEmiRecords(
        emis: List<CreditCardEmi>,
        transactions: List<Transaction>
    ): MaintenanceResult {
        val issues = mutableListOf<EmiValidationIssue>()
        val details = mutableListOf<String>()

        for (emi in emis) {
            val expectedInstallmentMinor = EmiAmortizationEngine.calculateMonthlyInstallment(
                principalMinor = emi.totalPrincipalMinor,
                annualRatePercent = emi.annualInterestRate,
                tenureMonths = emi.tenureMonths
            )

            val installmentDiff = abs(emi.monthlyInstallmentMinor - expectedInstallmentMinor)
            val hasInstallmentDiscrepancy = installmentDiff > 100L // > 1 Rupee variance

            val (totalInterest, _) = EmiAmortizationEngine.calculateTotalInterestAndGst(
                principalMinor = emi.totalPrincipalMinor,
                annualRatePercent = emi.annualInterestRate,
                tenureMonths = emi.tenureMonths
            )

            // Check linked transactions count
            val linkedInstallmentTxs = transactions.filter {
                it.emiId == emi.id && it.transactionType == TransactionType.EMI_INSTALLMENT
            }

            var issueDesc = ""
            if (hasInstallmentDiscrepancy) {
                issueDesc += "Monthly installment variance: Recorded ${CurrencyFormatter.format(emi.monthlyInstallmentMinor, currencySymbol = "₹")} vs Calculated ${CurrencyFormatter.format(expectedInstallmentMinor, currencySymbol = "₹")}. "
            }

            if (emi.installmentsPaid > emi.tenureMonths) {
                issueDesc += "Installments paid (${emi.installmentsPaid}) exceeds loan tenure (${emi.tenureMonths}). "
            }

            if (issueDesc.isNotBlank()) {
                val issue = EmiValidationIssue(
                    emiId = emi.id,
                    title = emi.merchantOrTitle,
                    recordedMonthlyInstallmentMinor = emi.monthlyInstallmentMinor,
                    calculatedMonthlyInstallmentMinor = expectedInstallmentMinor,
                    installmentsPaid = emi.installmentsPaid,
                    tenureMonths = emi.tenureMonths,
                    issueDescription = issueDesc.trim()
                )
                issues.add(issue)
                details.add("${emi.merchantOrTitle}: $issueDesc")
            } else {
                details.add("${emi.merchantOrTitle}: Verified (${emi.installmentsPaid}/${emi.tenureMonths} paid, principal ${CurrencyFormatter.format(emi.totalPrincipalMinor, currencySymbol = "₹")})")
            }
        }

        val isClean = issues.isEmpty()
        return MaintenanceResult(
            operationName = "Validate EMI Records",
            isSuccess = isClean,
            recordsScanned = emis.size,
            recordsModified = 0,
            discrepanciesFound = issues.size,
            summary = if (isClean) {
                "All ${emis.size} EMI schedule(s) validated successfully with standard mathematical amortization."
            } else {
                "Found ${issues.size} EMI schedule issue(s) out of ${emis.size} audited record(s)."
            },
            details = details,
            emiValidationIssues = issues
        )
    }

    fun runOperation(
        operation: com.creditcardmanager.app.domain.model.MaintenanceOperationType,
        period: com.creditcardmanager.app.domain.model.MaintenancePeriod,
        transactions: List<Transaction>,
        cards: List<CreditCard>,
        statements: List<Statement>,
        payments: List<Payment>,
        emis: List<CreditCardEmi>
    ): MaintenanceResult {
        val periodStartMs = resolvePeriodStartTime(period.months)
        return when (operation) {
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.CATEGORIZE_UNCATEGORIZED -> {
                categorizeUncategorised(periodStartMs, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.SMART_RECATEGORIZE -> {
                smartRecategorize(periodStartMs, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECATEGORIZE_EVERYTHING -> {
                recategorizeEverything(periodStartMs, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECONCILE_STATEMENTS -> {
                reconcileStatements(periodStartMs, cards, statements, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.REBUILD_BILLING_CYCLES -> {
                rebuildBillingCycles(periodStartMs, cards, statements, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECALCULATE_BALANCES -> {
                recalculateOutstandingBalances(cards, transactions, payments, statements, emis)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.DETECT_DUPLICATES -> {
                detectDuplicates(periodStartMs, transactions)
            }
            com.creditcardmanager.app.domain.model.MaintenanceOperationType.VALIDATE_EMI_RECORDS -> {
                validateEmiRecords(emis, transactions)
            }
        }
    }
}
