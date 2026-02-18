package com.harmony.smarttaskplanner.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE eventId = :eventId LIMIT 1")
    fun observeForEvent(eventId: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expenses WHERE eventId = :eventId LIMIT 1")
    suspend fun getForEvent(eventId: Long): ExpenseEntity?

    @Query(
        """
        SELECT e.* FROM expenses e
        INNER JOIN events ev ON ev.id = e.eventId
        WHERE ev.eventDayMillis BETWEEN :monthStartMillis AND :monthEndMillis
        """,
    )
    suspend fun getExpensesForMonth(monthStartMillis: Long, monthEndMillis: Long): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ExpenseEntity): Long

    @Update
    suspend fun update(entity: ExpenseEntity)
}

