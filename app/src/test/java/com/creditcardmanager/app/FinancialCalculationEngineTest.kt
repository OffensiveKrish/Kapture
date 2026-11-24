package com.creditcardmanager.app

import com.creditcardmanager.app.data.backup.SmsParserEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.FeeWaiverEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.calculation.ReconciliationEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FinancialCalculationEngineTest {

    private val baseCard = CreditCard(
        id = "card_test_1",
        nickname = "Millennia",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 15000000L, // 150,000.00 INR
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20,
        aprPercentage = 42.0,
        annualFeeMinor = 100000L,
        annualFeeWaiverTargetMinor = 10000000L, // 100,000.00 INR
        openingBalanceMinor = 500000L // 5,000.00 INR
    )

    @Test
    fun testPurchaseAccounting_increasesBalance() {
        val tx = Transaction(
            cardId = baseCard.id,
            description = "Amazon Shopping",
            amountMinor = 250000L, // 2,500.00 INR
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.PURCHASE
        )

        val balance = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = baseCard,
            transactions = listOf(tx),
            payments = emptyList()
        )

        // Opening (5,000) + Purchase (2,500) = 7,500.00 INR
        assertEquals(750000L, balance)
    }

    @Test
    fun testRefundAccounting_decreasesBalance() {
        val purchase = Transaction(
            cardId = baseCard.id,
            description = "Flipkart Purchase",
            amountMinor = 300000L,
            transactionDate = System.currentTimeMillis() - 100000L,
            transactionType = TransactionType.PURCHASE
        )
        val refund = Transaction(
            cardId = baseCard.id,
            description = "Flipkart Return",
            amountMinor = 100000L,
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.REFUND
        )

        val balance = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = baseCard,
            transactions = listOf(purchase, refund),
            payments = emptyList()
        )

        // Opening (5,000) + 3,000 - 1,000 = 7,000.00 INR
        assertEquals(700000L, balance)
    }

    @Test
    fun testPaymentAccounting_completedReducesBalance_pendingDoesNot() {
        val completedPayment = Payment(
            cardId = baseCard.id,
            amountMinor = 200000L, // 2,000.00 INR
            paymentDate = System.currentTimeMillis(),
            paymentStatus = PaymentStatus.COMPLETED
        )
        val pendingPayment = Payment(
            cardId = baseCard.id,
            amountMinor = 150000L,
            paymentDate = System.currentTimeMillis(),
            paymentStatus = PaymentStatus.PENDING
        )

        val balance = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = baseCard,
            transactions = emptyList(),
            payments = listOf(completedPayment, pendingPayment)
        )

        // Opening (5,000) - Completed (2,000) = 3,000.00 INR (Pending ignored in confirmed balance)
        assertEquals(300000L, balance)
    }

    @Test
    fun testAvailableCreditAndUtilizationCalculation() {
        val creditLimit = 10000000L // 100,000.00 INR
        val currentBalance = 2500000L // 25,000.00 INR

        val available = FinancialCalculationEngine.calculateAvailableCredit(creditLimit, currentBalance)
        val utilization = FinancialCalculationEngine.calculateUtilizationPercentage(currentBalance, creditLimit)

        assertEquals(7500000L, available) // 75,000.00 INR
        assertEquals(25.0f, utilization, 0.001f) // 25.0%
    }

    @Test
    fun testZeroCreditLimit_noDivisionByZero() {
        val utilization = FinancialCalculationEngine.calculateUtilizationPercentage(100000L, 0L)
        assertEquals(0f, utilization, 0.0f)
    }

    @Test
    fun testLeapYearDateHandling_February29() {
        val tz = TimeZone.getTimeZone("UTC")
        // February 2024 is a leap year (29 days)
        val cal2024 = BillingCycleEngine.resolveValidDay(year = 2024, monthZeroIndexed = Calendar.FEBRUARY, targetDay = 31, timeZone = tz)
        assertEquals(29, cal2024.get(Calendar.DAY_OF_MONTH))

        // February 2023 is non-leap (28 days)
        val cal2023 = BillingCycleEngine.resolveValidDay(year = 2023, monthZeroIndexed = Calendar.FEBRUARY, targetDay = 31, timeZone = tz)
        assertEquals(28, cal2023.get(Calendar.DAY_OF_MONTH))

        // April has 30 days
        val calApril = BillingCycleEngine.resolveValidDay(year = 2024, monthZeroIndexed = Calendar.APRIL, targetDay = 31, timeZone = tz)
        assertEquals(30, calApril.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun testFeeWaiverEngineProgress() {
        val currentTime = System.currentTimeMillis()
        val tx1 = Transaction(
            cardId = baseCard.id,
            description = "Groceries",
            amountMinor = 4000000L, // 40,000 INR
            transactionDate = currentTime,
            transactionType = TransactionType.PURCHASE
        )
        val tx2 = Transaction(
            cardId = baseCard.id,
            description = "Electronics",
            amountMinor = 3500000L, // 35,000 INR
            transactionDate = currentTime,
            transactionType = TransactionType.PURCHASE
        )

        val waiver = FeeWaiverEngine.calculateWaiverProgress(
            card = baseCard,
            transactions = listOf(tx1, tx2),
            currentTime = currentTime
        )

        assertNotNull(waiver)
        assertEquals(7500000L, waiver!!.eligibleSpendingRecordedMinor) // 75,000 INR
        assertEquals(2500000L, waiver.remainingSpendingMinor) // 25,000 INR remaining
        assertEquals(75.0f, waiver.progressPercentage, 0.1f)
        assertFalse(waiver.isWaiverAchieved)
    }

    @Test
    fun testReconciliationDiscrepancyCalculation() {
        val statement = Statement(
            cardId = baseCard.id,
            statementDate = System.currentTimeMillis(),
            statementClosingBalanceMinor = 1500000L, // 15,000.00 INR reported
            minimumAmountDueMinor = 75000L,
            paymentDueDate = System.currentTimeMillis() + (20L * 24 * 60 * 60 * 1000)
        )
        val txVerified = Transaction(
            cardId = baseCard.id,
            description = "Supermarket",
            amountMinor = 1000000L, // 10,000 INR
            transactionDate = statement.statementDate - 10000L,
            reconciliationStatus = ReconciliationStatus.VERIFIED
        )
        val payment = Payment(
            cardId = baseCard.id,
            statementId = statement.id,
            amountMinor = 0L,
            paymentDate = statement.statementDate,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val analysis = ReconciliationEngine.analyzeReconciliation(
            statement = statement,
            issuerReportedBalanceMinor = statement.statementClosingBalanceMinor,
            transactionsInCycle = listOf(txVerified),
            paymentsInCycle = listOf(payment)
        )

        // Reported 15,000 - Ledger 10,000 = Discrepancy of 5,000 INR
        assertEquals(500000L, analysis.differenceMinor)
        assertFalse(analysis.isBalanced)
    }

    @Test
    fun testCurrencyFormatter_IndianGrouping() {
        // 1,23,456.78 INR
        val formatted = CurrencyFormatter.format(12345678L, "₹", "INR")
        assertEquals("₹1,23,456.78", formatted)

        // Minor parsing
        val minor = CurrencyFormatter.parseToMinor("1,23,456.78")
        assertEquals(12345678L, minor)
    }

    @Test
    fun testSmsParser_ExtractsHdfcAndSbiAlerts() {
        val hdfcMessage = "Spent Rs. 1,450.00 on HDFC Bank Card ending 1234 at AMAZON on 18-OCT-26 14:22:10. Avl bal: Rs 45,000.00"
        val parsed = SmsParserEngine.parse(hdfcMessage)

        assertNotNull(parsed)
        assertEquals(145000L, parsed!!.amountMinor)
        assertEquals("1234", parsed.cardSuffix)
        assertTrue(parsed.merchantName.contains("AMAZON", ignoreCase = true))

        val sbiMessage = "Your SBI Card ending 5678 was used for Rs.2500.50 at SWIGGY on 18/10/26."
        val sbiParsed = SmsParserEngine.parse(sbiMessage)
        assertNotNull(sbiParsed)
        assertEquals(250050L, sbiParsed!!.amountMinor)
        assertEquals("5678", sbiParsed.cardSuffix)
        assertTrue(sbiParsed.merchantName.contains("SWIGGY", ignoreCase = true))
    }

    @Test
    fun testCardDetailsLedger_DistinguishesGrossSpendingFromNetOutstandingBalance() {
        val testCard = CreditCard(
            id = "card_au_lit",
            nickname = "AU Bank LIT",
            bankName = "AU Small Finance Bank",
            network = CardNetwork.VISA,
            creditLimitMinor = 5000000L, // 50,000.00 INR
            statementDayOfMonth = 15,
            openingBalanceMinor = 0L
        )

        // Purchase 1 & 2
        val tx1 = Transaction(
            cardId = testCard.id,
            description = "Shopping",
            amountMinor = 4014512L, // 40,145.12 INR
            transactionDate = System.currentTimeMillis() - 86400000L,
            transactionType = TransactionType.PURCHASE
        )
        val tx2 = Transaction(
            cardId = testCard.id,
            description = "Electronics",
            amountMinor = 2506908L, // 25,069.08 INR
            transactionDate = System.currentTimeMillis() - 43200000L,
            transactionType = TransactionType.PURCHASE
        )
        // Merchant Refund
        val refund = Transaction(
            cardId = testCard.id,
            description = "Return Credit",
            amountMinor = 500000L, // 5,000.00 INR
            transactionDate = System.currentTimeMillis() - 21600000L,
            transactionType = TransactionType.REFUND
        )
        // Repayment
        val payment = Payment(
            cardId = testCard.id,
            amountMinor = 2006908L, // 20,069.08 INR
            paymentDate = System.currentTimeMillis() - 10000000L,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val txs = listOf(tx1, tx2, refund)
        val payments = listOf(payment)

        // 1. Gross Spending (Gross Debits)
        val grossDebits = txs.filter { it.balanceEffectMinor > 0L }.sumOf { it.balanceEffectMinor } + testCard.openingBalanceMinor
        assertEquals(6521420L, grossDebits) // 65,214.20 INR total spent

        // 2. Repayments & Refunds
        val totalRepayments = payments.filter { it.paymentStatus == PaymentStatus.COMPLETED }.sumOf { it.amountMinor }
        val totalRefunds = txs.filter { it.balanceEffectMinor < 0L }.sumOf { -it.balanceEffectMinor }
        val totalCredits = totalRepayments + totalRefunds
        assertEquals(2506908L, totalCredits) // 25,069.08 INR repaid & refunded

        // 3. Actual Net Outstanding Balance
        val netOutstanding = (grossDebits - totalCredits).coerceAtLeast(0L)
        assertEquals(4014512L, netOutstanding) // 40,145.12 INR actual due

        // 4. Financial Calculation Engine buildCardBalanceInfo verification
        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = testCard,
            transactions = txs,
            payments = payments,
            statements = emptyList()
        )
        assertEquals(4014512L, info.estimatedCurrentBalanceMinor)
        assertEquals(985488L, info.availableCreditMinor) // 50,000 - 40,145.12 = 9,854.88 INR
        assertEquals(80.29f, info.creditUtilizationPercentage, 0.05f) // 80.3%
    }

    @Test
    fun testAdvanceCreditWithBlockedEmiPrincipal() {
        val testCard = CreditCard(
            id = "card_emi_advance",
            nickname = "ICICI Amazon Pay",
            bankName = "ICICI Bank",
            creditLimitMinor = 10000000L // ₹1,00,000.00
        )

        // Active EMI with ₹40,000 remaining principal
        val activeEmi = com.creditcardmanager.app.domain.model.CreditCardEmi(
            id = "emi_1",
            cardId = testCard.id,
            merchantOrTitle = "Laptop EMI",
            totalPrincipalMinor = 4000000L,
            tenureMonths = 6,
            annualInterestRate = 0f,
            monthlyInstallmentMinor = 666667L,
            installmentsPaid = 0,
            startDate = System.currentTimeMillis(),
            nextDueDate = System.currentTimeMillis() + (30L * 86400000L)
        )

        // Advance overpayment of ₹10,000 made against card
        val advancePayment = Payment(
            id = "pay_adv",
            cardId = testCard.id,
            amountMinor = 1000000L, // ₹10,000.00
            paymentDate = System.currentTimeMillis(),
            paymentStatus = PaymentStatus.COMPLETED
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = testCard,
            transactions = emptyList(),
            payments = listOf(advancePayment),
            statements = emptyList(),
            emis = listOf(activeEmi)
        )

        // Net blocked credit: ₹40,000 EMI principal - ₹10,000 advance credit = ₹30,000 utilized
        // Available credit: ₹1,00,000 - ₹30,000 = ₹70,000
        assertEquals(7000000L, info.availableCreditMinor)
    }

    @Test
    fun testAdvanceCreditWhenNoOtherDues_exceedsLimitByExcess() {
        val testCard = CreditCard(
            id = "card_pure_advance",
            nickname = "HDFC Regalia",
            bankName = "HDFC Bank",
            creditLimitMinor = 10000000L // ₹1,00,000.00
        )

        // Overpayment of ₹8,500 with 0 existing debt
        val payment = Payment(
            id = "pay_excess",
            cardId = testCard.id,
            amountMinor = 850000L, // ₹8,500.00
            paymentDate = System.currentTimeMillis(),
            paymentStatus = PaymentStatus.COMPLETED
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = testCard,
            transactions = emptyList(),
            payments = listOf(payment),
            statements = emptyList(),
            emis = emptyList()
        )

        assertEquals(850000L, info.advanceCreditBalanceMinor)
        assertEquals(10850000L, info.availableCreditMinor) // ₹1,08,500.00
        assertEquals(0L, info.estimatedCurrentBalanceMinor)
    }

    @Test
    fun testOpeningBalancePreservedInUnbilled_whenNoStatements() {
        val testCard = CreditCard(
            id = "card_opening_unbilled",
            nickname = "Axis Ace",
            bankName = "Axis Bank",
            creditLimitMinor = 5000000L, // ₹50,000.00
            openingBalanceMinor = 500000L // ₹5,000.00
        )

        val tx = Transaction(
            cardId = testCard.id,
            description = "Swiggy Food",
            amountMinor = 45000L, // ₹450.00
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.PURCHASE
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = testCard,
            transactions = listOf(tx),
            payments = emptyList(),
            statements = emptyList()
        )

        // Opening balance (₹5,000) + tx (₹450) = ₹5,450.00
        assertEquals(545000L, info.unbilledTransactionsMinor)
        assertEquals(545000L, info.estimatedCurrentBalanceMinor)
        assertEquals(5000000L - 545000L, info.availableCreditMinor)
    }

    @Test
    fun testLedgerEquationConsistency_whenStatementWithoutTransactionsExists() {
        val testCard = CreditCard(
            id = "card_scapia_ledger",
            nickname = "Scapia",
            bankName = "Federal Bank",
            creditLimitMinor = 20000000L // ₹2,00,000.00
        )

        // Statement of ₹25,000 imported directly from bank SMS (0 txs in database)
        val statement = Statement(
            id = "stmt_scapia_oct",
            cardId = testCard.id,
            statementDate = System.currentTimeMillis() - (5L * 86400000L),
            statementClosingBalanceMinor = 2500000L, // ₹25,000.00
            minimumAmountDueMinor = 125000L,
            paymentDueDate = System.currentTimeMillis() + (15L * 86400000L)
        )

        // Partial repayment of ₹10,000
        val payment = Payment(
            id = "pay_scapia_part",
            cardId = testCard.id,
            statementId = statement.id,
            amountMinor = 1000000L, // ₹10,000.00
            paymentDate = System.currentTimeMillis() - (2L * 86400000L),
            paymentStatus = PaymentStatus.COMPLETED
        )

        // Current cycle purchase of ₹1,200
        val unbilledTx = Transaction(
            cardId = testCard.id,
            description = "Flight Ticket",
            amountMinor = 120000L, // ₹1,200.00
            transactionDate = System.currentTimeMillis() - 3600000L,
            transactionType = TransactionType.PURCHASE
        )

        val txs = listOf(unbilledTx)
        val payments = listOf(payment)
        val statements = listOf(statement)

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = testCard,
            transactions = txs,
            payments = payments,
            statements = statements
        )

        // Billed due remaining = ₹15,000. Unbilled = ₹1,200. Total due = ₹16,200
        assertEquals(1620000L, info.estimatedCurrentBalanceMinor)
        assertEquals(1500000L, info.billedStatementBalanceMinor)
        assertEquals(120000L, info.unbilledTransactionsMinor)

        // Harmonized Ledger Equation verification:
        val standaloneStatementDebits = statements.sumOf { stmt ->
            val billedInTxs = txs.filter { it.statementId == stmt.id }.sumOf { it.balanceEffectMinor }
            (stmt.statementClosingBalanceMinor - billedInTxs).coerceAtLeast(0L)
        }
        val grossDebits = txs.filter { it.balanceEffectMinor > 0L }.sumOf { it.balanceEffectMinor } + testCard.openingBalanceMinor + standaloneStatementDebits
        val totalCredits = payments.filter { it.paymentStatus == PaymentStatus.COMPLETED }.sumOf { it.amountMinor } + txs.filter { it.balanceEffectMinor < 0L }.sumOf { -it.balanceEffectMinor }

        val netDue = info.estimatedCurrentBalanceMinor
        val totalSpentLedger = if (netDue > 0L) {
            (totalCredits + netDue).coerceAtLeast(grossDebits)
        } else {
            totalCredits.coerceAtLeast(grossDebits)
        }

        // TOTAL SPENT (₹26,200) − REPAID & REFUNDS (₹10,000) = ACTUAL DUE (₹16,200)
        assertEquals(2620000L, totalSpentLedger)
        assertEquals(1000000L, totalCredits)
        assertEquals(1620000L, totalSpentLedger - totalCredits)
        assertEquals(netDue, totalSpentLedger - totalCredits)
    }
}


