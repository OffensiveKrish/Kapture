package com.creditcardmanager.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.creditcardmanager.app.data.security.BiometricAuthManager
import com.creditcardmanager.app.ui.navigation.AppNavigation
import com.creditcardmanager.app.ui.theme.CreditCardManagerTheme
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

class MainActivity : FragmentActivity() {

    private val viewModel: AppViewModel by viewModels()
    private lateinit var biometricAuthManager: BiometricAuthManager

    private var isLaunchingExternalIntent = false

    private val appPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Handled: notification and SMS permissions state updated
    }

    val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.handleGoogleSignInResult(result.data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        biometricAuthManager = BiometricAuthManager(this)

        requestNotificationPermission()
        handleIncomingIntent(intent)

        lifecycleScope.launch {
            viewModel.isAppUnlocked.collect { unlocked ->
                if (unlocked && pendingSharedText != null) {
                    val textToProcess = pendingSharedText
                    pendingSharedText = null
                    if (!textToProcess.isNullOrBlank()) {
                        viewModel.parseSms(textToProcess)
                        viewModel.processIncomingTransactionText(textToProcess, channel = "SHARED_TEXT_IMPORT")
                    }
                }
            }
        }

        lifecycleScope.launch {
            kotlinx.coroutines.flow.combine(
                viewModel.securityManager.isBiometricEnabledFlow,
                viewModel.isAppUnlocked
            ) { bioEnabled, unlocked ->
                bioEnabled || !unlocked
            }.collect { _ ->
                // Temporarily allow screen sharing & capture (FLAG_SECURE disabled for screen share/casting)
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
            }
        }

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val displayDensity by viewModel.displayDensity.collectAsState()
            val fontScale by viewModel.fontScale.collectAsState()
            val hideAmounts by viewModel.hideAmountsMode.collectAsState()
            val showDecimals by viewModel.showDecimals.collectAsState()
            val showTips by viewModel.showTips.collectAsState()
            val hapticFeedback by viewModel.hapticFeedback.collectAsState()

            com.creditcardmanager.app.ui.util.AppHapticFeedback.isHapticEnabled = hapticFeedback

            CreditCardManagerTheme(
                themeMode = themeMode,
                displayDensity = displayDensity,
                fontScale = fontScale,
                hideAmounts = hideAmounts,
                showDecimals = showDecimals,
                showTips = showTips
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = { includeGmail ->
                            isLaunchingExternalIntent = true
                            val signInIntent = viewModel.googleAuthManager.getSignInIntent(includeGmail = includeGmail)
                            googleSignInLauncher.launch(signInIntent)
                        },
                        onTriggerBiometric = { onErrorCallback ->
                            triggerBiometricUnlock(onErrorCallback = onErrorCallback)
                        }
                    )
                }
            }
        }
    }

    private var isBiometricPromptShowing = false
    private var pendingSharedText: String? = null

    fun triggerBiometricUnlock(onErrorCallback: ((String) -> Unit)? = null) {
        if (viewModel.isAppUnlocked.value) return
        if (isBiometricPromptShowing) return
        isBiometricPromptShowing = true

        lifecycleScope.launch {
            try {
                val isBioEnabled = viewModel.securityManager.isBiometricEnabledFlow.first()
                if (!isBioEnabled) {
                    isBiometricPromptShowing = false
                    viewModel.setAppUnlocked(true)
                    return@launch
                }

                biometricAuthManager.authenticate(
                    activity = this@MainActivity,
                    title = "Unlock Kapture",
                    subtitle = "Scan your fingerprint, face, or enter phone lock to continue",
                    onSuccess = {
                        isBiometricPromptShowing = false
                        viewModel.setAppUnlocked(true)
                    },
                    onError = { errorMsg ->
                        isBiometricPromptShowing = false
                        onErrorCallback?.invoke(errorMsg)
                    },
                    onCancel = {
                        isBiometricPromptShowing = false
                        onErrorCallback?.invoke("Authentication cancelled")
                    }
                )
            } catch (e: Exception) {
                isBiometricPromptShowing = false
                onErrorCallback?.invoke(e.message ?: "Authentication error")
            }
        }
    }

    private fun requestNotificationPermission() {
        // Google Play Policy Compliance: Only prompt for standard notification permission if not yet decided.
        // Sensitive permissions (SMS, Notification Listener, Camera) are NEVER requested on startup,
        // and are requested only contextually when the user explicitly enables those features with full rationale.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                appPermissionsLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (isLaunchingExternalIntent) {
            isLaunchingExternalIntent = false
            return
        }
        viewModel.onAppForegrounded()
    }

    override fun onPause() {
        super.onPause()
        // Do NOT cancel the BiometricPrompt during onPause because Android OS dialogs
        // legitimately pause the underlying activity while user touches fingerprint sensor.
        // Prompt cancellation is handled in onStop() when activity is genuinely backgrounded.
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        val recommendationId = intent.getStringExtra(com.creditcardmanager.app.data.notification.NotificationHelper.EXTRA_RECOMMENDATION_ID)
            ?: intent.getStringExtra("extra_recommendation_id")
            ?: intent.getStringExtra(com.creditcardmanager.app.data.notification.NotificationHelper.EXTRA_TX_ID)

        val navigateTo = intent.getStringExtra("navigate_to")
        val cardId = intent.getStringExtra("card_id")
            ?: intent.getStringExtra(com.creditcardmanager.app.data.notification.NotificationHelper.EXTRA_CARD_ID)
        val statementId = intent.getStringExtra("statement_id")

        when {
            !recommendationId.isNullOrBlank() || navigateTo == "detected_transactions_review" || navigateTo == "unified_inbox" -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.UnifiedInbox.createRoute(
                    category = "TRANSACTIONS",
                    recommendationId = recommendationId
                )
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "detected_accounts_review" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.UnifiedInbox.createRoute(category = "CREDIT_CARDS"))
            }
            navigateTo == "add_payment" -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.AddPayment.createRoute(cardId, statementId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "card_details" && !cardId.isNullOrBlank() -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.CardDetails.createRoute(cardId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "statement_details" && !statementId.isNullOrBlank() -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.StatementDetails.createRoute(statementId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "statement_list" -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.StatementList.createRoute(cardId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "transactions" -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.TransactionHistory.createRoute(cardId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "payments" -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.Payments.createRoute(cardId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            navigateTo == "notifications_center" || navigateTo == "notifications" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.NotificationsCenter.route)
            }
            navigateTo == "reminders" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.NotificationsCenter.route)
            }
            navigateTo == "reminder_settings" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.ReminderSettings.route)
            }
            navigateTo == "sync_status" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.SyncStatus.route)
            }
            navigateTo == "backup" -> {
                viewModel.setPendingNavigationRoute(com.creditcardmanager.app.ui.navigation.Screen.Backup.route)
            }
            navigateTo == "edit_card" && !cardId.isNullOrBlank() -> {
                val targetRoute = com.creditcardmanager.app.ui.navigation.Screen.EditCard.createRoute(cardId)
                viewModel.setPendingNavigationRoute(targetRoute)
            }
            !intent.getStringExtra("target_route").isNullOrBlank() -> {
                viewModel.setPendingNavigationRoute(intent.getStringExtra("target_route")!!)
            }
        }

        // Mark tapped notification as read
        val notifId = intent.getStringExtra("notification_id") ?: intent.getStringExtra("extra_app_notification_id")
        if (!notifId.isNullOrBlank()) {
            viewModel.markNotificationAsRead(notifId)
        }

        handleIncomingSharedText(intent)
    }

    private fun handleIncomingSharedText(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                if (viewModel.isAppUnlocked.value) {
                    viewModel.parseSms(sharedText)
                    viewModel.processIncomingTransactionText(sharedText, channel = "SHARED_TEXT_IMPORT")
                } else {
                    pendingSharedText = sharedText
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        isBiometricPromptShowing = false
        biometricAuthManager.cancelAuthentication()
        if (isLaunchingExternalIntent) {
            isLaunchingExternalIntent = false
        } else {
            viewModel.onAppBackgrounded()
        }
    }
}
