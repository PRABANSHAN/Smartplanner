package com.harmony.smarttaskplanner.data.db

import androidx.room.TypeConverter
import com.harmony.smarttaskplanner.data.model.Priority
import com.harmony.smarttaskplanner.data.model.TaskCategory

class Converters {
    @TypeConverter
    fun priorityToString(v: Priority?): String? = v?.name

    @TypeConverter
    fun stringToPriority(v: String?): Priority? = v?.let { Priority.valueOf(it) }

    @TypeConverter
    fun categoryToString(v: TaskCategory?): String? = v?.name

    @TypeConverter
    fun stringToCategory(v: String?): TaskCategory? = v?.let { TaskCategory.valueOf(it) }
}

