package com.creditcardmanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.creditcardmanager.app.domain.model.FinancialVaultDocument
import com.creditcardmanager.app.domain.model.VaultDocumentCategory

@Entity(
    tableName = "financial_vault_documents",
    indices = [
        Index("category"),
        Index("linkedCardId"),
        Index("linkedFinancialRecordId"),
        Index("isSharedWithLegacyPartner")
    ]
)
data class FinancialVaultDocumentEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val category: String,
    val documentType: String,
    val institutionName: String,
    val accountOrPolicyNumberMasked: String?,
    val originalLocation: String,
    val linkedCardId: String?,
    val linkedFinancialRecordId: String?,
    val linkedAccountName: String?,
    val fileUri: String?,
    val encryptedPayload: String?,
    val isEncrypted: Boolean,
    val issueDate: Long?,
    val expiryDate: Long?,
    val hasReminder: Boolean,
    val reminderDate: Long?,
    val isSharedWithLegacyPartner: Boolean,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long
)

fun FinancialVaultDocumentEntity.toDomain(): FinancialVaultDocument = FinancialVaultDocument(
    id = id,
    title = title,
    category = runCatching { VaultDocumentCategory.valueOf(category) }.getOrDefault(VaultDocumentCategory.OTHER),
    documentType = documentType,
    institutionName = institutionName,
    accountOrPolicyNumberMasked = accountOrPolicyNumberMasked,
    originalLocation = originalLocation,
    linkedCardId = linkedCardId,
    linkedFinancialRecordId = linkedFinancialRecordId,
    linkedAccountName = linkedAccountName,
    fileUri = fileUri,
    encryptedPayload = encryptedPayload,
    isEncrypted = isEncrypted,
    issueDate = issueDate,
    expiryDate = expiryDate,
    hasReminder = hasReminder,
    reminderDate = reminderDate,
    isSharedWithLegacyPartner = isSharedWithLegacyPartner,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun FinancialVaultDocument.toEntity(): FinancialVaultDocumentEntity = FinancialVaultDocumentEntity(
    id = id,
    title = title,
    category = category.name,
    documentType = documentType,
    institutionName = institutionName,
    accountOrPolicyNumberMasked = accountOrPolicyNumberMasked,
    originalLocation = originalLocation,
    linkedCardId = linkedCardId,
    linkedFinancialRecordId = linkedFinancialRecordId,
    linkedAccountName = linkedAccountName,
    fileUri = fileUri,
    encryptedPayload = encryptedPayload,
    isEncrypted = isEncrypted,
    issueDate = issueDate,
    expiryDate = expiryDate,
    hasReminder = hasReminder,
    reminderDate = reminderDate,
    isSharedWithLegacyPartner = isSharedWithLegacyPartner,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
