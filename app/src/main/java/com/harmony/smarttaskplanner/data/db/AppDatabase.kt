package com.harmony.smarttaskplanner.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.harmony.smarttaskplanner.data.db.dao.EventDao
import com.harmony.smarttaskplanner.data.db.dao.ExpenseDao
import com.harmony.smarttaskplanner.data.db.dao.TaskDao
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        EventEntity::class,
        ExpenseEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun eventDao(): EventDao
    abstract fun expenseDao(): ExpenseDao
}

