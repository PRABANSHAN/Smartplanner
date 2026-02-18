package com.harmony.smarttaskplanner.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleTask(taskId: Long, triggerAtMillis: Long) {
        schedule(
            uniqueWorkName = "task_reminder_$taskId",
            reminderType = ReminderWorker.TYPE_TASK,
            id = taskId,
            triggerAtMillis = triggerAtMillis,
        )
    }

    fun cancelTask(taskId: Long) {
        workManager.cancelUniqueWork("task_reminder_$taskId")
    }

    fun scheduleEvent(eventId: Long, triggerAtMillis: Long) {
        schedule(
            uniqueWorkName = "event_reminder_$eventId",
            reminderType = ReminderWorker.TYPE_EVENT,
            id = eventId,
            triggerAtMillis = triggerAtMillis,
        )
    }

    fun cancelEvent(eventId: Long) {
        workManager.cancelUniqueWork("event_reminder_$eventId")
    }

    private fun schedule(uniqueWorkName: String, reminderType: String, id: Long, triggerAtMillis: Long) {
        val delayMillis = triggerAtMillis - System.currentTimeMillis()
        if (delayMillis <= 0) return

        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_TYPE to reminderType,
                    ReminderWorker.KEY_ID to id,
                ),
            )
            .build()

        workManager.enqueueUniqueWork(uniqueWorkName, ExistingWorkPolicy.REPLACE, req)
    }
}

