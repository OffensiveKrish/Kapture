package com.creditcardmanager.app.data.backup

import android.content.Context
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.security.BackupCryptoEngine
import com.creditcardmanager.app.data.security.DriveBackupCryptoEngine
import androidx.room.withTransaction
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.RecurrenceFrequency
import com.creditcardmanager.app.domain.model.Reconciliation
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.RecurringTransaction
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FullBackupData(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val cards: List<CreditCard>,
    val transactions: List<Transaction>,
    val statements: List<Statement>,
    val payments: List<Payment>,
    val categories: List<Category>,
    val recurring: List<RecurringTransaction>,
    val reconciliations: List<Reconciliation>,
    val emis: List<com.creditcardmanager.app.domain.model.CreditCardEmi> = emptyList(),
    val financialRecords: List<com.creditcardmanager.app.domain.model.FinancialRecord> = emptyList()
)

class BackupManager(private val context: Context) {

    private val db = CreditCardDatabase.getInstance(context)

    suspend fun createBackupJson(): String {
        val cards = db.creditCardDao().getAllCards().map { it.toDomain() }
        val transactions = db.transactionDao().getAllTransactions().map { it.toDomain() }
        val statements = db.statementDao().getAllStatements().map { it.toDomain() }
        val payments = db.paymentDao().getAllPayments().map { it.toDomain() }
        val categories = db.categoryDao().getAllCategories().map { it.toDomain() }
        val recurring = db.recurringTransactionDao().getAllRecurring().map { it.toDomain() }
        val reconciliations = db.reconciliationDao().getAllReconciliationsFlow().first()
        val emis = db.creditCardEmiDao().getAllEmis().map { it.toDomain() }
        val financialRecords = db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("appName", "CreditCardManager")
            put("backupTimestamp", System.currentTimeMillis())
            put("backupDate", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))

            // Cards
            val cardsArray = JSONArray()
            for (c in cards) {
                cardsArray.put(JSONObject().apply {
                    put("id", c.id)
                    put("nickname", c.nickname)
                    put("bankName", c.bankName)
                    put("network", c.network.name)
                    put("cardType", c.cardType)
                    put("lastFourDigits", c.lastFourDigits ?: "")
                    put("colorHex", c.colorHex)
                    put("creditLimitMinor", c.creditLimitMinor)
                    put("statementDayOfMonth", c.statementDayOfMonth)
                    put("dueDateRuleType", c.dueDateRuleType.name)
                    put("dueDateDaysAfterStatement", c.dueDateDaysAfterStatement)
                    put("dueDayOfMonth", c.dueDayOfMonth)
                    put("aprPercentage", c.aprPercentage)
                    put("annualFeeMinor", c.annualFeeMinor)
                    put("annualFeeBillingMonth", c.annualFeeBillingMonth)
                    put("annualFeeWaiverTargetMinor", c.annualFeeWaiverTargetMinor)
                    put("waiverEvaluationPeriodMonths", c.waiverEvaluationPeriodMonths)
                    put("openingBalanceMinor", c.openingBalanceMinor)
                    put("notes", c.notes)
                    put("isArchived", c.isArchived)
                    put("currencyCode", c.currencyCode)
                    put("remindersEnabled", c.remindersEnabled)
                    put("reminderDaysBeforeDue", c.reminderDaysBeforeDue.joinToString(","))
                    put("expiryMonth", c.expiryMonth ?: -1)
                    put("expiryYear", c.expiryYear ?: -1)
                    put("createdAt", c.createdAt)
                    put("updatedAt", c.updatedAt)
                })
            }
            put("cards", cardsArray)

            // Transactions
            val txArray = JSONArray()
            for (tx in transactions) {
                txArray.put(JSONObject().apply {
                    put("id", tx.id)
                    put("cardId", tx.cardId)
                    put("description", tx.description)
                    put("merchantName", tx.merchantName)
                    put("amountMinor", tx.amountMinor)
                    put("currencyCode", tx.currencyCode)
                    put("transactionDate", tx.transactionDate)
                    put("postingDate", tx.postingDate ?: -1L)
                    put("transactionType", tx.transactionType.name)
                    put("categoryId", tx.categoryId)
                    put("statementId", tx.statementId ?: "")
                    put("notes", tx.notes)
                    put("receiptImagePath", tx.receiptImagePath ?: "")
                    put("recurringRuleId", tx.recurringRuleId ?: "")
                    put("reconciliationStatus", tx.reconciliationStatus.name)
                    put("isExcludedFromWaiver", tx.isExcludedFromWaiver)
                    put("createdAt", tx.createdAt)
                    put("updatedAt", tx.updatedAt)
                })
            }
            put("transactions", txArray)

