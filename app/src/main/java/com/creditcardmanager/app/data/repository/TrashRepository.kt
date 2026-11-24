package com.creditcardmanager.app.data.repository

import android.content.Context
import com.creditcardmanager.app.domain.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class TrashedTransactionItem(
    val transaction: Transaction,
    val trashedAt: Long = System.currentTimeMillis()
)

class TrashRepository(private val context: Context) {

    private val trashFile: File by lazy {
        File(context.filesDir, "trashed_transactions.json")
    }

    private val _trashedTransactionsFlow = MutableStateFlow<List<TrashedTransactionItem>>(emptyList())
    val trashedTransactionsFlow: Flow<List<TrashedTransactionItem>> = _trashedTransactionsFlow.asStateFlow()

    init {
        loadFromDisk()
    }

    private fun loadFromDisk() {
        try {
            if (!trashFile.exists()) {
                _trashedTransactionsFlow.value = emptyList()
                return
            }
            val jsonStr = trashFile.readText()
            val array = JSONArray(jsonStr)
            val list = mutableListOf<TrashedTransactionItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val txObj = obj.getJSONObject("transaction")
                val tx = Transaction(
                    id = txObj.getString("id"),
                    cardId = txObj.getString("cardId"),
                    description = txObj.getString("description"),
                    merchantName = txObj.optString("merchantName", ""),
                    amountMinor = txObj.getLong("amountMinor"),
                    currencyCode = txObj.optString("currencyCode", "INR"),
                    transactionDate = txObj.getLong("transactionDate"),
                    postingDate = if (txObj.has("postingDate") && !txObj.isNull("postingDate")) txObj.getLong("postingDate") else null,
                    transactionType = runCatching {
                        com.creditcardmanager.app.domain.model.TransactionType.valueOf(txObj.getString("transactionType"))
                    }.getOrDefault(com.creditcardmanager.app.domain.model.TransactionType.PURCHASE),
                    categoryId = txObj.optString("categoryId", "cat_shopping"),
                    statementId = if (txObj.has("statementId") && !txObj.isNull("statementId")) txObj.getString("statementId") else null,
                    notes = txObj.optString("notes", ""),
                    receiptImagePath = if (txObj.has("receiptImagePath") && !txObj.isNull("receiptImagePath")) txObj.getString("receiptImagePath") else null,
                    recurringRuleId = if (txObj.has("recurringRuleId") && !txObj.isNull("recurringRuleId")) txObj.getString("recurringRuleId") else null,
                    emiId = if (txObj.has("emiId") && !txObj.isNull("emiId")) txObj.getString("emiId") else null,
                    isExcludedFromWaiver = txObj.optBoolean("isExcludedFromWaiver", false),
                    createdAt = txObj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = txObj.optLong("updatedAt", System.currentTimeMillis())
                )
                val trashedAt = obj.optLong("trashedAt", System.currentTimeMillis())
                list.add(TrashedTransactionItem(transaction = tx, trashedAt = trashedAt))
            }
            _trashedTransactionsFlow.value = list
        } catch (e: Exception) {
            _trashedTransactionsFlow.value = emptyList()
        }
    }

    private suspend fun persistToDisk() = withContext(Dispatchers.IO) {
        try {
            val array = JSONArray()
            val current = _trashedTransactionsFlow.value
            for (item in current) {
                val obj = JSONObject()
                obj.put("trashedAt", item.trashedAt)

                val tx = item.transaction
                val txObj = JSONObject().apply {
                    put("id", tx.id)
                    put("cardId", tx.cardId)
                    put("description", tx.description)
                    put("merchantName", tx.merchantName)
                    put("amountMinor", tx.amountMinor)
                    put("currencyCode", tx.currencyCode)
                    put("transactionDate", tx.transactionDate)
                    put("postingDate", tx.postingDate)
                    put("transactionType", tx.transactionType.name)
                    put("categoryId", tx.categoryId)
                    put("statementId", tx.statementId)
                    put("notes", tx.notes)
                    put("receiptImagePath", tx.receiptImagePath)
                    put("recurringRuleId", tx.recurringRuleId)
                    put("emiId", tx.emiId)
                    put("isExcludedFromWaiver", tx.isExcludedFromWaiver)
                    put("createdAt", tx.createdAt)
                    put("updatedAt", tx.updatedAt)
                }
                obj.put("transaction", txObj)
                array.put(obj)
            }
            trashFile.writeText(array.toString())
        } catch (e: Exception) {
            // Ignore write failures gracefully
        }
    }

    suspend fun moveToTrash(tx: Transaction) {
        val current = _trashedTransactionsFlow.value.toMutableList()
        current.removeAll { it.transaction.id == tx.id }
        current.add(0, TrashedTransactionItem(tx, System.currentTimeMillis()))
        _trashedTransactionsFlow.value = current
        persistToDisk()
    }

    suspend fun removeFromTrash(txId: String): Transaction? {
        val current = _trashedTransactionsFlow.value.toMutableList()
        val found = current.firstOrNull { it.transaction.id == txId }
        if (found != null) {
            current.remove(found)
            _trashedTransactionsFlow.value = current
            persistToDisk()
            return found.transaction
        }
        return null
    }

    suspend fun restoreFromTrash(txId: String): Transaction? = removeFromTrash(txId)

    suspend fun permanentlyDelete(txId: String) {
        removeFromTrash(txId)
    }

    suspend fun clearTrash() {
        _trashedTransactionsFlow.value = emptyList()
        persistToDisk()
    }

    suspend fun emptyTrash() {
        clearTrash()
    }
}
