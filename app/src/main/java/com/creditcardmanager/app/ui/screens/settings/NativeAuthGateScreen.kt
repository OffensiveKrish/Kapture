package com.creditcardmanager.app.ui.screens.settings

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.ui.screens.security.KaptureCircularBackButton
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

// Theme-adapted signature palette
private val KaptureSecurityBgLight = Color(0xFFFAF9FE)
private val KaptureSecurityBgDark = Color(0xFF0B0C18)
private val KaptureSecurityViolet = Color(0xFF7C3AED)
private val KaptureSecurityRoyalPurple = Color(0xFF6B21A8)
private val KaptureSecurityTextDark = Color(0xFF0F172A)
private val KaptureSecurityTextMutedLight = Color(0xFF64748B)
private val KaptureSecurityTextMutedDark = Color(0xFF94A3B8)

/**
 * Premium Kapture Lock Screen designed directly from the approved reference:
 *
 * - Clean, focused authentication gate with no superfluous back/logout/squircle elements.
 * - Top: Centered approved Kapture brand wordmark.
 * - Upper Section: Bold "Welcome Back" headline and descriptive subtitle.
 * - Center: Concentric radar rings with glowing interactive fingerprint touch sensor (one-hand friendly).
 * - Bottom: Full-width vibrant purple pill button ("Unlock with Device Security").
 * - Full seamless edge-to-edge system bar color alignment with no white or dark mismatched strips.
 * - Fully supports and dynamically adjusts to both Light and Dark themes.
 */
