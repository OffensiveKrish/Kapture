package com.creditcardmanager.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creditcardmanager.app.data.local.CreditCardDatabase
import androidx.room.withTransaction
import com.creditcardmanager.app.data.local.entity.TransactionEntity
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CurrencyConfig
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Reconciliation
import com.creditcardmanager.app.domain.model.RecurringTransaction
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.appSettingsDataStore by preferencesDataStore(name = "app_user_settings")

class CreditCardRepository(private val db: CreditCardDatabase) {
    val cardsFlow: Flow<List<CreditCard>> = db.creditCardDao().getAllCardsFlow().map { list -> list.map { it.toDomain() } }

    suspend fun getAllCards(): List<CreditCard> = db.creditCardDao().getAllCards().map { it.toDomain() }
    suspend fun getCardById(id: String): CreditCard? = db.creditCardDao().getCardById(id)?.toDomain()
    fun getCardByIdFlow(id: String): Flow<CreditCard?> = db.creditCardDao().getCardByIdFlow(id).map { it?.toDomain() }

    suspend fun saveCard(card: CreditCard) = db.creditCardDao().insert(card.toEntity())
    suspend fun updateCard(card: CreditCard) = db.creditCardDao().update(card.toEntity())
    suspend fun setArchived(id: String, archived: Boolean) = db.creditCardDao().setArchived(id, archived)

    suspend fun deleteCardSafely(cardId: String, deleteHistory: Boolean) {
        if (deleteHistory) {
            db.transactionDao().deleteByCardId(cardId)
            db.paymentDao().deleteByCardId(cardId)
            db.statementDao().deleteByCardId(cardId)
            db.recurringTransactionDao().deleteByCardId(cardId)
            db.reconciliationDao().deleteByCardId(cardId)
            db.creditCardEmiDao().deleteByCardId(cardId)
            db.creditCardDao().deleteById(cardId)
        } else {
            // When user chooses to preserve financial history, archive the card rather than hard-deleting,
            // preventing broken foreign keys and orphaned transactions in the database.
            db.creditCardDao().setArchived(cardId, true)
        }
    }
}

class TransactionRepository(private val db: CreditCardDatabase) {
    val transactionsFlow: Flow<List<Transaction>> = db.transactionDao().getAllTransactionsFlow().map { list -> list.map { it.toDomain() } }

    fun getTransactionsForCardFlow(cardId: String): Flow<List<Transaction>> =
        db.transactionDao().getTransactionsForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    fun getTransactionsForStatementFlow(statementId: String): Flow<List<Transaction>> =
        db.transactionDao().getTransactionsForStatementFlow(statementId).map { list -> list.map { it.toDomain() } }

    suspend fun getAllTransactions(): List<Transaction> = db.transactionDao().getAllTransactions().map { it.toDomain() }
    suspend fun getTransactionsForCard(cardId: String): List<Transaction> = db.transactionDao().getTransactionsForCard(cardId).map { it.toDomain() }
    suspend fun getTransactionById(id: String): Transaction? = db.transactionDao().getTransactionById(id)?.toDomain()
    suspend fun saveTransaction(transaction: Transaction) = db.transactionDao().insert(transaction.toEntity())
    suspend fun saveTransactions(transactions: List<Transaction>) = db.transactionDao().insertAll(transactions.map { it.toEntity() })
    suspend fun deleteTransaction(id: String) = db.transactionDao().deleteById(id)

    suspend fun purgeDuplicateTransactions(): Int {
        val all = db.transactionDao().getAllTransactions().sortedBy { it.transactionDate }
        val seen = mutableListOf<TransactionEntity>()
        var purged = 0
        for (tx in all) {
            val isDuplicate = seen.any { existing: TransactionEntity ->
                val existingRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(existing.notes)
                val txRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(tx.notes)

                if (!existingRef.isNullOrBlank() && !txRef.isNullOrBlank()) {
                    // Both have confirmed reference numbers: ONLY duplicate if the reference numbers match
                    existingRef == txRef
                } else if (existingRef.isNullOrBlank() && txRef.isNullOrBlank()) {
                    // Neither has reference number: only duplicate if exact same card, amount, type, timestamp, and notes
                    existing.cardId == tx.cardId &&
                    existing.amountMinor == tx.amountMinor &&
                    existing.transactionType == tx.transactionType &&
                    existing.transactionDate == tx.transactionDate &&
                    existing.merchantName == tx.merchantName &&
                    existing.notes == tx.notes
                } else {
                    // One has a reference and the other doesn't: preserve both
                    false
                }
            }
            if (isDuplicate) {
                db.transactionDao().deleteById(tx.id)
                purged++
            } else {
                seen.add(tx)
            }
        }
        return purged
    }
}

class StatementRepository(private val db: CreditCardDatabase) {
    val statementsFlow: Flow<List<Statement>> = db.statementDao().getAllStatementsFlow().map { list -> list.map { it.toDomain() } }

    fun getStatementsForCardFlow(cardId: String): Flow<List<Statement>> =
        db.statementDao().getStatementsForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    suspend fun getAllStatements(): List<Statement> = db.statementDao().getAllStatements().map { it.toDomain() }
    suspend fun getStatementsForCard(cardId: String): List<Statement> = db.statementDao().getStatementsForCard(cardId).map { it.toDomain() }
    suspend fun getStatementById(id: String): Statement? = db.statementDao().getStatementById(id)?.toDomain()
    suspend fun saveStatement(statement: Statement) {
        val existingList = db.statementDao().getStatementsForCard(statement.cardId)
        val duplicate = existingList.firstOrNull { stmt ->
            stmt.id == statement.id ||
                    kotlin.math.abs(stmt.statementDate - statement.statementDate) < (15L * 24 * 60 * 60 * 1000L)
        }
        if (duplicate != null) {
            val canonical = statement.copy(id = duplicate.id)
            db.statementDao().update(canonical.toEntity())
        } else {
            db.statementDao().insert(statement.toEntity())
        }
    }

