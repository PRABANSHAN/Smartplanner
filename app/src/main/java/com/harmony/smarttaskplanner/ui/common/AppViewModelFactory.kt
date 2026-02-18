package com.harmony.smarttaskplanner.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.harmony.smarttaskplanner.AppContainer
import com.harmony.smarttaskplanner.ui.analysis.AnalysisViewModel
import com.harmony.smarttaskplanner.ui.expense.ExpenseViewModel
import com.harmony.smarttaskplanner.ui.month.MonthViewModel
import com.harmony.smarttaskplanner.ui.today.TodayTasksViewModel

class AppViewModelFactory(
    private val container: AppContainer,
    private val args: Map<String, Any?> = emptyMap(),
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(TodayTasksViewModel::class.java) ->
                TodayTasksViewModel(container.tasks, container.reminders) as T

            modelClass.isAssignableFrom(MonthViewModel::class.java) ->
                MonthViewModel(container.events, container.reminders) as T

            modelClass.isAssignableFrom(AnalysisViewModel::class.java) ->
                AnalysisViewModel(container.analysis) as T

            modelClass.isAssignableFrom(ExpenseViewModel::class.java) -> {
                val eventId = (args[ExpenseViewModel.ARG_EVENT_ID] as? Long)
                    ?: error("Missing ${ExpenseViewModel.ARG_EVENT_ID}")
                ExpenseViewModel(eventId, container.events, container.expenses) as T
            }

            else -> error("Unknown ViewModel $modelClass")
        }
    }
}

