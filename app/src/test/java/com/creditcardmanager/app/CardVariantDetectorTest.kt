package com.creditcardmanager.app

import com.creditcardmanager.app.domain.detection.CardVariantDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardVariantDetectorTest {

    @Test
    fun testDetectAmazonPayICICI() {
        val variant = CardVariantDetector.detectVariant(
            bankName = "ICICI Bank",
            nickname = "Amazon Pay",
            rawText = "Spent on ICICI Amazon Pay Credit Card"
        )
        assertNotNull("Should detect Amazon Pay variant", variant)
        assertEquals("icici_amazon_pay", variant!!.id)
        assertEquals("amazon pay", variant.badgeLabel)
        assertEquals("#FF9900", variant.accentColorHex)
        assertTrue(variant.isCashback)
    }

    @Test
    fun testDetectHdfcInfiniaMetal() {
        val variant = CardVariantDetector.detectVariant(
            bankName = "HDFC Bank",
            nickname = "Infinia Metal"
        )
        assertNotNull("Should detect Infinia Metal", variant)
        assertEquals("hdfc_infinia", variant!!.id)
        assertEquals("INFINIA METAL", variant.badgeLabel)
        assertTrue(variant.isMetal)
    }

    @Test
    fun testDetectHdfcMillennia() {
        val variant = CardVariantDetector.detectVariant(
            bankName = "HDFC Bank",
            nickname = "Millennia Cashback"
        )
        assertNotNull(variant)
        assertEquals("hdfc_millennia", variant!!.id)
        assertEquals("MILLENNIA", variant.badgeLabel)
    }

    @Test
    fun testDetectSbiCashbackAndSimplyClick() {
        val cbVariant = CardVariantDetector.detectVariant(
            bankName = "SBI Card",
            nickname = "Cashback Card"
        )
        assertNotNull(cbVariant)
        assertEquals("sbi_cashback", cbVariant!!.id)
        assertEquals("CASHBACK", cbVariant.badgeLabel)

        val scVariant = CardVariantDetector.detectVariant(
            bankName = "SBI Card",
            nickname = "SimplyCLICK"
        )
        assertNotNull(scVariant)
        assertEquals("sbi_simplyclick", scVariant!!.id)
        assertEquals("simplyCLICK", scVariant.badgeLabel)
    }

    @Test
    fun testDetectAxisMagnusAndFlipkart() {
        val magnus = CardVariantDetector.detectVariant(
            bankName = "Axis Bank",
            nickname = "Magnus"
        )
        assertNotNull(magnus)
        assertEquals("axis_magnus", magnus!!.id)
        assertTrue(magnus.isMetal)

        val flipkart = CardVariantDetector.detectVariant(
            bankName = "Axis Bank",
            nickname = "Flipkart Axis"
        )
        assertNotNull(flipkart)
        assertEquals("axis_flipkart", flipkart!!.id)
        assertEquals("FLIPKART", flipkart.badgeLabel)
    }

    @Test
    fun testDetectAmexPlatinum() {
        val amex = CardVariantDetector.detectVariant(
            bankName = "American Express",
            nickname = "Platinum Card"
        )
        assertNotNull(amex)
        assertEquals("amex_platinum", amex!!.id)
        assertTrue(amex.isMetal)
    }

    @Test
    fun testDetectOneCard() {
        val oneCard = CardVariantDetector.detectVariant(
            bankName = "OneCard",
            nickname = "Metal Card"
        )
        assertNotNull(oneCard)
        assertEquals("onecard_metal", oneCard!!.id)
        assertTrue(oneCard.isMetal)
    }

    @Test
    fun testDetectSliceRupayAndBandhanSpark() {
        val slice = CardVariantDetector.detectVariant(
            bankName = "Slice",
            nickname = "Slice RuPay Card"
        )
        assertNotNull(slice)
        assertEquals("slice_card_rupay", slice!!.id)
        assertEquals(com.creditcardmanager.app.domain.model.CardNetwork.RUPAY, slice.networkOverride)

        val bandhan = CardVariantDetector.detectVariant(
            bankName = "Bandhan Bank",
            nickname = "Spark Credit Card"
        )
        assertNotNull(bandhan)
        assertEquals("bandhan_spark", bandhan!!.id)
        assertEquals("SPARK", bandhan.badgeLabel)
    }

    @Test
    fun testDetectBobEternaAndIdfcWealth() {
        val bob = CardVariantDetector.detectVariant(
            bankName = "Bank of Baroda",
            nickname = "Eterna"
        )
        assertNotNull(bob)
        assertEquals("bob_eterna", bob!!.id)

        val idfc = CardVariantDetector.detectVariant(
            bankName = "IDFC FIRST Bank",
            nickname = "Wealth Credit Card"
        )
        assertNotNull(idfc)
        assertEquals("idfc_first_wealth", idfc!!.id)
    }
}
