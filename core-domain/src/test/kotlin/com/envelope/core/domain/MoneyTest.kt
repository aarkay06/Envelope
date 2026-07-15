package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class MoneyTest {

    @Test
    fun testArithmeticPlusMinus() {
        val m1 = Money(1000L) // ₹10.00
        val m2 = Money(550L)  // ₹5.50

        assertEquals(Money(1550L), m1 + m2)
        assertEquals(Money(450L), m1 - m2)
    }

    @Test
    fun testArithmeticTimes() {
        val money = Money(100L) // ₹1.00

        assertEquals(Money(500L), money * 5)
        assertEquals(Money(1000L), money * 10L)
        assertEquals(Money(150L), money * 1.5)
    }

    @Test
    fun testArithmeticDiv() {
        val money = Money(1000L) // ₹10.00

        assertEquals(Money(200L), money / 5)
        assertEquals(Money(400L), money / 2.5)
    }

    @Test
    fun testUnaryMinus() {
        val money = Money(1000L)
        assertEquals(Money(-1000L), -money)
    }

    @Test(expected = ArithmeticException::class)
    fun testPlusOverflow() {
        val m1 = Money(Long.MAX_VALUE)
        val m2 = Money(1L)
        val result = m1 + m2
    }

    @Test(expected = ArithmeticException::class)
    fun testMinusOverflow() {
        val m1 = Money(Long.MIN_VALUE)
        val m2 = Money(1L)
        val result = m1 - m2
    }

    @Test(expected = ArithmeticException::class)
    fun testTimesOverflow() {
        val m1 = Money(Long.MAX_VALUE / 2 + 10)
        val result = m1 * 2
    }

    @Test(expected = ArithmeticException::class)
    fun testTimesDoubleOverflow() {
        val m1 = Money(Long.MAX_VALUE)
        val result = m1 * 1.5
    }

    @Test(expected = ArithmeticException::class)
    fun testDivZero() {
        val money = Money(100L)
        val result = money / 0.0
    }

    @Test
    fun testCompareTo() {
        val m1 = Money(100L)
        val m2 = Money(200L)
        val m3 = Money(100L)

        assertTrue(m1 < m2)
        assertTrue(m2 > m1)
        assertTrue(m1 == m3)
    }

    @Test
    fun testProperties() {
        assertTrue(Money(100L).isPositive)
        assertFalse(Money(100L).isNegative)
        assertFalse(Money(100L).isZero)

        assertTrue(Money(-100L).isNegative)
        assertFalse(Money(-100L).isPositive)
        assertFalse(Money(-100L).isZero)

        assertTrue(Money.ZERO.isZero)
        assertFalse(Money.ZERO.isPositive)
        assertFalse(Money.ZERO.isNegative)
    }

    @Test
    fun testFormatting() {
        val money = Money(123456L) // ₹1234.56
        // Let's format under US locale to avoid platform symbol differences in assertion
        val formattedUS = money.format(Locale.US)
        assertTrue(formattedUS.contains("1,234.56"))

        val partsUS = money.toFormattedParts(Locale.US)
        assertEquals("56", partsUS.second)
        assertTrue(partsUS.first.contains("1,234."))

        // Also test IN locale format
        val formattedIN = money.format(Locale.forLanguageTag("en-IN"))
        assertTrue(formattedIN.contains("1,234.56"))
    }

    @Test
    fun testParsing() {
        assertEquals(Money(12345L), Money.parseOrNull("123.45"))
        assertEquals(Money(12300L), Money.parseOrNull("123"))
        assertEquals(Money(12345L), Money.parseOrNull("₹123.45"))
        assertEquals(Money(1234567L), Money.parseOrNull("12,345.67"))
        assertEquals(Money(-12345L), Money.parseOrNull("-123.45"))
        assertEquals(Money(-12345L), Money.parseOrNull("-₹123.45"))

        assertNull(Money.parseOrNull("abc"))
        assertNull(Money.parseOrNull("12.34.56"))
    }

    @Test
    fun testParseThrows() {
        val money = Money.parse("123.45")
        assertEquals(Money(12345L), money)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testParseThrowsException() {
        Money.parse("invalid")
    }
}
