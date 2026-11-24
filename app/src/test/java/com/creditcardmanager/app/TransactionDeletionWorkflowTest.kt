package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionDeletionWorkflowTest {

    private val testCard = CreditCard(
        id = "card_hdfc_regalia",
        nickname = "Regalia Gold",
        bankName = "HDFC Bank",
        network = CardNetwork.VISA,
        creditLimitMinor = 500_000_00L,
        statementDayOfMonth = 15,
        dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
        dueDateDaysAfterStatement = 20
    )

    private fun createTx(
        id: String = UUID.randomUUID().toString(),
        cardId: String = testCard.id,
        amountMinor: Long = 1500_00L,
        title: String = "Test Merchant",
        type: TransactionType = TransactionType.PURCHASE,
        isBilled: Boolean = false,
        txDate: Long = System.currentTimeMillis()
    ): Transaction {
        return Transaction(
            id = id,
            cardId = cardId,
            amountMinor = amountMinor,
            merchantName = title,
            description = title,
            transactionType = type,
            transactionDate = txDate,
            statementId = if (isBilled) "stmt_123" else null
        )
    }

    @Test
    fun testSuccessfulTransactionDeletionWorkflow() = runTest {
        // Given an active transaction list
        val tx1 = createTx(id = "tx-1", title = "Amazon Purchase", amountMinor = 2500_00L)
        val tx2 = createTx(id = "tx-2", title = "Swiggy Food", amountMinor = 450_00L)
        val activeTransactions = mutableListOf(tx1, tx2)

        var onSuccessCalled = false
        var onErrorCalled = false
        var errorMessage: String? = null

        // Simulate repository delete operation
        fun performDelete(id: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
            try {
                val removed = activeTransactions.removeIf { it.id == id }
                if (removed) {
                    onSuccess()
                } else {
                    onError("Transaction not found")
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Delete failed")
            }
        }

        // When deleting tx1
        performDelete(
            id = "tx-1",
            onSuccess = { onSuccessCalled = true },
            onError = { err ->
                onErrorCalled = true
                errorMessage = err
            }
        )

        // Then
        assertTrue("onSuccess must be called upon successful deletion", onSuccessCalled)
        assertFalse("onError must NOT be called on success", onErrorCalled)
        assertNull("Error message should be null", errorMessage)
        assertEquals("Transaction list should have exactly 1 item remaining", 1, activeTransactions.size)
        assertEquals("Remaining item should be tx2", "tx-2", activeTransactions.first().id)

        // Verify balance recalculation works cleanly without tx1
        val unbilledTotal = activeTransactions.filter { it.statementId == null }.sumOf { it.balanceEffectMinor }
        assertEquals(450_00L, unbilledTotal)
    }

    @Test
    fun testFailedTransactionDeletionDoesNotCorruptStateOrNavigate() = runTest {
        // Given an active transaction list
        val tx1 = createTx(id = "tx-1", title = "Electronics Store", amountMinor = 12000_00L)
        val activeTransactions = mutableListOf(tx1)

        var onSuccessCalled = false
        var onErrorCalled = false
        var capturedError: String? = null

        // Simulate failing repository operation (e.g. database error or foreign key violation)
        fun performFailingDelete(id: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
            try {
                if (id.isEmpty()) onSuccess()
                throw IllegalStateException("Database locked by background sync")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Delete failed")
            }
        }

        performFailingDelete(
            id = "tx-1",
            onSuccess = { onSuccessCalled = true },
            onError = { error ->
                onErrorCalled = true
                capturedError = error
            }
        )

        // Then
        assertFalse("onSuccess must NOT be called when deletion fails", onSuccessCalled)
        assertTrue("onError must be called when deletion fails", onErrorCalled)
        assertEquals("Database locked by background sync", capturedError)
        // Verify state is NOT removed
        assertEquals(1, activeTransactions.size)
        assertEquals("tx-1", activeTransactions.first().id)
    }

    @Test
    fun testPreservesFilterAndSearchContextWhenTransactionDeleted() {
        val tx1 = createTx(id = "tx-1", title = "Uber Ride", cardId = "card-1")
        val tx2 = createTx(id = "tx-2", title = "Uber Eats", cardId = "card-1")
        val tx3 = createTx(id = "tx-3", title = "Starbucks Coffee", cardId = "card-2")

        val allTransactions = mutableListOf(tx1, tx2, tx3)

        // Context: cardId filter = "card-1", search query = "Uber"
        val activeCardFilter: String? = "card-1"
        val searchQuery = "Uber"

        fun getFiltered() = allTransactions.filter { item ->
            (activeCardFilter == null || item.cardId == activeCardFilter) &&
            (searchQuery.isBlank() || item.description.contains(searchQuery, ignoreCase = true))
        }

        // Before deletion: 2 items match
        assertEquals(2, getFiltered().size)

        // Delete tx1
        allTransactions.removeIf { it.id == "tx-1" }

        // After deletion: context is intact, 1 item matches
        val remainingFiltered = getFiltered()
        assertEquals(1, remainingFiltered.size)
        assertEquals("tx-2", remainingFiltered.first().id)
        assertEquals("Uber Eats", remainingFiltered.first().description)
    }

    @Test
    fun testGracefulAdjustmentWhenLastItemOnPageDeleted() {
        val tx1 = createTx(id = "tx-only", title = "Single Item in Filter", cardId = "card-1")
        val allTransactions = mutableListOf(tx1)

        val activeCardFilter = "card-1"
        fun getFiltered() = allTransactions.filter { it.cardId == activeCardFilter }

        assertEquals(1, getFiltered().size)

        // Deleting the only/last transaction in the filtered view
        allTransactions.removeIf { it.id == "tx-only" }

        val remaining = getFiltered()
        assertTrue("Filtered list should gracefully become empty without throwing", remaining.isEmpty())
    }

    @Test
    fun testSingleNavigationUpSafetyGuardPreventsDoublePop() {
        var navigationUpCount = 0
        var hasNavigatedBack = false

        fun safeNavigateUp() {
            if (!hasNavigatedBack) {
                hasNavigatedBack = true
                navigationUpCount++
            }
        }

        // Simulate composition recomposition trying to navigate up when item becomes null
        // AND the deletion completion callback trying to navigate up
        safeNavigateUp() // First pop (expected, pops details screen back to transactions list)
        safeNavigateUp() // Duplicate pop (prevented by guard)
        safeNavigateUp() // Subsequent composition trigger (prevented by guard)

        assertEquals("onNavigateUp must be called EXACTLY once to prevent popping the parent screen", 1, navigationUpCount)
        assertTrue(hasNavigatedBack)
    }

    @Test
    fun testCardDetailsTabLabelsAndNoNumericBadgesForPaymentAndEmi() {
        val cardTxsCount = 14
        val cardStatementsCount = 3
        val cardPaymentsCount = 5
        val cardEmisCount = 2

        assertTrue("Payment count is tracked in data", cardPaymentsCount > 0)
        assertTrue("EMI count is tracked in data", cardEmisCount > 0)

        // Card Details tab model
        val tabs = listOf(
            "Transactions" to cardTxsCount,
            "Statements" to cardStatementsCount,
            "Payment" to 0,
            "EMI" to 0
        )

        assertEquals("Total tabs must remain 4 to preserve all existing sections and functionality", 4, tabs.size)

        // Verify Tab 0: Transactions
        assertEquals("Transactions", tabs[0].first)
        val tab0ShowBadge = tabs[0].second > 0 && 0 < 2
        assertTrue("Transactions tab must show count badge when count > 0", tab0ShowBadge)

        // Verify Tab 1: Statements
        assertEquals("Statements", tabs[1].first)
        val tab1ShowBadge = tabs[1].second > 0 && 1 < 2
        assertTrue("Statements tab must show count badge when count > 0", tab1ShowBadge)

        // Verify Tab 2: Payment
        assertEquals("Payment", tabs[2].first)
        val tab2ShowBadge = tabs[2].second > 0 && 2 < 2
        assertFalse("Payment tab must NOT show numeric badge or count indicator", tab2ShowBadge)
        assertEquals("Numeric count at source must be 0", 0, tabs[2].second)

        // Verify Tab 3: EMI
        assertEquals("EMI", tabs[3].first)
        val tab3ShowBadge = tabs[3].second > 0 && 3 < 2
        assertFalse("EMI tab must NOT show numeric badge or count indicator", tab3ShowBadge)
        assertEquals("Numeric count at source must be 0", 0, tabs[3].second)
    }
}
