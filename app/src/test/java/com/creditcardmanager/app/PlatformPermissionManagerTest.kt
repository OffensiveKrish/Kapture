package com.creditcardmanager.app

import com.creditcardmanager.app.domain.security.IntegrationFeature
import com.creditcardmanager.app.domain.security.PermissionStatus
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.domain.security.PlatformType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformPermissionManagerTest {

    @Test
    fun testIosPlatformRestrictions_smsAndNotificationsAreAlwaysUnsupported() {
        val smsStatusIos = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.SMS_DETECTION,
            targetPlatform = PlatformType.IOS,
            isGoogleConnected = false,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.UNSUPPORTED, smsStatusIos)

        val notifStatusIos = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.BANKING_NOTIFICATIONS,
            targetPlatform = PlatformType.IOS,
            isGoogleConnected = false,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.UNSUPPORTED, notifStatusIos)
    }

    @Test
    fun testIosPlatform_supportedFeaturesBehaveAccurately() {
        // Document Picker is natively supported via Apple Files App without dangerous permissions
        val docPickerStatus = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.STATEMENT_DOCUMENT_PICKER,
            targetPlatform = PlatformType.IOS,
            isGoogleConnected = false,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.GRANTED, docPickerStatus)

        // Email Sync when connected with Gmail scope
        val emailConnected = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.EMAIL_GMAIL_SYNC,
            targetPlatform = PlatformType.IOS,
            isGoogleConnected = true,
            isGmailScopeGranted = true,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.CONNECTED, emailConnected)

        // Email Sync when connected but missing scope
        val emailScopeRequired = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.EMAIL_GMAIL_SYNC,
            targetPlatform = PlatformType.IOS,
            isGoogleConnected = true,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.PERMISSION_REQUIRED, emailScopeRequired)
    }

    @Test
    fun testAndroidPlatform_safDocumentPickerRequiresZeroDangerousPermissions() {
        // System Document Picker should always be GRANTED by contract because Storage Access Framework requires no dangerous storage permissions
        val status = PlatformPermissionManager.evaluateStatus(
            context = null,
            feature = IntegrationFeature.STATEMENT_DOCUMENT_PICKER,
            targetPlatform = PlatformType.ANDROID,
            isGoogleConnected = false,
            isGmailScopeGranted = false,
            isDriveScopeGranted = false
        )
        assertEquals(PermissionStatus.GRANTED, status)
    }

    @Test
    fun testAccuracyScoreCalculation_reflectsCumulativeIntegrations() {
        // Baseline: no permissions
        val emptyMap = mapOf(
            IntegrationFeature.BANKING_NOTIFICATIONS to PermissionStatus.NOT_GRANTED,
            IntegrationFeature.SMS_DETECTION to PermissionStatus.NOT_GRANTED,
            IntegrationFeature.EMAIL_GMAIL_SYNC to PermissionStatus.NOT_GRANTED,
            IntegrationFeature.STATEMENT_DOCUMENT_PICKER to PermissionStatus.NOT_GRANTED
        )
        assertEquals(15, PlatformPermissionManager.calculateOverallDetectionAccuracy(emptyMap))

        // Banking Notification Listener active: +35%
        val withNotifications = emptyMap + (IntegrationFeature.BANKING_NOTIFICATIONS to PermissionStatus.GRANTED)
        assertEquals(50, PlatformPermissionManager.calculateOverallDetectionAccuracy(withNotifications))

        // Notifications + SMS active: 15 + 35 + 25 = 75%
        val withSms = withNotifications + (IntegrationFeature.SMS_DETECTION to PermissionStatus.GRANTED)
        assertEquals(75, PlatformPermissionManager.calculateOverallDetectionAccuracy(withSms))

        // Notifications + SMS + Gmail: 75 + 15 = 90%
        val withGmail = withSms + (IntegrationFeature.EMAIL_GMAIL_SYNC to PermissionStatus.CONNECTED)
        assertEquals(90, PlatformPermissionManager.calculateOverallDetectionAccuracy(withGmail))

        // Full suite (All 4 detection channels active): 90 + 10 = 100%
        val fullSuite = withGmail + (IntegrationFeature.STATEMENT_DOCUMENT_PICKER to PermissionStatus.GRANTED)
        assertEquals(100, PlatformPermissionManager.calculateOverallDetectionAccuracy(fullSuite))
    }

    @Test
    fun testAllIntegrationsMetadataIntegrity() {
        val list = PlatformPermissionManager.getAllIntegrations(
            context = null,
            isGoogleConnected = true,
            isGmailScopeGranted = true,
            isDriveScopeGranted = true
        )

        assertEquals(7, list.size)

        for (item in list) {
            assertTrue("Title should not be blank for ${item.feature}", item.title.isNotBlank())
            assertTrue("Description should not be blank for ${item.feature}", item.description.isNotBlank())
            assertTrue("Privacy guarantee should not be blank for ${item.feature}", item.privacyGuarantee.isNotBlank())
            assertTrue("Required scopes/permissions should be documented", item.requiredScopesOrPermissions.isNotEmpty())

            // If unsupported on iOS, must have an explanation and alternative workflow
            if (item.iosStatus == PermissionStatus.UNSUPPORTED) {
                assertNotNull("iOS limitation explanation must be provided for ${item.feature}", item.iosLimitationExplanation)
                assertNotNull("Alternative workflow must be provided for ${item.feature}", item.alternativeWorkflow)
            }
        }
    }
}
