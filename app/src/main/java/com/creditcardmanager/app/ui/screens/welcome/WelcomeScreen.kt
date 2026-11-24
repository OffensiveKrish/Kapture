package com.creditcardmanager.app.ui.screens.welcome

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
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
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

private val KapturePurple = Color(0xFF7C3AED)
private val KaptureRoyalPurple = Color(0xFF6B21A8)
private val KapturePink = Color(0xFFEC4899)

/**
 * Modern, cohesive Welcome Screen for Kapture:
 *
 * - Built on the exact same design language as the Lock Screen and Splash Screen.
 * - Displays the approved transparent Kapture wordmark (adapts to light and dark themes).
 * - Background ambient fluid wave curves.
 * - Dynamic Light, Dark, and System theme synchronization.
 * - Seamless status and navigation bar integration with zero color seams.
 * - Signature purple gradient pill action button.
 */
@Composable
fun WelcomeScreen(
    viewModel: AppViewModel? = null,
    onGetStarted: () -> Unit,
    onExploreDemo: () -> Unit = {},
    onSkipForNow: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scrollState = rememberScrollState()
    val isSystemDark = isSystemInDarkTheme()

    val themeMode by viewModel?.themeMode?.collectAsState() ?: remember { mutableStateOf(AppThemeMode.SYSTEM) }
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val screenBg = if (isDark) Color(0xFF0B0C18) else Color(0xFFFAF9FE)
    val cardBg = if (isDark) Color(0xFF141729) else Color.White
    val cardBorder = if (isDark) Color(0xFF242A46) else Color(0xFFEDE9FE)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    // Synchronize system bars with screen background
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Fluid ambient curves echoing brand aesthetic
        SplashAmbientCurves(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Approved Kapture Brand Wordmark (adapts to active theme)
                val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
                Image(
                    painter = painterResource(id = wordmarkRes),
                    contentDescription = "Kapture",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(38.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Headline
                Text(
                    text = "Take Control of Your\nCredit Cards",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = textPrimary,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Subtitle
                Text(
                    text = "Manage your cards, track transactions, stay ahead of due dates, and understand your finances — all on your device.",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = textMuted,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Core Guarantees & Pillars
                WelcomeFeaturePillar(
                    icon = Icons.Default.CreditCard,
                    iconTint = KapturePurple,
                    title = "Credit Card Management",
                    description = "Automated statement cycles, payment due date tracking, grace periods, and spend intelligence.",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                WelcomeFeaturePillar(
                    icon = Icons.Default.CloudOff,
                    iconTint = Emerald500,
                    title = "100% Offline & Private",
                    description = "Zero server tracking, no bank credentials stored, and no external registration required.",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                WelcomeFeaturePillar(
                    icon = Icons.Default.Security,
                    iconTint = KapturePink,
                    title = "Bank-Grade Device Security",
                    description = "Protected by native biometrics, device screen lock, and optional encrypted backups.",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    textPrimary = textPrimary,
                    textMuted = textMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Concise Privacy Reassurance Tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF191D34) else Color(0xFFEDE9FE).copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "100% On-Device • Zero Trackers • Ad-Free",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                    }
                }
            }

            // Bottom Actions: Primary "Get Started" + Secondary "Skip for Now"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Primary Button: Get Started (Signature purple gradient pill)
                Button(
                    onClick = {
                        AppHapticFeedback.performClick(view)
                        onGetStarted()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(27.dp),
                            spotColor = KapturePurple.copy(alpha = 0.40f)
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
                                    listOf(KapturePurple, KaptureRoyalPurple)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Get Started",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Action: Explore with Sample Data
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        AppHapticFeedback.performClick(view)
                        onExploreDemo()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, KapturePurple.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = KapturePurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Explore with Sample Data",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = KapturePurple
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Tertiary Option: Skip for Now
                TextButton(
                    onClick = {
                        AppHapticFeedback.performClick(view)
                        onSkipForNow()
                    },
                    modifier = Modifier.height(38.dp)
                ) {
                    Text(
                        text = "Skip for Now",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textMuted
                    )
                }
            }
        }
    }
}

/**
 * Modern feature pillar card item.
 */
@Composable
private fun WelcomeFeaturePillar(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = textMuted,
                    lineHeight = 17.sp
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
