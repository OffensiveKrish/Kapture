package com.creditcardmanager.app.data.worker

import android.content.Context
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.notification.ReminderScheduler
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.BillingCycleStatementEngine
import java.time.LocalDate
import java.time.ZoneId

/**
 * Enterprise Background Worker that automatically evaluates billing cutoffs at timezone-aware
 * midnight boundaries, generating statements and transferring eligible unbilled items into statements.
 *
 * Implements strict banking cutoff rules:
 * - Billing date of 21st completes when the 21st ends; boundary is start of the 22nd (00:00:00.000).
 * - Safe retries and recovery of missed executions after device reboot or downtime.
 * - Atomic database execution: transactions are marked as billed ONLY after statement inclusion succeeds.
 */
class StatementBillingCutoffWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = CreditCardDatabase.getInstance(applicationContext)
            val cards = db.creditCardDao().getAllCards().map { it.toDomain() }
            val now = System.currentTimeMillis()
            val zoneId = ZoneId.systemDefault()
            val currentDate = LocalDate.now(zoneId)

            val notificationHelper = NotificationHelper(applicationContext)
            val reminderScheduler = ReminderScheduler(applicationContext)

            for (card in cards) {
                if (card.isArchived) continue

                val existingStatements = db.statementDao().getStatementsForCard(card.id).map { it.toDomain() }
                val transactions = db.transactionDao().getTransactionsForCard(card.id).map { it.toDomain() }
                val emis = db.creditCardEmiDao().getEmisForCard(card.id).map { it.toDomain() }

                // Check candidate statement dates: last month and current month (recovery after downtime)
                val candidateDates = listOf(
                    BillingCycleEngine.resolveStatementDate(currentDate.minusMonths(1).year, currentDate.minusMonths(1).monthValue, card.statementDayOfMonth, zoneId),
                    BillingCycleEngine.resolveStatementDate(currentDate.year, currentDate.monthValue, card.statementDayOfMonth, zoneId)
                )

                for (candDate in candidateDates) {
                    val stmtDateMs = BillingCycleEngine.toEndOfDayMillis(candDate, zoneId)

                    // Verify if midnight cutoff has elapsed (00:00:00 of the 22nd for a 21st statement)
                    if (BillingCycleStatementEngine.isCutoffElapsed(stmtDateMs, now, zoneId)) {
                        // Check if statement already generated for this cycle (aligned with cycle statement day)
                        val alreadyGenerated = existingStatements.any { stmt ->
                            val sDate = BillingCycleEngine.toLocalDate(stmt.statementDate, zoneId)
                            sDate.year == candDate.year &&
                            sDate.monthValue == candDate.monthValue &&
                            kotlin.math.abs(sDate.dayOfMonth - candDate.dayOfMonth) <= 3
                        }

                        if (!alreadyGenerated) {
                            // Generate statement atomically
                            val genResult = BillingCycleStatementEngine.generateStatementForCard(
                                card = card,
                                statementDate = stmtDateMs,
                                existingStatements = existingStatements,
                                transactions = transactions,
                                emis = emis,
                                sourceLabel = "Automated Cutoff"
                            )

                            // Atomic database transaction
                            db.withTransaction {
                                db.statementDao().insert(genResult.statement.toEntity())
                                for (tx in genResult.updatedTransactions) {
                                    db.transactionDao().update(tx.toEntity())
                                }
                                for (emiTx in genResult.newEmiInstallmentTransactions) {
                                    db.transactionDao().insert(emiTx.toEntity())
                                }
                                for (emi in genResult.updatedEmis) {
                                    db.creditCardEmiDao().update(emi.toEntity())
                                }
                            }

                            // Schedule reminders and dispatch notification
                            reminderScheduler.scheduleCardReminders(card)
                        }
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
