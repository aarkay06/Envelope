package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class IdsTest {

    @Test
    fun testGenerateIds() {
        val catId = CategoryId.generate()
        val txId = TransactionId.generate()
        val eventId = EventId.generate()

        assertNotNull(catId.value)
        assertEquals(26, catId.value.length)

        assertNotNull(txId.value)
        assertEquals(26, txId.value.length)

        assertNotNull(eventId.value)
        assertEquals(26, eventId.value.length)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidCategoryId() {
        CategoryId("invalid-id-not-ulid")
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidTransactionId() {
        TransactionId("invalid-id-not-ulid")
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidEventId() {
        EventId("invalid-id-not-ulid")
    }

    @Test
    fun testValidIdWrappers() {
        val rawUlid = UlidGenerator.nextId()
        val catId = CategoryId(rawUlid)
        val txId = TransactionId(rawUlid)
        val eventId = EventId(rawUlid)

        assertEquals(rawUlid, catId.value)
        assertEquals(rawUlid, txId.value)
        assertEquals(rawUlid, eventId.value)
    }
}
