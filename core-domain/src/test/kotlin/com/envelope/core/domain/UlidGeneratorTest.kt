package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UlidGeneratorTest {

    @Test
    fun testLengthAndValidity() {
        val id = UlidGenerator.nextId()
        assertEquals(26, id.length)
        assertTrue(UlidGenerator.isValidUlid(id))
    }

    @Test
    fun testMonotonicity() {
        val id1 = UlidGenerator.nextId()
        val id2 = UlidGenerator.nextId()
        val id3 = UlidGenerator.nextId()

        // Natural sort order of ULID strings should match generation order
        assertTrue(id1 < id2)
        assertTrue(id2 < id3)
    }

    @Test
    fun testIsValidUlidEdgeCases() {
        // Valid ULIDs
        assertTrue(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRV"))
        // Case insensitivity check
        assertTrue(UlidGenerator.isValidUlid("01arz3ndektsv4rrffq61s5qrv"))

        // Invalid lengths
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QR"))
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRVVV"))

        // Invalid first character (must be <= 7 to not overflow 48-bit timestamp)
        assertFalse(UlidGenerator.isValidUlid("81ARZ3NDEKTSV4RRFFQ61S5QRV"))

        // Invalid Crockford Base32 characters (I, L, O, U are excluded)
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRI"))
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRL"))
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRO"))
        assertFalse(UlidGenerator.isValidUlid("01ARZ3NDEKTSV4RRFFQ61S5QRU"))
    }
}
