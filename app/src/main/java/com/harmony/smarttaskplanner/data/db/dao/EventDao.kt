package com.harmony.smarttaskplanner.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query(
        """
        SELECT * FROM events
        WHERE eventDayMillis BETWEEN :monthStartMillis AND :monthEndMillis
        ORDER BY eventDayMillis ASC, id DESC
        """,
    )
    fun observeEventsForMonth(monthStartMillis: Long, monthEndMillis: Long): Flow<List<EventEntity>>

    @Query(
        """
        SELECT * FROM events
        WHERE eventDayMillis BETWEEN :monthStartMillis AND :monthEndMillis
        ORDER BY eventDayMillis ASC, id DESC
        """,
    )
    suspend fun getEventsForMonth(monthStartMillis: Long, monthEndMillis: Long): List<EventEntity>

    @Query(
        """
        SELECT * FROM events
        WHERE eventDayMillis = :dayStartMillis
        ORDER BY id DESC
        """,
    )
    fun observeEventsForDay(dayStartMillis: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: Long): EventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EventEntity): Long

    @Update
    suspend fun update(entity: EventEntity)

    @Delete
    suspend fun delete(entity: EventEntity)
}

