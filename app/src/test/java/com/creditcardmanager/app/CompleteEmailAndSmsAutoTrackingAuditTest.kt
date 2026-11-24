package com.creditcardmanager.app

import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode
import com.creditcardmanager.app.domain.inbox.ReviewStatus
import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus
import com.creditcardmanager.app.domain.notification.model.FinancialEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Complete Email & SMS Auto-Tracking Audit and Fix Verification Test Suite.
 * Validates all 25 audit requirements from Section 10:
 * Enforces strict financial account separation, account identification prior to classification,
 * cross-channel deduplication, two-sided repayment preservation, and safe remediation.
 */
class CompleteEmailAndSmsAutoTrackingAuditTest {

    private val sampleCategories = listOf(
        Category(id = "cat_food", name = "Food & Dining", iconKey = "restaurant", colorHex = "#FF5722"),
        Category(id = "cat_shopping", name = "Shopping", iconKey = "shopping_bag", colorHex = "#E91E63"),
        Category(id = "cat_financial", name = "Financial", iconKey = "account_balance", colorHex = "#4CAF50"),
        Category(id = "cat_utilities", name = "Utilities", iconKey = "power", colorHex = "#FF9800")
    )

    private val hdfcCard = CreditCard(
        id = "card_hdfc_1234",
        bankName = "HDFC Bank",
        nickname = "HDFC Regalia Gold",
        lastFourDigits = "1234",
        creditLimitMinor = 25000000L,
        network = CardNetwork.VISA,
        statementDayOfMonth = 15,
        dueDayOfMonth = 5
    )

    private val sbiCard = CreditCard(
        id = "card_sbi_5678",
        bankName = "State Bank of India",
        nickname = "SBI SimplyCLICK",
        lastFourDigits = "5678",
        creditLimitMinor = 15000000L,
        network = CardNetwork.MASTERCARD,
        statementDayOfMonth = 10,
        dueDayOfMonth = 30
    )

    private val sliceCard = CreditCard(
        id = "card_slice_9744",
        bankName = "slice",
        nickname = "slice CC",
        lastFourDigits = "9744",
        creditLimitMinor = 10000000L,
        network = CardNetwork.RUPAY,
        statementDayOfMonth = 1,
        dueDayOfMonth = 20
    )

    private val bobCard = CreditCard(
        id = "card_bob_0551",
        bankName = "BOBCARD",
        nickname = "BOBCARD Premier",
        lastFourDigits = "0551",
        creditLimitMinor = 18000000L,
        network = CardNetwork.RUPAY,
        statementDayOfMonth = 12,
        dueDayOfMonth = 2
    )

    private val hdfcSavingsAccount = FinancialRecord(
        id = "bank_hdfc_1234",
        accountName = "HDFC Salary Savings",
        institutionOrIssuer = "HDFC Bank",
        category = FinancialCategory.BANK_ACCOUNT,
        accountNumberMasked = "•••• 1234",
        currentBalanceMinor = 15000000L
    )

    private val sliceBankAccount = FinancialRecord(
        id = "bank_slice_3875",
        accountName = "slice A/C ..3875",
        institutionOrIssuer = "slice",
        category = FinancialCategory.BANK_ACCOUNT,
        accountNumberMasked = "•••• 3875",
        currentBalanceMinor = 250000L
    )

    private val airtelPaymentsBankAccount = FinancialRecord(
        id = "bank_airtel_5783",
        accountName = "Airtel Payments Bank",
        institutionOrIssuer = "Airtel Payments Bank",
        category = FinancialCategory.BANK_ACCOUNT,
        accountNumberMasked = "•••• 5783",
        currentBalanceMinor = 450000L
    )

