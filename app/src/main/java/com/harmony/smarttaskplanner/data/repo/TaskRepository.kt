package com.harmony.smarttaskplanner.data.repo

import com.harmony.smarttaskplanner.data.db.dao.TaskDao
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class TaskRepository(private val dao: TaskDao) {
    fun observeTasksForDay(dayStartMillis: Long): Flow<List<TaskEntity>> = dao.observeTasksForDay(dayStartMillis)

    fun observeProgress(dayStartMillis: Long): Flow<Pair<Int, Int>> {
        return combine(
            dao.observeCompletedCount(dayStartMillis),
            dao.observeTotalCount(dayStartMillis),
        ) { completed, total ->
            completed to total
        }
    }

    suspend fun getById(id: Long): TaskEntity? = dao.getById(id)

    suspend fun upsert(entity: TaskEntity): Long {
        return if (entity.id == 0L) dao.insert(entity) else {
            dao.update(entity)
            entity.id
        }
    }

    suspend fun delete(entity: TaskEntity) = dao.delete(entity)
}