    /**
     * Atomically persists a generated statement along with all included transactions and EMI installments.
     * Prevents partial updates or inconsistent Billed/Unbilled states.
     */
    suspend fun saveStatementWithTransactions(
        statement: Statement,
        updatedTransactions: List<Transaction>,
        newEmiInstallmentTransactions: List<Transaction> = emptyList(),
        updatedEmis: List<com.creditcardmanager.app.domain.model.CreditCardEmi> = emptyList()
    ) = db.withTransaction {
        val existingList = db.statementDao().getStatementsForCard(statement.cardId)
        val duplicate = existingList.firstOrNull { stmt ->
            stmt.id == statement.id ||
                    kotlin.math.abs(stmt.statementDate - statement.statementDate) < (15L * 24 * 60 * 60 * 1000L)
        }
        val canonicalId = duplicate?.id ?: statement.id
        val canonicalStatement = statement.copy(id = canonicalId)

        if (duplicate != null) {
            db.statementDao().update(canonicalStatement.toEntity())
        } else {
            db.statementDao().insert(canonicalStatement.toEntity())
        }

        if (updatedTransactions.isNotEmpty()) {
            val txEntities = updatedTransactions.map { tx ->
                tx.copy(
                    statementId = canonicalId,
                    reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.VERIFIED,
                    updatedAt = System.currentTimeMillis()
                ).toEntity()
            }
            db.transactionDao().insertAll(txEntities)
        }

        if (newEmiInstallmentTransactions.isNotEmpty()) {
            val emiTxEntities = newEmiInstallmentTransactions.map { tx ->
                tx.copy(
                    statementId = canonicalId,
                    reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.VERIFIED,
                    updatedAt = System.currentTimeMillis()
                ).toEntity()
            }
            db.transactionDao().insertAll(emiTxEntities)
        }

        for (emi in updatedEmis) {
            db.creditCardEmiDao().update(emi.toEntity())
        }
    }

    suspend fun unlinkTransactionsFromStatement(statementId: String) = db.withTransaction {
        val txs = db.transactionDao().getAllTransactions().filter { it.statementId == statementId }
        if (txs.isNotEmpty()) {
            val unlinked = txs.map {
                it.copy(
                    statementId = null,
                    reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.UNVERIFIED,
                    updatedAt = System.currentTimeMillis()
                )
            }
            db.transactionDao().insertAll(unlinked)
        }
    }

    suspend fun syncTransactionsToStatement(statementId: String, transactionIds: List<String>) = db.withTransaction {
        val txs = db.transactionDao().getAllTransactions().filter { it.id in transactionIds }
        if (txs.isNotEmpty()) {
            val linked = txs.map {
                it.copy(
                    statementId = statementId,
                    reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.VERIFIED,
                    updatedAt = System.currentTimeMillis()
                )
            }
            db.transactionDao().insertAll(linked)
        }
    }