            // Statements
            val stmtArray = JSONArray()
            for (s in statements) {
                stmtArray.put(JSONObject().apply {
                    put("id", s.id)
                    put("cardId", s.cardId)
                    put("statementDate", s.statementDate)
                    put("statementClosingBalanceMinor", s.statementClosingBalanceMinor)
                    put("minimumAmountDueMinor", s.minimumAmountDueMinor)
                    put("paymentDueDate", s.paymentDueDate)
                    put("isSettled", s.isSettled)
                    put("isReconciled", s.isReconciled)
                    put("notes", s.notes)
                    put("createdAt", s.createdAt)
                    put("updatedAt", s.updatedAt)
                })
            }
            put("statements", stmtArray)

            // Payments
            val payArray = JSONArray()
            for (p in payments) {
                payArray.put(JSONObject().apply {
                    put("id", p.id)
                    put("cardId", p.cardId)
                    put("statementId", p.statementId ?: "")
                    put("amountMinor", p.amountMinor)
                    put("paymentDate", p.paymentDate)
                    put("paymentMethod", p.paymentMethod.name)
                    put("paymentReference", p.paymentReference)
                    put("paymentStatus", p.paymentStatus.name)
                    put("notes", p.notes)
                    put("createdAt", p.createdAt)
                })
            }
            put("payments", payArray)

            // Categories
            val catArray = JSONArray()
            for (cat in categories) {
                catArray.put(JSONObject().apply {
                    put("id", cat.id)
                    put("name", cat.name)
                    put("iconKey", cat.iconKey)
                    put("colorHex", cat.colorHex)
                    put("isDefault", cat.isDefault)
                    put("isArchived", cat.isArchived)
                    put("displayOrder", cat.displayOrder)
                })
            }
            put("categories", catArray)

            // Recurring
            val recArray = JSONArray()
            for (r in recurring) {
                recArray.put(JSONObject().apply {
                    put("id", r.id)
                    put("cardId", r.cardId)
                    put("description", r.description)
                    put("merchantName", r.merchantName)
                    put("amountMinor", r.amountMinor)
                    put("categoryId", r.categoryId)
                    put("transactionType", r.transactionType.name)
                    put("frequency", r.frequency.name)
                    put("startDate", r.startDate)
                    put("endDate", r.endDate ?: -1L)
                    put("nextScheduledDate", r.nextScheduledDate)
                    put("isEnabled", r.isEnabled)
                    put("reminderDaysBefore", r.reminderDaysBefore)
                    put("notes", r.notes)
                    put("createdAt", r.createdAt)
                })
            }
            put("recurring", recArray)

            // Reconciliations
            val reconArray = JSONArray()
            for (rc in reconciliations) {
                reconArray.put(JSONObject().apply {
                    put("id", rc.id)
                    put("cardId", rc.cardId)
                    put("statementId", rc.statementId)
                    put("issuerReportedBalanceMinor", rc.issuerReportedBalanceMinor)
                    put("ledgerCalculatedBalanceMinor", rc.ledgerCalculatedBalanceMinor)
                    put("differenceMinor", rc.differenceMinor)
                    put("isCompleted", rc.isCompleted)
                    put("notes", rc.notes)
                    put("createdAt", rc.createdAt)
                })
            }
            put("reconciliations", reconArray)

