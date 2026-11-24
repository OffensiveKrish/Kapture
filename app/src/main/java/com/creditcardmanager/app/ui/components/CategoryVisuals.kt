package com.creditcardmanager.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Authoritative, centralized visual registry for categories across the entire application.
 * Provides all industry-standard spend/expense category icons, curated palettes, and badges.
 */
object CategoryVisuals {

    data class IconOption(
        val key: String,
        val icon: ImageVector,
        val label: String
    )

    /**
     * Comprehensive industry-standard expense icons covering every banking / credit card category.
     */
    val SELECTABLE_ICONS = listOf(
        // ── 1. Food & Dining ──────────────────────────────────────────────────
        IconOption("Restaurant", Icons.Default.Restaurant, "Restaurant / Dining"),
        IconOption("LocalCafe", Icons.Default.LocalCafe, "Cafe & Coffee"),
        IconOption("LocalBar", Icons.Default.LocalBar, "Bar & Drinks"),
        IconOption("Fastfood", Icons.Default.Fastfood, "Fast Food"),
        IconOption("LocalPizza", Icons.Default.LocalPizza, "Pizza"),
        IconOption("Cake", Icons.Default.Cake, "Bakery & Cake"),
        IconOption("Icecream", Icons.Default.Icecream, "Ice Cream & Sweets"),
        IconOption("RamenDining", Icons.Default.RamenDining, "Asian Dining"),

        // ── 2. Groceries & Daily Needs ─────────────────────────────────────────
        IconOption("ShoppingCart", Icons.Default.ShoppingCart, "Groceries & Supermarket"),
        IconOption("Storefront", Icons.Default.Storefront, "Stores & Marts"),
        IconOption("Eco", Icons.Default.Eco, "Veggies & Organic"),
        IconOption("WaterDrop", Icons.Default.WaterDrop, "Water & Beverages"),
        IconOption("Egg", Icons.Default.Egg, "Dairy & Breakfast"),

        // ── 3. Shopping & Lifestyle ───────────────────────────────────────────
        IconOption("ShoppingBag", Icons.Default.ShoppingBag, "Shopping"),
        IconOption("Checkroom", Icons.Default.Checkroom, "Clothing & Apparel"),
        IconOption("Diamond", Icons.Default.Diamond, "Jewelry & Luxury"),
        IconOption("Face", Icons.Default.Face, "Beauty & Cosmetics"),
        IconOption("Spa", Icons.Default.Spa, "Salon & Spa"),
        IconOption("CardGiftcard", Icons.Default.CardGiftcard, "Gifts & Occasions"),

        // ── 4. Electronics & Tech ─────────────────────────────────────────────
        IconOption("Devices", Icons.Default.Devices, "Electronics & Gadgets"),
        IconOption("PhoneAndroid", Icons.Default.PhoneAndroid, "Mobile & Accessories"),
        IconOption("Computer", Icons.Default.Computer, "Computers & Laptops"),
        IconOption("Headphones", Icons.Default.Headphones, "Audio & Headphones"),
        IconOption("CameraAlt", Icons.Default.CameraAlt, "Cameras & Photography"),

        // ── 5. Travel & Transportation ────────────────────────────────────────
        IconOption("LocalGasStation", Icons.Default.LocalGasStation, "Fuel & Petrol"),
        IconOption("EvStation", Icons.Default.EvStation, "EV Charging"),
        IconOption("Flight", Icons.Default.Flight, "Flights & Airlines"),
        IconOption("Hotel", Icons.Default.Hotel, "Hotels & Stays"),
        IconOption("DirectionsCar", Icons.Default.DirectionsCar, "Car & Automobile"),
        IconOption("LocalTaxi", Icons.Default.LocalTaxi, "Taxi & Cabs"),
        IconOption("Train", Icons.Default.Train, "Trains & Metro"),
        IconOption("DirectionsBus", Icons.Default.DirectionsBus, "Bus & Transit"),
        IconOption("TwoWheeler", Icons.Default.TwoWheeler, "Bikes & Scooters"),
        IconOption("LocalParking", Icons.Default.LocalParking, "Parking & Tolls"),
        IconOption("Luggage", Icons.Default.Luggage, "Luggage & Travel"),
        IconOption("Commute", Icons.Default.Commute, "Daily Commute"),

        // ── 6. Bills & Utilities ──────────────────────────────────────────────
        IconOption("Bolt", Icons.Default.Bolt, "Electricity & Power"),
        IconOption("Wifi", Icons.Default.Wifi, "WiFi & Broadband"),
        IconOption("CellTower", Icons.Default.CellTower, "Mobile Recharge & Network"),
        IconOption("Tv", Icons.Default.Tv, "Cable & Television"),
        IconOption("Plumbing", Icons.Default.Plumbing, "Water & Utilities"),
        IconOption("Propane", Icons.Default.Propane, "Gas Cylinder & LPG"),

        // ── 7. Entertainment & Leisure ────────────────────────────────────────
        IconOption("Movie", Icons.Default.Movie, "Movies & Cinema"),
        IconOption("SportsEsports", Icons.Default.SportsEsports, "Gaming & Consoles"),
        IconOption("MusicNote", Icons.Default.MusicNote, "Music & Audio"),
        IconOption("Subscriptions", Icons.Default.Subscriptions, "Streaming & Subscriptions"),
        IconOption("TheaterComedy", Icons.Default.TheaterComedy, "Theater & Shows"),
        IconOption("Celebration", Icons.Default.Celebration, "Parties & Events"),

        // ── 8. Health, Medical & Fitness ──────────────────────────────────────
        IconOption("LocalHospital", Icons.Default.LocalHospital, "Hospitals & Clinics"),
        IconOption("Medication", Icons.Default.Medication, "Pharmacy & Medicines"),
        IconOption("MedicalServices", Icons.Default.MedicalServices, "Doctor Consultation"),
        IconOption("HealthAndSafety", Icons.Default.HealthAndSafety, "Health & Safety"),
        IconOption("FitnessCenter", Icons.Default.FitnessCenter, "Gym & Fitness"),
        IconOption("SportsBasketball", Icons.Default.SportsBasketball, "Sports & Athletics"),
        IconOption("Pool", Icons.Default.Pool, "Swimming & Sports"),

        // ── 9. Home & Family ──────────────────────────────────────────────────
        IconOption("Home", Icons.Default.Home, "Rent & Housing"),
        IconOption("Weekend", Icons.Default.Weekend, "Furniture & Decor"),
        IconOption("Build", Icons.Default.Build, "Tools & Repairs"),
        IconOption("DryCleaning", Icons.Default.DryCleaning, "Laundry & Dry Cleaning"),
        IconOption("Pets", Icons.Default.Pets, "Pet Care"),
        IconOption("ChildCare", Icons.Default.ChildCare, "Baby & Kids"),

        // ── 10. Education, Books & Office ─────────────────────────────────────
        IconOption("School", Icons.Default.School, "School & Education"),
        IconOption("MenuBook", Icons.AutoMirrored.Filled.MenuBook, "Books & Stationery"),
        IconOption("BusinessCenter", Icons.Default.BusinessCenter, "Office Supplies"),
        IconOption("Work", Icons.Default.Work, "Work & Professional"),

        // ── 11. Finance, Insurance & Fees ─────────────────────────────────────
        IconOption("AccountBalance", Icons.Default.AccountBalance, "Banking & Finance"),
        IconOption("Shield", Icons.Default.Shield, "Insurance & Security"),
        IconOption("TrendingUp", Icons.Default.TrendingUp, "Investments & Stocks"),
        IconOption("Atm", Icons.Default.Atm, "Cash & ATM"),
        IconOption("ReceiptLong", Icons.AutoMirrored.Filled.ReceiptLong, "Fees & Taxes"),
        IconOption("VolunteerActivism", Icons.Default.VolunteerActivism, "Charity & Donations"),
        IconOption("CreditCard", Icons.Default.CreditCard, "Credit Card Bill"),
        IconOption("Category", Icons.Default.Category, "General & Other")
    )

