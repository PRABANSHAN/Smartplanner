package com.harmony.smarttaskplanner.data.repo

import com.harmony.smarttaskplanner.data.db.dao.EventDao
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import kotlinx.coroutines.flow.Flow

class EventRepository(private val dao: EventDao) {
    fun observeEventsForMonth(monthStartMillis: Long, monthEndMillis: Long): Flow<List<EventEntity>> =
        dao.observeEventsForMonth(monthStartMillis, monthEndMillis)

    fun observeEventsForDay(dayStartMillis: Long): Flow<List<EventEntity>> =
        dao.observeEventsForDay(dayStartMillis)

    suspend fun getById(id: Long): EventEntity? = dao.getById(id)

    suspend fun upsert(entity: EventEntity): Long {
        return if (entity.id == 0L) dao.insert(entity) else {
            dao.update(entity)
            entity.id
        }
    }

    suspend fun delete(entity: EventEntity) = dao.delete(entity)
}

