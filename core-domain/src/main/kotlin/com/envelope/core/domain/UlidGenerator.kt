package com.envelope.core.domain

import java.security.SecureRandom

object UlidGenerator {
    private val CHARS = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray()
    private val random = SecureRandom()

    // State for monotonicity
    private var lastTimestamp = -1L
    private val lastEntropy = ByteArray(10) // 80 bits = 10 bytes

    @Synchronized
    fun nextId(): String {
        val now = System.currentTimeMillis()
        if (now == lastTimestamp) {
            // Increment the entropy
            var carry = true
            for (i in 9 downTo 0) {
                if (carry) {
                    val value = (lastEntropy[i].toInt() and 0xFF) + 1
                    lastEntropy[i] = value.toByte()
                    carry = value > 0xFF
                }
            }
            if (carry) {
                // If 80-bit entropy overflowed in a single millisecond (which is virtually impossible),
                // spin until the next millisecond.
                var nextTime = System.currentTimeMillis()
                while (nextTime <= now) {
                    nextTime = System.currentTimeMillis()
                }
                return nextIdInternal(nextTime)
            }
        } else {
            lastTimestamp = now
            random.nextBytes(lastEntropy)
        }
        
        return format(lastTimestamp, lastEntropy)
    }

    private fun nextIdInternal(now: Long): String {
        lastTimestamp = now
        random.nextBytes(lastEntropy)
        return format(now, lastEntropy)
    }

    private fun format(timestamp: Long, entropy: ByteArray): String {
        val buffer = CharArray(26)
        
        // Encode Timestamp (48 bits -> 10 chars)
        var tempTime = timestamp
        for (i in 9 downTo 0) {
            buffer[i] = CHARS[(tempTime and 31).toInt()]
            tempTime = tempTime ushr 5
        }

        // Encode Entropy (80 bits = 10 bytes -> 16 chars)
        for (i in 0 until 16) {
            val bitOffset = i * 5
            val byteOffset = bitOffset / 8
            val bitShift = 8 - (bitOffset % 8) - 5
            
            val value = if (bitShift >= 0) {
                ((entropy[byteOffset].toInt() and 0xFF) ushr bitShift) and 31
            } else {
                // Spans across two bytes
                val byte1 = (entropy[byteOffset].toInt() and 0xFF) shl -bitShift
                val byte2 = if (byteOffset + 1 < 10) {
                    (entropy[byteOffset + 1].toInt() and 0xFF) ushr (8 + bitShift)
                } else {
                    0
                }
                (byte1 or byte2) and 31
            }
            buffer[10 + i] = CHARS[value]
        }

        return String(buffer)
    }

    fun isValidUlid(id: String): Boolean {
        if (id.length != 26) return false
        val firstChar = id[0]
        if (firstChar !in '0'..'7') return false
        return id.all { char ->
            val upper = char.uppercaseChar()
            upper in '0'..'9' || (upper in 'A'..'Z' && upper != 'I' && upper != 'L' && upper != 'O' && upper != 'U')
        }
    }
}
