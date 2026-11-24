package com.creditcardmanager.app.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Handles smooth formatting and validation for credit card expiry date inputs (MM/YY).
 * Prevents Compose cursor repositioning bugs that cause digit flipping (e.g. 07/32 -> 07/23).
 */
object ExpiryDateInputHandler {

    /**
     * Formats incoming TextFieldValue changes.
     */
    fun formatInput(current: TextFieldValue, new: TextFieldValue): TextFieldValue {
        val oldText = current.text
        val newText = new.text

        // 1. Handling deletion / backspace
        if (newText.length < oldText.length) {
            // When user hits backspace on the slash in "MM/", remove the second digit of month
            // so the user does not get stuck in a slash reformatting loop.
            if (oldText.endsWith("/") && !newText.contains("/")) {
                val digits = newText.filter { it.isDigit() }
                val trimmed = if (digits.length >= 2) digits.dropLast(1) else digits
                return TextFieldValue(text = trimmed, selection = TextRange(trimmed.length))
            }
            return new
        }

        // 2. Filter allowed characters: only digits and slash
        val cleanChars = newText.filter { it.isDigit() || it == '/' }
        if (cleanChars.isEmpty()) {
            return TextFieldValue("", selection = TextRange(0))
        }

        // If user typed or pasted with slash
        if (cleanChars.contains("/")) {
            val parts = cleanChars.split("/")
            val monthPart = parts[0].filter { it.isDigit() }.take(2)
            val yearPart = parts.getOrNull(1)?.filter { it.isDigit() }?.take(2) ?: ""

            val formatted = if (cleanChars.endsWith("/") && yearPart.isEmpty()) {
                "$monthPart/"
            } else if (yearPart.isNotEmpty()) {
                "$monthPart/$yearPart"
            } else {
                monthPart
            }

            // Always place cursor at the end of the newly formatted text when appending
            val targetPos = if (new.selection.start >= oldText.length) {
                formatted.length
            } else {
                new.selection.start.coerceIn(0, formatted.length)
            }
            return TextFieldValue(text = formatted, selection = TextRange(targetPos))
        }

        // User typed digits only
        val digits = cleanChars.filter { it.isDigit() }.take(4)
        val formatted = when {
            digits.length <= 2 -> digits
            digits.length == 3 -> "${digits.substring(0, 2)}/${digits.substring(2)}"
            else -> "${digits.substring(0, 2)}/${digits.substring(2, 4)}"
        }

        // If the user appended a character, advance cursor to the end
        val targetPos = if (new.selection.start >= oldText.length) {
            formatted.length
        } else {
            // If slash was inserted at index 2 and cursor was at or past 2, shift cursor past slash
            if (digits.length >= 3 && new.selection.start >= 2) {
                (new.selection.start + 1).coerceIn(0, formatted.length)
            } else {
                new.selection.start.coerceIn(0, formatted.length)
            }
        }

        return TextFieldValue(text = formatted, selection = TextRange(targetPos))
    }

    /**
     * Validates MM/YY string. Returns null if valid or empty, or an error message.
     */
    fun validateExpiry(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split("/")
        if (parts.size != 2 || parts[0].length != 2 || parts[1].length != 2) {
            return "Enter expiry in MM/YY format (e.g. 07/32)"
        }
        val mm = parts[0].toIntOrNull()
        if (mm == null || mm !in 1..12) {
            return "Month must be between 01 and 12"
        }
        val yy = parts[1].toIntOrNull()
        if (yy == null) {
            return "Year must be 2 digits (e.g. 32 for 2032)"
        }
        return null
    }

    /**
     * Extracts month (1-12) and 4-digit year (e.g. 2032) from MM/YY string.
     */
    fun parseExpiry(text: String): Pair<Int?, Int?> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Pair(null, null)
        val parts = trimmed.split("/")
        if (parts.size != 2) return Pair(null, null)
        val mm = parts[0].toIntOrNull()?.takeIf { it in 1..12 }
        val yy = parts[1].toIntOrNull()?.let { 2000 + it }
        return Pair(mm, yy)
    }
}
