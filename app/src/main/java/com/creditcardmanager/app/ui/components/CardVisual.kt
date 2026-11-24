package com.creditcardmanager.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.BillingCycleEngine
import com.creditcardmanager.app.domain.calculation.CardSpendRecommendation
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.CardVariantDetector
import com.creditcardmanager.app.domain.model.BillingCycleInfo
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CardVariant
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val STANDARD_CARD_ASPECT_RATIO = 1.586f

fun formatDayOrdinal(day: Int): String {
    if (day in 11..13) return "${day}th"
    return when (day % 10) {
        1 -> "${day}st"
        2 -> "${day}nd"
        3 -> "${day}rd"
        else -> "${day}th"
    }
}

/**
 * Official Indian Bank Taglines for realistic credit card face branding.
 */
fun getBankTagline(bankName: String): String {
    val lower = bankName.lowercase()
    return when {
        lower.contains("federal") -> "YOUR PERFECT BANKING PARTNER"
        lower.contains("hdfc") -> "WE UNDERSTAND YOUR WORLD"
        lower.contains("icici") -> "HUM HAI NA, KHAYAL AAPKA"
        lower.contains("sbi") || lower.contains("state bank") -> "THE BANKER TO EVERY INDIAN"
        lower.contains("axis") -> "BADHTI KA NAAM ZINDAGI"
        lower.contains("kotak") -> "LET'S MAKE MONEY SIMPLE"
        lower.contains("baroda") || lower.contains("bob") -> "INDIA'S INTERNATIONAL BANK"
        lower.contains("punjab") || lower.contains("pnb") -> "THE NAME YOU CAN BANK UPON"
        lower.contains("indusind") -> "WE MAKE YOU FEEL RICHER"
        lower.contains("idfc") -> "ALWAYS YOU FIRST"
        lower.contains("onecard") -> "RE-IMAGINED FOR THE MOBILE GENERATION"
        lower.contains("slice") -> "THE SIMPLEST WAY TO PAY"
        lower.contains("canara") -> "TOGETHER WE CAN"
        lower.contains("union") -> "GOOD PEOPLE TO BANK WITH"
        lower.contains("standard chartered") || lower.contains("stan") -> "HERE FOR GOOD"
        lower.contains("hsbc") -> "OPENING UP A WORLD OF OPPORTUNITY"
        lower.contains("yes") -> "EXPERIENCE OUR EXPERTISE"
        lower.contains("rbl") -> "APNO KA BANK"
        else -> "YOUR TRUSTED BANKING PARTNER"
    }
}

/**
 * High-visibility Card Network Brand Badge using official original brand assets.
 * Renders the verified original network logo without recreation,
 * housed in a sleek white container ensuring 100% visibility on all bank card themes.
 */
@Composable
fun CardFrontNetworkBadge(
    network: CardNetwork,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(7.dp),
            color = Color.White,
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.90f)),
            shadowElevation = 2.dp,
            modifier = Modifier.size(width = 54.dp, height = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                OfficialCardNetworkLogo(
                    network = network,
                    modifier = Modifier.fillMaxSize(),
                    useBadge = false
                )
            }
        }

        // Subtext: "CREDIT"
        Text(
            text = "CREDIT",
            fontSize = 7.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White.copy(alpha = 0.90f),
            letterSpacing = 2.sp
        )
    }
}

// ─────────────────────────────────────────────────────────────────
// PHYSICAL CREDIT CARD COMPONENT WITH SMOOTH 3D FLIP INTERACTION
// ─────────────────────────────────────────────────────────────────

