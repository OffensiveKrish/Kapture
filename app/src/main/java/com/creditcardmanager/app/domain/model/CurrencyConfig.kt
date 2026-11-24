package com.creditcardmanager.app.domain.model

data class CurrencyConfig(
    val code: String = "INR",
    val symbol: String = "₹",
    val displayName: String = "Indian Rupee (INR)",
    val decimalDigits: Int = 2
) {
    companion object {
        val SUPPORTED_CURRENCIES = listOf(
            CurrencyConfig("INR", "₹", "Indian Rupee (₹)", 2),
            CurrencyConfig("USD", "$", "US Dollar ($)", 2),
            CurrencyConfig("EUR", "€", "Euro (€)", 2),
            CurrencyConfig("GBP", "£", "British Pound (£)", 2),
            CurrencyConfig("AED", "AED", "UAE Dirham (AED)", 2),
            CurrencyConfig("SGD", "S$", "Singapore Dollar (S$)", 2),
            CurrencyConfig("CAD", "C$", "Canadian Dollar (C$)", 2),
            CurrencyConfig("AUD", "A$", "Australian Dollar (A$)", 2),
            CurrencyConfig("JPY", "¥", "Japanese Yen (¥)", 0)
        )
    }
}
