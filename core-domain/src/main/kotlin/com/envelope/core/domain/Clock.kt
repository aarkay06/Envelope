package com.envelope.core.domain

import java.time.Duration
import java.time.Instant

interface Clock {
    fun now(): Instant
    fun nowEpochMilli(): Long = now().toEpochMilli()
}

class SystemClock : Clock {
    override fun now(): Instant = Instant.now()
}

class TestClock(private var instant: Instant) : Clock {
    override fun now(): Instant = instant

    fun setNow(newInstant: Instant) {
        instant = newInstant
    }

    fun advanceBy(duration: Duration) {
        instant = instant.plus(duration)
    }
}
