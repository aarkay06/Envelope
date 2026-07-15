package com.envelope.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.time.Instant

class BudgetEngineTest {

    private val targetCat = CategoryId.generate()
    private val cat1 = CategoryId.generate()
    private val cat2 = CategoryId.generate()
    private val catNonBorrowable = CategoryId.generate()

    @Test
    fun testBorrowCalculatesCorrectSplitsAndRanking() {
        val categories = listOf(
            Category(id = targetCat, name = "Food", icon = "", color = "", goalAmount = Money(2000L)),
            Category(id = cat1, name = "Rent", icon = "", color = "", goalAmount = Money(5000L), borrowable = true),
            Category(id = cat2, name = "Shopping", icon = "", color = "", goalAmount = Money(3000L), borrowable = true),
            Category(id = catNonBorrowable, name = "Emergency", icon = "", color = "", goalAmount = Money(10000L), borrowable = false)
        )

        // Balances:
        // cat1 (Rent): balance = 1000, goal = 5000 -> surplus ratio = 0.2
        // cat2 (Shopping): balance = 1500, goal = 3000 -> surplus ratio = 0.5 (should rank higher!)
        // catNonBorrowable: balance = 5000, goal = 10000 -> excluded
        val balances = mapOf(
            cat1 to Money(1000L),
            cat2 to Money(1500L),
            catNonBorrowable to Money(5000L)
        )

        val cmd = BudgetCommand.Borrow(
            targetCategoryId = targetCat,
            amount = Money(1800L),
            timestamp = Instant.now()
        )

        val events = BudgetEngine.calculateBorrow(cmd, categories, balances, emptyMap())

        // Rent (cat1) and Shopping (cat2) should be used.
        // Shopping (cat2) ranks higher, so we borrow its entire balance (1500) first.
        // The remaining 300 is borrowed from Rent (cat1).
        assertEquals(4, events.size)

        // Event 1 & 2: Borrow from cat2 (Shopping)
        val debit1 = events[0]
        assertEquals(cat2, debit1.categoryId)
        assertEquals(-1500L, debit1.amount.paise)
        assertEquals(LedgerEventType.BORROW_DEBIT, debit1.type)

        val credit1 = events[1]
        assertEquals(targetCat, credit1.categoryId)
        assertEquals(1500L, credit1.amount.paise)
        assertEquals(LedgerEventType.BORROW_CREDIT, credit1.type)

        // Event 3 & 4: Borrow from cat1 (Rent)
        val debit2 = events[2]
        assertEquals(cat1, debit2.categoryId)
        assertEquals(-300L, debit2.amount.paise)
        assertEquals(LedgerEventType.BORROW_DEBIT, debit2.type)

        val credit2 = events[3]
        assertEquals(targetCat, credit2.categoryId)
        assertEquals(300L, credit2.amount.paise)
        assertEquals(LedgerEventType.BORROW_CREDIT, credit2.type)
    }

    @Test
    fun testBorrowInsufficientFundsThrows() {
        val categories = listOf(
            Category(id = targetCat, name = "Food", icon = "", color = "", goalAmount = Money(2000L)),
            Category(id = cat1, name = "Rent", icon = "", color = "", goalAmount = Money(5000L), borrowable = true)
        )
        val balances = mapOf(
            cat1 to Money(1000L)
        )

        val cmd = BudgetCommand.Borrow(
            targetCategoryId = targetCat,
            amount = Money(1500L), // Exceeds available 1000
            timestamp = Instant.now()
        )

        try {
            BudgetEngine.calculateBorrow(cmd, categories, balances, emptyMap())
            fail("Expected InsufficientFundsException")
        } catch (e: InsufficientFundsException) {
            // expected
        }
    }

    @Test
    fun testRolloverMonthPolicies() {
        val now = Instant.now()

        // 1. CARRY_OVER: no events
        val cmdCarry = BudgetCommand.Rollover(cat1, RolloverPolicy.CARRY_OVER, Money.ZERO, now)
        val carryEvents = BudgetEngine.calculateRollover(cmdCarry, Money(1200L))
        assertTrue(carryEvents.isEmpty())

        // 2. RESET: sweeps balance to unallocated
        val cmdReset = BudgetCommand.Rollover(cat1, RolloverPolicy.RESET, Money.ZERO, now)
        val resetEvents = BudgetEngine.calculateRollover(cmdReset, Money(1200L))
        assertEquals(2, resetEvents.size)

        val debitReset = resetEvents.find { it.categoryId == cat1 }
        assertEquals(-1200L, debitReset?.amount?.paise)

        val creditReset = resetEvents.find { it.categoryId == LedgerEvent.UNALLOCATED_CATEGORY_ID }
        assertEquals(1200L, creditReset?.amount?.paise)

        // 3. CAP_AT: sweeps excess balance only
        val cmdCap = BudgetCommand.Rollover(cat1, RolloverPolicy.CAP_AT, Money(500L), now)
        val capEvents = BudgetEngine.calculateRollover(cmdCap, Money(1200L))
        assertEquals(2, capEvents.size)

        // Excess is 1200 - 500 = 700
        val debitCap = capEvents.find { it.categoryId == cat1 }
        assertEquals(-700L, debitCap?.amount?.paise)

        val creditCap = capEvents.find { it.categoryId == LedgerEvent.UNALLOCATED_CATEGORY_ID }
        assertEquals(700L, creditCap?.amount?.paise)
    }

    private fun assertTrue(value: Boolean) {
        assertEquals(true, value)
    }
}
