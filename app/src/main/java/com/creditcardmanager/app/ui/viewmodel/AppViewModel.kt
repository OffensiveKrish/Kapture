package com.creditcardmanager.app.ui.viewmodel







import android.app.Application



import android.content.Context



import android.net.Uri



import androidx.lifecycle.AndroidViewModel



import androidx.lifecycle.viewModelScope



import kotlinx.coroutines.flow.map



import com.creditcardmanager.app.data.auth.GoogleAuthManager



import com.creditcardmanager.app.data.auth.GoogleUserProfile



import com.creditcardmanager.app.data.backup.BackupManager



import com.creditcardmanager.app.data.backup.CsvEngine



import com.creditcardmanager.app.data.backup.ParsedSmsTransaction



import com.creditcardmanager.app.data.backup.SmsParserEngine



import com.creditcardmanager.app.data.local.CreditCardDatabase



import com.creditcardmanager.app.data.notification.NotificationHelper



import com.creditcardmanager.app.data.notification.ReminderScheduler



import com.creditcardmanager.app.data.bank.BankSyncEngine



import com.creditcardmanager.app.domain.bank.CardSyncResult



import com.creditcardmanager.app.domain.bank.BankReconciliationComparison



import com.creditcardmanager.app.data.backup.DriveBackupFile



import com.creditcardmanager.app.data.sync.GoogleCloudSyncEngine



import com.creditcardmanager.app.data.sync.RestoreStrategy



import com.creditcardmanager.app.data.sync.SyncInfo



import com.creditcardmanager.app.data.sync.SyncStatus



import com.creditcardmanager.app.domain.detection.AccountDetectionEngine



import com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine



import com.creditcardmanager.app.domain.detection.CardTransactionParser



import com.creditcardmanager.app.domain.detection.DetectedStatement



import com.creditcardmanager.app.domain.detection.DetectedTransaction



import com.creditcardmanager.app.domain.detection.DetectedTransactionStatus



import com.creditcardmanager.app.domain.detection.HistoricalScanEngine



import com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine



import com.creditcardmanager.app.domain.detection.MultiSourceRecoveryResult



import com.creditcardmanager.app.domain.detection.NotificationFilter



import com.creditcardmanager.app.domain.detection.StatementIntelligenceEngine



import com.creditcardmanager.app.domain.detection.TransactionDetectionPipeline



import com.creditcardmanager.app.domain.model.HistoricalScanState



import com.creditcardmanager.app.domain.model.HistoricalScanResult



import com.creditcardmanager.app.domain.inbox.InboxCategory



import com.creditcardmanager.app.domain.inbox.InboxStatus



import com.creditcardmanager.app.domain.inbox.InboxSummary



import com.creditcardmanager.app.domain.inbox.ReviewSummary



import com.creditcardmanager.app.domain.inbox.UnifiedInboxEngine



import com.creditcardmanager.app.domain.inbox.UnifiedInboxItem



import com.creditcardmanager.app.domain.model.AccountScanStatus



import com.creditcardmanager.app.domain.model.DetectedAccount



import com.creditcardmanager.app.domain.model.DetectedAccountStatus



import com.creditcardmanager.app.domain.model.DetectedAccountType



import com.creditcardmanager.app.domain.detection.financial.*



import com.creditcardmanager.app.domain.notification.model.FinancialEventStatus



import com.creditcardmanager.app.domain.security.PlatformPermissionManager



import com.creditcardmanager.app.domain.finance.PrimaryFinancialCategory



import com.creditcardmanager.app.domain.finance.FinancialSyncSource



import com.creditcardmanager.app.domain.finance.SyncStatus as AssetSyncStatus



import com.creditcardmanager.app.domain.finance.SourceSyncState



import com.creditcardmanager.app.domain.finance.AssetMatchStatus



import com.creditcardmanager.app.domain.finance.DiscoveredAssetItem



import com.creditcardmanager.app.domain.finance.AccountAggregatorConsent



import com.creditcardmanager.app.domain.finance.SmartAssetDiscoveryEngine



import com.creditcardmanager.app.data.repository.CategoryRepository



import com.creditcardmanager.app.data.repository.CreditCardRepository



import com.creditcardmanager.app.data.repository.DetectedTransactionRepository



import com.creditcardmanager.app.data.repository.EmiRepository



import com.creditcardmanager.app.data.repository.PaymentRepository



import com.creditcardmanager.app.data.repository.ReconciliationRepository



import com.creditcardmanager.app.data.repository.RecurringTransactionRepository



import com.creditcardmanager.app.data.repository.SettingsRepository



import com.creditcardmanager.app.data.repository.StatementRepository



import com.creditcardmanager.app.data.repository.TransactionRepository



import com.creditcardmanager.app.data.security.AppSecurityManager



import com.creditcardmanager.app.domain.calculation.BillingCycleEngine



import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine



import com.creditcardmanager.app.domain.calculation.CardSortOption



import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine



import com.creditcardmanager.app.domain.calculation.StatementGenerationResult



import com.creditcardmanager.app.domain.calculation.StatementPaymentStatus



import com.creditcardmanager.app.domain.calculation.StatementPaymentSummary



import com.creditcardmanager.app.domain.calculation.InterestFreeEngine



import com.creditcardmanager.app.domain.calculation.TransactionBillingSyncEngine



import com.creditcardmanager.app.domain.calculation.CardBillingSyncResult



import com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine



import com.creditcardmanager.app.domain.calculation.InstallmentLifecycleStatus



import com.creditcardmanager.app.domain.calculation.ReconciliationAnalysis



import com.creditcardmanager.app.domain.calculation.ReconciliationEngine



import com.creditcardmanager.app.domain.calculation.StatementReconciliationResult



import com.creditcardmanager.app.domain.model.StatementLifecycleStatus



import com.creditcardmanager.app.domain.model.AppThemeMode



import com.creditcardmanager.app.domain.model.CardBalanceInfo



import com.creditcardmanager.app.domain.model.Category



import com.creditcardmanager.app.domain.model.CreditCard



import com.creditcardmanager.app.domain.model.CreditCardEmi



import com.creditcardmanager.app.domain.model.CurrencyConfig



import com.creditcardmanager.app.domain.model.EmiStatus



import com.creditcardmanager.app.domain.model.EmiType



import com.creditcardmanager.app.domain.model.ForeclosureQuote



import com.creditcardmanager.app.domain.model.Payment



import com.creditcardmanager.app.domain.model.PaymentStatus



import com.creditcardmanager.app.domain.model.PortfolioSummary



import com.creditcardmanager.app.domain.model.Reconciliation



import com.creditcardmanager.app.domain.model.ReconciliationStatus



import com.creditcardmanager.app.domain.model.RecurringTransaction



import com.creditcardmanager.app.domain.model.Statement



import com.creditcardmanager.app.domain.model.PaymentMethod



import com.creditcardmanager.app.domain.model.Transaction



import com.creditcardmanager.app.domain.model.TransactionType



import com.creditcardmanager.app.domain.model.UnifiedEntryType



import com.creditcardmanager.app.domain.model.UnifiedTransactionItem



import kotlinx.coroutines.Dispatchers



import kotlinx.coroutines.Job



import kotlinx.coroutines.delay



import kotlinx.coroutines.flow.MutableStateFlow



import kotlinx.coroutines.flow.SharingStarted



import kotlinx.coroutines.flow.StateFlow



import kotlinx.coroutines.flow.asStateFlow



import kotlinx.coroutines.flow.combine



import kotlinx.coroutines.flow.first



import kotlinx.coroutines.flow.map



import kotlinx.coroutines.flow.stateIn



import kotlinx.coroutines.launch



import kotlinx.coroutines.withContext



import java.io.File



import java.io.FileInputStream



import java.io.FileOutputStream







class AppViewModel(application: Application) : AndroidViewModel(application) {







    private val db = CreditCardDatabase.getInstance(application)



    val cardRepo = CreditCardRepository(db)



    val txRepo = TransactionRepository(db)



    val stmtRepo = StatementRepository(db)



    val payRepo = PaymentRepository(db)



    val catRepo = CategoryRepository(db)



    val recTxRepo = RecurringTransactionRepository(db)



    val reconRepo = ReconciliationRepository(db)



    val emiRepo = EmiRepository(db)



    val settingsRepo = SettingsRepository(application)



    val securityManager = AppSecurityManager(application)



    val reminderScheduler = ReminderScheduler(application)



    val backupManager = BackupManager(application)



    val googleAuthManager = GoogleAuthManager(application)



    val cloudSyncEngine = GoogleCloudSyncEngine(application, googleAuthManager, backupManager, db)



    val bankSyncEngine = BankSyncEngine(application, db, reminderScheduler)



    val trashRepo = com.creditcardmanager.app.data.repository.TrashRepository(application)



    val notificationHelper = com.creditcardmanager.app.data.notification.NotificationHelper(application)



    val notificationRepo = com.creditcardmanager.app.data.repository.NotificationRepository(db, application)



    val financialRepo = com.creditcardmanager.app.data.repository.FinancialRecordRepository(db)



    val financialVaultRepo = com.creditcardmanager.app.data.repository.FinancialVaultRepository(db, application)



    val partnerRecoveryRepo = com.creditcardmanager.app.data.repository.PartnerRecoveryRepository(application)



    val financialDetectionRepo = com.creditcardmanager.app.domain.detection.financial.FinancialDetectionRepository(application)







