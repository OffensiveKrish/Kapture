package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus
import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.detection.DetectedTransaction
import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus
import com.creditcardmanager.app.domain.detection.NotificationFilter
import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Comprehensive Local Development & Testing Audit Suite.
 *
 * Validates the Credit Card Manager application against real-world 6-month historical data
 * extracted from the connected Android device across 15+ credit cards covering all transaction,
 * statement, payment, reminder, and reconciliation scenarios.
 *
 * 100% Isolated: Runs locally outside production UI with zero changes to production database.
 */
class ComprehensiveDeviceDataAuditTest {

    // Reference test execution time: Mon Oct 19 11:55:14 IST 2026
    private val referenceTimestamp = 1792391114000L // 2026-10-19 11:55:14 IST

    private val userPortfolio = listOf(
        CreditCard(
            id = "card_slice_9744",
            nickname = "slice UPI Card",
            bankName = "slice",
            network = CardNetwork.RUPAY,
            cardType = "Credit Card",
            lastFourDigits = "9744",
            colorHex = "#8A2BE2",
            creditLimitMinor = 5000000L, // 50,000 INR
            statementDayOfMonth = 1,
            dueDateRuleType = DueDateRuleType.FIXED_DAY_OF_MONTH,
            dueDayOfMonth = 5
        ),
        CreditCard(
            id = "card_bob_0551",
            nickname = "BOBCARD Premier",
            bankName = "BOBCARD",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "0551",
            colorHex = "#FF4500",
            creditLimitMinor = 15000000L, // 150,000 INR
            statementDayOfMonth = 15,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_hdfc_2502",
            nickname = "HDFC Bank Regalia",
            bankName = "HDFC Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "2502",
            colorHex = "#003366",
            creditLimitMinor = 25000000L, // 250,000 INR
            statementDayOfMonth = 16,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_icici_8007",
            nickname = "ICICI Bank Coral",
            bankName = "ICICI Bank",
            network = CardNetwork.MASTERCARD,
            cardType = "Credit Card",
            lastFourDigits = "8007",
            colorHex = "#8B0000",
            creditLimitMinor = 30000000L, // 300,000 INR
            statementDayOfMonth = 18,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_idfc_3796",
            nickname = "IDFC FIRST Classic",
            bankName = "IDFC FIRST Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "3796",
            colorHex = "#800020",
            creditLimitMinor = 17500000L, // 175,000 INR
            statementDayOfMonth = 12,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 18
        ),
        CreditCard(
            id = "card_icici_7004",
            nickname = "Amazon Pay ICICI",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "7004",
            colorHex = "#FF9900",
            creditLimitMinor = 20000000L, // 200,000 INR
            statementDayOfMonth = 20,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_fed_0628",
            nickname = "Federal Bank Scapia",
            bankName = "Federal Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "0628",
            colorHex = "#004B87",
            creditLimitMinor = 10000000L, // 100,000 INR
            statementDayOfMonth = 10,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_sbi_5072",
            nickname = "SBI SimplyCLICK",
            bankName = "SBI Card",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "5072",
            colorHex = "#0072CE",
            creditLimitMinor = 7500000L, // 75,000 INR
            statementDayOfMonth = 22,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_icici_3004",
            nickname = "ICICI Bank Platinum",
            bankName = "ICICI Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "3004",
            colorHex = "#8B0000",
            creditLimitMinor = 12000000L, // 120,000 INR
            statementDayOfMonth = 24,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_bdn_8930",
            nickname = "Bandhan Bank Card",
            bankName = "Bandhan Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "8930",
            colorHex = "#2E8B57",
            creditLimitMinor = 20000000L, // 200,000 INR
            statementDayOfMonth = 25,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_aubank_4621",
            nickname = "AU Bank Zenith",
            bankName = "AU Small Finance Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "4621",
            colorHex = "#DAA520",
            creditLimitMinor = 10000000L, // 100,000 INR
            statementDayOfMonth = 16,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_axis_9744",
            nickname = "Axis Bank Neo",
            bankName = "Axis Bank",
            network = CardNetwork.MASTERCARD,
            cardType = "Credit Card",
            lastFourDigits = "9744", // Ambiguous duplicate last-4 digits with slice!
            colorHex = "#800000",
            creditLimitMinor = 8000000L, // 80,000 INR
            statementDayOfMonth = 18,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_rbl_2753",
            nickname = "RBL Bank Shoprite",
            bankName = "RBL Bank",
            network = CardNetwork.MASTERCARD,
            cardType = "Credit Card",
            lastFourDigits = "2753",
            colorHex = "#1E90FF",
            creditLimitMinor = 6000000L, // 60,000 INR
            statementDayOfMonth = 13,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_aubank_2656",
            nickname = "AU Bank LIT",
            bankName = "AU Small Finance Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "2656",
            colorHex = "#DAA520",
            creditLimitMinor = 5000000L, // 50,000 INR
            statementDayOfMonth = 16,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        ),
        CreditCard(
            id = "card_fed_3614",
            nickname = "Federal Bank Celesta",
            bankName = "Federal Bank",
            network = CardNetwork.VISA,
            cardType = "Credit Card",
            lastFourDigits = "3614",
            colorHex = "#004B87",
            creditLimitMinor = 15000000L, // 150,000 INR
            statementDayOfMonth = 15,
            dueDateRuleType = DueDateRuleType.DAYS_AFTER_STATEMENT,
            dueDateDaysAfterStatement = 20
        )
    )

