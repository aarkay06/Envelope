package com.envelope.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.json.JsonObject

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["sort_order"], name = "idx_categories_sort_order"),
        Index(value = ["name"], unique = true, name = "idx_categories_name")
    ]
)
data class CategoryEntity(
    @PrimaryKey val id: String, // ULID
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String,
    val icon: String,
    val color: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    val archived: Boolean = false,
    @ColumnInfo(name = "rollover_policy") val rolloverPolicy: String, // e.g. CARRY_OVER, RESET, CAP_AT
    val borrowable: Boolean = true,
    @ColumnInfo(name = "goal_amount") val goalAmount: Long? = null,
    @ColumnInfo(name = "goal_date") val goalDate: String? = null // ISO LocalDate string
)

@Entity(
    tableName = "ledger_events",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"], name = "idx_ledger_category"),
        Index(value = ["groupId"], name = "idx_ledger_group")
    ]
)
data class LedgerEventEntity(
    @PrimaryKey val eventId: String, // ULID
    val categoryId: String,
    val type: String, // LedgerEventType name
    val amount: Long, // signed paise delta
    val timestamp: String, // ISO Instant string
    val groupId: String?, // correlation ID
    val metadata: JsonObject // kotlinx.serialization JsonObject
)

@Entity(
    tableName = "category_balance_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CategoryBalanceSnapshotEntity(
    @PrimaryKey val categoryId: String,
    val balance: Long, // paise
    val lastEventId: String,
    val lastUpdatedAt: String // ISO Instant string
)

@Entity(
    tableName = "merchants",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["vpa"], unique = true, name = "idx_merchants_vpa"),
        Index(value = ["categoryId"], name = "idx_merchants_category")
    ]
)
data class MerchantEntity(
    @PrimaryKey val id: String, // ULID
    val name: String,
    val vpa: String, // UPI VPA
    val categoryId: String?,
    @ColumnInfo(name = "confidence_score") val confidenceScore: Int = 0,
    @ColumnInfo(name = "always_use_category") val alwaysUseCategory: Boolean = false
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = MerchantEntity::class,
            parentColumns = ["id"],
            childColumns = ["merchantId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["status"], name = "idx_transactions_status"),
        Index(value = ["merchantId"], name = "idx_transactions_merchant"),
        Index(value = ["categoryId"], name = "idx_transactions_category")
    ]
)
data class TransactionEntity(
    @PrimaryKey val id: String, // ULID
    val amount: Long, // paise
    val merchantId: String?,
    @ColumnInfo(name = "merchant_vpa") val merchantVpa: String?,
    @ColumnInfo(name = "merchant_name") val merchantName: String,
    val categoryId: String?,
    val status: String, // TransactionStatus enum name
    val timestamp: String, // ISO Instant string
    @ColumnInfo(name = "upi_app_package") val upiAppPackage: String?,
    @ColumnInfo(name = "resolution_source") val resolutionSource: String?,
    val note: String?
)

@Entity(
    tableName = "transaction_splits",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transactionId"], name = "idx_splits_transaction"),
        Index(value = ["categoryId"], name = "idx_splits_category")
    ]
)
data class TransactionSplitEntity(
    @PrimaryKey val id: String, // ULID
    val transactionId: String,
    val categoryId: String,
    val amount: Long // paise
)

@Entity(
    tableName = "receivables",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["transactionId"], name = "idx_receivables_transaction")
    ]
)
data class ReceivableEntity(
    @PrimaryKey val id: String, // ULID
    val transactionId: String?,
    val description: String,
    val amount: Long, // paise
    @ColumnInfo(name = "created_at") val createdAt: String, // ISO Instant string
    @ColumnInfo(name = "settled_at") val settledAt: String?, // ISO Instant string
    val settled: Boolean = false
)

@Entity(
    tableName = "recurring_rules",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"], name = "idx_recurring_rules_category")
    ]
)
data class RecurringRuleEntity(
    @PrimaryKey val id: String, // ULID
    val categoryId: String,
    val amount: Long, // paise
    val frequency: String, // e.g. WEEKLY, MONTHLY
    @ColumnInfo(name = "trigger_day_of_month") val triggerDayOfMonth: Int,
    @ColumnInfo(name = "last_triggered_at") val lastTriggeredAt: String? // ISO Instant string
)

@Entity(
    tableName = "scheduled_expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"], name = "idx_scheduled_expenses_category")
    ]
)
data class ScheduledExpenseEntity(
    @PrimaryKey val id: String, // ULID
    val categoryId: String,
    val amount: Long, // paise
    @ColumnInfo(name = "due_date") val dueDate: String, // ISO LocalDate string
    val description: String,
    @ColumnInfo(name = "auto_reserve") val autoReserve: Boolean = false,
    val status: String // e.g. PENDING, PAID
)
