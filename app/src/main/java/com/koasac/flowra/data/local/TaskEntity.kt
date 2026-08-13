package com.koasac.flowra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room representation of a single task. Stored fully on-device — no network
 * sync, no analytics. `dueDateMillis` is stored as UTC epoch millis at midnight.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val category: String,
    val dueDateMillis: Long?,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
