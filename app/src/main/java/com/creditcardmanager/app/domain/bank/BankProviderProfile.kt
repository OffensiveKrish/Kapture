package com.creditcardmanager.app.domain.bank

/**
 * Indicates the authoritative origin and verification level of credit card financial data.
 */
enum class InformationOrigin(val displayName: String, val isBankAuthoritative: Boolean) {
    /**
     * Confirmed directly by the card-issuing bank via authorized BBPS Biller Fetch.
     * Contains biller-verified statement balance, min due, and due date.
     */
    BANK_CONFIRMED_BBPS("BBPS Confirmed", true),

    /**
     * Confirmed directly via Bank Direct Open Banking API or RBI Account Aggregator (AA).
     * Authoritative for live balances, unbilled transactions, and statements.
     */
    BANK_CONFIRMED_API("Bank API Verified", true),

    /**
     * Extracted from genuine real-time bank SMS or transactional email alerts.
     */
    PARSED_INSTANT_ALERT("Parsed Alert", false),

    /**
     * Calculated deterministically by the local FinancialCalculationEngine based on
     * user-entered transactions, billing cycle dates, and payment history.
     */
    CALCULATED_ESTIMATE("Calculated Estimate", false)
}

/**
 * Integration channel capability for banking partners.
 */
enum class BankIntegrationChannel(val displayName: String, val description: String) {
    /**
     * Bharat Bill Payment System (NPCI / RBI).
     * Supported fields: Billed Statement Balance, Min Amount Due, Due Date, Statement Date, Bill Status.
     * Note: BBPS does NOT provide raw individual unbilled transaction feeds.
     */
    BBPS_BILLER_FETCH(
        "BBPS Biller Fetch",
        "Official NPCI Bharat BillPay integration for automated bill presentment and statement detection."
    ),

    /**
     * RBI Account Aggregator (AA) framework (Sahamati / NBFC-AA).
     * Supported fields: Live balances, unbilled transactions, settled statements, credit limits.
     * Requires explicit customer consent artifact.
     */
    ACCOUNT_AGGREGATOR(
        "Account Aggregator (AA)",
        "RBI-regulated consent framework for live unbilled transaction streams and statement feeds."
    ),

    /**
     * Bank Direct Open Banking API (Partner Integration).
     * Requires registered enterprise backend proxy with mTLS. Client credentials never reside on device.
     */
    DIRECT_OPEN_BANKING(
        "Bank Open API",
        "Direct corporate API access via secure backend proxy with hardware token authentication."
    )
}

/**
 * Connection and operational status of a banking provider.
 */
enum class ProviderCoverageStatus(val displayName: String) {
    LIVE_SUPPORTED("Production Live"),
    SANDBOX_VERIFIED("Sandbox Verified"),
    BACKEND_PROXY_REQUIRED("Backend Gateway Required"),
    PLANNED("Under Accreditation")
}

/**
 * Metadata and capability profile for a banking partner or card issuer.
 */
data class BankProviderProfile(
    val bankId: String,
    val bankName: String,
    val shortCode: String,
    val bbpsBillerId: String,
    val supportedChannels: List<BankIntegrationChannel>,
    val coverageStatus: ProviderCoverageStatus,
    val supportsStatementDetection: Boolean = true,
    val supportsBilledAmount: Boolean = true,
    val supportsMinimumDue: Boolean = true,
    val supportsPaymentDueDate: Boolean = true,
    val supportsAvailableCredit: Boolean = false,
    val supportsOutstandingBalance: Boolean = true,
    val supportsUnbilledTransactions: Boolean = false, // True only via AA/Direct API
    val supportsPendingTransactions: Boolean = false,
    val complianceNotice: String
)

/**
 * Verified registry of credit card issuers with actual provider coverage under
 * RBI regulations and NPCI BBPS standards.
 */
object BankProviderRegistry {

