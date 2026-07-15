package com.envelope.core.database

import androidx.room.withTransaction
import com.envelope.core.domain.Category
import com.envelope.core.domain.CategoryId
import com.envelope.core.domain.EventId
import com.envelope.core.domain.LedgerEvent
import com.envelope.core.domain.LedgerEventType
import com.envelope.core.domain.LedgerRepository
import com.envelope.core.domain.Money
import com.envelope.core.domain.RolloverPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepositoryImpl @Inject constructor(
    private val db: EnvelopeDatabase
) : LedgerRepository {
    private val ledgerEventDao = db.ledgerEventDao()
    private val snapshotDao = db.categoryBalanceSnapshotDao()
    private val categoryDao = db.categoryDao()

    override fun getBalanceProjection(): Flow<Map<CategoryId, Money>> {
        return snapshotDao.getAllSnapshots().map { list ->
            list.associate { CategoryId(it.categoryId) to Money(it.balance) }
        }
    }

    override suspend fun getBalanceProjectionList(): Map<CategoryId, Money> {
        return snapshotDao.getAllSnapshotsList().associate {
            CategoryId(it.categoryId) to Money(it.balance)
        }
    }

    override suspend fun insertLedgerEvent(event: LedgerEvent) {
        db.withTransaction {
            val entity = LedgerEventEntity(
                eventId = event.eventId.value,
                categoryId = event.categoryId.value,
                type = event.type.name,
                amount = event.amount.paise,
                timestamp = event.timestamp.toString(),
                groupId = event.groupId,
                metadata = buildJsonObject {
                    event.metadata.forEach { (k, v) ->
                        put(k, v)
                    }
                }
            )

            ledgerEventDao.insertLedgerEvent(entity)

            val currentSnapshot = snapshotDao.getSnapshotByCategoryId(event.categoryId.value)
            val currentBalance = currentSnapshot?.balance ?: 0L
            val newBalance = currentBalance + event.amount.paise

            snapshotDao.upsertSnapshot(
                CategoryBalanceSnapshotEntity(
                    categoryId = event.categoryId.value,
                    balance = newBalance,
                    lastEventId = event.eventId.value,
                    lastUpdatedAt = event.timestamp.toString()
                )
            )
        }
    }

    override suspend fun getAllLedgerEvents(): List<LedgerEvent> {
        return ledgerEventDao.getAllLedgerEventsList().map { entity ->
            val metadataMap = entity.metadata.mapValues { (_, value) -> value.jsonPrimitive.content }
            LedgerEvent(
                eventId = EventId(entity.eventId),
                categoryId = CategoryId(entity.categoryId),
                type = LedgerEventType.valueOf(entity.type),
                amount = Money(entity.amount),
                timestamp = Instant.parse(entity.timestamp),
                groupId = entity.groupId,
                metadata = metadataMap
            )
        }
    }

    override suspend fun getCategory(id: CategoryId): Category? {
        return categoryDao.getCategoryById(id.value)?.let { entity ->
            Category(
                id = CategoryId(entity.id),
                name = entity.name,
                icon = entity.icon,
                color = entity.color,
                sortOrder = entity.sortOrder,
                archived = entity.archived,
                rolloverPolicy = RolloverPolicy.valueOf(entity.rolloverPolicy),
                borrowable = entity.borrowable,
                goalAmount = entity.goalAmount?.let { Money(it) },
                goalDate = entity.goalDate
            )
        }
    }

    override suspend fun getActiveCategories(): List<Category> {
        return categoryDao.getActiveCategories().first().map { entity ->
            Category(
                id = CategoryId(entity.id),
                name = entity.name,
                icon = entity.icon,
                color = entity.color,
                sortOrder = entity.sortOrder,
                archived = entity.archived,
                rolloverPolicy = RolloverPolicy.valueOf(entity.rolloverPolicy),
                borrowable = entity.borrowable,
                goalAmount = entity.goalAmount?.let { Money(it) },
                goalDate = entity.goalDate
            )
        }
    }

    override suspend fun getRecentBorrowCounts(): Map<CategoryId, Int> {
        val events = ledgerEventDao.getAllLedgerEventsList()
        return events.filter { it.type == LedgerEventType.BORROW_DEBIT.name }
            .groupBy { CategoryId(it.categoryId) }
            .mapValues { it.value.size }
    }

    suspend fun insertLedgerEventAndUpdateSnapshot(event: LedgerEventEntity) {
        db.withTransaction {
            ledgerEventDao.insertLedgerEvent(event)

            val currentSnapshot = snapshotDao.getSnapshotByCategoryId(event.categoryId)
            val currentBalance = currentSnapshot?.balance ?: 0L
            val newBalance = currentBalance + event.amount

            snapshotDao.upsertSnapshot(
                CategoryBalanceSnapshotEntity(
                    categoryId = event.categoryId,
                    balance = newBalance,
                    lastEventId = event.eventId,
                    lastUpdatedAt = event.timestamp
                )
            )
        }
    }

    suspend fun rebuildSnapshotsFromReplay() {
        db.withTransaction {
            snapshotDao.clearSnapshots()

            val allEvents = ledgerEventDao.getAllLedgerEventsList()

            val balances = mutableMapOf<String, Long>()
            val lastEvents = mutableMapOf<String, String>()
            val lastTimestamps = mutableMapOf<String, String>()

            for (event in allEvents) {
                val current = balances[event.categoryId] ?: 0L
                balances[event.categoryId] = current + event.amount
                lastEvents[event.categoryId] = event.eventId
                lastTimestamps[event.categoryId] = event.timestamp
            }

            for ((categoryId, balance) in balances) {
                snapshotDao.upsertSnapshot(
                    CategoryBalanceSnapshotEntity(
                        categoryId = categoryId,
                        balance = balance,
                        lastEventId = lastEvents[categoryId] ?: "",
                        lastUpdatedAt = lastTimestamps[categoryId] ?: Instant.now().toString()
                    )
                )
            }
        }
    }
}
