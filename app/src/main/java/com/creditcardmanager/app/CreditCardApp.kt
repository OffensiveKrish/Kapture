package com.creditcardmanager.app

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.data.worker.CloudSyncWorker
import com.creditcardmanager.app.data.worker.RecurringTransactionWorker
import java.util.concurrent.TimeUnit

class CreditCardApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize notification channels
        NotificationHelper(this)
        // Warm up local database
        CreditCardDatabase.getInstance(this)

        // Schedule background worker for recurring transactions
        val recurringWorkRequest = PeriodicWorkRequestBuilder<RecurringTransactionWorker>(
            6, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "recurring_transactions_work",
            ExistingPeriodicWorkPolicy.KEEP,
            recurringWorkRequest
        )

        // Schedule periodic cloud sync (only runs when connected to internet)
        val syncConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val cloudSyncWorkRequest = PeriodicWorkRequestBuilder<CloudSyncWorker>(
            12, TimeUnit.HOURS
        ).setConstraints(syncConstraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "cloud_sync_work",
            ExistingPeriodicWorkPolicy.KEEP,
            cloudSyncWorkRequest
        )

        // Schedule periodic statement billing cutoff worker (evaluates timezone midnight boundaries)
        val cutoffWorkRequest = PeriodicWorkRequestBuilder<com.creditcardmanager.app.data.worker.StatementBillingCutoffWorker>(
            4, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "statement_billing_cutoff_work",
            ExistingPeriodicWorkPolicy.KEEP,
            cutoffWorkRequest
        )

        // Also trigger an immediate evaluation of billing cutoffs on startup
        val immediateCutoffWorkRequest = androidx.work.OneTimeWorkRequestBuilder<com.creditcardmanager.app.data.worker.StatementBillingCutoffWorker>().build()
        WorkManager.getInstance(this).enqueue(immediateCutoffWorkRequest)

        // Schedule periodic notification evaluation worker (ensures native system alerts when app is closed)
        val notifWorkRequest = PeriodicWorkRequestBuilder<com.creditcardmanager.app.data.worker.NotificationEvaluationWorker>(
            6, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "notification_evaluation_work",
            ExistingPeriodicWorkPolicy.KEEP,
            notifWorkRequest
        )

        // Immediate one-time background evaluation of notifications on startup
        val immediateNotifWorkRequest = androidx.work.OneTimeWorkRequestBuilder<com.creditcardmanager.app.data.worker.NotificationEvaluationWorker>().build()
        WorkManager.getInstance(this).enqueue(immediateNotifWorkRequest)

        // Schedule periodic transaction recovery worker (recovers missed SMS/email transactions without battery drain)
        val recoveryConstraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()
        val recoveryWorkRequest = PeriodicWorkRequestBuilder<com.creditcardmanager.app.data.worker.TransactionRecoveryWorker>(
            3, TimeUnit.HOURS
        ).setConstraints(recoveryConstraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "transaction_recovery_work",
            ExistingPeriodicWorkPolicy.KEEP,
            recoveryWorkRequest
        )

        // Immediate one-time recovery on startup
        val immediateRecoveryRequest = androidx.work.OneTimeWorkRequestBuilder<com.creditcardmanager.app.data.worker.TransactionRecoveryWorker>().build()
        WorkManager.getInstance(this).enqueue(immediateRecoveryRequest)

        // Schedule periodic check for application updates (only runs when connected to internet)
        val updateConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val updateCheckRequest = PeriodicWorkRequestBuilder<com.creditcardmanager.app.data.worker.AppUpdateCheckWorker>(
            24, TimeUnit.HOURS
        ).setConstraints(updateConstraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "app_update_check_work",
            ExistingPeriodicWorkPolicy.KEEP,
            updateCheckRequest
        )

        // Immediate one-time check for updates on startup
        val immediateUpdateRequest = androidx.work.OneTimeWorkRequestBuilder<com.creditcardmanager.app.data.worker.AppUpdateCheckWorker>()
            .setConstraints(updateConstraints)
            .build()
        WorkManager.getInstance(this).enqueue(immediateUpdateRequest)
    }
}
