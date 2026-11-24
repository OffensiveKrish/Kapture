package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.CardVariant
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Pattern

enum class DetectedTransactionStatus {
    PENDING,
    SAVED,
    DISMISSED,
    DELETED
}

data class DetectedTransaction(
    val id: String = UUID.randomUUID().toString(),
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val merchantName: String,
    val predictedCategory: String,
    val cardSuffix: String?,
    val bankName: String?,
    val matchedCardId: String? = null,
    val matchedCardName: String? = null,
    val detectedVariant: CardVariant? = null,
    val transactionType: TransactionType,
    val transactionDate: Long,
    val referenceNumber: String?,
    val rawText: String,
    val confidenceScore: Float, // 0.0 to 1.0
    val originChannel: String = "SMS_ALERT", // "SMS_ALERT", "APP_NOTIFICATION", "MANUAL_IMPORT"
    val sourcePackage: String? = null,
    val status: DetectedTransactionStatus = DetectedTransactionStatus.PENDING,
    val savedTransactionId: String? = null,
    val dedupeFingerprint: String = "",
    val isEmiDetected: Boolean = false,
    val emiTenureMonths: Int? = null,
    val emiMonthlyAmountMinor: Long? = null,
    val isPotentialDuplicate: Boolean = false,
    val eventStatus: com.creditcardmanager.app.domain.notification.model.FinancialEventStatus = com.creditcardmanager.app.domain.notification.model.FinancialEventStatus.SUCCESS,
    val financialEventType: com.creditcardmanager.app.domain.notification.model.FinancialEventType? = null,
    val accountType: String = "CREDIT_CARD",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object AutomaticDetectionEngine {

    // In-memory thread-safe cache to prevent duplicate alerts within 15 minutes
    private val recentlyNotifiedFingerprints = ConcurrentHashMap<String, Long>()

    // Thread-safe suppression signatures to permanently suppress deleted alerts across syncs
    private val suppressedSignatures = ConcurrentHashMap.newKeySet<String>()

    fun suppressSignature(signature: String) {
        if (signature.isNotBlank()) {
            suppressedSignatures.add(signature.trim().lowercase())
        }
    }

    fun unsuppressSignature(signature: String) {
        if (signature.isNotBlank()) {
            suppressedSignatures.remove(signature.trim().lowercase())
        }
    }

    fun isSuppressed(signature: String?): Boolean {
        if (signature.isNullOrBlank()) return false
        return suppressedSignatures.contains(signature.trim().lowercase())
    }

    fun clearSuppressedSignatures() {
        suppressedSignatures.clear()
    }

    fun getSuppressedSignatures(): Set<String> {
        return suppressedSignatures.toSet()
    }

    fun isRecentlyProcessed(fingerprint: String, currentTime: Long = System.currentTimeMillis()): Boolean {
        cleanOldFingerprints(currentTime)
        return recentlyNotifiedFingerprints.containsKey(fingerprint)
    }

    fun recordFingerprint(fingerprint: String, currentTime: Long = System.currentTimeMillis()) {
        cleanOldFingerprints(currentTime)
        recentlyNotifiedFingerprints[fingerprint] = currentTime
    }

    fun clearRecentlyNotifiedFingerprints() {
        recentlyNotifiedFingerprints.clear()
    }

    // Amounts: Rs. 1,450.00 | INR 2500 | Rs 500.50 | ₹ 1,200 | USD 45.00 | $ 45.00
    private val AMOUNT_PATTERN = Pattern.compile(
        "(?:(?:Rs\\.?|INR|₹|USD|\\$|EUR|€)\\s*([0-9,]+(?:\\.[0-9]{1,2})?))|(?:([0-9,]+(?:\\.[0-9]{1,2})?)\\s*(?:Rs\\.?|INR|₹|USD|\\$|EUR|€))",
        Pattern.CASE_INSENSITIVE
    )

    // Card Suffix: ending 1234 | ending with 1234 | Card xx1234 | Card ending in 1234 | A/C *1234 | card no. ending 1234
    private val CARD_SUFFIX_PATTERN = Pattern.compile(
        "(?:ending(?:\\s+with|\\s+in)?|card(?:\\s+no\\.?)?|xx|x{2,4}|a/c\\s*[*x]{1,4})\\s*[:\\.]?\\s*([0-9]{4})",
        Pattern.CASE_INSENSITIVE
    )

    // Merchant Patterns: at AMAZON | to SWIGGY | from AMAZON | in*UBER | Info: NETFLIX | VPA ...
    private val MERCHANT_PATTERN = Pattern.compile(
        "(?:(?:at|to|from|info:?|in\\*|vpa\\s+)\\s+([A-Za-z0-9\\s&\\.\\-_]{2,30}?)(?:\\s+on|\\s+dt|\\s+ref|\\s+avl|\\s+bal|\\s+limit|\\s+through|\\.|$))",
        Pattern.CASE_INSENSITIVE
    )

    // Bank identifiers
    private val BANK_PATTERNS = mapOf(
        "HDFC Bank" to Pattern.compile("\\b(HDFC|HDFCBK)\\b", Pattern.CASE_INSENSITIVE),
        "SBI Card" to Pattern.compile("\\b(SBI|SBICARD|SBICRD)\\b", Pattern.CASE_INSENSITIVE),
        "ICICI Bank" to Pattern.compile("\\b(ICICI|ICICIB)\\b", Pattern.CASE_INSENSITIVE),
        "Axis Bank" to Pattern.compile("\\b(AXIS|AXISBK)\\b", Pattern.CASE_INSENSITIVE),
        "Kotak Mahindra Bank" to Pattern.compile("\\b(KOTAK|KMB)\\b", Pattern.CASE_INSENSITIVE),
        "American Express" to Pattern.compile("\\b(AMEX|AMERICAN EXPRESS)\\b", Pattern.CASE_INSENSITIVE),
        "Citi" to Pattern.compile("\\b(CITI|CITIBK)\\b", Pattern.CASE_INSENSITIVE),
        "IndusInd Bank" to Pattern.compile("\\b(INDUSIND|INDUSB)\\b", Pattern.CASE_INSENSITIVE),
        "RBL Bank" to Pattern.compile("\\b(RBL|RBLBANK)\\b", Pattern.CASE_INSENSITIVE),
        "Yes Bank" to Pattern.compile("\\b(YES\\s+BANK|YESBK)\\b", Pattern.CASE_INSENSITIVE),
        "Standard Chartered" to Pattern.compile("\\b(SCB|STANCHAR)\\b", Pattern.CASE_INSENSITIVE),
        "OneCard" to Pattern.compile("\\b(ONECARD|FPL)\\b", Pattern.CASE_INSENSITIVE)
    )

    // Reference number pattern
    private val REF_PATTERN = Pattern.compile(
        "(?:ref(?:\\s+no\\.?)?|txn\\s*id|utr)\\s*[:\\.]?\\s*([A-Za-z0-9]{6,20})",
        Pattern.CASE_INSENSITIVE
    )

    // EMI Patterns
    private val EMI_TENURE_PATTERN = Pattern.compile(
        "(?:for\\s+)?([0-9]{1,2})\\s*(?:months?|m)\\b",
        Pattern.CASE_INSENSITIVE
    )
    private val MONTHLY_EMI_PATTERN = Pattern.compile(
        "(?:monthly\\s+emi(?:\\s+of)?|emi(?:\\s+amount)?(?:\\s+of)?)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    fun detect(
        text: String,
        existingTransactions: List<Transaction> = emptyList(),
        existingPayments: List<Payment> = emptyList(),
        cards: List<CreditCard> = emptyList(),
        currentTime: Long = System.currentTimeMillis(),
        channel: String = "SMS_ALERT"
    ): DetectedTransaction? {
        val trimmed = text.trim()
        if (trimmed.length < 15) return null
        if (!NotificationFilter.isValidTransactionAlert(trimmed)) return null

        // 1. Extract Amount
        val amountMatcher = AMOUNT_PATTERN.matcher(trimmed)
        var amountMinor = 0L
        if (amountMatcher.find()) {
            val amountStr = amountMatcher.group(1) ?: amountMatcher.group(2)
            if (amountStr != null) {
                amountMinor = CurrencyFormatter.parseToMinor(amountStr)
            }
        }
        if (amountMinor <= 0L) return null

        // 2. Determine Transaction Type
        val lower = trimmed.lowercase()
        val isBillPayment = lower.contains("thank you for payment") ||
                lower.contains("payment received") ||
                (lower.contains("payment of rs") && lower.contains("received")) ||
                lower.contains("payment received toward") ||
                lower.contains("auto-debit successful") ||
                lower.contains("bill payment") ||
                lower.contains("credited towards your card") ||
                lower.contains("payment credited")

        val isRefund = lower.contains("refund of") ||
                lower.contains("refund processed") ||
                lower.contains("credited back") ||
                lower.contains("reversal of") ||
                lower.contains("reversed successfully") ||
                (lower.contains("refund") && !isBillPayment)

        val isEmi = lower.contains("converted to emi") ||
                lower.contains("monthly emi debited") ||
                lower.contains("emi installment") ||
                lower.contains("emi of rs") ||
                (lower.contains("emi") && lower.contains("installment"))

        val isFee = lower.contains("annual fee") ||
                lower.contains("late fee") ||
                lower.contains("overlimit fee") ||
                lower.contains("card renewal fee") ||
                lower.contains("membership fee")

        val isInterest = lower.contains("interest charged") ||
                lower.contains("finance charge") ||
                lower.contains("interest on card")

        val isCashAdvance = lower.contains("cash advance") ||
                lower.contains("atm cash") ||
                lower.contains("atm withdrawal")

        val txType = when {
            isBillPayment -> TransactionType.PAYMENT
            isRefund -> TransactionType.REFUND
            isEmi -> TransactionType.EMI_INSTALLMENT
            isFee -> TransactionType.ANNUAL_FEE
            isInterest -> TransactionType.INTEREST_CHARGE
            isCashAdvance -> TransactionType.CASH_ADVANCE
            else -> TransactionType.PURCHASE
        }

        // 3. Extract Card Suffix
        val cardMatcher = CARD_SUFFIX_PATTERN.matcher(trimmed)
        val cardSuffix = if (cardMatcher.find()) cardMatcher.group(1) else null

        // 4. Extract Merchant
        val merchantMatcher = MERCHANT_PATTERN.matcher(trimmed)
        var merchant = if (merchantMatcher.find()) {
            merchantMatcher.group(1)?.trim()?.take(28) ?: if (isBillPayment) "Credit Card Bill Payment" else "Card Merchant"
        } else {
            if (isBillPayment) "Credit Card Bill Payment" else "Card Purchase"
        }
        merchant = cleanMerchantName(merchant)

        // 5. Identify Bank
        var detectedBank: String? = null
        for ((bank, pattern) in BANK_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                detectedBank = bank
                break
            }
        }

        // 6. Extract Reference
        val refMatcher = REF_PATTERN.matcher(trimmed)
        val refNumber = if (refMatcher.find()) refMatcher.group(1) else null

        // 7. EMI Details
        var emiTenure: Int? = null
        var emiMonthlyAmountMinor: Long? = null
        if (isEmi) {
            val tenureMatcher = EMI_TENURE_PATTERN.matcher(trimmed)
            if (tenureMatcher.find()) {
                emiTenure = tenureMatcher.group(1)?.toIntOrNull()
            }
            val monthlyMatcher = MONTHLY_EMI_PATTERN.matcher(trimmed)
            if (monthlyMatcher.find()) {
                monthlyMatcher.group(1)?.let {
                    emiMonthlyAmountMinor = CurrencyFormatter.parseToMinor(it)
                }
            }
        }

        // 8. Match Card in Portfolio
        var matchedCardId: String? = null
        var matchedCardName: String? = null
        if (cards.isNotEmpty()) {
            if (cardSuffix != null) {
                val matched = cards.firstOrNull { it.lastFourDigits == cardSuffix }
                if (matched != null) {
                    matchedCardId = matched.id
                    matchedCardName = matched.nickname
                    if (detectedBank == null) detectedBank = matched.bankName
                }
            }
            if (matchedCardId == null && cards.size == 1 && cardSuffix == null) {
                // If the user only has one card configured and there is no conflicting suffix, associate it if bank matches
                val singleCard = cards.first()
                if (detectedBank == null || detectedBank.equals(singleCard.bankName, ignoreCase = true) ||
                    AccountDetectionEngine.areBanksMatching(detectedBank, singleCard.bankName)) {
                    matchedCardId = singleCard.id
                    matchedCardName = singleCard.nickname
                    if (detectedBank == null) detectedBank = singleCard.bankName
                }
            }
        }

        // 9. Detect Card Variant (e.g. Amazon Pay, Infinia, Millennia, SimplyCLICK)
        val detectedVariant = CardVariantDetector.detectVariant(
            bankName = detectedBank ?: "",
            nickname = matchedCardName ?: "",
            rawText = trimmed
        )

        // 10. Predict Category
        val predictedCategory = if (isBillPayment) "cat_utilities" else predictCategory(merchant)

        // 11. Duplicate Check
        // Check Room database
        val isDuplicateInDb = if (!refNumber.isNullOrBlank()) {
            if (isBillPayment) {
                existingPayments.any { p ->
                    p.paymentReference == refNumber || p.notes.contains(refNumber)
                }
            } else {
                existingTransactions.any { tx ->
                    val txRef = CardTransactionParser.extractReferenceFromNotes(tx.notes)
                    txRef == refNumber || tx.notes.contains(refNumber)
                }
            }
        } else {
            if (isBillPayment) {
                existingPayments.any { p ->
                    p.amountMinor == amountMinor &&
                            Math.abs(p.paymentDate - currentTime) < (24 * 60 * 60 * 1000L)
                }
            } else {
                existingTransactions.any { tx ->
                    tx.amountMinor == amountMinor &&
                            Math.abs(tx.transactionDate - currentTime) < (24 * 60 * 60 * 1000L) &&
                            (tx.merchantName.contains(merchant, ignoreCase = true) || merchant.contains(tx.merchantName, ignoreCase = true))
                }
            }
        }

        // Check recent in-memory cache (prevent alert storms from SMS + NotificationListener arriving simultaneously)
        val fingerprint = if (!refNumber.isNullOrBlank()) {
            "ref:$refNumber:$amountMinor"
        } else {
            val dedupeBucket = currentTime / (15 * 60 * 1000) // 15-minute window
            "$amountMinor:${cardSuffix ?: "none"}:${merchant.lowercase()}:$dedupeBucket"
        }
        val isRecentAlert = recentlyNotifiedFingerprints.containsKey(fingerprint)

        // Clean up old cache entries
        cleanOldFingerprints(currentTime)

        // Record fingerprint
        recentlyNotifiedFingerprints[fingerprint] = currentTime

        val isDuplicate = isDuplicateInDb || isRecentAlert

        // 12. Confidence Score
        var confidence = 0.5f
        if (amountMinor > 0L) confidence += 0.2f
        if (cardSuffix != null) confidence += 0.15f
        if (detectedBank != null) confidence += 0.1f
        if (matchedCardId != null) confidence += 0.05f

        return DetectedTransaction(
            amountMinor = amountMinor,
            merchantName = merchant,
            predictedCategory = predictedCategory,
            cardSuffix = cardSuffix,
            bankName = detectedBank,
            matchedCardId = matchedCardId,
            matchedCardName = matchedCardName,
            detectedVariant = detectedVariant,
            transactionType = txType,
            transactionDate = currentTime,
            referenceNumber = refNumber,
            rawText = NotificationFilter.sanitizeForStorage(trimmed),
            confidenceScore = confidence.coerceIn(0.1f, 1.0f),
            originChannel = channel,
            dedupeFingerprint = fingerprint,
            isEmiDetected = isEmi,
            emiTenureMonths = emiTenure,
            emiMonthlyAmountMinor = emiMonthlyAmountMinor,
            isPotentialDuplicate = isDuplicate,
            createdAt = currentTime,
            updatedAt = currentTime
        )
    }

    private fun cleanOldFingerprints(currentTime: Long) {
        val cutoff = currentTime - (30 * 60 * 1000L) // 30 mins
        val iterator = recentlyNotifiedFingerprints.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value < cutoff) {
                iterator.remove()
            }
        }
    }

    private fun cleanMerchantName(raw: String): String {
        return raw.replace(Regex("(?i)^(at|to|from|in\\*|vpa)\\s+"), "")
            .replace(Regex("[^A-Za-z0-9\\s&\\.\\-_]"), "")
            .trim()
            .take(28)
            .ifBlank { "Card Purchase" }
    }

    fun predictCategory(merchant: String): String {
        val m = merchant.lowercase()
        return when {
            // Food & Dining
            m.contains("swiggy") || m.contains("zomato") || m.contains("mcdonald") || m.contains("starbuck") ||
                    m.contains("domino") || m.contains("kfc") || m.contains("pizza") || m.contains("burger") ||
                    m.contains("restaurant") || m.contains("cafe") -> "cat_food"

            // Groceries
            m.contains("blinkit") || m.contains("zepto") || m.contains("instamart") || m.contains("bigbasket") ||
                    m.contains("dmart") || m.contains("supermarket") || m.contains("grocery") || m.contains("spencer") -> "cat_groceries"

            // Shopping
            m.contains("amazon") || m.contains("flipkart") || m.contains("myntra") || m.contains("meesho") ||
                    m.contains("ajio") || m.contains("zara") || m.contains("h&m") || m.contains("shopping") -> "cat_shopping"

            // Transport & Travel
            m.contains("uber") || m.contains("ola") || m.contains("rapido") || m.contains("irctc") ||
                    m.contains("metro") || m.contains("railway") || m.contains("ticket") ||
                    m.contains("makemytrip") || m.contains("goibibo") || m.contains("indigo") || m.contains("air india") ||
                    m.contains("flight") || m.contains("cleartrip") -> "cat_travel"

            // Fuel
            m.contains("shell") || m.contains("hpcl") || m.contains("bpcl") || m.contains("indianoil") ||
                    m.contains("fuel") || m.contains("petrol") -> "cat_fuel"

            // Subscriptions & Entertainment
            m.contains("netflix") || m.contains("spotify") || m.contains("prime") || m.contains("hotstar") ||
                    m.contains("youtube") || m.contains("cinema") || m.contains("pvr") || m.contains("inox") ||
                    m.contains("bookmyshow") -> "cat_subscriptions"

            // Healthcare
            m.contains("apollo") || m.contains("medplus") || m.contains("pharmeasy") || m.contains("1mg") ||
                    m.contains("hospital") || m.contains("clinic") || m.contains("pharmacy") -> "cat_health"

            // Utilities
            m.contains("airtel") || m.contains("jio") || m.contains("vodafone") || m.contains("electricity") ||
                    m.contains("power") || m.contains("gas") || m.contains("water") || m.contains("bill") -> "cat_utilities"

            else -> "cat_shopping"
        }
    }
}