    suspend fun updateStatement(statement: Statement) = db.statementDao().update(statement.toEntity())
    suspend fun deleteStatement(id: String) = db.withTransaction {
        // 1. Process all transactions linked to this statement
        val txs = db.transactionDao().getAllTransactions().filter { it.statementId == id }
        for (tx in txs) {
            if (tx.transactionType == com.creditcardmanager.app.domain.model.TransactionType.EMI_INSTALLMENT) {
                // Delete auto-generated EMI installment transaction
                db.transactionDao().deleteById(tx.id)
                // Roll back EMI installmentsPaid
                tx.emiId?.let { emiId ->
                    val emi = db.creditCardEmiDao().getById(emiId)
                    if (emi != null && emi.installmentsPaid > 0) {
                        db.creditCardEmiDao().update(
                            emi.copy(
                                installmentsPaid = (emi.installmentsPaid - 1).coerceAtLeast(0),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            } else {
                // Restore regular transaction to unbilled
                db.transactionDao().update(
                    tx.copy(
                        statementId = null,
                        reconciliationStatus = com.creditcardmanager.app.domain.model.ReconciliationStatus.UNVERIFIED,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }

        // 2. Unlink any payments linked to this statement
        val payments = db.paymentDao().getAllPayments().filter { it.statementId == id }
        for (payment in payments) {
            db.paymentDao().update(
                payment.copy(
                    statementId = null
                )
            )
        }

        // 3. Delete the statement itself
        db.statementDao().deleteById(id)
    }
}

class PaymentRepository(private val db: CreditCardDatabase) {
    val paymentsFlow: Flow<List<Payment>> = db.paymentDao().getAllPaymentsFlow().map { list -> list.map { it.toDomain() } }

    fun getPaymentsForCardFlow(cardId: String): Flow<List<Payment>> =
        db.paymentDao().getPaymentsForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    fun getPaymentsForStatementFlow(statementId: String): Flow<List<Payment>> =
        db.paymentDao().getPaymentsForStatementFlow(statementId).map { list -> list.map { it.toDomain() } }

    suspend fun getAllPayments(): List<Payment> = db.paymentDao().getAllPayments().map { it.toDomain() }
    suspend fun getPaymentsForCard(cardId: String): List<Payment> = db.paymentDao().getPaymentsForCard(cardId).map { it.toDomain() }
    suspend fun getPaymentById(id: String): Payment? = db.paymentDao().getPaymentById(id)?.toDomain()
    suspend fun savePayment(payment: Payment) = db.paymentDao().insert(payment.toEntity())
    suspend fun updatePayment(payment: Payment) = db.paymentDao().update(payment.toEntity())
    suspend fun deletePayment(id: String) = db.paymentDao().deleteById(id)
}

class CategoryRepository(private val db: CreditCardDatabase) {
    val categoriesFlow: Flow<List<Category>> = db.categoryDao().getAllCategoriesFlow().map { list -> list.map { it.toDomain() } }

    suspend fun getAllCategories(): List<Category> = db.categoryDao().getAllCategories().map { it.toDomain() }
    suspend fun saveCategory(category: Category) = db.categoryDao().insert(category.toEntity())
    suspend fun updateCategory(category: Category) = db.categoryDao().update(category.toEntity())
    suspend fun deleteCategory(id: String) = db.categoryDao().deleteById(id)
}

class RecurringTransactionRepository(private val db: CreditCardDatabase) {
    val recurringFlow: Flow<List<RecurringTransaction>> = db.recurringTransactionDao().getAllRecurringFlow().map { list -> list.map { it.toDomain() } }

    fun getRecurringForCardFlow(cardId: String): Flow<List<RecurringTransaction>> =
        db.recurringTransactionDao().getRecurringForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    suspend fun saveRecurring(rule: RecurringTransaction) = db.recurringTransactionDao().insert(rule.toEntity())
    suspend fun setEnabled(id: String, enabled: Boolean) = db.recurringTransactionDao().setEnabled(id, enabled)
    suspend fun deleteRecurring(id: String) = db.recurringTransactionDao().deleteById(id)
}

class ReconciliationRepository(private val db: CreditCardDatabase) {
    val reconciliationsFlow: Flow<List<Reconciliation>> = db.reconciliationDao().getAllReconciliationsFlow().map { list -> list.map { it.toDomain() } }

    fun getForCardFlow(cardId: String): Flow<List<Reconciliation>> =
        db.reconciliationDao().getReconciliationsForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    suspend fun saveReconciliation(rec: Reconciliation) = db.reconciliationDao().insert(rec.toEntity())
    suspend fun deleteReconciliation(id: String) = db.reconciliationDao().deleteById(id)
}

class EmiRepository(private val db: CreditCardDatabase) {
    val emisFlow: Flow<List<com.creditcardmanager.app.domain.model.CreditCardEmi>> =
        db.creditCardEmiDao().getAllEmisFlow().map { list -> list.map { it.toDomain() } }

    fun getEmisForCardFlow(cardId: String): Flow<List<com.creditcardmanager.app.domain.model.CreditCardEmi>> =
        db.creditCardEmiDao().getEmisForCardFlow(cardId).map { list -> list.map { it.toDomain() } }

    suspend fun getAllEmis(): List<com.creditcardmanager.app.domain.model.CreditCardEmi> =
        db.creditCardEmiDao().getAllEmis().map { it.toDomain() }

    suspend fun getEmisForCard(cardId: String): List<com.creditcardmanager.app.domain.model.CreditCardEmi> =
        db.creditCardEmiDao().getEmisForCard(cardId).map { it.toDomain() }

    suspend fun getEmiById(id: String): com.creditcardmanager.app.domain.model.CreditCardEmi? =
        db.creditCardEmiDao().getById(id)?.toDomain()

    fun getEmiByIdFlow(id: String): Flow<com.creditcardmanager.app.domain.model.CreditCardEmi?> =
        db.creditCardEmiDao().getByIdFlow(id).map { it?.toDomain() }

    suspend fun saveEmi(emi: com.creditcardmanager.app.domain.model.CreditCardEmi) =
        db.creditCardEmiDao().insert(emi.toEntity())

    suspend fun updateEmi(emi: com.creditcardmanager.app.domain.model.CreditCardEmi) =
        db.creditCardEmiDao().update(emi.toEntity())

    suspend fun deleteEmi(id: String) =
        db.creditCardEmiDao().deleteById(id)
}

class SettingsRepository(private val context: Context) {
    companion object {
        private val KEY_THEME = stringPreferencesKey("app_theme")
        private val KEY_CURRENCY_CODE = stringPreferencesKey("app_currency_code")
        private val KEY_CURRENCY_SYMBOL = stringPreferencesKey("app_currency_symbol")
        private val KEY_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")

        // 8 Notification Categories (All enabled by default)
        private val KEY_NOTIF_TX_DETECTION = booleanPreferencesKey("notif_cat_tx_detection")
        private val KEY_NOTIF_PAYMENT_CONFIRMATION = booleanPreferencesKey("notif_cat_payment_confirmation")
        private val KEY_NOTIF_STATEMENT_GEN = booleanPreferencesKey("notif_cat_statement_gen")
        private val KEY_NOTIF_DUE_DATES = booleanPreferencesKey("notif_cat_due_dates")
        private val KEY_NOTIF_OVERDUE_BILLS = booleanPreferencesKey("notif_cat_overdue_bills")
        private val KEY_NOTIF_EMI_REMINDERS = booleanPreferencesKey("notif_cat_emi_reminders")
        private val KEY_NOTIF_SYNC_STATUS = booleanPreferencesKey("notif_cat_sync_status")
        private val KEY_NOTIF_BACKUP_ALERTS = booleanPreferencesKey("notif_cat_backup_alerts")
        private val KEY_NOTIF_UTILIZATION_ALERTS = booleanPreferencesKey("notif_cat_utilization_alerts")
        private val KEY_NOTIF_ASSETS_LIABILITIES = booleanPreferencesKey("notif_cat_assets_liabilities")
        private val KEY_NOTIF_RECOMMENDATIONS = booleanPreferencesKey("notif_cat_recommendations")

        // Quiet Hours Preferences
        private val KEY_QUIET_HOURS_ENABLED = booleanPreferencesKey("notif_quiet_hours_enabled")
        private val KEY_QUIET_HOURS_START_HOUR = intPreferencesKey("notif_quiet_hours_start_hour")
        private val KEY_QUIET_HOURS_END_HOUR = intPreferencesKey("notif_quiet_hours_end_hour")

        // Schedule & Timing Preferences
        private val KEY_SCHEDULE_TIMING_ENABLED = booleanPreferencesKey("notif_schedule_timing_enabled")
        private val KEY_DAILY_REMINDER_TIME_ENABLED = booleanPreferencesKey("notif_daily_reminder_time_enabled")
        private val KEY_ADVANCE_REMINDER_DAYS_ENABLED = booleanPreferencesKey("notif_advance_reminder_days_enabled")
        private val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        private val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        private val KEY_REMINDER_ADVANCE_DAYS = stringPreferencesKey("reminder_advance_days")

        // General & Appearance Preferences
        private val KEY_DISPLAY_DENSITY = stringPreferencesKey("app_display_density")
        private val KEY_FONT_SCALE = stringPreferencesKey("app_font_scale")
        private val KEY_SHOW_DECIMALS = booleanPreferencesKey("app_show_decimals")
        private val KEY_MONTH_START_DAY = intPreferencesKey("app_month_start_day")
        private val KEY_DATE_FORMAT = stringPreferencesKey("app_date_format")
        private val KEY_NUMBER_FORMAT = stringPreferencesKey("app_number_format")
        private val KEY_HAPTIC_FEEDBACK = booleanPreferencesKey("app_haptic_feedback")
        private val KEY_HIDE_AMOUNTS = booleanPreferencesKey("app_hide_amounts")
        private val KEY_SHOW_TIPS = booleanPreferencesKey("app_show_tips")
        private val KEY_AUTO_TAG_LOCATION = booleanPreferencesKey("app_auto_tag_location")

        // Special Features & Automations
        private val KEY_BUSINESS_MODE = booleanPreferencesKey("app_business_mode")
        private val KEY_FINANCIAL_VAULT_ENABLED = booleanPreferencesKey("app_financial_vault_enabled")
        private val KEY_PARTNER_MODE = booleanPreferencesKey("app_partner_mode")
        private val KEY_SMART_AI_SUGGESTIONS = booleanPreferencesKey("app_smart_ai_suggestions")
        private val KEY_AUTO_TRACK_TRANSACTIONS = booleanPreferencesKey("app_auto_track_transactions")
        private val KEY_AUTO_DETECT_ACCOUNTS = booleanPreferencesKey("app_auto_detect_accounts")
        private val KEY_AUTO_DETECT_BALANCES = booleanPreferencesKey("app_auto_detect_balances")

        // Rules & Classification
        private val KEY_EXCLUDE_CARD_PAYMENTS = booleanPreferencesKey("app_exclude_card_payments")
        private val KEY_EXCLUDE_TRANSFERS = booleanPreferencesKey("app_exclude_transfers")

        // Financial Modules
        private val KEY_PERSONAL_FINANCE_ENABLED = booleanPreferencesKey("app_personal_finance_enabled")

        // Local (offline) user profile
        private val KEY_LOCAL_USER_NAME = stringPreferencesKey("local_user_name")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

        // Home Onboarding & Discovery Journey
        private val KEY_HOME_ONBOARDING_DISMISSED = booleanPreferencesKey("home_onboarding_dismissed")
        private val KEY_HOME_ONBOARDING_STEP = intPreferencesKey("home_onboarding_step")
        private val KEY_ACCOUNT_DISCOVERY_COMPLETED = booleanPreferencesKey("account_discovery_completed")
        private val KEY_HISTORICAL_SCAN_COMPLETED = booleanPreferencesKey("historical_scan_completed")
        private val KEY_DISCOVERY_INCLUDE_CARDS = booleanPreferencesKey("discovery_include_cards")
        private val KEY_DISCOVERY_INCLUDE_BANKS = booleanPreferencesKey("discovery_include_banks")
        private val KEY_DISCOVERY_INCLUDE_OTHER = booleanPreferencesKey("discovery_include_other")
        private val KEY_HISTORICAL_INCLUDE_CARDS = booleanPreferencesKey("historical_include_cards")
        private val KEY_HISTORICAL_INCLUDE_BANKS = booleanPreferencesKey("historical_include_banks")
        private val KEY_HISTORICAL_SCAN_PERIOD = stringPreferencesKey("historical_scan_period")
        private val KEY_DISMISSED_RECOMMENDATIONS = stringSetPreferencesKey("dismissed_recommendations")

        // Inbox Suppression for Deleted Detections
        private val KEY_SUPPRESSED_INBOX_SIGNATURES = stringSetPreferencesKey("suppressed_inbox_signatures")

        private val KEY_LAST_SMS_ASSET_SYNC_TIMESTAMP = longPreferencesKey("last_sms_asset_sync_timestamp")
        private val KEY_LAST_GMAIL_ASSET_SYNC_TIMESTAMP = longPreferencesKey("last_gmail_asset_sync_timestamp")
        private val KEY_LAST_AA_ASSET_SYNC_TIMESTAMP = longPreferencesKey("last_aa_asset_sync_timestamp")
        private val KEY_LAST_STATEMENT_ASSET_SYNC_TIMESTAMP = longPreferencesKey("last_statement_asset_sync_timestamp")
        private val KEY_AA_CONSENT_MASKED_MOBILE = stringPreferencesKey("aa_consent_masked_mobile")
        private val KEY_AA_CONSENT_MASKED_PAN = stringPreferencesKey("aa_consent_masked_pan")
        private val KEY_AA_CONSENT_HANDLE = stringPreferencesKey("aa_consent_handle")
        private val KEY_AA_CONSENT_STATUS = stringPreferencesKey("aa_consent_status")
        private val KEY_AA_CONSENT_TIMESTAMP = longPreferencesKey("aa_consent_timestamp")

        // Financial Details Sync
        private val KEY_FINANCIAL_SYNC_DISMISSED = booleanPreferencesKey("financial_sync_dismissed")
    }

    val themeFlow: Flow<AppThemeMode> = context.appSettingsDataStore.data.map { prefs ->
        val name = prefs[KEY_THEME] ?: AppThemeMode.SYSTEM.name
        runCatching { AppThemeMode.valueOf(name) }.getOrDefault(AppThemeMode.SYSTEM)
    }

    val currencyConfigFlow: Flow<CurrencyConfig> = context.appSettingsDataStore.data.map { prefs ->
        val code = prefs[KEY_CURRENCY_CODE] ?: "INR"
        val symbol = prefs[KEY_CURRENCY_SYMBOL] ?: "₹"
        CurrencyConfig(code = code, symbol = symbol)
    }

    val isFirstLaunchFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_FIRST_LAUNCH] ?: true
    }

    val localUserNameFlow: Flow<String> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_LOCAL_USER_NAME] ?: ""
    }

    val isOnboardingCompletedFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    // General & Appearance Flows
    val displayDensityFlow: Flow<com.creditcardmanager.app.domain.model.DisplayDensity> = context.appSettingsDataStore.data.map { prefs ->
        val name = prefs[KEY_DISPLAY_DENSITY] ?: com.creditcardmanager.app.domain.model.DisplayDensity.COMFORTABLE.name
        runCatching { com.creditcardmanager.app.domain.model.DisplayDensity.valueOf(name) }
            .getOrDefault(com.creditcardmanager.app.domain.model.DisplayDensity.COMFORTABLE)
    }

    val fontScaleFlow: Flow<com.creditcardmanager.app.domain.model.FontScaleOption> = context.appSettingsDataStore.data.map { prefs ->
        val name = prefs[KEY_FONT_SCALE] ?: com.creditcardmanager.app.domain.model.FontScaleOption.NORMAL.name
        runCatching { com.creditcardmanager.app.domain.model.FontScaleOption.valueOf(name) }
            .getOrDefault(com.creditcardmanager.app.domain.model.FontScaleOption.NORMAL)
    }

    val showDecimalsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_SHOW_DECIMALS] ?: true
    }

    val monthStartDayFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_MONTH_START_DAY] ?: 1
    }

    val dateFormatFlow: Flow<String> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DATE_FORMAT] ?: "dd MMM yyyy"
    }

    val numberFormatFlow: Flow<String> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NUMBER_FORMAT] ?: "INDIAN"
    }

    val hapticFeedbackFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HAPTIC_FEEDBACK] ?: false
    }

    val hideAmountsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HIDE_AMOUNTS] ?: false
    }

    val showTipsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_SHOW_TIPS] ?: true
    }

    val autoTagLocationFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_AUTO_TAG_LOCATION] ?: false
    }

    // Special Features & Automations Flows
    val businessModeFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_FINANCIAL_VAULT_ENABLED] ?: prefs[KEY_BUSINESS_MODE] ?: false
    }

    val financialVaultFlow: Flow<Boolean> = businessModeFlow

    val partnerModeFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_PARTNER_MODE] ?: false
    }

    val smartAiSuggestionsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_SMART_AI_SUGGESTIONS] ?: true
    }

    val autoTrackTransactionsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_AUTO_TRACK_TRANSACTIONS] ?: true
    }

    val autoDetectAccountsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_AUTO_DETECT_ACCOUNTS] ?: true
    }

    val autoDetectBalancesFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_AUTO_DETECT_BALANCES] ?: true
    }

    val excludeCardPaymentsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_EXCLUDE_CARD_PAYMENTS] ?: true
    }

    val excludeTransfersFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_EXCLUDE_TRANSFERS] ?: true
    }

    val personalFinanceEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_PERSONAL_FINANCE_ENABLED] ?: false
    }

    // 8 Notification Category Flows - all default to TRUE
    val isTxDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_TX_DETECTION] ?: true
    }

    val isPaymentConfirmationEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_PAYMENT_CONFIRMATION] ?: true
    }

    val isStatementGenEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_STATEMENT_GEN] ?: true
    }

    val isDueDatesEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_DUE_DATES] ?: true
    }

    val isOverdueBillsEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_OVERDUE_BILLS] ?: true
    }

    val isEmiRemindersEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_EMI_REMINDERS] ?: true
    }

    val isSyncStatusEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_SYNC_STATUS] ?: true
    }

    val isBackupAlertsEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_BACKUP_ALERTS] ?: true
    }

    val isUtilizationAlertsEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_UTILIZATION_ALERTS] ?: true
    }

    val isAssetsLiabilitiesEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_ASSETS_LIABILITIES] ?: true
    }

    val isRecommendationsEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIF_RECOMMENDATIONS] ?: true
    }

    val isQuietHoursEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_QUIET_HOURS_ENABLED] ?: false
    }

    val quietHoursStartHourFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_QUIET_HOURS_START_HOUR] ?: 22
    }

    val quietHoursEndHourFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_QUIET_HOURS_END_HOUR] ?: 8
    }

    val reminderHourFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_REMINDER_HOUR] ?: 9
    }

    val reminderMinuteFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_REMINDER_MINUTE] ?: 0
    }

    val isScheduleTimingEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_SCHEDULE_TIMING_ENABLED] ?: true
    }

    val isDailyReminderTimeEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DAILY_REMINDER_TIME_ENABLED] ?: true
    }

    val isAdvanceReminderDaysEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_ADVANCE_REMINDER_DAYS_ENABLED] ?: true
    }

    val reminderAdvanceDaysFlow: Flow<Set<Int>> = context.appSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_REMINDER_ADVANCE_DAYS] ?: "7,3,1,0"
        raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    suspend fun setTheme(theme: AppThemeMode) {
        context.appSettingsDataStore.edit { it[KEY_THEME] = theme.name }
    }

    suspend fun setCurrency(code: String, symbol: String) {
        context.appSettingsDataStore.edit {
            it[KEY_CURRENCY_CODE] = code
            it[KEY_CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun setFirstLaunchCompleted() {
        context.appSettingsDataStore.edit { it[KEY_FIRST_LAUNCH] = false }
    }

    suspend fun resetFirstLaunch() {
        context.appSettingsDataStore.edit {
            it[KEY_FIRST_LAUNCH] = true
            it[KEY_ONBOARDING_COMPLETED] = false
        }
    }

    suspend fun setLocalUserName(name: String) {
        context.appSettingsDataStore.edit { it[KEY_LOCAL_USER_NAME] = name.trim() }
    }

    suspend fun setOnboardingCompleted() {
        context.appSettingsDataStore.edit {
            it[KEY_FIRST_LAUNCH] = false
            it[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setDisplayDensity(density: com.creditcardmanager.app.domain.model.DisplayDensity) {
        context.appSettingsDataStore.edit { it[KEY_DISPLAY_DENSITY] = density.name }
    }

    suspend fun setFontScale(scale: com.creditcardmanager.app.domain.model.FontScaleOption) {
        context.appSettingsDataStore.edit { it[KEY_FONT_SCALE] = scale.name }
    }

    suspend fun setShowDecimals(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_SHOW_DECIMALS] = enabled }
    }

    suspend fun setMonthStartDay(day: Int) {
        val clamped = day.coerceIn(1, 28)
        context.appSettingsDataStore.edit { it[KEY_MONTH_START_DAY] = clamped }
    }

    suspend fun setDateFormat(format: String) {
        context.appSettingsDataStore.edit { it[KEY_DATE_FORMAT] = format }
    }

    suspend fun setNumberFormat(format: String) {
        context.appSettingsDataStore.edit { it[KEY_NUMBER_FORMAT] = format }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setHideAmounts(hide: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_HIDE_AMOUNTS] = hide }
    }

    suspend fun setShowTips(show: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_SHOW_TIPS] = show }
    }

    suspend fun setAutoTagLocation(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_TAG_LOCATION] = enabled }
    }

    suspend fun setBusinessMode(enabled: Boolean) {
        setFinancialVaultEnabled(enabled)
    }

    suspend fun setFinancialVaultEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit {
            it[KEY_FINANCIAL_VAULT_ENABLED] = enabled
            it[KEY_BUSINESS_MODE] = enabled
        }
    }

    suspend fun setPartnerMode(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_PARTNER_MODE] = enabled }
    }

    suspend fun setSmartAiSuggestions(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_SMART_AI_SUGGESTIONS] = enabled }
    }

    suspend fun setAutoTrackTransactions(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_TRACK_TRANSACTIONS] = enabled }
    }

    suspend fun setAutoDetectAccounts(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_DETECT_ACCOUNTS] = enabled }
    }

    suspend fun setAutoDetectBalances(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_DETECT_BALANCES] = enabled }
    }

    suspend fun setExcludeCardPayments(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_EXCLUDE_CARD_PAYMENTS] = enabled }
    }

    suspend fun setExcludeTransfers(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_EXCLUDE_TRANSFERS] = enabled }
    }

    suspend fun setPersonalFinanceEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_PERSONAL_FINANCE_ENABLED] = enabled }
    }

    suspend fun restoreDefaultAppearanceSettings() {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_THEME] = AppThemeMode.SYSTEM.name
            prefs[KEY_DISPLAY_DENSITY] = com.creditcardmanager.app.domain.model.DisplayDensity.COMFORTABLE.name
            prefs[KEY_FONT_SCALE] = com.creditcardmanager.app.domain.model.FontScaleOption.NORMAL.name
            prefs[KEY_SHOW_DECIMALS] = true
            prefs[KEY_MONTH_START_DAY] = 1
            prefs[KEY_DATE_FORMAT] = "dd MMM yyyy"
            prefs[KEY_NUMBER_FORMAT] = "INDIAN"
            prefs[KEY_HAPTIC_FEEDBACK] = false
            prefs[KEY_HIDE_AMOUNTS] = false
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.appSettingsDataStore.edit {
            it[KEY_REMINDER_HOUR] = hour
            it[KEY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setScheduleTimingEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit {
            it[KEY_SCHEDULE_TIMING_ENABLED] = enabled
        }
    }

    suspend fun setDailyReminderTimeEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit {
            it[KEY_DAILY_REMINDER_TIME_ENABLED] = enabled
        }
    }

    suspend fun setAdvanceReminderDaysEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit {
            it[KEY_ADVANCE_REMINDER_DAYS_ENABLED] = enabled
        }
    }

    suspend fun setReminderAdvanceDays(days: Set<Int>) {
        context.appSettingsDataStore.edit {
            it[KEY_REMINDER_ADVANCE_DAYS] = days.sortedDescending().joinToString(",")
        }
    }

    suspend fun setTxDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_TX_DETECTION] = enabled }
    }

    suspend fun setPaymentConfirmationEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_PAYMENT_CONFIRMATION] = enabled }
    }

    suspend fun setStatementGenEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_STATEMENT_GEN] = enabled }
    }

    suspend fun setDueDatesEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_DUE_DATES] = enabled }
    }

    suspend fun setOverdueBillsEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_OVERDUE_BILLS] = enabled }
    }

    suspend fun setEmiRemindersEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_EMI_REMINDERS] = enabled }
    }

    suspend fun setSyncStatusEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_SYNC_STATUS] = enabled }
    }

    suspend fun setBackupAlertsEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_BACKUP_ALERTS] = enabled }
    }

    suspend fun setUtilizationAlertsEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_UTILIZATION_ALERTS] = enabled }
    }

    suspend fun setAssetsLiabilitiesEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_ASSETS_LIABILITIES] = enabled }
    }

    suspend fun setRecommendationsEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIF_RECOMMENDATIONS] = enabled }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_QUIET_HOURS_ENABLED] = enabled }
    }

    suspend fun setQuietHoursHours(startHour: Int, endHour: Int) {
        context.appSettingsDataStore.edit {
            it[KEY_QUIET_HOURS_START_HOUR] = startHour
            it[KEY_QUIET_HOURS_END_HOUR] = endHour
        }
    }

    val suppressedInboxSignaturesFlow: Flow<Set<String>> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_SUPPRESSED_INBOX_SIGNATURES] ?: emptySet()
    }

    suspend fun addSuppressedInboxSignatures(signatures: Set<String>) {
        if (signatures.isEmpty()) return
        context.appSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_SUPPRESSED_INBOX_SIGNATURES] ?: emptySet()
            prefs[KEY_SUPPRESSED_INBOX_SIGNATURES] = current + signatures.map { it.trim().lowercase() }
        }
    }

    suspend fun removeSuppressedInboxSignatures(signatures: Set<String>) {
        if (signatures.isEmpty()) return
        context.appSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_SUPPRESSED_INBOX_SIGNATURES] ?: emptySet()
            prefs[KEY_SUPPRESSED_INBOX_SIGNATURES] = current - signatures.map { it.trim().lowercase() }.toSet()
        }
    }

    suspend fun clearSuppressedInboxSignatures() {
        context.appSettingsDataStore.edit { prefs ->
            prefs.remove(KEY_SUPPRESSED_INBOX_SIGNATURES)
        }
    }

    // Asset Discovery & Sync Timestamps
    val lastSmsAssetSyncFlow: Flow<Long?> = context.appSettingsDataStore.data.map { it[KEY_LAST_SMS_ASSET_SYNC_TIMESTAMP] }
    val lastGmailAssetSyncFlow: Flow<Long?> = context.appSettingsDataStore.data.map { it[KEY_LAST_GMAIL_ASSET_SYNC_TIMESTAMP] }
    val lastAaAssetSyncFlow: Flow<Long?> = context.appSettingsDataStore.data.map { it[KEY_LAST_AA_ASSET_SYNC_TIMESTAMP] }
    val lastStatementAssetSyncFlow: Flow<Long?> = context.appSettingsDataStore.data.map { it[KEY_LAST_STATEMENT_ASSET_SYNC_TIMESTAMP] }

    val aaConsentFlow: Flow<com.creditcardmanager.app.domain.finance.AccountAggregatorConsent?> = context.appSettingsDataStore.data.map { prefs ->
        val handle = prefs[KEY_AA_CONSENT_HANDLE] ?: return@map null
        val mobile = prefs[KEY_AA_CONSENT_MASKED_MOBILE] ?: "••••••••••"
        val pan = prefs[KEY_AA_CONSENT_MASKED_PAN] ?: "••••••••••"
        val status = prefs[KEY_AA_CONSENT_STATUS] ?: "ACTIVE"
        val timestamp = prefs[KEY_AA_CONSENT_TIMESTAMP] ?: System.currentTimeMillis()
        com.creditcardmanager.app.domain.finance.AccountAggregatorConsent(
            consentHandle = handle,
            mobileMasked = mobile,
            panMasked = pan,
            selectedFipCategories = listOf("BANK_ACCOUNT", "FIXED_DEPOSIT_GOVT", "INVESTMENTS_GOLD", "OTHER"),
            consentStatus = status,
            authorizedTimestamp = timestamp
        )
    }

    suspend fun updateSourceSyncTimestamp(source: com.creditcardmanager.app.domain.finance.FinancialSyncSource, timestamp: Long) {
        context.appSettingsDataStore.edit { prefs ->
            when (source) {
                com.creditcardmanager.app.domain.finance.FinancialSyncSource.SMS -> prefs[KEY_LAST_SMS_ASSET_SYNC_TIMESTAMP] = timestamp
                com.creditcardmanager.app.domain.finance.FinancialSyncSource.GMAIL -> prefs[KEY_LAST_GMAIL_ASSET_SYNC_TIMESTAMP] = timestamp
                com.creditcardmanager.app.domain.finance.FinancialSyncSource.ACCOUNT_AGGREGATOR -> prefs[KEY_LAST_AA_ASSET_SYNC_TIMESTAMP] = timestamp
                com.creditcardmanager.app.domain.finance.FinancialSyncSource.STATEMENT_IMPORT -> prefs[KEY_LAST_STATEMENT_ASSET_SYNC_TIMESTAMP] = timestamp
                else -> {}
            }
        }
    }

    suspend fun saveAaConsent(consent: com.creditcardmanager.app.domain.finance.AccountAggregatorConsent) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_AA_CONSENT_HANDLE] = consent.consentHandle
            prefs[KEY_AA_CONSENT_MASKED_MOBILE] = consent.mobileMasked
            prefs[KEY_AA_CONSENT_MASKED_PAN] = consent.panMasked
            prefs[KEY_AA_CONSENT_STATUS] = consent.consentStatus
            prefs[KEY_AA_CONSENT_TIMESTAMP] = consent.authorizedTimestamp
        }
    }

    suspend fun revokeAaConsent() {
        context.appSettingsDataStore.edit { prefs ->
            prefs.remove(KEY_AA_CONSENT_HANDLE)
            prefs.remove(KEY_AA_CONSENT_MASKED_MOBILE)
            prefs.remove(KEY_AA_CONSENT_MASKED_PAN)
            prefs.remove(KEY_AA_CONSENT_STATUS)
            prefs.remove(KEY_AA_CONSENT_TIMESTAMP)
        }
    }

    val isFinancialSyncDismissedFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_FINANCIAL_SYNC_DISMISSED] ?: false
    }

    suspend fun setFinancialSyncDismissed(dismissed: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_FINANCIAL_SYNC_DISMISSED] = dismissed }
    }

    // Home Onboarding & Discovery Journey Flows & Helpers
    val isHomeOnboardingDismissedFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HOME_ONBOARDING_DISMISSED] ?: false
    }

    suspend fun setHomeOnboardingDismissed(dismissed: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_HOME_ONBOARDING_DISMISSED] = dismissed }
    }

    val homeOnboardingStepFlow: Flow<Int> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HOME_ONBOARDING_STEP] ?: 0
    }

    suspend fun setHomeOnboardingStep(step: Int) {
        context.appSettingsDataStore.edit { it[KEY_HOME_ONBOARDING_STEP] = step }
    }

    val isAccountDiscoveryCompletedFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_ACCOUNT_DISCOVERY_COMPLETED] ?: false
    }

    suspend fun setAccountDiscoveryCompleted(completed: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_ACCOUNT_DISCOVERY_COMPLETED] = completed }
    }

    val isHistoricalScanCompletedFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HISTORICAL_SCAN_COMPLETED] ?: false
    }

    suspend fun setHistoricalScanCompleted(completed: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_HISTORICAL_SCAN_COMPLETED] = completed }
    }

    val discoveryIncludeCardsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DISCOVERY_INCLUDE_CARDS] ?: true
    }

    val discoveryIncludeBanksFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DISCOVERY_INCLUDE_BANKS] ?: true
    }

    val discoveryIncludeOtherFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DISCOVERY_INCLUDE_OTHER] ?: false
    }

    suspend fun setDiscoveryCategories(includeCards: Boolean, includeBanks: Boolean, includeOther: Boolean) {
        context.appSettingsDataStore.edit {
            it[KEY_DISCOVERY_INCLUDE_CARDS] = includeCards
            it[KEY_DISCOVERY_INCLUDE_BANKS] = includeBanks
            it[KEY_DISCOVERY_INCLUDE_OTHER] = includeOther
        }
    }

    val historicalIncludeCardsFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HISTORICAL_INCLUDE_CARDS] ?: true
    }

    val historicalIncludeBanksFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HISTORICAL_INCLUDE_BANKS] ?: true
    }

    val historicalScanPeriodFlow: Flow<String> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_HISTORICAL_SCAN_PERIOD] ?: "180_DAYS"
    }

    suspend fun setHistoricalScanPreferences(includeCards: Boolean, includeBanks: Boolean, period: String) {
        context.appSettingsDataStore.edit {
            it[KEY_HISTORICAL_INCLUDE_CARDS] = includeCards
            it[KEY_HISTORICAL_INCLUDE_BANKS] = includeBanks
            it[KEY_HISTORICAL_SCAN_PERIOD] = period
        }
    }

    val dismissedRecommendationsFlow: Flow<Set<String>> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DISMISSED_RECOMMENDATIONS] ?: emptySet()
    }

    suspend fun dismissRecommendation(recommendationId: String) {
        context.appSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_DISMISSED_RECOMMENDATIONS] ?: emptySet()
            prefs[KEY_DISMISSED_RECOMMENDATIONS] = current + recommendationId
        }
    }

    suspend fun resetOnboardingJourney() {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_HOME_ONBOARDING_DISMISSED] = false
            prefs[KEY_HOME_ONBOARDING_STEP] = 0
            prefs[KEY_ACCOUNT_DISCOVERY_COMPLETED] = false
            prefs[KEY_HISTORICAL_SCAN_COMPLETED] = false
        }
    }
}

