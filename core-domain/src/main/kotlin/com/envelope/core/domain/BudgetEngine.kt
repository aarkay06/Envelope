package com.envelope.core.domain

object BudgetEngine {

    private data class Candidate(
        val id: CategoryId,
        val balance: Money,
        val score: Double
    )

    fun calculateBorrow(
        cmd: BudgetCommand.Borrow,
        categories: List<Category>,
        balances: Map<CategoryId, Money>,
        borrowCounts: Map<CategoryId, Int>
    ): List<LedgerEvent> {
        if (cmd.amount.paise <= 0L) {
            throw InvalidCommandException("Borrow amount must be greater than zero")
        }

        val candidates = categories
            .filter { it.id != cmd.targetCategoryId && !it.archived && it.borrowable && it.id != LedgerEvent.UNALLOCATED_CATEGORY_ID }
            .map { category ->
                val balance = balances[category.id] ?: Money.ZERO
                val goal = category.goalAmount ?: Money(1L)
                val goalPaise = if (goal.paise <= 0L) 1L else goal.paise
                val ratio = balance.paise.toDouble() / goalPaise.toDouble()
                val count = borrowCounts[category.id] ?: 0
                val score = ratio * (1.0 + count.toDouble())
                Candidate(category.id, balance, score)
            }
            .filter { it.balance.isPositive }
            .sortedByDescending { it.score }

        val totalAvailable = candidates.sumOf { it.balance.paise }
        if (totalAvailable < cmd.amount.paise) {
            throw InsufficientFundsException(
                "Insufficient borrowable surplus (available: $totalAvailable paise) to cover shortfall of ${cmd.amount.paise} paise"
            )
        }

        var remainingShortfall = cmd.amount.paise
        val events = mutableListOf<LedgerEvent>()

        for (candidate in candidates) {
            if (remainingShortfall <= 0L) break
            val borrowAmountPaise = minOf(candidate.balance.paise, remainingShortfall)
            if (borrowAmountPaise > 0L) {
                val borrowAmount = Money(borrowAmountPaise)
                events.add(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = candidate.id,
                        type = LedgerEventType.BORROW_DEBIT,
                        amount = -borrowAmount,
                        timestamp = cmd.timestamp,
                        groupId = cmd.groupId
                    )
                )
                events.add(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = cmd.targetCategoryId,
                        type = LedgerEventType.BORROW_CREDIT,
                        amount = borrowAmount,
                        timestamp = cmd.timestamp,
                        groupId = cmd.groupId
                    )
                )
                remainingShortfall -= borrowAmountPaise
            }
        }

        if (remainingShortfall > 0L) {
            throw InsufficientFundsException("Failed to satisfy borrow shortfall of ${cmd.amount.paise} paise")
        }

        return events
    }

    fun calculateRollover(
        cmd: BudgetCommand.Rollover,
        currentBalance: Money
    ): List<LedgerEvent> {
        val events = mutableListOf<LedgerEvent>()
        when (cmd.policy) {
            RolloverPolicy.CARRY_OVER -> {
                // Balance remains in envelope
            }
            RolloverPolicy.RESET -> {
                if (currentBalance.isPositive) {
                    val groupId = UlidGenerator.nextId()
                    events.add(
                        LedgerEvent(
                            eventId = EventId.generate(),
                            categoryId = cmd.categoryId,
                            type = LedgerEventType.ROLLOVER,
                            amount = -currentBalance,
                            timestamp = cmd.timestamp,
                            groupId = groupId
                        )
                    )
                    events.add(
                        LedgerEvent(
                            eventId = EventId.generate(),
                            categoryId = LedgerEvent.UNALLOCATED_CATEGORY_ID,
                            type = LedgerEventType.ROLLOVER,
                            amount = currentBalance,
                            timestamp = cmd.timestamp,
                            groupId = groupId
                        )
                    )
                }
            }
            RolloverPolicy.CAP_AT -> {
                if (currentBalance > cmd.targetAmount) {
                    val excess = currentBalance - cmd.targetAmount
                    val groupId = UlidGenerator.nextId()
                    events.add(
                        LedgerEvent(
                            eventId = EventId.generate(),
                            categoryId = cmd.categoryId,
                            type = LedgerEventType.ROLLOVER,
                            amount = -excess,
                            timestamp = cmd.timestamp,
                            groupId = groupId
                        )
                    )
                    events.add(
                        LedgerEvent(
                            eventId = EventId.generate(),
                            categoryId = LedgerEvent.UNALLOCATED_CATEGORY_ID,
                            type = LedgerEventType.ROLLOVER,
                            amount = excess,
                            timestamp = cmd.timestamp,
                            groupId = groupId
                        )
                    )
                }
            }
        }
        return events
    }
}