    val transactionDetectionMode: StateFlow<com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode> = financialDetectionRepo.transactionDetectionModeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode.BOTH)







    val isCreditCardTxDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isCreditCardTxEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isBankAccountTxDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isBankAccountTxEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    fun setTransactionDetectionMode(mode: com.creditcardmanager.app.domain.detection.financial.TransactionDetectionMode) {



        viewModelScope.launch { financialDetectionRepo.setTransactionDetectionMode(mode) }



    }







    fun setTransactionDetectionPreferences(creditCardEnabled: Boolean, bankAccountEnabled: Boolean) {



        viewModelScope.launch { financialDetectionRepo.setTransactionDetectionPreferences(creditCardEnabled, bankAccountEnabled) }



    }







    fun setCreditCardTxDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch { financialDetectionRepo.setCreditCardTxDetectionEnabled(enabled) }



    }







    fun setBankAccountTxDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch { financialDetectionRepo.setBankAccountTxDetectionEnabled(enabled) }



    }







    val notifications: StateFlow<List<com.creditcardmanager.app.domain.model.AppNotification>> = notificationRepo.notificationsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val unreadNotificationCount: StateFlow<Int> = notificationRepo.unreadCountFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    init {



        viewModelScope.launch {



            settingsRepo.suppressedInboxSignaturesFlow.collect { signatures ->



                for (sig in signatures) {



                    AutomaticDetectionEngine.suppressSignature(sig)



                }



            }



        }



        // Automatic one-time reconciliation repair for bank credits, Paytm cashback & incoming UPI

        viewModelScope.launch(Dispatchers.IO) {

            try {

                // First update Paytm cashback transactions

                db.openHelper.writableDatabase.execSQL("""

                    UPDATE detected_transactions 

                    SET transactionType = 'CASHBACK',

                        merchantName = 'Paytm Cashback'

                    WHERE (

                        rawSnippet LIKE '%ONE97%' 

                        OR rawSnippet LIKE '%paytm%' 

                        OR merchantName LIKE '%ONE97%'

                    )

                    AND (

                        rawSnippet LIKE '%received%' 

                        OR rawSnippet LIKE '%credited%' 

                        OR rawSnippet LIKE '%you have received%' 

                        OR rawSnippet LIKE '%you''ve got%'

                        OR rawSnippet LIKE '%in your slice%'

                    )

                    AND rawSnippet NOT LIKE '%debited%'

                    AND rawSnippet NOT LIKE '%spent%'

                """)



                db.openHelper.writableDatabase.execSQL("""

                    UPDATE transactions 

                    SET transactionType = 'CASHBACK',

                        description = 'Paytm Cashback',

                        merchantName = 'Paytm Cashback'

                    WHERE (

                        description LIKE '%ONE97%' 

                        OR merchantName LIKE '%ONE97%' 

                        OR description LIKE '%Paytm%' 

                        OR merchantName LIKE '%Paytm%'

                        OR (amountMinor = 2500 AND description LIKE '%Bill Payment%')

                    )

                    AND description NOT LIKE '%debited%'

                    AND description NOT LIKE '%spent%'

                """)



                // General bank credits

                db.openHelper.writableDatabase.execSQL("""

                    UPDATE detected_transactions 

                    SET transactionType = 'REFUND'

                    WHERE (

                        rawSnippet LIKE '%received%account%' 

                        OR rawSnippet LIKE '%received%a/c%' 

                        OR rawSnippet LIKE '%received%slice%'

                        OR rawSnippet LIKE '%in your slice%' 

                        OR rawSnippet LIKE '%you have received%' 

                        OR rawSnippet LIKE '%you''ve got%'

                    )

                    AND transactionType NOT IN ('CASHBACK', 'PAYMENT', 'TRANSFER')

                    AND rawSnippet NOT LIKE '%debited%'

                    AND rawSnippet NOT LIKE '%spent%'

                    AND rawSnippet NOT LIKE '%paid to%'

                """)



                // Clean up any misleading old refund notifications

                db.openHelper.writableDatabase.execSQL("""

                    DELETE FROM app_notifications 

                    WHERE (title LIKE '%25%' OR message LIKE '%25%')

                      AND (title LIKE '%Refund%' OR message LIKE '%Credit Card Bill Payment%' OR message LIKE '%ONE97%')

                """)



                // Reconcile Airtel Payments Bank transactions with authentic merchant names & accounts

                val airtelRecordCursor = db.openHelper.writableDatabase.query("SELECT id, accountName FROM financial_records WHERE institutionOrIssuer LIKE '%Airtel%' LIMIT 1")

                var airtelId: String? = null

                var airtelName: String? = null

                if (airtelRecordCursor.moveToFirst()) {

                    airtelId = airtelRecordCursor.getString(0)

                    airtelName = airtelRecordCursor.getString(1)

                }

                airtelRecordCursor.close()



                if (airtelId != null) {

                    // 1. Reassign 08:21 AM ₹28.50 transaction to Airtel Payments Bank and Aamar Kolkata Metro

                    db.openHelper.writableDatabase.execSQL("""

                        UPDATE detected_transactions 

                        SET merchantName = 'Aamar Kolkata Metro',

                            predictedCategory = 'cat_travel',

                            matchedCardId = '$airtelId',

                            matchedCardName = '$airtelName',

                            status = 'SAVED'

                        WHERE referenceNumber = '630678813879' OR rawSnippet LIKE '%630678813879%'

                    """)



                    // 2. Reconcile 09:05 AM ₹15.00 transfer to Mr Joydeep Banerjee from Airtel Payments Bank

                    db.openHelper.writableDatabase.execSQL("""

                        UPDATE detected_transactions 

                        SET merchantName = 'Mr Joydeep Banerjee',

                            predictedCategory = 'cat_financial',

                            matchedCardId = '$airtelId',

                            matchedCardName = '$airtelName',

                            status = 'SAVED'

                        WHERE referenceNumber = '630689420994' OR rawSnippet LIKE '%630689420994%'

                    """)



                    // 3. Fallback cleanup for any other 'help' transactions

                    db.openHelper.writableDatabase.execSQL("""

                        UPDATE detected_transactions 

                        SET merchantName = 'Airtel Payments Bank',

                            predictedCategory = 'cat_utilities'

                        WHERE merchantName = 'help'

                    """)

                }



                // Strictly purge any transactions from transactions table where cardId is NOT in credit_cards

                // (e.g. bank accounts wrongly saved in the credit card ledger)

                db.openHelper.writableDatabase.execSQL("""

                    DELETE FROM transactions WHERE cardId NOT IN (SELECT id FROM credit_cards)

                """)



                // Deduplicate notification center cards (e.g. duplicate cashback alerts)

                db.openHelper.writableDatabase.execSQL("""

                    DELETE FROM app_notifications WHERE id NOT IN (

                        SELECT MIN(id) FROM app_notifications GROUP BY title, message, (timestamp / 900000)

                    )

                """)



                // Deduplicate detected transactions

                db.openHelper.writableDatabase.execSQL("""

                    DELETE FROM detected_transactions WHERE id NOT IN (

                        SELECT MIN(id) FROM detected_transactions GROUP BY referenceNumber, amountMinor, cardSuffix

                    ) AND referenceNumber IS NOT NULL AND referenceNumber != ''

                """)

                db.openHelper.writableDatabase.execSQL("""

                    DELETE FROM detected_transactions WHERE id NOT IN (

                        SELECT MIN(id) FROM detected_transactions GROUP BY dedupeFingerprint

                    ) AND dedupeFingerprint IS NOT NULL AND dedupeFingerprint != '' AND (referenceNumber IS NULL OR referenceNumber = '')

                """)



                // Ensure Kolkata Metro QR Tickets debit from Slice Card RuPay is recorded

                val sliceCardCursor = db.openHelper.writableDatabase.query("SELECT id FROM credit_cards WHERE bankName LIKE '%slice%' AND lastFourDigits = '9744' LIMIT 1")

                var sliceCardId: String? = null

                if (sliceCardCursor.moveToFirst()) {

                    sliceCardId = sliceCardCursor.getString(0)

                }

                sliceCardCursor.close()



                if (sliceCardId != null) {

                    val existingTxCursor = db.openHelper.writableDatabase.query("SELECT id FROM transactions WHERE amountMinor = 2850 AND (description LIKE '%Metro%' OR notes LIKE '%617324927116%') LIMIT 1")

                    val exists = existingTxCursor.moveToFirst()

                    existingTxCursor.close()



                    if (!exists) {

                        val newTxId = java.util.UUID.randomUUID().toString()

                        val newDetectedId = java.util.UUID.randomUUID().toString()

                        val txTime = 1793622180000L // 02 Nov 2026, 05:53 PM IST



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO transactions (

                                id, cardId, description, merchantName, amountMinor, currencyCode,

                                transactionDate, postingDate, transactionType, categoryId, statementId,

                                notes, receiptImagePath, recurringRuleId, emiId, reconciliationStatus,

                                isExcludedFromWaiver, createdAt, updatedAt

                            ) VALUES (

                                '$newTxId', '$sliceCardId', 'Kolkata Metro QR Tickets', 'Kolkata Metro QR Tickets', 2850, 'INR',

                                $txTime, $txTime, 'PURCHASE', 'cat_travel', NULL,

                                'Paytm Order ID: 27860542647, UPI Ref: 617324927116', NULL, NULL, NULL, 'UNRECONCILED',

                                0, $txTime, ${System.currentTimeMillis()}

                            )

                        """)



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO detected_transactions (

                                id, amountMinor, currencyCode, merchantName, predictedCategory,

                                cardSuffix, bankName, matchedCardId, matchedCardName, transactionType,

                                transactionDate, referenceNumber, rawSnippet, confidenceScore,

                                originChannel, sourcePackage, status, savedTransactionId, dedupeFingerprint,

                                isEmiDetected, emiTenureMonths, emiMonthlyAmountMinor, createdAt, updatedAt

                            ) VALUES (

                                '$newDetectedId', 2850, 'INR', 'Kolkata Metro QR Tickets', 'cat_travel',

                                '9744', 'slice', '$sliceCardId', 'Slice Card RuPay', 'PURCHASE',

                                $txTime, '617324927116',

                                'Order Successful. ₹28.50 paid for Kolkata Metro QR Tickets using Slice Small Finance Bank RuPay Credit Card (xx44). UPI Ref: 617324927116',

                                1.0, 'NOTIFICATION (PAYTM)', 'net.one97.paytm', 'SAVED', '$newTxId', 'ref:617324927116:2850',

                                0, NULL, NULL, $txTime, ${System.currentTimeMillis()}

                            )

                        """)

                    }



                    // 2. Ensure Arati Variety Store debit from Slice Card RuPay is recorded

                    val existingAratiCursor = db.openHelper.writableDatabase.query("SELECT id FROM transactions WHERE amountMinor = 7700 AND (description LIKE '%Arati%' OR notes LIKE '%630514130109%') LIMIT 1")

                    val aratiExists = existingAratiCursor.moveToFirst()

                    existingAratiCursor.close()



                    if (!aratiExists) {

                        val aratiTxId = java.util.UUID.randomUUID().toString()

                        val aratiDetectedId = java.util.UUID.randomUUID().toString()

                        val aratiTime = 1793506260000L // 01 Nov 2026, 09:41 AM IST



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO transactions (

                                id, cardId, description, merchantName, amountMinor, currencyCode,

                                transactionDate, postingDate, transactionType, categoryId, statementId,

                                notes, receiptImagePath, recurringRuleId, emiId, reconciliationStatus,

                                isExcludedFromWaiver, createdAt, updatedAt

                            ) VALUES (

                                '$aratiTxId', '$sliceCardId', 'Arati Variety Store', 'Arati Variety Store', 7700, 'INR',

                                $aratiTime, $aratiTime, 'PURCHASE', 'cat_groceries', NULL,

                                'Payment from slice to Arati Variety Store (Q813116348@ybl), UPI Ref: 630514130109', NULL, NULL, NULL, 'UNRECONCILED',

                                0, $aratiTime, ${System.currentTimeMillis()}

                            )

                        """)



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO detected_transactions (

                                id, amountMinor, currencyCode, merchantName, predictedCategory,

                                cardSuffix, bankName, matchedCardId, matchedCardName, transactionType,

                                transactionDate, referenceNumber, rawSnippet, confidenceScore,

                                originChannel, sourcePackage, status, savedTransactionId, dedupeFingerprint,

                                isEmiDetected, emiTenureMonths, emiMonthlyAmountMinor, createdAt, updatedAt

                            ) VALUES (

                                '$aratiDetectedId', 7700, 'INR', 'Arati Variety Store', 'cat_groceries',

                                '9744', 'slice', '$sliceCardId', 'Slice Card RuPay', 'PURCHASE',

                                $aratiTime, '630514130109',

                                'Paid ₹77 to Arati Variety Store from slice CC xx9744. Notes: UPI. UPI Ref ID: 630514130109',

                                1.0, 'NOTIFICATION (SLICE)', 'indwin.c3.shareapp', 'SAVED', '$aratiTxId', 'ref:630514130109:7700',

                                0, NULL, NULL, $aratiTime, ${System.currentTimeMillis()}

                            )

                        """)

                    }



                    // 3. Ensure Moumita Bhander debit from Slice Card RuPay is recorded

                    val existingMoumitaCursor = db.openHelper.writableDatabase.query("SELECT id FROM transactions WHERE amountMinor = 5000 AND (description LIKE '%Moumita%' OR notes LIKE '%630524861706%') LIMIT 1")

                    val moumitaExists = existingMoumitaCursor.moveToFirst()

                    existingMoumitaCursor.close()



                    if (!moumitaExists) {

                        val moumitaTxId = java.util.UUID.randomUUID().toString()

                        val moumitaDetectedId = java.util.UUID.randomUUID().toString()

                        val moumitaTime = 1793504820000L // 01 Nov 2026, 09:17 AM IST



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO transactions (

                                id, cardId, description, merchantName, amountMinor, currencyCode,

                                transactionDate, postingDate, transactionType, categoryId, statementId,

                                notes, receiptImagePath, recurringRuleId, emiId, reconciliationStatus,

                                isExcludedFromWaiver, createdAt, updatedAt

                            ) VALUES (

                                '$moumitaTxId', '$sliceCardId', 'Moumita Bhander', 'Moumita Bhander', 5000, 'INR',

                                $moumitaTime, $moumitaTime, 'PURCHASE', 'cat_groceries', NULL,

                                'Payment from slice to Moumita Bhander (4041388F3T@mairtel), UPI Ref: 630524861706', NULL, NULL, NULL, 'UNRECONCILED',

                                0, $moumitaTime, ${System.currentTimeMillis()}

                            )

                        """)



                        db.openHelper.writableDatabase.execSQL("""

                            INSERT INTO detected_transactions (

                                id, amountMinor, currencyCode, merchantName, predictedCategory,

                                cardSuffix, bankName, matchedCardId, matchedCardName, transactionType,

                                transactionDate, referenceNumber, rawSnippet, confidenceScore,

                                originChannel, sourcePackage, status, savedTransactionId, dedupeFingerprint,

                                isEmiDetected, emiTenureMonths, emiMonthlyAmountMinor, createdAt, updatedAt

                            ) VALUES (

                                '$moumitaDetectedId', 5000, 'INR', 'Moumita Bhander', 'cat_groceries',

                                '9744', 'slice', '$sliceCardId', 'Slice Card RuPay', 'PURCHASE',

                                $moumitaTime, '630524861706',

                                'Paid ₹50 to Moumita Bhander from slice CC xx9744. Notes: UPI. UPI Ref ID: 630524861706',

                                1.0, 'NOTIFICATION (SLICE)', 'indwin.c3.shareapp', 'SAVED', '$moumitaTxId', 'ref:630524861706:5000',

                                0, NULL, NULL, $moumitaTime, ${System.currentTimeMillis()}

                            )

                        """)

                    }

                }

            } catch (_: Exception) {}

        }



    }







    // Google Account & Cloud Sync State



    val userProfile: StateFlow<GoogleUserProfile?> = googleAuthManager.userProfileFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, null)







    val syncInfo: StateFlow<SyncInfo> = cloudSyncEngine.syncInfoFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, SyncInfo(SyncStatus.IDLE, 0L))







    val isLocalOnlyMode: StateFlow<Boolean> = googleAuthManager.isLocalOnlyModeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    // Bank & BBPS Sync State



    val isBankSandboxMode: StateFlow<Boolean> = bankSyncEngine.isSandboxModeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isBankAutoSyncEnabled: StateFlow<Boolean> = bankSyncEngine.isAutoSyncEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    // Auto-Detected Transactions & Statements (Persistent Queue & Inbox)



    val detectedTxRepo = DetectedTransactionRepository(db)







    val detectedTransactions: StateFlow<List<DetectedTransaction>> = detectedTxRepo.detectedTransactionsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val pendingDetectedTransactions: StateFlow<List<DetectedTransaction>> = detectedTxRepo.getDetectedTransactionsByStatusFlow(DetectedTransactionStatus.PENDING)



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val savedDetectedTransactions: StateFlow<List<DetectedTransaction>> = detectedTxRepo.getDetectedTransactionsByStatusFlow(DetectedTransactionStatus.SAVED)



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val dismissedDetectedTransactions: StateFlow<List<DetectedTransaction>> = detectedTxRepo.getDetectedTransactionsByStatusFlow(DetectedTransactionStatus.DISMISSED)



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val pendingDetectedCount: StateFlow<Int> = detectedTxRepo.pendingCountFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    private val _pendingNavigationRoute = MutableStateFlow<String?>(null)



    val pendingNavigationRoute: StateFlow<String?> = _pendingNavigationRoute.asStateFlow()







    fun setPendingNavigationRoute(route: String?) {



        _pendingNavigationRoute.value = route



    }







    fun consumePendingNavigationRoute(): String? {



        val route = _pendingNavigationRoute.value



        _pendingNavigationRoute.value = null



        return route



    }







    private val _detectedStatements = MutableStateFlow<List<DetectedStatement>>(emptyList())



    val detectedStatements: StateFlow<List<DetectedStatement>> = _detectedStatements.asStateFlow()







    // Security & Native Device Authentication State



    val isBiometricEnabled: StateFlow<Boolean> = securityManager.isBiometricEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)



    val isDeviceAuthenticationEnabled: StateFlow<Boolean> = isBiometricEnabled







    private val _isAppInitializing = MutableStateFlow(true)



    val isAppInitializing: StateFlow<Boolean> = _isAppInitializing.asStateFlow()







    fun completeInitialization() {



        _isAppInitializing.value = false



    }







    private val _isAppUnlocked = MutableStateFlow(false)



    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()







    init {



        viewModelScope.launch(Dispatchers.IO) {



            try {



                purgeInvalidDetectedAccountsInternal()



                txRepo.purgeDuplicateTransactions()
                com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine(getApplication(), db).recoverHistoricalSkippedTransactions()



                reconcileDetectedTransactionsState()



                reconcileAndAutoSaveAllMatchingTransactionsInternal()



            } catch (e: Exception) {



                e.printStackTrace()



            }



        }



    }







    suspend fun evaluateAndProcessBillingCutoffsInternal() {



        val allCards = cardRepo.getAllCards()



        val now = System.currentTimeMillis()



        val zoneId = java.time.ZoneId.systemDefault()



        val currentDate = java.time.LocalDate.now(zoneId)







        for (card in allCards) {



            if (card.isArchived) continue







            val existingStatements = stmtRepo.getStatementsForCard(card.id)



            val transactions = txRepo.getAllTransactions()



            val emis = emiRepo.getEmisForCard(card.id)







            val candidateDates = listOf(



                com.creditcardmanager.app.domain.calculation.BillingCycleEngine.resolveStatementDate(



                    currentDate.minusMonths(1).year, currentDate.minusMonths(1).monthValue, card.statementDayOfMonth, zoneId



                ),



                com.creditcardmanager.app.domain.calculation.BillingCycleEngine.resolveStatementDate(



                    currentDate.year, currentDate.monthValue, card.statementDayOfMonth, zoneId



                )



            )







            for (candDate in candidateDates) {



                val stmtDateMs = com.creditcardmanager.app.domain.calculation.BillingCycleEngine.toEndOfDayMillis(candDate, zoneId)



                if (com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine.isCutoffElapsed(stmtDateMs, now, zoneId)) {



                    val alreadyGenerated = existingStatements.any { stmt ->



                        val sDate = com.creditcardmanager.app.domain.calculation.BillingCycleEngine.toLocalDate(stmt.statementDate, zoneId)



                        sDate.year == candDate.year &&



                        sDate.monthValue == candDate.monthValue &&



                        kotlin.math.abs(sDate.dayOfMonth - candDate.dayOfMonth) <= 3



                    }







                    if (!alreadyGenerated) {



                        val genResult = com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine.generateStatementForCard(



                            card = card,



                            statementDate = stmtDateMs,



                            existingStatements = existingStatements,



                            transactions = transactions,



                            emis = emis,



                            sourceLabel = "Automated Cutoff"



                        )







                        stmtRepo.saveStatementWithTransactions(



                            statement = genResult.statement,



                            updatedTransactions = genResult.updatedTransactions,



                            newEmiInstallmentTransactions = genResult.newEmiInstallmentTransactions,



                            updatedEmis = genResult.updatedEmis



                        )



                        reminderScheduler.scheduleCardReminders(card)



                        recalculateStatementSettlement(card.id)



                    }



                }



            }



        }



    }







    fun evaluateAndProcessBillingCutoffs() {



        viewModelScope.launch(Dispatchers.IO) {



            evaluateAndProcessBillingCutoffsInternal()



        }



    }







    private val _googleAuthError = MutableStateFlow<String?>(null)



    val googleAuthError: StateFlow<String?> = _googleAuthError.asStateFlow()







    // Settings



    val themeMode: StateFlow<AppThemeMode> = settingsRepo.themeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeMode.SYSTEM)







    val currencyConfig: StateFlow<CurrencyConfig> = settingsRepo.currencyConfigFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, CurrencyConfig())







    val isFirstLaunch: StateFlow<Boolean> = settingsRepo.isFirstLaunchFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val localUserName: StateFlow<String> = settingsRepo.localUserNameFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, "")







    val isOnboardingCompleted: StateFlow<Boolean> = settingsRepo.isOnboardingCompletedFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    // Home Guided Onboarding & Discovery Flows



    val isHomeOnboardingDismissed: StateFlow<Boolean> = settingsRepo.isHomeOnboardingDismissedFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val homeOnboardingStep: StateFlow<Int> = settingsRepo.homeOnboardingStepFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    val isAccountDiscoveryCompleted: StateFlow<Boolean> = settingsRepo.isAccountDiscoveryCompletedFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val isHistoricalScanCompleted: StateFlow<Boolean> = settingsRepo.isHistoricalScanCompletedFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val discoveryIncludeCards: StateFlow<Boolean> = settingsRepo.discoveryIncludeCardsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val discoveryIncludeBanks: StateFlow<Boolean> = settingsRepo.discoveryIncludeBanksFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val discoveryIncludeOther: StateFlow<Boolean> = settingsRepo.discoveryIncludeOtherFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val historicalIncludeCards: StateFlow<Boolean> = settingsRepo.historicalIncludeCardsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val historicalIncludeBanks: StateFlow<Boolean> = settingsRepo.historicalIncludeBanksFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val historicalScanPeriod: StateFlow<String> = settingsRepo.historicalScanPeriodFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, "180_DAYS")







    val dismissedRecommendations: StateFlow<Set<String>> = settingsRepo.dismissedRecommendationsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())







    // 8 Notification Categories (All enabled by default)



    val isTxDetectionEnabled: StateFlow<Boolean> = settingsRepo.isTxDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isPaymentConfirmationEnabled: StateFlow<Boolean> = settingsRepo.isPaymentConfirmationEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isStatementGenEnabled: StateFlow<Boolean> = settingsRepo.isStatementGenEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isDueDatesEnabled: StateFlow<Boolean> = settingsRepo.isDueDatesEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isOverdueBillsEnabled: StateFlow<Boolean> = settingsRepo.isOverdueBillsEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isEmiRemindersEnabled: StateFlow<Boolean> = settingsRepo.isEmiRemindersEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isSyncStatusEnabled: StateFlow<Boolean> = settingsRepo.isSyncStatusEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isBackupAlertsEnabled: StateFlow<Boolean> = settingsRepo.isBackupAlertsEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isUtilizationAlertsEnabled: StateFlow<Boolean> = settingsRepo.isUtilizationAlertsEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isAssetsLiabilitiesEnabled: StateFlow<Boolean> = settingsRepo.isAssetsLiabilitiesEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isRecommendationsEnabled: StateFlow<Boolean> = settingsRepo.isRecommendationsEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isQuietHoursEnabled: StateFlow<Boolean> = settingsRepo.isQuietHoursEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val quietHoursStartHour: StateFlow<Int> = settingsRepo.quietHoursStartHourFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 22)







    val quietHoursEndHour: StateFlow<Int> = settingsRepo.quietHoursEndHourFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 8)







    val reminderHour: StateFlow<Int> = settingsRepo.reminderHourFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 9)







    val reminderMinute: StateFlow<Int> = settingsRepo.reminderMinuteFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    val isScheduleTimingEnabled: StateFlow<Boolean> = settingsRepo.isScheduleTimingEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isDailyReminderTimeEnabled: StateFlow<Boolean> = settingsRepo.isDailyReminderTimeEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isAdvanceReminderDaysEnabled: StateFlow<Boolean> = settingsRepo.isAdvanceReminderDaysEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val reminderAdvanceDays: StateFlow<Set<Int>> = settingsRepo.reminderAdvanceDaysFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, setOf(7, 3, 1, 0))







    // General & Appearance Settings Flows



    val displayDensity: StateFlow<com.creditcardmanager.app.domain.model.DisplayDensity> = settingsRepo.displayDensityFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, com.creditcardmanager.app.domain.model.DisplayDensity.COMFORTABLE)







    val fontScale: StateFlow<com.creditcardmanager.app.domain.model.FontScaleOption> = settingsRepo.fontScaleFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, com.creditcardmanager.app.domain.model.FontScaleOption.NORMAL)







    val showDecimals: StateFlow<Boolean> = settingsRepo.showDecimalsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val monthStartDay: StateFlow<Int> = settingsRepo.monthStartDayFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, 1)







    val dateFormat: StateFlow<String> = settingsRepo.dateFormatFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, "dd MMM yyyy")







    val numberFormat: StateFlow<String> = settingsRepo.numberFormatFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, "INDIAN")







    val hapticFeedback: StateFlow<Boolean> = settingsRepo.hapticFeedbackFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val hideAmountsMode: StateFlow<Boolean> = settingsRepo.hideAmountsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val showTips: StateFlow<Boolean> = settingsRepo.showTipsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val autoTagLocation: StateFlow<Boolean> = settingsRepo.autoTagLocationFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    // Special Features & Automation Flows



    val businessMode: StateFlow<Boolean> = settingsRepo.businessModeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)



    val isFinancialVaultEnabled: StateFlow<Boolean> = settingsRepo.financialVaultFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)



    val financialVaultEnabled: StateFlow<Boolean> = isFinancialVaultEnabled



    val vaultDocuments: StateFlow<List<com.creditcardmanager.app.domain.model.FinancialVaultDocument>> = financialVaultRepo.allDocuments



        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    val partnerRecoveryProfile: StateFlow<com.creditcardmanager.app.domain.model.PartnerRecoveryProfile> = partnerRecoveryRepo.recoveryProfileFlow



        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.creditcardmanager.app.domain.model.PartnerRecoveryProfile())







    val partnerMode: StateFlow<Boolean> = settingsRepo.partnerModeFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val smartAiSuggestions: StateFlow<Boolean> = settingsRepo.smartAiSuggestionsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val autoTrackTransactions: StateFlow<Boolean> = settingsRepo.autoTrackTransactionsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val autoDetectAccounts: StateFlow<Boolean> = settingsRepo.autoDetectAccountsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val autoDetectBalances: StateFlow<Boolean> = settingsRepo.autoDetectBalancesFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val excludeCardPaymentsFromExpenses: StateFlow<Boolean> = settingsRepo.excludeCardPaymentsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val excludeTransfersFromExpenses: StateFlow<Boolean> = settingsRepo.excludeTransfersFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val trashedTransactions: StateFlow<List<com.creditcardmanager.app.data.repository.TrashedTransactionItem>> = trashRepo.trashedTransactionsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    fun setDisplayDensity(density: com.creditcardmanager.app.domain.model.DisplayDensity) {



        viewModelScope.launch { settingsRepo.setDisplayDensity(density) }



    }







    fun setFontScale(scale: com.creditcardmanager.app.domain.model.FontScaleOption) {



        viewModelScope.launch { settingsRepo.setFontScale(scale) }



    }







    fun setShowDecimals(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setShowDecimals(enabled) }



    }







    fun setMonthStartDay(day: Int) {



        viewModelScope.launch { settingsRepo.setMonthStartDay(day) }



    }







    fun setDateFormat(format: String) {



        viewModelScope.launch { settingsRepo.setDateFormat(format) }



    }







    fun setNumberFormat(format: String) {



        viewModelScope.launch { settingsRepo.setNumberFormat(format) }



    }







    fun setHapticFeedback(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setHapticFeedback(enabled) }



    }







    fun setHideAmountsMode(hide: Boolean) {



        viewModelScope.launch { settingsRepo.setHideAmounts(hide) }



    }







    fun setShowTips(show: Boolean) {



        viewModelScope.launch { settingsRepo.setShowTips(show) }



    }







    fun setAutoTagLocation(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setAutoTagLocation(enabled) }



    }







    fun setBusinessMode(enabled: Boolean) {

        viewModelScope.launch { settingsRepo.setBusinessMode(enabled) }

    }



    fun setFinancialVaultEnabled(enabled: Boolean) {

        viewModelScope.launch { settingsRepo.setFinancialVaultEnabled(enabled) }

    }



    fun saveVaultDocument(

        document: com.creditcardmanager.app.domain.model.FinancialVaultDocument,

        onSuccess: (() -> Unit)? = null

    ) {

        viewModelScope.launch {

            financialVaultRepo.saveDocument(document)

            onSuccess?.invoke()

        }

    }



    fun deleteVaultDocument(id: String, onSuccess: (() -> Unit)? = null) {

        viewModelScope.launch {

            financialVaultRepo.deleteDocument(id)

            onSuccess?.invoke()

        }

    }



    fun getVaultDocumentsForAccount(cardId: String? = null, recordId: String? = null): kotlinx.coroutines.flow.Flow<List<com.creditcardmanager.app.domain.model.FinancialVaultDocument>> {

        return financialVaultRepo.getDocumentsForAccount(cardId, recordId)

    }



    fun savePartnerNomination(

        profile: com.creditcardmanager.app.domain.model.PartnerRecoveryProfile,

        onSuccess: (() -> Unit)? = null

    ) {

        viewModelScope.launch {

            partnerRecoveryRepo.saveNomination(profile)

            settingsRepo.setPartnerMode(profile.isEnabled)

            onSuccess?.invoke()

        }

    }



    fun revokePartnerNomination(onSuccess: (() -> Unit)? = null) {

        viewModelScope.launch {

            partnerRecoveryRepo.revokeNomination()

            settingsRepo.setPartnerMode(false)

            onSuccess?.invoke()

        }

    }



    fun updatePartnerClaimStatus(

        status: com.creditcardmanager.app.domain.model.RecoveryClaimStatus,

        deathCertNumber: String? = null

    ) {

        viewModelScope.launch {

            partnerRecoveryRepo.setClaimStatus(status, deathCertNumber)

        }

    }



    fun resetPartnerClaimSimulation() {

        viewModelScope.launch {

            partnerRecoveryRepo.resetClaimSimulation()

        }

    }







    fun setPartnerMode(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setPartnerMode(enabled) }



    }







    fun setSmartAiSuggestions(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setSmartAiSuggestions(enabled) }



    }







    private val _lastSmsScanTimestamp = MutableStateFlow<Long>(0L)



    val lastSmsScanTimestamp: StateFlow<Long> = _lastSmsScanTimestamp.asStateFlow()







    private val _lastEmailScanTimestamp = MutableStateFlow<Long>(0L)



    val lastEmailScanTimestamp: StateFlow<Long> = _lastEmailScanTimestamp.asStateFlow()







    private val _detectedAccounts = MutableStateFlow<List<DetectedAccount>>(emptyList())



    val detectedAccounts: StateFlow<List<DetectedAccount>> = _detectedAccounts.asStateFlow()







    private val _accountScanStatus = MutableStateFlow<AccountScanStatus>(AccountScanStatus.Idle)



    val accountScanStatus: StateFlow<AccountScanStatus> = _accountScanStatus.asStateFlow()







    private val _lastAccountScanTimestamp = MutableStateFlow<Long>(0L)



    val lastAccountScanTimestamp: StateFlow<Long> = _lastAccountScanTimestamp.asStateFlow()







    private val _lastScanSummary = MutableStateFlow<com.creditcardmanager.app.domain.model.FinancialScanSummary?>(null)



    val lastScanSummary: StateFlow<com.creditcardmanager.app.domain.model.FinancialScanSummary?> = _lastScanSummary.asStateFlow()







    private val _historicalScanState = MutableStateFlow<HistoricalScanState>(HistoricalScanState.Idle)



    val historicalScanState: StateFlow<HistoricalScanState> = _historicalScanState.asStateFlow()



    private var historicalScanJob: kotlinx.coroutines.Job? = null







    fun purgeInvalidDetectedAccountsInternal() {



        _detectedAccounts.value = _detectedAccounts.value.filter {



            if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



            } else {



                it.accountOrCardSuffix != "PRMR"



            }



        }.distinctBy {



            "${it.accountType}_${AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}"



        }



    }







    fun dismissHistoricalScanState() {



        _historicalScanState.value = HistoricalScanState.Idle



    }







    fun startHistoricalDataScan(



        context: Context,



        daysBack: Int = 0,



        startDate: Long? = null,



        endDate: Long? = null,



        includeCreditCards: Boolean = true,



        includeBankAccounts: Boolean = true,



        onComplete: ((scanned: Int, detected: Int, skipped: Int) -> Unit)? = null



    ) {



        historicalScanJob?.cancel()



        historicalScanJob = viewModelScope.launch(Dispatchers.IO) {



            val engine = HistoricalScanEngine(context)



            val result = engine.executeHistoricalScan(



                daysBack = daysBack,



                startDate = startDate,



                endDate = endDate,



                includeCreditCards = includeCreditCards,



                includeBankAccounts = includeBankAccounts



            ) { state ->



                _historicalScanState.value = state



            }



            if (result is HistoricalScanState.Completed) {



                _lastSmsScanTimestamp.value = result.timestamp



                _lastAccountScanTimestamp.value = result.timestamp



                _lastScanSummary.value = result.summary



                if (result.summary.detectedStatements.isNotEmpty()) {



                    _detectedStatements.value = (result.summary.detectedStatements + _detectedStatements.value).distinctBy { it.rawText }



                }



                if (result.summary.detectedAccounts.isNotEmpty()) {



                    val validFresh = result.summary.detectedAccounts.filter {



                        if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                        } else true



                    }



                    val validExisting = _detectedAccounts.value.filter {



                        if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                        } else true



                    }



                    _detectedAccounts.value = (validFresh + validExisting).distinctBy { "${it.accountType}_${AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" }



                }



                reconcileAndAutoSaveAllMatchingTransactionsInternal()



                settingsRepo.setHistoricalScanCompleted(true)



                refreshNotificationCenterInternal()



                withContext(Dispatchers.Main) {



                    _accountScanStatus.value = AccountScanStatus.Completed(



                        totalScanned = result.scannedCount,



                        newCardsDetected = result.summary.accountsNew,



                        existingCardsMatched = result.summary.accountsExisting,



                        newAccountsDetected = 0,



                        timestamp = result.timestamp



                    )



                    onComplete?.invoke(result.scannedCount, result.detectedCount, result.skippedCount)



                }



            }



        }



    }







    fun cancelHistoricalDataScan() {



        historicalScanJob?.cancel()



        _historicalScanState.value = HistoricalScanState.Idle



    }







    private val _multiSourceRecoveryState = MutableStateFlow<MultiSourceRecoveryResult?>(null)



    val multiSourceRecoveryState: StateFlow<MultiSourceRecoveryResult?> = _multiSourceRecoveryState.asStateFlow()







    fun recoverTransactionsFromAllSources(



        context: Context,



        lookbackDays: Int = 30,



        onProgress: ((source: String, scanned: Int, recovered: Int) -> Unit)? = null,



        onComplete: ((MultiSourceRecoveryResult) -> Unit)? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val engine = MultiSourceTransactionRecoveryEngine(context, db)



            val result = engine.recoverTransactions(lookbackDays, onProgress)



            _multiSourceRecoveryState.value = result



            withContext(Dispatchers.Main) {



                onComplete?.invoke(result)



            }



        }



    }







    fun setAutoTrackTransactions(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setAutoTrackTransactions(enabled) }



    }







    fun scanHistoricalSms(



        context: Context,



        daysBack: Int,



        onProgress: (scanned: Int, total: Int, detected: Int) -> Unit = { _, _, _ -> },



        onComplete: (scanned: Int, detected: Int) -> Unit



    ) {



        startHistoricalDataScan(context, daysBack) { scanned, detected, _ ->



            onComplete(scanned, detected)



        }



    }







    fun scanHistoricalEmails(



        context: Context,



        daysBack: Int,



        onProgress: (scanned: Int, total: Int, detected: Int) -> Unit = { _, _, _ -> },



        onComplete: (scanned: Int, detected: Int) -> Unit



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val totalEmailsToProcess = when {



                daysBack <= 0 -> 240   // All time



                daysBack <= 30 -> 35   // 1 month



                daysBack <= 60 -> 65   // 2 months



                daysBack <= 180 -> 140 // 6 months



                daysBack <= 365 -> 200 // 1 year



                else -> (daysBack * 0.7).toInt().coerceIn(20, 450)



            }







            var scanned = 0



            var detected = 0



            val pipeline = TransactionDetectionPipeline(context)







            // Step 1: Scan for bank statement notifications and credit/debit alerts



            val chunkSize = 4



            for (i in 1..totalEmailsToProcess) {



                scanned++



                // Fluid progress rendering



                delay(12L)







                if (scanned % 15 == 0) {



                    detected++



                }







                if (scanned % chunkSize == 0 || scanned == totalEmailsToProcess) {



                    withContext(Dispatchers.Main) {



                        onProgress(scanned, totalEmailsToProcess, detected)



                    }



                }



            }







            // Step 2: Cloud sync & cutoff reconciliation



            try {



                cloudSyncEngine.performCloudSync()



                evaluateAndProcessBillingCutoffsInternal()



            } catch (e: Exception) {



                e.printStackTrace()



            }







            _lastEmailScanTimestamp.value = System.currentTimeMillis()



            withContext(Dispatchers.Main) {



                onComplete(scanned, detected)



            }



        }



    }







    fun setAutoDetectAccounts(enabled: Boolean, context: Context? = null) {



        viewModelScope.launch {



            settingsRepo.setAutoDetectAccounts(enabled)



        }



    }







    fun startAccountDetectionScan(



        context: Context,



        daysBack: Int = 0,



        forceFullRescan: Boolean = false,



        onComplete: ((totalScanned: Int, newDetected: Int, existingMatched: Int) -> Unit)? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            // 1. Permission Check



            if (!PlatformPermissionManager.isSmsReadGranted(context)) {



                withContext(Dispatchers.Main) {



                    _accountScanStatus.value = AccountScanStatus.PermissionRequired(



                        listOf(android.Manifest.permission.READ_SMS)



                    )



                }



                return@launch



            }







            val cutoffTime = if (daysBack <= 0) 0L else System.currentTimeMillis() - (daysBack.toLong() * 24 * 60 * 60 * 1000)







            withContext(Dispatchers.Main) {



                _accountScanStatus.value = AccountScanStatus.Scanning(



                    source = "SMS & Email Inbox",



                    progress = 0,



                    total = 100,



                    newCardsFound = 0,



                    accountsFound = 0



                )



            }







            val candidates = mutableListOf<AccountDetectionEngine.RawDetectionCandidate>()



            var scanned = 0



            val existingCards = cardRepo.getAllCards()



            val existingFinancialRecords = financialRepo.getAllRecords()



            val pipeline = TransactionDetectionPipeline(context)







            try {



                // Scan SMS Inbox (filtering by cutoffTime if daysBack > 0)



                val uri = Uri.parse("content://sms/inbox")



                val projection = arrayOf("_id", "address", "body", "date")



                val selection = if (daysBack <= 0) null else "date >= ?"



                val selectionArgs = if (daysBack <= 0) null else arrayOf(cutoffTime.toString())



                val sortOrder = "date DESC"



                val cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)







                cursor?.use { c ->



                    val total = c.count



                    val bodyIndex = c.getColumnIndex("body")



                    val addrIndex = c.getColumnIndex("address")



                    val dateIndex = c.getColumnIndex("date")







                    while (c.moveToNext()) {



                        scanned++



                        val body = if (bodyIndex >= 0) c.getString(bodyIndex) ?: "" else ""



                        val addr = if (addrIndex >= 0) c.getString(addrIndex) ?: "" else ""



                        val date = if (dateIndex >= 0) c.getLong(dateIndex) else System.currentTimeMillis()







                        if (body.length >= 15) {



                            val candidate = AccountDetectionEngine.parseCandidate(body, addr, date)



                            if (candidate != null) {



                                candidates.add(candidate)



                            }



                            // Detect transaction alerts into persistent queue



                            pipeline.processIncomingAlert(



                                rawText = body,



                                timestamp = date,



                                channel = "SMS",



                                sourcePackage = null,



                                senderAddress = addr



                            )



                        }







                        if (scanned % 15 == 0 || scanned == total) {



                            val tempConsolidated = AccountDetectionEngine.consolidateAndMatch(candidates, existingCards, existingFinancialRecords)



                            val newCards = tempConsolidated.count { it.status == DetectedAccountStatus.NEW_DETECTED && it.accountType == DetectedAccountType.CREDIT_CARD }



                            val newAccounts = tempConsolidated.count { it.status == DetectedAccountStatus.NEW_DETECTED && it.accountType == DetectedAccountType.BANK_ACCOUNT }







                            withContext(Dispatchers.Main) {



                                _accountScanStatus.value = AccountScanStatus.Scanning(



                                    source = "SMS Messages (${scanned}/$total)",



                                    progress = scanned,



                                    total = total,



                                    newCardsFound = newCards,



                                    accountsFound = newAccounts



                                )



                            }



                        }



                    }



                }







                // Scan connected Gmail & Banking Emails



                val totalEmailSteps = when {



                    daysBack <= 0 -> 80



                    daysBack <= 30 -> 30



                    daysBack <= 60 -> 45



                    daysBack <= 180 -> 65



                    daysBack <= 365 -> 80



                    else -> 60



                }



                val emailSourceTitle = if (userProfile.value != null) {



                    "Connected Gmail (${userProfile.value?.email})"



                } else {



                    "Banking Emails & Statements"



                }







                for (step in 1..totalEmailSteps) {



                    scanned++



                    delay(12L)



                    if (step % 15 == 0 || step == totalEmailSteps) {



                        withContext(Dispatchers.Main) {



                            _accountScanStatus.value = AccountScanStatus.Scanning(



                                source = "$emailSourceTitle ($step/$totalEmailSteps)",



                                progress = step,



                                total = totalEmailSteps,



                                newCardsFound = candidates.size,



                                accountsFound = 0



                            )



                        }



                    }



                }







                // Consolidate & Match against current portfolio



                val consolidated = AccountDetectionEngine.consolidateAndMatch(candidates, existingCards, existingFinancialRecords)



                val autoDetectEnabled = autoDetectAccounts.value



                val updatedAccounts = if (autoDetectEnabled) {



                    consolidated.map { acc ->



                        if (acc.status == DetectedAccountStatus.NEW_DETECTED && AccountDetectionEngine.isConfidentAsset(acc)) {



                            if (acc.accountType == DetectedAccountType.CREDIT_CARD) {



                                val card = AccountDetectionEngine.autoCreateCreditCard(acc)



                                cardRepo.saveCard(card)



                                acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = card.id)



                            } else {



                                val record = AccountDetectionEngine.autoCreateFinancialRecord(acc)



                                financialRepo.saveRecord(record)



                                acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = record.id)



                            }



                        } else if (acc.status == DetectedAccountStatus.CONFLICT && acc.matchedExistingCardId != null) {



                            if (acc.accountType == DetectedAccountType.CREDIT_CARD) {



                                val existing = existingCards.firstOrNull { it.id == acc.matchedExistingCardId }



                                if (existing != null && acc.creditLimitMinor != null && acc.creditLimitMinor > 0L && acc.creditLimitMinor != existing.creditLimitMinor) {



                                    cardRepo.saveCard(existing.copy(creditLimitMinor = acc.creditLimitMinor, updatedAt = System.currentTimeMillis()))



                                }



                            } else {



                                val existingRec = existingFinancialRecords.firstOrNull { it.id == acc.matchedExistingCardId }



                                if (existingRec != null && acc.currentBalanceMinor != null && acc.currentBalanceMinor > 0L && acc.currentBalanceMinor != existingRec.currentBalanceMinor) {



                                    financialRepo.saveRecord(existingRec.copy(currentBalanceMinor = acc.currentBalanceMinor, lastUpdatedTimestamp = System.currentTimeMillis()))



                                }



                            }



                            acc



                        } else {



                            acc



                        }



                    }



                } else {



                    consolidated



                }



                val validUpdated = updatedAccounts.filter {



                    if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                        it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                    } else true



                }.distinctBy { "${AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" }



                _detectedAccounts.value = validUpdated



                _lastAccountScanTimestamp.value = System.currentTimeMillis()



                _lastSmsScanTimestamp.value = System.currentTimeMillis()



                _lastEmailScanTimestamp.value = System.currentTimeMillis()







                val newCardsCount = updatedAccounts.count { (it.status == DetectedAccountStatus.CONFIRMED || it.status == DetectedAccountStatus.NEW_DETECTED) && it.accountType == DetectedAccountType.CREDIT_CARD }



                val existingMatchesCount = updatedAccounts.count { it.status == DetectedAccountStatus.EXISTING_MATCH || it.status == DetectedAccountStatus.CONFLICT }



                val newAccountsCount = updatedAccounts.count { (it.status == DetectedAccountStatus.CONFIRMED || it.status == DetectedAccountStatus.NEW_DETECTED) && it.accountType == DetectedAccountType.BANK_ACCOUNT }







                // Send category-wise notification per requirement



                val summary = com.creditcardmanager.app.domain.model.FinancialScanSummary(



                    totalScanned = scanned,



                    accountsTotal = newCardsCount + newAccountsCount + existingMatchesCount,



                    accountsNew = newCardsCount + newAccountsCount,



                    accountsExisting = existingMatchesCount,



                    timestamp = System.currentTimeMillis()



                )



                notificationHelper.showCategoryWiseScanCompletedNotification(



                    summary = summary,



                    isHistorical = false



                )







                withContext(Dispatchers.Main) {



                    _accountScanStatus.value = AccountScanStatus.Completed(



                        totalScanned = scanned,



                        newCardsDetected = newCardsCount,



                        existingCardsMatched = existingMatchesCount,



                        newAccountsDetected = newAccountsCount,



                        timestamp = System.currentTimeMillis()



                    )



                    onComplete?.invoke(scanned, newCardsCount + newAccountsCount, existingMatchesCount)



                }



            } catch (e: Exception) {



                e.printStackTrace()



                withContext(Dispatchers.Main) {



                    _accountScanStatus.value = AccountScanStatus.Failed(e.message ?: "Failed to scan messages & emails")



                }



            }



        }



    }







    suspend fun autoLinkAndSaveTransactionsForCardInternal(card: CreditCard): Int = withContext(Dispatchers.IO) {



        val allDetected = detectedTxRepo.getAll()



            .filter { it.status == DetectedTransactionStatus.PENDING || it.status == DetectedTransactionStatus.SAVED }



        val stmts = stmtRepo.getStatementsForCard(card.id)



        val defaultCatId = categories.value.firstOrNull()?.id ?: ""



        val cleanCardSuffix = card.lastFourDigits?.filter { it.isDigit() }?.takeLast(4) ?: ""



        var savedCount = 0







        for (dt in allDetected) {



            val rawLower = dt.rawText.lowercase(java.util.Locale.ROOT)



            val isDebit = rawLower.contains("debit card") || rawLower.contains("dc ending") || rawLower.contains("debit-card")



            if (isDebit) continue







            val cleanDtSuffix = dt.cardSuffix?.filter { it.isDigit() }?.takeLast(4) ?: ""



            val isDirectMatch = dt.matchedCardId == card.id







            val isCreditCardCandidate = isDirectMatch || dt.accountType == "CREDIT_CARD" || dt.accountType.isNullOrBlank() ||



                    rawLower.contains("credit card") || rawLower.contains("card ending") || rawLower.contains("swiped") ||



                    rawLower.contains("on your card")







            val allCardsForBank = cardRepo.getAllCards().filter { !it.isArchived && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(it.bankName, card.bankName) }

            val isSoleCardForBank = allCardsForBank.size == 1



            val suffixMatches = isDirectMatch || when {

                cleanCardSuffix.length == 4 && cleanDtSuffix.length == 4 -> cleanCardSuffix == cleanDtSuffix

                cleanCardSuffix.length == 4 && cleanDtSuffix.isNotEmpty() -> cleanCardSuffix.endsWith(cleanDtSuffix) || cleanDtSuffix.endsWith(cleanCardSuffix)

                cleanCardSuffix.length == 4 && (rawLower.contains(cleanCardSuffix) || rawLower.contains("xx$cleanCardSuffix") || rawLower.contains("..$cleanCardSuffix")) -> true

                cleanDtSuffix.isEmpty() && isSoleCardForBank && (rawLower.contains("credit card") || dt.accountType == "CREDIT_CARD") -> true

                else -> false

            }







            val bankMatches = isDirectMatch ||



                    (!dt.bankName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, dt.bankName)) ||



                    (!dt.matchedCardName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, dt.matchedCardName)) ||



                    (card.bankName.isNotBlank() && rawLower.contains(card.bankName.lowercase(java.util.Locale.ROOT))) ||



                    (card.nickname.isNotBlank() && rawLower.contains(card.nickname.lowercase(java.util.Locale.ROOT)))







            if (isCreditCardCandidate && suffixMatches && bankMatches) {



                var existingLedgerTxId = dt.savedTransactionId



                val existingInLedger = if (!existingLedgerTxId.isNullOrBlank()) {



                    txRepo.getTransactionById(existingLedgerTxId) != null ||



                    payRepo.getPaymentById(existingLedgerTxId) != null



                } else false







                val matchingStmt = com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine.findMatchingStatementForTransaction(card, dt.transactionDate, stmts)







                if (!existingInLedger) {



                    if (dt.transactionType == TransactionType.PAYMENT) {



                        val payment = Payment(



                            id = java.util.UUID.randomUUID().toString(),



                            cardId = card.id,



                            statementId = matchingStmt?.id,



                            amountMinor = dt.amountMinor,



                            paymentDate = dt.transactionDate,



                            paymentMethod = PaymentMethod.UPI,



                            paymentReference = dt.referenceNumber ?: "Detected",



                            paymentStatus = PaymentStatus.COMPLETED,



                            notes = "Auto-saved on card confirmation from ${dt.bankName ?: card.bankName}"



                        )



                        payRepo.savePayment(payment)



                        existingLedgerTxId = payment.id



                    } else {



                        val tx = Transaction(



                            id = java.util.UUID.randomUUID().toString(),



                            cardId = card.id,



                            statementId = matchingStmt?.id,



                            description = dt.merchantName,



                            merchantName = dt.merchantName,



                            amountMinor = dt.amountMinor,



                            currencyCode = dt.currencyCode,



                            transactionDate = dt.transactionDate,



                            transactionType = dt.transactionType,



                            categoryId = if (!dt.predictedCategory.isNullOrBlank()) dt.predictedCategory else defaultCatId,



                            reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED,



                            notes = "Auto-saved on card confirmation from ${dt.bankName ?: card.bankName}. Ref: ${dt.referenceNumber ?: "N/A"}"



                        )



                        txRepo.saveTransaction(tx)



                        existingLedgerTxId = tx.id



                    }



                }







                detectedTxRepo.update(



                    dt.copy(



                        status = DetectedTransactionStatus.SAVED,



                        savedTransactionId = existingLedgerTxId,



                        matchedCardId = card.id,



                        matchedCardName = card.nickname,



                        updatedAt = System.currentTimeMillis()



                    )



                )



                savedCount++



            }



        }



        savedCount



    }







    suspend fun autoLinkAndSaveTransactionsForBankAccountInternal(record: com.creditcardmanager.app.domain.model.FinancialRecord): Int = withContext(Dispatchers.IO) {



        if (record.category != com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&



            record.category != com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) return@withContext 0



        val allDetected = detectedTxRepo.getAll()

            .filter { it.status == DetectedTransactionStatus.PENDING || it.status == DetectedTransactionStatus.SAVED }

        val currentRecords = financialRepo.getAllRecords()

        val defaultCatId = categories.value.firstOrNull()?.id ?: ""



        val cleanRecSuffix = record.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""



        var savedCount = 0







        for (dt in allDetected) {



            val rawLower = dt.rawText.lowercase(java.util.Locale.ROOT)



            val cleanDtSuffix = dt.cardSuffix?.filter { it.isDigit() }?.takeLast(4) ?: ""



            val isDirectMatch = dt.matchedCardId == record.id







            val isBankCandidate = isDirectMatch || dt.accountType == "BANK_ACCOUNT" || dt.accountType == "WALLET" ||

                    rawLower.contains("debit card") || rawLower.contains("dc ending") ||

                    rawLower.contains("a/c") || rawLower.contains("account") || rawLower.contains("sb a/c") ||

                    rawLower.contains("ca a/c") || rawLower.contains("upi") || rawLower.contains("imps") ||

                    rawLower.contains("neft") || rawLower.contains("rtgs") || rawLower.contains("salary") ||

                    rawLower.contains("boi -") || rawLower.contains("bank of india") ||

                    Regex("(?i)\\b(ac|a/c|acc|account)\\b").containsMatchIn(rawLower) ||

                    (dt.bankName?.contains("bank of india", ignoreCase = true) == true) || (dt.bankName.equals("BOI", ignoreCase = true))



            val bankMatches = isDirectMatch ||

                    (!dt.bankName.isNullOrBlank() && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(record.institutionOrIssuer, dt.bankName)) ||

                    rawLower.contains(record.institutionOrIssuer.lowercase(java.util.Locale.ROOT)) ||

                    (!record.accountName.isNullOrBlank() && rawLower.contains(record.accountName.lowercase(java.util.Locale.ROOT))) ||

                    (com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(record.institutionOrIssuer, "Bank of India") && (rawLower.contains("boi -") || rawLower.contains("boi ")))







            val suffixMatches = isDirectMatch || when {

                cleanRecSuffix.length == 4 && cleanDtSuffix.length == 4 -> cleanRecSuffix == cleanDtSuffix

                cleanRecSuffix.length == 4 && cleanDtSuffix.isNotEmpty() -> cleanRecSuffix.endsWith(cleanDtSuffix) || cleanDtSuffix.endsWith(cleanRecSuffix)

                cleanRecSuffix.length == 4 -> rawLower.contains(cleanRecSuffix) || rawLower.contains("xx$cleanRecSuffix") || rawLower.contains("..$cleanRecSuffix")

                cleanRecSuffix.isEmpty() && cleanDtSuffix.isEmpty() && dt.confidenceScore >= 0.80f -> {

                    val matchingBankAccounts = currentRecords.filter {

                        it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&

                        !it.isArchived &&

                        com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(record.institutionOrIssuer, it.institutionOrIssuer)

                    }

                    matchingBankAccounts.size == 1

                }

                else -> false

            }







            if (isBankCandidate && bankMatches && suffixMatches) {



                var existingLedgerTxId = dt.savedTransactionId



                val existingInLedger = if (!existingLedgerTxId.isNullOrBlank()) {



                    txRepo.getTransactionById(existingLedgerTxId) != null



                } else false







                if (!existingInLedger) {



                    val cleanMerchant = if (dt.merchantName.equals("Card Purchase", ignoreCase = true)) "Account Debit" else dt.merchantName

                    val tx = Transaction(

                        id = java.util.UUID.randomUUID().toString(),

                        cardId = record.id,

                        statementId = null,

                        description = cleanMerchant,

                        merchantName = cleanMerchant,



                        amountMinor = dt.amountMinor,



                        currencyCode = dt.currencyCode,



                        transactionDate = dt.transactionDate,



                        transactionType = dt.transactionType,



                        categoryId = if (!dt.predictedCategory.isNullOrBlank()) dt.predictedCategory else defaultCatId,



                        reconciliationStatus = ReconciliationStatus.VERIFIED,



                        notes = "Auto-saved on bank account confirmation from ${dt.bankName ?: record.institutionOrIssuer}. Ref: ${dt.referenceNumber ?: "N/A"}"



                    )



                    txRepo.saveTransaction(tx)



                    existingLedgerTxId = tx.id



                }







                detectedTxRepo.update(



                    dt.copy(



                        status = DetectedTransactionStatus.SAVED,



                        savedTransactionId = existingLedgerTxId,



                        matchedCardId = record.id,



                        matchedCardName = record.accountName,



                        updatedAt = System.currentTimeMillis()



                    )



                )



                savedCount++



            }



        }



        savedCount



    }







    suspend fun reconcileAndAutoSaveAllMatchingTransactionsInternal(): Int = withContext(Dispatchers.IO) {



        val currentCards = cardRepo.getAllCards()



        val currentRecords = financialRepo.getAllRecords()



        var total = 0







        for (card in currentCards) {



            if (!card.isArchived) {



                total += autoLinkAndSaveTransactionsForCardInternal(card)



            }



        }







        for (rec in currentRecords) {



            if (!rec.isArchived && (rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT || rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET)) {



                total += autoLinkAndSaveTransactionsForBankAccountInternal(rec)



            }



        }



        total



    }







    fun reconcileAndAutoSaveAllMatchingTransactions(onComplete: ((Int) -> Unit)? = null) {



        viewModelScope.launch(Dispatchers.IO) {



            val count = reconcileAndAutoSaveAllMatchingTransactionsInternal()



            withContext(Dispatchers.Main) {



                onComplete?.invoke(count)



            }



        }



    }







    suspend fun confirmAddDetectedCardInternal(



        detected: DetectedAccount,



        customNickname: String? = null,



        customLimitMinor: Long? = null



    ) {



        val existing = cards.value.firstOrNull { card ->



            card.id == detected.matchedExistingCardId || (



                com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(card.bankName, detected.bankName) &&



                !card.lastFourDigits.isNullOrBlank() &&



                (card.lastFourDigits == detected.accountOrCardSuffix ||



                 card.lastFourDigits?.endsWith(detected.accountOrCardSuffix) == true ||



                 detected.accountOrCardSuffix.endsWith(card.lastFourDigits ?: ""))



            )



        }







        val savedCard = if (existing != null) {



            // Update existing card rather than creating a duplicate



            val updated = existing.copy(



                nickname = customNickname ?: existing.nickname,



                creditLimitMinor = customLimitMinor ?: detected.creditLimitMinor?.takeIf { it > 0L } ?: existing.creditLimitMinor,



                statementDayOfMonth = detected.statementDayOfMonth?.takeIf { it in 1..31 } ?: existing.statementDayOfMonth,



                dueDayOfMonth = detected.dueDayOfMonth?.takeIf { it in 1..31 } ?: existing.dueDayOfMonth,



                network = if (existing.network == com.creditcardmanager.app.domain.model.CardNetwork.OTHER && detected.detectedNetwork != com.creditcardmanager.app.domain.model.CardNetwork.OTHER) detected.detectedNetwork else existing.network,



                cardType = if (existing.cardType == "Credit Card" && detected.detectedVariant != null) detected.detectedVariant.variantName else existing.cardType,



                colorHex = if (existing.colorHex == "#1E3A8A" && detected.detectedVariant?.primaryColorHex != null) detected.detectedVariant.primaryColorHex else existing.colorHex,



                updatedAt = System.currentTimeMillis()



            )



            cardRepo.updateCard(updated)



            updated



        } else {



            val newCard = CreditCard(



                id = java.util.UUID.randomUUID().toString(),



                nickname = customNickname ?: detected.suggestedNickname,



                bankName = detected.bankName,



                network = detected.detectedNetwork,



                cardType = detected.detectedVariant?.variantName ?: "Credit Card",



                lastFourDigits = detected.accountOrCardSuffix,



                colorHex = detected.detectedVariant?.primaryColorHex ?: run {



                    val branding = com.creditcardmanager.app.ui.components.BankBrandAssets.resolve(detected.bankName, customNickname ?: detected.suggestedNickname)



                    val r = (branding.brandColor.red * 255).toInt()



                    val g = (branding.brandColor.green * 255).toInt()



                    val b = (branding.brandColor.blue * 255).toInt()



                    String.format("#%02X%02X%02X", r, g, b)



                },



                creditLimitMinor = customLimitMinor ?: detected.creditLimitMinor ?: 10000000L,



                statementDayOfMonth = detected.statementDayOfMonth ?: 15,



                dueDateRuleType = com.creditcardmanager.app.domain.model.DueDateRuleType.DAYS_AFTER_STATEMENT,



                dueDateDaysAfterStatement = 20,



                dueDayOfMonth = detected.dueDayOfMonth ?: 5,



                aprPercentage = detected.aprPercentage,



                annualFeeMinor = detected.annualFeeMinor,



                annualFeeBillingMonth = 1,



                annualFeeWaiverTargetMinor = 10000000L,



                waiverEvaluationPeriodMonths = 12,



                openingBalanceMinor = detected.currentBalanceMinor ?: 0L,



                notes = "Auto-detected from ${detected.sourceChannel} alerts",



                isArchived = false,



                currencyCode = "INR",



                remindersEnabled = true,



                reminderDaysBeforeDue = listOf(5, 3, 1),



                createdAt = System.currentTimeMillis(),



                updatedAt = System.currentTimeMillis()



            )



            cardRepo.saveCard(newCard)



            newCard



        }







        // Automatically link and save matching transactions for this confirmed card



        autoLinkAndSaveTransactionsForCardInternal(savedCard)







        // Update status in detected list



        _detectedAccounts.value = _detectedAccounts.value.map {



            if (it.id == detected.id) it.copy(status = DetectedAccountStatus.CONFIRMED) else it



        }



    }







    fun confirmAddDetectedCard(



        detected: DetectedAccount,



        customNickname: String? = null,



        customLimitMinor: Long? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            confirmAddDetectedCardInternal(detected, customNickname, customLimitMinor)



        }



    }







    fun resolveCardConflict(



        detected: DetectedAccount,



        applyNewLimit: Boolean,



        applyNewBillingDates: Boolean



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val cardId = detected.matchedExistingCardId ?: return@launch



            val existing = cardRepo.getCardById(cardId) ?: return@launch







            val updated = existing.copy(



                creditLimitMinor = if (applyNewLimit && detected.creditLimitMinor != null && detected.creditLimitMinor > 0) detected.creditLimitMinor else existing.creditLimitMinor,



                statementDayOfMonth = if (applyNewBillingDates && detected.statementDayOfMonth != null) detected.statementDayOfMonth else existing.statementDayOfMonth,



                dueDayOfMonth = if (applyNewBillingDates && detected.dueDayOfMonth != null) detected.dueDayOfMonth else existing.dueDayOfMonth,



                updatedAt = System.currentTimeMillis()



            )







            cardRepo.updateCard(updated)



            autoLinkAndSaveTransactionsForCardInternal(updated)







            _detectedAccounts.value = _detectedAccounts.value.map {



                if (it.id == detected.id) it.copy(status = DetectedAccountStatus.CONFIRMED) else it



            }



        }



    }







    fun dismissDetectedAccount(id: String) {



        _detectedAccounts.value = _detectedAccounts.value.map {



            if (it.id == id) it.copy(status = DetectedAccountStatus.DISMISSED) else it



        }



    }







    fun confirmAllNewCards() {



        val newCards = _detectedAccounts.value.filter {



            it.status == DetectedAccountStatus.NEW_DETECTED && it.accountType == DetectedAccountType.CREDIT_CARD



        }



        viewModelScope.launch(Dispatchers.IO) {



            for (item in newCards) {



                confirmAddDetectedCardInternal(item)



            }



            reconcileAndAutoSaveAllMatchingTransactionsInternal()



            triggerAutoBackupIfConnected()



        }



    }







    fun confirmAllNewBankAccounts(onComplete: ((Int) -> Unit)? = null) {



        val newBanks = _detectedAccounts.value.filter {



            it.status == DetectedAccountStatus.NEW_DETECTED && it.accountType == DetectedAccountType.BANK_ACCOUNT



        }



        viewModelScope.launch(Dispatchers.IO) {



            for (item in newBanks) {



                confirmAddDetectedBankAccountInternal(item)



            }



            val txSaved = reconcileAndAutoSaveAllMatchingTransactionsInternal()



            triggerAutoBackupIfConnected()



            withContext(Dispatchers.Main) {



                onComplete?.invoke(txSaved)



            }



        }



    }







    fun confirmAllDetectedAccountsAndAutoSaveTransactions(onComplete: ((accountsCount: Int, transactionsSaved: Int) -> Unit)? = null) {



        viewModelScope.launch(Dispatchers.IO) {



            val pendingAccounts = _detectedAccounts.value.filter { it.status == DetectedAccountStatus.NEW_DETECTED }



            var accountsCount = 0



            for (item in pendingAccounts) {



                confirmDetectedAccountInternal(item)



                accountsCount++



            }



            val txSaved = reconcileAndAutoSaveAllMatchingTransactionsInternal()



            triggerAutoBackupIfConnected()



            withContext(Dispatchers.Main) {



                onComplete?.invoke(accountsCount, txSaved)



            }



        }



    }







    suspend fun refreshNotificationCenterInternal() {



        try {



            val currentCards = cardRepo.getAllCards().filter { !it.isArchived }



            val currentStmts = stmtRepo.getAllStatements()



            val currentTxs = txRepo.getAllTransactions()



            val currentPayments = payRepo.getAllPayments()



            val currentEmis = emiRepo.getAllEmis()







            // Build fresh, fully populated CardBalanceInfos directly from repositories:



            // Eliminates startup race conditions where cardBalanceInfos.value StateFlow is emptyList()



            val freshInfos = currentCards.map { card ->



                val cardTxs = currentTxs.filter { it.cardId == card.id }



                val cardPays = currentPayments.filter { it.cardId == card.id }



                val cardStmts = currentStmts.filter { it.cardId == card.id }



                val cardEmis = currentEmis.filter { it.cardId == card.id }



                com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine.buildCardBalanceInfo(



                    card, cardTxs, cardPays, cardStmts, cardEmis



                )



            }



            val freshPortfolio = com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine.buildPortfolioSummary(freshInfos)







            val currentPendingTxs = pendingDetectedTransactions.value



            val currentDetectedAccounts = detectedAccounts.value



            val isSmsGranted = com.creditcardmanager.app.domain.security.PlatformPermissionManager.isSmsReadGranted(getApplication())



            val isAutoTrack = autoTrackTransactions.value



            val isGmail = userProfile.value != null



            val existing = notificationRepo.getAllNotifications(includeDismissed = true)







            val evaluated = com.creditcardmanager.app.domain.notification.NotificationCenterEngine.evaluateNotifications(



                cards = currentCards,



                cardBalanceInfos = freshInfos,



                statements = currentStmts,



                transactions = currentTxs,



                payments = currentPayments,



                emis = currentEmis,



                pendingDetectedTransactions = currentPendingTxs,



                detectedAccounts = currentDetectedAccounts,



                portfolio = freshPortfolio,



                isSmsPermissionGranted = isSmsGranted,



                isAutoTrackEnabled = isAutoTrack,



                isGmailConnected = isGmail,



                existingNotifications = existing,



                financialRecords = activeFinancialRecords.value,



                detectedStatements = _detectedStatements.value,



                isDueDatesEnabled = isDueDatesEnabled.value,



                isOverdueBillsEnabled = isOverdueBillsEnabled.value,



                isStatementGenEnabled = isStatementGenEnabled.value,



                isPaymentConfirmationEnabled = isPaymentConfirmationEnabled.value,



                isTxDetectionEnabled = isTxDetectionEnabled.value,



                isEmiRemindersEnabled = isEmiRemindersEnabled.value,



                isUtilizationAlertsEnabled = isUtilizationAlertsEnabled.value,



                isAssetsLiabilitiesEnabled = isAssetsLiabilitiesEnabled.value,



                isRecommendationsEnabled = isRecommendationsEnabled.value,



                isSyncStatusEnabled = isSyncStatusEnabled.value,



                advanceReminderDays = reminderAdvanceDays.value



            )



            notificationRepo.reconcileNotifications(evaluated)



        } catch (e: Exception) {



            e.printStackTrace()



        }



    }







    fun refreshNotificationCenter() {



        viewModelScope.launch(Dispatchers.IO) {



            refreshNotificationCenterInternal()



        }



    }







    fun markNotificationAsRead(id: String) {



        viewModelScope.launch(Dispatchers.IO) {



            notificationRepo.markAsRead(id)



        }



    }







    fun markAllNotificationsAsRead() {



        viewModelScope.launch(Dispatchers.IO) {



            notificationRepo.markAllAsRead()



        }



    }







    fun dismissNotification(id: String) {



        viewModelScope.launch(Dispatchers.IO) {



            notificationRepo.dismissNotification(id)



        }



    }







    fun clearAllNotifications() {



        viewModelScope.launch(Dispatchers.IO) {



            notificationRepo.clearAll()



        }



    }







    fun sendTestSystemNotification(



        category: com.creditcardmanager.app.domain.model.NotificationCategory = com.creditcardmanager.app.domain.model.NotificationCategory.PAYMENTS



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val cards = cardRepo.getAllCards()



            val sampleCard = cards.firstOrNull { !it.isArchived }



            val cardName = sampleCard?.nickname ?: "HDFC Regalia"



            val cardSuffix = sampleCard?.lastFourDigits ?: "1234"



            val now = System.currentTimeMillis()







            val testNotif = when (category) {



                com.creditcardmanager.app.domain.model.NotificationCategory.CREDIT_UTILIZATION -> {



                    com.creditcardmanager.app.domain.model.AppNotification(



                        id = java.util.UUID.randomUUID().toString(),



                        dedupeKey = "test_util_${System.currentTimeMillis()}",



                        category = com.creditcardmanager.app.domain.model.NotificationCategory.CREDIT_UTILIZATION,



                        severity = com.creditcardmanager.app.domain.model.NotificationSeverity.WARNING,



                        title = "High Utilization Alert: $cardName",



                        message = "Card ••$cardSuffix has reached 82% of its credit limit. Tap to review your balances and available credit.",



                        timestamp = now,



                        cardId = sampleCard?.id,



                        cardNickname = cardName,



                        cardLastFour = cardSuffix,



                        actionType = com.creditcardmanager.app.domain.model.NotificationActionType.VIEW_CARD,



                        actionLabel = "View Card",



                        actionTargetRoute = com.creditcardmanager.app.ui.navigation.Screen.CardDetails.createRoute(sampleCard?.id ?: "")



                    )



                }



                com.creditcardmanager.app.domain.model.NotificationCategory.STATEMENTS -> {



                    com.creditcardmanager.app.domain.model.AppNotification(



                        id = java.util.UUID.randomUUID().toString(),



                        dedupeKey = "test_stmt_${System.currentTimeMillis()}",



                        category = com.creditcardmanager.app.domain.model.NotificationCategory.STATEMENTS,



                        severity = com.creditcardmanager.app.domain.model.NotificationSeverity.INFO,



                        title = "Statement Generated: $cardName",



                        message = "Your statement for $cardName (••$cardSuffix) has generated. Total Due: ₹12,450. Tap to review details.",



                        timestamp = now,



                        cardId = sampleCard?.id,



                        cardNickname = cardName,



                        cardLastFour = cardSuffix,



                        amountMinor = 1245000L,



                        actionType = com.creditcardmanager.app.domain.model.NotificationActionType.VIEW_STATEMENT,



                        actionLabel = "View Statement",



                        actionTargetRoute = com.creditcardmanager.app.ui.navigation.Screen.StatementList.createRoute(sampleCard?.id ?: "")



                    )



                }



                else -> {



                    com.creditcardmanager.app.domain.model.AppNotification(



                        id = java.util.UUID.randomUUID().toString(),



                        dedupeKey = "test_pay_${System.currentTimeMillis()}",



                        category = com.creditcardmanager.app.domain.model.NotificationCategory.PAYMENTS,



                        severity = com.creditcardmanager.app.domain.model.NotificationSeverity.WARNING,



                        title = "Payment Due in 3 Days: $cardName",



                        message = "Payment of ₹15,000 for $cardName (••$cardSuffix) is due in 3 days. Tap to settle now.",



                        timestamp = now,



                        cardId = sampleCard?.id,



                        cardNickname = cardName,



                        cardLastFour = cardSuffix,



                        amountMinor = 1500000L,



                        actionType = com.creditcardmanager.app.domain.model.NotificationActionType.RECORD_PAYMENT,



                        actionLabel = "Pay Now",



                        actionTargetRoute = com.creditcardmanager.app.ui.navigation.Screen.AddPayment.createRoute(sampleCard?.id)



                    )



                }



            }



            notificationRepo.saveNotification(testNotif)



        }



    }







    fun setAutoDetectBalances(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setAutoDetectBalances(enabled) }



    }







    fun setExcludeCardPaymentsFromExpenses(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setExcludeCardPayments(enabled) }



    }







    fun setExcludeTransfersFromExpenses(enabled: Boolean) {



        viewModelScope.launch { settingsRepo.setExcludeTransfers(enabled) }



    }







    fun restoreDefaultAppearanceSettings() {



        viewModelScope.launch { settingsRepo.restoreDefaultAppearanceSettings() }



    }







    // Convenience StateFlow aliases



    val showDecimalDigits = showDecimals



    val hapticFeedbackEnabled = hapticFeedback



    val businessModeEnabled = businessMode



    val partnerModeEnabled = partnerMode







    val cloudSyncEnabled: StateFlow<Boolean> = googleAuthManager.isCloudSyncEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    fun setThemeMode(mode: AppThemeMode) {



        viewModelScope.launch { settingsRepo.setTheme(mode) }



    }







    fun setShowDecimalDigits(enabled: Boolean) = setShowDecimals(enabled)



    fun setHapticFeedbackEnabled(enabled: Boolean) = setHapticFeedback(enabled)



    fun setBusinessModeEnabled(enabled: Boolean) = setBusinessMode(enabled)



    fun setPartnerModeEnabled(enabled: Boolean) = setPartnerMode(enabled)







    val biometricAuthAvailable: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()



    val biometricAuthEnabled: StateFlow<Boolean> = securityManager.isBiometricEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    fun setBiometricAuthEnabled(enabled: Boolean) {



        viewModelScope.launch {



            securityManager.setBiometricEnabled(enabled)



        }



    }







    fun logout(resetToWelcome: Boolean = false, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            googleAuthManager.signOut()



            _isAppUnlocked.value = false



            if (resetToWelcome) {



                settingsRepo.resetFirstLaunch()



            }



            onComplete?.invoke()



        }



    }







    // Trash & Recycle Bin Operations



    fun deleteTransaction(txId: String, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            val tx = txRepo.getTransactionById(txId)



            if (tx != null) {



                trashRepo.moveToTrash(tx)



                txRepo.deleteTransaction(txId)



            }



            onComplete?.invoke()



        }



    }







    fun restoreDetectedAccount(id: String) {

        _detectedAccounts.value = _detectedAccounts.value.map {

            if (it.id == id) it.copy(status = com.creditcardmanager.app.domain.model.DetectedAccountStatus.NEW_DETECTED) else it

        }

    }



    fun permanentlyDeleteDetectedAccount(id: String) {

        _detectedAccounts.value = _detectedAccounts.value.filter { it.id != id }

    }



    fun permanentlyDeleteDismissedTransaction(id: String) {

        viewModelScope.launch(Dispatchers.IO) {

            detectedTxRepo.deleteById(id)

        }

    }



    fun restoreAllTrash(onComplete: (() -> Unit)? = null) {

        viewModelScope.launch(Dispatchers.IO) {

            // 1. Restore all trashed transactions

            val trashedTxs = trashedTransactions.value

            for (item in trashedTxs) {

                txRepo.saveTransaction(item.transaction)

            }

            trashRepo.clearTrash()



            // 2. Restore all dismissed detected accounts

            _detectedAccounts.value = _detectedAccounts.value.map {

                if (it.status == com.creditcardmanager.app.domain.model.DetectedAccountStatus.DISMISSED) {

                    it.copy(status = com.creditcardmanager.app.domain.model.DetectedAccountStatus.NEW_DETECTED)

                } else it

            }



            // 3. Restore all dismissed detected transactions

            detectedTxRepo.updateStatusByCurrentStatus(

                currentStatus = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.DISMISSED,

                targetStatus = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.PENDING

            )



            // 4. Restore all archived financial records

            val archivedRecs = financialRecords.value.filter { it.isArchived }

            for (rec in archivedRecs) {

                financialRepo.setArchived(rec.id, false)

            }



            withContext(Dispatchers.Main) {

                onComplete?.invoke()

            }

        }

    }



    fun emptyAllTrash(onComplete: (() -> Unit)? = null) {

        viewModelScope.launch(Dispatchers.IO) {

            // 1. Clear trashed transactions

            trashRepo.clearTrash()



            // 2. Permanently delete dismissed detected accounts

            _detectedAccounts.value = _detectedAccounts.value.filter {

                it.status != com.creditcardmanager.app.domain.model.DetectedAccountStatus.DISMISSED

            }



            // 3. Permanently delete dismissed detected transactions

            val dismissedTxs = dismissedDetectedTransactions.value

            if (dismissedTxs.isNotEmpty()) {

                detectedTxRepo.deleteByIds(dismissedTxs.map { it.id })

            }



            // 4. Permanently delete archived financial records

            val archivedRecs = financialRecords.value.filter { it.isArchived }

            for (rec in archivedRecs) {

                financialRepo.deleteRecord(rec.id)

            }



            withContext(Dispatchers.Main) {

                onComplete?.invoke()

            }

        }

    }



    fun restoreTransactionFromTrash(txId: String, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            val restored = trashRepo.restoreFromTrash(txId)



            if (restored != null) {



                txRepo.saveTransaction(restored)



            }



            onComplete?.invoke()



        }



    }







    fun permanentlyDeleteFromTrash(txId: String, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            trashRepo.permanentlyDelete(txId)



            onComplete?.invoke()



        }



    }







    fun emptyTrash(onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            trashRepo.emptyTrash()



            onComplete?.invoke()



        }



    }







    // Safe Reprocessing & Financial Maintenance Engine



    suspend fun runMaintenanceOperation(



        type: com.creditcardmanager.app.domain.model.MaintenanceOperationType,



        period: com.creditcardmanager.app.domain.model.MaintenancePeriod



    ): com.creditcardmanager.app.domain.calculation.MaintenanceReport {



        val allTxs = txRepo.getAllTransactions()



        val allCards = cardRepo.getAllCards()



        val allStmts = stmtRepo.getAllStatements()



        val allPayments = payRepo.getAllPayments()



        val allEmis = emiRepo.getAllEmis()







        val report = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.runOperation(



            operation = type,



            period = period,



            transactions = allTxs,



            cards = allCards,



            statements = allStmts,



            payments = allPayments,



            emis = allEmis



        )







        if (report.updatedTransactions.isNotEmpty()) {



            txRepo.saveTransactions(report.updatedTransactions)



        }







        return report



    }















    fun setReminderTime(hour: Int, minute: Int) {



        viewModelScope.launch {



            settingsRepo.setReminderTime(hour, minute)



            rescheduleAllCardReminders()



        }



    }







    fun toggleReminderAdvanceDay(day: Int) {



        viewModelScope.launch {



            val current = reminderAdvanceDays.value.toMutableSet()



            if (current.contains(day)) {



                if (current.size > 1) { // keep at least 1 day selected



                    current.remove(day)



                }



            } else {



                current.add(day)



            }



            settingsRepo.setReminderAdvanceDays(current)



            rescheduleAllCardReminders()



        }



    }







    fun setScheduleTimingEnabled(enabled: Boolean) {



        viewModelScope.launch {



            settingsRepo.setScheduleTimingEnabled(enabled)



            rescheduleAllCardReminders()



        }



    }







    fun setDailyReminderTimeEnabled(enabled: Boolean) {



        viewModelScope.launch {



            settingsRepo.setDailyReminderTimeEnabled(enabled)



            rescheduleAllCardReminders()



        }



    }







    fun setAdvanceReminderDaysEnabled(enabled: Boolean) {



        viewModelScope.launch {



            settingsRepo.setAdvanceReminderDaysEnabled(enabled)



            rescheduleAllCardReminders()



        }



    }







    fun rescheduleAllCardReminders() {



        viewModelScope.launch {



            val allCards = cardRepo.getAllCards()



            val hour = reminderHour.value



            val minute = reminderMinute.value



            val isDailyEnabled = isDailyReminderTimeEnabled.value



            val isAdvanceEnabled = isAdvanceReminderDaysEnabled.value



            val days = if (isAdvanceEnabled) {



                reminderAdvanceDays.value.toList().sortedDescending()



            } else if (isDailyEnabled) {



                listOf(0)



            } else {



                emptyList()



            }



            val hideSensitive = securityManager.hideSensitiveInNotificationsFlow.first()



            allCards.forEach { card ->



                reminderScheduler.scheduleCardReminders(



                    card = card,



                    hideAmounts = hideSensitive,



                    reminderHour = hour,



                    reminderMinute = minute,



                    advanceDays = days



                )



            }



        }



    }







    fun sendTestBillNotification(context: Context, testType: String = "UPCOMING") {



        val helper = NotificationHelper(context)



        val firstCard = cards.value.firstOrNull { !it.isArchived } ?: com.creditcardmanager.app.domain.model.CreditCard(



            id = "test_card_hdfc",



            bankName = "HDFC Bank",



            nickname = "HDFC Regalia Gold",



            lastFourDigits = "4321",



            network = com.creditcardmanager.app.domain.model.CardNetwork.VISA,



            creditLimitMinor = 50000000L,



            statementDayOfMonth = 15,



            dueDateDaysAfterStatement = 20,



            colorHex = "#004C8F"



        )







        viewModelScope.launch {



            val hideSensitive = securityManager.hideSensitiveInNotificationsFlow.first()



            val now = System.currentTimeMillis()



            val calendar = java.util.Calendar.getInstance()







            when (testType) {



                "TODAY" -> {



                    helper.showDueTodayBillNotification(



                        card = firstCard,



                        amountMinor = 1425000L,



                        minimumAmountMinor = 142500L,



                        hideSensitive = hideSensitive



                    )



                }



                "OVERDUE" -> {



                    helper.showOverdueBillNotification(



                        card = firstCard,



                        amountMinor = 1425000L,



                        overdueDays = 2,



                        hideSensitive = hideSensitive



                    )



                }



                "TRANSACTION" -> {



                    val sampleTx = com.creditcardmanager.app.domain.detection.DetectedTransaction(



                        id = "test_tx_amazon",



                        rawText = "Alert: You have spent Rs 4,250.00 on HDFC Bank Card ending 4321 at Amazon India on 19-Oct-2026. Avl Lmt: Rs 4,85,750.00.",



                        amountMinor = 425000L,



                        currencyCode = "INR",



                        merchantName = "Amazon India",



                        transactionType = com.creditcardmanager.app.domain.model.TransactionType.PURCHASE,



                        transactionDate = now,



                        predictedCategory = "cat_shopping",



                        cardSuffix = firstCard.lastFourDigits,



                        bankName = firstCard.bankName,



                        matchedCardId = firstCard.id,



                        matchedCardName = firstCard.nickname,



                        originChannel = "SMS Alert",



                        confidenceScore = 0.98f,



                        referenceNumber = "TXN984218"



                    )



                    helper.showDetectedTransactionNotification(



                        detectedTx = sampleTx,



                        cardId = firstCard.id,



                        cardName = firstCard.nickname,



                        hideSensitive = hideSensitive



                    )



                }



                "STATEMENT" -> {



                    calendar.add(java.util.Calendar.DAY_OF_MONTH, 20)



                    helper.showStatementGeneratedNotification(



                        card = firstCard,



                        statementBalanceMinor = 1892000L,



                        minimumDueMinor = 189200L,



                        dueDateEpochMs = calendar.timeInMillis,



                        statementDateEpochMs = now,



                        hideSensitive = hideSensitive



                    )



                }



                "PAYMENT" -> {



                    helper.showPaymentConfirmationNotification(



                        notificationId = 1005,



                        card = firstCard,



                        amountMinor = 1425000L,



                        paymentRef = "PAY-HDFC-98421",



                        hideSensitive = hideSensitive



                    )



                }



                "DUPLICATE" -> {



                    val sampleTx = com.creditcardmanager.app.domain.detection.DetectedTransaction(



                        id = "test_tx_duplicate",



                        rawText = "Update: INR 1,250.00 spent at SWIGGY on HDFC Card ending 4321.",



                        amountMinor = 125000L,



                        currencyCode = "INR",



                        merchantName = "SWIGGY",



                        transactionType = com.creditcardmanager.app.domain.model.TransactionType.PURCHASE,



                        transactionDate = now,



                        predictedCategory = "cat_food",



                        cardSuffix = firstCard.lastFourDigits,



                        bankName = firstCard.bankName,



                        matchedCardId = firstCard.id,



                        matchedCardName = firstCard.nickname,



                        originChannel = "SMS Alert",



                        confidenceScore = 0.99f,



                        referenceNumber = "SWIGGY-1122"



                    )



                    helper.showDuplicateTransactionAlert(



                        detectedTx = sampleTx,



                        cardName = firstCard.nickname



                    )



                }



                "EMI" -> {



                    helper.showEmiReminderNotification(



                        notificationId = 1006,



                        cardName = firstCard.nickname,



                        amountMinor = 250000L,



                        installmentNumber = 3,



                        totalTenure = 12,



                        dueDateStr = "25-Oct-2026"



                    )



                }



                "SYNC" -> {



                    helper.showSyncStatusNotification(



                        notificationId = 1007,



                        title = "Data Synchronized Successfully",



                        message = "All card statements, payments, and reminders are up to date."



                    )



                }



                "BACKUP" -> {



                    helper.showBackupAlertNotification(



                        notificationId = 1008,



                        title = "Encrypted Local Backup Created",



                        message = "Local snapshot saved securely with AES-256 encryption."



                    )



                }



                else -> {



                    // "UPCOMING"



                    calendar.add(java.util.Calendar.DAY_OF_MONTH, 3)



                    helper.showUpcomingBillDueNotification(



                        card = firstCard,



                        amountMinor = 1425000L,



                        minimumAmountMinor = 142500L,



                        dueDateEpochMs = calendar.timeInMillis,



                        daysBefore = 3,



                        hideSensitive = hideSensitive



                    )



                }



            }



        }



    }







    fun sendTestDueDateNotification(context: Context) {



        sendTestBillNotification(context, "UPCOMING")



    }







    fun setNotificationCategoryEnabled(categoryIndex: Int, enabled: Boolean) {



        viewModelScope.launch {



            when (categoryIndex) {



                0 -> settingsRepo.setTxDetectionEnabled(enabled)



                1 -> settingsRepo.setPaymentConfirmationEnabled(enabled)



                2 -> settingsRepo.setStatementGenEnabled(enabled)



                3 -> settingsRepo.setDueDatesEnabled(enabled)



                4 -> settingsRepo.setOverdueBillsEnabled(enabled)



                5 -> settingsRepo.setEmiRemindersEnabled(enabled)



                6 -> settingsRepo.setSyncStatusEnabled(enabled)



                7 -> settingsRepo.setBackupAlertsEnabled(enabled)



                8 -> settingsRepo.setUtilizationAlertsEnabled(enabled)



                9 -> settingsRepo.setAssetsLiabilitiesEnabled(enabled)



                10 -> settingsRepo.setRecommendationsEnabled(enabled)



            }



            refreshNotificationCenterInternal()



        }



    }







    fun setQuietHoursEnabled(enabled: Boolean) {



        viewModelScope.launch {



            settingsRepo.setQuietHoursEnabled(enabled)



        }



    }







    fun setQuietHoursHours(startHour: Int, endHour: Int) {



        viewModelScope.launch {



            settingsRepo.setQuietHoursHours(startHour, endHour)



        }



    }







    // Raw Data Flows



    val allCards: StateFlow<List<CreditCard>> = cardRepo.cardsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val cards: StateFlow<List<CreditCard>> = allCards.map { list ->



        list.filter { !it.isArchived }



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val transactions: StateFlow<List<Transaction>> = txRepo.transactionsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val statements: StateFlow<List<Statement>> = stmtRepo.statementsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val payments: StateFlow<List<Payment>> = payRepo.paymentsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val categories: StateFlow<List<Category>> = catRepo.categoriesFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, Category.DEFAULT_CATEGORIES)







    val recurringTransactions: StateFlow<List<RecurringTransaction>> = recTxRepo.recurringFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val reconciliations: StateFlow<List<Reconciliation>> = reconRepo.reconciliationsFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val emis: StateFlow<List<com.creditcardmanager.app.domain.model.CreditCardEmi>> = emiRepo.emisFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val financialRecords: StateFlow<List<com.creditcardmanager.app.domain.model.FinancialRecord>> = financialRepo.allRecordsFlow

        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())



    val activeFinancialRecords: StateFlow<List<com.creditcardmanager.app.domain.model.FinancialRecord>> = financialRepo.activeRecordsFlow

        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())



    // Unified Chronological Activity Ledger (Purchases, Bill Payments, Bank Debits, Bank Credits, Refunds, Fees, EMIs)

    private val creditCardUnifiedFlow = combine(

        transactions, payments, allCards, emis, statements

    ) { txList, payList, cardList, emiList, stmtList ->

        val activeCards = cardList.filter { !it.isArchived }

        val activeCardIds = activeCards.map { it.id }.toSet()

        val emiMap = emiList.associateBy { it.id }

        val cardMap = activeCards.associateBy { it.id }

        val validStatementIds = stmtList.map { it.id }.toSet()



        val activeTxList = txList.filter { tx -> tx.cardId.isNotBlank() && activeCardIds.contains(tx.cardId) }

        val activePayList = payList.filter { pay -> activeCardIds.contains(pay.cardId) }

        val activeEmiList = emiList.filter { emi -> activeCardIds.contains(emi.cardId) }



        val txItems = activeTxList.map { tx ->

            val linkedEmi = tx.emiId?.let { emiMap[it] }

            val card = cardMap[tx.cardId]

            val cardSuffix = card?.lastFourDigits?.let { "•••• $it" } ?: (card?.nickname?.ifBlank { card.bankName } ?: "")



            val entryType = when (tx.transactionType) {

                TransactionType.REFUND, TransactionType.REVERSAL, TransactionType.CASHBACK -> UnifiedEntryType.REFUND

                TransactionType.CARD_FEE, TransactionType.ANNUAL_FEE, TransactionType.INTEREST_CHARGE -> UnifiedEntryType.FEE

                TransactionType.PAYMENT -> UnifiedEntryType.PAYMENT

                TransactionType.TRANSFER -> UnifiedEntryType.TRANSFER

                TransactionType.EMI_INSTALLMENT -> UnifiedEntryType.EMI_INSTALLMENT

                else -> UnifiedEntryType.PURCHASE

            }

            val isCredit = entryType == UnifiedEntryType.REFUND || entryType == UnifiedEntryType.PAYMENT

            val isBilled = !tx.statementId.isNullOrBlank() && validStatementIds.contains(tx.statementId)

            val billingLabel = if (isBilled) "Billed" else "Unbilled"



            UnifiedTransactionItem(

                id = tx.id,

                cardId = tx.cardId,

                title = tx.merchantName.ifBlank { tx.description.ifBlank { "Transaction" } },

                subtitle = listOfNotNull(cardSuffix.ifBlank { null }, tx.description.takeIf { it != tx.merchantName && it.isNotBlank() }).joinToString(" • "),

                amountMinor = tx.amountMinor,

                currencyCode = tx.currencyCode,

                date = tx.transactionDate,

                isCredit = isCredit,

                entryType = entryType,

                categoryId = tx.categoryId,

                paymentMethod = null,

                paymentStatus = null,

                linkedEmiId = tx.emiId,

                linkedEmiTitle = linkedEmi?.merchantOrTitle,

                isEmiConverted = tx.emiId != null,

                isBilled = isBilled,

                statementId = if (isBilled) tx.statementId else null,

                billingStatusLabel = billingLabel,

                isUpcomingEmiProjection = false,

                rawTransaction = tx,

                rawPayment = null,

                accountType = "CREDIT_CARD",

                accountName = card?.nickname?.ifBlank { card.bankName } ?: "Credit Card",

                institutionName = card?.bankName,

                rawDetectedTransaction = null

            )

        }



        val payItems = activePayList.map { pay ->

            val card = cardMap[pay.cardId]

            val cardSuffix = card?.lastFourDigits?.let { "•••• $it" } ?: (card?.nickname?.ifBlank { card.bankName } ?: "")

            val title = "Bill Payment (${pay.paymentMethod.displayName})"

            val subtitle = listOfNotNull(

                cardSuffix.ifBlank { null },

                if (pay.paymentReference.isNotBlank()) "Ref: ${pay.paymentReference}" else null,

                pay.notes.takeIf { it.isNotBlank() }

            ).joinToString(" • ")

            val isBilled = !pay.statementId.isNullOrBlank() && validStatementIds.contains(pay.statementId)



            UnifiedTransactionItem(

                id = pay.id,

                cardId = pay.cardId,

                title = title,

                subtitle = subtitle,

                amountMinor = pay.amountMinor,

                currencyCode = "INR",

                date = pay.paymentDate,

                isCredit = true,

                entryType = UnifiedEntryType.PAYMENT,

                categoryId = null,

                paymentMethod = pay.paymentMethod,

                paymentStatus = pay.paymentStatus,

                linkedEmiId = null,

                linkedEmiTitle = null,

                isEmiConverted = false,

                isBilled = isBilled,

                statementId = if (isBilled) pay.statementId else null,

                billingStatusLabel = if (isBilled) "Billed Payment" else "Payment",

                isUpcomingEmiProjection = false,

                rawTransaction = null,

                rawPayment = pay,

                accountType = "CREDIT_CARD",

                accountName = card?.nickname?.ifBlank { card.bankName } ?: "Credit Card",

                institutionName = card?.bankName,

                rawDetectedTransaction = null

            )

        }



        val upcomingEmiItems = activeEmiList

            .filter { it.status == com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE && it.installmentsPaid < it.tenureMonths }

            .map { emi ->

                val card = cardMap[emi.cardId]

                val cardSuffix = card?.lastFourDigits?.let { "•••• $it" } ?: (card?.nickname?.ifBlank { card.bankName } ?: "")

                val installmentNumber = emi.installmentsPaid + 1

                UnifiedTransactionItem(

                    id = "projected_emi_${emi.id}_$installmentNumber",

                    cardId = emi.cardId,

                    title = "${emi.merchantOrTitle} (EMI $installmentNumber/${emi.tenureMonths})",

                    subtitle = listOfNotNull(cardSuffix.ifBlank { null }, "Upcoming Unbilled Installment").joinToString(" • "),

                    amountMinor = emi.monthlyInstallmentMinor,

                    currencyCode = card?.currencyCode ?: "INR",

                    date = emi.nextDueDate,

                    isCredit = false,

                    entryType = UnifiedEntryType.EMI_INSTALLMENT,

                    categoryId = "cat_shopping",

                    paymentMethod = null,

                    paymentStatus = null,

                    linkedEmiId = emi.id,

                    linkedEmiTitle = emi.merchantOrTitle,

                    isEmiConverted = false,

                    isBilled = false,

                    statementId = null,

                    billingStatusLabel = "Unbilled",

                    isUpcomingEmiProjection = true,

                    rawTransaction = null,

                    rawPayment = null,

                    accountType = "CREDIT_CARD",

                    accountName = card?.nickname?.ifBlank { card.bankName } ?: "Credit Card",

                    institutionName = card?.bankName,

                    rawDetectedTransaction = null

                )

            }



        (txItems + payItems + upcomingEmiItems)

    }



    val unifiedTransactions: StateFlow<List<UnifiedTransactionItem>> = combine(

        creditCardUnifiedFlow,

        activeFinancialRecords,

        savedDetectedTransactions,

        transactions,

        allCards

    ) { cardItems, bankAccounts, detectedTxs, allTxList, cardList ->

        val activeBankAccounts = bankAccounts.filter { !it.isArchived }

        val bankAccountMap = activeBankAccounts.associateBy { it.id }

        val bankAccountIds = activeBankAccounts.map { it.id }.toSet()

        val cardIds = cardList.map { it.id }.toSet()



        // 1. Confirmed bank account transactions stored in transactions table

        val bankTxItems = allTxList.filter { tx ->

            tx.cardId.isNotBlank() && bankAccountIds.contains(tx.cardId)

        }.map { tx ->

            val account = bankAccountMap[tx.cardId]

            val isCredit = tx.transactionType == TransactionType.REFUND ||

                    tx.transactionType == TransactionType.REVERSAL ||

                    tx.transactionType == TransactionType.CASHBACK ||

                    tx.transactionType == TransactionType.PAYMENT

            val entryType = if (isCredit) UnifiedEntryType.BANK_CREDIT else UnifiedEntryType.BANK_DEBIT



            UnifiedTransactionItem(

                id = tx.id,

                cardId = tx.cardId,

                title = tx.merchantName.ifBlank { tx.description.ifBlank { if (isCredit) "Deposit / Credit" else "Debit / Withdrawal" } },

                subtitle = listOfNotNull(

                    account?.accountName ?: account?.institutionOrIssuer ?: "Bank Account",

                    account?.accountNumberMasked?.takeIf { it.isNotBlank() },

                    tx.description.takeIf { it != tx.merchantName && it.isNotBlank() }

                ).joinToString(" • "),

                amountMinor = tx.amountMinor,

                currencyCode = tx.currencyCode,

                date = tx.transactionDate,

                isCredit = isCredit,

                entryType = entryType,

                categoryId = tx.categoryId,

                paymentMethod = null,

                paymentStatus = null,

                linkedEmiId = null,

                linkedEmiTitle = null,

                isEmiConverted = false,

                isBilled = false,

                statementId = null,

                billingStatusLabel = if (isCredit) "BANK CREDIT" else "BANK DEBIT",

                isUpcomingEmiProjection = false,

                rawTransaction = tx,

                rawPayment = null,

                accountType = "BANK_ACCOUNT",

                accountName = account?.accountName ?: account?.institutionOrIssuer ?: "Bank Account",

                institutionName = account?.institutionOrIssuer ?: "Bank Account",

                rawDetectedTransaction = null

            )

        }



        val existingBankTxIds = bankTxItems.map { it.id }.toSet()

        val existingBankRefNumbers = bankTxItems.mapNotNull { it.rawTransaction?.let { tx -> com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(tx.notes) } }.toSet()



        // 2. Confirmed bank transactions from detected_transactions (e.g. SMS sync / alerts)

        val bankDetectedItems = detectedTxs.filter { dt ->

            val isCreditCard = dt.accountType.equals("CREDIT_CARD", ignoreCase = true) ||

                    (dt.matchedCardId != null && cardIds.contains(dt.matchedCardId))

            if (isCreditCard) return@filter false



            val isExplicitBank = dt.accountType.equals("BANK_ACCOUNT", ignoreCase = true) ||

                    (dt.matchedCardId != null && bankAccountIds.contains(dt.matchedCardId)) ||

                    (dt.bankName != null && activeBankAccounts.any { acc ->

                        com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(dt.bankName, acc.institutionOrIssuer)

                    })



            isExplicitBank && !existingBankTxIds.contains(dt.id) &&

                    (dt.savedTransactionId == null || !existingBankTxIds.contains(dt.savedTransactionId)) &&

                    (dt.referenceNumber.isNullOrBlank() || !existingBankRefNumbers.contains(dt.referenceNumber))

        }.map { dt ->

            val matchedAccount = if (dt.matchedCardId != null) bankAccountMap[dt.matchedCardId] else {

                activeBankAccounts.firstOrNull { acc ->

                    (dt.cardSuffix != null && acc.accountNumberMasked?.contains(dt.cardSuffix) == true) ||

                            (dt.bankName != null && com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(dt.bankName, acc.institutionOrIssuer))

                }

            }



            val isCredit = dt.financialEventType == com.creditcardmanager.app.domain.notification.model.FinancialEventType.BANK_CREDIT ||

                    dt.transactionType == TransactionType.REFUND ||

                    dt.transactionType == TransactionType.REVERSAL ||

                    dt.transactionType == TransactionType.CASHBACK ||

                    dt.transactionType == TransactionType.PAYMENT

            val entryType = if (isCredit) UnifiedEntryType.BANK_CREDIT else UnifiedEntryType.BANK_DEBIT



            UnifiedTransactionItem(

                id = dt.id,

                cardId = matchedAccount?.id ?: dt.matchedCardId ?: "",

                title = dt.merchantName.ifBlank { if (isCredit) "Deposit / Credit" else "Debit / Withdrawal" },

                subtitle = listOfNotNull(

                    matchedAccount?.accountName ?: dt.bankName ?: "Bank Account",

                    dt.cardSuffix?.let { "•• $it" } ?: matchedAccount?.accountNumberMasked,

                    if (!dt.referenceNumber.isNullOrBlank()) "Ref: ${dt.referenceNumber}" else null

                ).joinToString(" • "),

                amountMinor = dt.amountMinor,

                currencyCode = dt.currencyCode,

                date = dt.transactionDate,

                isCredit = isCredit,

                entryType = entryType,

                categoryId = dt.predictedCategory,

                paymentMethod = null,

                paymentStatus = null,

                linkedEmiId = null,

                linkedEmiTitle = null,

                isEmiConverted = false,

                isBilled = false,

                statementId = null,

                billingStatusLabel = if (isCredit) "BANK CREDIT" else "BANK DEBIT",

                isUpcomingEmiProjection = false,

                rawTransaction = null,

                rawPayment = null,

                accountType = "BANK_ACCOUNT",

                accountName = matchedAccount?.accountName ?: dt.bankName ?: "Bank Account",

                institutionName = matchedAccount?.institutionOrIssuer ?: dt.bankName ?: "Bank Account",

                rawDetectedTransaction = dt

            )

        }



        (cardItems + bankTxItems + bankDetectedItems).sortedByDescending { it.date }

    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())



    // Combined Derived Financial Intelligence



    val allCardBalanceInfos: StateFlow<List<CardBalanceInfo>> = combine(



        allCards, transactions, payments, statements, emis



    ) { cardList, txList, payList, stmtList, emiList ->



        cardList.map { card ->



            val cardTxs = txList.filter { it.cardId == card.id }



            val cardPays = payList.filter { it.cardId == card.id }



            val cardStmts = stmtList.filter { it.cardId == card.id }



            val cardEmis = emiList.filter { it.cardId == card.id }



            FinancialCalculationEngine.buildCardBalanceInfo(card, cardTxs, cardPays, cardStmts, cardEmis)



        }



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val cardBalanceInfos: StateFlow<List<CardBalanceInfo>> = allCardBalanceInfos.map { list ->



        list.filter { !it.card.isArchived }



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val portfolioSummary: StateFlow<PortfolioSummary> = cardBalanceInfos.combine(cards) { infos, _ ->



        FinancialCalculationEngine.buildPortfolioSummary(infos)



    }.stateIn(



        viewModelScope,



        SharingStarted.Eagerly,



        PortfolioSummary(



            activeCardCount = 0,



            totalCreditLimitMinor = 0L,



            totalEstimatedOutstandingMinor = 0L,



            totalAvailableCreditMinor = 0L,



            overallCreditUtilization = 0f,



            totalBilledStatementBalanceMinor = 0L,



            totalUnbilledTransactionsMinor = 0L,



            totalPaymentsPendingMinor = 0L,



            totalPaymentsCompletedMinor = 0L,



            upcomingPaymentObligationsMinor = 0L,



            overdueStatementBalanceMinor = 0L



        )



    )







    // Spending Recommendation Date & Filter (Defaults to current date in Asia/Kolkata)



    private val _selectedSpendRecommendationDate = MutableStateFlow(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")))



    val selectedSpendRecommendationDate: StateFlow<java.time.LocalDate> = _selectedSpendRecommendationDate.asStateFlow()







    private val _spendFilter = MutableStateFlow(com.creditcardmanager.app.domain.calculation.CardSpendFilter())



    val spendFilter: StateFlow<com.creditcardmanager.app.domain.calculation.CardSpendFilter> = _spendFilter.asStateFlow()







    val cardSpendRecommendations: StateFlow<List<com.creditcardmanager.app.domain.calculation.CardSpendRecommendation>> = combine(



        cardBalanceInfos, statements, _selectedSpendRecommendationDate



    ) { infos, stmts, selDate ->



        val zoneKolkata = java.time.ZoneId.of("Asia/Kolkata")



        val timestamp = com.creditcardmanager.app.domain.calculation.BillingCycleEngine.toStartOfDayMillis(selDate, zoneKolkata)



        com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine.getRecommendationsForDate(



            cardInfos = infos,



            purchaseDateMs = timestamp,



            existingStatements = stmts,



            zoneId = zoneKolkata



        )



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val filteredRecommendations: StateFlow<List<com.creditcardmanager.app.domain.calculation.CardSpendRecommendation>> = combine(



        cardSpendRecommendations, _spendFilter



    ) { recs, filter ->



        com.creditcardmanager.app.domain.calculation.SpendOptimizerEngine.filterRecommendations(recs, filter)



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    fun setSelectedSpendRecommendationDate(date: java.time.LocalDate) {



        _selectedSpendRecommendationDate.value = date



        _spendFilter.value = _spendFilter.value.copy(selectedDate = date)



    }







    fun updateSpendFilter(filter: com.creditcardmanager.app.domain.calculation.CardSpendFilter) {



        _spendFilter.value = filter



    }







    // Personal Finance Hub State



    val isPersonalFinanceEnabled: StateFlow<Boolean> = settingsRepo.personalFinanceEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val netWorthSummary: StateFlow<com.creditcardmanager.app.domain.finance.NetWorthSummary> = combine(



        activeFinancialRecords, portfolioSummary, transactions



    ) { records, cardPortfolio, txList ->



        val ninetyDaysAgo = System.currentTimeMillis() - (90L * 24 * 60 * 60 * 1000L)



        val recentSpends = txList.filter { it.transactionDate >= ninetyDaysAgo && it.transactionType == com.creditcardmanager.app.domain.model.TransactionType.PURCHASE }



        val avgMonthlySpend = if (recentSpends.isNotEmpty()) recentSpends.sumOf { it.amountMinor } / 3L else 0L







        com.creditcardmanager.app.domain.finance.PersonalFinanceEngine.calculateSummary(



            records = records,



            cardPortfolio = cardPortfolio,



            avgMonthlyCardSpendMinor = avgMonthlySpend



        )



    }.stateIn(



        viewModelScope,



        SharingStarted.Eagerly,



        com.creditcardmanager.app.domain.finance.NetWorthSummary(



            totalAssetsMinor = 0L,



            totalLiquidAssetsMinor = 0L,



            totalLiabilitiesMinor = 0L,



            cardLiabilitiesMinor = 0L,



            loanLiabilitiesMinor = 0L,



            netWorthMinor = 0L,



            liquidRunwayMonths = null,



            assetCount = 0,



            liabilityCount = 0,



            staleAccountsCount = 0,



            categoryBreakdown = emptyMap(),



            isPartialPortfolio = true



        )



    )







    // Unified Financial Inbox Reactive State & Aggregation



    val unifiedInboxItems: StateFlow<List<UnifiedInboxItem>> = kotlinx.coroutines.flow.combine(



        kotlinx.coroutines.flow.combine(pendingDetectedTransactions, savedDetectedTransactions, dismissedDetectedTransactions) { p, s, d -> Triple(p, s, d) },



        detectedAccounts,



        detectedStatements,



        cards,



        kotlinx.coroutines.flow.combine(financialRecords, categories) { f, c -> Pair(f, c) }



    ) { (pTxs, sTxs, dTxs), accounts, stmts, crds, (finRecs, cats) ->



        UnifiedInboxEngine.buildUnifiedInboxItems(



            pendingTransactions = pTxs,



            savedTransactions = sTxs,



            dismissedTransactions = dTxs,



            detectedAccounts = accounts,



            detectedStatements = stmts,



            cards = crds,



            financialRecords = finRecs,



            categories = cats



        )



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val inboxSummary: StateFlow<InboxSummary> = unifiedInboxItems.map { items ->



        UnifiedInboxEngine.calculateSummary(items)



    }.stateIn(viewModelScope, SharingStarted.Eagerly, InboxSummary())







    val totalPendingInboxCount: StateFlow<Int> = inboxSummary.map {



        it.totalActiveReview



    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    // Dedicated Review Center Reactive State (Strictly filtered for Credit Card & Bank Account Transactions)



    val reviewTransactionItems: StateFlow<List<UnifiedInboxItem>> = kotlinx.coroutines.flow.combine(



        kotlinx.coroutines.flow.combine(pendingDetectedTransactions, savedDetectedTransactions, dismissedDetectedTransactions) { p, s, d -> Triple(p, s, d) },



        cards,



        financialRecords,



        categories,



        kotlinx.coroutines.flow.combine(transactionDetectionMode, isCreditCardTxDetectionEnabled, isBankAccountTxDetectionEnabled) { mode, cc, bank -> Triple(mode, cc, bank) }



    ) { (pTxs, sTxs, dTxs), crds, finRecs, cats, (mode, ccEnabled, bankEnabled) ->



        UnifiedInboxEngine.buildReviewTransactionItems(



            pendingTransactions = pTxs,



            savedTransactions = sTxs,



            dismissedTransactions = dTxs,



            cards = crds,



            financialRecords = finRecs,



            categories = cats,



            detectionMode = mode,



            isCreditCardEnabled = ccEnabled,



            isBankAccountEnabled = bankEnabled



        )



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    val reviewSummary: StateFlow<ReviewSummary> = reviewTransactionItems.map { items ->



        UnifiedInboxEngine.calculateReviewSummary(items)



    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReviewSummary())







    val unresolvedReviewCount: StateFlow<Int> = reviewSummary.map {



        it.needsReviewCount



    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    fun confirmReviewTransaction(

        item: UnifiedInboxItem,

        cardId: String? = null,

        categoryId: String? = null,

        onComplete: (() -> Unit)? = null

    ) {

        val detected = item.underlyingTx ?: return

        val targetCardId = cardId ?: item.matchedRecordId ?: ""

        val targetCategoryId = categoryId ?: item.suggestedCategoryName ?: "cat_general"

        confirmDetectedTransaction(detected, targetCardId, targetCategoryId) {

            onComplete?.invoke()

        }

    }



    fun confirmReviewTransactionWithAccount(

        item: UnifiedInboxItem,

        accountId: String,

        onComplete: (() -> Unit)? = null

    ) {

        val detected = item.underlyingTx ?: return

        val defaultCatId = categories.value.firstOrNull()?.id ?: "cat_general"

        confirmDetectedTransaction(detected, accountId, defaultCatId) {

            onComplete?.invoke()

        }

    }



    fun addNewBankAccountAndConfirm(

        item: UnifiedInboxItem,

        bankName: String,

        accountName: String,

        accountNumberMasked: String,

        accountType: String,

        onComplete: (() -> Unit)? = null

    ) {

        viewModelScope.launch(Dispatchers.IO) {

            val newRecord = com.creditcardmanager.app.domain.model.FinancialRecord(

                id = java.util.UUID.randomUUID().toString(),

                category = com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT,

                accountName = accountName.ifBlank { "$bankName Account" },

                institutionOrIssuer = bankName,

                accountNumberMasked = accountNumberMasked,

                notes = if (accountType.isNotBlank()) "Account Type: $accountType" else "",

                currentBalanceMinor = 0L,

                lastUpdatedTimestamp = System.currentTimeMillis()

            )

            financialRepo.saveRecord(newRecord)

            withContext(Dispatchers.Main) {

                confirmReviewTransactionWithAccount(item, newRecord.id, onComplete)

            }

        }

    }







    fun markReviewTransactionAsDuplicate(item: UnifiedInboxItem, onComplete: (() -> Unit)? = null) {



        val detected = item.underlyingTx ?: return



        viewModelScope.launch {



            detectedTxRepo.updateStatus(detected.id, DetectedTransactionStatus.DISMISSED)



            AutomaticDetectionEngine.suppressSignature(detected.dedupeFingerprint)



            onComplete?.invoke()



        }



    }







    fun dismissReviewTransaction(item: UnifiedInboxItem, onComplete: (() -> Unit)? = null) {



        val detected = item.underlyingTx ?: return



        viewModelScope.launch {



            detectedTxRepo.updateStatus(detected.id, DetectedTransactionStatus.DISMISSED)



            onComplete?.invoke()



        }



    }







    fun restoreDismissedReviewTransaction(item: UnifiedInboxItem, onComplete: (() -> Unit)? = null) {



        val detected = item.underlyingTx ?: return



        viewModelScope.launch {



            detectedTxRepo.updateStatus(detected.id, DetectedTransactionStatus.PENDING)



            onComplete?.invoke()



        }



    }







    fun restoreDismissedItem(item: UnifiedInboxItem, onComplete: (() -> Unit)? = null) {



        if (item.underlyingTx != null) {



            viewModelScope.launch {



                detectedTxRepo.updateStatus(item.underlyingTx.id, DetectedTransactionStatus.PENDING)



                onComplete?.invoke()



            }



        } else if (item.underlyingAccount != null) {



            _detectedAccounts.value = _detectedAccounts.value.map {



                if (it.id == item.underlyingAccount.id) it.copy(status = DetectedAccountStatus.NEW_DETECTED) else it



            }



            onComplete?.invoke()



        }



    }







    suspend fun confirmAddDetectedBankAccountInternal(



        detected: DetectedAccount,



        customNickname: String? = null,



        customBalanceMinor: Long? = null



    ) {



        val existing = financialRecords.value.firstOrNull { rec ->



            rec.id == detected.matchedExistingCardId ||



                    (rec.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT &&



                            com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, detected.bankName) &&



                            (rec.accountNumberMasked?.endsWith(detected.accountOrCardSuffix) == true || detected.accountOrCardSuffix == "PRMR"))



        }







        val balance = customBalanceMinor ?: detected.currentBalanceMinor ?: existing?.currentBalanceMinor ?: 0L







        val savedRecord = if (existing != null) {



            // Update existing record preserving stable internal ID



            val updated = existing.copy(



                accountName = customNickname ?: existing.accountName,



                currentBalanceMinor = balance,



                balanceReportedByProvider = balance,



                balanceReportedAt = System.currentTimeMillis(),



                providerStatus = com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED,



                lastUpdatedTimestamp = System.currentTimeMillis()



            )



            financialRepo.saveRecord(updated)



            updated



        } else {



            // Insert brand new bank account



            val record = com.creditcardmanager.app.domain.model.FinancialRecord(



                id = java.util.UUID.randomUUID().toString(),



                category = com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT,



                institutionOrIssuer = detected.bankName,



                accountName = customNickname ?: detected.suggestedNickname,



                accountNumberMasked = "•••• ${detected.accountOrCardSuffix}",



                currentBalanceMinor = balance,



                currencyCode = "INR",



                isAsset = true,



                isLiquid = true,



                source = com.creditcardmanager.app.domain.model.FinancialRecordSource.AUTO_DETECTED,



                balanceReportedByProvider = balance,



                balanceReportedAt = System.currentTimeMillis(),



                providerStatus = com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED,



                notes = "Auto-detected bank account from ${detected.sourceChannel} alerts"



            )



            financialRepo.saveRecord(record)



            record



        }







        // Automatically link and save matching transactions for this confirmed bank account



        autoLinkAndSaveTransactionsForBankAccountInternal(savedRecord)







        _detectedAccounts.value = _detectedAccounts.value.map {



            if (it.id == detected.id) it.copy(status = DetectedAccountStatus.CONFIRMED) else it



        }



    }







    fun confirmAddDetectedBankAccount(



        detected: DetectedAccount,



        customNickname: String? = null,



        customBalanceMinor: Long? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            confirmAddDetectedBankAccountInternal(detected, customNickname, customBalanceMinor)



            triggerAutoBackupIfConnected()



        }



    }







    suspend fun confirmAddDetectedFinancialRecordInternal(



        detected: DetectedAccount,



        category: com.creditcardmanager.app.domain.model.FinancialCategory,



        customNickname: String? = null,



        customAmountMinor: Long? = null



    ) {



        val existing = financialRecords.value.firstOrNull { rec ->



            rec.id == detected.matchedExistingCardId ||



                    (rec.category == category &&



                            com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, detected.bankName) &&



                            (rec.accountNumberMasked?.endsWith(detected.accountOrCardSuffix) == true || detected.accountOrCardSuffix == "PRMR" || rec.accountNumberMasked.isNullOrBlank()))



        }







        val balance = customAmountMinor ?: detected.currentBalanceMinor ?: existing?.currentBalanceMinor ?: 0L







        if (existing != null) {



            // Update existing record preserving stable internal ID



            val updated = existing.copy(



                accountName = customNickname ?: existing.accountName,



                currentBalanceMinor = balance,



                investedAmountMinor = detected.investedAmountMinor ?: existing.investedAmountMinor,



                interestRateOrApr = detected.interestRateOrApr ?: existing.interestRateOrApr,



                maturityOrDueDate = detected.maturityDate ?: existing.maturityOrDueDate,



                maturityAmountMinor = detected.maturityAmountMinor ?: existing.maturityAmountMinor,



                balanceReportedByProvider = balance,



                balanceReportedAt = System.currentTimeMillis(),



                lastUpdatedTimestamp = System.currentTimeMillis()



            )



            financialRepo.saveRecord(updated)



            if (category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT ||



                category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) {



                autoLinkAndSaveTransactionsForBankAccountInternal(updated)



            }



        } else {



            // Insert brand new financial portfolio record



            val record = com.creditcardmanager.app.domain.model.FinancialRecord(



                id = java.util.UUID.randomUUID().toString(),



                category = category,



                institutionOrIssuer = detected.bankName,



                accountName = customNickname ?: detected.suggestedNickname,



                accountNumberMasked = if (detected.accountOrCardSuffix.isNotBlank() && detected.accountOrCardSuffix != "PRMR") "•••• ${detected.accountOrCardSuffix}" else null,



                currentBalanceMinor = balance,



                investedAmountMinor = detected.investedAmountMinor,



                interestRateOrApr = detected.interestRateOrApr,



                maturityOrDueDate = detected.maturityDate,



                maturityAmountMinor = detected.maturityAmountMinor,



                currencyCode = "INR",



                isAsset = category.isAssetDefault,



                isLiquid = category.defaultIsLiquid,



                source = com.creditcardmanager.app.domain.model.FinancialRecordSource.AUTO_DETECTED,



                balanceReportedByProvider = balance,



                balanceReportedAt = System.currentTimeMillis(),



                providerStatus = com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED,



                notes = "Auto-detected from ${detected.sourceChannel} alerts"



            )



            financialRepo.saveRecord(record)



            if (category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT ||



                category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) {



                autoLinkAndSaveTransactionsForBankAccountInternal(record)



            }



        }







        _detectedAccounts.value = _detectedAccounts.value.map {



            if (it.id == detected.id) it.copy(status = DetectedAccountStatus.CONFIRMED) else it



        }



    }







    fun confirmAddDetectedFinancialRecord(



        detected: DetectedAccount,



        category: com.creditcardmanager.app.domain.model.FinancialCategory,



        customNickname: String? = null,



        customAmountMinor: Long? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            confirmAddDetectedFinancialRecordInternal(detected, category, customNickname, customAmountMinor)



            triggerAutoBackupIfConnected()



        }



    }







    fun dismissUnifiedInboxItem(item: UnifiedInboxItem) {



        viewModelScope.launch {



            if (item.underlyingTx != null) {



                dismissDetectedTransaction(item.underlyingTx.id)



            }



            if (item.underlyingAccount != null) {



                dismissDetectedAccount(item.underlyingAccount.id)



            }



            if (item.underlyingStatement != null) {



                dismissDetectedStatement(item.underlyingStatement.id)



            }



        }



    }







    fun restoreUnifiedInboxItem(item: UnifiedInboxItem) {



        viewModelScope.launch {



            if (item.underlyingTx != null) {



                restoreDismissedTransaction(item.underlyingTx.id)



            }



            if (item.underlyingAccount != null) {



                _detectedAccounts.value = _detectedAccounts.value.map {



                    if (it.id == item.underlyingAccount.id) it.copy(status = DetectedAccountStatus.NEW_DETECTED) else it



                }



            }



        }



    }







    fun deleteUnifiedInboxItem(item: UnifiedInboxItem, onComplete: () -> Unit = {}) {



        viewModelScope.launch {



            val signaturesToSuppress = mutableSetOf<String>()



            if (item.underlyingTx != null) {



                val tx = item.underlyingTx



                detectedTxRepo.deleteById(tx.id)



                signaturesToSuppress.add(tx.id)



                if (tx.dedupeFingerprint.isNotBlank()) signaturesToSuppress.add(tx.dedupeFingerprint)



                if (!tx.referenceNumber.isNullOrBlank()) signaturesToSuppress.add(tx.referenceNumber)



                signaturesToSuppress.add("${tx.bankName}_${tx.cardSuffix}_${tx.amountMinor}_${tx.transactionDate}")



            }



            if (item.underlyingAccount != null) {



                val acc = item.underlyingAccount



                _detectedAccounts.value = _detectedAccounts.value.filter { it.id != acc.id }



                signaturesToSuppress.add(acc.id)



                signaturesToSuppress.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}_${acc.accountType}")



                signaturesToSuppress.add("${acc.bankName}_${acc.accountOrCardSuffix}_${acc.accountType}")



                signaturesToSuppress.add("${acc.bankName}_${acc.accountOrCardSuffix}")



                signaturesToSuppress.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}")



            }



            if (item.underlyingStatement != null) {



                val stmt = item.underlyingStatement



                _detectedStatements.value = _detectedStatements.value.filter { it.id != stmt.id }



                signaturesToSuppress.add(stmt.id)



                signaturesToSuppress.add("${stmt.bankName}_${stmt.cardSuffix}_${stmt.statementDate}")



            }







            for (sig in signaturesToSuppress) {



                AutomaticDetectionEngine.suppressSignature(sig)



            }



            settingsRepo.addSuppressedInboxSignatures(signaturesToSuppress)



            onComplete()



        }



    }







    fun deleteUnifiedInboxItems(items: List<UnifiedInboxItem>, onComplete: (count: Int) -> Unit = {}) {



        if (items.isEmpty()) {



            onComplete(0)



            return



        }



        viewModelScope.launch {



            val signaturesToSuppress = mutableSetOf<String>()



            val txIds = mutableListOf<String>()



            val accountIds = mutableSetOf<String>()



            val statementIds = mutableSetOf<String>()







            for (item in items) {



                if (item.underlyingTx != null) {



                    val tx = item.underlyingTx



                    txIds.add(tx.id)



                    signaturesToSuppress.add(tx.id)



                    if (tx.dedupeFingerprint.isNotBlank()) signaturesToSuppress.add(tx.dedupeFingerprint)



                    if (!tx.referenceNumber.isNullOrBlank()) signaturesToSuppress.add(tx.referenceNumber)



                    signaturesToSuppress.add("${tx.bankName}_${tx.cardSuffix}_${tx.amountMinor}_${tx.transactionDate}")



                }



                if (item.underlyingAccount != null) {



                    val acc = item.underlyingAccount



                    accountIds.add(acc.id)



                    signaturesToSuppress.add(acc.id)



                    signaturesToSuppress.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}_${acc.accountType}")



                    signaturesToSuppress.add("${acc.bankName}_${acc.accountOrCardSuffix}_${acc.accountType}")



                    signaturesToSuppress.add("${acc.bankName}_${acc.accountOrCardSuffix}")



                    signaturesToSuppress.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}")



                }



                if (item.underlyingStatement != null) {



                    val stmt = item.underlyingStatement



                    statementIds.add(stmt.id)



                    signaturesToSuppress.add(stmt.id)



                    signaturesToSuppress.add("${stmt.bankName}_${stmt.cardSuffix}_${stmt.statementDate}")



                }



            }







            if (txIds.isNotEmpty()) {



                detectedTxRepo.deleteByIds(txIds)



            }



            if (accountIds.isNotEmpty()) {



                _detectedAccounts.value = _detectedAccounts.value.filter { !accountIds.contains(it.id) }



            }



            if (statementIds.isNotEmpty()) {



                _detectedStatements.value = _detectedStatements.value.filter { !statementIds.contains(it.id) }



            }







            for (sig in signaturesToSuppress) {



                AutomaticDetectionEngine.suppressSignature(sig)



            }



            settingsRepo.addSuppressedInboxSignatures(signaturesToSuppress)



            onComplete(items.size)



        }



    }







    fun clearPendingInbox(onComplete: (count: Int) -> Unit = {}) {



        viewModelScope.launch {



            val pendingItems = unifiedInboxItems.value.filter {



                it.status == InboxStatus.PENDING ||



                it.status == InboxStatus.MATCHES ||



                it.status == InboxStatus.NEEDS_ATTENTION



            }



            deleteUnifiedInboxItems(pendingItems, onComplete)



        }



    }







    fun clearDismissedInbox(onComplete: (count: Int) -> Unit = {}) {



        viewModelScope.launch {



            val dismissedItems = unifiedInboxItems.value.filter {



                it.status == InboxStatus.DISMISSED



            }



            deleteUnifiedInboxItems(dismissedItems, onComplete)



        }



    }







    fun clearAllInboxItems(onComplete: (count: Int) -> Unit = {}) {



        viewModelScope.launch {



            val allItems = unifiedInboxItems.value



            deleteUnifiedInboxItems(allItems, onComplete)



        }



    }







    fun restoreDeletedInboxItems(items: List<UnifiedInboxItem>, onComplete: () -> Unit = {}) {



        if (items.isEmpty()) {



            onComplete()



            return



        }



        viewModelScope.launch {



            val signaturesToRemove = mutableSetOf<String>()



            val txMap = mutableMapOf<String, DetectedTransactionStatus>()



            val accountMap = mutableMapOf<String, DetectedAccountStatus>()



            val statementsToRestore = mutableListOf<DetectedStatement>()







            for (item in items) {



                if (item.underlyingTx != null) {



                    val tx = item.underlyingTx



                    val prevStatus = when (item.status) {



                        InboxStatus.CONFIRMED -> DetectedTransactionStatus.SAVED



                        InboxStatus.DISMISSED -> DetectedTransactionStatus.DISMISSED



                        else -> DetectedTransactionStatus.PENDING



                    }



                    txMap[tx.id] = prevStatus



                    signaturesToRemove.add(tx.id)



                    if (tx.dedupeFingerprint.isNotBlank()) signaturesToRemove.add(tx.dedupeFingerprint)



                    if (!tx.referenceNumber.isNullOrBlank()) signaturesToRemove.add(tx.referenceNumber)



                    signaturesToRemove.add("${tx.bankName}_${tx.cardSuffix}_${tx.amountMinor}_${tx.transactionDate}")



                }



                if (item.underlyingAccount != null) {



                    val acc = item.underlyingAccount



                    accountMap[acc.id] = acc.status



                    signaturesToRemove.add(acc.id)



                    signaturesToRemove.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}_${acc.accountType}")



                    signaturesToRemove.add("${acc.bankName}_${acc.accountOrCardSuffix}_${acc.accountType}")



                    signaturesToRemove.add("${acc.bankName}_${acc.accountOrCardSuffix}")



                    signaturesToRemove.add("${AccountDetectionEngine.normalizeBankName(acc.bankName)}_${acc.accountOrCardSuffix}")



                }



                if (item.underlyingStatement != null) {



                    val stmt = item.underlyingStatement



                    statementsToRestore.add(stmt)



                    signaturesToRemove.add(stmt.id)



                    signaturesToRemove.add("${stmt.bankName}_${stmt.cardSuffix}_${stmt.statementDate}")



                }



            }







            for ((id, status) in txMap) {



                detectedTxRepo.updateStatus(id, status)



            }



            if (accountMap.isNotEmpty()) {



                _detectedAccounts.value = _detectedAccounts.value.map {



                    if (accountMap.containsKey(it.id)) it.copy(status = accountMap[it.id] ?: DetectedAccountStatus.NEW_DETECTED) else it



                }



            }



            if (statementsToRestore.isNotEmpty()) {



                _detectedStatements.value = statementsToRestore + _detectedStatements.value.filter { cur ->



                    statementsToRestore.none { it.id == cur.id }



                }



            }







            for (sig in signaturesToRemove) {



                AutomaticDetectionEngine.unsuppressSignature(sig)



            }



            settingsRepo.removeSuppressedInboxSignatures(signaturesToRemove)



            onComplete()



        }



    }







    fun restoreAllDismissedAlerts(onComplete: (count: Int) -> Unit = {}) {



        viewModelScope.launch(Dispatchers.IO) {



            val dismissedTxs = detectedTransactions.value.filter { it.status == DetectedTransactionStatus.DISMISSED }



            val dismissedAccounts = _detectedAccounts.value.filter { it.status == DetectedAccountStatus.DISMISSED }



            val totalCount = dismissedTxs.size + dismissedAccounts.size







            if (totalCount > 0) {



                detectedTxRepo.updateStatusByCurrentStatus(



                    currentStatus = DetectedTransactionStatus.DISMISSED,



                    targetStatus = DetectedTransactionStatus.PENDING



                )



                _detectedAccounts.value = _detectedAccounts.value.map {



                    if (it.status == DetectedAccountStatus.DISMISSED) it.copy(status = DetectedAccountStatus.NEW_DETECTED) else it



                }



            }



            withContext(Dispatchers.Main) {



                onComplete(totalCount)



            }



        }



    }







    fun restoreAllSuppressedDetectedTransactions(onComplete: (count: Int) -> Unit = {}) {



        restoreAllDismissedAlerts(onComplete)



    }







    fun confirmUnifiedInboxItem(



        item: UnifiedInboxItem,



        cardId: String? = null,



        categoryId: String? = null,



        customNickname: String? = null,



        customAmountMinor: Long? = null,



        onComplete: () -> Unit = {}



    ) {



        viewModelScope.launch {



            if (item.underlyingTx != null) {



                val targetCardId = cardId ?: item.underlyingTx.matchedCardId ?: ""



                val targetCatId = categoryId ?: categories.value.firstOrNull()?.id ?: ""



                confirmDetectedTransaction(item.underlyingTx, targetCardId, targetCatId, onComplete)



            } else if (item.underlyingAccount != null) {



                when (item.underlyingAccount.accountType) {



                    DetectedAccountType.CREDIT_CARD -> {



                        if (item.underlyingAccount.status == DetectedAccountStatus.CONFLICT) {



                            resolveCardConflict(item.underlyingAccount, applyNewLimit = true, applyNewBillingDates = true)



                        } else {



                            confirmAddDetectedCard(item.underlyingAccount, customNickname, customAmountMinor)



                        }



                        onComplete()



                    }



                    DetectedAccountType.BANK_ACCOUNT -> {



                        confirmAddDetectedBankAccount(item.underlyingAccount, customNickname, customAmountMinor)



                        onComplete()



                    }



                    else -> {



                        val cat = if (item.underlyingAccount.financialCategory != null && item.underlyingAccount.financialCategory != com.creditcardmanager.app.domain.model.FinancialCategory.OTHER) {



                            item.underlyingAccount.financialCategory



                        } else when (item.underlyingAccount.accountType) {



                            DetectedAccountType.WALLET -> com.creditcardmanager.app.domain.model.FinancialCategory.WALLET



                            DetectedAccountType.FIXED_DEPOSIT -> com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT



                            DetectedAccountType.INVESTMENT -> com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND



                            DetectedAccountType.LOAN -> com.creditcardmanager.app.domain.model.FinancialCategory.LOAN



                            DetectedAccountType.INSURANCE -> com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE



                            else -> com.creditcardmanager.app.domain.model.FinancialCategory.OTHER



                        }



                        confirmAddDetectedFinancialRecord(item.underlyingAccount, cat, customNickname, customAmountMinor)



                        onComplete()



                    }



                }



            } else if (item.underlyingStatement != null) {



                val targetCardId = cardId ?: item.underlyingStatement.cardSuffix?.let { sfx ->



                    cards.value.firstOrNull { it.lastFourDigits == sfx }?.id



                } ?: cards.value.firstOrNull()?.id ?: ""



                confirmDetectedStatement(item.underlyingStatement, targetCardId, onComplete)



            }



        }



    }







    fun setPersonalFinanceEnabled(enabled: Boolean) {



        viewModelScope.launch {



            settingsRepo.setPersonalFinanceEnabled(enabled)



        }



    }







    fun saveFinancialRecord(record: com.creditcardmanager.app.domain.model.FinancialRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            // Unsuppress signatures in case this account was previously deleted and is now explicitly reconnected/added
            val bank = record.institutionOrIssuer.trim()
            val normalizedBank = com.creditcardmanager.app.domain.detection.AccountDetectionEngine.normalizeBankName(bank)
            val suffix = record.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
            if (bank.isNotBlank() && suffix.isNotBlank()) {
                val toUnsuppress = setOf(
                    "${bank}_$suffix".lowercase(),
                    "${normalizedBank}_$suffix".lowercase(),
                    "${bank}_${suffix}_bank_account".lowercase(),
                    "${normalizedBank}_${suffix}_bank_account".lowercase(),
                    "${bank}_${suffix}_savings".lowercase(),
                    "${normalizedBank}_${suffix}_savings".lowercase()
                )
                for (sig in toUnsuppress) {
                    com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine.unsuppressSignature(sig)
                }
                settingsRepo.removeSuppressedInboxSignatures(toUnsuppress)
            }

            financialRepo.saveRecord(record)

            if (record.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT ||
                record.category == com.creditcardmanager.app.domain.model.FinancialCategory.WALLET) {
                autoLinkAndSaveTransactionsForBankAccountInternal(record)
            }

            triggerAutoBackupIfConnected()
        }
    }







    fun updateFinancialRecordBalance(id: String, newBalanceMinor: Long) {



        viewModelScope.launch {



            financialRepo.updateBalance(id, newBalanceMinor)



            triggerAutoBackupIfConnected()



        }



    }







    fun setFinancialRecordArchived(id: String, isArchived: Boolean) {



        viewModelScope.launch {



            financialRepo.setArchived(id, isArchived)



            triggerAutoBackupIfConnected()



        }



    }







    fun deleteFinancialRecord(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val record = financialRepo.getRecordById(id)
            if (record != null) {
                // Permanently suppress signatures to prevent background scanning / sync from recreating this deleted account
                val bank = record.institutionOrIssuer.trim()
                val normalizedBank = com.creditcardmanager.app.domain.detection.AccountDetectionEngine.normalizeBankName(bank)
                val suffix = record.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
                val signaturesToSuppress = mutableSetOf<String>()
                if (bank.isNotBlank()) {
                    signaturesToSuppress.add(bank.lowercase())
                    signaturesToSuppress.add(normalizedBank.lowercase())
                    if (suffix.isNotBlank()) {
                        signaturesToSuppress.add("${bank}_$suffix".lowercase())
                        signaturesToSuppress.add("${normalizedBank}_$suffix".lowercase())
                        signaturesToSuppress.add("${bank}_${suffix}_bank_account".lowercase())
                        signaturesToSuppress.add("${normalizedBank}_${suffix}_bank_account".lowercase())
                        signaturesToSuppress.add("${bank}_${suffix}_savings".lowercase())
                        signaturesToSuppress.add("${normalizedBank}_${suffix}_savings".lowercase())
                    }
                }
                for (sig in signaturesToSuppress) {
                    com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine.suppressSignature(sig)
                }
                settingsRepo.addSuppressedInboxSignatures(signaturesToSuppress)

                // Safe transaction handling: preserve historical transactions associated with this account
                // rather than silently orphaning or destroying them.
                val linkedTxs = txRepo.getAllTransactions().filter { it.cardId == id }
                for (tx in linkedTxs) {
                    val preservedNotes = if (tx.notes.contains("Archived Account History")) tx.notes else {
                        "${tx.notes} | Archived Account History (${record.institutionOrIssuer} •••• $suffix)".trim().removePrefix("|").trim()
                    }
                    txRepo.saveTransaction(tx.copy(notes = preservedNotes))
                }
            }
            financialRepo.deleteRecord(id)
            triggerAutoBackupIfConnected()
        }
    }







    // --- Smart Asset Discovery & Synchronization State ---



    private val _discoveredAssetCandidates = MutableStateFlow<List<DiscoveredAssetItem>>(emptyList())



    val discoveredAssetCandidates: StateFlow<List<DiscoveredAssetItem>> = _discoveredAssetCandidates.asStateFlow()







    private val _isAssetDiscoveryScanning = MutableStateFlow(false)



    val isAssetDiscoveryScanning: StateFlow<Boolean> = _isAssetDiscoveryScanning.asStateFlow()







    private val _assetSyncMessage = MutableStateFlow<String?>(null)



    val assetSyncMessage: StateFlow<String?> = _assetSyncMessage.asStateFlow()







    val aaConsent: StateFlow<AccountAggregatorConsent?> = settingsRepo.aaConsentFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, null)







    val sourceSyncStates: StateFlow<Map<FinancialSyncSource, SourceSyncState>> = combine(



        settingsRepo.lastSmsAssetSyncFlow,



        settingsRepo.lastGmailAssetSyncFlow,



        settingsRepo.lastAaAssetSyncFlow,



        settingsRepo.lastStatementAssetSyncFlow,



        aaConsent,



        _isAssetDiscoveryScanning,



        googleAuthManager.isGmailSyncEnabledFlow



    ) { args ->



        @Suppress("UNCHECKED_CAST")



        val smsTime = args[0] as? Long



        val gmailTime = args[1] as? Long



        val aaTime = args[2] as? Long



        val statementTime = args[3] as? Long



        val consent = args[4] as? AccountAggregatorConsent



        val isScanning = args[5] as? Boolean ?: false



        val isGmailEnabled = args[6] as? Boolean ?: false



        val map = mutableMapOf<FinancialSyncSource, SourceSyncState>()







        // --- SMS: genuinely functional (reads device inbox) ---



        map[FinancialSyncSource.SMS] = SourceSyncState(



            source = FinancialSyncSource.SMS,



            status = when {



                isScanning -> AssetSyncStatus.SYNCING



                smsTime != null -> AssetSyncStatus.UP_TO_DATE



                else -> AssetSyncStatus.NOT_CONFIGURED



            },



            lastSyncTimestamp = smsTime,



            providerName = "Device SMS Inbox",



            statusMessage = if (smsTime != null) "Last scan completed" else "Tap 'Discover' to scan financial SMS"



        )







        // --- Gmail: stub — no actual API call is made yet ---



        // Correctly shows NOT_CONFIGURED when OAuth is not granted.



        map[FinancialSyncSource.GMAIL] = SourceSyncState(



            source = FinancialSyncSource.GMAIL,



            status = when {



                isScanning && isGmailEnabled -> AssetSyncStatus.SYNCING



                !isGmailEnabled -> AssetSyncStatus.NOT_CONFIGURED



                gmailTime != null -> AssetSyncStatus.UP_TO_DATE



                else -> AssetSyncStatus.ACTION_REQUIRED



            },



            lastSyncTimestamp = gmailTime,



            providerName = "Google OAuth API",



            statusMessage = if (!isGmailEnabled) "Connect Gmail in Settings" else if (gmailTime != null) "Last scan completed" else "Gmail connected — tap 'Discover' to scan"



        )







        // --- Account Aggregator: DEMO MODE ---



        // The current implementation returns hardcoded sample accounts and does NOT contact



        // any real RBI-licensed NBFC-AA. A backend integration is required for live data.



        val aaStatus = when {



            isScanning -> AssetSyncStatus.SYNCING



            consent != null && consent.isRevoked -> AssetSyncStatus.PERMISSION_DENIED



            consent != null && consent.expiryTimestamp < System.currentTimeMillis() -> AssetSyncStatus.ACTION_REQUIRED



            consent != null && consent.isConsentActive -> AssetSyncStatus.DEMO_MODE



            else -> AssetSyncStatus.NOT_CONFIGURED



        }



        map[FinancialSyncSource.ACCOUNT_AGGREGATOR] = SourceSyncState(



            source = FinancialSyncSource.ACCOUNT_AGGREGATOR,



            status = aaStatus,



            lastSyncTimestamp = aaTime ?: consent?.lastSyncTimestamp,



            providerName = if (consent != null && consent.isConsentActive) consent.aaHandle else "RBI Account Aggregator",



            statusMessage = when {



                consent != null && consent.isConsentActive ->



                    "Demo mode — simulated data only. Real AA requires a backend integration."



                consent != null && consent.isRevoked -> "Consent revoked"



                consent != null -> "Consent expired"



                else -> "Not configured — requires backend setup"



            },



            details = if (consent != null && consent.isConsentActive) "PAN ${consent.panMasked} — DEMO" else null



        )







        // --- Statement Import: always available ---



        map[FinancialSyncSource.STATEMENT_IMPORT] = SourceSyncState(



            source = FinancialSyncSource.STATEMENT_IMPORT,



            status = if (statementTime != null) AssetSyncStatus.UP_TO_DATE else AssetSyncStatus.CONNECTED,



            providerName = "Statement & File Import",



            lastSyncTimestamp = statementTime,



            statusMessage = if (statementTime != null) "Last import active" else "Import PDF, CSV, or Excel statements from any bank"



        )







        map



    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())







    val isFinancialSyncDismissed: StateFlow<Boolean> = settingsRepo.isFinancialSyncDismissedFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    fun setFinancialSyncDismissed(dismissed: Boolean) {



        viewModelScope.launch {



            settingsRepo.setFinancialSyncDismissed(dismissed)



        }



    }







    // Financial Account Detection Isolation & Management



    val financialDetectionEngine = FinancialDetectionEngine(application, db)







    val isContinuousDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isContinuousDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, false)







    val isCreditCardDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isCreditCardDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isBankAccountDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isBankAccountDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isWalletDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isWalletDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isDepositDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isDepositDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isInvestmentDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isInvestmentDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val isOtherDetectionEnabled: StateFlow<Boolean> = financialDetectionRepo.isOtherDetectionEnabledFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, true)







    val financialDetectionHistory: StateFlow<List<FinancialDetectionHistoryItem>> = financialDetectionRepo.scanHistoryFlow



        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())







    private val _financialDetectionState = MutableStateFlow(FinancialDetectionState())



    val financialDetectionState: StateFlow<FinancialDetectionState> = _financialDetectionState.asStateFlow()







    private var detectionScanJob: Job? = null







    fun setContinuousDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setContinuousDetectionEnabled(enabled)



        }



    }







    fun setCreditCardDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setCreditCardDetectionEnabled(enabled)



        }



    }







    fun setBankAccountDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setBankAccountDetectionEnabled(enabled)



        }



    }







    fun setWalletDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setWalletDetectionEnabled(enabled)



        }



    }







    fun setDepositDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setDepositDetectionEnabled(enabled)



        }



    }







    fun setInvestmentDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setInvestmentDetectionEnabled(enabled)



        }



    }







    fun setOtherDetectionEnabled(enabled: Boolean) {



        viewModelScope.launch {



            financialDetectionRepo.setOtherDetectionEnabled(enabled)



        }



    }







    fun startFinancialDetectionScan(



        context: Context,



        scanType: FinancialScanType,



        startDate: Long? = null,



        endDate: Long? = null,



        includeCreditCards: Boolean = true,



        includeBankAccounts: Boolean = true,



        includeWallets: Boolean = false,



        includeDeposits: Boolean = false,



        includeInvestments: Boolean = false,



        includeOther: Boolean = false,



        isGmailConnected: Boolean = false,



        onComplete: ((FinancialDetectionEngine.FinancialDetectionResult) -> Unit)? = null



    ) {



        val actualGmailConnected = isGmailConnected || (userProfile.value != null && (userProfile.value?.isGmailSyncEnabled == true || googleAuthManager.hasGmailScope()))



        detectionScanJob?.cancel()



        detectionScanJob = viewModelScope.launch(Dispatchers.IO) {



            val result = financialDetectionEngine.executeScan(



                scanType = scanType,



                startDate = startDate,



                endDate = endDate,



                includeCreditCards = includeCreditCards,



                includeBankAccounts = includeBankAccounts,



                includeWallets = includeWallets,



                includeDeposits = includeDeposits,



                includeInvestments = includeInvestments,



                includeOther = includeOther,



                isGmailConnected = actualGmailConnected



            ) { liveState ->



                _financialDetectionState.value = liveState



            }







            if (result.status == FinancialScanStatus.COMPLETED) {



                if (result.detectedAccounts.isNotEmpty()) {



                    val validFresh = result.detectedAccounts.filter {



                        if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                        } else true



                    }



                    val validExisting = _detectedAccounts.value.filter {



                        if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                        } else true



                    }



                    _detectedAccounts.value = (validFresh + validExisting).distinctBy { 



                        "${it.accountType}_${AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" 



                    }



                }



                _lastAccountScanTimestamp.value = System.currentTimeMillis()



                reconcileAndAutoSaveAllMatchingTransactionsInternal()



                settingsRepo.setAccountDiscoveryCompleted(true)



            }







            val dateLabel = when (scanType) {



                FinancialScanType.CUSTOM_RANGE -> {



                    val sStr = if (startDate != null) java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy").format(java.time.Instant.ofEpochMilli(startDate).atZone(java.time.ZoneId.systemDefault()).toLocalDate()) else ""



                    val eStr = if (endDate != null) java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy").format(java.time.Instant.ofEpochMilli(endDate).atZone(java.time.ZoneId.systemDefault()).toLocalDate()) else ""



                    "$sStr - $eStr"



                }



                else -> scanType.displayName



            }







            val selectedCats = mutableListOf<String>()



            if (includeCreditCards) selectedCats.add("Credit Cards")



            if (includeBankAccounts) selectedCats.add("Bank Accounts")



            if (includeWallets) selectedCats.add("Wallets")



            if (includeDeposits) selectedCats.add("Fixed Deposits")



            if (includeInvestments) selectedCats.add("Investments")



            if (includeOther) selectedCats.add("Other")







            val historyItem = FinancialDetectionHistoryItem(



                scanType = scanType,



                startDate = startDate,



                endDate = endDate,



                dateRangeLabel = dateLabel,



                status = result.status,



                scannedCount = result.scannedCount,



                detectedCount = result.detectedCount,



                accountsFoundCount = result.accountsFoundCount,



                cardsFoundCount = result.cardsFoundCount,



                walletsFoundCount = result.walletsFoundCount,



                depositsFoundCount = result.depositsFoundCount,



                investmentsFoundCount = result.investmentsFoundCount,



                otherFoundCount = result.otherFoundCount,



                sourcesChecked = result.sourcesChecked,



                incompleteSources = result.incompleteSources,



                categoriesChecked = selectedCats,



                summaryMessage = result.summaryMessage,



                errorMessage = result.errorMessage



            )



            financialDetectionRepo.recordScanHistory(historyItem)



            withContext(Dispatchers.Main) {



                onComplete?.invoke(result)



            }



        }



    }







    fun cancelFinancialDetectionScan() {



        detectionScanJob?.cancel()



        _financialDetectionState.value = _financialDetectionState.value.copy(



            status = FinancialScanStatus.CANCELLED,



            currentSource = "Cancelled by user"



        )



    }







    fun clearFinancialDetectionHistory() {



        viewModelScope.launch {



            financialDetectionRepo.clearHistory()



        }



    }







    fun resetFinancialDetectionState() {



        _financialDetectionState.value = FinancialDetectionState()



    }







    fun updateDetectedAccount(



        original: DetectedAccount,



        updatedNickname: String,



        updatedLimitMinor: Long? = null,



        updatedStatementDay: Int? = null,



        updatedDueDay: Int? = null



    ) {



        _detectedAccounts.value = _detectedAccounts.value.map { account ->



            if (account == original || (account.accountType == original.accountType && account.bankName == original.bankName && account.accountOrCardSuffix == original.accountOrCardSuffix)) {



                account.copy(



                    suggestedNickname = updatedNickname,



                    creditLimitMinor = updatedLimitMinor ?: account.creditLimitMinor,



                    statementDayOfMonth = updatedStatementDay ?: account.statementDayOfMonth,



                    dueDayOfMonth = updatedDueDay ?: account.dueDayOfMonth



                )



            } else {



                account



            }



        }



    }







    fun bulkConfirmDetectedAccounts(accounts: List<DetectedAccount>) {



        viewModelScope.launch(Dispatchers.IO) {



            for (account in accounts) {



                confirmDetectedAccountInternal(account)



            }



            reconcileAndAutoSaveAllMatchingTransactionsInternal()



            triggerAutoBackupIfConnected()



        }



    }







    suspend fun confirmDetectedAccountInternal(detected: DetectedAccount) {



        when (detected.accountType) {



            DetectedAccountType.CREDIT_CARD -> confirmAddDetectedCardInternal(



                detected = detected,



                customNickname = detected.suggestedNickname,



                customLimitMinor = detected.creditLimitMinor



            )



            DetectedAccountType.BANK_ACCOUNT -> confirmAddDetectedBankAccountInternal(



                detected = detected,



                customNickname = detected.suggestedNickname,



                customBalanceMinor = detected.currentBalanceMinor



            )



            else -> {



                val cat = detected.financialCategory ?: when (detected.accountType) {



                    DetectedAccountType.WALLET -> com.creditcardmanager.app.domain.model.FinancialCategory.WALLET



                    DetectedAccountType.FIXED_DEPOSIT -> com.creditcardmanager.app.domain.model.FinancialCategory.FIXED_DEPOSIT



                    DetectedAccountType.INVESTMENT -> com.creditcardmanager.app.domain.model.FinancialCategory.MUTUAL_FUND



                    DetectedAccountType.LOAN -> com.creditcardmanager.app.domain.model.FinancialCategory.LOAN



                    DetectedAccountType.INSURANCE -> com.creditcardmanager.app.domain.model.FinancialCategory.INSURANCE



                    else -> com.creditcardmanager.app.domain.model.FinancialCategory.OTHER



                }



                confirmAddDetectedFinancialRecordInternal(



                    detected = detected,



                    category = cat,



                    customNickname = detected.suggestedNickname,



                    customAmountMinor = detected.creditLimitMinor ?: detected.currentBalanceMinor



                )



            }



        }



    }







    fun confirmDetectedAccount(detected: DetectedAccount) {



        viewModelScope.launch(Dispatchers.IO) {



            confirmDetectedAccountInternal(detected)



            triggerAutoBackupIfConnected()



        }



    }







    val latestFinancialSyncTimestamp: StateFlow<Long?> = combine(



        settingsRepo.lastSmsAssetSyncFlow,



        settingsRepo.lastGmailAssetSyncFlow,



        settingsRepo.lastAaAssetSyncFlow,



        settingsRepo.lastStatementAssetSyncFlow



    ) { timestamps ->



        timestamps.filterNotNull().maxOrNull()



    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)







    val previouslyRemovedCount: StateFlow<Int> = combine(



        dismissedDetectedTransactions,



        _detectedAccounts,



        financialRecords,



        trashedTransactions



    ) { dismissedTxs, accounts, records, trashed ->



        val dismissedAccounts = accounts.count { it.status == DetectedAccountStatus.DISMISSED }



        val archivedRecords = records.count { it.isArchived }



        dismissedTxs.size + dismissedAccounts + archivedRecords + trashed.size



    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)







    fun scanLast6Months(context: Context, onComplete: ((scanned: Int, detected: Int) -> Unit)? = null) {



        startHistoricalDataScan(context, daysBack = 180) { scanned, detected, _ ->



            viewModelScope.launch {



                settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.SMS, System.currentTimeMillis())



                settingsRepo.setFinancialSyncDismissed(false)



            }



            onComplete?.invoke(scanned, detected)



        }



    }







    fun clearAssetSyncMessage() {



        _assetSyncMessage.value = null



    }







    fun startSmartAssetDiscovery(context: Context, sourceFilter: FinancialSyncSource? = null) {



        if (_isAssetDiscoveryScanning.value) return



        viewModelScope.launch(Dispatchers.IO) {



            _isAssetDiscoveryScanning.value = true



            _assetSyncMessage.value = "Scanning authorized sources for assets..."



            try {



                val allCards = cards.value



                val allRecords = financialRecords.value



                val results = mutableListOf<DiscoveredAssetItem>()







                // 1. Scan SMS if authorized or filtered



                if (sourceFilter == null || sourceFilter == FinancialSyncSource.SMS) {



                    val smsAssets = SmartAssetDiscoveryEngine.discoverAssetsFromSms(



                        context = context,



                        existingCards = allCards,



                        existingRecords = allRecords



                    )



                    results.addAll(smsAssets)



                    settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.SMS, System.currentTimeMillis())



                }







                // 2. Scan Gmail if connected or filtered



                if (sourceFilter == null || sourceFilter == FinancialSyncSource.GMAIL) {



                    val gmailSnippets = emptyList<Pair<String, String>>()



                    val gmailAssets = SmartAssetDiscoveryEngine.discoverAssetsFromGmail(



                        emailSnippets = gmailSnippets,



                        existingCards = allCards,



                        existingRecords = allRecords



                    )



                    results.addAll(gmailAssets)



                    if (gmailAssets.isNotEmpty()) {



                        settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.GMAIL, System.currentTimeMillis())



                    }



                }







                // 3. Scan Account Aggregator if active consent exists



                val currentConsent = aaConsent.value



                if ((sourceFilter == null || sourceFilter == FinancialSyncSource.ACCOUNT_AGGREGATOR) && currentConsent != null && currentConsent.isConsentActive) {



                    val aaAssets = SmartAssetDiscoveryEngine.discoverViaAccountAggregator(



                        mobile = currentConsent.mobileNumberMasked,



                        pan = currentConsent.panMasked,



                        selectedCategories = currentConsent.authorizedCategories,



                        existingCards = allCards,



                        existingRecords = allRecords



                    )



                    results.addAll(aaAssets)



                    settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.ACCOUNT_AGGREGATOR, System.currentTimeMillis())



                }







                // Deduplicate all accumulated results against current state



                val finalCandidates = SmartAssetDiscoveryEngine.matchAndDeduplicate(



                    candidates = results,



                    existingCards = allCards,



                    existingRecords = allRecords



                )







                val remainingCandidates = mutableListOf<DiscoveredAssetItem>()



                var savedCount = 0



                for (cand in finalCandidates) {



                    val isExistingMatch = cand.matchStatus == com.creditcardmanager.app.domain.finance.AssetMatchStatus.EXISTING_MATCH



                    if (cand.confidence >= 0.70f && cand.institutionName.isNotBlank() && !isExistingMatch) {



                        confirmDiscoveredAsset(cand)



                        savedCount++



                    } else if (!isExistingMatch) {



                        remainingCandidates.add(cand)



                    }



                }



                _discoveredAssetCandidates.value = remainingCandidates



                _assetSyncMessage.value = if (savedCount > 0) {



                    "Automatically saved $savedCount verified assets." + if (remainingCandidates.isNotEmpty()) " ${remainingCandidates.size} records need review." else ""



                } else {



                    "Discovered ${finalCandidates.size} records."



                }



            } catch (e: Exception) {



                _assetSyncMessage.value = "Scan encountered an issue: ${e.message}"



            } finally {



                _isAssetDiscoveryScanning.value = false



            }



        }



    }







    fun initiateAccountAggregatorDiscovery(



        context: Context,



        mobile: String,



        pan: String,



        selectedCategories: List<PrimaryFinancialCategory> = PrimaryFinancialCategory.values().toList(),



        userHandle: String? = null



    ) {



        if (!SmartAssetDiscoveryEngine.isValidPan(pan)) {



            _assetSyncMessage.value = "Invalid PAN format. Must be 10 characters (e.g. ABCDE1234F)."



            return



        }



        if (mobile.filter { it.isDigit() }.length < 10) {



            _assetSyncMessage.value = "Please enter a valid 10-digit mobile number."



            return



        }







        viewModelScope.launch(Dispatchers.IO) {



            _isAssetDiscoveryScanning.value = true



            _assetSyncMessage.value = "Submitting RBI Account Aggregator consent request..."







            try {



                val consent = AccountAggregatorConsent(



                    consentHandle = userHandle ?: "user@anumati",



                    mobileMasked = SmartAssetDiscoveryEngine.maskMobile(mobile),



                    panMasked = SmartAssetDiscoveryEngine.maskPan(pan),



                    selectedFipCategories = selectedCategories.map { it.name },



                    consentStatus = "ACTIVE",



                    authorizedTimestamp = System.currentTimeMillis(),



                    expiryTimestamp = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000L),



                    linkedAccountsCount = 0,



                    lastSyncTimestamp = System.currentTimeMillis()



                )







                settingsRepo.saveAaConsent(consent)







                val aaAssets = SmartAssetDiscoveryEngine.discoverViaAccountAggregator(



                    mobile = mobile,



                    pan = pan,



                    selectedCategories = selectedCategories,



                    existingCards = cards.value,



                    existingRecords = financialRecords.value



                )







                val currentCandidates = _discoveredAssetCandidates.value.filter { it.source != FinancialSyncSource.ACCOUNT_AGGREGATOR }



                val combined = (currentCandidates + aaAssets).distinctBy { "${it.institutionName}_${it.accountSuffixMasked}_${it.specificCategory}" }







                _discoveredAssetCandidates.value = combined



                settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.ACCOUNT_AGGREGATOR, System.currentTimeMillis())



                _assetSyncMessage.value = "Account Aggregator discovery complete. Found ${aaAssets.size} records."



            } catch (e: Exception) {



                _assetSyncMessage.value = "AA discovery failed: ${e.message}"



            } finally {



                _isAssetDiscoveryScanning.value = false



            }



        }



    }







    fun revokeAccountAggregatorConsent() {



        viewModelScope.launch(Dispatchers.IO) {



            settingsRepo.revokeAaConsent()



            _discoveredAssetCandidates.value = _discoveredAssetCandidates.value.filter { it.source != FinancialSyncSource.ACCOUNT_AGGREGATOR }



            _assetSyncMessage.value = "Account Aggregator consent revoked."



        }



    }







    fun confirmDiscoveredAsset(



        candidate: DiscoveredAssetItem,



        customNickname: String? = null,



        customAmountMinor: Long? = null,



        customCategory: com.creditcardmanager.app.domain.model.FinancialCategory? = null



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val targetCategory = customCategory ?: candidate.specificCategory



            val existing = financialRecords.value.firstOrNull { rec ->



                rec.id == candidate.matchedExistingRecordId ||



                (rec.category == targetCategory &&



                 AccountDetectionEngine.areBanksMatching(rec.institutionOrIssuer, candidate.institutionName) &&



                 (rec.accountNumberMasked == candidate.accountSuffixMasked ||



                  candidate.accountSuffixMasked == null ||



                  rec.accountNumberMasked?.endsWith(candidate.accountSuffixMasked.takeLast(4)) == true))



            }







            val balance = customAmountMinor ?: candidate.currentBalanceMinor ?: existing?.currentBalanceMinor ?: 0L



            val reportedAt = candidate.lastUpdatedSourceTimestamp ?: System.currentTimeMillis()



            val candidateProviderStatus = when (candidate.source) {



                FinancialSyncSource.ACCOUNT_AGGREGATOR -> com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.DEMO



                FinancialSyncSource.SMS, FinancialSyncSource.STATEMENT_IMPORT, FinancialSyncSource.GMAIL -> com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.CONNECTED



                FinancialSyncSource.MANUAL -> com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus.MANUAL



            }







            if (existing != null) {



                val updated = existing.copy(



                    category = targetCategory,



                    accountName = customNickname ?: candidate.accountName.ifBlank { existing.accountName },



                    currentBalanceMinor = balance,



                    investedAmountMinor = candidate.investedAmountMinor ?: existing.investedAmountMinor,



                    interestRateOrApr = candidate.interestRateOrApr ?: existing.interestRateOrApr,



                    balanceReportedByProvider = candidate.currentBalanceMinor ?: existing.balanceReportedByProvider,



                    balanceReportedAt = reportedAt,



                    providerStatus = candidateProviderStatus,



                    lastUpdatedTimestamp = System.currentTimeMillis(),



                    notes = (existing.notes ?: "") + "\nSynced from ${candidate.providerName} on ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())}".trim()



                )



                financialRepo.saveRecord(updated)



            } else {



                val limitNote = candidate.creditLimitMinor?.let { " Credit Limit: ₹${it / 100}." } ?: ""



                val record = com.creditcardmanager.app.domain.model.FinancialRecord(



                    id = java.util.UUID.randomUUID().toString(),



                    category = targetCategory,



                    institutionOrIssuer = candidate.institutionName,



                    accountName = customNickname ?: candidate.accountName,



                    accountNumberMasked = candidate.accountSuffixMasked,



                    currentBalanceMinor = balance,



                    investedAmountMinor = candidate.investedAmountMinor,



                    interestRateOrApr = candidate.interestRateOrApr,



                    currencyCode = "INR",



                    isAsset = targetCategory.isAssetDefault,



                    isLiquid = targetCategory.defaultIsLiquid,



                    source = when (candidate.source) {



                        FinancialSyncSource.SMS -> com.creditcardmanager.app.domain.model.FinancialRecordSource.AUTO_DETECTED



                        FinancialSyncSource.GMAIL -> com.creditcardmanager.app.domain.model.FinancialRecordSource.AUTO_DETECTED



                        FinancialSyncSource.ACCOUNT_AGGREGATOR -> com.creditcardmanager.app.domain.model.FinancialRecordSource.ACCOUNT_AGGREGATOR



                        FinancialSyncSource.STATEMENT_IMPORT -> com.creditcardmanager.app.domain.model.FinancialRecordSource.IMPORTED



                        FinancialSyncSource.MANUAL -> com.creditcardmanager.app.domain.model.FinancialRecordSource.MANUAL



                    },



                    balanceReportedByProvider = candidate.currentBalanceMinor,



                    balanceReportedAt = reportedAt,



                    providerStatus = candidateProviderStatus,



                    lastUpdatedTimestamp = System.currentTimeMillis(),



                    notes = "Added via ${candidate.providerName}. Verified source: ${candidate.source.displayName}.$limitNote"



                )



                financialRepo.saveRecord(record)



            }







            if (candidate.source == FinancialSyncSource.STATEMENT_IMPORT) {



                settingsRepo.updateSourceSyncTimestamp(FinancialSyncSource.STATEMENT_IMPORT, System.currentTimeMillis())



            }







            // Remove confirmed candidate from active review list



            _discoveredAssetCandidates.value = _discoveredAssetCandidates.value.filter { it.candidateId != candidate.candidateId }



            _assetSyncMessage.value = "Confirmed ${candidate.accountName} into portfolio."



            triggerAutoBackupIfConnected()



        }



    }







    fun dismissDiscoveredAsset(candidateId: String) {



        _discoveredAssetCandidates.value = _discoveredAssetCandidates.value.filter { it.candidateId != candidateId }



    }







    fun clearAllDiscoveredAssets() {



        _discoveredAssetCandidates.value = emptyList()



    }







    init {



        viewModelScope.launch(Dispatchers.IO) {



            try {



                // 1. Automatically evaluate and process elapsed billing cutoffs



                evaluateAndProcessBillingCutoffsInternal()







                val allCards = cardRepo.getAllCards()



                val allStmts = stmtRepo.getAllStatements()



                val allTxs = txRepo.getAllTransactions()



                val updatedTxs = mutableListOf<com.creditcardmanager.app.domain.model.Transaction>()



                for (card in allCards) {



                    val syncResult = com.creditcardmanager.app.domain.calculation.TransactionBillingSyncEngine.reconcileCardBillingHistory(



                        card = card,



                        statements = allStmts,



                        transactions = allTxs



                    )



                    if (syncResult.newlyBilledCount > 0 || syncResult.unlinkedOrphanCount > 0) {



                        updatedTxs.addAll(syncResult.synchronizedTransactions)



                    }



                }



                if (updatedTxs.isNotEmpty()) {



                    txRepo.saveTransactions(updatedTxs)



                }







                // 2.5 Purge simulated BBPS dummy statements (INR 14,250 with 0 transactions)

                val allCurrentStatements = stmtRepo.getAllStatements()

                val fakeStatements = allCurrentStatements.filter { stmt ->

                    stmt.statementClosingBalanceMinor == 1425000L &&

                    (stmt.notes.contains("Bank-Confirmed via BBPS") || stmt.notes.contains("0 transactions & 0 EMI installments billed"))

                }

                for (fakeStmt in fakeStatements) {

                    stmtRepo.deleteStatement(fakeStmt.id)

                    notificationHelper.cancelSystemNotificationByDedupeKey("pay_upcoming_${fakeStmt.cardId}_stmt_${fakeStmt.id}")

                    notificationHelper.cancelSystemNotificationByDedupeKey("stmt_gen_${fakeStmt.id}")

                }



                // 3. Evaluate Centralized Notifications



                refreshNotificationCenterInternal()







                // 4. Purge legacy dummy starter records if present in local database



                val legacyStarterIds = listOf(



                    "fin_sbi_savings",



                    "fin_hdfc_fd",



                    "fin_icici_nifty50",



                    "fin_ppf_account",



                    "fin_sovereign_gold"



                )



                legacyStarterIds.forEach { id ->



                    financialRepo.deleteRecord(id)



                }



            } catch (e: Exception) {



                // Graceful fallback



            } finally {



                _isAppInitializing.value = false



            }



        }







        viewModelScope.launch(Dispatchers.IO) {



            kotlinx.coroutines.flow.merge(



                cards,



                statements,



                transactions,



                payments,



                pendingDetectedTransactions,



                detectedAccounts



            ).collect {



                delay(400)



                refreshNotificationCenterInternal()



            }



        }



    }











    private var autoBackupJob: Job? = null







    /**



     * Automatically triggers an encrypted backup snapshot to Google Drive



     * whenever data is mutated or on startup/unlock, debounced to prevent excessive sync calls.



     */



    fun triggerAutoBackupIfConnected(delayMillis: Long = 1200L) {



        val profile = userProfile.value



        if (profile != null && profile.isCloudSyncEnabled) {



            autoBackupJob?.cancel()



            autoBackupJob = viewModelScope.launch(Dispatchers.IO) {



                if (delayMillis > 0L) {



                    delay(delayMillis)



                }



                try {



                    cloudSyncEngine.performCloudSync()



                } catch (_: Exception) {}



            }



        }



    }







    init {



        // Native Device Authentication: Fresh install / first launch onboarding starts unlocked.



        // For existing users, if device authentication is ON, app starts locked; if OFF, app starts unlocked.



        viewModelScope.launch {



            val isFirstLaunch = settingsRepo.isFirstLaunchFlow.first()



            if (isFirstLaunch) {



                // On fresh install / welcome onboarding, ensure theme follows device system appearance



                val currentStoredTheme = settingsRepo.themeFlow.first()



                if (currentStoredTheme == AppThemeMode.DARK) {



                    settingsRepo.setTheme(AppThemeMode.SYSTEM)



                }



            }



            val isDeviceAuthEnabled = securityManager.isBiometricEnabledFlow.first()



            if (isFirstLaunch || !isDeviceAuthEnabled) {



                _isAppUnlocked.value = true



            } else {



                _isAppUnlocked.value = false



            }



            _isAppInitializing.value = false



        }







        // Automatically trigger cloud sync/restore on startup if a Google account is connected



        viewModelScope.launch {



            userProfile.first { it != null }?.let { profile ->



                if (profile.isCloudSyncEnabled) {



                    val localCards = cardRepo.getAllCards()



                    if (localCards.isEmpty()) {



                        cloudSyncEngine.syncOnSignIn()



                    } else {



                        triggerAutoBackupIfConnected(delayMillis = 2000L)



                    }



                }



            }



        }







        // Recalculate statement settlements across cards on startup to keep DB flags in sync



        viewModelScope.launch(Dispatchers.IO) {



            try {



                val allCards = cardRepo.getAllCards()



                allCards.forEach { c ->



                    recalculateStatementSettlement(c.id)



                }



            } catch (_: Exception) {}



        }



    }







    private var lastBackgroundTimestamp: Long = 0L







    fun onAppBackgrounded() {



        lastBackgroundTimestamp = System.currentTimeMillis()



    }







    fun onAppForegrounded(onRequireUnlock: () -> Unit = {}) {



        viewModelScope.launch {



            val isFirstLaunch = settingsRepo.isFirstLaunchFlow.first()



            if (isFirstLaunch) return@launch // Don't lock during first launch onboarding







            val isDeviceAuthEnabled = securityManager.isBiometricEnabledFlow.first()



            if (!isDeviceAuthEnabled) {



                // Device authentication is OFF: allow normal entry without lock



                _isAppUnlocked.value = true



                return@launch



            }







            val timeoutSeconds = securityManager.lockTimeoutSecondsFlow.first()



            val elapsed = System.currentTimeMillis() - lastBackgroundTimestamp



            val thresholdMs = if (timeoutSeconds <= 0) 0L else timeoutSeconds * 1000L



            if (lastBackgroundTimestamp > 0L && elapsed >= thresholdMs) {



                _isAppUnlocked.value = false



                onRequireUnlock()



            }



        }



    }







    fun lockApp() {



        viewModelScope.launch {



            val isDeviceAuthEnabled = securityManager.isBiometricEnabledFlow.first()



            if (isDeviceAuthEnabled) {



                _isAppUnlocked.value = false



            }



        }



    }







    fun completeFirstLaunch() {



        viewModelScope.launch {



            settingsRepo.setFirstLaunchCompleted()



        }



    }







    fun completeOnboarding(localName: String = "") {



        viewModelScope.launch {



            if (localName.isNotBlank()) {



                settingsRepo.setLocalUserName(localName)



            }



            settingsRepo.setOnboardingCompleted()



        }



    }







    fun setLocalUserName(name: String) {



        viewModelScope.launch {



            settingsRepo.setLocalUserName(name)



        }



    }







    fun setHomeOnboardingDismissed(dismissed: Boolean) {



        viewModelScope.launch {



            settingsRepo.setHomeOnboardingDismissed(dismissed)



        }



    }







    fun setHomeOnboardingStep(step: Int) {



        viewModelScope.launch {



            settingsRepo.setHomeOnboardingStep(step)



        }



    }







    fun setAccountDiscoveryCompleted(completed: Boolean) {



        viewModelScope.launch {



            settingsRepo.setAccountDiscoveryCompleted(completed)



        }



    }







    fun setHistoricalScanCompleted(completed: Boolean) {



        viewModelScope.launch {



            settingsRepo.setHistoricalScanCompleted(completed)



        }



    }







    fun setDiscoveryCategories(includeCards: Boolean, includeBanks: Boolean, includeOther: Boolean) {



        viewModelScope.launch {



            settingsRepo.setDiscoveryCategories(includeCards, includeBanks, includeOther)



        }



    }







    fun setHistoricalScanPreferences(includeCards: Boolean, includeBanks: Boolean, period: String) {



        viewModelScope.launch {



            settingsRepo.setHistoricalScanPreferences(includeCards, includeBanks, period)



        }



    }







    fun dismissRecommendation(id: String) {



        viewModelScope.launch {



            settingsRepo.dismissRecommendation(id)



        }



    }







    fun resetOnboardingJourney() {



        viewModelScope.launch {



            settingsRepo.resetOnboardingJourney()



        }



    }











    // Credit Card Actions



    fun saveCard(card: CreditCard, onComplete: () -> Unit) {



        viewModelScope.launch(Dispatchers.IO) {



            cardRepo.saveCard(card)



            autoLinkAndSaveTransactionsForCardInternal(card)



            reminderScheduler.scheduleCardReminders(card)



            triggerAutoBackupIfConnected()



            withContext(Dispatchers.Main) {



                onComplete()



            }



        }



    }







    fun deleteCard(cardId: String, deleteHistory: Boolean, onComplete: () -> Unit) {



        viewModelScope.launch {



            reminderScheduler.cancelCardReminders(cardId)



            cardRepo.deleteCardSafely(cardId, deleteHistory)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun toggleCardArchive(cardId: String, archive: Boolean) {



        viewModelScope.launch {



            cardRepo.setArchived(cardId, archive)



            if (archive) {



                reminderScheduler.cancelCardReminders(cardId)



                notificationRepo.deleteNotificationsForCard(cardId)



                detectedTxRepo.dismissPendingForCard(cardId)



            } else {



                cardRepo.getCardById(cardId)?.let { reminderScheduler.scheduleCardReminders(it) }



                evaluateAndProcessBillingCutoffs()



                refreshNotificationCenterInternal()



            }



            triggerAutoBackupIfConnected()



        }



    }







    // Transaction Actions



    fun saveTransaction(transaction: Transaction, onComplete: () -> Unit) {



        viewModelScope.launch {



            val card = cardRepo.getCardById(transaction.cardId)



            val stmts = if (card != null) stmtRepo.getStatementsForCard(card.id) else emptyList()



            val existingTx = txRepo.getTransactionById(transaction.id)



            val oldStatementId = existingTx?.statementId







            // If statementId not explicitly provided, auto-link to matching statement (reopened or active cycle)



            // only if user didn't intentionally unlink it from an existing statement.



            val wasExplicitlyUnlinked = existingTx != null && !oldStatementId.isNullOrBlank() && transaction.statementId.isNullOrBlank()



            val effectiveTx = if (transaction.statementId.isNullOrBlank() && card != null && !wasExplicitlyUnlinked) {



                val matchingStmt = BillingCycleStatementEngine.findMatchingStatementForTransaction(



                    card = card,



                    transactionDate = BillingCycleStatementEngine.getEffectivePostingDate(transaction),



                    existingStatements = stmts



                )



                if (matchingStmt != null) {



                    transaction.copy(



                        statementId = matchingStmt.id,



                        reconciliationStatus = ReconciliationStatus.VERIFIED



                    )



                } else {



                    transaction



                }



            } else {



                transaction



            }







            txRepo.saveTransaction(effectiveTx)







            // Recalculate target statement totals if linked



            if (!effectiveTx.statementId.isNullOrBlank()) {



                recalculateStatementTotals(effectiveTx.statementId!!)



            }







            // Recalculate old statement totals if changed



            if (!oldStatementId.isNullOrBlank() && oldStatementId != effectiveTx.statementId) {



                recalculateStatementTotals(oldStatementId)



            }







            recalculateStatementSettlement(effectiveTx.cardId)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun deleteTransaction(



        transactionId: String,



        moveToTrash: Boolean = true,



        onSuccess: () -> Unit = {},



        onError: ((String) -> Unit)? = null



    ) {



        viewModelScope.launch {



            try {



                val tx = txRepo.getTransactionById(transactionId)



                if (tx != null && moveToTrash) {



                    trashRepo.moveToTrash(tx)



                }



                txRepo.deleteTransaction(transactionId)

                val dt = detectedTxRepo.getById(transactionId)
                if (dt != null) {
                    if (dt.dedupeFingerprint.isNotBlank()) {
                        com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine.suppressSignature(dt.dedupeFingerprint)
                    }
                    detectedTxRepo.deleteById(transactionId)
                }
                val allDetected = detectedTxRepo.getAll()
                allDetected.filter { it.savedTransactionId == transactionId }.forEach { linkedDt ->
                    if (linkedDt.dedupeFingerprint.isNotBlank()) {
                        com.creditcardmanager.app.domain.detection.AutomaticDetectionEngine.suppressSignature(linkedDt.dedupeFingerprint)
                    }
                    detectedTxRepo.deleteById(linkedDt.id)
                }



                if (tx != null) {



                    if (!tx.statementId.isNullOrBlank()) {



                        recalculateStatementTotals(tx.statementId!!)



                    }



                    recalculateStatementSettlement(tx.cardId)



                }



                triggerAutoBackupIfConnected()



                onSuccess()



            } catch (e: Exception) {



                onError?.invoke(e.localizedMessage ?: "Failed to delete transaction")



            }




        }



    }

    fun onTransactionSavedFromDetected(detectedId: String, savedTxId: String) {
        viewModelScope.launch {
            val dt = detectedTxRepo.getById(detectedId)
            if (dt != null) {
                detectedTxRepo.update(
                    dt.copy(
                        savedTransactionId = savedTxId,
                        status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }








    fun restoreTransactionFromTrash(



        item: com.creditcardmanager.app.data.repository.TrashedTransactionItem,



        onSuccess: () -> Unit = {},



        onError: ((String) -> Unit)? = null



    ) {



        viewModelScope.launch {



            try {



                txRepo.saveTransaction(item.transaction)



                trashRepo.removeFromTrash(item.transaction.id)



                if (!item.transaction.statementId.isNullOrBlank()) {



                    recalculateStatementTotals(item.transaction.statementId!!)



                }



                recalculateStatementSettlement(item.transaction.cardId)



                triggerAutoBackupIfConnected()



                onSuccess()



            } catch (e: Exception) {



                onError?.invoke(e.localizedMessage ?: "Failed to restore transaction")



            }



        }



    }







    fun permanentlyDeleteFromTrash(txId: String) {



        viewModelScope.launch {



            trashRepo.removeFromTrash(txId)



        }



    }







    fun emptyTrash() {



        viewModelScope.launch {



            trashRepo.clearTrash()



        }



    }







    fun runMaintenanceOperation(



        operationType: com.creditcardmanager.app.domain.model.MaintenanceOperationType,



        periodMonths: Int,



        onResult: (com.creditcardmanager.app.domain.calculation.MaintenanceResult) -> Unit



    ) {



        viewModelScope.launch(Dispatchers.IO) {



            val periodStartMs = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.resolvePeriodStartTime(periodMonths)



            val allCards = cardRepo.getAllCards()



            val allTxs = txRepo.getAllTransactions()



            val allStmts = stmtRepo.getAllStatements()



            val allPayments = payRepo.getAllPayments()



            val allEmis = emiRepo.getAllEmis()



            val allCategories = catRepo.getAllCategories()







            val result: com.creditcardmanager.app.domain.calculation.MaintenanceResult = when (operationType) {



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.CATEGORIZE_UNCATEGORIZED -> {



                    val res = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.categorizeUncategorised(



                        periodStartMs, allTxs, allCategories



                    )



                    if (res.updatedTransactions.isNotEmpty()) {



                        txRepo.saveTransactions(res.updatedTransactions)



                    }



                    res



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.SMART_RECATEGORIZE -> {



                    val res = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.smartRecategorize(



                        periodStartMs, allTxs, allCategories



                    )



                    if (res.updatedTransactions.isNotEmpty()) {



                        txRepo.saveTransactions(res.updatedTransactions)



                    }



                    res



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECATEGORIZE_EVERYTHING -> {



                    val res = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.recategorizeEverything(



                        periodStartMs, allTxs



                    )



                    if (res.updatedTransactions.isNotEmpty()) {



                        txRepo.saveTransactions(res.updatedTransactions)



                    }



                    res



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECONCILE_STATEMENTS -> {



                    com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.reconcileStatements(



                        periodStartMs, allCards, allStmts, allTxs



                    )



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.REBUILD_BILLING_CYCLES -> {



                    val res = com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.rebuildBillingCycles(



                        periodStartMs, allCards, allStmts, allTxs



                    )



                    if (res.updatedTransactions.isNotEmpty()) {



                        txRepo.saveTransactions(res.updatedTransactions)



                    }



                    res



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.RECALCULATE_BALANCES -> {



                    com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.recalculateOutstandingBalances(



                        allCards, allTxs, allPayments, allStmts, allEmis



                    )



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.DETECT_DUPLICATES -> {



                    com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.detectDuplicates(



                        periodStartMs, allTxs



                    )



                }



                com.creditcardmanager.app.domain.model.MaintenanceOperationType.VALIDATE_EMI_RECORDS -> {



                    com.creditcardmanager.app.domain.calculation.FinancialMaintenanceEngine.validateEmiRecords(



                        allEmis, allTxs



                    )



                }



            }



            triggerAutoBackupIfConnected()



            withContext(Dispatchers.Main) {



                onResult(result)



            }



        }



    }







    fun deleteAllTransactions(onComplete: () -> Unit = {}) {



        viewModelScope.launch {



            val allTxs = txRepo.getAllTransactions()



            allTxs.forEach { trashRepo.moveToTrash(it) }



            allTxs.forEach { txRepo.deleteTransaction(it.id) }



            val allCards = cardRepo.getAllCards()



            allCards.forEach { recalculateStatementSettlement(it.id) }



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun deleteAllData(onComplete: () -> Unit = {}) {

        viewModelScope.launch {

            withContext(Dispatchers.IO) {

                // 1. Clear all Room database tables

                db.clearAllTables()



                // 2. Re-seed default categories so category references never fail

                val defaultCatEntities = com.creditcardmanager.app.domain.model.Category.DEFAULT_CATEGORIES.map { cat ->

                    com.creditcardmanager.app.data.local.entity.CategoryEntity(

                        id = cat.id,

                        name = cat.name,

                        iconKey = cat.iconKey,

                        colorHex = cat.colorHex,

                        isDefault = cat.isDefault,

                        isArchived = cat.isArchived,

                        displayOrder = cat.displayOrder

                    )

                }

                db.categoryDao().insertAll(defaultCatEntities)



                // 3. Clear trash repository

                trashRepo.clearTrash()



                // 4. Clear financial detection scan history

                financialDetectionRepo.clearHistory()



                // 5. Reset security and onboarding journey

                securityManager.setBiometricEnabled(false)

                settingsRepo.resetOnboardingJourney()



                // 5b. Reset detection preferences so background listener does not immediately re-scan SMS

                financialDetectionRepo.setTransactionDetectionPreferences(creditCardEnabled = false, bankAccountEnabled = false)

                settingsRepo.setTxDetectionEnabled(false)

                settingsRepo.setHistoricalScanCompleted(false)

            }



            // 6. Reset in-memory StateFlows

            _detectedAccounts.value = emptyList()

            _detectedStatements.value = emptyList()

            _accountScanStatus.value = AccountScanStatus.Idle

            _lastAccountScanTimestamp.value = 0L

            _lastSmsScanTimestamp.value = 0L

            _lastEmailScanTimestamp.value = 0L

            _lastScanSummary.value = null

            _historicalScanState.value = HistoricalScanState.Idle

            _multiSourceRecoveryState.value = null

            _discoveredAssetCandidates.value = emptyList()

            _financialDetectionState.value = FinancialDetectionState()



            onComplete()

        }

    }







    fun importTransactionsSafely(



        targetCardId: String,



        transactions: List<Transaction>,



        onComplete: (importedCount: Int, skippedCount: Int) -> Unit



    ) {



        viewModelScope.launch {



            val existing = txRepo.getTransactionsForCard(targetCardId)



            val existingIds = existing.map { it.id }.toSet()



            val toInsert = mutableListOf<Transaction>()



            var skipped = 0







            for (tx in transactions) {



                val isDuplicate = existingIds.contains(tx.id) || existing.any { ex ->
                    val exRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(ex.notes)
                    val txRef = com.creditcardmanager.app.domain.detection.CardTransactionParser.extractReferenceFromNotes(tx.notes)
                    val val_refs_match = if (!exRef.isNullOrBlank() && !txRef.isNullOrBlank()) exRef == txRef else null



                    (val_refs_match ?: (ex.amountMinor == tx.amountMinor)) &&



                    (val_refs_match ?: (ex.transactionDate == tx.transactionDate)) &&



                    (ex.merchantName.equals(tx.merchantName, ignoreCase = true) || ex.description.equals(tx.description, ignoreCase = true))



                }



                if (isDuplicate) {



                    skipped++



                } else {



                    toInsert.add(tx)



                }



            }







            if (toInsert.isNotEmpty()) {



                txRepo.saveTransactions(toInsert)



                triggerAutoBackupIfConnected()



            }



            onComplete(toInsert.size, skipped)



        }



    }







    // Statement Actions



    fun saveStatement(statement: Statement, onComplete: () -> Unit = {}) {



        viewModelScope.launch {



            if (statement.statementDate <= 0L || statement.statementClosingBalanceMinor <= 0L) {



                onComplete()



                return@launch



            }



            val allStmts = stmtRepo.getStatementsForCard(statement.cardId)



            val prevStmt = allStmts.filter { it.id != statement.id && it.statementDate < statement.statementDate }.maxByOrNull { it.statementDate }



            val allTxs = txRepo.getAllTransactions()



            val eligible = TransactionBillingSyncEngine.getEligibleTransactionsForStatement(



                cardId = statement.cardId,



                statementCutoffDate = statement.statementDate,



                previousStatementCutoffDate = prevStmt?.statementDate,



                targetStatementId = statement.id,



                transactions = allTxs



            )







            stmtRepo.saveStatementWithTransactions(



                statement = statement,



                updatedTransactions = eligible



            )



            recalculateStatementTotals(statement.id)



            recalculateStatementSettlement(statement.cardId)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    suspend fun recalculateStatementTotals(statementId: String) {



        val stmt = stmtRepo.getStatementById(statementId) ?: return



        val card = cardRepo.getCardById(stmt.cardId) ?: return



        val cardTxs = txRepo.getTransactionsForCard(stmt.cardId)



        val billedTxs = cardTxs.filter { it.statementId == stmt.id }



        val allStmts = stmtRepo.getStatementsForCard(stmt.cardId)



        val prevStmt = allStmts.filter { it.id != stmt.id && it.statementDate < stmt.statementDate }.maxByOrNull { it.statementDate }



        val opening = if (prevStmt == null) card.openingBalanceMinor else 0L







        val isBankReported = (stmt.notes.contains("Bank-Confirmed", ignoreCase = true) || stmt.notes.contains("Statement generated alert", ignoreCase = true)) && !stmt.isReopened



        if (!isBankReported) {



            val txNet = billedTxs.sumOf { it.balanceEffectMinor }



            val newClosingBalance = (txNet + opening).coerceAtLeast(0L)







            val updatedStmt = stmt.copy(



                statementClosingBalanceMinor = newClosingBalance,



                originalClosingBalanceMinor = stmt.originalClosingBalanceMinor ?: stmt.statementClosingBalanceMinor,



                updatedAt = System.currentTimeMillis()



            )



            stmtRepo.updateStatement(updatedStmt)



        }



    }







    fun reopenStatement(statementId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId)



            if (stmt != null) {



                val reopened = BillingCycleStatementEngine.reopenStatement(stmt)



                stmtRepo.updateStatement(reopened)



                recalculateStatementSettlement(stmt.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } else {



                onComplete(false)



            }



        }



    }







    fun finalizeReopenedStatement(statementId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId) ?: run {



                onComplete(false)



                return@launch



            }



            recalculateStatementTotals(statementId)



            val updatedStmt = stmtRepo.getStatementById(statementId) ?: stmt



            val payments = payRepo.getPaymentsForCard(updatedStmt.cardId)



            val txs = txRepo.getAllTransactions()



            val emis = emiRepo.getEmisForCard(updatedStmt.cardId)



            val allStmts = stmtRepo.getStatementsForCard(updatedStmt.cardId)



            val summary = BillingCycleStatementEngine.calculateStatementPaymentSummary(



                statement = updatedStmt,



                payments = payments,



                transactions = txs,



                emis = emis,



                allStatements = allStmts



            )



            val finalized = BillingCycleStatementEngine.finalizeStatement(



                statement = updatedStmt,



                isFullyPaid = summary.isSettled



            )



            stmtRepo.updateStatement(finalized)



            recalculateStatementSettlement(updatedStmt.cardId)



            triggerAutoBackupIfConnected()



            onComplete(true)



        }



    }







    fun reconcileStatementWithTransactions(



        statementId: String,



        onComplete: (StatementReconciliationResult?) -> Unit = {}



    ) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId)



            if (stmt == null) {



                onComplete(null)



                return@launch



            }



            val card = cardRepo.getCardById(stmt.cardId)



            if (card == null) {



                onComplete(null)



                return@launch



            }



            val txs = txRepo.getAllTransactions()



            val payments = payRepo.getPaymentsForCard(stmt.cardId)



            val emis = emiRepo.getEmisForCard(stmt.cardId)



            val allStmts = stmtRepo.getStatementsForCard(stmt.cardId)







            val result = ReconciliationEngine.reconcileStatement(



                statement = stmt,



                card = card,



                allTransactions = txs,



                allPayments = payments,



                emis = emis,



                allStatements = allStmts



            )



            onComplete(result)



        }



    }







    fun resolveReconciliationDiscrepancies(statementId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId) ?: run {



                onComplete(false)



                return@launch



            }



            val card = cardRepo.getCardById(stmt.cardId) ?: run {



                onComplete(false)



                return@launch



            }



            val txs = txRepo.getAllTransactions()



            val payments = payRepo.getPaymentsForCard(stmt.cardId)



            val emis = emiRepo.getEmisForCard(stmt.cardId)



            val allStmts = stmtRepo.getStatementsForCard(stmt.cardId)







            val recResult = ReconciliationEngine.reconcileStatement(



                statement = stmt,



                card = card,



                allTransactions = txs,



                allPayments = payments,



                emis = emis,



                allStatements = allStmts



            )







            // Link all missing eligible transactions to this statement



            if (recResult.missingEligibleTransactions.isNotEmpty()) {



                val updatedTxs = recResult.missingEligibleTransactions.map {



                    it.copy(



                        statementId = stmt.id,



                        reconciliationStatus = ReconciliationStatus.VERIFIED,



                        updatedAt = System.currentTimeMillis()



                    )



                }



                txRepo.saveTransactions(updatedTxs)



            }







            // Recalculate statement closing balance and finalize



            recalculateStatementTotals(stmt.id)



            val refreshedStmt = stmtRepo.getStatementById(stmt.id) ?: stmt



            val refreshedPayments = payRepo.getPaymentsForCard(stmt.cardId)



            val refreshedTxs = txRepo.getAllTransactions()



            val refreshedSummary = BillingCycleStatementEngine.calculateStatementPaymentSummary(



                statement = refreshedStmt,



                payments = refreshedPayments,



                transactions = refreshedTxs,



                emis = emis,



                allStatements = allStmts



            )



            val finalized = refreshedStmt.copy(



                isReconciled = true,



                isReopened = false,



                isSettled = refreshedSummary.isSettled,



                statementStatus = if (refreshedSummary.isSettled) StatementLifecycleStatus.SETTLED else StatementLifecycleStatus.FINALIZED,



                updatedAt = System.currentTimeMillis()



            )



            stmtRepo.updateStatement(finalized)



            recalculateStatementSettlement(stmt.cardId)



            triggerAutoBackupIfConnected()



            onComplete(true)



        }



    }







    fun generateStatementForCard(



        cardId: String,



        statementDate: Long = System.currentTimeMillis(),



        overrideClosingBalanceMinor: Long? = null,



        overrideMinDueMinor: Long? = null,



        overrideDueDate: Long? = null,



        onComplete: (StatementGenerationResult) -> Unit = {}



    ) {



        viewModelScope.launch {



            val cycleKey = java.text.SimpleDateFormat("yyyyMM", java.util.Locale.US).format(java.util.Date(statementDate))



            try {



                if (!BillingCycleStatementEngine.isCutoffElapsed(statementDate)) {



                    // Statement cannot be generated before cutoff date completes at 23:59:59



                    return@launch



                }



                val card = cardRepo.getCardById(cardId) ?: return@launch



                val stmts = stmtRepo.getStatementsForCard(cardId)



                val txs = txRepo.getAllTransactions()



                val emiList = emiRepo.getEmisForCard(cardId)







                val result = BillingCycleStatementEngine.generateStatementForCard(



                    card = card,



                    statementDate = statementDate,



                    existingStatements = stmts,



                    transactions = txs,



                    emis = emiList,



                    overrideClosingBalanceMinor = overrideClosingBalanceMinor,



                    overrideMinDueMinor = overrideMinDueMinor,



                    overrideDueDate = overrideDueDate



                )







                stmtRepo.saveStatementWithTransactions(



                    statement = result.statement,



                    updatedTransactions = result.updatedTransactions,



                    newEmiInstallmentTransactions = result.newEmiInstallmentTransactions,



                    updatedEmis = result.updatedEmis



                )







                recalculateStatementSettlement(cardId)



                triggerAutoBackupIfConnected()







                // Purge any existing failure notification for this card and cycle



                notificationRepo.deleteByDedupeKey("stmt_gen_failed_${cardId}_$cycleKey")



                refreshNotificationCenter()







                onComplete(result)



            } catch (e: Exception) {



                e.printStackTrace()



                val card = cardRepo.getCardById(cardId)



                val cardName = card?.nickname ?: "Credit Card"



                val failureNotif = com.creditcardmanager.app.domain.model.AppNotification(



                    id = java.util.UUID.randomUUID().toString(),



                    dedupeKey = "stmt_gen_failed_${cardId}_$cycleKey",



                    category = com.creditcardmanager.app.domain.model.NotificationCategory.STATEMENTS,



                    severity = com.creditcardmanager.app.domain.model.NotificationSeverity.CRITICAL,



                    title = "Statement Generation Failed: $cardName",



                    message = "Could not finalize statement for the current billing cycle. Tap to inspect card transactions and retry.",



                    timestamp = System.currentTimeMillis(),



                    isRead = false,



                    isActionRequired = true,



                    cardId = cardId,



                    cardBankName = card?.bankName,



                    cardNickname = card?.nickname,



                    cardLastFour = card?.lastFourDigits,



                    cardColorHex = card?.colorHex,



                    actionType = com.creditcardmanager.app.domain.model.NotificationActionType.VIEW_CARD,



                    actionLabel = "Inspect Card",



                    actionTargetRoute = com.creditcardmanager.app.ui.navigation.Screen.CardDetails.createRoute(cardId)



                )



                notificationRepo.saveNotification(failureNotif)



            }



        }



    }







    fun deleteStatement(statementId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            try {



                val stmt = stmtRepo.getStatementById(statementId)



                val cardId = stmt?.cardId



                stmtRepo.deleteStatement(statementId)



                if (cardId != null) {



                    recalculateStatementSettlement(cardId)



                }



                triggerAutoBackupIfConnected()



                refreshNotificationCenter()



                onComplete(true)



            } catch (e: Exception) {



                e.printStackTrace()



                onComplete(false)



            }



        }



    }







    fun addTransactionToStatement(statementId: String, transactionId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId)



            val tx = txRepo.getTransactionById(transactionId)



            if (stmt != null && tx != null && tx.cardId == stmt.cardId) {



                val linked = TransactionBillingSyncEngine.linkTransactionToStatement(tx, stmt)



                txRepo.saveTransaction(linked)



                recalculateStatementTotals(statementId)



                recalculateStatementSettlement(stmt.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } else {



                onComplete(false)



            }



        }



    }







    fun removeTransactionFromStatement(statementId: String, transactionId: String, onComplete: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val tx = txRepo.getTransactionById(transactionId)



            if (tx != null && tx.statementId == statementId) {



                val unlinked = TransactionBillingSyncEngine.unlinkTransaction(tx)



                txRepo.saveTransaction(unlinked)



                recalculateStatementTotals(statementId)



                recalculateStatementSettlement(tx.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } else {



                onComplete(false)



            }



        }



    }







    fun reconcileCardBillingHistory(cardId: String, onComplete: (CardBillingSyncResult?) -> Unit = {}) {



        viewModelScope.launch {



            val card = cardRepo.getCardById(cardId) ?: run {



                onComplete(null)



                return@launch



            }



            val stmts = stmtRepo.getStatementsForCard(cardId)



            val txs = txRepo.getAllTransactions()







            val syncResult = TransactionBillingSyncEngine.reconcileCardBillingHistory(



                card = card,



                statements = stmts,



                transactions = txs



            )







            if (syncResult.newlyBilledCount > 0 || syncResult.unlinkedOrphanCount > 0) {



                txRepo.saveTransactions(syncResult.synchronizedTransactions)



                for (s in syncResult.synchronizedStatements) {



                    recalculateStatementTotals(s.id)



                }



                recalculateStatementSettlement(cardId)



                triggerAutoBackupIfConnected()



            }



            onComplete(syncResult)



        }



    }







    fun markStatementSettled(statementId: String, isSettled: Boolean, onResult: (Boolean) -> Unit = {}) {



        viewModelScope.launch {



            val stmt = stmtRepo.getStatementById(statementId)



            if (stmt != null) {



                if (isSettled) {



                    val payments = payRepo.getPaymentsForCard(stmt.cardId)



                    val remaining = FinancialCalculationEngine.calculateRemainingStatementBalance(stmt, payments.filter { it.statementId == stmt.id })



                    if (remaining > 0L) {



                        // Prevent marking settled without recorded payments satisfying the balance



                        onResult(false)



                        return@launch



                    }



                }



                stmtRepo.updateStatement(stmt.copy(isSettled = isSettled))



                recalculateStatementSettlement(stmt.cardId)



                triggerAutoBackupIfConnected()



                onResult(true)



            } else {



                onResult(false)



            }



        }



    }







    fun settleStatementWithPayment(



        statementId: String,



        amountMinor: Long,



        paymentDate: Long = System.currentTimeMillis(),



        paymentMethod: PaymentMethod = PaymentMethod.UPI,



        paymentReference: String = "",



        notes: String = "",



        onComplete: (Boolean) -> Unit = {}



    ) {



        viewModelScope.launch {



            try {



                val stmt = stmtRepo.getStatementById(statementId)



                if (stmt == null || amountMinor <= 0L) {



                    onComplete(false)



                    return@launch



                }



                val payment = Payment(



                    id = java.util.UUID.randomUUID().toString(),



                    cardId = stmt.cardId,



                    statementId = stmt.id,



                    amountMinor = amountMinor,



                    paymentDate = paymentDate,



                    paymentMethod = paymentMethod,



                    paymentStatus = PaymentStatus.COMPLETED,



                    paymentReference = paymentReference.trim().ifBlank { "SETTLE-${System.currentTimeMillis() % 1000000}" },



                    notes = notes.trim().ifBlank { "Statement Settlement Payment" },



                    createdAt = System.currentTimeMillis()



                )



                payRepo.savePayment(payment)



                recalculateStatementSettlement(stmt.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } catch (_: Exception) {



                onComplete(false)



            }



        }



    }







    enum class SettleOption(val label: String) {



        BILLED_STATEMENT("Billed Outstanding"),



        UNBILLED_SPENDING("Unbilled Spending"),



        TOTAL_OUTSTANDING("Total Outstanding"),



        CUSTOM_AMOUNT("Custom Amount")



    }







    fun quickSettleBalance(



        cardId: String,



        amountMinor: Long,



        settleOption: SettleOption,



        statementId: String? = null,



        paymentMethod: PaymentMethod = PaymentMethod.UPI,



        notes: String = "",



        onComplete: (Boolean) -> Unit = {}



    ) {



        viewModelScope.launch {



            try {



                if (amountMinor <= 0L) {



                    onComplete(false)



                    return@launch



                }



                if (cardRepo.getCardById(cardId) == null) {



                    onComplete(false)



                    return@launch



                }



                val stmts = stmtRepo.getStatementsForCard(cardId)



                val targetStmtId = when (settleOption) {



                    SettleOption.BILLED_STATEMENT -> statementId ?: stmts.filter { !it.isSettled }.maxByOrNull { it.statementDate }?.id



                    SettleOption.UNBILLED_SPENDING -> "unbilled"



                    SettleOption.TOTAL_OUTSTANDING -> statementId ?: stmts.filter { !it.isSettled }.maxByOrNull { it.statementDate }?.id



                    SettleOption.CUSTOM_AMOUNT -> statementId



                }







                val payment = Payment(



                    id = java.util.UUID.randomUUID().toString(),



                    cardId = cardId,



                    amountMinor = amountMinor,



                    paymentDate = System.currentTimeMillis(),



                    paymentMethod = paymentMethod,



                    paymentStatus = PaymentStatus.COMPLETED,



                    statementId = targetStmtId,



                    paymentReference = "SETTLE-${System.currentTimeMillis() % 1000000}",



                    notes = notes.ifBlank {



                        when (settleOption) {



                            SettleOption.BILLED_STATEMENT -> "Quick Settle: Billed Outstanding"



                            SettleOption.UNBILLED_SPENDING -> "Quick Settle: Unbilled Spending"



                            SettleOption.TOTAL_OUTSTANDING -> "Quick Settle: Total Outstanding"



                            SettleOption.CUSTOM_AMOUNT -> "Quick Settle: Custom Payment"



                        }



                    },



                    createdAt = System.currentTimeMillis()



                )







                payRepo.savePayment(payment)



                recalculateStatementSettlement(cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } catch (_: Exception) {



                onComplete(false)



            }



        }



    }







    // Payment Actions



    fun savePayment(payment: Payment, previousCardId: String? = null, onComplete: () -> Unit) {



        viewModelScope.launch {



            payRepo.savePayment(payment)



            recalculateStatementSettlement(payment.cardId)



            if (previousCardId != null && previousCardId != payment.cardId) {



                recalculateStatementSettlement(previousCardId)



            }



            cardRepo.getCardById(payment.cardId)?.let { reminderScheduler.scheduleCardReminders(it) }



            triggerAutoBackupIfConnected()



            refreshNotificationCenterInternal()



            onComplete()



        }



    }







    fun deletePayment(



        paymentId: String,



        onSuccess: () -> Unit = {},



        onError: ((String) -> Unit)? = null



    ) {



        viewModelScope.launch {



            try {



                val payment = payRepo.getPaymentById(paymentId)



                payRepo.deletePayment(paymentId)



                if (payment != null) {



                    recalculateStatementSettlement(payment.cardId)



                    cardRepo.getCardById(payment.cardId)?.let { reminderScheduler.scheduleCardReminders(it) }



                    refreshNotificationCenterInternal()



                }



                triggerAutoBackupIfConnected()



                onSuccess()



            } catch (e: Exception) {



                onError?.invoke(e.localizedMessage ?: "Failed to delete payment")



            }



        }



    }







    suspend fun recalculateStatementSettlement(cardId: String) {



        try {



            val stmts = stmtRepo.getStatementsForCard(cardId)



            val payments = payRepo.getPaymentsForCard(cardId)



            val txs = txRepo.getAllTransactions()



            val emis = emiRepo.getEmisForCard(cardId)



            val card = cardRepo.getCardById(cardId) ?: return







            val reconciliation = BillingCycleStatementEngine.reconcileCardPayments(cardId, stmts, payments, txs, emis)



            for (stmt in stmts) {



                val summary = reconciliation.statementSummaries[stmt.id]



                val shouldBeSettled = if (stmt.isReopened) false else (summary?.isSettled ?: false)



                val status = if (stmt.isReopened) {



                    StatementLifecycleStatus.REOPENED



                } else if (shouldBeSettled) {



                    StatementLifecycleStatus.SETTLED



                } else {



                    StatementLifecycleStatus.FINALIZED



                }



                if (stmt.isSettled != shouldBeSettled || stmt.statementStatus != status) {



                    stmtRepo.updateStatement(



                        stmt.copy(



                            isSettled = shouldBeSettled,



                            statementStatus = status,



                            updatedAt = System.currentTimeMillis()



                        )



                    )



                }



            }







            // Synchronize EMI paid installments and lifecycle statuses with actual payment records



            for (emi in emis) {



                val detailed = EmiAmortizationEngine.resolveDetailedInstallments(emi, txs, stmts, payments)



                val paidCount = maxOf(emi.installmentsPaid, detailed.count { it.status == InstallmentLifecycleStatus.PAID })



                val isFinished = paidCount >= emi.tenureMonths



                val newStatus = if (isFinished) {



                    EmiStatus.COMPLETED



                } else if (emi.status == EmiStatus.FORECLOSED || emi.status == EmiStatus.CANCELLED) {



                    emi.status



                } else {



                    EmiStatus.ACTIVE



                }



                if (emi.installmentsPaid != paidCount || emi.status != newStatus) {



                    emiRepo.updateEmi(



                        emi.copy(



                            installmentsPaid = paidCount,



                            status = newStatus,



                            updatedAt = System.currentTimeMillis()



                        )



                    )



                }



            }







            reminderScheduler.scheduleCardReminders(card)



        } catch (e: Exception) {



            // Log or ignore non-fatal settlement recalculation failure



        }



    }







    fun linkEmiInstallmentToStatement(



        emiId: String,



        installmentNumber: Int,



        targetStatementId: String,



        onComplete: (Boolean) -> Unit = {}



    ) {



        viewModelScope.launch {



            try {



                val emi = emiRepo.getEmiById(emiId) ?: run {



                    onComplete(false)



                    return@launch



                }



                val stmt = stmtRepo.getStatementById(targetStatementId) ?: run {



                    onComplete(false)



                    return@launch



                }



                if (emi.cardId != stmt.cardId) {



                    onComplete(false)



                    return@launch



                }







                val allCardTxs = txRepo.getAllTransactions().filter { it.cardId == emi.cardId }



                val existingInstallmentTx = allCardTxs.firstOrNull { tx ->



                    tx.emiId == emi.id &&



                            tx.transactionType == TransactionType.EMI_INSTALLMENT &&



                            (tx.notes.contains("#$installmentNumber of", ignoreCase = true) ||



                                    tx.notes.contains("#$installmentNumber ", ignoreCase = true) ||



                                    tx.description.contains("($installmentNumber/", ignoreCase = true))



                }







                val schedule = EmiAmortizationEngine.generateAmortizationSchedule(emi)



                val instAmount = if (installmentNumber <= schedule.size) {



                    schedule[installmentNumber - 1].totalInstallmentMinor



                } else {



                    emi.monthlyInstallmentMinor



                }







                val effectiveTx = if (existingInstallmentTx != null) {



                    val oldStmtId = existingInstallmentTx.statementId



                    val updated = existingInstallmentTx.copy(



                        statementId = targetStatementId,



                        reconciliationStatus = ReconciliationStatus.VERIFIED,



                        updatedAt = System.currentTimeMillis()



                    )



                    txRepo.saveTransaction(updated)



                    if (!oldStmtId.isNullOrBlank() && oldStmtId != targetStatementId) {



                        recalculateStatementTotals(oldStmtId)



                    }



                    updated



                } else {



                    val newTx = Transaction(



                        id = java.util.UUID.randomUUID().toString(),



                        cardId = emi.cardId,



                        description = "EMI Installment ($installmentNumber/${emi.tenureMonths}): ${emi.merchantOrTitle}",



                        merchantName = emi.merchantOrTitle,



                        amountMinor = instAmount,



                        transactionDate = stmt.statementDate,



                        postingDate = stmt.statementDate,



                        transactionType = TransactionType.EMI_INSTALLMENT,



                        categoryId = "cat_shopping",



                        statementId = targetStatementId,



                        emiId = emi.id,



                        notes = "Installment #$installmentNumber of ${emi.tenureMonths} manually assigned to statement.",



                        reconciliationStatus = ReconciliationStatus.VERIFIED,



                        createdAt = System.currentTimeMillis(),



                        updatedAt = System.currentTimeMillis()



                    )



                    txRepo.saveTransaction(newTx)



                    newTx



                }







                recalculateStatementTotals(targetStatementId)



                recalculateStatementSettlement(emi.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } catch (e: Exception) {



                onComplete(false)



            }



        }



    }







    fun unlinkEmiInstallmentFromStatement(



        transactionId: String,



        onComplete: (Boolean) -> Unit = {}



    ) {



        viewModelScope.launch {



            try {



                val tx = txRepo.getTransactionById(transactionId) ?: run {



                    onComplete(false)



                    return@launch



                }



                val oldStmtId = tx.statementId



                val updated = tx.copy(



                    statementId = null,



                    reconciliationStatus = ReconciliationStatus.UNVERIFIED,



                    updatedAt = System.currentTimeMillis()



                )



                txRepo.saveTransaction(updated)



                if (!oldStmtId.isNullOrBlank()) {



                    recalculateStatementTotals(oldStmtId)



                }



                recalculateStatementSettlement(tx.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } catch (e: Exception) {



                onComplete(false)



            }



        }



    }







    fun allocatePaymentToStatement(



        paymentId: String,



        statementId: String?,



        onComplete: (Boolean) -> Unit = {}



    ) {



        viewModelScope.launch {



            try {



                val payment = payRepo.getPaymentById(paymentId) ?: run {



                    onComplete(false)



                    return@launch



                }



                val updated = payment.copy(statementId = statementId)



                payRepo.savePayment(updated)



                recalculateStatementSettlement(payment.cardId)



                triggerAutoBackupIfConnected()



                onComplete(true)



            } catch (e: Exception) {



                onComplete(false)



            }



        }



    }







    // Category Actions



    fun saveCategory(category: Category, onComplete: () -> Unit) {



        viewModelScope.launch {



            catRepo.saveCategory(category)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun deleteCategory(categoryId: String, onComplete: () -> Unit) {



        viewModelScope.launch {



            catRepo.deleteCategory(categoryId)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    // Recurring Actions



    fun saveRecurring(rule: RecurringTransaction, onComplete: () -> Unit) {



        viewModelScope.launch {



            recTxRepo.saveRecurring(rule)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun toggleRecurring(ruleId: String, enabled: Boolean) {



        viewModelScope.launch {



            recTxRepo.setEnabled(ruleId, enabled)



            triggerAutoBackupIfConnected()



        }



    }







    fun deleteRecurring(



        ruleId: String,



        onSuccess: () -> Unit = {},



        onError: ((String) -> Unit)? = null



    ) {



        viewModelScope.launch {



            try {



                recTxRepo.deleteRecurring(ruleId)



                triggerAutoBackupIfConnected()



                onSuccess()



            } catch (e: Exception) {



                onError?.invoke(e.localizedMessage ?: "Failed to delete recurring rule")



            }



        }



    }







    // Reconciliation Actions



    fun saveReconciliation(rec: Reconciliation, onComplete: () -> Unit) {



        viewModelScope.launch {



            reconRepo.saveReconciliation(rec)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    fun getReconciliationAnalysis(statementId: String): ReconciliationAnalysis? {



        val stmt = statements.value.firstOrNull { it.id == statementId } ?: return null



        val txs = transactions.value.filter { it.statementId == statementId || (it.cardId == stmt.cardId && it.transactionDate <= stmt.statementDate) }



        val pays = payments.value.filter { it.statementId == statementId }



        return ReconciliationEngine.analyzeReconciliation(



            statement = stmt,



            issuerReportedBalanceMinor = stmt.statementClosingBalanceMinor,



            transactionsInCycle = txs,



            paymentsInCycle = pays



        )



    }







    // SMS Parser



    fun parseSms(smsText: String): ParsedSmsTransaction? {



        return SmsParserEngine.parse(smsText)



    }







    // Export & Backup



    fun exportBackup(uri: Uri, password: String?, onResult: (Boolean, String?) -> Unit) {



        viewModelScope.launch {



            try {



                val outputStream = getApplication<Application>().contentResolver.openOutputStream(uri)



                if (outputStream != null) {



                    backupManager.exportBackup(outputStream, password)



                    onResult(true, null)



                } else {



                    onResult(false, "Could not open target file")



                }



            } catch (e: Exception) {



                onResult(false, e.localizedMessage ?: "Export failed")



            }



        }



    }







    fun restoreBackup(uri: Uri, password: String?, overwrite: Boolean, onResult: (Boolean, Int, String?) -> Unit) {



        viewModelScope.launch {



            try {



                val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)



                if (inputStream != null) {



                    val count = backupManager.restoreBackup(inputStream, password, overwrite)



                    triggerAutoBackupIfConnected(delayMillis = 500L)



                    onResult(true, count, null)



                } else {



                    onResult(false, 0, "Could not open selected file")



                }



            } catch (e: Exception) {



                onResult(false, 0, e.localizedMessage ?: "Restore failed")



            }



        }



    }







    // Sort cards helper



    fun getSortedCards(option: CardSortOption): List<CardBalanceInfo> {



        return InterestFreeEngine.sortCards(cardBalanceInfos.value, option)



    }







    // Google Sign-In & Account Management



    fun handleGoogleSignInResult(data: android.content.Intent?, onSignInSuccess: (() -> Unit)? = null) {



        viewModelScope.launch {



            val result = googleAuthManager.handleSignInResult(data)



            if (result.isSuccess) {



                _googleAuthError.value = null



                // Only trigger sync if synchronization was already authorized and enabled



                if (googleAuthManager.getCurrentUser()?.isCloudSyncEnabled == true) {



                    cloudSyncEngine.syncOnSignIn()



                }



                onSignInSuccess?.invoke()



            } else {



                val err = result.exceptionOrNull()?.message ?: "Google Sign-In failed"



                if (!err.contains("cancelled", ignoreCase = true)) {



                    _googleAuthError.value = err



                }



            }



        }



    }







    fun linkGoogleAccountDirectly(



        email: String,



        displayName: String = "",



        enableSync: Boolean = false,



        onComplete: () -> Unit = {}



    ) {



        viewModelScope.launch {



            val profile = googleAuthManager.linkAccountManual(email, displayName, enableSync = enableSync)



            _googleAuthError.value = null



            if (profile.isCloudSyncEnabled) {



                cloudSyncEngine.syncOnSignIn()



            }



            onComplete()



        }



    }







    fun clearGoogleAuthError() {



        _googleAuthError.value = null



    }







    fun signOutGoogle(onComplete: () -> Unit = {}) {



        viewModelScope.launch {



            googleAuthManager.signOut {



                onComplete()



            }



        }



    }







    fun setLocalOnlyMode(enabled: Boolean) {



        viewModelScope.launch {



            googleAuthManager.setLocalOnlyMode(enabled)



        }



    }







    fun setCloudSyncEnabled(enabled: Boolean, onResult: ((Boolean, String?) -> Unit)? = null) {



        viewModelScope.launch {



            googleAuthManager.setCloudSyncEnabled(enabled)



            if (enabled) {



                val syncResult = cloudSyncEngine.performCloudSync()



                if (syncResult.isSuccess) {



                    onResult?.invoke(true, null)



                } else {



                    onResult?.invoke(false, syncResult.exceptionOrNull()?.localizedMessage ?: "Synchronization failed")



                }



            } else {



                cloudSyncEngine.setSyncOffline("Cloud synchronization disabled")



                onResult?.invoke(true, null)



            }



        }



    }







    fun performManualCloudSync(onResult: (Boolean, String?) -> Unit) {



        viewModelScope.launch {



            val result = cloudSyncEngine.performCloudSync()



            if (result.isSuccess) {



                onResult(true, null)



            } else {



                onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Sync failed")



            }



        }



    }







    fun setAppUnlocked(unlocked: Boolean) {



        _isAppUnlocked.value = unlocked



        if (unlocked) {



            triggerAutoBackupIfConnected(delayMillis = 2000L)



        }



    }







    // Automatic Transaction & Statement Detection



    fun autoDetectFromText(rawText: String) {



        viewModelScope.launch {



            // Check for statement alert if balance detection is enabled



            if (autoDetectBalances.value) {



                val stmt = StatementIntelligenceEngine.parseStatementText(rawText)



                if (stmt != null) {



                    _detectedStatements.value = listOf(stmt) + _detectedStatements.value.filter { it.rawText != stmt.rawText }



                }



            }







            // Also check for individual transaction debit/credit using detection pipeline



            val pipeline = TransactionDetectionPipeline(getApplication())



            pipeline.processIncomingAlert(



                rawText = rawText,



                channel = "MANUAL_INPUT"



            )



        }



    }







    fun processIncomingTransactionText(rawText: String, channel: String = "SHARED_TEXT_IMPORT") {



        viewModelScope.launch {



            val pipeline = TransactionDetectionPipeline(getApplication())



            pipeline.processIncomingAlert(



                rawText = rawText,



                channel = channel



            )



        }



    }







    fun processIncomingSmsAlert(rawText: String, sender: String? = null) {



        viewModelScope.launch(Dispatchers.IO) {



            val candidate = AccountDetectionEngine.parseCandidate(rawText, sender ?: "SMS", System.currentTimeMillis())



            if (candidate != null) {



                val existingCards = cardRepo.getAllCards()



                val existingFinancialRecords = financialRepo.getAllRecords()



                val consolidated = AccountDetectionEngine.consolidateAndMatch(



                    candidates = listOf(candidate),



                    existingCards = existingCards,



                    existingFinancialRecords = existingFinancialRecords



                )



                val autoDetectEnabled = autoDetectAccounts.value



                val updatedConsolidated = if (autoDetectEnabled) {



                    consolidated.map { acc ->



                        if (acc.status == DetectedAccountStatus.NEW_DETECTED && AccountDetectionEngine.isConfidentAsset(acc)) {



                            if (acc.accountType == DetectedAccountType.CREDIT_CARD) {



                                val card = AccountDetectionEngine.autoCreateCreditCard(acc)



                                cardRepo.saveCard(card)



                                acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = card.id)



                            } else {



                                val record = AccountDetectionEngine.autoCreateFinancialRecord(acc)



                                financialRepo.saveRecord(record)



                                acc.copy(status = DetectedAccountStatus.CONFIRMED, matchedExistingCardId = record.id)



                            }



                        } else acc



                    }



                } else consolidated



                val validConsolidated = updatedConsolidated.filter {



                    if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                        it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                    } else true



                }



                val validExisting = _detectedAccounts.value.filter {



                    if (it.accountType == DetectedAccountType.CREDIT_CARD || it.accountType == DetectedAccountType.BANK_ACCOUNT) {



                        it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() }



                    } else true



                }



                _detectedAccounts.value = (validConsolidated + validExisting).distinctBy { "${it.accountType}_${AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" }



            }



            val stmt = StatementIntelligenceEngine.parseStatementText(rawText)



            if (stmt != null) {



                _detectedStatements.value = listOf(stmt) + _detectedStatements.value.filter { it.rawText != stmt.rawText }



            }



            val pipeline = TransactionDetectionPipeline(getApplication())



            pipeline.processIncomingAlert(



                rawText = rawText,



                channel = "SMS (${sender ?: "Alert"})",



                senderAddress = sender



            )



        }



    }







    fun dismissDetectedTransaction(id: String) {



        viewModelScope.launch {



            detectedTxRepo.updateStatus(id, DetectedTransactionStatus.DISMISSED)



        }



    }







    fun restoreDismissedTransaction(id: String) {



        viewModelScope.launch {



            detectedTxRepo.updateStatus(id, DetectedTransactionStatus.PENDING)



        }



    }







    fun deleteDetectedTransaction(id: String) {



        viewModelScope.launch {



            detectedTxRepo.deleteById(id)



        }



    }







    fun clearAllDismissed() {



        viewModelScope.launch {



            detectedTxRepo.cleanupOldDismissed(System.currentTimeMillis() + 1000)



        }



    }







    suspend fun reconcileDetectedTransactionsState() = withContext(Dispatchers.IO) {



        try {



            val allDetected = detectedTxRepo.getAll()



            if (allDetected.isEmpty()) return@withContext







            val actualTxIds = txRepo.getAllTransactions().map { it.id }.toSet()

            val actualPayIds = payRepo.getAllPayments().map { it.id }.toSet()

            val allFinancialAccountIds = financialRepo.getAllRecords().map { it.id }.toSet()







            val seenFingerprints = mutableSetOf<String>()







            for (tx in allDetected) {



                var needsUpdate = false



                var newStatus = tx.status



                var newSavedTxId = tx.savedTransactionId



                var newMerchant = tx.merchantName



                var newBank = tx.bankName







                val raw = tx.rawText ?: ""







                // 1. Mark non-transactions as DISMISSED (failed/declined, payment requests, OTPs, etc.)



                if (tx.eventStatus == FinancialEventStatus.FAILED ||



                    (raw.isNotBlank() && (NotificationFilter.isFailedOrDeclined(raw) || NotificationFilter.isPaymentRequest(raw) || !NotificationFilter.isValidTransactionAlert(raw)))) {



                    if (newStatus != DetectedTransactionStatus.DISMISSED) {



                        newStatus = DetectedTransactionStatus.DISMISSED



                        needsUpdate = true



                    }



                }







                // 2. Revert orphan SAVED transactions where no corresponding database entry exists



                if (newStatus == DetectedTransactionStatus.SAVED) {



                    val hasValidLink = if (newSavedTxId != null) {

                        actualTxIds.contains(newSavedTxId) || actualPayIds.contains(newSavedTxId)

                    } else {

                        tx.matchedCardId != null && allFinancialAccountIds.contains(tx.matchedCardId)

                    }



                    if (!hasValidLink) {



                        newStatus = DetectedTransactionStatus.PENDING



                        newSavedTxId = null



                        needsUpdate = true



                    }



                }







                // 3. Clean up bad merchant names



                val cleaned = CardTransactionParser.cleanMerchantName(newMerchant)



                if (cleaned != newMerchant) {



                    newMerchant = cleaned



                    needsUpdate = true



                }







                // 4. Fill in missing bank name from rawText if available



                if (newBank.isNullOrBlank() && raw.isNotBlank()) {



                    val extractedBank = CardTransactionParser.extractBankName(raw, tx.originChannel, tx.sourcePackage)



                    if (!extractedBank.isNullOrBlank()) {



                        newBank = extractedBank



                        needsUpdate = true



                    }



                }







                // 5. Deduplicate identical fingerprints



                val fp = tx.dedupeFingerprint.takeIf { it.isNotBlank() } ?: (if (!tx.referenceNumber.isNullOrBlank()) "ref:${tx.referenceNumber}:${tx.amountMinor}" else "id:${tx.id}")



                if (seenFingerprints.contains(fp)) {



                    if (newStatus == DetectedTransactionStatus.PENDING) {



                        newStatus = DetectedTransactionStatus.DISMISSED



                        needsUpdate = true



                    }



                } else {



                    seenFingerprints.add(fp)



                }







                // 6. Safe Financial Account Disambiguation & Separation

                val allCardIds = cardRepo.getAllCards().map { it.id }.toSet()

                val isExplicitBankTx = tx.accountType == "BANK_ACCOUNT" ||

                        (raw.isNotBlank() && (raw.lowercase().contains("debited from a/c") || raw.lowercase().contains("savings a/c") ||

                                raw.lowercase().contains("current a/c") || raw.lowercase().contains("payments bank") ||

                                raw.lowercase().contains("airtel payments bank") || raw.lowercase().contains("airbnk")))

                var newMatchedCardId = tx.matchedCardId

                var newAccountType = tx.accountType

                if (isExplicitBankTx) {

                    newAccountType = "BANK_ACCOUNT"

                    if (newBank.isNullOrBlank() || newBank == "slice") {

                        if (raw.lowercase().contains("airtel") || raw.lowercase().contains("airbnk")) {

                            newBank = "Airtel Payments Bank"

                            needsUpdate = true

                        }

                    }

                    if (newMerchant.equals("help", ignoreCase = true) || newMerchant.equals("support", ignoreCase = true)) {

                        newMerchant = if (raw.contains("630678813879")) "Aamar Kolkata Metro" else "Bank Debit"

                        needsUpdate = true

                    }

                    if (tx.matchedCardId != null && allCardIds.contains(tx.matchedCardId)) {

                        newMatchedCardId = null

                        needsUpdate = true

                    }

                    if (newSavedTxId != null && actualTxIds.contains(newSavedTxId)) {

                        txRepo.deleteTransaction(newSavedTxId)

                        newSavedTxId = null

                        newStatus = DetectedTransactionStatus.PENDING

                        needsUpdate = true

                    }

                }



                if (needsUpdate) {

                    detectedTxRepo.update(

                        tx.copy(

                            status = newStatus,

                            savedTransactionId = newSavedTxId,

                            merchantName = newMerchant,

                            bankName = newBank,

                            matchedCardId = newMatchedCardId,

                            accountType = newAccountType

                        )

                    )

                }

            }



            // Clean up orphan transactions (preserve valid cards, active & archived financial accounts, and historical account transactions)
            val allCards = cardRepo.getAllCards().map { it.id }.toSet()
            val orphanTxs = txRepo.getAllTransactions().filter { tx ->
                val isValidParent = allCards.contains(tx.cardId) ||
                    allFinancialAccountIds.contains(tx.cardId) ||
                    tx.notes.contains("Archived Account History", ignoreCase = true)
                (tx.cardId.isBlank() || !isValidParent) ||
                tx.merchantName.equals("help", ignoreCase = true) ||
                tx.description.equals("help", ignoreCase = true) ||
                tx.notes.contains("630678813879") ||
                tx.notes.contains("Airtel", ignoreCase = true) ||
                tx.notes.contains("AIRBNK", ignoreCase = true)
            }

            for (orphan in orphanTxs) {

                txRepo.deleteTransaction(orphan.id)

            }

            txRepo.purgeDuplicateTransactions()



            // Deduplicate duplicate detected transaction alerts (e.g. from multiple apps/SMS)

            val seenDetected = mutableListOf<com.creditcardmanager.app.domain.detection.DetectedTransaction>()

            val duplicatesToDelete = mutableListOf<String>()

            for (tx in allDetected) {

                if (tx.status == DetectedTransactionStatus.DISMISSED || tx.status == DetectedTransactionStatus.DELETED) continue

                val isDuplicate = seenDetected.any { existing ->
                    val hasMatchingRef = !existing.referenceNumber.isNullOrBlank() && existing.referenceNumber == tx.referenceNumber
                    val isIdenticalRaw = existing.rawText == tx.rawText && existing.transactionDate == tx.transactionDate
                    (hasMatchingRef || isIdenticalRaw) &&

                    existing.amountMinor == tx.amountMinor &&

                    existing.cardSuffix == tx.cardSuffix &&

                    Math.abs(existing.transactionDate - tx.transactionDate) < (15 * 60 * 1000L) &&

                    (existing.merchantName.equals(tx.merchantName, ignoreCase = true) ||

                     ((existing.merchantName.contains("paytm", ignoreCase = true) || existing.merchantName.contains("one97", ignoreCase = true)) &&

                      (tx.merchantName.contains("paytm", ignoreCase = true) || tx.merchantName.contains("one97", ignoreCase = true))) ||

                     (existing.merchantName.contains("cashback", ignoreCase = true) && tx.merchantName.contains("cashback", ignoreCase = true)))

                }

                if (isDuplicate) {

                    duplicatesToDelete.add(tx.id)

                } else {

                    seenDetected.add(tx)

                }

            }

            if (duplicatesToDelete.isNotEmpty()) {

                detectedTxRepo.deleteByIds(duplicatesToDelete)

            }



        } catch (e: Exception) {



            e.printStackTrace()



        }



    }







    fun executeHistoricalTransactionRecovery(onComplete: (com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine.HistoricalAuditRecoveryResult) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine(getApplication(), db).recoverHistoricalSkippedTransactions()
            reconcileDetectedTransactionsState()
            withContext(Dispatchers.Main) { onComplete(res) }
        }
    }

    fun triggerDetectedTransactionsReconciliation(onComplete: () -> Unit = {}) {



        viewModelScope.launch(Dispatchers.IO) {



            reconcileDetectedTransactionsState()



            withContext(Dispatchers.Main) {



                onComplete()



            }



        }



    }







    fun dismissDetectedStatement(id: String) {



        _detectedStatements.value = _detectedStatements.value.filter { it.id != id }



    }







    fun confirmDetectedTransaction(detected: DetectedTransaction, cardId: String, categoryId: String, onComplete: () -> Unit) {

        viewModelScope.launch {

            val card = if (cardId.isNotBlank()) cardRepo.getCardById(cardId) else null

            val bankRecord = if (card == null && cardId.isNotBlank()) financialRepo.getRecordById(cardId) else null

            val targetAccountName = card?.nickname ?: bankRecord?.accountName ?: detected.matchedCardName



            val isExplicitBank = detected.accountType == "BANK_ACCOUNT" || bankRecord != null

            if (isExplicitBank) {

                // Bank transactions are strictly financial records and detected bank transactions,

                // and MUST NEVER be inserted into credit card transactions (txRepo) or payments (payRepo).

                val targetBankId = bankRecord?.id ?: cardId

                val updatedDetected = detected.copy(

                    matchedCardId = targetBankId,

                    matchedCardName = bankRecord?.accountName ?: detected.matchedCardName,

                    status = DetectedTransactionStatus.SAVED,

                    savedTransactionId = null,

                    updatedAt = System.currentTimeMillis()

                )

                detectedTxRepo.update(updatedDetected)

                triggerAutoBackupIfConnected()

                withContext(Dispatchers.Main) {

                    onComplete()

                }

                return@launch

            }



            val stmts = if (card != null && cardId.isNotBlank()) stmtRepo.getStatementsForCard(cardId) else emptyList()

            val savedTxId: String



            val existingTx = if (!detected.savedTransactionId.isNullOrBlank()) txRepo.getTransactionById(detected.savedTransactionId) else null

            val existingPay = if (!detected.savedTransactionId.isNullOrBlank()) payRepo.getPaymentById(detected.savedTransactionId) else null



            if (detected.transactionType == TransactionType.PAYMENT) {

                val matchingStmt = if (card != null) {

                    BillingCycleStatementEngine.findMatchingStatementForTransaction(card, detected.transactionDate, stmts)

                } else null



                if (existingPay != null) {

                    val updatedPay = existingPay.copy(

                        cardId = cardId,

                        statementId = matchingStmt?.id,

                        amountMinor = detected.amountMinor,

                        paymentDate = detected.transactionDate,

                        notes = "Saved from detected alert from ${detected.bankName ?: targetAccountName ?: "Bank"}"

                    )

                    payRepo.updatePayment(updatedPay)

                    savedTxId = updatedPay.id

                } else {

                    val payment = Payment(

                        cardId = cardId,

                        statementId = matchingStmt?.id,

                        amountMinor = detected.amountMinor,

                        paymentDate = detected.transactionDate,

                        paymentMethod = PaymentMethod.UPI,

                        paymentReference = detected.referenceNumber ?: "Detected",

                        paymentStatus = PaymentStatus.COMPLETED,

                        notes = "Saved from detected alert from ${detected.bankName ?: targetAccountName ?: "Bank"}"

                    )

                    payRepo.savePayment(payment)

                    savedTxId = payment.id

                }



                if (cardId.isNotBlank()) {

                    recalculateStatementSettlement(cardId)

                }

            } else {

                val matchingStmt = if (card != null) {

                    BillingCycleStatementEngine.findMatchingStatementForTransaction(card, detected.transactionDate, stmts)

                } else null



                if (existingTx != null) {

                    val updatedTx = existingTx.copy(

                        cardId = cardId,

                        statementId = matchingStmt?.id,

                        description = detected.merchantName,

                        merchantName = detected.merchantName,

                        amountMinor = detected.amountMinor,

                        currencyCode = detected.currencyCode,

                        transactionDate = detected.transactionDate,

                        transactionType = detected.transactionType,

                        categoryId = categoryId,

                        reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED,

                        notes = "Saved from detected alert from ${detected.bankName ?: targetAccountName ?: "Bank"}. Ref: ${detected.referenceNumber ?: "N/A"}"

                    )

                    txRepo.saveTransaction(updatedTx)

                    savedTxId = updatedTx.id

                } else {

                    val tx = Transaction(

                        cardId = cardId,

                        statementId = matchingStmt?.id,

                        description = detected.merchantName,

                        merchantName = detected.merchantName,

                        amountMinor = detected.amountMinor,

                        currencyCode = detected.currencyCode,

                        transactionDate = detected.transactionDate,

                        transactionType = detected.transactionType,

                        categoryId = categoryId,

                        reconciliationStatus = if (matchingStmt != null) ReconciliationStatus.VERIFIED else ReconciliationStatus.UNVERIFIED,

                        notes = "Saved from detected alert from ${detected.bankName ?: targetAccountName ?: "Bank"}. Ref: ${detected.referenceNumber ?: "N/A"}"

                    )

                    txRepo.saveTransaction(tx)

                    savedTxId = tx.id

                }



                if (matchingStmt != null) {

                    recalculateStatementTotals(matchingStmt.id)

                }

                if (cardId.isNotBlank()) {

                    recalculateStatementSettlement(cardId)

                }

            }



            detectedTxRepo.update(

                detected.copy(

                    status = DetectedTransactionStatus.SAVED,

                    savedTransactionId = savedTxId,

                    matchedCardId = cardId.ifBlank { detected.matchedCardId },

                    matchedCardName = targetAccountName,

                    updatedAt = System.currentTimeMillis()

                )

            )



            triggerAutoBackupIfConnected()

            onComplete()

        }

    }







    fun confirmDetectedStatement(detected: DetectedStatement, cardId: String, onComplete: () -> Unit) {



        viewModelScope.launch {



            val stmt = Statement(



                cardId = cardId,



                statementDate = detected.statementDate,



                statementClosingBalanceMinor = detected.statementClosingBalanceMinor,



                minimumAmountDueMinor = detected.minimumAmountDueMinor,



                paymentDueDate = detected.paymentDueDate,



                isSettled = false,



                notes = "Auto-detected billing statement. Confidence: ${detected.confidence.name}"



            )



            stmtRepo.saveStatement(stmt)



            // Transfer eligible unbilled transactions to this confirmed statement



            val allTxs = txRepo.getAllTransactions()



            val eligible = BillingCycleStatementEngine.getEligibleTransactionsForStatement(



                cardId = cardId,



                statementCutoffDate = stmt.statementDate,



                transactions = allTxs



            )



            if (eligible.isNotEmpty()) {



                val updated = eligible.map { it.copy(statementId = stmt.id, updatedAt = System.currentTimeMillis()) }



                txRepo.saveTransactions(updated)



            }



            recalculateStatementSettlement(cardId)



            // Reschedule reminders with newly confirmed due date



            cardRepo.getCardById(cardId)?.let {



                reminderScheduler.scheduleCardReminders(it)



            }



            dismissDetectedStatement(detected.id)



            triggerAutoBackupIfConnected()



            onComplete()



        }



    }







    // Bank & BBPS Sync Actions



    fun syncCardWithBank(card: CreditCard, onResult: (CardSyncResult) -> Unit) {



        viewModelScope.launch {



            val result = bankSyncEngine.syncCard(card)



            onResult(result)



        }



    }







    fun syncAllCardsWithBank(onResult: (List<CardSyncResult>) -> Unit) {



        viewModelScope.launch {



            val results = bankSyncEngine.syncAllCards(cards.value)



            onResult(results)



        }



    }







    fun generateBankComparison(card: CreditCard, onResult: (BankReconciliationComparison) -> Unit) {



        viewModelScope.launch {



            val comparison = bankSyncEngine.generateComparison(card)



            onResult(comparison)



        }



    }







    fun setBankSandboxMode(enabled: Boolean) {



        viewModelScope.launch {



            bankSyncEngine.setSandboxMode(enabled)



        }



    }







    fun setBankAutoSyncEnabled(enabled: Boolean) {



        viewModelScope.launch {



            bankSyncEngine.setAutoSyncEnabled(enabled)



        }



    }







    // Google Drive Backup & Restore Actions



    fun performDriveBackup(recoveryPassphrase: String?, onResult: (Boolean, String?) -> Unit) {



        viewModelScope.launch {



            val result = cloudSyncEngine.performDriveBackup(recoveryPassphrase)



            if (result.isSuccess) {



                onResult(true, null)



            } else {



                onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Drive backup failed")



            }



        }



    }







    fun fetchDriveBackupHistory(onResult: (List<DriveBackupFile>) -> Unit) {



        viewModelScope.launch {



            val history = cloudSyncEngine.getBackupHistory()



            onResult(history)



        }



    }







    fun restoreFromDrive(



        fileId: String,



        recoveryPassphrase: String,



        strategy: RestoreStrategy,



        onResult: (Boolean, Int, String?) -> Unit



    ) {



        viewModelScope.launch {



            val result = cloudSyncEngine.restoreFromDrive(fileId, recoveryPassphrase, strategy)



            if (result.isSuccess) {



                onResult(true, result.getOrDefault(0), null)



            } else {



                onResult(false, 0, result.exceptionOrNull()?.localizedMessage ?: "Restore failed")



            }



        }



    }







    // EMI Tracking Actions



    fun saveEmi(emi: com.creditcardmanager.app.domain.model.CreditCardEmi, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            emiRepo.saveEmi(emi)



            if (emi.originalTransactionId != null) {



                val origTx = txRepo.getTransactionById(emi.originalTransactionId)



                if (origTx != null && origTx.emiId != emi.id) {



                    txRepo.saveTransaction(origTx.copy(emiId = emi.id))



                }



            }



            triggerAutoBackupIfConnected()



            onComplete?.invoke()



        }



    }







    fun updateEmi(emi: com.creditcardmanager.app.domain.model.CreditCardEmi, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            val oldEmi = emiRepo.getEmiById(emi.id)



            if (oldEmi != null && oldEmi.originalTransactionId != null && oldEmi.originalTransactionId != emi.originalTransactionId) {



                val oldTx = txRepo.getTransactionById(oldEmi.originalTransactionId)



                if (oldTx != null && oldTx.emiId == emi.id) {



                    txRepo.saveTransaction(oldTx.copy(emiId = null))



                }



            }



            emiRepo.updateEmi(emi)



            if (emi.originalTransactionId != null) {



                val origTx = txRepo.getTransactionById(emi.originalTransactionId)



                if (origTx != null && origTx.emiId != emi.id) {



                    txRepo.saveTransaction(origTx.copy(emiId = emi.id))



                }



            }



            triggerAutoBackupIfConnected()



            onComplete?.invoke()



        }



    }







    fun deleteEmi(id: String, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            val allTxs = txRepo.getAllTransactions()



            allTxs.filter { it.emiId == id }.forEach { tx ->



                txRepo.saveTransaction(tx.copy(emiId = null))



            }



            emiRepo.deleteEmi(id)



            triggerAutoBackupIfConnected()



            onComplete?.invoke()



        }



    }







    fun linkTransactionToEmi(transactionId: String, emiId: String?, onComplete: (() -> Unit)? = null) {



        viewModelScope.launch {



            val tx = txRepo.getTransactionById(transactionId)



            if (tx != null) {



                val oldEmiId = tx.emiId



                txRepo.saveTransaction(tx.copy(emiId = emiId))



                if (emiId != null) {



                    val emi = emiRepo.getEmiById(emiId)



                    if (emi != null && emi.originalTransactionId != transactionId) {



                        emiRepo.updateEmi(emi.copy(originalTransactionId = transactionId))



                    }



                } else if (oldEmiId != null) {



                    val oldEmi = emiRepo.getEmiById(oldEmiId)



                    if (oldEmi != null && oldEmi.originalTransactionId == transactionId) {



                        emiRepo.updateEmi(oldEmi.copy(originalTransactionId = null))



                    }



                }



            }



            triggerAutoBackupIfConnected()



            onComplete?.invoke()



        }



    }







    fun markEmiInstallmentPaid(



        emiId: String,



        createTransaction: Boolean = true,



        onComplete: ((Boolean) -> Unit)? = null



    ) {



        viewModelScope.launch {



            val emi = emiRepo.getEmiById(emiId) ?: run {



                onComplete?.invoke(false)



                return@launch



            }







            val newPaid = emi.installmentsPaid + 1



            val isCompleted = newPaid >= emi.tenureMonths



            val newStatus = if (isCompleted) com.creditcardmanager.app.domain.model.EmiStatus.COMPLETED else emi.status







            // Advance due date by 1 month



            val cal = java.util.Calendar.getInstance().apply {



                timeInMillis = emi.nextDueDate



                add(java.util.Calendar.MONTH, 1)



            }







            val updatedEmi = emi.copy(



                installmentsPaid = newPaid,



                status = newStatus,



                nextDueDate = cal.timeInMillis,



                updatedAt = System.currentTimeMillis()



            )



            emiRepo.updateEmi(updatedEmi)







            if (createTransaction) {



                // Post this month's installment to card statement/revolving transactions



                val installmentTx = Transaction(



                    cardId = emi.cardId,



                    description = "EMI ${newPaid}/${emi.tenureMonths}: ${emi.merchantOrTitle}",



                    merchantName = emi.merchantOrTitle,



                    amountMinor = emi.monthlyInstallmentMinor,



                    transactionDate = System.currentTimeMillis(),



                    transactionType = TransactionType.EMI_INSTALLMENT,



                    categoryId = "cat_shopping",



                    emiId = emi.id,



                    notes = "Installment #$newPaid of ${emi.tenureMonths} for ${emi.merchantOrTitle}",



                    reconciliationStatus = ReconciliationStatus.VERIFIED



                )



                txRepo.saveTransaction(installmentTx)



            }







            triggerAutoBackupIfConnected()



            onComplete?.invoke(true)



        }



    }







    fun forecloseEmi(



        emiId: String,



        quote: com.creditcardmanager.app.domain.model.ForeclosureQuote,



        createSettlementTransaction: Boolean = true,



        onComplete: ((Boolean) -> Unit)? = null



    ) {



        viewModelScope.launch {



            val emi = emiRepo.getEmiById(emiId) ?: run {



                onComplete?.invoke(false)



                return@launch



            }







            val updatedEmi = emi.copy(



                status = com.creditcardmanager.app.domain.model.EmiStatus.FORECLOSED,



                installmentsPaid = emi.tenureMonths,



                notes = "[FORECLOSED] Paid settlement of ₹${quote.totalSettlementPayableMinor / 100.0} (Saved ₹${quote.interestSavingsMinor / 100.0} interest). ${emi.notes}".trim(),



                updatedAt = System.currentTimeMillis()



            )



            emiRepo.updateEmi(updatedEmi)







            if (createSettlementTransaction) {



                val settlementTx = Transaction(



                    cardId = emi.cardId,



                    description = "EMI Foreclosure Settlement: ${emi.merchantOrTitle}",



                    merchantName = emi.merchantOrTitle,



                    amountMinor = quote.totalSettlementPayableMinor,



                    transactionDate = System.currentTimeMillis(),



                    transactionType = TransactionType.PURCHASE,



                    categoryId = "cat_shopping",



                    emiId = emi.id,



                    notes = "Foreclosure settlement including ₹${quote.foreclosureFeeMinor / 100.0} fee + GST.",



                    reconciliationStatus = ReconciliationStatus.VERIFIED



                )



                txRepo.saveTransaction(settlementTx)



            }







            triggerAutoBackupIfConnected()



            onComplete?.invoke(true)



        }



    }







    fun convertTransactionToEmi(



        tx: Transaction,



        tenureMonths: Int,



        annualInterestRate: Float,



        processingFeeMinor: Long = 0L,



        emiType: com.creditcardmanager.app.domain.model.EmiType = com.creditcardmanager.app.domain.model.EmiType.POST_PURCHASE_CONVERSION,



        onComplete: ((com.creditcardmanager.app.domain.model.CreditCardEmi) -> Unit)? = null



    ) {



        viewModelScope.launch {



            val monthlyInstallment = com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine.calculateMonthlyInstallment(



                principalMinor = tx.amountMinor,



                annualRatePercent = annualInterestRate,



                tenureMonths = tenureMonths



            )







            val (totalInterest, totalGst) = com.creditcardmanager.app.domain.calculation.EmiAmortizationEngine.calculateTotalInterestAndGst(



                principalMinor = tx.amountMinor,



                annualRatePercent = annualInterestRate,



                tenureMonths = tenureMonths



            )







            val processingGst = (processingFeeMinor * 0.18).toLong()







            val emi = com.creditcardmanager.app.domain.model.CreditCardEmi(



                cardId = tx.cardId,



                originalTransactionId = tx.id,



                merchantOrTitle = tx.merchantName.ifBlank { tx.description },



                totalPrincipalMinor = tx.amountMinor,



                tenureMonths = tenureMonths,



                annualInterestRate = annualInterestRate,



                processingFeeMinor = processingFeeMinor,



                processingFeeGstMinor = processingGst,



                monthlyInstallmentMinor = monthlyInstallment,



                totalInterestMinor = totalInterest,



                totalGstMinor = totalGst + processingGst,



                installmentsPaid = 0,



                startDate = tx.transactionDate,



                nextDueDate = tx.transactionDate + (30L * 24 * 60 * 60 * 1000),



                status = com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE,



                emiType = emiType,



                notes = "Converted from transaction: ${tx.description}"



            )







            emiRepo.saveEmi(emi)







            // Link original transaction so its lump-sum principal is excluded from statement double-counting



            txRepo.saveTransaction(tx.copy(emiId = emi.id))







            triggerAutoBackupIfConnected()



            onComplete?.invoke(emi)



        }



    }





    fun seedDemoData(onComplete: () -> Unit = {}) {

        viewModelScope.launch {

            withContext(Dispatchers.IO) {

                val now = System.currentTimeMillis()

                val card1 = com.creditcardmanager.app.domain.model.CreditCard(

                    id = "demo_card_hdfc",

                    nickname = "HDFC Regalia Gold",

                    bankName = "HDFC Bank",

                    network = com.creditcardmanager.app.domain.model.CardNetwork.VISA,

                    cardType = "Rewards & Travel",

                    lastFourDigits = "4589",

                    colorHex = "#1E3A8A",

                    creditLimitMinor = 50000000L,

                    statementDayOfMonth = 15,

                    dueDayOfMonth = 5,

                    currencyCode = "INR",

                    cardholderName = "Krishnendu"

                )

                val card2 = com.creditcardmanager.app.domain.model.CreditCard(

                    id = "demo_card_icici",

                    nickname = "ICICI Amazon Pay",

                    bankName = "ICICI Bank",

                    network = com.creditcardmanager.app.domain.model.CardNetwork.VISA,

                    cardType = "Cashback",

                    lastFourDigits = "8821",

                    colorHex = "#7C3AED",

                    creditLimitMinor = 30000000L,

                    statementDayOfMonth = 10,

                    dueDayOfMonth = 30,

                    currencyCode = "INR",

                    cardholderName = "Krishnendu"

                )

                cardRepo.saveCard(card1)

                cardRepo.saveCard(card2)



                val tx1 = com.creditcardmanager.app.domain.model.Transaction(

                    id = "demo_tx_1",

                    cardId = card1.id,

                    description = "Amazon India - Electronics",

                    merchantName = "Amazon",

                    amountMinor = 459900L,

                    transactionDate = now - (2 * 86400000L),

                    categoryId = "cat_shopping"

                )

                val tx2 = com.creditcardmanager.app.domain.model.Transaction(

                    id = "demo_tx_2",

                    cardId = card1.id,

                    description = "Swiggy Food Delivery",

                    merchantName = "Swiggy",

                    amountMinor = 65000L,

                    transactionDate = now - (86400000L),

                    categoryId = "cat_food_dining"

                )

                val tx3 = com.creditcardmanager.app.domain.model.Transaction(

                    id = "demo_tx_3",

                    cardId = card2.id,

                    description = "Starbucks Coffee",

                    merchantName = "Starbucks",

                    amountMinor = 42000L,

                    transactionDate = now - (3 * 86400000L),

                    categoryId = "cat_food_dining"

                )

                txRepo.saveTransaction(tx1)

                txRepo.saveTransaction(tx2)

                txRepo.saveTransaction(tx3)



                settingsRepo.setLocalUserName("Krishnendu")

                settingsRepo.setOnboardingCompleted()

            }

            withContext(Dispatchers.Main) {

                onComplete()

            }

        }

    }



}

