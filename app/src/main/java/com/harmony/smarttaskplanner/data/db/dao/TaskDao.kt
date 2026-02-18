package com.harmony.smarttaskplanner.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE scheduledDayMillis = :dayStartMillis
        ORDER BY isCompleted ASC,
                 CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END ASC,
                 deadlineAtMillis IS NULL ASC,
                 deadlineAtMillis ASC,
                 id DESC
        """,
    )
    fun observeTasksForDay(dayStartMillis: Long): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE scheduledDayMillis = :dayStartMillis")
    fun observeTotalCount(dayStartMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE scheduledDayMillis = :dayStartMillis AND isCompleted = 1")
    fun observeCompletedCount(dayStartMillis: Long): Flow<Int>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TaskEntity): Long

    @Update
    suspend fun update(entity: TaskEntity)

    @Delete
    suspend fun delete(entity: TaskEntity)
}

