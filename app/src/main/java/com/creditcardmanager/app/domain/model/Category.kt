package com.creditcardmanager.app.domain.model

/**
 * Domain model representing a Transaction Category.
 */
data class Category(
    val id: String,
    val name: String,
    val iconKey: String, // Key to Material icon or vector
    val colorHex: String,
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
    val displayOrder: Int = 0
) {
    companion object {
        val DEFAULT_CATEGORIES = listOf(
            Category("cat_food", "Food & Dining", "Restaurant", "#EF4444", true, false, 1),
            Category("cat_groceries", "Groceries", "ShoppingCart", "#10B981", true, false, 2),
            Category("cat_shopping", "Shopping", "ShoppingBag", "#3B82F6", true, false, 3),
            Category("cat_fuel", "Fuel", "LocalGasStation", "#F59E0B", true, false, 4),
            Category("cat_travel", "Travel & Transit", "Flight", "#8B5CF6", true, false, 5),
            Category("cat_utilities", "Bills & Utilities", "Bolt", "#14B8A6", true, false, 6),
            Category("cat_entertainment", "Entertainment", "Movie", "#6366F1", true, false, 7),
            Category("cat_health", "Medical & Health", "LocalHospital", "#F43F5E", true, false, 8),
            Category("cat_subscriptions", "Subscriptions", "Subscriptions", "#A855F7", true, false, 9),
            Category("cat_education", "Education", "School", "#0EA5E9", true, false, 10),
            Category("cat_electronics", "Electronics", "Devices", "#84CC16", true, false, 11),
            Category("cat_financial", "Financial & Tax", "AccountBalance", "#059669", true, false, 12),
            Category("cat_fees", "Fees & Charges", "ReceiptLong", "#64748B", true, false, 13),
            Category("cat_other", "General & Other", "Category", "#94A3B8", true, false, 14)
        )
    }
}
