package com.creditcardmanager.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Kapture Official Purple Design Tokens (Reference Design) ─────────────────
val KapturePrimaryPurple   = Color(0xFF7938F5) // Main Brand Purple
val KaptureSecondaryPurple = Color(0xFF965CFF) // Lighter Vibrant Purple
val KaptureLightPurple     = Color(0xFFEDE4FF) // Soft Lavender Pill/Badge
val KapturePurpleSurface   = Color(0xFFF7F2FF) // Subtle Purple Card Surface
val KapturePurpleGlow      = Color(0x337938F5) // Soft Drop Shadow Glow

// Accent Hues
val KapturePinkAccent      = Color(0xFFE83EB5) // Subtle Accent Pink
val KaptureTealSuccess     = Color(0xFF16B89A) // Modern Success Teal
val KaptureAmberWarning    = Color(0xFFFFB547) // Warning Amber
val KaptureRedError        = Color(0xFFE5484D) // Error Red
val KaptureOrangeAccent    = Color(0xFFFF7A00) // Donut chart orange

// Light Theme Tokens
val KaptureLightBg         = Color(0xFFFAF8FF) // Off-white lavender background
val KaptureLightCard       = Color(0xFFFFFFFF) // Pristine card background
val KaptureLightCardBorder = Color(0xFFE5DDF3) // Soft lavender border
val KaptureLightTextPrimary= Color(0xFF151629) // Deep slate black text
val KaptureLightTextMuted  = Color(0xFF697087) // Balanced secondary slate

// Dark Theme Tokens
val KaptureDarkBg          = Color(0xFF080914) // Deep navy/near-black background
val KaptureDarkCard        = Color(0xFF101225) // Elevated dark card surface
val KaptureDarkElevated    = Color(0xFF171A31) // Higher elevation dark surface
val KaptureDarkCardBorder  = Color(0xFF292D4D) // Subtle dark navy border
val KaptureDarkTextPrimary = Color(0xFFF7F6FF) // Crisp white primary text
val KaptureDarkTextMuted   = Color(0xFFA5A8C0) // Soft lavender-gray secondary text

// Legacy Mappings & Standard Accents (Preserved for compatibility)
val KaptureElectricBlue = KapturePrimaryPurple
val ElectricBlue = KapturePrimaryPurple
val Blue500      = KapturePrimaryPurple
val Indigo600    = KaptureSecondaryPurple
val Indigo500    = KapturePrimaryPurple
val Emerald500   = KaptureTealSuccess
val Amber500     = KaptureAmberWarning
val Rose500      = KaptureRedError
val Purple500    = KapturePrimaryPurple

val Slate950 = Color(0xFF080914)
val Slate900 = Color(0xFF101225)
val Slate800 = Color(0xFF171A31)
val Slate700 = Color(0xFF292D4D)
val Slate600 = Color(0xFF697087)
val Slate400 = Color(0xFFA5A8C0)
val Slate200 = Color(0xFFE5DDF3)
val Slate100 = Color(0xFFEDE4FF)
val Slate50  = Color(0xFFFAF8FF)

// Card Gradients
val GradientNavyStart = Color(0xFF171A31)
val GradientNavyEnd   = Color(0xFF101225)

val GradientPurpleStart = KapturePrimaryPurple
val GradientPurpleEnd   = Color(0xFF581C87)

val GradientEmeraldStart = Color(0xFF0D9488)
val GradientEmeraldEnd   = Color(0xFF115E59)

val GradientCrimsonStart = Color(0xFFDC2626)
val GradientCrimsonEnd   = Color(0xFF991B1B)

val GradientGoldStart = Color(0xFFD97706)
val GradientGoldEnd   = Color(0xFF92400E)

// ─── Kapture Brand Gradients ──────────────────────────────────────────────────
val KaptureGradient = listOf(
    KaptureDarkBg,
    KaptureDarkCard,
    KapturePrimaryPurple,
    KaptureSecondaryPurple
)

val KaptureLogoGradient = listOf(
    KapturePrimaryPurple,
    KaptureSecondaryPurple,
    KapturePinkAccent
)

