package com.creditcardmanager.app.domain.model

enum class UnifiedEntryType(val displayName: String) {
    PURCHASE("Purchase"),
    PAYMENT("Bill Payment"),
    REFUND("Refund / Credit"),
    FEE("Bank Fee / Charge"),
    TRANSFER("Internal Transfer"),
    EMI_INSTALLMENT("EMI Installment"),
    BANK_DEBIT("Bank Debit"),
    BANK_CREDIT("Bank Credit")
}

data class UnifiedTransactionItem(
    val id: String,
    val cardId: String,
    val title: String,
    val subtitle: String,
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val date: Long,
    val isCredit: Boolean, // true for Payment, Refund, Bank Credit
    val entryType: UnifiedEntryType,
    val categoryId: String? = null,
    val paymentMethod: PaymentMethod? = null,
    val paymentStatus: PaymentStatus? = null,
    val linkedEmiId: String? = null,
    val linkedEmiTitle: String? = null,
    val isEmiConverted: Boolean = false,
    val isBilled: Boolean = false,
    val statementId: String? = null,
    val billingStatusLabel: String = "Unbilled",
    val isUpcomingEmiProjection: Boolean = false,
    val rawTransaction: Transaction? = null,
    val rawPayment: Payment? = null,
    val accountType: String = "CREDIT_CARD", // "CREDIT_CARD" or "BANK_ACCOUNT"
    val accountName: String? = null,
    val institutionName: String? = null,
    val rawDetectedTransaction: com.creditcardmanager.app.domain.detection.DetectedTransaction? = null
)
