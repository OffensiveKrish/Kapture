package com.creditcardmanager.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.model.CardNetwork
import java.util.concurrent.ConcurrentHashMap

/**
 * Centralized, authoritative registry and resolver for Payment Card Networks.
 * Loads verified official local PNG logos from 'assets/cards/<slug>.png'.
 */
object CardNetworkBrandAssets {

    data class SupportedNetwork(
        val network: CardNetwork,
        val displayName: String,
        val assetPath: String,
        val secondaryKeywords: List<String> = emptyList()
    )

    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()

    /**
     * Complete list of payment networks supported by available local assets in assets/cards.
     */
    val SUPPORTED_NETWORKS: List<SupportedNetwork> = listOf(
        SupportedNetwork(
            network = CardNetwork.VISA,
            displayName = "Visa",
            assetPath = "cards/visa.png",
            secondaryKeywords = listOf("visa", "signature", "infinite", "platinum")
        ),
        SupportedNetwork(
            network = CardNetwork.MASTERCARD,
            displayName = "Mastercard",
            assetPath = "cards/mastercard.png",
            secondaryKeywords = listOf("mastercard", "master card", "world", "world elite")
        ),
        SupportedNetwork(
            network = CardNetwork.RUPAY,
            displayName = "RuPay",
            assetPath = "cards/rupay.png",
            secondaryKeywords = listOf("rupay", "npci", "select", "platinum")
        ),
        SupportedNetwork(
            network = CardNetwork.AMEX,
            displayName = "American Express",
            assetPath = "cards/american-express.png",
            secondaryKeywords = listOf("amex", "american express", "centurion")
        ),
        SupportedNetwork(
            network = CardNetwork.DINERS,
            displayName = "Diners Club",
            assetPath = "cards/diners.png",
            secondaryKeywords = listOf("diners", "diners club", "black", "privilege")
        ),
        SupportedNetwork(
            network = CardNetwork.DISCOVER,
            displayName = "Discover",
            assetPath = "cards/discover.png",
            secondaryKeywords = listOf("discover", "dfs")
        )
    )

    /**
     * Resolves the asset path under assets/ for the specified network.
     */
    fun getAssetPath(network: CardNetwork): String? {
        return when (network) {
            CardNetwork.VISA -> "cards/visa.png"
            CardNetwork.MASTERCARD -> "cards/mastercard.png"
            CardNetwork.RUPAY -> "cards/rupay.png"
            CardNetwork.AMEX -> "cards/american-express.png"
            CardNetwork.DINERS -> "cards/diners.png"
            CardNetwork.DISCOVER -> "cards/discover.png"
            CardNetwork.OTHER -> null
        }
    }

    /**
     * Loads a decoded bitmap from the assets folder with thread-safe caching.
     */
    fun loadNetworkBitmap(context: Context, network: CardNetwork): Bitmap? {
        val path = getAssetPath(network) ?: return null
        return bitmapCache.getOrPut(path) {
            runCatching {
                context.assets.open(path).use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull() ?: return null
        }
    }
}

/**
 * Reusable official card network logo component.
 * Loads official PNG from assets/cards/<name>.png with vector / monogram fallback.
 */
@Composable
fun OfficialCardNetworkLogo(
    network: CardNetwork,
    modifier: Modifier = Modifier,
    useBadge: Boolean = true
) {
    val context = LocalContext.current
    val bitmap = remember(network) {
        CardNetworkBrandAssets.loadNetworkBitmap(context, network)
    }

    val content: @Composable (Modifier) -> Unit = { markMod ->
        if (bitmap != null) {
            Image(
                painter = BitmapPainter(bitmap.asImageBitmap()),
                contentDescription = network.displayName,
                modifier = markMod,
                contentScale = ContentScale.Fit
            )
        } else {
            // Fallback to XML vector drawable or text badge
            val fallbackRes = when (network) {
                CardNetwork.VISA -> R.drawable.ic_network_visa
                CardNetwork.MASTERCARD -> R.drawable.ic_network_mastercard
                CardNetwork.RUPAY -> R.drawable.ic_network_rupay
                CardNetwork.AMEX -> R.drawable.ic_network_amex
                CardNetwork.DINERS -> R.drawable.ic_network_diners
                CardNetwork.DISCOVER -> R.drawable.ic_network_discover
                CardNetwork.OTHER -> null
            }
            if (fallbackRes != null) {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = network.displayName,
                    modifier = markMod,
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = markMod.background(Color(0xFFE2E8F0), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = network.displayName.take(3).uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                }
            }
        }
    }

    if (useBadge) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.White,
            border = BorderStroke(0.7.dp, Color(0xFFE2E8F0)),
            shadowElevation = 0.5.dp,
            modifier = modifier
                .defaultMinSize(minWidth = 38.dp, minHeight = 22.dp)
                .wrapContentWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .wrapContentSize()
                    .padding(horizontal = 5.dp, vertical = 2.5.dp)
            ) {
                content(Modifier.sizeIn(maxWidth = 44.dp, maxHeight = 22.dp))
            }
        }
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 20.dp, minHeight = 14.dp)
                .wrapContentSize(),
            contentAlignment = Alignment.Center
        ) {
            content(Modifier.sizeIn(maxWidth = 36.dp, maxHeight = 20.dp))
        }
    }
}
