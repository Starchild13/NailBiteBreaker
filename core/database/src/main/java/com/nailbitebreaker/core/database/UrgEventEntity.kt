package com.nailbitebreaker.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nailbitebreaker.core.model.UrgEvent

/**
 * Room database entity representing a single nail-biting urge event.
 */
@Entity(tableName = "urg_events")
data class UrgEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val trigger: String,
    val resolved: Boolean
)

fun UrgEventEntity.toExternalModel() = UrgEvent(
    id = id,
    timestamp = timestamp,
    trigger = trigger,
    resolved = resolved
)

fun UrgEvent.toEntity() = UrgEventEntity(
    id = id,
    timestamp = timestamp,
    trigger = trigger,
    resolved = resolved
)
