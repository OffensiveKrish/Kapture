package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.detection.CardVariantDetector
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.resolveEffectiveNetwork
import com.creditcardmanager.app.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Verification audit tests for GracePay issues:
 * - Problem 1: Credit Card Network Logos & Detection (RuPay, Visa, Mastercard)
 * - Problem 2: Home Dashboard Shortcuts & EMI Management Navigation
 * - Problem 3: EMI, Unbilled Spending, and Credit Limit Reconciliation
 */
class GracePayAuditVerificationTest {

    // ─────────────────────────────────────────────────────────────────
    // PROBLEM 1 TESTS: Network Logos and Detection
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun problem1_verifyRuPayDetection_variousVariantsAndKeywords() {
        // 1. Dedicated RuPay variant in detector
        val tataNeuVariant = CardVariantDetector.detectVariant("HDFC Bank", "Tata Neu Infinity")
        assertNotNull("Tata Neu Infinity should be detected", tataNeuVariant)
        assertEquals(CardNetwork.RUPAY, tataNeuVariant?.networkOverride)

        val tataNeuPlusVariant = CardVariantDetector.detectVariant("HDFC Bank", "Tata Neu Plus")
        assertNotNull("Tata Neu Plus should be detected", tataNeuPlusVariant)
        assertEquals(CardNetwork.RUPAY, tataNeuPlusVariant?.networkOverride)

        val sbiRuPayVariant = CardVariantDetector.detectVariant("SBI Card", "SimplySAVE RuPay")
        assertNotNull("SimplySAVE RuPay should be detected", sbiRuPayVariant)
        assertEquals(CardNetwork.RUPAY, sbiRuPayVariant?.networkOverride)

        val coralRuPayVariant = CardVariantDetector.detectVariant("ICICI Bank", "Coral RuPay")
        assertNotNull("Coral RuPay should be detected", coralRuPayVariant)
        assertEquals(CardNetwork.RUPAY, coralRuPayVariant?.networkOverride)

        // 2. RuPay card resolving via resolveEffectiveNetwork
        val rupayCard = CreditCard(
            nickname = "ICICI Coral RuPay",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA, // Even if default was VISA
            lastFourDigits = "4123", // Ending in 4 must NOT force Visa
            creditLimitMinor = 10000000L
        )
        val resolved = resolveEffectiveNetwork(rupayCard)
        assertEquals("Card with RuPay in nickname must resolve to RUPAY", CardNetwork.RUPAY, resolved)

        // 3. User explicitly chose RuPay network
        val explicitRuPayCard = CreditCard(
            nickname = "My Custom Rewards",
            bankName = "Bank of Baroda",
            network = CardNetwork.RUPAY,
            lastFourDigits = "4999",
            creditLimitMinor = 5000000L
        )
        assertEquals(CardNetwork.RUPAY, resolveEffectiveNetwork(explicitRuPayCard))
    }

    @Test
    fun problem1_verifyVisaAndMastercardDetection() {
        val visaCard = CreditCard(
            nickname = "Amazon Pay",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA,
            lastFourDigits = "5123", // Ending in 5 must NOT force Mastercard!
            creditLimitMinor = 15000000L
        )
        val amazonPayVariant = CardVariantDetector.detectVariant("ICICI Bank", "Amazon Pay")
        assertEquals(CardNetwork.VISA, amazonPayVariant?.networkOverride)
        assertEquals(CardNetwork.VISA, resolveEffectiveNetwork(visaCard, amazonPayVariant?.networkOverride))

        val mastercardCard = CreditCard(
            nickname = "Millennia",
            bankName = "HDFC Bank",
            network = CardNetwork.MASTERCARD,
            lastFourDigits = "4123", // Ending in 4 must NOT force Visa!
            creditLimitMinor = 20000000L
        )
        val millenniaVariant = CardVariantDetector.detectVariant("HDFC Bank", "Millennia")
        assertEquals(CardNetwork.MASTERCARD, millenniaVariant?.networkOverride)
        assertEquals(CardNetwork.MASTERCARD, resolveEffectiveNetwork(mastercardCard, millenniaVariant?.networkOverride))
    }