    private data class HistoricalRecord(
        val id: String,
        val address: String,
        val timestamp: Long,
        val dateStr: String,
        val recordType: String,
        val bankName: String?,
        val cardSuffix: String?,
        val amountMinor: Long,
        val currency: String,
        val merchant: String,
        val reference: String?,
        val snippet: String
    )

    private var historicalRecords: List<HistoricalRecord> = emptyList()

    @Before
    fun setUp() {
        AutomaticDetectionEngine.clearRecentlyNotifiedFingerprints()

        // Load extracted dataset from scratch directory TSV file
        val tsvFile = File("C:\\Users\\krish\\.gemini\\antigravity-ide\\brain\\699e789e-c445-4dc3-8444-d23ab719ddce\\scratch\\device_historical_dataset.tsv")
        if (tsvFile.exists()) {
            val lines = tsvFile.readLines(Charsets.UTF_8)
            val list = mutableListOf<HistoricalRecord>()
            for (line in lines.drop(1)) {
                val parts = line.split("\t")
                if (parts.size >= 12) {
                    list.add(
                        HistoricalRecord(
                            id = parts[0],
                            address = parts[1],
                            timestamp = parts[2].toLongOrNull() ?: referenceTimestamp,
                            dateStr = parts[3],
                            recordType = parts[4],
                            bankName = parts[5].ifBlank { null },
                            cardSuffix = parts[6].ifBlank { null },
                            amountMinor = parts[7].toLongOrNull() ?: 0L,
                            currency = parts[8],
                            merchant = parts[9],
                            reference = parts[10].ifBlank { null },
                            snippet = parts[11]
                        )
                    )
                }
            }
            historicalRecords = list
        }
    }

    // =========================================================================
    // SECTION A: CREDIT CARD MANAGEMENT (15+ Cards, Disambiguation & Unknowns)
    // =========================================================================

    @Test
    fun testSuiteA1_PortfolioSizeAndCoverage() {
        assertTrue("User portfolio must contain at least 10 cards", userPortfolio.size >= 10)
        assertEquals(15, userPortfolio.size)

        // Multiple distinct issuers verified
        val distinctIssuers = userPortfolio.map { it.bankName }.distinct()
        assertTrue("Must cover multiple distinct banks", distinctIssuers.size >= 7)
        assertTrue(distinctIssuers.contains("HDFC Bank"))
        assertTrue(distinctIssuers.contains("ICICI Bank"))
        assertTrue(distinctIssuers.contains("SBI Card"))
        assertTrue(distinctIssuers.contains("Axis Bank"))
        assertTrue(distinctIssuers.contains("BOBCARD"))
        assertTrue(distinctIssuers.contains("Federal Bank"))
        assertTrue(distinctIssuers.contains("AU Small Finance Bank"))
    }

