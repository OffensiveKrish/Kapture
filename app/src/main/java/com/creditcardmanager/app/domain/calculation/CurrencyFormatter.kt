package com.creditcardmanager.app.domain.calculation

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Locale-aware currency formatting engine for minor currency units (paise/cents).
 * Supports standard international and Indian numbering system (Lakhs, Crores).
 */
object CurrencyFormatter {

    @Volatile
    var isHideAmountsEnabled: Boolean = false

    @Volatile
    var isShowDecimalsEnabled: Boolean = true

    fun format(
        amountMinor: Long,
        currencySymbol: String = "₹",
        currencyCode: String = "INR",
        includeDecimals: Boolean = isShowDecimalsEnabled,
        forceMask: Boolean? = null
    ): String {
        val shouldMask = forceMask ?: isHideAmountsEnabled
        if (shouldMask) {
            return "$currencySymbol••••••"
        }
        val isNegative = amountMinor < 0
        val absAmount = Math.abs(amountMinor)
        val majorUnits = absAmount / 100
        val minorUnits = absAmount % 100

        val formattedMajor = if (currencyCode.equals("INR", ignoreCase = true)) {
            formatIndianNumbering(majorUnits)
        } else {
            val symbols = DecimalFormatSymbols(Locale.US)
            val formatter = DecimalFormat("#,##0", symbols)
            formatter.format(majorUnits)
        }

        val sign = if (isNegative) "-" else ""
        return if (includeDecimals) {
            String.format(Locale.US, "%s%s%s.%02d", sign, currencySymbol, formattedMajor, minorUnits)
        } else {
            String.format(Locale.US, "%s%s%s", sign, currencySymbol, formattedMajor)
        }
    }

    /**
     * Formats integer according to Indian grouping (e.g. 12,34,567).
     */
    fun formatIndianNumbering(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str

        val last3 = str.substring(str.length - 3)
        var remaining = str.substring(0, str.length - 3)

        val parts = mutableListOf<String>()
        while (remaining.length > 2) {
            parts.add(0, remaining.substring(remaining.length - 2))
            remaining = remaining.substring(0, remaining.length - 2)
        }
        if (remaining.isNotEmpty()) {
            parts.add(0, remaining)
        }
        parts.add(last3)
        return parts.joinToString(",")
    }

    /**
     * Parses a user input decimal string into minor units. E.g. "1500.50" -> 150050L.
     */
    fun parseToMinor(input: String): Long {
        val clean = input.replace("[^0-9.]".toRegex(), "").trim()
        if (clean.isBlank()) return 0L
        val parts = clean.split(".")
        val major = parts[0].toLongOrNull() ?: 0L
        val minor = if (parts.size > 1) {
            val decStr = parts[1].padEnd(2, '0').take(2)
            decStr.toLongOrNull() ?: 0L
        } else {
            0L
        }
        return (major * 100L) + minor
    }

    /**
     * Parses signed amount input into minor units, preserving negative signs. E.g. "-1500.50" -> -150050L.
     */
    fun parseSignedToMinor(input: String): Long {
        val trimmed = input.trim()
        val isNegative = trimmed.startsWith("-") || (trimmed.startsWith("(") && trimmed.endsWith(")"))
        val unsigned = parseToMinor(input)
        return if (isNegative) -unsigned else unsigned
    }

    /**
     * Formats minor units into an editable decimal string (e.g. 500000L -> "5000.00" or "5000").
     */
    fun formatMinorToDecimal(amountMinor: Long): String {
        val absAmount = Math.abs(amountMinor)
        val major = absAmount / 100
        val minor = absAmount % 100
        return if (minor == 0L) {
            major.toString()
        } else {
            String.format(Locale.US, "%d.%02d", major, minor)
        }
    }
}
