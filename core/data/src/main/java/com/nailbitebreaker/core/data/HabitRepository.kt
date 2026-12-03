package com.nailbitebreaker.core.data

import com.nailbitebreaker.core.database.UrgEventDao
import com.nailbitebreaker.core.model.UrgEvent

/**
 * Single source of truth for all habit data in the application.
 */
class HabitRepository(private val dao: UrgEventDao) {

    suspend fun insertUrge(event: UrgEvent) = dao.insert(event)

    suspend fun getAllUrges(): List<UrgEvent> = dao.getAll()

    suspend fun getUrgesBetween(startMs: Long, endMs: Long): List<UrgEvent> =
        dao.getBetween(startMs, endMs)

    suspend fun clearAll() = dao.deleteAll()
}
