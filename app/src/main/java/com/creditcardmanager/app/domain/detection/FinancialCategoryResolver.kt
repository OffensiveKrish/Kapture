package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.FinancialCategory
import java.util.regex.Pattern

data class CategoryResolution(
    val category: FinancialCategory,
    val confidence: Float,
    val isAmbiguous: Boolean,
    val isAccountRecord: Boolean,
    val detectedInstitution: String?,
    val reasoning: String
) {
    val destinationSection: String get() = category.name
}

/**
 * Centralized, reliable detection-to-category resolver.
 * Maps incoming message text and source metadata to the exact financial category among all 18 supported types.
 *
 * Implements strict distinctions:
 * - Distinguishes accounts from individual transactions.
 * - Distinguishes Bank Accounts from Credit Cards (even when debit cards or card-like masks are mentioned).
 * - Distinguishes Fixed Deposits from Recurring Deposits.
 * - Distinguishes PPF, EPF, and NPS.
 * - Distinguishes Mutual Funds from Stocks & ETFs.
 * - Distinguishes Gold from Silver.
 * - Distinguishes Insurance Policies from Loans.
 * - Avoids dumping generic bank alerts into OTHER.
 * - Flags truly ambiguous/conflicting detections for review.
 */
object FinancialCategoryResolver {

    private val TRANSACTION_INDICATORS = listOf(
        Pattern.compile("\\b(?:spent|debited\\s+for|paid\\s+to|purchase\\s+at|swiped|withdrawn|sent\\s+rs)\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:txn\\s+of|payment\\s+to|vpa|upi\\s+ref|pos\\s+txn)\\b", Pattern.CASE_INSENSITIVE)
    )

    private val ACCOUNT_BALANCE_INDICATORS = listOf(
        Pattern.compile("\\b(?:avail(?:able)?\\s+bal(?:ance)?|avl\\s+bal(?:ance)?|clear\\s+bal(?:ance)?|account\\s+bal(?:ance)?|wallet\\s+bal(?:ance)?|bal(?:ance)?\\s*(?:is|:)?\\s*(?:rs\\.?|inr|₹))\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(?:credit\\s+limit|total\\s+due|statement\\s+(?:closing\\s+)?balance|booked\\s+for|principal\\s+outstanding)\\b", Pattern.CASE_INSENSITIVE)
    )

    // Regex to match account numbers like A/c **1234, Account ending 1234, Acct no 1234
    private val BANK_ACCOUNT_PATTERN = Pattern.compile(
        "\\b(?:a/c|account|acct|acc|sb\\s+a/c|ca\\s+a/c)\\s*(?:no\\.?)?\\s*[:\\.-]?\\s*(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:linked\\s+)?(?:[*xX•\\.]{0,12})\\s*([0-9]{3,6})\\b",
        Pattern.CASE_INSENSITIVE
    )

    // Regex to match card numbers like Card ending 1234, Card xx1234
    private val CARD_NUMBER_PATTERN = Pattern.compile(
        "\\b(?:card\\s*(?:no\\.?)?|cc)\\s*[:\\.-]?\\s*(?:ending(?:\\s+with|\\s+in)?\\s+)?(?:[*xX•\\.]{0,8})\\s*([0-9]{4})\\b",
        Pattern.CASE_INSENSITIVE
    )

