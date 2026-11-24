package com.creditcardmanager.app.domain.detection



import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.model.CardVariant

import com.creditcardmanager.app.domain.model.CreditCard

import com.creditcardmanager.app.domain.model.TransactionType

import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus

import com.creditcardmanager.app.domain.notification.model.FinancialEventType

import java.util.UUID

import java.util.regex.Pattern



object CardTransactionParser {



    // Common Currencies & Amounts: Rs. 1,450.00 | INR 2500 | ₹ 1,200 | USD 45.00 | $ 45.00 | EUR 30 | € 30 | GBP 25 | £ 25

    private val AMOUNT_PATTERN = Pattern.compile(

        "(?:(?:\\b(?:Rs\\.?|INR|USD|EUR|GBP)|₹|\\$|€|£)\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?))|(?:([0-9][0-9,]*(?:\\.[0-9]{1,2})?)\\s*(?:\\b(?:Rs\\.?|INR|USD|EUR|GBP)\\b|₹|\\$|€|£))",

        Pattern.CASE_INSENSITIVE

    )



    // Card Suffix extraction: ending 1234 | ending with 1234 | Card xx1234 | Card ending in 1234 | card no. ending 1234 | ••1234 | **1234 | X1234 | *1234

    private val CARD_SUFFIX_PATTERNS = listOf(

        Pattern.compile("(?:(?:debit|credit)\\s+card|sbi card|onecard|amex|kotak card|icici card|hdfc card|axis card|au bank credit card|bandhan bank credit card|rbl bank credit card)\\s+(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:[*x•]{0,4})\\s*([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:ending(?:\\s+with|\\s+in)?|card(?:\\s+no\\.?)?)\\s*[:\\.\\-]?\\s*[*xX•]{0,4}\\s*([0-9]{2,4})", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:savings\\s+a/c|current\\s+a/c|sb\\s+a/c|ca\\s+a/c|a/c\\s*(?:no\\.?)?|account\\s*(?:no\\.?)?|acct\\s*(?:no\\.?)?|acc\\s*(?:no\\.?)?|ac\\s*(?:no\\.?)?)\\s*[:\\.-]?\\s*(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:linked\\s+)?(?:[*xX•\\.]{0,12})\\s*([0-9]{3,6})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:a/c|account)\\s*[*x•]{1,4}\\s*([0-9]{2,4})", Pattern.CASE_INSENSITIVE),

        Pattern.compile("card\\s*#?\\s*([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("\\b(?:xx|x|\\*|••)([0-9]{2,4})\\b", Pattern.CASE_INSENSITIVE)

    )



    // Primary Merchant Patterns: at AMAZON | in*UBER | Info: POS ... | VPA ...

    private val PRIMARY_MERCHANT_PATTERN = Pattern.compile(

        "(?:(?:at|in\\*|vpa\\s+|info:\\s*pos)\\s+([A-Za-z0-9\\s&\\.\\-_\\*]{2,32}?)(?:\\s+on\\b|\\s+dt\\b|\\s+dated\\b|\\s+ref\\b|\\s+avl\\b|\\s+bal\\b|\\s+limit\\b|\\s+through\\b|\\s+via\\b|\\.|,|;|\n|$))",

        Pattern.CASE_INSENSITIVE

    )



    // Secondary Merchant Patterns: to SWIGGY | for CROMA | from MYNTRA

    private val SECONDARY_MERCHANT_PATTERN = Pattern.compile(

        "(?:(?:to|for|from)\\s+([A-Za-z0-9\\s&\\.\\-_\\*]{2,32}?)(?:\\s+on\\b|\\s+dt\\b|\\s+dated\\b|\\s+ref\\b|\\s+avl\\b|\\s+bal\\b|\\s+limit\\b|\\s+through\\b|\\s+via\\b|\\.|,|;|\n|$))",

        Pattern.CASE_INSENSITIVE

    )



    // Reference Number Patterns: Ref: 123456 | Txn ID: 123456 | UTR: 123456 | Ref No. 123456 | UPI Ref ID: 123456 | UPI/123456789012 | RRN 123456789012
    private val REF_PATTERNS = listOf(
        Pattern.compile("\\b(?:(?:upi\\s+)?(?:reference|ref)(?:\\s*(?:number|no|id)\\.?)?|(?:transaction|txn|trans|tran|order)\\s*(?:id|no|num|number|ref(?:erence)?|#)|utr|urn|info:\\s*pos)\\s*[:\\.\\-]?\\s*([A-Za-z0-9_\\-]{4,35})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:transaction|txn|trans|order)\\s*[:\\-#]\\s*([A-Za-z0-9_\\-]{4,35})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:rrn|sr\\s*no|auth\\s*(?:code|no)|approval\\s*(?:code|no))\\s*[:\\.\\-]?\\s*([A-Za-z0-9_\\-]{4,30})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:upi|imps|neft|rtgs)[/\\-](?:p2a|p2p|p2m|cr|dr)?[/\\-]?([0-9]{10,20})\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:upi/|rrn/|ref/|txn/|order/)([A-Za-z0-9_\\-]{4,35})\\b", Pattern.CASE_INSENSITIVE)
    )

    fun normalizeReferenceNumber(rawRef: String?): String? {
        if (rawRef.isNullOrBlank()) return null
        val upper = rawRef.trim().uppercase()
        val nonRefWords = setOf(
            "CONFIRMATION", "ALERT", "UPDATE", "DETAILS", "ACTION", "SUCCESS",
            "SUCCESSFUL", "FAILED", "DECLINED", "NOTIFICATION", "PURCHASE",
            "PAYMENT", "STATEMENT", "SUMMARY", "REPORT", "INFORMATION", "MESSAGE"
        )
        if (nonRefWords.contains(upper)) return null
        var cleaned = upper
        cleaned = cleaned.replace(Regex("^(UPI/|IMPS/|NEFT/|RTGS/|RRN/|REF/|TXN/|ID/|POS/|ORDER/)+"), "")
        cleaned = cleaned.replace(Regex("^(UPI(?:\\s*REF)?|RRN(?:\\s*NO)?|REF(?:\\s*NO)?|TXN(?:\\s*NO)?|ORDER(?:\\s*ID)?|ID|AUTH(?:\\s*CODE)?|INFO)\\s*([:\\.\\-]|\\s)\\s*"), "")
        cleaned = cleaned.replace(Regex("^(UPI\\s+REF|RRN\\s+NO|REF\\s+NO|TXN\\s+NO|ORDER\\s+ID|AUTH\\s+CODE)\\s*"), "")
        // Strip trailing slash-annotated words like /PAYMENT, /TRANSFER, /CR, /DR
        cleaned = cleaned.replace(Regex("/[A-Z]+$"), "")
        cleaned = cleaned.replace(Regex("[^A-Z0-9_\\-]"), "")
        if (nonRefWords.contains(cleaned)) return null
        return cleaned.takeIf { it.length >= 4 }
    }

