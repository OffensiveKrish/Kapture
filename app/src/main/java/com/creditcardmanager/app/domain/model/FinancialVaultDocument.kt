package com.creditcardmanager.app.domain.model

enum class VaultDocumentCategory(val displayName: String, val badge: String) {
    ALL("All Documents", "ALL"),
    BANK_STATEMENTS("Bank Statements", "STATEMENTS"),
    RECEIPTS_INVOICES("Receipts & Bills", "RECEIPTS"),
    INSURANCE_POLICIES("Insurance Policies", "INSURANCE"),
    DEPOSIT_CERTIFICATES("FD & Govt Certificates", "DEPOSITS"),
    INVESTMENTS_DEMAT("Investments & Demat", "INVESTMENTS"),
    IDENTITY_TAX("Identity & Tax Records", "TAX"),
    LEGAL_ESTATE("Will & Succession Deeds", "LEGAL"),
    OTHER("Other Financial Records", "DOC")
}

data class FinancialVaultDocument(
    val id: String,
    val title: String,
    val category: VaultDocumentCategory,
    val documentType: String,
    val institutionName: String,
    val accountOrPolicyNumberMasked: String? = null,
    val originalLocation: String = "", // e.g. "Master bedroom safe, Folder #2"
    val linkedCardId: String? = null,
    val linkedFinancialRecordId: String? = null,
    val linkedAccountName: String? = null,
    val fileUri: String? = null,
    val encryptedPayload: String? = null,
    val isEncrypted: Boolean = true,
    val issueDate: Long? = null,
    val expiryDate: Long? = null,
    val hasReminder: Boolean = false,
    val reminderDate: Long? = null,
    val isSharedWithLegacyPartner: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getExpiryStatus(): ExpiryStatus? {
        val exp = expiryDate ?: return null
        val now = System.currentTimeMillis()
        val diffDays = kotlin.math.ceil((exp - now).toDouble() / (1000.0 * 60 * 60 * 24)).toInt()
        return when {
            diffDays < 0 -> ExpiryStatus.EXPIRED(kotlin.math.abs(diffDays))
            diffDays <= 30 -> ExpiryStatus.EXPIRING_CRITICAL(diffDays)
            diffDays <= 90 -> ExpiryStatus.EXPIRING_SOON(diffDays)
            else -> ExpiryStatus.VALID(diffDays)
        }
    }
}

sealed class ExpiryStatus(val label: String, val isUrgent: Boolean) {
    data class EXPIRED(val daysAgo: Int) : ExpiryStatus("Expired $daysAgo days ago", true)
    data class EXPIRING_CRITICAL(val daysLeft: Int) : ExpiryStatus("Expires in $daysLeft days!", true)
    data class EXPIRING_SOON(val daysLeft: Int) : ExpiryStatus("Renew in $daysLeft days", false)
    data class VALID(val daysLeft: Int) : ExpiryStatus("Valid ($daysLeft days remaining)", false)
}
