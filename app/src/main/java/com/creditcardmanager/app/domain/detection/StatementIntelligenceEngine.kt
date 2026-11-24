package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.regex.Pattern

enum class StatementConfidenceLevel {
    HIGH,   // Valid Total Due, Due Date, and Bank/Card suffix match
    MEDIUM, // Total Due and Due Date identified, but missing statement cutoff or bank
    LOW     // Ambiguous alert or single number
}

data class DetectedStatement(
    val id: String = UUID.randomUUID().toString(),
    val cardSuffix: String?,
    val bankName: String?,
    val statementClosingBalanceMinor: Long,
    val minimumAmountDueMinor: Long,
    val paymentDueDate: Long,
    val statementDate: Long,
    val availableCreditMinor: Long?,
    val creditLimitMinor: Long?,
    val confidence: StatementConfidenceLevel,
    val rawText: String
)

object StatementIntelligenceEngine {

    // Total Amount Due / Total Due / Statement Balance
    private val TOTAL_DUE_PATTERN = Pattern.compile(
        "(?:(?:pay\\s+)?total(?:\\s+amount|\\s+amt)?(?:\\s+due)?|stmt\\s+bal(?:ance)?|closing\\s+bal(?:ance)?|bill\\s+amount|amt\\s+due)(?:[^\\r\\n:]{0,80}?(?:is|:|are|of))?\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    // Minimum Amount Due / Min Due
    private val MIN_DUE_PATTERN = Pattern.compile(
        "(?:min(?:imum)?\\s+(?:amount\\s+|amt\\s+)?due|min\\s+due)(?:[^\\r\\n:]{0,80}?(?:is|:|are|of))?\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    // Payment Due Date / Due Date / Pay by / Pay before
    private val DUE_DATE_PATTERN = Pattern.compile(
        "(?:payment\\s+due\\s+date|due\\s+date|pay\\s+by|due\\s+on|pay\\s+before|\\bby\\b)\\s*[:\\.]?\\s*([0-9]{1,2}[\\s\\-/\\.][A-Za-z0-9]{3,9}[\\s\\-/\\.][0-9]{2,4}|[0-9]{1,2}[\\-/\\.][0-9]{1,2}[\\-/\\.][0-9]{2,4}|[0-9]{1,2}\\s+[A-Za-z]{3,9})",
        Pattern.CASE_INSENSITIVE
    )

    // Statement Date / Statement Generated
    private val STMT_DATE_PATTERN = Pattern.compile(
        "(?:statement\\s+date|stmt\\s+dt|closing\\s+date)\\s*[:\\.]?\\s*([0-9]{1,2}[\\s\\-/\\.][A-Za-z0-9]{3,9}[\\s\\-/\\.][0-9]{2,4}|[0-9]{1,2}[\\-/\\.][0-9]{1,2}[\\-/\\.][0-9]{2,4}|[0-9]{1,2}\\s+[A-Za-z]{3,9})",
        Pattern.CASE_INSENSITIVE
    )

    // Card Suffix Patterns
    private val CARD_SUFFIX_PATTERNS = listOf(
        Pattern.compile("(?:ending(?:\\s+with|\\s+in)?|card(?:\\s+no\\.?)?|xx|x{1,4}|a/c\\s*[*x•]{1,4}|••|•|\\*{1,4})\\s*[:\\.]?\\s*[*x•]{0,4}\\s*([0-9]{2,4})", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?:credit card|sbi card|onecard|amex|kotak card|icici card|hdfc card|axis card|au bank credit card|bandhan bank credit card|rbl bank credit card)\\s+(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:[*x•]{0,4})\\s*([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("card\\s*#?\\s*([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:xx|x|\\*|••)([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:card|ending)\\s*[:\\.]?\\s*([0-9]{4})\\b", Pattern.CASE_INSENSITIVE)
    )

    // Bank Profiles
    private val BANK_MATCHERS = listOf(
        Pair("HDFC Bank", Pattern.compile("\\b(HDFC|HDFCBK|HDFCBN)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("SBI Card", Pattern.compile("\\b(SBI|SBICARD|SBICRD|MYSBIC)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("ICICI Bank", Pattern.compile("\\b(ICICI|ICICIB|ICICIT)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Axis Bank", Pattern.compile("\\b(AXIS|AXISBK)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Kotak Mahindra Bank", Pattern.compile("\\b(KOTAK|KMB)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("American Express", Pattern.compile("\\b(AMEX|AMERICAN EXPRESS)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("OneCard", Pattern.compile("\\b(ONECARD|FPL)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("RBL Bank", Pattern.compile("\\b(RBL|RBLBANK|RBLCRD|RBLBNK)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("IndusInd Bank", Pattern.compile("\\b(INDUSIND|INDUSB)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Yes Bank", Pattern.compile("\\b(YES\\s+BANK|YESBK)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("IDFC FIRST Bank", Pattern.compile("\\b(IDFC|IDFCFIRST|IDFCFB)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Standard Chartered", Pattern.compile("\\b(SCB|STANCHAR|STANDARD CHARTERED)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Citi", Pattern.compile("\\b(CITI|CITIBK)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("HSBC", Pattern.compile("\\b(HSBC)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Federal Bank", Pattern.compile("\\b(FEDERAL|FEDBK|FEDBNK|SCAPIA)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("BOBCARD", Pattern.compile("\\b(BOBCRD|BOBCARD|BANK\\s+OF\\s+BARODA|BOB\\s+CARD)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("AU Small Finance Bank", Pattern.compile("\\b(AU\\s*BANK|AUBANK|AU\\s*SMALL\\s*FINANCE)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("Bandhan Bank", Pattern.compile("\\b(BDNSMS|BANDHAN|BANDHAN\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),
        Pair("slice", Pattern.compile("\\b(SLICE|SLCBNK|SLCEIT)\\b", Pattern.CASE_INSENSITIVE))
    )

    fun parseStatementText(text: String, fallbackTime: Long = System.currentTimeMillis()): DetectedStatement? {
        val trimmed = text.trim()
        if (trimmed.length < 20) return null

        // 1. Total Due
        val totalDueMatcher = TOTAL_DUE_PATTERN.matcher(trimmed)
        var totalDueMinor = 0L
        if (totalDueMatcher.find()) {
            val amtStr = totalDueMatcher.group(1)
            if (amtStr != null) {
                totalDueMinor = CurrencyFormatter.parseToMinor(amtStr)
            }
        }

        // 2. Min Due
        val minDueMatcher = MIN_DUE_PATTERN.matcher(trimmed)
        var minDueMinor = 0L
        if (minDueMatcher.find()) {
            val amtStr = minDueMatcher.group(1)
            if (amtStr != null) {
                minDueMinor = CurrencyFormatter.parseToMinor(amtStr)
            }
        }
        if (minDueMinor == 0L && totalDueMinor > 0L) {
            // Default 5% if min due not explicitly present
            minDueMinor = (totalDueMinor * 0.05).toLong()
        }

        // 3. Due Date
        val dueDateMatcher = DUE_DATE_PATTERN.matcher(trimmed)
        var dueDate = 0L
        if (dueDateMatcher.find()) {
            val dateStr = dueDateMatcher.group(1)
            if (dateStr != null) {
                dueDate = parseDateFlexible(dateStr)
            }
        }
        if (dueDate == 0L) {
            // Default 20 days ahead if not found
            val cal = Calendar.getInstance().apply {
                timeInMillis = fallbackTime
                add(Calendar.DAY_OF_MONTH, 20)
            }
            dueDate = cal.timeInMillis
        }

        // 4. Statement Date
        val stmtDateMatcher = STMT_DATE_PATTERN.matcher(trimmed)
        var stmtDate = 0L
        if (stmtDateMatcher.find()) {
            val dateStr = stmtDateMatcher.group(1)
            if (dateStr != null) {
                stmtDate = parseDateFlexible(dateStr)
            }
        }
        if (stmtDate == 0L) {
            stmtDate = fallbackTime
        }

        // 5. Card Suffix
        var cardSuffix: String? = null
        for (pat in CARD_SUFFIX_PATTERNS) {
            val cardMatcher = pat.matcher(trimmed)
            if (cardMatcher.find()) {
                cardSuffix = cardMatcher.group(1)
                break
            }
        }

        // 6. Bank Name
        var detectedBank: String? = null
        for ((bName, pat) in BANK_MATCHERS) {
            if (pat.matcher(trimmed).find()) {
                detectedBank = bName
                break
            }
        }

        if (totalDueMinor <= 0L) {
            return null // Not a valid statement alert
        }

        // 7. Confidence Level
        val confidence = when {
            cardSuffix != null && dueDate > 0L && totalDueMinor > 0L -> StatementConfidenceLevel.HIGH
            totalDueMinor > 0L && dueDate > 0L -> StatementConfidenceLevel.MEDIUM
            else -> StatementConfidenceLevel.LOW
        }

        return DetectedStatement(
            cardSuffix = cardSuffix,
            bankName = detectedBank,
            statementClosingBalanceMinor = totalDueMinor,
            minimumAmountDueMinor = minDueMinor,
            paymentDueDate = dueDate,
            statementDate = stmtDate,
            availableCreditMinor = null,
            creditLimitMinor = null,
            confidence = confidence,
            rawText = trimmed
        )
    }

    private fun parseDateFlexible(dateStr: String): Long {
        val formats = listOf(
            SimpleDateFormat("dd-MMM-yyyy", Locale.US),
            SimpleDateFormat("dd MMM yyyy", Locale.US),
            SimpleDateFormat("dd/MM/yyyy", Locale.US),
            SimpleDateFormat("dd-MM-yyyy", Locale.US),
            SimpleDateFormat("yyyy-MM-dd", Locale.US),
            SimpleDateFormat("dd-MMM-yy", Locale.US),
            SimpleDateFormat("dd-MM-yy", Locale.US),
            SimpleDateFormat("dd/MM/yy", Locale.US),
            SimpleDateFormat("dd MMM", Locale.US)
        )
        for (f in formats) {
            try {
                val d = f.parse(dateStr.trim())
                if (d != null) {
                    val cal = Calendar.getInstance()
                    val year = cal.get(Calendar.YEAR)
                    val parsedCal = Calendar.getInstance().apply { time = d }
                    if (parsedCal.get(Calendar.YEAR) == 1970) {
                        parsedCal.set(Calendar.YEAR, year)
                    } else if (parsedCal.get(Calendar.YEAR) < 100) {
                        parsedCal.set(Calendar.YEAR, parsedCal.get(Calendar.YEAR) + 2000)
                    }
                    return parsedCal.timeInMillis
                }
            } catch (_: Exception) {}
        }
        return System.currentTimeMillis()
    }

    /**
     * Resolves the matching credit card for a detected statement based on bank name and card suffix.
     * NEVER associates a card by statement amount alone.
     * Returns null if ambiguous (e.g. missing suffix, or multiple cards match).
     */
    fun findMatchingCard(
        statement: DetectedStatement,
        cards: List<com.creditcardmanager.app.domain.model.CreditCard>
    ): com.creditcardmanager.app.domain.model.CreditCard? {
        val suffix = statement.cardSuffix?.trim()
        val bank = statement.bankName?.trim()

        if (suffix.isNullOrBlank()) {
            // Ambiguous: source alert has no card identifier. Do not assign arbitrarily.
            return null
        }

        // Candidates matching the suffix
        val suffixMatches = cards.filter { card ->
            val digits = card.lastFourDigits?.trim() ?: ""
            digits.isNotBlank() && (digits == suffix || digits.endsWith(suffix) || suffix.endsWith(digits))
        }

        if (suffixMatches.isEmpty()) {
            return null
        }

        if (suffixMatches.size == 1) {
            val single = suffixMatches.first()
            if (!bank.isNullOrBlank()) {
                val bankMatches = single.bankName.contains(bank, ignoreCase = true) ||
                        bank.contains(single.bankName, ignoreCase = true)
                if (!bankMatches) {
                    // Conflicting bank: do not associate
                    return null
                }
            }
            return single
        }

        // Multiple cards with same suffix: bank is required to disambiguate
        if (!bank.isNullOrBlank()) {
            val bankAndSuffixMatches = suffixMatches.filter { card ->
                card.bankName.contains(bank, ignoreCase = true) || bank.contains(card.bankName, ignoreCase = true)
            }
            if (bankAndSuffixMatches.size == 1) {
                return bankAndSuffixMatches.first()
            }
        }

        // Ambiguous match across multiple cards
        return null
    }
}
