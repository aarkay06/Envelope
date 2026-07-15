package com.envelope.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CategoryEntity::class,
        LedgerEventEntity::class,
        CategoryBalanceSnapshotEntity::class,
        MerchantEntity::class,
        TransactionEntity::class,
        TransactionSplitEntity::class,
        ReceivableEntity::class,
        RecurringRuleEntity::class,
        ScheduledExpenseEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class EnvelopeDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun ledgerEventDao(): LedgerEventDao
    abstract fun categoryBalanceSnapshotDao(): CategoryBalanceSnapshotDao
    abstract fun merchantDao(): MerchantDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionSplitDao(): TransactionSplitDao
    abstract fun receivableDao(): ReceivableDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun scheduledExpenseDao(): ScheduledExpenseDao
}
