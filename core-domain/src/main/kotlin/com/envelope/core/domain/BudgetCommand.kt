package com.envelope.core.domain

import java.time.Instant

sealed class BudgetCommand {
    data class InitializeZeroBased(
        val totalBalanceAtInit: Money,
        val allocations: Map<CategoryId, Money>,
        val timestamp: Instant
    ) : BudgetCommand()

    data class Allocate(
        val categoryId: CategoryId,
        val amount: Money,
        val timestamp: Instant
    ) : BudgetCommand()

    data class Reallocate(
        val sourceCategoryId: CategoryId,
        val targetCategoryId: CategoryId,
        val amount: Money,
        val timestamp: Instant
    ) : BudgetCommand()

    data class Borrow(
        val targetCategoryId: CategoryId,
        val amount: Money,
        val timestamp: Instant,
        val groupId: String = UlidGenerator.nextId()
    ) : BudgetCommand()

    data class SetGoal(
        val categoryId: CategoryId,
        val goalAmount: Money,
        val goalDate: String?, // ISO LocalDate
        val timestamp: Instant
    ) : BudgetCommand()

    data class Rollover(
        val categoryId: CategoryId,
        val policy: RolloverPolicy,
        val targetAmount: Money,
        val timestamp: Instant
    ) : BudgetCommand()

    data class Spend(
        val categoryId: CategoryId,
        val amount: Money,
        val timestamp: Instant,
        val groupId: String? = null
    ) : BudgetCommand()

    data class Refund(
        val categoryId: CategoryId,
        val amount: Money,
        val timestamp: Instant,
        val originalTransactionId: String? = null
    ) : BudgetCommand()

    data class Reverse(
        val originalEventId: EventId,
        val timestamp: Instant
    ) : BudgetCommand()
}