class DetectedTransactionRepository(private val db: CreditCardDatabase) {
    val detectedTransactionsFlow: Flow<List<com.creditcardmanager.app.domain.detection.DetectedTransaction>> =
        db.detectedTransactionDao().getAllDetectedTransactionsFlow().map { list -> list.map { it.toDomain() } }

    fun getDetectedTransactionsByStatusFlow(status: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus): Flow<List<com.creditcardmanager.app.domain.detection.DetectedTransaction>> =
        db.detectedTransactionDao().getDetectedTransactionsByStatusFlow(status).map { list -> list.map { it.toDomain() } }

    val pendingCountFlow: Flow<Int> = db.detectedTransactionDao().getPendingCountFlow()

    suspend fun getAll(): List<com.creditcardmanager.app.domain.detection.DetectedTransaction> =
        db.detectedTransactionDao().getAllDetectedTransactions().map { it.toDomain() }

    suspend fun getById(id: String): com.creditcardmanager.app.domain.detection.DetectedTransaction? =
        db.detectedTransactionDao().getDetectedTransactionById(id)?.toDomain()

    suspend fun findByFingerprint(fingerprint: String): com.creditcardmanager.app.domain.detection.DetectedTransaction? =
        db.detectedTransactionDao().findByFingerprint(fingerprint)?.toDomain()

