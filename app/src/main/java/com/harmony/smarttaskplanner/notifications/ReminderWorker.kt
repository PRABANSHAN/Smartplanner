package com.harmony.smarttaskplanner.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.room.Room
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.harmony.smarttaskplanner.R
import com.harmony.smarttaskplanner.data.db.AppDatabase
import com.harmony.smarttaskplanner.ui.MainActivity

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: return Result.failure()
        val id = inputData.getLong(KEY_ID, -1L)
        if (id <= 0) return Result.failure()

        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "smart_planner.db").build()

        val (title, text, notifId) = when (type) {
            TYPE_TASK -> {
                val task = db.taskDao().getById(id) ?: return Result.success()
                val t = "Task reminder"
                val body = task.title
                Triple(t, body, ("task_$id").hashCode())
            }

            TYPE_EVENT -> {
                val event = db.eventDao().getById(id) ?: return Result.success()
                val t = "Event reminder (1 week)"
                val body = event.name
                Triple(t, body, ("event_$id").hashCode())
            }

            else -> return Result.failure()
        }

        val openIntent = Intent(applicationContext, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            applicationContext,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val n = NotificationCompat.Builder(applicationContext, NotificationChannels.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, n)
        return Result.success()
    }

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_ID = "id"

        const val TYPE_TASK = "task"
        const val TYPE_EVENT = "event"
    }
}

