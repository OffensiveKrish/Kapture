package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialMaintenanceEngineTest {

    private val testCard = CreditCard(
        id = "card-test-1",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 50000000L, // 5 Lakhs
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20,
        colorHex = "#004C8F"
    )

    @Test
    fun testCategorizeUncategorisedOnlyProcessesUnassignedTransactions() {
        val now = System.currentTimeMillis()
        val tx1 = Transaction(
            id = "tx-1",
            cardId = testCard.id,
            description = "Swiggy Food Order",
            merchantName = "Swiggy",
            amountMinor = 45000L,
            transactionDate = now,
            categoryId = "uncategorized"
        )
        val tx2 = Transaction(
            id = "tx-2",
            cardId = testCard.id,
            description = "Book Purchase",
            merchantName = "Amazon",
            amountMinor = 120000L,
            transactionDate = now,
            categoryId = "cat_education" // Already valid custom category
        )

        val result = FinancialMaintenanceEngine.categorizeUncategorised(
            periodStartMs = now - 100000L,
            transactions = listOf(tx1, tx2),
            categories = Category.DEFAULT_CATEGORIES
        )

        assertTrue(result.isSuccess)
        assertEquals(1, result.recordsModified)
        assertEquals("cat_food", result.updatedTransactions.first().categoryId)
        assertEquals("tx-1", result.updatedTransactions.first().id)
    }

    @Test
    fun testSmartRecategorizationStrictlyPreservesManualUserCorrections() {
        val now = System.currentTimeMillis()
        // tx1: auto-detected from SMS
        val tx1 = Transaction(
            id = "tx-auto",
            cardId = testCard.id,
            description = "Swiggy Order",
            merchantName = "Swiggy",
            amountMinor = 45000L,
            transactionDate = now,
            categoryId = "cat_shopping", // wrong auto default
            notes = "Auto-detected from SMS Alert"
        )
        // tx2: manually chosen by user to be Travel, even though merchant is Swiggy (e.g. airport lounge meal)
        val tx2 = Transaction(
            id = "tx-manual",
            cardId = testCard.id,
            description = "Airport Meal",
            merchantName = "Swiggy",
            amountMinor = 65000L,
            transactionDate = now,
            categoryId = "cat_travel", // User deliberately assigned
            notes = "User assigned manual tag"
        )

        val result = FinancialMaintenanceEngine.smartRecategorize(
            periodStartMs = now - 100000L,
            transactions = listOf(tx1, tx2),
            categories = Category.DEFAULT_CATEGORIES
        )

        assertTrue(result.isSuccess)
        assertEquals("Only auto-detected tx must be modified", 1, result.recordsModified)
        assertEquals("tx-auto", result.updatedTransactions.first().id)
        assertEquals("cat_food", result.updatedTransactions.first().categoryId)
    }

    @Test
    fun testRecategorizeEverythingUpdatesAllEligibleInPeriod() {
        val now = System.currentTimeMillis()
        val tx1 = Transaction(
            id = "tx-1",
            cardId = testCard.id,
            description = "Zepto Groceries",
            merchantName = "Zepto",
            amountMinor = 50000L,
            transactionDate = now,
            categoryId = "cat_other"
        )
        val tx2 = Transaction(
            id = "tx-2",
            cardId = testCard.id,
            description = "Ola Ride",
            merchantName = "Ola",
            amountMinor = 35000L,
            transactionDate = now,
            categoryId = "cat_shopping"
        )

        val result = FinancialMaintenanceEngine.recategorizeEverything(
            periodStartMs = now - 100000L,
            transactions = listOf(tx1, tx2)
        )

        assertTrue(result.isSuccess)
        assertEquals(2, result.recordsModified)
        val zepto = result.updatedTransactions.first { it.id == "tx-1" }
        val ola = result.updatedTransactions.first { it.id == "tx-2" }
        assertEquals("cat_groceries", zepto.categoryId)
        assertEquals("cat_travel", ola.categoryId)
    }

    @Test
    fun testReconcileStatementsIdentifiesDiscrepanciesWithoutModifyingStatements() {
        val now = System.currentTimeMillis()
        val stmt = Statement(
            id = "stmt-1",
            cardId = testCard.id,
            statementDate = now,
            statementClosingBalanceMinor = 1000000L, // Rs. 10,000 recorded
            minimumAmountDueMinor = 100000L,
            paymentDueDate = now + (20L * 24 * 3600 * 1000),
            isSettled = false
        )
        // Only Rs. 7,000 linked -> discrepancy of Rs. 3,000
        val tx = Transaction(
            id = "tx-1",
            cardId = testCard.id,
            description = "Electronics Store",
            amountMinor = 700000L,
            transactionDate = now - 86400000L,
            statementId = "stmt-1"
        )

        val result = FinancialMaintenanceEngine.reconcileStatements(
            periodStartMs = now - 2000000L,
            cards = listOf(testCard),
            statements = listOf(stmt),
            transactions = listOf(tx)
        )

        assertFalse("Should report discrepancy", result.isSuccess)
        assertEquals(1, result.discrepanciesFound)
        assertEquals(1, result.statementDiscrepancies.size)
        assertEquals(300000L, result.statementDiscrepancies.first().discrepancyMinor)
        assertEquals(0, result.recordsModified) // Does NOT mutate records silently
    }

    @Test
    fun testDetectDuplicatesIdentifiesSuspectedPairsWithoutDeleting() {
        val now = System.currentTimeMillis()
        val txA = Transaction(
            id = "tx-orig",
            cardId = testCard.id,
            description = "Netflix Monthly",
            merchantName = "Netflix",
            amountMinor = 64900L,
            transactionDate = now
        )
        val txB = Transaction(
            id = "tx-dup",
            cardId = testCard.id,
            description = "Netflix.com Charge",
            merchantName = "Netflix",
            amountMinor = 64900L,
            transactionDate = now + 120000L // 2 mins later
        )

        val result = FinancialMaintenanceEngine.detectDuplicates(
            periodStartMs = now - 1000000L,
            transactions = listOf(txA, txB)
        )

        assertTrue(result.isSuccess)
        assertEquals(1, result.discrepanciesFound)
        assertEquals(1, result.detectedDuplicates.size)
        assertEquals("tx-orig", result.detectedDuplicates.first().originalTxId)
        assertEquals("tx-dup", result.detectedDuplicates.first().duplicateTxId)
        assertEquals(0, result.recordsModified) // Does NOT auto-delete
    }

    @Test
    fun testValidateEmiRecordsVerifiesStandardAmortizationFormula() {
        val now = System.currentTimeMillis()
        val validEmi = CreditCardEmi(
            id = "emi-1",
            cardId = testCard.id,
            merchantOrTitle = "Apple iPhone",
            totalPrincipalMinor = 6000000L, // 60,000 Rs
            tenureMonths = 6,
            annualInterestRate = 14.0f,
            processingFeeMinor = 19900L,
            processingFeeGstMinor = 3582L,
            monthlyInstallmentMinor = com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine.calculateMonthlyInstallment(6000000L, 14.0f, 6),
            totalInterestMinor = 248400L,
            totalGstMinor = 44712L,
            installmentsPaid = 2,
            startDate = now - (60L * 24 * 3600 * 1000),
            nextDueDate = now + (30L * 24 * 3600 * 1000),
            status = EmiStatus.ACTIVE,
            emiType = EmiType.POST_PURCHASE_CONVERSION,
            notes = "iPhone 15 conversion"
        )

        val result = FinancialMaintenanceEngine.validateEmiRecords(
            emis = listOf(validEmi),
            transactions = emptyList()
        )

        assertTrue(result.isSuccess)
        assertEquals(0, result.discrepanciesFound)
        assertEquals(0, result.emiValidationIssues.size)
    }
}
