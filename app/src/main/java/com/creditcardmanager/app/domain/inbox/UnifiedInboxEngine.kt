package com.creditcardmanager.app.domain.inbox



import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.detection.DetectedStatement

import com.creditcardmanager.app.domain.detection.DetectedTransaction

import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus

import com.creditcardmanager.app.domain.model.Category

import com.creditcardmanager.app.domain.model.CreditCard

import com.creditcardmanager.app.domain.model.DetectedAccount

import com.creditcardmanager.app.domain.model.DetectedAccountStatus

import com.creditcardmanager.app.domain.model.DetectedAccountType

import com.creditcardmanager.app.domain.model.FinancialRecord

import com.creditcardmanager.app.domain.model.TransactionType

import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus

import com.creditcardmanager.app.domain.notification.model.FinancialEventType

import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode

import java.text.SimpleDateFormat

import java.util.Date

import java.util.Locale



object UnifiedInboxEngine {



    /**

     * Aggregates detected transactions, detected accounts/cards, detected statements,

     * and financial portfolio items into a single, unified list of Inbox items.

     */

    fun buildUnifiedInboxItems(

        pendingTransactions: List<DetectedTransaction>,

        savedTransactions: List<DetectedTransaction>,

        dismissedTransactions: List<DetectedTransaction>,

        detectedAccounts: List<DetectedAccount>,

        detectedStatements: List<DetectedStatement>,

        cards: List<CreditCard>,

        financialRecords: List<FinancialRecord>,

        categories: List<Category>

    ): List<UnifiedInboxItem> {

        val result = mutableListOf<UnifiedInboxItem>()

        val categoryMap = categories.associateBy { it.id }



        // 1. Map Transactions (Pending, Saved, Dismissed) -> All genuine transactions route strictly to TRANSACTIONS

        val allTxList = pendingTransactions + savedTransactions + dismissedTransactions

        for (tx in allTxList) {

            if (tx.status == DetectedTransactionStatus.DELETED) continue



            val rawLower = tx.rawText.lowercase()



            val isDebitCard = rawLower.contains("debit card") ||

                    rawLower.contains("dc ending") ||

                    rawLower.contains("debit-card") ||

                    rawLower.contains("debit card ending")



            val isExplicitCardAccountType = tx.accountType == "CREDIT_CARD"

            val isExplicitBankAccountType = tx.accountType == "BANK_ACCOUNT"



            val cardMatch = if (isExplicitBankAccountType) null else cards.firstOrNull { card ->

                !card.isArchived && (

                    card.id == tx.matchedCardId ||

                    (!tx.cardSuffix.isNullOrBlank() && (card.lastFourDigits == tx.cardSuffix || card.lastFourDigits?.endsWith(tx.cardSuffix) == true) &&

                        (tx.bankName.isNullOrBlank() || com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, tx.bankName))) ||

                    (tx.cardSuffix.isNullOrBlank() && !tx.bankName.isNullOrBlank() &&

                        com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, tx.bankName) &&

                        cards.count { !it.isArchived && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(it.bankName, tx.bankName) } == 1) ||

                    (tx.cardSuffix.isNullOrBlank() &&

                        (rawLower.contains("slice credit card") || rawLower.contains("slice card") || (rawLower.contains("slice") && rawLower.contains("card account"))) &&

                        card.bankName.equals("slice", ignoreCase = true) &&

                        cards.count { !it.isArchived && it.bankName.equals("slice", ignoreCase = true) } == 1)

                )

            }



