package com.creditcardmanager.app.domain.detection



import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.model.CardNetwork

import com.creditcardmanager.app.domain.model.CreditCard

import com.creditcardmanager.app.domain.model.DetectedAccount

import com.creditcardmanager.app.domain.model.DetectedAccountStatus

import com.creditcardmanager.app.domain.model.DetectedAccountType

import java.util.UUID

import java.util.regex.Pattern



/**

 * Intelligent Account & Card Discovery Engine.

 *

 * Parses historical and incoming SMS messages / emails to discover credit cards and bank accounts.

 * Extracts bank names, masked 4-digit suffixes, card variants, networks, credit limits,

 * available limits, current balances, and billing cycle days.

 *

 * Automatically deduplicates and checks against the user's existing card portfolio

 * to prevent duplicates, while identifying genuine updates (e.g., credit limit upgrades).

 */

object AccountDetectionEngine {



    // Bank matchers with SMS sender headers and regexes

    private val BANK_PROFILES = listOf(

        BankRule("HDFC Bank", listOf("HDFCBK", "HDFCBN", "HDFC"), Pattern.compile("\\b(HDFC|HDFCBK|HDFC\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("SBI Card", listOf("SBICRD", "SBICARD", "MYSBIC", "SBIPSG"), Pattern.compile("\\b(SBI\\s+CARD|SBICARD|SBICRD|STATE\\s+BANK\\s+CARD)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("State Bank of India", listOf("SBIINB", "SBISMS", "SBIUPI", "SBIBNK", "SBI"), Pattern.compile("\\b(STATE\\s+BANK\\s+OF\\s+INDIA|SBI\\s+BANK|SBIINB|\\bSBI\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("ICICI Bank", listOf("ICICIB", "ICICIT", "ICICI"), Pattern.compile("\\b(ICICI|ICICIB|ICICI\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Axis Bank", listOf("AXISBK", "AXISB", "AXIS"), Pattern.compile("\\b(AXIS|AXISBK|AXIS\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Kotak Mahindra Bank", listOf("KOTAKB", "KOTAK", "KMBANK"), Pattern.compile("\\b(KOTAK|KMB|KOTAK\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("American Express", listOf("AMEXIN", "AMEX"), Pattern.compile("\\b(AMEX|AMERICAN\\s+EXPRESS)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("OneCard", listOf("ONECRD", "ONECARD", "FPL"), Pattern.compile("\\b(ONECARD|FPL)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Federal Bank", listOf("FEDBNK", "FEDERAL", "SCAPIA"), Pattern.compile("\\b(FEDERAL|FEDBK|FEDBNK|SCAPIA)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("IDFC FIRST Bank", listOf("IDFCFB", "IDFCFIRST", "IDFC"), Pattern.compile("\\b(IDFC|IDFCFIRST|IDFCFB)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("RBL Bank", listOf("RBLCRD", "RBLBNK", "RBL"), Pattern.compile("\\b(RBL|RBLBANK|RBLCRD)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("IndusInd Bank", listOf("INDUSB", "INDUSIND"), Pattern.compile("\\b(INDUSIND|INDUSB)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Yes Bank", listOf("YESBNK", "YESBK"), Pattern.compile("\\b(YES\\s+BANK|YESBK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Standard Chartered", listOf("SCBSMS", "STANCHAR", "SCB"), Pattern.compile("\\b(SCB|STANCHAR|STANDARD\\s+CHARTERED)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("BOBCARD", listOf("BOBCRD", "BOBCARD", "BOB"), Pattern.compile("\\b(BOBCRD|BOBCARD|BANK\\s+OF\\s+BARODA|BOB\\s+CARD)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("AU Small Finance Bank", listOf("AUBANK", "AUBK", "AU"), Pattern.compile("\\b(AU\\s*BANK|AUBANK|AU\\s*SMALL\\s*FINANCE)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Bandhan Bank", listOf("BDNSMS", "BANDHAN"), Pattern.compile("\\b(BDNSMS|BANDHAN|BANDHAN\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("slice", listOf("SLCEIT", "SLICE"), Pattern.compile("\\b(SLICE|SLCBNK|SLCEIT)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("HSBC", listOf("HSBCIN", "HSBC"), Pattern.compile("\\b(HSBC|HSBC\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Citi", listOf("CITIBK", "CITI"), Pattern.compile("\\b(CITI|CITIBK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("DBS Bank", listOf("DBSBNK", "DBSBK", "DBS"), Pattern.compile("\\b(DBS|DBS\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Punjab National Bank", listOf("PNBSMS", "PNB"), Pattern.compile("\\b(PNB|PUNJAB\\s+NATIONAL\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Canara Bank", listOf("CANBNK", "CANARA"), Pattern.compile("\\b(CANARA|CANBNK|CANARA\\s+BANK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Union Bank of India", listOf("UBISMS", "UNIONB", "UBI"), Pattern.compile("\\b(UNION\\s+BANK\\s+OF\\s+INDIA|UNION\\s+BANK|UBISMS|\\bUBI\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Bank of India", listOf("BOIIND", "BOISMS", "BOIBNK", "BOI"), Pattern.compile("\\b(BANK\\s+OF\\s+INDIA|BOISMS|BOIIND|BOIBNK|\\bBOI\\b)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Airtel Payments Bank", listOf("AIRBNK", "AIRTEL", "APB"), Pattern.compile("\\b(AIRTEL\\s+PAYMENTS\\s+BANK|AIRTEL\\s+BANK|AIRBNK)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("India Post Payments Bank", listOf("IPPB", "IPPBIN", "POSTBK"), Pattern.compile("\\b(INDIA\\s+POST\\s+PAYMENTS\\s+BANK|INDIA\\s+POST|IPPB|IPPBIN)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Paytm", listOf("PAYTM", "PAYTMB", "PYTM"), Pattern.compile("\\b(PAYTM|PAYTM\\s+WALLET)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("PhonePe", listOf("PHONEPE", "PHNPE"), Pattern.compile("\\b(PHONEPE|PHONEPE\\s+WALLET)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Amazon Pay", listOf("AMAZON", "AMZN", "AMZNPAY"), Pattern.compile("\\b(AMAZON\\s+PAY|AMAZONPAY)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Zerodha", listOf("ZERODHA", "KITE"), Pattern.compile("\\b(ZERODHA|KITE)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Groww", listOf("GROWW"), Pattern.compile("\\b(GROWW)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("Post Office", listOf("DOP", "INPOST"), Pattern.compile("\\b(POST\\s+OFFICE|INDIA\\s+POST|PPF)\\b", Pattern.CASE_INSENSITIVE)),

        BankRule("LIC of India", listOf("LICIND", "LICI"), Pattern.compile("\\b(LIC\\s+OF\\s+INDIA|LICI|\\bLIC\\b)\\b", Pattern.CASE_INSENSITIVE))

    )



    private data class BankRule(

        val bankName: String,

        val senderHeaders: List<String>,

        val bodyPattern: Pattern

    )



    // Regexes for identifying 4-digit card or account numbers

    private val CARD_SUFFIX_PATTERNS = listOf(

        Pattern.compile("(?:ending(?:\\s+with|\\s+in)?|card(?:\\s+no\\.?)?|xx|x{1,4}|••|•|\\*{1,4})\\s*[:\\.]?\\s*[*xX•\\.]{0,8}\\s*([0-9]{4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:credit\\s+card|sbi\\s+card|sbicard|onecard|amex|kotak\\s+card|icici\\s+card|hdfc\\s+card|axis\\s+card|federal\\s+card|bobcard|rbl\\s+card|yes\\s+bank\\s+card|indusind\\s+card)\\s*(?:ending(?:\\s+with|\\s+in)?|\\.\\.\\.|xx|x|\\*|•|#)?\\s*[:\\.]?\\s*[*xX•\\.]{0,12}\\s*([0-9]{4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:credit\\s+card|card)\\s*\\(?\\s*(?:xx|x|\\*|•)*\\s*([0-9]{4})\\)?", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:card\\s*#?\\s*|on\\s+card\\s+|towards\\s+card\\s+|card\\s+ending\\s+|card\\s+ending\\s+with\\s+|card\\s+ending\\s+in\\s+)(?:[*xX•\\.]{0,8})\\s*([0-9]{4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("\\b(?:xx|x|\\*|••){1,}([0-9]{4})\\b", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:cc|card)\\s*(?:xx|••|\\*|x)?\\s*([0-9]{4})\\b", Pattern.CASE_INSENSITIVE)

    )



    // Bank Account suffix pattern (e.g. "a/c linked 1234", "savings a/c *1234", "a/c ending 1234")

    // Strictly requires masking indicators (*, x, •, ...) OR explicit 'ending with/in' OR 'no.' so transaction IDs / amounts are never captured
    private val BANK_ACCOUNT_SUFFIX_PATTERN = Pattern.compile(
        "(?:savings\\s+a/c|current\\s+a/c|sb\\s+a/c|ca\\s+a/c|a/c\\s*(?:no\\.?)?|account\\s*(?:no\\.?)?|acct\\s*(?:no\\.?)?|acc\\s*(?:no\\.?)?|ac\\s*(?:no\\.?)?|airtel\\s*|slice\\s*)\\s*[:\\.-]?\\s*(?:(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:linked\\s+)?(?:[*xX•\\.]{0,16})|(?:ending(?:\\s+with|\\s+in)?\\s+)|(?:no\\.?\\s*[:\\.-]?\\s*))([0-9]{3,6})\\b",
        Pattern.CASE_INSENSITIVE
    )



    // Credit Limit Patterns: e.g. "Credit Limit: Rs. 1,50,000", "Total Limit: 200000", "Card Limit: ₹ 75,000", "Limit: Rs 3,00,000"

    internal val CREDIT_LIMIT_PATTERNS = listOf(

        Pattern.compile("(?:credit\\s+limit|total\\s+(?:credit\\s+)?limit|card\\s+limit|\\blimit)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:limit\\s+(?:increased|enhanced|upgraded)\\s+to)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE)

    )



    // Available Limit Patterns: e.g. "Avl Limit: Rs. 95,000", "Avail Limit: Rs. 1,45,000", "Available Credit: ₹ 1,20,000", "Avl Lmt: 50000"

    private val AVAILABLE_LIMIT_PATTERNS = listOf(

        Pattern.compile("(?:avl|avail|available)\\s+(?:credit\\s+)?limit\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:avl|avail|available)\\s+lmt\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:avl|avail|available)\\s+credit\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE)

    )



    // Total Due / Current Balance Patterns: e.g. "Total Amount Due: Rs 12,450", "Avail Bal: Rs. 1,25,430", "Outstanding principal is Rs 42,50,000"

    private val CURRENT_BALANCE_PATTERNS = listOf(

        Pattern.compile("(?:total(?:\\s+amount)?\\s+due|tot\\s+due|stmt\\s+bal(?:ance)?|closing\\s+bal(?:ance)?|current\\s+outstanding|outstanding\\s+(?:principal|balance)?|principal(?:\\s+outstanding)?)\\s*(?:is|[:\\.])?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE),

        Pattern.compile("(?:avail(?:able)?\\s+bal(?:ance)?|avl\\s+bal(?:ance)?|clear\\s+bal(?:ance)?|account\\s+bal(?:ance)?|wallet\\s+bal(?:ance)?|updated\\s+wallet\\s+bal(?:ance)?|bal(?:ance)?)\\s*(?:is|[:\\.])?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE)

    )



    // Statement / Due Day patterns

    private val STATEMENT_DAY_PATTERN = Pattern.compile(

        "(?:statement\\s+(?:date|dt)|stmt\\s+dt|closing\\s+date)\\s*[:\\.]?\\s*([0-9]{1,2})[\\s\\-/\\.]",

        Pattern.CASE_INSENSITIVE

    )

    private val DUE_DAY_PATTERN = Pattern.compile(

        "(?:payment\\s+due\\s+date|due\\s+date|pay\\s+by|due\\s+on)\\s*[:\\.]?\\s*([0-9]{1,2})[\\s\\-/\\.]",

        Pattern.CASE_INSENSITIVE

    )



    data class RawDetectionCandidate(

        val bankName: String,

        val suffix: String,

        val accountType: DetectedAccountType,

        val snippet: String,

        val timestamp: Long,

        val senderAddress: String?,

        val creditLimitMinor: Long?,

        val availableLimitMinor: Long?,

        val balanceMinor: Long?,

        val statementDay: Int?,

        val dueDay: Int?,

        val financialCategory: com.creditcardmanager.app.domain.model.FinancialCategory? = null,

        val customNickname: String? = null,

        val investedAmountMinor: Long? = null,

        val maturityDate: Long? = null,

        val maturityAmountMinor: Long? = null,

        val interestRateOrApr: Double? = null

    )



    /**

     * Parses an individual message snippet and returns candidate account data if detected.

     */

    fun parseCandidate(

        rawText: String,

        senderAddress: String?,

        timestamp: Long = System.currentTimeMillis()

    ): RawDetectionCandidate? {

        val trimmed = rawText.trim()

        if (trimmed.length < 15) return null



        val lower = trimmed.lowercase()



        // 0. REJECT: Promotional spam, loan offers, rewards spam, insurance ads, coupons, card application invitations

        val isPromo = lower.contains("pre-approved") || lower.contains("pre approved") ||

                lower.contains("congratulations") || lower.contains("flat ") || lower.contains("% off") ||

                lower.contains("scratch card") || lower.contains("win up to") || lower.contains("discount coupon") ||

                lower.contains("use code") || lower.contains("exclusive offer") || lower.contains("special offer") ||

                lower.contains("limited period offer") || lower.contains("apply for loan") || lower.contains("instant personal loan") ||

                lower.contains("loan up to") || lower.contains("loan offer") || lower.contains("term insurance starting at") ||

                lower.contains("protect your family") || lower.contains("buy insurance") || lower.contains("bonus points") ||

                lower.contains("reward points expiring") || lower.contains("upgrade your card") ||

                lower.contains("credit limit increase offer") || lower.contains("voucher worth") ||

                lower.contains("earn up to") || lower.contains("card application invitation") || lower.contains("apply now for card")

        if (isPromo) {

            return null

        }

        // 0b. REJECT: Non-financial card notices (Job card, SIM card, PAN card, Ration card, vehicle repair progress)
        if (lower.contains("job card") || lower.contains("working on your vehicle") ||
            lower.contains("sim card") || lower.contains("pan card") ||
            lower.contains("ration card") || lower.contains("aadhaar card")) {
            return null
        }

        // 0c. REJECT: Regulatory notices & non-sanctioned loan applications
        if (lower.contains("non-performing asset") || lower.contains("npa/npi") ||
            lower.contains("classification process of loan accounts") ||
            lower.contains("decision with regard to your loan application") ||
            lower.contains("loan application acknowledgement")) {
            return null
        }



        val upperSender = senderAddress?.uppercase()?.trim() ?: ""

        val isThirdPartyAggregator = upperSender.contains("AIRTEL") || upperSender.contains("AIRINF") || 

                upperSender.contains("AIRBNK") || upperSender.contains("TATANU") || upperSender.contains("TATANEU") || 

                upperSender.contains("MOBIKWIK") || upperSender.contains("CRED") || upperSender.contains("FREECHARGE") ||

                upperSender.contains("BBPS")



        // 3rd-party aggregators, payment apps & telecom bill reminders are NOT card issuers.

        // They frequently process payments for 3rd parties, family members, or send promotional payment links.

        // Therefore, third-party bill payment receipts and reminders cannot be used to discover new credit cards.

        if (isThirdPartyAggregator && (lower.contains("bill payment") || lower.contains("pay now on") || lower.contains("bill of rs") || lower.contains("payment for xxxx") || lower.contains("payment of rs"))) {

            if (!lower.contains("credit limit") && !lower.contains("total limit") && !lower.contains("e-statement")) {

                return null

            }

        }



        val resolution = FinancialCategoryResolver.resolve(trimmed, senderAddress)



        // 1. Identify Provider or Bank

        val detectedBank = identifyBank(trimmed, senderAddress)

            ?: resolution.detectedInstitution

            ?: when {

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET -> "Digital Wallet"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND -> "Mutual Fund"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.STOCK_ETF -> "Stock Broker"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.GOLD -> "Gold Portfolio"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.SILVER -> "Silver Portfolio"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE -> "Insurance Provider"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.GOVT_SCHEME -> "Govt Scheme"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.PPF -> "Public Provident Fund"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.EPF -> "Employees' Provident Fund"

                resolution.category == com.creditcardmanager.app.domain.model.FinancialCategory.NPS -> "National Pension System"

                else -> return null

            }



        // 2. Map Category & Account Type (with fallback category recovery if resolution was OTHER)

        var financialCategory = resolution.category

        if (financialCategory == com.creditcardmanager.app.domain.model.FinancialCategory.OTHER) {

            financialCategory = when {

                isCreditCardAlert(trimmed, senderAddress) -> com.creditcardmanager.app.domain.model.FinancialCategory.CREDIT_CARD

                isBankAccountAlert(trimmed) -> com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT

                isWalletAlert(lower, senderAddress) -> com.creditcardmanager.app.domain.model.FinancialCategory.WALLET

                isDepositAlert(lower) -> resolveDepositCategory(lower)

                isInvestmentAlert(lower) -> resolveInvestmentCategory(lower)

                isLoanAlert(lower) -> com.creditcardmanager.app.domain.model.FinancialCategory.LOAN

                isInsuranceAlert(lower) -> com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE

                else -> com.creditcardmanager.app.domain.model.FinancialCategory.OTHER

            }

        }



        val accountType = when (financialCategory) {

            com.creditcardmanager.app.domain.model.FinancialCategory.CREDIT_CARD -> DetectedAccountType.CREDIT_CARD

            com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT -> DetectedAccountType.BANK_ACCOUNT

            com.creditcardmanager.app.domain.model.FinancialCategory.WALLET -> DetectedAccountType.WALLET

            com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT,

            com.creditcardmanager.app.domain.model.FinancialCategory.RECURRING_DEPOSIT,

            com.creditcardmanager.app.domain.model.FinancialCategory.PPF,

            com.creditcardmanager.app.domain.model.FinancialCategory.EPF,

            com.creditcardmanager.app.domain.model.FinancialCategory.NPS,

            com.creditcardmanager.app.domain.model.FinancialCategory.GOVT_SCHEME -> DetectedAccountType.FIXED_DEPOSIT

            com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND,

            com.creditcardmanager.app.domain.model.FinancialCategory.STOCK_ETF,

            com.creditcardmanager.app.domain.model.FinancialCategory.GOLD,

            com.creditcardmanager.app.domain.model.FinancialCategory.SILVER -> DetectedAccountType.INVESTMENT

            com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE -> DetectedAccountType.INSURANCE

            com.creditcardmanager.app.domain.model.FinancialCategory.LOAN -> DetectedAccountType.LOAN

            com.creditcardmanager.app.domain.model.FinancialCategory.PROPERTY,

            com.creditcardmanager.app.domain.model.FinancialCategory.VEHICLE,

            com.creditcardmanager.app.domain.model.FinancialCategory.OTHER -> DetectedAccountType.OTHER_ASSET

        }



        // 2b. Extract Limits, Balances & Amounts

        val creditLimit = extractAmount(trimmed, CREDIT_LIMIT_PATTERNS)

        val availableLimit = extractAmount(trimmed, AVAILABLE_LIMIT_PATTERNS)

        val balance = extractAmount(trimmed, CURRENT_BALANCE_PATTERNS)



        // 2c. Strict Evidence Verification:

        // Do not create new accounts/products from ordinary transaction notifications or marketing

        val hasEvidenceOfNewProductOrAccount = when (accountType) {

            DetectedAccountType.CREDIT_CARD -> {

                val isDebitCard = lower.contains("debit card") || lower.contains("dc ending") ||

                        lower.contains("atm withdrawal") || lower.contains("atm cash")

                if (isDebitCard) {

                    false

                } else {

                    (creditLimit != null && creditLimit > 0L) ||

                            (availableLimit != null && availableLimit > 0L) ||

                            lower.contains("card issued") || lower.contains("card dispatched") ||

                            lower.contains("card activated") || lower.contains("welcome to your") ||

                            lower.contains("new credit card") || lower.contains("statement generated") ||

                            lower.contains("e-statement") || lower.contains("total amount due") ||

                            lower.contains("total amt due") || lower.contains("min amount due") ||

                            lower.contains("minimum amount due") || lower.contains("statement for card") ||

                            lower.contains("card statement") || lower.contains("card bill") ||

                            lower.contains("credit limit") || lower.contains("card upgraded") ||

                            lower.contains("card renewed") || lower.contains("card replaced") ||

                            lower.contains("due on") || lower.contains("payment received towards your credit card") ||

                            lower.contains("payment received towards your card") ||

                            lower.contains("bill payment received") ||

                            // Deep Credit Card detection: recognize all legitimate credit card spends, transactions & alerts

                            (isCreditCardAlert(trimmed, senderAddress) && (

                                lower.contains("spent") || lower.contains("charged") || lower.contains("used") ||

                                lower.contains("txn") || lower.contains("transaction") || lower.contains("alert") ||

                                lower.contains("purchased") || lower.contains("paid") || lower.contains("auth") ||

                                lower.contains("debited") || lower.contains("swiped") || lower.contains("pos") ||

                                lower.contains("e-com") || lower.contains("ending")

                            ))

                }

            }

            DetectedAccountType.BANK_ACCOUNT -> {

                (balance != null && balance > 0L) ||

                        lower.contains("account opened") || lower.contains("a/c opened") ||

                        lower.contains("account activated") || lower.contains("welcome to") ||

                        lower.contains("account number allocated") || lower.contains("a/c number allocated") ||

                        lower.contains("kyc verified") || lower.contains("e-statement for your account") ||

                        lower.contains("monthly statement of a/c") ||

                        ((lower.contains("a/c") || lower.contains("account") || lower.contains("acct") || lower.contains("sb ")) && (lower.contains("credited") || lower.contains("debited") || lower.contains("balance") || lower.contains("bal") || lower.contains("withdrawn") || lower.contains("transferred") || lower.contains("upi")))

            }

            DetectedAccountType.WALLET -> {

                lower.contains("wallet created") || lower.contains("wallet registered") ||

                        lower.contains("wallet activated") || lower.contains("welcome to") ||

                        lower.contains("wallet account opened") || lower.contains("wallet balance") ||

                        lower.contains("money added to wallet") || lower.contains("wallet top-up") || lower.contains("wallet topup") ||

                        (lower.contains("wallet") && (lower.contains("created") || lower.contains("activated") || lower.contains("add money") || lower.contains("account")))

            }

            DetectedAccountType.FIXED_DEPOSIT -> {

                ((lower.contains("fixed deposit") || lower.contains("term deposit") || lower.contains("fd")) &&

                        (lower.contains("booked") || lower.contains("opened") || lower.contains("created") || lower.contains("allocated") || lower.contains("renewed") || lower.contains("matured"))) ||

                        lower.contains("rd opened") || lower.contains("recurring deposit opened") ||

                        lower.contains("ppf account opened") || lower.contains("nsc issued") ||

                        lower.contains("sovereign gold bond") || lower.contains("scheme account")

            }

            DetectedAccountType.INVESTMENT -> {

                lower.contains("demat account opened") || lower.contains("trading account opened") ||

                        lower.contains("folio") || lower.contains("mutual fund") || lower.contains("sip of") || lower.contains("sip processed") ||

                        lower.contains("digital gold credited") || lower.contains("gold purchase confirmed") ||

                        (lower.contains("welcome to") && (lower.contains("zerodha") || lower.contains("groww") || lower.contains("upstox") || lower.contains("angel"))) ||

                        lower.contains("units allotted") || lower.contains("shares of") || lower.contains("order executed")

            }

            DetectedAccountType.LOAN -> {

                lower.contains("loan disbursed") || lower.contains("loan account opened") ||

                        lower.contains("loan emi a/c") || lower.contains("outstanding principal") ||

                        lower.contains("disbursed to your a/c") || lower.contains("disbursed to a/c") ||

                        lower.contains("loan sanctioned & disbursed") || lower.contains("loan active") ||

                        lower.contains("loan a/c") || lower.contains("loan account") ||

                        (lower.contains("emi") && lower.contains("loan"))

            }

            DetectedAccountType.INSURANCE -> {

                lower.contains("policy issued") || lower.contains("policy created") ||

                        lower.contains("policy no") || lower.contains("policy number") || lower.contains("policy bond") ||

                        (lower.contains("welcome to") && (lower.contains("insurance") || lower.contains("lic"))) ||

                        (lower.contains("premium") && (lower.contains("policy") || lower.contains("insurance")))

            }

            DetectedAccountType.OTHER_ASSET -> {

                balance != null || lower.contains("property") || lower.contains("vehicle") ||

                        lower.contains("real estate") || lower.contains("asset") || lower.contains("liability") ||

                        lower.contains("holding") || lower.contains("portfolio") || lower.contains("balance is")

            }

        }



        if (!hasEvidenceOfNewProductOrAccount) {

            return null

        }



        // 3. Extract 4-Digit Suffix or Identifier (strict 4 digits for cards and bank accounts)

        val extractedSuffix = extractSuffix(trimmed, accountType)

        val suffix = if (accountType == DetectedAccountType.CREDIT_CARD || accountType == DetectedAccountType.BANK_ACCOUNT) {

            if (extractedSuffix != null && extractedSuffix.length == 4 && extractedSuffix.all { it.isDigit() }) {

                extractedSuffix

            } else {

                return null

            }

        } else if (accountType == DetectedAccountType.OTHER_ASSET) {
            if (extractedSuffix.isNullOrBlank()) return null
            extractedSuffix
        } else {
            extractedSuffix ?: if (financialCategory == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) "" else "PRIMARY"
        }



        // 4b. Extract Term Deposit / Investment / Loan amounts & terms

        val bookedAmountPattern = Pattern.compile("(?:booked\\s+for|principal(?:\\s+amount)?|invested(?:\\s+amount)?|amount(?:\\s+invested)?|sip\\s+of)\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE)

        val maturityAmountPattern = Pattern.compile("(?:maturity\\s+(?:amount|value))\\s*[:\\.]?\\s*(?:(?:Rs\\.?|INR|₹)\\s*)?([0-9,]+(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE)

        val ratePattern = Pattern.compile("([0-9]+(?:\\.[0-9]{1,2})?)\\s*(?:%|percent)(?:\\s*p\\.?a\\.?)?", Pattern.CASE_INSENSITIVE)



        val investedAmount = extractAmount(trimmed, listOf(bookedAmountPattern))

        val maturityAmount = extractAmount(trimmed, listOf(maturityAmountPattern))

        val rate = run {

            val m = ratePattern.matcher(trimmed)

            if (m.find()) m.group(1)?.toDoubleOrNull() else null

        }



        // 5. Extract Statement and Due Days

        val statementDay = extractDay(trimmed, STATEMENT_DAY_PATTERN)

        val dueDay = extractDay(trimmed, DUE_DAY_PATTERN)



        val customNickname = when (accountType) {

            DetectedAccountType.WALLET -> if (detectedBank.contains("Wallet", ignoreCase = true)) detectedBank else "$detectedBank Wallet"

            DetectedAccountType.FIXED_DEPOSIT -> "$detectedBank ${financialCategory.displayName}"

            DetectedAccountType.INVESTMENT -> {

                val mFundMatcher = Pattern.compile("(?:in|towards)\\s+([A-Za-z0-9\\s]+(?:Fund|Growth|Direct|Plan|ETF|Index))", Pattern.CASE_INSENSITIVE).matcher(trimmed)

                if (mFundMatcher.find()) mFundMatcher.group(1)?.trim() else "$detectedBank ${financialCategory.displayName}"

            }

            DetectedAccountType.LOAN -> "$detectedBank Loan"

            DetectedAccountType.INSURANCE -> "$detectedBank Policy"

            else -> null

        }



        return RawDetectionCandidate(

            bankName = detectedBank,

            suffix = suffix,

            accountType = accountType,

            snippet = trimmed.take(200),

            timestamp = timestamp,

            senderAddress = senderAddress,

            creditLimitMinor = creditLimit,

            availableLimitMinor = availableLimit,

            balanceMinor = balance,

            statementDay = statementDay,

            dueDay = dueDay,

            financialCategory = financialCategory,

            customNickname = customNickname,

            investedAmountMinor = investedAmount,

            maturityAmountMinor = maturityAmount,

            interestRateOrApr = rate

        )

    }



    /**

     * Convenience parser for single message inspection (useful for unit testing and instant preview).

     */

    fun parseMessageForAccount(

        sender: String?,

        body: String,

        timestamp: Long = System.currentTimeMillis(),

        source: String = "SMS"

    ): com.creditcardmanager.app.domain.model.DetectedAccount? {

        val candidate = parseCandidate(body, sender, timestamp) ?: return null

        return consolidateAndMatch(listOf(candidate), emptyList()).firstOrNull()?.copy(sourceChannel = source)

    }



    fun consolidateAndMatch(

        candidates: List<RawDetectionCandidate>,

        existingCards: List<CreditCard>

    ): List<DetectedAccount> {

        return consolidateAndMatch(candidates, existingCards, emptyList())

    }



    /**

     * Consolidates parsed message candidates, groups by unique account/card (bank + suffix),

     * and performs duplicate prevention and conflict detection against existing user cards & financial portfolio records.

     */

    fun consolidateAndMatch(

        candidates: List<RawDetectionCandidate>,

        existingCards: List<CreditCard>,

        existingFinancialRecords: List<com.creditcardmanager.app.domain.model.FinancialRecord>

    ): List<DetectedAccount> {

        val grouped = candidates.groupBy {
            val normBank = normalizeBankName(it.bankName)
            if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {
                // Group card and bank candidates for the same bank + 4-digit suffix together
                // so voting resolves whether it's truly a credit card or bank account without duplicate split
                "PAYMENT_${normBank}_${it.suffix}"
            } else {
                "${it.accountType}_${normBank}_${it.suffix}"
            }
        }



        return grouped.mapNotNull { (_, groupCandidates) ->

            val first = groupCandidates.first()

            val bankName = first.bankName

            val suffix = first.suffix

            val messageCount = groupCandidates.size



            val normalizedBank = normalizeBankName(bankName)

            val altSig1 = "${normalizedBank}_${suffix}"

            val altSig2 = "${bankName}_${suffix}"

            if (AutomaticDetectionEngine.isSuppressed(altSig1) ||

                AutomaticDetectionEngine.isSuppressed(altSig2)

            ) {

                return@mapNotNull null

            }



            // 1. Check if user already has this card in existingCards

            val matchedCard = existingCards.firstOrNull { card ->

                val cardSuffix = card.lastFourDigits?.trim() ?: ""

                val sameSuffix = cardSuffix.isNotBlank() && suffix.isNotBlank() &&

                        (cardSuffix == suffix || cardSuffix.endsWith(suffix) || suffix.endsWith(cardSuffix))

                val sameBank = areBanksMatching(card.bankName, bankName)

                sameSuffix && sameBank

            }



            // 2. Check if user already has this record in existingFinancialRecords

            val matchedRecord = existingFinancialRecords.firstOrNull { rec ->

                val sameBank = areBanksMatching(rec.institutionOrIssuer, bankName)

                val recSuffix = rec.accountNumberMasked?.replace(Regex("[^0-9]"), "")?.takeLast(4) ?: ""

                val sameSuffix = suffix.isNotBlank() && (recSuffix.isBlank() || suffix == recSuffix)

                sameBank && sameSuffix

            }



            val ccVotes = groupCandidates.count { it.accountType == DetectedAccountType.CREDIT_CARD }

            val baVotes = groupCandidates.count { it.accountType == DetectedAccountType.BANK_ACCOUNT }



            // Aggregate best available financial values

            val bestCreditLimit = groupCandidates.mapNotNull { it.creditLimitMinor }.maxOrNull()

            val bestAvailableLimit = groupCandidates.mapNotNull { it.availableLimitMinor }.maxOrNull()

            val latestBalance = groupCandidates.maxByOrNull { it.timestamp }?.balanceMinor

            val statementDay = groupCandidates.mapNotNull { it.statementDay }.firstOrNull()

            val dueDay = groupCandidates.mapNotNull { it.dueDay }.firstOrNull()



            val hasCardKeywords = groupCandidates.any {

                val s = it.snippet.lowercase()

                val sender = it.senderAddress?.uppercase() ?: ""

                (sender.contains("CRD") || sender.contains("CARD") || sender.contains("ONECRD") || sender.contains("BOBCRD") || sender.contains("SBICRD") ||

                 s.contains("credit card") || s.contains("card ending") || s.contains("cc ending") || s.contains("total amount due") ||

                 s.contains("min amount due") || s.contains("card statement") || s.contains("card limit") || s.contains("credit limit") ||

                 s.contains("towards your card") || s.contains("card payment received") || s.contains("flipkart axis") ||

                 s.contains("amazon pay icici") || s.contains("airtel axis") || s.contains("tata neu") || s.contains("swiggy hdfc")) &&

                 !s.contains("debit card")

            }

            val hasBankKeywords = groupCandidates.any {

                val s = it.snippet.lowercase()

                s.contains("a/c") || s.contains("savings") || s.contains("current a/c") ||

                s.contains("account ending") || s.contains("acct") || s.contains("avail bal") ||

                s.contains("avl bal") || s.contains("credited to a/c") || s.contains("debited from a/c") ||

                s.contains("salary credited") || s.contains("upi")

            }

            val hasCardEvidence = (bestCreditLimit != null && bestCreditLimit > 0L) ||

                    (hasCardKeywords && (statementDay != null || bestAvailableLimit != null || ccVotes > 0))



            // Determine single definitive accountType:

            val accountType = when {

                matchedCard != null -> DetectedAccountType.CREDIT_CARD

                matchedRecord != null -> when (matchedRecord.category) {

                    com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT -> DetectedAccountType.BANK_ACCOUNT

                    com.creditcardmanager.app.domain.model.FinancialCategory.WALLET -> DetectedAccountType.WALLET

                    com.creditcardmanager.app.domain.model.FinancialCategory.CREDIT_CARD -> DetectedAccountType.CREDIT_CARD

                    else -> first.accountType

                }

                first.accountType == DetectedAccountType.WALLET -> DetectedAccountType.WALLET

                first.accountType == DetectedAccountType.FIXED_DEPOSIT -> DetectedAccountType.FIXED_DEPOSIT

                first.accountType == DetectedAccountType.INVESTMENT -> DetectedAccountType.INVESTMENT

                first.accountType == DetectedAccountType.LOAN -> DetectedAccountType.LOAN

                first.accountType == DetectedAccountType.INSURANCE -> DetectedAccountType.INSURANCE

                // Prevent bank account statements from being misclassified as credit cards

                hasBankKeywords && !hasCardKeywords && (bestCreditLimit == null || bestCreditLimit == 0L) -> DetectedAccountType.BANK_ACCOUNT

                hasCardEvidence && ccVotes >= baVotes -> DetectedAccountType.CREDIT_CARD

                ccVotes > baVotes -> DetectedAccountType.CREDIT_CARD

                baVotes > ccVotes -> DetectedAccountType.BANK_ACCOUNT

                baVotes > 0 -> DetectedAccountType.BANK_ACCOUNT

                ccVotes > 0 -> DetectedAccountType.CREDIT_CARD

                else -> first.accountType

            }



            // CRITICAL: Bank Accounts and Credit Cards MUST strictly have an authentic 4-digit numeric ending!

            if ((accountType == DetectedAccountType.BANK_ACCOUNT || accountType == DetectedAccountType.CREDIT_CARD) &&

                (suffix.length != 4 || !suffix.all { it.isDigit() })) {

                return@mapNotNull null

            }



            val accountSig1 = "${normalizedBank}_${suffix}_${accountType}"

            val accountSig2 = "${bankName}_${suffix}_${accountType}"

            val accountSig3 = "${bankName.lowercase()}_${suffix}_${accountType.name.lowercase()}"

            val accountSig4 = "${normalizedBank.lowercase()}_${suffix}_${accountType.name.lowercase()}"

            if (AutomaticDetectionEngine.isSuppressed(altSig1) ||

                AutomaticDetectionEngine.isSuppressed(altSig2) ||

                AutomaticDetectionEngine.isSuppressed(accountSig1) ||

                AutomaticDetectionEngine.isSuppressed(accountSig2) ||

                AutomaticDetectionEngine.isSuppressed(accountSig3) ||

                AutomaticDetectionEngine.isSuppressed(accountSig4)

            ) {

                return@mapNotNull null

            }



            val targetCategory = when (accountType) {

                DetectedAccountType.CREDIT_CARD -> com.creditcardmanager.app.domain.model.FinancialCategory.CREDIT_CARD

                DetectedAccountType.BANK_ACCOUNT -> com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT

                DetectedAccountType.WALLET -> com.creditcardmanager.app.domain.model.FinancialCategory.WALLET

                DetectedAccountType.FIXED_DEPOSIT -> first.financialCategory ?: com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT

                DetectedAccountType.INVESTMENT -> first.financialCategory ?: com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND

                DetectedAccountType.LOAN -> com.creditcardmanager.app.domain.model.FinancialCategory.LOAN

                DetectedAccountType.INSURANCE -> com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE

                DetectedAccountType.OTHER_ASSET -> first.financialCategory ?: com.creditcardmanager.app.domain.model.FinancialCategory.OTHER

            }



            // Best sample text for user preview

            val bestSnippet = groupCandidates.maxByOrNull { it.snippet.length }?.snippet ?: first.snippet



            // Detect card variant and network

            val detectedVariant = if (accountType == DetectedAccountType.CREDIT_CARD) {

                CardVariantDetector.detectVariant(

                    bankName = bankName,

                    nickname = first.customNickname ?: "",

                    rawText = bestSnippet

                )

            } else null



            // If a co-branded card variant is detected, guarantee that bankName is the authentic issuing bank

            // (e.g. Flipkart Axis -> Axis Bank, Amazon Pay ICICI -> ICICI Bank, Airtel Axis -> Axis Bank)

            val finalBankName = if (detectedVariant != null && detectedVariant.bankName.isNotBlank() &&

                (bankName.contains("Airtel", ignoreCase = true) || bankName.contains("Paytm", ignoreCase = true) ||

                 bankName.contains("PhonePe", ignoreCase = true) || bankName.contains("Mobikwik", ignoreCase = true) || bankName.isBlank())

            ) {

                detectedVariant.bankName

            } else {

                bankName

            }



            val detectedNetwork = resolveNetwork(bestSnippet, detectedVariant, finalBankName)



            // Construct Suggested Nickname

            val suggestedNickname = first.customNickname ?: if (detectedVariant != null) {

                detectedVariant.variantName

            } else if (accountType == DetectedAccountType.CREDIT_CARD) {
                "$finalBankName •••• $suffix"
            } else if (accountType == DetectedAccountType.BANK_ACCOUNT) {
                "$finalBankName A/C ••$suffix"
            } else if (accountType == DetectedAccountType.WALLET) {

                if (finalBankName.contains("Wallet", ignoreCase = true)) finalBankName else "$finalBankName Wallet"

            } else {

                if (finalBankName.contains(accountType.displayName, ignoreCase = true)) finalBankName else "$finalBankName ${accountType.displayName}"

            }



            val confidenceLevel = when {

                bestCreditLimit != null && statementDay != null -> "High"

                bestCreditLimit != null || latestBalance != null || messageCount >= 2 -> "High"

                messageCount == 1 -> "Medium"

                else -> "Standard"

            }



            val detectionReason = when (accountType) {

                DetectedAccountType.CREDIT_CARD -> when {

                    statementDay != null && bestCreditLimit != null -> "Identified from billing statement with credit limit"

                    bestCreditLimit != null -> "Identified from limit alert ($messageCount alert${if (messageCount > 1) "s" else ""})"

                    messageCount > 1 -> "Identified from $messageCount transaction alerts on card ending $suffix"

                    else -> "Identified from card transaction alert on card ending $suffix"

                }

                DetectedAccountType.BANK_ACCOUNT -> when {

                    latestBalance != null && messageCount > 1 -> "Identified from $messageCount balance & transaction alerts"

                    latestBalance != null -> "Identified from account balance alert"

                    else -> "Identified from banking transaction notification (A/C ending $suffix)"

                }

                DetectedAccountType.WALLET -> "Identified from digital wallet alert"

                DetectedAccountType.FIXED_DEPOSIT -> "Identified from deposit booking/maturity alert"

                DetectedAccountType.INVESTMENT -> "Identified from investment portfolio notifications"

                DetectedAccountType.LOAN -> "Identified from loan disbursal/EMI notices"

                DetectedAccountType.INSURANCE -> "Identified from insurance policy notices"

                else -> "Identified from authorized source alerts"

            }



            if (accountType == DetectedAccountType.CREDIT_CARD) {

                if (matchedCard != null) {

                    // Existing Card Found

                    val hasLimitConflict = bestCreditLimit != null &&

                            bestCreditLimit > 0L &&

                            matchedCard.creditLimitMinor > 0L &&

                            bestCreditLimit != matchedCard.creditLimitMinor



                    val hasCycleConflict = statementDay != null &&

                            matchedCard.statementDayOfMonth > 0 &&

                            statementDay != matchedCard.statementDayOfMonth



                    if (hasLimitConflict || hasCycleConflict) {

                        val conflictReasons = mutableListOf<String>()

                        if (hasLimitConflict) {

                            val currentLimitFormatted = CurrencyFormatter.format(matchedCard.creditLimitMinor, matchedCard.currencyCode)

                            val newLimitFormatted = CurrencyFormatter.format(bestCreditLimit!!, matchedCard.currencyCode)

                            conflictReasons.add("Credit limit changed: $currentLimitFormatted → $newLimitFormatted")

                        }

                        if (hasCycleConflict) {

                            conflictReasons.add("Current statement cycle: Day ${matchedCard.statementDayOfMonth} → Detected: Day $statementDay")

                        }



                        DetectedAccount(

                            id = UUID.randomUUID().toString(),

                            accountType = accountType,

                            bankName = matchedCard.bankName,

                            accountOrCardSuffix = suffix,

                            suggestedNickname = matchedCard.nickname,

                            detectedVariant = detectedVariant,

                            detectedNetwork = matchedCard.network,

                            creditLimitMinor = bestCreditLimit ?: matchedCard.creditLimitMinor,

                            availableLimitMinor = bestAvailableLimit,

                            currentBalanceMinor = latestBalance,

                            statementDayOfMonth = statementDay ?: matchedCard.statementDayOfMonth,

                            dueDayOfMonth = dueDay ?: matchedCard.dueDayOfMonth,

                            sourceChannel = first.senderAddress ?: "SMS",

                            senderAddress = first.senderAddress,

                            sampleSnippet = bestSnippet,

                            detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                            messageCount = messageCount,

                            status = DetectedAccountStatus.CONFLICT,

                            matchedExistingCardId = matchedCard.id,

                            conflictDescription = conflictReasons.joinToString(" • "),

                            financialCategory = targetCategory,

                            confidenceLevel = confidenceLevel,

                            detectionReason = detectionReason

                        )

                    } else {

                        // Clean Existing Match — no conflicting updates

                        DetectedAccount(

                            id = UUID.randomUUID().toString(),

                            accountType = accountType,

                            bankName = matchedCard.bankName,

                            accountOrCardSuffix = suffix,

                            suggestedNickname = matchedCard.nickname,

                            detectedVariant = detectedVariant,

                            detectedNetwork = matchedCard.network,

                            creditLimitMinor = matchedCard.creditLimitMinor,

                            availableLimitMinor = bestAvailableLimit,

                            currentBalanceMinor = latestBalance,

                            statementDayOfMonth = matchedCard.statementDayOfMonth,

                            dueDayOfMonth = matchedCard.dueDayOfMonth,

                            sourceChannel = first.senderAddress ?: "SMS",

                            senderAddress = first.senderAddress,

                            sampleSnippet = bestSnippet,

                            detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                            messageCount = messageCount,

                            status = DetectedAccountStatus.EXISTING_MATCH,

                            matchedExistingCardId = matchedCard.id,

                            conflictDescription = "Already in your cards as ${matchedCard.nickname} (•••• $suffix)",

                            financialCategory = targetCategory,

                            confidenceLevel = confidenceLevel,

                            detectionReason = detectionReason

                        )

                    }

                } else {

                    // Brand New Account / Card Discovered!

                    DetectedAccount(

                        id = UUID.randomUUID().toString(),

                        accountType = accountType,

                        bankName = finalBankName,

                        accountOrCardSuffix = suffix,

                        suggestedNickname = suggestedNickname,

                        detectedVariant = detectedVariant,

                        detectedNetwork = detectedNetwork,

                        creditLimitMinor = bestCreditLimit,

                        availableLimitMinor = bestAvailableLimit,

                        currentBalanceMinor = latestBalance,

                        statementDayOfMonth = statementDay,

                        dueDayOfMonth = dueDay,

                        sourceChannel = first.senderAddress ?: "SMS",

                        senderAddress = first.senderAddress,

                        sampleSnippet = bestSnippet,

                        detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                        messageCount = messageCount,

                        status = DetectedAccountStatus.NEW_DETECTED,

                        matchedExistingCardId = null,

                        conflictDescription = null,

                        financialCategory = targetCategory,

                        confidenceLevel = confidenceLevel,

                        detectionReason = detectionReason

                    )

                }

            } else {

                // Non-Card Financial Record (Bank Account, Wallet, Deposit, Investment, Loan, Insurance)

                if (matchedRecord != null) {

                    val hasBalanceDiff = latestBalance != null && latestBalance > 0L &&

                            matchedRecord.currentBalanceMinor > 0L &&

                            latestBalance != matchedRecord.currentBalanceMinor



                    if (hasBalanceDiff) {

                        val oldBalFormatted = CurrencyFormatter.format(matchedRecord.currentBalanceMinor, matchedRecord.currencyCode)

                        val newBalFormatted = CurrencyFormatter.format(latestBalance!!, matchedRecord.currencyCode)

                        DetectedAccount(

                            id = UUID.randomUUID().toString(),

                            accountType = accountType,

                            bankName = matchedRecord.institutionOrIssuer,

                            accountOrCardSuffix = suffix,

                            suggestedNickname = matchedRecord.accountName,

                            currentBalanceMinor = latestBalance,

                            sourceChannel = first.senderAddress ?: "SMS",

                            senderAddress = first.senderAddress,

                            sampleSnippet = bestSnippet,

                            detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                            messageCount = messageCount,

                            status = DetectedAccountStatus.CONFLICT,

                            matchedExistingCardId = matchedRecord.id,

                            conflictDescription = "Balance updated: $oldBalFormatted → $newBalFormatted",

                            financialCategory = matchedRecord.category,

                            confidenceLevel = confidenceLevel,

                            detectionReason = detectionReason

                        )

                    } else {

                        DetectedAccount(

                            id = UUID.randomUUID().toString(),

                            accountType = accountType,

                            bankName = matchedRecord.institutionOrIssuer,

                            accountOrCardSuffix = suffix,

                            suggestedNickname = matchedRecord.accountName,

                            currentBalanceMinor = latestBalance ?: matchedRecord.currentBalanceMinor,

                            sourceChannel = first.senderAddress ?: "SMS",

                            senderAddress = first.senderAddress,

                            sampleSnippet = bestSnippet,

                            detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                            messageCount = messageCount,

                            status = DetectedAccountStatus.EXISTING_MATCH,

                            matchedExistingCardId = matchedRecord.id,

                            conflictDescription = "Already in your portfolio as ${matchedRecord.accountName}",

                            financialCategory = matchedRecord.category,

                            confidenceLevel = confidenceLevel,

                            detectionReason = detectionReason

                        )

                    }

                } else {

                    DetectedAccount(

                        id = UUID.randomUUID().toString(),

                        accountType = accountType,

                        bankName = finalBankName,

                        accountOrCardSuffix = suffix,

                        suggestedNickname = suggestedNickname,

                        currentBalanceMinor = latestBalance,

                        sourceChannel = first.senderAddress ?: "SMS",

                        senderAddress = first.senderAddress,

                        sampleSnippet = bestSnippet,

                        detectedTimestamp = groupCandidates.maxOf { it.timestamp },

                        messageCount = messageCount,

                        status = DetectedAccountStatus.NEW_DETECTED,

                        matchedExistingCardId = null,

                        conflictDescription = null,

                        financialCategory = targetCategory,

                        confidenceLevel = confidenceLevel,

                        detectionReason = detectionReason

                    )

                }

            }

        }.sortedWith(

            compareBy(

                { it.status != DetectedAccountStatus.NEW_DETECTED },

                { it.status != DetectedAccountStatus.CONFLICT },

                { -it.messageCount }

            )

        )

    }



    /**

     * Checks if two bank names are matching, taking into account common aliases, abbreviations, and acronyms.

     */

    fun areBanksMatching(bank1: String, bank2: String): Boolean {

        val b1 = normalizeBankName(bank1)

        val b2 = normalizeBankName(bank2)

        return b1 == b2 || (b1.length >= 3 && b2.length >= 3 && (b1.contains(b2) || b2.contains(b1)))

    }



    /**

     * Normalizes a bank name to a canonical identifier to enable cross-source matching.

     */

    fun normalizeBankName(name: String): String {

        val upper = name.uppercase().replace(Regex("[^A-Z0-9]"), "")

        return when {

            upper.contains("BOB") || upper.contains("BARODA") -> "BOB"

            upper.contains("AUBANK") || upper.contains("AUSMALL") || upper == "AU" -> "AUBANK"

            upper.contains("SBICARD") || upper.contains("STATEBANKOFINDIA") || upper.contains("SBI") -> "SBI"

            upper.contains("HDFC") -> "HDFC"

            upper.contains("ICICI") -> "ICICI"

            upper.contains("AXIS") -> "AXIS"

            upper.contains("KOTAK") -> "KOTAK"

            upper.contains("IDFC") -> "IDFC"

            upper.contains("FEDERAL") || upper.contains("SCAPIA") -> "FEDERAL"

            upper.contains("RBL") -> "RBL"

            upper.contains("INDUSIND") -> "INDUSIND"

            upper.contains("YESBANK") || upper == "YES" -> "YES"

            upper.contains("STANCHAR") || upper.contains("STANDARDCHARTERED") || upper.contains("SCB") -> "SCB"

            upper.contains("BANDHAN") -> "BANDHAN"

            upper == "BOI" || upper.contains("BOIIND") || upper.contains("BOISMS") || upper.contains("BOIBNK") || upper.contains("BANKOFINDIA") -> "BANKOFINDIA"

            upper.contains("SLICE") -> "SLICE"

            upper.contains("AMEX") || upper.contains("AMERICANEXPRESS") -> "AMEX"

            upper.contains("HSBC") -> "HSBC"

            upper.contains("CITI") -> "CITI"

            upper.contains("ONECARD") || upper.contains("FPL") -> "ONECARD"

            upper.contains("PAYTM") -> "PAYTM"

            upper.contains("PHONEPE") -> "PHONEPE"

            upper.contains("AMAZONPAY") || (upper.contains("AMAZON") && upper.contains("PAY")) -> "AMAZONPAY"

            upper.contains("MOBIKWIK") -> "MOBIKWIK"

            upper.contains("AIRTEL") -> "AIRTEL"

            upper.contains("ZERODHA") || upper.contains("KITE") -> "ZERODHA"

            upper.contains("GROWW") -> "GROWW"

            upper.contains("UPSTOX") -> "UPSTOX"

            upper.contains("ANGELONE") || upper.contains("ANGEL") -> "ANGELONE"

            upper.contains("PNB") || upper.contains("PUNJABNATIONAL") -> "PNB"

            upper.contains("CANARA") -> "CANARA"

            upper.contains("UNIONBANK") || upper.contains("UBI") -> "UNIONBANK"

            upper.contains("DBS") -> "DBS"

            upper.contains("POSTOFFICE") || upper.contains("INDIAPOST") || upper.contains("PPF") -> "POSTOFFICE"

            upper.contains("EPFO") || upper.contains("EPF") || upper.contains("PROVIDENT") -> "EPFO"

            upper.contains("NPS") || upper.contains("PFRDA") -> "NPS"

            upper.contains("LIC") -> "LIC"

            else -> upper

        }

    }



    internal fun identifyBank(text: String, sender: String?): String? {

        val upperSender = sender?.uppercase()?.trim() ?: ""

        val lower = text.lowercase()

        // Check sender header first

        if (upperSender.isNotBlank()) {

            for (rule in BANK_PROFILES) {

                if (rule.senderHeaders.any { upperSender.contains(it) }) {

                    return rule.bankName

                }

            }

        }



        // Prioritized card issuer checks: if the message describes a specific bank's credit card or variant,

        // the issuing bank is the card issuer, NOT any payment intermediary or aggregator!

        if (lower.contains("flipkart axis") || lower.contains("airtel axis") || lower.contains("axis bank credit card") ||

            lower.contains("axis credit card") || lower.contains("axis card") || lower.contains("axis bank card") ||

            lower.contains("my zone") || lower.contains("magnus") || lower.contains("atlas")) {

            return "Axis Bank"

        }

        if (lower.contains("amazon pay icici") || lower.contains("icici amazon pay") || lower.contains("icici bank credit card") ||

            lower.contains("icici credit card") || lower.contains("icici card") || lower.contains("icici bank card") ||

            lower.contains("coral rupay") || lower.contains("rubyx") || lower.contains("sapphiro")) {

            return "ICICI Bank"

        }

        if (lower.contains("tata neu") || lower.contains("swiggy hdfc") || lower.contains("hdfc bank credit card") ||

            lower.contains("hdfc credit card") || lower.contains("hdfc card") || lower.contains("hdfc bank card") ||

            (lower.contains("millennia") && !lower.contains("idfc")) || lower.contains("regalia") || lower.contains("infinia") || lower.contains("moneyback")) {

            return "HDFC Bank"

        }

        if (lower.contains("simplyclick") || lower.contains("simplysave") || lower.contains("sbi card") ||

            lower.contains("sbicard") || lower.contains("bpcl sbi") || lower.contains("cashback sbi") || lower.contains("aurum")) {

            return "SBI Card"

        }

        if (lower.contains("rbl bank credit card") || lower.contains("rbl credit card")) {

            return "RBL Bank"

        }





        // Prioritized issuer checks: prevent merchant bank mentions (e.g. at Upi-axis Bank) from overriding issuer

        if (lower.endsWith("- slice") || lower.contains(" - slice") || lower.contains("slice super card") || lower.contains("slice card") || lower.contains("slice a/c") || lower.contains("slice small finance bank") || lower.contains("slice bank") || lower.contains("slice cc")) {

            return "slice"

        }

        if (lower.contains("bobcard") || lower.contains("bob card") || lower.contains("on your bobcard") || lower.contains("bob credit card")) {

            return "BOBCARD"

        }

        if (lower.contains("sbi card") || lower.contains("sbicard")) {

            return "SBI Card"

        }

        if (lower.contains("onecard")) {

            return "OneCard"

        }

        if (lower.contains("scapia")) {

            return "Federal Bank"

        }

        if (lower.contains("bandhan bank") || lower.contains("bandhan a/c") || lower.contains("bandhan")) {

            return "Bandhan Bank"

        }

        if (lower.contains("airtel payments bank") || lower.contains("airtel bank") ||
            (lower.contains("airtel") && (lower.contains("xx") || lower.contains("a/c") || lower.contains("account") || lower.contains("upi")) && !lower.contains("airtel axis"))) {

            return "Airtel Payments Bank"

        }

        if (lower.contains("au small finance") || lower.contains("au bank")) {

            return "AU Small Finance Bank"

        }

        if (lower.contains("rwallet") || lower.contains("r-wallet") || (lower.contains("indian railway") && lower.contains("wallet"))) {

            return "IRCTC RWallet"

        }



        // Check message body

        for (rule in BANK_PROFILES) {

            if (rule.bodyPattern.matcher(text).find()) {

                return rule.bankName

            }

        }

        return null

    }



    fun isCreditCardAlert(text: String, sender: String?): Boolean {

        val lower = text.lowercase()

        val upperSender = sender?.uppercase() ?: ""

        if (lower.contains("debit card") || lower.contains("dc ending") || lower.contains("atm withdrawal") || lower.contains("atm cash")) return false

        // Exclude bank account debits paying credit card bills (e.g. "sent from a/c xx3875 to Credit Card Bill Payment")
        if ((lower.contains("sent from a/c") || lower.contains("debited from a/c") || lower.contains("from a/c xx") || lower.contains("from a/c x")) &&
            (lower.contains("to credit card") || lower.contains("credit card bill payment") || lower.contains("towards credit card bill"))) {
            return false
        }

        if (upperSender.contains("CRD") || upperSender.contains("CARD") || upperSender.contains("ONECRD") || upperSender.contains("BOBCRD") || upperSender.contains("SBICRD")) {

            return !lower.contains("debit card")

        }

        if (lower.contains("credit card") || lower.contains("credit limit") || lower.contains("card ending") ||

            lower.contains("card no.") || lower.contains("spent on card") || lower.contains("total amount due") ||

            lower.contains("minimum amount due") || lower.contains("min amt due") || lower.contains("card statement") ||

            lower.contains("avl limit") || lower.contains("card xx") || lower.contains("cc ending") ||

            lower.contains("available credit limit") || lower.contains("available limit") ||

            lower.contains("statement for card") || lower.contains("card bill") || lower.contains("sbi card") ||

            lower.contains("onecard") || lower.contains("towards your card") || lower.contains("card payment received")

        ) {

            return true

        }

        return false

    }



    fun isBankAccountAlert(text: String, sender: String? = null): Boolean {
        if (isCreditCardAlert(text, sender)) return false
        val lower = text.lowercase()
        if (lower.contains("otp") || lower.contains("verification code") || lower.contains("login code") || lower.contains("secret code") || lower.contains("password")) return false
        val hasBankSender = sender?.let { s ->
            val u = s.uppercase()
            BANK_PROFILES.any { profile -> profile.senderHeaders.any { u.contains(it) } }
        } ?: false
        val hasAccountKeyword = lower.contains("savings") || lower.contains("current a/c") ||
                lower.contains("a/c ending") || lower.contains("a/c no") ||
                lower.contains("account ending") || lower.contains("acct ending") ||
                lower.contains("a/c") || lower.contains("account") || lower.contains("acct") || lower.contains("sb ")
        val hasFinancialAction = lower.contains("avail bal") || lower.contains("avl bal") ||
                lower.contains("available bal") || lower.contains("available balance") ||
                lower.contains("bal rs") || lower.contains("bal inr") ||
                lower.contains("credited") || lower.contains("debited") ||
                lower.contains("transferred") || lower.contains("withdrawn") ||
                lower.contains("salary credited")
        return (hasAccountKeyword && hasFinancialAction) || (hasBankSender && hasFinancialAction)
    }



    internal fun extractSuffix(text: String, accountType: DetectedAccountType): String? {

        // Strip transaction reference IDs so trailing digits of Txn IDs/BPPT numbers/receipts are never extracted as card suffixes

        val sanitized = text

            .replace(Regex("(?i)\\b(?:txn|transaction|ref|reference|utr|rrn|order|receipt|ticket|bppt)(?:\\s*(?:id|no|num|number))?[\\s:.-]*[A-Za-z0-9]+"), " ")
            .replace(Regex("(?i)\\bUPI/(?:CR|DR)/[A-Za-z0-9]+"), " ")
            .replace(Regex("(?i)\\b(?:UPI|IMPS|NEFT)[\\s:.-]*[0-9]{10,16}\\b"), " ")

            .replace(Regex("(?i)\\b(?:BPPTNO|TXNID|TXNNO|REFNO|UTRNO)[A-Za-z0-9]+"), " ")



        if (accountType == DetectedAccountType.BANK_ACCOUNT) {

            val matcher = BANK_ACCOUNT_SUFFIX_PATTERN.matcher(sanitized)

            if (matcher.find()) return matcher.group(1)?.takeLast(4)

        }

        for (pattern in CARD_SUFFIX_PATTERNS) {

            val matcher = pattern.matcher(sanitized)

            if (matcher.find()) {

                return matcher.group(1)?.takeLast(4)

            }

        }

        // Generic matcher for other assets/liabilities (policies, loans, folios) — strictly excluded for CREDIT_CARD

        if (accountType != DetectedAccountType.CREDIT_CARD && accountType != DetectedAccountType.BANK_ACCOUNT) {

            val genericMatcher = Pattern.compile("(?:a/c|account|acct|ac-|card|policy|folio|hl|pl|loan|fd|rd)\\s*(?:no\\.?)?\\s*[:\\.-]?\\s*[A-Za-z0-9-]*?([0-9]{4,12})\\b", Pattern.CASE_INSENSITIVE).matcher(sanitized)

            if (genericMatcher.find()) {

                return genericMatcher.group(1)?.takeLast(4)

            }

        }

        return null

    }



    internal fun extractAmount(text: String, patterns: List<Pattern>): Long? {

        for (pattern in patterns) {

            val matcher = pattern.matcher(text)

            if (matcher.find()) {

                val group = matcher.group(1)

                if (group != null) {

                    val minor = CurrencyFormatter.parseToMinor(group)

                    if (minor > 0L) return minor

                }

            }

        }

        return null

    }



    private fun extractDay(text: String, pattern: Pattern): Int? {

        val matcher = pattern.matcher(text)

        if (matcher.find()) {

            val dayStr = matcher.group(1)

            val dayInt = dayStr?.toIntOrNull()

            if (dayInt != null && dayInt in 1..31) {

                return dayInt

            }

        }

        return null

    }



    private fun resolveNetwork(text: String, variant: com.creditcardmanager.app.domain.model.CardVariant?, bankName: String): CardNetwork {

        if (variant?.networkOverride != null && variant.networkOverride != CardNetwork.OTHER) {

            return variant.networkOverride

        }

        val lower = text.lowercase()

        return when {

            lower.contains("rupay") -> CardNetwork.RUPAY

            lower.contains("visa") -> CardNetwork.VISA

            lower.contains("mastercard") || lower.contains("master card") -> CardNetwork.MASTERCARD

            lower.contains("amex") || lower.contains("american express") || bankName.contains("American Express", ignoreCase = true) -> CardNetwork.AMEX

            lower.contains("diners") -> CardNetwork.DINERS

            else -> CardNetwork.VISA

        }

    }



    fun isWalletAlert(lower: String, sender: String?): Boolean {

        if (lower.contains("rwallet") || lower.contains("r-wallet") || (lower.contains("indian railway") && lower.contains("wallet"))) return true

        // If the body clearly describes a bank account (a/c, savings, current, account ending) or UPI debit from account, it's NOT a wallet

        if (lower.contains("a/c") || lower.contains("account no") || lower.contains("savings") || lower.contains("current a/c") || lower.contains("debited from a/c")) {

            if (!lower.contains("wallet balance") && !lower.contains("paytm wallet") && !lower.contains("phonepe wallet") && !lower.contains("to wallet")) {

                return false

            }

        }

        return (lower.contains("paytm") && (lower.contains("wallet") || lower.contains("balance"))) ||

                (lower.contains("phonepe") && (lower.contains("wallet") || lower.contains("balance"))) ||

                (lower.contains("amazon pay") && (lower.contains("balance") || lower.contains("wallet") || lower.contains("cashback"))) ||

                lower.contains("wallet top-up") || lower.contains("wallet topup") ||

                lower.contains("money added to wallet") || lower.contains("wallet balance") ||

                lower.contains("wallet created") || lower.contains("wallet activated") ||

                lower.contains("updated wallet balance")

    }



    fun isDepositAlert(lower: String): Boolean {

        return lower.contains("fixed deposit") || lower.contains("term deposit") ||

                lower.contains("fd created") || lower.contains("fd opened") || lower.contains("fd booked") ||

                lower.contains("fd renewed") || lower.contains("fd renewal") || lower.contains("tdr") ||

                lower.contains("recurring deposit") || lower.contains("rd account") || lower.contains("rd a/c") ||

                lower.contains("ppf a/c") || lower.contains("public provident fund") ||

                lower.contains("epf contribution") || lower.contains("provident fund") ||

                lower.contains("nps contribution") || lower.contains("national pension system") ||

                lower.contains("pran ") || lower.contains("protean") || lower.contains("cra-nsdl")

    }



    fun resolveDepositCategory(lower: String): com.creditcardmanager.app.domain.model.FinancialCategory {

        return when {

            lower.contains("ppf") || lower.contains("public provident fund") -> com.creditcardmanager.app.domain.model.FinancialCategory.PPF

            lower.contains("epf") || lower.contains("provident fund") -> com.creditcardmanager.app.domain.model.FinancialCategory.EPF

            lower.contains("nps") || lower.contains("national pension") || lower.contains("pran") || lower.contains("protean") -> com.creditcardmanager.app.domain.model.FinancialCategory.NPS

            lower.contains("recurring deposit") || lower.contains("rd ") -> com.creditcardmanager.app.domain.model.FinancialCategory.RECURRING_DEPOSIT

            lower.contains("post office") -> com.creditcardmanager.app.domain.model.FinancialCategory.GOVT_SCHEME

            else -> com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT

        }

    }



    fun isInvestmentAlert(lower: String): Boolean {

        return lower.contains("mutual fund") || lower.contains("sip debited") || lower.contains("sip of rs") ||

                lower.contains("sip processed") || lower.contains("units allotted") || lower.contains("folio no") ||

                lower.contains("folio") || lower.contains("demat a/c") || lower.contains("demat") ||

                lower.contains("zerodha") || lower.contains("groww") || lower.contains("upstox") ||

                lower.contains("angel one") || lower.contains("shares of") ||

                lower.contains("sovereign gold bond") || lower.contains("sgb") || lower.contains("gold etf")

    }



    fun resolveInvestmentCategory(lower: String): com.creditcardmanager.app.domain.model.FinancialCategory {

        return when {

            lower.contains("gold") || lower.contains("sgb") -> com.creditcardmanager.app.domain.model.FinancialCategory.GOLD

            lower.contains("silver") -> com.creditcardmanager.app.domain.model.FinancialCategory.SILVER

            lower.contains("demat") || lower.contains("stock") || lower.contains("zerodha") || lower.contains("groww") || lower.contains("shares of") -> com.creditcardmanager.app.domain.model.FinancialCategory.STOCK_ETF

            else -> com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND

        }

    }



    fun isLoanAlert(lower: String): Boolean {

        return lower.contains("home loan") || lower.contains("personal loan") ||

                lower.contains("vehicle loan") || lower.contains("car loan") || lower.contains("education loan") ||

                lower.contains("gold loan") || lower.contains("loan a/c") || lower.contains("loan account") ||

                lower.contains("loan no") || lower.contains("loan #") ||

                (lower.contains("loan") && lower.contains("disbursed")) ||

                (lower.contains("loan") && lower.contains("sanction")) ||

                (lower.contains("emi") && lower.contains("loan"))

    }



    fun isInsuranceAlert(lower: String): Boolean {

        return lower.contains("insurance") || lower.contains("policy no") || lower.contains("policy number") ||

                lower.contains("policy #") || lower.contains("premium debited") ||

                lower.contains("premium of rs") || lower.contains("lic of india") || lower.contains("life insurance") ||

                lower.contains("health insurance") || lower.contains("term plan") || lower.contains("hdfc life") ||

                lower.contains("icici prudential") || lower.contains("sbi life")

    }



    fun isConfidentAsset(account: DetectedAccount): Boolean {

        val bank = account.bankName.trim()

        if (bank.isBlank() || bank.equals("Bank", ignoreCase = true) || bank.equals("Unknown", ignoreCase = true)) {

            return false

        }

        val suffix = account.accountOrCardSuffix.trim()

        if (account.accountType == DetectedAccountType.CREDIT_CARD ||

            account.accountType == DetectedAccountType.BANK_ACCOUNT) {

            if (suffix.length < 4 || !suffix.all { it.isDigit() }) return false

        } else if (account.accountType == DetectedAccountType.WALLET) {

            if (bank.isBlank()) return false

        }

        if (account.accountType == DetectedAccountType.CREDIT_CARD) {

            val hasExplicitLimit = (account.creditLimitMinor != null && account.creditLimitMinor > 0L)

            val hasMultipleOccurrences = account.messageCount >= 2

            val snippetLower = account.sampleSnippet.lowercase()

            val isSpendAlert = snippetLower.contains("spent") || snippetLower.contains("purchase") ||

                    snippetLower.contains("debited") || snippetLower.contains("used at")

            val hasConfidenceKeywords = snippetLower.contains("limit") || snippetLower.contains("statement") ||

                    snippetLower.contains("welcome") || snippetLower.contains("issued") ||

                    snippetLower.contains("dispatched") || snippetLower.contains("activated") ||

                    snippetLower.contains("due") || snippetLower.contains("bill")



            // Aggregator check: 3rd party bill payment receipts & promotional reminders cannot create a card without issuer messages or limit

            val isThirdPartyAggregatorSender = account.senderAddress?.let { s ->

                val u = s.uppercase()

                u.contains("AIRTEL") || u.contains("AIRINF") || u.contains("AIRBNK") ||

                u.contains("TATANU") || u.contains("TATANEU") || u.contains("MOBIKWIK") ||

                u.contains("CRED") || u.contains("PAYTM") || u.contains("PHONEPE") || u.contains("BBPS")

            } ?: false

            if (isThirdPartyAggregatorSender && !hasExplicitLimit && account.messageCount <= 2) {

                return false

            }

            if (isSpendAlert && !hasExplicitLimit && !hasMultipleOccurrences && !hasConfidenceKeywords) {

                return false

            }

            if (!hasExplicitLimit && !hasMultipleOccurrences && account.detectedVariant == null && !hasConfidenceKeywords) {

                return false

            }

        } else if (account.accountType == DetectedAccountType.BANK_ACCOUNT) {

            val hasBalance = account.currentBalanceMinor != null

            val hasMultipleOccurrences = account.messageCount >= 2

            val snippetLower = account.sampleSnippet.lowercase()

            val hasAccountKeywords = (snippetLower.contains("a/c") || snippetLower.contains("account")) && (snippetLower.contains("credited") || snippetLower.contains("debited") || snippetLower.contains("balance") || snippetLower.contains("bal rs") || snippetLower.contains("bal inr"))

                    snippetLower.contains("account") || snippetLower.contains("bal") || snippetLower.contains("balance")

            if (!hasBalance && !hasMultipleOccurrences && !hasAccountKeywords) {

                return false

            }

        }

        return true

    }



    fun autoCreateCreditCard(detected: DetectedAccount, customNickname: String? = null): CreditCard {

        return CreditCard(

            id = UUID.randomUUID().toString(),

            nickname = customNickname ?: detected.suggestedNickname,

            bankName = detected.bankName,

            network = detected.detectedNetwork,

            cardType = detected.detectedVariant?.variantName ?: "Credit Card",

            lastFourDigits = detected.accountOrCardSuffix,

            colorHex = detected.detectedVariant?.primaryColorHex ?: "#1E3A8A",

            creditLimitMinor = detected.creditLimitMinor?.takeIf { it > 0L } ?: 10000000L,

            statementDayOfMonth = detected.statementDayOfMonth?.takeIf { it in 1..31 } ?: 15,

            dueDateRuleType = com.creditcardmanager.app.domain.model.DueDateRuleType.DAYS_AFTER_STATEMENT,

            dueDateDaysAfterStatement = 20,

            dueDayOfMonth = detected.dueDayOfMonth?.takeIf { it in 1..31 } ?: 5,

            aprPercentage = detected.aprPercentage ?: 42.0,

            annualFeeMinor = detected.annualFeeMinor ?: 0L,

            annualFeeBillingMonth = 1,

            annualFeeWaiverTargetMinor = 10000000L,

            waiverEvaluationPeriodMonths = 12,

            openingBalanceMinor = detected.currentBalanceMinor ?: 0L,

            notes = "Auto-detected from ${detected.sourceChannel} alerts",

            isArchived = false,

            currencyCode = "INR",

            remindersEnabled = true,

            reminderDaysBeforeDue = listOf(5, 3, 1),

            createdAt = System.currentTimeMillis(),

            updatedAt = System.currentTimeMillis()

        )

    }



    fun autoCreateFinancialRecord(

        detected: DetectedAccount,

        customCategory: com.creditcardmanager.app.domain.model.FinancialCategory? = null,

        customNickname: String? = null

    ): com.creditcardmanager.app.domain.model.FinancialRecord {

        val category = customCategory ?: if (detected.accountType == DetectedAccountType.BANK_ACCOUNT) {

            com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT

        } else if (detected.financialCategory != null && detected.financialCategory != com.creditcardmanager.app.domain.model.FinancialCategory.OTHER) {

            detected.financialCategory

        } else when (detected.accountType) {

            DetectedAccountType.BANK_ACCOUNT -> com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT

            DetectedAccountType.WALLET -> com.creditcardmanager.app.domain.model.FinancialCategory.WALLET

            DetectedAccountType.FIXED_DEPOSIT -> com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT

            DetectedAccountType.INVESTMENT -> com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND

            DetectedAccountType.LOAN -> com.creditcardmanager.app.domain.model.FinancialCategory.LOAN

            DetectedAccountType.INSURANCE -> com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE

            else -> com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT

        }



        val isLiquid = category.defaultIsLiquid

        val isAsset = category.isAssetDefault



        return com.creditcardmanager.app.domain.model.FinancialRecord(

            id = UUID.randomUUID().toString(),

            category = category,

            institutionOrIssuer = detected.bankName,

            accountName = customNickname ?: detected.suggestedNickname,

            accountNumberMasked = if (detected.accountOrCardSuffix.isNotBlank() && detected.accountOrCardSuffix != "PRMR") "•••• ${detected.accountOrCardSuffix}" else null,

            currentBalanceMinor = detected.currentBalanceMinor ?: 0L,

            investedAmountMinor = detected.investedAmountMinor,

            interestRateOrApr = detected.interestRateOrApr,

            maturityOrDueDate = detected.maturityDate,

            maturityAmountMinor = detected.maturityAmountMinor,

            currencyCode = "INR",

            isAsset = isAsset,

            isLiquid = isLiquid,

            source = com.creditcardmanager.app.domain.model.FinancialRecordSource.AUTO_DETECTED,

            balanceReportedByProvider = detected.currentBalanceMinor,

            balanceReportedAt = System.currentTimeMillis(),

            providerStatus = com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED,

            notes = "Auto-detected from ${detected.sourceChannel} alerts"

        )

    }

}

