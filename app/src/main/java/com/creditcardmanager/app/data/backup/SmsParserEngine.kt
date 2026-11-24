package com.creditcardmanager.app.data.backup

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import java.util.regex.Pattern

data class ParsedSmsTransaction(
    val amountMinor: Long,
    val merchantName: String,
    val cardSuffix: String?,
    val dateMillis: Long,
    val rawSms: String,
    val isEmiDetected: Boolean = false,
    val emiTenureMonths: Int? = null,
    val emiMonthlyAmountMinor: Long? = null
)

object SmsParserEngine {

    // Regex patterns for amounts: Rs. 1,450.00 | INR 2500 | Rs 500.50 | ₹ 1,200
    private val AMOUNT_PATTERN = Pattern.compile(
        "(?:(?:Rs\\.?|INR|₹)\\s*([0-9,]+(?:\\.[0-9]{1,2})?))|(?:([0-9,]+(?:\\.[0-9]{1,2})?)\\s*(?:Rs\\.?|INR|₹))",
        Pattern.CASE_INSENSITIVE
    )

    // Regex patterns for card suffix: ending 1234 | ending with 1234 | Card xx1234 | Card 1234
    private val CARD_SUFFIX_PATTERN = Pattern.compile(
        "(?:ending|ending with|card(?:\\s+no\\.?)?|xx|x{2,4})\\s*[:\\.]?\\s*([0-9]{4})",
        Pattern.CASE_INSENSITIVE
    )

    // Regex for merchants: at AMAZON | at SWIGGY | to UBER | Info: NETFLIX | VPA ...
    private val MERCHANT_PATTERN = Pattern.compile(
        "(?:(?:at|to|info:?|in\\*)\\s+([A-Za-z0-9\\s&\\.\\-_]{2,30}?)(?:\\s+on|\\s+dt|\\s+ref|\\s+avl|\\s+bal|\\s+limit|\\.|$))",
        Pattern.CASE_INSENSITIVE
    )

    // Regex for EMI tenure: 6 months EMI | 12 month EMI | 3M EMI
    private val EMI_TENURE_PATTERN = Pattern.compile(
        "([0-9]{1,2})\\s*(?:months?|m)\\s*(?:emi|installments?)",
        Pattern.CASE_INSENSITIVE
    )

    // Regex for monthly EMI installment: Monthly EMI: Rs 4,500 | EMI of Rs 2,500
    private val MONTHLY_EMI_PATTERN = Pattern.compile(
        "(?:monthly\\s+emi(?:\\s+of)?|emi(?:\\s+amount)?(?:\\s+of)?)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    fun parse(smsText: String, fallbackTime: Long = System.currentTimeMillis()): ParsedSmsTransaction? {
        val trimmed = smsText.trim()
        if (trimmed.isBlank()) return null

        // 0. Reject OTPs, authentication codes, and security verification texts
        val lower = trimmed.lowercase()
        if (lower.contains("otp") || lower.contains("verification code") || lower.contains("secret code") ||
            lower.contains("one time password") || lower.contains("one-time password") || lower.contains("login code") ||
            lower.contains("do not share")) {
            return null
        }

        // Extract amount
        val amountMatcher = AMOUNT_PATTERN.matcher(trimmed)
        var amountMinor = 0L
        if (amountMatcher.find()) {
            val amountStr = amountMatcher.group(1) ?: amountMatcher.group(2)
            if (amountStr != null) {
                amountMinor = CurrencyFormatter.parseToMinor(amountStr)
            }
        }

        if (amountMinor <= 0L) {
            return null // Not a valid financial debit transaction
        }

        // Extract card suffix
        val cardMatcher = CARD_SUFFIX_PATTERN.matcher(trimmed)
        val cardSuffix = if (cardMatcher.find()) {
            cardMatcher.group(1)
        } else {
            null
        }

        // Extract merchant name
        val merchantMatcher = MERCHANT_PATTERN.matcher(trimmed)
        val merchant = if (merchantMatcher.find()) {
            merchantMatcher.group(1)?.trim()?.take(30) ?: "Unknown Merchant"
        } else {
            "Card Purchase"
        }

        // Detect EMI indicators in bank SMS
        val isEmiDetected = trimmed.contains("emi", ignoreCase = true) ||
                trimmed.contains("installment", ignoreCase = true)

        var emiTenure: Int? = null
        val tenureMatcher = EMI_TENURE_PATTERN.matcher(trimmed)
        if (tenureMatcher.find()) {
            emiTenure = tenureMatcher.group(1)?.toIntOrNull()
        }

        var emiMonthlyAmountMinor: Long? = null
        val monthlyMatcher = MONTHLY_EMI_PATTERN.matcher(trimmed)
        if (monthlyMatcher.find()) {
            monthlyMatcher.group(1)?.let {
                emiMonthlyAmountMinor = CurrencyFormatter.parseToMinor(it)
            }
        }

        return ParsedSmsTransaction(
            amountMinor = amountMinor,
            merchantName = merchant,
            cardSuffix = cardSuffix,
            dateMillis = fallbackTime,
            rawSms = trimmed,
            isEmiDetected = isEmiDetected,
            emiTenureMonths = emiTenure,
            emiMonthlyAmountMinor = emiMonthlyAmountMinor
        )
    }
}
