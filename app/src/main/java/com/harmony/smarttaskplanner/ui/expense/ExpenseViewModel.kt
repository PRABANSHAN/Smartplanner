package com.harmony.smarttaskplanner.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import com.harmony.smarttaskplanner.data.repo.EventRepository
import com.harmony.smarttaskplanner.data.repo.ExpenseRepository
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val eventId: Long,
    private val events: EventRepository,
    private val expenses: ExpenseRepository,
) : ViewModel() {

    val event = liveData {
        emit(events.getById(eventId))
    }

    val expense = expenses.observeForEvent(eventId).asLiveData()

    fun save(
        food: Double,
        travel: Double,
        accommodation: Double,
        shopping: Double,
        others: Double,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            expenses.upsert(
                ExpenseEntity(
                    eventId = eventId,
                    food = food,
                    travel = travel,
                    accommodation = accommodation,
                    shopping = shopping,
                    others = others,
                    updatedAtMillis = now,
                ),
            )
            onSaved()
        }
    }

    companion object {
        const val ARG_EVENT_ID = "event_id"
    }
}