@Suppress("UNUSED_PARAMETER")
@Composable
fun CardVisual(
    card: CreditCard,
    cardHolderName: String? = null,
    availableCreditMinor: Long? = null,
    totalOutstandingMinor: Long? = null,
    totalSpentMinor: Long? = null,
    creditUtilizationPercentage: Float? = null,
    billingCycleInfo: BillingCycleInfo? = null,
    isTopSpendingCard: Boolean = false,
    spendingRank: Int? = null,
    overrideInterestFreeDays: Int? = null,
    recommendation: CardSpendRecommendation? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onNavigate: ((String) -> Unit)? = null,
    onArchiveToggle: ((Boolean) -> Unit)? = null,
    onDeleteCard: (() -> Unit)? = null,
    showActionsMenu: Boolean = true,
    showFlipControl: Boolean = true,
    frontOnly: Boolean = false,
    showExpiryOnFront: Boolean = false,
    isFlippedControlled: Boolean? = null,
    onFlipToggle: ((Boolean) -> Unit)? = null
) {
    val detectedVariant = remember(card.bankName, card.nickname) {
        CardVariantDetector.detectVariant(bankName = card.bankName, nickname = card.nickname)
    }
    val bankBranding = remember(card.bankName, card.nickname) {
        BankBrandAssets.resolve(card.bankName, card.nickname)
    }
    val effectiveNetwork = remember(card, detectedVariant) {
        resolveEffectiveNetwork(card, detectedVariant?.networkOverride)
    }

    var internalFlipped by remember { mutableStateOf(false) }
    val isFlipped = if (frontOnly) false else (isFlippedControlled ?: internalFlipped)

    val toggleFlip: () -> Unit = {
        val next = !isFlipped
        internalFlipped = next
        onFlipToggle?.invoke(next)
    }

    val context = LocalContext.current
    val animationDuration = remember(context) {
        val scale = try {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,
                1.0f
            )
        } catch (_: Exception) { 1.0f }
        if (scale == 0f) 0 else 500
    }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = animationDuration, easing = FastOutSlowInEasing),
        label = "cardFlipAnimation"
    )

    val gradientBrush = remember(detectedVariant, card.colorHex, card.bankName, bankBranding) {
        if (detectedVariant != null && detectedVariant.gradientHexList.size >= 2) {
            val colors = detectedVariant.gradientHexList.map { hex ->
                try {
                    Color(android.graphics.Color.parseColor(hex))
                } catch (_: Exception) {
                    bankBranding.brandColor
                }
            }
            Brush.linearGradient(
                colors = colors,
                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                end = androidx.compose.ui.geometry.Offset(1000f, 650f)
            )
        } else {
            // Automatically detect background gradient from official bank branding color
            val brandColor = bankBranding.brandColor
            val r = brandColor.red
            val g = brandColor.green
            val b = brandColor.blue

            val topTone = brandColor
            val midTone = Color(
                red = (r * 0.72f).coerceIn(0f, 1f),
                green = (g * 0.72f).coerceIn(0f, 1f),
                blue = (b * 0.72f).coerceIn(0f, 1f),
                alpha = 1f
            )
            val deepTone = Color(
                red = (r * 0.32f + 0.04f).coerceIn(0f, 1f),
                green = (g * 0.32f + 0.04f).coerceIn(0f, 1f),
                blue = (b * 0.32f + 0.06f).coerceIn(0f, 1f),
                alpha = 1f
            )

            Brush.linearGradient(
                colors = listOf(topTone, midTone, deepTone),
                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                end = androidx.compose.ui.geometry.Offset(1000f, 650f)
            )
        }
    }

    val isMetal = detectedVariant?.isMetal == true

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(STANDARD_CARD_ASPECT_RATIO)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 16f * density
            }
    ) {
        if (rotation <= 90f) {
            // Front View (Unmirrored)
            CardFrontSide(
                card = card,
                cardHolderName = cardHolderName,
                detectedVariant = detectedVariant,
                effectiveNetwork = effectiveNetwork,
                isMetal = isMetal,
                gradientBrush = gradientBrush,
                isTopSpendingCard = isTopSpendingCard,
                recommendation = recommendation,
                showFlipControl = showFlipControl && !frontOnly,
                showActionsMenu = showActionsMenu && !frontOnly,
                showExpiry = showExpiryOnFront,
                onFlipClick = toggleFlip,
                onCardClick = onClick,
                onNavigate = onNavigate,
                onArchiveToggle = onArchiveToggle,
                onDeleteCard = onDeleteCard
            )
        } else {
            // Back View (Rotated 180f so text is upright and reads left-to-right)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = 180f
                    }
            ) {
                CardBackSide(
                    card = card,
                    effectiveNetwork = effectiveNetwork,
                    detectedVariant = detectedVariant,
                    availableCreditMinor = availableCreditMinor,
                    totalOutstandingMinor = totalOutstandingMinor,
                    totalSpentMinor = totalSpentMinor,
                    creditUtilizationPercentage = creditUtilizationPercentage,
                    billingCycleInfo = billingCycleInfo,
                    overrideInterestFreeDays = overrideInterestFreeDays,
                    recommendation = recommendation,
                    gradientBrush = gradientBrush,
                    showActionsMenu = showActionsMenu && !frontOnly,
                    onFlipClick = toggleFlip,
                    onNavigate = onNavigate,
                    onArchiveToggle = onArchiveToggle,
                    onDeleteCard = onDeleteCard
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// CARD FRONT SIDE — PHYSICAL CARD PROPORTIONS & REALISTIC ARTWORK
// ─────────────────────────────────────────────────────────────────

@Composable
private fun CardFrontSide(
    card: CreditCard,
    cardHolderName: String? = null,
    detectedVariant: CardVariant?,
    effectiveNetwork: CardNetwork,
    isMetal: Boolean,
    gradientBrush: Brush,
    isTopSpendingCard: Boolean,
    recommendation: CardSpendRecommendation?,
    showFlipControl: Boolean,
    showActionsMenu: Boolean,
    showExpiry: Boolean,
    onFlipClick: () -> Unit,
    onCardClick: (() -> Unit)?,
    onNavigate: ((String) -> Unit)?,
    onArchiveToggle: ((Boolean) -> Unit)?,
    onDeleteCard: (() -> Unit)?
) {
    val view = LocalView.current
    var showMoreMenu by remember { mutableStateOf(false) }

    val resolvedHolderName = remember(cardHolderName, card.cardholderName, card.nickname) {
        val raw = cardHolderName?.trim()?.takeIf { it.isNotBlank() }
            ?: card.cardholderName?.trim()?.takeIf { it.isNotBlank() }
            ?: "CARDHOLDER"
        try {
            java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
                .replace("\\p{M}".toRegex(), "")
                .uppercase()
        } catch (_: Exception) {
            raw.uppercase()
        }
    }

    val actualCardName = remember(card.nickname, card.bankName, card.cardType, detectedVariant) {
        val rawNick = card.nickname.trim()
        val variantName = detectedVariant?.variantName?.trim()
        val badgeLabel = detectedVariant?.badgeLabel?.trim()

        // Helper to strip redundant bank name prefix/words so it doesn't duplicate the bank title
        fun cleanCardName(name: String): String {
            var clean = name
            val bankTokens = listOf(
                card.bankName,
                card.bankName.replace("Bank", "", ignoreCase = true).trim(),
                card.bankName.replace("Ltd", "", ignoreCase = true).replace(".", "").trim(),
                "Bank",
                "Credit Card"
            )
            for (token in bankTokens) {
                if (token.isNotBlank() && clean.startsWith(token, ignoreCase = true)) {
                    clean = clean.substring(token.length).trim()
                }
            }
            return clean.removePrefix("-").removePrefix("–").removePrefix(":").trim()
        }

        when {
            rawNick.isNotBlank() &&
            !rawNick.equals(card.bankName, ignoreCase = true) &&
            !rawNick.equals("Credit Card", ignoreCase = true) &&
            !rawNick.equals("${card.bankName} Card", ignoreCase = true) &&
            !rawNick.equals("${card.bankName} Credit Card", ignoreCase = true) -> {
                val cleaned = cleanCardName(rawNick)
                if (cleaned.isNotBlank()) cleaned else rawNick
            }
            !variantName.isNullOrBlank() -> {
                val cleaned = cleanCardName(variantName)
                if (cleaned.isNotBlank()) cleaned else (badgeLabel ?: variantName)
            }
            rawNick.isNotBlank() -> rawNick
            card.cardType.isNotBlank() && !card.cardType.equals("Rewards", ignoreCase = true) -> {
                "${card.cardType} Card"
            }
            else -> "CREDIT CARD"
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isMetal) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.25f)
                )
            )
        ),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = onCardClick != null) {
                AppHapticFeedback.performClick(view)
                onCardClick?.invoke()
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
        ) {
            // Background Holographic Overlay, Security Arcs & Golden Sweeping Ribbon
            HolographicOverlay(isMetal = isMetal)

            // Foreground Content Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ROW 1: Bank Identity | Recommendation Badge | Flip Button | More Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Bank Logo & Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp)
                        ) {
                            OfficialBankLogo(
                                bankName = card.bankName,
                                cardName = card.nickname,
                                modifier = Modifier.fillMaxSize(),
                                useContainer = false
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = card.bankName.uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = actualCardName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.90f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right: Actions & Badges
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Compact "★ Best to Use Today" Pill Badge
                        if (recommendation?.isTopRecommended == true || isTopSpendingCard) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF065F46),
                                border = BorderStroke(1.dp, Color(0xFF10B981))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE047),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Best to Use Today",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Flip Button
                        if (showFlipControl) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.20f),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clickable {
                                        AppHapticFeedback.performClick(view)
                                        onFlipClick()
                                    }
                                    .semantics { contentDescription = "Flip to card details" }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Flip card",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // More Options Overflow Menu
                        if (showActionsMenu) {
                            Box {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.20f),
                                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            AppHapticFeedback.performClick(view)
                                            showMoreMenu = true
                                        }
                                        .semantics { contentDescription = "More card options" }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "More card options",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showMoreMenu,
                                    onDismissRequest = { showMoreMenu = false },
                                    modifier = Modifier.heightIn(max = 280.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Card") },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.EditCard.createRoute(card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Statements") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.StatementList.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Transactions") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.TransactionHistory.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Record Payment") },
                                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.AddPayment.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Add EMI") },
                                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.AddEditEmi.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (card.isArchived) "Unarchive Card" else "Archive Card",
                                                color = Color(0xFFEF4444)
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (card.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                                contentDescription = null,
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            showMoreMenu = false
                                            onArchiveToggle?.invoke(!card.isArchived)
                                        }
                                    )
                                    if (onDeleteCard != null) {
                                        DropdownMenuItem(
                                            text = { Text("Delete Card", color = Color(0xFFEF4444)) },
                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp)) },
                                            onClick = {
                                                showMoreMenu = false
                                                onDeleteCard()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ROW 2: Golden EMV Chip + Contactless Wave (Left) | Network Logo + CREDIT (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmvChip()
                        Icon(
                            imageVector = Icons.Default.Contactless,
                            contentDescription = "Contactless payment",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    CardFrontNetworkBadge(
                        network = effectiveNetwork
                    )
                }

                // ROW 3: Masked Card Number (High-Visibility Monospace)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val last4 = card.lastFourDigits?.takeIf { it.isNotBlank() } ?: "••••"
                    Text(
                        text = "****   ****   ****   $last4",
                        style = MaterialTheme.typography.titleLarge,
                        letterSpacing = 2.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // ROW 4: Card Holder (Left) & Valid Thru (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Left: Cardholder Name
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "CARD HOLDER",
                            fontSize = 7.5.sp,
                            color = Color.White.copy(alpha = 0.75f),
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = resolvedHolderName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Right: Valid Thru Expiry
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "VALID THRU",
                            fontSize = 7.5.sp,
                            color = Color.White.copy(alpha = 0.75f),
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = card.formattedExpiry ?: "11/29",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// CARD BACK SIDE — BILLING DATES & CREDIT USAGE INFORMATION
// ─────────────────────────────────────────────────────────────────

@Suppress("UNUSED_PARAMETER")
@Composable
private fun CardBackSide(
    card: CreditCard,
    effectiveNetwork: CardNetwork,
    detectedVariant: CardVariant? = null,
    availableCreditMinor: Long?,
    totalOutstandingMinor: Long?,
    totalSpentMinor: Long?,
    creditUtilizationPercentage: Float?,
    billingCycleInfo: BillingCycleInfo?,
    overrideInterestFreeDays: Int?,
    recommendation: CardSpendRecommendation?,
    gradientBrush: Brush,
    showActionsMenu: Boolean = true,
    onFlipClick: () -> Unit,
    onNavigate: ((String) -> Unit)? = null,
    onArchiveToggle: ((Boolean) -> Unit)? = null,
    onDeleteCard: (() -> Unit)? = null
) {
    val view = LocalView.current
    var showMoreMenu by remember { mutableStateOf(false) }
    val now = remember { System.currentTimeMillis() }

    // Actual Card Name (identical resolution to front side)
    val actualCardName = remember(card.nickname, card.bankName, card.cardType, detectedVariant) {
        val rawNick = card.nickname.trim()
        val variantName = detectedVariant?.variantName?.trim()
        val badgeLabel = detectedVariant?.badgeLabel?.trim()

        fun cleanCardName(name: String): String {
            var clean = name
            val bankTokens = listOf(
                card.bankName,
                card.bankName.replace("Bank", "", ignoreCase = true).trim(),
                card.bankName.replace("Ltd", "", ignoreCase = true).replace(".", "").trim(),
                "Bank",
                "Credit Card"
            )
            for (token in bankTokens) {
                if (token.isNotBlank() && clean.startsWith(token, ignoreCase = true)) {
                    clean = clean.substring(token.length).trim()
                }
            }
            return clean.removePrefix("-").removePrefix("–").removePrefix(":").trim()
        }

        when {
            rawNick.isNotBlank() &&
            !rawNick.equals(card.bankName, ignoreCase = true) &&
            !rawNick.equals("Credit Card", ignoreCase = true) &&
            !rawNick.equals("${card.bankName} Card", ignoreCase = true) &&
            !rawNick.equals("${card.bankName} Credit Card", ignoreCase = true) -> {
                val cleaned = cleanCardName(rawNick)
                if (cleaned.isNotBlank()) cleaned else rawNick
            }
            !variantName.isNullOrBlank() -> {
                val cleaned = cleanCardName(variantName)
                if (cleaned.isNotBlank()) cleaned else (badgeLabel ?: variantName)
            }
            rawNick.isNotBlank() -> rawNick
            card.cardType.isNotBlank() && !card.cardType.equals("Rewards", ignoreCase = true) -> {
                "${card.cardType} Card"
            }
            else -> "CREDIT CARD"
        }
    }

    // Billing Calculation Engine Values
    val nextBillTimestamp = billingCycleInfo?.nextStatementDate ?: BillingCycleEngine.calculateNextStatementDate(card, now)
    val billDateStr = remember(nextBillTimestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(nextBillTimestamp))
    }
    val billDaysLeft = billingCycleInfo?.nextBillingDaysLeft
        ?: BillingCycleEngine.calendarDaysBetween(now, nextBillTimestamp).coerceAtLeast(0)

    val paymentDueTimestamp = billingCycleInfo?.nextPaymentDueDate
        ?: BillingCycleEngine.calculatePaymentDueDate(card, nextBillTimestamp)
    val dueDateStr = remember(paymentDueTimestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(paymentDueTimestamp))
    }
    val dueDaysLeft = billingCycleInfo?.nextDueDaysLeft
        ?: BillingCycleEngine.calendarDaysBetween(now, paymentDueTimestamp).coerceAtLeast(0)

    val isCardOverdue = billingCycleInfo?.isOverdue == true
    val overdueDays = billingCycleInfo?.overdueDays ?: 0

    val interestFreeDays = overrideInterestFreeDays
        ?: billingCycleInfo?.estimatedInterestFreeDaysRemaining
        ?: BillingCycleEngine.estimateInterestFreeDays(card, now)

    val billSubText = when {
        billDaysLeft == 0 -> "Closing Today"
        billDaysLeft == 1 -> "1 day left"
        else -> "$billDaysLeft days left"
    }

    val dueSubText = when {
        isCardOverdue -> "Past Due • ${overdueDays}d"
        dueDaysLeft == 0 -> "Due Today"
        dueDaysLeft == 1 -> "1 day left"
        else -> "$dueDaysLeft days left"
    }

    // Limit and Balance Calculations
    val calculatedOutstanding = totalOutstandingMinor ?: if (availableCreditMinor != null && card.creditLimitMinor > 0) {
        (card.creditLimitMinor - availableCreditMinor).coerceAtLeast(0L)
    } else {
        0L
    }
    val totalLimitText = CurrencyFormatter.format(card.creditLimitMinor, currencyCode = card.currencyCode)
    val utilisedText = CurrencyFormatter.format(calculatedOutstanding, currencyCode = card.currencyCode)

    val calculatedAvailable = availableCreditMinor ?: if (card.creditLimitMinor > 0) {
        (card.creditLimitMinor - calculatedOutstanding).coerceAtLeast(0L)
    } else {
        0L
    }
    val availableText = CurrencyFormatter.format(calculatedAvailable, currencyCode = card.currencyCode)

    val utilPercent = creditUtilizationPercentage ?: if (card.creditLimitMinor > 0) {
        ((calculatedOutstanding.toDouble() / card.creditLimitMinor) * 100).toFloat().coerceIn(0f, 100f)
    } else {
        0f
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                AppHapticFeedback.performClick(view)
                onFlipClick()
            }
            .semantics { contentDescription = "Show card front" }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
        ) {
            // Elegant dark glassmorphism tint to ensure crisp text contrast over the bank branding
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090D1A).copy(alpha = 0.58f))
            )

            HolographicOverlay(isMetal = false)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ROW 1: Header identical to front side (Bank Logo, Bank Name, Card Name, Flip Button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Bank Logo & Name (matching front side exactly)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp)
                        ) {
                            OfficialBankLogo(
                                bankName = card.bankName,
                                cardName = card.nickname,
                                modifier = Modifier.fillMaxSize(),
                                useContainer = false
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = card.bankName.uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = actualCardName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.90f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right: Actions (Flip button & 3-dot overflow menu matching front side)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.20f),
                            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable {
                                    AppHapticFeedback.performClick(view)
                                    onFlipClick()
                                }
                                .semantics { contentDescription = "Show card front" }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Show card front",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 3-dot More Options Overflow Menu
                        if (showActionsMenu) {
                            Box {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.20f),
                                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            AppHapticFeedback.performClick(view)
                                            showMoreMenu = true
                                        }
                                        .semantics { contentDescription = "More card options" }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "More card options",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showMoreMenu,
                                    onDismissRequest = { showMoreMenu = false },
                                    modifier = Modifier.heightIn(max = 280.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Card") },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.EditCard.createRoute(card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Statements") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.StatementList.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Transactions") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.TransactionHistory.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Record Payment") },
                                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.AddPayment.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Add EMI") },
                                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        onClick = {
                                            showMoreMenu = false
                                            onNavigate?.invoke(Screen.AddEditEmi.createRoute(cardId = card.id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (card.isArchived) "Unarchive Card" else "Archive Card",
                                                color = Color(0xFFEF4444)
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (card.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                                contentDescription = null,
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            showMoreMenu = false
                                            onArchiveToggle?.invoke(!card.isArchived)
                                        }
                                    )
                                    if (onDeleteCard != null) {
                                        DropdownMenuItem(
                                            text = { Text("Delete Card", color = Color(0xFFEF4444)) },
                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp)) },
                                            onClick = {
                                                showMoreMenu = false
                                                onDeleteCard()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ROW 2: 3 Distinct Billing Panels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Next Statement Date
                    CompactBackTile(
                        title = "STATEMENT DATE",
                        value = billDateStr,
                        subtext = billSubText,
                        icon = Icons.Default.CalendarToday,
                        accentColor = Color(0xFFFB7185),
                        bgColor = Color(0xFFE11D48).copy(alpha = 0.16f),
                        borderColor = Color(0xFFFB7185).copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )

                    // Next Due Date
                    CompactBackTile(
                        title = "PAYMENT DUE",
                        value = dueDateStr,
                        subtext = dueSubText,
                        icon = if (isCardOverdue) Icons.Default.Warning else Icons.Default.Schedule,
                        accentColor = if (isCardOverdue) Color(0xFFFB7185) else Color(0xFFFDBA74),
                        bgColor = if (isCardOverdue) Color(0xFFE11D48).copy(alpha = 0.16f) else Color(0xFFEA580C).copy(alpha = 0.16f),
                        borderColor = if (isCardOverdue) Color(0xFFFB7185).copy(alpha = 0.40f) else Color(0xFFF97316).copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )

                    // Interest-Free Period
                    CompactBackTile(
                        title = "GRACE PERIOD",
                        value = if (interestFreeDays <= 0) "0 Days" else "$interestFreeDays Days",
                        subtext = "Interest-Free",
                        icon = Icons.Default.Schedule,
                        accentColor = Color(0xFFA7F3D0),
                        bgColor = Color(0xFF059669).copy(alpha = 0.16f),
                        borderColor = Color(0xFF34D399).copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )
                }

                // ROW 3: Credit Limits & Utilization Section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.75f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Total Limit
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "TOTAL LIMIT",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = totalLimitText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // Utilized Amount & %
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "UTILIZED",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = utilisedText,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    val healthColor = when {
                                        utilPercent > 70f -> Color(0xFFEF4444)
                                        utilPercent > 30f -> Color(0xFFF59E0B)
                                        else -> Color(0xFF10B981)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = healthColor.copy(alpha = 0.20f)
                                    ) {
                                        Text(
                                            text = "${"%.1f".format(utilPercent)}%",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = healthColor,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            // Available Limit
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "AVAILABLE",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = availableText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF34D399)
                                )
                            }
                        }

                        // Progress Bar with dynamic health color
                        val progressColor = when {
                            utilPercent > 70f -> Color(0xFFEF4444)
                            utilPercent > 30f -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = (utilPercent / 100f).coerceIn(0.01f, 1f))
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(progressColor)
                            )
                        }

                        // Subtitle status row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val statusLabel = when {
                                utilPercent > 70f -> "High Utilization • Consider paying before statement"
                                utilPercent > 30f -> "Moderate Utilization • Keep below 30% for credit score"
                                else -> "Optimal Credit Utilization (<30%)"
                            }
                            val last4 = card.lastFourDigits?.takeIf { it.isNotBlank() } ?: "••••"
                            Text(
                                text = statusLabel,
                                fontSize = 7.5.sp,
                                color = Color.White.copy(alpha = 0.70f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "•••• $last4",
                                fontSize = 8.sp,
                                color = Color.White.copy(alpha = 0.50f),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactBackTile(
    title: String,
    value: String,
    subtext: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = accentColor.copy(alpha = 0.25f),
                    modifier = Modifier.size(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtext,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// HOLOGRAPHIC OVERLAY & SOPHISTICATED AMBIENT LIGHT SHEEN
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun HolographicOverlay(isMetal: Boolean) {
    // Minimalistic, sophisticated ambient sheen that enhances the card's native background color
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = if (isMetal) 0.15f else 0.08f),
                        0.35f to Color.Transparent,
                        0.65f to Color.White.copy(alpha = if (isMetal) 0.06f else 0.03f),
                        1.00f to Color.Transparent
                    )
                )
            )
    )
}

