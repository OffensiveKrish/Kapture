package com.creditcardmanager.app.domain.security

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Standardized permission & connection status across both Android and iOS platforms.
 */
enum class PermissionStatus(val displayName: String) {
    GRANTED("Granted"),
    NOT_GRANTED("Not Granted"),
    DENIED("Denied"),
    RESTRICTED("Restricted"),
    PERMISSION_REQUIRED("Permission Required"),
    CONNECTED("Connected"),
    UNSUPPORTED("Unsupported")
}

/**
 * Target operating system platform model.
 */
enum class PlatformType(val displayName: String) {
    ANDROID("Android"),
    IOS("iOS (Apple)")
}

/**
 * System integration modules for transaction & statement detection.
 */
enum class IntegrationFeature {
    BANKING_NOTIFICATIONS,
    SMS_DETECTION,
    EMAIL_GMAIL_SYNC,
    STATEMENT_DOCUMENT_PICKER,
    APP_REMINDERS,
    CAMERA_STATEMENT_SCAN,
    GOOGLE_DRIVE_BACKUP
}

data class IntegrationItem(
    val feature: IntegrationFeature,
    val title: String,
    val category: String,
    val description: String,
    val privacyGuarantee: String,
    val accuracyBoost: String,
    val requiredScopesOrPermissions: List<String>,
    val systemSettingAction: String?,
    val androidStatus: PermissionStatus,
    val iosStatus: PermissionStatus,
    val iosLimitationExplanation: String? = null,
    val alternativeWorkflow: String? = null
)

object PlatformPermissionManager {

