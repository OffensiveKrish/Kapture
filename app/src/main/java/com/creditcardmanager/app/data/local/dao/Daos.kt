package com.creditcardmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.creditcardmanager.app.data.local.entity.CategoryEntity
import com.creditcardmanager.app.data.local.entity.CreditCardEntity
import com.creditcardmanager.app.data.local.entity.PaymentEntity
import com.creditcardmanager.app.data.local.entity.ReconciliationEntity
import com.creditcardmanager.app.data.local.entity.RecurringTransactionEntity
import com.creditcardmanager.app.data.local.entity.StatementEntity
import com.creditcardmanager.app.data.local.entity.TransactionEntity
import com.creditcardmanager.app.data.local.entity.CreditCardEmiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CreditCardDao {
    @Query("SELECT * FROM credit_cards ORDER BY nickname ASC")
    fun getAllCardsFlow(): Flow<List<CreditCardEntity>>

    @Query("SELECT * FROM credit_cards")
    suspend fun getAllCards(): List<CreditCardEntity>

    @Query("SELECT * FROM credit_cards WHERE id = :id")
    suspend fun getCardById(id: String): CreditCardEntity?

    @Query("SELECT * FROM credit_cards WHERE id = :id")
    fun getCardByIdFlow(id: String): Flow<CreditCardEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CreditCardEntity)

    @Update
    suspend fun update(card: CreditCardEntity)

    @Delete
    suspend fun delete(card: CreditCardEntity)

    @Query("DELETE FROM credit_cards WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE credit_cards SET isArchived = :isArchived WHERE id = :id")
    suspend fun setArchived(id: String, isArchived: Boolean)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE cardId = :cardId ORDER BY transactionDate DESC")
    fun getTransactionsForCardFlow(cardId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE cardId = :cardId")
    suspend fun getTransactionsForCard(cardId: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE statementId = :statementId ORDER BY transactionDate DESC")
    fun getTransactionsForStatementFlow(statementId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM transactions WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}

@Dao
interface StatementDao {
    @Query("SELECT * FROM statements ORDER BY statementDate DESC")
    fun getAllStatementsFlow(): Flow<List<StatementEntity>>

    @Query("SELECT * FROM statements")
    suspend fun getAllStatements(): List<StatementEntity>

    @Query("SELECT * FROM statements WHERE cardId = :cardId ORDER BY statementDate DESC")
    fun getStatementsForCardFlow(cardId: String): Flow<List<StatementEntity>>

    @Query("SELECT * FROM statements WHERE cardId = :cardId")
    suspend fun getStatementsForCard(cardId: String): List<StatementEntity>

    @Query("SELECT * FROM statements WHERE id = :id")
    suspend fun getStatementById(id: String): StatementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(statement: StatementEntity)

    @Update
    suspend fun update(statement: StatementEntity)

    @Delete
    suspend fun delete(statement: StatementEntity)

    @Query("DELETE FROM statements WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM statements WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPaymentsFlow(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    suspend fun getAllPayments(): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE cardId = :cardId ORDER BY paymentDate DESC")
    fun getPaymentsForCardFlow(cardId: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE cardId = :cardId")
    suspend fun getPaymentsForCard(cardId: String): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE statementId = :statementId ORDER BY paymentDate DESC")
    fun getPaymentsForStatementFlow(statementId: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getPaymentById(id: String): PaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentEntity>)

    @Update
    suspend fun update(payment: PaymentEntity)

    @Delete
    suspend fun delete(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM payments WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY displayOrder ASC, name ASC")
    fun getAllCategoriesFlow(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions ORDER BY nextScheduledDate ASC")
    fun getAllRecurringFlow(): Flow<List<RecurringTransactionEntity>>

    @Query("SELECT * FROM recurring_transactions")
    suspend fun getAllRecurring(): List<RecurringTransactionEntity>

    @Query("SELECT * FROM recurring_transactions WHERE cardId = :cardId")
    fun getRecurringForCardFlow(cardId: String): Flow<List<RecurringTransactionEntity>>

    @Query("SELECT * FROM recurring_transactions WHERE id = :id")
    suspend fun getById(id: String): RecurringTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recurring: RecurringTransactionEntity)

    @Update
    suspend fun update(recurring: RecurringTransactionEntity)

    @Delete
    suspend fun delete(recurring: RecurringTransactionEntity)

    @Query("UPDATE recurring_transactions SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setEnabled(id: String, isEnabled: Boolean)

    @Query("DELETE FROM recurring_transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM recurring_transactions WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}

@Dao
interface ReconciliationDao {
    @Query("SELECT * FROM reconciliations ORDER BY createdAt DESC")
    fun getAllReconciliationsFlow(): Flow<List<ReconciliationEntity>>

    @Query("SELECT * FROM reconciliations WHERE cardId = :cardId ORDER BY createdAt DESC")
    fun getReconciliationsForCardFlow(cardId: String): Flow<List<ReconciliationEntity>>

    @Query("SELECT * FROM reconciliations WHERE id = :id")
    suspend fun getById(id: String): ReconciliationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rec: ReconciliationEntity)

    @Update
    suspend fun update(rec: ReconciliationEntity)

    @Delete
    suspend fun delete(rec: ReconciliationEntity)

    @Query("DELETE FROM reconciliations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM reconciliations WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}

@Dao
interface CreditCardEmiDao {
    @Query("SELECT * FROM credit_card_emis ORDER BY startDate DESC")
    fun getAllEmisFlow(): Flow<List<CreditCardEmiEntity>>

    @Query("SELECT * FROM credit_card_emis")
    suspend fun getAllEmis(): List<CreditCardEmiEntity>

    @Query("SELECT * FROM credit_card_emis WHERE cardId = :cardId ORDER BY startDate DESC")
    fun getEmisForCardFlow(cardId: String): Flow<List<CreditCardEmiEntity>>

    @Query("SELECT * FROM credit_card_emis WHERE cardId = :cardId")
    suspend fun getEmisForCard(cardId: String): List<CreditCardEmiEntity>

    @Query("SELECT * FROM credit_card_emis WHERE id = :id")
    suspend fun getById(id: String): CreditCardEmiEntity?

    @Query("SELECT * FROM credit_card_emis WHERE id = :id")
    fun getByIdFlow(id: String): Flow<CreditCardEmiEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(emi: CreditCardEmiEntity)

    @Update
    suspend fun update(emi: CreditCardEmiEntity)

    @Delete
    suspend fun delete(emi: CreditCardEmiEntity)

    @Query("DELETE FROM credit_card_emis WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM credit_card_emis WHERE cardId = :cardId")
    suspend fun deleteByCardId(cardId: String)
}
