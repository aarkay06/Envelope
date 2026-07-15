package com.envelope.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class CategorySum(
    val categoryId: String,
    val totalAmount: Long
)

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY sort_order ASC")
    fun getActiveCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sort_order ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: CategoryEntity)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Upsert
    suspend fun upsertCategory(category: CategoryEntity)
}

@Dao
interface LedgerEventDao {
    @Query("SELECT * FROM ledger_events ORDER BY timestamp DESC")
    fun getAllLedgerEvents(): Flow<List<LedgerEventEntity>>

    @Query("SELECT * FROM ledger_events WHERE categoryId = :categoryId ORDER BY timestamp DESC")
    fun getLedgerEventsForCategory(categoryId: String): Flow<List<LedgerEventEntity>>

    @Query("SELECT categoryId, SUM(amount) as totalAmount FROM ledger_events GROUP BY categoryId")
    fun sumByCategory(): Flow<List<CategorySum>>

    @Query("SELECT categoryId, SUM(amount) as totalAmount FROM ledger_events WHERE timestamp >= :start AND timestamp <= :end GROUP BY categoryId")
    fun sumByCategoryAndDateRange(start: String, end: String): Flow<List<CategorySum>>

    @Query("SELECT * FROM ledger_events ORDER BY timestamp ASC")
    suspend fun getAllLedgerEventsList(): List<LedgerEventEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLedgerEvent(event: LedgerEventEntity)
}

@Dao
interface CategoryBalanceSnapshotDao {
    @Query("SELECT * FROM category_balance_snapshots")
    fun getAllSnapshots(): Flow<List<CategoryBalanceSnapshotEntity>>

    @Query("SELECT * FROM category_balance_snapshots WHERE categoryId = :categoryId")
    suspend fun getSnapshotByCategoryId(categoryId: String): CategoryBalanceSnapshotEntity?

    @Query("SELECT * FROM category_balance_snapshots")
    suspend fun getAllSnapshotsList(): List<CategoryBalanceSnapshotEntity>

    @Upsert
    suspend fun upsertSnapshot(snapshot: CategoryBalanceSnapshotEntity)

    @Query("DELETE FROM category_balance_snapshots")
    suspend fun clearSnapshots()
}

@Dao
interface MerchantDao {
    @Query("SELECT * FROM merchants")
    fun getAllMerchants(): Flow<List<MerchantEntity>>

    @Query("SELECT * FROM merchants WHERE id = :id")
    suspend fun getMerchantById(id: String): MerchantEntity?

    @Query("SELECT * FROM merchants WHERE vpa = :vpa LIMIT 1")
    suspend fun getMerchantByVpa(vpa: String): MerchantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMerchant(merchant: MerchantEntity)

    @Update
    suspend fun updateMerchant(merchant: MerchantEntity)

    @Delete
    suspend fun deleteMerchant(merchant: MerchantEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE status = :status ORDER BY timestamp DESC")
    fun getTransactionsByStatus(status: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
}

@Dao
interface TransactionSplitDao {
    @Query("SELECT * FROM transaction_splits WHERE transactionId = :transactionId")
    fun getSplitsForTransaction(transactionId: String): Flow<List<TransactionSplitEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSplit(split: TransactionSplitEntity)

    @Delete
    suspend fun deleteSplit(split: TransactionSplitEntity)
}

@Dao
interface ReceivableDao {
    @Query("SELECT * FROM receivables ORDER BY created_at DESC")
    fun getAllReceivables(): Flow<List<ReceivableEntity>>

    @Query("SELECT * FROM receivables WHERE settled = 0 ORDER BY created_at DESC")
    fun getUnsettledReceivables(): Flow<List<ReceivableEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReceivable(receivable: ReceivableEntity)

    @Update
    suspend fun updateReceivable(receivable: ReceivableEntity)
}

@Dao
interface RecurringRuleDao {
    @Query("SELECT * FROM recurring_rules")
    fun getAllRules(): Flow<List<RecurringRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRule(rule: RecurringRuleEntity)

    @Update
    suspend fun updateRule(rule: RecurringRuleEntity)

    @Delete
    suspend fun deleteRule(rule: RecurringRuleEntity)
}

@Dao
interface ScheduledExpenseDao {
    @Query("SELECT * FROM scheduled_expenses ORDER BY due_date ASC")
    fun getAllExpenses(): Flow<List<ScheduledExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: ScheduledExpenseEntity)

    @Update
    suspend fun updateExpense(expense: ScheduledExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ScheduledExpenseEntity)
}
