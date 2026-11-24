package com.creditcardmanager.app.data.backup

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import java.io.BufferedReader
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object CsvEngine {

    private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun exportTransactionsToCsv(transactions: List<Transaction>, cardMap: Map<String, CreditCard>): String {
        val sb = StringBuilder()
        sb.append("TransactionId,CardName,Date,Merchant,Description,Type,AmountMinor,AmountFormatted,Category,Notes\n")

        for (tx in transactions) {
            val card = cardMap[tx.cardId]
            val cardName = card?.nickname ?: "Unknown Card"
            val dateStr = DATE_FORMAT.format(Date(tx.transactionDate))
            val amountFormatted = CurrencyFormatter.format(tx.amountMinor, currencyCode = tx.currencyCode)

            sb.append(escapeCsv(tx.id)).append(",")
            sb.append(escapeCsv(cardName)).append(",")
            sb.append(escapeCsv(dateStr)).append(",")
            sb.append(escapeCsv(tx.merchantName)).append(",")
            sb.append(escapeCsv(tx.description)).append(",")
            sb.append(escapeCsv(tx.transactionType.name)).append(",")
            sb.append(tx.amountMinor).append(",")
            sb.append(escapeCsv(amountFormatted)).append(",")
            sb.append(escapeCsv(tx.categoryId)).append(",")
            sb.append(escapeCsv(tx.notes)).append("\n")
        }
        return sb.toString()
    }

    fun exportCardsToCsv(cards: List<CreditCard>): String {
        val sb = StringBuilder()
        sb.append("CardId,BankName,Nickname,Network,LastFour,CreditLimitMinor,StatementDay,DueRule,APR,AnnualFeeMinor\n")
        for (c in cards) {
            sb.append(escapeCsv(c.id)).append(",")
            sb.append(escapeCsv(c.bankName)).append(",")
            sb.append(escapeCsv(c.nickname)).append(",")
            sb.append(escapeCsv(c.network.name)).append(",")
            sb.append(escapeCsv(c.lastFourDigits ?: "")).append(",")
            sb.append(c.creditLimitMinor).append(",")
            sb.append(c.statementDayOfMonth).append(",")
            sb.append(escapeCsv(c.dueDateRuleType.name)).append(",")
            sb.append(c.aprPercentage).append(",")
            sb.append(c.annualFeeMinor).append("\n")
        }
        return sb.toString()
    }

    fun exportPaymentsToCsv(payments: List<Payment>, cardMap: Map<String, CreditCard>): String {
        val sb = StringBuilder()
        sb.append("PaymentId,CardName,Date,AmountMinor,Method,Status,Reference,Notes\n")
        for (p in payments) {
            val card = cardMap[p.cardId]
            val cardName = card?.nickname ?: "Unknown Card"
            val dateStr = DATE_FORMAT.format(Date(p.paymentDate))

            sb.append(escapeCsv(p.id)).append(",")
            sb.append(escapeCsv(cardName)).append(",")
            sb.append(escapeCsv(dateStr)).append(",")
            sb.append(p.amountMinor).append(",")
            sb.append(escapeCsv(p.paymentMethod.name)).append(",")
            sb.append(escapeCsv(p.paymentStatus.name)).append(",")
            sb.append(escapeCsv(p.paymentReference)).append(",")
            sb.append(escapeCsv(p.notes)).append("\n")
        }
        return sb.toString()
    }

    fun exportStatementsToCsv(statements: List<Statement>, cardMap: Map<String, CreditCard>): String {
        val sb = StringBuilder()
        sb.append("StatementId,CardName,ClosingDate,ClosingBalanceMinor,MinDueMinor,DueDate,IsSettled,IsReconciled\n")
        for (s in statements) {
            val card = cardMap[s.cardId]
            val cardName = card?.nickname ?: "Unknown Card"
            val stmtDateStr = DATE_FORMAT.format(Date(s.statementDate))
            val dueDateStr = DATE_FORMAT.format(Date(s.paymentDueDate))

            sb.append(escapeCsv(s.id)).append(",")
            sb.append(escapeCsv(cardName)).append(",")
            sb.append(escapeCsv(stmtDateStr)).append(",")
            sb.append(s.statementClosingBalanceMinor).append(",")
            sb.append(s.minimumAmountDueMinor).append(",")
            sb.append(escapeCsv(dueDateStr)).append(",")
            sb.append(s.isSettled).append(",")
            sb.append(s.isReconciled).append("\n")
        }
        return sb.toString()
    }

    fun parseCsvPreview(csvContent: String): List<List<String>> {
        val reader = BufferedReader(StringReader(csvContent))
        val rows = mutableListOf<List<String>>()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            if (line!!.isNotBlank()) {
                rows.add(parseCsvLine(line!!))
            }
        }
        return rows
    }

    fun importTransactions(
        csvContent: String,
        targetCardId: String,
        descriptionCol: Int,
        amountCol: Int,
        dateCol: Int,
        merchantCol: Int?
    ): List<Transaction> {
        val rows = parseCsvPreview(csvContent)
        if (rows.size <= 1) return emptyList()

        val parsedTransactions = mutableListOf<Transaction>()
        val dataRows = rows.drop(1) // Skip header

        for (row in dataRows) {
            val desc = row.getOrNull(descriptionCol) ?: "Imported Transaction"
            val amountStr = row.getOrNull(amountCol) ?: "0"
            val amountMinor = CurrencyFormatter.parseToMinor(amountStr)
            val dateStr = row.getOrNull(dateCol)
            val merchant = if (merchantCol != null && merchantCol >= 0) row.getOrNull(merchantCol) ?: "" else ""

            val txDate = parseDateFlexible(dateStr)
            val potentialId = row.getOrNull(0)?.trim()
            val txId = if (!potentialId.isNullOrBlank() && potentialId.length >= 8 && potentialId.contains("-")) {
                potentialId
            } else {
                UUID.randomUUID().toString()
            }

            val isCreditOrRefund = amountStr.trim().startsWith("-") ||
                (amountStr.contains("(") && amountStr.contains(")")) ||
                amountStr.contains("CR", ignoreCase = true) ||
                desc.contains("refund", ignoreCase = true) ||
                desc.contains("reversal", ignoreCase = true) ||
                desc.contains("cashback", ignoreCase = true)

            val effectiveType = if (isCreditOrRefund) {
                TransactionType.REFUND
            } else {
                TransactionType.PURCHASE
            }

            if (amountMinor > 0L) {
                parsedTransactions.add(
                    Transaction(
                        id = txId,
                        cardId = targetCardId,
                        description = desc,
                        merchantName = merchant,
                        amountMinor = amountMinor,
                        transactionDate = txDate,
                        transactionType = effectiveType
                    )
                )
            }
        }
        return parsedTransactions
    }

    private fun parseDateFlexible(dateStr: String?): Long {
        if (dateStr.isNullOrBlank()) return System.currentTimeMillis()
        val formats = listOf(
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd", Locale.US),
            SimpleDateFormat("dd/MM/yyyy", Locale.US),
            SimpleDateFormat("dd-MM-yyyy", Locale.US),
            SimpleDateFormat("MM/dd/yyyy", Locale.US)
        )
        for (f in formats) {
            try {
                val d = f.parse(dateStr.trim())
                if (d != null) return d.time
            } catch (_: Exception) {}
        }
        return System.currentTimeMillis()
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '\"') {
                    sb.append('\"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString().trim())
                sb.clear()
            } else {
                sb.append(c)
            }
            i++
        }
        result.add(sb.toString().trim())
        return result
    }
}
