package com.creditcardmanager.app.domain.model

enum class CardNetwork(val displayName: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    RUPAY("RuPay"),
    AMEX("American Express"),
    DISCOVER("Discover"),
    DINERS("Diners Club"),
    OTHER("Other")
}

enum class TransactionType(val displayName: String, val isExpense: Boolean, val isIncomeOrCredit: Boolean) {
    PURCHASE("Purchase", true, false),
    REFUND("Refund", false, true),
    PAYMENT("Payment", false, true),
    CASHBACK("Cashback", false, true),
    ANNUAL_FEE("Annual Fee", true, false),
    CARD_FEE("Card Fee", true, false),
    INTEREST_CHARGE("Interest Charge", true, false),
    CASH_ADVANCE("Cash Advance", true, false),
    BALANCE_ADJUSTMENT("Balance Adjustment", false, false),
    REVERSAL("Reversal / Correction", false, true),
    TRANSFER("Transfer", false, false),
    EMI_INSTALLMENT("EMI Installment", true, false);

    val affectsBalanceDirectly: Boolean
        get() = this != PAYMENT && this != TRANSFER // Payments and transfers are tracked separately
}

enum class PaymentMethod(val displayName: String) {
    UPI("UPI"),
    BANK_TRANSFER("Net Banking / IMPS / NEFT"),
    DEBIT_CARD("Debit Card"),
    CASH("Cash Deposit"),
    OTHER("Other")
}

enum class PaymentStatus(val displayName: String) {
    PENDING("Pending"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REVERSED("Reversed")
}

enum class RecurrenceFrequency(val displayName: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

enum class ReconciliationStatus(val displayName: String) {
    UNVERIFIED("Unverified"),
    VERIFIED("Verified"),
    DISCREPANCY("Discrepancy"),
    ADJUSTED("Adjusted")
}

enum class DueDateRuleType(val displayName: String) {
    DAYS_AFTER_STATEMENT("Days After Statement Date"),
    FIXED_DAY_OF_MONTH("Fixed Day of Next Month")
}

enum class AppThemeMode(val displayName: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class TransactionBillingStatus(val displayName: String) {
    BILLED("Billed"),
    UNBILLED("Unbilled"),
    PENDING("Pending")
}

enum class DisplayDensity(val displayName: String, val description: String) {
    COMFORTABLE("Comfortable", "Spacious layout with generous touch padding"),
    COMPACT("Compact", "Dense layout showing more information per screen")
}

enum class FontScaleOption(val displayName: String, val scale: Float) {
    SMALL("Small", 0.85f),
    NORMAL("Normal (Default)", 1.0f),
    LARGE("Large", 1.15f)
}

enum class MaintenancePeriod(val displayName: String, val months: Int) {
    ONE_MONTH("1 Month", 1),
    THREE_MONTHS("3 Months", 3),
    SIX_MONTHS("6 Months", 6),
    ONE_YEAR("1 Year", 12),
    ALL_TIME("All Time", 0)
}

enum class MaintenanceOperationType(val title: String, val description: String) {
    CATEGORIZE_UNCATEGORIZED(
        "Categorize Uncategorised",
        "Processes only transactions that currently lack a category or are tagged as Other."
    ),
    SMART_RECATEGORIZE(
        "Smart Recategorization",
        "Updates automatic categories using updated merchant rules while strictly preserving manual user corrections."
    ),
    RECATEGORIZE_EVERYTHING(
        "Recategorize Everything",
        "Resets and regenerates categories for all transactions in range after explicit confirmation."
    ),
    RECONCILE_STATEMENTS(
        "Reconcile Statements",
        "Compares generated statements against recorded transactions and identifies discrepancies."
    ),
    REBUILD_BILLING_CYCLES(
        "Rebuild Billing Cycles",
        "Recalculates billed and unbilled classifications using each card's configured billing cutoff rules."
    ),
    RECALCULATE_BALANCES(
        "Recalculate Balances",
        "Rebuilds derived card balances from verified transactions, payments, refunds, and statement records."
    ),
    DETECT_DUPLICATES(
        "Detect Duplicates",
        "Identifies potential duplicate transactions for review without automatically deleting uncertain matches."
    ),
    VALIDATE_EMI_RECORDS(
        "Validate EMI Records",
        "Checks principal, interest, installments paid, installments remaining, and outstanding balances."
    )
}

