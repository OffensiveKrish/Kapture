package com.creditcardmanager.app.ui.screens.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.R

// Signature Kapture Security Colors from reference screenshots
val KaptureSecurityBg = Color(0xFFF7F5FE)
val KaptureSecurityPurple = Color(0xFF6B21A8) // Deep rich royal purple
val KaptureSecurityViolet = Color(0xFF7C3AED) // Bright vibrant violet
val KaptureSecurityLightRing = Color(0xFFEDE9FE) // Soft lavender ring
val KaptureSecurityMidRing = Color(0xFFDDD6FE) // Lavender ring stroke
val KaptureSecurityTextDark = Color(0xFF0F172A) // Rich slate black
val KaptureSecurityTextMuted = Color(0xFF64748B) // Balanced subtitle slate

/**
 * Top Kapture Wordmark Header (adapts to light and dark themes)
 */
@Composable
fun KaptureWordmarkHeader(
    modifier: Modifier = Modifier,
    isDark: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
) {
    val wordmarkRes = if (isDark) R.drawable.kapture_wordmark_dark else R.drawable.kapture_wordmark_light
    Box(
        modifier = modifier.height(34.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = wordmarkRes),
            contentDescription = "Kapture",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(32.dp)
        )
    }
}

/**
 * Purple Gradient Squircle with Lock Icon
 */
@Composable
fun PurpleLockSquircle(
    modifier: Modifier = Modifier,
    size: Dp = 62.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = KaptureSecurityViolet.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6),
                        Color(0xFF6D28D9),
                        Color(0xFF581C87)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Lock",
            tint = Color.White,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}

/**
 * Purple Gradient Squircle with Shield Security Icon
 */
@Composable
fun PurpleShieldSquircle(
    modifier: Modifier = Modifier,
    size: Dp = 62.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = KaptureSecurityViolet.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6),
                        Color(0xFF6D28D9),
                        Color(0xFF581C87)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Security Shield",
            tint = Color.White,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/**
 * Interactive Biometric Fingerprint Circle in the center of the concentric circles
 * Provides a responsive tactile biometric scanner experience.
 */
@Composable
fun FingerprintTouchCircle(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier.size(size + 36.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer soft glowing aura ring
        Box(
            modifier = Modifier
                .size(size + 28.dp)
                .clip(CircleShape)
                .background(KaptureSecurityViolet.copy(alpha = 0.12f))
        )
        // Mid accent ring with subtle pulse border
        Box(
            modifier = Modifier
                .size(size + 14.dp)
                .clip(CircleShape)
                .border(1.5.dp, KaptureSecurityViolet.copy(alpha = 0.35f), CircleShape)
        )
        // Center fingerprint touch disc
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 10.dp,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .clickable { onClick() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF8B5CF6),
                                Color(0xFF6D28D9),
                                Color(0xFF4C1D95)
                            )
                        )
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Scan Fingerprint to Unlock",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }
    }
}

/**
 * Background with subtle circular waves matching reference screenshots
 */
@Composable
fun ConcentricRingsCanvas(
    modifier: Modifier = Modifier,
    isDark: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
) {
    val lightRing = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.14f) else KaptureSecurityLightRing.copy(alpha = 0.45f)
    val midRing = if (isDark) Color(0xFFA855F7).copy(alpha = 0.20f) else KaptureSecurityMidRing.copy(alpha = 0.60f)
    val glowColor = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.9f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.46f

        // Very large outermost subtle circle
        drawCircle(
            color = lightRing,
            radius = size.width * 0.72f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        // Middle circle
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

        // Inner border circle
        drawCircle(
            color = midRing,
            radius = size.width * 0.36f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * 4-Quadrant Purple Shield Illustration (Screen 2: Kapture Locked)
 * Diagonally alternating:
 * - Top-Left: Light Lavender / White
 * - Top-Right: Solid Purple
 * - Bottom-Left: Solid Purple
 * - Bottom-Right: Light Lavender / White
 */
@Composable
fun KaptureShieldIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 130.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.44f
            val cornerRadius = 14.dp.toPx()

            // Outer shield silhouette path
            val shieldPath = Path().apply {
                moveTo(cornerRadius, 0f)
                lineTo(w - cornerRadius, 0f)
                quadraticBezierTo(w, 0f, w, cornerRadius)
                lineTo(w, h * 0.44f)
                cubicTo(w, h * 0.70f, cx + w * 0.16f, h * 0.94f, cx, h)
                cubicTo(cx - w * 0.16f, h * 0.94f, 0f, h * 0.70f, 0f, h * 0.44f)
                lineTo(0f, cornerRadius)
                quadraticBezierTo(0f, 0f, cornerRadius, 0f)
                close()
            }

            clipPath(shieldPath) {
                // Background of shield (White/Light Lavender for quadrants TL and BR)
                drawRect(
                    color = Color.White,
                    topLeft = Offset.Zero,
                    size = this.size
                )

                // Top-Right quadrant: Solid Purple
                drawRect(
                    color = KaptureSecurityViolet,
                    topLeft = Offset(cx, 0f),
                    size = Size(w - cx, cy)
                )

                // Bottom-Left quadrant: Solid Purple
                drawRect(
                    color = KaptureSecurityViolet,
                    topLeft = Offset(0f, cy),
                    size = Size(cx, h - cy)
                )

                // Subtle quadrant divider line
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(cx, 0f),
                    end = Offset(cx, h),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(0f, cy),
                    end = Offset(w, cy),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Outer border stroke
            drawPath(
                path = shieldPath,
                color = KaptureSecurityPurple,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

/**
 * Fingerprint Illustration with concentric soft circles (Screen 1: Enable Protection)
 */
@Composable
fun KaptureFingerprintIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 110.dp,
    isDark: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    onClick: (() -> Unit)? = null
) {
    val auraColor = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.22f) else Color(0xFFDDD6FE).copy(alpha = 0.5f)
    val ringBorderColor = if (isDark) Color(0xFFA855F7).copy(alpha = 0.35f) else Color(0xFFC084FC).copy(alpha = 0.45f)
    val fingerprintTint = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    val circleInnerBg = if (isDark) Color(0xFF141528) else Color.White

    Box(
        modifier = modifier
            .size(size + 36.dp)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        // Soft aura ring
        Box(
            modifier = Modifier
                .size(size + 28.dp)
                .clip(CircleShape)
                .background(auraColor)
        )
        // Mid accent ring
        Box(
            modifier = Modifier
                .size(size + 14.dp)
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
                contentDescription = "Fingerprint",
                tint = fingerprintTint,
                modifier = Modifier.size(size * 0.68f)
            )
        }
    }
}

/**
 * Circular Back Button matching the design reference (Image 5)
 */
@Composable
fun KaptureCircularBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val bgColor = if (isDark) Color(0xFF1B1E34) else Color.White
    val iconColor = if (isDark) Color.White else Color(0xFF0F172A)
    val borderColor = if (isDark) Color(0xFF2C3252) else Color(0xFFE2E8F0)

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 2.dp else 4.dp,
        modifier = modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
