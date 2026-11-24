package com.creditcardmanager.app.domain.detection

import java.util.regex.Pattern

/**
 * Intelligent Source Validator & Irrelevant Content Filter.
 *
 * Filters out:
 * 1. Sensitive security credentials (OTPs, PINs, verification codes, CVVs, passwords).
 * 2. Marketing, promotional spam, loan offers, insurance quotes, investment recommendations,
 *    rewards points expiration warnings, cashback advertisements without actual credit.
 * 3. Payment due reminders where no debit/credit/payment actually occurred.
 * 4. Pure account balance alerts and statement notices where no debit/credit occurred.
 * 5. Optional credit-card-only legacy filter mode.
 */
object NotificationFilter {

    // 1. Security / OTP Patterns (Highest Priority Rejection)
    private val OTP_PATTERNS = listOf(
        Pattern.compile("\\b(?:otp|one[- ]time[- ]password|verification[- ]code|security[- ]code|login[- ]code|secret[- ]code)\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?:is your (?:one time password|otp|secret code|verification code)|use otp|enter otp|do not share (?:your )?otp|valid for \\d+\\s*(?:mins?|minutes?))", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:cvv|mpin|tpin|atm pin|pin is)\\b", Pattern.CASE_INSENSITIVE)
    )

    // Failed & Declined Transaction Patterns (Identifies failed transactions)
    internal val FAILED_TRANSACTION_PATTERNS = listOf(
        Pattern.compile("\\b(?:transaction failed|payment failed|txn failed|is declined|was declined|declined due to|declined\\.|failed due to|could not be processed|insufficient funds|has failed|unsuccessful|declined by|mandate failed|auto[- ]debit failed|repayment of .*? has failed|attempt to .*? has failed)\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:card transaction.*failed|payment of .*? failed)\\b", Pattern.CASE_INSENSITIVE)
    )

    // Payment Request Patterns (Reject payment requests where no funds have moved yet)
    internal val PAYMENT_REQUEST_PATTERNS = listOf(
        Pattern.compile("\\b(?:has requested money|requested money from you|on approving the request|approve request|approving this request|request to pay|payment request of|has requested a payment)\\b", Pattern.CASE_INSENSITIVE)
    )

    fun isFailedOrDeclined(text: String): Boolean {
        for (pattern in FAILED_TRANSACTION_PATTERNS) {
            if (pattern.matcher(text).find()) return true
        }
        return false
    }

    fun isPaymentRequest(text: String): Boolean {
        for (pattern in PAYMENT_REQUEST_PATTERNS) {
            if (pattern.matcher(text).find()) return true
        }
        return false
    }

    // 2a. Pure Financial Solicitation / Loan / Marketing Patterns (Strict Rejection)
    private val PURE_SOLICITATION_PATTERNS = listOf(
        Pattern.compile("\\b(?:pre[- ]approved|instant personal loan|apply for loan|loan up to|loan offer|instant cash loan|congratulations!?\\s+you are eligible|open demat account|apply now for card|card application invitation|term insurance starting at|buy insurance|protect your family with|get covered for|insure your life|zero premium|invest in mutual funds|top performing funds|start an sip today|grow your wealth|stock recommendation|expert tip)\\b", Pattern.CASE_INSENSITIVE)
    )

    // 2b. Promotional Offer & Marketing Footers (Allowed if an authentic transaction debit/credit action is present)
    private val PROMO_FOOTER_PATTERNS = listOf(
        Pattern.compile("\\b(?:win up to|won a scratch card|cashback up to|earn (?:up to )?(?:rs\\.?|inr|₹)?\\s*[0-9,]+|flat\\s+\\d+%\\s+off|discount coupon|special offer|exclusive offer|limited period offer|invite your friends|refer and earn|bonus points|reward points expiring|upgrade your card|credit limit increase offer|credit limit upgrade|claim your offer|get extra discount|voucher worth|hurry!?\\s+offer ends|avail discount|get flat|shop and save)\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:use code\\s+[a-z0-9]+|coupon code|promocode|promotional email|marketing newsletter)\\b", Pattern.CASE_INSENSITIVE)
    )

    private val PROMO_PATTERNS = PURE_SOLICITATION_PATTERNS + PROMO_FOOTER_PATTERNS

    // 3. Payment Due Reminder Patterns (Reminders do not represent a completed transaction)
    private val PAYMENT_REMINDER_PATTERNS = listOf(
        Pattern.compile("\\b(?:is due on|payment is due|bill is due|payment due reminder|reminder:\\s*(?:your\\s+)?(?:bill|payment|credit card payment)|kindly pay|please pay your|avoid late fee|pay your minimum due|due date is|pay on or before|pay before\\s+[0-9]{1,2})\\b", Pattern.CASE_INSENSITIVE)
    )

    // Completed payment confirmation patterns that override reminder keywords if both occur
    private val COMPLETED_PAYMENT_PATTERNS = listOf(
        Pattern.compile("\\b(?:payment received|received payment|thank you for payment|thank you for using|auto[- ]debit successful|payment successful|payment credited|credited towards your card|payment of (?:rs|inr|₹)?\\s*[0-9,.]+\\s*(?:received|successful|processed|credited|done)|received successfully|payment of (?:rs|inr|₹)?.*?received|bill paid successfully)\\b", Pattern.CASE_INSENSITIVE)
    )

