package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class ClockTest {

    @Test
    fun testSystemClock() {
        val clock = SystemClock()
        val now = clock.now()
        val epoch = clock.nowEpochMilli()

        assertNotNull(now)
        assertTrue(epoch > 0)
        assertTrue(now.toEpochMilli() - epoch < 1000) // Within 1s
    }

    @Test
    fun testTestClock() {
        val startInstant = Instant.parse("2026-07-15T10:00:00Z")
        val clock = TestClock(startInstant)

        assertEquals(startInstant, clock.now())
        assertEquals(startInstant.toEpochMilli(), clock.nowEpochMilli())

        // Test setNow
        val nextInstant = Instant.parse("2026-07-15T11:00:00Z")
        clock.setNow(nextInstant)
        assertEquals(nextInstant, clock.now())

        // Test advanceBy
        clock.advanceBy(Duration.ofMinutes(30))
        assertEquals(Instant.parse("2026-07-15T11:30:00Z"), clock.now())
    }
}
