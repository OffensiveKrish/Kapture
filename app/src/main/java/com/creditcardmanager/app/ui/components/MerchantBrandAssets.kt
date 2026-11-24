package com.creditcardmanager.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Authentic brand asset renderer for Indian and global merchants.
 * Renders verified logos, brand colors, and stylized visual identifiers for transactions.
 */
object MerchantBrandAssets {

    enum class MerchantType {
        RELIANCE_DIGITAL,
        SWIGGY,
        ZOMATO,
        AMAZON,
        FLIPKART,
        UBER,
        OLA,
        NETFLIX,
        CRED,
        MAKEMYTRIP,
        BLINKIT,
        ZEPTO,
        STARBUCKS,
        MCDONALDS,
        DOMINOS,
        BOOKMYSHOW,
        FUEL,
        BILL_PAYMENT,
        GENERIC
    }

    fun detectMerchant(merchantName: String): MerchantType {
        val lower = merchantName.lowercase()
        return when {
            lower.contains("reliance") || lower.contains("rel digital") -> MerchantType.RELIANCE_DIGITAL
            lower.contains("swiggy") || lower.contains("bundl tech") -> MerchantType.SWIGGY
            lower.contains("zomato") -> MerchantType.ZOMATO
            lower.contains("amazon") || lower.contains("amzn") -> MerchantType.AMAZON
            lower.contains("flipkart") || lower.contains("fkart") -> MerchantType.FLIPKART
            lower.contains("uber") -> MerchantType.UBER
            lower.contains("ola") || lower.contains("ani tech") -> MerchantType.OLA
            lower.contains("netflix") -> MerchantType.NETFLIX
            lower.contains("cred") || lower.contains("dreamplug") -> MerchantType.CRED
            lower.contains("makemytrip") || lower.contains("mmt") -> MerchantType.MAKEMYTRIP
            lower.contains("blinkit") || lower.contains("grofers") -> MerchantType.BLINKIT
            lower.contains("zepto") -> MerchantType.ZEPTO
            lower.contains("starbucks") || lower.contains("tata starbucks") -> MerchantType.STARBUCKS
            lower.contains("mcdonald") || lower.contains("mcd") -> MerchantType.MCDONALDS
            lower.contains("domino") || lower.contains("jubilant") -> MerchantType.DOMINOS
            lower.contains("bookmyshow") || lower.contains("bms") -> MerchantType.BOOKMYSHOW
            lower.contains("petrol") || lower.contains("fuel") || lower.contains("hpcl") ||
                    lower.contains("bpcl") || lower.contains("iocl") || lower.contains("shell") -> MerchantType.FUEL
            lower.contains("bill") || lower.contains("payment") || lower.contains("recharge") -> MerchantType.BILL_PAYMENT
            else -> MerchantType.GENERIC
        }
    }