    /**
     * Checks if the Android NotificationListenerService is granted in system settings.
     */
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    /**
     * Checks if standard SMS receive permission is granted on Android.
     */
    fun isSmsReceiveGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if standard SMS read permission is granted on Android.
     */
    fun isSmsReadGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if user has allowed posting notifications (Android 13+ / API 33+).
     */
    fun isNotificationsPostingAllowed(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    /**
     * Checks camera permission.
     */
    fun isCameraGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks exact alarm permission for payment due date reminders (Android 12+ / API 31+).
     */
    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.canScheduleExactAlarms() ?: true
        } else {
            true
        }
    }

    /**
     * Evaluates the precise permission or connection status for a feature on the selected platform.
     */
    fun evaluateStatus(
        context: Context?,
        feature: IntegrationFeature,
        targetPlatform: PlatformType,
        isGoogleConnected: Boolean,
        isGmailScopeGranted: Boolean,
        isDriveScopeGranted: Boolean,
        hasUserDeniedSmsOnce: Boolean = false,
        hasUserDeniedCameraOnce: Boolean = false
    ): PermissionStatus {
        return when (targetPlatform) {
            PlatformType.IOS -> {
                when (feature) {
                    IntegrationFeature.BANKING_NOTIFICATIONS -> PermissionStatus.UNSUPPORTED
                    IntegrationFeature.SMS_DETECTION -> PermissionStatus.UNSUPPORTED
                    IntegrationFeature.EMAIL_GMAIL_SYNC -> {
                        if (isGoogleConnected && isGmailScopeGranted) PermissionStatus.CONNECTED
                        else if (isGoogleConnected) PermissionStatus.PERMISSION_REQUIRED
                        else PermissionStatus.NOT_GRANTED
                    }
                    IntegrationFeature.STATEMENT_DOCUMENT_PICKER -> PermissionStatus.GRANTED
                    IntegrationFeature.APP_REMINDERS -> PermissionStatus.GRANTED
                    IntegrationFeature.CAMERA_STATEMENT_SCAN -> {
                        if (hasUserDeniedCameraOnce) PermissionStatus.DENIED else PermissionStatus.NOT_GRANTED
                    }
                    IntegrationFeature.GOOGLE_DRIVE_BACKUP -> {
                        if (isGoogleConnected && isDriveScopeGranted) PermissionStatus.CONNECTED
                        else if (isGoogleConnected) PermissionStatus.PERMISSION_REQUIRED
                        else PermissionStatus.NOT_GRANTED
                    }
                }
            }
            PlatformType.ANDROID -> {
                when (feature) {
                    IntegrationFeature.BANKING_NOTIFICATIONS -> {
                        if (context != null && isNotificationListenerEnabled(context)) PermissionStatus.GRANTED
                        else PermissionStatus.PERMISSION_REQUIRED
                    }
                    IntegrationFeature.SMS_DETECTION -> {
                        if (context != null && isSmsReceiveGranted(context)) {
                            PermissionStatus.GRANTED
                        } else if (hasUserDeniedSmsOnce) {
                            PermissionStatus.DENIED
                        } else {
                            PermissionStatus.NOT_GRANTED
                        }
                    }
                    IntegrationFeature.EMAIL_GMAIL_SYNC -> {
                        if (isGoogleConnected && isGmailScopeGranted) {
                            PermissionStatus.CONNECTED
                        } else if (isGoogleConnected) {
                            PermissionStatus.PERMISSION_REQUIRED
                        } else {
                            PermissionStatus.NOT_GRANTED
                        }
                    }
                    IntegrationFeature.STATEMENT_DOCUMENT_PICKER -> {
                        // Native Storage Access Framework (SAF) system picker requires ZERO dangerous storage permissions
                        PermissionStatus.GRANTED
                    }
                    IntegrationFeature.APP_REMINDERS -> {
                        if (context != null && isNotificationsPostingAllowed(context)) PermissionStatus.GRANTED
                        else PermissionStatus.PERMISSION_REQUIRED
                    }
                    IntegrationFeature.CAMERA_STATEMENT_SCAN -> {
                        if (context != null && isCameraGranted(context)) {
                            PermissionStatus.GRANTED
                        } else if (hasUserDeniedCameraOnce) {
                            PermissionStatus.DENIED
                        } else {
                            PermissionStatus.NOT_GRANTED
                        }
                    }
                    IntegrationFeature.GOOGLE_DRIVE_BACKUP -> {
                        if (isGoogleConnected && isDriveScopeGranted) {
                            PermissionStatus.CONNECTED
                        } else if (isGoogleConnected) {
                            PermissionStatus.PERMISSION_REQUIRED
                        } else {
                            PermissionStatus.NOT_GRANTED
                        }
                    }
                }
            }
        }
    }

    /**
     * Launches the system Notification Listener Settings screen on Android.
     */
    fun openNotificationListenerSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
                    putExtra(
                        Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                        android.content.ComponentName(
                            context.packageName,
                            "com.creditcardmanager.app.data.notification.CardTransactionNotificationListenerService"
                        ).flattenToString()
                    )
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // fallback to general notification listener settings below
            }
        }
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Returns the comprehensive list of integrations with metadata, status, and compliance documentation.
     */
    fun getAllIntegrations(
        context: Context?,
        isGoogleConnected: Boolean,
        isGmailScopeGranted: Boolean,
        isDriveScopeGranted: Boolean,
        hasUserDeniedSmsOnce: Boolean = false,
        hasUserDeniedCameraOnce: Boolean = false
    ): List<IntegrationItem> {
        val androidStatuses = IntegrationFeature.values().associateWith { feat ->
            evaluateStatus(
                context, feat, PlatformType.ANDROID,
                isGoogleConnected, isGmailScopeGranted, isDriveScopeGranted,
                hasUserDeniedSmsOnce, hasUserDeniedCameraOnce
            )
        }

        val iosStatuses = IntegrationFeature.values().associateWith { feat ->
            evaluateStatus(
                context, feat, PlatformType.IOS,
                isGoogleConnected, isGmailScopeGranted, isDriveScopeGranted,
                hasUserDeniedSmsOnce, hasUserDeniedCameraOnce
            )
        }

        return listOf(
            IntegrationItem(
                feature = IntegrationFeature.BANKING_NOTIFICATIONS,
                title = "Banking App Notifications",
                category = "Instant Spend Detection",
                description = "Captures instant card swipes, online transactions, UPI debits, and bill payments from banking & payment apps (HDFC, SBI, ICICI, Axis, Amex, CRED, GPay, PhonePe, Paytm).",
                privacyGuarantee = "100% on-device processing. No OTPs, passwords, or personal messages are ever read or transmitted.",
                accuracyBoost = "+40% Real-Time Detection",
                requiredScopesOrPermissions = listOf("Notification Access: CardTransactionNotificationListenerService"),
                systemSettingAction = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                androidStatus = androidStatuses[IntegrationFeature.BANKING_NOTIFICATIONS] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.BANKING_NOTIFICATIONS] ?: PermissionStatus.UNSUPPORTED,
                iosLimitationExplanation = "Apple iOS sandbox security strictly prevents third-party apps from intercepting or reading system notifications from other financial apps.",
                alternativeWorkflow = "Use Gmail Statement Sync or share/paste bank SMS and transaction alerts directly into Kapture."
            ),
            IntegrationItem(
                feature = IntegrationFeature.SMS_DETECTION,
                title = "Bank SMS Alerts",
                category = "Offline Spend & Bill Tracking",
                description = "Captures card debit alerts, credit reversals, and monthly bill statements sent by verified bank SMS headers (e.g., AD-HDFCBK, VM-SBIINB, ICICIB).",
                privacyGuarantee = "100% private. Only evaluates verified bank financial sender headers. Personal chats and OTPs are never stored.",
                accuracyBoost = "+35% Offline & Bill Detection",
                requiredScopesOrPermissions = listOf("android.permission.RECEIVE_SMS", "android.permission.READ_SMS"),
                systemSettingAction = null,
                androidStatus = androidStatuses[IntegrationFeature.SMS_DETECTION] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.SMS_DETECTION] ?: PermissionStatus.UNSUPPORTED,
                iosLimitationExplanation = "Apple iOS sandbox does not permit apps to read or receive SMS inbox messages in the background.",
                alternativeWorkflow = "Use Gmail Statement Sync, PDF statement imports, or paste transaction SMS directly into Kapture."
            ),
            IntegrationItem(
                feature = IntegrationFeature.EMAIL_GMAIL_SYNC,
                title = "Gmail & Email Bank Alerts",
                category = "Bank Transaction & Statement Emails",
                description = "Monitors real-time bank transaction emails and statement notifications received in your Gmail app. For full monthly e-statements, download the PDF from your bank email and import with 1-tap.",
                privacyGuarantee = "100% on-device notification parsing for Gmail (com.google.android.gm). Your personal emails are never read or transmitted to external servers.",
                accuracyBoost = "+25% Email Alert Tracking",
                requiredScopesOrPermissions = listOf("Notification Access: CardTransactionNotificationListenerService"),
                systemSettingAction = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS",
                androidStatus = androidStatuses[IntegrationFeature.BANKING_NOTIFICATIONS] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = PermissionStatus.UNSUPPORTED,
                iosLimitationExplanation = "Apple iOS sandbox does not allow background email tracking.",
                alternativeWorkflow = "Open your bank email in Gmail, download the e-statement PDF, and tap 'Import Statement' to auto-detect your card details and billing cycle."
            ),
            IntegrationItem(
                feature = IntegrationFeature.APP_REMINDERS,
                title = "Bill Payment Reminders",
                category = "Due Date Alerts",
                description = "Schedules punctual alerts 3 days, 1 day, and on due date so you always pay on time and avoid late fees and interest charges.",
                privacyGuarantee = "All reminder alarms are scheduled 100% locally on your device.",
                accuracyBoost = "Zero Late Fee Protection",
                requiredScopesOrPermissions = listOf("android.permission.POST_NOTIFICATIONS", "SCHEDULE_EXACT_ALARM"),
                systemSettingAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM else null,
                androidStatus = androidStatuses[IntegrationFeature.APP_REMINDERS] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.APP_REMINDERS] ?: PermissionStatus.GRANTED,
                iosLimitationExplanation = null,
                alternativeWorkflow = null
            ),
            IntegrationItem(
                feature = IntegrationFeature.STATEMENT_DOCUMENT_PICKER,
                title = "PDF Statement Import",
                category = "Monthly Statement Imports",
                description = "Import downloaded PDF statements or CSV spreadsheets using Android's native system file picker.",
                privacyGuarantee = "Direct file selection. Requires zero dangerous storage permissions.",
                accuracyBoost = "100% Exact Billed History",
                requiredScopesOrPermissions = listOf("Native SAF Document Picker (No dangerous permissions required)"),
                systemSettingAction = null,
                androidStatus = androidStatuses[IntegrationFeature.STATEMENT_DOCUMENT_PICKER] ?: PermissionStatus.GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.STATEMENT_DOCUMENT_PICKER] ?: PermissionStatus.GRANTED,
                iosLimitationExplanation = null,
                alternativeWorkflow = null
            ),
            IntegrationItem(
                feature = IntegrationFeature.CAMERA_STATEMENT_SCAN,
                title = "Receipt & Card Scanner",
                category = "Paper & Receipt Digitization",
                description = "Scan physical store receipts, paper bills, or card details using fast on-device camera OCR.",
                privacyGuarantee = "Camera is used strictly during scanning. Images stay on your device.",
                accuracyBoost = "Instant Receipt Digitization",
                requiredScopesOrPermissions = listOf("android.permission.CAMERA"),
                systemSettingAction = null,
                androidStatus = androidStatuses[IntegrationFeature.CAMERA_STATEMENT_SCAN] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.CAMERA_STATEMENT_SCAN] ?: PermissionStatus.NOT_GRANTED,
                iosLimitationExplanation = null,
                alternativeWorkflow = null
            ),
            IntegrationItem(
                feature = IntegrationFeature.GOOGLE_DRIVE_BACKUP,
                title = "Google Drive Backup",
                category = "Encrypted Cloud Backup",
                description = "Securely backup and restore your encrypted card database to your personal Google Drive account.",
                privacyGuarantee = "Encrypted with AES-256 before upload. Stored in your private Google Drive appdata folder.",
                accuracyBoost = "Safe Multi-Device Restore",
                requiredScopesOrPermissions = listOf("https://www.googleapis.com/auth/drive.appdata"),
                systemSettingAction = null,
                androidStatus = androidStatuses[IntegrationFeature.GOOGLE_DRIVE_BACKUP] ?: PermissionStatus.NOT_GRANTED,
                iosStatus = iosStatuses[IntegrationFeature.GOOGLE_DRIVE_BACKUP] ?: PermissionStatus.NOT_GRANTED,
                iosLimitationExplanation = null,
                alternativeWorkflow = null
            )
        )
    }

    /**
     * Calculates overall detection accuracy percentage based on active integrations.
     */
    fun calculateOverallDetectionAccuracy(statuses: Map<IntegrationFeature, PermissionStatus>): Int {
        var score = 15
        if (statuses[IntegrationFeature.BANKING_NOTIFICATIONS] == PermissionStatus.GRANTED) {
            score += 35
        }
        if (statuses[IntegrationFeature.SMS_DETECTION] == PermissionStatus.GRANTED) {
            score += 25
        }
        if (statuses[IntegrationFeature.EMAIL_GMAIL_SYNC] == PermissionStatus.CONNECTED) {
            score += 15
        }
        if (statuses[IntegrationFeature.STATEMENT_DOCUMENT_PICKER] == PermissionStatus.GRANTED) {
            score += 10
        }
        return score.coerceIn(0, 100)
    }


    /**
     * Launches the app's details screen in system settings where permissions can be toggled manually.
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Launches exact alarm settings screen if supported.
     */
    fun openAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.fromParts("package", context.packageName, null)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } else {
            openAppSettings(context)
        }
    }
}
