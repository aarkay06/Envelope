package com.envelope.core.domain

import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

@JvmInline
value class Money(val paise: Long) : Comparable<Money> {

    operator fun plus(other: Money): Money {
        return Money(Math.addExact(this.paise, other.paise))
    }

    operator fun minus(other: Money): Money {
        return Money(Math.subtractExact(this.paise, other.paise))
    }

    operator fun times(factor: Int): Money {
        return Money(Math.multiplyExact(this.paise, factor.toLong()))
    }

    operator fun times(factor: Long): Money {
        return Money(Math.multiplyExact(this.paise, factor))
    }

    operator fun times(factor: Double): Money {
        val result = this.paise.toDouble() * factor
        if (result > Long.MAX_VALUE || result < Long.MIN_VALUE || result.isNaN()) {
            throw ArithmeticException("Money multiplication overflow or invalid result")
        }
        return Money(result.toLong())
    }

    operator fun div(factor: Int): Money {
        return Money(this.paise / factor)
    }

    operator fun div(factor: Double): Money {
        val result = this.paise.toDouble() / factor
        if (result.isNaN() || result.isInfinite()) {
            throw ArithmeticException("Money division by zero or invalid result")
        }
        return Money(result.toLong())
    }

    operator fun unaryMinus(): Money {
        return Money(Math.negateExact(this.paise))
    }

    override fun compareTo(other: Money): Int {
        return this.paise.compareTo(other.paise)
    }

    val isPositive: Boolean get() = paise > 0
    val isNegative: Boolean get() = paise < 0
    val isZero: Boolean get() = paise == 0L

    companion object {
        val ZERO = Money(0L)

        fun parseOrNull(input: String): Money? {
            val cleaned = input.trim()
                .replace(Regex("[^\\d.\\-]"), "") // keep digits, minus, and dot
            if (cleaned.isEmpty()) return null

            val parts = cleaned.split('.')
            if (parts.size > 2) return null

            val rupeesStr = parts[0]
            val paiseStr = parts.getOrNull(1) ?: "00"

            val rupees = rupeesStr.toLongOrNull() ?: return null
            val paddedPaiseStr = if (paiseStr.length > 2) {
                paiseStr.substring(0, 2)
            } else {
                paiseStr.padEnd(2, '0')
            }
            val paise = paddedPaiseStr.toLongOrNull() ?: return null

            val totalPaise = if (rupees < 0 || rupeesStr.startsWith("-")) {
                rupees * 100 - paise
            } else {
                rupees * 100 + paise
            }
            return Money(totalPaise)
        }

        fun parse(input: String): Money {
            return parseOrNull(input) ?: throw IllegalArgumentException("Invalid Money format: $input")
        }
    }
}

fun Money.format(locale: Locale = Locale.forLanguageTag("en-IN")): String {
    val formatter = NumberFormat.getCurrencyInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return formatter.format(paise / 100.0)
}

fun Money.toFormattedParts(locale: Locale = Locale.forLanguageTag("en-IN")): Pair<String, String> {
    val formatted = this.format(locale)
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    val separatorIndex = formatted.lastIndexOf(separator)
    return if (separatorIndex != -1) {
        Pair(formatted.substring(0, separatorIndex + 1), formatted.substring(separatorIndex + 1))
    } else {
        Pair(formatted, "00")
    }
}
