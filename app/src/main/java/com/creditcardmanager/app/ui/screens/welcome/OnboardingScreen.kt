package com.creditcardmanager.app.ui.screens.welcome

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.creditcardmanager.app.R
import com.creditcardmanager.app.data.security.BiometricAuthManager
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.domain.model.DisplayDensity
import com.creditcardmanager.app.ui.screens.security.ConcentricRingsCanvas
import com.creditcardmanager.app.ui.screens.security.KaptureCircularBackButton
import com.creditcardmanager.app.ui.screens.security.KaptureFingerprintIllustration
import com.creditcardmanager.app.ui.screens.security.PurpleLockSquircle
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

private val KapturePurple = Color(0xFF7C3AED)
private val KaptureRoyalPurple = Color(0xFF6B21A8)
private val KapturePink = Color(0xFFEC4899)
private val KaptureTeal = Color(0xFF06B6D4)

/**
 * Premium 6-Step Progressive Account Setup Flow for Kapture:
 *
 * Steps:
 * 1. Welcome & Introduction (Brand Wordmark, core credit card benefits, spend intelligence)
 * 2. Profile Setup (Display name, initial avatar, local offline vs optional Google SSO)
 * 3. Personalization (Preferred currency, live theme switching, display density)
 * 4. Security Setup (Native device lock & biometric authentication with safe skip)
 * 5. Financial Features (Credit card detection primary, optional bank detection, due date alerts)
 * 6. Completion ("You're Ready to Kapture Your Finances", summary card, "Open Kapture")
 *
 * Full Device Theme, Light Theme, and Dark Theme dynamic support with seamless system bar integration.
 */