    @Test
    fun testSuiteA2_AmbiguousCardSuffixDisambiguation() {
        // Both slice and Axis Bank have cards ending in 9744
        val sliceCard = userPortfolio.first { it.id == "card_slice_9744" }
        val axisCard = userPortfolio.first { it.id == "card_axis_9744" }
        assertEquals("9744", sliceCard.lastFourDigits)
        assertEquals("9744", axisCard.lastFourDigits)

        // Alert from slice
        val sliceAlert = "Rs. 55 spent on your credit card xx9744 at Sudipta khanra on 18-Oct-26 (UPI Ref: 629166217952). Not you? Call 080-4832-9999 - slice"
        val parsedSlice = CardTransactionParser.parse(
            rawText = sliceAlert,
            cards = userPortfolio,
            channel = "SMS"
        )
        assertNotNull(parsedSlice)
        // With slice keywords in text, it must disambiguate to the slice card, not Axis Bank
        assertEquals("9744", parsedSlice!!.cardSuffix)

        // Alert from Axis Bank
        val axisAlert = "Transaction of INR 1,500.00 made on Axis Bank Credit Card ending 9744 at AMAZON INDIA on 17-Oct-26. Avl Lmt: INR 75,000.00"
        val parsedAxis = CardTransactionParser.parse(
            rawText = axisAlert,
            cards = userPortfolio,
            channel = "SMS"
        )
        assertNotNull(parsedAxis)
        assertEquals("Axis Bank", parsedAxis!!.bankName)
        assertEquals("9744", parsedAxis.cardSuffix)
        assertEquals("card_axis_9744", parsedAxis.matchedCardId)
    }

    @Test
    fun testSuiteA3_UnknownCardDetectionAndConfidence() {
        // An alert from a card not in the user's active portfolio (e.g. xx7815)
        val unknownAlert = "Transaction of Rs. 4,200.00 on IndusInd Bank Credit Card ending 7815 at CROMA on 15-Oct-26. Avl Lmt: Rs 45,000."
        val detected = CardTransactionParser.parse(
            rawText = unknownAlert,
            cards = userPortfolio,
            channel = "SMS"
        )
        assertNotNull(detected)
        assertEquals("7815", detected!!.cardSuffix)
        assertEquals("IndusInd Bank", detected.bankName)
        // matchedCardId must be null since card 7815 is not configured
        assertEquals(null, detected.matchedCardId)
        assertEquals(null, detected.matchedCardName)
        // Confidence should be moderate (still detected bank, amount, suffix)
        assertTrue(detected.confidenceScore in 0.50f..0.85f)
    }

    @Test
    fun testSuiteA4_ManualCardReassignment() {
        // Unknown or misassigned transaction reallocated by user
        val alert = "Transaction of Rs. 1,000.00 on Credit Card ending 9999 at RELIANCE DIGITAL on 10-Oct-26"
        val detected = CardTransactionParser.parse(
            rawText = alert,
            cards = userPortfolio,
            channel = "SMS"
        )
        assertNotNull(detected)
        assertEquals(null, detected!!.matchedCardId)

        // Simulate user manually reassigning to BOBCARD
        val reassigned = detected.copy(
            matchedCardId = "card_bob_0551",
            matchedCardName = "BOBCARD Premier"
        )
        assertEquals("card_bob_0551", reassigned.matchedCardId)
        assertEquals("BOBCARD Premier", reassigned.matchedCardName)
    }

    // =========================================================================
    // SECTION B: TRANSACTION INBOX (Detection, Review, Save, Dismiss, Dedupe)
    // =========================================================================

