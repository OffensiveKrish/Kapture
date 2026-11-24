package com.creditcardmanager.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPostOffice
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.FinancialCategory
import java.util.concurrent.ConcurrentHashMap

/**
 * Centralized registry and asset resolver for all 18 standard financial categories,
 * digital wallet providers, and financial institutions.
 */
object FinancialBrandAssets {

    private val upiBitmapCache = ConcurrentHashMap<String, Bitmap>()

    /**
     * Maps wallet/payment/fintech provider keywords to local assets in assets/upi/
     */
    private val UPI_PROVIDER_ASSET_MAP = mapOf(
        "paytm" to "upi/paytm.png",
        "phonepe" to "upi/phonepe.png",
        "amazon pay" to "upi/amazon-pay.png",
        "amazon" to "upi/amazon-pay.png",
        "google pay" to "upi/google-pay.png",
        "gpay" to "upi/google-pay.png",
        "mobikwik" to "upi/mobikwik.png",
        "cred" to "upi/cred.png",
        "groww" to "upi/groww.png",
        "bhim" to "upi/bhim.png",
        "slice" to "upi/slice.png",
        "jupiter" to "upi/jupiter.png",
        "fampay" to "upi/fampay.png",
        "kiwi" to "upi/kiwi.png",
        "navi" to "upi/navi.png",
        "tata neu" to "upi/tata-neu.png",
        "tata" to "upi/tata-neu.png",
        "bajaj finserv" to "upi/bajaj-finserv.png",
        "bajaj" to "upi/bajaj-finserv.png",
        "aditya birla" to "upi/aditya-birla-capital.png",
        "super money" to "upi/super-money.png",
        "samsung pay" to "upi/samsung-pay.png",
        "whatsapp" to "upi/whatsapp.png",
        "nsdl payments bank" to "upi/nsdl-payments-bank.png",
        "nsdl pb" to "upi/nsdl-payments-bank.png",
        "nsdl" to "upi/nsdl-payments-bank.png",
        "niyo global" to "upi/niyo-global.png",
        "niyo" to "upi/niyo-global.png",
        "omnicard" to "upi/omnicard.png",
        "dhani" to "upi/dhani.png",
        "shriram one" to "upi/shriram-one.png",
        "shriram" to "upi/shriram-one.png",
        "pop upi" to "upi/pop-upi.png",
        "timepay" to "upi/timepay.png",
        "digikhata" to "upi/digikhata.png"
    )

    /**
     * Resolves the distinct Material icon for each of the 18 financial categories.
     */
    fun getCategoryIcon(category: FinancialCategory): ImageVector = when (category) {
        FinancialCategory.CREDIT_CARD -> Icons.Default.CreditCard
        FinancialCategory.BANK_ACCOUNT -> Icons.Default.AccountBalance
        FinancialCategory.WALLET -> Icons.Default.AccountBalanceWallet
        FinancialCategory.FIXED_DEPOSIT -> Icons.Default.Savings
        FinancialCategory.RECURRING_DEPOSIT -> Icons.Default.DateRange
        FinancialCategory.PPF -> Icons.Default.Shield
        FinancialCategory.EPF -> Icons.Default.Work
        FinancialCategory.NPS -> Icons.Default.MilitaryTech
        FinancialCategory.GOVT_SCHEME -> Icons.Default.LocalPostOffice
        FinancialCategory.MUTUAL_FUND -> Icons.Default.PieChart
        FinancialCategory.STOCK_ETF -> Icons.Default.ShowChart
        FinancialCategory.GOLD -> Icons.Default.WorkspacePremium
        FinancialCategory.SILVER -> Icons.Default.Toll
        FinancialCategory.INSURANCE -> Icons.Default.HealthAndSafety
        FinancialCategory.LOAN -> Icons.Default.ReceiptLong
        FinancialCategory.PROPERTY -> Icons.Default.Home
        FinancialCategory.VEHICLE -> Icons.Default.DirectionsCar
        FinancialCategory.OTHER -> Icons.Default.Balance
    }

