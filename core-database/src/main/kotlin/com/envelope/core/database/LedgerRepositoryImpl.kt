package com.envelope.core.database

import androidx.room.withTransaction
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepositoryImpl @Inject constructor(
    private val db: EnvelopeDatabase
) {
    private val ledgerEventDao = db.ledgerEventDao()
    private val snapshotDao = db.categoryBalanceSnapshotDao()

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