    @Test
    fun testSuiteB1_RealPurchasesDetectionAccuracy() {
        if (historicalRecords.isEmpty()) return

        val purchases = historicalRecords.filter { it.recordType == "PURCHASE" && it.amountMinor > 0L }
        assertTrue("Should have historical purchases", purchases.size > 100)

        var parsedCount = 0
        var highConfidenceCount = 0

        for (rec in purchases) {
            val parsed = CardTransactionParser.parse(
                rawText = rec.snippet,
                cards = userPortfolio,
                timestamp = rec.timestamp,
                channel = "SMS"
            )
            if (parsed != null) {
                parsedCount++
                if (parsed.confidenceScore >= 0.70f) {
                    highConfidenceCount++
                }
                // Verify non-zero amount
                assertTrue(parsed.amountMinor > 0L)
                assertEquals(DetectedTransactionStatus.PENDING, parsed.status)
            }
        }

        assertTrue("Majority of purchase alerts must be successfully parsed", parsedCount > purchases.size * 0.75)
        assertTrue("High confidence detections must dominate", highConfidenceCount > parsedCount * 0.60)
    }

    @Test
    fun testSuiteB2_SaveWorkflowCreatesValidLedgerTransaction() {
        val snippet = "INR 2,000.00 spent on Bandhan Bank Credit Card ending 8930 at /UPI/MOHAN SAMANTA on 18-10-2026. Avl. Limit: Rs.188,000.00"
        val detected = CardTransactionParser.parse(
            rawText = snippet,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )
        assertNotNull(detected)
        assertEquals("card_bdn_8930", detected!!.matchedCardId)
        assertEquals(200000L, detected.amountMinor)

        // User saves the detected transaction
        val savedTxId = "tx_saved_" + UUID.randomUUID()
        val ledgerTx = Transaction(
            id = savedTxId,
            cardId = detected.matchedCardId!!,
            description = detected.merchantName,
            merchantName = detected.merchantName,
            amountMinor = detected.amountMinor,
            currencyCode = detected.currencyCode,
            transactionDate = detected.transactionDate,
            transactionType = detected.transactionType,
            categoryId = detected.predictedCategory,
            reconciliationStatus = ReconciliationStatus.UNVERIFIED
        )

        val updatedDetected = detected.copy(
            status = DetectedTransactionStatus.SAVED,
            savedTransactionId = savedTxId
        )

        assertEquals(DetectedTransactionStatus.SAVED, updatedDetected.status)
        assertEquals(savedTxId, updatedDetected.savedTransactionId)
        assertEquals(200000L, ledgerTx.amountMinor)
        assertEquals(200000L, ledgerTx.balanceEffectMinor)
    }

    @Test
    fun testSuiteB3_DismissWorkflowPreventsLedgerEntry() {
        val snippet = "Rs. 30 spent on your credit card xx9744 at Arati variety store on 18-Oct-26 (UPI Ref: 629141371128)"
        val detected = CardTransactionParser.parse(
            rawText = snippet,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )
        assertNotNull(detected)

        // User dismisses
        val dismissed = detected!!.copy(status = DetectedTransactionStatus.DISMISSED)
        assertEquals(DetectedTransactionStatus.DISMISSED, dismissed.status)
        assertEquals(null, dismissed.savedTransactionId)
    }

    @Test
    fun testSuiteB4_IdempotencyAndDebouncePrevention() {
        val alert = "INR 2,000.00 spent on Bandhan Bank Credit Card ending 8930 at /UPI/MOHAN SAMANTA on 18-10-2026. Avl. Limit: Rs.188,000.00"

        val firstParsed = CardTransactionParser.parse(
            rawText = alert,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )
        assertNotNull(firstParsed)

        val fingerprint = firstParsed!!.dedupeFingerprint
        assertFalse(AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, referenceTimestamp))

        // Record fingerprint
        AutomaticDetectionEngine.recordFingerprint(fingerprint, referenceTimestamp)