@Composable
fun OnboardingScreen(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: () -> Unit = {},
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 6

    // Step 2 State: Profile
    var profileName by remember { mutableStateOf("") }
    var isGoogleAccountSelected by remember { mutableStateOf(false) }

    // Step 3 State: Personalization
    val currentAppTheme by viewModel.themeMode.collectAsState()
    var selectedCurrencyCode by remember { mutableStateOf("INR") }
    var selectedCurrencySymbol by remember { mutableStateOf("₹") }
    var selectedThemeMode by remember { mutableStateOf(currentAppTheme) }
    var selectedDensity by remember { mutableStateOf(DisplayDensity.COMFORTABLE) }

    // Theme resolution: respects live user selection or system appearance
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (selectedThemeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val screenBg = if (isDark) Color(0xFF0B0C18) else Color(0xFFFAF9FE)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val cardBg = if (isDark) Color(0xFF141729) else Color.White
    val cardBorder = if (isDark) Color(0xFF242A46) else Color(0xFFEDE9FE)

    // Synchronize system bars to prevent white/black seams
    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = screenBg.toArgb()
                window.navigationBarColor = screenBg.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    // Step 4 State: Security
    val isBiometricCurrentlyEnabled by viewModel.isBiometricEnabled.collectAsState()
    var isSecurityConfigured by remember(isBiometricCurrentlyEnabled) { mutableStateOf(isBiometricCurrentlyEnabled) }
    var securityErrorMessage by remember { mutableStateOf<String?>(null) }
    val biometricAuthManager = remember { BiometricAuthManager(context) }

    // Step 5 State: Financial Features
    var isCreditCardDetectionEnabled by remember { mutableStateOf(true) }
    var isBankAccountDetectionEnabled by remember { mutableStateOf(false) }
    var isDueDateRemindersEnabled by remember { mutableStateOf(true) }

    val handleFinish = {
        AppHapticFeedback.performClick(view)
        scope.launch {
            // 1. Save Profile
            val finalName = profileName.trim()
            if (finalName.isNotBlank()) {
                viewModel.setLocalUserName(finalName)
            }
            // 2. Save Personalization
            viewModel.settingsRepo.setCurrency(selectedCurrencyCode, selectedCurrencySymbol)
            viewModel.setThemeMode(selectedThemeMode)
            viewModel.settingsRepo.setDisplayDensity(selectedDensity)

            // 3. Save Financial Feature Toggles
            viewModel.setTransactionDetectionPreferences(
                creditCardEnabled = isCreditCardDetectionEnabled,
                bankAccountEnabled = isBankAccountDetectionEnabled
            )
            viewModel.settingsRepo.setAutoTrackTransactions(isCreditCardDetectionEnabled)
            viewModel.settingsRepo.setAutoDetectAccounts(isBankAccountDetectionEnabled)
            viewModel.settingsRepo.setDueDatesEnabled(isDueDateRemindersEnabled)

            // 4. Complete Onboarding
            viewModel.completeOnboarding(finalName)
            onFinishOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Fluid ambient wave curves matching Kapture's design system
        SplashAmbientCurves(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ==========================================
            // TOP HEADER: Progress Indicator & Safe Skip Option
            // ==========================================
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentStep > 0) {
                            KaptureCircularBackButton(
                                onClick = {
                                    AppHapticFeedback.performClick(view)
                                    currentStep--
                                },
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        // Step Counter Tag
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KapturePurple.copy(alpha = if (isDark) 0.20f else 0.10f)
                        ) {
                            Text(
                                text = "Step ${currentStep + 1} of $totalSteps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KapturePurple,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Skip Option (Visible on steps 0 to 4; safe skip advances)
                    if (currentStep < 5) {
                        TextButton(
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                if (currentStep < 4) {
                                    currentStep++
                                } else {
                                    currentStep = 5
                                }
                            }
                        ) {
                            Text(
                                text = "Skip",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textMuted
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progressive Segmented Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSteps) { index ->
                        val isActive = index == currentStep
                        val isPast = index < currentStep

                        val trackHeight by animateDpAsState(
                            targetValue = if (isActive) 5.dp else 4.dp,
                            label = "trackHeight"
                        )

                        val trackColor by animateColorAsState(
                            targetValue = when {
                                isActive -> KapturePurple
                                isPast -> Emerald500
                                else -> if (isDark) Color(0xFF22263C) else Color(0xFFE2E8F0)
                            },
                            label = "trackColor"
                        )

                        Box(
                            modifier = Modifier
                                .weight(if (isActive) 1.25f else 1f)
                                .height(trackHeight)
                                .clip(RoundedCornerShape(3.dp))
                                .background(trackColor)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ==========================================
            // CENTER STEP CONTENT: Scrollable container
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                contentAlignment = Alignment.TopCenter
            ) {
                when (currentStep) {
                    0 -> Step1Introduction(
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                    1 -> Step2Profile(
                        profileName = profileName,
                        onNameChange = { profileName = it },
                        isGoogleSelected = isGoogleAccountSelected,
                        onSelectMode = {
                            AppHapticFeedback.performClick(view)
                            isGoogleAccountSelected = it
                        },
                        onGoogleSignInClick = {
                            AppHapticFeedback.performClick(view)
                            onLaunchGoogleSignIn()
                        },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                    2 -> Step3Personalization(
                        selectedCurrencyCode = selectedCurrencyCode,
                        onSelectCurrency = { code, symbol ->
                            AppHapticFeedback.performClick(view)
                            selectedCurrencyCode = code
                            selectedCurrencySymbol = symbol
                        },
                        selectedTheme = selectedThemeMode,
                        onSelectTheme = { mode ->
                            AppHapticFeedback.performClick(view)
                            selectedThemeMode = mode
                            viewModel.setThemeMode(mode)
                        },
                        selectedDensity = selectedDensity,
                        onSelectDensity = { density ->
                            AppHapticFeedback.performClick(view)
                            selectedDensity = density
                        },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                    3 -> Step4Security(
                        isSecurityEnabled = isSecurityConfigured,
                        errorMessage = securityErrorMessage,
                        onEnableProtection = {
                            AppHapticFeedback.performClick(view)
                            val activity = context as? FragmentActivity
                            if (activity != null) {
                                securityErrorMessage = null
                                biometricAuthManager.authenticate(
                                    activity = activity,
                                    title = "Enable Device Protection",
                                    subtitle = "Scan fingerprint, face, or enter device lock to protect Kapture",
                                    onSuccess = {
                                        scope.launch {
                                            viewModel.securityManager.setBiometricEnabled(true)
                                            viewModel.setAppUnlocked(true)
                                            isSecurityConfigured = true
                                            Toast.makeText(context, "Device protection enabled", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onError = { err ->
                                        securityErrorMessage = err
                                    },
                                    onCancel = {
                                        securityErrorMessage = "Authentication cancelled"
                                    }
                                )
                            }
                        },
                        onMaybeLater = {
                            AppHapticFeedback.performClick(view)
                            currentStep++
                        },
                        onContinue = {
                            AppHapticFeedback.performClick(view)
                            currentStep++
                        },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                    4 -> Step5FinancialFeatures(
                        isCreditCardDetectionEnabled = isCreditCardDetectionEnabled,
                        onToggleCreditCard = {
                            AppHapticFeedback.performClick(view)
                            isCreditCardDetectionEnabled = it
                        },
                        isBankAccountDetectionEnabled = isBankAccountDetectionEnabled,
                        onToggleBankAccount = {
                            AppHapticFeedback.performClick(view)
                            isBankAccountDetectionEnabled = it
                        },
                        isDueDateRemindersEnabled = isDueDateRemindersEnabled,
                        onToggleReminders = {
                            AppHapticFeedback.performClick(view)
                            isDueDateRemindersEnabled = it
                        },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                    5 -> Step6Completion(
                        profileName = profileName,
                        currencySymbol = selectedCurrencySymbol,
                        selectedTheme = selectedThemeMode,
                        isSecurityConfigured = isSecurityConfigured,
                        isCreditCardActive = isCreditCardDetectionEnabled,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        textPrimary = textPrimary,
                        textMuted = textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ==========================================
            // BOTTOM CONTROLS: Back & Continue / Open Kapture
            // ==========================================
            if (currentStep != 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button (Visible from Step 2 to 5)
                if (currentStep > 0 && currentStep < 5) {
                    OutlinedButton(
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            currentStep--
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        border = BorderStroke(1.5.dp, cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = textPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Back", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }

                // Primary Action Button (Signature Gradient Pill: Continue, Enable Protection, or Open Kapture)
                Button(
                    onClick = {
                        AppHapticFeedback.performClick(view)
                        if (currentStep == 3 && !isSecurityConfigured) {
                            val activity = context as? FragmentActivity
                            if (activity != null) {
                                securityErrorMessage = null
                                biometricAuthManager.authenticate(
                                    activity = activity,
                                    title = "Enable Device Protection",
                                    subtitle = "Scan fingerprint, face, or enter device lock to protect Kapture",
                                    onSuccess = {
                                        scope.launch {
                                            viewModel.securityManager.setBiometricEnabled(true)
                                            viewModel.setAppUnlocked(true)
                                            isSecurityConfigured = true
                                            Toast.makeText(context, "Device protection enabled", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onError = { err ->
                                        securityErrorMessage = err
                                    },
                                    onCancel = {
                                        securityErrorMessage = "Authentication cancelled"
                                    }
                                )
                            }
                        } else if (currentStep < 5) {
                            currentStep++
                        } else {
                            handleFinish()
                        }
                    },
                    modifier = Modifier
                        .weight(if (currentStep > 0 && currentStep < 5) 2f else 1f)
                        .height(54.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(27.dp),
                            spotColor = if (currentStep == 5 || (currentStep == 3 && isSecurityConfigured)) Emerald500.copy(alpha = 0.40f) else KapturePurple.copy(alpha = 0.40f)
                        ),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    val buttonGradient = if (currentStep == 5 || (currentStep == 3 && isSecurityConfigured)) {
                        Brush.horizontalGradient(listOf(Color(0xFF059669), Emerald500))
                    } else {
                        Brush.horizontalGradient(listOf(KapturePurple, KaptureRoyalPurple))
                    }

                    val buttonText = when {
                        currentStep == 5 -> "Open Kapture"
                        currentStep == 3 && !isSecurityConfigured -> "Enable Protection"
                        else -> "Continue"
                    }

                    val buttonIcon = when {
                        currentStep == 5 -> Icons.Default.Check
                        currentStep == 3 && !isSecurityConfigured -> Icons.Default.Fingerprint
                        else -> Icons.AutoMirrored.Filled.ArrowForward
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(buttonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = buttonText,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = buttonIcon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

// =============================================================================
// STEP 1: Welcome & Introduction
// =============================================================================

@Composable
private fun Step1Introduction(
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Approved Kapture Brand Wordmark (adapts to active theme)
        val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
        Image(
            painter = painterResource(id = wordmarkRes),
            contentDescription = "Kapture",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(38.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Welcome to Kapture",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Your private, intelligent credit card companion designed for financial clarity.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = textMuted,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OnboardingBenefitItem(
            icon = Icons.Default.CreditCard,
            iconTint = KapturePurple,
            title = "Credit Card Management",
            subtitle = "Track statement dates, grace periods, minimum dues, and smart spending insights.",
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        OnboardingBenefitItem(
            icon = Icons.Default.CloudOff,
            iconTint = Emerald500,
            title = "100% Offline & Private",
            subtitle = "Your sensitive financial data stays on your device. Zero external data tracking.",
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        OnboardingBenefitItem(
            icon = Icons.Default.Security,
            iconTint = KapturePink,
            title = "Device Biometric Protection",
            subtitle = "Locks instantly when minimized, protected by your fingerprint or device screen lock.",
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )
    }
}

// =============================================================================
// STEP 2: Profile Setup
// =============================================================================

@Composable
private fun Step2Profile(
    profileName: String,
    onNameChange: (String) -> Unit,
    isGoogleSelected: Boolean,
    onSelectMode: (Boolean) -> Unit,
    onGoogleSignInClick: () -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Avatar Preview with signature gradient
        val avatarInitial = remember(profileName) {
            val trimmed = profileName.trim()
            if (trimmed.isNotBlank()) trimmed.first().uppercaseChar().toString() else "K"
        }

        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(8.dp, CircleShape, spotColor = KapturePurple.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(KapturePurple, KapturePink)))
                .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatarInitial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Profile & Setup Mode",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Configure how you want to use Kapture. All personal details are optional.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = textMuted
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Optional Name Field
        OutlinedTextField(
            value = profileName,
            onValueChange = onNameChange,
            label = { Text("Display Name (Optional)") },
            placeholder = { Text("e.g. Cardholder") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KapturePurple,
                unfocusedBorderColor = cardBorder,
                focusedLabelColor = KapturePurple,
                cursorColor = KapturePurple
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Used for personalizing greetings and cardholder titles. Leave blank for 'Cardholder'.",
            fontSize = 12.sp,
            color = textMuted,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Option 1: Local Profile (Default & Recommended)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (!isGoogleSelected) cardBg else (if (isDark) Color(0xFF101222) else Color(0xFFF8FAFC)),
            border = BorderStroke(
                if (!isGoogleSelected) 2.dp else 1.dp,
                if (!isGoogleSelected) Emerald500 else cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectMode(false) }
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Emerald500.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Emerald500,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Local Profile (Offline)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Emerald500.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Recommended",
                                color = Emerald500,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "100% on-device storage. No cloud sign-in required.",
                        fontSize = 12.sp,
                        color = textMuted
                    )
                }
                if (!isGoogleSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = Emerald500,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Option 2: Google Account (Optional Cloud Sync)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isGoogleSelected) cardBg else (if (isDark) Color(0xFF101222) else Color(0xFFF8FAFC)),
            border = BorderStroke(
                if (isGoogleSelected) 2.dp else 1.dp,
                if (isGoogleSelected) KapturePurple else cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectMode(true) }
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(KapturePurple.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = KapturePurple,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Google Account (Optional)",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Optional Google Drive cloud backups & SSO sign-in.",
                        fontSize = 12.sp,
                        color = textMuted
                    )
                }
                if (isGoogleSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = KapturePurple,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        AnimatedVisibility(visible = isGoogleSelected) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Button(
                    onClick = onGoogleSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shadow(6.dp, RoundedCornerShape(25.dp), spotColor = KapturePurple.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePurple)
                ) {
                    Text("Sign in with Google", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// =============================================================================
// STEP 3: Personalization
// =============================================================================

@Composable
private fun Step3Personalization(
    selectedCurrencyCode: String,
    onSelectCurrency: (code: String, symbol: String) -> Unit,
    selectedTheme: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit,
    selectedDensity: DisplayDensity,
    onSelectDensity: (DisplayDensity) -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Personalize Your Experience",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Choose your preferred currency, theme, and layout density. You can adjust these anytime in Settings.",
            fontSize = 14.sp,
            color = textMuted
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Currency Selector
        Text(
            text = "Preferred Currency",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        val currencies = listOf(
            Triple("INR", "₹", "INR (₹) - Indian Rupee"),
            Triple("USD", "$", "USD ($) - US Dollar"),
            Triple("EUR", "€", "EUR (€) - Euro"),
            Triple("GBP", "£", "GBP (£) - British Pound"),
            Triple("AED", "د.إ", "AED (د.إ) - UAE Dirham")
        )

        currencies.forEach { (code, symbol, label) ->
            val isSelected = selectedCurrencyCode == code
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) KapturePurple.copy(alpha = if (isDark) 0.22f else 0.12f) else cardBg,
                border = BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) KapturePurple else cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onSelectCurrency(code, symbol) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) KapturePurple else textPrimary
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = KapturePurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Theme Selector
        Text(
            text = "App Theme",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemeOptionChip(
                label = "Dark",
                icon = Icons.Default.DarkMode,
                isSelected = selectedTheme == AppThemeMode.DARK,
                onClick = { onSelectTheme(AppThemeMode.DARK) },
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "Light",
                icon = Icons.Default.LightMode,
                isSelected = selectedTheme == AppThemeMode.LIGHT,
                onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "System",
                icon = Icons.Default.Smartphone,
                isSelected = selectedTheme == AppThemeMode.SYSTEM,
                onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Display Density Preference
        Text(
            text = "Display Density",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemeOptionChip(
                label = "Comfortable",
                icon = Icons.Default.Palette,
                isSelected = selectedDensity == DisplayDensity.COMFORTABLE,
                onClick = { onSelectDensity(DisplayDensity.COMFORTABLE) },
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "Compact",
                icon = Icons.Default.Smartphone,
                isSelected = selectedDensity == DisplayDensity.COMPACT,
                onClick = { onSelectDensity(DisplayDensity.COMPACT) },
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) KapturePurple.copy(alpha = 0.16f) else cardBg,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) KapturePurple else cardBorder
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) KapturePurple else textPrimary.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) KapturePurple else textPrimary
            )
        }
    }
}

// =============================================================================
// STEP 4: Security Setup
// =============================================================================

@Composable
private fun Step4Security(
    isSecurityEnabled: Boolean,
    errorMessage: String?,
    onEnableProtection: () -> Unit,
    onMaybeLater: () -> Unit,
    onContinue: () -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Purple Lock Squircle from Kapture brand system (with subtle circular orbit behind it)
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(104.dp)) {
                drawCircle(
                    color = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.15f) else Color(0xFFDDD6FE).copy(alpha = 0.5f),
                    radius = size.minDimension / 2f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
            }
            PurpleLockSquircle(size = 64.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title matching design reference (Image 2)
        Text(
            text = "Extra protection\nfor your spending",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle matching design reference (Image 2)
        Text(
            text = "Use fingerprint or device security to keep your financial activity private.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = textMuted,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Biometric Sensor Touch Target with Concentric Radar Rings
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            ConcentricRingsCanvas(
                isDark = isDark,
                modifier = Modifier.fillMaxSize()
            )

            if (isSecurityEnabled) {
                // Celebratory Emerald Shield / Checkmark
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .shadow(12.dp, CircleShape, spotColor = Emerald500.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF059669), Emerald500)
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Protection Active",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                }
            } else {
                // Interactive Fingerprint Touch Circle
                KaptureFingerprintIllustration(
                    size = 110.dp,
                    isDark = isDark,
                    onClick = onEnableProtection
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isSecurityEnabled) "✓ Device protection is enabled & active" else "Tap below to enable device protection",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSecurityEnabled) Emerald500 else textMuted,
            textAlign = TextAlign.Center
        )

        // Error Notice when cancelled or timed out
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color(0xFF2D1822) else Color(0xFFFFECEF),
                border = BorderStroke(1.dp, Rose500.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Rose500,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage ?: "Authentication cancelled. Tap sensor to retry.",
                        fontSize = 12.5.sp,
                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Elevated Bottom Card matching design reference (Image 2)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = if (isDark) 4.dp else 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Row with Green Checkmark Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Emerald500.copy(alpha = 0.15f))
                            .border(1.5.dp, Emerald500.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSecurityEnabled) "Setup complete — you're all protected" else "Setup complete — you're ready to continue.",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isSecurityEnabled) "Device authentication secures every launch." else "Protect Kapture with fingerprint, face, or your device lock.",
                            fontSize = 11.5.sp,
                            color = textMuted,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Purple Pill Button
                Button(
                    onClick = {
                        if (isSecurityEnabled) {
                            onContinue()
                        } else {
                            onEnableProtection()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF7938F5), Color(0xFFE83EB5))
                                ),
                                shape = RoundedCornerShape(26.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSecurityEnabled) Icons.Default.Check else Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSecurityEnabled) "Continue to Features" else "Enable protection",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Secondary "Maybe later" Action Button
                TextButton(
                    onClick = onMaybeLater,
                    modifier = Modifier.height(40.dp)
                ) {
                    Text(
                        text = if (isSecurityEnabled) "Continue" else "Maybe later",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = KapturePurple
                    )
                }
            }
        }
    }
}

// =============================================================================
// STEP 5: Financial Features
// =============================================================================

@Composable
private fun Step5FinancialFeatures(
    isCreditCardDetectionEnabled: Boolean,
    onToggleCreditCard: (Boolean) -> Unit,
    isBankAccountDetectionEnabled: Boolean,
    onToggleBankAccount: (Boolean) -> Unit,
    isDueDateRemindersEnabled: Boolean,
    onToggleReminders: (Boolean) -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Financial Features",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Configure automated tracking. Credit card detection is primary, while bank tracking remains strictly optional.",
            fontSize = 14.sp,
            color = textMuted
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Feature 1: Credit Card Detection
        FeatureToggleCard(
            title = "Credit Card Transactions",
            description = "Spending, purchases, refunds, and bill payments detected automatically.",
            icon = Icons.Default.CreditCard,
            iconTint = KapturePurple,
            isChecked = isCreditCardDetectionEnabled,
            onCheckedChange = onToggleCreditCard,
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Feature 2: Bank Account Detection
        FeatureToggleCard(
            title = "Bank Account Transactions",
            description = "Account debits, credits, transfers, UPI, and salary deposits.",
            icon = Icons.Default.AccountBalance,
            iconTint = KaptureTeal,
            isChecked = isBankAccountDetectionEnabled,
            onCheckedChange = onToggleBankAccount,
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Feature 3: Payment Due Date Alerts
        FeatureToggleCard(
            title = "Payment Due Date Reminders",
            description = "Receive advance notifications at 7 days, 3 days, 1 day, and on due date so you never incur late fees.",
            icon = Icons.Default.NotificationsActive,
            iconTint = Emerald500,
            isChecked = isDueDateRemindersEnabled,
            onCheckedChange = onToggleReminders,
            cardBg = cardBg,
            cardBorder = cardBorder,
            textPrimary = textPrimary,
            textMuted = textMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Contextual Privacy Note
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color(0xFF191D34) else Color(0xFFEDE9FE).copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Emerald500,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Contextual Privacy: System permissions are requested only when you actively initiate inbox sync or background alerts.",
                    fontSize = 11.5.sp,
                    color = textPrimary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun FeatureToggleCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = textMuted,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = iconTint
                )
            )
        }
    }
}

// =============================================================================
// STEP 6: Completion
// =============================================================================

@Composable
private fun Step6Completion(
    profileName: String,
    currencySymbol: String,
    selectedTheme: AppThemeMode,
    isSecurityConfigured: Boolean,
    isCreditCardActive: Boolean,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Approved Wordmark
        val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
        Image(
            painter = painterResource(id = wordmarkRes),
            contentDescription = "Kapture",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(38.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Celebratory Checkmark Disc
        Box(
            modifier = Modifier
                .size(72.dp)
                .shadow(10.dp, CircleShape, spotColor = Emerald500.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF059669), Emerald500))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "You're Ready to Kapture\nYour Finances",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = textPrimary,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your workspace is ready. You can update your profile, security, and financial preferences anytime in Settings.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = textMuted,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Configuration Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Summary of Your Setup",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                SummaryRowItem(
                    label = "Profile Name",
                    value = profileName.ifBlank { "Cardholder" },
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRowItem(
                    label = "Display Currency",
                    value = currencySymbol,
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRowItem(
                    label = "Theme Mode",
                    value = selectedTheme.displayName,
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRowItem(
                    label = "Device Protection",
                    value = if (isSecurityConfigured) "Enabled (Protected)" else "Available in Settings",
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRowItem(
                    label = "Credit Card Tracking",
                    value = if (isCreditCardActive) "Active" else "Disabled",
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )
            }
        }
    }
}

@Composable
private fun SummaryRowItem(
    label: String,
    value: String,
    textPrimary: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = textMuted
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textPrimary
        )
    }
}

@Composable
private fun OnboardingBenefitItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = textMuted,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

/**
 * Responsive fluid ambient curves matching Kapture's design system.
 */
@Composable
private fun SplashAmbientCurves(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val curveColorTop = if (isDark) {
        Color(0xFF1E1538).copy(alpha = 0.45f)
    } else {
        Color(0xFFE9D5FF).copy(alpha = 0.35f)
    }

    val curveColorBottom = if (isDark) {
        Color(0xFF16122C).copy(alpha = 0.40f)
    } else {
        Color(0xFFFBCFE8).copy(alpha = 0.28f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val pathTop = Path().apply {
            moveTo(w * 0.35f, 0f)
            cubicTo(w * 0.55f, h * 0.08f, w * 0.82f, h * 0.12f, w, h * 0.17f)
            lineTo(w, 0f)
            close()
        }
        drawPath(pathTop, curveColorTop)

        val pathBottom = Path().apply {
            moveTo(0f, h * 0.83f)
            cubicTo(w * 0.28f, h * 0.86f, w * 0.68f, h * 0.93f, w, h * 0.97f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(pathBottom, curveColorBottom)
    }
}
