package com.creditcardmanager.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.detection.MultiSourceTransactionRecoveryEngine
import kotlinx.coroutines.flow.first

/**
 * Enterprise Background Worker for Automatic Retries & Multi-Source Recovery of Missed Transactions.
 *
 * Ensures that if the device was turned off, in deep Doze mode, low battery saver,
 * or if notifications/broadcasts were delayed or missed, financial transactions across
 * SMS, active banking notifications, bank feeds, and statements from the past 48 hours
 * are automatically recovered, reconciled, deduplicated, and persisted.
 */
class TransactionRecoveryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val settingsRepo = SettingsRepository(applicationContext)
            val isDetectionEnabled = runCatching { settingsRepo.isTxDetectionEnabledFlow.first() }.getOrDefault(true)
            if (!isDetectionEnabled) {
                return Result.success()
            }

            val recoveryEngine = MultiSourceTransactionRecoveryEngine(applicationContext)
            val result = recoveryEngine.recoverTransactions(lookbackDays = 2)

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
