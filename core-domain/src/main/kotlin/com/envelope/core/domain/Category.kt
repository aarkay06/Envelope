package com.envelope.core.domain

enum class RolloverPolicy {
    CARRY_OVER,
    RESET,
    CAP_AT
}

data class Category(
    val id: CategoryId,
    val name: String,
    val icon: String,
    val color: String,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
    val rolloverPolicy: RolloverPolicy = RolloverPolicy.CARRY_OVER,
    val borrowable: Boolean = true,
    val goalAmount: Money? = null,
    val goalDate: String? = null
)
