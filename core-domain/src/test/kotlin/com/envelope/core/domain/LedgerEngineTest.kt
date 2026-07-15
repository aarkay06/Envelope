package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.time.Instant

class LedgerEngineTest {

    private val cat1 = CategoryId.generate()
    private val cat2 = CategoryId.generate()

    @Test
    fun testInitializeZeroBasedSuccess() {
        val cmd = BudgetCommand.InitializeZeroBased(
            totalBalanceAtInit = Money(10000L),
            allocations = mapOf(
                cat1 to Money(3000L),
                cat2 to Money(7000L)
            ),
            timestamp = Instant.now()
        )

        val events = LedgerEngine.execute(cmd, emptyList(), emptyMap())

        // Expects: 1 INITIALIZE event + 2 sets of REALLOCATE_DEBIT/CREDIT events (total 5 events)
        assertEquals(5, events.size)
        
        val initEvent = events.find { it.type == LedgerEventType.INITIALIZE }
        assertEquals(Money(10000L), initEvent?.amount)
        assertEquals(LedgerEvent.UNALLOCATED_CATEGORY_ID, initEvent?.categoryId)

        val debitEvents = events.filter { it.type == LedgerEventType.REALLOCATE_DEBIT }
        assertEquals(2, debitEvents.size)
        assertEquals(-3000L, debitEvents[0].amount.paise)
        assertEquals(-7000L, debitEvents[1].amount.paise)
    }

    @Test
    fun testInitializeZeroBasedMismatchThrows() {
        val cmd = BudgetCommand.InitializeZeroBased(
            totalBalanceAtInit = Money(10000L),
            allocations = mapOf(
                cat1 to Money(3000L),
                cat2 to Money(6000L) // Sum = 9000L, mismatched
            ),
            timestamp = Instant.now()
        )

        try {
            LedgerEngine.execute(cmd, emptyList(), emptyMap())
            fail("Expected InvariantViolationException")
        } catch (e: InvariantViolationException) {
            // expected
        }
    }

    @Test
    fun testReallocateSuccessAndInsufficientFunds() {
        val balances = mapOf(
            cat1 to Money(500L),
            cat2 to Money(1000L)
        )

        val cmdSuccess = BudgetCommand.Reallocate(
            sourceCategoryId = cat1,
            targetCategoryId = cat2,
            amount = Money(300L),
            timestamp = Instant.now()
        )

        val events = LedgerEngine.execute(cmdSuccess, emptyList(), balances)
        assertEquals(2, events.size)
        assertEquals(LedgerEventType.REALLOCATE_DEBIT, events[0].type)
        assertEquals(-300L, events[0].amount.paise)
        assertEquals(LedgerEventType.REALLOCATE_CREDIT, events[1].type)
        assertEquals(300L, events[1].amount.paise)

        // Test failure (insufficient funds)
        val cmdFail = BudgetCommand.Reallocate(
            sourceCategoryId = cat1,
            targetCategoryId = cat2,
            amount = Money(600L),
            timestamp = Instant.now()
        )

        try {
            LedgerEngine.execute(cmdFail, emptyList(), balances)
            fail("Expected InsufficientFundsException")
        } catch (e: InsufficientFundsException) {
            // expected
        }
    }

    @Test
    fun testSpendAndRefund() {
        val spendCmd = BudgetCommand.Spend(
            categoryId = cat1,
            amount = Money(400L),
            timestamp = Instant.now()
        )
        val spendEvents = LedgerEngine.execute(spendCmd, emptyList(), emptyMap())
        assertEquals(1, spendEvents.size)
        assertEquals(LedgerEventType.SPEND, spendEvents[0].type)
        assertEquals(-400L, spendEvents[0].amount.paise)

        val refundCmd = BudgetCommand.Refund(
            categoryId = cat1,
            amount = Money(200L),
            timestamp = Instant.now()
        )
        val refundEvents = LedgerEngine.execute(refundCmd, emptyList(), emptyMap())
        assertEquals(1, refundEvents.size)
        assertEquals(LedgerEventType.REFUND, refundEvents[0].type)
        assertEquals(200L, refundEvents[0].amount.paise)
    }

    @Test
    fun testReversalLogicAndGuards() {
        val originalEventId = EventId.generate()
        val originalEvent = LedgerEvent(
            eventId = originalEventId,
            categoryId = cat1,
            type = LedgerEventType.SPEND,
            amount = Money(-500L),
            timestamp = Instant.now()
        )

        val history = listOf(originalEvent)

        val reverseCmd = BudgetCommand.Reverse(
            originalEventId = originalEventId,
            timestamp = Instant.now()
        )

        val events = LedgerEngine.execute(reverseCmd, history, emptyMap())
        assertEquals(1, events.size)
        assertEquals(LedgerEventType.REVERSAL, events[0].type)
        assertEquals(500L, events[0].amount.paise)
        assertEquals(originalEventId.value, events[0].metadata["reversed_event_id"])

        // Guard against double reversal
        val historyWithReversal = history + events[0]
        try {
            LedgerEngine.execute(reverseCmd, historyWithReversal, emptyMap())
            fail("Expected InvalidCommandException due to double reversal guard")
        } catch (e: InvalidCommandException) {
            // expected
        }

        // Guard against reversing a reversal
        val reverseReversalCmd = BudgetCommand.Reverse(
            originalEventId = events[0].eventId,
            timestamp = Instant.now()
        )
        try {
            LedgerEngine.execute(reverseReversalCmd, historyWithReversal, emptyMap())
            fail("Expected InvalidCommandException due to reversing-a-reversal guard")
        } catch (e: InvalidCommandException) {
            // expected
        }
    }
}
