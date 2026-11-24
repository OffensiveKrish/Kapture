package com.creditcardmanager.app.domain.detection.financial

import com.creditcardmanager.app.domain.detection.AccountDetectionEngine
import com.creditcardmanager.app.domain.model.DetectedAccountType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialAccountDetectionOverhaulTest {

    @Test
    fun testDetectionOfOver20DistinctCreditCardsWithoutTruncation() {
        val testCardMessages = listOf(
            "VM-HDFCBK" to "Rs 2,450.00 spent on HDFC Bank Credit Card ending 1001 at Swiggy on 20-Oct-26.",
            "VM-ICICIB" to "Alert: INR 3,100 spent on your ICICI Bank Credit Card ending 1002 at Amazon.",
            "VK-SBICRD" to "Rs. 1,299 charged to your SBI Card ending 1003 on 19-Oct-26 at Zomato.",
            "AD-AXISBK" to "Transaction of INR 4,500 done on Axis Bank Credit Card no. XX1004.",
            "VM-KOTAKB" to "Your Kotak Credit Card ending 1005 was used for Rs 850 at Uber.",
            "BW-INDUSB" to "Spent Rs. 5,200 on IndusInd Bank Credit Card ending 1006 at Croma.",
            "VK-SCBLTD" to "Your StanChart Credit Card ending 1007 was used for Rs. 990 at Netflix.",
            "AD-HSBCBK" to "Alert: INR 12,000 spent on HSBC Credit Card ending 1008 at Apple Store.",
            "VM-RBLCRD" to "Rs. 750 spent on your RBL Bank Credit Card ending 1009 at BookMyShow.",
            "BW-YESBNK" to "Transaction of INR 1,800 on YES Bank Credit Card ending 1010 at Blinkit.",
            "AMEXIN" to "Charge of INR 15,400 approved on American Express Card ending 1011.",
            "VM-IDFCFB" to "Rs. 2,150 spent on IDFC FIRST Bank Credit Card ending 1012 at Reliance Digital.",
            "BW-FEDBNK" to "Spent Rs. 3,400 on Federal Bank Credit Card ending 1013 at Myntra.",
            "VK-AUFINA" to "AU Small Finance Bank Credit Card ending 1014 used for Rs. 620 at Apollo Pharmacy.",
            "VM-BOBCRD" to "Rs. 1,100 spent on BOB Credit Card ending 1015 at Shell Petrol.",
            "AD-PNBSMS" to "PNB Credit Card ending 1016 charged Rs. 4,300 at BigBasket.",
            "VM-CANBNK" to "Canara Bank Credit Card ending 1017 debited by Rs. 890 at Starbucks.",
            "BW-UBISMS" to "Union Bank Credit Card ending 1018 spent Rs. 2,750 at MakeMyTrip.",
            "AD-DBSBNK" to "Transaction of INR 6,800 on DBS Bank Credit Card ending 1019 at Agoda.",
            "VK-CITIBK" to "INR 3,200 spent on Citi Credit Card ending 1020 at Zara.",
            "VM-HDFCBK" to "Rs 7,800 spent on HDFC Bank Credit Card ending 1021 at Tata Cliq.",
            "VK-SBICRD" to "Rs. 9,450 charged to SBI Credit Card ending 1022 at Croma."
        )

        val detectedCards = mutableListOf<com.creditcardmanager.app.domain.model.DetectedAccount>()

        for ((sender, body) in testCardMessages) {
            val account = AccountDetectionEngine.parseMessageForAccount(
                sender = sender,
                body = body,
                timestamp = System.currentTimeMillis(),
                source = "SMS"
            )
            if (account != null && account.accountType == DetectedAccountType.CREDIT_CARD) {
                detectedCards.add(account)
            } else {
                println("FAILED TO DETECT: sender=$sender, body=$body, account=$account")
            }
        }

        // Deduplicate
        val uniqueCards = detectedCards.distinctBy { "${it.bankName}_${it.accountOrCardSuffix}" }

        assertEquals("Engine must successfully detect and retain all 22 distinct credit cards", 22, uniqueCards.size)
        assertTrue("Detection must support >20 cards without arbitrary caps", uniqueCards.size > 20)

        // Verify confidence level and reason are populated
        for (card in uniqueCards) {
            assertNotNull("Confidence level must be populated", card.confidenceLevel)
            assertNotNull("Detection reason must be populated", card.detectionReason)
            assertTrue("Detection reason must cite card evidence", card.detectionReason!!.contains("card", ignoreCase = true))
        }
    }

    @Test
    fun testDebitCardsStrictlyExcludedFromCreditCards() {
        val debitCardMessage = "Alert: Rs. 1,500 withdrawn from ATM using HDFC Bank Debit Card ending 4455. Avail Bal: Rs. 25,000."
        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = "VM-HDFCBK",
            body = debitCardMessage,
            timestamp = System.currentTimeMillis(),
            source = "SMS"
        )

        // Should NOT be classified as CREDIT_CARD
        if (detected != null) {
            assertFalse(
                "Debit card withdrawals must NOT be detected as credit cards",
                detected.accountType == DetectedAccountType.CREDIT_CARD
            )
        }
    }

    @Test
    fun testBankAccountIndependentDetection() {
        val bankAlert = "Dear SBI User, your A/c ending 7890 credited by Rs. 45,000 via NEFT. Avail Bal: Rs. 65,400."
        val detected = AccountDetectionEngine.parseMessageForAccount(
            sender = "SBIINB",
            body = bankAlert,
            timestamp = System.currentTimeMillis(),
            source = "SMS"
        )

        assertNotNull("Bank account alert must be identified", detected)
        assertEquals(DetectedAccountType.BANK_ACCOUNT, detected!!.accountType)
        assertEquals("7890", detected.accountOrCardSuffix)
        assertEquals(6540000L, detected.currentBalanceMinor)
        assertEquals("High", detected.confidenceLevel)
        assertTrue(detected.detectionReason!!.contains("account balance alert"))
    }

    @Test
    fun testHistoryItemWithAllCategoriesAndIncompleteSources() {
        val item = FinancialDetectionHistoryItem(
            scanType = FinancialScanType.CUSTOM_RANGE,
            startDate = 1790000000000L,
            endDate = 1792000000000L,
            dateRangeLabel = "01 Oct 2026 - 20 Oct 2026",
            status = FinancialScanStatus.COMPLETED,
            scannedCount = 150,
            detectedCount = 8,
            accountsFoundCount = 3,
            cardsFoundCount = 4,
            walletsFoundCount = 1,
            depositsFoundCount = 0,
            investmentsFoundCount = 0,
            otherFoundCount = 0,
            sourcesChecked = listOf("SMS", "App Notifications"),
            incompleteSources = listOf("Gmail Synchronization (Not Connected)"),
            categoriesChecked = listOf("Credit Cards", "Bank Accounts", "Wallets"),
            summaryMessage = "Found 4 credit cards, 3 bank accounts, 1 wallet."
        )

        assertEquals(4, item.cardsFoundCount)
        assertEquals(3, item.accountsFoundCount)
        assertEquals(1, item.walletsFoundCount)
        assertEquals(listOf("SMS", "App Notifications"), item.sourcesChecked)
        assertEquals(listOf("Gmail Synchronization (Not Connected)"), item.incompleteSources)
        assertEquals(listOf("Credit Cards", "Bank Accounts", "Wallets"), item.categoriesChecked)
    }
}
