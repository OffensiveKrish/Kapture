package com.creditcardmanager.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.domain.model.DisplayDensity
import com.creditcardmanager.app.domain.model.FontScaleOption
import androidx.compose.ui.graphics.Color

val LocalDisplayDensity = staticCompositionLocalOf { DisplayDensity.COMFORTABLE }
val LocalHideAmounts = staticCompositionLocalOf { false }
val LocalShowDecimals = staticCompositionLocalOf { true }
val LocalShowTips = staticCompositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
    primary = KapturePrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF281E4B),
    onPrimaryContainer = Color(0xFFE9D5FF),
    secondary = KaptureSecondaryPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E1738),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = KapturePinkAccent,
    onTertiary = Color.White,
    background = Color(0xFF090A16),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111428),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1B1F3B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF2C3258),
    outlineVariant = Color(0xFF202544),
    error = KaptureRedError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = KapturePrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = KaptureLightPurple,
    onPrimaryContainer = KapturePrimaryPurple,
    secondary = KaptureSecondaryPurple,
    onSecondary = Color.White,
    secondaryContainer = KapturePurpleSurface,
    onSecondaryContainer = KapturePrimaryPurple,
    tertiary = KapturePinkAccent,
    onTertiary = Color.White,
    background = KaptureLightBg,
    onBackground = KaptureLightTextPrimary,
    surface = KaptureLightCard,
    onSurface = KaptureLightTextPrimary,
    surfaceVariant = KapturePurpleSurface,
    onSurfaceVariant = KaptureLightTextMuted,
    outline = KaptureLightCardBorder,
    outlineVariant = Color(0xFFF0EBF8),
    error = KaptureRedError,
    onError = Color.White
)

@Composable
fun CreditCardManagerTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    displayDensity: DisplayDensity = DisplayDensity.COMFORTABLE,
    fontScale: FontScaleOption = FontScaleOption.NORMAL,
    hideAmounts: Boolean = false,
    showDecimals: Boolean = true,
    showTips: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    // Keep global formatting engine synchronized with active UI state
    CurrencyFormatter.isHideAmountsEnabled = hideAmounts
    CurrencyFormatter.isShowDecimalsEnabled = showDecimals

    val currentDensity = LocalDensity.current
    val densityScale = if (displayDensity == DisplayDensity.COMPACT) 0.92f else 1.0f
    val customDensity = Density(
        density = currentDensity.density * densityScale,
        fontScale = currentDensity.fontScale * fontScale.scale
    )

    CompositionLocalProvider(
        LocalDensity provides customDensity,
        LocalDisplayDensity provides displayDensity,
        LocalHideAmounts provides hideAmounts,
        LocalShowDecimals provides showDecimals,
        LocalShowTips provides showTips
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