    fun getCategoryIcon(
        iconKey: String?,
        categoryName: String? = null,
        categoryId: String? = null
    ): ImageVector {
        val trimmedKey = iconKey?.trim() ?: ""
        if (trimmedKey.isNotEmpty()) {
            val directMatch = SELECTABLE_ICONS.firstOrNull { it.key.equals(trimmedKey, ignoreCase = true) }
            if (directMatch != null) {
                return directMatch.icon
            }
        }

        val key = trimmedKey.lowercase()
        val name = categoryName?.lowercase()?.trim() ?: ""
        val id = categoryId?.lowercase()?.trim() ?: ""

        return when {
            // Food & Dining / Cafe / Bar
            key.contains("cafe") || name.contains("cafe") || name.contains("coffee") || name.contains("starbucks") -> Icons.Default.LocalCafe
            key.contains("bar") || name.contains("bar") || name.contains("pub") || name.contains("brew") -> Icons.Default.LocalBar
            key.contains("pizza") || name.contains("pizza") || name.contains("domino") -> Icons.Default.LocalPizza
            key.contains("fastfood") || name.contains("burger") || name.contains("mcdonald") -> Icons.Default.Fastfood
            key.contains("cake") || key.contains("bakery") || name.contains("cake") || name.contains("bakery") -> Icons.Default.Cake
            key.contains("restaurant") || key.contains("food") || key.contains("dining") ||
                    name.contains("food") || name.contains("dining") || name.contains("restaurant") ||
                    id == "cat_food" || id == "cat_dining" -> Icons.Default.Restaurant

            // Groceries & Daily Needs
            key.contains("cart") || key.contains("grocer") ||
                    name.contains("grocer") || name.contains("supermarket") || name.contains("blinkit") || name.contains("zepto") || name.contains("instamart") ||
                    id == "cat_groceries" -> Icons.Default.ShoppingCart
            key.contains("store") || name.contains("store") || name.contains("mart") -> Icons.Default.Storefront

            // Shopping & Lifestyle
            key.contains("checkroom") || key.contains("cloth") || name.contains("cloth") || name.contains("apparel") || name.contains("fashion") -> Icons.Default.Checkroom
            key.contains("diamond") || key.contains("jewel") || name.contains("jewel") || name.contains("gold") -> Icons.Default.Diamond
            key.contains("face") || key.contains("beauty") || name.contains("beauty") || name.contains("cosmetic") -> Icons.Default.Face
            key.contains("spa") || key.contains("salon") || name.contains("salon") || name.contains("spa") -> Icons.Default.Spa
            key.contains("gift") || name.contains("gift") -> Icons.Default.CardGiftcard
            key.contains("bag") || key.contains("shop") ||
                    name.contains("shop") || name.contains("amazon") || name.contains("flipkart") || name.contains("myntra") ||
                    id == "cat_shopping" -> Icons.Default.ShoppingBag

            // Fuel & EV
            key.contains("evstation") || key.contains("ev") || name.contains("ev ") || name.contains("charging") -> Icons.Default.EvStation
            key.contains("gas") || key.contains("fuel") || key.contains("petrol") || key.contains("diesel") ||
                    name.contains("fuel") || name.contains("petrol") || name.contains("diesel") || name.contains("cng") ||
                    id == "cat_fuel" -> Icons.Default.LocalGasStation

            // Travel & Transit
            key.contains("flight") || key.contains("air") || name.contains("flight") || name.contains("airline") ||
                    id == "cat_travel" -> Icons.Default.Flight
            key.contains("hotel") || key.contains("stay") || name.contains("hotel") || name.contains("resort") || name.contains("oyo") -> Icons.Default.Hotel
            key.contains("taxi") || key.contains("cab") || name.contains("taxi") || name.contains("cab") || name.contains("uber") || name.contains("ola") -> Icons.Default.LocalTaxi
            key.contains("train") || key.contains("metro") || name.contains("train") || name.contains("metro") || name.contains("rail") || name.contains("irctc") -> Icons.Default.Train
            key.contains("bus") || name.contains("bus") || name.contains("redbus") -> Icons.Default.DirectionsBus
            key.contains("bike") || key.contains("twowheeler") || name.contains("bike") || name.contains("scooter") || name.contains("rapido") -> Icons.Default.TwoWheeler
            key.contains("car") || key.contains("transport") ||
                    name.contains("transport") || name.contains("auto") ||
                    id == "cat_transport" -> Icons.Default.DirectionsCar

            // Utilities & Bills
            key.contains("wifi") || key.contains("broadband") || name.contains("wifi") || name.contains("broadband") || name.contains("internet") -> Icons.Default.Wifi
            key.contains("phone") || key.contains("mobile") || key.contains("cell") || name.contains("mobile") || name.contains("recharge") || name.contains("airtel") || name.contains("jio") -> Icons.Default.CellTower
            key.contains("tv") || key.contains("cable") || name.contains("cable") || name.contains("dth") -> Icons.Default.Tv
            key.contains("propane") || key.contains("lpg") || name.contains("gas") || name.contains("cylinder") -> Icons.Default.Propane
            key.contains("water") || name.contains("water") -> Icons.Default.Plumbing
            key.contains("bolt") || key.contains("util") ||
                    name.contains("util") || name.contains("bill") || name.contains("electric") || name.contains("power") ||
                    id == "cat_utilities" -> Icons.Default.Bolt

            // Entertainment
            key.contains("game") || key.contains("esport") || name.contains("game") || name.contains("steam") || name.contains("playstation") -> Icons.Default.SportsEsports
            key.contains("music") || name.contains("music") || name.contains("spotify") || name.contains("gaana") -> Icons.Default.MusicNote
            key.contains("subscri") || name.contains("subscri") || key.contains("recurring") || name.contains("netflix") || name.contains("prime") ||
                    id == "cat_subscriptions" -> Icons.Default.Subscriptions
            key.contains("movie") || key.contains("entertain") || key.contains("cinema") ||
                    name.contains("entertain") || name.contains("movie") || name.contains("theatre") || name.contains("pvr") || name.contains("inox") ||
                    id == "cat_entertainment" -> Icons.Default.Movie

            // Health & Medical
            key.contains("medication") || key.contains("pharm") || name.contains("medic") || name.contains("pharma") || name.contains("apollo") || name.contains("1mg") -> Icons.Default.Medication
            key.contains("doctor") || key.contains("clinic") || name.contains("doctor") || name.contains("clinic") || name.contains("consult") -> Icons.Default.MedicalServices
            key.contains("hospital") || key.contains("health") ||
                    name.contains("health") ||
                    id == "cat_health" || id == "cat_healthcare" -> Icons.Default.LocalHospital

            // Fitness & Sports
            key.contains("fit") || key.contains("gym") || name.contains("fit") || name.contains("gym") || name.contains("cult") -> Icons.Default.FitnessCenter
            key.contains("sport") || name.contains("sport") -> Icons.Default.SportsBasketball

            // Home & Family
            key.contains("home") || key.contains("house") || key.contains("rent") || name.contains("rent") || name.contains("house") || name.contains("flat") -> Icons.Default.Home
            key.contains("weekend") || key.contains("furniture") || name.contains("furniture") || name.contains("decor") || name.contains("ikea") -> Icons.Default.Weekend
            key.contains("build") || key.contains("repair") || name.contains("repair") || name.contains("hardware") || name.contains("plumb") -> Icons.Default.Build
            key.contains("pet") || name.contains("pet") || name.contains("dog") || name.contains("cat") || name.contains("vet") -> Icons.Default.Pets
            key.contains("child") || key.contains("baby") || name.contains("baby") || name.contains("kid") || name.contains("toy") -> Icons.Default.ChildCare

            // Education & Books
            key.contains("book") || name.contains("book") || name.contains("stationery") -> Icons.AutoMirrored.Filled.MenuBook
            key.contains("school") || key.contains("educat") ||
                    name.contains("educat") || name.contains("school") || name.contains("college") || name.contains("course") || name.contains("udemy") ||
                    id == "cat_education" -> Icons.Default.School

            // Electronics & Computers
            key.contains("computer") || key.contains("laptop") || name.contains("laptop") || name.contains("computer") -> Icons.Default.Computer
            key.contains("headphone") || key.contains("audio") || name.contains("audio") || name.contains("headphone") -> Icons.Default.Headphones
            key.contains("device") || key.contains("electro") ||
                    name.contains("device") || name.contains("electro") || name.contains("gadget") || name.contains("apple") || name.contains("croma") ||
                    id == "cat_electronics" -> Icons.Default.Devices

            // Financial & Tax & Insurance
            key.contains("shield") || key.contains("insur") || name.contains("insur") || name.contains("lic") || name.contains("policy") -> Icons.Default.Shield
            key.contains("trend") || key.contains("invest") || name.contains("invest") || name.contains("stock") || name.contains("mutual") || name.contains("zerodha") || name.contains("groww") -> Icons.Default.TrendingUp
            key.contains("atm") || key.contains("cash") || name.contains("cash") || name.contains("atm") -> Icons.Default.Atm
            key.contains("balance") || key.contains("finan") || key.contains("tax") || key.contains("bank") ||
                    name.contains("finan") || name.contains("tax") || name.contains("bank") ||
                    id == "cat_financial" -> Icons.Default.AccountBalance

            // Fees & Charges
            key.contains("receipt") || key.contains("fee") || key.contains("charge") ||
                    name.contains("fee") || name.contains("charge") || name.contains("interest") || name.contains("penalty") ||
                    id == "cat_fees" -> Icons.AutoMirrored.Filled.ReceiptLong

            // Card Payment
            key.contains("card") || name.contains("card bill") || name.contains("credit card") -> Icons.Default.CreditCard

            else -> Icons.Default.Category
        }
    }

