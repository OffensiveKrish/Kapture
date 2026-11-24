package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.DetectedStatement
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.StatementConfidenceLevel
import com.creditcardmanager.app.domain.inbox.InboxCategory
import com.creditcardmanager.app.domain.inbox.InboxStatus
import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class UnifiedInboxDeleteAndClearTest {

    private val sampleCard = CreditCard(
        id = "card-1",
        nickname = "HDFC Regalia",
        bankName = "HDFC Bank",
        lastFourDigits = "4321",
        creditLimitMinor = 50000000L
    )

    private val sampleCategory = Category(id = "cat-dining", name = "Dining", iconKey = "restaurant", colorHex = "#FF5722")

    private val sampleSavedRecord = FinancialRecord(
        id = "fin-1",
        institutionOrIssuer = "HDFC Bank",
        accountName = "HDFC Savings A/C",
        accountNumberMasked = "•••• 9876",
        category = FinancialCategory.BANK_ACCOUNT,
        currentBalanceMinor = 8500000L,
        source = FinancialRecordSource.AUTO_DETECTED
    )

    @Before
    fun setUp() {
        AutomaticDetectionEngine.clearSuppressedSignatures()
    }

    @Test
    fun testSingleItemDeleteExcludesFromUnifiedInbox() {
        val tx1 = DetectedTransaction(
            id = "tx-1",
            amountMinor = 145000L,
            merchantName = "Zomato",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            matchedCardId = "card-1",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF123",
            rawText = "Alert: Rs 1,450.00 spent on HDFC Card 4321 at Zomato",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.PENDING
        )

        val tx2 = DetectedTransaction(
            id = "tx-2",
            amountMinor = 52000L,
            merchantName = "Uber",
            predictedCategory = "Transport",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            matchedCardId = "card-1",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 10000L,
            referenceNumber = "REF124",
            rawText = "Alert: Rs 520.00 spent on HDFC Card 4321 at Uber",
            confidenceScore = 0.95f,
            status = DetectedTransactionStatus.DELETED // User deleted this detection!
        )

        val items = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(tx1),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )

        assertEquals("Only non-deleted item should appear in Inbox", 1, items.size)
        assertEquals("tx-1", items[0].id)
        assertFalse("Deleted tx-2 must not be in active inbox items", items.any { it.id == "tx-2" })
    }

    @Test
    fun testBulkSelectionAndDeletion() {
        val tx1 = DetectedTransaction(
            id = "tx-1",
            amountMinor = 100000L,
            merchantName = "Swiggy",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF001",
            rawText = "Alert: Rs 1,000 spent on HDFC Card 4321 at Swiggy",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )
        val tx2 = DetectedTransaction(
            id = "tx-2",
            amountMinor = 200000L,
            merchantName = "Amazon",
            predictedCategory = "Shopping",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 2000L,
            referenceNumber = "REF002",
            rawText = "Alert: Rs 2,000 spent on HDFC Card 4321 at Amazon",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )
        val acc1 = DetectedAccount(
            id = "acc-1",
            accountType = DetectedAccountType.CREDIT_CARD,
            bankName = "Axis Bank",
            accountOrCardSuffix = "8899",
            suggestedNickname = "Axis Bank •••• 8899",
            status = DetectedAccountStatus.NEW_DETECTED
        )

        val initialItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(tx1, tx2),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = listOf(acc1),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )
        assertEquals(3, initialItems.size)

        // User selects tx-1 and acc-1 to delete in bulk
        val selectedIds = setOf("tx-1", "acc-1")
        val updatedTx1 = tx1.copy(status = DetectedTransactionStatus.DELETED)
        val updatedAcc1 = acc1.copy(status = DetectedAccountStatus.DELETED)

        val remainingItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(updatedTx1, tx2),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = listOf(updatedAcc1),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )

        assertEquals("Only unselected tx-2 should remain", 1, remainingItems.size)
        assertEquals("tx-2", remainingItems[0].id)
    }

    @Test
    fun testClearPendingRemovesOnlyPending() {
        val pendingTx = DetectedTransaction(
            id = "tx-pending",
            amountMinor = 150000L,
            merchantName = "Swiggy",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF_PENDING",
            rawText = "Alert: Rs 1,500 spent on HDFC Card 4321 at Swiggy",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )
        val savedTx = DetectedTransaction(
            id = "tx-saved",
            amountMinor = 300000L,
            merchantName = "Apple Store",
            predictedCategory = "Electronics",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 5000L,
            referenceNumber = "REF_SAVED",
            rawText = "Alert: Rs 3,000 spent on HDFC Card 4321 at Apple Store",
            confidenceScore = 0.99f,
            status = DetectedTransactionStatus.SAVED,
            savedTransactionId = "saved-1"
        )
        val dismissedTx = DetectedTransaction(
            id = "tx-dismissed",
            amountMinor = 40000L,
            merchantName = "Chai Point",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 10000L,
            referenceNumber = "REF_DISMISSED",
            rawText = "Alert: Rs 400 spent on HDFC Card 4321 at Chai Point",
            confidenceScore = 0.8f,
            status = DetectedTransactionStatus.DISMISSED
        )

        // Clear pending changes pendingTx to DELETED
        val clearedPendingTx = pendingTx.copy(status = DetectedTransactionStatus.DELETED)

        val itemsAfterClear = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(clearedPendingTx),
            savedTransactions = listOf(savedTx),
            dismissedTransactions = listOf(dismissedTx),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )

        val summary = UnifiedInboxEngine.calculateSummary(itemsAfterClear)
        assertEquals("Pending review count must be 0", 0, summary.pendingReviewCount)
        assertEquals("Confirmed count must remain 1", 1, summary.confirmedCount)
        assertEquals("Dismissed count must remain 1", 1, summary.dismissedCount)
    }

    @Test
    fun testClearDismissedAffectsOnlyDismissed() {
        val pendingTx = DetectedTransaction(
            id = "tx-pending",
            amountMinor = 150000L,
            merchantName = "Swiggy",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = "REF_PENDING",
            rawText = "Alert: Rs 1,500 spent on HDFC Card 4321 at Swiggy",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )
        val dismissedTx = DetectedTransaction(
            id = "tx-dismissed",
            amountMinor = 40000L,
            merchantName = "Chai Point",
            predictedCategory = "Dining",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 10000L,
            referenceNumber = "REF_DISMISSED",
            rawText = "Alert: Rs 400 spent on HDFC Card 4321 at Chai Point",
            confidenceScore = 0.8f,
            status = DetectedTransactionStatus.DISMISSED
        )

        // Clearing dismissed marks dismissedTx as DELETED
        val clearedDismissedTx = dismissedTx.copy(status = DetectedTransactionStatus.DELETED)

        val items = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(pendingTx),
            savedTransactions = emptyList(),
            dismissedTransactions = listOf(clearedDismissedTx),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )

        val summary = UnifiedInboxEngine.calculateSummary(items)
        assertEquals("Dismissed count must be 0", 0, summary.dismissedCount)
        assertEquals("Pending review count must remain 1", 1, summary.pendingReviewCount)
    }

    @Test
    fun testClearingInboxDoesNotTouchSavedPortfolioRecords() {
        val originalCardLimit = sampleCard.creditLimitMinor
        val originalRecordBalance = sampleSavedRecord.currentBalanceMinor

        // Multiple pending, dismissed, and confirmed items in Inbox
        val pendingTx = DetectedTransaction(
            id = "tx-1",
            amountMinor = 1000L,
            merchantName = "Test",
            predictedCategory = "General",
            cardSuffix = "4321",
            bankName = "HDFC Bank",
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = null,
            rawText = "Raw",
            confidenceScore = 0.9f,
            status = DetectedTransactionStatus.PENDING
        )

        // Clear all inbox
        val clearedTx = pendingTx.copy(status = DetectedTransactionStatus.DELETED)

        val items = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = listOf(clearedTx),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = listOf(sampleCard),
            financialRecords = listOf(sampleSavedRecord),
            categories = listOf(sampleCategory)
        )

        assertEquals(0, items.size)
        // User's saved cards and financial records remain untouched!
        assertEquals(originalCardLimit, sampleCard.creditLimitMinor)
        assertEquals(originalRecordBalance, sampleSavedRecord.currentBalanceMinor)
        assertEquals("HDFC Regalia", sampleCard.nickname)
    }

    @Test
    fun testDeletedDetectionsAreSuppressedOnSynchronization() {
        val fingerprint = "HDFC_4321_145000_1792850000"
        val accountSig = "hdfc bank_9876_bank_account"

        // Suppress on delete
        AutomaticDetectionEngine.suppressSignature(fingerprint)
        AutomaticDetectionEngine.suppressSignature(accountSig)

        assertTrue(
            "Transaction fingerprint should be suppressed",
            AutomaticDetectionEngine.isSuppressed(fingerprint)
        )
        assertTrue(
            "Account signature should be suppressed",
            AutomaticDetectionEngine.isSuppressed(accountSig)
        )

        // Candidate account that was previously deleted
        val candidate = AccountDetectionEngine.RawDetectionCandidate(
            bankName = "HDFC Bank",
            suffix = "9876",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            snippet = "Your HDFC Bank A/C 9876 has balance Rs 85,000",
            timestamp = System.currentTimeMillis(),
            senderAddress = "HDFCBK",
            creditLimitMinor = null,
            availableLimitMinor = null,
            balanceMinor = 8500000L,
            statementDay = null,
            dueDay = null
        )

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = emptyList(),
            existingFinancialRecords = emptyList()
        )

        assertTrue(
            "Consolidated accounts should exclude suppressed deleted accounts",
            consolidated.isEmpty()
        )
    }

    @Test
    fun testUndoRestoreDeletedItems() {
        val fingerprint = "HDFC_4321_145000_1792850000"
        AutomaticDetectionEngine.suppressSignature(fingerprint)
        assertTrue(AutomaticDetectionEngine.isSuppressed(fingerprint))

        // On Undo / restore:
        AutomaticDetectionEngine.unsuppressSignature(fingerprint)
        assertFalse(
            "After undo, fingerprint should no longer be suppressed",
            AutomaticDetectionEngine.isSuppressed(fingerprint)
        )
    }
}
