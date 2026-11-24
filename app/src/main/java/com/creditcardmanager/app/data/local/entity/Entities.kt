package com.creditcardmanager.app.data.local.entity



import androidx.room.Entity

import androidx.room.ForeignKey

import androidx.room.Index

import androidx.room.PrimaryKey

import com.creditcardmanager.app.domain.model.CardNetwork

import com.creditcardmanager.app.domain.model.Category

import com.creditcardmanager.app.domain.model.CreditCard

import com.creditcardmanager.app.domain.model.DueDateRuleType

import com.creditcardmanager.app.domain.model.Payment

import com.creditcardmanager.app.domain.model.PaymentMethod

import com.creditcardmanager.app.domain.model.PaymentStatus

import com.creditcardmanager.app.domain.model.Reconciliation

import com.creditcardmanager.app.domain.model.ReconciliationStatus

import com.creditcardmanager.app.domain.model.RecurringTransaction

import com.creditcardmanager.app.domain.model.RecurrenceFrequency

import com.creditcardmanager.app.domain.model.Statement

import com.creditcardmanager.app.domain.model.Transaction

import com.creditcardmanager.app.domain.model.TransactionType



@Entity(tableName = "credit_cards")

data class CreditCardEntity(

    @PrimaryKey val id: String,

    val nickname: String,

    val bankName: String,

    val network: CardNetwork,

    val cardType: String,

    val lastFourDigits: String?,

    val colorHex: String,

    val creditLimitMinor: Long,

    val statementDayOfMonth: Int,

    val dueDateRuleType: DueDateRuleType,

    val dueDateDaysAfterStatement: Int,

    val dueDayOfMonth: Int,

    val aprPercentage: Double,

    val annualFeeMinor: Long,

    val annualFeeBillingMonth: Int,

    val annualFeeWaiverTargetMinor: Long,

    val waiverEvaluationPeriodMonths: Int,

    val openingBalanceMinor: Long,

    val notes: String,

    val isArchived: Boolean,

    val currencyCode: String,

    val remindersEnabled: Boolean,

    val reminderDaysBeforeDue: List<Int>,

    val expiryMonth: Int? = null,

    val expiryYear: Int? = null,

    val cardholderName: String? = null,

    val createdAt: Long,

    val updatedAt: Long

)



@Entity(

    tableName = "transactions",

    indices = [

        Index(value = ["cardId"]),

        Index(value = ["statementId"]),

        Index(value = ["categoryId"]),

        Index(value = ["transactionDate"])

    ]

)

data class TransactionEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val description: String,

    val merchantName: String,

    val amountMinor: Long,

    val currencyCode: String,

    val transactionDate: Long,

    val postingDate: Long?,

    val transactionType: TransactionType,

    val categoryId: String,

    val statementId: String?,

    val notes: String,

    val receiptImagePath: String?,

    val recurringRuleId: String?,

    val emiId: String? = null,

    val reconciliationStatus: ReconciliationStatus,

    val isExcludedFromWaiver: Boolean,

    val createdAt: Long,

    val updatedAt: Long

)



@Entity(

    tableName = "statements",

    indices = [

        Index(value = ["cardId"]),

        Index(value = ["statementDate"])

    ]

)

data class StatementEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val statementDate: Long,

    val statementClosingBalanceMinor: Long,

    val minimumAmountDueMinor: Long,

    val paymentDueDate: Long,

    val isSettled: Boolean,

    val isReconciled: Boolean,

    val isReopened: Boolean = false,

    val originalClosingBalanceMinor: Long? = null,

    val statementStatus: String = "FINALIZED",

    val reopenedAt: Long? = null,

    val notes: String,

    val createdAt: Long,

    val updatedAt: Long

)



@Entity(

    tableName = "payments",

    indices = [

        Index(value = ["cardId"]),

        Index(value = ["statementId"]),

        Index(value = ["paymentDate"])

    ]

)

