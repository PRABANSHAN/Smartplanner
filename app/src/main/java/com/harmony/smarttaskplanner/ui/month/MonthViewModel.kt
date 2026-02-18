package com.harmony.smarttaskplanner.ui.month

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import com.harmony.smarttaskplanner.data.repo.EventRepository
import com.harmony.smarttaskplanner.notifications.ReminderScheduler
import com.harmony.smarttaskplanner.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class MonthViewModel(
    private val repo: EventRepository,
    private val reminders: ReminderScheduler,
) : ViewModel() {

    private val selectedDayStart = MutableStateFlow(DateTimeUtils.todayStartMillis())

    val eventsForSelectedDay = selectedDayStart.flatMapLatest { repo.observeEventsForDay(it) }.asLiveData()

    fun currentSelectedDayMillis(): Long = selectedDayStart.value

    fun setSelectedDay(dayStartMillis: Long) {
        selectedDayStart.value = DateTimeUtils.startOfDayMillis(dayStartMillis)
    }

    fun delete(event: EventEntity) {
        viewModelScope.launch {
            repo.delete(event)
            reminders.cancelEvent(event.id)
        }
    }

    fun saveEvent(
        existingId: Long,
        name: String,
        eventDayMillis: Long,
        type: String,
        notes: String,
        onSaved: (Long) -> Unit,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val createdAt = if (existingId == 0L) now else (repo.getById(existingId)?.createdAtMillis ?: now)
            val entity = EventEntity(
                id = existingId,
                name = name.trim(),
                eventDayMillis = DateTimeUtils.startOfDayMillis(eventDayMillis),
                type = type.trim(),
                notes = notes.trim(),
                createdAtMillis = createdAt,
                updatedAtMillis = now,
            )
            val id = repo.upsert(entity)
            scheduleIfNeeded(entity.copy(id = id))
            onSaved(id)
        }
    }

    private fun scheduleIfNeeded(event: EventEntity) {
        val reminderDay = DateTimeUtils.addDays(event.eventDayMillis, -7)
        val c = Calendar.getInstance()
        c.timeInMillis = reminderDay
        c.set(Calendar.HOUR_OF_DAY, 9)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        reminders.scheduleEvent(event.id, c.timeInMillis)
    }
}

