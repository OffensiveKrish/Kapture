package com.creditcardmanager.app.ui.screens.security

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

/**
 * Enable Device Protection (Enrollment Screen):
 *
 * - Designed directly from the approved reference mockup with Kapture branding.
 * - Dynamic Light, Dark, and System theme support with seamless edge-to-edge system bars.
 * - Centered transparent Kapture wordmark.
 * - 3D Purple Lock Squircle.
 * - Concentric radar rings with interactive biometric fingerprint touch scanner.
 * - Elevated bottom sheet with session status card, "Enable protection" pill button, and "Maybe later".
 */
@Composable
fun EnableDeviceProtectionScreen(
    viewModel: AppViewModel,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val biometricAuthManager = remember { BiometricAuthManager(context) }

    val themeMode by viewModel.themeMode.collectAsState()
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }

    val screenBg = if (isDark) Color(0xFF0B0C18) else Color(0xFFFAF9FE)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val panelBg = if (isDark) Color(0xFF131525) else Color.White
    val panelBorder = if (isDark) Color(0xFF232840) else Color.Transparent
    val statusBadgeBg = if (isDark) Color(0xFF1A1D30) else Color(0xFFF8FAFC)
    val statusBadgeBorder = if (isDark) Color(0xFF282D4A) else Color(0xFFE2E8F0)

    // Synchronize system bars to prevent white/black seams
    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = screenBg.toArgb()
                window.navigationBarColor = panelBg.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val handleEnableProtection = {
        AppHapticFeedback.performClick(view)
        val activity = context as? FragmentActivity
        if (activity != null) {
            isAuthenticating = true
            errorMessage = null
            biometricAuthManager.authenticate(
                activity = activity,
                title = "Enable Device Protection",
                subtitle = "Scan your fingerprint, face, or enter device lock to protect Kapture",
                onSuccess = {
                    isAuthenticating = false
                    scope.launch {
                        viewModel.securityManager.setBiometricEnabled(true)
                        viewModel.setAppUnlocked(true)
                        Toast.makeText(context, "Kapture device protection enabled", Toast.LENGTH_SHORT).show()
                        onContinue()
                    }
                },
                onError = { err ->
                    isAuthenticating = false
                    errorMessage = err
                },
                onCancel = {
                    isAuthenticating = false
                    errorMessage = "Authentication cancelled"
                }
            )
        } else {
            scope.launch {
                viewModel.securityManager.setBiometricEnabled(true)
                viewModel.setAppUnlocked(true)
                onContinue()
            }
        }
    }

    val handleMaybeLater = {
        AppHapticFeedback.performClick(view)
        scope.launch {
            viewModel.securityManager.setBiometricEnabled(false)
            viewModel.setAppUnlocked(true)
            onContinue()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Ambient soft fluid wave curves
        SplashAmbientCurves(isDark = isDark)

        // Concentric background circular radar rings
        ConcentricRingsCanvas(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ==========================================
            // TOP SECTION: Wordmark + Lock Squircle + Heading & Description
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 24.dp, end = 24.dp)
            ) {
                // Approved Kapture Brand Wordmark
                val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
                Image(
                    painter = painterResource(id = wordmarkRes),
                    contentDescription = "Kapture",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(34.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Purple Lock Squircle
                PurpleLockSquircle(size = 64.dp)

                Spacer(modifier = Modifier.height(18.dp))

                // Title
                Text(
                    text = "Extra protection\nfor your spending",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = "Use fingerprint or device security to keep your financial activity private.",
                    fontSize = 14.sp,
                    color = textMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Optional Error banner if cancelled/failed
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Rose500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // ==========================================
            // MIDDLE SECTION: Interactive Biometric Fingerprint Circle
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                KaptureFingerprintIllustration(
                    size = 110.dp,
                    isDark = isDark,
                    onClick = { handleEnableProtection() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tap below to enable device protection",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textMuted
                )
            }

            // ==========================================
            // BOTTOM PANEL: Elevated Bottom Sheet with Status Card & Action Buttons
            // ==========================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (isDark) 4.dp else 16.dp,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    ),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = panelBg,
                border = if (isDark) BorderStroke(1.dp, panelBorder) else null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status Badge Container
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = statusBadgeBg,
                        border = BorderStroke(1.dp, statusBadgeBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Green Checkmark Badge
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0xFF064E3B) else Color(0xFFDCFCE7))
                                    .border(1.5.dp, Emerald500, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Emerald500,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Setup complete — you're ready to continue.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Protect Kapture with fingerprint, face, or your device lock.",
                                    fontSize = 11.5.sp,
                                    color = textMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Primary Button: Enable protection (Pill with signature purple gradient)
                    Button(
                        onClick = { handleEnableProtection() },
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(27.dp),
                                spotColor = Color(0xFF7C3AED).copy(alpha = 0.40f)
                            ),
                        shape = RoundedCornerShape(27.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF7C3AED), Color(0xFF6B21A8))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Enable protection",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Secondary Button: Maybe later
                    TextButton(
                        onClick = { handleMaybeLater() },
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(
                            text = "Maybe later",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF7C3AED)
                        )
                    }
                }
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
