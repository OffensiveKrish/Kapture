package com.creditcardmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.creditcardmanager.app.data.local.entity.FinancialRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancialRecordDao {

    @Query("SELECT * FROM financial_records ORDER BY isArchived ASC, lastUpdatedTimestamp DESC")
    fun getAllFinancialRecordsFlow(): Flow<List<FinancialRecordEntity>>

    @Query("SELECT * FROM financial_records WHERE isArchived = 0 ORDER BY lastUpdatedTimestamp DESC")
    fun getActiveFinancialRecordsFlow(): Flow<List<FinancialRecordEntity>>

    @Query("SELECT * FROM financial_records WHERE category = :category AND isArchived = 0 ORDER BY lastUpdatedTimestamp DESC")
    fun getRecordsByCategoryFlow(category: String): Flow<List<FinancialRecordEntity>>

    @Query("SELECT * FROM financial_records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: String): FinancialRecordEntity?

    @Query("SELECT * FROM financial_records")
    suspend fun getAllFinancialRecords(): List<FinancialRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(entity: FinancialRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(entities: List<FinancialRecordEntity>)

    @Update
    suspend fun updateRecord(entity: FinancialRecordEntity)

    @Query("UPDATE financial_records SET currentBalanceMinor = :newBalanceMinor, balanceReportedByProvider = :newBalanceMinor, balanceReportedAt = :timestamp, lastUpdatedTimestamp = :timestamp WHERE id = :id")
    suspend fun updateBalance(id: String, newBalanceMinor: Long, timestamp: Long)

    @Query("UPDATE financial_records SET isArchived = :isArchived WHERE id = :id")
    suspend fun setArchived(id: String, isArchived: Boolean)

    @Query("DELETE FROM financial_records WHERE id = :id")
    suspend fun deleteRecord(id: String)

    @Query("DELETE FROM financial_records")
    suspend fun deleteAllRecords()
}
