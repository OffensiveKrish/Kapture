package com.creditcardmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.creditcardmanager.app.data.local.entity.FinancialVaultDocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancialVaultDao {

    @Query("SELECT * FROM financial_vault_documents ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<FinancialVaultDocumentEntity>>

    @Query("SELECT * FROM financial_vault_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): FinancialVaultDocumentEntity?

    @Query("SELECT * FROM financial_vault_documents WHERE category = :category ORDER BY createdAt DESC")
    fun getDocumentsByCategory(category: String): Flow<List<FinancialVaultDocumentEntity>>

    @Query("SELECT * FROM financial_vault_documents WHERE isSharedWithLegacyPartner = 1 ORDER BY createdAt DESC")
    fun getDocumentsSharedWithLegacyPartner(): Flow<List<FinancialVaultDocumentEntity>>

    @Query("SELECT * FROM financial_vault_documents WHERE linkedCardId = :cardId OR linkedFinancialRecordId = :recordId")
    fun getDocumentsForAccount(cardId: String?, recordId: String?): Flow<List<FinancialVaultDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: FinancialVaultDocumentEntity)

    @Update
    suspend fun updateDocument(document: FinancialVaultDocumentEntity)

    @Query("DELETE FROM financial_vault_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: String)

    @Query("DELETE FROM financial_vault_documents")
    suspend fun clearAll()
}
