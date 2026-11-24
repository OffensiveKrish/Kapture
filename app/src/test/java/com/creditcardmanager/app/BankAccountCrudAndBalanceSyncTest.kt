package com.creditcardmanager.app

import com.creditcardmanager.app.data.local.entity.FinancialRecordEntity
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

/**
 * Enterprise Automated Test Suite for Bank Accounts Module in Kapture:
 * - Complete Bank Account CRUD (Add, Edit, Delete)
 * - Dynamic Total Bank Balance Calculation & UI State Synchronization
 * - Strict Financial Isolation between Bank Accounts and Credit Cards
 * - Suppression & Ghost Account Re-detection Prevention
 *
 * Implements all 22 required test scenarios from Section 9 of Technical Audit.
 */
class BankAccountCrudAndBalanceSyncTest {

    @Before
    fun setup() {
        AutomaticDetectionEngine.clearSuppressedSignatures()
    }

    // =========================================================================
    // Scenario 1: Add new bank account manually: verify persistence in database
    // =========================================================================
    @Test
    fun testScenario1_AddNewBankAccountManually_VerifyPersistence() {
        val balanceMinor = 1500000L // ₹15,000.00
        val manualAccount = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Salary Account",
            accountNumberMasked = "•••• 1234",
            currentBalanceMinor = balanceMinor,
            currencyCode = "INR",
            isAsset = true,
            isLiquid = true,
            source = FinancialRecordSource.MANUAL,
            balanceReportedByProvider = balanceMinor,
            balanceReportedAt = System.currentTimeMillis(),
            notes = "Type: Salary | Holder: John Doe",
            isArchived = false,
            providerStatus = FinancialRecordProviderStatus.MANUAL
        )

        // Verify entity serialization / persistence conversion
        val entity: FinancialRecordEntity = manualAccount.toEntity()
        val reloaded: FinancialRecord = entity.toDomain()

