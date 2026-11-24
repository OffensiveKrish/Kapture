package com.creditcardmanager.app.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creditcardmanager.app.data.auth.GoogleAuthManager
import com.creditcardmanager.app.data.backup.BackupManager
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.sync.GoogleCloudSyncEngine

class CloudSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val authManager = GoogleAuthManager(applicationContext)
            val user = authManager.getCurrentUser()
            if (user == null || !user.isCloudSyncEnabled) {
                // Not connected to Google Account or sync disabled, complete as success
                return Result.success()
            }

            val db = CreditCardDatabase.getInstance(applicationContext)
            val backupManager = BackupManager(applicationContext)
            val syncEngine = GoogleCloudSyncEngine(applicationContext, authManager, backupManager, db)

            val result = syncEngine.performCloudSync()
            if (result.isSuccess) {
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