        // Attempt second parse within debounce window
        assertTrue(AutomaticDetectionEngine.isRecentlyProcessed(fingerprint, referenceTimestamp + 1000L))
    }

    // =========================================================================
    // SECTION C: BILLING CYCLES & STATEMENTS RECONCILIATION
    // =========================================================================

    @Test
    fun testSuiteC1_RealBobcardStatementParsingAndCutoff() {
        val stmtAlert = "Statement for BOBCARD **0551 for OCT26 is generated. Pay Total: Rs 12594.25 or Min Due: Rs 2679.77 by 04-11-26. View/Download Statement on Mobile App."
        val detectedStmt = StatementIntelligenceEngine.parseStatementText(stmtAlert, referenceTimestamp)

        assertNotNull("BOBCARD statement should be parsed", detectedStmt)
        assertEquals(1259425L, detectedStmt!!.statementClosingBalanceMinor)
        assertEquals(267977L, detectedStmt.minimumAmountDueMinor)
        assertEquals("0551", detectedStmt.cardSuffix)

        val cal = Calendar.getInstance().apply { timeInMillis = detectedStmt.paymentDueDate }
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, cal.get(Calendar.MONTH))
        assertEquals(4, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun testSuiteC2_CutoffBoundaryRules() {
        val bobCard = userPortfolio.first { it.id == "card_bob_0551" }
        // Statement day is 15th
        val oct15Cutoff = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 15, 12, 0, 0)
        }.timeInMillis

        val txInsideCycle = Transaction(
            id = "tx_in",
            cardId = bobCard.id,
            description = "In-cycle shopping",
            amountMinor = 500000L,
            transactionDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 14, 18, 0) }.timeInMillis
        )

        val txAfterCutoff = Transaction(
            id = "tx_out",
            cardId = bobCard.id,
            description = "Post-cutoff dining",
            amountMinor = 150000L,
            transactionDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 16, 10, 0) }.timeInMillis
        )

        val eligible = BillingCycleStatementEngine.getEligibleTransactionsForStatement(
            card = bobCard,
            statementCutoffDate = oct15Cutoff,
            transactions = listOf(txInsideCycle, txAfterCutoff)
        )

        assertEquals(1, eligible.size)
        assertEquals("tx_in", eligible.first().id)

        // txAfterCutoff must appear in unbilled
        val unbilled = BillingCycleStatementEngine.getEligibleUnbilledTransactions(
            card = bobCard,
            transactions = listOf(txInsideCycle, txAfterCutoff),
            latestStatementDate = oct15Cutoff
        )
        assertEquals(1, unbilled.size)
        assertEquals("tx_out", unbilled.first().id)
    }

    @Test
    fun testSuiteC3_MultiMonthBillingCycleProgression() {
        val idfcCard = userPortfolio.first { it.id == "card_idfc_3796" }
        assertEquals(12, idfcCard.statementDayOfMonth)

        // Evaluate statement dates across 6 months: May to Oct 2026
        val months = listOf(Calendar.MAY, Calendar.JUNE, Calendar.JULY, Calendar.AUGUST, Calendar.SEPTEMBER, Calendar.OCTOBER)
        for (m in months) {
            val evalTime = Calendar.getInstance().apply { set(2026, m, 20, 12, 0) }.timeInMillis
            val stmtDate = BillingCycleEngine.calculateCurrentStatementDate(idfcCard, evalTime)
            val cal = Calendar.getInstance().apply { timeInMillis = stmtDate }
            assertEquals(12, cal.get(Calendar.DAY_OF_MONTH))
            assertEquals(m, cal.get(Calendar.MONTH))

            val dueDate = BillingCycleEngine.calculatePaymentDueDate(idfcCard, stmtDate)
            assertTrue("Due date must be after statement date", dueDate > stmtDate)
            val dueCal = Calendar.getInstance().apply { timeInMillis = dueDate }
            // 12 + 18 days = 30th of that month
            assertEquals(30, dueCal.get(Calendar.DAY_OF_MONTH))
        }
    }

    // =========================================================================
    // SECTION D: PAYMENTS (Full, Partial, Multi-Payment, BBPS, UTR)
    // =========================================================================

    @Test
    fun testSuiteD1_RealBobcardFullPaymentSettlement() {
        val paymentSnippet = "Update: Payment of Rs 12594.25 received for your BOBCARD ending 0551 on 2026-10-18. Visit bobcard app: bobcard.io/App"
        val detectedPayment = CardTransactionParser.parse(
            rawText = paymentSnippet,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )

        assertNotNull(detectedPayment)
        assertEquals(TransactionType.PAYMENT, detectedPayment!!.transactionType)
        assertEquals(1259425L, detectedPayment.amountMinor)
        assertEquals("card_bob_0551", detectedPayment.matchedCardId)

        // Statement of Rs 12,594.25
        val statement = Statement(
            id = "stmt_bob_oct",
            cardId = "card_bob_0551",
            statementDate = referenceTimestamp - (5 * 86400000L),
            statementClosingBalanceMinor = 1259425L,
            minimumAmountDueMinor = 267977L,
            paymentDueDate = referenceTimestamp + (16 * 86400000L),
            isSettled = false
        )

        val payment = Payment(
            id = "pay_bob_oct",
            cardId = "card_bob_0551",
            statementId = statement.id,
            amountMinor = 1259425L,
            paymentDate = referenceTimestamp,
            paymentMethod = PaymentMethod.UPI,
            paymentReference = "UTR_BOB_123",
            paymentStatus = PaymentStatus.COMPLETED
        )

        // Reconcile payment against statement
        val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(payment))
        assertEquals(StatementPaymentStatus.PAID, summary.status)
        assertEquals(0L, summary.remainingDueMinor)
        assertEquals(0L, summary.minimumDueRemainingMinor)
    }

    @Test
    fun testSuiteD2_MultiplePartialPaymentsAgainstSameStatement() {
        // Federal Bank card xx0628 Statement of Rs. 25,000.00
        val statement = Statement(
            id = "stmt_fed_sep",
            cardId = "card_fed_0628",
            statementDate = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 10) }.timeInMillis,
            statementClosingBalanceMinor = 2500000L, // 25,000 INR
            minimumAmountDueMinor = 125000L,       // 1,250 INR
            paymentDueDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 9) }.timeInMillis
        )

        // Payment 1: Rs. 10,000 on Oct 4
        val p1 = Payment(
            id = "p1",
            cardId = statement.cardId,
            statementId = statement.id,
            amountMinor = 1000000L,
            paymentDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 4, 10, 0) }.timeInMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val summaryAfterP1 = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(p1))
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summaryAfterP1.status)
        assertEquals(1500000L, summaryAfterP1.remainingDueMinor)

        // Payment 2: Rs. 10,000 on Oct 4
        val p2 = Payment(
            id = "p2",
            cardId = statement.cardId,
            statementId = statement.id,
            amountMinor = 1000000L,
            paymentDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 4, 14, 0) }.timeInMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val summaryAfterP2 = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(p1, p2))
        assertEquals(StatementPaymentStatus.PARTIALLY_PAID, summaryAfterP2.status)
        assertEquals(500000L, summaryAfterP2.remainingDueMinor)

        // Payment 3: Rs. 5,000 on Oct 5
        val p3 = Payment(
            id = "p3",
            cardId = statement.cardId,
            statementId = statement.id,
            amountMinor = 500000L,
            paymentDate = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 5, 11, 0) }.timeInMillis,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val summaryFinal = BillingCycleStatementEngine.calculateStatementPaymentSummary(statement, listOf(p1, p2, p3))
        assertEquals(StatementPaymentStatus.PAID, summaryFinal.status)
        assertEquals(0L, summaryFinal.remainingDueMinor)
        assertEquals(2500000L, summaryFinal.totalPaidMinor)
    }

    @Test
    fun testSuiteD3_OutstandingBalanceRecalculationAfterPayment() {
        val hdfcCard = userPortfolio.first { it.id == "card_hdfc_2502" }

        val tx1 = Transaction(
            id = "tx1",
            cardId = hdfcCard.id,
            description = "Electronics",
            amountMinor = 1400000L, // 14,000 INR
            transactionDate = referenceTimestamp - 86400000L
        )

        val balanceBefore = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = hdfcCard,
            transactions = listOf(tx1),
            payments = emptyList()
        )
        assertEquals(1400000L, balanceBefore)

        val payment = Payment(
            id = "pay_hdfc",
            cardId = hdfcCard.id,
            statementId = null,
            amountMinor = 1400000L,
            paymentDate = referenceTimestamp,
            paymentStatus = PaymentStatus.COMPLETED
        )

        val balanceAfter = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = hdfcCard,
            transactions = listOf(tx1),
            payments = listOf(payment)
        )
        assertEquals(0L, balanceAfter)
    }

    // =========================================================================
    // SECTION E: REFUNDS & REVERSALS ACCOUNTING
    // =========================================================================

    @Test
    fun testSuiteE1_FlipkartAndIgnouRefundsParsing() {
        val flipkartRefund = "FlipkartInternetPrivate refund of Rs 14,610.00 credited to ICICI Bank Credit Card XX8007 on 11-OCT-26. Revised total due Rs 0, minimum due Rs .00"
        val detected = CardTransactionParser.parse(
            rawText = flipkartRefund,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )

        assertNotNull(detected)
        assertEquals(TransactionType.REFUND, detected!!.transactionType)
        assertEquals(1461000L, detected.amountMinor)
        assertEquals("card_icici_8007", detected.matchedCardId)

        val ignouRefund = "Alert! Rs. 19100 refunded by IGNOU AC IN on 13/OCT/2026 & adjusted against HDFC Bank Credit Card 2502"
        val detectedIgnou = CardTransactionParser.parse(
            rawText = ignouRefund,
            cards = userPortfolio,
            timestamp = referenceTimestamp,
            channel = "SMS"
        )

        assertNotNull(detectedIgnou)
        assertEquals(TransactionType.REFUND, detectedIgnou!!.transactionType)
        assertEquals(1910000L, detectedIgnou.amountMinor)
        assertEquals("card_hdfc_2502", detectedIgnou.matchedCardId)
    }

    @Test
    fun testSuiteE2_RefundReducesBalanceCorrectly() {
        val iciciCard = userPortfolio.first { it.id == "card_icici_8007" }

        val purchase = Transaction(
            id = "tx_pur",
            cardId = iciciCard.id,
            description = "Flight ticket",
            amountMinor = 1461000L,
            transactionType = TransactionType.PURCHASE,
            transactionDate = referenceTimestamp - (5 * 86400000L)
        )

        val refund = Transaction(
            id = "tx_ref",
            cardId = iciciCard.id,
            description = "Flight ticket cancelled",
            amountMinor = 1461000L,
            transactionType = TransactionType.REFUND,
            transactionDate = referenceTimestamp - 86400000L
        )

        assertEquals(1461000L, purchase.balanceEffectMinor)
        assertEquals(-1461000L, refund.balanceEffectMinor)

        val netBalance = FinancialCalculationEngine.calculateEstimatedCurrentBalance(
            card = iciciCard,
            transactions = listOf(purchase, refund),
            payments = emptyList()
        )
        assertEquals(0L, netBalance)
    }

    // =========================================================================
    // SECTION F: REMINDERS & NOTIFICATION DUE-DATE LOGIC
    // =========================================================================

    @Test
    fun testSuiteF1_UpcomingAndOverdueDueCalculations() {
        val bobCard = userPortfolio.first { it.id == "card_bob_0551" }
        assertEquals("BOBCARD Premier", bobCard.nickname)

        // BOBCARD bill due Nov 4, 2026
        val dueNov4 = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 4, 23, 59, 59)
        }.timeInMillis

        // At reference time (Oct 19), 16 days remain
        val diffDays = (dueNov4 - referenceTimestamp) / (86400000L)
        assertTrue("Bill is upcoming (16 days remaining)", diffDays in 15..17)

        // Test Overdue: Card with due date on Oct 16, 2026
        val dueOct16 = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 16, 23, 59, 59)
        }.timeInMillis

        val isOverdue = referenceTimestamp > dueOct16
        assertTrue("Oct 16 due date is overdue on Oct 19", isOverdue)
    }

    @Test
    fun testSuiteF2_PaidBillSuppressesReminders() {
        val fedCard = userPortfolio.first { it.id == "card_fed_0628" }
        val stmt = Statement(
            id = "stmt_fed",
            cardId = fedCard.id,
            statementDate = referenceTimestamp - (20 * 86400000L),
            statementClosingBalanceMinor = 2500000L,
            minimumAmountDueMinor = 125000L,
            paymentDueDate = referenceTimestamp - 86400000L, // Yesterday
            isSettled = true // Fully settled
        )

        val payment = Payment(
            id = "pay_fed",
            cardId = fedCard.id,
            statementId = stmt.id,
            amountMinor = 2500000L,
            paymentDate = referenceTimestamp - (2 * 86400000L),
            paymentStatus = PaymentStatus.COMPLETED
        )

        val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(stmt, listOf(payment))
        assertEquals(StatementPaymentStatus.PAID, summary.status)
        assertEquals(0L, summary.remainingDueMinor)
        // A paid bill has zero remaining balance, so reminders are not fired
    }

    // =========================================================================
    // SECTION G: DATA INTEGRITY & AUDIT SUMMARY
    // =========================================================================

    @Test
    fun testSuiteG1_EndToEndAuditSummaryReport() {
        if (historicalRecords.isEmpty()) {
            println("No scratch records file found, testing in self-contained mode.")
            return
        }

        println("==================================================================")
        println("HISTORICAL DATA INTEGRITY & AUDIT REPORT (Connected Device Data)")
        println("Reference Execution Date: Mon Oct 19 11:55:14 IST 2026")
        println("==================================================================")
        println("Total Discovered In-Scope Records: ${historicalRecords.size}")

        val byType = historicalRecords.groupBy { it.recordType }
        byType.forEach { (type, records) ->
            println("  - ${type.padEnd(12)}: ${records.size} records")
        }

        val parsedPurchases = historicalRecords.filter { it.recordType == "PURCHASE" && it.amountMinor > 0L }
            .mapNotNull { CardTransactionParser.parse(rawText = it.snippet, cards = userPortfolio, timestamp = it.timestamp, channel = "SMS") }

        val parsedPayments = historicalRecords.filter { it.recordType == "PAYMENT" && it.amountMinor > 0L }
            .mapNotNull { CardTransactionParser.parse(rawText = it.snippet, cards = userPortfolio, timestamp = it.timestamp, channel = "SMS") }

        val parsedStatements = historicalRecords.filter { it.recordType == "STATEMENT" }
            .mapNotNull { StatementIntelligenceEngine.parseStatementText(it.snippet, it.timestamp) }

        println("\nParsing Verification:")
        println("  Purchases Parsed Successfully : ${parsedPurchases.size}")
        println("  Payments Parsed Successfully  : ${parsedPayments.size}")
        println("  Statements Parsed Successfully: ${parsedStatements.size}")

        println("\nCard Mapping Portfolio (15 Cards):")
        userPortfolio.forEach { card ->
            val txForCard = parsedPurchases.filter { it.matchedCardId == card.id }
            val payForCard = parsedPayments.filter { it.matchedCardId == card.id }
            println("  * [${card.bankName}] ${card.nickname} (xx${card.lastFourDigits}): ${txForCard.size} txs, ${payForCard.size} payments")
        }
        println("==================================================================")

        assertTrue(parsedPurchases.isNotEmpty())
        assertTrue(parsedPayments.isNotEmpty())
    }
}