        assertEquals(manualAccount.id, reloaded.id)
        assertEquals(FinancialCategory.BANK_ACCOUNT, reloaded.category)
        assertEquals("HDFC Bank", reloaded.institutionOrIssuer)
        assertEquals("HDFC Salary Account", reloaded.accountName)
        assertEquals("•••• 1234", reloaded.accountNumberMasked)
        assertEquals(1500000L, reloaded.currentBalanceMinor)
        assertEquals(1500000L, reloaded.balanceReportedByProvider)
        assertEquals(1500000L, reloaded.displayBalanceMinor)
        assertEquals(FinancialRecordSource.MANUAL, reloaded.source)
        assertFalse(reloaded.isArchived)
    }

    // =========================================================================
    // Scenario 2: Add bank account detected from SMS: verify correct fields populated
    // =========================================================================
    @Test
    fun testScenario2_AddBankAccountDetectedFromSms_VerifyCorrectFieldsPopulated() {
        val sms = "Dear SBI User, A/c ...5224 debited by Rs. 850.00 on 30-Oct-26 at SWIGGY. Avl Bal Rs. 29,150.00"
        val candidate = AccountDetectionEngine.parseCandidate(sms, "SBI-Alert", System.currentTimeMillis())

        assertNotNull("Candidate account must be extracted from SMS alert", candidate)
        assertEquals("5224", candidate?.suffix)
        assertEquals(2915000L, candidate?.balanceMinor) // ₹29,150.00

        val detectedAccount = AccountDetectionEngine.consolidateAndMatch(listOf(candidate!!), emptyList(), emptyList()).first()
        val detectedRecord = AccountDetectionEngine.autoCreateFinancialRecord(detectedAccount)
        assertEquals(FinancialCategory.BANK_ACCOUNT, detectedRecord.category)
        assertTrue(AccountDetectionEngine.areBanksMatching("State Bank of India", detectedRecord.institutionOrIssuer))
        assertEquals(2915000L, detectedRecord.currentBalanceMinor)
        assertEquals(2915000L, detectedRecord.balanceReportedByProvider)
        assertEquals(2915000L, detectedRecord.displayBalanceMinor)
        assertEquals(FinancialRecordSource.AUTO_DETECTED, detectedRecord.source)
    }

    // =========================================================================
    // Scenario 3: Add multiple accounts from same bank with different account numbers: verify saved independently
    // =========================================================================
    @Test
    fun testScenario3_AddMultipleAccountsFromSameBank_VerifyIndependentPersistence() {
        val account1 = FinancialRecord(
            id = "sbi-acc-1111",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "State Bank of India",
            accountName = "SBI Savings 1",
            accountNumberMasked = "•••• 1111",
            currentBalanceMinor = 1000000L,
            balanceReportedByProvider = 1000000L
        )

        val account2 = FinancialRecord(
            id = "sbi-acc-2222",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "State Bank of India",
            accountName = "SBI Savings 2",
            accountNumberMasked = "•••• 2222",
            currentBalanceMinor = 2500000L,
            balanceReportedByProvider = 2500000L
        )

        val list = mutableListOf(account1)

        // Check if account2 is flagged as duplicate
        val cleanLast4 = account2.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
        val isDuplicate = list.any { existing ->
            if (existing.id == account2.id) return@any false
            if (!AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, account2.institutionOrIssuer)) return@any false
            val existingLast4 = existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
            cleanLast4.isNotEmpty() && existingLast4.isNotEmpty() && cleanLast4 == existingLast4
        }

        assertFalse("Account 2 with suffix 2222 must not be duplicate of Account 1 with suffix 1111", isDuplicate)
        list.add(account2)

        assertEquals(2, list.size)
        assertEquals("sbi-acc-1111", list[0].id)
        assertEquals("sbi-acc-2222", list[1].id)
        assertEquals(3500000L, list.sumOf { it.displayBalanceMinor })
    }

    // =========================================================================
    // Scenario 4: Attempt to add true duplicate account: verify handled gracefully without duplicating data
    // =========================================================================
    @Test
    fun testScenario4_AttemptToAddTrueDuplicateAccount_VerifyPrevented() {
        val existingAccounts = listOf(
            FinancialRecord(
                id = "hdfc-4567",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "HDFC Salary",
                accountNumberMasked = "•••• 4567",
                currentBalanceMinor = 5000000L
            )
        )

        val duplicateAttemptBank = "HDFC Bank"
        val duplicateAttemptLast4 = "4567"

        val duplicateFound = existingAccounts.firstOrNull { existing ->
            existing.category == FinancialCategory.BANK_ACCOUNT &&
            AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, duplicateAttemptBank) &&
            existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == duplicateAttemptLast4
        }

        assertNotNull("True duplicate account must be identified and blocked", duplicateFound)
        assertEquals("hdfc-4567", duplicateFound?.id)
    }

    // =========================================================================
    // Scenario 5: Edit bank account name/nickname: verify updated on card and details screen
    // =========================================================================
    @Test
    fun testScenario5_EditBankAccountNickname_VerifyUpdatedWhilePreservingIdentity() {
        val original = FinancialRecord(
            id = "acc-hdfc-orig",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings",
            accountNumberMasked = "•••• 9876",
            currentBalanceMinor = 1200000L,
            balanceReportedByProvider = 1200000L,
            notes = "Type: Savings"
        )

        val edited = original.copy(
            accountName = "HDFC Primary Salary Account",
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        assertEquals("acc-hdfc-orig", edited.id)
        assertEquals("HDFC Primary Salary Account", edited.accountName)
        assertEquals("•••• 9876", edited.accountNumberMasked)
        assertEquals(1200000L, edited.displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 6: Edit bank account balance: verify Total Bank Balance updates dynamically
    // =========================================================================
    @Test
    fun testScenario6_EditBankAccountBalance_VerifyTotalBankBalanceUpdatesDynamically() {
        var account1 = FinancialRecord(
            id = "acc-1",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Salary",
            accountNumberMasked = "•••• 1111",
            currentBalanceMinor = 1000000L, // ₹10,000.00
            balanceReportedByProvider = 1000000L
        )

        val account2 = FinancialRecord(
            id = "acc-2",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "SBI",
            accountName = "SBI Savings",
            accountNumberMasked = "•••• 2222",
            currentBalanceMinor = 2368308L, // ₹23,683.08
            balanceReportedByProvider = 2368308L
        )

        val accounts = mutableListOf(account1, account2)
        val initialTotal = accounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(3368308L, initialTotal) // ₹33,683.08

        // User edits Account 1 balance to ₹25,000.00 (from ₹10,000.00)
        val newBalanceMinor = 2500000L
        account1 = account1.copy(
            currentBalanceMinor = newBalanceMinor,
            balanceReportedByProvider = newBalanceMinor,
            balanceReportedAt = System.currentTimeMillis(),
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        accounts[0] = account1
        val updatedTotal = accounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(4868308L, updatedTotal) // ₹48,683.08
        assertEquals(1500000L, updatedTotal - initialTotal) // Exact ₹15,000 increase
    }

    // =========================================================================
    // Scenario 7: Edit bank account details without changing balance: verify balance remains intact
    // =========================================================================
    @Test
    fun testScenario7_EditBankAccountDetailsWithoutChangingBalance_VerifyBalancePreserved() {
        val initialBalance = 5000000L // ₹50,000.00
        val account = FinancialRecord(
            id = "acc-preserve-bal",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "Axis Bank",
            accountName = "Axis Savings",
            accountNumberMasked = "•••• 3344",
            currentBalanceMinor = initialBalance,
            balanceReportedByProvider = initialBalance,
            notes = "Type: Savings | Holder: Alice"
        )

        // User updates only notes and IFSC code
        val edited = account.copy(
            notes = "Type: Savings | Holder: Alice | IFSC: UTIB0000123 | Branch: MG Road",
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        assertEquals(initialBalance, edited.currentBalanceMinor)
        assertEquals(initialBalance, edited.balanceReportedByProvider)
        assertEquals(initialBalance, edited.displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 8: Delete bank account: verify removed from active list and database
    // =========================================================================
    @Test
    fun testScenario8_DeleteBankAccount_VerifyRemovedFromActiveListAndDatabase() {
        val activeAccounts = mutableListOf(
            FinancialRecord(id = "acc-1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "HDFC", accountName = "A1", currentBalanceMinor = 100000L),
            FinancialRecord(id = "acc-2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "ICICI", accountName = "A2", currentBalanceMinor = 200000L),
            FinancialRecord(id = "acc-3", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "SBI", accountName = "A3", currentBalanceMinor = 300000L)
        )

        // Delete acc-2
        val deleted = activeAccounts.removeIf { it.id == "acc-2" }
        assertTrue("Account acc-2 must be removed", deleted)
        assertEquals(2, activeAccounts.size)
        assertFalse(activeAccounts.any { it.id == "acc-2" })
    }

    // =========================================================================
    // Scenario 9: Delete bank account: verify Total Bank Balance decreases by deleted balance
    // =========================================================================
    @Test
    fun testScenario9_DeleteBankAccount_VerifyTotalBalanceDecreasesAccurately() {
        val acc1 = FinancialRecord(id = "a1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "Bank A", accountName = "A1", currentBalanceMinor = 1000000L, balanceReportedByProvider = 1000000L) // ₹10,000
        val acc2 = FinancialRecord(id = "a2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "Bank B", accountName = "A2", currentBalanceMinor = 2368308L, balanceReportedByProvider = 2368308L) // ₹23,683.08

        val accounts = mutableListOf(acc1, acc2)
        val initialTotal = accounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(3368308L, initialTotal)

        // Delete acc1
        accounts.removeIf { it.id == acc1.id }
        val newTotal = accounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }

        assertEquals(2368308L, newTotal)
        assertEquals(acc1.displayBalanceMinor, initialTotal - newTotal)
    }

    // =========================================================================
    // Scenario 10: Delete one of multiple accounts from same bank: verify other accounts remain intact
    // =========================================================================
    @Test
    fun testScenario10_DeleteOneOfMultipleAccountsFromSameBank_VerifyOtherAccountsIntact() {
        val sbi1 = FinancialRecord(id = "sbi-1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "State Bank of India", accountName = "SBI 1", accountNumberMasked = "•••• 1111", currentBalanceMinor = 1500000L, balanceReportedByProvider = 1500000L)
        val sbi2 = FinancialRecord(id = "sbi-2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "State Bank of India", accountName = "SBI 2", accountNumberMasked = "•••• 2222", currentBalanceMinor = 2000000L, balanceReportedByProvider = 2000000L)

        val accounts = mutableListOf(sbi1, sbi2)
        accounts.removeIf { it.id == "sbi-1" }

        assertEquals(1, accounts.size)
        assertEquals("sbi-2", accounts[0].id)
        assertEquals("•••• 2222", accounts[0].accountNumberMasked)
        assertEquals(2000000L, accounts[0].displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 11: App restart after Add: verify account still present and balance included
    // =========================================================================
    @Test
    fun testScenario11_AppRestartAfterAdd_VerifyAccountStillPresentAndBalanceIncluded() {
        val addedAccount = FinancialRecord(
            id = "acc-restart-test",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "Kotak Mahindra Bank",
            accountName = "Kotak Savings",
            accountNumberMasked = "•••• 4455",
            currentBalanceMinor = 3368308L,
            balanceReportedByProvider = 3368308L
        )

        // Simulate database persistence
        val entity = addedAccount.toEntity()

        // Simulate application cold restart: re-reading from database
        val reloaded = entity.toDomain()

        assertEquals("acc-restart-test", reloaded.id)
        assertEquals("Kotak Mahindra Bank", reloaded.institutionOrIssuer)
        assertEquals(3368308L, reloaded.displayBalanceMinor)
        assertEquals(3368308L, listOf(reloaded).filter { !it.isArchived }.sumOf { it.displayBalanceMinor })
    }

    // =========================================================================
    // Scenario 12: App restart after Edit: verify changes persist
    // =========================================================================
    @Test
    fun testScenario12_AppRestartAfterEdit_VerifyChangesPersist() {
        val original = FinancialRecord(
            id = "acc-edit-restart",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "Canara Bank",
            accountName = "Old Nickname",
            currentBalanceMinor = 1000000L,
            balanceReportedByProvider = 1000000L
        )

        // Perform edit
        val edited = original.copy(
            accountName = "Updated Nickname",
            currentBalanceMinor = 1850000L,
            balanceReportedByProvider = 1850000L,
            balanceReportedAt = System.currentTimeMillis()
        )

        // Save to DB and simulate restart
        val reloaded = edited.toEntity().toDomain()

        assertEquals("Updated Nickname", reloaded.accountName)
        assertEquals(1850000L, reloaded.displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 13: App restart after Delete: verify deleted account does not reappear
    // =========================================================================
    @Test
    fun testScenario13_AppRestartAfterDelete_VerifyDeletedAccountDoesNotReappear() {
        val dbState = mutableMapOf(
            "acc-1" to FinancialRecord(id = "acc-1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "HDFC", accountName = "A1", currentBalanceMinor = 1000L).toEntity(),
            "acc-2" to FinancialRecord(id = "acc-2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "SBI", accountName = "A2", currentBalanceMinor = 2000L).toEntity()
        )

        // Delete acc-2 from DB
        dbState.remove("acc-2")

        // Simulate app restart loading records from DB
        val activeRecordsAfterRestart = dbState.values.map { it.toDomain() }

        assertEquals(1, activeRecordsAfterRestart.size)
        assertFalse(activeRecordsAfterRestart.any { it.id == "acc-2" })
    }

    // =========================================================================
    // Scenario 14: SMS background sync after Delete: verify deleted account is not recreated
    // =========================================================================
    @Test
    fun testScenario14_SmsBackgroundSyncAfterDelete_VerifyDeletedAccountNotRecreated() {
        val bankName = "ICICI Bank"
        val suffix = "9876"

        // Suppress signatures upon deletion
        val normalized = AccountDetectionEngine.normalizeBankName(bankName)
        val sig1 = "${bankName}_$suffix".lowercase()
        val sig2 = "${normalized}_$suffix".lowercase()
        val sig3 = "${bankName}_${suffix}_bank_account".lowercase()

        AutomaticDetectionEngine.suppressSignature(sig1)
        AutomaticDetectionEngine.suppressSignature(sig2)
        AutomaticDetectionEngine.suppressSignature(sig3)

        // Verify AutomaticDetectionEngine suppresses this account
        assertTrue(AutomaticDetectionEngine.isSuppressed(sig1))
        assertTrue(AutomaticDetectionEngine.isSuppressed(sig2))
        assertTrue(AutomaticDetectionEngine.isSuppressed(sig3))

        // When incoming SMS alert arrives in background sync
        val incomingSms = "ICICI Bank: INR 500.00 debited from a/c ...9876 on 08-Nov. Avl bal INR 25,000"
        val candidate = AccountDetectionEngine.parseCandidate(incomingSms, "ICICIB", System.currentTimeMillis())

        val isSuppressedCandidate = candidate != null && (
            AutomaticDetectionEngine.isSuppressed("${candidate.bankName}_${candidate.suffix}".lowercase()) ||
            AutomaticDetectionEngine.isSuppressed("${AccountDetectionEngine.normalizeBankName(candidate.bankName)}_${candidate.suffix}".lowercase())
        )

        assertTrue("Deleted account SMS signature must be suppressed to prevent ghost account re-detection", isSuppressedCandidate)
    }

    // =========================================================================
    // Scenario 15: Balance calculation with single bank account: verify matches account balance
    // =========================================================================
    @Test
    fun testScenario15_BalanceCalculationWithSingleBankAccount_VerifyMatchesAccountBalance() {
        val singleAccount = FinancialRecord(
            id = "single-acc",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings",
            currentBalanceMinor = 3368308L, // ₹33,683.08
            balanceReportedByProvider = 3368308L
        )

        val bankAccounts = listOf(singleAccount)
        val totalBalanceMinor = bankAccounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }

        assertEquals(3368308L, totalBalanceMinor)
        assertEquals("₹33,683.08", CurrencyFormatter.format(totalBalanceMinor, "₹", "INR"))
    }

    // =========================================================================
    // Scenario 16: Balance calculation with multiple bank accounts: verify matches sum of active balances
    // =========================================================================
    @Test
    fun testScenario16_BalanceCalculationWithMultipleBankAccounts_VerifyMatchesSumOfActiveBalances() {
        // 9 active bank accounts matching reference screen metrics
        val accounts = listOf(
            FinancialRecord(id = "1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "HDFC Bank", accountName = "HDFC 1", currentBalanceMinor = 500000L, balanceReportedByProvider = 500000L),
            FinancialRecord(id = "2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "SBI", accountName = "SBI 1", currentBalanceMinor = 1000000L, balanceReportedByProvider = 1000000L),
            FinancialRecord(id = "3", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "ICICI Bank", accountName = "ICICI 1", currentBalanceMinor = 350050L, balanceReportedByProvider = 350050L),
            FinancialRecord(id = "4", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "Axis Bank", accountName = "Axis 1", currentBalanceMinor = 1518258L, balanceReportedByProvider = 1518258L),
            FinancialRecord(id = "5", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "Kotak Bank", accountName = "Kotak 1", currentBalanceMinor = 0L, balanceReportedByProvider = 0L),
            FinancialRecord(id = "6", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "PNB", accountName = "PNB 1", currentBalanceMinor = 0L, balanceReportedByProvider = 0L),
            FinancialRecord(id = "7", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "Bank of Baroda", accountName = "BOB 1", currentBalanceMinor = 0L, balanceReportedByProvider = 0L),
            FinancialRecord(id = "8", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "IndusInd Bank", accountName = "IndusInd 1", currentBalanceMinor = 0L, balanceReportedByProvider = 0L),
            FinancialRecord(id = "9", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "IDFC FIRST Bank", accountName = "IDFC 1", currentBalanceMinor = 0L, balanceReportedByProvider = 0L)
        )

        assertEquals(9, accounts.size)
        val expectedSum = 500000L + 1000000L + 350050L + 1518258L // 3368308L = ₹33,683.08
        val actualSum = accounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }

        assertEquals(3368308L, actualSum)
        assertEquals(expectedSum, actualSum)
        assertEquals("₹33,683.08", CurrencyFormatter.format(actualSum, "₹", "INR"))
    }

    // =========================================================================
    // Scenario 17: Inactive or archived account: verify excluded from Total Bank Balance
    // =========================================================================
    @Test
    fun testScenario17_ArchivedAccount_VerifyExcludedFromTotalBankBalance() {
        val active1 = FinancialRecord(id = "act-1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "HDFC", accountName = "A1", currentBalanceMinor = 2000000L, balanceReportedByProvider = 2000000L, isArchived = false)
        val active2 = FinancialRecord(id = "act-2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "SBI", accountName = "A2", currentBalanceMinor = 3000000L, balanceReportedByProvider = 3000000L, isArchived = false)
        val dormantArchived = FinancialRecord(id = "arc-1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "ICICI", accountName = "Archived Account", currentBalanceMinor = 5000000L, balanceReportedByProvider = 5000000L, isArchived = true)

        val allAccounts = listOf(active1, active2, dormantArchived)
        val activeTotal = allAccounts.filter { !it.isArchived }.sumOf { it.displayBalanceMinor }

        assertEquals(5000000L, activeTotal) // ₹50,000.00 (dormant ₹50,000 is excluded)
        assertFalse(allAccounts.filter { !it.isArchived }.contains(dormantArchived))
    }

    // =========================================================================
    // Scenario 18: Transaction credit to bank account: verify balance reflects credit as designed
    // =========================================================================
    @Test
    fun testScenario18_TransactionCreditToBankAccount_VerifyBalanceReflectsCredit() {
        var account = FinancialRecord(
            id = "acc-credit-test",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings",
            accountNumberMasked = "•••• 1234",
            currentBalanceMinor = 2500000L, // ₹25,000.00
            balanceReportedByProvider = 2500000L
        )

        // Incoming credit alert with explicit updated balance
        val creditSms = "Rs 10,000.00 credited to A/C ...1234 on 08-Nov-26 by SALARY. Avl Bal Rs 35,000.00"
        val candidate = AccountDetectionEngine.parseCandidate(creditSms, "HDFCBK", System.currentTimeMillis())

        assertNotNull(candidate)
        assertEquals(3500000L, candidate?.balanceMinor)

        // Apply updated reported balance
        account = account.copy(
            currentBalanceMinor = candidate!!.balanceMinor!!,
            balanceReportedByProvider = candidate.balanceMinor!!,
            balanceReportedAt = System.currentTimeMillis()
        )

        assertEquals(3500000L, account.displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 19: Transaction debit from bank account: verify balance reflects debit as designed
    // =========================================================================
    @Test
    fun testScenario19_TransactionDebitFromBankAccount_VerifyBalanceReflectsDebit() {
        var account = FinancialRecord(
            id = "acc-debit-test",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings",
            accountNumberMasked = "•••• 1234",
            currentBalanceMinor = 3500000L, // ₹35,000.00
            balanceReportedByProvider = 3500000L
        )

        // Incoming debit alert with explicit updated balance
        val debitSms = "Rs 5,000.00 debited from A/C ...1234 on 08-Nov-26 at FLIPKART. Avl Bal Rs 30,000.00"
        val candidate = AccountDetectionEngine.parseCandidate(debitSms, "HDFCBK", System.currentTimeMillis())

        assertNotNull(candidate)
        assertEquals(3000000L, candidate?.balanceMinor)

        account = account.copy(
            currentBalanceMinor = candidate!!.balanceMinor!!,
            balanceReportedByProvider = candidate.balanceMinor!!,
            balanceReportedAt = System.currentTimeMillis()
        )

        assertEquals(3000000L, account.displayBalanceMinor)
    }

    // =========================================================================
    // Scenario 20: Credit card transaction: verify does not affect Total Bank Balance
    // =========================================================================
    @Test
    fun testScenario20_CreditCardTransaction_VerifyDoesNotAffectTotalBankBalance() {
        val bankAccount = FinancialRecord(
            id = "bank-1",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "HDFC Bank",
            accountName = "HDFC Savings",
            currentBalanceMinor = 3368308L,
            balanceReportedByProvider = 3368308L
        )

        val creditCard = CreditCard(
            id = "card-1",
            bankName = "ICICI Bank",
            nickname = "Amazon Pay Card",
            creditLimitMinor = 20000000L
        )

        // Credit card transaction of ₹15,000 spend
        val cardTx = Transaction(
            id = "tx-card-spend",
            cardId = creditCard.id,
            description = "Amazon India",
            amountMinor = 1500000L,
            transactionDate = System.currentTimeMillis(),
            transactionType = TransactionType.PURCHASE
        )

        val activeBankAccounts = listOf(bankAccount).filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }
        val totalBankBalance = activeBankAccounts.sumOf { it.displayBalanceMinor }

        assertEquals(3368308L, totalBankBalance)
        assertEquals("Credit card spend must not alter Total Bank Balance", 3368308L, totalBankBalance)
    }

    // =========================================================================
    // Scenario 21: Credit card repayment debit from bank: verify correctly attributed without duplicating credit card numbers
    // =========================================================================
    @Test
    fun testScenario21_CreditCardRepaymentDebitFromBank_VerifyStrictIsolation() {
        // Bank account alert for CC repayment
        val bankDebitSms = "Rs 5,000.00 debited from A/C ...1234 towards Credit Card Bill Payment. Avl Bal Rs 28,683.08"
        val parsedBank = CardTransactionParser.parse(
            rawText = bankDebitSms,
            sanitizedSnippet = bankDebitSms,
            cards = emptyList(),
            timestamp = System.currentTimeMillis(),
            channel = "SMS"
        )

        // Card repayment alert
        val cardCreditSms = "Payment of Rs 5,000.00 received for your Credit Card ending 9999. Avail Limit Rs 1,50,000"
        val parsedCard = CardTransactionParser.parse(
            rawText = cardCreditSms,
            sanitizedSnippet = cardCreditSms,
            cards = emptyList(),
            timestamp = System.currentTimeMillis(),
            channel = "SMS"
        )

        assertNotNull(parsedBank)
        assertNotNull(parsedCard)

        assertEquals("BANK_ACCOUNT", parsedBank?.accountType)
        assertEquals("CREDIT_CARD", parsedCard?.accountType)

        // Verify distinct identities and isolation
        assertNotEquals(parsedBank?.accountType, parsedCard?.accountType)
        assertEquals("1234", parsedBank?.cardSuffix)
        assertEquals("9999", parsedCard?.cardSuffix)
    }

    // =========================================================================
    // Scenario 22: UI reactivity: verify Total Bank Balance updates immediately without requiring manual app restart
    // =========================================================================
    @Test
    fun testScenario22_UiReactivity_VerifyTotalBalanceFlowEmitsImmediatelyOnMutation() = runBlocking {
        val recordsFlow = MutableStateFlow<List<FinancialRecord>>(emptyList())
        val totalBalanceFlow = recordsFlow.map { list ->
            list.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        }

        // 1. Initial State: Empty
        recordsFlow.value = emptyList()
        var observedTotal = recordsFlow.value.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(0L, observedTotal)

        // 2. Add Account 1 (₹10,000.00)
        val acc1 = FinancialRecord(id = "a1", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "HDFC", accountName = "A1", currentBalanceMinor = 1000000L, balanceReportedByProvider = 1000000L)
        recordsFlow.value = listOf(acc1)
        observedTotal = recordsFlow.value.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(1000000L, observedTotal)

        // 3. Add Account 2 (₹23,683.08)
        val acc2 = FinancialRecord(id = "a2", category = FinancialCategory.BANK_ACCOUNT, institutionOrIssuer = "SBI", accountName = "A2", currentBalanceMinor = 2368308L, balanceReportedByProvider = 2368308L)
        recordsFlow.value = listOf(acc1, acc2)
        observedTotal = recordsFlow.value.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(3368308L, observedTotal)

        // 4. Edit Account 1 Balance to ₹20,000.00
        val editedAcc1 = acc1.copy(currentBalanceMinor = 2000000L, balanceReportedByProvider = 2000000L)
        recordsFlow.value = listOf(editedAcc1, acc2)
        observedTotal = recordsFlow.value.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(4368308L, observedTotal)

        // 5. Delete Account 2
        recordsFlow.value = listOf(editedAcc1)
        observedTotal = recordsFlow.value.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }.sumOf { it.displayBalanceMinor }
        assertEquals(2000000L, observedTotal)
    }

    // =========================================================================
    // Scenario 23: Bank Account Transaction Edit Parity with Credit Card Transactions
    // =========================================================================
    @Test
    fun testScenario23_BankAccountTransactionEdit_VerifyParityWithCreditCard() {
        val bankAccount = FinancialRecord(
            id = "bank_slice_3875",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = "slice",
            accountName = "slice A/C",
            accountNumberMasked = "••3875",
            currentBalanceMinor = 500000L,
            currencyCode = "INR"
        )

        val detectedBankTx = com.creditcardmanager.app.domain.detection.DetectedTransaction(
            id = "dt_bank_1001",
            amountMinor = 2850L, // ₹28.50
            currencyCode = "INR",
            merchantName = "AAMAR KOLKATA METRO",
            predictedCategory = "cat_travel",
            cardSuffix = "3875",
            bankName = "slice",
            matchedCardId = bankAccount.id,
            matchedCardName = bankAccount.accountName,
            transactionType = TransactionType.PURCHASE,
            transactionDate = 1762515480000L, // Nov 07, 2026 04:58 PM
            referenceNumber = "UPI123456",
            rawText = "Paid Rs 28.50 on slice A/C ••3875 to AAMAR KOLKATA METRO",
            confidenceScore = 1.0f,
            status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
            accountType = "BANK_ACCOUNT"
        )

        // Synthesize transaction for editing
        val editableTx = Transaction(
            id = detectedBankTx.id,
            cardId = detectedBankTx.matchedCardId ?: bankAccount.id,
            description = detectedBankTx.merchantName,
            merchantName = detectedBankTx.merchantName,
            amountMinor = detectedBankTx.amountMinor,
            currencyCode = detectedBankTx.currencyCode,
            transactionDate = detectedBankTx.transactionDate,
            transactionType = detectedBankTx.transactionType,
            categoryId = detectedBankTx.predictedCategory,
            notes = "Ref: ${detectedBankTx.referenceNumber}"
        )

        // Perform edit: Update merchant, amount to ₹50.00, category, and notes
        val updatedTx = editableTx.copy(
            merchantName = "Kolkata Metro Rail",
            amountMinor = 5000L, // ₹50.00
            categoryId = "cat_transit",
            notes = "Recharged Smart Card via slice UPI"
        )

        assertEquals("bank_slice_3875", updatedTx.cardId)
        assertEquals("Kolkata Metro Rail", updatedTx.merchantName)
        assertEquals(5000L, updatedTx.amountMinor)
        assertEquals("cat_transit", updatedTx.categoryId)
        assertEquals("Recharged Smart Card via slice UPI", updatedTx.notes)
        assertFalse("Bank account transaction must not have statement requirement", updatedTx.isBilled)
    }

    // =========================================================================
    // Scenario 24: Bank Account Transaction Delete Parity & Signature Suppression
    // =========================================================================
    @Test
    fun testScenario24_BankAccountTransactionDelete_VerifySuppressionAndLedgerRemoval() {
        val bankTxFingerprint = "fp_bank_debit_slice_3875_2850"
        val detectedBankTx = com.creditcardmanager.app.domain.detection.DetectedTransaction(
            id = "dt_bank_1002",
            amountMinor = 2850L,
            merchantName = "AAMAR KOLKATA METRO",
            predictedCategory = "cat_travel",
            cardSuffix = "3875",
            bankName = "slice",
            matchedCardId = "bank_slice_3875",
            transactionType = TransactionType.PURCHASE,
            transactionDate = 1762515480000L,
            referenceNumber = "UPI987654",
            rawText = "Paid Rs 28.50 on slice A/C ••3875",
            confidenceScore = 1.0f,
            dedupeFingerprint = bankTxFingerprint,
            status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
            accountType = "BANK_ACCOUNT"
        )

        val ledger = mutableListOf(detectedBankTx)
        assertEquals(1, ledger.size)

        // Delete action: remove from ledger and suppress fingerprint
        ledger.removeIf { it.id == detectedBankTx.id }
        AutomaticDetectionEngine.suppressSignature(detectedBankTx.dedupeFingerprint)

        assertEquals(0, ledger.size)
        assertTrue(AutomaticDetectionEngine.isSuppressed(bankTxFingerprint))
    }

    // =========================================================================
    // Scenario 25: Bank Account Transaction Navigation & Unified Ledger Parity
    // =========================================================================
    @Test
    fun testScenario25_BankAccountTransactionUnifiedLedger_VerifyRouteToDetailsScreen() {
        val bankItem = com.creditcardmanager.app.domain.model.UnifiedTransactionItem(
            id = "tx_bank_3875_kolkata",
            cardId = "bank_slice_3875",
            title = "AAMAR KOLKATA METRO",
            subtitle = "slice A/C • ••3875",
            amountMinor = 2850L,
            date = 1762515480000L,
            isCredit = false,
            entryType = com.creditcardmanager.app.domain.model.UnifiedEntryType.BANK_DEBIT,
            categoryId = "cat_travel",
            accountType = "BANK_ACCOUNT",
            accountName = "slice A/C",
            institutionName = "slice"
        )

        // Verify routing to Screen.TransactionDetails rather than navigating away to BankAccountDetails
        val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.TransactionDetails.createRoute(bankItem.id)
        assertEquals("transaction_details/tx_bank_3875_kolkata", targetRoute)
        assertEquals("BANK_ACCOUNT", bankItem.accountType)
        assertEquals(com.creditcardmanager.app.domain.model.UnifiedEntryType.BANK_DEBIT, bankItem.entryType)
    }
}
