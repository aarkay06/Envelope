package com.envelope.core.domain

import kotlinx.coroutines.flow.Flow

interface LedgerRepository {
    fun getBalanceProjection(): Flow<Map<CategoryId, Money>>
    suspend fun getBalanceProjectionList(): Map<CategoryId, Money>
    suspend fun insertLedgerEvent(event: LedgerEvent)
    suspend fun getAllLedgerEvents(): List<LedgerEvent>
    suspend fun getCategory(id: CategoryId): Category?
    suspend fun getActiveCategories(): List<Category>
    suspend fun getRecentBorrowCounts(): Map<CategoryId, Int>
}