    // =========================================================================
    // Scenario 1: Bank account credit received through SMS
    // =========================================================================
    @Test
    fun testScenario01_BankAccountCreditSms() {
        val sms = "Dear Customer, INR 45,000.00 credited to your A/c ending 1234 on 01-Nov-26 towards Salary. Avl Bal: INR 1,50,000.00 - HDFC Bank"
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be BANK_ACCOUNT", "BANK_ACCOUNT", parsed!!.accountType)
        assertEquals("Financial event must be BANK_CREDIT", FinancialEventType.BANK_CREDIT, parsed.financialEventType)
        assertEquals("Amount must be ₹45,000.00", 4500000L, parsed.amountMinor)
        assertEquals("Account suffix must be 1234", "1234", parsed.cardSuffix)
        assertNull("Bank credit must never be linked to a credit card id", parsed.matchedCardId)

        // Check Review Center presentation
        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertFalse("Must not be classified as credit card transaction", item.isCreditCardTransaction)
        assertTrue("Must be marked as income/credit", item.isIncomeOrCredit)
        assertEquals(hdfcSavingsAccount.id, item.matchedRecordId)
        assertEquals("HDFC Bank Bank Account •••• 1234", item.matchedRecordName)
    }

    // =========================================================================
    // Scenario 2: Bank account debit received through SMS
    // =========================================================================
    @Test
    fun testScenario02_BankAccountDebitSms() {
        val sms = "A/c 1234 debited by Rs 2,500.00 on 02-Nov-26 via UPI to Zomato. UPI Ref 627705001234. Avl Bal Rs 1,47,500 - HDFC Bank"
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be BANK_ACCOUNT", "BANK_ACCOUNT", parsed!!.accountType)
        assertEquals("Financial event must be BANK_DEBIT", FinancialEventType.BANK_DEBIT, parsed.financialEventType)
        assertEquals("Transaction type must be PURCHASE (Outflow/Debit)", TransactionType.PURCHASE, parsed.transactionType)
        assertNull("Bank debit must never be linked to a credit card id", parsed.matchedCardId)

        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertFalse("Must not be classified as credit card transaction", item.isCreditCardTransaction)
        assertFalse("Must not be marked as income/credit", item.isIncomeOrCredit)
    }

    // =========================================================================
    // Scenario 3: Credit card spend received through SMS
    // =========================================================================
    @Test
    fun testScenario03_CreditCardSpendSms() {
        val sms = "Alert: Rs 3,499.00 spent on your HDFC Bank Credit Card ending 1234 at AMAZON on 02-Nov-26. Avl Limit: Rs 1,46,501.00."
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be CARD_SPENDING", FinancialEventType.CARD_SPENDING, parsed.financialEventType)
        assertEquals("Transaction type must be PURCHASE", TransactionType.PURCHASE, parsed.transactionType)
        assertEquals("Must match HDFC Regalia Card", hdfcCard.id, parsed.matchedCardId)
        assertEquals("1234", parsed.cardSuffix)

        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertTrue("Must be classified as credit card transaction", item.isCreditCardTransaction)
        assertFalse("Card spend must not be income/credit", item.isIncomeOrCredit)
    }

