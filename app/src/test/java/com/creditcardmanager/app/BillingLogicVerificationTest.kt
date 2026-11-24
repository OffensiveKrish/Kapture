package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class BillingLogicVerificationTest {

    private val card = CreditCard(
        id = "test_card_1",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 208000000L, // ₹20,80,000.00
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    @Test
    fun testRule1_TotalCreditLimit() {
        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = emptyList(),
            statements = emptyList()
        )
        // L = Bank-assigned credit limit
        assertEquals(208000000L, info.creditLimitMinor)
        assertEquals(208000000L, info.availableCreditMinor)
        assertEquals(0L, info.totalUsedCreditMinor)
    }

    @Test
    fun testRule2_UnbilledSpending_NetCalculationAndAdvanceCreditTracking() {
        val stmtDate = Calendar.getInstance().apply {
            set(2026, Calendar.SEPTEMBER, 15, 20, 0, 0)
        }.timeInMillis

        // Purchases posted after statement date
        val purchase1 = Transaction(
            cardId = card.id,
            description = "Amazon Purchase",
            amountMinor = 500000L, // ₹5,000.00
            transactionDate = stmtDate + 86400000L,
            transactionType = TransactionType.PURCHASE
        )
        val purchase2 = Transaction(
            cardId = card.id,
            description = "Flipkart Electronics",
            amountMinor = 300000L, // ₹3,000.00
            transactionDate = stmtDate + (2 * 86400000L),
            transactionType = TransactionType.PURCHASE
        )
        // Refund in current cycle
        val refund = Transaction(
            cardId = card.id,
            description = "Amazon Partial Refund",
            amountMinor = 100000L, // ₹1,000.00
            transactionDate = stmtDate + (3 * 86400000L),
            transactionType = TransactionType.REFUND
        )

        // Case A: Normal unbilled spending without advance payments
        // U = Debits (5k + 3k) - Credits (1k) = 7k
        val unbilledResultA = FinancialCalculationEngine.calculateUnbilledSpendingAndCredit(
            transactions = listOf(purchase1, purchase2, refund),
            latestStatementDate = stmtDate,
            advancePaymentsMinor = 0L
        )
        assertEquals(700000L, unbilledResultA.unbilledSpendingMinor)
        assertEquals(0L, unbilledResultA.advanceCreditBalanceMinor)

        // Case B: Partial advance payment allocated to unbilled spending (₹4,000 paid)
        val unbilledResultB = FinancialCalculationEngine.calculateUnbilledSpendingAndCredit(
            transactions = listOf(purchase1, purchase2, refund),
            latestStatementDate = stmtDate,
            advancePaymentsMinor = 400000L
        )
        // U = 7k - 4k = 3k
        assertEquals(300000L, unbilledResultB.unbilledSpendingMinor)
        assertEquals(0L, unbilledResultB.advanceCreditBalanceMinor)

        // Case C: Advance payment exceeding existing dues (₹10,000 paid against ₹7,000 spending)
        // Excess (₹3,000) must be tracked as advance credit balance, NOT negative spending
        val unbilledResultC = FinancialCalculationEngine.calculateUnbilledSpendingAndCredit(
            transactions = listOf(purchase1, purchase2, refund),
            latestStatementDate = stmtDate,
            advancePaymentsMinor = 1000000L
        )
        assertEquals("Unbilled spending must never be negative", 0L, unbilledResultC.unbilledSpendingMinor)
        assertEquals("Excess advance payment is tracked as credit balance", 300000L, unbilledResultC.advanceCreditBalanceMinor)
    }

    @Test
    fun testRule3_BilledOutstanding_UnpaidStatementBalancesAndTransferOnGeneration() {
        val stmt1Date = Calendar.getInstance().apply { set(2026, Calendar.AUGUST, 15, 20, 0) }.timeInMillis
        val stmt2Date = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 15, 20, 0) }.timeInMillis

        val stmt1 = Statement(
            id = "stmt_aug",
            cardId = card.id,
            statementDate = stmt1Date,
            statementClosingBalanceMinor = 5000000L, // ₹50,000
            paymentDueDate = stmt1Date + (20L * 86400000L)
        )
        val stmt2 = Statement(
            id = "stmt_sep",
            cardId = card.id,
            statementDate = stmt2Date,
            statementClosingBalanceMinor = 7500000L, // ₹75,000
            paymentDueDate = stmt2Date + (20L * 86400000L)
        )

        // Partial payment of ₹30,000 applied to oldest statement (stmt1)
        val payment1 = Payment(
            cardId = card.id,
            statementId = stmt1.id,
            amountMinor = 3000000L,
            paymentDate = stmt1Date + 500000L,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(
            cardId = card.id,
            statements = listOf(stmt1, stmt2),
            payments = listOf(payment1)
        )

        // B = Total unpaid billed balance = (50k - 30k) + 75k = 20k + 75k = 95k
        assertEquals(9500000L, reconciliation.totalBilledOutstandingMinor)

        // Transfer on Statement Generation:
        // When statement is generated, eligible unbilled transactions move into new statement
        val unbilledTx = Transaction(
            id = "tx_swipe_unbilled",
            cardId = card.id,
            description = "Air Tickets",
            amountMinor = 2000000L,
            transactionDate = stmt2Date + 1000L,
            postingDate = stmt2Date + 1000L
        )

        val genResult = BillingCycleStatementEngine.generateStatementForCard(
            card = card,
            statementDate = stmt2Date + 86400000L,
            existingStatements = listOf(stmt1, stmt2),
            transactions = listOf(unbilledTx)
        )

        // The transaction has now been transferred to the newly generated statement
        val transferred = genResult.updatedTransactions.first()
        assertEquals(genResult.statement.id, transferred.statementId)
        assertEquals(2000000L, genResult.statement.statementClosingBalanceMinor)
    }

    @Test
    fun testRule4_OverdueStatements_IsSubsetOfBilledOutstanding() {
        val pastDueDate = System.currentTimeMillis() - (5L * 86400000L) // 5 days past due
        val futureDueDate = System.currentTimeMillis() + (10L * 86400000L) // 10 days in future

        val overdueStmt = Statement(
            id = "stmt_overdue",
            cardId = card.id,
            statementDate = pastDueDate - (20L * 86400000L),
            statementClosingBalanceMinor = 4000000L, // ₹40,000
            paymentDueDate = pastDueDate
        )
        val currentStmt = Statement(
            id = "stmt_current",
            cardId = card.id,
            statementDate = pastDueDate + 86400000L,
            statementClosingBalanceMinor = 6000000L, // ₹60,000
            paymentDueDate = futureDueDate
        )

        // Partial repayment of ₹26,000 made on overdue statement
        val payment = Payment(
            cardId = card.id,
            statementId = overdueStmt.id,
            amountMinor = 2600000L,
            paymentDate = pastDueDate - 86400000L,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = listOf(payment),
            statements = listOf(overdueStmt, currentStmt),
            currentTime = System.currentTimeMillis()
        )

        // Overdue calculation:
        // A missed due date does not make the entire card balance overdue if only part of the obligation is unpaid.
        // Overdue amount = 40,000 - 26,000 = ₹14,000
        val expectedOverdue = 1400000L
        assertEquals(expectedOverdue, info.overdueBalanceMinor)
        assertTrue(info.billingCycleInfo.isOverdue)

        // Billed Outstanding: (40k - 26k) + 60k = 14k + 60k = 74k
        val expectedBilled = 7400000L
        assertEquals(expectedBilled, info.billedStatementBalanceMinor)

        // Overdue is strictly a subset of billed outstanding (O <= B)
        assertTrue("Overdue must be <= billed outstanding", info.overdueBalanceMinor <= info.billedStatementBalanceMinor)

        // Total Outstanding / Utilized Credit T = L - A
        // MUST NOT add overdue to billed balance (no double counting!)
        // T = 74k (NOT 74k + 14k = 88k)
        assertEquals(expectedBilled, info.totalUsedCreditMinor)
        assertEquals(card.creditLimitMinor - expectedBilled, info.availableCreditMinor)
        assertEquals(card.creditLimitMinor, info.availableCreditMinor + info.totalUsedCreditMinor)
    }

    @Test
    fun testRule5_TotalOutstanding_CalculatedStrictlyFromCreditLimitMinusAvailableCredit() {
        val stmtDate = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 15, 20, 0) }.timeInMillis
        val stmt = Statement(
            id = "stmt_latest",
            cardId = card.id,
            statementDate = stmtDate,
            statementClosingBalanceMinor = 19931694L, // ₹1,99,316.94 (matches user screenshot)
            paymentDueDate = stmtDate + (20L * 86400000L)
        )

        val unbilledTx = Transaction(
            cardId = card.id,
            description = "Current Cycle Grocery",
            amountMinor = 7567796L, // ₹75,677.96 (matches user screenshot)
            transactionDate = stmtDate + 86400000L,
            postingDate = stmtDate + 86400000L,
            transactionType = TransactionType.PURCHASE
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = listOf(unbilledTx),
            payments = emptyList(),
            statements = listOf(stmt)
        )

        // B = ₹1,99,316.94
        assertEquals(19931694L, info.billedStatementBalanceMinor)
        // U = ₹75,677.96
        assertEquals(7567796L, info.unbilledTransactionsMinor)

        // Total Utilized: B + U = 1,99,316.94 + 75,677.96 = ₹2,74,994.90
        val expectedTotalUsed = 27499490L
        // Available: L - T = 20,80,000.00 - 2,74,994.90 = ₹18,05,005.10
        val expectedAvailable = 180500510L

        assertEquals(expectedAvailable, info.availableCreditMinor)
        // T = L - A identity holds identically
        assertEquals(expectedTotalUsed, info.totalUsedCreditMinor)
        assertEquals(card.creditLimitMinor - info.availableCreditMinor, info.totalUsedCreditMinor)

        // Utilization: (2,74,994.90 / 20,80,000.00) * 100 = 13.2209% -> 13.2%
        assertEquals(13.22f, info.creditUtilizationPercentage, 0.05f)
    }

    @Test
    fun testRule6_FullRepayment_DoesNotAutomaticallyEraseCurrentCycleSpending() {
        val stmtDate = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 15, 20, 0) }.timeInMillis
        val stmt = Statement(
            id = "stmt_to_repay",
            cardId = card.id,
            statementDate = stmtDate,
            statementClosingBalanceMinor = 19931694L, // ₹1,99,316.94
            paymentDueDate = stmtDate + (20L * 86400000L)
        )

        val unbilledTx = Transaction(
            cardId = card.id,
            description = "Weekend Outing",
            amountMinor = 7567796L, // ₹75,677.96
            transactionDate = stmtDate + 86400000L,
            postingDate = stmtDate + 86400000L,
            transactionType = TransactionType.PURCHASE
        )

        // User makes full repayment of the billed statement
        val fullRepayment = Payment(
            cardId = card.id,
            statementId = stmt.id,
            amountMinor = 19931694L,
            paymentDate = stmtDate + 500000L,
            paymentStatus = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.UPI
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = listOf(unbilledTx),
            payments = listOf(fullRepayment),
            statements = listOf(stmt)
        )

        // Billed balance is reduced to 0
        assertEquals(0L, info.billedStatementBalanceMinor)
        assertEquals(0L, info.remainingStatementPayableMinor)

        // Current cycle spending is PRESERVED (NOT erased!)
        assertEquals(7567796L, info.unbilledTransactionsMinor)

        // Total Outstanding T = L - A = ₹75,677.96
        assertEquals(7567796L, info.totalUsedCreditMinor)
        assertEquals(card.creditLimitMinor - 7567796L, info.availableCreditMinor)
        assertEquals(card.creditLimitMinor, info.availableCreditMinor + info.totalUsedCreditMinor)
    }

    @Test
    fun testRule7_AdvancePayment_ExcessIncreasesAvailableCredit() {
        val limit = 10000000L // ₹1,00,000.00
        val simpleCard = card.copy(creditLimitMinor = limit)

        val stmtDate = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 15, 12, 0, 0) }.timeInMillis

        // Statement due: ₹10,000. Unbilled spending: ₹5,000. Total due: ₹15,000
        val stmt = Statement(
            id = "stmt_small",
            cardId = simpleCard.id,
            statementDate = stmtDate,
            statementClosingBalanceMinor = 1000000L,
            paymentDueDate = stmtDate + (20L * 86400000L)
        )
        val unbilledTx = Transaction(
            cardId = simpleCard.id,
            description = "Book",
            amountMinor = 500000L,
            transactionDate = stmtDate + 86400000L,
            postingDate = stmtDate + 86400000L
        )

        // User makes advance payment of ₹25,000 (exceeds total dues of ₹15,000 by ₹10,000)
        val advancePayment = Payment(
            cardId = simpleCard.id,
            statementId = null, // General payment allocated to card
            amountMinor = 2500000L,
            paymentDate = stmtDate + (2 * 86400000L),
            paymentStatus = PaymentStatus.COMPLETED
        )

        val info = FinancialCalculationEngine.buildCardBalanceInfo(
            card = simpleCard,
            transactions = listOf(unbilledTx),
            payments = listOf(advancePayment),
            statements = listOf(stmt)
        )

        // Dues are completely wiped out
        assertEquals(0L, info.billedStatementBalanceMinor)
        assertEquals(0L, info.unbilledTransactionsMinor)

        // Excess ₹10,000 is tracked as advance credit balance
        assertEquals(1000000L, info.advanceCreditBalanceMinor)

        // Available credit increases by the advance credit: 100,000 + 10,000 = ₹1,10,000
        assertEquals(11000000L, info.availableCreditMinor)

        // Total credit utilized is 0 (cardholder has an advance surplus)
        assertEquals(0L, info.totalUsedCreditMinor)
        assertEquals(0f, info.creditUtilizationPercentage, 0f)
    }

    @Test
    fun testRule8_PortfolioSummary_MatchesScreenshotExactly() {
        // Build card with exact values from user's dashboard screenshot:
        // L = ₹20,80,000.00
        // B = ₹1,99,316.94
        // U = ₹75,677.96
        // O = ₹14,000.00 (subset of B)
        // A = ₹18,05,005.10
        // T = ₹2,74,994.90 (L - A)
        val pastDue = System.currentTimeMillis() - 86400000L
        val overdueStmt = Statement(
            id = "stmt_od",
            cardId = card.id,
            statementDate = pastDue - (20L * 86400000L),
            statementClosingBalanceMinor = 1400000L, // ₹14,000 overdue
            paymentDueDate = pastDue
        )
        val currentStmt = Statement(
            id = "stmt_curr",
            cardId = card.id,
            statementDate = pastDue + 1000L,
            statementClosingBalanceMinor = 18531694L, // ₹1,85,316.94 (Total B = 14k + 1,85,316.94 = 1,99,316.94)
            paymentDueDate = System.currentTimeMillis() + (15L * 86400000L)
        )
        val unbilledTx = Transaction(
            cardId = card.id,
            description = "Shopping",
            amountMinor = 7567796L, // ₹75,677.96
            transactionDate = System.currentTimeMillis(),
            postingDate = System.currentTimeMillis()
        )

        val cardInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = listOf(unbilledTx),
            payments = emptyList(),
            statements = listOf(overdueStmt, currentStmt)
        )

        val portfolio = FinancialCalculationEngine.buildPortfolioSummary(listOf(cardInfo))

        // Total Credit Limit: ₹20,80,000.00
        assertEquals(208000000L, portfolio.totalCreditLimitMinor)
        // Billed Outstanding: ₹1,99,316.94
        assertEquals(19931694L, portfolio.totalBilledStatementBalanceMinor)
        // Unbilled Spending: ₹75,677.96
        assertEquals(7567796L, portfolio.totalUnbilledTransactionsMinor)
        // Overdue Balance: ₹14,000.00
        assertEquals(1400000L, portfolio.overdueStatementBalanceMinor)
        // Available Credit Limit: ₹18,05,005.10
        assertEquals(180500510L, portfolio.totalAvailableCreditMinor)
        // Total Outstanding / Used Credit: T = L - A = ₹2,74,994.90
        assertEquals(27499490L, portfolio.totalEstimatedOutstandingMinor)
        // Exact mathematical identity
        assertEquals(portfolio.totalCreditLimitMinor - portfolio.totalAvailableCreditMinor, portfolio.totalEstimatedOutstandingMinor)
        // Credit Utilization: 13.2%
        assertEquals(13.22f, portfolio.overallCreditUtilization, 0.05f)
    }

    @Test
    fun testRule9_StatementBillingPosition_OverdueAndCurrentMonthRepayments() {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = now }

        // Payment made earlier this month (within the same calendar month)
        val thisMonthCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
        }
        val thisMonthPayment = Payment(
            id = "pay_this_month",
            cardId = card.id,
            amountMinor = 2500000L, // ₹25,000.00
            paymentDate = thisMonthCal.timeInMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        // Payment made 2 months ago (previous month)
        val pastMonthCal = (cal.clone() as Calendar).apply {
            add(Calendar.MONTH, -2)
        }
        val pastMonthPayment = Payment(
            id = "pay_past_month",
            cardId = card.id,
            amountMinor = 5000000L, // ₹50,000.00
            paymentDate = pastMonthCal.timeInMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val cardInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = listOf(thisMonthPayment, pastMonthPayment),
            statements = emptyList(),
            currentTime = now
        )

        val portfolio = FinancialCalculationEngine.buildPortfolioSummary(listOf(cardInfo))

        // All-time lifetime completed payments: ₹75,000.00
        assertEquals(7500000L, portfolio.totalPaymentsCompletedMinor)

        // Current Month Repayments: strictly ₹25,000.00 (excludes past month payments)
        assertEquals(2500000L, portfolio.currentMonthPaymentsCompletedMinor)
    }

    @Test
    fun testRule10_UpcomingDueDateResolutionWhenPastCycleElapsed() {
        // Card with statement day 25 and 20 days after statement
        val testCard = CreditCard(
            id = "card_cycle_rollover",
            nickname = "ICICI Coral",
            bankName = "ICICI Bank",
            creditLimitMinor = 10000000L,
            statementDayOfMonth = 25,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        )

        // Reference time: Oct 19, 2026
        // Current statement day from ref perspective is Sept 25, 2026.
        // Due date for Sept 25 was Oct 15, 2026 (which has already elapsed).
        val nowCal = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }
        val now = nowCal.timeInMillis

        val currentStmtDate = BillingCycleEngine.calculateCurrentStatementDate(testCard, now)
        var dueDate = BillingCycleEngine.calculatePaymentDueDate(testCard, currentStmtDate)

        assertTrue("Past cycle due date is in the past relative to Oct 19", dueDate < now)

        // With fix: Advance to upcoming statement cycle
        if (dueDate < now) {
            val nextStmtDate = BillingCycleEngine.calculateNextStatementDate(testCard, currentStmtDate)
            dueDate = BillingCycleEngine.calculatePaymentDueDate(testCard, nextStmtDate)
        }

        assertTrue("Targeted due date is in the future for active reminders", dueDate > now)
        val targetCal = Calendar.getInstance().apply { timeInMillis = dueDate }
        assertEquals(Calendar.NOVEMBER, targetCal.get(Calendar.MONTH))
        assertEquals(14, targetCal.get(Calendar.DAY_OF_MONTH)) // Oct 25 + 20 days = Nov 14
    }

    @Test
    fun testGraceDaysRuleMatchesUpcomingCycleWhenNoUnpaidDues() {
        // Setup card matching user scenario: Statement on 28th, 20 Grace Days After Statement
        val card = CreditCard(
            id = "test_card_stmt28",
            nickname = "Test Card",
            bankName = "HDFC Bank",
            creditLimitMinor = 10000000L,
            statementDayOfMonth = 28,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        )

        // Reference date: Oct 19, 2026 (9 days before Oct 28 statement)
        val oct19 = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }.timeInMillis

        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = emptyList(),
            statements = emptyList(),
            currentTime = oct19
        )

        val cycle = balanceInfo.billingCycleInfo

        // 1. Next statement must be Oct 28, 2026
        val nextStmtCal = Calendar.getInstance().apply { timeInMillis = cycle.nextStatementDate }
        assertEquals(2026, nextStmtCal.get(Calendar.YEAR))
        assertEquals(Calendar.OCTOBER, nextStmtCal.get(Calendar.MONTH))
        assertEquals(28, nextStmtCal.get(Calendar.DAY_OF_MONTH))

        // 2. Next payment due date must be Nov 17, 2026 (Oct 28 + 20 days = Nov 17)
        val nextDueCal = Calendar.getInstance().apply { timeInMillis = cycle.nextPaymentDueDate }
        assertEquals(2026, nextDueCal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, nextDueCal.get(Calendar.MONTH))
        assertEquals(17, nextDueCal.get(Calendar.DAY_OF_MONTH))

        // 3. Since there are no unpaid/overdue statements, the active payment due date for the card matches nextPaymentDueDate (Nov 17), NOT a past date
        val effectiveDueDate = if (cycle.isOverdue || cycle.remainingStatementPayableMinor > 0L) {
            cycle.paymentDueDate
        } else {
            cycle.nextPaymentDueDate
        }
        val effCal = Calendar.getInstance().apply { timeInMillis = effectiveDueDate }
        assertEquals(2026, effCal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, effCal.get(Calendar.MONTH))
        assertEquals(17, effCal.get(Calendar.DAY_OF_MONTH))
        assertTrue("Effective due date must be in the future relative to Oct 19", effectiveDueDate > oct19)
    }

    @Test
    fun testRblCardScenarioDiagnostic() {
        val card = CreditCard(
            id = "card_rbl_2753",
            nickname = "RBL Bank Shoprite",
            bankName = "RBL Bank",
            creditLimitMinor = 10000000L,
            statementDayOfMonth = 13,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        )
        val stmt = Statement(
            id = "stmt_3915_35",
            cardId = "card_rbl_2753",
            statementDate = 1781424897778, // June 14, 2026
            statementClosingBalanceMinor = 49900,
            minimumAmountDueMinor = 2495,
            paymentDueDate = 1783152897778, // July 4, 2026
            isSettled = false,
            isReconciled = true,
            notes = "Statement generated alert",
            createdAt = 1781424897778,
            updatedAt = 1781424897778
        )
        val oct19 = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 19, 12, 0, 0) }.timeInMillis
        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = emptyList(),
            payments = emptyList(),
            statements = listOf(stmt),
            currentTime = oct19
        )
        val cycle = balanceInfo.billingCycleInfo
        // 1. Next statement date is Nov 13, 2026
        val nextStmtCal = Calendar.getInstance().apply { timeInMillis = cycle.nextStatementDate }
        assertEquals(2026, nextStmtCal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, nextStmtCal.get(Calendar.MONTH))
        assertEquals(13, nextStmtCal.get(Calendar.DAY_OF_MONTH))

        // 2. Next payment due date is Dec 3, 2026 (Nov 13 + 20 days = Dec 3)
        val nextDueCal = Calendar.getInstance().apply { timeInMillis = cycle.nextPaymentDueDate }
        assertEquals(2026, nextDueCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, nextDueCal.get(Calendar.MONTH))
        assertEquals(3, nextDueCal.get(Calendar.DAY_OF_MONTH))
    }
}


