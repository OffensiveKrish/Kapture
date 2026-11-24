package com.creditcardmanager.app.domain.model

/**
 * Card variant metadata representing official card lines, brand colors,
 * metallic finishes, and authentic badges/logos.
 *
 * [networkOverride] — when non-null, overrides the card's stored [CardNetwork] for display.
 *   Use this for variants where the network is definitively known from the product name
 *   (e.g. Amazon Pay ICICI is always Visa, HDFC Infinia is always Visa).
 * [cardholderNameHint] — optional issuer display branding hint shown on the card face
 *   when no explicit cardholder name is stored.
 */
data class CardVariant(
    val id: String,
    val bankName: String,
    val variantName: String,
    val badgeLabel: String,
    val primaryColorHex: String,
    val gradientHexList: List<String>,
    val accentColorHex: String,
    val badgeBgColorHex: String,
    val badgeTextColorHex: String,
    val isMetal: Boolean = false,
    val isCashback: Boolean = false,
    val keywords: List<String> = emptyList(),
    val networkOverride: CardNetwork? = null,
    val cardholderNameHint: String? = null
)
