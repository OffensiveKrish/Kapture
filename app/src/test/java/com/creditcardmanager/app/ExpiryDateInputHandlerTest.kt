package com.creditcardmanager.app

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.creditcardmanager.app.ui.components.ExpiryDateInputHandler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExpiryDateInputHandlerTest {

    @Test
    fun testTyping07Then32Retains0732AndNever0723() {
        var current = TextFieldValue("", TextRange(0))

        // Type '0'
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("0", TextRange(1)))
        assertEquals("0", current.text)
        assertEquals(1, current.selection.start)

        // Type '7'
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07", TextRange(2)))
        assertEquals("07", current.text)
        assertEquals(2, current.selection.start)

        // Type '3' (without slash) -> should format to "07/3" with cursor at index 4 (after 3)
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("073", TextRange(3)))
        assertEquals("07/3", current.text)
        assertEquals(4, current.selection.start)

        // Type '2' -> should append after '3' to become "07/32" and NEVER "07/23"
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/32", TextRange(5)))
        assertEquals("07/32", current.text)
        assertEquals(5, current.selection.start)
    }

    @Test
    fun testTyping07Slash32Directly() {
        var current = TextFieldValue("", TextRange(0))

        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("0", TextRange(1)))
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07", TextRange(2)))
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/", TextRange(3)))
        assertEquals("07/", current.text)
        assertEquals(3, current.selection.start)

        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/3", TextRange(4)))
        assertEquals("07/3", current.text)
        assertEquals(4, current.selection.start)

        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/32", TextRange(5)))
        assertEquals("07/32", current.text)
        assertEquals(5, current.selection.start)
    }

    @Test
    fun testPastingOrFastEntry() {
        // Fast entry "0732"
        val res1 = ExpiryDateInputHandler.formatInput(TextFieldValue(""), TextFieldValue("0732", TextRange(4)))
        assertEquals("07/32", res1.text)
        assertEquals(5, res1.selection.start)

        // Pasted "07/32"
        val res2 = ExpiryDateInputHandler.formatInput(TextFieldValue(""), TextFieldValue("07/32", TextRange(5)))
        assertEquals("07/32", res2.text)
        assertEquals(5, res2.selection.start)
    }

    @Test
    fun testBackspaceHandling() {
        var current = TextFieldValue("07/32", TextRange(5))

        // Backspace '2'
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/3", TextRange(4)))
        assertEquals("07/3", current.text)

        // Backspace '3'
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07/", TextRange(3)))
        assertEquals("07/", current.text)

        // Backspace on slash -> should remove slash and second month digit to prevent being stuck
        current = ExpiryDateInputHandler.formatInput(current, TextFieldValue("07", TextRange(2)))
        assertEquals("0", current.text)
        assertEquals(1, current.selection.start)
    }

    @Test
    fun testValidationAndParsing() {
        // Valid
        assertNull(ExpiryDateInputHandler.validateExpiry("07/32"))
        val (m1, y1) = ExpiryDateInputHandler.parseExpiry("07/32")
        assertEquals(7, m1)
        assertEquals(2032, y1)

        assertNull(ExpiryDateInputHandler.validateExpiry("12/28"))
        val (m2, y2) = ExpiryDateInputHandler.parseExpiry("12/28")
        assertEquals(12, m2)
        assertEquals(2028, y2)

        // Invalid month
        assertNotNull(ExpiryDateInputHandler.validateExpiry("00/28"))
        assertNotNull(ExpiryDateInputHandler.validateExpiry("13/28"))
        assertNotNull(ExpiryDateInputHandler.validateExpiry("99/28"))

        // Invalid year / format
        assertNotNull(ExpiryDateInputHandler.validateExpiry("07/3"))
        assertNotNull(ExpiryDateInputHandler.validateExpiry("0732"))
        assertNotNull(ExpiryDateInputHandler.validateExpiry("07"))

        // Empty is allowed (expiry is optional)
        assertNull(ExpiryDateInputHandler.validateExpiry(""))
        val (mEmpty, yEmpty) = ExpiryDateInputHandler.parseExpiry("")
        assertNull(mEmpty)
        assertNull(yEmpty)
    }
}