    @Test
    fun problem1_verifyLastFourDigitsDoNotOverrideCardNetwork() {
        // A RuPay card ending in 4123
        val cardRuPayEnding4 = CreditCard(
            nickname = "Tata Neu RuPay",
            bankName = "HDFC Bank",
            network = CardNetwork.RUPAY,
            lastFourDigits = "4123",
            creditLimitMinor = 10000000L
        )
        assertEquals(CardNetwork.RUPAY, resolveEffectiveNetwork(cardRuPayEnding4))

        // A Visa card ending in 5123
        val cardVisaEnding5 = CreditCard(
            nickname = "Regalia Gold",
            bankName = "HDFC Bank",
            network = CardNetwork.VISA,
            lastFourDigits = "5123",
            creditLimitMinor = 10000000L
        )
        assertEquals(CardNetwork.VISA, resolveEffectiveNetwork(cardVisaEnding5))

        // A Mastercard ending in 6123
        val cardMastercardEnding6 = CreditCard(
            nickname = "Axis Atlas Mastercard",
            bankName = "Axis Bank",
            network = CardNetwork.MASTERCARD,
            lastFourDigits = "6123",
            creditLimitMinor = 10000000L
        )
        assertEquals(CardNetwork.MASTERCARD, resolveEffectiveNetwork(cardMastercardEnding6))
    }

    // ─────────────────────────────────────────────────────────────────
    // PROBLEM 2 TESTS: Home Dashboard Shortcuts
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun problem2_verifyEmiListRouteConfiguration() {
        val defaultRoute = Screen.EmiList.createRoute()
        assertEquals("emi_list", defaultRoute)

        val cardFilterRoute = Screen.EmiList.createRoute(cardId = "card_123")
        assertEquals("emi_list?cardId=card_123", cardFilterRoute)

        // Verify destination exists in Screen hierarchy
        assertEquals("emi_list?cardId={cardId}", Screen.EmiList.route)
    }

    // ─────────────────────────────────────────────────────────────────
    // PROBLEM 3 TESTS: EMI, Unbilled Spending, and Credit Limits
    // ─────────────────────────────────────────────────────────────────

    @Test
    fun problem3_verifyEmiInstallmentIncludedInUnbilledSpending_noDoubleCounting() {
        val card = CreditCard(
            id = "card_audit_1",
            nickname = "Regalia",
            bankName = "HDFC Bank",
            creditLimitMinor = 20000000L, // 200,000 INR limit
            statementDayOfMonth = 15
        )

        // 1. Normal swipe in current cycle: ₹5,000
        val regularSwipe = Transaction(
            id = "tx_grocery",
            cardId = card.id,
            description = "Groceries",
            amountMinor = 500000L, // ₹5,000
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.PURCHASE
        )

        // 2. Laptop purchase of ₹60,000 converted to EMI (6 months tenure, ₹10,000/month installment)
        // Original transaction has emiId set -> balanceEffectMinor is 0 to prevent double-counting
        val emiPurchaseTx = Transaction(
            id = "tx_laptop",
            cardId = card.id,
            description = "Laptop EMI Purchase",
            amountMinor = 6000000L, // ₹60,000
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.PURCHASE,
            emiId = "emi_laptop_1"
        )
        assertEquals("Converted EMI purchase balance effect must be 0", 0L, emiPurchaseTx.balanceEffectMinor)

        val activeEmi = CreditCardEmi(
            id = "emi_laptop_1",
            cardId = card.id,
            originalTransactionId = emiPurchaseTx.id,
            merchantOrTitle = "Apple Store",
            totalPrincipalMinor = 6000000L,
            tenureMonths = 6,
            monthlyInstallmentMinor = 1000000L, // ₹10,000 / month installment
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE,
            startDate = System.currentTimeMillis(),
            nextDueDate = System.currentTimeMillis() + (10L * 24 * 60 * 60 * 1000)
        )

        // Unbilled spending should include: regular swipe (₹5,000) + upcoming EMI installment (₹10,000) = ₹15,000
        // NOT the entire ₹60,000 laptop purchase!
        val unbilled = FinancialCalculationEngine.calculateUnbilledTransactions(
            transactions = listOf(regularSwipe, emiPurchaseTx),
            latestStatementDate = null,
            activeEmis = listOf(activeEmi)
        )
        assertEquals("Unbilled spending must include only the monthly installment (₹10,000) + swipe (₹5,000)", 1500000L, unbilled)

        // Verify credit limits:
        // Total Limit = ₹200,000
        // Regular swipe = ₹5,000
        // Remaining unbilled principal blocking limit = ₹60,000
        // Available Credit = 200,000 - 5,000 - 60,000 = ₹135,000
        // Total Outstanding / Used Credit = 5,000 + 60,000 = ₹65,000
        val cardBalanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = listOf(regularSwipe, emiPurchaseTx),
            payments = emptyList(),
            statements = emptyList(),
            emis = listOf(activeEmi)
        )

