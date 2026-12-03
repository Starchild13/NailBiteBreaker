package com.nailbitebreaker.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nailbitebreaker.core.model.UrgEvent

/**
 * Data Access Object for [UrgEvent] entities.
 */
@Dao
interface UrgEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntity(entity: UrgEventEntity): Long

    @Query("SELECT * FROM urg_events ORDER BY timestamp DESC")
    suspend fun getAllEntities(): List<UrgEventEntity>

    @Query("SELECT * FROM urg_events WHERE timestamp >= :startMs AND timestamp < :endMs")
    suspend fun getBetweenEntities(startMs: Long, endMs: Long): List<UrgEventEntity>

    @Query("DELETE FROM urg_events")
    suspend fun deleteAll(): Int

    suspend fun insert(event: UrgEvent): Long = insertEntity(event.toEntity())

    suspend fun getAll(): List<UrgEvent> = getAllEntities().map { it.toExternalModel() }

    suspend fun getBetween(startMs: Long, endMs: Long): List<UrgEvent> =
        getBetweenEntities(startMs, endMs).map { it.toExternalModel() }
}
