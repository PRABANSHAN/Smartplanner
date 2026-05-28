package com.harmony.smarttaskplanner.notifications

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.room.Room
import com.harmony.smarttaskplanner.R
import com.harmony.smarttaskplanner.data.db.AppDatabase
import com.harmony.smarttaskplanner.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra("type") ?: return
        val id = intent.getLongOf("id", -1L)
        if (id <= 0L) return

        CoroutineScope(Dispatchers.IO).launch {
            val db = Room.databaseBuilder(context, AppDatabase::class.java, "smart_planner.db").build()
            
            val (title, text, notifId) = when (type) {
                "task" -> {
                    val task = db.taskDao().getById(id) ?: return@launch
                    if (task.isCompleted) return@launch
                    Triple("Task Reminder", task.title, ("task_$id").hashCode())
                }
                "event" -> {
                    val event = db.eventDao().getById(id) ?: return@launch
                    Triple("Event Reminder", event.name, ("event_$id").hashCode())
                }
                else -> return@launch
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pending = PendingIntent.getActivity(
                context,
                notifId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val n = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_REMINDERS)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(notifId, n)
            } catch (e: SecurityException) {}
        }
    }
    
    private fun Intent.getLongOf(key: String, def: Long): Long = getLongExtra(key, def)
}
