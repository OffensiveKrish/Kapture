package com.creditcardmanager.app.ui.components

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.delay

// Brand theme palettes for splash & loading screen
private val KaptureSplashBgLight = Color(0xFFFAF9FE)
private val KaptureSplashBgDark = Color(0xFF0B0C18)
private val KapturePurple = Color(0xFF7C3AED)
private val KapturePink = Color(0xFFEC4899)
private val KaptureIndigo = Color(0xFF4F46E5)

/**
 * Premium Kapture Launch and Loading Screen:
 *
 * - Clean, modern, minimalist financial identity with plenty of negative space.
 * - Supports Light Theme, Dark Theme, and System Theme, dynamically synchronizing with user settings.
 * - Displays the approved transparent Kapture wordmark centered with original proportions.
 * - Understated, lightweight rotating purple-to-pink gradient circular loading indicator.
 * - Seamless edge-to-edge status and navigation bar integration with no color seams.
 * - Responsive canvas wave curves for small, standard, and large screens.
 * - Graceful timeout recovery handling to prevent endless loading states.
 */
@Composable
fun AppSplashScreen(
    viewModel: AppViewModel? = null,
    onTimeoutRetry: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isSystemDark = isSystemInDarkTheme()

    // Dynamically resolve theme from saved preferences or system appearance
    val themeMode by viewModel?.themeMode?.collectAsState() ?: remember { mutableStateOf(AppThemeMode.SYSTEM) }
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val screenBg = if (isDark) KaptureSplashBgDark else KaptureSplashBgLight
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    // Synchronize system bars to match screen background seamlessly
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

    // Timeout recovery state: Show gentle retry option if startup takes unexpectedly long (>6s)
    var showRecoveryAction by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(6000L)
        showRecoveryAction = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
        contentAlignment = Alignment.Center
    ) {
        // Fluid, responsive edge curves inspired by Kapture brand styling
        SplashAmbientCurves(isDark = isDark)

        // Main Visual Column: Centered Wordmark and Lightweight Animated Spinner
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp)
        ) {
            // Approved Kapture Brand Wordmark (adapts cleanly to light & dark themes)
            val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
            Image(
                painter = painterResource(id = wordmarkRes),
                contentDescription = "Kapture",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(40.dp)
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Lightweight Purple-to-Pink Gradient Circular Loading Indicator
            KaptureGradientLoadingSpinner(
                isDark = isDark,
                size = 28.dp
            )

            // Graceful Timeout Recovery notice if initialization is delayed
            AnimatedVisibility(
                visible = showRecoveryAction,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 28.dp)
                ) {
                    Text(
                        text = "Taking longer than usual...",
                        fontSize = 12.5.sp,
                        color = textMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = {
                            if (onTimeoutRetry != null) {
                                onTimeoutRetry()
                            } else {
                                viewModel?.completeInitialization()
                            }
                        }
                    ) {
                        Text(
                            text = "Continue to App",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KapturePurple
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lightweight, continuous rotating circular progress indicator with a smooth purple-to-pink gradient.
 */
@Composable
private fun KaptureGradientLoadingSpinner(
    isDark: Boolean,
    size: androidx.compose.ui.unit.Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "kapture_spinner_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing)
        ),
        label = "rotationAngle"
    )

    val strokeColor1 = KapturePurple
    val strokeColor2 = KapturePink
    val trackColor = if (isDark) Color(0xFF1F2438).copy(alpha = 0.5f) else Color(0xFFE2E8F0).copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .size(size)
            .rotate(rotationAngle),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 2.5.dp.toPx()
            val arcPadding = strokeWidthPx / 2f
            val arcSize = Size(this.size.width - strokeWidthPx, this.size.height - strokeWidthPx)

            // Subtle background track ring
            drawCircle(
                color = trackColor,
                radius = (this.size.width - strokeWidthPx) / 2f,
                style = Stroke(width = strokeWidthPx)
            )

            // Animated purple-to-pink gradient sweep arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        strokeColor1,
                        strokeColor2,
                        strokeColor2.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                ),
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(arcPadding, arcPadding),
                size = arcSize,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Responsive fluid ambient wave curves along the edges of the screen.
 * Restrained and balanced to keep the visual center clean and uncluttered.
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

        // Top-right fluid wave
        val pathTop = Path().apply {
            moveTo(w * 0.35f, 0f)
            cubicTo(w * 0.55f, h * 0.08f, w * 0.82f, h * 0.12f, w, h * 0.17f)
            lineTo(w, 0f)
            close()
        }
        drawPath(pathTop, curveColorTop)

        // Bottom-left fluid wave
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
