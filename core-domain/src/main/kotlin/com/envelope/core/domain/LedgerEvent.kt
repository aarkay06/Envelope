package com.envelope.core.domain

import java.time.Instant

enum class LedgerEventType {
    INITIALIZE,
    ALLOCATE,
    REALLOCATE_DEBIT,
    REALLOCATE_CREDIT,
    BORROW_DEBIT,
    BORROW_CREDIT,
    SPEND,
    REFUND,
    REVERSAL,
    SET_GOAL,
    ROLLOVER
}

data class LedgerEvent(
    val eventId: EventId,
    val categoryId: CategoryId,
    val type: LedgerEventType,
    val amount: Money, // signed paise delta
    val timestamp: Instant,
    val groupId: String? = null,
    val metadata: Map<String, String> = emptyMap()
) {
    companion object {
        val UNALLOCATED_CATEGORY_ID = CategoryId("01F00000000000000000000000")
    }
}
