package com.koasac.flowra.data.repository

import com.koasac.flowra.data.local.TaskDao
import com.koasac.flowra.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth between Room and the ViewModels.
 * Repository is the only layer that touches DAOs.
 */
class TaskRepository(private val dao: TaskDao) {

    fun observeAll(): Flow<List<TaskEntity>> = dao.observeAll()

    fun observeById(id: Long): Flow<TaskEntity?> = dao.observeById(id)

    suspend fun getById(id: Long): TaskEntity? = dao.getById(id)

    suspend fun upsert(task: TaskEntity): Long {
        val now = System.currentTimeMillis()
        val toSave = if (task.id == 0L) {
            task.copy(createdAt = now, updatedAt = now)
        } else {
            task.copy(updatedAt = now)
        }
        return if (toSave.id == 0L) {
            dao.insert(toSave)
        } else {
            dao.update(toSave)
            toSave.id
        }
    }

    suspend fun delete(task: TaskEntity) = dao.delete(task)

    suspend fun setCompleted(id: Long, completed: Boolean) {
        dao.setCompleted(id, completed, System.currentTimeMillis())
    }
}
