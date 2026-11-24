package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class BankAccountModuleAndMatchingTest {

    @Test
    fun testBankAccount_LastFourDigitsExtractionAndStorage() {
        val originalBankName = "State Bank of India"
        val last4 = "5224"

        val bankAccount = FinancialRecord(
            id = UUID.randomUUID().toString(),
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = originalBankName,
            accountName = "SBI Salary Account",
            accountNumberMasked = last4,
            currentBalanceMinor = 4500000L, // Rs 45,000.00
            currencyCode = "INR",
            source = FinancialRecordSource.MANUAL
        )

        assertEquals("5224", bankAccount.accountNumberMasked)
        val extractedDigits = bankAccount.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4)
        assertEquals("5224", extractedDigits)
        assertEquals("State Bank of India", bankAccount.institutionOrIssuer)
    }

    @Test
    fun testBankAccount_DuplicateAccountPrevention() {
        val existingAccounts = listOf(
            FinancialRecord(
                id = "acc-1",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "State Bank of India",
                accountName = "Primary Savings",
                accountNumberMasked = "5224",
                currentBalanceMinor = 1000000L
            ),
            FinancialRecord(
                id = "acc-2",
                category = FinancialCategory.BANK_ACCOUNT,
                institutionOrIssuer = "HDFC Bank",
                accountName = "Salary Account",
                accountNumberMasked = "9988",
                currentBalanceMinor = 2500000L
            )
        )

        // Attempting to add an account with the same bank (or alias like SBI) and last 4 digits "5224"
        val newAttemptBank = "State Bank of India"
        val newAttemptLast4 = "5224"

        val isDuplicate = existingAccounts.any { existing ->
            existing.category == FinancialCategory.BANK_ACCOUNT &&
            AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, newAttemptBank) &&
            existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == newAttemptLast4
        }

        assertTrue("Duplicate account with same bank and last 4 digits must be detected", isDuplicate)

        // Attempting to add with a different suffix should succeed
        val differentSuffixLast4 = "1234"
        val isDifferentDuplicate = existingAccounts.any { existing ->
            existing.category == FinancialCategory.BANK_ACCOUNT &&
            AccountDetectionEngine.areBanksMatching(existing.institutionOrIssuer, newAttemptBank) &&
            existing.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == differentSuffixLast4
        }
        assertFalse("Different suffix must not be flagged as duplicate", isDifferentDuplicate)
    }

    @Test
    fun testTransactionMatching_AutomaticallyMatchesUsingBankNameAndLastFourDigits() {
        val originalBankName = "State Bank of India"
        val targetSuffix = "5224"

        val sbiAccount = FinancialRecord(
            id = "sbi-acc-5224",
            category = FinancialCategory.BANK_ACCOUNT,
            institutionOrIssuer = originalBankName,
            accountName = "SBI Salary Account",
            accountNumberMasked = targetSuffix,
            currentBalanceMinor = 3000000L
        )

        val existingRecords = listOf(sbiAccount)

        val sms = "Dear SBI User, A/c ...5224 debited by Rs. 850.00 on 30-Oct-26 at SWIGGY. Avl Bal Rs. 29,150.00"

        val parsed = CardTransactionParser.parse(
            rawText = sms,
            sanitizedSnippet = sms,
            timestamp = 1793000000000L,
            channel = "SMS"
        )

        assertNotNull(parsed)
        assertEquals("BANK_ACCOUNT", parsed?.accountType)
        assertEquals("5224", parsed?.cardSuffix)
        assertTrue("Bank name must be recognized as State Bank of India or SBI",
            AccountDetectionEngine.areBanksMatching(parsed?.bankName ?: "", originalBankName))

        // Match against existing records using Bank name + Last 4 digits
        val matchedAccount = existingRecords.firstOrNull { rec ->
            rec.category == FinancialCategory.BANK_ACCOUNT &&
            AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, parsed?.bankName ?: "") &&
            rec.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) == parsed?.cardSuffix
        }

        assertNotNull("Incoming bank transaction must match SBI account with suffix 5224", matchedAccount)
        assertEquals("sbi-acc-5224", matchedAccount?.id)
        assertEquals("SBI Salary Account", matchedAccount?.accountName)
    }

    @Test
    fun testTransactionMatching_BankAlertsWithVariedSuffixFormats() {
        val testCases = listOf(
            Triple(
                "HDFC Bank: Rs 2,500.00 debited from A/C XX5224 at ZOMATO. Avl bal INR 45,000",
                "HDFC Bank",
                "5224"
            ),
            Triple(
                "ICICI Bank: Acct ending 5224 debited with INR 890.00 on 30-OCT-26 at UBER. Info: POS.",
                "ICICI Bank",
                "5224"
            ),
            Triple(
                "Kotak Bank: Rs 450 debited from your a/c ending with 5224 at STARBUCKS. Clear bal Rs 12,000",
                "Kotak Mahindra Bank",
                "5224"
            ),
            Triple(
                "Axis Bank: INR 1,200.00 debited from a/c ...5224. UPI/678901234567/Payment to Swiggy",
                "Axis Bank",
                "5224"
            )
        )

        for ((alert, expectedBank, expectedSuffix) in testCases) {
            val parsed = CardTransactionParser.parse(
                rawText = alert,
                sanitizedSnippet = alert,
                timestamp = 1793000000000L,
                channel = "SMS"
            )

            assertNotNull("Failed to parse alert: $alert", parsed)
            assertEquals("Account type must be BANK_ACCOUNT", "BANK_ACCOUNT", parsed?.accountType)
            assertEquals("Last 4 digits must be extracted as $expectedSuffix", expectedSuffix, parsed?.cardSuffix)
            assertTrue("Bank must match $expectedBank",
                AccountDetectionEngine.areBanksMatching(parsed?.bankName ?: "", expectedBank))
        }
    }
}

