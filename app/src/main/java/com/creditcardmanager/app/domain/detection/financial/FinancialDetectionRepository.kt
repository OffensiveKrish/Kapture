package com.creditcardmanager.app.domain.detection.financial

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.creditcardmanager.app.data.repository.appSettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

enum class TransactionDetectionMode(val displayName: String) {
    CREDIT_CARDS_ONLY("Credit Cards Only"),
    BANK_ACCOUNTS_ONLY("Bank Accounts Only"),
    BOTH("Both")
}

/**
 * Repository for managing Financial Account Detection settings and scan history.
 */
class FinancialDetectionRepository(private val context: Context) {

    companion object {
        private val KEY_CONTINUOUS_DETECTION = booleanPreferencesKey("financial_continuous_detection_enabled")
        private val KEY_CREDIT_CARD_DETECTION = booleanPreferencesKey("financial_credit_card_detection_enabled")
        private val KEY_BANK_ACCOUNT_DETECTION = booleanPreferencesKey("financial_bank_account_detection_enabled")
        private val KEY_WALLET_DETECTION = booleanPreferencesKey("financial_wallet_detection_enabled")
        private val KEY_DEPOSIT_DETECTION = booleanPreferencesKey("financial_deposit_detection_enabled")
        private val KEY_INVESTMENT_DETECTION = booleanPreferencesKey("financial_investment_detection_enabled")
        private val KEY_OTHER_DETECTION = booleanPreferencesKey("financial_other_detection_enabled")
        private val KEY_DETECTION_HISTORY = stringPreferencesKey("financial_detection_history_json")

        // Dedicated Transaction Detection Preferences
        private val KEY_TX_DETECTION_MODE = stringPreferencesKey("financial_tx_detection_mode")
        private val KEY_CREDIT_CARD_TX_DETECTION = booleanPreferencesKey("financial_credit_card_tx_detection_enabled")
        private val KEY_BANK_ACCOUNT_TX_DETECTION = booleanPreferencesKey("financial_bank_account_tx_detection_enabled")

        fun serializeHistory(items: List<FinancialDetectionHistoryItem>): String {
            val array = JSONArray()
            for (item in items) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("timestamp", item.timestamp)
                    put("scanType", item.scanType.name)
                    if (item.startDate != null) put("startDate", item.startDate)
                    if (item.endDate != null) put("endDate", item.endDate)
                    put("dateRangeLabel", item.dateRangeLabel)
                    put("status", item.status.name)
                    put("scannedCount", item.scannedCount)
                    put("detectedCount", item.detectedCount)
                    put("accountsFoundCount", item.accountsFoundCount)
                    put("cardsFoundCount", item.cardsFoundCount)
                    put("walletsFoundCount", item.walletsFoundCount)
                    put("depositsFoundCount", item.depositsFoundCount)
                    put("investmentsFoundCount", item.investmentsFoundCount)
                    put("otherFoundCount", item.otherFoundCount)
                    put("sourcesChecked", JSONArray(item.sourcesChecked))
                    put("incompleteSources", JSONArray(item.incompleteSources))
                    put("categoriesChecked", JSONArray(item.categoriesChecked))
                    put("summaryMessage", item.summaryMessage)
                    if (item.errorMessage != null) put("errorMessage", item.errorMessage)
                }
                array.put(obj)
            }
            return array.toString()
        }

        fun deserializeHistory(json: String): List<FinancialDetectionHistoryItem> {
            return runCatching {
                val array = JSONArray(json)
                val list = mutableListOf<FinancialDetectionHistoryItem>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val scanTypeName = obj.optString("scanType", FinancialScanType.ALL_TIME.name)
                    val scanType = runCatching { FinancialScanType.valueOf(scanTypeName) }.getOrDefault(FinancialScanType.ALL_TIME)
                    val statusName = obj.optString("status", FinancialScanStatus.COMPLETED.name)
                    val status = runCatching { FinancialScanStatus.valueOf(statusName) }.getOrDefault(FinancialScanStatus.COMPLETED)

                    val sourcesList = mutableListOf<String>()
                    val sourcesArr = obj.optJSONArray("sourcesChecked")
                    if (sourcesArr != null) {
                        for (j in 0 until sourcesArr.length()) {
                            sourcesList.add(sourcesArr.getString(j))
                        }
                    }

                    val incompleteList = mutableListOf<String>()
                    val incompleteArr = obj.optJSONArray("incompleteSources")
                    if (incompleteArr != null) {
                        for (j in 0 until incompleteArr.length()) {
                            incompleteList.add(incompleteArr.getString(j))
                        }
                    }

                    val categoriesList = mutableListOf<String>()
                    val categoriesArr = obj.optJSONArray("categoriesChecked")
                    if (categoriesArr != null) {
                        for (j in 0 until categoriesArr.length()) {
                            categoriesList.add(categoriesArr.getString(j))
                        }
                    }

                    list.add(
                        FinancialDetectionHistoryItem(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            scanType = scanType,
                            startDate = if (obj.has("startDate")) obj.getLong("startDate") else null,
                            endDate = if (obj.has("endDate")) obj.getLong("endDate") else null,
                            dateRangeLabel = obj.optString("dateRangeLabel", "Historical Scan"),
                            status = status,
                            scannedCount = obj.optInt("scannedCount", 0),
                            detectedCount = obj.optInt("detectedCount", 0),
                            accountsFoundCount = obj.optInt("accountsFoundCount", 0),
                            cardsFoundCount = obj.optInt("cardsFoundCount", 0),
                            walletsFoundCount = obj.optInt("walletsFoundCount", 0),
                            depositsFoundCount = obj.optInt("depositsFoundCount", 0),
                            investmentsFoundCount = obj.optInt("investmentsFoundCount", 0),
                            otherFoundCount = obj.optInt("otherFoundCount", 0),
                            sourcesChecked = sourcesList,
                            incompleteSources = incompleteList,
                            categoriesChecked = categoriesList,
                            summaryMessage = obj.optString("summaryMessage", ""),
                            errorMessage = if (obj.has("errorMessage")) obj.getString("errorMessage") else null
                        )
                    )
                }
                list
            }.getOrDefault(emptyList())
        }
    }

    val transactionDetectionModeFlow: Flow<TransactionDetectionMode> = context.appSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_TX_DETECTION_MODE] ?: TransactionDetectionMode.BOTH.name
        runCatching { TransactionDetectionMode.valueOf(raw) }.getOrDefault(TransactionDetectionMode.BOTH)
    }

    suspend fun setTransactionDetectionPreferences(creditCardEnabled: Boolean, bankAccountEnabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_CREDIT_CARD_TX_DETECTION] = creditCardEnabled
            prefs[KEY_BANK_ACCOUNT_TX_DETECTION] = bankAccountEnabled
            prefs[KEY_TX_DETECTION_MODE] = when {
                creditCardEnabled && bankAccountEnabled -> TransactionDetectionMode.BOTH.name
                creditCardEnabled -> TransactionDetectionMode.CREDIT_CARDS_ONLY.name
                bankAccountEnabled -> TransactionDetectionMode.BANK_ACCOUNTS_ONLY.name
                else -> TransactionDetectionMode.BOTH.name
            }
        }
    }

    suspend fun setTransactionDetectionMode(mode: TransactionDetectionMode) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_TX_DETECTION_MODE] = mode.name
            when (mode) {
                TransactionDetectionMode.CREDIT_CARDS_ONLY -> {
                    prefs[KEY_CREDIT_CARD_TX_DETECTION] = true
                    prefs[KEY_BANK_ACCOUNT_TX_DETECTION] = false
                }
                TransactionDetectionMode.BANK_ACCOUNTS_ONLY -> {
                    prefs[KEY_CREDIT_CARD_TX_DETECTION] = false
                    prefs[KEY_BANK_ACCOUNT_TX_DETECTION] = true
                }
                TransactionDetectionMode.BOTH -> {
                    prefs[KEY_CREDIT_CARD_TX_DETECTION] = true
                    prefs[KEY_BANK_ACCOUNT_TX_DETECTION] = true
                }
            }
        }
    }

    val isCreditCardTxEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_CREDIT_CARD_TX_DETECTION] ?: true
    }

    suspend fun setCreditCardTxDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_CREDIT_CARD_TX_DETECTION] = enabled
            val bankEnabled = prefs[KEY_BANK_ACCOUNT_TX_DETECTION] ?: true
            prefs[KEY_TX_DETECTION_MODE] = when {
                enabled && bankEnabled -> TransactionDetectionMode.BOTH.name
                enabled -> TransactionDetectionMode.CREDIT_CARDS_ONLY.name
                bankEnabled -> TransactionDetectionMode.BANK_ACCOUNTS_ONLY.name
                else -> TransactionDetectionMode.BOTH.name
            }
        }
    }

    val isBankAccountTxEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_BANK_ACCOUNT_TX_DETECTION] ?: true
    }

    suspend fun setBankAccountTxDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_BANK_ACCOUNT_TX_DETECTION] = enabled
            val ccEnabled = prefs[KEY_CREDIT_CARD_TX_DETECTION] ?: true
            prefs[KEY_TX_DETECTION_MODE] = when {
                ccEnabled && enabled -> TransactionDetectionMode.BOTH.name
                ccEnabled -> TransactionDetectionMode.CREDIT_CARDS_ONLY.name
                enabled -> TransactionDetectionMode.BANK_ACCOUNTS_ONLY.name
                else -> TransactionDetectionMode.BOTH.name
            }
        }
    }

    val isContinuousDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_CONTINUOUS_DETECTION] ?: false
    }

    suspend fun setContinuousDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_CONTINUOUS_DETECTION] = enabled
        }
    }

    val isCreditCardDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_CREDIT_CARD_DETECTION] ?: true
    }

    suspend fun setCreditCardDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_CREDIT_CARD_DETECTION] = enabled
        }
    }

    val isBankAccountDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_BANK_ACCOUNT_DETECTION] ?: true
    }

    suspend fun setBankAccountDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_BANK_ACCOUNT_DETECTION] = enabled
        }
    }

    val isWalletDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_WALLET_DETECTION] ?: true
    }

    suspend fun setWalletDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_WALLET_DETECTION] = enabled
        }
    }

    val isDepositDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_DEPOSIT_DETECTION] ?: true
    }

    suspend fun setDepositDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_DEPOSIT_DETECTION] = enabled
        }
    }

    val isInvestmentDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_INVESTMENT_DETECTION] ?: true
    }

    suspend fun setInvestmentDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_INVESTMENT_DETECTION] = enabled
        }
    }

    val isOtherDetectionEnabledFlow: Flow<Boolean> = context.appSettingsDataStore.data.map { prefs ->
        prefs[KEY_OTHER_DETECTION] ?: true
    }

    suspend fun setOtherDetectionEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { prefs ->
            prefs[KEY_OTHER_DETECTION] = enabled
        }
    }

    val scanHistoryFlow: Flow<List<FinancialDetectionHistoryItem>> = context.appSettingsDataStore.data.map { prefs ->
        val rawJson = prefs[KEY_DETECTION_HISTORY] ?: return@map emptyList()
        deserializeHistory(rawJson)
    }

    suspend fun recordScanHistory(item: FinancialDetectionHistoryItem) {
        context.appSettingsDataStore.edit { prefs ->
            val rawJson = prefs[KEY_DETECTION_HISTORY] ?: "[]"
            val existing = deserializeHistory(rawJson).toMutableList()
            // Prepend new item and keep up to 25 recent scan records
            existing.add(0, item)
            val trimmed = existing.take(25)
            prefs[KEY_DETECTION_HISTORY] = serializeHistory(trimmed)
        }
    }

    suspend fun clearHistory() {
        context.appSettingsDataStore.edit { prefs ->
            prefs.remove(KEY_DETECTION_HISTORY)
        }
    }
}
