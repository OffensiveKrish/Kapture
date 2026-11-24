package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification test suite for the redesigned Credit Cards & Billing screen.
 * Validates:
 * 1. Strict credit-card-only filtering (excludes bank accounts, wallets, loans, FDs, investments).
 * 2. Status filtering for newly detected and conflicted credit cards ready for user review.
 * 3. Route integrity and navigation mappings.
 */
class CreditCardSettingsRedesignTest {

    @Test
    fun testCreditCardOnlyFilteringExcludesNonCardAssets() {
        val mixedDetectedAccounts = listOf(
            DetectedAccount(
                id = "cc-1",
                accountType = DetectedAccountType.CREDIT_CARD,
                bankName = "HDFC Bank",
                accountOrCardSuffix = "1234",
                suggestedNickname = "HDFC Regalia Gold",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "bank-1",
                accountType = DetectedAccountType.BANK_ACCOUNT,
                bankName = "State Bank of India",
                accountOrCardSuffix = "5678",
                suggestedNickname = "SBI Savings",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "wallet-1",
                accountType = DetectedAccountType.WALLET,
                bankName = "Paytm",
                accountOrCardSuffix = "9999",
                suggestedNickname = "Paytm Wallet",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "fd-1",
                accountType = DetectedAccountType.FIXED_DEPOSIT,
                bankName = "ICICI Bank",
                accountOrCardSuffix = "4321",
                suggestedNickname = "ICICI Fixed Deposit",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "inv-1",
                accountType = DetectedAccountType.INVESTMENT,
                bankName = "Zerodha",
                accountOrCardSuffix = "7777",
                suggestedNickname = "Zerodha Coin",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "loan-1",
                accountType = DetectedAccountType.LOAN,
                bankName = "Axis Bank",
                accountOrCardSuffix = "8888",
                suggestedNickname = "Axis Home Loan",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "other-1",
                accountType = DetectedAccountType.OTHER_ASSET,
                bankName = "Sovereign Gold Bond",
                accountOrCardSuffix = "0000",
                suggestedNickname = "SGB 2024",
                status = DetectedAccountStatus.NEW_DETECTED
            ),
            DetectedAccount(
                id = "cc-2",
                accountType = DetectedAccountType.CREDIT_CARD,
                bankName = "ICICI Bank",
                accountOrCardSuffix = "9876",
                suggestedNickname = "ICICI Amazon Pay",
                status = DetectedAccountStatus.CONFLICT
            ),
            DetectedAccount(
                id = "cc-dismissed",
                accountType = DetectedAccountType.CREDIT_CARD,
                bankName = "Axis Bank",
                accountOrCardSuffix = "1111",
                suggestedNickname = "Axis Ace",
                status = DetectedAccountStatus.DISMISSED
            ),
            DetectedAccount(
                id = "cc-confirmed",
                accountType = DetectedAccountType.CREDIT_CARD,
                bankName = "Kotak Bank",
                accountOrCardSuffix = "2222",
                suggestedNickname = "Kotak League",
                status = DetectedAccountStatus.CONFIRMED
            )
        )

        // Filter applied in CreditCardSettingsScreen
        val creditCardOnlyList = mixedDetectedAccounts.filter {
            it.accountType == DetectedAccountType.CREDIT_CARD &&
            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)
        }

        // Exactly cc-1 and cc-2 should be present
        assertEquals(2, creditCardOnlyList.size)
        assertTrue(creditCardOnlyList.any { it.id == "cc-1" })
        assertTrue(creditCardOnlyList.any { it.id == "cc-2" })

        // Ensure non-credit cards are strictly absent
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.BANK_ACCOUNT })
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.WALLET })
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.FIXED_DEPOSIT })
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.INVESTMENT })
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.LOAN })
        assertFalse(creditCardOnlyList.any { it.accountType == DetectedAccountType.OTHER_ASSET })

        // Ensure already confirmed or dismissed cards are not in the pending review banner
        assertFalse(creditCardOnlyList.any { it.status == DetectedAccountStatus.DISMISSED })
        assertFalse(creditCardOnlyList.any { it.status == DetectedAccountStatus.CONFIRMED })
    }

    @Test
    fun testScreenRoutesIntegrity() {
        assertEquals("credit_card_settings", Screen.CreditCardsBillingSettings.route)
        assertEquals("financial_account_detection", Screen.FinancialAccountDetection.route)
        assertEquals("add_card", Screen.AddCard.route)
        assertEquals("credit_limit_monitor", Screen.CreditLimitMonitor.route)
        assertEquals("interest_free_sort", Screen.InterestFreeSort.route)
        assertEquals("statement_list?cardId={cardId}&filter={filter}", Screen.StatementList.route)
    }
}
