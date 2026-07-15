package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EitherTest {

    @Test
    fun testRight() {
        val either: Either<String, Int> = Either.Right(42)

        assertTrue(either.isRight)
        assertFalse(either.isLeft)

        val result = either.fold(
            onLeft = { "Error: $it" },
            onRight = { "Success: $it" }
        )
        assertEquals("Success: 42", result)
    }

    @Test
    fun testLeft() {
        val either: Either<String, Int> = Either.Left("Failure")

        assertTrue(either.isLeft)
        assertFalse(either.isRight)

        val result = either.fold(
            onLeft = { "Error: $it" },
            onRight = { "Success: $it" }
        )
        assertEquals("Error: Failure", result)
    }

    @Test
    fun testMap() {
        val either: Either<String, Int> = Either.Right(21)
        val mapped = either.map { it * 2 }

        assertTrue(mapped.isRight)
        assertEquals(Either.Right(42), mapped)

        val errorEither: Either<String, Int> = Either.Left("Error")
        val errorMapped = errorEither.map { it * 2 }

        assertTrue(errorMapped.isLeft)
        assertEquals(Either.Left("Error"), errorMapped)
    }

    @Test
    fun testMapLeft() {
        val either: Either<String, Int> = Either.Left("fail")
        val mapped = either.mapLeft { it.uppercase() }

        assertTrue(mapped.isLeft)
        assertEquals(Either.Left("FAIL"), mapped)
    }

    @Test
    fun testFlatMap() {
        val either: Either<String, Int> = Either.Right(21)
        val flatMapped = either.flatMap { Either.Right(it * 2) }

        assertTrue(flatMapped.isRight)
        assertEquals(Either.Right(42), flatMapped)

        val errorMapped = either.flatMap { Either.Left("failed computation") }
        assertTrue(errorMapped.isLeft)
        assertEquals(Either.Left("failed computation"), errorMapped)
    }
}