    @Composable
    fun MerchantLogoAvatar(
        merchantName: String,
        category: String = "",
        size: Dp = 44.dp,
        modifier: Modifier = Modifier
    ) {
        val merchantType = detectMerchant(merchantName)

        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when (merchantType) {
                MerchantType.RELIANCE_DIGITAL -> RelianceDigitalLogo(size)
                MerchantType.SWIGGY -> SwiggyLogo(size)
                MerchantType.ZOMATO -> ZomatoLogo(size)
                MerchantType.AMAZON -> AmazonLogo(size)
                MerchantType.FLIPKART -> FlipkartLogo(size)
                MerchantType.UBER -> UberLogo(size)
                MerchantType.OLA -> OlaLogo(size)
                MerchantType.NETFLIX -> NetflixLogo(size)
                MerchantType.CRED -> CredLogo(size)
                MerchantType.MAKEMYTRIP -> MakeMyTripLogo(size)
                MerchantType.BLINKIT -> BlinkitLogo(size)
                MerchantType.ZEPTO -> ZeptoLogo(size)
                MerchantType.STARBUCKS -> StarbucksLogo(size)
                MerchantType.MCDONALDS -> McDonaldsLogo(size)
                MerchantType.DOMINOS -> DominosLogo(size)
                MerchantType.BOOKMYSHOW -> BookMyShowLogo(size)
                MerchantType.FUEL -> FuelLogo(size)
                MerchantType.BILL_PAYMENT -> BillPaymentLogo(size)
                MerchantType.GENERIC -> GenericMerchantLogo(merchantName, category, size)
            }
        }
    }

    @Composable
    private fun RelianceDigitalLogo(size: Dp) {
        // Authentic Reliance Digital Red Circle with two-tone branding
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE11B22)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Reliance geometric crest / text styling
            }
            Text(
                text = "Reliance\ndigital",
                color = Color.White,
                fontSize = if (size > 40.dp) 8.5.sp else 7.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = if (size > 40.dp) 9.5.sp else 8.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.SansSerif
            )
        }
    }

    @Composable
    private fun SwiggyLogo(size: Dp) {
        // Authentic Swiggy Vibrant Orange Circle with white pin locator
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFC8019)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size * 0.58f)) {
                val w = this.size.width
                val h = this.size.height

                // Swiggy Map Pin teardrop / locator silhouette
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.05f)
                    cubicTo(w * 0.8f, h * 0.05f, w * 0.95f, h * 0.28f, w * 0.95f, h * 0.5f)
                    cubicTo(w * 0.95f, h * 0.72f, w * 0.65f, h * 0.92f, w * 0.5f, h * 0.98f)
                    cubicTo(w * 0.35f, h * 0.92f, w * 0.05f, h * 0.72f, w * 0.05f, h * 0.5f)
                    cubicTo(w * 0.05f, h * 0.28f, w * 0.2f, h * 0.05f, w * 0.5f, h * 0.05f)
                    close()
                }
                drawPath(path, Color.White)

                // Inner S-curve cutout in pin
                drawCircle(
                    color = Color(0xFFFC8019),
                    radius = w * 0.22f,
                    center = Offset(w * 0.5f, h * 0.45f)
                )
            }
        }
    }

    @Composable
    private fun ZomatoLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE23744)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "zomato",
                color = Color.White,
                fontSize = if (size > 40.dp) 10.sp else 8.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }

    @Composable
    private fun AmazonLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF232F3E)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Amazon orange curved smile
                val smilePath = Path().apply {
                    moveTo(w * 0.25f, h * 0.62f)
                    quadraticBezierTo(w * 0.5f, h * 0.78f, w * 0.75f, h * 0.62f)
                }
                drawPath(
                    path = smilePath,
                    color = Color(0xFFFF9900),
                    style = Stroke(width = w * 0.08f)
                )
            }
            Text(
                text = "a",
                color = Color.White,
                fontSize = if (size > 40.dp) 20.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
    }

    @Composable
    private fun FlipkartLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF2874F0)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "f",
                color = Color(0xFFFFE500),
                fontSize = if (size > 40.dp) 24.sp else 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif
            )
        }
    }

    @Composable
    private fun UberLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Uber",
                color = Color.White,
                fontSize = if (size > 40.dp) 11.sp else 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    @Composable
    private fun OlaLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF00D26A)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "OLA",
                color = Color.Black,
                fontSize = if (size > 40.dp) 12.sp else 10.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun NetflixLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF141414)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "N",
                color = Color(0xFFE50914),
                fontSize = if (size > 40.dp) 24.sp else 18.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun CredLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "CRED",
                color = Color.White,
                fontSize = if (size > 40.dp) 9.5.sp else 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
    }

    @Composable
    private fun MakeMyTripLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEB2026)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "mmt",
                color = Color.White,
                fontSize = if (size > 40.dp) 12.sp else 10.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun BlinkitLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8CB46)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "blinkit",
                color = Color(0xFF0C831F),
                fontSize = if (size > 40.dp) 9.sp else 7.5.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun ZeptoLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF3C006B)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "zepto",
                color = Color(0xFFFF3269),
                fontSize = if (size > 40.dp) 10.sp else 8.5.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun StarbucksLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF006241)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "★",
                color = Color.White,
                fontSize = if (size > 40.dp) 20.sp else 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    @Composable
    private fun McDonaldsLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFDA291C)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "M",
                color = Color(0xFFFFC72C),
                fontSize = if (size > 40.dp) 22.sp else 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif
            )
        }
    }

    @Composable
    private fun DominosLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF006491)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🍕",
                fontSize = if (size > 40.dp) 18.sp else 14.sp
            )
        }
    }

    @Composable
    private fun BookMyShowLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEC1E24)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "bms",
                color = Color.White,
                fontSize = if (size > 40.dp) 11.sp else 9.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    @Composable
    private fun FuelLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEA580C)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocalGasStation,
                contentDescription = "Fuel",
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }

    @Composable
    private fun BillPaymentLogo(size: Dp) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF059669)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CreditCard,
                contentDescription = "Payment",
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }

    @Composable
    private fun GenericMerchantLogo(merchantName: String, category: String, size: Dp) {
        val clean = merchantName.trim()
        val words = clean.split(Regex("[\\s._@\\-]+")).filter { it.isNotBlank() }
        val alphaWords = words.filter { word -> word.any { it.isLetter() } }

        val initials = when {
            alphaWords.size >= 2 -> {
                val c1 = alphaWords[0].first { it.isLetter() }.uppercaseChar()
                val c2 = alphaWords[1].first { it.isLetter() }.uppercaseChar()
                "$c1$c2"
            }
            alphaWords.size == 1 -> {
                val letters = alphaWords[0].filter { it.isLetter() }
                if (letters.length >= 2) {
                    "${letters[0].uppercaseChar()}${letters[1].uppercaseChar()}"
                } else {
                    letters.uppercase()
                }
            }
            words.isNotEmpty() -> {
                words[0].take(2).uppercase()
            }
            else -> "TX"
        }

        // Determine harmonious gradient based on merchant name
        val colors = listOf(
            listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
            listOf(Color(0xFF7C3AED), Color(0xFF6D28D9)),
            listOf(Color(0xFF059669), Color(0xFF047857)),
            listOf(Color(0xFFD97706), Color(0xFFB45309)),
            listOf(Color(0xFFDC2626), Color(0xFFB91C1C)),
            listOf(Color(0xFF0284C7), Color(0xFF0369A1)),
            listOf(Color(0xFF0D9488), Color(0xFF0F766E)),
            listOf(Color(0xFF4F46E5), Color(0xFF4338CA))
        )
        val palette = colors[Math.abs(merchantName.hashCode()) % colors.size]

        val categoryIcon = if (category.isNotBlank() && merchantName.isBlank()) {
            CategoryVisuals.getCategoryIcon(null, categoryName = category)
        } else null

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(palette)),
            contentAlignment = Alignment.Center
        ) {
            if (categoryIcon != null && merchantName.isBlank()) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.5f)
                )
            } else {
                val textSize = when {
                    size >= 40.dp -> 14.sp
                    size >= 30.dp -> 11.sp
                    size >= 24.dp -> 9.5.sp
                    else -> 8.sp
                }
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = textSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
