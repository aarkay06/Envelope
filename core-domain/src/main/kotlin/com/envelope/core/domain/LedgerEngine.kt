package com.envelope.core.domain

import java.time.Instant

object LedgerEngine {
    fun execute(
        command: BudgetCommand,
        events: List<LedgerEvent>,
        balances: Map<CategoryId, Money>
    ): List<LedgerEvent> {
        return when (command) {
            is BudgetCommand.InitializeZeroBased -> {
                val sum = command.allocations.values.sumOf { it.paise }
                if (sum != command.totalBalanceAtInit.paise) {
                    throw InvariantViolationException("Initial allocations sum ($sum) does not equal total balance (${command.totalBalanceAtInit.paise})")
                }
                val result = mutableListOf<LedgerEvent>()
                result.add(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = LedgerEvent.UNALLOCATED_CATEGORY_ID,
                        type = LedgerEventType.INITIALIZE,
                        amount = command.totalBalanceAtInit,
                        timestamp = command.timestamp
                    )
                )
                val groupId = UlidGenerator.nextId()
                for ((catId, amt) in command.allocations) {
                    if (amt.paise < 0) {
                        throw InvalidCommandException("Allocation amount must be non-negative")
                    }
                    if (amt.isPositive) {
                        result.add(
                            LedgerEvent(
                                eventId = EventId.generate(),
                                categoryId = LedgerEvent.UNALLOCATED_CATEGORY_ID,
                                type = LedgerEventType.REALLOCATE_DEBIT,
                                amount = -amt,
                                timestamp = command.timestamp,
                                groupId = groupId
                            )
                        )
                        result.add(
                            LedgerEvent(
                                eventId = EventId.generate(),
                                categoryId = catId,
                                type = LedgerEventType.REALLOCATE_CREDIT,
                                amount = amt,
                                timestamp = command.timestamp,
                                groupId = groupId
                            )
                        )
                    }
                }
                result
            }
            is BudgetCommand.Allocate -> {
                if (command.amount.paise < 0) {
                    throw InvalidCommandException("Allocation amount must be non-negative")
                }
                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.categoryId,
                        type = LedgerEventType.ALLOCATE,
                        amount = command.amount,
                        timestamp = command.timestamp
                    )
                )
            }
            is BudgetCommand.Reallocate -> {
                if (command.amount.paise < 0) {
                    throw InvalidCommandException("Reallocation amount must be non-negative")
                }
                val sourceBalance = balances[command.sourceCategoryId] ?: Money.ZERO
                if (sourceBalance < command.amount) {
                    throw InsufficientFundsException("Insufficient funds in source category ${command.sourceCategoryId.value} (has ${sourceBalance.paise}, requested ${command.amount.paise})")
                }
                val groupId = UlidGenerator.nextId()
                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.sourceCategoryId,
                        type = LedgerEventType.REALLOCATE_DEBIT,
                        amount = -command.amount,
                        timestamp = command.timestamp,
                        groupId = groupId
                    ),
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.targetCategoryId,
                        type = LedgerEventType.REALLOCATE_CREDIT,
                        amount = command.amount,
                        timestamp = command.timestamp,
                        groupId = groupId
                    )
                )
            }
            is BudgetCommand.Spend -> {
                if (command.amount.paise < 0) {
                    throw InvalidCommandException("Spend amount must be non-negative")
                }
                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.categoryId,
                        type = LedgerEventType.SPEND,
                        amount = -command.amount,
                        timestamp = command.timestamp,
                        groupId = command.groupId
                    )
                )
            }
            is BudgetCommand.Refund -> {
                if (command.amount.paise < 0) {
                    throw InvalidCommandException("Refund amount must be non-negative")
                }
                val meta = if (command.originalTransactionId != null) {
                    mapOf("original_transaction_id" to command.originalTransactionId)
                } else {
                    emptyMap()
                }
                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.categoryId,
                        type = LedgerEventType.REFUND,
                        amount = command.amount,
                        timestamp = command.timestamp,
                        metadata = meta
                    )
                )
            }
            is BudgetCommand.SetGoal -> {
                if (command.goalAmount.paise < 0) {
                    throw InvalidCommandException("Goal amount must be non-negative")
                }
                val meta = mutableMapOf("goal_amount" to command.goalAmount.paise.toString())
                if (command.goalDate != null) {
                    meta["goal_date"] = command.goalDate
                }
                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = command.categoryId,
                        type = LedgerEventType.SET_GOAL,
                        amount = Money.ZERO,
                        timestamp = command.timestamp,
                        metadata = meta
                    )
                )
            }
            is BudgetCommand.Reverse -> {
                val originalEvent = events.find { it.eventId == command.originalEventId }
                    ?: throw InvalidCommandException("Original event ${command.originalEventId.value} not found")
                
                if (originalEvent.type == LedgerEventType.REVERSAL) {
                    throw InvalidCommandException("Cannot reverse a reversal event")
                }
                
                val alreadyReversed = events.any { 
                    it.type == LedgerEventType.REVERSAL && 
                    it.metadata["reversed_event_id"] == command.originalEventId.value 
                }
                if (alreadyReversed) {
                    throw InvalidCommandException("Event ${command.originalEventId.value} has already been reversed")
                }

                listOf(
                    LedgerEvent(
                        eventId = EventId.generate(),
                        categoryId = originalEvent.categoryId,
                        type = LedgerEventType.REVERSAL,
                        amount = -originalEvent.amount,
                        timestamp = command.timestamp,
                        metadata = mapOf("reversed_event_id" to originalEvent.eventId.value)
                    )
                )
            }
            is BudgetCommand.Borrow -> {
                throw InvalidCommandException("Use BudgetEngine.calculateBorrow to translate a Borrow command")
            }
            is BudgetCommand.Rollover -> {
                throw InvalidCommandException("Use BudgetEngine.calculateRollover to translate a Rollover command")
            }
        }
    }
}
