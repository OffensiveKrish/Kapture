package com.creditcardmanager.app

import com.creditcardmanager.app.domain.util.GreetingProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.util.Calendar

class GreetingProviderTest {

    @Test
    fun testAllRequiredTimeBoundariesExplicitly() {
        // 3:59 AM displays "Burning the midnight oil?"
        assertEquals(
            "Burning the midnight oil?",
            GreetingProvider.getGreeting(hour = 3, minute = 59)
        )

        // 4:00 AM displays "Good early morning,"
        assertEquals(
            "Good early morning,",
            GreetingProvider.getGreeting(hour = 4, minute = 0)
        )

        // 6:00 AM displays "Good morning,"
        assertEquals(
            "Good morning,",
            GreetingProvider.getGreeting(hour = 6, minute = 0)
        )

        // 9:00 AM displays "Have a great morning,"
        assertEquals(
            "Have a great morning,",
            GreetingProvider.getGreeting(hour = 9, minute = 0)
        )

        // 12:00 PM displays "Good afternoon,"
        assertEquals(
            "Good afternoon,",
            GreetingProvider.getGreeting(hour = 12, minute = 0)
        )

        // 2:00 PM displays "Hope your afternoon is going well,"
        assertEquals(
            "Hope your afternoon is going well,",
            GreetingProvider.getGreeting(hour = 14, minute = 0)
        )

        // 5:00 PM displays "Good evening,"
        assertEquals(
            "Good evening,",
            GreetingProvider.getGreeting(hour = 17, minute = 0)
        )

        // 7:00 PM displays "Hope you're having a lovely evening,"
        assertEquals(
            "Hope you're having a lovely evening,",
            GreetingProvider.getGreeting(hour = 19, minute = 0)
        )

        // 9:00 PM displays "Winding down for the day?"
        assertEquals(
            "Winding down for the day?",
            GreetingProvider.getGreeting(hour = 21, minute = 0)
        )

        // 12:00 AM returns to "Burning the midnight oil?"
        assertEquals(
            "Burning the midnight oil?",
            GreetingProvider.getGreeting(hour = 0, minute = 0)
        )
    }

    @Test
    fun testFullDay24HourExhaustiveCoverage() {
        // Range 1: 12:00 AM – 3:59 AM -> "Burning the midnight oil?"
        for (h in 0..3) {
            assertEquals("Hour $h:00", "Burning the midnight oil?", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Burning the midnight oil?", GreetingProvider.getGreeting(h, 59))
        }

        // Range 2: 4:00 AM – 5:59 AM -> "Good early morning,"
        for (h in 4..5) {
            assertEquals("Hour $h:00", "Good early morning,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Good early morning,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 3: 6:00 AM – 8:59 AM -> "Good morning,"
        for (h in 6..8) {
            assertEquals("Hour $h:00", "Good morning,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Good morning,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 4: 9:00 AM – 11:59 AM -> "Have a great morning,"
        for (h in 9..11) {
            assertEquals("Hour $h:00", "Have a great morning,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Have a great morning,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 5: 12:00 PM – 1:59 PM -> "Good afternoon,"
        for (h in 12..13) {
            assertEquals("Hour $h:00", "Good afternoon,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Good afternoon,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 6: 2:00 PM – 4:59 PM -> "Hope your afternoon is going well,"
        for (h in 14..16) {
            assertEquals("Hour $h:00", "Hope your afternoon is going well,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Hope your afternoon is going well,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 7: 5:00 PM – 6:59 PM -> "Good evening,"
        for (h in 17..18) {
            assertEquals("Hour $h:00", "Good evening,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Good evening,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 8: 7:00 PM – 8:59 PM -> "Hope you're having a lovely evening,"
        for (h in 19..20) {
            assertEquals("Hour $h:00", "Hope you're having a lovely evening,", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Hope you're having a lovely evening,", GreetingProvider.getGreeting(h, 59))
        }

        // Range 9: 9:00 PM – 11:59 PM -> "Winding down for the day?"
        for (h in 21..23) {
            assertEquals("Hour $h:00", "Winding down for the day?", GreetingProvider.getGreeting(h, 0))
            assertEquals("Hour $h:59", "Winding down for the day?", GreetingProvider.getGreeting(h, 59))
        }
    }

    @Test
    fun testLocalTimeAndCalendarOverloads() {
        val morningTime = LocalTime.of(7, 30)
        assertEquals("Good morning,", GreetingProvider.getGreeting(morningTime))

        val eveningTime = LocalTime.of(19, 45)
        assertEquals("Hope you're having a lovely evening,", GreetingProvider.getGreeting(eveningTime))

        val midnightCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 2)
            set(Calendar.MINUTE, 15)
        }
        assertEquals("Burning the midnight oil?", GreetingProvider.getGreeting(midnightCal))
    }

    @Test
    fun testMillisUntilNextBoundaryTargeting() {
        // If it's currently 13:30 (1:30 PM), next boundary is 14:00 (2:00 PM) -> exactly 30 minutes away
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 13)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val millis = GreetingProvider.getMillisUntilNextBoundary(cal)
        // 30 minutes = 30 * 60 * 1000 = 1,800,000 ms (+ 500ms buffer)
        assertEquals(1800500L, millis)

        // If it's currently 22:45 (10:45 PM), next boundary is 00:00 midnight -> 1 hour 15 mins away
        val nightCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 22)
            set(Calendar.MINUTE, 45)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nightMillis = GreetingProvider.getMillisUntilNextBoundary(nightCal)
        // 75 minutes = 75 * 60 * 1000 = 4,500,000 ms (+ 500ms buffer)
        assertEquals(4500500L, nightMillis)
        assertTrue(nightMillis > 0)
    }
}
