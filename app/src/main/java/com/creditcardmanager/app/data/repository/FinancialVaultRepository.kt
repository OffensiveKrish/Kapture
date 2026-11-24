package com.creditcardmanager.app.data.repository

import android.content.Context
import android.util.Base64
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.VaultReminderScheduler
import com.creditcardmanager.app.data.security.AndroidKeystoreHelper
import com.creditcardmanager.app.domain.model.FinancialVaultDocument
import com.creditcardmanager.app.domain.model.VaultDocumentCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FinancialVaultRepository(
    private val db: CreditCardDatabase,
    private val context: Context
) {
    private val dao = db.financialVaultDao()

    val allDocuments: Flow<List<FinancialVaultDocument>> = dao.getAllDocuments()
        .map { list -> list.map { it.toDomain() } }
        .flowOn(Dispatchers.IO)

    val legacySharedDocuments: Flow<List<FinancialVaultDocument>> = dao.getDocumentsSharedWithLegacyPartner()
        .map { list -> list.map { it.toDomain() } }
        .flowOn(Dispatchers.IO)

    fun getDocumentsByCategory(category: VaultDocumentCategory): Flow<List<FinancialVaultDocument>> {
        return if (category == VaultDocumentCategory.ALL) {
            allDocuments
        } else {
            dao.getDocumentsByCategory(category.name)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(Dispatchers.IO)
        }
    }

    fun getDocumentsForAccount(cardId: String?, recordId: String?): Flow<List<FinancialVaultDocument>> {
        return dao.getDocumentsForAccount(cardId, recordId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    suspend fun getDocumentById(id: String): FinancialVaultDocument? = withContext(Dispatchers.IO) {
        dao.getDocumentById(id)?.toDomain()
    }

    suspend fun saveDocument(document: FinancialVaultDocument) = withContext(Dispatchers.IO) {
        val encryptedDoc = if (document.isEncrypted && !document.encryptedPayload.isNullOrBlank()) {
            try {
                val cipherBytes = AndroidKeystoreHelper.encryptWithKeystore(
                    document.encryptedPayload.toByteArray(Charsets.UTF_8)
                )
                val base64Cipher = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
                document.copy(encryptedPayload = base64Cipher)
            } catch (_: Exception) {
                document
            }
        } else {
            document
        }
        dao.insertDocument(encryptedDoc.toEntity())

        // Schedule or cancel alarm reminder
        VaultReminderScheduler.scheduleDocumentReminder(context, encryptedDoc)
    }

    suspend fun updateDocument(document: FinancialVaultDocument) = withContext(Dispatchers.IO) {
        dao.updateDocument(document.toEntity())
        VaultReminderScheduler.scheduleDocumentReminder(context, document)
    }

    suspend fun deleteDocument(id: String) = withContext(Dispatchers.IO) {
        VaultReminderScheduler.cancelDocumentReminder(context, id)
        dao.deleteDocumentById(id)
    }

    fun decryptPayload(base64Payload: String?): String? {
        if (base64Payload.isNullOrBlank()) return null
        return try {
            val cipherBytes = Base64.decode(base64Payload, Base64.NO_WRAP)
            val decryptedBytes = AndroidKeystoreHelper.decryptWithKeystore(cipherBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (_: Exception) {
            // Return raw payload if it wasn't encrypted or decryption fallback
            base64Payload
        }
    }
}