    /**
     * Resolves the financial category from text snippet, sender, and record context.
     */
    fun resolve(
        text: String,
        sender: String? = null,
        recordTypeHint: String? = null
    ): CategoryResolution {
        val trimmed = text.trim()
        val lower = trimmed.lowercase()
        val upperSender = sender?.uppercase()?.trim() ?: ""

        val isTxIndicator = TRANSACTION_INDICATORS.any { it.matcher(trimmed).find() }
        val isBalanceIndicator = ACCOUNT_BALANCE_INDICATORS.any { it.matcher(trimmed).find() }
        val isAccountRecord = isBalanceIndicator || (!isTxIndicator && !lower.contains("spent") && !lower.contains("debited for"))

        // Provider/Institution hint from text and sender headers
        val detectedInstitution = when {
            lower.contains("hdfc") || upperSender.contains("HDFC") -> "HDFC Bank"
            lower.contains("sbi card") || upperSender.contains("SBICRD") || upperSender.contains("SBICARD") || upperSender.contains("MYSBIC") -> "SBI Card"
            lower.contains("state bank") || lower.contains("sbi") || upperSender.contains("SBI") -> "State Bank of India"
            lower.contains("icici") || upperSender.contains("ICICI") -> "ICICI Bank"
            lower.contains("axis") || upperSender.contains("AXIS") -> "Axis Bank"
            lower.contains("kotak") || upperSender.contains("KOTAK") || upperSender.contains("KMB") -> "Kotak Mahindra Bank"
            lower.contains("bobcard") || lower.contains("bob card") || upperSender.contains("BOBCRD") || upperSender.contains("BOBCARD") -> "BOBCARD"
            lower.contains("bank of baroda") || upperSender.contains("BOBSMS") || upperSender.contains("BARODA") -> "Bank of Baroda"
            lower.contains("punjab national") || lower.contains("pnb") || upperSender.contains("PNB") -> "Punjab National Bank"
            lower.contains("canara") || upperSender.contains("CANBNK") || upperSender.contains("CANARA") -> "Canara Bank"
            lower.contains("union bank") || upperSender.contains("UBISMS") || upperSender.contains("UNIONB") -> "Union Bank of India"
            lower.contains("indusind") || upperSender.contains("INDUS") -> "IndusInd Bank"
            lower.contains("federal bank") || lower.contains("scapia") || upperSender.contains("FED") || upperSender.contains("SCAPIA") -> "Federal Bank"
            lower.contains("idfc") || upperSender.contains("IDFC") -> "IDFC FIRST Bank"
            lower.contains("yes bank") || upperSender.contains("YES") -> "Yes Bank"
            lower.contains("rbl") || upperSender.contains("RBL") -> "RBL Bank"
            lower.contains("american express") || lower.contains("amex") || upperSender.contains("AMEX") -> "American Express"
            lower.contains("onecard") || upperSender.contains("ONECRD") || upperSender.contains("FPL") -> "OneCard"
            lower.contains("bandhan") || upperSender.contains("BANDHAN") || upperSender.contains("BDNSMS") -> "Bandhan Bank"
            lower.contains("au small finance") || lower.contains("au bank") || upperSender.contains("AUBANK") || upperSender.contains("AUBK") -> "AU Small Finance Bank"
            lower.contains("slice") || upperSender.contains("SLICE") || upperSender.contains("SLCEIT") -> "slice"
            lower.contains("standard chartered") || lower.contains("stanchar") || upperSender.contains("SCB") || upperSender.contains("STANCHAR") -> "Standard Chartered"
            lower.contains("hsbc") || upperSender.contains("HSBC") -> "HSBC"
            lower.contains("citi") || upperSender.contains("CITI") -> "Citi"
            lower.contains("paytm") || upperSender.contains("PAYTM") || upperSender.contains("PYTM") -> "Paytm"
            lower.contains("phonepe") || upperSender.contains("PHONEPE") || upperSender.contains("PHNPE") -> "PhonePe"
            lower.contains("amazon pay") || lower.contains("amazon") || upperSender.contains("AMZN") -> "Amazon Pay"
            lower.contains("rwallet") || lower.contains("r-wallet") || (lower.contains("indian railway") && lower.contains("wallet")) -> "IRCTC RWallet"
            lower.contains("mobikwik") -> "MobiKwik"
            lower.contains("zerodha") || upperSender.contains("ZERODHA") || upperSender.contains("KITE") -> "Zerodha"
            lower.contains("groww") || upperSender.contains("GROWW") -> "Groww"
            lower.contains("upstox") || upperSender.contains("UPSTOX") -> "Upstox"
            lower.contains("angel one") || lower.contains("angel broking") || upperSender.contains("ANGEL") -> "Angel One"
            lower.contains("epfo") || lower.contains("epf") || upperSender.contains("EPFO") -> "EPFO"
            lower.contains("payzapp") -> "PayZapp"
            upperSender.contains("STARHE") || lower.contains("star health") || lower.contains("young star") -> "Star Health Insurance"
            upperSender.contains("CAREHI") || lower.contains("care health") -> "Care Health Insurance"
            upperSender.contains("DIGIT") || lower.contains("godigit") || lower.contains("digit insurance") -> "Go Digit Insurance"
            (Regex("(?i)\\b(?:lic|lic\\s+of\\s+india|lici)\\b").containsMatchIn(lower) || upperSender.contains("LICIND") || upperSender.contains("LICI")) && !lower.contains("click") -> "LIC of India"
            lower.contains("post office") || lower.contains("india post") || upperSender.contains("DOP") || upperSender.contains("INPOST") -> "Post Office"
            else -> null
        }

        // ==========================================
        // 0. Explicit Sub-Type Distinctions
        // ==========================================

        val isDebitCardMention = lower.contains("debit card") || lower.contains("dc ending") ||
                lower.contains("debit-card") || lower.contains("debit card ending")

        // 1. Precious Metals: Silver vs Gold
        val hasSilver = lower.contains("silver etf") || lower.contains("digital silver") ||
                lower.contains("silver bond") || lower.contains("silver bullion") ||
                (lower.contains("silver") && (lower.contains("gram") || lower.contains("bullion") || lower.contains("vault") || lower.contains("holding")))

        val hasGold = lower.contains("sovereign gold bond") || lower.contains("sgb") ||
                lower.contains("gold etf") || lower.contains("digital gold") || lower.contains("gold bond") ||
                lower.contains("mmtc-pamp") ||
                (lower.contains("gold") && (lower.contains("gram") || lower.contains("bullion") || lower.contains("24k") || lower.contains("locker") || lower.contains("vault") || lower.contains("karat") || lower.contains("accumulation")))

        // 2. Govt & Pension Schemes: PPF vs EPF vs NPS vs Govt Savings Schemes
        val hasPpf = lower.contains("ppf") || lower.contains("public provident fund")
        val hasEpf = lower.contains("epf") || lower.contains("epfo") || lower.contains("uan") ||
                lower.contains("employees' provident fund") || lower.contains("provident fund contribution") ||
                lower.contains("pf contribution") || lower.contains("pf balance") || lower.contains("pf a/c") ||
                (lower.contains("member id") && upperSender.contains("EPFO"))
        val hasNps = lower.contains("nps") || lower.contains("national pension") || lower.contains("pran") ||
                lower.contains("cra-nsdl") || lower.contains("nps tier") || lower.contains("pfrda") ||
                lower.contains("protean") || (lower.contains("pension") && lower.contains("tier"))
        val hasGovtScheme = lower.contains("post office") || lower.contains("sukanya samriddhi") ||
                lower.contains("ssy") || lower.contains("nsc") || lower.contains("scss") || lower.contains("kvp") ||
                lower.contains("kisan vikas patra") || lower.contains("senior citizen savings") ||
                lower.contains("mahila samman") || lower.contains("national savings certificate")

        // 3. Deposits: Fixed Deposit vs Recurring Deposit
        val hasFd = lower.contains("fixed deposit") || lower.contains("term deposit") ||
                lower.contains("fd booked") || lower.contains("fd created") || lower.contains("fd opened") ||
                lower.contains("fd renewed") || lower.contains("fd renewal") || lower.contains("tdr") ||
                lower.contains("fixed deposit receipt") || lower.contains("term deposit receipt") ||
                lower.contains("time deposit") || lower.contains("special term deposit") ||
                lower.contains("cumulative deposit") ||
                Pattern.compile("\\bfd\\s*(?:a/c|account|no\\.?)?\\s*[:\\.-]?\\s*[0-9*x•]{3,}\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find() ||
                (lower.contains("deposit of rs") && (lower.contains("booked") || lower.contains("created") || lower.contains("tenure") || lower.contains("maturity")))

        val hasRd = lower.contains("recurring deposit") || lower.contains("rd account") ||
                lower.contains("rd a/c") || lower.contains("rd installment") || lower.contains("monthly rd") ||
                lower.contains("rd opened") || lower.contains("rd created") || lower.contains("recurring deposit installment") ||
                Pattern.compile("\\brd\\s*(?:a/c|account|no\\.?)?\\s*[:\\.-]?\\s*[0-9*x•]{3,}\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find()

        // 4. Investments: Mutual Funds vs Stocks / ETFs
        val hasMutualFund = lower.contains("mutual fund") || lower.contains("sip debited") ||
                lower.contains("sip of rs") || lower.contains("sip processed") || lower.contains("sip installment") ||
                lower.contains("folio no") || lower.contains("folio") || lower.contains("units allotted") ||
                lower.contains("amc") || lower.contains("nav") || lower.contains("cams") ||
                lower.contains("kfintech") || lower.contains("systematic investment") ||
                (lower.contains("dividend") && lower.contains("fund")) ||
                (Pattern.compile("\\b(?:direct\\s+growth|growth\\s+plan|direct\\s+plan|regular\\s+plan|flexi\\s*cap|large\\s*cap|mid\\s*cap|small\\s*cap)\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find() && !lower.contains("provident"))

        val hasStockEtf = lower.contains("demat") || lower.contains("stock") || lower.contains("shares of") ||
                lower.contains("equity") || lower.contains("zerodha") || lower.contains("groww") ||
                lower.contains("upstox") || lower.contains("angel one") || lower.contains("angel broking") ||
                lower.contains("icici direct") || lower.contains("hdfc sky") || lower.contains("kotak securities") ||
                lower.contains("motilal") || lower.contains("5paisa") ||
                (!lower.contains("bandhan") && Pattern.compile("\\b(?:dhan|bse|nse)\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find()) ||
                lower.contains("indmoney") || lower.contains("cdsl") || lower.contains("nsdl") ||
                lower.contains("contract note") || lower.contains("trade confirmation") || lower.contains("trading a/c") ||
                Pattern.compile("\\bbought\\s+[0-9]+\\s+shares\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find() ||
                Pattern.compile("\\bsold\\s+[0-9]+\\s+shares\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find()

        // 5. Insurance vs Loans
        val hasInsurance = lower.contains("insurance") || lower.contains("policy no") ||
                lower.contains("policy number") || lower.contains("policy #") ||
                lower.contains("life insurance") || lower.contains("health insurance") ||
                lower.contains("term insurance") || lower.contains("motor insurance") ||
                lower.contains("sum assured") || Pattern.compile("\\blic\\b", Pattern.CASE_INSENSITIVE).matcher(trimmed).find() ||
                lower.contains("hdfc life") || lower.contains("hdfc ergo") ||
                lower.contains("icici prudential") || lower.contains("icici lombard") ||
                lower.contains("sbi life") || lower.contains("sbi general") ||
                lower.contains("max life") || lower.contains("star health") ||
                lower.contains("tata aig") || lower.contains("bajaj allianz") ||
                lower.contains("care health") || lower.contains("niva bupa") ||
                (lower.contains("premium") && (lower.contains("paid") || lower.contains("received") || lower.contains("due") || lower.contains("renewal")))

        val hasLoan = lower.contains("home loan") || lower.contains("personal loan") ||
                lower.contains("vehicle loan") || lower.contains("car loan") || lower.contains("education loan") ||
                lower.contains("gold loan") || lower.contains("business loan") || lower.contains("housing loan") ||
                lower.contains("mortgage") || lower.contains("loan a/c") || lower.contains("loan account") ||
                lower.contains("loan no") || lower.contains("loan #") ||
                (lower.contains("loan") && lower.contains("disbursed")) ||
                (lower.contains("loan") && lower.contains("sanction")) ||
                lower.contains("principal outstanding") ||
                (lower.contains("emi") && (lower.contains("loan") || lower.contains("principal") || lower.contains("outstanding") || lower.contains("disbursed")))

        // 6. Digital Wallets
        val hasWallet = lower.contains("rwallet") || lower.contains("r-wallet") ||
                lower.contains("digital wallet") || lower.contains("paytm wallet") ||
                lower.contains("phonepe wallet") || lower.contains("amazon pay balance") ||
                lower.contains("mobikwik wallet") || lower.contains("payzapp") ||
                (lower.contains("wallet") && (
                    lower.contains("balance") || lower.contains("bal:") || lower.contains("top-up") || lower.contains("topup") ||
                    lower.contains("added") || lower.contains("add money") || lower.contains("money added") ||
                    lower.contains("paid from") || lower.contains("cashback") || lower.contains("created") ||
                    lower.contains("activated") || lower.contains("registered") || lower.contains("account")
                )) ||
                (upperSender.contains("PAYTM") && !lower.contains("savings") && !lower.contains("current a/c") && !lower.contains("payments bank") && (lower.contains("wallet") || lower.contains("balance") || lower.contains("cashback") || lower.contains("digital"))) ||
                (upperSender.contains("PHONEPE") && !lower.contains("savings") && !lower.contains("current a/c") && (lower.contains("wallet") || lower.contains("balance")))

        // 7. Credit Card vs Bank Account
        val isBillPaymentDebit = (lower.contains("sent from a/c") || lower.contains("debited from a/c") || lower.contains("from a/c xx") || lower.contains("from a/c x")) &&
                (lower.contains("to credit card") || lower.contains("credit card bill payment") || lower.contains("towards credit card bill"))

        val isCreditCardExplicit = !isBillPaymentDebit && (lower.contains("credit card") || lower.contains("credit limit") ||
                lower.contains("credit-card") || lower.contains("amex card") || lower.contains("american express card") ||
                lower.contains("onecard") || upperSender.contains("CRD") || upperSender.contains("SBICRD") ||
                upperSender.contains("BOBCRD") || upperSender.contains("ONECRD") || upperSender.contains("RBLCRD") ||
                upperSender.contains("YESCRD") || upperSender.contains("HDFCCC") || upperSender.contains("ICICIC") ||
                upperSender.contains("AXISCC") || upperSender.contains("KOTAKC") || upperSender.contains("AMEX"))

        val isCardSuffixPresent = CARD_NUMBER_PATTERN.matcher(trimmed).find() ||
                lower.contains("card ending") || lower.contains("card xx") || lower.contains("card ••") ||
                lower.contains("card *")

        val isCardLimitsOrDues = lower.contains("total amount due") || lower.contains("total amt due") ||
                lower.contains("minimum amount due") || lower.contains("min amt due") || lower.contains("card statement") ||
                lower.contains("statement for card") || lower.contains("card bill") || lower.contains("available credit limit") ||
                lower.contains("avl limit") || lower.contains("avail limit") || lower.contains("avl lmt") || lower.contains("avail lmt") ||
                lower.contains("card payment received") || lower.contains("towards your card") || (!isBillPaymentDebit && lower.contains("towards credit card"))

        val isCardSpendAlert = !isDebitCardMention && !isBillPaymentDebit && isCardSuffixPresent && (
                lower.contains("spent") || lower.contains("charged") || lower.contains("charge") ||
                lower.contains("swiped") || lower.contains("purchase") || lower.contains("transaction on") ||
                lower.contains("txn of") || lower.contains("approved")
        )

        val hasCard = !isBillPaymentDebit && (isCreditCardExplicit || isCardLimitsOrDues || isCardSpendAlert) && !isDebitCardMention

        // Bank Account signal detection
        val hasBankAccKeyword = !hasWallet && (lower.contains("savings") || lower.contains("current a/c") ||
                lower.contains("sb a/c") || lower.contains("ca a/c") || lower.contains("salary a/c") ||
                lower.contains("salary account") || lower.contains("bank a/c") || lower.contains("bank account") ||
                lower.contains("a/c") || lower.contains("account") || lower.contains("acct") || lower.contains("ac-") ||
                BANK_ACCOUNT_PATTERN.matcher(trimmed).find())

        val hasBankOperation = lower.contains("credited") || lower.contains("debited") ||
                lower.contains("withdrawn") || lower.contains("deposited") || lower.contains("transferred") ||
                lower.contains("transfer to") || lower.contains("transfer from") || lower.contains("sent rs") ||
                lower.contains("received rs") || lower.contains("upi") || lower.contains("imps") ||
                lower.contains("neft") || lower.contains("rtgs") || lower.contains("inb") ||
                lower.contains("nach") || lower.contains("atm cash") || lower.contains("atm withdrawal") ||
                lower.contains("salary") || lower.contains("cheque") || lower.contains("auto-debit")

        val hasBalanceIndicator = lower.contains("bal") || lower.contains("balance") ||
                ACCOUNT_BALANCE_INDICATORS.any { it.matcher(trimmed).find() }

        val isBankSender = upperSender.endsWith("BK") || upperSender.endsWith("BNK") ||
                upperSender.contains("INB") || upperSender.contains("SMS") || upperSender.contains("BN") ||
                upperSender.contains("HDFCBK") || upperSender.contains("SBISMS") || upperSender.contains("SBIINB") ||
                upperSender.contains("ICICIB") || upperSender.contains("AXISBK") || upperSender.contains("KOTAKB") ||
                upperSender.contains("BOBSMS") || upperSender.contains("PNBSMS") || upperSender.contains("CANBNK") ||
                upperSender.contains("UBISMS") || upperSender.contains("INDUSB") || upperSender.contains("FEDBNK") ||
                upperSender.contains("IDFCFB") || upperSender.contains("YESBNK") || upperSender.contains("BDNSMS") ||
                upperSender.contains("AUBANK")

        val hasBankAcc = (!hasCard || isDebitCardMention) && (
                (hasBankAccKeyword && (hasBankOperation || hasBalanceIndicator)) ||
                (isDebitCardMention && (hasBankAccKeyword || hasBankOperation || hasBalanceIndicator)) ||
                (isBankSender && hasBankAccKeyword) ||
                (hasBankAccKeyword && !hasWallet && !hasCard)
        )

        // 8. Real Estate & Vehicle Assets
        val hasProperty = lower.contains("real estate") || lower.contains("property") ||
                lower.contains("apartment") || lower.contains("flat booking") || lower.contains("plot registration")
        val isFastagOrToll = lower.contains("fastag") || lower.contains("toll") || lower.contains("netc") || lower.contains("toll plaza")
        val hasVehicle = !isFastagOrToll && ((lower.contains("vehicle") && !hasLoan && !lower.contains("vehicle registration number") && !lower.contains("working on your vehicle")) ||
                lower.contains("automobile") || lower.contains("car purchase") || lower.contains("bike purchase") ||
                lower.contains("car registration") || lower.contains("bike registration"))

        // ==========================================
        // Priority Resolution Architecture:
        // Specific financial contracts (Deposits, Investments, Loans, Insurance)
        // take precedence when mentioned, followed by Cards, Wallets, and Bank Accounts.
        // ==========================================
        return when {
            hasSilver -> CategoryResolution(
                category = FinancialCategory.SILVER,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Silver ETF or precious silver bullion holding detected"
            )
            hasGold -> CategoryResolution(
                category = FinancialCategory.GOLD,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Sovereign Gold Bond or Gold ETF holding detected"
            )
            hasPpf -> CategoryResolution(
                category = FinancialCategory.PPF,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Public Provident Fund (PPF) account detected"
            )
            hasEpf -> CategoryResolution(
                category = FinancialCategory.EPF,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Employee Provident Fund (EPF/EPFO) account detected"
            )
            hasNps -> CategoryResolution(
                category = FinancialCategory.NPS,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "National Pension System (NPS/PRAN) portfolio detected"
            )
            hasRd -> CategoryResolution(
                category = FinancialCategory.RECURRING_DEPOSIT,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Recurring Deposit (RD) account detected"
            )
            hasFd -> CategoryResolution(
                category = FinancialCategory.FIXED_DEPOSIT,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Fixed Term Deposit (FD) account detected"
            )
            hasGovtScheme -> CategoryResolution(
                category = FinancialCategory.GOVT_SCHEME,
                confidence = 0.90f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Government or Post Office savings scheme detected"
            )
            hasStockEtf -> CategoryResolution(
                category = FinancialCategory.STOCK_ETF,
                confidence = 0.92f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Demat stock or ETF holding detected"
            )
            hasMutualFund -> CategoryResolution(
                category = FinancialCategory.MUTUAL_FUND,
                confidence = 0.92f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Mutual Fund folio or SIP detected"
            )
            hasInsurance -> CategoryResolution(
                category = FinancialCategory.INSURANCE,
                confidence = 0.92f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Insurance protection policy detected"
            )
            hasLoan -> CategoryResolution(
                category = FinancialCategory.LOAN,
                confidence = 0.92f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Loan liability or mortgage account detected"
            )
            hasWallet -> CategoryResolution(
                category = FinancialCategory.WALLET,
                confidence = 0.90f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Digital wallet balance detected"
            )
            hasProperty -> CategoryResolution(
                category = FinancialCategory.PROPERTY,
                confidence = 0.85f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Real estate or property asset detected"
            )
            hasVehicle -> CategoryResolution(
                category = FinancialCategory.VEHICLE,
                confidence = 0.85f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Vehicle asset detected"
            )
            hasCard -> CategoryResolution(
                category = FinancialCategory.CREDIT_CARD,
                confidence = 0.95f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Credit card account detected"
            )
            hasBankAcc -> CategoryResolution(
                category = FinancialCategory.BANK_ACCOUNT,
                confidence = 0.92f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Savings or checking bank account detected"
            )
            // If sender is a recognized bank and has any numerical identifier or amount, treat as Bank Account before OTHER
            isBankSender && (lower.contains("rs") || lower.contains("inr") || lower.contains("₹") || BANK_ACCOUNT_PATTERN.matcher(trimmed).find()) -> CategoryResolution(
                category = FinancialCategory.BANK_ACCOUNT,
                confidence = 0.85f,
                isAmbiguous = false,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "Banking alert from recognized financial institution assigned to Bank Account"
            )
            else -> CategoryResolution(
                category = FinancialCategory.OTHER,
                confidence = 0.40f,
                isAmbiguous = true,
                isAccountRecord = isAccountRecord,
                detectedInstitution = detectedInstitution,
                reasoning = "General financial alert; assigned to Other Assets & Liabilities for review"
            )
        }
    }
}