    suspend fun findSimilarRecent(amountMinor: Long, cardSuffix: String?, txDate: Long): com.creditcardmanager.app.domain.detection.DetectedTransaction? =
        db.detectedTransactionDao().findSimilarRecent(amountMinor, cardSuffix, txDate)?.toDomain()

    suspend fun findByReference(refNumber: String): com.creditcardmanager.app.domain.detection.DetectedTransaction? =
        db.detectedTransactionDao().findByReference(refNumber)?.toDomain()

    suspend fun saveDetectedTransaction(item: com.creditcardmanager.app.domain.detection.DetectedTransaction) =
        db.detectedTransactionDao().insert(item.toEntity())

    suspend fun update(item: com.creditcardmanager.app.domain.detection.DetectedTransaction) =
        db.detectedTransactionDao().update(item.toEntity())

    suspend fun updateStatus(
        id: String,
        status: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus,
        savedTxId: String? = null
    ) = db.detectedTransactionDao().updateStatus(id, status, savedTxId)

    suspend fun updateStatusForIds(
        ids: List<String>,
        status: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
    ) = db.detectedTransactionDao().updateStatusForIds(ids, status)

    suspend fun updateStatusByCurrentStatus(
        currentStatus: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus,
        targetStatus: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
    ) = db.detectedTransactionDao().updateStatusByCurrentStatus(currentStatus, targetStatus)

    suspend fun deleteById(id: String) =
        db.detectedTransactionDao().deleteById(id)

    suspend fun deleteByIds(ids: List<String>) =
        db.detectedTransactionDao().deleteByIds(ids)

    suspend fun cleanupOldDismissed(olderThanMillis: Long) =
        db.detectedTransactionDao().cleanupOldDismissed(olderThanMillis)

    suspend fun dismissPendingForCard(cardId: String) =
        db.detectedTransactionDao().dismissPendingForCard(cardId)
}