    fun extractReferenceFromNotes(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        val m = Regex("(?i)\\b(?:ref(?:erence)?|txn(?:\\s*id)?|transaction(?:\\s*id)?|order(?:\\s*id)?|stmt|utr|rrn)[:\\s]+([A-Za-z0-9_\\-]+)").find(notes)
        if (m != null) {
            val extracted = normalizeReferenceNumber(m.groupValues[1])
            if (!extracted.isNullOrBlank()) return extracted
        }
        return null
    }



    // EMI Tenure Patterns

    private val EMI_TENURE_PATTERN = Pattern.compile(

        "(?:for\\s+)?([0-9]{1,2})\\s*(?:months?|m)\\b",

        Pattern.CASE_INSENSITIVE

    )

    private val MONTHLY_EMI_PATTERN = Pattern.compile(

        "(?:monthly\\s+emi(?:\\s+of)?|emi(?:\\s+amount)?(?:\\s+of)?)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)",

        Pattern.CASE_INSENSITIVE

    )



    // Bank Profiles and Matching Identifiers

    data class BankMatcher(

        val bankName: String,

        val pattern: Pattern,

        val appPackages: Set<String> = emptySet()

    )



    internal val BANK_MATCHERS = listOf(

        BankMatcher("HDFC Bank", Pattern.compile("\\b(HDFC|HDFCBK|HDFCBN)\\b", Pattern.CASE_INSENSITIVE), setOf("com.snapwork.hdfc")),

        BankMatcher("SBI Card", Pattern.compile("\\b(SBI|SBICARD|SBICRD|MYSBIC|STATE\\s+BANK\\s+OF\\s+INDIA|SBIN)\\b", Pattern.CASE_INSENSITIVE), setOf("com.sbi.SBICard", "com.ge.capital.konysbiapp", "com.sbi.lotusintouch", "com.sbi.SBIFreedomPlus", "com.sbi.quick")),

        BankMatcher("ICICI Bank", Pattern.compile("\\b(ICICI|ICICIB|ICICIT)\\b", Pattern.CASE_INSENSITIVE), setOf("com.csam.icici.bank.imobile")),

        BankMatcher("Axis Bank", Pattern.compile("\\b(AXIS|AXISBK)\\b", Pattern.CASE_INSENSITIVE), setOf("com.axis.mobile")),

        BankMatcher("Kotak Mahindra Bank", Pattern.compile("\\b(KOTAK|KMB)\\b", Pattern.CASE_INSENSITIVE), setOf("com.msf.kbank.mobile")),

        BankMatcher("American Express", Pattern.compile("\\b(AMEX|AMERICAN EXPRESS)\\b", Pattern.CASE_INSENSITIVE), setOf("com.americanexpress.android.acctsvc.in")),

        BankMatcher("OneCard", Pattern.compile("\\b(ONECARD|FPL)\\b", Pattern.CASE_INSENSITIVE), setOf("co.onecard", "com.fpl.onecard")),

        BankMatcher("RBL Bank", Pattern.compile("\\b(RBL|RBLBANK|RBLCRD|RBLBNK)\\b", Pattern.CASE_INSENSITIVE), setOf("com.rblbank.mobank")),

        BankMatcher("IndusInd Bank", Pattern.compile("\\b(INDUSIND|INDUSB)\\b", Pattern.CASE_INSENSITIVE), setOf("com.indusind")),

        BankMatcher("Yes Bank", Pattern.compile("\\b(YES\\s+BANK|YESBK)\\b", Pattern.CASE_INSENSITIVE), setOf("com.yesbank")),

        BankMatcher("IDFC FIRST Bank", Pattern.compile("\\b(IDFC|IDFCFIRST|IDFCFB)\\b", Pattern.CASE_INSENSITIVE), setOf("com.idfcfirstbank.optimus")),

        BankMatcher("Standard Chartered", Pattern.compile("\\b(SCB|STANCHAR|STANDARD CHARTERED)\\b", Pattern.CASE_INSENSITIVE), setOf("com.sc.mobile.in")),

        BankMatcher("Citi", Pattern.compile("\\b(CITI|CITIBK)\\b", Pattern.CASE_INSENSITIVE), setOf("com.citibank.mobile.in")),

        BankMatcher("HSBC", Pattern.compile("\\b(HSBC)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Federal Bank", Pattern.compile("\\b(FEDERAL|FEDBK|FEDBNK)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("BOBCARD", Pattern.compile("\\b(BOBCRD|BOBCARD|BANK\\s+OF\\s+BARODA|BOB\\s+CARD)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("AU Small Finance Bank", Pattern.compile("\\b(AU\\s*BANK|AUBANK|AU\\s*SMALL\\s*FINANCE)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Bandhan Bank", Pattern.compile("\\b(BDNSMS|BANDHAN|BANDHAN\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Airtel Payments Bank", Pattern.compile("\\b(AIRTEL\\s+PAYMENTS\\s+BANK|AIRTEL\\s+BANK|AIRBNK|AIRTEL)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("slice", Pattern.compile("\\b(SLICE|SLCBNK|SLCEIT)\\b", Pattern.CASE_INSENSITIVE), setOf("indwin.c3.shareapp")),

        BankMatcher("Bank of India", Pattern.compile("\\b(BANK\\s+OF\\s+INDIA|BOISMS|BOIIND|BOIBNK|\\bBOI\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Union Bank of India", Pattern.compile("\\b(UNION\\s+BANK\\s+OF\\s+INDIA|UNION\\s+BANK|UBISMS|UNIONB|\\bUBI\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("India Post Payments Bank", Pattern.compile("\\b(INDIA\\s+POST\\s+PAYMENTS\\s+BANK|INDIA\\s+POST|IPPB|IPPBIN)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Punjab National Bank", Pattern.compile("\\b(PUNJAB\\s+NATIONAL\\s+BANK|PNBSMS|\\bPNB\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankMatcher("Canara Bank", Pattern.compile("\\b(CANARA\\s+BANK|CANARA|CANBNK)\\b", Pattern.CASE_INSENSITIVE))

    )



    /**

     * Parses an incoming SMS or email alert into a structured DetectedTransaction with confidence scoring.

     */

    fun parse(

        rawText: String,

        sanitizedSnippet: String = rawText.take(300),

        cards: List<CreditCard> = emptyList(),

        timestamp: Long = System.currentTimeMillis(),

        channel: String = "SMS",

        sourcePackage: String? = null,

        senderAddress: String? = null,

        autoDetectAccounts: Boolean = true,

        smartAiSuggestions: Boolean = true

    ): DetectedTransaction? {

        val trimmed = rawText.trim()

        if (trimmed.length < 15) return null



        val lower = trimmed.lowercase()



        // 0. Statement & Statement Revision Rejection

        // Statement notifications and revised total amount due alerts are statements, not debit/credit transactions

        if (isStatementOrRevisionAlert(lower)) {

            return null

        }



        // 0b. Payment Due Reminder Rejection

        // Reminders do not represent a completed financial event unless accompanied by a completed payment confirmation

        val hasCompletedPayment = lower.contains("payment received") ||

                lower.contains("thank you for payment") ||

                lower.contains("auto-debit successful") ||

                lower.contains("payment successful") ||

                (lower.contains("payment of") && (lower.contains("received") || lower.contains("successful")))



        val isPaymentReminder = lower.contains("is due on") ||

                lower.contains("payment is due") ||

                lower.contains("bill is due") ||

                lower.contains("due date is") ||

                lower.contains("pay before") ||

                lower.contains("payment due reminder") ||

                lower.contains("please pay") ||

                lower.contains("avoid late fee")



        if (isPaymentReminder && !hasCompletedPayment) {

            return null

        }



        // 0c. Promotional & OTP Rejection

        if (!NotificationFilter.isValidTransactionAlert(trimmed, sourcePackage)) {

            return null

        }



        // 1. Amount Extraction (Smart multi-amount candidate selection)

        // Correctly distinguishes transaction amounts from available limits, credit limits, and running balances

        val amountMatcher = AMOUNT_PATTERN.matcher(trimmed)

        var amountMinor = 0L

        var currencyCode = "INR"



        data class AmountCandidate(

            val minor: Long,

            val currency: String,

            val startIndex: Int,

            val isLimitOrBalance: Boolean,

            val hasActionPrefix: Boolean

        )



        val candidates = mutableListOf<AmountCandidate>()

        while (amountMatcher.find()) {

            val amountStr = amountMatcher.group(1) ?: amountMatcher.group(2) ?: continue

            val minor = CurrencyFormatter.parseToMinor(amountStr)

            if (minor <= 0L) continue



            val matchText = amountMatcher.group(0)?.uppercase() ?: ""

            val curr = when {

                matchText.contains("USD") || matchText.contains("$") -> "USD"

                matchText.contains("EUR") || matchText.contains("€") -> "EUR"

                matchText.contains("GBP") || matchText.contains("£") -> "GBP"

                else -> "INR"

            }



            val startIdx = amountMatcher.start()

            val textBeforeThisAmount = trimmed.substring(0, startIdx)

            val lastDelimiter = textBeforeThisAmount.lastIndexOfAny(charArrayOf('.', ';', '\n'))

            val clauseBefore = if (lastDelimiter != -1) {

                textBeforeThisAmount.substring(lastDelimiter + 1).trim().lowercase()

            } else {

                textBeforeThisAmount.trim().lowercase()

            }



            val isLimitOrBalance = clauseBefore.contains("limit") ||

                    clauseBefore.contains("bal") ||

                    clauseBefore.contains("balance") ||

                    clauseBefore.contains("total due") ||

                    clauseBefore.contains("min due")



            val endIdx = amountMatcher.end()

            val textAfterThisAmount = trimmed.substring(endIdx, kotlin.math.min(trimmed.length, endIdx + 30)).trim().lowercase()

            val hasActionSuffix = textAfterThisAmount.startsWith("spent") ||

                    textAfterThisAmount.startsWith("debited") ||

                    textAfterThisAmount.startsWith("charged") ||

                    textAfterThisAmount.startsWith("paid") ||

                    textAfterThisAmount.startsWith("payment") ||

                    textAfterThisAmount.startsWith("refund") ||

                    textAfterThisAmount.startsWith("reversed") ||

                    textAfterThisAmount.startsWith("withdrawn") ||

                    textAfterThisAmount.startsWith("credited") ||

                    textAfterThisAmount.startsWith("transferred") ||

                    textAfterThisAmount.startsWith("order") ||

                    textAfterThisAmount.startsWith("booked")



            val hasActionPrefix = clauseBefore.contains("spent") ||

                    clauseBefore.contains("debited") ||

                    clauseBefore.contains("charged") ||

                    clauseBefore.contains("paid") ||

                    clauseBefore.contains("payment") ||

                    clauseBefore.contains("refund") ||

                    clauseBefore.contains("reversed") ||

                    clauseBefore.contains("purchase") ||

                    clauseBefore.contains("txn") ||

                    clauseBefore.contains("transaction") ||

                    clauseBefore.contains("credited") ||

                    clauseBefore.contains("received") ||

                    clauseBefore.contains("withdrawn") ||

                    clauseBefore.contains("order successful") ||

                    clauseBefore.contains("booked") ||

                    clauseBefore.contains("order")



            val hasAction = hasActionPrefix || hasActionSuffix



            candidates.add(AmountCandidate(minor, curr, startIdx, isLimitOrBalance, hasAction))

        }



        // Priority 1: Has explicit transaction action prefix/suffix and not a limit/balance

        // Priority 2: Not a limit/balance

        // Priority 3: Fallback first candidate

        val bestCandidate = candidates.firstOrNull { it.hasActionPrefix && !it.isLimitOrBalance }

            ?: candidates.firstOrNull { !it.isLimitOrBalance }

            ?: candidates.firstOrNull()



        if (bestCandidate != null) {

            amountMinor = bestCandidate.minor

            currencyCode = bestCandidate.currency

        }



        if (amountMinor <= 0L) {

            UncertainMessageStore.recordUncertainMessage(

                rawText = trimmed,

                timestamp = timestamp,

                channel = channel,

                sender = senderAddress,

                rejectionReason = "Unable to extract a valid monetary amount from message",

                confidenceScore = 0.0f

            )

            return null

        }



        // 2. Transaction Status & Failure/Pending Detection

        val isFailed = lower.contains("transaction failed") ||

                lower.contains("payment failed") ||

                lower.contains("txn failed") ||

                lower.contains("declined") ||

                lower.contains("unsuccessful") ||

                lower.contains("could not be processed") ||

                lower.contains("insufficient funds") ||

                lower.contains("failed due to") ||

                lower.contains("failed at")



        val isPending = !isFailed && (

                lower.contains("pending authorization") ||

                lower.contains("awaiting confirmation") ||

                lower.contains("transaction initiated") ||

                lower.contains("in process") ||

                lower.contains("on hold") ||

                lower.contains("status: pending") ||

                lower.contains("is pending") ||

                (lower.contains("request") && lower.contains("initiated"))

        )



        val isReversal = lower.contains("reversal of") ||

                lower.contains("reversed successfully") ||

                lower.contains("transaction reversed") ||

                lower.contains("has been reversed") ||

                lower.contains("reversed")



        val isRefund = !isReversal && (

                lower.contains("refund of") ||

                lower.contains("refund processed") ||

                lower.contains("refund credited") ||

                lower.contains("credited back") ||

                lower.contains("refund received") ||

                lower.contains("refund")

        )



        val eventStatus = when {

            isFailed -> FinancialEventStatus.FAILED

            isPending -> FinancialEventStatus.PENDING

            isReversal -> FinancialEventStatus.REVERSED

            isRefund -> FinancialEventStatus.REFUNDED

            else -> FinancialEventStatus.SUCCESS

        }



        // 3. Transaction Type Classification

        val hasCardRepaymentPhrase = lower.contains("thank you for payment") ||

                lower.contains("payment received toward") ||

                lower.contains("payment received for") ||

                lower.contains("credited towards your card") ||

                lower.contains("credited to your card") ||

                lower.contains("auto-debit successful") ||

                lower.contains("card bill payment") ||

                lower.contains("payment credited to your credit card") ||

                (lower.contains("bill payment") && (lower.contains("card") || lower.contains("credit") || lower.contains("successful"))) ||

                (lower.contains("bill paid") && (lower.contains("card") || lower.contains("credit"))) ||

                (lower.contains("received payment") && (lower.contains("card") || lower.contains("credit"))) ||

                (lower.contains("payment received") && (lower.contains("card") || lower.contains("credit") || lower.contains("toward") || lower.contains("for your"))) ||

                (lower.contains("payment") && lower.contains("received") && (lower.contains("card") || lower.contains("credit") || lower.contains("bobcard") || lower.contains("toward") || lower.contains("for your"))) ||

                (lower.contains("payment successful") && (lower.contains("card") || lower.contains("credit"))) ||

                (lower.contains("payment of") && (lower.contains("received") || lower.contains("successful")) && (lower.contains("card") || lower.contains("credit") || lower.contains("bobcard") || lower.contains("towards"))) ||

                (lower.contains("towards") && (lower.contains("card") || lower.contains("bill")) && (lower.contains("payment") || lower.contains("paid")))



        // Comprehensive incoming bank / UPI / account credit phrases

        val hasIncomingBankPhrases = (lower.contains("credited to your") && !lower.contains("card")) ||

                lower.contains("credited to a/c") ||

                lower.contains("credited to account") ||

                lower.contains("credited to bank") ||

                lower.contains("credited with") ||

                lower.contains("is credited") ||

                lower.contains("has been credited") ||

                lower.contains("account credited") ||

                lower.contains("a/c credited") ||

                lower.contains("in your slice account") ||

                lower.contains("in your slice bank account") ||

                lower.contains("in your bank account") ||

                lower.contains("in your bank a/c") ||

                lower.contains("in your account") ||

                lower.contains("in your a/c") ||

                lower.contains("received in your") ||

                lower.contains("you have received") ||

                lower.contains("you've received") ||

                lower.contains("you've got") ||

                lower.contains("you have got") ||

                lower.contains("upi payment received") ||

                lower.contains("money received") ||

                lower.contains("funds received") ||

                lower.contains("inward upi") ||

                lower.contains("inward transfer") ||

                lower.contains("inward remittance") ||

                lower.contains("deposit of") ||

                lower.contains("deposited to") ||

                (lower.contains("received") && (lower.contains("account") || lower.contains("a/c") || lower.contains("via upi") || lower.contains("from")))



        val isSalary = lower.contains("salary credited") || (lower.contains("salary") && lower.contains("credited"))

        val isCashback = lower.contains("cashback") ||

                lower.contains("cash back") ||

                lower.contains("reward credited") ||

                lower.contains("rewards credited") ||

                (lower.contains("reward") && (lower.contains("credited") || lower.contains("received"))) ||

                ((lower.contains("one97") || lower.contains("paytm")) && (

                    hasIncomingBankPhrases || lower.contains("received") || lower.contains("got") || lower.contains("credited")

                ))

        val isInterestCredit = lower.contains("interest credited") || (lower.contains("interest") && lower.contains("credited"))

        val isDisbursement = lower.contains("disbursed") || lower.contains("loan disbursement")

        val isInsurancePremium = lower.contains("insurance premium") || lower.contains("policy premium") ||

                (lower.contains("towards") && (lower.contains("policy") || lower.contains("insurance")) && lower.contains("received"))



        val isInternalTransfer = !isFailed && !isRefund && !isReversal && (

            lower.contains("transfer to linked") ||

            lower.contains("transferred to linked") ||

            lower.contains("self transfer") ||

            lower.contains("transfer to own") ||

            lower.contains("transferred to own") ||

            lower.contains("transfer to self") ||

            lower.contains("transferred to self") ||

            lower.contains("to self a/c") ||

            lower.contains("to self account") ||

            lower.contains("to own a/c") ||

            lower.contains("to own account") ||

            lower.contains("transfer from linked") ||

            lower.contains("internal transfer") ||

            lower.contains("internal account") ||

            lower.contains("funds transfer between your accounts") ||

            (lower.contains("transfer") && lower.contains("self")) ||

            (lower.contains("transferred") && lower.contains("self")) ||

            (lower.contains("transferred to your account") && lower.contains("from your account")) ||

            (lower.contains("transfer to a/c") && lower.contains("from a/c"))

        )



        val isBankCredit = !isInsurancePremium && !isFailed && !isReversal && !isInternalTransfer && !hasCardRepaymentPhrase && (

                hasIncomingBankPhrases || isSalary || isCashback || isInterestCredit || isDisbursement

        )



        val isBillPayment = !isInsurancePremium && !isFailed && !isRefund && !isReversal && (

                hasCardRepaymentPhrase || (!isBankCredit && (

                    lower.contains("thank you for payment") ||

                    lower.contains("auto-debit successful")

                ))

        )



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

            isInternalTransfer -> TransactionType.TRANSFER

            isBillPayment -> TransactionType.PAYMENT

            isReversal -> TransactionType.REVERSAL

            isRefund -> TransactionType.REFUND

            isCashback -> TransactionType.CASHBACK

            isBankCredit -> TransactionType.REFUND

            isEmi -> TransactionType.EMI_INSTALLMENT

            isFee -> TransactionType.ANNUAL_FEE

            isInterest -> TransactionType.INTEREST_CHARGE

            isCashAdvance -> TransactionType.CASH_ADVANCE

            else -> TransactionType.PURCHASE

        }



        val isDebitCardAlert = lower.contains("debit card") ||

                lower.contains("dc ending") ||

                lower.contains("debit-card") ||

                lower.contains("debit card ending") ||

                lower.contains("atm cash") ||

                lower.contains("withdrawn from atm") ||

                lower.contains("atm withdrawal")



        val hasAccountDebitMention = lower.contains("debited from a/c") || lower.contains("from your a/c") ||

                lower.contains("from a/c") || lower.contains("from account") || lower.contains("from acct") ||

                lower.contains("debited from your account") || lower.contains("acct ending") || lower.contains("a/c ending") ||

                lower.contains("account ending") ||

                Regex("(?i)\\b(in|from|to)\\s+(your\\s+)?(ac|a/c|acc|acct|account)\\b").containsMatchIn(lower) ||

                Regex("(?i)\\bdebited.*\\b(ac|a/c|acc|acct|account)\\b").containsMatchIn(lower) ||

                Regex("(?i)\\bcredited.*\\b(in|to)\\s+(your\\s+)?(ac|a/c|acc|acct|account)\\b").containsMatchIn(lower)



        val isExplicitCreditCardMention = !isDebitCardAlert && (

                lower.contains("credit card") ||

                lower.contains("credit limit") ||

                lower.contains("sbi card") ||

                lower.contains("onecard") ||

                lower.contains("amex") ||

                lower.contains("bobcard") ||

                lower.contains("rupay credit") ||

                lower.contains("rupay card") ||

                lower.contains("slice cc") ||
                lower.contains("avl lmt") ||
                lower.contains("available limit") ||
                (lower.contains("block ") && lower.contains("card")) ||
                lower.contains("bank card xx") ||
                lower.contains("card xx") ||

                (senderAddress?.contains("CRD", ignoreCase = true) == true || senderAddress?.contains("CARD", ignoreCase = true) == true) ||

                Regex("(?i)\\bcard\\s*[-:]?\\s*[*xX•]{0,4}([0-9]{2,4})\\b").containsMatchIn(lower) ||

                (!hasAccountDebitMention && (

                    lower.contains("card ending") ||

                    lower.contains("on your card") ||

                    lower.contains("card no") ||

                    lower.contains("swiped")

                ))

        )



        val isExplicitBankNameMention = lower.contains("payments bank") ||

                lower.contains("payment bank") ||

                lower.contains("airtel payments bank") ||

                lower.contains("airtel bank") ||

                lower.contains("airbnk") ||

                lower.startsWith("boi -") || lower.contains("boi -") || lower.contains("bank of india") ||

                (lower.contains("airtel") && (lower.contains("xx") || lower.contains("a/c") || lower.contains("account")) && !lower.contains("airtel axis")) ||

                (lower.contains("slice") && (lower.contains("bank") || lower.contains("3875") || lower.contains("a/c")) && !lower.contains("rupay credit") && !lower.contains("slice cc")) ||

                (lower.contains("small finance bank") && !lower.contains("rupay credit") && !lower.contains("credit card")) ||

                lower.contains("bank a/c") ||

                lower.contains("bank account")



        val isWalletAlert = !isDebitCardAlert && !hasAccountDebitMention && (

                lower.contains("wallet balance") ||

                lower.contains("paytm wallet") ||

                lower.contains("phonepe wallet") ||

                lower.contains("amazon pay balance") ||

                lower.contains("wallet top-up") ||

                lower.contains("wallet topup") ||

                lower.contains("money added to wallet") ||

                (lower.contains("wallet") && (lower.contains("balance") || lower.contains("debited from wallet") || lower.contains("paid from wallet")))

        )



        val isBankAccountAlert = isDebitCardAlert || hasAccountDebitMention || isExplicitBankNameMention || (!isExplicitCreditCardMention && !isWalletAlert && (

                lower.contains("savings") ||

                lower.contains("current a/c") ||

                lower.contains("sb a/c") ||

                lower.contains("ca a/c") ||

                lower.contains("a/c") ||

                Regex("(?i)\\b(a/c|ac|acc|acct|account)\\b\\s*[-:]?\\s*[*xX•]{0,6}([0-9]{3,6})\\b").containsMatchIn(lower) ||

                lower.contains("account") ||

                lower.contains("acct") ||

                lower.contains("upi") ||

                lower.contains("imps") ||

                lower.contains("neft") ||

                lower.contains("rtgs") ||

                lower.contains("atm cash") ||

                lower.contains("withdrawn from atm") ||

                isSalary

        ))



        val isCreditCardAlert = isExplicitCreditCardMention && !isDebitCardAlert

        val isDepositAlert = AccountDetectionEngine.isDepositAlert(lower)



        val detectedAccountType = when {

            isDepositAlert -> "INVESTMENT"

            isWalletAlert -> "WALLET"

            isBankAccountAlert && !isCreditCardAlert -> "BANK_ACCOUNT"

            isCreditCardAlert && !isBankAccountAlert -> "CREDIT_CARD"

            isCreditCardAlert && isBankAccountAlert -> {

                // Conflict resolution:

                if (isBillPayment || lower.contains("towards credit card") || lower.contains("for credit card") || lower.contains("bill payment")) {

                    val mentionsCardSuffix = (lower.contains("card ending") || lower.contains("card no") || lower.contains("card xx")) &&

                            cards.any { !it.isArchived && !it.lastFourDigits.isNullOrBlank() && lower.contains(it.lastFourDigits) }

                    if (mentionsCardSuffix) {

                        "CREDIT_CARD" // Explicit repayment towards a user's credit card

                    } else if (hasAccountDebitMention || lower.contains("debited from a/c") || lower.contains("debited from") || isDebitCardAlert) {

                        "BANK_ACCOUNT" // Bank outflow paying a card bill

                    } else {

                        "CREDIT_CARD" // Card settlement receipt

                    }

                } else if (lower.contains("rupay credit") || lower.contains("slice cc") || lower.contains("credit card")) {

                    "CREDIT_CARD"

                } else {

                    "BANK_ACCOUNT"

                }

            }

            else -> "UNCERTAIN"

        }



        val isIncomeOrCredit = when (detectedAccountType) {

            "BANK_ACCOUNT" -> isBankCredit || isSalary || isCashback || isInterestCredit || isDisbursement ||

                    lower.contains("credited") || lower.contains("received in") || lower.contains("credited to")

            "CREDIT_CARD" -> isBillPayment || isRefund || isReversal || isCashback ||

                    lower.contains("credited") || lower.contains("payment received") || lower.contains("refund")

            "WALLET" -> isCashback || isRefund || lower.contains("added to wallet") || lower.contains("top-up") || lower.contains("topup")

            else -> txType.isIncomeOrCredit || lower.contains("credited") || isSalary || isCashback

        }



        // Strict Account & Transaction Type Compatibility (Section 3 & Section 9)

        val resolvedTxType = when (detectedAccountType) {

            "BANK_ACCOUNT" -> {

                when {

                    isInternalTransfer || isBillPayment -> TransactionType.TRANSFER

                    isReversal -> TransactionType.REVERSAL

                    isRefund -> TransactionType.REFUND

                    isCashback -> TransactionType.CASHBACK

                    isIncomeOrCredit -> TransactionType.REFUND

                    else -> TransactionType.PURCHASE // Bank Outflow / Debit

                }

            }

            "CREDIT_CARD" -> {

                when {

                    isBillPayment -> TransactionType.PAYMENT

                    isReversal -> TransactionType.REVERSAL

                    isRefund -> TransactionType.REFUND

                    isCashback -> TransactionType.CASHBACK

                    isEmi -> TransactionType.EMI_INSTALLMENT

                    isFee -> TransactionType.ANNUAL_FEE

                    isInterest -> TransactionType.INTEREST_CHARGE

                    isCashAdvance -> TransactionType.CASH_ADVANCE

                    else -> TransactionType.PURCHASE // Card Spend

                }

            }

            else -> txType

        }



        val financialEventType = when {

            isFailed -> FinancialEventType.FAILED_TRANSACTION

            isPending -> FinancialEventType.PENDING_TRANSACTION

            isInternalTransfer -> FinancialEventType.INTERNAL_TRANSFER

            detectedAccountType == "BANK_ACCOUNT" && isIncomeOrCredit -> FinancialEventType.BANK_CREDIT

            detectedAccountType == "BANK_ACCOUNT" -> FinancialEventType.BANK_DEBIT

            isBillPayment -> FinancialEventType.CARD_REPAYMENT

            isReversal -> FinancialEventType.REVERSAL

            isRefund -> FinancialEventType.REFUND

            isWalletAlert && isIncomeOrCredit -> FinancialEventType.WALLET_TOPUP

            isWalletAlert -> FinancialEventType.WALLET_PAYMENT

            isDisbursement -> FinancialEventType.LOAN_DISBURSEMENT

            isInsurancePremium -> FinancialEventType.INSURANCE_PREMIUM

            detectedAccountType == "CREDIT_CARD" -> FinancialEventType.CARD_SPENDING

            else -> if (isIncomeOrCredit) FinancialEventType.BANK_CREDIT else FinancialEventType.BANK_DEBIT

        }



        // 3. Card Suffix (Last 4 Digits) Extraction

        var cardSuffix: String? = null

        for (p in CARD_SUFFIX_PATTERNS) {

            val matcher = p.matcher(trimmed)

            if (matcher.find()) {

                val matched = matcher.group(1)?.trim() ?: ""

                cardSuffix = if (matched.length >= 4) matched.takeLast(4) else matched

                break

            }

        }



        // 4. Merchant Extraction

        var merchant: String? = null

        if (isInternalTransfer) {

            merchant = "Internal Self-Transfer"

        } else if (isBillPayment) {

            val viaApp = when {

                lower.contains("cred") -> "CRED"

                lower.contains("cheq") -> "Cheq"

                lower.contains("phonepe") -> "PhonePe"

                lower.contains("gpay") || lower.contains("google pay") -> "Google Pay"

                lower.contains("paytm") -> "Paytm"

                lower.contains("mobikwik") -> "MobiKwik"

                lower.contains("netbanking") || lower.contains("net banking") -> "NetBanking"

                lower.contains("autopay") || lower.contains("auto-pay") || lower.contains("auto debit") || lower.contains("auto-debit") -> "Auto-Debit"

                else -> null

            }

            merchant = if (viaApp != null) "Credit Card Bill Payment ($viaApp)" else "Credit Card Bill Payment"

        } else if (isSalary) {

            merchant = "Salary Credit"

        } else if (isCashback) {

            merchant = if (lower.contains("one97") || lower.contains("paytm")) "Paytm Cashback" else "Cashback Credit"

        } else if (isInterestCredit) {

            merchant = "Interest Credit"

        } else if (isDisbursement) {

            merchant = "Loan Disbursement"

        } else if (isInsurancePremium) {

            merchant = "Insurance Premium Payment"

        } else {

            // Priority 0a: Explicit ICICI / HDFC / Axis format "for UPI-<id>-<merchant>"

            val iciciUpiMatcher = Pattern.compile("for\\s+UPI[-_]?(?:[0-9]+[-_])?([A-Za-z0-9\\s&._-]+?)(?:\\s*\\.|\\s+To\\s+dispute|\\s+Call|\\s+SMS|$)", Pattern.CASE_INSENSITIVE).matcher(trimmed)

            if (iciciUpiMatcher.find()) {

                val candidate = cleanMerchantName(iciciUpiMatcher.group(1)?.trim() ?: "")

                if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer") {

                    merchant = candidate

                }

            }



            // Priority 0b: "credited and debited ... and credited to <merchant> via UPI"

            if (merchant == null) {

                val creditedToMatcher = Pattern.compile("(?:credited to|paid to|transferred to|sent to)\\s+([A-Za-z0-9\\s&._-]{2,32}?)(?:\\s+via\\s+upi|\\s+from\\s+a/c|\\s+from\\s+your|\\s+on\\b|\\.|,|\n|$)", Pattern.CASE_INSENSITIVE).matcher(trimmed)

                if (creditedToMatcher.find()) {

                    val candidate = cleanMerchantName(creditedToMatcher.group(1)?.trim() ?: "")

                    if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer") {

                        merchant = candidate

                    }

                }

            }



            // Priority 0c: "credited with ... by <merchant>" (e.g. by Bharat Pe)

            if (merchant == null) {

                val creditedByMatcher = Pattern.compile("(?:credited with.*?by|credited by)\\s+([A-Za-z0-9\\s&._-]{2,32}?)(?:\\s*\\.|\\s+NEFT|\\s+Ref|\\s+Avl|$)", Pattern.CASE_INSENSITIVE).matcher(trimmed)

                if (creditedByMatcher.find()) {

                    val candidate = cleanMerchantName(creditedByMatcher.group(1)?.trim() ?: "")

                    if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer") {

                        merchant = candidate

                    }

                }

            }



            // Priority 0d: "order successful ... for <merchant>" or "for <merchant>" (e.g. Kolkata Metro QR Tickets)

            if (merchant == null) {

                val orderForMatcher = Pattern.compile("(?:order\\s+successful.*?for|booked.*?for|for\\s+)([A-Za-z0-9\\s&._-]{2,32}?)(?:\\s+upi\\s+id|\\s+from\\b|\\s+via\\b|\\.|,|\n|$)", Pattern.CASE_INSENSITIVE).matcher(trimmed)

                if (orderForMatcher.find()) {

                    val candidate = cleanMerchantName(orderForMatcher.group(1)?.trim() ?: "")

                    val isCardholder = cards.any { card -> !card.cardholderName.isNullOrBlank() && candidate.contains(card.cardholderName, ignoreCase = true) }

                    if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer" && !isCardholder) {

                        merchant = candidate

                    }

                }

            }



            // Priority 1: Primary Merchant Pattern (at AMAZON | in*UBER | Info: POS ...)

            if (merchant == null) {

                val primaryMatcher = PRIMARY_MERCHANT_PATTERN.matcher(trimmed)

                while (primaryMatcher.find()) {

                    val candidate = cleanMerchantName(primaryMatcher.group(1)?.trim() ?: "")

                    val isCardholder = cards.any { card -> !card.cardholderName.isNullOrBlank() && candidate.contains(card.cardholderName, ignoreCase = true) }

                    if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer" && !isCardholder) {

                        merchant = candidate

                        break

                    }

                }

            }



            // Priority 2: Secondary Merchant Pattern (to SWIGGY | for CROMA)

            if (merchant == null) {

                val secondaryMatcher = SECONDARY_MERCHANT_PATTERN.matcher(trimmed)

                while (secondaryMatcher.find()) {

                    val candidate = cleanMerchantName(secondaryMatcher.group(1)?.trim() ?: "")

                    val isCardholder = cards.any { card -> !card.cardholderName.isNullOrBlank() && candidate.contains(card.cardholderName, ignoreCase = true) }

                    if (!isBankOrCardKeyword(candidate) && candidate != "Card Payment / Transfer" && candidate != "Account Transfer" && !isCardholder) {

                        merchant = candidate

                        break

                    }

                }

            }



            if (merchant == null) {

                merchant = when {

                    isCashAdvance -> "ATM Cash Withdrawal"

                    isRefund -> "Refund / Reversal"

                    isBankCredit -> "Account Credit"

                    lower.contains("smschrgs") || lower.contains("sms charges") -> "Bank SMS Charges"

                    lower.contains("debited(trf)") || lower.contains("debited (trf)") -> "Bank Transfer"

                    isBankAccountAlert -> "Account Debit"

                    isWalletAlert -> "Wallet Transfer"

                    lower.contains("upi") -> "UPI Payment"

                    else -> "Card Purchase"

                }

            }

        }



        // 5. Bank Identification

        var detectedBank: String? = null



        // Check if bank name is explicitly in the card / account owner phrase (e.g. "on AU Bank Credit Card x4621" or "From: ... Airtel xx5783")

        val issuerContextRegex = Regex("(?i)(?:on|from|in|towards)\\s+(?:your\\s+)?([A-Za-z0-9\\s@\\.]{2,35}?)\\s+(?:credit\\s+card|card|debit\\s+card|a/c|account|wallet|xx[0-9]{2,4}|••[0-9]{2,4}|[0-9]{4})")

        val issuerMatch = issuerContextRegex.find(trimmed)

        if (issuerMatch != null) {

            val issuerClause = issuerMatch.groupValues[1]

            for (matcher in BANK_MATCHERS) {

                if (matcher.pattern.matcher(issuerClause).find()) {

                    detectedBank = matcher.bankName

                    break

                }

            }

        }



        // Check full text for explicit bank mentions before fallback to host package

        if (detectedBank == null) {

            for (matcher in BANK_MATCHERS) {

                if (matcher.pattern.matcher(trimmed).find()) {

                    detectedBank = matcher.bankName

                    break

                }

            }

        }



        // Then check sender address if provided

        if (detectedBank == null && !senderAddress.isNullOrBlank()) {

            for (matcher in BANK_MATCHERS) {

                if (matcher.pattern.matcher(senderAddress).find()) {

                    detectedBank = matcher.bankName

                    break

                }

            }

        }



        // Fallback to source package (e.g. host UPI app or banking app)

        if (detectedBank == null && !sourcePackage.isNullOrBlank()) {

            for (matcher in BANK_MATCHERS) {

                if (matcher.appPackages.contains(sourcePackage)) {

                    detectedBank = matcher.bankName

                    break

                }

            }

        }



        // 6. Reference Number Extraction

        var refNumber: String? = null

        for (p in REF_PATTERNS) {

            val m = p.matcher(trimmed)

            if (m.find()) {

                refNumber = normalizeReferenceNumber(m.group(1))

                if (!refNumber.isNullOrBlank()) break

            }

        }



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



        // 8. Match Against User's Card Portfolio

        var matchedCardId: String? = null

        var matchedCardName: String? = null

        var isCardSuffixMatched = false



        val isCardAlert = detectedAccountType == "CREDIT_CARD"



        if (autoDetectAccounts && cards.isNotEmpty() && isCardAlert) {

            val targetSuffix = cardSuffix

            val targetBank = detectedBank

            if (targetSuffix != null) {

                val candidateCards = cards.filter { it.lastFourDigits == targetSuffix || it.lastFourDigits?.endsWith(targetSuffix) == true }

                val bankMatchingCards = if (targetBank != null) {

                    candidateCards.filter {

                        AccountDetectionEngine.areBanksMatching(it.bankName, targetBank)

                    }

                } else {

                    candidateCards

                }

                val matched = if (bankMatchingCards.size == 1) bankMatchingCards.first() else null

                if (matched != null) {

                    matchedCardId = matched.id

                    matchedCardName = matched.nickname

                    isCardSuffixMatched = true

                    if (detectedBank == null) detectedBank = matched.bankName

                }

            }

            // Fallback: If user has exactly one card from this issuer, and the alert is an explicit bank credit card alert with NO conflicting suffix

            val issuerCards = if (targetBank != null) cards.filter { !it.isArchived && AccountDetectionEngine.areBanksMatching(it.bankName, targetBank) } else emptyList()

            if (matchedCardId == null && cardSuffix == null) {

                val candidate = when {

                    issuerCards.size == 1 -> issuerCards.first()

                    cards.size == 1 && (detectedBank == null || AccountDetectionEngine.areBanksMatching(cards.first().bankName, detectedBank)) -> cards.first()

                    else -> null

                }

                if (candidate != null) {

                    matchedCardId = candidate.id

                    matchedCardName = candidate.nickname

                    if (detectedBank == null) detectedBank = candidate.bankName

                    isCardSuffixMatched = true

                }

            }

        }



        // 9. Card Variant Detection (e.g. Amazon Pay, Millennia, Regalia, Coral)

        val detectedVariant = CardVariantDetector.detectVariant(

            bankName = detectedBank ?: "",

            nickname = matchedCardName ?: "",

            rawText = trimmed

        )



        // 10. Predict Category

        val predictedCategory = when {

            isInternalTransfer -> "cat_financial"

            isBillPayment -> "cat_utilities"

            smartAiSuggestions -> AutomaticDetectionEngine.predictCategory(merchant)

            else -> "cat_other"

        }



        // 11. Confidence Scoring

        var confidence = 0.20f // Base starting confidence for passing filter



        if (amountMinor > 0L) confidence += 0.20f

        if (cardSuffix != null) confidence += 0.20f

        if (isCardSuffixMatched) confidence += 0.25f

        if (detectedBank != null) confidence += 0.10f

        if (merchant != "Card Purchase" && merchant != "Card Merchant" && merchant != "Credit Card Bill Payment") confidence += 0.10f

        if (refNumber != null) confidence += 0.05f



        // Confidence adjustment: If card suffix is explicitly present, reward detection

        if (cardSuffix == null && detectedBank == null) {

            confidence -= 0.15f

        }



        val clampedConfidence = confidence.coerceIn(0.1f, 1.0f)

        val adjustedConfidence = if (detectedAccountType == "UNCERTAIN") {

            clampedConfidence.coerceAtMost(0.55f)

        } else {

            clampedConfidence

        }



        // 12. Generate Idempotent Dedupe Fingerprint
        val dedupeFingerprint = if (!refNumber.isNullOrBlank()) {
            if (detectedAccountType == "BANK_ACCOUNT") {
                "ref:bank:$refNumber:$amountMinor"
            } else {
                "ref:$refNumber:$amountMinor"
            }
        } else {
            val cleanM = cleanMerchantName(merchant).lowercase().replace(Regex("[^a-z0-9]"), "")
            val suffix = cardSuffix ?: "any"
            val bank = detectedBank?.lowercase()?.replace(Regex("[^a-z0-9]"), "") ?: "any"
            val snippetHash = (sanitizedSnippet.ifBlank { trimmed }).hashCode().toString(16)
            val timeBucket = timestamp / 120000L
            "msg:$amountMinor:$suffix:$bank:$cleanM:${financialEventType.name}:$timeBucket:$snippetHash"
        }



        if (adjustedConfidence < 0.50f) {

            UncertainMessageStore.recordUncertainMessage(

                rawText = trimmed,

                timestamp = timestamp,

                channel = channel,

                sender = senderAddress,

                rejectionReason = "Confidence score below threshold ($adjustedConfidence < 0.50)",

                confidenceScore = adjustedConfidence,

                detectedAmountMinor = amountMinor

            )

        }



        return DetectedTransaction(

            id = UUID.randomUUID().toString(),

            amountMinor = amountMinor,

            currencyCode = currencyCode,

            merchantName = merchant,

            predictedCategory = predictedCategory,

            cardSuffix = cardSuffix,

            bankName = detectedBank,

            matchedCardId = matchedCardId,

            matchedCardName = matchedCardName,

            detectedVariant = detectedVariant,

            transactionType = resolvedTxType,

            transactionDate = timestamp,

            referenceNumber = refNumber,

            rawText = sanitizedSnippet,

            confidenceScore = adjustedConfidence,

            originChannel = channel,

            sourcePackage = sourcePackage,

            status = DetectedTransactionStatus.PENDING,

            savedTransactionId = null,

            dedupeFingerprint = dedupeFingerprint,

            isEmiDetected = isEmi,

            emiTenureMonths = emiTenure,

            emiMonthlyAmountMinor = emiMonthlyAmountMinor,

            isPotentialDuplicate = false,

            eventStatus = eventStatus,

            financialEventType = financialEventType,

            accountType = detectedAccountType,

            createdAt = timestamp,

            updatedAt = timestamp

        )

    }



    fun extractBankName(text: String, senderAddress: String? = null, sourcePackage: String? = null): String? {

        val trimmed = text.trim()

        val issuerContextRegex = Regex("(?i)(?:on|from|in|towards)\\s+(?:your\\s+)?([A-Za-z0-9\\s]{3,30}?)\\s+(?:credit\\s+card|card|debit\\s+card|a/c|account|wallet)")

        val issuerMatch = issuerContextRegex.find(trimmed)

        if (issuerMatch != null) {

            val issuerClause = issuerMatch.groupValues[1]

            for (matcher in BANK_MATCHERS) {

                if (matcher.pattern.matcher(issuerClause).find()) {

                    return matcher.bankName

                }

            }

        }

        if (!sourcePackage.isNullOrBlank()) {

            for (matcher in BANK_MATCHERS) {

                if (matcher.appPackages.contains(sourcePackage)) {

                    return matcher.bankName

                }

            }

        }

        if (!senderAddress.isNullOrBlank()) {

            for (matcher in BANK_MATCHERS) {

                if (matcher.pattern.matcher(senderAddress).find()) {

                    return matcher.bankName

                }

            }

        }

        for (matcher in BANK_MATCHERS) {

            if (matcher.pattern.matcher(trimmed).find()) {

                return matcher.bankName

            }

        }

        return null

    }



    fun cleanMerchantName(raw: String): String {

        var cleaned = raw

            .replace(Regex("(?i)^(?:at|to|from|in\\*|vpa\\s+|for)\\s+"), "")

            .replace(Regex("^[A-Z0-9]{2,5}\\*"), "")

            .replace(Regex("(?i)\\s+(?:bangalore|mumbai|delhi|hyderabad|chennai|pune|gurgaon|noida|in|india)\\b.*$"), "")

            .replace(Regex("[^A-Za-z0-9\\s&\\.\\-_]"), "")

            .trim()

            .take(32)



        // Strip leading titles like MR. , DR. , MRS.

        cleaned = cleaned.replace(Regex("(?i)^(?:mr\\.?|mrs\\.?|ms\\.?|dr\\.?|shri)\\s+"), "").trim()



        // Strip UPI prefixes e.g. UPI-630204707577-MOHAN -> MOHAN, UPI/MOHAN SAMANTA -> MOHAN SAMANTA

        cleaned = cleaned.replace(Regex("(?i)^upi[/-](?:\\d+[-/])?"), "").trim()



        if (cleaned.equals("Bharat Pe", ignoreCase = true)) {

            cleaned = "BharatPe"

        }



        if (cleaned.contains("ONE97", ignoreCase = true)) {

            return "Paytm Cashback"

        }



        // If candidate is purely numbers (5-15 digits e.g. shortcodes like 5676767, phone numbers, or account numbers)

        if (cleaned.isBlank() || cleaned.matches(Regex("^[0-9]{5,15}$"))) {

            return "Card Payment / Transfer"

        }



        // If candidate is a currency representation (e.g. "INR 2", "Rs", "INR")

        if (cleaned.matches(Regex("(?i)^(?:INR|Rs\\.?|USD|EUR|GBP)\\b.*"))) {

            return "Card Payment / Transfer"

        }



        // If candidate is an account pronoun (e.g. "you", "your a/c", "my a/c", "your ac xx0318")

        if (cleaned.matches(Regex("(?i)^(?:you|your\\s+a/?c|my\\s+a/?c|a/?c\\s*xx|account)\\b.*"))) {

            return "Account Transfer"

        }



        // If candidate is a support or junk keyword (e.g. from "Call 180023400 for help")

        if (cleaned.lowercase() in setOf("help", "support", "assistance", "queries", "query", "dispute", "call", "info", "details", "care", "customer care")) {

            return "Account Transfer"

        }



        // If candidate is a lone title or stopword

        if (cleaned.uppercase() in setOf("MR", "MRS", "DR", "RS", "INR", "PE", "MERCHANT", "YOU")) {

            return "Card Payment / Transfer"

        }



        return cleaned

    }



    private fun isBankOrCardKeyword(name: String): Boolean {

        val lower = name.lowercase().trim()

        val junkKeywords = setOf(

            "help", "support", "assistance", "queries", "query", "dispute", "call", "info", "details",

            "more info", "customer care", "block", "feedback", "contact", "care"

        )

        if (junkKeywords.contains(lower) || lower.startsWith("call ") || lower.startsWith("contact ")) {

            return true

        }

        return lower.contains("bank") || lower.contains("card") || lower.contains("hdfc") ||

                lower.contains("sbi") || lower.contains("icici") || lower.contains("axis") ||

                lower.contains("kotak") || lower.contains("amex") || lower.contains("a/c") ||

                lower.contains("account") || lower.contains("onecard") || lower.contains("federal") ||

                lower.contains("scapia") || lower.contains("canara") || lower.contains("pnb") ||

                lower.contains("baroda") || lower.contains("idfc") || lower.contains("union") ||

                lower.contains("rbl") || lower.contains("indusind") || lower.contains("slice") ||

                lower.contains("au bank") || lower.contains("bandhan") || lower.contains("yes bank") ||

                lower.contains("standard chartered") || lower.contains("hsbc") || lower.contains("citi") ||

                lower.contains("punjab national")

    }



    private fun isStatementOrRevisionAlert(lower: String): Boolean {

        // If the message is explicitly about a refund, reversal, or purchase/payment,

        // it is a transaction notification even if it mentions updated/revised dues at the end.

        if (lower.contains("refund") || lower.contains("reversed") || lower.contains("credited to") ||

            lower.contains("debited") || lower.contains("spent") || lower.contains("payment received") ||

            lower.contains("credited back")) {

            return false

        }

        if (lower.contains("revised") && (lower.contains("amount due") || lower.contains("amt due") || lower.contains("total due"))) {

            return true

        }

        if ((lower.contains("statement generated") || lower.contains("e-statement") || lower.contains("bill generated")) &&

            (lower.contains("due date") || lower.contains("pay by") || lower.contains("min due") || lower.contains("total due") || lower.contains("amt due"))) {

            return true

        }

        if ((lower.contains("total amt due") || lower.contains("total amount due")) &&

            (lower.contains("due date") || lower.contains("pay by") || lower.contains("min amt due") || lower.contains("min due"))) {

            return true

        }

        return false

    }

}

