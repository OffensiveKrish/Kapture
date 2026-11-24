package com.creditcardmanager.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.toDomain
import com.creditcardmanager.app.data.local.entity.toEntity
import com.creditcardmanager.app.domain.model.RecurrenceFrequency
import com.creditcardmanager.app.domain.model.Transaction
import java.util.Calendar
import java.util.UUID

class RecurringTransactionWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = CreditCardDatabase.getInstance(applicationContext)
            val recurringList = db.recurringTransactionDao().getAllRecurring().map { it.toDomain() }
            val now = System.currentTimeMillis()

            for (rule in recurringList) {
                if (rule.isEnabled && rule.nextScheduledDate <= now) {
                    // Check if end date has passed
                    if (rule.endDate != null && now > rule.endDate) {
                        db.recurringTransactionDao().setEnabled(rule.id, false)
                        continue
                    }

                    // Generate planned transaction
                    val tx = Transaction(
                        id = UUID.randomUUID().toString(),
                        cardId = rule.cardId,
                        description = rule.description,
                        merchantName = rule.merchantName,
                        amountMinor = rule.amountMinor,
                        transactionDate = rule.nextScheduledDate,
                        transactionType = rule.transactionType,
                        categoryId = rule.categoryId,
                        notes = "Auto-generated from recurring schedule: ${rule.description}",
                        recurringRuleId = rule.id
                    )
                    db.transactionDao().insert(tx.toEntity())

                    // Calculate next scheduled date
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = rule.nextScheduledDate
                    }
                    when (rule.frequency) {
                        RecurrenceFrequency.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                        RecurrenceFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                        RecurrenceFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
                        RecurrenceFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
                    }

                    val updatedRule = rule.copy(
                        nextScheduledDate = cal.timeInMillis
                    )
                    db.recurringTransactionDao().update(updatedRule.toEntity())
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