@Composable
fun NativeAuthGateScreen(
    viewModel: AppViewModel,
    onTriggerBiometric: (onError: (String) -> Unit) -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val themeMode by viewModel.themeMode.collectAsState()
    val isSystemDark = isSystemInDarkTheme()

    // Resolves accurately across App Theme preferences & System Dark mode
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val isAppUnlocked by viewModel.isAppUnlocked.collectAsState()
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val screenBg = if (isDark) KaptureSecurityBgDark else KaptureSecurityBgLight
    val textPrimary = if (isDark) Color.White else KaptureSecurityTextDark
    val textMuted = if (isDark) KaptureSecurityTextMutedDark else KaptureSecurityTextMutedLight

    // Synchronize system status and navigation bars to seamlessly match screen background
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

    val triggerNativeAuth: () -> Unit = {
        AppHapticFeedback.performClick(view)
        statusMessage = null
        onTriggerBiometric { err ->
            statusMessage = err
        }
    }

    // Automatically prompt biometric verification when the lock screen appears
    LaunchedEffect(Unit) {
        if (!isAppUnlocked) {
            kotlinx.coroutines.delay(250)
            if (!isAppUnlocked) {
                triggerNativeAuth()
            }
        }
    }

    // On locked security screen, device back minimizes app to launcher
    BackHandler {
        (context as? Activity)?.moveTaskToBack(true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Decorative ambient fluid wave shapes inspired by design reference
        AmbientCurvesBackground(isDark = isDark)

        // Concentric geometric radar rings centered around the touch target
        ConcentricRingsCanvas(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ==========================================
            // TOP SECTION: Circular Back Button & Centered Kapture Wordmark
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    // Top-Left: Circular Back Button from reference (Image 1 & 5)
                    KaptureCircularBackButton(
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            (context as? Activity)?.moveTaskToBack(true)
                        },
                        isDark = isDark,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    // Center: Approved Kapture Brand Wordmark
                    val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
                    Image(
                        painter = painterResource(id = wordmarkRes),
                        contentDescription = "Kapture",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Headline
                Text(
                    text = "Welcome Back",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle Description
                Text(
                    text = "Unlock Kapture to access your financial dashboard and card details.",
                    fontSize = 14.sp,
                    color = textMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // ==========================================
            // CENTER SECTION: Interactive Fingerprint Touch Circle (One-Hand Friendly)
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                FingerprintSensorTouchCircle(
                    isDark = isDark,
                    size = 112.dp,
                    onClick = { triggerNativeAuth() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Touch the sensor to authenticate",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textMuted,
                    textAlign = TextAlign.Center
                )
            }

            // ==========================================
            // BOTTOM SECTION: Status / Retry Notice + Pill Action Button
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                // Subtle authentication feedback notice when cancelled or timed out
                AnimatedVisibility(
                    visible = statusMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF2D1822) else Color(0xFFFFECEF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Rose500.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                text = statusMessage ?: "Authentication cancelled. Tap below to retry.",
                                fontSize = 12.sp,
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Primary Unlock Pill Button
                Button(
                    onClick = { triggerNativeAuth() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(27.dp),
                            spotColor = KaptureSecurityViolet.copy(alpha = 0.45f)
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
                                    listOf(KaptureSecurityViolet, KaptureSecurityRoyalPurple)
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
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Unlock with Device Security",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Concentric Soft Circles & Interactive Purple Fingerprint matching the reference image.
 */
@Composable
private fun FingerprintSensorTouchCircle(
    isDark: Boolean,
    size: Dp = 112.dp,
    onClick: () -> Unit
) {
    val auraColor = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.22f) else Color(0xFFDDD6FE).copy(alpha = 0.5f)
    val ringBorderColor = if (isDark) Color(0xFFA855F7).copy(alpha = 0.35f) else Color(0xFFC084FC).copy(alpha = 0.5f)
    val fingerprintTint = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    val circleInnerBg = if (isDark) Color(0xFF141528) else Color.White

    Box(
        modifier = Modifier
            .size(size + 44.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Soft aura ring
        Box(
            modifier = Modifier
                .size(size + 36.dp)
                .clip(CircleShape)
                .background(auraColor)
        )
        // Outer glow stroke ring
        Box(
            modifier = Modifier
                .size(size + 16.dp)
                .clip(CircleShape)
                .border(1.5.dp, ringBorderColor, CircleShape)
        )
        // Core interactive circle
        Box(
            modifier = Modifier
                .size(size)
                .shadow(elevation = if (isDark) 4.dp else 8.dp, shape = CircleShape, spotColor = KaptureSecurityViolet.copy(alpha = 0.3f))
                .clip(CircleShape)
                .background(circleInnerBg)
                .border(1.dp, ringBorderColor.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Touch sensor to authenticate",
                tint = fingerprintTint,
                modifier = Modifier.size(size * 0.68f)
            )
        }
    }
}

/**
 * Concentric geometric circular radar lines radiating across the background.
 */
@Composable
private fun ConcentricRingsCanvas(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val lightRing = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.14f) else Color(0xFFEDE9FE).copy(alpha = 0.70f)
    val midRing = if (isDark) Color(0xFFA855F7).copy(alpha = 0.20f) else Color(0xFFDDD6FE).copy(alpha = 0.85f)
    val glowColor = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.85f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.50f

        // Outermost large ring
        drawCircle(
            color = lightRing,
            radius = size.width * 0.74f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        // Middle ring
        drawCircle(
            color = midRing,
            radius = size.width * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Inner glowing disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowColor,
                    lightRing,
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.width * 0.38f
            ),
            radius = size.width * 0.38f,
            center = Offset(cx, cy)
        )

        // Inner border ring
        drawCircle(
            color = midRing,
            radius = size.width * 0.36f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Subtle ambient wave curves echoing the reference image background.
 */
@Composable
private fun AmbientCurvesBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val waveColor1 = if (isDark) Color(0xFF1E1538).copy(alpha = 0.4f) else Color(0xFFE9D5FF).copy(alpha = 0.35f)
    val waveColor2 = if (isDark) Color(0xFF16122C).copy(alpha = 0.35f) else Color(0xFFFBCFE8).copy(alpha = 0.30f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Top-right fluid curve
        val pathTop = Path().apply {
            moveTo(w * 0.4f, 0f)
            cubicTo(w * 0.6f, h * 0.08f, w * 0.85f, h * 0.12f, w, h * 0.18f)
            lineTo(w, 0f)
            close()
        }
        drawPath(pathTop, waveColor1)

        // Bottom-left fluid curve
        val pathBottom = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.25f, h * 0.84f, w * 0.65f, h * 0.92f, w, h * 0.96f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(pathBottom, waveColor2)
    }
}