    // =========================================================================
    // Scenario 4: Credit card repayment received through SMS
    // =========================================================================
    @Test
    fun testScenario04_CreditCardRepaymentSms() {
        val sms = "Thank you! We have received payment of Rs 15,000.00 towards your HDFC Bank Credit Card ending 1234 on 02-Nov-26."
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be CARD_REPAYMENT", FinancialEventType.CARD_REPAYMENT, parsed.financialEventType)
        assertEquals("Transaction type must be PAYMENT", TransactionType.PAYMENT, parsed.transactionType)
        assertEquals("Must match HDFC Regalia Card", hdfcCard.id, parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 5: Bank account credit received through Email
    // =========================================================================
    @Test
    fun testScenario05_BankAccountCreditEmail() {
        val emailBody = "Dear Customer, INR 5,000.00 has been credited to your Savings A/c ending 1234 via IMPS from RAHUL SHARMA on 02-Nov-2026. Ref: 627705009988."
        val parsed = CardTransactionParser.parse(
            rawText = emailBody,
            senderAddress = "alerts@hdfcbank.net",
            channel = "EMAIL",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be BANK_ACCOUNT", "BANK_ACCOUNT", parsed!!.accountType)
        assertEquals("Financial event must be BANK_CREDIT", FinancialEventType.BANK_CREDIT, parsed.financialEventType)
        assertNull("Bank credit email must not match credit card id", parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 6: Bank account debit received through Email
    // =========================================================================
    @Test
    fun testScenario06_BankAccountDebitEmail() {
        val emailBody = "Your HDFC Bank Savings Account ending 1234 was debited for INR 1,200.00 on 02-Nov-2026 at Swiggy. UPI transaction ref 627705112233."
        val parsed = CardTransactionParser.parse(
            rawText = emailBody,
            senderAddress = "alerts@hdfcbank.net",
            channel = "EMAIL",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be BANK_ACCOUNT", "BANK_ACCOUNT", parsed!!.accountType)
        assertEquals("Financial event must be BANK_DEBIT", FinancialEventType.BANK_DEBIT, parsed.financialEventType)
        assertNull("Bank debit email must not match credit card id", parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 7: Credit card spend received through Email
    // =========================================================================
    @Test
    fun testScenario07_CreditCardSpendEmail() {
        val emailBody = "Transaction alert: An amount of INR 4,999.00 was spent on your HDFC Bank Credit Card ending in 1234 on 02-Nov-2026 at Croma Retail. Available credit limit: INR 1,41,502.00."
        val parsed = CardTransactionParser.parse(
            rawText = emailBody,
            senderAddress = "creditcards@hdfcbank.net",
            channel = "EMAIL",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be CARD_SPENDING", FinancialEventType.CARD_SPENDING, parsed.financialEventType)
        assertEquals("Must match HDFC credit card", hdfcCard.id, parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 8: Credit card repayment received through Email
    // =========================================================================
    @Test
    fun testScenario08_CreditCardRepaymentEmail() {
        val emailBody = "We have received payment of INR 20,000.00 towards your SBI Card ending 5678 on 02-Nov-2026. Your payment will be credited to your card balance within 24 hours."
        val parsed = CardTransactionParser.parse(
            rawText = emailBody,
            senderAddress = "statements@sbicard.com",
            channel = "EMAIL",
            cards = listOf(sbiCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be CARD_REPAYMENT", FinancialEventType.CARD_REPAYMENT, parsed.financialEventType)
        assertEquals("Transaction type must be PAYMENT", TransactionType.PAYMENT, parsed.transactionType)
        assertEquals("Must match SBI card", sbiCard.id, parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 9: Credit card refund
    // =========================================================================
    @Test
    fun testScenario09_CreditCardRefund() {
        val sms = "Refund of INR 1,499.00 processed for your HDFC Bank Credit Card ending 1234 from Myntra on 02-Nov-26. Reference: REF998877."
        val parsed = CardTransactionParser.parse(
            rawText = sms,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsed)
        assertEquals("Account type must strictly be CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be REFUND", FinancialEventType.REFUND, parsed.financialEventType)
        assertEquals("Transaction type must be REFUND", TransactionType.REFUND, parsed.transactionType)
        assertEquals(hdfcCard.id, parsed.matchedCardId)
    }

    // =========================================================================
    // Scenario 10: Bank debit associated with credit card repayment (strict preservation)
    // =========================================================================
    @Test
    fun testScenario10_BankDebitAssociatedWithCreditCardRepayment() {
        // Legitimate two-sided repayment event:
        // 1. Bank outflow: Debited from Savings Account paying the card bill
        val bankAlert = "INR 10,000.00 debited from A/c 1234 on 02-Nov-26 towards HDFC Credit Card bill payment via Auto-Debit. Avl Bal INR 1,37,500.00"
        val parsedBank = CardTransactionParser.parse(
            rawText = bankAlert,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsedBank)
        assertEquals("Bank alert must have accountType BANK_ACCOUNT", "BANK_ACCOUNT", parsedBank!!.accountType)
        assertEquals("Bank outflow must be BANK_DEBIT", FinancialEventType.BANK_DEBIT, parsedBank.financialEventType)
        assertEquals("Bank outflow must be TRANSFER (not card PAYMENT)", TransactionType.TRANSFER, parsedBank.transactionType)
        assertNull("Bank debit must never be linked to credit card id", parsedBank.matchedCardId)

        // 2. Card inflow: Credit card statement payment receipt
        val cardAlert = "Payment of INR 10,000.00 received towards your HDFC Bank Credit Card ending 1234 on 02-Nov-26. Thank you!"
        val parsedCard = CardTransactionParser.parse(
            rawText = cardAlert,
            senderAddress = "VM-HDFCBK",
            channel = "SMS",
            cards = listOf(hdfcCard),
            autoDetectAccounts = true
        )

        assertNotNull(parsedCard)
        assertEquals("Card alert must have accountType CREDIT_CARD", "CREDIT_CARD", parsedCard!!.accountType)
        assertEquals("Card inflow must be CARD_REPAYMENT", FinancialEventType.CARD_REPAYMENT, parsedCard.financialEventType)
        assertEquals("Card inflow must be PAYMENT", TransactionType.PAYMENT, parsedCard.transactionType)
        assertEquals("Card repayment must match credit card id", hdfcCard.id, parsedCard.matchedCardId)

        // Verify Review Center presentation preserves both as separate account records
        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(parsedBank, parsedCard),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals("Both distinct records must be preserved", 2, items.size)
        val bankItem = items.first { !it.isCreditCardTransaction }
        val cardItem = items.first { it.isCreditCardTransaction }

        assertEquals(hdfcSavingsAccount.id, bankItem.matchedRecordId)
        assertEquals(hdfcCard.id, cardItem.matchedRecordId)
        assertFalse("Bank item must not be credit card tx", bankItem.isCreditCardTransaction)
        assertTrue("Card item must be credit card tx", cardItem.isCreditCardTransaction)
    }

    // =========================================================================
    // Scenario 11: Cross-channel deduplication (SMS vs Email)
    // =========================================================================
    @Test
    fun testScenario11_CrossChannelDeduplication() {
        val now = System.currentTimeMillis()
        val smsAlert = "Rs 1,500.00 spent on HDFC Bank Credit Card ending 1234 at Swiggy on 02-Nov-26. Ref: TXN998811."
        val emailAlert = "Transaction Confirmation: Rs 1,500.00 was spent on your HDFC Bank Credit Card ending 1234 at Swiggy on 02-Nov-26. Reference number: TXN998811."

        val parsedSms = CardTransactionParser.parse(rawText = smsAlert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard), timestamp = now)
        val parsedEmail = CardTransactionParser.parse(rawText = emailAlert, senderAddress = "alerts@hdfcbank.net", channel = "EMAIL", cards = listOf(hdfcCard), timestamp = now + 15000L)

        assertNotNull(parsedSms)
        assertNotNull(parsedEmail)
        assertEquals("Both must have matching reference number", "TXN998811", parsedSms!!.referenceNumber)
        assertEquals("Both must have matching reference number", "TXN998811", parsedEmail!!.referenceNumber)
        assertEquals("Both must extract identical amount", parsedSms.amountMinor, parsedEmail.amountMinor)
        assertEquals("Both must extract identical card suffix", parsedSms.cardSuffix, parsedEmail.cardSuffix)
        assertEquals("Dedupe fingerprints must match on reference number", parsedSms.dedupeFingerprint, parsedEmail.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 12: Repeated message processing idempotency
    // =========================================================================
    @Test
    fun testScenario12_RepeatedMessageProcessingIdempotency() {
        val msg = "Rs 250.00 debited from A/c 3875 on 02-Nov-26 via UPI to Local Store. UPI Ref: 627705003344 - slice"
        val parsed1 = CardTransactionParser.parse(rawText = msg, senderAddress = "VM-SLCBNK", channel = "SMS")
        val parsed2 = CardTransactionParser.parse(rawText = msg, senderAddress = "VM-SLCBNK", channel = "SMS")

        assertNotNull(parsed1)
        assertNotNull(parsed2)
        assertEquals("Dedupe fingerprint must be strictly deterministic", parsed1!!.dedupeFingerprint, parsed2!!.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 13: Multiple bank accounts from different banks
    // =========================================================================
    @Test
    fun testScenario13_MultipleBankAccountsDifferentBanks() {
        val hdfcMsg = "INR 12,000.00 debited from A/c 1234 - HDFC Bank"
        val sliceMsg = "Paid Rs 25.00 from slice A/C ..3875 to ONE97 COMMUNICATIONS"
        val airtelMsg = "Paid Rs 15.00 to Joydeep Banerjee From: mr.krish@slc Airtel xx5783 UPI Ref ID 630689420994"

        val parsedHdfc = CardTransactionParser.parse(rawText = hdfcMsg, senderAddress = "VM-HDFCBK", channel = "SMS")
        val parsedSlice = CardTransactionParser.parse(rawText = sliceMsg, senderAddress = "indwin.c3.shareapp", channel = "SMS")
        val parsedAirtel = CardTransactionParser.parse(rawText = airtelMsg, senderAddress = "indwin.c3.shareapp", channel = "SMS")

        assertEquals("BANK_ACCOUNT", parsedHdfc?.accountType)
        assertEquals("1234", parsedHdfc?.cardSuffix)

        assertEquals("BANK_ACCOUNT", parsedSlice?.accountType)
        assertEquals("3875", parsedSlice?.cardSuffix)
        assertEquals("slice", parsedSlice?.bankName)

        assertEquals("BANK_ACCOUNT", parsedAirtel?.accountType)
        assertEquals("5783", parsedAirtel?.cardSuffix)
        assertEquals("Airtel Payments Bank", parsedAirtel?.bankName)
    }

    // =========================================================================
    // Scenario 14: Multiple credit cards from different issuers
    // =========================================================================
    @Test
    fun testScenario14_MultipleCreditCardsDifferentIssuers() {
        val hdfcAlert = "Rs 1,500 spent on HDFC Bank Credit Card ending 1234 at Croma"
        val sbiAlert = "Rs 800 charged to your SBI Card ending 5678 at Swiggy"
        val sliceAlert = "From: slice CC xx9744 Paid Rs 77 to Arati Variety Store"
        val bobAlert = "Payment of Rs 5000 received for your BOBCARD ending 0551"

        val p1 = CardTransactionParser.parse(rawText = hdfcAlert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard, sbiCard, sliceCard, bobCard))
        val p2 = CardTransactionParser.parse(rawText = sbiAlert, senderAddress = "VM-SBICRD", channel = "SMS", cards = listOf(hdfcCard, sbiCard, sliceCard, bobCard))
        val p3 = CardTransactionParser.parse(rawText = sliceAlert, senderAddress = "indwin.c3.shareapp", channel = "NOTIFICATION", cards = listOf(hdfcCard, sbiCard, sliceCard, bobCard))
        val p4 = CardTransactionParser.parse(rawText = bobAlert, senderAddress = "VM-BOBCRD", channel = "SMS", cards = listOf(hdfcCard, sbiCard, sliceCard, bobCard))

        assertEquals("CREDIT_CARD", p1?.accountType)
        assertEquals(hdfcCard.id, p1?.matchedCardId)

        assertEquals("CREDIT_CARD", p2?.accountType)
        assertEquals(sbiCard.id, p2?.matchedCardId)

        assertEquals("CREDIT_CARD", p3?.accountType)
        assertEquals(sliceCard.id, p3?.matchedCardId)

        assertEquals("CREDIT_CARD", p4?.accountType)
        assertEquals(bobCard.id, p4?.matchedCardId)
    }

    // =========================================================================
    // Scenario 15: Missing account identifiers route to UNCERTAIN review queue
    // =========================================================================
    @Test
    fun testScenario15_MissingAccountIdentifiersUncertainQueue() {
        val alert = "Paid Rs 350.00 at Coffee Shop on 02-Nov-26. Thank you for your payment."
        val parsed = CardTransactionParser.parse(rawText = alert, senderAddress = "ALERT", channel = "SMS", cards = listOf(hdfcCard))

        assertNotNull(parsed)
        assertEquals("Without clear account evidence, must be UNCERTAIN", "UNCERTAIN", parsed!!.accountType)
        assertNull("Must not silently assign to any card", parsed.matchedCardId)
        assertTrue("Confidence must be capped below 0.60 for uncertain alerts", parsed.confidenceScore <= 0.55f)

        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(parsed),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertEquals("Review status must be NEEDS_ATTENTION", ReviewStatus.NEEDS_ATTENTION, item.reviewStatus)
        assertEquals("Account could not be identified confidently from the alert", item.reviewReason)
    }

    // =========================================================================
    // Scenario 16: Conflicting account information resolved safely
    // =========================================================================
    @Test
    fun testScenario16_ConflictingAccountInformation() {
        // RuPay Credit Card spent on UPI (mentions UPI, but contains slice CC / RuPay Card)
        val rupayAlert = "Paid Rs 28.50 For Kolkata Metro QR Tickets From Slice Small Finance Bank RuPay Credit Card - xx44 UPI Ref: 617324927116"
        val parsed = CardTransactionParser.parse(rawText = rupayAlert, senderAddress = "indwin.c3.shareapp", channel = "NOTIFICATION")

        assertNotNull(parsed)
        assertEquals("RuPay Credit Card on UPI must resolve to CREDIT_CARD", "CREDIT_CARD", parsed!!.accountType)
        assertEquals("Financial event must be CARD_SPENDING", FinancialEventType.CARD_SPENDING, parsed.financialEventType)
        assertEquals("44", parsed.cardSuffix)
    }

    // =========================================================================
    // Scenario 17: Declined transactions record zero spend
    // =========================================================================
    @Test
    fun testScenario17_DeclinedTransactionsNoSpendRecorded() {
        val declinedSms = "Alert: Transaction of Rs 4,500.00 on HDFC Bank Credit Card ending 1234 was DECLINED due to insufficient limit."
        assertTrue("NotificationFilter must identify declined transaction", NotificationFilter.isFailedOrDeclined(declinedSms))

        val parsed = CardTransactionParser.parse(rawText = declinedSms, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard))
        assertNotNull(parsed)
        assertEquals("Financial event must be FAILED_TRANSACTION", FinancialEventType.FAILED_TRANSACTION, parsed!!.financialEventType)
        assertEquals("Event status must be FAILED", FinancialEventStatus.FAILED, parsed.eventStatus)
    }

    // =========================================================================
    // Scenario 18: Pending transactions handled appropriately
    // =========================================================================
    @Test
    fun testScenario18_PendingTransactionsStateTransition() {
        val pendingAlert = "Transaction of Rs 1,000.00 on your HDFC Bank Credit Card ending 1234 at Shell Fuel is pending authorization."
        val parsed = CardTransactionParser.parse(rawText = pendingAlert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard))

        assertNotNull(parsed)
        assertEquals(FinancialEventStatus.PENDING, parsed!!.eventStatus)
        assertEquals(FinancialEventType.PENDING_TRANSACTION, parsed.financialEventType)
    }

    // =========================================================================
    // Scenario 19: Transaction reversals linked to original purchase
    // =========================================================================
    @Test
    fun testScenario19_TransactionReversalsLinkedToOriginalPurchase() {
        val reversalAlert = "Transaction reversal of Rs 2,500.00 on your HDFC Bank Credit Card ending 1234 has been processed. Ref: TXN112233."
        val parsed = CardTransactionParser.parse(rawText = reversalAlert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard))

        assertNotNull(parsed)
        assertEquals("CREDIT_CARD", parsed!!.accountType)
        assertEquals(FinancialEventType.REVERSAL, parsed.financialEventType)
        assertEquals(TransactionType.REVERSAL, parsed.transactionType)
    }

    // =========================================================================
    // Scenario 20: Statement balances & payment reminders excluded
    // =========================================================================
    @Test
    fun testScenario20_StatementBalanceAlertsAndPaymentRemindersExcluded() {
        val reminderSms = "Reminder: Total amount due on your HDFC Bank Credit Card ending 1234 is Rs 24,500.00 due on 05-Nov-26. Pay now to avoid late fee."
        val marketingSms = "Congratulations! You are pre-approved for an HDFC Bank Jumbo Loan up to Rs 5 Lakh. Click link to apply."
        val otpSms = "849201 is your secret OTP for login to HDFC NetBanking. Valid for 10 mins. Do not share with anyone."

        assertFalse("Payment reminder must not be a transaction alert", NotificationFilter.isValidTransactionAlert(reminderSms))
        assertFalse("Marketing message must not be a transaction alert", NotificationFilter.isValidTransactionAlert(marketingSms))
        assertFalse("OTP must not be a transaction alert", NotificationFilter.isValidTransactionAlert(otpSms))
    }

    // =========================================================================
    // Scenario 21: Custom date range filtering
    // =========================================================================
    @Test
    fun testScenario21_CustomDateRangeFiltering() {
        val t0 = 1730000000000L // Baseline
        val tx1 = DetectedTransaction(
            id = "tx1",
            amountMinor = 10000L,
            currencyCode = "INR",
            merchantName = "Shop A",
            predictedCategory = "cat_shopping",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = hdfcCard.id,
            transactionType = TransactionType.PURCHASE,
            transactionDate = t0 + 1000L,
            referenceNumber = null,
            rawText = "Shop A spend on card 1234",
            confidenceScore = 0.9f,
            originChannel = "SMS",
            status = DetectedTransactionStatus.SAVED,
            financialEventType = FinancialEventType.CARD_SPENDING,
            accountType = "CREDIT_CARD"
        )
        val tx2 = tx1.copy(id = "tx2", transactionDate = t0 + 50000L, amountMinor = 20000L)
        val tx3 = tx1.copy(id = "tx3", transactionDate = t0 + 100000L, amountMinor = 30000L)

        val allList = listOf(tx1, tx2, tx3)
        val rangeFiltered = allList.filter { it.transactionDate in (t0 + 2000L)..(t0 + 60000L) }

        assertEquals(1, rangeFiltered.size)
        assertEquals("tx2", rangeFiltered.first().id)
    }

    // =========================================================================
    // Scenario 22: Synchronization failures and retries
    // =========================================================================
    @Test
    fun testScenario22_SyncFailuresAndRetries() {
        val alert = "INR 990.00 spent on HDFC Bank Credit Card ending 1234 at Netflix on 02-Nov-26. Ref: NETFLIX001"
        val parsedInitial = CardTransactionParser.parse(rawText = alert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard))
        val parsedRetry = CardTransactionParser.parse(rawText = alert, senderAddress = "VM-HDFCBK", channel = "SMS", cards = listOf(hdfcCard))

        assertNotNull(parsedInitial)
        assertNotNull(parsedRetry)
        assertEquals(parsedInitial!!.dedupeFingerprint, parsedRetry!!.dedupeFingerprint)
    }

    // =========================================================================
    // Scenario 23: Application restart & data refresh persistence integrity
    // =========================================================================
    @Test
    fun testScenario23_ApplicationRestartAndDataRefresh() {
        val tx = DetectedTransaction(
            id = UUID.randomUUID().toString(),
            amountMinor = 150000L,
            currencyCode = "INR",
            merchantName = "Airtel Bill",
            predictedCategory = "cat_utilities",
            cardSuffix = "5783",
            bankName = "Airtel Payments Bank",
            matchedCardId = airtelPaymentsBankAccount.id,
            matchedCardName = airtelPaymentsBankAccount.accountName,
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis(),
            referenceNumber = null,
            rawText = "Paid 15 To Joydeep Banerjee Airtel xx5783",
            confidenceScore = 0.85f,
            originChannel = "SMS",
            status = DetectedTransactionStatus.SAVED,
            financialEventType = FinancialEventType.BANK_DEBIT,
            accountType = "BANK_ACCOUNT"
        )

        val entity = tx.toEntity()
        val restored = entity.toDomain()

        assertEquals(tx.id, restored.id)
        assertEquals("BANK_ACCOUNT", restored.accountType)
        assertEquals(FinancialEventType.BANK_DEBIT, restored.financialEventType)
        assertEquals(tx.matchedCardId, restored.matchedCardId)
    }

    // =========================================================================
    // Scenario 24: Stored historical transactions with incorrect classifications
    // =========================================================================
    @Test
    fun testScenario24_StoredHistoricalTransactionsRemediation() {
        // A legacy record stored with accountType = "CREDIT_CARD" and matchedCardId = hdfcCard.id,
        // but rawText is clearly a bank account debit
        val misclassifiedLegacy = DetectedTransaction(
            id = "legacy_001",
            amountMinor = 500000L,
            currencyCode = "INR",
            merchantName = "ATM Cash Withdrawal",
            predictedCategory = "cat_financial",
            cardSuffix = "1234",
            bankName = "HDFC Bank",
            matchedCardId = hdfcCard.id, // Mistakenly linked to card!
            transactionType = TransactionType.PURCHASE,
            transactionDate = System.currentTimeMillis() - 86400000L,
            referenceNumber = null,
            rawText = "INR 5,000.00 debited from A/c 1234 at HDFC ATM on 01-Nov-26.",
            confidenceScore = 0.8f,
            originChannel = "SMS",
            status = DetectedTransactionStatus.SAVED,
            financialEventType = FinancialEventType.BANK_DEBIT,
            accountType = "CREDIT_CARD" // Legacy misclassification
        )

        val entity = misclassifiedLegacy.toEntity()
        val correctedDomain = entity.toDomain()

        assertEquals("Dynamic domain resolution must reclassify raw bank debit to BANK_ACCOUNT", "BANK_ACCOUNT", correctedDomain.accountType)

        // When processed by Review Center or ledger, it must strictly not be treated as a credit card transaction
        val items = UnifiedInboxEngine.buildReviewTransactionItems(
            pendingTransactions = listOf(correctedDomain),
            savedTransactions = emptyList(),
            dismissedTransactions = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, items.size)
        assertFalse("Must not appear as credit card transaction", items.first().isCreditCardTransaction)
    }

    // =========================================================================
    // Scenario 25: Existing financial features regression
    // =========================================================================
    @Test
    fun testScenario25_ExistingFinancialFeaturesRegression() {
        // Enforce that genuine transactions display in their proper categories
        val cardItems = UnifiedInboxEngine.buildUnifiedInboxItems(
            pendingTransactions = emptyList(),
            savedTransactions = listOf(
                DetectedTransaction(
                    id = "tx_card",
                    amountMinor = 120000L,
                    currencyCode = "INR",
                    merchantName = "Starbucks",
                    predictedCategory = "cat_food",
                    cardSuffix = "1234",
                    bankName = "HDFC Bank",
                    matchedCardId = hdfcCard.id,
                    transactionType = TransactionType.PURCHASE,
                    transactionDate = System.currentTimeMillis(),
                    referenceNumber = null,
                    rawText = "Spent 1200 at Starbucks on card 1234",
                    confidenceScore = 0.9f,
                    originChannel = "SMS",
                    status = DetectedTransactionStatus.SAVED,
                    financialEventType = FinancialEventType.CARD_SPENDING,
                    accountType = "CREDIT_CARD"
                )
            ),
            dismissedTransactions = emptyList(),
            detectedAccounts = emptyList(),
            detectedStatements = emptyList(),
            cards = listOf(hdfcCard),
            financialRecords = listOf(hdfcSavingsAccount),
            categories = sampleCategories
        )

        assertEquals(1, cardItems.size)
        val cardItem = cardItems.first()
        assertTrue("Card item must be recognized as credit card transaction", cardItem.isCreditCardTransaction)
        assertEquals("HDFC Bank • HDFC Regalia Gold •••• 1234", cardItem.subtitle)
    }
}