    /**
     * Resolves the signature color palette for each financial category.
     */
    fun getCategoryColor(category: FinancialCategory): Color = when (category) {
        FinancialCategory.CREDIT_CARD -> Color(0xFF2563EB)      // Electric Blue
        FinancialCategory.BANK_ACCOUNT -> Color(0xFF0284C7)     // Sky Blue
        FinancialCategory.WALLET -> Color(0xFF0D9488)           // Teal
        FinancialCategory.FIXED_DEPOSIT -> Color(0xFF10B981)    // Emerald Green
        FinancialCategory.RECURRING_DEPOSIT -> Color(0xFF059669)// Deep Emerald
        FinancialCategory.PPF -> Color(0xFF6366F1)              // Indigo
        FinancialCategory.EPF -> Color(0xFF4F46E5)              // Deep Violet
        FinancialCategory.NPS -> Color(0xFF7C3AED)              // Purple
        FinancialCategory.GOVT_SCHEME -> Color(0xFFEA580C)      // Warm Amber / Orange
        FinancialCategory.MUTUAL_FUND -> Color(0xFF10B981)      // Green Growth
        FinancialCategory.STOCK_ETF -> Color(0xFF06B6D4)        // Cyan Trend
        FinancialCategory.GOLD -> Color(0xFFF59E0B)             // Amber Gold
        FinancialCategory.SILVER -> Color(0xFF94A3B8)           // Slate Silver
        FinancialCategory.INSURANCE -> Color(0xFF3B82F6)        // Shield Blue
        FinancialCategory.LOAN -> Color(0xFFF43F5E)             // Rose Debt
        FinancialCategory.PROPERTY -> Color(0xFF8B5CF6)         // Purple Estate
        FinancialCategory.VEHICLE -> Color(0xFF0EA5E9)          // Sky Motor
        FinancialCategory.OTHER -> Color(0xFF64748B)            // Neutral Slate
    }

    /**
     * Resolves human-readable description / subtitle for each category.
     */
    fun getCategorySubtitle(category: FinancialCategory): String = when (category) {
        FinancialCategory.CREDIT_CARD -> "Plastic spending cards & dues"
        FinancialCategory.BANK_ACCOUNT -> "Savings & current checking accounts"
        FinancialCategory.WALLET -> "Paytm, PhonePe, Amazon Pay & cash balances"
        FinancialCategory.FIXED_DEPOSIT -> "Term deposits & fixed interest savings"
        FinancialCategory.RECURRING_DEPOSIT -> "Monthly installment recurring savings"
        FinancialCategory.PPF -> "Public Provident Fund 15-year tax-free scheme"
        FinancialCategory.EPF -> "Employees' Provident Fund & retirement savings"
        FinancialCategory.NPS -> "National Pension System PRAN retirement portfolio"
        FinancialCategory.GOVT_SCHEME -> "Post Office NSC, SCSS, KVP & Sukanya Samriddhi"
        FinancialCategory.MUTUAL_FUND -> "Equity, hybrid & debt mutual fund portfolios"
        FinancialCategory.STOCK_ETF -> "Demat holdings, direct stocks & index ETFs"
        FinancialCategory.GOLD -> "Sovereign Gold Bonds (SGB), Gold ETFs & bullion"
        FinancialCategory.SILVER -> "Silver ETFs & precious metal holdings"
        FinancialCategory.INSURANCE -> "Life, health & term insurance protection policies"
        FinancialCategory.LOAN -> "Home, personal, vehicle loans & active mortgages"
        FinancialCategory.PROPERTY -> "Residential, commercial & land real estate"
        FinancialCategory.VEHICLE -> "Automobiles, two-wheelers & vehicle equity"
        FinancialCategory.OTHER -> "Other personal assets & miscellaneous liabilities"
    }