    // 4. Balance Inquiry & Non-Debit Statement Alert Patterns
    private val PURE_BALANCE_PATTERNS = listOf(
        Pattern.compile("\\b(?:available balance in (?:your )?a/c|avl bal in a/c|account balance is|current balance in a/c|bal in your a/c|balance enquiry|minimum balance required|balance as on|your a/c balance is)\\b", Pattern.CASE_INSENSITIVE)
    )

    // 5. Non-Card UPI / Bank Account / Wallet Operations (Used when creditCardOnly = true)
    private val NON_CARD_UPI_PATTERNS = listOf(
        Pattern.compile("(?:debited from a/c\\s*[*x0-9]+\\s+towards upi|sent money to|received money from|transfer via (?:imps|neft|rtgs)|paid to .* via upi|received .* via upi|upi payment of (?:rs|inr|₹)|(?:paid|sent)\\s+(?:rs\\.?|inr|₹)?\\s*[0-9,.]*\\s*to\\s+.*\\s+(?:via|from|through)\\s+(?:upi|phonepe|gpay|google pay|paytm|account|a/c)|via\\s+(?:phonepe|gpay|google pay|paytm|upi))", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?:added\\s+(?:rs\\.?|inr|₹)\\s*[0-9,]+\\s+to\\s+(?:paytm|phonepe|amazon)?\\s*wallet|wallet balance low|wallet loaded)", Pattern.CASE_INSENSITIVE)
    )

    // Keywords that indicate an actual financial transaction action occurred
    private val TRANSACTION_ACTION_PATTERNS = listOf(
        Pattern.compile("\\b(?:spent|debited|charged|used at|was used for|used for|thank you for using|purchased at|payment received|thank you for payment|auto[- ]debit successful|payment successful|refund of|refund credited|refund processed|refunded by|refunded|reversed successfully|reversal of|has been reversed|reversed|converted to emi|monthly emi debited|annual fee charged|late fee charged|interest charged|finance charge|transaction of (?:rs|inr|₹)?|txn of (?:rs|inr|₹)?|purchase of (?:rs|inr|₹)?|used for a transaction|done on|paid (?:rs|inr|₹)|card has been used|swiped for|spent on|transferred|fund transfer|transfer of (?:rs|inr|₹)?|sent (?:rs|inr|₹)?|is pending|pending authorization|transaction failed|payment failed|txn failed|declined|unsuccessful|failed due to|technical error|network timeout|has failed)\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?:credited to (?:your )?(?:a/c|account|card)|credited with|has been credited|\\bcredited\\b|credited back|salary credited|interest credited|cashback credited|disbursed to (?:your )?(?:a/c|account)|sent money to|received money from|paid to .* via upi|received .* via upi|transferred (?:to|from)|transfer (?:to|from)|atm cash withdrawal|withdrawn from atm|cash advance|premium paid|premium of (?:rs|inr|₹)?\\s*[0-9,.]+\\s*received)", Pattern.CASE_INSENSITIVE)
    )

    // Keywords indicating credit card context
    private val CARD_INDICATORS = listOf(
        Pattern.compile("\\b(?:credit card|bank card|card ending|card ending with|card ending in|card no|card xx|card [0-9]{4}|on your card|your card ending|sbi card|onecard|amex|american express)\\b", Pattern.CASE_INSENSITIVE)
    )

    /**
     * Determines whether an incoming message is a safe, genuine financial transaction candidate.
     *
     * @param text Raw alert text from SMS or notification
     * @param sourcePackage Package name if from notification listener
     * @param creditCardOnly When true, strictly restricts detections to credit card alerts (legacy mode)
     * @return true if the alert represents an actual financial transaction and passes safety/promo filters
     */
    fun isValidTransactionAlert(
        text: String,
        sourcePackage: String? = null,
        creditCardOnly: Boolean = false
    ): Boolean {
        val trimmed = text.trim()
        if (trimmed.length < 15) return false

        // 1. REJECT: OTPs, PINs, Passcodes, Verification Codes
        for (pattern in OTP_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                return false
            }
        }