        assertEquals("Total Credit Limit", 20000000L, cardBalanceInfo.creditLimitMinor)
        assertEquals("Total Outstanding / Used Credit (₹65,000)", 6500000L, cardBalanceInfo.totalUsedCreditMinor)
        assertEquals("Available Credit Limit (₹135,000)", 13500000L, cardBalanceInfo.availableCreditMinor)
        assertEquals("Unbilled Transactions Total (₹15,000)", 1500000L, cardBalanceInfo.unbilledTransactionsMinor)

        // Verify reconciliation equation: Limit == Available + Used
        assertEquals(cardBalanceInfo.creditLimitMinor, cardBalanceInfo.availableCreditMinor + cardBalanceInfo.totalUsedCreditMinor)
    }

    @Test
    fun problem3_verifyStatementGenerationMovesInstallmentAndReconciles() {
        val card = CreditCard(
            id = "card_audit_2",
            nickname = "Millennia",
            bankName = "HDFC Bank",
            creditLimitMinor = 10000000L, // 100,000 INR
            statementDayOfMonth = 15
        )

        val stmtCutoff = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 15, 12, 0, 0)
        }.timeInMillis

        val txSwipe = Transaction(
            id = "tx_swiped",
            cardId = card.id,
            description = "Flight Ticket",
            amountMinor = 800000L, // ₹8,000
            transactionDate = stmtCutoff - (2L * 24 * 60 * 60 * 1000),
            transactionType = TransactionType.PURCHASE
        )

        val emi = CreditCardEmi(
            id = "emi_phone",
            cardId = card.id,
            merchantOrTitle = "Amazon Electronics",
            totalPrincipalMinor = 3000000L, // ₹30,000
            tenureMonths = 3,
            monthlyInstallmentMinor = 1000000L, // ₹10,000 / month
            installmentsPaid = 0,
            status = EmiStatus.ACTIVE,
            startDate = stmtCutoff - (5L * 24 * 60 * 60 * 1000),
            nextDueDate = stmtCutoff
        )

        // Generate statement
        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = stmtCutoff,
            existingStatements = emptyList(),
            transactions = listOf(txSwipe),
            emis = listOf(emi)
        )

        // 1. Closing balance must equal ₹8,000 (swipe) + ₹10,000 (1st installment) = ₹18,000
        assertEquals("Statement closing balance must be ₹18,000", 1800000L, genResult.statement.statementClosingBalanceMinor)

        // 2. Billed EMI installment transaction created
        assertEquals(1, genResult.newEmiInstallmentTransactions.size)
        val billedInstallment = genResult.newEmiInstallmentTransactions.first()
        assertEquals(1000000L, billedInstallment.amountMinor)
        assertEquals(genResult.statement.id, billedInstallment.statementId)
        assertEquals(TransactionType.EMI_INSTALLMENT, billedInstallment.transactionType)

        // 3. EMI schedule advanced: 1 paid, remaining principal is now ₹20,000
        assertEquals(1, genResult.updatedEmis.size)
        val updatedEmi = genResult.updatedEmis.first()
        assertEquals(1, updatedEmi.installmentsPaid)
        assertEquals(2000000L, updatedEmi.remainingPrincipalMinor)

        // 4. Combined transactions after statement generation
        val combinedTxs = listOf(txSwipe.copy(statementId = genResult.statement.id), billedInstallment)

        val postStatementInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = combinedTxs,
            payments = emptyList(),
            statements = listOf(genResult.statement),
            emis = listOf(updatedEmi)
        )

        // Reconciled checks:
        // Total Limit = ₹100,000
        // Current balance (billed to statement) = ₹18,000
        // Remaining unbilled EMI principal = ₹20,000
        // Total Outstanding / Used Credit = 18,000 + 20,000 = ₹38,000
        // Available Credit = 100,000 - 38,000 = ₹62,000
        assertEquals(10000000L, postStatementInfo.creditLimitMinor)
        assertEquals(3800000L, postStatementInfo.totalUsedCreditMinor)
        assertEquals(6200000L, postStatementInfo.availableCreditMinor)
        assertEquals(1800000L, postStatementInfo.billedStatementBalanceMinor)
        // No new unbilled swipes; remaining 2nd installment is in next cycle unbilled
        assertEquals(1000000L, postStatementInfo.unbilledTransactionsMinor)

        // Now user pays the statement bill of ₹18,000
        val payment = Payment(
            cardId = card.id,
            statementId = genResult.statement.id,
            amountMinor = 1800000L,
            paymentDate = System.currentTimeMillis(),
            paymentStatus = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.UPI
        )

        val postPaymentInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = combinedTxs,
            payments = listOf(payment),
            statements = listOf(genResult.statement),
            emis = listOf(updatedEmi)
        )

        // After payment of billed statement:
        // Current ledger balance = 18,000 - 18,000 = 0
        // Remaining unbilled EMI principal = ₹20,000
        // Total Outstanding / Used Credit = ₹20,000
        // Available Credit Limit = 100,000 - 20,000 = ₹80,000
        assertEquals(0L, postPaymentInfo.remainingStatementPayableMinor)
        assertEquals(2000000L, postPaymentInfo.totalUsedCreditMinor)
        assertEquals(8000000L, postPaymentInfo.availableCreditMinor)
        assertEquals(postPaymentInfo.creditLimitMinor, postPaymentInfo.availableCreditMinor + postPaymentInfo.totalUsedCreditMinor)
    }

    @Test
    fun problem3_verifyPortfolioAggregateSummaryCalculations() {
        val card1 = CreditCard(id = "c1", nickname = "Card 1", bankName = "HDFC", creditLimitMinor = 10000000L) // 100k
        val card2 = CreditCard(id = "c2", nickname = "Card 2", bankName = "SBI", creditLimitMinor = 20000000L) // 200k

        val info1 = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card1,
            transactions = listOf(
                Transaction(cardId = "c1", description = "Shopping", amountMinor = 2500000L, transactionDate = System.currentTimeMillis())
            ),
            payments = emptyList(),
            statements = emptyList()
        )

        val info2 = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card2,
            transactions = listOf(
                Transaction(cardId = "c2", description = "Dining", amountMinor = 5000000L, transactionDate = System.currentTimeMillis())
            ),
            payments = emptyList(),
            statements = emptyList()
        )

        val portfolio = FinancialCalculationEngine.buildPortfolioSummary(listOf(info1, info2))

        assertEquals("Total Credit Limit across cards (100k + 200k = 300k)", 30000000L, portfolio.totalCreditLimitMinor)
        assertEquals("Total Outstanding / Used Credit (25k + 50k = 75k)", 7500000L, portfolio.totalEstimatedOutstandingMinor)
        assertEquals("Available Credit Limit (75k + 150k = 225k)", 22500000L, portfolio.totalAvailableCreditMinor)
        assertEquals("Portfolio Credit Utilization (75k / 300k = 25%)", 25.0f, portfolio.overallCreditUtilization, 0.01f)

        // Exact reconciliation check across all cards
        assertEquals(portfolio.totalCreditLimitMinor, portfolio.totalAvailableCreditMinor + portfolio.totalEstimatedOutstandingMinor)
    }
}