    fun getCategoryEmoji(
        categoryName: String?,
        categoryId: String? = null
    ): String {
        val name = categoryName?.lowercase()?.trim() ?: ""
        val id = categoryId?.lowercase()?.trim() ?: ""

        return when {
            name.contains("cafe") || name.contains("coffee") -> "☕"
            name.contains("food") || name.contains("dining") || name.contains("restaurant") || id == "cat_food" || id == "cat_dining" -> "🍽️"
            name.contains("grocer") || id == "cat_groceries" -> "🛒"
            name.contains("shop") || id == "cat_shopping" -> "🛍️"
            name.contains("fuel") || name.contains("petrol") || id == "cat_fuel" -> "⛽"
            name.contains("travel") || name.contains("transit") || name.contains("flight") || id == "cat_travel" -> "✈️"
            name.contains("transport") || name.contains("cab") || name.contains("taxi") || id == "cat_transport" -> "🚕"
            name.contains("bill") || name.contains("util") || id == "cat_utilities" -> "⚡"
            name.contains("entertain") || name.contains("movie") || id == "cat_entertainment" -> "🎬"
            name.contains("health") || name.contains("medic") || id == "cat_health" || id == "cat_healthcare" -> "💊"
            name.contains("subscri") || id == "cat_subscriptions" -> "🔁"
            name.contains("educat") || name.contains("school") || id == "cat_education" -> "🎓"
            name.contains("device") || name.contains("electro") || id == "cat_electronics" -> "📱"
            name.contains("finan") || name.contains("tax") || name.contains("bank") || id == "cat_financial" -> "🏦"
            name.contains("fee") || name.contains("charge") || name.contains("interest") || id == "cat_fees" -> "🧾"
            name.contains("fit") || name.contains("gym") -> "🏋️"
            name.contains("pet") -> "🐾"
            else -> "🏷️"
        }
    }

