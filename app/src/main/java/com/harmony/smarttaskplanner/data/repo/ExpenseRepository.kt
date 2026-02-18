package com.harmony.smarttaskplanner.data.repo

import com.harmony.smarttaskplanner.data.db.dao.ExpenseDao
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {
    fun observeForEvent(eventId: Long): Flow<ExpenseEntity?> = dao.observeForEvent(eventId)

    suspend fun upsert(entity: ExpenseEntity): Long {
        val existing = dao.getForEvent(entity.eventId)
        return if (existing == null) dao.insert(entity) else {
            dao.update(entity.copy(id = existing.id))
            existing.id
        }
    }
}