// ─────────────────────────────────────────────────────────────────
// EMV CHIP — Realistic Golden Chip
// ─────────────────────────────────────────────────────────────────

@Composable
fun EmvChip(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.size(width = 38.dp, height = 27.dp)
    ) {
        val w = size.width
        val h = size.height
        val cornerR = 5.5.dp.toPx()

        val chipGradient = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFF2B2),
                Color(0xFFE5A93C),
                Color(0xFFFACC15),
                Color(0xFFB45309),
                Color(0xFFD97706)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        // Outer chip body
        drawRoundRect(
            brush = chipGradient,
            cornerRadius = CornerRadius(cornerR),
            size = Size(w, h)
        )

        // Outer border
        drawRoundRect(
            color = Color(0xFF78350F).copy(alpha = 0.85f),
            cornerRadius = CornerRadius(cornerR),
            size = Size(w, h),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Inner core
        val padMarginH = w * 0.14f
        val padMarginV = h * 0.16f
        drawRoundRect(
            color = Color(0xFF92400E).copy(alpha = 0.65f),
            topLeft = Offset(padMarginH, padMarginV),
            size = Size(w - 2 * padMarginH, h - 2 * padMarginV),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Circuit divider lines
        drawLine(
            color = Color(0xFF78350F).copy(alpha = 0.65f),
            start = Offset(w / 2f, padMarginV),
            end = Offset(w / 2f, h - padMarginV),
            strokeWidth = 0.7.dp.toPx()
        )

        drawLine(
            color = Color(0xFF78350F).copy(alpha = 0.65f),
            start = Offset(padMarginH, h / 2f),
            end = Offset(w - padMarginH, h / 2f),
            strokeWidth = 0.7.dp.toPx()
        )

        drawLine(
            color = Color(0xFF78350F).copy(alpha = 0.50f),
            start = Offset(padMarginH, h * 0.32f),
            end = Offset(w * 0.35f, h * 0.32f),
            strokeWidth = 0.6.dp.toPx()
        )

        drawLine(
            color = Color(0xFF78350F).copy(alpha = 0.50f),
            start = Offset(w * 0.65f, h * 0.68f),
            end = Offset(w - padMarginH, h * 0.68f),
            strokeWidth = 0.6.dp.toPx()
        )
    }
}

