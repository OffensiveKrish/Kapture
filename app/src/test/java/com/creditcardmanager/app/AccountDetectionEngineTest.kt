package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DetectedAccountStatus
import com.creditcardmanager.app.domain.model.DetectedAccountType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountDetectionEngineTest {

    @Test
    fun testHdfcCreditCardSmsDetection() {
        val sender = "VM-HDFCBK"
        val message = "Alert: Rs. 4,520.00 spent on HDFC Bank Credit Card ending 4321 at AMAZON on 24-OCT-26. Total Limit: Rs. 2,00,000, Avail Limit: Rs. 1,45,000."

        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = sender,
            body = message,
            timestamp = 1792850000000L,
            source = "SMS"
        )

        assertNotNull("Detected account should not be null", detected)
        assertEquals(DetectedAccountType.CREDIT_CARD, detected!!.accountType)
        assertEquals("HDFC Bank", detected.bankName)
        assertEquals("4321", detected.accountOrCardSuffix)
        assertEquals(20000000L, detected.creditLimitMinor)
        assertEquals(14500000L, detected.availableLimitMinor)
    }

    @Test
    fun testIciciEmailStatementDetection() {
        val sender = "credit_cards@icicibank.com"
        val message = "e-Statement for your ICICI Bank Credit Card ending with 8899 for billing cycle Oct 2026. Total Credit Limit: INR 1,50,000. Due date: 15-Nov-2026. Payment Due: Rs. 12,450."

        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = sender,
            body = message,
            timestamp = 1792850000000L,
            source = "EMAIL"
        )

        assertNotNull("Detected account should not be null", detected)
        assertEquals(DetectedAccountType.CREDIT_CARD, detected!!.accountType)
        assertEquals("ICICI Bank", detected.bankName)
        assertEquals("8899", detected.accountOrCardSuffix)
        assertEquals(15000000L, detected.creditLimitMinor)
        assertEquals("ICICI Bank •••• 8899", detected.suggestedNickname)
    }

    @Test
    fun testSbiBankAccountSmsDetection() {
        val sender = "SBIINB"
        val message = "Dear SBI User, your A/c ending 0987 has been credited by Rs. 50,000 on 24-Oct-26 by UPI. Avail Bal: Rs. 1,25,430."

        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = sender,
            body = message,
            timestamp = 1792850000000L,
            source = "SMS"
        )

        assertNotNull("Detected account should not be null", detected)
        assertEquals(DetectedAccountType.BANK_ACCOUNT, detected!!.accountType)
        assertEquals("State Bank of India", detected.bankName)
        assertEquals("0987", detected.accountOrCardSuffix)
        assertEquals(12543000L, detected.currentBalanceMinor)
    }

    @Test
    fun testConsolidateAndMatchExistingCardDuplicatePrevention() {
        val existingCard = CreditCard(
            id = "card_hdfc_regalia",
            nickname = "Regalia Gold",
            bankName = "HDFC Bank",
            lastFourDigits = "4321",
            creditLimitMinor = 20000000L,
            network = CardNetwork.VISA,
            statementDayOfMonth = 15,
            dueDayOfMonth = 5,
            colorHex = "#0D47A1"
        )

        val candidate1 = AccountDetectionEngine.parseCandidate(
            rawText = "Alert: Rs. 500 spent on HDFC Bank Credit Card ending 4321. Limit: Rs. 2,00,000",
            senderAddress = "VM-HDFCBK",
            timestamp = 1792850000000L
        )!!

        val candidate2 = AccountDetectionEngine.parseCandidate(
            rawText = "Alert: Rs. 1,200 spent on HDFC Bank Credit Card ending 4321. Limit: Rs. 2,00,000",
            senderAddress = "VM-HDFCBK",
            timestamp = 1792851000000L
        )!!

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate1, candidate2),
            existingCards = listOf(existingCard)
        )

        assertEquals(1, consolidated.size)
        val matched = consolidated.first()
        assertEquals(DetectedAccountStatus.EXISTING_MATCH, matched.status)
        assertEquals(existingCard.id, matched.matchedExistingCardId)
        assertEquals(2, matched.messageCount)
    }

    @Test
    fun testConsolidateAndMatchConflictOnCreditLimitUpgrade() {
        val existingCard = CreditCard(
            id = "card_icici_coral",
            nickname = "Coral Visa",
            bankName = "ICICI Bank",
            lastFourDigits = "8899",
            creditLimitMinor = 10000000L, // 1 Lakh existing
            network = CardNetwork.VISA,
            statementDayOfMonth = 18,
            dueDayOfMonth = 5,
            colorHex = "#BF360C"
        )

        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = "e-Statement for your ICICI Bank Credit Card ending 8899. Total Credit Limit: INR 1,50,000", // upgraded to 1.5 Lakh
            senderAddress = "credit_cards@icicibank.com",
            timestamp = 1792850000000L
        )!!

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = listOf(existingCard)
        )

        assertEquals(1, consolidated.size)
        val item = consolidated.first()
        assertEquals(DetectedAccountStatus.CONFLICT, item.status)
        assertEquals(existingCard.id, item.matchedExistingCardId)
        assertTrue(item.conflictDescription?.contains("Credit limit changed") == true)
    }

    @Test
    fun testConsolidateAndMatchNewCardDetection() {
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = "Alert: Rs. 2,100 spent on Axis Bank Credit Card ending 5566 at FLIPKART. Limit: Rs. 3,00,000",
            senderAddress = "AXISBK",
            timestamp = 1792850000000L
        )!!

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = emptyList()
        )

        assertEquals(1, consolidated.size)
        val item = consolidated.first()
        assertEquals(DetectedAccountStatus.NEW_DETECTED, item.status)
        assertEquals("Axis Bank", item.bankName)
        assertEquals("5566", item.accountOrCardSuffix)
        assertEquals(30000000L, item.creditLimitMinor)
    }

    @Test
    fun testRwalletIsNotBankAccountAndStaysWallet() {
        val raw = "Rs.730.00 debited from your RWallet Account on Oct 22 2026. Txn ID: 1000000. Available Balance Rs.1100.68. Indian Railway"
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "IRCTC",
            timestamp = 1792850000000L
        )
        assertNotNull(candidate)
        assertEquals(DetectedAccountType.WALLET, candidate!!.accountType)
        assertEquals("IRCTC RWallet", candidate.bankName)

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = emptyList()
        )
        assertEquals(1, consolidated.size)
        val item = consolidated.first()
        assertEquals(DetectedAccountType.WALLET, item.accountType)
        // Must NOT be BANK_ACCOUNT
        org.junit.Assert.assertNotEquals(DetectedAccountType.BANK_ACCOUNT, item.accountType)
    }

    @Test
    fun testPayzappWalletTransferDoesNotCreatePrimaryHdfcBankAccount() {
        val raw = "Rs. 199 sent from a/c xx3875 ... to PAYZAPP WALLET ... - slice"
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "slice",
            timestamp = 1792850000000L
        )
        // Even if candidate parses something, consolidation strictly rejects non-4-digit bank accounts
        val candidates = if (candidate != null) listOf(candidate) else emptyList()
        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = candidates,
            existingCards = emptyList()
        )
        // If it resulted in any bank account, it must have suffix == 3875, NOT PRIMARY or HDFC Bank
        val hdfcPrimaryBanks = consolidated.filter {
            it.accountType == DetectedAccountType.BANK_ACCOUNT &&
            (it.accountOrCardSuffix == "PRIMARY" || it.accountOrCardSuffix == "PRMR")
        }
        assertTrue("No PRIMARY bank account should exist", hdfcPrimaryBanks.isEmpty())
    }

    @Test
    fun testCorruptedSmsChargesBoDoesNotCreatePrimaryBankAccount() {
        val raw = "BOI - 11.80-... Ac XXSMSChrgsJAN-MAR26 ... .AvlBalRs 3393.53."
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "BOI",
            timestamp = 1792850000000L
        )
        val candidates = if (candidate != null) listOf(candidate) else emptyList()
        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = candidates,
            existingCards = emptyList()
        )
        val primaryBanks = consolidated.filter {
            it.accountType == DetectedAccountType.BANK_ACCOUNT &&
            (it.accountOrCardSuffix == "PRIMARY" || !it.accountOrCardSuffix.all { c -> c.isDigit() })
        }
        assertTrue("No non-numeric bank account should exist", primaryBanks.isEmpty())
    }

    @Test
    fun testBankAccountsStrictlyRequireFourNumericDigits() {
        val candidateInvalid = AccountDetectionEngine.RawDetectionCandidate(
            snippet = "Ac XXSMSChrgsJAN-MAR26 AvlBalRs 3393.53",
            senderAddress = "BOI",
            timestamp = 1792850000000L,
            bankName = "Bank of India",
            suffix = "PRIMARY",
            accountType = DetectedAccountType.BANK_ACCOUNT,
            creditLimitMinor = null,
            availableLimitMinor = null,
            balanceMinor = 339353L,
            statementDay = null,
            dueDay = null
        )
        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidateInvalid),
            existingCards = emptyList()
        )
        assertTrue("Bank accounts without 4 numeric digits must be dropped", consolidated.isEmpty())
    }

    @Test
    fun testIciciCardUsedAtFlipkartIsNotFlipkartAxis() {
        val raw = "INR 2.00 spent using ICICI Bank Card XX8007 on 07-Oct-26 on FLIPKARTPAYMENT. Avl Limit: INR 63,157.55."
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "JD-ICICIT-S",
            timestamp = 1791396412536L
        )
        assertNotNull(candidate)
        assertEquals(DetectedAccountType.CREDIT_CARD, candidate!!.accountType)
        assertEquals("ICICI Bank", candidate.bankName)
        assertEquals("8007", candidate.suffix)

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = emptyList()
        )
        assertEquals(1, consolidated.size)
        val card = consolidated.first()
        assertEquals("ICICI Bank", card.bankName)
        assertEquals("8007", card.accountOrCardSuffix)
        // Must NOT be Flipkart Axis
        org.junit.Assert.assertNotEquals("Flipkart Axis", card.suggestedNickname)
        org.junit.Assert.assertNotEquals("Flipkart Axis", card.detectedVariant?.variantName)
    }

    @Test
    fun testRblCardUsedAtAmazonPayIsNotAmazonPayIcici() {
        val raw = "INR9,900.00 spent at AMAZON PAY.. on RBL Bank credit card (2753) on 14-09-2026.AVL limit- INR19,900.00."
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "JD-RBLCRD-S",
            timestamp = 1789343090667L
        )
        assertNotNull(candidate)
        assertEquals(DetectedAccountType.CREDIT_CARD, candidate!!.accountType)
        assertEquals("RBL Bank", candidate.bankName)
        assertEquals("2753", candidate.suffix)

        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = listOf(candidate),
            existingCards = emptyList()
        )
        assertEquals(1, consolidated.size)
        val card = consolidated.first()
        assertEquals("RBL Bank", card.bankName)
        assertEquals("2753", card.accountOrCardSuffix)
        // Must NOT be Amazon Pay ICICI
        org.junit.Assert.assertNotEquals("Amazon Pay ICICI", card.suggestedNickname)
        org.junit.Assert.assertNotEquals("Amazon Pay ICICI", card.detectedVariant?.variantName)
    }

    @Test
    fun testTataNeuTransactionIdDoesNotCreateFakeHdfcCard() {
        val raw = "Hi, your HDFC BANK CREDIT CARD bill payment of Rs. 48001.00 is successful. Transaction ID BPPTNO0912868387435798528 - Team TataNeu"
        val candidate = AccountDetectionEngine.parseCandidate(
            rawText = raw,
            senderAddress = "AD-TATANU-S",
            timestamp = 1771721669905L
        )
        // Aggregator filter and transaction ID sanitization reject this
        val candidates = if (candidate != null) listOf(candidate) else emptyList()
        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = candidates,
            existingCards = emptyList()
        )
        val fakeCards = consolidated.filter { it.accountOrCardSuffix == "8528" }
        assertTrue("Transaction ID must never create a fake card ending in 8528", fakeCards.isEmpty())
    }

    @Test
    fun testAirtelAggregatorBillReminderDoesNotCreateFakeCard() {
        val rawReminder = "Hi Rhythm Kr Das, your Axis Bank Credit Card bill of Rs.32500.0 for XXXX 6778 is due on 11-Nov-26. Pay now on Airtel App i.airtel.in/x6wBawcdt7b to avoid late fees. Ignore if already paid. Thank you!"
        val candidate1 = AccountDetectionEngine.parseCandidate(
            rawText = rawReminder,
            senderAddress = "AD-AIRINF-S",
            timestamp = 1792756495426L
        )
        val rawPayment = "Axis Bank Credit Card payment for XXXX 6778 with Rs.8500.00 on 11-10-2026 is successful, Txn ID -561011175868728. Not You?Call 180023400 - Airtel Payments Bank"
        val candidate2 = AccountDetectionEngine.parseCandidate(
            rawText = rawPayment,
            senderAddress = "AX-AIRBNK-S",
            timestamp = 1791721295253L
        )
        val candidates = listOfNotNull(candidate1, candidate2)
        val consolidated = AccountDetectionEngine.consolidateAndMatch(
            candidates = candidates,
            existingCards = emptyList()
        )
        val confident = consolidated.filter { AccountDetectionEngine.isConfidentAsset(it) }
        assertTrue("Third-party Airtel bill reminders/payments for others must not create a card", confident.isEmpty())
    }
}
