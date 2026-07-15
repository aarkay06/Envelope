package com.envelope.core.database

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class EnvelopeDatabaseTest {

    private lateinit var db: EnvelopeDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var ledgerEventDao: LedgerEventDao
    private lateinit var snapshotDao: CategoryBalanceSnapshotDao
    private lateinit var ledgerRepository: LedgerRepositoryImpl

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, EnvelopeDatabase::class.java).build()
        categoryDao = db.categoryDao()
        ledgerEventDao = db.ledgerEventDao()
        snapshotDao = db.categoryBalanceSnapshotDao()
        ledgerRepository = LedgerRepositoryImpl(db)
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testCategoryInsertAndActiveArchivedSorting() = runBlocking {
        val cat1 = CategoryEntity("cat1", "Food", "🍔", "#B8734A", sortOrder = 2, archived = false, rolloverPolicy = "CARRY_OVER")
        val cat2 = CategoryEntity("cat2", "Rent", "🏠", "#5468C4", sortOrder = 1, archived = false, rolloverPolicy = "RESET")
        val cat3 = CategoryEntity("cat3", "Shopping", "🛍️", "#A9528F", sortOrder = 3, archived = true, rolloverPolicy = "CAP_AT")

        categoryDao.insertCategory(cat1)
        categoryDao.insertCategory(cat2)
        categoryDao.insertCategory(cat3)

        // Active only: ordered by sortOrder -> cat2 (1), cat1 (2)
        val active = categoryDao.getActiveCategories().first()
        assertEquals(2, active.size)
        assertEquals("cat2", active[0].id)
        assertEquals("cat1", active[1].id)

        // All categories: ordered by sortOrder -> cat2 (1), cat1 (2), cat3 (3)
        val all = categoryDao.getAllCategories().first()
        assertEquals(3, all.size)
        assertEquals("cat2", all[0].id)
        assertEquals("cat1", all[1].id)
        assertEquals("cat3", all[2].id)
    }

    @Test
    fun testForeignKeyConstraintsRestrictDeletion() = runBlocking {
        val cat = CategoryEntity("cat1", "Food", "🍔", "#B8734A", sortOrder = 0, archived = false, rolloverPolicy = "CARRY_OVER")
        categoryDao.insertCategory(cat)

        val metadata = buildJsonObject { put("source", "initial_setup") }
        val event = LedgerEventEntity(
            eventId = "evt1",
            categoryId = "cat1",
            type = "ALLOCATE",
            amount = 1000L,
            timestamp = Instant.now().toString(),
            groupId = null,
            metadata = metadata
        )
        ledgerEventDao.insertLedgerEvent(event)

        // Attempting to delete category should fail due to RESTRICT foreign key
        try {
            categoryDao.deleteCategory(cat)
            fail("Should have thrown SQLiteConstraintException due to RESTRICT constraint")
        } catch (e: SQLiteConstraintException) {
            // expected
        }
    }

    @Test
    fun testInsertLedgerEventAndUpdateSnapshotTransaction() = runBlocking {
        val cat = CategoryEntity("cat1", "Food", "🍔", "#B8734A", sortOrder = 0, archived = false, rolloverPolicy = "CARRY_OVER")
        categoryDao.insertCategory(cat)

        val metadata = buildJsonObject { put("key", "val") }
        val event = LedgerEventEntity(
            eventId = "evt1",
            categoryId = "cat1",
            type = "SPEND",
            amount = -300L,
            timestamp = Instant.now().toString(),
            groupId = null,
            metadata = metadata
        )

        ledgerRepository.insertLedgerEventAndUpdateSnapshot(event)

        val snapshot = snapshotDao.getSnapshotByCategoryId("cat1")
        assertNotNull(snapshot)
        assertEquals(-300L, snapshot!!.balance)
        assertEquals("evt1", snapshot.lastEventId)
    }

    @Test
    fun testRebuildSnapshotsFromReplay() = runBlocking {
        val cat1 = CategoryEntity("cat1", "Food", "🍔", "#B8734A", sortOrder = 0, archived = false, rolloverPolicy = "CARRY_OVER")
        val cat2 = CategoryEntity("cat2", "Rent", "🏠", "#5468C4", sortOrder = 1, archived = false, rolloverPolicy = "RESET")
        categoryDao.insertCategory(cat1)
        categoryDao.insertCategory(cat2)

        val metadata = buildJsonObject {}
        val now = Instant.now()
        ledgerEventDao.insertLedgerEvent(LedgerEventEntity("e1", "cat1", "ALLOCATE", 1000L, now.toString(), null, metadata))
        ledgerEventDao.insertLedgerEvent(LedgerEventEntity("e2", "cat1", "SPEND", -200L, now.plusSeconds(1).toString(), null, metadata))
        ledgerEventDao.insertLedgerEvent(LedgerEventEntity("e3", "cat2", "ALLOCATE", 5000L, now.toString(), null, metadata))

        // Trigger manual rebuild
        ledgerRepository.rebuildSnapshotsFromReplay()

        val snap1 = snapshotDao.getSnapshotByCategoryId("cat1")
        val snap2 = snapshotDao.getSnapshotByCategoryId("cat2")

        assertNotNull(snap1)
        assertEquals(800L, snap1!!.balance)
        assertEquals("e2", snap1.lastEventId)

        assertNotNull(snap2)
        assertEquals(5000L, snap2!!.balance)
        assertEquals("e3", snap2.lastEventId)
    }
}
