package com.creditcardmanager.app

import android.Manifest
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.notification.CardTransactionNotificationListenerService
import com.creditcardmanager.app.data.repository.SettingsRepository
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.domain.security.IntegrationFeature
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EndToEndPermissionAndInstallVerificationTest {

    @Test
    fun testFreshInstallDatabaseInitialization() = runBlocking {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val db = CreditCardDatabase.getInstance(targetContext)

        // Verify database and DAOs are active
        assertNotNull("CreditCardDatabase instance must not be null", db)
        assertNotNull("CreditCardDao must be available", db.creditCardDao())
        assertNotNull("FinancialRecordDao must be available", db.financialRecordDao())
        assertNotNull("TransactionDao must be available", db.transactionDao())

        // Verify default categories pre-population
        val categories = db.categoryDao().getAllCategories()
        assertTrue("Database should have pre-populated default categories on creation", categories.isNotEmpty())
        assertTrue("Categories count should match or exceed default categories", categories.size >= Category.DEFAULT_CATEGORIES.size)

        // Verify monitored packages in NotificationListenerService
        val monitored = CardTransactionNotificationListenerService.MONITORED_PACKAGES
        assertTrue("Should include Gmail package", monitored.contains("com.google.android.gm"))
        assertTrue("Should include HDFC app package", monitored.contains("com.snapwork.hdfc"))
        assertTrue("Should include SBI Card app package", monitored.contains("com.sbi.SBICard"))
        assertTrue("Should include Google Messages package", monitored.contains("com.google.android.apps.messaging"))
    }

    @Test
    fun testSettingsDefaultStateOnFreshInstall() = runBlocking {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val settingsRepo = SettingsRepository(targetContext)

        val txDetectionEnabled = settingsRepo.isTxDetectionEnabledFlow.first()
        val autoTrackEnabled = settingsRepo.autoTrackTransactionsFlow.first()
        val autoDetectAccountsEnabled = settingsRepo.autoDetectAccountsFlow.first()

        // By default, detection and smart auto-features are safely enabled
        assertTrue("Transaction detection should default to enabled", txDetectionEnabled)
        assertTrue("Auto-track transactions should default to enabled", autoTrackEnabled)
        assertTrue("Auto-detect accounts should default to enabled", autoDetectAccountsEnabled)
    }

    @Test
    fun testAndroid13RuntimePermissionsStatus() {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext

        // Android 13+ (TIRAMISU, API 33+) Notification Permission check
        val isPostNotifAllowed = PlatformPermissionManager.isNotificationsPostingAllowed(targetContext)
        println("POST_NOTIFICATIONS Allowed: $isPostNotifAllowed (OS SDK: ${Build.VERSION.SDK_INT})")

        // Standard SMS runtime permission checks
        val isSmsReceiveAllowed = PlatformPermissionManager.isSmsReceiveGranted(targetContext)
        val isSmsReadAllowed = PlatformPermissionManager.isSmsReadGranted(targetContext)
        val isNotifListenerEnabled = PlatformPermissionManager.isNotificationListenerEnabled(targetContext)

        println("SMS Receive Granted: $isSmsReceiveAllowed")
        println("SMS Read Granted: $isSmsReadAllowed")
        println("Notification Listener Enabled: $isNotifListenerEnabled")

        // Integration items verification
        val integrations = PlatformPermissionManager.getAllIntegrations(
            context = targetContext,
            isGoogleConnected = false,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertNotNull("Integrations list must not be null", integrations)
        assertTrue("Must cover all 7 enterprise integrations", integrations.size >= 7)

        val notifIntegration = integrations.firstOrNull { it.feature == IntegrationFeature.BANKING_NOTIFICATIONS }
        assertNotNull("Banking notifications integration must be present", notifIntegration)

        val smsIntegration = integrations.firstOrNull { it.feature == IntegrationFeature.SMS_DETECTION }
        assertNotNull("SMS detection integration must be present", smsIntegration)
        assertTrue("SMS detection must require SMS permissions", smsIntegration!!.requiredScopesOrPermissions.any { it.contains("SMS") })

        val remindersIntegration = integrations.firstOrNull { it.feature == IntegrationFeature.APP_REMINDERS }
        assertNotNull("App reminders integration must be present", remindersIntegration)
    }
}