    /**
     * Resolves provider asset path from assets/upi/ if applicable.
     */
    fun findUpiProviderAssetPath(providerName: String): String? {
        val lower = providerName.trim().lowercase()
        for ((key, path) in UPI_PROVIDER_ASSET_MAP) {
            if (lower.contains(key) || key.contains(lower)) {
                return path
            }
        }
        return null
    }

    fun findUpiProviderLogoPath(providerName: String): String? = findUpiProviderAssetPath(providerName)

    fun findInstitutionLogoPath(institutionName: String, category: FinancialCategory): String? {
        findUpiProviderAssetPath(institutionName)?.let { return it }
        val branding = BankBrandAssets.resolve(institutionName)
        val slug = BankBrandAssets.getAssetSlug(branding.logoType)
        if (slug != null) {
            return if (slug.contains("/")) "$slug.png" else "banks/$slug.png"
        }
        return null
    }

    /**
     * Loads a bitmap from assets with in-memory caching.
     */
    fun loadAssetBitmap(context: Context, assetPath: String): Bitmap? {
        upiBitmapCache[assetPath]?.let { return it }
        return try {
            context.assets.open(assetPath).use { input ->
                BitmapFactory.decodeStream(input)?.also { bmp ->
                    upiBitmapCache[assetPath] = bmp
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Standardized Category Icon Badge for any of the 18 financial categories.
     */
    @Composable
    fun FinancialCategoryBadge(
        category: FinancialCategory,
        size: Dp = 42.dp,
        modifier: Modifier = Modifier
    ) {
        val icon = getCategoryIcon(category)
        val color = getCategoryColor(category)

        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.displayName,
                tint = color,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }

    /**
     * Renders the authentic institution or provider logo:
     * 1. Checks assets/upi/ for wallet/fintech provider logos (Paytm, PhonePe, Amazon Pay, Groww, etc.)
     * 2. Checks assets/banks/ for official bank logos (SBI, HDFC, ICICI, Axis, etc.)
     * 3. Falls back safely to a clean, neutral monogram badge. Never shows mismatched logos!
     */
    @Composable
    fun FinancialInstitutionLogo(
        institutionName: String,
        category: FinancialCategory,
        size: Dp = 40.dp,
        modifier: Modifier = Modifier
    ) {
        val context = LocalContext.current
        val trimmed = institutionName.trim()

        // 1. Check UPI / Wallet / Fintech assets
        val upiAssetPath = remember(trimmed) { findUpiProviderAssetPath(trimmed) }
        val upiBitmap = remember(upiAssetPath) {
            if (upiAssetPath != null) loadAssetBitmap(context, upiAssetPath) else null
        }

        if (upiBitmap != null) {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(size * 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = upiBitmap.asImageBitmap(),
                    contentDescription = trimmed,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            return
        }

        // 2. Check Official Bank Assets
        val branding = remember(trimmed) { BankBrandAssets.resolve(trimmed) }
        val slug = BankBrandAssets.getAssetSlug(branding.logoType)
        if (slug != null) {
            OfficialBankLogo(
                bankName = trimmed,
                modifier = modifier.size(size),
                useContainer = false
            )
            return
        }

        // 3. Clean neutral fallback badge with initials and category color
        val catColor = getCategoryColor(category)
        val initials = remember(trimmed) {
            val parts = trimmed.split(" ").filter { it.isNotBlank() }
            when {
                parts.size >= 2 -> "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
                parts.isNotEmpty() -> parts[0].take(2).uppercase()
                else -> category.displayName.take(2).uppercase()
            }
        }

        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(catColor.copy(alpha = 0.12f))
                .border(1.dp, catColor.copy(alpha = 0.25f), RoundedCornerShape(size * 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                fontSize = (size.value * 0.35f).sp,
                fontWeight = FontWeight.Bold,
                color = catColor
            )
        }
    }
}