data class PaymentEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val statementId: String?,

    val amountMinor: Long,

    val paymentDate: Long,

    val paymentMethod: PaymentMethod,

    val paymentReference: String,

    val paymentStatus: PaymentStatus,

    val notes: String,

    val createdAt: Long

)



@Entity(tableName = "categories")

data class CategoryEntity(

    @PrimaryKey val id: String,

    val name: String,

    val iconKey: String,

    val colorHex: String,

    val isDefault: Boolean,

    val isArchived: Boolean,

    val displayOrder: Int

)



@Entity(

    tableName = "recurring_transactions",

    indices = [Index(value = ["cardId"])]

)

data class RecurringTransactionEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val description: String,

    val merchantName: String,

    val amountMinor: Long,

    val categoryId: String,

    val transactionType: TransactionType,

    val frequency: RecurrenceFrequency,

    val startDate: Long,

    val endDate: Long?,

    val nextScheduledDate: Long,

    val isEnabled: Boolean,

    val reminderDaysBefore: Int,

    val notes: String,

    val createdAt: Long

)



@Entity(

    tableName = "reconciliations",

    indices = [Index(value = ["cardId"]), Index(value = ["statementId"])]

)

data class ReconciliationEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val statementId: String,

    val issuerReportedBalanceMinor: Long,

    val ledgerCalculatedBalanceMinor: Long,

    val differenceMinor: Long,

    val verifiedCount: Int,

    val unverifiedCount: Int,

    val isCompleted: Boolean,

    val completedAt: Long?,

    val notes: String,

    val createdAt: Long

)



// Extension functions for mapping between Entity and Domain model



