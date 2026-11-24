package com.creditcardmanager.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.notification.ReminderScheduler
import kotlinx.coroutines.flow.first
import com.creditcardmanager.app.data.repository.NotificationRepository
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.calculation.FinancialCalculationEngine
import com.creditcardmanager.app.domain.notification.NotificationCenterEngine

/**
 * Enterprise Background Worker that periodically evaluates credit card portfolio status,
 * statement cutoffs, overdue balances, and credit limit utilization while the app is
 * in the background or closed, delivering native Android system notifications.
 */
class NotificationEvaluationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = CreditCardDatabase.getInstance(applicationContext)
            val cards = db.creditCardDao().getAllCards().map { it.toDomain() }.filter { !it.isArchived }
            val statements = db.statementDao().getAllStatements().map { it.toDomain() }
            val transactions = db.transactionDao().getAllTransactions().map { it.toDomain() }
            val payments = db.paymentDao().getAllPayments().map { it.toDomain() }
            val emis = db.creditCardEmiDao().getAllEmis().map { it.toDomain() }
            val financialRecords = db.financialRecordDao().getAllFinancialRecords().map { it.toDomain() }

            val cardInfos = cards.map { card ->
                val cardStmts = statements.filter { it.cardId == card.id }
                val cardTxs = transactions.filter { it.cardId == card.id }
                val cardPayments = payments.filter { it.cardId == card.id }
                val cardEmis = emis.filter { it.cardId == card.id }
                FinancialCalculationEngine.buildCardBalanceInfo(
                    card = card,
                    transactions = cardTxs,
                    payments = cardPayments,
                    statements = cardStmts,
                    emis = cardEmis
                )
            }
            val portfolio = FinancialCalculationEngine.buildPortfolioSummary(cardInfos)

            val existing = db.appNotificationDao().getAllNotificationsIncludingDismissed().map { it.toDomain() }

            val settingsRepo = SettingsRepository(applicationContext)
            val isDueDatesEnabled = settingsRepo.isDueDatesEnabledFlow.first()
            val isOverdueBillsEnabled = settingsRepo.isOverdueBillsEnabledFlow.first()
            val isStatementGenEnabled = settingsRepo.isStatementGenEnabledFlow.first()
            val isPaymentConfirmationEnabled = settingsRepo.isPaymentConfirmationEnabledFlow.first()
            val isTxDetectionEnabled = settingsRepo.isTxDetectionEnabledFlow.first()
            val isEmiRemindersEnabled = settingsRepo.isEmiRemindersEnabledFlow.first()
            val isUtilizationAlertsEnabled = settingsRepo.isUtilizationAlertsEnabledFlow.first()
            val isAssetsLiabilitiesEnabled = settingsRepo.isAssetsLiabilitiesEnabledFlow.first()
            val isRecommendationsEnabled = settingsRepo.isRecommendationsEnabledFlow.first()
            val isSyncStatusEnabled = settingsRepo.isSyncStatusEnabledFlow.first()
            val advanceReminderDays = settingsRepo.reminderAdvanceDaysFlow.first()

            val evaluated = NotificationCenterEngine.evaluateNotifications(
                cards = cards,
                cardBalanceInfos = cardInfos,
                statements = statements,
                transactions = transactions,
                payments = payments,
                emis = emis,
                pendingDetectedTransactions = emptyList(),
                detectedAccounts = emptyList(),
                portfolio = portfolio,
                isSmsPermissionGranted = true,
                isAutoTrackEnabled = true,
                isGmailConnected = false,
                existingNotifications = existing,
                financialRecords = financialRecords,
                isDueDatesEnabled = isDueDatesEnabled,
                isOverdueBillsEnabled = isOverdueBillsEnabled,
                isStatementGenEnabled = isStatementGenEnabled,
                isPaymentConfirmationEnabled = isPaymentConfirmationEnabled,
                isTxDetectionEnabled = isTxDetectionEnabled,
                isEmiRemindersEnabled = isEmiRemindersEnabled,
                isUtilizationAlertsEnabled = isUtilizationAlertsEnabled,
                isAssetsLiabilitiesEnabled = isAssetsLiabilitiesEnabled,
                isRecommendationsEnabled = isRecommendationsEnabled,
                isSyncStatusEnabled = isSyncStatusEnabled,
                advanceReminderDays = advanceReminderDays
            )

            val repo = NotificationRepository(db, applicationContext)
            repo.reconcileNotifications(evaluated, allowSystemNotifications = true)

            // Ensure scheduled payment reminders are active for all cards
            val scheduler = ReminderScheduler(applicationContext)
            for (card in cards) {
                if (card.remindersEnabled && !card.isArchived) {
                    scheduler.scheduleCardReminders(card)
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
