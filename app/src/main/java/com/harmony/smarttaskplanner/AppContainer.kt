package com.harmony.smarttaskplanner

import android.content.Context
import androidx.room.Room
import com.harmony.smarttaskplanner.data.db.AppDatabase
import com.harmony.smarttaskplanner.data.prefs.BudgetPrefs
import com.harmony.smarttaskplanner.data.repo.AnalysisRepository
import com.harmony.smarttaskplanner.data.repo.EventRepository
import com.harmony.smarttaskplanner.data.repo.ExpenseRepository
import com.harmony.smarttaskplanner.data.repo.TaskRepository
import com.harmony.smarttaskplanner.notifications.ReminderScheduler

class AppContainer(appContext: Context) {
    private val context = appContext.applicationContext

    val db: AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "smart_planner.db",
    ).fallbackToDestructiveMigration().build()

    val budgetPrefs = BudgetPrefs(context)

    val tasks = TaskRepository(db.taskDao())
    val events = EventRepository(db.eventDao())
    val expenses = ExpenseRepository(db.expenseDao())
    val analysis = AnalysisRepository(db.eventDao(), db.expenseDao(), budgetPrefs)

    val reminders = ReminderScheduler(context)
}

