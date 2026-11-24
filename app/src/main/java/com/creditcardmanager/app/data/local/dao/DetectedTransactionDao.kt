package com.creditcardmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.creditcardmanager.app.data.local.entity.DetectedTransactionEntity
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface DetectedTransactionDao {

    @Query("SELECT * FROM detected_transactions ORDER BY transactionDate DESC")
    fun getAllDetectedTransactionsFlow(): Flow<List<DetectedTransactionEntity>>

    @Query("SELECT * FROM detected_transactions ORDER BY transactionDate DESC")
    suspend fun getAllDetectedTransactions(): List<DetectedTransactionEntity>

    @Query("SELECT * FROM detected_transactions WHERE status = :status ORDER BY transactionDate DESC")
    fun getDetectedTransactionsByStatusFlow(status: DetectedTransactionStatus): Flow<List<DetectedTransactionEntity>>

    @Query("SELECT * FROM detected_transactions WHERE id = :id LIMIT 1")
    suspend fun getDetectedTransactionById(id: String): DetectedTransactionEntity?

    @Query("SELECT * FROM detected_transactions WHERE dedupeFingerprint = :fingerprint LIMIT 1")
    suspend fun findByFingerprint(fingerprint: String): DetectedTransactionEntity?

    @Query("SELECT * FROM detected_transactions WHERE amountMinor = :amountMinor AND ((cardSuffix IS NULL AND :cardSuffix IS NULL) OR cardSuffix = :cardSuffix) AND ABS(transactionDate - :txDate) < 86400000 LIMIT 1")
    suspend fun findSimilarRecent(amountMinor: Long, cardSuffix: String?, txDate: Long): DetectedTransactionEntity?

    @Query("SELECT * FROM detected_transactions WHERE amountMinor = :amountMinor AND ((cardSuffix IS NULL AND :cardSuffix IS NULL) OR cardSuffix = :cardSuffix) AND ABS(transactionDate - :txDate) < :windowMs LIMIT 1")
    suspend fun findSimilarWithinWindow(amountMinor: Long, cardSuffix: String?, txDate: Long, windowMs: Long = 90000L): DetectedTransactionEntity?

    @Query("SELECT * FROM detected_transactions WHERE referenceNumber IS NOT NULL AND referenceNumber = :refNumber LIMIT 1")
    suspend fun findByReference(refNumber: String): DetectedTransactionEntity?

    @Query("SELECT COUNT(*) FROM detected_transactions WHERE status = 'PENDING'")
    fun getPendingCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DetectedTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DetectedTransactionEntity>)

    @Update
    suspend fun update(entity: DetectedTransactionEntity)

    @Query("UPDATE detected_transactions SET status = :status, savedTransactionId = :savedTxId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(
        id: String,
        status: DetectedTransactionStatus,
        savedTxId: String? = null,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("UPDATE detected_transactions SET status = :status, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun updateStatusForIds(
        ids: List<String>,
        status: DetectedTransactionStatus,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("UPDATE detected_transactions SET status = :targetStatus, updatedAt = :updatedAt WHERE status = :currentStatus")
    suspend fun updateStatusByCurrentStatus(
        currentStatus: DetectedTransactionStatus,
        targetStatus: DetectedTransactionStatus,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM detected_transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM detected_transactions WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM detected_transactions WHERE status = 'DISMISSED' AND updatedAt < :olderThanMillis")
    suspend fun cleanupOldDismissed(olderThanMillis: Long)

    @Query("UPDATE detected_transactions SET status = 'DISMISSED', updatedAt = :updatedAt WHERE matchedCardId = :cardId AND status = 'PENDING'")
    suspend fun dismissPendingForCard(cardId: String, updatedAt: Long = System.currentTimeMillis())
}