            val matchedBankRecord = if (isExplicitCardAccountType) null else financialRecords.firstOrNull { rec ->

                rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&

                !rec.isArchived &&

                (

                    rec.id == tx.matchedCardId ||

                    ((!tx.cardSuffix.isNullOrBlank() && (rec.accountNumberMasked?.endsWith(tx.cardSuffix) == true || rec.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == tx.cardSuffix)) &&

                        (tx.bankName.isNullOrBlank() || com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, tx.bankName))) ||

                    (tx.cardSuffix.isNullOrBlank() && !tx.bankName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, tx.bankName) &&

                        financialRecords.count { !it.isArchived && it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(it.institutionOrIssuer, tx.bankName) } == 1)

                )

            }



            val isExplicitCreditCard = !isDebitCard && (
                    cardMatch != null ||
                    cards.any { it.id == tx.matchedCardId } ||
                    rawLower.contains("credit card") ||
                    rawLower.contains("credit limit") ||
                    rawLower.contains("sbi card") ||
                    rawLower.contains("onecard") ||
                    rawLower.contains("amex") ||
                    rawLower.contains("swiped") ||
                    rawLower.contains("avl lmt") ||
                    rawLower.contains("available limit") ||
                    rawLower.contains("slice cc") ||
                    rawLower.contains("slice credit card") ||
                    (rawLower.contains("block ") && rawLower.contains("card")) ||
                    rawLower.contains("card ending") ||
                    rawLower.contains("on your card") ||
                    rawLower.contains("bank card xx") ||
                    rawLower.contains("card xx") ||
                    rawLower.contains("card no")
            )

            val isExplicitBankAccount = isDebitCard ||

                    matchedBankRecord != null ||

                    financialRecords.any { it.id == tx.matchedCardId } ||

                    rawLower.contains("payments bank") ||

                    rawLower.contains("airtel payments bank") ||

                    rawLower.contains("airbnk") ||

                    rawLower.contains("bank a/c") ||

                    rawLower.contains("savings") ||

                    rawLower.contains("current a/c") ||

                    rawLower.contains("sb a/c") ||

                    rawLower.contains("ca a/c") ||

                    rawLower.contains("boi -") ||

                    rawLower.contains("bank of india") ||

                    (rawLower.contains("debited") && (rawLower.contains("a/c") || rawLower.contains("ac") || rawLower.contains("acc") || rawLower.contains("account"))) ||

                    (tx.bankName?.contains("payments bank", ignoreCase = true) == true) ||

                    (tx.bankName?.contains("airtel", ignoreCase = true) == true) ||

                    (tx.bankName?.contains("bank of india", ignoreCase = true) == true) ||

                    (tx.bankName.equals("BOI", ignoreCase = true))



            val isCreditCardTx = when {

                tx.accountType == "BANK_ACCOUNT" -> false

                tx.accountType == "CREDIT_CARD" -> true

                isExplicitBankAccount && !isExplicitCreditCard -> false

                cards.any { it.id == tx.matchedCardId } || cardMatch != null -> true

                matchedBankRecord != null || financialRecords.any { it.id == tx.matchedCardId } -> false

                isExplicitCreditCard -> true

                else -> false

            }



            val isBankTx = when {

                tx.accountType == "CREDIT_CARD" -> false

                tx.accountType == "BANK_ACCOUNT" -> true

                cardMatch != null || cards.any { it.id == tx.matchedCardId } -> false

                matchedBankRecord != null || financialRecords.any { it.id == tx.matchedCardId } -> true

                isCreditCardTx -> false

                isExplicitBankAccount -> true

                rawLower.contains("a/c") || rawLower.contains("account") ||

                        Regex("(?i)\\b(ac|a/c|acc|account)\\b").containsMatchIn(rawLower) ||

                        rawLower.contains("upi") || rawLower.contains("imps") || rawLower.contains("neft") || rawLower.contains("rtgs") ||

                        rawLower.contains("atm cash") || rawLower.contains("salary") -> true

                else -> false

            }



            val isWalletTx = tx.accountType == "WALLET" || (!isCreditCardTx && !isBankTx && (

                    rawLower.contains("wallet") ||

                    rawLower.contains("paytm") ||

                    rawLower.contains("phonepe") ||

                    rawLower.contains("amazon pay")

            ))



            val isSavings = rawLower.contains("savings") || rawLower.contains("sb a/c") || rawLower.contains("sb account") ||

                    matchedBankRecord?.accountName?.contains("savings", ignoreCase = true) == true

            val isCurrent = rawLower.contains("current a/c") || rawLower.contains("ca a/c") || rawLower.contains("current account") ||

                    matchedBankRecord?.accountName?.contains("current", ignoreCase = true) == true



            val matchedWalletRecord = if (isWalletTx) {

                financialRecords.firstOrNull { rec ->

                    rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET &&

                    (!tx.bankName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, tx.bankName))

                }

            } else null



            val isMatched = !tx.matchedCardId.isNullOrBlank()



            // All genuine financial transactions belong in InboxCategory.TRANSACTIONS

            val inboxCategory = InboxCategory.TRANSACTIONS



            val inboxStatus = when (tx.status) {

                DetectedTransactionStatus.SAVED -> InboxStatus.CONFIRMED

                DetectedTransactionStatus.DISMISSED -> InboxStatus.DISMISSED

                DetectedTransactionStatus.PENDING -> {

                    when {

                        tx.isPotentialDuplicate -> InboxStatus.NEEDS_ATTENTION

                        tx.amountMinor >= 500000L && !isMatched -> InboxStatus.NEEDS_ATTENTION

                        isMatched -> InboxStatus.MATCHES

                        else -> InboxStatus.PENDING

                    }

                }

                DetectedTransactionStatus.DELETED -> continue

            }



            val bankAccountType = when {

                isDebitCard -> "Debit Card"

                isSavings -> "Savings Account"

                isCurrent -> "Current Account"

                else -> "Bank Account"

            }



            val subtitle = when {

                isCreditCardTx -> {

                    if (cardMatch != null) {

                        "${cardMatch.bankName} • ${cardMatch.nickname} •••• ${cardMatch.lastFourDigits}"

                    } else if (!tx.cardSuffix.isNullOrBlank()) {

                        "${tx.bankName ?: "Credit Card"} •••• ${tx.cardSuffix} (Card Not Identified)"

                    } else {

                        "${tx.bankName ?: "Credit Card"} (Card Not Identified)"

                    }

                }

                isBankTx -> {

                    val instName = matchedBankRecord?.institutionOrIssuer ?: tx.bankName ?: "Bank"

                    val suffixStr = tx.cardSuffix ?: matchedBankRecord?.accountNumberMasked?.replace(Regex("[^0-9]"), "")?.takeLast(4)

                    if (suffixStr != null) {

                        "$instName • $bankAccountType •••• $suffixStr"

                    } else {

                        "$instName • Bank Account Not Identified"

                    }

                }

                isWalletTx -> {

                    val walletName = matchedWalletRecord?.accountName ?: tx.bankName ?: "Digital Wallet"

                    "$walletName • Wallet"

                }

                else -> {

                    buildString {

                        append(tx.bankName ?: cardMatch?.bankName ?: "Banking Alert")

                        if (!tx.cardSuffix.isNullOrBlank()) {

                            append(" •••• ${tx.cardSuffix}")

                        }

                    }

                }

            }



            val isIncomeOrCredit = tx.transactionType.isIncomeOrCredit ||

                    rawLower.contains("credited") ||

                    rawLower.contains("refund") ||

                    rawLower.contains("cashback credited") ||

                    rawLower.contains("salary credited") ||

                    rawLower.contains("interest credited") ||

                    rawLower.contains("disbursed")



            val direction = if (isIncomeOrCredit) "Credit" else "Debit"

            val formattedAmount = CurrencyFormatter.format(tx.amountMinor, tx.currencyCode)



            val explanation = when (tx.transactionType) {

                TransactionType.PAYMENT -> "Credit card bill payment of $formattedAmount received. ($direction)"

                TransactionType.CASHBACK -> "Cashback reward of $formattedAmount received from ${tx.merchantName}. ($direction)"

                TransactionType.REFUND, TransactionType.REVERSAL -> "Refund / reversal of $formattedAmount credited back. ($direction)"

                TransactionType.EMI_INSTALLMENT -> "EMI conversion / monthly installment of $formattedAmount debited. ($direction)"

                TransactionType.ANNUAL_FEE, TransactionType.CARD_FEE -> "Card fee of $formattedAmount debited. ($direction)"

                TransactionType.INTEREST_CHARGE -> "Finance charge / interest of $formattedAmount debited. ($direction)"

                TransactionType.CASH_ADVANCE -> "ATM cash withdrawal of $formattedAmount. ($direction)"

                else -> if (isIncomeOrCredit) {

                    "Credit of $formattedAmount received from ${tx.merchantName}."

                } else {

                    "Transaction of $formattedAmount ($direction) at ${tx.merchantName}."

                }

            }



            val conflictDesc = if (tx.isPotentialDuplicate) {

                "Possible duplicate alert with similar amount or reference number."

            } else if (isCreditCardTx && cardMatch == null && !tx.cardSuffix.isNullOrBlank()) {

                "Card ending ${tx.cardSuffix} is not in your saved cards."

            } else if (isBankTx && matchedBankRecord == null && !tx.cardSuffix.isNullOrBlank()) {

                "Bank account ending ${tx.cardSuffix} is not linked to your portfolio."

            } else null



            result.add(

                UnifiedInboxItem(

                    id = tx.id,

                    category = inboxCategory,

                    status = inboxStatus,

                    title = tx.merchantName,

                    subtitle = subtitle,

                    institutionOrBank = tx.bankName ?: cardMatch?.bankName ?: matchedBankRecord?.institutionOrIssuer ?: "Banking Alert",

                    accountOrCardSuffix = tx.cardSuffix ?: cardMatch?.lastFourDigits ?: matchedBankRecord?.accountNumberMasked?.takeLast(4),

                    amountMinor = tx.amountMinor,

                    secondaryAmountMinor = null,

                    currencyCode = tx.currencyCode,

                    timestamp = tx.transactionDate,

                    sourceChannel = tx.originChannel,

                    explanation = explanation,

                    confidenceScore = tx.confidenceScore,

                    isNewDiscovery = false,

                    matchedRecordId = tx.matchedCardId ?: matchedBankRecord?.id ?: matchedWalletRecord?.id,

                    matchedRecordName = cardMatch?.nickname ?: tx.matchedCardName ?: matchedBankRecord?.accountName ?: matchedWalletRecord?.accountName,

                    conflictDescription = conflictDesc,

                    differenceSummary = null,

                    rawSnippet = tx.rawText,

                    itemType = "TRANSACTION",

                    transactionType = tx.transactionType,

                    suggestedCategoryName = categoryMap[tx.predictedCategory]?.name ?: tx.predictedCategory,

                    underlyingTx = tx,

                    eventClassification = tx.financialEventType?.classification ?: "Expense",

                    eventStatus = tx.eventStatus.name,

                    reviewStatus = when (tx.status) {

                        DetectedTransactionStatus.SAVED -> ReviewStatus.CONFIRMED

                        DetectedTransactionStatus.DISMISSED -> ReviewStatus.DISMISSED

                        else -> if (conflictDesc != null) ReviewStatus.NEEDS_ATTENTION else ReviewStatus.PENDING_REVIEW

                    },

                    reviewReason = conflictDesc,

                    isCreditCardTransaction = isCreditCardTx,

                    isBankAccountTransaction = isBankTx,

                    isAutoProcessed = (tx.status == DetectedTransactionStatus.SAVED)

                )

            )

        }



        // 2. Map Detected Accounts & Cards & Financial Records

        for (acc in detectedAccounts) {

            if (acc.status == DetectedAccountStatus.DELETED) continue



            val inboxCategory = when (acc.accountType) {

                DetectedAccountType.CREDIT_CARD -> InboxCategory.CREDIT_CARDS

                DetectedAccountType.BANK_ACCOUNT -> InboxCategory.BANK_ACCOUNTS

                DetectedAccountType.WALLET -> InboxCategory.WALLETS

                DetectedAccountType.FIXED_DEPOSIT -> InboxCategory.DEPOSITS_SCHEMES

                DetectedAccountType.INVESTMENT -> InboxCategory.INVESTMENTS_GOLD

                DetectedAccountType.LOAN, DetectedAccountType.INSURANCE -> InboxCategory.LOANS_INSURANCE

                DetectedAccountType.OTHER_ASSET -> InboxCategory.OTHER_ASSETS

            }



            val inboxStatus = when (acc.status) {

                DetectedAccountStatus.CONFIRMED -> InboxStatus.CONFIRMED

                DetectedAccountStatus.DISMISSED -> InboxStatus.DISMISSED

                DetectedAccountStatus.CONFLICT -> InboxStatus.NEEDS_ATTENTION

                DetectedAccountStatus.EXISTING_MATCH -> InboxStatus.MATCHES

                DetectedAccountStatus.NEW_DETECTED -> InboxStatus.PENDING

                DetectedAccountStatus.DELETED -> continue

            }



            val title = acc.suggestedNickname

            val subtitle = "${acc.bankName} •••• ${acc.accountOrCardSuffix}"

            val primaryAmount = if (acc.accountType == DetectedAccountType.CREDIT_CARD) {

                acc.creditLimitMinor ?: acc.currentBalanceMinor

            } else {

                acc.currentBalanceMinor ?: acc.creditLimitMinor

            }



            val explanation = when (acc.accountType) {

                DetectedAccountType.CREDIT_CARD -> {

                    if (acc.status == DetectedAccountStatus.NEW_DETECTED) {

                        val limitStr = if (acc.creditLimitMinor != null && acc.creditLimitMinor > 0) {

                            " with ${CurrencyFormatter.format(acc.creditLimitMinor, "INR")} credit limit"

                        } else ""

                        "New credit card discovered$limitStr. Review to add to your card portfolio."

                    } else if (acc.status == DetectedAccountStatus.CONFLICT) {

                        acc.conflictDescription ?: "Card information conflict detected. Review to update."

                    } else {

                        "Matches your active card ${acc.suggestedNickname}."

                    }

                }

                DetectedAccountType.BANK_ACCOUNT -> {

                    val balStr = if (acc.currentBalanceMinor != null) {

                        " (Balance: ${CurrencyFormatter.format(acc.currentBalanceMinor, "INR")})"

                    } else ""

                    "Bank account detected$balStr. Review to add to your net worth."

                }

                DetectedAccountType.WALLET -> {

                    val balStr = if (acc.currentBalanceMinor != null) {

                        " with balance ${CurrencyFormatter.format(acc.currentBalanceMinor, "INR")}"

                    } else ""

                    "Digital wallet detected$balStr. Confirm to link."

                }

                DetectedAccountType.FIXED_DEPOSIT -> "Fixed deposit or government scheme discovered. Confirm to track."

                DetectedAccountType.INVESTMENT -> "Investment holding detected from alert. Confirm to add to portfolio."

                DetectedAccountType.LOAN -> "Active loan or liability detected. Confirm to track repayments."

                DetectedAccountType.INSURANCE -> "Insurance policy detected. Confirm to track policy details."

                else -> "Financial account detected. Confirm to add."

            }



            result.add(

                UnifiedInboxItem(

                    id = acc.id,

                    category = inboxCategory,

                    status = inboxStatus,

                    title = title,

                    subtitle = subtitle,

                    institutionOrBank = acc.bankName,

                    accountOrCardSuffix = acc.accountOrCardSuffix,

                    amountMinor = primaryAmount,

                    secondaryAmountMinor = acc.availableLimitMinor,

                    currencyCode = "INR",

                    timestamp = acc.detectedTimestamp,

                    sourceChannel = acc.sourceChannel,

                    explanation = explanation,

                    confidenceScore = 0.90f,

                    isNewDiscovery = acc.status == DetectedAccountStatus.NEW_DETECTED,

                    matchedRecordId = acc.matchedExistingCardId,

                    matchedRecordName = if (acc.status == DetectedAccountStatus.EXISTING_MATCH || acc.status == DetectedAccountStatus.CONFLICT) acc.suggestedNickname else null,

                    conflictDescription = acc.conflictDescription,

                    differenceSummary = if (acc.status == DetectedAccountStatus.CONFLICT) acc.conflictDescription else null,

                    rawSnippet = acc.sampleSnippet,

                    itemType = when (acc.accountType) {

                        DetectedAccountType.CREDIT_CARD -> "CREDIT_CARD"

                        DetectedAccountType.BANK_ACCOUNT -> "BANK_ACCOUNT"

                        else -> "FINANCIAL_RECORD"

                    },

                    transactionType = null,

                    suggestedCategoryName = null,

                    underlyingAccount = acc

                )

            )

        }



        // 3. Map Detected Statements

        for (stmt in detectedStatements) {

            val matchedCard = com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine.findMatchingCard(stmt, cards)



            val dueFormatted = if (stmt.paymentDueDate > 0) {

                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(stmt.paymentDueDate))

            } else "N/A"



            val closingBalStr = CurrencyFormatter.format(stmt.statementClosingBalanceMinor, "INR")

            val minDueStr = CurrencyFormatter.format(stmt.minimumAmountDueMinor, "INR")



            result.add(

                UnifiedInboxItem(

                    id = stmt.id,

                    category = InboxCategory.CREDIT_CARDS,

                    status = if (matchedCard != null) InboxStatus.MATCHES else InboxStatus.PENDING,

                    title = if (matchedCard != null) {

                        "${matchedCard.nickname} Statement"

                    } else if (!stmt.bankName.isNullOrBlank()) {

                        "${stmt.bankName} Statement (Unassigned)"

                    } else {

                        "Credit Card Statement (Unassigned)"

                    },

                    subtitle = if (matchedCard != null) {

                        "${matchedCard.bankName} •••• ${stmt.cardSuffix ?: matchedCard.lastFourDigits ?: ""}"

                    } else {

                        "Due: $dueFormatted • Amount: $closingBalStr"

                    },

                    institutionOrBank = matchedCard?.bankName ?: stmt.bankName ?: "Bank",

                    accountOrCardSuffix = stmt.cardSuffix ?: matchedCard?.lastFourDigits,

                    amountMinor = stmt.statementClosingBalanceMinor,

                    secondaryAmountMinor = stmt.minimumAmountDueMinor,

                    currencyCode = "INR",

                    timestamp = stmt.statementDate,

                    sourceChannel = "Statement Import",

                    explanation = if (matchedCard != null) {

                        "Statement generated: Total Due $closingBalStr, Min Due $minDueStr, Due by $dueFormatted."

                    } else {

                        "Statement generated: Total Due $closingBalStr, Min Due $minDueStr, Due by $dueFormatted. Card association required."

                    },

                    confidenceScore = when (stmt.confidence) {

                        com.creditcardmanager.app.domain.detection.StatementConfidenceLevel.HIGH -> 0.95f

                        com.creditcardmanager.app.domain.detection.StatementConfidenceLevel.MEDIUM -> 0.75f

                        com.creditcardmanager.app.domain.detection.StatementConfidenceLevel.LOW -> 0.50f

                    },

                    isNewDiscovery = false,

                    matchedRecordId = matchedCard?.id,

                    matchedRecordName = matchedCard?.nickname,

                    conflictDescription = null,

                    differenceSummary = null,

                    rawSnippet = stmt.rawText,

                    itemType = "STATEMENT",

                    transactionType = null,

                    suggestedCategoryName = "Bill Statement",

                    underlyingStatement = stmt

                )

            )

        }



        // Sort: Active items first (Needs Attention -> Matches -> Pending), then newest to oldest

        return result.sortedWith(

            compareBy(

                { it.status == InboxStatus.DISMISSED },

                { it.status == InboxStatus.CONFIRMED },

                { it.status != InboxStatus.NEEDS_ATTENTION },

                { it.status != InboxStatus.MATCHES },

                { -it.timestamp }

            )

        )

    }



    /**

     * Calculates real-time metric counts for the Inbox Summary Strip.

     */

    fun calculateSummary(items: List<UnifiedInboxItem>): InboxSummary {

        var pending = 0

        var matches = 0

        var needsAttention = 0

        var confirmed = 0

        var dismissed = 0



        for (item in items) {

            when (item.status) {

                InboxStatus.PENDING -> pending++

                InboxStatus.MATCHES -> matches++

                InboxStatus.NEEDS_ATTENTION -> needsAttention++

                InboxStatus.CONFIRMED -> confirmed++

                InboxStatus.DISMISSED -> dismissed++

            }

        }



        return InboxSummary(

            pendingReviewCount = pending,

            potentialMatchesCount = matches,

            needsAttentionCount = needsAttention,

            confirmedCount = confirmed,

            dismissedCount = dismissed,

            totalActiveReview = pending + matches + needsAttention

        )

    }



    /**

     * Calculates real-time metric counts per category.

     * Category totals are accurate and independent of review-status.

     */

    fun calculateCategoryCounts(

        items: List<UnifiedInboxItem>,

        statusFilter: InboxStatus? = null

    ): Map<InboxCategory, Int> {

        val eligibleItems = if (statusFilter != null) {

            items.filter { it.status == statusFilter }

        } else {

            items

        }



        val counts = mutableMapOf<InboxCategory, Int>()

        counts[InboxCategory.ALL] = eligibleItems.size

        for (cat in InboxCategory.entries) {

            if (cat == InboxCategory.ALL) continue

            if (cat == InboxCategory.PERSONAL_FINANCE) {

                counts[cat] = eligibleItems.count {

                    it.category == InboxCategory.PERSONAL_FINANCE ||

                            it.category == InboxCategory.WALLETS ||

                            it.category == InboxCategory.DEPOSITS_SCHEMES ||

                            it.category == InboxCategory.INVESTMENTS_GOLD ||

                            it.category == InboxCategory.LOANS_INSURANCE ||

                            it.category == InboxCategory.OTHER_ASSETS

                }

            } else {

                counts[cat] = eligibleItems.count { it.category == cat }

            }

        }

        return counts

    }



    /**

     * Filters items based on selected category, status, and optional search query.

     */

    fun filterItems(

        items: List<UnifiedInboxItem>,

        categoryFilter: InboxCategory,

        statusFilter: InboxStatus,

        searchQuery: String = ""

    ): List<UnifiedInboxItem> {

        val query = searchQuery.trim().lowercase()



        return items.filter { item ->

            // Category check

            val matchesCategory = (categoryFilter == InboxCategory.ALL) ||

                    (item.category == categoryFilter) ||

                    (categoryFilter == InboxCategory.PERSONAL_FINANCE &&

                            (item.category == InboxCategory.WALLETS ||

                             item.category == InboxCategory.DEPOSITS_SCHEMES ||

                             item.category == InboxCategory.INVESTMENTS_GOLD ||

                             item.category == InboxCategory.LOANS_INSURANCE ||

                             item.category == InboxCategory.OTHER_ASSETS ||

                             item.category == InboxCategory.PERSONAL_FINANCE))



            // Status check

            val matchesStatus = when (statusFilter) {

                InboxStatus.PENDING -> item.status == InboxStatus.PENDING

                InboxStatus.MATCHES -> item.status == InboxStatus.MATCHES

                InboxStatus.NEEDS_ATTENTION -> item.status == InboxStatus.NEEDS_ATTENTION

                InboxStatus.CONFIRMED -> item.status == InboxStatus.CONFIRMED

                InboxStatus.DISMISSED -> item.status == InboxStatus.DISMISSED

            }



            // Search query check

            val matchesQuery = if (query.isBlank()) {

                true

            } else {

                item.title.lowercase().contains(query) ||

                        item.subtitle.lowercase().contains(query) ||

                        item.institutionOrBank.lowercase().contains(query) ||

                        (item.accountOrCardSuffix?.contains(query) == true) ||

                        (item.amountMinor != null && (item.amountMinor / 100).toString().contains(query)) ||

                        item.explanation.lowercase().contains(query)

            }



            matchesCategory && matchesStatus && matchesQuery

        }

    }



    /**

     * Dedicated transaction-only builder for the Review Center.

     * Strictly filters for Credit Card and Bank Account transactions based on the user's detection preferences.

     * Excludes all non-transaction account discovery records.

     */

    fun buildReviewTransactionItems(

        pendingTransactions: List<DetectedTransaction>,

        savedTransactions: List<DetectedTransaction>,

        dismissedTransactions: List<DetectedTransaction>,

        cards: List<CreditCard>,

        financialRecords: List<FinancialRecord>,

        categories: List<Category>,

        detectionMode: TransactionDetectionMode = TransactionDetectionMode.BOTH,

        isCreditCardEnabled: Boolean = true,

        isBankAccountEnabled: Boolean = true

    ): List<UnifiedInboxItem> {

        val result = mutableListOf<UnifiedInboxItem>()

        val categoryMap = categories.associateBy { it.id }

        val allTxList = pendingTransactions + savedTransactions + dismissedTransactions



        val effectiveCreditCardEnabled = when (detectionMode) {

            TransactionDetectionMode.CREDIT_CARDS_ONLY -> true

            TransactionDetectionMode.BANK_ACCOUNTS_ONLY -> false

            TransactionDetectionMode.BOTH -> isCreditCardEnabled

        }

        val effectiveBankAccountEnabled = when (detectionMode) {

            TransactionDetectionMode.CREDIT_CARDS_ONLY -> false

            TransactionDetectionMode.BANK_ACCOUNTS_ONLY -> true

            TransactionDetectionMode.BOTH -> isBankAccountEnabled

        }



        for (tx in allTxList) {

            if (tx.status == DetectedTransactionStatus.DELETED) continue



            val rawLower = tx.rawText.lowercase(Locale.ROOT)



            val isDebitCard = rawLower.contains("debit card") ||

                    rawLower.contains("dc ending") ||

                    rawLower.contains("debit-card") ||

                    rawLower.contains("debit card ending")



            val isExplicitCardAccountType = tx.accountType == "CREDIT_CARD"

            val isExplicitBankAccountType = tx.accountType == "BANK_ACCOUNT"



            val isDepositAlert = com.creditcardmanager.app.domain.detection.AccountDetectionEngine.isDepositAlert(rawLower)

            if (isDepositAlert && !isExplicitCardAccountType && !isExplicitBankAccountType && !rawLower.contains("credit card")) {

                continue // Dedicated review center is strictly for CC & Bank transactions

            }



            // Confident credit card matching

            val cardMatch = if (isExplicitBankAccountType) null else cards.firstOrNull { card ->

                !card.isArchived && (

                    card.id == tx.matchedCardId ||

                    (!tx.cardSuffix.isNullOrBlank() && (card.lastFourDigits == tx.cardSuffix || card.lastFourDigits?.endsWith(tx.cardSuffix) == true) &&

                        (tx.bankName.isNullOrBlank() || com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, tx.bankName))) ||

                    (tx.cardSuffix.isNullOrBlank() && !tx.bankName.isNullOrBlank() &&

                        com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, tx.bankName) &&

                        cards.count { !it.isArchived && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(it.bankName, tx.bankName) } == 1) ||

                    (tx.cardSuffix.isNullOrBlank() &&

                        (rawLower.contains("slice credit card") || rawLower.contains("slice card") || (rawLower.contains("slice") && rawLower.contains("card account"))) &&

                        card.bankName.equals("slice", ignoreCase = true) &&

                        cards.count { !it.isArchived && it.bankName.equals("slice", ignoreCase = true) } == 1)

                )

            }



            // Confident bank account matching

            val matchedBankRecord = if (isExplicitCardAccountType) null else financialRecords.firstOrNull { rec ->

                rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&

                !rec.isArchived &&

                (

                    rec.id == tx.matchedCardId ||

                    ((!tx.cardSuffix.isNullOrBlank() && (rec.accountNumberMasked?.endsWith(tx.cardSuffix) == true || rec.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == tx.cardSuffix)) &&

                        (tx.bankName.isNullOrBlank() || com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, tx.bankName))) ||

                    (tx.cardSuffix.isNullOrBlank() && !tx.bankName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, tx.bankName) &&

                        financialRecords.count { !it.isArchived && it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(it.institutionOrIssuer, tx.bankName) } == 1)

                )

            }



            val isExplicitCreditCard = !isDebitCard && (
                    cardMatch != null ||
                    cards.any { it.id == tx.matchedCardId } ||
                    rawLower.contains("credit card") ||
                    rawLower.contains("credit limit") ||
                    rawLower.contains("sbi card") ||
                    rawLower.contains("onecard") ||
                    rawLower.contains("amex") ||
                    rawLower.contains("swiped") ||
                    rawLower.contains("avl lmt") ||
                    rawLower.contains("available limit") ||
                    rawLower.contains("slice cc") ||
                    rawLower.contains("slice credit card") ||
                    (rawLower.contains("block ") && rawLower.contains("card")) ||
                    rawLower.contains("card ending") ||
                    rawLower.contains("on your card") ||
                    rawLower.contains("bank card xx") ||
                    rawLower.contains("card xx") ||
                    rawLower.contains("card no")
            )

            val isExplicitBankAccount = isDebitCard ||

                    matchedBankRecord != null ||

                    financialRecords.any { it.id == tx.matchedCardId } ||

                    rawLower.contains("payments bank") ||

                    rawLower.contains("airtel payments bank") ||

                    rawLower.contains("airbnk") ||

                    rawLower.contains("bank a/c") ||

                    rawLower.contains("savings") ||

                    rawLower.contains("current a/c") ||

                    rawLower.contains("sb a/c") ||

                    rawLower.contains("ca a/c") ||

                    rawLower.contains("boi -") ||

                    rawLower.contains("bank of india") ||

                    (rawLower.contains("debited") && (rawLower.contains("a/c") || rawLower.contains("ac") || rawLower.contains("acc") || rawLower.contains("account"))) ||

                    (tx.bankName?.contains("payments bank", ignoreCase = true) == true) ||

                    (tx.bankName?.contains("airtel", ignoreCase = true) == true) ||

                    (tx.bankName?.contains("bank of india", ignoreCase = true) == true) ||

                    (tx.bankName.equals("BOI", ignoreCase = true))



            val isCreditCardTx = when {

                tx.accountType == "BANK_ACCOUNT" -> false

                tx.accountType == "CREDIT_CARD" -> true

                isExplicitBankAccount && !isExplicitCreditCard -> false

                cards.any { it.id == tx.matchedCardId } || cardMatch != null -> true

                matchedBankRecord != null || financialRecords.any { it.id == tx.matchedCardId } -> false

                isExplicitCreditCard -> true

                else -> false

            }



            val isBankTx = when {

                tx.accountType == "CREDIT_CARD" -> false

                tx.accountType == "BANK_ACCOUNT" -> true

                cardMatch != null || cards.any { it.id == tx.matchedCardId } -> false

                matchedBankRecord != null || financialRecords.any { it.id == tx.matchedCardId } -> true

                isCreditCardTx -> false

                isExplicitBankAccount -> true

                rawLower.contains("a/c") || rawLower.contains("account") ||

                        Regex("(?i)\\b(ac|a/c|acc|account)\\b").containsMatchIn(rawLower) ||

                        rawLower.contains("upi") || rawLower.contains("imps") || rawLower.contains("neft") || rawLower.contains("rtgs") ||

                        rawLower.contains("atm cash") || rawLower.contains("salary") -> true

                else -> false

            }



            val isUncertainTx = !isCreditCardTx && !isBankTx



            // Enforce user's detection preference filter:

            if (isCreditCardTx && !effectiveCreditCardEnabled) continue

            if (isBankTx && !effectiveBankAccountEnabled) continue

            if (isUncertainTx && !(effectiveCreditCardEnabled || effectiveBankAccountEnabled)) continue



            // Determine ReviewStatus

            val isAutoSaved = tx.status == DetectedTransactionStatus.SAVED

            val isDismissed = tx.status == DetectedTransactionStatus.DISMISSED



            val hasAccountMatch = (isCreditCardTx && cardMatch != null) || (isBankTx && matchedBankRecord != null)

            val isAccountUncertain = !hasAccountMatch || isUncertainTx

            val effectiveConfidence = if (hasAccountMatch) maxOf(tx.confidenceScore, 0.85f) else tx.confidenceScore



            val reviewStatus = when {

                isDismissed -> ReviewStatus.DISMISSED

                isAutoSaved -> ReviewStatus.CONFIRMED

                isAccountUncertain -> ReviewStatus.NEEDS_ATTENTION

                tx.isPotentialDuplicate -> ReviewStatus.NEEDS_ATTENTION

                effectiveConfidence < 0.70f -> ReviewStatus.NEEDS_ATTENTION

                tx.eventStatus == FinancialEventStatus.FAILED -> ReviewStatus.NEEDS_ATTENTION

                tx.eventStatus == FinancialEventStatus.PENDING -> ReviewStatus.NEEDS_ATTENTION

                else -> ReviewStatus.PENDING_REVIEW

            }



            // Formulate concise reviewReason

            val reviewReason = when {

                isUncertainTx -> "Account could not be identified confidently from the alert"

                isCreditCardTx && cardMatch == null && !tx.cardSuffix.isNullOrBlank() -> "Credit card ending •••• ${tx.cardSuffix} is not identified or not saved"

                isCreditCardTx && cardMatch == null -> "Credit card could not be identified confidently from the alert"

                isBankTx && matchedBankRecord == null && !tx.cardSuffix.isNullOrBlank() -> "Bank account ending •••• ${tx.cardSuffix} is not identified or not saved"

                isBankTx && matchedBankRecord == null -> "Bank account could not be identified confidently from the alert"

                tx.isPotentialDuplicate -> "Possible duplicate transaction requiring confirmation"

                tx.confidenceScore < 0.70f -> "Transaction details or merchant uncertain"

                tx.merchantName.isBlank() || tx.merchantName.equals("Unknown", ignoreCase = true) -> "Merchant identification uncertain"

                tx.predictedCategory.isBlank() || tx.predictedCategory.equals("Uncategorized", ignoreCase = true) -> "Category ambiguous"

                tx.eventStatus == FinancialEventStatus.FAILED -> "Transaction failed at source; verify status"

                tx.eventStatus == FinancialEventStatus.PENDING -> "Pending authorization"

                else -> "Ready to confirm and save"

            }



            // Direction & Explanation

            val isBillPayment = tx.transactionType == TransactionType.PAYMENT || tx.financialEventType == FinancialEventType.CARD_REPAYMENT

            val isRefund = tx.transactionType == TransactionType.REFUND || tx.transactionType == TransactionType.REVERSAL || tx.financialEventType == FinancialEventType.REFUND || tx.financialEventType == FinancialEventType.REVERSAL

            val isIncomeOrCredit = isBillPayment || isRefund || tx.transactionType.isIncomeOrCredit ||

                    tx.financialEventType == FinancialEventType.BANK_CREDIT ||

                    rawLower.contains("credited") ||

                    rawLower.contains("salary credited") ||

                    rawLower.contains("interest credited")



            val direction = if (isIncomeOrCredit) "Credit" else "Debit"

            val formattedAmount = CurrencyFormatter.format(tx.amountMinor, tx.currencyCode)



            val explanation = when {

                isBillPayment -> "Credit card bill payment of $formattedAmount received. (Settlement of card liability, not spending)"

                isRefund -> "Refund / reversal of $formattedAmount credited back."

                tx.transactionType == TransactionType.EMI_INSTALLMENT -> "EMI conversion / monthly installment of $formattedAmount debited."

                tx.transactionType == TransactionType.ANNUAL_FEE || tx.transactionType == TransactionType.CARD_FEE -> "Card fee of $formattedAmount debited."

                tx.transactionType == TransactionType.INTEREST_CHARGE -> "Finance charge / interest of $formattedAmount debited."

                rawLower.contains("salary") -> "Salary credit of $formattedAmount received."

                rawLower.contains("interest") -> "Interest credit of $formattedAmount received."

                isCreditCardTx -> if (isIncomeOrCredit) "Card credit of $formattedAmount." else "Card purchase of $formattedAmount at ${tx.merchantName}."

                isBankTx -> if (isIncomeOrCredit) "Bank credit of $formattedAmount from ${tx.merchantName}." else "Bank debit of $formattedAmount at ${tx.merchantName}."

                else -> if (isIncomeOrCredit) "Credit of $formattedAmount." else "Debit of $formattedAmount."

            }



            val subtitle = when {

                isCreditCardTx -> {

                    if (cardMatch != null) {

                        "${cardMatch.bankName} Credit Card •••• ${cardMatch.lastFourDigits}"

                    } else if (!tx.cardSuffix.isNullOrBlank()) {

                        "${tx.bankName ?: "Credit Card"} •••• ${tx.cardSuffix} (Unlinked)"

                    } else {

                        "${tx.bankName ?: "Credit Card"} (Card Not Identified)"

                    }

                }

                isBankTx -> {

                    val instName = matchedBankRecord?.institutionOrIssuer ?: tx.bankName ?: "Bank"

                    val suffixStr = matchedBankRecord?.accountNumberMasked?.replace(Regex("[^0-9]"), "")?.takeLast(4) ?: tx.cardSuffix

                    if (matchedBankRecord != null) {

                        "$instName Bank Account •••• ${suffixStr ?: ""}".trimEnd()

                    } else if (suffixStr != null) {

                        "$instName Bank Account •••• $suffixStr (Unlinked)"

                    } else {

                        "$instName Bank Account (Account Not Identified)"

                    }

                }

                else -> if (!tx.cardSuffix.isNullOrBlank()) "${tx.bankName ?: "Financial Alert"} •••• ${tx.cardSuffix}" else "${tx.bankName ?: "Financial Alert"} (Account Not Identified)"

            }



            val matchedId = if (isCreditCardTx) cardMatch?.id ?: tx.matchedCardId else matchedBankRecord?.id ?: tx.matchedCardId

            val matchedName = if (isCreditCardTx) {

                cardMatch?.let { "${it.bankName} Credit Card •••• ${it.lastFourDigits}" } ?: tx.matchedCardName

            } else {

                matchedBankRecord?.let { "${it.institutionOrIssuer} Bank Account •••• ${it.accountNumberMasked?.takeLast(4)}" } ?: tx.matchedCardName

            }



            result.add(

                UnifiedInboxItem(

                    id = tx.id,

                    category = InboxCategory.TRANSACTIONS,

                    status = when (reviewStatus) {

                        ReviewStatus.NEEDS_ATTENTION -> InboxStatus.NEEDS_ATTENTION

                        ReviewStatus.PENDING_REVIEW, ReviewStatus.NEEDS_REVIEW -> InboxStatus.PENDING

                        ReviewStatus.CONFIRMED, ReviewStatus.AUTO_PROCESSED -> InboxStatus.CONFIRMED

                        ReviewStatus.DISMISSED -> InboxStatus.DISMISSED

                    },

                    title = tx.merchantName,

                    subtitle = subtitle,

                    institutionOrBank = tx.bankName ?: cardMatch?.bankName ?: matchedBankRecord?.institutionOrIssuer ?: "Bank",

                    accountOrCardSuffix = tx.cardSuffix ?: cardMatch?.lastFourDigits ?: matchedBankRecord?.accountNumberMasked?.takeLast(4),

                    amountMinor = tx.amountMinor,

                    secondaryAmountMinor = null,

                    currencyCode = tx.currencyCode,

                    timestamp = tx.transactionDate,

                    sourceChannel = tx.originChannel,

                    explanation = explanation,

                    confidenceScore = tx.confidenceScore,

                    isNewDiscovery = false,

                    matchedRecordId = matchedId,

                    matchedRecordName = matchedName,

                    conflictDescription = if (reviewStatus == ReviewStatus.NEEDS_ATTENTION) reviewReason else null,

                    differenceSummary = null,

                    rawSnippet = tx.rawText,

                    itemType = "TRANSACTION",

                    transactionType = tx.transactionType,

                    suggestedCategoryName = categoryMap[tx.predictedCategory]?.name ?: tx.predictedCategory,

                    underlyingTx = tx,

                    eventClassification = tx.financialEventType?.classification ?: (if (isBillPayment) "Payment" else "Expense"),

                    eventStatus = tx.eventStatus.name,

                    reviewStatus = reviewStatus,

                    reviewReason = reviewReason,

                    isCreditCardTransaction = isCreditCardTx,

                    isBankAccountTransaction = isBankTx,

                    isAutoProcessed = isAutoSaved

                )

            )

        }



        // Sort descending by transaction date

        return result.sortedByDescending { it.timestamp }

    }



    /**

     * Calculates the ReviewSummary with accurate counts across Credit Cards and Bank Accounts.

     */

    fun calculateReviewSummary(items: List<UnifiedInboxItem>): ReviewSummary {

        val pendingReview = items.count { it.reviewStatus == ReviewStatus.PENDING_REVIEW || it.reviewStatus == ReviewStatus.NEEDS_REVIEW }

        val needsAttention = items.count { it.reviewStatus == ReviewStatus.NEEDS_ATTENTION }

        val confirmed = items.count { it.reviewStatus == ReviewStatus.CONFIRMED || it.reviewStatus == ReviewStatus.AUTO_PROCESSED }

        val dismissed = items.count { it.reviewStatus == ReviewStatus.DISMISSED }



        val ccPending = items.count { it.isCreditCardTransaction && (it.reviewStatus == ReviewStatus.PENDING_REVIEW || it.reviewStatus == ReviewStatus.NEEDS_REVIEW) }

        val ccAttention = items.count { it.isCreditCardTransaction && it.reviewStatus == ReviewStatus.NEEDS_ATTENTION }

        val ccConfirmed = items.count { it.isCreditCardTransaction && (it.reviewStatus == ReviewStatus.CONFIRMED || it.reviewStatus == ReviewStatus.AUTO_PROCESSED) }



        val bankPending = items.count { it.isBankAccountTransaction && (it.reviewStatus == ReviewStatus.PENDING_REVIEW || it.reviewStatus == ReviewStatus.NEEDS_REVIEW) }

        val bankAttention = items.count { it.isBankAccountTransaction && it.reviewStatus == ReviewStatus.NEEDS_ATTENTION }

        val bankConfirmed = items.count { it.isBankAccountTransaction && (it.reviewStatus == ReviewStatus.CONFIRMED || it.reviewStatus == ReviewStatus.AUTO_PROCESSED) }



        return ReviewSummary(

            pendingReviewCount = pendingReview,

            needsAttentionCount = needsAttention,

            confirmedCount = confirmed,

            dismissedCount = dismissed,

            totalCount = items.size,

            ccPendingCount = ccPending,

            ccNeedsAttentionCount = ccNeedsAttentionCount(ccAttention),

            ccConfirmedCount = ccConfirmed,

            bankPendingCount = bankPending,

            bankNeedsAttentionCount = bankAttention,

            bankConfirmedCount = bankConfirmed

        )

    }



    private fun ccNeedsAttentionCount(count: Int): Int = count



    /**

     * Filters review items by the 2 primary category tabs (Credit Cards, Bank Accounts),

     * the 3 primary status filters (Pending Review, Needs Attention, Confirmed), and search query.

     */

    fun filterReviewItems(

        items: List<UnifiedInboxItem>,

        categoryTab: ReviewCategoryTab,

        statusFilter: ReviewStatusFilter,

        searchQuery: String = ""

    ): List<UnifiedInboxItem> {

        val query = searchQuery.trim().lowercase(Locale.ROOT)

        return items.filter { item ->

            val matchesCategory = when (categoryTab) {

                ReviewCategoryTab.CREDIT_CARD_TRANSACTIONS -> item.isCreditCardTransaction

                ReviewCategoryTab.BANK_ACCOUNT_TRANSACTIONS -> item.isBankAccountTransaction

            }



            val matchesStatus = when (statusFilter) {

                ReviewStatusFilter.PENDING_REVIEW -> item.reviewStatus == ReviewStatus.PENDING_REVIEW || item.reviewStatus == ReviewStatus.NEEDS_REVIEW

                ReviewStatusFilter.NEEDS_ATTENTION -> item.reviewStatus == ReviewStatus.NEEDS_ATTENTION

                ReviewStatusFilter.CONFIRMED -> item.reviewStatus == ReviewStatus.CONFIRMED || item.reviewStatus == ReviewStatus.AUTO_PROCESSED

            }



            val matchesQuery = if (query.isBlank()) {

                true

            } else {

                item.title.lowercase(Locale.ROOT).contains(query) ||

                item.subtitle.lowercase(Locale.ROOT).contains(query) ||

                item.institutionOrBank.lowercase(Locale.ROOT).contains(query) ||

                (item.accountOrCardSuffix?.contains(query) == true) ||

                (item.amountMinor != null && (item.amountMinor / 100).toString().contains(query)) ||

                (item.reviewReason?.lowercase(Locale.ROOT)?.contains(query) == true) ||

                item.explanation.lowercase(Locale.ROOT).contains(query)

            }



            matchesCategory && matchesStatus && matchesQuery

        }

    }



    /**

     * Backward-compatible filter for legacy callers.

     */

    fun filterReviewItems(

        items: List<UnifiedInboxItem>,

        statusFilter: ReviewStatus,

        typeFilter: ReviewTypeFilter,

        searchQuery: String = ""

    ): List<UnifiedInboxItem> {

        val query = searchQuery.trim().lowercase(Locale.ROOT)

        return items.filter { item ->

            val matchesStatus = when (statusFilter) {

                ReviewStatus.NEEDS_REVIEW -> item.reviewStatus == ReviewStatus.NEEDS_REVIEW || item.reviewStatus == ReviewStatus.PENDING_REVIEW || item.reviewStatus == ReviewStatus.NEEDS_ATTENTION

                ReviewStatus.PENDING_REVIEW -> item.reviewStatus == ReviewStatus.PENDING_REVIEW || item.reviewStatus == ReviewStatus.NEEDS_REVIEW

                ReviewStatus.AUTO_PROCESSED, ReviewStatus.CONFIRMED -> item.reviewStatus == ReviewStatus.AUTO_PROCESSED || item.reviewStatus == ReviewStatus.CONFIRMED

                ReviewStatus.NEEDS_ATTENTION -> item.reviewStatus == ReviewStatus.NEEDS_ATTENTION

                ReviewStatus.DISMISSED -> item.reviewStatus == ReviewStatus.DISMISSED

            }



            val matchesType = when (typeFilter) {

                ReviewTypeFilter.ALL_ENABLED -> true

                ReviewTypeFilter.CREDIT_CARDS -> item.isCreditCardTransaction

                ReviewTypeFilter.BANK_ACCOUNTS -> item.isBankAccountTransaction

            }



            val matchesQuery = if (query.isBlank()) {

                true

            } else {

                item.title.lowercase(Locale.ROOT).contains(query) ||

                item.subtitle.lowercase(Locale.ROOT).contains(query) ||

                item.institutionOrBank.lowercase(Locale.ROOT).contains(query) ||

                (item.accountOrCardSuffix?.contains(query) == true) ||

                (item.amountMinor != null && (item.amountMinor / 100).toString().contains(query)) ||

                (item.reviewReason?.lowercase(Locale.ROOT)?.contains(query) == true) ||

                item.explanation.lowercase(Locale.ROOT).contains(query)

            }



            matchesStatus && matchesType && matchesQuery

        }

    }

}