    fun getCategoryColor(
        colorHex: String?,
        categoryId: String? = null,
        categoryName: String? = null
    ): Color {
        if (!colorHex.isNullOrBlank()) {
            try {
                return Color(android.graphics.Color.parseColor(colorHex))
            } catch (_: Exception) {}
        }
        val id = categoryId?.lowercase()?.trim() ?: ""
        val name = categoryName?.lowercase()?.trim() ?: ""
        return when {
            id == "cat_food" || id == "cat_dining" || name.contains("food") || name.contains("restaurant") -> Color(0xFFEF4444)
            name.contains("cafe") || name.contains("coffee") -> Color(0xFFD97706)
            id == "cat_groceries" || name.contains("grocer") -> Color(0xFF10B981)
            id == "cat_shopping" || name.contains("shop") -> Color(0xFF3B82F6)
            id == "cat_fuel" || name.contains("fuel") || name.contains("petrol") -> Color(0xFFF59E0B)
            id == "cat_travel" || name.contains("travel") || name.contains("flight") -> Color(0xFF8B5CF6)
            id == "cat_transport" || name.contains("cab") || name.contains("taxi") -> Color(0xFFFBBF24)
            id == "cat_utilities" || name.contains("bill") || name.contains("util") -> Color(0xFF14B8A6)
            id == "cat_entertainment" || name.contains("entertain") || name.contains("movie") -> Color(0xFF6366F1)
            id == "cat_health" || id == "cat_healthcare" || name.contains("health") || name.contains("medic") -> Color(0xFFF43F5E)
            id == "cat_subscriptions" || name.contains("subscri") -> Color(0xFFA855F7)
            id == "cat_education" || name.contains("educat") || name.contains("school") -> Color(0xFF0EA5E9)
            id == "cat_electronics" || name.contains("electro") || name.contains("device") -> Color(0xFF84CC16)
            id == "cat_financial" || name.contains("finan") || name.contains("invest") -> Color(0xFF059669)
            id == "cat_fees" || name.contains("fee") || name.contains("charge") -> Color(0xFF64748B)
            name.contains("fit") || name.contains("gym") -> Color(0xFFEC4899)
            name.contains("pet") -> Color(0xFFF97316)
            else -> Color(0xFF94A3B8)
        }
    }

    @Composable
    fun CategoryIconBadge(
        iconKey: String?,
        categoryName: String? = null,
        categoryId: String? = null,
        colorHex: String? = null,
        size: Dp = 40.dp,
        modifier: Modifier = Modifier
    ) {
        val color = getCategoryColor(colorHex, categoryId, categoryName)
        val icon = getCategoryIcon(iconKey, categoryName, categoryId)

        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = categoryName ?: "Category",
                tint = color,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}
