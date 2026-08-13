package com.koasac.flowra.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    /**
     * Single source of truth for the task list.
     *
     * Sort order:
     *  1. Pending tasks first (isCompleted ASC).
     *  2. Within each bucket, tasks WITH a due date come before tasks without
     *     one, then sorted by the date itself (ascending = soonest first).
     *     `CASE WHEN dueDateMillis IS NULL THEN 1 ELSE 0 END` does this without
     *     coalescing nulls to a sentinel value.
     *  3. Finally, most recently updated first to keep edits visible.
     */
    @Query(
        """
        SELECT * FROM tasks
        ORDER BY isCompleted ASC,
                 CASE WHEN dueDateMillis IS NULL THEN 1 ELSE 0 END ASC,
                 dueDateMillis ASC,
                 updatedAt DESC
        """
    )
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<TaskEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :completed, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean, updatedAt: Long)
}
