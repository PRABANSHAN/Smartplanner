package com.harmony.smarttaskplanner.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val eventDayMillis: Long,
    val type: String,
    val notes: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
)

