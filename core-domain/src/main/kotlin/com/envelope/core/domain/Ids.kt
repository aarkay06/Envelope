package com.envelope.core.domain

@JvmInline
value class CategoryId(val value: String) {
    init {
        require(UlidGenerator.isValidUlid(value)) { "Invalid CategoryId (must be a valid ULID): $value" }
    }

    companion object {
        fun generate(): CategoryId = CategoryId(UlidGenerator.nextId())
    }
}

@JvmInline
value class TransactionId(val value: String) {
    init {
        require(UlidGenerator.isValidUlid(value)) { "Invalid TransactionId (must be a valid ULID): $value" }
    }

    companion object {
        fun generate(): TransactionId = TransactionId(UlidGenerator.nextId())
    }
}

@JvmInline
value class EventId(val value: String) {
    init {
        require(UlidGenerator.isValidUlid(value)) { "Invalid EventId (must be a valid ULID): $value" }
    }

    companion object {
        fun generate(): EventId = EventId(UlidGenerator.nextId())
    }
}