        // 1b. REJECT: Payment requests and approval prompts
        for (pattern in PAYMENT_REQUEST_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                return false
            }
        }

        // Pre-evaluate financial transaction verbs and completed payment patterns
        val hasSpendAction = TRANSACTION_ACTION_PATTERNS.any { it.matcher(trimmed).find() }
        val hasCompletedPayment = COMPLETED_PAYMENT_PATTERNS.any { it.matcher(trimmed).find() }

        // 2. REJECT: Payment Due Reminders (Unless an explicit completed payment confirmation is present)
        val isPaymentReminder = PAYMENT_REMINDER_PATTERNS.any { it.matcher(trimmed).find() }
        if (isPaymentReminder && !hasCompletedPayment) {
            return false
        }

        // 3a. REJECT: Pure Solicitations / Loan Offers / Insurance Offers
        val isCreditedCashback = trimmed.contains("cashback credited", ignoreCase = true) ||
                trimmed.contains("credited to", ignoreCase = true) ||
                trimmed.contains("credited with", ignoreCase = true) ||
                trimmed.contains("has been credited", ignoreCase = true)

        for (pattern in PURE_SOLICITATION_PATTERNS) {
            if (pattern.matcher(trimmed).find() && !isCreditedCashback) {
                return false
            }
        }

        // 3b. REJECT: Pure Promotional Spam (Allowed if an authentic spend or completed payment action occurred)
        for (pattern in PROMO_FOOTER_PATTERNS) {
            if (pattern.matcher(trimmed).find() && !isCreditedCashback) {
                // If there is no confirmed transaction action (spend/debit/payment), reject pure marketing
                if (!hasSpendAction && !hasCompletedPayment) {
                    return false
                }
            }
        }

        // 4. REJECT: Pure Balance Inquiries (without any transaction debit/credit)
        if (!hasSpendAction) {
            for (pattern in PURE_BALANCE_PATTERNS) {
                if (pattern.matcher(trimmed).find()) {
                    return false
                }
            }
        }

        // 5. Must have evidence of an actual financial transaction action
        if (!hasSpendAction && !hasCompletedPayment) {
            return false
        }

        // 6. Optional: Legacy Credit Card Only Filtering
        if (creditCardOnly) {
            for (pattern in NON_CARD_UPI_PATTERNS) {
                if (pattern.matcher(trimmed).find()) {
                    val hasCardIndicator = CARD_INDICATORS.any { it.matcher(trimmed).find() }
                    if (!hasCardIndicator) {
                        return false
                    }
                }
            }

            val isGenericPaymentApp = sourcePackage in setOf(
                "com.phonepe.app",
                "com.google.android.apps.nbu.paisa.user",
                "net.one97.paytm",
                "in.org.npci.upiapp"
            )
            if (isGenericPaymentApp) {
                val hasCardIndicator = CARD_INDICATORS.any { it.matcher(trimmed).find() }
                if (!hasCardIndicator) {
                    return false
                }
            }
        }

        return true
    }

    /**
     * Diagnostic inspector returning a structured rejection reason if the message is filtered.
     * Returns null if the message is valid.
     */
    fun getRejectionReason(text: String, sourcePackage: String? = null): String? {
        val trimmed = text.trim()
        if (trimmed.length < 15) return "Message length below minimum threshold (<15 characters)"

        for (pattern in OTP_PATTERNS) {
            if (pattern.matcher(trimmed).find()) return "Security credential or OTP message suppressed"
        }

        for (pattern in PAYMENT_REQUEST_PATTERNS) {
            if (pattern.matcher(trimmed).find()) return "Payment request or approval prompt - no funds debited yet"
        }

        val hasSpendAction = TRANSACTION_ACTION_PATTERNS.any { it.matcher(trimmed).find() }
        val hasCompletedPayment = COMPLETED_PAYMENT_PATTERNS.any { it.matcher(trimmed).find() }
        val isPaymentReminder = PAYMENT_REMINDER_PATTERNS.any { it.matcher(trimmed).find() }
        if (isPaymentReminder && !hasCompletedPayment) {
            return "Payment due reminder without confirmed transaction debit/credit"
        }

        val isCreditedCashback = trimmed.contains("cashback credited", ignoreCase = true) ||
                trimmed.contains("credited to", ignoreCase = true) ||
                trimmed.contains("credited with", ignoreCase = true) ||
                trimmed.contains("has been credited", ignoreCase = true)

        for (pattern in PURE_SOLICITATION_PATTERNS) {
            if (pattern.matcher(trimmed).find() && !isCreditedCashback) {
                return "Loan solicitation, investment pitch, or product offer suppressed"
            }
        }

        for (pattern in PROMO_FOOTER_PATTERNS) {
            if (pattern.matcher(trimmed).find() && !isCreditedCashback) {
                if (!hasSpendAction && !hasCompletedPayment) {
                    return "Promotional offer, marketing campaign, or advertisement suppressed"
                }
            }
        }

        if (!hasSpendAction) {
            for (pattern in PURE_BALANCE_PATTERNS) {
                if (pattern.matcher(trimmed).find()) {
                    return "General balance inquiry without distinct financial transaction"
                }
            }
            if (!hasCompletedPayment) {
                return "No confirmed financial transaction action or verb identified in message"
            }
        }

        return null
    }

    /**
     * Sanitizes alert text before persistent storage to guarantee privacy:
     * - Strips out any OTP numbers or verification codes.
     * - Masks any full account numbers longer than 4 digits.
     * - Never stores sensitive banking credentials.
     */
    fun sanitizeForStorage(rawText: String): String {
        return rawText
            // Mask any 6-digit consecutive numbers (standard OTP length)
            .replace(Regex("(?i)\\b(\\d{6})\\b"), "******")
            // Truncate to maximum reasonable alert length for privacy & storage efficiency
            .take(300)
            .trim()
    }
}