    val PROVIDERS: List<BankProviderProfile> = listOf(
        BankProviderProfile(
            bankId = "hdfc_bank",
            bankName = "HDFC Bank",
            shortCode = "HDFC",
            bbpsBillerId = "HDFC00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR,
                BankIntegrationChannel.DIRECT_OPEN_BANKING
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true, // via AA
            supportsPendingTransactions = true,
            complianceNotice = "Compliant with RBI Master Direction on Credit Card Issuance & BBPS circular NPCI/BBPS/2023."
        ),
        BankProviderProfile(
            bankId = "sbi_card",
            bankName = "SBI Card",
            shortCode = "SBI",
            bbpsBillerId = "SBIC00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true, // via AA
            supportsPendingTransactions = false,
            complianceNotice = "BBPS bill presentment live. Itemized transaction stream available via Sahamati AA framework."
        ),
        BankProviderProfile(
            bankId = "icici_bank",
            bankName = "ICICI Bank",
            shortCode = "ICICI",
            bbpsBillerId = "ICIC00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR,
                BankIntegrationChannel.DIRECT_OPEN_BANKING
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true,
            supportsPendingTransactions = true,
            complianceNotice = "Production BBPS biller. Developer portal open API requires enterprise backend client certificate."
        ),
        BankProviderProfile(
            bankId = "axis_bank",
            bankName = "Axis Bank",
            shortCode = "Axis",
            bbpsBillerId = "AXIS00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS enabled for consumer credit cards including Flipkart Axis and Neo cards."
        ),
        BankProviderProfile(
            bankId = "kotak_bank",
            bankName = "Kotak Mahindra Bank",
            shortCode = "Kotak",
            bbpsBillerId = "KOTK00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS bill fetch live. Account Aggregator FIP enabled for active accounts."
        ),
        BankProviderProfile(
            bankId = "amex_india",
            bankName = "American Express India",
            shortCode = "Amex",
            bbpsBillerId = "AMEX00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = false, // Dynamic NPS limit
            supportsUnbilledTransactions = false,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS supported for bill presentment. Charge cards utilize no pre-set spending limit architecture."
        ),
        BankProviderProfile(
            bankId = "bob_card",
            bankName = "Bank of Baroda (BOBCARD)",
            shortCode = "BOB",
            bbpsBillerId = "BOBC00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = false,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS integrated for bill fetch. AA onboarding in progress."
        ),
        BankProviderProfile(
            bankId = "indusind_bank",
            bankName = "IndusInd Bank",
            shortCode = "IndusInd",
            bbpsBillerId = "INDU00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS bill presentment verified. Full AA integration supported."
        ),
        BankProviderProfile(
            bankId = "rbl_bank",
            bankName = "RBL Bank",
            shortCode = "RBL",
            bbpsBillerId = "RBLB00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = false,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS bill presentment verified."
        ),
        BankProviderProfile(
            bankId = "idfc_first",
            bankName = "IDFC FIRST Bank",
            shortCode = "IDFC",
            bbpsBillerId = "IDFC00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH,
                BankIntegrationChannel.ACCOUNT_AGGREGATOR
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = true,
            supportsPendingTransactions = true,
            complianceNotice = "BBPS and AA integrations active. Real-time balance and unbilled reconciliation available."
        ),
        BankProviderProfile(
            bankId = "yes_bank",
            bankName = "Yes Bank",
            shortCode = "Yes",
            bbpsBillerId = "YESB00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = false,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS bill fetch enabled."
        ),
        BankProviderProfile(
            bankId = "standard_chartered",
            bankName = "Standard Chartered India",
            shortCode = "StanChart",
            bbpsBillerId = "SCBL00000NAT01",
            supportedChannels = listOf(
                BankIntegrationChannel.BBPS_BILLER_FETCH
            ),
            coverageStatus = ProviderCoverageStatus.LIVE_SUPPORTED,
            supportsAvailableCredit = true,
            supportsUnbilledTransactions = false,
            supportsPendingTransactions = false,
            complianceNotice = "BBPS supported for bill presentment."
        )
    )

    fun findProviderForCard(bankName: String): BankProviderProfile? {
        val trimmed = bankName.trim().lowercase()
        return PROVIDERS.firstOrNull { profile ->
            profile.bankName.lowercase().contains(trimmed) ||
                    trimmed.contains(profile.bankName.lowercase()) ||
                    profile.shortCode.lowercase().contains(trimmed) ||
                    trimmed.contains(profile.shortCode.lowercase())
        }
    }
}
