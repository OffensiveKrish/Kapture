package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.EmiType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmiAmortizationEngineTest {

    @Test
    fun testNoCostEmiLinearInstallment() {
        // Rs 60,000 for 6 months at 0%
        val principal = 6000000L // Rs 60,000.00
        val installment = EmiAmortizationEngine.calculateMonthlyInstallment(
            principalMinor = principal,
            annualRatePercent = 0f,
            tenureMonths = 6
        )
        assertEquals(1000000L, installment) // Rs 10,000.00 per month
    }

    @Test
    fun testReducingBalanceEmiCalculation() {
        // Rs 1,00,000 for 12 months at 15.0% annual reducing interest
        val principal = 10000000L // Rs 100,000.00
        val installment = EmiAmortizationEngine.calculateMonthlyInstallment(
            principalMinor = principal,
            annualRatePercent = 15.0f,
            tenureMonths = 12
        )
        // Standard formula yields approximately Rs 9,026 per month (902583 paise)
        assertTrue(installment in 902000L..903000L)
    }

    @Test
    fun testAmortizationScheduleSumMatchesPrincipal() {
        val emi = CreditCardEmi(
            cardId = "card_1",
            merchantOrTitle = "Apple Store MacBook",
            totalPrincipalMinor = 12000000L, // Rs 1,20,000
            tenureMonths = 9,
            annualInterestRate = 14.5f,
            monthlyInstallmentMinor = EmiAmortizationEngine.calculateMonthlyInstallment(12000000L, 14.5f, 9),
            startDate = System.currentTimeMillis(),
            nextDueDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
        )

        val schedule = EmiAmortizationEngine.generateAmortizationSchedule(emi)
        assertEquals(9, schedule.size)

        // Sum of all principal components must match original loan principal exactly to the paise
        val sumPrincipal = schedule.sumOf { it.principalComponentMinor }
        assertEquals(12000000L, sumPrincipal)

        // Final installment remaining principal must be 0
        assertEquals(0L, schedule.last().remainingPrincipalAfterMinor)
    }

    @Test
    fun testForeclosureCalculationAndInterestSavings() {
        val emi = CreditCardEmi(
            cardId = "card_1",
            merchantOrTitle = "Smart TV",
            totalPrincipalMinor = 5000000L, // Rs 50,000
            tenureMonths = 12,
            annualInterestRate = 16.0f,
            monthlyInstallmentMinor = EmiAmortizationEngine.calculateMonthlyInstallment(5000000L, 16.0f, 12),
            installmentsPaid = 4, // 4 months already paid
            startDate = System.currentTimeMillis(),
            nextDueDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
        )

        val quote = EmiAmortizationEngine.calculateForeclosureQuote(emi, foreclosureFeePercentage = 3.0f)
        assertTrue("Remaining principal should be positive", quote.remainingPrincipalMinor > 0L)
        assertTrue("Foreclosure fee should be positive", quote.foreclosureFeeMinor > 0L)
        assertTrue("GST on fee should be positive", quote.gstOnForeclosureFeeMinor > 0L)
        assertTrue("Should save future interest", quote.interestSavingsMinor > 0L)
        assertEquals(
            quote.remainingPrincipalMinor + quote.foreclosureFeeMinor + quote.gstOnForeclosureFeeMinor,
            quote.totalSettlementPayableMinor
        )
    }

    @Test
    fun testEmiDoesNotDoubleCountInStatementBalance() {
        val card = CreditCard(
            id = "c1",
            nickname = "Titanium",
            bankName = "HDFC Bank",
            network = CardNetwork.VISA,
            creditLimitMinor = 20000000L // 2,00,000
        )

        // Converted transaction: emiId is not null
        val convertedTx = Transaction(
            id = "tx1",
            cardId = "c1",
            description = "Laptop Purchase",
            amountMinor = 6000000L, // 60,000
            transactionDate = System.currentTimeMillis() - 10000,
            transactionType = TransactionType.PURCHASE,
            emiId = "emi_1" // Converted to EMI!
        )

        // Its direct balance effect must be 0 to prevent double-counting!
        assertEquals(0L, convertedTx.balanceEffectMinor)

        // Active EMI
        val emi = CreditCardEmi(
            id = "emi_1",
            cardId = "c1",
            originalTransactionId = "tx1",
            merchantOrTitle = "Laptop Purchase",
            totalPrincipalMinor = 6000000L,
            tenureMonths = 6,
            monthlyInstallmentMinor = 1000000L,
            startDate = System.currentTimeMillis() - 10000,
            nextDueDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
        )

        // When building CardBalanceInfo:
        val balanceInfo = FinancialCalculationEngine.buildCardBalanceInfo(
            card = card,
            transactions = listOf(convertedTx),
            payments = emptyList(),
            statements = emptyList(),
            emis = listOf(emi)
        )

        // Revolving ledger balance should NOT have the 60,000 lump sum
        assertEquals(0L, balanceInfo.estimatedCurrentBalanceMinor)

        // But available credit MUST be blocked by the remaining unbilled EMI principal
        assertEquals(20000000L - 6000000L, balanceInfo.availableCreditMinor)
        assertEquals(1, balanceInfo.activeEmiCount)
    }
}