            // EMIs
            val emiArray = JSONArray()
            for (e in emis) {
                emiArray.put(JSONObject().apply {
                    put("id", e.id)
                    put("cardId", e.cardId)
                    put("originalTransactionId", e.originalTransactionId ?: "")
                    put("merchantOrTitle", e.merchantOrTitle)
                    put("totalPrincipalMinor", e.totalPrincipalMinor)
                    put("tenureMonths", e.tenureMonths)
                    put("annualInterestRate", e.annualInterestRate.toDouble())
                    put("processingFeeMinor", e.processingFeeMinor)
                    put("processingFeeGstMinor", e.processingFeeGstMinor)
                    put("monthlyInstallmentMinor", e.monthlyInstallmentMinor)
                    put("totalInterestMinor", e.totalInterestMinor)
                    put("totalGstMinor", e.totalGstMinor)
                    put("installmentsPaid", e.installmentsPaid)
                    put("startDate", e.startDate)
                    put("nextDueDate", e.nextDueDate)
                    put("status", e.status.name)
                    put("emiType", e.emiType.name)
                    put("notes", e.notes)
                    put("createdAt", e.createdAt)
                    put("updatedAt", e.updatedAt)
                })
            }
            put("emis", emiArray)

            // Personal Finance Records
            val finArray = JSONArray()
            for (fr in financialRecords) {
                finArray.put(JSONObject().apply {
                    put("id", fr.id)
                    put("category", fr.category.name)
                    put("institutionOrIssuer", fr.institutionOrIssuer)
                    put("accountName", fr.accountName)
                    put("accountNumberMasked", fr.accountNumberMasked ?: "")
                    put("currentBalanceMinor", fr.currentBalanceMinor)
                    if (fr.investedAmountMinor != null) put("investedAmountMinor", fr.investedAmountMinor)
                    if (fr.interestRateOrApr != null) put("interestRateOrApr", fr.interestRateOrApr)
                    if (fr.maturityOrDueDate != null) put("maturityOrDueDate", fr.maturityOrDueDate)
                    if (fr.maturityAmountMinor != null) put("maturityAmountMinor", fr.maturityAmountMinor)
                    put("currencyCode", fr.currencyCode)
                    put("isAsset", fr.isAsset)
                    put("isLiquid", fr.isLiquid)
                    put("source", fr.source.name)
                    put("lastUpdatedTimestamp", fr.lastUpdatedTimestamp)
                    put("notes", fr.notes)
                    put("isArchived", fr.isArchived)
                    if (fr.balanceReportedByProvider != null) put("balanceReportedByProvider", fr.balanceReportedByProvider)
                    if (fr.balanceReportedAt != null) put("balanceReportedAt", fr.balanceReportedAt)
                    put("providerStatus", fr.providerStatus.name)
                })
            }
            put("financialRecords", finArray)
        }
        return root.toString(2)
    }

    suspend fun exportBackup(outputStream: OutputStream, password: String?) {
        val json = createBackupJson()
        val data = json.toByteArray(Charsets.UTF_8)
        val payload = if (!password.isNullOrBlank()) {
            DriveBackupCryptoEngine.encryptWithPassphrase(data, password.toCharArray())
        } else {
            data
        }
        outputStream.use { it.write(payload) }
    }

    suspend fun restoreBackup(inputStream: InputStream, password: String?, overwrite: Boolean = false): Int {
        val bytes = inputStream.use { it.readBytes() }
        val jsonBytes = if (!password.isNullOrBlank()) {
            try {
                DriveBackupCryptoEngine.decryptWithPassphrase(bytes, password.toCharArray())
            } catch (e: Exception) {
                // Backward-compatibility fallback to legacy v1 crypto engine
                BackupCryptoEngine.decrypt(bytes, password.toCharArray())
            }
        } else {
            // Strip UTF-8 BOM (0xEF, 0xBB, 0xBF) if present (common in files saved on Windows)
            val cleanBytes = if (bytes.size >= 3 &&
                bytes[0] == 0xEF.toByte() &&
                bytes[1] == 0xBB.toByte() &&
                bytes[2] == 0xBF.toByte()) {
                bytes.copyOfRange(3, bytes.size)
            } else {
                bytes
            }
            val firstNonWhitespace = cleanBytes.firstOrNull { b ->
                val c = b.toInt().toChar()
                !c.isWhitespace()
            }
            if (firstNonWhitespace == '{'.code.toByte()) {
                cleanBytes
            } else {
                throw IllegalArgumentException("Backup appears to be encrypted. Please provide a password.")
            }
        }

        val jsonStr = String(jsonBytes, Charsets.UTF_8)
        val root = JSONObject(jsonStr)

        val schemaVersion = root.optInt("schemaVersion", 1)
        if (schemaVersion > 2) {
            throw IllegalArgumentException("Unsupported backup version: $schemaVersion. Please update the application.")
        }

        var restoredCount = 0

        db.withTransaction {
            if (overwrite) {
                val existingCards = db.creditCardDao().getAllCards()
                for (c in existingCards) {
                    db.transactionDao().deleteByCardId(c.id)
                    db.paymentDao().deleteByCardId(c.id)
                    db.statementDao().deleteByCardId(c.id)
                    db.recurringTransactionDao().deleteByCardId(c.id)
                    db.reconciliationDao().deleteByCardId(c.id)
                    db.creditCardEmiDao().deleteByCardId(c.id)
                    db.creditCardDao().delete(c)
                }
                db.financialRecordDao().deleteAllRecords()
            }

            // Existing records for duplicate-safe merge
            val existingCards = if (!overwrite) db.creditCardDao().getAllCards().map { it.toDomain() } else emptyList()
            val existingTxs = if (!overwrite) db.transactionDao().getAllTransactions().map { it.toDomain() } else emptyList()
            val existingStmts = if (!overwrite) db.statementDao().getAllStatements().map { it.toDomain() } else emptyList()
            val existingPays = if (!overwrite) db.paymentDao().getAllPayments().map { it.toDomain() } else emptyList()
            val existingEmis = if (!overwrite) db.creditCardEmiDao().getAllEmis().map { it.toDomain() } else emptyList()

            val existingCardIds = existingCards.map { it.id }.toSet()
            val existingCardKeys = existingCards.map { "${it.bankName.trim().lowercase()}_${it.nickname.trim().lowercase()}" }.toSet()
            val existingTxIds = existingTxs.map { it.id }.toSet()
            val existingPayIds = existingPays.map { it.id }.toSet()
            val existingStmtIds = existingStmts.map { it.id }.toSet()
            val existingEmiIds = existingEmis.map { it.id }.toSet()
            val cardsArray = root.optJSONArray("cards") ?: JSONArray()
            for (i in 0 until cardsArray.length()) {
                val obj = cardsArray.getJSONObject(i)
                val card = CreditCard(
                    id = obj.getString("id"),
                    nickname = obj.getString("nickname"),
                    bankName = obj.getString("bankName"),
                    network = try { CardNetwork.valueOf(obj.optString("network", "VISA")) } catch (_: Exception) { CardNetwork.VISA },
                    cardType = obj.optString("cardType", "Credit"),
                    lastFourDigits = obj.optString("lastFourDigits", "").ifBlank { null },
                    colorHex = obj.optString("colorHex", "#1E3A8A"),
                    creditLimitMinor = obj.getLong("creditLimitMinor"),
                    statementDayOfMonth = obj.optInt("statementDayOfMonth", 15),
                    dueDateRuleType = try { DueDateRuleType.valueOf(obj.optString("dueDateRuleType", "DAYS_AFTER_STATEMENT")) } catch (_: Exception) { DueDateRuleType.DAYS_AFTER_STATEMENT },
                    dueDateDaysAfterStatement = obj.optInt("dueDateDaysAfterStatement", 20),
                    dueDayOfMonth = obj.optInt("dueDayOfMonth", 5),
                    aprPercentage = obj.optDouble("aprPercentage", 36.0),
                    annualFeeMinor = obj.optLong("annualFeeMinor", 0L),
                    annualFeeBillingMonth = obj.optInt("annualFeeBillingMonth", 1),
                    annualFeeWaiverTargetMinor = obj.optLong("annualFeeWaiverTargetMinor", 0L),
                    waiverEvaluationPeriodMonths = obj.optInt("waiverEvaluationPeriodMonths", 12),
                    openingBalanceMinor = obj.optLong("openingBalanceMinor", 0L),
                    notes = obj.optString("notes", ""),
                    isArchived = obj.optBoolean("isArchived", false),
                    currencyCode = obj.optString("currencyCode", "INR"),
                    remindersEnabled = obj.optBoolean("remindersEnabled", true),
                    reminderDaysBeforeDue = obj.optString("reminderDaysBeforeDue", "7,3,1,0").split(",").mapNotNull { it.trim().toIntOrNull() },
                    expiryMonth = obj.optInt("expiryMonth", -1).takeIf { it in 1..12 },
                    expiryYear = obj.optInt("expiryYear", -1).takeIf { it > 2000 },
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
                val isCardDuplicate = !overwrite && (existingCardIds.contains(card.id) || existingCardKeys.contains("${card.bankName.trim().lowercase()}_${card.nickname.trim().lowercase()}"))
                if (!isCardDuplicate) {
                    db.creditCardDao().insert(card.toEntity())
                    restoredCount++
                } else if (!overwrite && existingCardIds.contains(card.id)) {
                    db.creditCardDao().update(card.toEntity())
                }
            }

            // Restore transactions
            val txArray = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArray.length()) {
                val obj = txArray.getJSONObject(i)
                val tx = Transaction(
                    id = obj.getString("id"),
                    cardId = obj.getString("cardId"),
                    description = obj.getString("description"),
                    merchantName = obj.optString("merchantName", ""),
                    amountMinor = obj.getLong("amountMinor"),
                    currencyCode = obj.optString("currencyCode", "INR"),
                    transactionDate = obj.getLong("transactionDate"),
                    postingDate = if (obj.has("postingDate") && obj.getLong("postingDate") > 0L) obj.getLong("postingDate") else null,
                    transactionType = try { TransactionType.valueOf(obj.optString("transactionType", "PURCHASE")) } catch (_: Exception) { TransactionType.PURCHASE },
                    categoryId = obj.optString("categoryId", "cat_shopping"),
                    statementId = obj.optString("statementId", "").ifBlank { null },
                    notes = obj.optString("notes", ""),
                    receiptImagePath = obj.optString("receiptImagePath", "").ifBlank { null },
                    recurringRuleId = obj.optString("recurringRuleId", "").ifBlank { null },
                    emiId = obj.optString("emiId", "").ifBlank { null },
                    reconciliationStatus = try { ReconciliationStatus.valueOf(obj.optString("reconciliationStatus", "UNVERIFIED")) } catch (_: Exception) { ReconciliationStatus.UNVERIFIED },
                    isExcludedFromWaiver = obj.optBoolean("isExcludedFromWaiver", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
                val isTxDuplicate = !overwrite && (existingTxIds.contains(tx.id) || existingTxs.any { existing ->
                    val exRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(existing.notes)
                    val txRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(tx.notes)
                    if (!exRef.isNullOrBlank() && !txRef.isNullOrBlank()) {
                        existing.cardId == tx.cardId && exRef == txRef
                    } else if (exRef.isNullOrBlank() && txRef.isNullOrBlank()) {
                        existing.cardId == tx.cardId &&
                        existing.amountMinor == tx.amountMinor &&
                        existing.transactionDate == tx.transactionDate &&
                        (existing.merchantName.equals(tx.merchantName, ignoreCase = true) || existing.description.equals(tx.description, ignoreCase = true))
                    } else {
                        false
                    }
                })
                if (!isTxDuplicate) {
                    db.transactionDao().insert(tx.toEntity())
                    restoredCount++
                }
            }

            // Restore payments
            val payArray = root.optJSONArray("payments") ?: JSONArray()
            for (i in 0 until payArray.length()) {
                val obj = payArray.getJSONObject(i)
                val pay = Payment(
                    id = obj.getString("id"),
                    cardId = obj.getString("cardId"),
                    statementId = obj.optString("statementId", "").ifBlank { null },
                    amountMinor = obj.getLong("amountMinor"),
                    paymentDate = obj.getLong("paymentDate"),
                    paymentMethod = try { PaymentMethod.valueOf(obj.optString("paymentMethod", "BANK_TRANSFER")) } catch (_: Exception) { PaymentMethod.BANK_TRANSFER },
                    paymentReference = obj.optString("paymentReference", ""),
                    paymentStatus = try { PaymentStatus.valueOf(obj.optString("paymentStatus", "COMPLETED")) } catch (_: Exception) { PaymentStatus.COMPLETED },
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                val isPayDuplicate = !overwrite && (existingPayIds.contains(pay.id) || existingPays.any { existing ->
                    if (existing.paymentReference.isNotBlank() && pay.paymentReference.isNotBlank()) {
                        existing.cardId == pay.cardId && existing.paymentReference == pay.paymentReference
                    } else {
                        existing.cardId == pay.cardId &&
                        existing.amountMinor == pay.amountMinor &&
                        existing.paymentDate == pay.paymentDate
                    }
                })
                if (!isPayDuplicate) {
                    db.paymentDao().insert(pay.toEntity())
                    restoredCount++
                }
            }

            // Restore statements
            val stmtArray = root.optJSONArray("statements") ?: JSONArray()
            for (i in 0 until stmtArray.length()) {
                val obj = stmtArray.getJSONObject(i)
                val stmt = Statement(
                    id = obj.getString("id"),
                    cardId = obj.getString("cardId"),
                    statementDate = obj.getLong("statementDate"),
                    statementClosingBalanceMinor = obj.getLong("statementClosingBalanceMinor"),
                    minimumAmountDueMinor = obj.getLong("minimumAmountDueMinor"),
                    paymentDueDate = obj.getLong("paymentDueDate"),
                    isSettled = obj.optBoolean("isSettled", false),
                    isReconciled = obj.optBoolean("isReconciled", false),
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
                val isStmtDuplicate = !overwrite && (existingStmtIds.contains(stmt.id) || existingStmts.any { existing ->
                    existing.cardId == stmt.cardId &&
                    existing.statementDate == stmt.statementDate
                })
                if (!isStmtDuplicate) {
                    db.statementDao().insert(stmt.toEntity())
                    restoredCount++
                }
            }

            // Restore categories
            val catArray = root.optJSONArray("categories") ?: JSONArray()
            for (i in 0 until catArray.length()) {
                val obj = catArray.getJSONObject(i)
                val cat = Category(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    iconKey = obj.optString("iconKey", "shopping_bag"),
                    colorHex = obj.optString("colorHex", "#3B82F6"),
                    isDefault = obj.optBoolean("isDefault", false),
                    isArchived = obj.optBoolean("isArchived", false),
                    displayOrder = obj.optInt("displayOrder", 100)
                )
                db.categoryDao().insert(cat.toEntity())
            }

            // Restore recurring rules
            val recArray = root.optJSONArray("recurring") ?: JSONArray()
            for (i in 0 until recArray.length()) {
                val obj = recArray.getJSONObject(i)
                val rec = RecurringTransaction(
                    id = obj.getString("id"),
                    cardId = obj.getString("cardId"),
                    description = obj.getString("description"),
                    merchantName = obj.optString("merchantName", ""),
                    amountMinor = obj.getLong("amountMinor"),
                    categoryId = obj.optString("categoryId", "cat_shopping"),
                    transactionType = try { TransactionType.valueOf(obj.optString("transactionType", "PURCHASE")) } catch (_: Exception) { TransactionType.PURCHASE },
                    frequency = try { RecurrenceFrequency.valueOf(obj.optString("frequency", "MONTHLY")) } catch (_: Exception) { RecurrenceFrequency.MONTHLY },
                    startDate = obj.getLong("startDate"),
                    endDate = if (obj.has("endDate") && obj.getLong("endDate") > 0L) obj.getLong("endDate") else null,
                    nextScheduledDate = obj.getLong("nextScheduledDate"),
                    isEnabled = obj.optBoolean("isEnabled", true),
                    reminderDaysBefore = obj.optInt("reminderDaysBefore", 2),
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                db.recurringTransactionDao().insert(rec.toEntity())
            }

            // Restore EMIs
            val emiArray = root.optJSONArray("emis") ?: JSONArray()
            for (i in 0 until emiArray.length()) {
                val obj = emiArray.getJSONObject(i)
                val emi = com.creditcardmanager.app.domain.model.CreditCardEmi(
                    id = obj.getString("id"),
                    cardId = obj.getString("cardId"),
                    originalTransactionId = obj.optString("originalTransactionId", "").ifBlank { null },
                    merchantOrTitle = obj.getString("merchantOrTitle"),
                    totalPrincipalMinor = obj.getLong("totalPrincipalMinor"),
                    tenureMonths = obj.getInt("tenureMonths"),
                    annualInterestRate = obj.optDouble("annualInterestRate", 0.0).toFloat(),
                    processingFeeMinor = obj.optLong("processingFeeMinor", 0L),
                    processingFeeGstMinor = obj.optLong("processingFeeGstMinor", 0L),
                    monthlyInstallmentMinor = obj.getLong("monthlyInstallmentMinor"),
                    totalInterestMinor = obj.optLong("totalInterestMinor", 0L),
                    totalGstMinor = obj.optLong("totalGstMinor", 0L),
                    installmentsPaid = obj.optInt("installmentsPaid", 0),
                    startDate = obj.getLong("startDate"),
                    nextDueDate = obj.getLong("nextDueDate"),
                    status = try { com.creditcardmanager.app.domain.model.EmiStatus.valueOf(obj.optString("status", "ACTIVE")) } catch (_: Exception) { com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE },
                    emiType = try { com.creditcardmanager.app.domain.model.EmiType.valueOf(obj.optString("emiType", "STANDARD_INTEREST")) } catch (_: Exception) { com.creditcardmanager.app.domain.model.EmiType.STANDARD_INTEREST },
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
                val isEmiDuplicate = !overwrite && (existingEmiIds.contains(emi.id) || existingEmis.any { existing ->
                    existing.cardId == emi.cardId &&
                    existing.totalPrincipalMinor == emi.totalPrincipalMinor &&
                    existing.startDate == emi.startDate
                })
                if (!isEmiDuplicate) {
                    db.creditCardEmiDao().insert(emi.toEntity())
                    restoredCount++
                }
            }

            // Restore Personal Finance Records
            val finArray = root.optJSONArray("financialRecords") ?: root.optJSONArray("financial_records") ?: JSONArray()
            val existingFin = if (!overwrite) db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() } else emptyList()
            val existingFinIds = existingFin.map { it.id }.toSet()
            for (i in 0 until finArray.length()) {
                val obj = finArray.getJSONObject(i)
                val record = com.creditcardmanager.app.domain.model.FinancialRecord(
                    id = obj.getString("id"),
                    category = try { com.creditcardmanager.app.domain.model.FinancialCategory.valueOf(obj.getString("category")) } catch (_: Exception) { com.creditcardmanager.app.domain.model.FinancialCategory.OTHER },
                    institutionOrIssuer = obj.getString("institutionOrIssuer"),
                    accountName = obj.getString("accountName"),
                    accountNumberMasked = obj.optString("accountNumberMasked", "").ifBlank { null },
                    currentBalanceMinor = obj.getLong("currentBalanceMinor"),
                    investedAmountMinor = if (obj.has("investedAmountMinor") && !obj.isNull("investedAmountMinor")) obj.getLong("investedAmountMinor") else null,
                    interestRateOrApr = if (obj.has("interestRateOrApr") && !obj.isNull("interestRateOrApr")) obj.getDouble("interestRateOrApr") else null,
                    maturityOrDueDate = if (obj.has("maturityOrDueDate") && !obj.isNull("maturityOrDueDate")) obj.getLong("maturityOrDueDate") else null,
                    maturityAmountMinor = if (obj.has("maturityAmountMinor") && !obj.isNull("maturityAmountMinor")) obj.getLong("maturityAmountMinor") else null,
                    currencyCode = obj.optString("currencyCode", "INR"),
                    isAsset = obj.optBoolean("isAsset", true),
                    isLiquid = obj.optBoolean("isLiquid", true),
                    source = try { com.creditcardmanager.app.domain.model.FinancialRecordSource.valueOf(obj.optString("source", "MANUAL")) } catch (_: Exception) { com.creditcardmanager.app.domain.model.FinancialRecordSource.MANUAL },
                    lastUpdatedTimestamp = obj.optLong("lastUpdatedTimestamp", System.currentTimeMillis()),
                    notes = obj.optString("notes", ""),
                    isArchived = obj.optBoolean("isArchived", false),
                    balanceReportedByProvider = if (obj.has("balanceReportedByProvider") && !obj.isNull("balanceReportedByProvider")) obj.getLong("balanceReportedByProvider") else null,
                    balanceReportedAt = if (obj.has("balanceReportedAt") && !obj.isNull("balanceReportedAt")) obj.getLong("balanceReportedAt") else null,
                    providerStatus = try { com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.valueOf(obj.optString("providerStatus", "MANUAL")) } catch (_: Exception) { com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.MANUAL }
                )
                if (overwrite || !existingFinIds.contains(record.id)) {
                    db.financialRecordDao().insertRecord(record.toEntity())
                    restoredCount++
                }
            }
        }

        return restoredCount
    }
}
