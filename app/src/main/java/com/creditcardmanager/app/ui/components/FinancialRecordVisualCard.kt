package com.creditcardmanager.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import java.util.Locale

/**
 * Authentic visual representation of any Financial Account (Bank Account, Digital Wallet,
 * Term Deposit, Investment, Gold, or Asset) styled in a sleek, distinct passbook/account ledger
 * form factor (2.05:1 aspect ratio), deliberately differentiated from credit cards (1.586:1)
 * without EMV chip or contactless waves.
 *
 * Uses a uniform, high-contrast midnight slate card container so all bank and financial logos
 * (Red India Post, Purple Slice, Orange AU/BoB, Blue HDFC/SBI) pop with 100% clarity and never blend in.
 */
const val ACCOUNT_CARD_ASPECT_RATIO = 2.05f

@Composable
fun FinancialRecordVisualCard(
    record: FinancialRecord,
    holderName: String? = null,
    currencySymbol: String = "₹",
    currencyCode: String = "INR",
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val view = LocalView.current

    val resolvedHolderName = remember(holderName) {
        val raw = holderName?.trim()?.takeIf { it.isNotBlank() } ?: "PRIMARY ACCOUNT"
        try {
            java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
                .replace("\\p{M}".toRegex(), "")
                .uppercase()
        } catch (_: Exception) {
            raw.uppercase()
        }
    }

    // Resolve signature high-contrast gradient
    val gradientBrush = remember(record.category, record.institutionOrIssuer) {
        resolveFinancialRecordGradient(record.category, record.institutionOrIssuer)
    }

    val categoryBadgeText = remember(record.category) {
        when (record.category) {
            FinancialCategory.BANK_ACCOUNT -> "SAVINGS • UPI"
            FinancialCategory.WALLET -> "DIGITAL WALLET"
            FinancialCategory.FIXED_DEPOSIT -> "TERM DEPOSIT"
            FinancialCategory.RECURRING_DEPOSIT -> "RECURRING DEPOSIT"
            FinancialCategory.PPF -> "PPF SCHEME"
            FinancialCategory.EPF -> "EPF RETIREMENT"
            FinancialCategory.NPS -> "NPS PENSION"
            FinancialCategory.GOVT_SCHEME -> "GOVT SCHEME"
            FinancialCategory.MUTUAL_FUND -> "MUTUAL FUND"
            FinancialCategory.STOCK_ETF -> "EQUITY • DEMAT"
            FinancialCategory.GOLD -> "GOLD PORTFOLIO"
            FinancialCategory.SILVER -> "SILVER HOLDING"
            FinancialCategory.INSURANCE -> "INSURANCE POLICY"
            FinancialCategory.LOAN -> "ACTIVE LOAN"
            FinancialCategory.PROPERTY -> "REAL ESTATE"
            FinancialCategory.VEHICLE -> "VEHICLE ASSET"
            FinancialCategory.OTHER -> "FINANCIAL ASSET"
            FinancialCategory.CREDIT_CARD -> "CREDIT CARD"
        }
    }

    // Extract 4-digit suffix
    val accountSuffix = remember(record.accountNumberMasked) {
        val digits = record.accountNumberMasked?.filter { it.isDigit() } ?: ""
        if (digits.length >= 4) digits.takeLast(4) else digits.ifBlank { "••••" }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ACCOUNT_CARD_ASPECT_RATIO)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.18f)
                    )
                )
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = onClick != null) {
                    AppHapticFeedback.performClick(view)
                    onClick?.invoke()
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradientBrush)
            ) {
                // Subtle depth overlay
                HolographicOverlay(isMetal = false)

                // Foreground Content Layout (Passbook / Account Ledger Format)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // ROW 1: Institution Logo & Name | Category Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Logo & Institution Names
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(34.dp)
                            ) {
                                FinancialBrandAssets.FinancialInstitutionLogo(
                                    institutionName = record.institutionOrIssuer,
                                    category = record.category,
                                    size = 32.dp
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = record.institutionOrIssuer.ifBlank { "FINANCIAL ACCOUNT" }.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = record.accountName.ifBlank { record.category.displayName }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Right: Category Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = categoryBadgeText,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // ROW 2: Account Number (Left) + Available Balance (Right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Account Number / Identifier
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when (record.category) {
                                    FinancialCategory.BANK_ACCOUNT -> "ACCOUNT NUMBER"
                                    FinancialCategory.WALLET -> "WALLET IDENTIFIER"
                                    FinancialCategory.FIXED_DEPOSIT, FinancialCategory.RECURRING_DEPOSIT -> "DEPOSIT / FOLIO NO."
                                    FinancialCategory.PPF, FinancialCategory.EPF, FinancialCategory.NPS, FinancialCategory.GOVT_SCHEME -> "SCHEME / PRAN NO."
                                    FinancialCategory.MUTUAL_FUND, FinancialCategory.STOCK_ETF -> "DEMAT / FOLIO NO."
                                    FinancialCategory.LOAN -> "LOAN ACCOUNT NO."
                                    else -> "ACCOUNT NUMBER"
                                },
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.65f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "A/C •••• $accountSuffix",
                                fontSize = 14.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.95f),
                                letterSpacing = 1.5.sp
                            )
                        }

                        // Right: Balance & Valuation
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when (record.category) {
                                    FinancialCategory.LOAN -> "OUTSTANDING DUE"
                                    FinancialCategory.MUTUAL_FUND, FinancialCategory.STOCK_ETF,
                                    FinancialCategory.GOLD, FinancialCategory.SILVER -> "PORTFOLIO VALUE"
                                    FinancialCategory.FIXED_DEPOSIT, FinancialCategory.RECURRING_DEPOSIT,
                                    FinancialCategory.PPF, FinancialCategory.EPF, FinancialCategory.NPS,
                                    FinancialCategory.GOVT_SCHEME -> "DEPOSIT BALANCE"
                                    else -> "AVAILABLE BALANCE"
                                },
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.65f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = CurrencyFormatter.format(
                                    record.displayBalanceMinor,
                                    currencySymbol = currencySymbol,
                                    currencyCode = currencyCode
                                ),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }

                    // ROW 3: Account Holder (Left) & Context Status / Returns Badge (Right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "ACCOUNT HOLDER",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.60f),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = resolvedHolderName,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Bottom-Right Feature Chip (Returns % / Interest Rate / Status)
                        val returnPct = record.returnsPercentage
                        val interestRate = record.interestRateOrApr
                        when {
                            returnPct != null && returnPct != 0.0 -> {
                                val isPositive = returnPct > 0.0
                                val sign = if (isPositive) "+" else ""
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isPositive) Color(0xFF065F46) else Color(0xFF7F1D1D),
                                    border = BorderStroke(0.5.dp, if (isPositive) Color(0xFF10B981) else Color(0xFFEF4444))
                                ) {
                                    Text(
                                        text = "$sign${String.format(Locale.getDefault(), "%.1f", returnPct)}% Returns",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                    )
                                }
                            }
                            interestRate != null && interestRate > 0.0 -> {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = "${String.format(Locale.getDefault(), "%.2f", interestRate)}% p.a.",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                    )
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.20f))
                                ) {
                                    Text(
                                        text = if (record.isLiquid) "LIQUID ASSET" else "SECURE ASSET",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.90f),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Resolves signature high-contrast gradient brush for financial records.
 * All Bank Accounts use an identical, unified midnight obsidian palette so that
 * any bank's authentic logo colors (Red India Post, Purple Slice, Orange AU/BoB, Blue HDFC/SBI)
 * stand out with 100% clarity and never blend into the card face.
 */
private fun resolveFinancialRecordGradient(category: FinancialCategory, institution: String): Brush {
    // 1. Bank Accounts (Uniform luxury midnight obsidian palette - never clashes with bank logo colors)
    if (category == FinancialCategory.BANK_ACCOUNT) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF141926), // Top-left deep midnight slate
                Color(0xFF1C2436), // Elegant dark indigo-slate mid-tone
                Color(0xFF0F121C)  // Pure deep obsidian base
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    // 2. Wallets (Deep obsidian with subtle cyan tint)
    if (category == FinancialCategory.WALLET) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF112028),
                Color(0xFF182D38),
                Color(0xFF0C161C)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    // 3. Fixed Deposits & Government Schemes (Deep obsidian pine)
    if (category in listOf(FinancialCategory.FIXED_DEPOSIT, FinancialCategory.RECURRING_DEPOSIT,
            FinancialCategory.PPF, FinancialCategory.EPF, FinancialCategory.NPS, FinancialCategory.GOVT_SCHEME)) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF11231E),
                Color(0xFF18322B),
                Color(0xFF0C1814)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    // 4. Investments & Demat / Gold (Deep obsidian violet)
    if (category in listOf(FinancialCategory.MUTUAL_FUND, FinancialCategory.STOCK_ETF, FinancialCategory.GOLD, FinancialCategory.SILVER)) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF18182E),
                Color(0xFF22223F),
                Color(0xFF10101F)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    // 5. Loans & Liabilities (Deep obsidian wine)
    if (category == FinancialCategory.LOAN) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF28141C),
                Color(0xFF381B27),
                Color(0xFF1A0C12)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    // 6. Insurance & Other Assets (Deep obsidian navy)
    if (category == FinancialCategory.INSURANCE) {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF141B2B),
                Color(0xFF1B253C),
                Color(0xFF0E131E)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f, 550f)
        )
    }

    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF161C26),
            Color(0xFF202735),
            Color(0xFF10141C)
        ),
        start = androidx.compose.ui.geometry.Offset(0f, 0f),
        end = androidx.compose.ui.geometry.Offset(1000f, 550f)
    )
}