fun CreditCardEntity.toDomain() = CreditCard(

    id = id,

    nickname = nickname,

    bankName = bankName,

    network = network,

    cardType = cardType,

    lastFourDigits = lastFourDigits,

    colorHex = colorHex,

    creditLimitMinor = creditLimitMinor,

    statementDayOfMonth = statementDayOfMonth,

    dueDateRuleType = dueDateRuleType,

    dueDateDaysAfterStatement = dueDateDaysAfterStatement,

    dueDayOfMonth = dueDayOfMonth,

    aprPercentage = aprPercentage,

    annualFeeMinor = annualFeeMinor,

    annualFeeBillingMonth = annualFeeBillingMonth,

    annualFeeWaiverTargetMinor = annualFeeWaiverTargetMinor,

    waiverEvaluationPeriodMonths = waiverEvaluationPeriodMonths,

    openingBalanceMinor = openingBalanceMinor,

    notes = notes,

    isArchived = isArchived,

    currencyCode = currencyCode,

    remindersEnabled = remindersEnabled,

    reminderDaysBeforeDue = reminderDaysBeforeDue,

    expiryMonth = expiryMonth,

    expiryYear = expiryYear,

    cardholderName = cardholderName,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun CreditCard.toEntity() = CreditCardEntity(

    id = id,

    nickname = nickname,

    bankName = bankName,

    network = network,

    cardType = cardType,

    lastFourDigits = lastFourDigits,

    colorHex = colorHex,

    creditLimitMinor = creditLimitMinor,

    statementDayOfMonth = statementDayOfMonth,

    dueDateRuleType = dueDateRuleType,

    dueDateDaysAfterStatement = dueDateDaysAfterStatement,

    dueDayOfMonth = dueDayOfMonth,

    aprPercentage = aprPercentage,

    annualFeeMinor = annualFeeMinor,

    annualFeeBillingMonth = annualFeeBillingMonth,

    annualFeeWaiverTargetMinor = annualFeeWaiverTargetMinor,

    waiverEvaluationPeriodMonths = waiverEvaluationPeriodMonths,

    openingBalanceMinor = openingBalanceMinor,

    notes = notes,

    isArchived = isArchived,

    currencyCode = currencyCode,

    remindersEnabled = remindersEnabled,

    reminderDaysBeforeDue = reminderDaysBeforeDue,

    expiryMonth = expiryMonth,

    expiryYear = expiryYear,

    cardholderName = cardholderName,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun TransactionEntity.toDomain() = Transaction(

    id = id,

    cardId = cardId,

    description = description,

    merchantName = merchantName,

    amountMinor = amountMinor,

    currencyCode = currencyCode,

    transactionDate = transactionDate,

    postingDate = postingDate,

    transactionType = transactionType,

    categoryId = categoryId,

    statementId = statementId,

    notes = notes,

    receiptImagePath = receiptImagePath,

    recurringRuleId = recurringRuleId,

    emiId = emiId,

    reconciliationStatus = reconciliationStatus,

    isExcludedFromWaiver = isExcludedFromWaiver,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun Transaction.toEntity() = TransactionEntity(

    id = id,

    cardId = cardId,

    description = description,

    merchantName = merchantName,

    amountMinor = amountMinor,

    currencyCode = currencyCode,

    transactionDate = transactionDate,

    postingDate = postingDate,

    transactionType = transactionType,

    categoryId = categoryId,

    statementId = statementId,

    notes = notes,

    receiptImagePath = receiptImagePath,

    recurringRuleId = recurringRuleId,

    emiId = emiId,

    reconciliationStatus = reconciliationStatus,

    isExcludedFromWaiver = isExcludedFromWaiver,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun StatementEntity.toDomain() = Statement(

    id = id,

    cardId = cardId,

    statementDate = statementDate,

    statementClosingBalanceMinor = statementClosingBalanceMinor,

    minimumAmountDueMinor = minimumAmountDueMinor,

    paymentDueDate = paymentDueDate,

    isSettled = isSettled,

    isReconciled = isReconciled,

    isReopened = isReopened,

    originalClosingBalanceMinor = originalClosingBalanceMinor,

    statementStatus = runCatching { com.creditcardmanager.app.domain.model.StatementLifecycleStatus.valueOf(statementStatus) }.getOrDefault(

        if (isReopened) com.creditcardmanager.app.domain.model.StatementLifecycleStatus.REOPENED

        else if (isSettled) com.creditcardmanager.app.domain.model.StatementLifecycleStatus.SETTLED

        else com.creditcardmanager.app.domain.model.StatementLifecycleStatus.FINALIZED

    ),

    reopenedAt = reopenedAt,

    notes = notes,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun Statement.toEntity() = StatementEntity(

    id = id,

    cardId = cardId,

    statementDate = statementDate,

    statementClosingBalanceMinor = statementClosingBalanceMinor,

    minimumAmountDueMinor = minimumAmountDueMinor,

    paymentDueDate = paymentDueDate,

    isSettled = isSettled,

    isReconciled = isReconciled,

    isReopened = isReopened,

    originalClosingBalanceMinor = originalClosingBalanceMinor,

    statementStatus = statementStatus.name,

    reopenedAt = reopenedAt,

    notes = notes,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun PaymentEntity.toDomain() = Payment(

    id = id,

    cardId = cardId,

    statementId = statementId,

    amountMinor = amountMinor,

    paymentDate = paymentDate,

    paymentMethod = paymentMethod,

    paymentReference = paymentReference,

    paymentStatus = paymentStatus,

    notes = notes,

    createdAt = createdAt

)



fun Payment.toEntity() = PaymentEntity(

    id = id,

    cardId = cardId,

    statementId = statementId,

    amountMinor = amountMinor,

    paymentDate = paymentDate,

    paymentMethod = paymentMethod,

    paymentReference = paymentReference,

    paymentStatus = paymentStatus,

    notes = notes,

    createdAt = createdAt

)



fun CategoryEntity.toDomain() = Category(

    id = id,

    name = name,

    iconKey = iconKey,

    colorHex = colorHex,

    isDefault = isDefault,

    isArchived = isArchived,

    displayOrder = displayOrder

)



fun Category.toEntity() = CategoryEntity(

    id = id,

    name = name,

    iconKey = iconKey,

    colorHex = colorHex,

    isDefault = isDefault,

    isArchived = isArchived,

    displayOrder = displayOrder

)



fun RecurringTransactionEntity.toDomain() = RecurringTransaction(

    id = id,

    cardId = cardId,

    description = description,

    merchantName = merchantName,

    amountMinor = amountMinor,

    categoryId = categoryId,

    transactionType = transactionType,

    frequency = frequency,

    startDate = startDate,

    endDate = endDate,

    nextScheduledDate = nextScheduledDate,

    isEnabled = isEnabled,

    reminderDaysBefore = reminderDaysBefore,

    notes = notes,

    createdAt = createdAt

)



fun RecurringTransaction.toEntity() = RecurringTransactionEntity(

    id = id,

    cardId = cardId,

    description = description,

    merchantName = merchantName,

    amountMinor = amountMinor,

    categoryId = categoryId,

    transactionType = transactionType,

    frequency = frequency,

    startDate = startDate,

    endDate = endDate,

    nextScheduledDate = nextScheduledDate,

    isEnabled = isEnabled,

    reminderDaysBefore = reminderDaysBefore,

    notes = notes,

    createdAt = createdAt

)



fun ReconciliationEntity.toDomain() = Reconciliation(

    id = id,

    cardId = cardId,

    statementId = statementId,

    issuerReportedBalanceMinor = issuerReportedBalanceMinor,

    ledgerCalculatedBalanceMinor = ledgerCalculatedBalanceMinor,

    differenceMinor = differenceMinor,

    verifiedCount = verifiedCount,

    unverifiedCount = unverifiedCount,

    isCompleted = isCompleted,

    completedAt = completedAt,

    notes = notes,

    createdAt = createdAt

)



fun Reconciliation.toEntity() = ReconciliationEntity(

    id = id,

    cardId = cardId,

    statementId = statementId,

    issuerReportedBalanceMinor = issuerReportedBalanceMinor,

    ledgerCalculatedBalanceMinor = ledgerCalculatedBalanceMinor,

    differenceMinor = differenceMinor,

    verifiedCount = verifiedCount,

    unverifiedCount = unverifiedCount,

    isCompleted = isCompleted,

    completedAt = completedAt,

    notes = notes,

    createdAt = createdAt

)



@Entity(

    tableName = "credit_card_emis",

    indices = [

        Index(value = ["cardId"]),

        Index(value = ["status"])

    ]

)

data class CreditCardEmiEntity(

    @PrimaryKey val id: String,

    val cardId: String,

    val originalTransactionId: String?,

    val merchantOrTitle: String,

    val totalPrincipalMinor: Long,

    val tenureMonths: Int,

    val annualInterestRate: Float,

    val processingFeeMinor: Long,

    val processingFeeGstMinor: Long,

    val monthlyInstallmentMinor: Long,

    val totalInterestMinor: Long,

    val totalGstMinor: Long,

    val installmentsPaid: Int,

    val startDate: Long,

    val nextDueDate: Long,

    val status: com.creditcardmanager.app.domain.model.EmiStatus,

    val emiType: com.creditcardmanager.app.domain.model.EmiType,

    val notes: String,

    val createdAt: Long,

    val updatedAt: Long

)



fun CreditCardEmiEntity.toDomain() = com.creditcardmanager.app.domain.model.CreditCardEmi(

    id = id,

    cardId = cardId,

    originalTransactionId = originalTransactionId,

    merchantOrTitle = merchantOrTitle,

    totalPrincipalMinor = totalPrincipalMinor,

    tenureMonths = tenureMonths,

    annualInterestRate = annualInterestRate,

    processingFeeMinor = processingFeeMinor,

    processingFeeGstMinor = processingFeeGstMinor,

    monthlyInstallmentMinor = monthlyInstallmentMinor,

    totalInterestMinor = totalInterestMinor,

    totalGstMinor = totalGstMinor,

    installmentsPaid = installmentsPaid,

    startDate = startDate,

    nextDueDate = nextDueDate,

    status = status,

    emiType = emiType,

    notes = notes,

    createdAt = createdAt,

    updatedAt = updatedAt

)



fun com.creditcardmanager.app.domain.model.CreditCardEmi.toEntity() = CreditCardEmiEntity(

    id = id,

    cardId = cardId,

    originalTransactionId = originalTransactionId,

    merchantOrTitle = merchantOrTitle,

    totalPrincipalMinor = totalPrincipalMinor,

    tenureMonths = tenureMonths,

    annualInterestRate = annualInterestRate,

    processingFeeMinor = processingFeeMinor,

    processingFeeGstMinor = processingFeeGstMinor,

    monthlyInstallmentMinor = monthlyInstallmentMinor,

    totalInterestMinor = totalInterestMinor,

    totalGstMinor = totalGstMinor,

    installmentsPaid = installmentsPaid,

    startDate = startDate,

    nextDueDate = nextDueDate,

    status = status,

    emiType = emiType,

    notes = notes,

    createdAt = createdAt,

    updatedAt = updatedAt

)



@Entity(

    tableName = "detected_transactions",

    indices = [

        Index(value = ["status"]),

        Index(value = ["matchedCardId"]),

        Index(value = ["dedupeFingerprint"]),

        Index(value = ["transactionDate"])

    ]

)

data class DetectedTransactionEntity(

    @PrimaryKey val id: String,

    val amountMinor: Long,

    val currencyCode: String,

    val merchantName: String,

    val predictedCategory: String,

    val cardSuffix: String?,

    val bankName: String?,

    val matchedCardId: String?,

    val matchedCardName: String?,

    val transactionType: TransactionType,

    val transactionDate: Long,

    val referenceNumber: String?,

    val rawSnippet: String,

    val confidenceScore: Float,

    val originChannel: String,

    val sourcePackage: String?,

    val status: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus,

    val savedTransactionId: String?,

    val dedupeFingerprint: String,

    val isEmiDetected: Boolean,

    val emiTenureMonths: Int?,

    val emiMonthlyAmountMinor: Long?,

    val createdAt: Long,

    val updatedAt: Long

)



fun DetectedTransactionEntity.toDomain(): com.creditcardmanager.app.domain.detection.DetectedTransaction {

    val rawLower = rawSnippet.lowercase(java.util.Locale.ROOT)

    val isCreditCardExplicit = rawLower.contains("credit card") || rawLower.contains("credit limit") ||
            rawLower.contains("sbi card") || rawLower.contains("onecard") || rawLower.contains("amex") ||
            rawLower.contains("swiped") || rawLower.contains("avl lmt") || rawLower.contains("available limit") ||
            rawLower.contains("slice cc") || rawLower.contains("slice credit card") ||
            (rawLower.contains("block ") && rawLower.contains("card")) ||
            (!rawLower.contains("debit card") && (
                rawLower.contains("card ending") || rawLower.contains("card no") ||
                rawLower.contains("on your card") || rawLower.contains("bank card xx") ||
                rawLower.contains("card xx")
            ))

    val isBankExplicit = rawLower.contains("debit card") ||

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

            (bankName?.contains("payments bank", ignoreCase = true) == true) ||

            (bankName?.contains("airtel", ignoreCase = true) == true) ||

            (bankName?.contains("bank of india", ignoreCase = true) == true) ||

            (bankName.equals("BOI", ignoreCase = true))



    val isDepositOrNps = com.creditcardmanager.app.domain.detection.AccountDetectionEngine.isDepositAlert(rawLower)



    val resolvedAccountType = when {

        isDepositOrNps -> "INVESTMENT"

        rawLower.contains("wallet") -> "WALLET"

        isBankExplicit && !isCreditCardExplicit -> "BANK_ACCOUNT"

        isCreditCardExplicit && !isBankExplicit -> "CREDIT_CARD"

        isCreditCardExplicit -> "CREDIT_CARD"

        rawLower.contains("a/c") || rawLower.contains("account") || rawLower.contains("bank") ||

                Regex("(?i)\\b(ac|a/c|acc|account)\\b").containsMatchIn(rawLower) ||

                rawLower.contains("upi") || rawLower.contains("imps") || rawLower.contains("neft") -> "BANK_ACCOUNT"

        else -> "UNCERTAIN"

    }



    val derivedEventType = when {

        resolvedAccountType == "BANK_ACCOUNT" && (transactionType == com.creditcardmanager.app.domain.model.TransactionType.REFUND || transactionType == com.creditcardmanager.app.domain.model.TransactionType.CASHBACK) ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_CREDIT

        resolvedAccountType == "BANK_ACCOUNT" ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_DEBIT

        transactionType == com.creditcardmanager.app.domain.model.TransactionType.PAYMENT ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.CARD_REPAYMENT

        transactionType == com.creditcardmanager.app.domain.model.TransactionType.REFUND ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.REFUND

        transactionType == com.creditcardmanager.app.domain.model.TransactionType.REVERSAL ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.REVERSAL

        resolvedAccountType == "CREDIT_CARD" ->

            com.creditcardmanager.app.domain.notification.model.FinancialEventType.CARD_SPENDING

        else ->

            null

    }



    return com.creditcardmanager.app.domain.detection.DetectedTransaction(

        id = id,

        amountMinor = amountMinor,

        currencyCode = currencyCode,

        merchantName = merchantName,

        predictedCategory = predictedCategory,

        cardSuffix = cardSuffix,

        bankName = bankName,

        matchedCardId = matchedCardId,

        matchedCardName = matchedCardName,

        detectedVariant = null,

        transactionType = transactionType,

        transactionDate = transactionDate,

        referenceNumber = referenceNumber,

        rawText = rawSnippet,

        confidenceScore = confidenceScore,

        originChannel = originChannel,

        sourcePackage = sourcePackage,

        status = status,

        savedTransactionId = savedTransactionId,

        dedupeFingerprint = dedupeFingerprint,

        isEmiDetected = isEmiDetected,

        emiTenureMonths = emiTenureMonths,

        emiMonthlyAmountMinor = emiMonthlyAmountMinor,

        isPotentialDuplicate = false,

        financialEventType = derivedEventType,

        accountType = resolvedAccountType,

        createdAt = createdAt,

        updatedAt = updatedAt

    )

}



fun com.creditcardmanager.app.domain.detection.DetectedTransaction.toEntity() = DetectedTransactionEntity(

    id = id,

    amountMinor = amountMinor,

    currencyCode = currencyCode,

    merchantName = merchantName,

    predictedCategory = predictedCategory,

    cardSuffix = cardSuffix,

    bankName = bankName,

    matchedCardId = matchedCardId,

    matchedCardName = matchedCardName,

    transactionType = transactionType,

    transactionDate = transactionDate,

    referenceNumber = referenceNumber,

    rawSnippet = rawText,

    confidenceScore = confidenceScore,

    originChannel = originChannel,

    sourcePackage = sourcePackage,

    status = status,

    savedTransactionId = savedTransactionId,

    dedupeFingerprint = dedupeFingerprint.ifBlank {

        "${amountMinor}:${cardSuffix ?: "none"}:${merchantName.lowercase().trim()}:${referenceNumber ?: ""}:${transactionDate / 600000}"

    },

    isEmiDetected = isEmiDetected,

    emiTenureMonths = emiTenureMonths,

    emiMonthlyAmountMinor = emiMonthlyAmountMinor,

    createdAt = createdAt,

    updatedAt = updatedAt

)



