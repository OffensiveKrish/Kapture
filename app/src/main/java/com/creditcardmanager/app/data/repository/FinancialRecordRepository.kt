package com.creditcardmanager.app.data.repository

import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinancialRecordRepository(private val db: CreditCardDatabase) {

    val allRecordsFlow: Flow<List<FinancialRecord>> =
        db.financialRecordDao().getAllFinancialRecordsFlow().map { list -> list.map { it.toDomain() } }

    val activeRecordsFlow: Flow<List<FinancialRecord>> =
        db.financialRecordDao().getActiveFinancialRecordsFlow().map { list -> list.map { it.toDomain() } }

    fun getRecordsByCategoryFlow(category: FinancialCategory): Flow<List<FinancialRecord>> =
        db.financialRecordDao().getRecordsByCategoryFlow(category.name).map { list -> list.map { it.toDomain() } }

    suspend fun getRecordById(id: String): FinancialRecord? =
        db.financialRecordDao().getRecordById(id)?.toDomain()

    suspend fun getAllRecords(): List<FinancialRecord> =
        db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }

    suspend fun saveRecord(record: FinancialRecord) {
        db.financialRecordDao().insertRecord(record.toEntity())
    }

    suspend fun saveRecords(records: List<FinancialRecord>) {
        db.financialRecordDao().insertRecords(records.map { it.toEntity() })
    }

    suspend fun updateBalance(id: String, newBalanceMinor: Long, timestamp: Long = System.currentTimeMillis()) {
        db.financialRecordDao().updateBalance(id, newBalanceMinor, timestamp)
    }

    suspend fun setArchived(id: String, isArchived: Boolean) {
        db.financialRecordDao().setArchived(id, isArchived)
    }

    suspend fun deleteRecord(id: String) {
        db.financialRecordDao().deleteRecord(id)
    }
}
