package com.harmony.smarttaskplanner.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity
import com.harmony.smarttaskplanner.data.model.Priority
import com.harmony.smarttaskplanner.data.model.TaskCategory
import com.harmony.smarttaskplanner.data.repo.TaskRepository
import com.harmony.smarttaskplanner.notifications.ReminderScheduler
import com.harmony.smarttaskplanner.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

data class DayProgressUi(val completed: Int, val total: Int) {
    val percent: Int = if (total == 0) 0 else ((completed * 100.0) / total).toInt()
}

class TodayTasksViewModel(
    private val repo: TaskRepository,
    private val reminders: ReminderScheduler,
) : ViewModel() {

    private val dayStartMillis = MutableStateFlow(DateTimeUtils.todayStartMillis())

    val tasks = dayStartMillis.flatMapLatest { repo.observeTasksForDay(it) }.asLiveData()
    val progress = dayStartMillis.flatMapLatest { repo.observeProgress(it) }.asLiveData()

    fun currentDayStartMillis(): Long = dayStartMillis.value

    fun setDay(dayStart: Long) {
        dayStartMillis.value = DateTimeUtils.startOfDayMillis(dayStart)
    }

    fun toggleCompleted(task: TaskEntity, isCompleted: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = task.copy(isCompleted = isCompleted, updatedAtMillis = now)
            repo.upsert(updated)
            if (isCompleted) reminders.cancelTask(task.id) else scheduleIfNeeded(updated)
        }
    }

    fun delete(task: TaskEntity) {
        viewModelScope.launch {
            repo.delete(task)
            reminders.cancelTask(task.id)
        }
    }

    fun saveTask(
        existingId: Long,
        title: String,
        description: String,
        category: TaskCategory,
        priority: Priority,
        scheduledDayMillis: Long,
        deadlineAtMillis: Long?,
        reminderMinutesBefore: Int,
        isCompleted: Boolean,
        onSaved: (Long) -> Unit,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val entity = TaskEntity(
                id = existingId,
                title = title.trim(),
                description = description.trim(),
                category = category,
                priority = priority,
                scheduledDayMillis = DateTimeUtils.startOfDayMillis(scheduledDayMillis),
                deadlineAtMillis = deadlineAtMillis,
                reminderMinutesBefore = reminderMinutesBefore,
                isCompleted = isCompleted,
                createdAtMillis = if (existingId == 0L) now else (repo.getById(existingId)?.createdAtMillis ?: now),
                updatedAtMillis = now,
            )
            val id = repo.upsert(entity)
            if (isCompleted) reminders.cancelTask(id) else scheduleIfNeeded(entity.copy(id = id))
            onSaved(id)
        }
    }

    private fun scheduleIfNeeded(task: TaskEntity) {
        val deadline = task.deadlineAtMillis ?: return
        val trigger = deadline - (task.reminderMinutesBefore * 60_000L)
        reminders.scheduleTask(task.id, trigger)
    }
}

