package com.harmony.smarttaskplanner.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.harmony.smarttaskplanner.data.model.Priority
import com.harmony.smarttaskplanner.data.model.TaskCategory

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: TaskCategory,
    val priority: Priority,
    val scheduledDayMillis: Long,
    val deadlineAtMillis: Long?,
    val reminderMinutesBefore: Int,
    val isCompleted: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)

