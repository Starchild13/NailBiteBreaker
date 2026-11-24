package com.nailbitebreaker.data

import com.nailbitebreaker.core.data.HabitRepository
import com.nailbitebreaker.core.database.UrgEventDao
import com.nailbitebreaker.core.model.UrgEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HabitRepositoryTest {

    private lateinit var dao: UrgEventDao
    private lateinit var repository: HabitRepository

    @Before
    fun setup() {
        dao = mock()
        repository = HabitRepository(dao)
    }

    @Test
    fun `insertUrge calls dao insert`() = runTest {
        val event = UrgEvent(id = 1, timestamp = 1000L, trigger = "Stress", resolved = false)
        whenever(dao.insert(event)).thenReturn(1L)

        val rowId = repository.insertUrge(event)
        assertEquals(1L, rowId)
    }

    @Test
    fun `getAllUrges returns list from dao`() = runTest {
        val events = listOf(
            UrgEvent(id = 1, timestamp = 2000L, trigger = "Boredom", resolved = false),
            UrgEvent(id = 2, timestamp = 1000L, trigger = "Stress", resolved = false)
        )
        whenever(dao.getAll()).thenReturn(events)

        val result = repository.getAllUrges()
        assertEquals(2, result.size)
        assertEquals("Boredom", result[0].trigger)
    }

    @Test
    fun `getUrgesBetween returns filtered list from dao`() = runTest {
        val events = listOf(
            UrgEvent(id = 1, timestamp = 1500L, trigger = "Stress", resolved = false)
        )
        whenever(dao.getBetween(1000L, 2000L)).thenReturn(events)

        val result = repository.getUrgesBetween(1000L, 2000L)
        assertEquals(1, result.size)
        assertEquals("Stress", result[0].trigger)
    }

    @Test
    fun `clearAll calls dao deleteAll`() = runTest {
        whenever(dao.deleteAll()).thenReturn(5)

        val deletedCount = repository.clearAll()
        assertEquals(5, deletedCount)
    }
}
