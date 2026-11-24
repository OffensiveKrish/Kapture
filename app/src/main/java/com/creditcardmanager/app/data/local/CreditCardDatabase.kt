package com.creditcardmanager.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.creditcardmanager.app.data.local.dao.CategoryDao
import com.creditcardmanager.app.data.local.dao.CreditCardDao
import com.creditcardmanager.app.data.local.dao.PaymentDao
import com.creditcardmanager.app.data.local.dao.ReconciliationDao
import com.creditcardmanager.app.data.local.dao.RecurringTransactionDao
import com.creditcardmanager.app.data.local.dao.StatementDao
import com.creditcardmanager.app.data.local.dao.TransactionDao
import com.creditcardmanager.app.data.local.entity.CategoryEntity
import com.creditcardmanager.app.data.local.entity.CreditCardEntity
import com.creditcardmanager.app.data.local.entity.PaymentEntity
import com.creditcardmanager.app.data.local.entity.ReconciliationEntity
import com.creditcardmanager.app.data.local.entity.RecurringTransactionEntity
import com.creditcardmanager.app.data.local.entity.StatementEntity
import com.creditcardmanager.app.data.local.entity.TransactionEntity
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.model.Category
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CreditCardEntity::class,
        TransactionEntity::class,
        StatementEntity::class,
        PaymentEntity::class,
        CategoryEntity::class,
        RecurringTransactionEntity::class,
        ReconciliationEntity::class,
        com.creditcardmanager.app.data.local.entity.CreditCardEmiEntity::class,
        com.creditcardmanager.app.data.local.entity.DetectedTransactionEntity::class,
        com.creditcardmanager.app.data.local.entity.AppNotificationEntity::class,
        com.creditcardmanager.app.data.local.entity.FinancialRecordEntity::class,
        com.creditcardmanager.app.data.local.entity.FinancialVaultDocumentEntity::class
    ],
    version = 12,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CreditCardDatabase : RoomDatabase() {

    abstract fun creditCardDao(): CreditCardDao
    abstract fun transactionDao(): TransactionDao
    abstract fun statementDao(): StatementDao
    abstract fun paymentDao(): PaymentDao
    abstract fun categoryDao(): CategoryDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun reconciliationDao(): ReconciliationDao
    abstract fun creditCardEmiDao(): com.creditcardmanager.app.data.local.dao.CreditCardEmiDao
    abstract fun detectedTransactionDao(): com.creditcardmanager.app.data.local.dao.DetectedTransactionDao
    abstract fun appNotificationDao(): com.creditcardmanager.app.data.local.dao.AppNotificationDao
    abstract fun financialRecordDao(): com.creditcardmanager.app.data.local.dao.FinancialRecordDao
    abstract fun financialVaultDao(): com.creditcardmanager.app.data.local.dao.FinancialVaultDao

    companion object {
        @Volatile
        private var INSTANCE: CreditCardDatabase? = null

        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE credit_cards ADD COLUMN expiryMonth INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE credit_cards ADD COLUMN expiryYear INTEGER DEFAULT NULL")
            }
        }

        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add emiId column to transactions table
                db.execSQL("ALTER TABLE transactions ADD COLUMN emiId TEXT DEFAULT NULL")

                // Create credit_card_emis table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS credit_card_emis (
                        id TEXT NOT NULL PRIMARY KEY,
                        cardId TEXT NOT NULL,
                        originalTransactionId TEXT,
                        merchantOrTitle TEXT NOT NULL,
                        totalPrincipalMinor INTEGER NOT NULL,
                        tenureMonths INTEGER NOT NULL,
                        annualInterestRate REAL NOT NULL,
                        processingFeeMinor INTEGER NOT NULL,
                        processingFeeGstMinor INTEGER NOT NULL,
                        monthlyInstallmentMinor INTEGER NOT NULL,
                        totalInterestMinor INTEGER NOT NULL,
                        totalGstMinor INTEGER NOT NULL,
                        installmentsPaid INTEGER NOT NULL,
                        startDate INTEGER NOT NULL,
                        nextDueDate INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        emiType TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_credit_card_emis_cardId ON credit_card_emis(cardId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_credit_card_emis_status ON credit_card_emis(status)")
            }
        }

        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS detected_transactions (
                        id TEXT NOT NULL PRIMARY KEY,
                        amountMinor INTEGER NOT NULL,
                        currencyCode TEXT NOT NULL,
                        merchantName TEXT NOT NULL,
                        predictedCategory TEXT NOT NULL,
                        cardSuffix TEXT,
                        bankName TEXT,
                        matchedCardId TEXT,
                        matchedCardName TEXT,
                        transactionType TEXT NOT NULL,
                        transactionDate INTEGER NOT NULL,
                        referenceNumber TEXT,
                        rawSnippet TEXT NOT NULL,
                        confidenceScore REAL NOT NULL,
                        originChannel TEXT NOT NULL,
                        sourcePackage TEXT,
                        status TEXT NOT NULL,
                        savedTransactionId TEXT,
                        dedupeFingerprint TEXT NOT NULL,
                        isEmiDetected INTEGER NOT NULL DEFAULT 0,
                        emiTenureMonths INTEGER,
                        emiMonthlyAmountMinor INTEGER,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_detected_transactions_status ON detected_transactions(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_detected_transactions_matchedCardId ON detected_transactions(matchedCardId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_detected_transactions_dedupeFingerprint ON detected_transactions(dedupeFingerprint)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_detected_transactions_transactionDate ON detected_transactions(transactionDate)")
            }
        }

        val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE statements ADD COLUMN isReopened INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE statements ADD COLUMN originalClosingBalanceMinor INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE statements ADD COLUMN statementStatus TEXT NOT NULL DEFAULT 'FINALIZED'")
                db.execSQL("ALTER TABLE statements ADD COLUMN reopenedAt INTEGER DEFAULT NULL")
            }
        }

        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS app_notifications (
                        id TEXT NOT NULL PRIMARY KEY,
                        dedupeKey TEXT NOT NULL,
                        category TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isRead INTEGER NOT NULL,
                        isActionRequired INTEGER NOT NULL,
                        cardId TEXT,
                        cardBankName TEXT,
                        cardNickname TEXT,
                        cardLastFour TEXT,
                        cardColorHex TEXT,
                        amountMinor INTEGER,
                        currencyCode TEXT NOT NULL,
                        deadlineTimestamp INTEGER,
                        actionType TEXT NOT NULL,
                        actionLabel TEXT,
                        actionTargetRoute TEXT,
                        statementId TEXT,
                        transactionId TEXT,
                        emiId TEXT,
                        isDismissed INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_app_notifications_dedupeKey ON app_notifications(dedupeKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_app_notifications_category ON app_notifications(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_app_notifications_isRead ON app_notifications(isRead)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_app_notifications_isDismissed ON app_notifications(isDismissed)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_app_notifications_timestamp ON app_notifications(timestamp)")
            }
        }

        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS financial_records (
                        id TEXT NOT NULL PRIMARY KEY,
                        category TEXT NOT NULL,
                        institutionOrIssuer TEXT NOT NULL,
                        accountName TEXT NOT NULL,
                        accountNumberMasked TEXT,
                        currentBalanceMinor INTEGER NOT NULL,
                        investedAmountMinor INTEGER,
                        interestRateOrApr REAL,
                        maturityOrDueDate INTEGER,
                        maturityAmountMinor INTEGER,
                        currencyCode TEXT NOT NULL,
                        isAsset INTEGER NOT NULL,
                        isLiquid INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        lastUpdatedTimestamp INTEGER NOT NULL,
                        notes TEXT NOT NULL,
                        isArchived INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_records_category ON financial_records(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_records_isAsset ON financial_records(isAsset)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_records_isLiquid ON financial_records(isLiquid)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_records_isArchived ON financial_records(isArchived)")
            }
        }

        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN isSystemDelivered INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN systemDeliveredAt INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN deliveryError TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Provider balance metadata — new columns are nullable or carry safe defaults
                // so existing financial_records rows continue working without modification.
                db.execSQL("ALTER TABLE financial_records ADD COLUMN balanceReportedByProvider INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE financial_records ADD COLUMN balanceReportedAt INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE financial_records ADD COLUMN providerStatus TEXT NOT NULL DEFAULT 'MANUAL'")
            }
        }

        val MIGRATION_9_10 = object : androidx.room.migration.Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE credit_cards ADD COLUMN cardholderName TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_10_11 = object : androidx.room.migration.Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN eventClassification TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN transactionStatus TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN merchantOrSender TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN accountOrCardIdentifier TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_11_12 = object : androidx.room.migration.Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS financial_vault_documents (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        documentType TEXT NOT NULL,
                        institutionName TEXT NOT NULL,
                        accountOrPolicyNumberMasked TEXT,
                        originalLocation TEXT NOT NULL,
                        linkedCardId TEXT,
                        linkedFinancialRecordId TEXT,
                        linkedAccountName TEXT,
                        fileUri TEXT,
                        encryptedPayload TEXT,
                        isEncrypted INTEGER NOT NULL,
                        issueDate INTEGER,
                        expiryDate INTEGER,
                        hasReminder INTEGER NOT NULL,
                        reminderDate INTEGER,
                        isSharedWithLegacyPartner INTEGER NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_vault_documents_category ON financial_vault_documents(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_vault_documents_linkedCardId ON financial_vault_documents(linkedCardId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_vault_documents_linkedFinancialRecordId ON financial_vault_documents(linkedFinancialRecordId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_financial_vault_documents_isSharedWithLegacyPartner ON financial_vault_documents(isSharedWithLegacyPartner)")
            }
        }

        fun getInstance(context: Context): CreditCardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CreditCardDatabase::class.java,
                    "credit_card_manager.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Prepopulate default financial categories
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).categoryDao().insertAll(
                                    Category.DEFAULT_CATEGORIES.map { it.toEntity() }
                                )
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            try {
                                // Centralize & Deduplicate Categories: Ensure default financial categories exist
                                for (defaultCat in Category.DEFAULT_CATEGORIES) {
                                    db.execSQL("INSERT OR IGNORE INTO categories (id, name, iconKey, colorHex, isDefault, isArchived, displayOrder) VALUES ('${defaultCat.id}', '${defaultCat.name}', '${defaultCat.iconKey}', '${defaultCat.colorHex}', 1, 0, ${defaultCat.displayOrder})")
                                }
                            } catch (e: Exception) {
                                // Ignore non-critical onOpen updates
                            }
                        }
                    })
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
                    .apply {
                        if (com.creditcardmanager.app.BuildConfig.DEBUG) {
                            fallbackToDestructiveMigration()
                        }
                    }
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