// ─────────────────────────────────────────────────────────────────
// NETWORK LOGO RESOLUTION & RENDERING
// ─────────────────────────────────────────────────────────────────

fun resolveEffectiveNetwork(card: CreditCard, variantOverride: CardNetwork? = null): CardNetwork {
    val nameText = "${card.nickname} ${card.cardType}".lowercase()
    if (nameText.contains("rupay")) return CardNetwork.RUPAY
    if (nameText.contains("mastercard") || nameText.contains("master card")) return CardNetwork.MASTERCARD
    if (nameText.contains("visa")) return CardNetwork.VISA
    if (nameText.contains("amex") || nameText.contains("american express")) return CardNetwork.AMEX
    if (nameText.contains("diners")) return CardNetwork.DINERS
    if (nameText.contains("discover")) return CardNetwork.DISCOVER

    if (card.network != CardNetwork.OTHER && card.network != CardNetwork.VISA) {
        return card.network
    }

    if (variantOverride != null) return variantOverride

    val bankText = card.bankName.lowercase()
    if (bankText.contains("rupay")) return CardNetwork.RUPAY
    if (bankText.contains("amex") || bankText.contains("american express")) return CardNetwork.AMEX
    if (bankText.contains("diners")) return CardNetwork.DINERS

    if (card.network != CardNetwork.OTHER) return card.network

    return CardNetwork.VISA
}

@Composable
fun CardNetworkLogo(
    network: CardNetwork,
    modifier: Modifier = Modifier,
    useBadge: Boolean = true
) {
    OfficialCardNetworkLogo(
        network = network,
        modifier = modifier,
        useBadge = useBadge
    )
}

@Composable
fun RawCardNetworkLogo(
    network: CardNetwork,
    modifier: Modifier = Modifier
) {
    OfficialCardNetworkLogo(
        network = network,
        modifier = modifier,
        useBadge = false
    )
}

